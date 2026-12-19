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
 * Similarity calculator for serial memory devices (EEPROM, NOR flash).
 *
 * <p>The first argument is the original part, the second the candidate replacement. Values come from
 * {@link MemoryPartNumberDecoder}, which reads only documented numbering schemes; a value it cannot read is
 * unknown and counts as a mismatch in {@link GatedSpecScore}.</p>
 *
 * <ul>
 *   <li>type (CRITICAL): EEPROM or NOR flash, must be equal.</li>
 *   <li>capacity (CRITICAL): must be equal. A larger part is not accepted as a replacement: addressing, page size
 *       and device ID change with the density.</li>
 *   <li>interface (CRITICAL): the bus, and for I2C the address pins the device decodes, for Microwire the word
 *       size and pinout. Must be equal.</li>
 *   <li>voltage (HIGH): the candidate's supply range must cover the original's. For an EEPROM the candidate's
 *       write page must also be at least as large as the original's; for flash the device series and factory
 *       option (device ID, QE default) must be the same. A mismatch or an unknown keeps the score below the
 *       profile minimum.</li>
 *   <li>package (MEDIUM): must be equal.</li>
 * </ul>
 *
 * <p>Speed (clock rate) and temperature grade are not scored. When neither part number decodes the result is
 * {@link UndecodedPartScore}, at most 0.4.</p>
 */
public class MemorySimilarityCalculator implements ComponentSimilarityCalculator {
    private static final Logger logger = LoggerFactory.getLogger(MemorySimilarityCalculator.class);
    private final ComponentTypeMetadataRegistry metadataRegistry;

    public MemorySimilarityCalculator() {
        this.metadataRegistry = ComponentTypeMetadataRegistry.getInstance();
    }

    @Override
    public boolean isApplicable(ComponentType type) {
        if (type == null) return true;  // Handle unrecognized memory devices
        return type == ComponentType.MEMORY ||
                type.name().startsWith("MEMORY_") ||
                type.getBaseType() == ComponentType.MEMORY;
    }

    @Override
    public double calculateSimilarity(String mpn1, String mpn2, PatternRegistry patternRegistry) {
        if (mpn1 == null || mpn2 == null) return 0.0;
        mpn1 = PackagingSuffix.base(mpn1);
        mpn2 = PackagingSuffix.base(mpn2);

        logger.debug("Comparing memory devices: {} vs {}", mpn1, mpn2);

        // The same part number is the same part, whether or not it can be decoded
        if (GatedSpecScore.sameText(mpn1, mpn2)) {
            return GatedSpecScore.SAME_PART;
        }

        MemoryPartNumberDecoder.Decoded original = MemoryPartNumberDecoder.decode(mpn1);
        MemoryPartNumberDecoder.Decoded candidate = MemoryPartNumberDecoder.decode(mpn2);
        logger.trace("Original: {}, candidate: {}", original, candidate);

        Optional<ComponentTypeMetadata> metadataOpt = metadataRegistry.getMetadata(ComponentType.MEMORY);

        // Neither part number is in a format we decode: nothing is known about the values
        if (metadataOpt.isEmpty() || (original.isEmpty() && candidate.isEmpty())) {
            return UndecodedPartScore.score(mpn1, mpn2);
        }
        ComponentTypeMetadata metadata = metadataOpt.get();

        boolean types = original.type().isPresent() && candidate.type().isPresent();
        boolean capacities = original.bits().isPresent() && candidate.bits().isPresent();
        boolean buses = original.bus().isPresent() && candidate.bus().isPresent();
        boolean packages = original.packageName().isPresent() && candidate.packageName().isPresent();
        Boolean supply = supplyAndConfigurationCompatible(original, candidate);

        GatedSpecScore score = new GatedSpecScore(metadata.getDefaultProfile());
        score.add(metadata.getSpecConfig("type"),
                types ? text(original.type().get()) : null,
                types ? text(candidate.type().get()) : null);
        // Capacity must be equal. It is passed as text so that the registry's rule for this spec (minimum
        // required) compares for equality and does not accept a larger part.
        score.add(metadata.getSpecConfig("capacity"),
                capacities ? text(original.bits().getAsLong() + " bit") : null,
                capacities ? text(candidate.bits().getAsLong() + " bit") : null);
        score.add(metadata.getSpecConfig("interface"),
                buses ? text(original.bus().get()) : null,
                buses ? text(candidate.bus().get()) : null);
        // The rule for this spec is an exact match, so the outcome of the direction-aware check is passed
        score.add(metadata.getSpecConfig("voltage"),
                supply != null ? text("covered") : null,
                supply != null ? text(supply ? "covered" : "not covered") : null);
        score.add(metadata.getSpecConfig("package"),
                packages ? text(original.packageName().get()) : null,
                packages ? text(candidate.packageName().get()) : null);

        double similarity = score.result();
        logger.debug("Memory similarity: {}", similarity);
        return similarity;
    }

    private static SpecValue<String> text(String value) {
        return new SpecValue<>(value, SpecUnit.NONE);
    }

    /**
     * True when the candidate works at every supply voltage the original does and looks the same to the software
     * that writes it; false when it does not; null when one of the values is unknown.
     */
    private static Boolean supplyAndConfigurationCompatible(MemoryPartNumberDecoder.Decoded original,
                                                            MemoryPartNumberDecoder.Decoded candidate) {
        if (original.minVolts().isEmpty() || original.maxVolts().isEmpty()
                || candidate.minVolts().isEmpty() || candidate.maxVolts().isEmpty()) {
            return null;
        }
        boolean covered = candidate.minVolts().getAsDouble() <= original.minVolts().getAsDouble()
                && candidate.maxVolts().getAsDouble() >= original.maxVolts().getAsDouble();
        if (original.pageBytes().isPresent() && candidate.pageBytes().isPresent()) {
            // EEPROM: writes sized for the original's page must fit in the candidate's page
            return covered && candidate.pageBytes().getAsInt() >= original.pageBytes().getAsInt();
        }
        if (original.identity().isPresent() && candidate.identity().isPresent()) {
            // Flash: same series and factory option
            return covered && original.identity().get().equals(candidate.identity().get());
        }
        if (original.pageBytes().isPresent() != candidate.pageBytes().isPresent()) {
            return false;   // an EEPROM against a flash device
        }
        return null;
    }
}
