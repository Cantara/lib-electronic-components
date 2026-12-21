package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.ComponentTypeDetector;
import no.cantara.electronic.component.lib.PatternRegistry;
import no.cantara.electronic.component.lib.similarity.config.ComponentTypeMetadata;
import no.cantara.electronic.component.lib.similarity.config.ComponentTypeMetadataRegistry;
import no.cantara.electronic.component.lib.specs.base.SpecUnit;
import no.cantara.electronic.component.lib.specs.base.SpecValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * Similarity calculator for operational amplifiers.
 *
 * <p>The first argument is the original part, the second the candidate replacement. Values come from
 * {@link OpAmpPartNumberDecoder}, which reads only the documents cited there; a value it cannot read is unknown and
 * counts as a mismatch in {@link GatedSpecScore}. There is no table of "equivalent families": the old table called
 * LM358, MC1458, TL072, TL082 and NE5532 equivalent although the datasheets differ on input stage, supply range,
 * gain-bandwidth product and temperature grade.</p>
 *
 * <ul>
 *   <li>function (CRITICAL): the channel count (single, dual, quad) must be equal; the pinout differs.</li>
 *   <li>inputType (HIGH): bipolar, FET or CMOS, read only where a cited document states it. Two parts of the same
 *       device whose input stage no document states count as equal (the same device is the same device).</li>
 *   <li>supplyRange (HIGH): the candidate's supply range must cover the original's.</li>
 *   <li>temperature (HIGH): the specified temperature range must be the same: a different grade is a different part.</li>
 *   <li>package (MEDIUM): must be equal; two packages that differ, or a package that one part number does not name (a bare LM358), keep the score
 *       below the profile minimum,
 *       and so do a different series (not shown interchangeable by a document), a different version or
 *       qualification letter (offset grade, automotive), and gain-bandwidth products more than a factor 2 apart.</li>
 * </ul>
 *
 * <p>When neither part number decodes and both are detected as op-amps, the result is {@link UndecodedPartScore},
 * at most 0.4; a part number that is not an op-amp at all scores 0.0.</p>
 */
public class OpAmpSimilarityCalculator implements ComponentSimilarityCalculator {
    private static final Logger logger = LoggerFactory.getLogger(OpAmpSimilarityCalculator.class);
    private final ComponentTypeMetadataRegistry metadataRegistry;

    /** Gain-bandwidth products further apart than this factor are different dynamics (LM358 0.7 MHz, NE5532 12 MHz). */
    private static final double GBW_FACTOR = 2.0;

    public OpAmpSimilarityCalculator() {
        this.metadataRegistry = ComponentTypeMetadataRegistry.getInstance();
    }

    @Override
    public boolean isApplicable(ComponentType type) {
        if (type == null) {
            return false;
        }
        // Only op-amp types, to avoid intercepting other IC types (logic ICs, memory ICs, ...)
        return type == ComponentType.OPAMP ||
                type == ComponentType.OPAMP_TI ||
                type.name().startsWith("OPAMP_");
    }

    @Override
    public double calculateSimilarity(String mpn1, String mpn2, PatternRegistry registry) {
        if (mpn1 == null || mpn2 == null) return 0.0;
        mpn1 = PackagingSuffix.base(mpn1);
        mpn2 = PackagingSuffix.base(mpn2);

        logger.debug("Comparing op-amps: {} vs {}", mpn1, mpn2);

        // The same part number is the same part, whether or not it can be decoded
        if (GatedSpecScore.sameText(mpn1, mpn2)) {
            return GatedSpecScore.SAME_PART;
        }

        OpAmpPartNumberDecoder.Decoded original = OpAmpPartNumberDecoder.decode(mpn1);
        OpAmpPartNumberDecoder.Decoded candidate = OpAmpPartNumberDecoder.decode(mpn2);
        logger.trace("Original: {}, candidate: {}", original, candidate);

        Optional<ComponentTypeMetadata> metadataOpt = metadataRegistry.getMetadata(ComponentType.OPAMP);

        if (metadataOpt.isEmpty() || (original.isEmpty() && candidate.isEmpty())) {
            // Nothing is known about the values. Only two part numbers detected as op-amps are compared by text.
            return isDetectedOpAmp(mpn1) && isDetectedOpAmp(mpn2) ? UndecodedPartScore.score(mpn1, mpn2) : 0.0;
        }
        ComponentTypeMetadata metadata = metadataOpt.get();

        boolean sameDevice = original.device().isPresent() && original.device().equals(candidate.device());
        boolean channels = original.channels().isPresent() && candidate.channels().isPresent();
        boolean input = (original.inputType().isPresent() && candidate.inputType().isPresent())
                || (sameDevice && original.inputType().isEmpty() && candidate.inputType().isEmpty());
        boolean supply = original.minVolts().isPresent() && original.maxVolts().isPresent()
                && candidate.minVolts().isPresent() && candidate.maxVolts().isPresent();
        boolean temperature = original.minTempC().isPresent() && original.maxTempC().isPresent()
                && candidate.minTempC().isPresent() && candidate.maxTempC().isPresent();
        boolean packages = original.packageName().isPresent() && candidate.packageName().isPresent();

        GatedSpecScore score = new GatedSpecScore(metadata.getDefaultProfile());
        score.add(metadata.getSpecConfig("function"),
                channels ? text(functionName(original.channels().getAsInt())) : null,
                channels ? text(functionName(candidate.channels().getAsInt())) : null);
        score.add(metadata.getSpecConfig("inputType"),
                input ? text(original.inputType().orElse("same device")) : null,
                input ? text(candidate.inputType().orElse("same device")) : null);
        // The rule for this spec is an exact match, so the outcome of the direction-aware check is passed
        boolean covered = supply
                && candidate.minVolts().getAsDouble() <= original.minVolts().getAsDouble()
                && candidate.maxVolts().getAsDouble() >= original.maxVolts().getAsDouble();
        score.add(metadata.getSpecConfig("supplyRange"),
                supply ? text("covered") : null,
                supply ? text(covered ? "covered" : "not covered") : null);
        boolean sameTemperature = temperature
                && original.minTempC().getAsInt() == candidate.minTempC().getAsInt()
                && original.maxTempC().getAsInt() == candidate.maxTempC().getAsInt();
        score.add(metadata.getSpecConfig("temperature"),
                temperature ? text("same") : null,
                temperature ? text(sameTemperature ? "same" : "different") : null);
        score.add(metadata.getSpecConfig("package"),
                packages ? text(original.packageName().get()) : null,
                packages ? text(candidate.packageName().get()) : null);

        // Differences the spec rules above do not see
        // A part number that names no package (a bare LM358) is no verified replacement for, or original of, a part
        // in a package: unreadable is held, as in the regulator calculator.
        score.holdBelowMinimumIf(!original.packageName().equals(candidate.packageName()));
        score.holdBelowMinimumIf(!original.series().equals(candidate.series()));
        score.holdBelowMinimumIf(!original.grade().equals(candidate.grade()));
        score.holdBelowMinimumIf(!original.qualification().equals(candidate.qualification()));
        if (original.gbwMhz().isPresent() && candidate.gbwMhz().isPresent()) {
            double ratio = candidate.gbwMhz().getAsDouble() / original.gbwMhz().getAsDouble();
            score.holdBelowMinimumIf(ratio > GBW_FACTOR || ratio < 1.0 / GBW_FACTOR);
        }

        double similarity = score.result();
        logger.debug("Op-amp similarity: {}", similarity);
        return similarity;
    }

    private static boolean isDetectedOpAmp(String mpn) {
        ComponentType type = ComponentTypeDetector.determineComponentType(mpn);
        return type != null && (type == ComponentType.OPAMP || type.name().startsWith("OPAMP_"));
    }

    private static String functionName(int channels) {
        return switch (channels) {
            case 1 -> "SINGLE";
            case 2 -> "DUAL";
            default -> "QUAD";
        };
    }

    private static SpecValue<String> text(String value) {
        return new SpecValue<>(value, SpecUnit.NONE);
    }
}
