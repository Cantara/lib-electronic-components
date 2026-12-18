package no.cantara.electronic.component.lib.handlers;

import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.PatternRegistry;
import no.cantara.electronic.component.lib.manufacturers.AbstractManufacturerHandler;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Characterization test for the defaults and protected helpers of AbstractManufacturerHandler (step S08).
 * The class is abstract, so the test uses a minimal subclass that exposes the protected helpers.
 */
class AbstractManufacturerHandlerTest {

    /** Minimal subclass: only the two abstract methods, everything else is the inherited default. */
    private static final class Probe extends AbstractManufacturerHandler {
        @Override
        public void initializePatterns(PatternRegistry registry) {
        }

        @Override
        public Set<ComponentType> getSupportedTypes() {
            return Set.of(ComponentType.IC);
        }

        String afterHyphen(String mpn) {
            return extractSuffixAfterHyphen(mpn);
        }

        String trailing(String mpn) {
            return extractTrailingSuffix(mpn);
        }

        String withPrefix(String mpn, String prefix) {
            return extractSeriesWithPrefix(mpn, prefix);
        }

        int firstDigit(String s, int from) {
            return findFirstDigitIndex(s, from);
        }

        int lastDigit(String s) {
            return findLastDigitIndex(s);
        }

        String numericAfter(String mpn, String prefix) {
            return extractNumericAfterPrefix(mpn, prefix);
        }

        boolean any(String mpn, String... prefixes) {
            return startsWithAny(mpn, prefixes);
        }

        boolean anyRegex(String mpn, String... patterns) {
            return matchesAny(mpn, patterns);
        }
    }

    private static Probe handler;

    @BeforeAll
    static void setUp() {
        handler = new Probe();
    }

    @Test
    void defaults() {
        assertTrue(handler.getManufacturerTypes().isEmpty());
        assertEquals(Set.of(ComponentType.IC), handler.getSupportedTypes());
        // Interface default: with no patterns registered nothing matches.
        assertFalse(handler.matches("LM358", ComponentType.IC, new PatternRegistry()));
    }

    @ParameterizedTest
    @CsvSource({
            "LM7805, LM7805",
            "lm358n, LM358",
            "ATMEGA328P-PU, ATMEGA328",
            "STM32F407VGT6, STM32",
            "74HC595, 74",
    })
    void defaultSeriesIsPrefixPlusFirstDigitRun(String mpn, String expected) {
        assertEquals(expected, handler.extractSeries(mpn));
    }

    @Test
    void defaultSeriesEdgeCases() {
        assertEquals("", handler.extractSeries(null));
        assertEquals("", handler.extractSeries(""));
        // No digit: the whole upper-cased string.
        assertEquals("ABC", handler.extractSeries("abc"));
    }

    @Test
    void defaultPackageCodeUsesPackageCodeRegistry() {
        assertEquals("", handler.extractPackageCode(null));
        assertEquals("", handler.extractPackageCode(""));
        assertEquals("", handler.extractPackageCode("LM358"));
        // Hyphen suffix that the registry knows resolves to its full name; unknown suffixes give "".
        assertEquals("", handler.extractPackageCode("ATMEGA328P-ZZZZ"));
    }

    @Test
    void defaultReplacementRequiresSameSeriesAndCompatiblePackages() {
        assertFalse(handler.isOfficialReplacement(null, "LM358"));
        assertFalse(handler.isOfficialReplacement("LM358", null));
        assertFalse(handler.isOfficialReplacement("LM358", "LM324"));
        // Same series, no package codes: true.
        assertTrue(handler.isOfficialReplacement("LM358", "LM358"));
        // Series with no digit: the whole string is the series.
        assertFalse(handler.isOfficialReplacement("", "LM358"));
    }

    @Test
    void helperSuffixAfterHyphen() {
        assertEquals("PU", handler.afterHyphen("ATMEGA328P-PU"));
        assertEquals("C", handler.afterHyphen("A-B-C"));
        assertEquals("", handler.afterHyphen("LM358"));
        assertEquals("", handler.afterHyphen("-LM358"));
        assertEquals("", handler.afterHyphen("LM358-"));
    }

    @Test
    void helperTrailingSuffix() {
        assertEquals("CT", handler.trailing("LM7805CT"));
        assertEquals("N", handler.trailing("LM358N"));
        assertEquals("", handler.trailing("LM358"));
        assertEquals("", handler.trailing("ABC"));
    }

    @Test
    void helperSeriesWithPrefix() {
        assertEquals("LM358", handler.withPrefix("LM358N", "LM"));
        assertEquals("STM32", handler.withPrefix("STM32F407", "STM"));
        assertEquals("LM", handler.withPrefix("LMX", "LM"));
        assertEquals("", handler.withPrefix("NE555", "LM"));
        // Case sensitive.
        assertEquals("", handler.withPrefix("lm358", "LM"));
    }

    @Test
    void helperDigitIndexes() {
        assertEquals(2, handler.firstDigit("LM358", 0));
        assertEquals(3, handler.firstDigit("LM358", 3));
        assertEquals(-1, handler.firstDigit("LMX", 0));
        assertEquals(-1, handler.firstDigit("LM358", 5));
        assertEquals(4, handler.lastDigit("LM358N".substring(0, 5)));
        assertEquals(4, handler.lastDigit("LM358N"));
        assertEquals(-1, handler.lastDigit("ABC"));
    }

    @Test
    void helperNumericAfterPrefix() {
        assertEquals("328", handler.numericAfter("ATMEGA328P", "ATMEGA"));
        assertEquals("328", handler.numericAfter("atmega328p", "ATMEGA"));
        assertEquals("", handler.numericAfter("ATMEGA", "ATMEGA"));
        assertEquals("", handler.numericAfter("LM358", "NE"));
    }

    @Test
    void helperStartsWithAnyAndMatchesAny() {
        assertTrue(handler.any("lm358", "NE", "LM"));
        assertFalse(handler.any("ABC", "NE", "LM"));
        assertFalse(handler.any(null, "LM"));
        assertFalse(handler.any("LM358"));

        assertTrue(handler.anyRegex("lm358n", "^NE.*", "^LM[0-9]+N$"));
        assertFalse(handler.anyRegex("LM358N", "^NE.*"));
        assertFalse(handler.anyRegex(null, ".*"));
    }
}
