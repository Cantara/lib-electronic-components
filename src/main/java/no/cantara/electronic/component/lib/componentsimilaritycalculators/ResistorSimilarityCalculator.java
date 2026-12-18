package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.PatternRegistry;
import no.cantara.electronic.component.lib.similarity.config.*;
import no.cantara.electronic.component.lib.specs.base.SpecUnit;
import no.cantara.electronic.component.lib.specs.base.SpecValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.OptionalDouble;

/**
 * Metadata-driven similarity calculator for resistors.
 * Uses ComponentTypeMetadata to determine critical specs, tolerance rules, and importance weights.
 */
public class ResistorSimilarityCalculator implements ComponentSimilarityCalculator {
    private static final Logger logger = LoggerFactory.getLogger(ResistorSimilarityCalculator.class);
    private final ComponentTypeMetadataRegistry metadataRegistry;

    public ResistorSimilarityCalculator() {
        this.metadataRegistry = ComponentTypeMetadataRegistry.getInstance();
    }

    @Override
    public boolean isApplicable(ComponentType type) {
        if (type == null) {
            return false;
        }
        return type == ComponentType.RESISTOR ||
                type == ComponentType.RESISTOR_CHIP_VISHAY ||
                type == ComponentType.RESISTOR_CHIP_YAGEO ||
                type.name().startsWith("RESISTOR_");
    }

    @Override
    public double calculateSimilarity(String mpn1, String mpn2, PatternRegistry patternRegistry) {
        if (mpn1 == null || mpn2 == null || patternRegistry == null) {
            return 0.0;
        }

        logger.debug("Comparing resistors: {} and {}", mpn1, mpn2);

        // Get metadata for resistor type
        Optional<ComponentTypeMetadata> metadataOpt = metadataRegistry.getMetadata(ComponentType.RESISTOR);
        if (metadataOpt.isEmpty()) {
            logger.warn("No metadata found for RESISTOR type, falling back to legacy scoring");
            return calculateLegacySimilarity(mpn1, mpn2);
        }

        ComponentTypeMetadata metadata = metadataOpt.get();
        SimilarityProfile profile = metadata.getDefaultProfile();

        // Extract specs for both MPNs
        String size1 = extractPackageSize(mpn1);
        String size2 = extractPackageSize(mpn2);
        OptionalDouble ohms1 = ResistorValueExtractor.ohms(mpn1);
        OptionalDouble ohms2 = ResistorValueExtractor.ohms(mpn2);

        logger.trace("Size1: {}, Size2: {}", size1, size2);
        logger.trace("Ohms1: {}, Ohms2: {}", ohms1, ohms2);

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

        // 2. Resistance value comparison (CRITICAL importance)
        ComponentTypeMetadata.SpecConfig resistanceConfig = metadata.getSpecConfig("resistance");
        if (resistanceConfig != null) {
            ToleranceRule resistanceRule = resistanceConfig.getToleranceRule();
            double resistanceWeight = profile.getEffectiveWeight(resistanceConfig.getImportance());

            if (ohms1.isPresent() && ohms2.isPresent()) {
                SpecValue<Double> origResistance = new SpecValue<>(ohms1.getAsDouble(), SpecUnit.OHMS);
                SpecValue<Double> candResistance = new SpecValue<>(ohms2.getAsDouble(), SpecUnit.OHMS);

                double resistanceScore = resistanceRule.compare(origResistance, candResistance);
                logger.trace("Resistance score: {}, weight: {}", resistanceScore, resistanceWeight);
                totalScore += resistanceScore * resistanceWeight;
            } else {
                // A value that cannot be read is not evidence of a match: it counts as a mismatch
                logger.trace("Resistance not readable from {} or {}", mpn1, mpn2);
            }
            maxPossibleScore += resistanceWeight;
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
        OptionalDouble ohms1 = ResistorValueExtractor.ohms(mpn1);
        OptionalDouble ohms2 = ResistorValueExtractor.ohms(mpn2);

        double similarity = 0.0;

        // Same package size
        if (size1 != null && size2 != null && size1.equals(size2)) {
            similarity += 0.3;
        }

        // Same resistance value
        if (ohms1.isPresent() && ohms2.isPresent()
                && Double.compare(ohms1.getAsDouble(), ohms2.getAsDouble()) == 0) {
            similarity += 0.5;
        }

        return similarity;
    }

    private String extractPackageSize(String mpn) {
        // Common chip resistor sizes
        if (mpn.contains("0603")) return "0603";
        if (mpn.contains("0805")) return "0805";
        if (mpn.contains("1206")) return "1206";
        if (mpn.contains("2512")) return "2512";

        // For Vishay CRCW format
        if (mpn.startsWith("CRCW")) {
            try {
                return mpn.substring(4, 8);
            } catch (IndexOutOfBoundsException e) {
                return null;
            }
        }

        // For Yageo RC format
        if (mpn.startsWith("RC")) {
            String[] parts = mpn.split("-");
            if (parts.length > 0 && parts[0].length() > 2) {
                return parts[0].substring(2);
            }
        }

        return null;
    }
}
