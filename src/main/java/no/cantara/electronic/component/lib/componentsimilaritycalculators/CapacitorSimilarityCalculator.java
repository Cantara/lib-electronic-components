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

        // The same part number after documented packaging suffixes is the same part. The decoder still reads the
        // full strings, because several vendors put the packaging code inside the number it decodes (Samsung CL,
        // Kyocera AVX MLCC, Vishay 293D).
        if (GatedSpecScore.sameText(PackagingSuffix.base(mpn1), PackagingSuffix.base(mpn2))) {
            return GatedSpecScore.SAME_PART;
        }

        // Get metadata for capacitor type
        Optional<ComponentTypeMetadata> metadataOpt = metadataRegistry.getMetadata(ComponentType.CAPACITOR);
        if (metadataOpt.isEmpty()) {
            logger.warn("No metadata found for CAPACITOR type, falling back to legacy scoring");
            return calculateLegacySimilarity(mpn1, mpn2);
        }

        ComponentTypeMetadata metadata = metadataOpt.get();
        SimilarityProfile profile = metadata.getDefaultProfile();

        // Extract specs for both MPNs
        CapacitorPartNumberDecoder.Decoded spec1 = CapacitorPartNumberDecoder.decode(mpn1);
        CapacitorPartNumberDecoder.Decoded spec2 = CapacitorPartNumberDecoder.decode(mpn2);

        logger.trace("Spec1: {}, Spec2: {}", spec1, spec2);

        // Neither part number is in a format we decode: nothing is known about the values
        if (spec1.isEmpty() && spec2.isEmpty()) {
            return UndecodedPartScore.score(mpn1, mpn2);
        }

        // Both values are read exactly from the numbering documents, so two different values are two different
        // parts: the 5 % tolerance rule of the metadata, meant for measured values, must not make 22 pF and 24 pF
        // the same part (same guard as the resistor calculator).
        if (spec1.farads().isPresent() && spec2.farads().isPresent()
                && Math.abs(spec1.farads().getAsDouble() - spec2.farads().getAsDouble())
                   > 1e-9 * Math.max(Math.abs(spec1.farads().getAsDouble()), Math.abs(spec2.farads().getAsDouble()))) {
            return 0.0;
        }

        boolean sizes = spec1.size().isPresent() && spec2.size().isPresent();
        boolean farads = spec1.farads().isPresent() && spec2.farads().isPresent();
        boolean volts = spec1.volts().isPresent() && spec2.volts().isPresent();
        boolean dielectrics = spec1.dielectric().isPresent() && spec2.dielectric().isPresent();

        GatedSpecScore score = new GatedSpecScore(profile);
        score.add(metadata.getSpecConfig("package"),
                sizes ? new SpecValue<>(spec1.size().get(), SpecUnit.NONE) : null,
                sizes ? new SpecValue<>(spec2.size().get(), SpecUnit.NONE) : null);
        score.add(metadata.getSpecConfig("capacitance"),
                farads ? new SpecValue<>(spec1.farads().getAsDouble(), SpecUnit.FARADS) : null,
                farads ? new SpecValue<>(spec2.farads().getAsDouble(), SpecUnit.FARADS) : null);
        // The replacement (second argument) must be rated for at least the original's voltage
        score.add(metadata.getSpecConfig("voltage"),
                volts ? new SpecValue<>(spec1.volts().getAsDouble(), SpecUnit.VOLTS) : null,
                volts ? new SpecValue<>(spec2.volts().getAsDouble(), SpecUnit.VOLTS) : null);
        // A rating below the original's is not a replacement, however small the gap (the metadata rule would
        // let up to 10 % low through as marginal).
        score.holdBelowMinimumIf(volts && spec2.volts().getAsDouble() < spec1.volts().getAsDouble());
        score.add(metadata.getSpecConfig("dielectric"),
                dielectrics ? new SpecValue<>(spec1.dielectric().get(), SpecUnit.NONE) : null,
                dielectrics ? new SpecValue<>(spec2.dielectric().get(), SpecUnit.NONE) : null);

        // Tolerance: the replacement (second argument) must be as tight or tighter. Scored only when at least one
        // part reads one; if only one does, the other is unreadable and that is a mismatch.
        if (spec1.tolerancePercent().isPresent() || spec2.tolerancePercent().isPresent()) {
            boolean tolerances = spec1.tolerancePercent().isPresent() && spec2.tolerancePercent().isPresent();
            score.add(metadata.getSpecConfig("tolerance"),
                    tolerances ? new SpecValue<>(spec1.tolerancePercent().getAsDouble(), SpecUnit.PERCENTAGE) : null,
                    tolerances ? new SpecValue<>(spec2.tolerancePercent().getAsDouble(), SpecUnit.PERCENTAGE) : null);
        }

        double similarity = score.result();
        logger.debug("Capacitor similarity: {}", similarity);
        return similarity;
    }

    /**
     * Legacy similarity calculation for backward compatibility if metadata unavailable.
     */
    private double calculateLegacySimilarity(String mpn1, String mpn2) {
        CapacitorPartNumberDecoder.Decoded spec1 = CapacitorPartNumberDecoder.decode(mpn1);
        CapacitorPartNumberDecoder.Decoded spec2 = CapacitorPartNumberDecoder.decode(mpn2);

        double similarity = 0.0;

        // Same package size
        if (spec1.size().isPresent() && spec1.size().equals(spec2.size())) {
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
}
