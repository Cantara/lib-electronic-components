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
 * Similarity calculator for 74-series and 4000-series logic ICs.
 *
 * <p>The first argument is the original part, the second the candidate replacement. Values come from
 * {@link LogicICPartNumberDecoder}, which reads only documented numbering schemes; a value it cannot read is
 * unknown and counts as a mismatch in {@link GatedSpecScore}.</p>
 *
 * <ul>
 *   <li>function (CRITICAL): the function number with the bit width ({@code 1G}, {@code 2G}, {@code 3G}). A single
 *       gate is not the quad gate with the same number. Different function: 0.0.</li>
 *   <li>series (HIGH): 74xx or 4000.</li>
 *   <li>technology (MEDIUM, and a gate): family and special feature ({@code HC}, {@code HCT}, {@code LS},
 *       {@code AHC}, {@code LVC}, {@code LVCH}, 4000 {@code B} or {@code UB}). Different families differ in supply
 *       range and input thresholds (TI datasheets: HC 2 to 6 V with VIH 3.15 V at 4.5 V, HCT 4.5 to 5.5 V with
 *       VIH 2 V, LS 4.75 to 5.25 V bipolar, AHC 2 to 5.5 V, LVC 1.65 to 3.6 V), so a different technology keeps the
 *       score below the profile minimum, however alike the part numbers are. This includes HC against HCT: a HCT
 *       input is specified for TTL levels and a HCT part is specified only for 4.5 to 5.5 V, so neither direction
 *       is a silent swap.</li>
 *   <li>package (LOW, and a gate): the canonical package name. A different or unreadable package keeps the score
 *       below the profile minimum (DIP against SOIC is no replacement). A bare name such as {@code 74HC00} states
 *       no package and is not compared on package.</li>
 *   <li>grade: 54 (military) against 74 (commercial) differ in temperature range; held below the minimum.</li>
 *   <li>revision letter: compared between part numbers of the same manufacturer only ({@code SN74HC574} and
 *       {@code SN74HC574A} are two devices in the TI tables); held below the minimum when different.</li>
 * </ul>
 *
 * <p>Tube against tape and reel ({@code R}, {@code T}, {@code M96}, {@code R2}) and the {@code G4} and {@code E4}
 * finish codes do not change the device and are not scored. When neither part number decodes the result is
 * {@link UndecodedPartScore}, at most 0.4.</p>
 */
public class LogicICSimilarityCalculator implements ComponentSimilarityCalculator {
    private static final Logger logger = LoggerFactory.getLogger(LogicICSimilarityCalculator.class);
    private final ComponentTypeMetadataRegistry metadataRegistry;

    public LogicICSimilarityCalculator() {
        this.metadataRegistry = ComponentTypeMetadataRegistry.getInstance();
    }

    @Override
    public boolean isApplicable(ComponentType type) {
        if (type == null) {
            return false;
        }
        return type == ComponentType.IC ||
                type == ComponentType.LOGIC_IC ||
                type == ComponentType.LOGIC_IC_NEXPERIA ||
                type == ComponentType.LOGIC_IC_DIODES;
    }

    @Override
    public double calculateSimilarity(String mpn1, String mpn2, PatternRegistry registry) {
        if (mpn1 == null || mpn2 == null) return 0.0;
        mpn1 = PackagingSuffix.base(mpn1);
        mpn2 = PackagingSuffix.base(mpn2);
        logger.debug("Comparing logic ICs: {} vs {}", mpn1, mpn2);

        if (GatedSpecScore.sameText(mpn1, mpn2)) {
            return GatedSpecScore.SAME_PART;
        }

        LogicICPartNumberDecoder.Decoded original = LogicICPartNumberDecoder.decode(mpn1);
        LogicICPartNumberDecoder.Decoded candidate = LogicICPartNumberDecoder.decode(mpn2);

        Optional<ComponentTypeMetadata> metadataOpt = metadataRegistry.getMetadata(ComponentType.LOGIC_IC);
        if (metadataOpt.isEmpty() || (original.isEmpty() && candidate.isEmpty())) {
            return UndecodedPartScore.score(mpn1, mpn2);
        }
        ComponentTypeMetadata metadata = metadataOpt.get();
        GatedSpecScore score = new GatedSpecScore(metadata.getDefaultProfile());

        boolean bothDecoded = !original.isEmpty() && !candidate.isEmpty();
        score.add(metadata.getSpecConfig("function"),
                bothDecoded ? text(original.function().get()) : null,
                bothDecoded ? text(candidate.function().get()) : null);
        score.add(metadata.getSpecConfig("series"),
                bothDecoded ? text(original.series().get()) : null,
                bothDecoded ? text(candidate.series().get()) : null);
        score.add(metadata.getSpecConfig("technology"),
                bothDecoded ? text(original.technology().get()) : null,
                bothDecoded ? text(candidate.technology().get()) : null);
        boolean differentTechnology = !bothDecoded
                || !original.technology().get().equals(candidate.technology().get());
        score.holdBelowMinimumIf(differentTechnology);

        // Package: a part number that states none is not compared; an unreadable one is a mismatch
        boolean packageStated = bothDecoded
                && original.packageState() != LogicICPartNumberDecoder.PackageState.NOT_STATED
                && candidate.packageState() != LogicICPartNumberDecoder.PackageState.NOT_STATED;
        boolean packageKnown = packageStated
                && original.packageState() == LogicICPartNumberDecoder.PackageState.KNOWN
                && candidate.packageState() == LogicICPartNumberDecoder.PackageState.KNOWN;
        boolean unreadablePackage = bothDecoded
                && (original.packageState() == LogicICPartNumberDecoder.PackageState.UNREADABLE
                || candidate.packageState() == LogicICPartNumberDecoder.PackageState.UNREADABLE);
        if (packageStated || unreadablePackage) {
            score.add(metadata.getSpecConfig("package"),
                    packageKnown ? text(original.packageName().get()) : null,
                    packageKnown ? text(candidate.packageName().get()) : null);
            score.holdBelowMinimumIf(!packageKnown
                    || !original.packageName().get().equals(candidate.packageName().get()));
        }

        if (bothDecoded) {
            score.holdBelowMinimumIf(original.grade().isPresent() && candidate.grade().isPresent()
                    && !original.grade().get().equals(candidate.grade().get()));
            score.holdBelowMinimumIf(original.maker().equals(candidate.maker())
                    && !original.revision().equals(candidate.revision()));
        }

        double similarity = score.result();
        logger.debug("Logic IC similarity: {}", similarity);
        return similarity;
    }

    private static SpecValue<String> text(String value) {
        return new SpecValue<>(value, SpecUnit.NONE);
    }
}
