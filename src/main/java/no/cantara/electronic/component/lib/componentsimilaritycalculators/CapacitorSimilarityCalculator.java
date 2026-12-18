package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.PatternRegistry;
import no.cantara.electronic.component.lib.similarity.config.*;
import no.cantara.electronic.component.lib.specs.base.SpecUnit;
import no.cantara.electronic.component.lib.specs.base.SpecValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * Metadata-driven similarity calculator for capacitors.
 * Uses ComponentTypeMetadata to determine critical specs, tolerance rules, and importance weights.
 */
public class CapacitorSimilarityCalculator implements ComponentSimilarityCalculator {
    private static final Logger logger = LoggerFactory.getLogger(CapacitorSimilarityCalculator.class);
    private final ComponentTypeMetadataRegistry metadataRegistry;

    public CapacitorSimilarityCalculator() {
        this.metadataRegistry = ComponentTypeMetadataRegistry.getInstance();
    }

    @Override
    public boolean isApplicable(ComponentType type) {
        if (type == null) {
            return false;
        }
        return type == ComponentType.CAPACITOR ||
                type == ComponentType.CAPACITOR_CERAMIC_MURATA ||
                type == ComponentType.CAPACITOR_CERAMIC_KEMET ||
                type.name().startsWith("CAPACITOR_");
    }

    @Override
    public double calculateSimilarity(String mpn1, String mpn2, PatternRegistry patternRegistry) {
        if (mpn1 == null || mpn2 == null || patternRegistry == null) {
            return 0.0;
        }

        logger.debug("Comparing capacitors: {} and {}", mpn1, mpn2);

        // Get metadata for capacitor type
        Optional<ComponentTypeMetadata> metadataOpt = metadataRegistry.getMetadata(ComponentType.CAPACITOR);
        if (metadataOpt.isEmpty()) {
            logger.warn("No metadata found for CAPACITOR type, falling back to legacy scoring");
            return calculateLegacySimilarity(mpn1, mpn2);
        }

        ComponentTypeMetadata metadata = metadataOpt.get();
        SimilarityProfile profile = metadata.getDefaultProfile();

        // Extract specs for both MPNs
        String size1 = extractPackageSize(mpn1);
        String size2 = extractPackageSize(mpn2);
        CapacitorPartNumberDecoder.Decoded spec1 = CapacitorPartNumberDecoder.decode(mpn1);
        CapacitorPartNumberDecoder.Decoded spec2 = CapacitorPartNumberDecoder.decode(mpn2);

        logger.trace("Size1: {}, Size2: {}", size1, size2);
        logger.trace("Spec1: {}, Spec2: {}", spec1, spec2);

        double totalScore = 0.0;
        double maxPossibleScore = 0.0;

        // 1. Package comparison (HIGH importance)
        ComponentTypeMetadata.SpecConfig packageConfig = metadata.getSpecConfig("package");
        if (packageConfig != null && size1 != null && size2 != null) {
            ToleranceRule packageRule = packageConfig.getToleranceRule();
            SpecValue<String> origPackage = new SpecValue<>(size1, SpecUnit.NONE);
            SpecValue<String> candPackage = new SpecValue<>(size2, SpecUnit.NONE);

            double packageScore = packageRule.compare(origPackage, candPackage);
            double packageWeight = profile.getEffectiveWeight(packageConfig.getImportance());

            logger.trace("Package score: {}, weight: {}", packageScore, packageWeight);
            totalScore += packageScore * packageWeight;
            maxPossibleScore += packageWeight;
        }

        // A critical spec that cannot be read from either part number counts as a mismatch, not as a match

        // 2. Capacitance value comparison (CRITICAL importance)
        ComponentTypeMetadata.SpecConfig capacitanceConfig = metadata.getSpecConfig("capacitance");
        if (capacitanceConfig != null) {
            double weight = profile.getEffectiveWeight(capacitanceConfig.getImportance());
            if (spec1.farads().isPresent() && spec2.farads().isPresent()) {
                double score = capacitanceConfig.getToleranceRule().compare(
                        new SpecValue<>(spec1.farads().getAsDouble(), SpecUnit.FARADS),
                        new SpecValue<>(spec2.farads().getAsDouble(), SpecUnit.FARADS));
                logger.trace("Capacitance score: {}, weight: {}", score, weight);
                totalScore += score * weight;
            }
            maxPossibleScore += weight;
        }

        // 3. Voltage comparison (CRITICAL importance): the replacement must have at least the original's rating
        ComponentTypeMetadata.SpecConfig voltageConfig = metadata.getSpecConfig("voltage");
        if (voltageConfig != null) {
            double weight = profile.getEffectiveWeight(voltageConfig.getImportance());
            if (spec1.volts().isPresent() && spec2.volts().isPresent()) {
                double score = voltageConfig.getToleranceRule().compare(
                        new SpecValue<>(spec1.volts().getAsDouble(), SpecUnit.VOLTS),
                        new SpecValue<>(spec2.volts().getAsDouble(), SpecUnit.VOLTS));
                logger.trace("Voltage score: {}, weight: {}", score, weight);
                totalScore += score * weight;
            }
            maxPossibleScore += weight;
        }

        // 4. Dielectric comparison (CRITICAL importance)
        ComponentTypeMetadata.SpecConfig dielectricConfig = metadata.getSpecConfig("dielectric");
        if (dielectricConfig != null) {
            double weight = profile.getEffectiveWeight(dielectricConfig.getImportance());
            if (spec1.dielectric().isPresent() && spec2.dielectric().isPresent()) {
                double score = dielectricConfig.getToleranceRule().compare(
                        new SpecValue<>(spec1.dielectric().get(), SpecUnit.NONE),
                        new SpecValue<>(spec2.dielectric().get(), SpecUnit.NONE));
                logger.trace("Dielectric score: {}, weight: {}", score, weight);
                totalScore += score * weight;
            }
            maxPossibleScore += weight;
        }

        // Normalize to [0.0, 1.0]
        double normalizedSimilarity = maxPossibleScore > 0 ? totalScore / maxPossibleScore : 0.0;

        logger.debug("Total score: {}, Max possible: {}, Normalized similarity: {}",
                     totalScore, maxPossibleScore, normalizedSimilarity);

        return normalizedSimilarity;
    }

    /**
     * Legacy similarity calculation for backward compatibility if metadata unavailable.
     */
    private double calculateLegacySimilarity(String mpn1, String mpn2) {
        String size1 = extractPackageSize(mpn1);
        String size2 = extractPackageSize(mpn2);
        CapacitorPartNumberDecoder.Decoded spec1 = CapacitorPartNumberDecoder.decode(mpn1);
        CapacitorPartNumberDecoder.Decoded spec2 = CapacitorPartNumberDecoder.decode(mpn2);

        double similarity = 0.0;

        // Same package size
        if (size1 != null && size2 != null && size1.equals(size2)) {
            similarity += 0.3;
        }

        // Same capacitance value
        if (spec1.farads().isPresent() && spec2.farads().isPresent()
                && Math.abs(spec1.farads().getAsDouble() - spec2.farads().getAsDouble())
                   <= 1e-9 * spec1.farads().getAsDouble()) {
            similarity += 0.4;
        }

        // Compatible voltage rating: higher rating than the original is acceptable
        if (spec1.volts().isPresent() && spec2.volts().isPresent()
                && spec2.volts().getAsDouble() >= spec1.volts().getAsDouble()) {
            similarity += 0.2;
        }

        return similarity;
    }

    private String extractPackageSize(String mpn) {
        // Murata GRM format (e.g., GRM188)
        if (mpn.startsWith("GRM")) {
            // 188 -> 0603
            if (mpn.contains("188")) return "0603";
            if (mpn.contains("216")) return "0805";
            if (mpn.contains("316")) return "1206";
        }

        // KEMET format (e.g., C0603)
        if (mpn.contains("0603")) return "0603";
        if (mpn.contains("0805")) return "0805";
        if (mpn.contains("1206")) return "1206";

        return null;
    }
}
