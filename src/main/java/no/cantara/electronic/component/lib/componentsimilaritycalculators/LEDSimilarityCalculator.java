package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.PatternRegistry;
import no.cantara.electronic.component.lib.similarity.config.ComponentTypeMetadata;
import no.cantara.electronic.component.lib.similarity.config.ComponentTypeMetadataRegistry;
import no.cantara.electronic.component.lib.specs.base.SpecUnit;
import no.cantara.electronic.component.lib.specs.base.SpecValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * Similarity calculator for LED components.
 *
 * <p>The first part number is the original, the second the candidate replacement. Colour family, package, viewing
 * angle, minimum luminous intensity and forward-voltage group come from {@link LEDPartNumberDecoder}, which knows a
 * part only from a manufacturer document. The specs are scored with {@link GatedSpecScore}:</p>
 * <ul>
 *   <li>colour family and package are critical. The colour family is the document's colour word (red, orange, amber,
 *       yellow, yellow-green, green, pure green, blue) and the typical dominant wavelengths must be within
 *       {@value #WAVELENGTH_WINDOW_NM} nm (a design rule of this library, not a manufacturer statement: two
 *       "green" LEDs at 525 nm and 568 nm are different colours). Another colour or package gives 0.0, so 0603 against
 *       0805 and red against green are 0.0.</li>
 *   <li>viewing angle (full angle 2&theta;1/2) and minimum luminous intensity are high. Another angle keeps the
 *       score below the profile minimum. Intensity is directional: a replacement whose guaranteed minimum is at or
 *       above the original's is accepted (a brighter bin replaces a dimmer one); a dimmer minimum is held below the
 *       profile minimum. If the original has an upper intensity limit (maximum bin) the replacement must have one
 *       that is not higher.</li>
 *   <li>forward-voltage group is medium: another group scores low on that spec.</li>
 * </ul>
 * <p>A spec that neither part states in its document (Kingbright print no bin code, Rohm no angle in the table) is not
 * scored; a spec that one part states and the other does not is a mismatch. A part the decoder does not know is never
 * a replacement for a known one (0.0); when neither is known the result is {@link UndecodedPartScore}. Parts of
 * different manufacturers, other variants (lens, chip material, bin selection) and other reverse-voltage behaviour are
 * held below the profile minimum: the documents do not state them interchangeable. Packaging suffixes the documents
 * list are dropped first ({@link PackagingSuffix}). The same text is the same part: 1.0.</p>
 */
public class LEDSimilarityCalculator implements ComponentSimilarityCalculator {
    private static final Logger logger = LoggerFactory.getLogger(LEDSimilarityCalculator.class);

    /** Dominant wavelengths of two parts of one colour family may differ by at most this many nm. */
    static final int WAVELENGTH_WINDOW_NM = 5;

    private final ComponentTypeMetadataRegistry metadataRegistry;

    public LEDSimilarityCalculator() {
        this.metadataRegistry = ComponentTypeMetadataRegistry.getInstance();
    }

    @Override
    public boolean isApplicable(ComponentType type) {
        if (type == null) return false;
        return type == ComponentType.LED ||
                type.name().startsWith("LED_") ||
                type.getBaseType() == ComponentType.LED;
    }

    @Override
    public double calculateSimilarity(String mpn1, String mpn2, PatternRegistry registry) {
        if (mpn1 == null || mpn2 == null) return 0.0;
        mpn1 = PackagingSuffix.base(mpn1);
        mpn2 = PackagingSuffix.base(mpn2);

        logger.debug("Comparing LEDs: {} vs {}", mpn1, mpn2);

        if (GatedSpecScore.sameText(mpn1, mpn2)) {
            return GatedSpecScore.SAME_PART;
        }

        LEDPartNumberDecoder.Decoded a = LEDPartNumberDecoder.decode(mpn1);
        LEDPartNumberDecoder.Decoded b = LEDPartNumberDecoder.decode(mpn2);
        Optional<ComponentTypeMetadata> metadataOpt = metadataRegistry.getMetadata(ComponentType.LED);
        if ((a.isEmpty() && b.isEmpty()) || metadataOpt.isEmpty()) {
            return UndecodedPartScore.score(mpn1, mpn2);
        }
        ComponentTypeMetadata metadata = metadataOpt.get();
        boolean both = !a.isEmpty() && !b.isEmpty();

        GatedSpecScore score = new GatedSpecScore(metadata.getDefaultProfile());
        // Colour family: the colour word, the dominant wavelength window when both parts state one (a part that states
        // one while the other does not is a mismatch) and, for white, the same nominal CCT.
        boolean nmBoth = both && a.dominantNm().isPresent() && b.dominantNm().isPresent();
        boolean nmOne = both && a.dominantNm().isPresent() != b.dominantNm().isPresent();
        boolean cctBoth = both && a.cctK().isPresent() && b.cctK().isPresent();
        boolean cctOne = both && a.cctK().isPresent() != b.cctK().isPresent();
        boolean sameColour = both && a.colour().get() == b.colour().get() && !nmOne && !cctOne
                && (!nmBoth || Math.abs(a.dominantNm().getAsDouble() - b.dominantNm().getAsDouble()) <= WAVELENGTH_WINDOW_NM)
                && (!cctBoth || a.cctK().getAsDouble() == b.cctK().getAsDouble());
        score.add(metadata.getSpecConfig("color"),
                both ? new SpecValue<>(a.colour().get().name(), SpecUnit.NONE) : null,
                both ? new SpecValue<>(sameColour ? a.colour().get().name() : b.colour().get().name() + "/other",
                        SpecUnit.NONE) : null);
        score.add(metadata.getSpecConfig("package"),
                both ? new SpecValue<>(a.packageName().get(), SpecUnit.NONE) : null,
                both ? new SpecValue<>(b.packageName().get(), SpecUnit.NONE) : null);

        if (a.viewingAngleDeg().isPresent() || b.viewingAngleDeg().isPresent()) {
            boolean ok = both && a.viewingAngleDeg().isPresent() && b.viewingAngleDeg().isPresent();
            score.add(metadata.getSpecConfig("viewingAngle"),
                    ok ? new SpecValue<>(a.viewingAngleDeg().getAsDouble(), SpecUnit.NONE) : null,
                    ok ? new SpecValue<>(b.viewingAngleDeg().getAsDouble(), SpecUnit.NONE) : null);
        }
        boolean intensityDirectionFails = false;
        if (a.minIvMcd().isPresent() || b.minIvMcd().isPresent()) {
            boolean ok = both && a.minIvMcd().isPresent() && b.minIvMcd().isPresent();
            score.add(metadata.getSpecConfig("brightness"),
                    ok ? new SpecValue<>(a.minIvMcd().getAsDouble(), SpecUnit.NONE) : null,
                    ok ? new SpecValue<>(b.minIvMcd().getAsDouble(), SpecUnit.NONE) : null);
            if (ok) {
                // directional: a dimmer guaranteed minimum is not a replacement; a replacement must stay within
                // an upper limit the original has
                intensityDirectionFails = b.minIvMcd().getAsDouble() < a.minIvMcd().getAsDouble()
                        || (a.maxIvMcd().isPresent()
                        && (b.maxIvMcd().isEmpty() || b.maxIvMcd().getAsDouble() > a.maxIvMcd().getAsDouble()));
            }
        }
        if (a.forwardVoltageGroup().isPresent() || b.forwardVoltageGroup().isPresent()) {
            boolean ok = both && a.forwardVoltageGroup().isPresent() && b.forwardVoltageGroup().isPresent();
            score.add(metadata.getSpecConfig("forwardVoltage"),
                    ok ? new SpecValue<>(a.forwardVoltageGroup().get(), SpecUnit.NONE) : null,
                    ok ? new SpecValue<>(b.forwardVoltageGroup().get(), SpecUnit.NONE) : null);
        }
        // Not stated interchangeable by any document: another manufacturer, lens / chip material / bin selection,
        // another reverse-voltage behaviour. The metadata rules alone would let these through.
        // colour rendering: the replacement must guarantee at least the original's minimum CRI
        boolean criFails = both && (a.criMin().isPresent() != b.criMin().isPresent()
                || (a.criMin().isPresent() && b.criMin().getAsDouble() < a.criMin().getAsDouble()));
        score.holdBelowMinimumIf(intensityDirectionFails || criFails);
        // Parts of different manufacturers are accepted only when both are fully described by the specs compared above
        // (no lens, chip-material or bin-selection variant on either side); within one manufacturer variants must agree.
        boolean sameVendor = both && a.vendor().equals(b.vendor());
        score.holdBelowMinimumIf(both && !sameVendor && (a.variant().isPresent() || b.variant().isPresent()));
        score.holdBelowMinimumIf(sameVendor && !a.variant().equals(b.variant()));
        double similarity = score.result();
        logger.debug("Final similarity: {}", similarity);
        return similarity;
    }
}
