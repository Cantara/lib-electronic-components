package no.cantara.electronic.component.lib;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class MPNUtilsTest {
    private MPNUtils mpnUtils;

    @BeforeEach
    void setUp() {
        mpnUtils = new MPNUtils();
    }

    @Test
    void testMicrocontrollerPatterns() {
        // Microchip MCUs
        assertTrue(MPNUtils.matchesType("PIC16F877A", ComponentType.MICROCONTROLLER_MICROCHIP),
                "Should match Microchip PIC pattern");
        assertTrue(MPNUtils.matchesType("dsPIC33FJ128GP802", ComponentType.MICROCONTROLLER_MICROCHIP),
                "Should match Microchip dsPIC pattern");
        assertFalse(MPNUtils.matchesType("ABC123", ComponentType.MICROCONTROLLER_MICROCHIP),
                "Should not match invalid Microchip pattern");

        // ST MCUs
        assertTrue(MPNUtils.matchesType("STM32F103C8T6", ComponentType.MICROCONTROLLER_ST),
                "Should match ST STM32 pattern");
        assertTrue(MPNUtils.matchesType("STM8S003F3P6", ComponentType.MICROCONTROLLER_ST),
                "Should match ST STM8 pattern");
        assertFalse(MPNUtils.matchesType("ABC123", ComponentType.MICROCONTROLLER_ST),
                "Should not match invalid ST pattern");

        // Atmel MCUs
        assertTrue(MPNUtils.matchesType("ATMEGA328P", ComponentType.MICROCONTROLLER_ATMEL),
                "Should match Atmel ATMega pattern");
        assertTrue(MPNUtils.matchesType("ATTINY85", ComponentType.MICROCONTROLLER_ATMEL),
                "Should match Atmel ATTiny pattern");
        assertFalse(MPNUtils.matchesType("ABC123", ComponentType.MICROCONTROLLER_ATMEL),
                "Should not match invalid Atmel pattern");
    }

    @Test
    void testMosfetPatterns() {
        // Infineon MOSFETs
        assertTrue(MPNUtils.matchesType("IRF530", ComponentType.MOSFET_INFINEON),
                "Should match Infineon IRF pattern");
        assertTrue(MPNUtils.matchesType("IRL2203N", ComponentType.MOSFET_INFINEON),
                "Should match Infineon IRL pattern");
        assertFalse(MPNUtils.matchesType("ABC123", ComponentType.MOSFET_INFINEON),
                "Should not match invalid Infineon pattern");

        // ST MOSFETs
        assertTrue(MPNUtils.matchesType("STF5N52U", ComponentType.MOSFET_ST),
                "Should match ST MOSFET pattern");
        assertTrue(MPNUtils.matchesType("STD4N52K3", ComponentType.MOSFET_ST),
                "Should match ST MOSFET pattern with suffix");
        assertFalse(MPNUtils.matchesType("ABC123", ComponentType.MOSFET_ST),
                "Should not match invalid ST MOSFET pattern");
    }

    @Test
    void testPassiveComponentPatterns() {
        // Resistors
        assertTrue(MPNUtils.matchesType("CRCW0603100RFKEA", ComponentType.RESISTOR_CHIP_VISHAY),
                "Should match Vishay chip resistor pattern");
        assertTrue(MPNUtils.matchesType("RC0603FR-07100RL", ComponentType.RESISTOR_CHIP_YAGEO),
                "Should match Yageo chip resistor pattern");
        assertTrue(MPNUtils.matchesType("ERJ3GEYJ102V", ComponentType.RESISTOR_CHIP_PANASONIC),
                "Should match Panasonic chip resistor pattern");
        // Panasonic resistors - various formats
        assertTrue(MPNUtils.matchesType("ERJ3GEYJ102V", ComponentType.RESISTOR_CHIP_PANASONIC),
                "Should match Panasonic ERJ3 resistor pattern");
        assertTrue(MPNUtils.matchesType("ERJ6GEY0R00V", ComponentType.RESISTOR_CHIP_PANASONIC),
                "Should match Panasonic ERJ6 resistor pattern");
        assertTrue(MPNUtils.matchesType("ERA3AEB103V", ComponentType.RESISTOR_CHIP_PANASONIC),
                "Should match Panasonic ERA3 resistor pattern");
        assertTrue(MPNUtils.matchesType("ERA6AEB104V", ComponentType.RESISTOR_CHIP_PANASONIC),
                "Should match Panasonic ERA6 resistor pattern");

        // Capacitors
        assertTrue(MPNUtils.matchesType("C0603C104K5RACTU", ComponentType.CAPACITOR_CERAMIC_KEMET),
                "Should match Kemet ceramic capacitor pattern");
        assertTrue(MPNUtils.matchesType("GRM188R71H104KA93D", ComponentType.CAPACITOR_CERAMIC_MURATA),
                "Should match Murata ceramic capacitor pattern");
        assertTrue(MPNUtils.matchesType("CL10B104KB8NNNC", ComponentType.CAPACITOR_CERAMIC_SAMSUNG),
                "Should match Samsung ceramic capacitor pattern");
    }

    @Test
    void testPanasonicResistorFormats() {
        // ERJ series
        assertTrue(MPNUtils.matchesType("ERJ3GEYJ102V", ComponentType.RESISTOR_CHIP_PANASONIC),
                "ERJ3 series");
        assertTrue(MPNUtils.matchesType("ERJ6GEYJ103V", ComponentType.RESISTOR_CHIP_PANASONIC),
                "ERJ6 series");
        assertTrue(MPNUtils.matchesType("ERJ8GEYJ104V", ComponentType.RESISTOR_CHIP_PANASONIC),
                "ERJ8 series");
        assertTrue(MPNUtils.matchesType("ERJ14NF1000U", ComponentType.RESISTOR_CHIP_PANASONIC),
                "ERJ14 series");

        // ERA series
        assertTrue(MPNUtils.matchesType("ERA3AEB103V", ComponentType.RESISTOR_CHIP_PANASONIC),
                "ERA3 series");
        assertTrue(MPNUtils.matchesType("ERA6AEB104V", ComponentType.RESISTOR_CHIP_PANASONIC),
                "ERA6 series");
        assertTrue(MPNUtils.matchesType("ERA8AEB105V", ComponentType.RESISTOR_CHIP_PANASONIC),
                "ERA8 series");

        // Special values
        assertTrue(MPNUtils.matchesType("ERJ3GEY0R00V", ComponentType.RESISTOR_CHIP_PANASONIC),
                "Zero ohm resistor");
        assertTrue(MPNUtils.matchesType("ERJ3GEYJ000V", ComponentType.RESISTOR_CHIP_PANASONIC),
                "Zero ohm alternate format");
    }

    @Test
    void testNormalization() {
        assertEquals("IRF530N", MPNUtils.normalize("IRF530N"),
                "Should maintain original correct format");
        assertEquals("IRF530N", MPNUtils.normalize("irf530n"),
                "Should convert to uppercase");
        assertEquals("IRF530N", MPNUtils.normalize(" IRF530N "),
                "Should trim whitespace");
        assertEquals("", MPNUtils.normalize(null),
                "Should handle null input");
        assertEquals("", MPNUtils.normalize(""),
                "Should handle empty string");
        assertEquals("", MPNUtils.normalize("  "),
                "Should handle whitespace only");
    }

    @Test
    void testSimilarityCalculation() {
        String mpn1 = "LM358";
        String mpn2 = "MC1458";
        double similarity = MPNUtils.calculateSimilarity(mpn1, mpn2);
        System.out.println("Similarity between " + mpn1 + " and " + mpn2 + ": " + similarity);
        // No document read says an MC1458 can replace an LM358 (LM358 runs from a 3 V single supply): not equivalent
        assertTrue(similarity < 0.75,
                "LM358 and MC1458 must not be called equivalent");

        // Same component different manufacturers
        // IRF530 (Vishay, 100 V 14 A) and IRF530N (Infineon, 100 V 17 A): the stronger part replaces the weaker
        assertTrue(MPNUtils.calculateSimilarity("IRF530", "IRF530N") > 0.7,
                "MOSFET cross-manufacturer similarity should be high");
        // STF530 is in no datasheet the library cites: unknown is not equivalent
        assertEquals(0.0, MPNUtils.calculateSimilarity("IRF530", "STF530"),
                "A MOSFET with unknown ratings is not a replacement");
        assertTrue(MPNUtils.calculateSimilarity("LM358", "MC1458") < 0.75,
                "MC1458 is not shown interchangeable with LM358 by any document read");
        // Transistors are compared on documented ratings (TransistorPartNumberDecoder): BC548 (30 V) replaced by
        // BC547 (45 V), same polarity, current and package. No datasheet states that 2N2222 and PN2222 are
        // equivalent, and neither bare number is decoded, so that pair gets the capped string score.
        assertTrue(MPNUtils.calculateSimilarity("BC548", "BC547") > 0.7,
                "Transistor with a higher documented rating should be high");
        assertTrue(MPNUtils.calculateSimilarity("2N2222", "PN2222") <= 0.4,
                "Transistors that are in no cited datasheet are capped");

        // Different components
        assertTrue(MPNUtils.calculateSimilarity("IRF530", "LM358") < 0.5,
                "Different component types should have low similarity");
        assertTrue(MPNUtils.calculateSimilarity("2N2222", "BC547") < 0.55,
                "Different transistor families should have low similarity");

        // Edge cases
        assertEquals(0.0, MPNUtils.calculateSimilarity("", "IRF530"),
                "Empty string should have zero similarity");
        assertEquals(0.0, MPNUtils.calculateSimilarity(null, "IRF530"),
                "Null should have zero similarity");
    }

    @Test
    void testPackageVariations() {
        // Op-amps: DIP and SOIC are different footprints, held below the profile minimum (S16)
        assertTrue(MPNUtils.calculateSimilarity("LM358P", "LM358DR") < 0.75,
                "Op-amp in a different package is not a drop-in");
        assertTrue(MPNUtils.calculateSimilarity("TL072CPS", "TL072CPSR") > 0.8,
                "Same op-amp, tube against tape and reel, should have high similarity");
        assertTrue(MPNUtils.calculateSimilarity("IRF530", "IRF530PBF") > 0.8,
                "Same component with/without suffix should have high similarity");
        // IRF530N is another device (17 A, 90 mOhm); the 14 A IRF530 cannot replace it
        assertEquals(0.0, MPNUtils.calculateSimilarity("IRF530N", "IRF530"),
                "A lower rated MOSFET is not a replacement");
        assertTrue(MPNUtils.calculateSimilarity("ATMEGA328P-PU", "ATMEGA328P-AU") > 0.8,
                "Same component with different package codes should have high similarity");
    }

    @Test
    public void shouldFindHandlersForMPNs() {
        // Test finding handlers for specific MPNs
        ManufacturerHandler handler;

        // Test TI components
        handler = MPNUtils.getManufacturerHandler("LM358");
        assertNotNull(handler, "Should find handler for LM358");
        assertTrue(handler.getClass().getSimpleName().contains("TI"),
                "Should be TI handler");

        // Test Atmel components
        handler = MPNUtils.getManufacturerHandler("ATMEGA328P");
        assertNotNull(handler, "Should find handler for ATMEGA328P");

    }

    @Test
    public void shouldGetHandlersForComponentTypes() {
        // Check handlers for specific component types
        Set<ManufacturerHandler> opampHandlers = MPNUtils.getHandlersForType(ComponentType.OPAMP);
        assertFalse(opampHandlers.isEmpty(), "Should find handlers for op-amps");

        Set<ManufacturerHandler> mcuHandlers = MPNUtils.getHandlersForType(ComponentType.MICROCONTROLLER);
        assertFalse(mcuHandlers.isEmpty(), "Should find handlers for microcontrollers");

        // Print all handlers for debugging
        System.out.println("\nHandlers for OPAMP:");
        opampHandlers.forEach(h -> System.out.println("- " + h.getClass().getSimpleName()));

        System.out.println("\nHandlers for MICROCONTROLLER:");
        mcuHandlers.forEach(h -> System.out.println("- " + h.getClass().getSimpleName()));

        // Verify STHandler is in the MICROCONTROLLER handlers
        boolean hasSTHandler = mcuHandlers.stream()
            .anyMatch(h -> h.getClass().getSimpleName().equals("STHandler"));
        assertTrue(hasSTHandler, "STHandler should be in MICROCONTROLLER handlers");

        // Verify STHandler can match STM32 MPNs
        if (hasSTHandler) {
            ManufacturerHandler stHandler = mcuHandlers.stream()
                .filter(h -> h.getClass().getSimpleName().equals("STHandler"))
                .findFirst().orElse(null);
            if (stHandler != null) {
                PatternRegistry testRegistry = new PatternRegistry();
                testRegistry.setCurrentHandlerClass(stHandler.getClass());
                stHandler.initializePatterns(testRegistry);
                boolean stm32Matches = stHandler.matches("STM32F103C8T6", ComponentType.MICROCONTROLLER, testRegistry);
                System.out.println("STHandler.matches(STM32F103C8T6, MICROCONTROLLER) = " + stm32Matches);
                assertTrue(stm32Matches, "STHandler should match STM32F103C8T6 for MICROCONTROLLER type");
            }
        }
    }

    @Test
    public void shouldExtractPackageCodes() {
        // Debug: Print handler information BEFORE assertions
        String[] testMpns = {"LM358D", "ATMEGA328P-PU", "STM32F103C8T6"};
        for (String mpn : testMpns) {
            ManufacturerHandler handler = MPNUtils.getManufacturerHandler(mpn);
            String packageCode = MPNUtils.getPackageCode(mpn);
            System.out.println("MPN: " + mpn + " -> Handler: " +
                (handler != null ? handler.getClass().getSimpleName() : "null") +
                ", Package: " + packageCode);
        }

        // Now test package code extraction
        assertEquals("SOIC", MPNUtils.getPackageCode("LM358D"));
        assertEquals("PDIP", MPNUtils.getPackageCode("ATMEGA328P-PU"));
        assertEquals("LQFP", MPNUtils.getPackageCode("STM32F103C8T6"));
    }
}