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
 * Similarity calculator for MOSFET components.
 *
 * <p>The first part number is the original, the second the candidate replacement. Channel, drain-source voltage,
 * drain current, on-resistance and package come from {@link MosfetPartNumberDecoder}, which knows a part only from
 * its manufacturer datasheet. The specs are scored with {@link GatedSpecScore}: another channel, or a voltage or
 * current rating more than 10 % below the original's, gives 0.0; a higher on-resistance than the metadata allows
 * keeps the score below the profile minimum. So does any lower voltage or current rating (the metadata rule calls
 * the last 10 % "marginal") and another package. A part the decoder does not know has no readable spec, so it is never a replacement for a known
 * part (0.0). When neither part is known the result is {@link UndecodedPartScore}: string similarity, capped at
 * 0.4. Two part numbers that are the same text (ignoring case and surrounding blanks) are the same part: 1.0.</p>
 */
public class MosfetSimilarityCalculator implements ComponentSimilarityCalculator {
    private static final Logger logger = LoggerFactory.getLogger(MosfetSimilarityCalculator.class);
    /** Distance kept below the profile minimum for a candidate that is not a drop-in replacement. */
    private static final double BELOW_MINIMUM = 0.01;
    private final ComponentTypeMetadataRegistry metadataRegistry;

    public MosfetSimilarityCalculator() {
        this.metadataRegistry = ComponentTypeMetadataRegistry.getInstance();
    }

    @Override
    public boolean isApplicable(ComponentType type) {
        // Check for null type to handle unrecognized MOSFETs
        if (type == null) {
            return true;
        }
        return type == ComponentType.MOSFET ||
                type.name().startsWith("MOSFET_") ||
                type.getBaseType() == ComponentType.MOSFET;
    }

    @Override
    public double calculateSimilarity(String mpn1, String mpn2, PatternRegistry patternRegistry) {
        if (mpn1 == null || mpn2 == null) {
            return 0.0;
        }

        logger.debug("Comparing MOSFETs: {} vs {}", mpn1, mpn2);

        // The same part number is the same part, known or not (MPNUtils already answers 1.0 for equal strings).
        if (mpn1.trim().equalsIgnoreCase(mpn2.trim())) {
            return 1.0;
        }

        MosfetPartNumberDecoder.Decoded spec1 = MosfetPartNumberDecoder.decode(mpn1);
        MosfetPartNumberDecoder.Decoded spec2 = MosfetPartNumberDecoder.decode(mpn2);
        logger.trace("Spec1: {}, Spec2: {}", spec1, spec2);

        Optional<ComponentTypeMetadata> metadataOpt = metadataRegistry.getMetadata(ComponentType.MOSFET);

        // Neither part number is in a datasheet table (or there are no rules to score with): nothing is known
        // about the ratings, so this is a capped pattern score, never "equivalent".
        if ((spec1.isEmpty() && spec2.isEmpty()) || metadataOpt.isEmpty()) {
            return UndecodedPartScore.score(mpn1, mpn2);
        }

        ComponentTypeMetadata metadata = metadataOpt.get();
        boolean both = !spec1.isEmpty() && !spec2.isEmpty();

        // The decoder gives all fields or none, so with one unknown part every spec is unreadable (a mismatch).
        GatedSpecScore score = new GatedSpecScore(metadata.getDefaultProfile());
        score.add(metadata.getSpecConfig("channel"),
                both ? new SpecValue<>(channelName(spec1), SpecUnit.NONE) : null,
                both ? new SpecValue<>(channelName(spec2), SpecUnit.NONE) : null);
        // The replacement must be rated for at least the original's voltage and current
        score.add(metadata.getSpecConfig("voltageRating"),
                both ? new SpecValue<>(spec1.volts().getAsDouble(), SpecUnit.VOLTS) : null,
                both ? new SpecValue<>(spec2.volts().getAsDouble(), SpecUnit.VOLTS) : null);
        score.add(metadata.getSpecConfig("currentRating"),
                both ? new SpecValue<>(spec1.amps().getAsDouble(), SpecUnit.AMPS) : null,
                both ? new SpecValue<>(spec2.amps().getAsDouble(), SpecUnit.AMPS) : null);
        score.add(metadata.getSpecConfig("rdsOn"),
                both ? new SpecValue<>(spec1.rdsOnOhms().getAsDouble(), SpecUnit.OHMS) : null,
                both ? new SpecValue<>(spec2.rdsOnOhms().getAsDouble(), SpecUnit.OHMS) : null);
        score.add(metadata.getSpecConfig("package"),
                both ? new SpecValue<>(spec1.packageName().get(), SpecUnit.NONE) : null,
                both ? new SpecValue<>(spec2.packageName().get(), SpecUnit.NONE) : null);

        double similarity = score.result();
        // The metadata rules alone let two kinds of non-drop-in candidates through: minimumRequired scores a
        // rating up to 10 % below the original as "marginal" (0.8), and the package spec is MEDIUM, so neither
        // gates. A candidate with a lower voltage or current rating, or in another package, is not a form/fit/
        // function replacement: it stays below the profile minimum.
        if (both && (spec2.volts().getAsDouble() < spec1.volts().getAsDouble()
                || spec2.amps().getAsDouble() < spec1.amps().getAsDouble()
                || !spec1.packageName().get().equals(spec2.packageName().get()))) {
            similarity = Math.min(similarity, metadata.getDefaultProfile().getMinimumScore() - BELOW_MINIMUM);
        }
        logger.debug("Final similarity: {}", similarity);
        return similarity;
    }

    private static String channelName(MosfetPartNumberDecoder.Decoded spec) {
        return spec.channel().get() == MosfetPartNumberDecoder.Channel.N ? "N-channel" : "P-channel";
    }
}
