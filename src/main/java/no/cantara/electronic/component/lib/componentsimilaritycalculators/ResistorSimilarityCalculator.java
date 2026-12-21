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

        // The same part number after documented packaging suffixes is the same part. The decoder still reads the
        // full strings, because several vendors put the packaging code inside the number it decodes.
        if (GatedSpecScore.sameText(PackagingSuffix.base(mpn1), PackagingSuffix.base(mpn2))) {
            return GatedSpecScore.SAME_PART;
        }

        // Get metadata for resistor type
        Optional<ComponentTypeMetadata> metadataOpt = metadataRegistry.getMetadata(ComponentType.RESISTOR);
        if (metadataOpt.isEmpty()) {
            logger.warn("No metadata found for RESISTOR type, falling back to legacy scoring");
            return calculateLegacySimilarity(mpn1, mpn2);
        }

        ComponentTypeMetadata metadata = metadataOpt.get();
        SimilarityProfile profile = metadata.getDefaultProfile();

        // Extract specs for both MPNs
        Optional<String> size1 = ResistorValueExtractor.caseSize(mpn1);
        Optional<String> size2 = ResistorValueExtractor.caseSize(mpn2);
        OptionalDouble ohms1 = ResistorValueExtractor.ohms(mpn1);
        OptionalDouble ohms2 = ResistorValueExtractor.ohms(mpn2);

        logger.trace("Size1: {}, Size2: {}", size1, size2);
        logger.trace("Ohms1: {}, Ohms2: {}", ohms1, ohms2);

        // Neither part number is in a format we decode: nothing is known about the values
        if (ohms1.isEmpty() && ohms2.isEmpty() && size1.isEmpty() && size2.isEmpty()) {
            return UndecodedPartScore.score(mpn1, mpn2);
        }

        // Both values are read exactly from the numbering documents (3 or 4 significant digits and a multiplier),
        // so two different values are two different parts: the 1 % tolerance rule of the metadata, meant for
        // measured values, must not make 51.1 ohm and 51.2 ohm (Vishay MRS16, doc 28724) the same part.
        if (ohms1.isPresent() && ohms2.isPresent()
                && Math.abs(ohms1.getAsDouble() - ohms2.getAsDouble()) > 1e-9 * Math.max(Math.abs(ohms1.getAsDouble()), Math.abs(ohms2.getAsDouble()))) {
            return 0.0;
        }

        // Termination (Vishay PTN: B Sn/Pb solder, G gold, S matte tin): a different or unreadable termination is a
        // different part. Scored only when at least one part reads one.
        Optional<String> term1 = ResistorValueExtractor.terminationCode(mpn1);
        Optional<String> term2 = ResistorValueExtractor.terminationCode(mpn2);
        if ((term1.isPresent() || term2.isPresent()) && !term1.equals(term2)) {
            return 0.0;
        }

        GatedSpecScore score = new GatedSpecScore(profile);
        score.add(metadata.getSpecConfig("package"),
                size1.isPresent() && size2.isPresent() ? new SpecValue<>(size1.get(), SpecUnit.NONE) : null,
                size1.isPresent() && size2.isPresent() ? new SpecValue<>(size2.get(), SpecUnit.NONE) : null);
        score.add(metadata.getSpecConfig("resistance"),
                ohms1.isPresent() && ohms2.isPresent() ? new SpecValue<>(ohms1.getAsDouble(), SpecUnit.OHMS) : null,
                ohms1.isPresent() && ohms2.isPresent() ? new SpecValue<>(ohms2.getAsDouble(), SpecUnit.OHMS) : null);

        // Tolerance: the replacement (second argument) must be as tight or tighter. Scored only when at least one
        // part reads one; if only one does, the other is unreadable and that is a mismatch (critical: 0.0).
        OptionalDouble tol1 = ResistorValueExtractor.tolerancePercent(mpn1);
        OptionalDouble tol2 = ResistorValueExtractor.tolerancePercent(mpn2);
        if (tol1.isPresent() || tol2.isPresent()) {
            boolean both = tol1.isPresent() && tol2.isPresent();
            score.add(metadata.getSpecConfig("tolerance"),
                    both ? new SpecValue<>(tol1.getAsDouble(), SpecUnit.PERCENTAGE) : null,
                    both ? new SpecValue<>(tol2.getAsDouble(), SpecUnit.PERCENTAGE) : null);
        }

        // Temperature coefficient: only the vendors whose document lists a TCR code read one. Scored when both parts
        // read it (a part with no TCR code is a plain spec gap, not a mismatch). The replacement must not have a
        // larger coefficient than the original: a looser one is held below the acceptance threshold.
        OptionalDouble tcr1 = ResistorValueExtractor.tcrPpm(mpn1);
        OptionalDouble tcr2 = ResistorValueExtractor.tcrPpm(mpn2);
        if (tcr1.isPresent() && tcr2.isPresent()) {
            score.add(metadata.getSpecConfig("temperatureCoefficient"),
                    new SpecValue<>(tcr1.getAsDouble(), SpecUnit.PPM),
                    new SpecValue<>(tcr2.getAsDouble(), SpecUnit.PPM));
            score.holdBelowMinimumIf(tcr2.getAsDouble() > tcr1.getAsDouble());
        }

        // An automotive grade (AEC-Q200) original is not replaced by a part that is not read as automotive grade
        score.holdBelowMinimumIf(ResistorValueExtractor.automotiveGrade(mpn1) && !ResistorValueExtractor.automotiveGrade(mpn2));

        double similarity = score.result();
        logger.debug("Resistor similarity: {}", similarity);
        return similarity;
    }

    /**
     * Legacy similarity calculation for backward compatibility if metadata unavailable.
     */
    private double calculateLegacySimilarity(String mpn1, String mpn2) {
        Optional<String> size1 = ResistorValueExtractor.caseSize(mpn1);
        Optional<String> size2 = ResistorValueExtractor.caseSize(mpn2);
        OptionalDouble ohms1 = ResistorValueExtractor.ohms(mpn1);
        OptionalDouble ohms2 = ResistorValueExtractor.ohms(mpn2);

        double similarity = 0.0;

        // Same package size
        if (size1.isPresent() && size2.isPresent() && size1.equals(size2)) {
            similarity += 0.3;
        }

        // Same resistance value
        if (ohms1.isPresent() && ohms2.isPresent()
                && Double.compare(ohms1.getAsDouble(), ohms2.getAsDouble()) == 0) {
            similarity += 0.5;
        }

        return similarity;
    }
}
