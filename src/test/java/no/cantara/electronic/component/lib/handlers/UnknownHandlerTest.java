package no.cantara.electronic.component.lib.handlers;

import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.PatternRegistry;
import no.cantara.electronic.component.lib.manufacturers.UnknownHandler;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Characterization test for UnknownHandler (step S08 of the refactor plan).
 * <p>
 * It pins what the fallback handler does today. Where the behaviour looks wrong, the test says so in a comment and
 * still asserts the current value. Production code is not changed by this step.
 */
class UnknownHandlerTest {

    private static UnknownHandler handler;
    private static PatternRegistry registry;

    @BeforeAll
    static void setUp() {
        handler = new UnknownHandler();
        registry = new PatternRegistry();
        registry.setCurrentHandlerClass(UnknownHandler.class);
        handler.initializePatterns(registry);
    }

    @Test
    void declaredTypes() {
        assertEquals(Set.of(ComponentType.GENERIC), handler.getSupportedTypes());
        assertTrue(handler.getManufacturerTypes().isEmpty());
    }

    @Test
    void registeredPatternTypesDoNotIncludeTheDeclaredType() {
        // CHARACTERIZATION (looks wrong): the only declared type, GENERIC, has no registered pattern, and the
        // registered types are not declared.
        assertEquals(Set.of(ComponentType.RESISTOR, ComponentType.CAPACITOR, ComponentType.INDUCTOR,
                        ComponentType.DIODE, ComponentType.TRANSISTOR, ComponentType.IC, ComponentType.CRYSTAL,
                        ComponentType.OSCILLATOR, ComponentType.LED),
                registry.getSupportedTypes());
        assertFalse(registry.hasPattern(ComponentType.GENERIC));
    }

    // ---- matches(): the interface default (patterns of this handler only) ---------------------------------

    @ParameterizedTest
    @CsvSource({
            "R0402, RESISTOR",
            "R10K, RESISTOR",
            "C0805, CAPACITOR",
            "L100, INDUCTOR",
            "D1, DIODE",
            "1N4148, DIODE",
            "Q1, TRANSISTOR",
            "2N2222, TRANSISTOR",
            "BC547, TRANSISTOR",
            "BD139, TRANSISTOR",
            "IC1, IC",
            "U3, IC",
            "7400, IC",
            "CD4017, IC",
            "X1, CRYSTAL",
            "Y2, CRYSTAL",
            "OSC12M, OSCILLATOR",
            "LED5MM, LED",
            "LD1, LED",
            "r0402, RESISTOR",
            "led5mm, LED",
    })
    void genericPatternsMatch(String mpn, ComponentType type) {
        assertTrue(handler.matches(mpn, type, registry), mpn + " " + type);
    }

    @Test
    void patternsAreNotMatchedAcrossTypes() {
        assertFalse(handler.matches("R0402", ComponentType.CAPACITOR, registry));
        assertFalse(handler.matches("1N4148", ComponentType.TRANSISTOR, registry));
        assertFalse(handler.matches("LM358", ComponentType.IC, registry));
        // CHARACTERIZATION (looks wrong): the 74 series pattern needs a digit after 74, so 74HC595 and 74LS00 do not
        // match although the handler describes them as 74 series elsewhere (extractSeries, guessComponentType).
        assertFalse(handler.matches("74HC595", ComponentType.IC, registry));
        // CHARACTERIZATION (looks wrong): real series resistors start with R then a letter, so they do not match.
        assertFalse(handler.matches("RC0603FR-0710KL", ComponentType.RESISTOR, registry));
    }

    @Test
    void declaredGenericTypeMatchesNothing() {
        assertFalse(handler.matches("R0402", ComponentType.GENERIC, registry));
        assertFalse(handler.matches("LM358", ComponentType.GENERIC, registry));
    }

    @Test
    void nullArgumentsDoNotMatch() {
        assertFalse(handler.matches(null, ComponentType.RESISTOR, registry));
        assertFalse(handler.matches("R0402", null, registry));
    }

    // ---- extractPackageCode -------------------------------------------------------------------------------

    @ParameterizedTest
    @CsvSource({
            "R-0805, 0805",
            "CAP-1206, 1206",
            "TL431-TO92, TO92",
            "LM7805-TO220, TO220",
            "MYPART-SOIC8, SOIC8",
            "MYPART-DIP14, DIP14",
            "abc-0603, 0603",
            "ABC-SMD, SMD",
            "LM358DIP, DIP",
            "FOO-QFN, QFN",
            "XYZBGA, BGA",
            "PARTTO247, TO247",
    })
    void packageCodeExtracted(String mpn, String expected) {
        assertEquals(expected, handler.extractPackageCode(mpn));
    }

    @Test
    void packageCodeEmptyWhenAbsent() {
        assertEquals("", handler.extractPackageCode(null));
        assertEquals("", handler.extractPackageCode(""));
        assertEquals("", handler.extractPackageCode("LM358"));
        assertEquals("", handler.extractPackageCode("R-9999"));
    }

    @Test
    void packageCodeSuffixMatchIsAnyTrailingText() {
        // CHARACTERIZATION (looks wrong): the endsWith test accepts any word that ends in TH, so a part named
        // BATH is read as through-hole.
        assertEquals("TH", handler.extractPackageCode("BATH"));
    }

    // ---- extractSeries ------------------------------------------------------------------------------------

    @ParameterizedTest
    @CsvSource({
            "74HC595, 74-SERIES",
            "CD4017, CD4000",
            "1N4148, 1N-DIODE",
            "2N2222, 2N-TRANSISTOR",
            "BC547, BC-TRANSISTOR",
            "BD139, BD-TRANSISTOR",
            "LM358, LM",
            "R0402, R",
            "stm32f4, STM",
            "led5mm, LED",
    })
    void seriesExtracted(String mpn, String expected) {
        assertEquals(expected, handler.extractSeries(mpn));
    }

    @Test
    void seriesEdgeCases() {
        assertEquals("", handler.extractSeries(null));
        assertEquals("", handler.extractSeries(""));
        assertEquals("", handler.extractSeries("123ABC"));
        // CHARACTERIZATION (looks wrong): the BC prefix test is hit by any part that starts with BC, for example
        // a Broadcom part.
        assertEquals("BC-TRANSISTOR", handler.extractSeries("BCM2837"));
    }

    // ---- isOfficialReplacement ----------------------------------------------------------------------------

    @ParameterizedTest
    @CsvSource({
            "2N2222, PN2222",
            "PN2222, 2N2222",
            "2N3904, BC547",
            "BC547, 2N3904",
            "1N4148, 1N914",
            "1N914, 1N4148",
            "1N4001, 1N4002",
            "1N4002, 1N4001",
            "2n2222, pn2222",
    })
    void knownReplacementPairs(String a, String b) {
        assertTrue(handler.isOfficialReplacement(a, b), a + " " + b);
    }

    @Test
    void otherPairsAreNotReplacements() {
        assertFalse(handler.isOfficialReplacement("2N2222", "2N2222"));
        assertFalse(handler.isOfficialReplacement("1N4148", "1N4001"));
        assertFalse(handler.isOfficialReplacement("LM358", "LM358"));
        // The table is not transitive and not complete.
        assertFalse(handler.isOfficialReplacement("PN2222", "BC547"));
    }

    @Test
    void replacementThrowsOnNull() {
        // CHARACTERIZATION (looks wrong): every other handler returns false for null input.
        assertThrows(NullPointerException.class, () -> handler.isOfficialReplacement(null, "2N2222"));
        assertThrows(NullPointerException.class, () -> handler.isOfficialReplacement("2N2222", null));
    }

    // ---- guessComponentType -------------------------------------------------------------------------------

    @ParameterizedTest
    @CsvSource({
            "R10K, RESISTOR",
            "C100, CAPACITOR",
            "L10, INDUCTOR",
            "D1, DIODE",
            "Q1, TRANSISTOR",
            "LED5MM, LED",
            "X1, CRYSTAL",
            "Y2, CRYSTAL",
            "U1, IC",
            "IC7, IC",
            "74HC00, IC",
            "CD4017, IC",
            "1N4148, DIODE",
            "2N2222, TRANSISTOR",
            "BC547, TRANSISTOR",
            "BD139, TRANSISTOR",
            "RC0603, GENERIC",
            "LM358, GENERIC",
            "c100, CAPACITOR",
    })
    void guessedTypes(String mpn, ComponentType expected) {
        assertEquals(expected, handler.guessComponentType(mpn));
    }

    @Test
    void guessEdgeCases() {
        assertEquals(ComponentType.GENERIC, handler.guessComponentType(null));
        assertEquals(ComponentType.GENERIC, handler.guessComponentType(""));
        // CHARACTERIZATION (looks wrong): the X, Y and U prefix tests need no digit, so these are misread.
        assertEquals(ComponentType.CRYSTAL, handler.guessComponentType("XILINX"));
        assertEquals(ComponentType.CRYSTAL, handler.guessComponentType("YAGEO"));
        assertEquals(ComponentType.IC, handler.guessComponentType("UART"));
    }

    // ---- getGenericDescription ----------------------------------------------------------------------------

    @Test
    void genericDescriptions() {
        assertEquals("Unknown ic (74-SERIES series)", handler.getGenericDescription("74HC595"));
        assertEquals("Unknown generic (R series) in 0805 package", handler.getGenericDescription("R-0805"));
        assertEquals("Unknown generic (LM series)", handler.getGenericDescription("LM358"));
        assertEquals("Unknown diode (1N-DIODE series) in SOIC8 package", handler.getGenericDescription("1N4148-SOIC8"));
        assertEquals("Unknown generic", handler.getGenericDescription(""));
        assertEquals("Unknown generic", handler.getGenericDescription(null));
    }
}
