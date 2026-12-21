package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.PatternRegistry;
import no.cantara.electronic.component.lib.similarity.config.ComponentTypeMetadata;
import no.cantara.electronic.component.lib.similarity.config.ComponentTypeMetadataRegistry;
import no.cantara.electronic.component.lib.similarity.config.ToleranceRule;
import no.cantara.electronic.component.lib.specs.base.SpecUnit;
import no.cantara.electronic.component.lib.specs.base.SpecValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;
import java.util.Optional;

/**
 * Similarity calculator for diodes.
 *
 * <p>The first argument is the original part, the second the candidate replacement. Function, voltage, current (or
 * zener power) and package are read from the part number by {@link DiodePartNumberDecoder}, which only knows type
 * numbers a manufacturer document lists. The specs are scored with {@link GatedSpecScore}: a different function, a
 * lower voltage or current rating, another zener voltage, or a part number that cannot be read gives 0.0; another
 * package keeps the score below the profile minimum. When neither part number can be read the score is the capped
 * {@link UndecodedPartScore}.</p>
 *
 * <p>Forward voltage and reverse recovery time are not in a part number and are not scored. Recovery class is
 * covered by the function (standard, ultrafast, Schottky).</p>
 */
public class DiodeSimilarityCalculator implements ComponentSimilarityCalculator {
    private static final Logger logger = LoggerFactory.getLogger(DiodeSimilarityCalculator.class);
    private final ComponentTypeMetadataRegistry metadataRegistry;

    public DiodeSimilarityCalculator() {
        this.metadataRegistry = ComponentTypeMetadataRegistry.getInstance();
    }

    @Override
    public boolean isApplicable(ComponentType type) {
        if (type == null) return false;
        // Check both the type itself and its base type
        return type == ComponentType.DIODE ||
                type.name().startsWith("DIODE_") ||  // Handle manufacturer-specific diode types
                type.getBaseType() == ComponentType.DIODE;
    }

    @Override
    public double calculateSimilarity(String mpn1, String mpn2, PatternRegistry registry) {
        if (mpn1 == null || mpn2 == null) return 0.0;
        mpn1 = PackagingSuffix.base(mpn1);
        mpn2 = PackagingSuffix.base(mpn2);

        logger.debug("Comparing diodes: {} vs {}", mpn1, mpn2);

        // The same part number (after packaging suffixes) is the same part, decoded or not
        if (GatedSpecScore.sameText(mpn1, mpn2)) {
            return GatedSpecScore.SAME_PART;
        }

        DiodePartNumberDecoder.Decoded original = DiodePartNumberDecoder.decode(mpn1);
        DiodePartNumberDecoder.Decoded candidate = DiodePartNumberDecoder.decode(mpn2);
        Optional<ComponentTypeMetadata> metadataOpt = metadataRegistry.getMetadata(ComponentType.DIODE);

        // Neither part number is a type number we can read: nothing is known about the ratings
        if ((original.isEmpty() && candidate.isEmpty()) || metadataOpt.isEmpty()) {
            if (!looksLikeDiode(mpn1) || !looksLikeDiode(mpn2)) {
                logger.debug("One or both parts are not diodes");
                return 0.0;
            }
            return UndecodedPartScore.score(mpn1, mpn2);
        }

        ComponentTypeMetadata metadata = metadataOpt.get();
        boolean both = !original.isEmpty() && !candidate.isEmpty();
        boolean zeners = both
                && original.function().get() == DiodePartNumberDecoder.Function.ZENER
                && candidate.function().get() == DiodePartNumberDecoder.Function.ZENER;

        GatedSpecScore score = new GatedSpecScore(metadata.getDefaultProfile());
        score.add(metadata.getSpecConfig("type"),
                both ? new SpecValue<>(original.function().get().name(), SpecUnit.NONE) : null,
                both ? new SpecValue<>(candidate.function().get().name(), SpecUnit.NONE) : null);

        ComponentTypeMetadata.SpecConfig voltage = metadata.getSpecConfig("voltageRating");
        if (zeners && voltage != null) {
            // A zener voltage is the value of the part, not a rating: it must be the same
            voltage = new ComponentTypeMetadata.SpecConfig(voltage.getImportance(), ToleranceRule.exactMatch());
        }
        score.add(voltage,
                both ? new SpecValue<>(original.volts().get(), SpecUnit.VOLTS) : null,
                both ? new SpecValue<>(candidate.volts().get(), SpecUnit.VOLTS) : null);

        if (zeners) {
            // The current a zener can carry is Ptot / VZ (Vishay BZX55: https://www.vishay.com/docs/85604/bzx55.pdf),
            // so at the same zener voltage the power rating is the current rating
            score.add(metadata.getSpecConfig("currentRating"),
                    new SpecValue<>(original.milliwatts().get(), SpecUnit.MILLIWATTS),
                    new SpecValue<>(candidate.milliwatts().get(), SpecUnit.MILLIWATTS));
        } else {
            boolean currents = both && original.milliamps().isPresent() && candidate.milliamps().isPresent();
            score.add(metadata.getSpecConfig("currentRating"),
                    currents ? new SpecValue<>(original.milliamps().get(), SpecUnit.MILLIAMPS) : null,
                    currents ? new SpecValue<>(candidate.milliamps().get(), SpecUnit.MILLIAMPS) : null);
        }

        score.add(metadata.getSpecConfig("package"),
                both ? new SpecValue<>(original.packageName().get(), SpecUnit.NONE) : null,
                both ? new SpecValue<>(candidate.packageName().get(), SpecUnit.NONE) : null);

        if (both) {
            // A zener's voltage tolerance grade is directional like a resistor's: a 5 % part does not replace a 2 %
            // part (Vishay 1N5221, doc 85588: B = 5 %, C = 2 %; onsemi BZX84B "Tight Tolerance"). The tighter part
            // replacing the looser one is accepted.
            if (zeners) {
                score.holdBelowMinimumIf(original.tolerancePercent().isEmpty() || candidate.tolerancePercent().isEmpty()
                        || candidate.tolerancePercent().get() > original.tolerancePercent().get());
            }
            // Types of one family whose document gives different electrical limits are not interchangeable
            // (BAT42 and BAT43 forward voltage, Vishay doc 85660)
            score.holdBelowMinimumIf(original.ratingSet().isPresent() && candidate.ratingSet().isPresent()
                    && !original.ratingSet().equals(candidate.ratingSet()));
        }

        double similarity = score.result();
        logger.debug("Final similarity: {}", similarity);
        return similarity;
    }

    /** Prefixes this calculator accepts as diodes when the part number cannot be decoded. */
    private boolean looksLikeDiode(String mpn) {
        String upperMpn = mpn.toUpperCase(Locale.ROOT);
        return upperMpn.matches("^(1N|BAV|BAS|BAT|FR|MUR|UF|BAW|BYV|BYW|BZX|BZT)[0-9].*") ||
                upperMpn.matches("^(LL|RR|RL|SR|SB|SD|SM|SS)[0-9].*");
    }
}
