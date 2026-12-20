package no.cantara.electronic.component.lib.similarity.config;

import no.cantara.electronic.component.lib.ComponentType;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Registry of component type metadata definitions.
 *
 * Provides centralized access to metadata for component types, defining:
 * - Which specifications are important for similarity matching
 * - How to compare specification values (tolerance rules)
 * - Default similarity profiles
 *
 * Metadata is defined for the most common component types. For types without
 * specific metadata, a generic fallback is used.
 *
 * Thread-safe singleton implementation.
 */
public class ComponentTypeMetadataRegistry {

    private static final ComponentTypeMetadataRegistry INSTANCE = new ComponentTypeMetadataRegistry();

    private final Map<ComponentType, ComponentTypeMetadata> metadataMap = new HashMap<>();

    private ComponentTypeMetadataRegistry() {
        // Initialize metadata for top component types
        registerResistorMetadata();
        registerCapacitorMetadata();
        registerMosfetMetadata();
        registerTransistorMetadata();
        registerDiodeMetadata();
        registerOpAmpMetadata();
        registerMicrocontrollerMetadata();
        registerMemoryMetadata();
        registerLedMetadata();
        registerConnectorMetadata();
        registerVoltageRegulatorMetadata();
        registerLogicICMetadata();
        registerSensorMetadata();
    }

    /**
     * Get the singleton instance.
     */
    public static ComponentTypeMetadataRegistry getInstance() {
        return INSTANCE;
    }

    /**
     * Get metadata for a component type.
     * Returns empty if no specific metadata is registered.
     *
     * @param type The component type
     * @return Optional containing metadata if registered
     */
    public Optional<ComponentTypeMetadata> getMetadata(ComponentType type) {
        if (type == null) return Optional.empty();

        // Try exact match first
        ComponentTypeMetadata metadata = metadataMap.get(type);
        if (metadata != null) {
            return Optional.of(metadata);
        }

        // Try base type if this is a manufacturer-specific type
        ComponentType baseType = type.getBaseType();
        if (baseType != type) {
            metadata = metadataMap.get(baseType);
            if (metadata != null) {
                return Optional.of(metadata);
            }
        }

        return Optional.empty();
    }

    /**
     * Register metadata for a component type.
     * Used internally and for testing/extension.
     *
     * @param metadata The metadata to register
     */
    public void register(ComponentTypeMetadata metadata) {
        if (metadata != null) {
            metadataMap.put(metadata.getComponentType(), metadata);
        }
    }

    // ========================================================================
    // Metadata Definitions for Top 10 Component Types
    // ========================================================================

    private void registerResistorMetadata() {
        ComponentTypeMetadata metadata = ComponentTypeMetadata.builder(ComponentType.RESISTOR)
                .addSpec("resistance", SpecImportance.CRITICAL, ToleranceRule.percentageTolerance(1.0))
                // directional: the replacement (second argument) must be as tight or tighter (lower percent)
                .addSpec("tolerance", SpecImportance.CRITICAL, ToleranceRule.maximumAllowed(1.0))
                .addSpec("package", SpecImportance.HIGH, ToleranceRule.exactMatch())
                .addSpec("powerRating", SpecImportance.MEDIUM, ToleranceRule.minimumRequired())
                .addSpec("temperatureCoefficient", SpecImportance.LOW, ToleranceRule.percentageTolerance(20.0))
                .addSpec("composition", SpecImportance.LOW, ToleranceRule.exactMatch())
                .defaultProfile(SimilarityProfile.REPLACEMENT)
                .build();

        register(metadata);
    }

    private void registerCapacitorMetadata() {
        ComponentTypeMetadata metadata = ComponentTypeMetadata.builder(ComponentType.CAPACITOR)
                .addSpec("capacitance", SpecImportance.CRITICAL, ToleranceRule.percentageTolerance(5.0))
                .addSpec("voltage", SpecImportance.CRITICAL, ToleranceRule.minimumRequired())
                .addSpec("dielectric", SpecImportance.CRITICAL, ToleranceRule.exactMatch())
                .addSpec("package", SpecImportance.HIGH, ToleranceRule.exactMatch())
                // HIGH: a looser tolerance keeps the part below the profile minimum without making it a zero
                // (a decoupling capacitor tolerates 20 % where a filter or timing capacitor does not)
                .addSpec("tolerance", SpecImportance.HIGH, ToleranceRule.maximumAllowed(1.0))
                .addSpec("temperatureCharacteristic", SpecImportance.MEDIUM, ToleranceRule.exactMatch())
                .addSpec("esr", SpecImportance.LOW, ToleranceRule.maximumAllowed(1.5))
                .defaultProfile(SimilarityProfile.REPLACEMENT)
                .build();

        register(metadata);
    }

    private void registerMosfetMetadata() {
        ComponentTypeMetadata metadata = ComponentTypeMetadata.builder(ComponentType.MOSFET)
                .addSpec("voltageRating", SpecImportance.CRITICAL, ToleranceRule.minimumRequired())
                .addSpec("currentRating", SpecImportance.CRITICAL, ToleranceRule.minimumRequired())
                .addSpec("channel", SpecImportance.CRITICAL, ToleranceRule.exactMatch()) // N vs P
                .addSpec("rdsOn", SpecImportance.HIGH, ToleranceRule.maximumAllowed(1.2))
                .addSpec("package", SpecImportance.MEDIUM, ToleranceRule.exactMatch())
                .addSpec("gateCharge", SpecImportance.LOW, ToleranceRule.percentageTolerance(30.0))
                .addSpec("threshold", SpecImportance.LOW, ToleranceRule.rangeTolerance(0.8, 1.2))
                .defaultProfile(SimilarityProfile.REPLACEMENT)
                .build();

        register(metadata);
    }

    private void registerTransistorMetadata() {
        ComponentTypeMetadata metadata = ComponentTypeMetadata.builder(ComponentType.TRANSISTOR)
                .addSpec("polarity", SpecImportance.CRITICAL, ToleranceRule.exactMatch()) // NPN vs PNP
                .addSpec("voltageRating", SpecImportance.CRITICAL, ToleranceRule.minimumRequired())
                .addSpec("currentRating", SpecImportance.CRITICAL, ToleranceRule.minimumRequired())
                .addSpec("package", SpecImportance.HIGH, ToleranceRule.exactMatch())
                .addSpec("hfe", SpecImportance.MEDIUM, ToleranceRule.rangeTolerance(0.7, 1.5))
                .addSpec("powerRating", SpecImportance.MEDIUM, ToleranceRule.minimumRequired())
                .defaultProfile(SimilarityProfile.REPLACEMENT)
                .build();

        register(metadata);
    }

    private void registerDiodeMetadata() {
        ComponentTypeMetadata metadata = ComponentTypeMetadata.builder(ComponentType.DIODE)
                .addSpec("type", SpecImportance.CRITICAL, ToleranceRule.exactMatch()) // signal, rectifier, zener
                .addSpec("voltageRating", SpecImportance.CRITICAL, ToleranceRule.minimumRequired())
                .addSpec("currentRating", SpecImportance.CRITICAL, ToleranceRule.minimumRequired())
                .addSpec("package", SpecImportance.HIGH, ToleranceRule.exactMatch())
                .addSpec("forwardVoltage", SpecImportance.MEDIUM, ToleranceRule.maximumAllowed(1.2))
                .addSpec("reverseRecovery", SpecImportance.LOW, ToleranceRule.maximumAllowed(1.5))
                .defaultProfile(SimilarityProfile.REPLACEMENT)
                .build();

        register(metadata);
    }

    private void registerOpAmpMetadata() {
        ComponentTypeMetadata metadata = ComponentTypeMetadata.builder(ComponentType.OPAMP)
                .addSpec("function", SpecImportance.CRITICAL, ToleranceRule.exactMatch()) // SINGLE, DUAL, QUAD
                .addSpec("inputType", SpecImportance.HIGH, ToleranceRule.exactMatch()) // BIPOLAR, JFET, CMOS
                .addSpec("railToRail", SpecImportance.MEDIUM, ToleranceRule.exactMatch()) // true/false
                .addSpec("lowPower", SpecImportance.LOW, ToleranceRule.exactMatch()) // true/false
                .addSpec("highSpeed", SpecImportance.LOW, ToleranceRule.exactMatch()) // true/false
                // supplyRange: the candidate's range covers the original's (outcome of the direction-aware check)
                .addSpec("supplyRange", SpecImportance.HIGH, ToleranceRule.exactMatch())
                // temperature: the specified ambient range is the same (a different grade is a different part)
                .addSpec("temperature", SpecImportance.HIGH, ToleranceRule.exactMatch())
                .addSpec("package", SpecImportance.MEDIUM, ToleranceRule.exactMatch())
                .defaultProfile(SimilarityProfile.REPLACEMENT)
                .build();

        register(metadata);
    }

    private void registerMicrocontrollerMetadata() {
        ComponentTypeMetadata metadata = ComponentTypeMetadata.builder(ComponentType.MICROCONTROLLER)
                .addSpec("family", SpecImportance.CRITICAL, ToleranceRule.exactMatch())
                .addSpec("series", SpecImportance.HIGH, ToleranceRule.exactMatch())
                .addSpec("flashSize", SpecImportance.HIGH, ToleranceRule.minimumRequired())
                .addSpec("ramSize", SpecImportance.HIGH, ToleranceRule.minimumRequired())
                .addSpec("ioCount", SpecImportance.MEDIUM, ToleranceRule.minimumRequired())
                .addSpec("package", SpecImportance.MEDIUM, ToleranceRule.exactMatch())
                .addSpec("frequency", SpecImportance.LOW, ToleranceRule.minimumRequired())
                .defaultProfile(SimilarityProfile.REPLACEMENT)
                .build();

        register(metadata);
    }

    private void registerMemoryMetadata() {
        ComponentTypeMetadata metadata = ComponentTypeMetadata.builder(ComponentType.MEMORY)
                .addSpec("type", SpecImportance.CRITICAL, ToleranceRule.exactMatch()) // EEPROM, Flash, SRAM
                .addSpec("capacity", SpecImportance.CRITICAL, ToleranceRule.minimumRequired())
                .addSpec("interface", SpecImportance.CRITICAL, ToleranceRule.exactMatch()) // I2C, SPI, parallel
                .addSpec("voltage", SpecImportance.HIGH, ToleranceRule.exactMatch())
                .addSpec("package", SpecImportance.MEDIUM, ToleranceRule.exactMatch())
                .addSpec("speed", SpecImportance.LOW, ToleranceRule.minimumRequired())
                .defaultProfile(SimilarityProfile.REPLACEMENT)
                .build();

        register(metadata);
    }

    private void registerLedMetadata() {
        ComponentTypeMetadata metadata = ComponentTypeMetadata.builder(ComponentType.LED)
                // colour family (colour word + dominant wavelength window) and package/size are mandatory
                .addSpec("color", SpecImportance.CRITICAL, ToleranceRule.exactMatch())
                .addSpec("package", SpecImportance.CRITICAL, ToleranceRule.exactMatch())
                // minimum luminous intensity: a brighter replacement is accepted (directional, see LEDSimilarityCalculator)
                .addSpec("brightness", SpecImportance.HIGH, ToleranceRule.minimumRequired())
                // forward-voltage group as the document names it
                .addSpec("forwardVoltage", SpecImportance.MEDIUM, ToleranceRule.exactMatch())
                // full viewing angle 2 theta 1/2
                .addSpec("viewingAngle", SpecImportance.HIGH, ToleranceRule.exactMatch())
                .addSpec("wavelength", SpecImportance.LOW, ToleranceRule.percentageTolerance(5.0))
                .defaultProfile(SimilarityProfile.REPLACEMENT)
                .build();

        register(metadata);
    }

    private void registerConnectorMetadata() {
        ComponentTypeMetadata metadata = ComponentTypeMetadata.builder(ComponentType.CONNECTOR)
                // pitch, pin count, row count, mounting type and gender are mandatory (S19): a pin that does not fit
                // the footprint or the mate is not a replacement
                .addSpec("pinCount", SpecImportance.CRITICAL, ToleranceRule.exactMatch())
                .addSpec("pitch", SpecImportance.CRITICAL, ToleranceRule.exactMatch())
                .addSpec("rows", SpecImportance.CRITICAL, ToleranceRule.exactMatch())
                .addSpec("gender", SpecImportance.CRITICAL, ToleranceRule.exactMatch()) // male, female
                .addSpec("mountingType", SpecImportance.CRITICAL, ToleranceRule.exactMatch()) // SMD, THT
                .addSpec("orientation", SpecImportance.HIGH, ToleranceRule.exactMatch()) // straight, right angle
                .addSpec("plating", SpecImportance.LOW, ToleranceRule.exactMatch()) // contact finish as the document names it
                .addSpec("currentRating", SpecImportance.MEDIUM, ToleranceRule.minimumRequired())
                .addSpec("voltageRating", SpecImportance.MEDIUM, ToleranceRule.minimumRequired())
                .defaultProfile(SimilarityProfile.REPLACEMENT)
                .build();

        register(metadata);
    }

    private void registerVoltageRegulatorMetadata() {
        ComponentTypeMetadata metadata = ComponentTypeMetadata.builder(ComponentType.VOLTAGE_REGULATOR)
                .addSpec("regulatorType", SpecImportance.CRITICAL, ToleranceRule.exactMatch()) // fixed, adjustable
                .addSpec("outputVoltage", SpecImportance.CRITICAL, ToleranceRule.exactMatch()) // 05, 12, 15, etc.
                .addSpec("polarity", SpecImportance.CRITICAL, ToleranceRule.exactMatch()) // positive (78xx), negative (79xx)
                .addSpec("currentRating", SpecImportance.HIGH, ToleranceRule.minimumRequired())
                .addSpec("package", SpecImportance.MEDIUM, ToleranceRule.exactMatch())
                .addSpec("dropoutVoltage", SpecImportance.LOW, ToleranceRule.maximumAllowed(1.5))
                .defaultProfile(SimilarityProfile.REPLACEMENT)
                .build();

        register(metadata);
    }

    private void registerLogicICMetadata() {
        ComponentTypeMetadata metadata = ComponentTypeMetadata.builder(ComponentType.LOGIC_IC)
                .addSpec("function", SpecImportance.CRITICAL, ToleranceRule.exactMatch()) // 00=NAND, 02=NOR, etc.
                .addSpec("series", SpecImportance.HIGH, ToleranceRule.exactMatch()) // 74xx, CD4000
                .addSpec("technology", SpecImportance.MEDIUM, ToleranceRule.exactMatch()) // LS, HC, HCT, etc.
                .addSpec("package", SpecImportance.LOW, ToleranceRule.exactMatch())
                .addSpec("voltageRange", SpecImportance.LOW, ToleranceRule.rangeTolerance(0.9, 1.1))
                .defaultProfile(SimilarityProfile.REPLACEMENT)
                .build();

        register(metadata);
    }

    private void registerSensorMetadata() {
        ComponentTypeMetadata metadata = ComponentTypeMetadata.builder(ComponentType.SENSOR)
                // measured quantity, interface and package are mandatory (S18): a BME280 is not a BMP280, an analog
                // LM35 is not an I2C TMP117, SOIC-8 is not TO-92
                .addSpec("sensorType", SpecImportance.CRITICAL, ToleranceRule.exactMatch()) // temperature, humidity+pressure, acceleration, current
                .addSpec("interface", SpecImportance.CRITICAL, ToleranceRule.exactMatch()) // I2C, SPI, 1-Wire, analog
                .addSpec("package", SpecImportance.CRITICAL, ToleranceRule.exactMatch())
                // accuracy class, supply range, temperature range and full-scale range are directional in
                // SensorSimilarityCalculator: the calculator feeds equal values when the replacement is at least as good
                .addSpec("accuracy", SpecImportance.HIGH, ToleranceRule.exactMatch())
                .addSpec("supplyVoltage", SpecImportance.HIGH, ToleranceRule.exactMatch())
                .addSpec("temperatureRange", SpecImportance.HIGH, ToleranceRule.exactMatch())
                .addSpec("range", SpecImportance.HIGH, ToleranceRule.exactMatch()) // full scale, e.g. ACS712 +-5 A
                .defaultProfile(SimilarityProfile.REPLACEMENT)
                .build();

        register(metadata);
    }
}
