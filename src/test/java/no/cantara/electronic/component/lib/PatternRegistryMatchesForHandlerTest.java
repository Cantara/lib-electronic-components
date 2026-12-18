package no.cantara.electronic.component.lib;

import no.cantara.electronic.component.lib.manufacturers.TIHandler;
import no.cantara.electronic.component.lib.manufacturers.YangjieHandler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link PatternRegistry#matchesForHandler} answers from the named handler's own patterns and reads no
 * "current handler". The deprecated cursor API stays until 11.0 and keeps its old meaning.
 */
class PatternRegistryMatchesForHandlerTest {

    private static PatternRegistry twoHandlerRegistry() {
        PatternRegistry registry = new PatternRegistry();
        registry.registerPatternsFor(TIHandler.class);
        registry.addPattern(ComponentType.OPAMP, "^AAA[0-9]+$");
        registry.registerPatternsFor(YangjieHandler.class);
        registry.addPattern(ComponentType.OPAMP, "^BBB[0-9]+$");
        registry.addPattern(ComponentType.DIODE, "^CCC[0-9]+$");
        return registry; // the cursor is left on YangjieHandler, as after a real initialisation
    }

    @Test
    void matchesOnlyTheNamedHandlersPatterns() {
        PatternRegistry registry = twoHandlerRegistry();

        assertTrue(registry.matchesForHandler("AAA1", ComponentType.OPAMP, TIHandler.class));
        assertFalse(registry.matchesForHandler("BBB1", ComponentType.OPAMP, TIHandler.class),
                "another handler's pattern for the same type must not count");
        assertFalse(registry.matchesForHandler("CCC1", ComponentType.DIODE, TIHandler.class));

        assertTrue(registry.matchesForHandler("BBB1", ComponentType.OPAMP, YangjieHandler.class));
        assertTrue(registry.matchesForHandler("CCC1", ComponentType.DIODE, YangjieHandler.class));
        assertFalse(registry.matchesForHandler("AAA1", ComponentType.OPAMP, YangjieHandler.class));
    }

    @Test
    void doesNotDependOnTheCursor() {
        PatternRegistry registry = twoHandlerRegistry();
        for (Class<?> cursor : new Class<?>[]{TIHandler.class, YangjieHandler.class, null, String.class}) {
            registry.registerPatternsFor(cursor);
            assertTrue(registry.matchesForHandler("AAA1", ComponentType.OPAMP, TIHandler.class), "cursor " + cursor);
            assertFalse(registry.matchesForHandler("BBB1", ComponentType.OPAMP, TIHandler.class), "cursor " + cursor);
            assertTrue(registry.matchesForHandler("BBB1", ComponentType.OPAMP, YangjieHandler.class), "cursor " + cursor);
        }
    }

    @Test
    void nullsAndUnknownsAreFalse() {
        PatternRegistry registry = twoHandlerRegistry();
        assertFalse(registry.matchesForHandler(null, ComponentType.OPAMP, TIHandler.class));
        assertFalse(registry.matchesForHandler("AAA1", null, TIHandler.class));
        assertFalse(registry.matchesForHandler("AAA1", ComponentType.OPAMP, null));
        assertFalse(registry.matchesForHandler("AAA1", ComponentType.RESISTOR, TIHandler.class));
        assertFalse(new PatternRegistry().matchesForHandler("AAA1", ComponentType.OPAMP, TIHandler.class));
    }

    @Test
    void theWholePartNumberMustMatchAndCaseIsIgnored() {
        PatternRegistry registry = twoHandlerRegistry();
        assertFalse(registry.matchesForHandler("AAA1X", ComponentType.OPAMP, TIHandler.class));
        assertTrue(registry.matchesForHandler("aaa1", ComponentType.OPAMP, TIHandler.class));
    }

    @Test
    @SuppressWarnings("removal")
    void deprecatedCursorApiKeepsItsMeaningUntilItIsRemoved() {
        PatternRegistry registry = twoHandlerRegistry();
        registry.setCurrentHandlerClass(TIHandler.class);
        assertTrue(registry.matchesForCurrentHandler("AAA1", ComponentType.OPAMP));
        assertFalse(registry.matchesForCurrentHandler("BBB1", ComponentType.OPAMP));
        registry.setCurrentHandlerClass(YangjieHandler.class);
        assertTrue(registry.matchesForCurrentHandler("BBB1", ComponentType.OPAMP));
    }

    @Test
    void defaultHandlerMatchesUsesTheHandlersOwnClass() {
        ManufacturerHandler ti = new DefaultMatches();
        PatternRegistry registry = new PatternRegistry();
        registry.registerPatternsFor(ti.getClass());
        registry.addPattern(ComponentType.OPAMP, "^AAA[0-9]+$");
        registry.registerPatternsFor(YangjieHandler.class);
        registry.addPattern(ComponentType.OPAMP, "^BBB[0-9]+$");
        // cursor now points at another handler
        assertTrue(ti.matches("aaa1", ComponentType.OPAMP, registry));
        assertFalse(ti.matches("BBB1", ComponentType.OPAMP, registry));
        assertFalse(ti.matches(null, ComponentType.OPAMP, registry));
    }

    /** A handler that keeps the interface default {@code matches}. */
    private static final class DefaultMatches implements ManufacturerHandler {
        @Override
        public void initializePatterns(PatternRegistry registry) {
        }

        @Override
        public String extractPackageCode(String mpn) {
            return "";
        }

        @Override
        public String extractSeries(String mpn) {
            return "";
        }

        @Override
        public boolean isOfficialReplacement(String mpn1, String mpn2) {
            return false;
        }

        @Override
        public java.util.Set<ManufacturerComponentType> getManufacturerTypes() {
            return java.util.Set.of();
        }

        @Override
        public java.util.Set<ComponentType> getSupportedTypes() {
            return java.util.Set.of(ComponentType.OPAMP);
        }
    }
}
