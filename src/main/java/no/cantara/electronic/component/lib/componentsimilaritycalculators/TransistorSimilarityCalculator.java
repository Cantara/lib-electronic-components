package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.PatternRegistry;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.TransistorPartNumberDecoder.Decoded;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.TransistorPartNumberDecoder.Polarity;
import no.cantara.electronic.component.lib.similarity.config.ComponentTypeMetadata;
import no.cantara.electronic.component.lib.similarity.config.ComponentTypeMetadataRegistry;
import no.cantara.electronic.component.lib.specs.base.SpecUnit;
import no.cantara.electronic.component.lib.specs.base.SpecValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.function.Function;

/**
 * Similarity calculator for bipolar transistors.
 *
 * <p>Polarity, VCEO, collector current, package and gain group come from {@link TransistorPartNumberDecoder},
 * which reads only what a cited datasheet or numbering scheme says. They are scored with {@link GatedSpecScore}:
 * a spec that cannot be read counts as a mismatch, a mismatch on polarity or on a rating gives 0.0, and a package
 * that differs or is not known keeps the score below the profile minimum.</p>
 *
 * <ul>
 *   <li>NPN against PNP is 0.0, also when the polarity is all that is known (JIS 2SA/2SB against 2SC/2SD).</li>
 *   <li>When neither part number is a type of the decoder's table, nothing is known about the ratings: the
 *       result is {@link UndecodedPartScore}, a string score capped at 0.4.</li>
 *   <li>When only one of the two decodes, the ratings of the other are unreadable: 0.0.</li>
 *   <li>The same part number (ignoring case) is the same part: 1.0.</li>
 * </ul>
 *
 * <p>There are no default ratings and no equivalence groups: two types are scored as replacements only through
 * their documented ratings.</p>
 */
public class TransistorSimilarityCalculator implements ComponentSimilarityCalculator {
    private static final Logger logger = LoggerFactory.getLogger(TransistorSimilarityCalculator.class);
    private final ComponentTypeMetadataRegistry metadataRegistry;

    public TransistorSimilarityCalculator() {
        this.metadataRegistry = ComponentTypeMetadataRegistry.getInstance();
    }

    @Override
    public boolean isApplicable(ComponentType type) {
        if (type == null) return false;
        return type == ComponentType.TRANSISTOR ||
                type.name().startsWith("TRANSISTOR_") ||
                type.getBaseType() == ComponentType.TRANSISTOR;
    }

    @Override
    public double calculateSimilarity(String mpn1, String mpn2, PatternRegistry registry) {
        if (mpn1 == null || mpn2 == null) return 0.0;
        mpn1 = PackagingSuffix.base(mpn1);
        mpn2 = PackagingSuffix.base(mpn2);

        logger.debug("Comparing transistors: {} vs {}", mpn1, mpn2);

        // Check if they're even transistors
        if (!isTransistor(mpn1) || !isTransistor(mpn2)) {
            logger.debug("One or both parts are not transistors");
            return 0.0;
        }

        // The same part number is the same part, decoded or not
        if (GatedSpecScore.sameText(mpn1, mpn2)) {
            return GatedSpecScore.SAME_PART;
        }

        // NPN and PNP are never interchangeable, whatever else is known
        Optional<Polarity> polarity1 = TransistorPartNumberDecoder.polarity(mpn1);
        Optional<Polarity> polarity2 = TransistorPartNumberDecoder.polarity(mpn2);
        if (polarity1.isPresent() && polarity2.isPresent() && polarity1.get() != polarity2.get()) {
            logger.debug("Different polarity: {} vs {} -> 0.0", polarity1.get(), polarity2.get());
            return 0.0;
        }

        Optional<Decoded> original = TransistorPartNumberDecoder.decode(mpn1);
        Optional<Decoded> candidate = TransistorPartNumberDecoder.decode(mpn2);
        Optional<ComponentTypeMetadata> metadataOpt = metadataRegistry.getMetadata(ComponentType.TRANSISTOR);

        // Neither part number is a documented type: nothing is known about the ratings
        if ((original.isEmpty() && candidate.isEmpty()) || metadataOpt.isEmpty()) {
            return UndecodedPartScore.score(mpn1, mpn2);
        }

        ComponentTypeMetadata metadata = metadataOpt.get();
        GatedSpecScore score = new GatedSpecScore(metadata.getDefaultProfile());
        add(score, metadata, "polarity", polarity1.map(Enum::name), polarity2.map(Enum::name), SpecUnit.NONE);
        add(score, metadata, "voltageRating", original.map(Decoded::vceoVolts), candidate.map(Decoded::vceoVolts),
                SpecUnit.VOLTS);
        add(score, metadata, "currentRating", original.map(Decoded::icMilliamps),
                candidate.map(Decoded::icMilliamps), SpecUnit.MILLIAMPS);
        add(score, metadata, "package", original.flatMap(Decoded::packageName),
                candidate.flatMap(Decoded::packageName), SpecUnit.NONE);
        // The gain class is a name for a documented hFE range, not a number: the rule compares it for equality
        add(score, metadata, "hfe", original.map(Decoded::gainClass), candidate.map(Decoded::gainClass),
                SpecUnit.NONE);

        // Gain groups are separate guaranteed hFE ranges of the datasheet (ST BD135/136/139/140: -10 is 63-160,
        // -16 is 100-250, ungrouped 40-250; https://www.st.com/resource/en/datasheet/bd135.pdf). A replacement of
        // another group, or an ungrouped part replacing a grouped one, does not keep the guaranteed range: not a
        // drop-in. A grouped part replacing an ungrouped one is left to the weighted score.
        if (original.isPresent() && candidate.isPresent()) {
            String g1 = original.get().gainClass();
            String g2 = candidate.get().gainClass();
            int c1 = g1 == null ? -1 : g1.indexOf(':');
            int c2 = g2 == null ? -1 : g2.indexOf(':');
            if (c1 > 0 && c2 > 0 && g1.substring(0, c1).equals(g2.substring(0, c2))) {
                String group1 = g1.substring(c1 + 1);
                String group2 = g2.substring(c2 + 1);
                score.holdBelowMinimumIf(!group1.equals(group2) && !"any".equals(group1));
            } else {
                // Two different type numbers (or gain schemes) have separate guaranteed hFE ranges (2N3903 50-150 and
                // 2N3904 100-300 at 10 mA, https://www.onsemi.com/pdf/datasheet/2n3903-d.pdf). No cited document
                // gives two of them the same range, so the replacement does not keep the original's guaranteed gain.
                score.holdBelowMinimumIf(!java.util.Objects.equals(g1, g2));
            }
            // The low-noise types (BC549/BC550, BC849/BC850, BC859) are specified with a lower noise figure: a
            // normal type does not replace a low-noise one. The other direction is accepted.
            score.holdBelowMinimumIf(original.get().lowNoise() && !candidate.get().lowNoise());

            // Lead order. TO-92 types from different makers and numbering schemes come with different pin orders
            // (JEDEC 2N3904 EBC, Pro Electron BC337 CBE): a part whose pinout the cited documents do not state, or
            // that differs, is not a drop-in. For other packages only a known difference holds the score.
            Optional<String> pin1 = original.get().pinout();
            Optional<String> pin2 = candidate.get().pinout();
            boolean to92 = original.get().packageName().filter("TO-92"::equals).isPresent()
                    && candidate.get().packageName().filter("TO-92"::equals).isPresent();
            score.holdBelowMinimumIf(pin1.isPresent() && pin2.isPresent() ? !pin1.equals(pin2)
                    : to92 && !original.get().type().equals(candidate.get().type()));
        }

        double similarity = score.result();
        logger.debug("Final similarity: {}", similarity);
        return similarity;
    }

    private static <T> void add(GatedSpecScore score, ComponentTypeMetadata metadata, String spec,
                                Optional<T> original, Optional<T> candidate, SpecUnit unit) {
        boolean readable = original.isPresent() && candidate.isPresent();
        Function<Optional<T>, SpecValue<T>> value = o -> readable ? new SpecValue<>(o.get(), unit) : null;
        score.add(metadata.getSpecConfig(spec), value.apply(original), value.apply(candidate));
    }

    private boolean isTransistor(String mpn) {
        if (mpn == null) return false;
        String upperMpn = mpn.toUpperCase(java.util.Locale.ROOT);
        return upperMpn.matches("^(2N|PN|BC|BD|TIP|2SC|2SA|2SB|2SD|MPS|MPSA|MPSH)[0-9].*");
    }
}
