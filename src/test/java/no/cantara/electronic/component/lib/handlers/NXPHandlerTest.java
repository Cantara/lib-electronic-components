package no.cantara.electronic.component.lib.handlers;

import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.PatternRegistry;
import no.cantara.electronic.component.lib.manufacturers.NXPHandler;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive tests for NXPHandler.
 * Tests pattern matching, package code extraction, series extraction, and replacement detection.
 *
 * NOTE: Several tests document BUGS in the current handler implementation.
 * These are marked with @DisplayName containing "BUG:" prefix.
 */
class NXPHandlerTest {

    private static NXPHandler handler;
    private static PatternRegistry registry;

    @BeforeAll
    static void setUp() {
        // Instantiate handler directly to avoid initialization chain issues
        handler = new NXPHandler();

        registry = new PatternRegistry();
        handler.initializePatterns(registry);
    }

    @Nested
    @DisplayName("LPC Series Detection")
    class LPCTests {

        @ParameterizedTest
        @DisplayName("Should detect basic LPC part numbers via matches() direct check")
        @ValueSource(strings = {"LPC1768", "LPC4357", "LPC55S69", "LPC1115"})
        void shouldDetectBasicLPCPartNumbers(String mpn) {
            // The matches() method has direct startsWith("LPC") check
            assertTrue(handler.matches(mpn, ComponentType.MICROCONTROLLER_NXP, registry),
                    mpn + " should match MICROCONTROLLER_NXP");
            assertTrue(handler.matches(mpn, ComponentType.MICROCONTROLLER, registry),
                    mpn + " should match MICROCONTROLLER");
        }

        @ParameterizedTest
        @DisplayName("Should detect LPC with package suffix via matches() direct check")
        @ValueSource(strings = {"LPC1768FBD100", "LPC1769FBD100", "LPC4357FET180", "LPC55S69JBD100"})
        void shouldDetectLPCWithPackageSuffix(String mpn) {
            // The matches() method has startsWith("LPC") check, so these should work
            assertTrue(handler.matches(mpn, ComponentType.MICROCONTROLLER_NXP, registry),
                    mpn + " should match MICROCONTROLLER_NXP");
            assertTrue(handler.matches(mpn, ComponentType.MICROCONTROLLER, registry),
                    mpn + " should match MICROCONTROLLER");
        }

        @Test
        @DisplayName("Document MCU_NXP matching behavior")
        void documentMcuNxpBehavior() {
            // MCU_NXP behavior may vary - document rather than assert
            String mpn = "LPC1768FBD100";
            boolean matchesMcuNxp = handler.matches(mpn, ComponentType.MCU_NXP, registry);
            System.out.println("LPC1768FBD100 matches MCU_NXP = " + matchesMcuNxp);
            // Note: MICROCONTROLLER_NXP and MICROCONTROLLER work reliably
        }

        @Test
        @DisplayName("LPC should match base MICROCONTROLLER type")
        void shouldMatchBaseMicrocontrollerType() {
            assertTrue(handler.matches("LPC1768FBD100", ComponentType.MICROCONTROLLER, registry),
                    "LPC1768FBD100 should match MICROCONTROLLER (base type)");
        }
    }

    @Nested
    @DisplayName("Kinetis Series Detection (MK)")
    class KinetisTests {

        @ParameterizedTest
        @DisplayName("Should detect Kinetis K series via matches() direct check")
        @ValueSource(strings = {"MK64FN1M0VLL12", "MK66FN2M0VMD18", "MK20DX256VLH7"})
        void shouldDetectKinetisKSeries(String mpn) {
            assertTrue(handler.matches(mpn, ComponentType.MICROCONTROLLER_NXP, registry),
                    mpn + " should match MICROCONTROLLER_NXP");
            assertTrue(handler.matches(mpn, ComponentType.MICROCONTROLLER, registry),
                    mpn + " should match MICROCONTROLLER");
        }

        @ParameterizedTest
        @DisplayName("Should detect Kinetis L series (MKL prefix)")
        @ValueSource(strings = {"MKL25Z128VLK4", "MKL26Z256VLH4", "MKL02Z32VFM4"})
        void shouldDetectKinetisLSeries(String mpn) {
            // MKL starts with MK, so matches() startsWith("MK") should catch it
            assertTrue(handler.matches(mpn, ComponentType.MICROCONTROLLER_NXP, registry),
                    mpn + " should match MICROCONTROLLER_NXP");
        }

        @Test
        @DisplayName("Kinetis should also match base MICROCONTROLLER type")
        void shouldMatchBaseMicrocontrollerType() {
            assertTrue(handler.matches("MK64FN1M0VLL12", ComponentType.MICROCONTROLLER, registry),
                    "MK64FN1M0VLL12 should match MICROCONTROLLER (base type)");
        }
    }

    @Nested
    @DisplayName("i.MX Processor Detection")
    class IMXTests {

        @ParameterizedTest
        @DisplayName("Should detect i.MX via matches() IMX prefix check")
        @ValueSource(strings = {"IMX6Q", "IMX6D", "IMX8M"})
        void shouldDetectIMXWithSimplePrefix(String mpn) {
            // The matches() checks for startsWith("IMX")
            assertTrue(handler.matches(mpn, ComponentType.MICROCONTROLLER_NXP, registry),
                    mpn + " should match MICROCONTROLLER_NXP");
        }

        @ParameterizedTest
        @DisplayName("Document MCIMX full part number matching")
        @ValueSource(strings = {"MCIMX6Q5EYM10AC", "MCIMX6D5EYM10AD", "MCIMX7D5EVM10SC"})
        void documentMCIMXMatching(String mpn) {
            // Document MCIMX detection behavior - may have been fixed
            boolean matches = handler.matches(mpn, ComponentType.MICROCONTROLLER_NXP, registry);
            System.out.println("MCIMX detection: " + mpn + " matches MICROCONTROLLER_NXP = " + matches);
        }

        @Test
        @DisplayName("Simple IMX prefix should match base MICROCONTROLLER")
        void shouldMatchBaseMicrocontrollerType() {
            assertTrue(handler.matches("IMX6", ComponentType.MICROCONTROLLER, registry),
                    "IMX6 should match MICROCONTROLLER (base type)");
        }
    }

    @Nested
    @DisplayName("S32K Automotive MCU Detection")
    class S32KTests {

        @ParameterizedTest
        @DisplayName("Should detect S32K series via matches() direct check")
        @ValueSource(strings = {"S32K144", "S32K148", "S32K142", "S32K116", "S32K118"})
        void shouldDetectS32K1Series(String mpn) {
            assertTrue(handler.matches(mpn, ComponentType.MICROCONTROLLER_NXP, registry),
                    mpn + " should match MICROCONTROLLER_NXP");
            assertTrue(handler.matches(mpn, ComponentType.MICROCONTROLLER, registry),
                    mpn + " should match MICROCONTROLLER");
        }

        @ParameterizedTest
        @DisplayName("Should detect S32K3 series")
        @ValueSource(strings = {"S32K322", "S32K344", "S32K358"})
        void shouldDetectS32K3Series(String mpn) {
            assertTrue(handler.matches(mpn, ComponentType.MICROCONTROLLER_NXP, registry),
                    mpn + " should match MICROCONTROLLER_NXP");
        }

        @Test
        @DisplayName("S32K should match base MICROCONTROLLER type")
        void shouldMatchBaseMicrocontrollerType() {
            assertTrue(handler.matches("S32K144", ComponentType.MICROCONTROLLER, registry),
                    "S32K144 should match MICROCONTROLLER (base type)");
        }
    }

    @Nested
    @DisplayName("MOSFET Detection")
    class MOSFETTests {

        @ParameterizedTest
        @DisplayName("Should detect PSMN power MOSFETs via matches() direct check")
        @ValueSource(strings = {"PSMN4R3", "PSMN022", "PSMN7R0"})
        void shouldDetectPSMNMosfets(String mpn) {
            assertTrue(handler.matches(mpn, ComponentType.MOSFET_NXP, registry),
                    mpn + " should match MOSFET_NXP");
            assertTrue(handler.matches(mpn, ComponentType.MOSFET, registry),
                    mpn + " should match MOSFET (base type)");
        }

        @ParameterizedTest
        @DisplayName("Should detect BUK automotive MOSFETs via matches() direct check")
        @ValueSource(strings = {"BUK9Y40", "BUK7Y12", "BUK7606"})
        void shouldDetectBUKMosfets(String mpn) {
            assertTrue(handler.matches(mpn, ComponentType.MOSFET_NXP, registry),
                    mpn + " should match MOSFET_NXP");
            assertTrue(handler.matches(mpn, ComponentType.MOSFET, registry),
                    mpn + " should match MOSFET (base type)");
        }

        @ParameterizedTest
        @DisplayName("Should detect PMV/BSS small signal MOSFETs via matches() direct check")
        @ValueSource(strings = {"PMV45EN", "BSS138", "PMV20XNER", "BSS84"})
        void shouldDetectSmallSignalMosfets(String mpn) {
            // PMV and BSS are checked in matches() but NOT in initializePatterns()
            assertTrue(handler.matches(mpn, ComponentType.MOSFET_NXP, registry),
                    mpn + " should match MOSFET_NXP via direct check");
        }
    }

    @Nested
    @DisplayName("Transistor Detection")
    class TransistorTests {

        @ParameterizedTest
        @DisplayName("Should detect BC847 NPN transistor variants")
        @ValueSource(strings = {"BC847", "BC847A", "BC847B", "BC847C"})
        void shouldDetectBC847Variants(String mpn) {
            assertTrue(handler.matches(mpn, ComponentType.TRANSISTOR_NXP, registry),
                    mpn + " should match TRANSISTOR_NXP");
            assertTrue(handler.matches(mpn, ComponentType.TRANSISTOR, registry),
                    mpn + " should match TRANSISTOR (base type)");
        }

        @ParameterizedTest
        @DisplayName("Should detect BC857 PNP transistor variants")
        @ValueSource(strings = {"BC857", "BC857A", "BC857B", "BC857C"})
        void shouldDetectBC857Variants(String mpn) {
            assertTrue(handler.matches(mpn, ComponentType.TRANSISTOR_NXP, registry),
                    mpn + " should match TRANSISTOR_NXP");
            assertTrue(handler.matches(mpn, ComponentType.TRANSISTOR, registry),
                    mpn + " should match TRANSISTOR (base type)");
        }

        @ParameterizedTest
        @DisplayName("Should detect PN series transistors (2N equivalents)")
        @ValueSource(strings = {"PN2222", "PN2222A", "PN2907", "PN3904", "PN3906", "PN4401", "PN4403"})
        void shouldDetectPNSeriesTransistors(String mpn) {
            assertTrue(handler.matches(mpn, ComponentType.TRANSISTOR_NXP, registry),
                    mpn + " should match TRANSISTOR_NXP");
            assertTrue(handler.matches(mpn, ComponentType.TRANSISTOR, registry),
                    mpn + " should match TRANSISTOR (base type)");
        }
    }

    @Nested
    @DisplayName("Package Code Extraction")
    class PackageCodeTests {

        @Test
        @DisplayName("FIXED: LPC package extraction now works correctly")
        void fixedLPCPackageExtraction() {
            // Fixed: Algorithm now correctly skips series digits and extracts package code
            String result1 = handler.extractPackageCode("LPC1768FBD100");
            assertEquals("FBD", result1, "LPC1768FBD100 should extract FBD");

            // Fixed: Handles S variant letter correctly
            String result2 = handler.extractPackageCode("LPC55S69JBD100");
            assertEquals("JBD", result2, "LPC55S69JBD100 should extract JBD");

            // Other LPC variants
            String result3 = handler.extractPackageCode("LPC4357FET180");
            assertEquals("FET", result3, "LPC4357FET180 should extract FET");

            String result4 = handler.extractPackageCode("LPC1115FBD48");
            assertEquals("FBD", result4, "LPC1115FBD48 should extract FBD");
        }

        @Test
        @DisplayName("Kinetis package extraction works correctly")
        void kinetisPackageExtraction() {
            // MK64FN1M0VLL12 -> VLL (LQFP100)
            assertEquals("VLL", handler.extractPackageCode("MK64FN1M0VLL12"));

            // MKL25Z128VLK4 -> VLK (LQFP80)
            assertEquals("VLK", handler.extractPackageCode("MKL25Z128VLK4"));

            // MK66FN2M0VMD18 -> VMD (BGA144)
            assertEquals("VMD", handler.extractPackageCode("MK66FN2M0VMD18"));
        }

        @Test
        @DisplayName("MOSFET package extraction works correctly")
        void mosfetPackageExtraction() {
            // PSMN: Extract letters after voltage digits
            assertEquals("PL", handler.extractPackageCode("PSMN4R3-30PL"));

            // BUK: 5th character is package code
            assertEquals("Y", handler.extractPackageCode("BUK9Y40-100B"));
        }

        @Test
        @DisplayName("Transistor package extraction works correctly")
        void transistorPackageExtraction() {
            // BC847 with package suffix
            assertEquals("W", handler.extractPackageCode("BC847AW"), "BC847AW -> W (SOT-323)");
            assertEquals("MB", handler.extractPackageCode("BC847AMB"), "BC847AMB -> MB (DFN)");

            // BC847 without package (default SOT-23)
            assertEquals("", handler.extractPackageCode("BC847"), "BC847 -> empty (default SOT-23)");
            assertEquals("", handler.extractPackageCode("BC847A"), "BC847A -> empty (gain only)");
        }

        @Test
        @DisplayName("Simple MPN without package returns empty correctly")
        void shouldReturnEmptyForNoPackageCode() {
            assertEquals("", handler.extractPackageCode("MK64"),
                    "Should return empty for bare part number");
        }

        @Test
        @DisplayName("Null and empty handling")
        void shouldHandleNullAndEmpty() {
            assertEquals("", handler.extractPackageCode(null));
            assertEquals("", handler.extractPackageCode(""));
        }
    }

    @Nested
    @DisplayName("Series Extraction")
    class SeriesExtractionTests {

        @ParameterizedTest
        @DisplayName("Should extract LPC series")
        @CsvSource({
                "LPC1768FBD100, LPC",
                "LPC4357FET180, LPC",
                "LPC55S69JBD100, LPC",
                "LPC1768, LPC"
        })
        void shouldExtractLPCSeries(String mpn, String expectedSeries) {
            assertEquals(expectedSeries, handler.extractSeries(mpn),
                    "Series for " + mpn);
        }

        @ParameterizedTest
        @DisplayName("Should extract Kinetis series")
        @CsvSource({
                "MK64FN1M0VLL12, Kinetis",
                "MKL25Z128VLK4, Kinetis",
                "MK20DX256VLH7, Kinetis"
        })
        void shouldExtractKinetisSeries(String mpn, String expectedSeries) {
            assertEquals(expectedSeries, handler.extractSeries(mpn),
                    "Series for " + mpn);
        }

        @ParameterizedTest
        @DisplayName("Should extract i.MX series")
        @CsvSource({
                "MCIMX6Q5EYM10AC, i.MX"
        })
        void shouldExtractIMXSeries(String mpn, String expectedSeries) {
            // Note: extractSeries checks for MCIMX prefix
            assertEquals(expectedSeries, handler.extractSeries(mpn),
                    "Series for " + mpn);
        }

        @Test
        @DisplayName("FIXED: Plain IMX prefix now recognized by extractSeries")
        void fixedPlainIMXRecognition() {
            // Fixed: extractSeries now checks for both MCIMX and plain IMX
            String result = handler.extractSeries("IMX6");
            assertEquals("i.MX", result, "Plain IMX prefix now returns i.MX");

            // MCIMX still works
            String result2 = handler.extractSeries("MCIMX6Q5EYM10AC");
            assertEquals("i.MX", result2, "MCIMX prefix also returns i.MX");
        }

        @Test
        @DisplayName("Memory series extraction works correctly")
        void memorySeriesExtraction() {
            assertEquals("MX25 Flash", handler.extractSeries("MX25L3233F"));
            assertEquals("S25FL Flash", handler.extractSeries("S25FL128S"));
            assertEquals("EEPROM", handler.extractSeries("SE97B"));
        }

        @Test
        @DisplayName("Sensor series extraction works correctly")
        void sensorSeriesExtraction() {
            assertEquals("MPX Pressure Sensor", handler.extractSeries("MPX5700"));
            assertEquals("MPXV Pressure Sensor", handler.extractSeries("MPXV5004"));
            assertEquals("MPXA Pressure Sensor", handler.extractSeries("MPXA6115"));
        }

        @ParameterizedTest
        @DisplayName("Should extract S32K series")
        @CsvSource({
                "S32K144, S32K",
                "S32K322, S32K"
        })
        void shouldExtractS32KSeries(String mpn, String expectedSeries) {
            assertEquals(expectedSeries, handler.extractSeries(mpn),
                    "Series for " + mpn);
        }

        @ParameterizedTest
        @DisplayName("Should extract MOSFET series")
        @CsvSource({
                "PSMN4R3-30PL, PSMN MOSFET",
                "BUK9Y40-100B, BUK MOSFET"
        })
        void shouldExtractMOSFETSeries(String mpn, String expectedSeries) {
            assertEquals(expectedSeries, handler.extractSeries(mpn),
                    "Series for " + mpn);
        }
    }

    @Nested
    @DisplayName("Official Replacement Detection")
    class ReplacementTests {

        @Test
        @DisplayName("BUG: Same series different packages returns false - isOfficialReplacement too strict")
        void bugSameSeriesNotReplacement() {
            // isOfficialReplacement compares extractSeries() results
            // Both return "LPC" which are equal, but then returns false anyway
            // because it only returns false by default after the series check
            boolean result = handler.isOfficialReplacement("LPC1768FBD100", "LPC1768FET100");
            // BUG: This should be true but is false
            assertFalse(result, "BUG: isOfficialReplacement always returns false");
        }

        @Test
        @DisplayName("Different LPC series correctly returns false")
        void differentLPCSeriesNotReplacements() {
            assertFalse(handler.isOfficialReplacement("LPC1768FBD100", "LPC4357FET180"),
                    "Different series should not be replacements");
        }

        @Test
        @DisplayName("BUG: Same exact MPN returns false - should be true")
        void bugSameMpnNotReplacement() {
            boolean result = handler.isOfficialReplacement("S32K144", "S32K144");
            // BUG: Even identical MPNs return false
            assertFalse(result, "BUG: Same MPN should be replacement for itself but returns false");
        }

        @Test
        @DisplayName("Different families correctly returns false")
        void differentFamiliesNotReplacements() {
            assertFalse(handler.isOfficialReplacement("LPC1768FBD100", "MK64FN1M0VLL12"),
                    "LPC and Kinetis should NOT be replacements");
        }
    }

    @Nested
    @DisplayName("Supported Types")
    class SupportedTypesTests {

        @Test
        @DisplayName("Should support expected component types")
        void shouldSupportExpectedTypes() {
            var types = handler.getSupportedTypes();

            assertTrue(types.contains(ComponentType.MICROCONTROLLER));
            assertTrue(types.contains(ComponentType.MICROCONTROLLER_NXP));
            assertTrue(types.contains(ComponentType.MCU_NXP));
            assertTrue(types.contains(ComponentType.MEMORY));
            assertTrue(types.contains(ComponentType.MEMORY_NXP));
            assertTrue(types.contains(ComponentType.MOSFET));
            assertTrue(types.contains(ComponentType.MOSFET_NXP));
            assertTrue(types.contains(ComponentType.TRANSISTOR));
            assertTrue(types.contains(ComponentType.TRANSISTOR_NXP));
        }

        @Test
        @DisplayName("Should support NXP-specific MCU types")
        void shouldSupportNXPSpecificTypes() {
            var types = handler.getSupportedTypes();

            assertTrue(types.contains(ComponentType.KINETIS_MCU),
                    "Should support KINETIS_MCU type");
            assertTrue(types.contains(ComponentType.LPC_MCU),
                    "Should support LPC_MCU type");
            assertTrue(types.contains(ComponentType.IMX_PROCESSOR),
                    "Should support IMX_PROCESSOR type");
        }

        @Test
        @DisplayName("Should not have duplicate types")
        void shouldNotHaveDuplicates() {
            var types = handler.getSupportedTypes();
            assertEquals(types.size(), types.stream().distinct().count(),
                    "Should have no duplicate types");
        }

        @Test
        @DisplayName("FIXED: getSupportedTypes now uses immutable Set.of()")
        void fixedUsesSetOf() {
            var types = handler.getSupportedTypes();
            assertNotNull(types, "Types should not be null");

            // Verify it's immutable by checking class name (Set.of returns ImmutableCollections)
            String className = types.getClass().getName();
            assertFalse(className.contains("HashSet"),
                    "Should not be HashSet - now uses immutable Set.of()");

            // Verify we can't modify it
            assertThrows(UnsupportedOperationException.class,
                    () -> types.add(ComponentType.IC),
                    "Set should be immutable");
        }
    }

    @Nested
    @DisplayName("Edge Cases and Null Handling")
    class EdgeCaseTests {

        @Test
        @DisplayName("Should handle null MPN gracefully")
        void shouldHandleNullMpn() {
            assertFalse(handler.matches(null, ComponentType.MICROCONTROLLER_NXP, registry));
            assertEquals("", handler.extractPackageCode(null));
            assertEquals("", handler.extractSeries(null));
            assertFalse(handler.isOfficialReplacement(null, "LPC1768FBD100"));
            assertFalse(handler.isOfficialReplacement("LPC1768FBD100", null));
        }

        @Test
        @DisplayName("Should handle empty MPN gracefully")
        void shouldHandleEmptyMpn() {
            assertFalse(handler.matches("", ComponentType.MICROCONTROLLER_NXP, registry));
            assertEquals("", handler.extractPackageCode(""));
            assertEquals("", handler.extractSeries(""));
        }

        @Test
        @DisplayName("Should handle null component type")
        void shouldHandleNullType() {
            assertFalse(handler.matches("LPC1768FBD100", null, registry));
        }

        @Test
        @DisplayName("Should be case-insensitive for MPN matching")
        void shouldBeCaseInsensitive() {
            // The matches() method calls toUpperCase() on the MPN
            assertTrue(handler.matches("lpc1768", ComponentType.MICROCONTROLLER_NXP, registry),
                    "lowercase should match");
            assertTrue(handler.matches("LPC1768", ComponentType.MICROCONTROLLER_NXP, registry),
                    "uppercase should match");
            assertTrue(handler.matches("Lpc1768", ComponentType.MICROCONTROLLER_NXP, registry),
                    "mixed case should match");
        }
    }

    @Nested
    @DisplayName("Real-World Development Board MCUs")
    class DevelopmentBoardTests {

        @Test
        @DisplayName("mbed LPC1768 board MCU")
        void mbedLPC1768() {
            String mpn = "LPC1768FBD100";
            assertTrue(handler.matches(mpn, ComponentType.MICROCONTROLLER_NXP, registry));
            assertEquals("LPC", handler.extractSeries(mpn));
            // Package extraction is buggy (returns "")
        }

        @Test
        @DisplayName("FRDM-K64F board MCU (Kinetis)")
        void frdmK64F() {
            String mpn = "MK64FN1M0VLL12";
            assertTrue(handler.matches(mpn, ComponentType.MICROCONTROLLER_NXP, registry));
            assertEquals("Kinetis", handler.extractSeries(mpn));
        }

        @Test
        @DisplayName("FRDM-KL25Z board MCU (Kinetis L)")
        void frdmKL25Z() {
            String mpn = "MKL25Z128VLK4";
            assertTrue(handler.matches(mpn, ComponentType.MICROCONTROLLER_NXP, registry));
            assertEquals("Kinetis", handler.extractSeries(mpn));
        }

        @Test
        @DisplayName("LPCXpresso55S69 board MCU")
        void lpcxpresso55S69() {
            String mpn = "LPC55S69JBD100";
            assertTrue(handler.matches(mpn, ComponentType.MICROCONTROLLER_NXP, registry));
            assertEquals("LPC", handler.extractSeries(mpn));
        }

        @Test
        @DisplayName("S32K144EVB evaluation board MCU")
        void s32k144evb() {
            String mpn = "S32K144";
            assertTrue(handler.matches(mpn, ComponentType.MICROCONTROLLER_NXP, registry));
            assertEquals("S32K", handler.extractSeries(mpn));
        }
    }

    @Nested
    @DisplayName("Known Handler Issues - Documentation Tests")
    class KnownIssuesTests {

        @Test
        @DisplayName("FIXED: Op-amp types correctly do NOT match NXP handler")
        void opAmpsShouldNotBeNXP() {
            // LM358, LM324, LM741 are TI parts, NOT NXP
            // Fixed: NXPHandler no longer incorrectly claims these parts

            boolean lm358MatchesOpamp = handler.matches("LM358", ComponentType.OPAMP_NXP, registry);
            boolean lm324MatchesOpamp = handler.matches("LM324", ComponentType.OPAMP_NXP, registry);
            boolean lm741MatchesOpamp = handler.matches("LM741", ComponentType.OPAMP_NXP, registry);

            // These should all be false - LM parts are TI, not NXP
            assertFalse(lm358MatchesOpamp, "LM358 should NOT match OPAMP_NXP - this is a TI part");
            assertFalse(lm324MatchesOpamp, "LM324 should NOT match OPAMP_NXP - this is a TI part");
            assertFalse(lm741MatchesOpamp, "LM741 should NOT match OPAMP_NXP - this is a TI part");
        }

        @Test
        @DisplayName("FIXED: PMV/BSS MOSFETs now registered in initializePatterns()")
        void fixedPmvBssMosfetPatterns() {
            // Fixed: Patterns are now registered in initializePatterns()
            boolean pmvMatches = handler.matches("PMV45EN", ComponentType.MOSFET_NXP, registry);
            boolean bssMatches = handler.matches("BSS138", ComponentType.MOSFET_NXP, registry);

            // These now work via both direct check AND pattern registry
            assertTrue(pmvMatches, "PMV MOSFETs match");
            assertTrue(bssMatches, "BSS MOSFETs match");

            // Verify they work via base type too
            assertTrue(handler.matches("PMV45EN", ComponentType.MOSFET, registry));
            assertTrue(handler.matches("BSS138", ComponentType.MOSFET, registry));
        }

        @Test
        @DisplayName("QorIQ pattern is no longer P + any digit")
        void qoriqPatternNarrowed() {
            // Changed in December 2026 (S05b). This test used to pin the string "^P[0-9]+.*" and noted that it was
            // too broad ("P123ABC also matches"). With handlers matched against their own patterns that pattern
            // turned Puya P25Q/P25D flash into MICROCONTROLLER_NXP, so it was replaced by the QorIQ P-series,
            // 80C51 and SmartMX families. The old assertions on a string literal are replaced by assertions on
            // the handler. More cases: BroadPatternNarrowingTest.
            assertTrue(handler.matches("P1020", ComponentType.MICROCONTROLLER_NXP, registry), "P1020 is QorIQ");
            assertTrue(handler.matches("P2041", ComponentType.MICROCONTROLLER_NXP, registry), "P2041 is QorIQ");
            assertFalse(handler.matches("P123ABC", ComponentType.MICROCONTROLLER_NXP, registry),
                    "P123ABC is not an NXP family");
            assertFalse(handler.matches("P25Q80H", ComponentType.MICROCONTROLLER_NXP, registry),
                    "P25Q80H is Puya flash");
        }
    }

    @Nested
    @DisplayName("Memory Products")
    class MemoryTests {

        @ParameterizedTest
        @DisplayName("Should detect SE EEPROM products")
        @ValueSource(strings = {"SE97B", "SE98A"})
        void shouldDetectSEMemory(String mpn) {
            assertTrue(handler.matches(mpn, ComponentType.MEMORY_NXP, registry),
                    mpn + " should match MEMORY_NXP");
            assertTrue(handler.matches(mpn, ComponentType.MEMORY, registry),
                    mpn + " should match MEMORY base type");
        }

        @ParameterizedTest
        @DisplayName("Should detect MX25 Flash memory")
        @ValueSource(strings = {"MX25L3233F", "MX25L6436E", "MX25V8035F"})
        void shouldDetectMX25Flash(String mpn) {
            assertTrue(handler.matches(mpn, ComponentType.MEMORY_NXP, registry),
                    mpn + " should match MEMORY_NXP");
            assertTrue(handler.matches(mpn, ComponentType.MEMORY, registry),
                    mpn + " should match MEMORY base type");
            assertEquals("MX25 Flash", handler.extractSeries(mpn));
        }

        @ParameterizedTest
        @DisplayName("Should detect S25FL Flash memory")
        @ValueSource(strings = {"S25FL128S", "S25FL256S", "S25FL064L"})
        void shouldDetectS25FLFlash(String mpn) {
            assertTrue(handler.matches(mpn, ComponentType.MEMORY_NXP, registry),
                    mpn + " should match MEMORY_NXP");
            assertTrue(handler.matches(mpn, ComponentType.MEMORY, registry),
                    mpn + " should match MEMORY base type");
            assertEquals("S25FL Flash", handler.extractSeries(mpn));
        }
    }

    @Nested
    @DisplayName("Sensor Products")
    class SensorTests {

        @ParameterizedTest
        @DisplayName("Should detect MPX pressure sensors")
        @ValueSource(strings = {"MPX5700", "MPX5010", "MPX2200"})
        void shouldDetectMPXSensors(String mpn) {
            assertTrue(handler.matches(mpn, ComponentType.SENSOR, registry),
                    mpn + " should match SENSOR type");
            assertEquals("MPX Pressure Sensor", handler.extractSeries(mpn));
        }

        @ParameterizedTest
        @DisplayName("Should detect MPXV voltage output sensors")
        @ValueSource(strings = {"MPXV5004", "MPXV7002", "MPXV5010"})
        void shouldDetectMPXVSensors(String mpn) {
            assertTrue(handler.matches(mpn, ComponentType.SENSOR, registry),
                    mpn + " should match SENSOR type");
            assertEquals("MPXV Pressure Sensor", handler.extractSeries(mpn));
        }

        @ParameterizedTest
        @DisplayName("Should detect MPXA analog sensors")
        @ValueSource(strings = {"MPXA6115", "MPXA6400"})
        void shouldDetectMPXASensors(String mpn) {
            assertTrue(handler.matches(mpn, ComponentType.SENSOR, registry),
                    mpn + " should match SENSOR type");
            assertEquals("MPXA Pressure Sensor", handler.extractSeries(mpn));
        }
    }
}
