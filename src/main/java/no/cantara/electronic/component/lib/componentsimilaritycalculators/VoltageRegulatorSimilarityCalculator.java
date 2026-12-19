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
 * Similarity calculator for voltage regulators.
 *
 * <p>The first part number is the original, the second the candidate replacement. Regulator type (linear or
 * step-down, fixed or adjustable), output voltage, polarity, output current class and package come from
 * {@link VoltageRegulatorPartNumberDecoder}, which knows a part only from the manufacturers' ordering documents. The
 * specs are scored with {@link GatedSpecScore}: another regulator type, output voltage or polarity is a mismatch on a
 * CRITICAL spec and gives 0.0 (7805 against 7812, 7805 against 7905, fixed against adjustable). A candidate with a
 * lower current rating, another package (TO-220 against D2PAK; also a package one of the part numbers does not
 * name), another temperature range or tolerance class, or from another equivalence series (the 1 A LM2940 against
 * the 800 mA LM1117; LM2596 against LM2576) is not a drop-in replacement: it is held below the profile minimum.
 * The same regulator from another vendor ({@code LM7805CT}, {@code MC7805CTG}, {@code L7805CV}: same series, voltage,
 * package, grade and current class) scores like the same device. A part the decoder does not know has no readable
 * spec, so it is never a replacement for a known part (0.0); when neither part is known the result is
 * {@link UndecodedPartScore} (string similarity, capped at 0.4). Two part numbers that are the same text are the
 * same part: 1.0.</p>
 *
 * <p>Two package regexes used to disagree: {@code extractBasePart} stripped {@code CT|T|KC|KV|MP|DT} while
 * {@code extractPackageCode} also took {@code K|H|S}, and a part with a stripped suffix was boosted to at least 0.9
 * ("same base part"). Both are gone. The packaging and ordering suffixes are the documented codes of
 * {@link PackagingSuffix}, and the package is the one the ordering table names ({@code K} as TO-3 and {@code H} as
 * TO-39 appear in no document read, so they are unknown). The old boost, which made any two 78xx parts of the same
 * voltage 0.9 whatever their package, is replaced by the package gate above.</p>
 */
public class VoltageRegulatorSimilarityCalculator implements ComponentSimilarityCalculator {
    private static final Logger logger = LoggerFactory.getLogger(VoltageRegulatorSimilarityCalculator.class);
    private final ComponentTypeMetadataRegistry metadataRegistry;

    public VoltageRegulatorSimilarityCalculator() {
        this.metadataRegistry = ComponentTypeMetadataRegistry.getInstance();
    }

    @Override
    public boolean isApplicable(ComponentType type) {
        if (type == null) {
            return false;
        }
        return type == ComponentType.VOLTAGE_REGULATOR || type.name().startsWith("VOLTAGE_REGULATOR");
    }

    @Override
    public double calculateSimilarity(String mpn1, String mpn2, PatternRegistry registry) {
        if (mpn1 == null || mpn2 == null) {
            return 0.0;
        }
        logger.debug("Comparing voltage regulators: {} vs {}", mpn1, mpn2);

        // The same part number is the same part, known or not.
        if (GatedSpecScore.sameText(mpn1, mpn2)) {
            return GatedSpecScore.SAME_PART;
        }

        VoltageRegulatorPartNumberDecoder.Decoded spec1 = VoltageRegulatorPartNumberDecoder.decode(mpn1);
        VoltageRegulatorPartNumberDecoder.Decoded spec2 = VoltageRegulatorPartNumberDecoder.decode(mpn2);
        logger.trace("Spec1: {}, Spec2: {}", spec1, spec2);

        Optional<ComponentTypeMetadata> metadataOpt = metadataRegistry.getMetadata(ComponentType.VOLTAGE_REGULATOR);

        // Neither part number is in a document table (or there are no rules to score with): nothing is known
        // about the ratings, so this is a capped pattern score, never "equivalent".
        if ((spec1.isEmpty() && spec2.isEmpty()) || metadataOpt.isEmpty()) {
            // The type detector sends parts that are not regulators here (BD139 is detected as a ROHM regulator), so
            // the capped string score only applies when both part numbers carry a regulator family stem.
            if (!hasRegulatorStem(mpn1) || !hasRegulatorStem(mpn2)) {
                return 0.0;
            }
            return UndecodedPartScore.score(PackagingSuffix.base(mpn1), PackagingSuffix.base(mpn2));
        }

        ComponentTypeMetadata metadata = metadataOpt.get();
        boolean both = !spec1.isEmpty() && !spec2.isEmpty();

        // The decoder gives the core fields all or none, so with one unknown part every spec is unreadable.
        GatedSpecScore score = new GatedSpecScore(metadata.getDefaultProfile());
        score.add(metadata.getSpecConfig("regulatorType"),
                both ? new SpecValue<>(regulatorType(spec1), SpecUnit.NONE) : null,
                both ? new SpecValue<>(regulatorType(spec2), SpecUnit.NONE) : null);
        score.add(metadata.getSpecConfig("outputVoltage"),
                both ? new SpecValue<>(voltage(spec1), SpecUnit.NONE) : null,
                both ? new SpecValue<>(voltage(spec2), SpecUnit.NONE) : null);
        score.add(metadata.getSpecConfig("polarity"),
                both ? new SpecValue<>(spec1.polarity().get().name(), SpecUnit.NONE) : null,
                both ? new SpecValue<>(spec2.polarity().get().name(), SpecUnit.NONE) : null);
        // The replacement must be rated for at least the original's output current
        score.add(metadata.getSpecConfig("currentRating"),
                both ? new SpecValue<>(spec1.amps().getAsDouble() * 1000, SpecUnit.MILLIAMPS) : null,
                both ? new SpecValue<>(spec2.amps().getAsDouble() * 1000, SpecUnit.MILLIAMPS) : null);
        score.add(metadata.getSpecConfig("package"),
                both && spec1.packageName().isPresent() ? new SpecValue<>(spec1.packageName().get(), SpecUnit.NONE) : null,
                both && spec2.packageName().isPresent() ? new SpecValue<>(spec2.packageName().get(), SpecUnit.NONE) : null);

        // The metadata rules alone let non-drop-in candidates through: the package spec is MEDIUM, a current rating
        // up to 10 % low is "marginal", and nothing compares the series, temperature range or tolerance class. Such
        // a candidate is held below the profile minimum. A package one of the parts does not name (a bare LM7805) is
        // unreadable, so it is a mismatch too.
        boolean hold = false;
        if (both) {
            hold = spec2.amps().getAsDouble() < spec1.amps().getAsDouble()
                    || !spec1.series().equals(spec2.series())
                    || spec1.packageName().isEmpty() || spec2.packageName().isEmpty()
                    || !spec1.packageName().equals(spec2.packageName())
                    || differsWhenBothKnown(spec1.temperatureRange(), spec2.temperatureRange())
                    || differsWhenBothKnown(spec1.tolerance(), spec2.tolerance());
        }
        score.holdBelowMinimumIf(hold);
        double similarity = score.result();
        logger.debug("Final similarity: {}", similarity);
        return similarity;
    }

    /** The device numbers of the regulator families this library meets: 78xx/79xx, 317/337/338/350, 1117 and so on. */
    private static final java.util.regex.Pattern REGULATOR_STEM = java.util.regex.Pattern.compile(
            "(?:^|[A-Z])(?:7[89]L?\\d{2}|3(?:17|37|38|50)|1117|29(?:37|40)|25(?:76|96)|1584|2112)"
                    + "|^(?:MCP170[02]|TPS7|TLV7|LM2[0-9]{3}|AP2112|AMS1117|LD1117)");

    private static boolean hasRegulatorStem(String mpn) {
        return REGULATOR_STEM.matcher(mpn.trim().toUpperCase(java.util.Locale.ROOT)).find();
    }

    private static boolean differsWhenBothKnown(Optional<String> a, Optional<String> b) {
        return a.isPresent() && b.isPresent() && !a.get().equals(b.get());
    }

    private static String regulatorType(VoltageRegulatorPartNumberDecoder.Decoded spec) {
        return spec.topology().get() + " " + spec.kind().get();
    }

    private static String voltage(VoltageRegulatorPartNumberDecoder.Decoded spec) {
        return spec.volts().isPresent() ? String.valueOf(spec.volts().getAsDouble()) : "ADJUSTABLE";
    }
}
