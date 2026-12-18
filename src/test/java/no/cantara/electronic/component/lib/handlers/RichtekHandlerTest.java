package no.cantara.electronic.component.lib.handlers;

import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.PatternRegistry;
import no.cantara.electronic.component.lib.manufacturers.RichtekHandler;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Characterization test for RichtekHandler (step S08 of the refactor plan).
 * <p>
 * It pins what the handler does today. Where the behaviour looks wrong, the test says so in a comment and still
 * asserts the current value. Production code is not changed by this step.
 */
class RichtekHandlerTest {

    private static RichtekHandler handler;
    private static PatternRegistry registry;

    @BeforeAll
    static void setUp() {
        handler = new RichtekHandler();
        registry = new PatternRegistry();
        registry.setCurrentHandlerClass(RichtekHandler.class);
        handler.initializePatterns(registry);
    }

    @Test
    void declaredTypes() {
        assertEquals(Set.of(ComponentType.IC, ComponentType.VOLTAGE_REGULATOR, ComponentType.LED_DRIVER),
                handler.getSupportedTypes());
        assertTrue(handler.getManufacturerTypes().isEmpty());
    }

    @Test
    void registeredPatternTypes() {
        assertEquals(Set.of(ComponentType.IC, ComponentType.VOLTAGE_REGULATOR, ComponentType.LED_DRIVER),
                registry.getSupportedTypes());
    }

    // ---- matches(): the override --------------------------------------------------------------------------

    @ParameterizedTest
    @ValueSource(strings = {"RT8059GQW", "RT9013-33GB", "RT6150AGQW", "RT5785GQW", "RTQ2106GQW", "rt9013-33gb"})
    void voltageRegulatorsMatchVoltageRegulatorAndIc(String mpn) {
        assertTrue(handler.matches(mpn, ComponentType.VOLTAGE_REGULATOR, registry), mpn);
        assertTrue(handler.matches(mpn, ComponentType.IC, registry), mpn);
        assertFalse(handler.matches(mpn, ComponentType.LED_DRIVER, registry), mpn);
    }

    @ParameterizedTest
    @ValueSource(strings = {"RT4831", "RT4801GQW", "RT8485GQW", "RT8510GQW", "RTQ4801GQW", "RTQ8501GQW"})
    void ledDriversMatchLedDriverAndIcButNotVoltageRegulator(String mpn) {
        assertTrue(handler.matches(mpn, ComponentType.LED_DRIVER, registry), mpn);
        assertTrue(handler.matches(mpn, ComponentType.IC, registry), mpn);
        assertFalse(handler.matches(mpn, ComponentType.VOLTAGE_REGULATOR, registry), mpn);
    }

    @Test
    void nonRichtekPartsMatchNothing() {
        for (ComponentType type : ComponentType.values()) {
            assertFalse(handler.matches("LM358", type, registry), "LM358 " + type);
            assertFalse(handler.matches("SGM2019", type, registry), "SGM2019 " + type);
        }
    }

    @Test
    void nullArgumentsDoNotMatch() {
        assertFalse(handler.matches(null, ComponentType.IC, registry));
        assertFalse(handler.matches("RT8059GQW", null, registry));
    }

    @Test
    void typesOutsideTheDeclaredSetFallBackToThePatternRegistryAndMatchNothing() {
        assertFalse(handler.matches("RT8059GQW", ComponentType.RESISTOR, registry));
        assertFalse(handler.matches("RT8059GQW", ComponentType.OPAMP, registry));
    }

    @Test
    void ledDriverBoundaryRt84AndRt85() {
        // RT84xx and RT85xx are LED drivers, RT80xx..RT83xx and RT86xx..RT89xx are regulators.
        assertTrue(handler.matches("RT8399", ComponentType.VOLTAGE_REGULATOR, registry));
        assertFalse(handler.matches("RT8399", ComponentType.LED_DRIVER, registry));
        assertFalse(handler.matches("RT8400", ComponentType.VOLTAGE_REGULATOR, registry));
        assertTrue(handler.matches("RT8400", ComponentType.LED_DRIVER, registry));
        assertTrue(handler.matches("RT8599", ComponentType.LED_DRIVER, registry));
        assertTrue(handler.matches("RT8600", ComponentType.VOLTAGE_REGULATOR, registry));
    }

    @Test
    void overrideAndRegisteredPatternsDisagree() {
        // CHARACTERIZATION: the override and the patterns the handler registers give different answers.
        // RT7001: the override calls it an IC (isRichtekPart accepts RT[4-9]); no registered IC pattern covers RT7.
        assertTrue(handler.matches("RT7001", ComponentType.IC, registry));
        assertFalse(registry.matchesForCurrentHandler("RT7001", ComponentType.IC));
        // RTQ8501: the override says LED driver, not regulator; the registered regulator pattern ^RTQ[0-9]{4}
        // has no LED exclusion, so by pattern it is also a regulator.
        assertFalse(handler.matches("RTQ8501", ComponentType.VOLTAGE_REGULATOR, registry));
        assertTrue(registry.matchesForCurrentHandler("RTQ8501", ComponentType.VOLTAGE_REGULATOR));
        // RTQ4801: same disagreement.
        assertFalse(handler.matches("RTQ4801", ComponentType.VOLTAGE_REGULATOR, registry));
        assertTrue(registry.matchesForCurrentHandler("RTQ4801", ComponentType.VOLTAGE_REGULATOR));
    }

    @Test
    void registeredPatternsOnRealPartNumbers() {
        assertTrue(registry.matchesForCurrentHandler("RT9013-33GB", ComponentType.VOLTAGE_REGULATOR));
        assertTrue(registry.matchesForCurrentHandler("RT9013-33GB", ComponentType.IC));
        assertTrue(registry.matchesForCurrentHandler("RT4831", ComponentType.LED_DRIVER));
        assertTrue(registry.matchesForCurrentHandler("RTQ2106GQW", ComponentType.VOLTAGE_REGULATOR));
        assertFalse(registry.matchesForCurrentHandler("RT9013-33GB", ComponentType.LED_DRIVER));
        assertFalse(registry.matchesForCurrentHandler("LM358", ComponentType.IC));
    }

    // ---- extractPackageCode -------------------------------------------------------------------------------

    @ParameterizedTest
    @CsvSource({
            "RT8059GQW, QFN",
            "RT9013-33GB, SOT-23-5",
            "RT9013-33GB-TR, SOT-23-5",
            "RT9193-33GB, SOT-23-5",
            "RTQ2106GQW, QFN",
            "rt8059gqw, QFN",
            "RT5785GSP, WLCSP",
            "RT9058GE, SOT-23-6",
    })
    void packageCodeMapped(String mpn, String expected) {
        assertEquals(expected, handler.extractPackageCode(mpn));
    }

    @Test
    void packageCodeGreedyLetterGroupReturnsRawCode() {
        // CHARACTERIZATION (looks wrong): RT6150AGQW has a revision letter A before GQW. The regex takes the first
        // two to three letters ("AGQ"), which is not in the table, so the raw code is returned.
        assertEquals("AGQ", handler.extractPackageCode("RT6150AGQW"));
    }

    @Test
    void packageCodeEmptyWhenAbsentOrNotRichtek() {
        assertEquals("", handler.extractPackageCode(null));
        assertEquals("", handler.extractPackageCode(""));
        assertEquals("", handler.extractPackageCode("RT8059"));
        assertEquals("", handler.extractPackageCode("LM358"));
    }

    // ---- extractSeries ------------------------------------------------------------------------------------

    @ParameterizedTest
    @CsvSource({
            "RT8059GQW, RT8",
            "RT9013-33GB, RT9",
            "RT6150AGQW, RT6",
            "RT5785GQW, RT5",
            "RT4831, RT4",
            "RTQ2106GQW, RTQ",
            "rt9193, RT9",
            "RT7001, RT7",
    })
    void seriesExtracted(String mpn, String expected) {
        assertEquals(expected, handler.extractSeries(mpn));
    }

    @Test
    void seriesEmptyForUnknownShapes() {
        assertEquals("", handler.extractSeries(null));
        assertEquals("", handler.extractSeries(""));
        assertEquals("", handler.extractSeries("LM358"));
        assertEquals("", handler.extractSeries("RT3001"));
        // RTQ needs 7 characters.
        assertEquals("", handler.extractSeries("RTQ21"));
    }

    // ---- isOfficialReplacement ----------------------------------------------------------------------------

    @Test
    void sameBasePartWithOtherPackageIsReplacement() {
        assertTrue(handler.isOfficialReplacement("RT8059GQW", "RT8059GSP"));
        assertTrue(handler.isOfficialReplacement("RT9013-33GB", "RT9013-18GB"));
    }

    @Test
    void automotiveAndCommercialVersionsAreReplacements() {
        assertTrue(handler.isOfficialReplacement("RT6150", "RTQ6150"));
        assertTrue(handler.isOfficialReplacement("RTQ6150GQW", "RT6150GQW"));
        assertTrue(handler.isOfficialReplacement("RTQ2106GQW", "RTQ2106GSP"));
    }

    @Test
    void differentBaseOrSeriesIsNotReplacement() {
        assertFalse(handler.isOfficialReplacement("RT8059GQW", "RT8070GQW"));
        assertFalse(handler.isOfficialReplacement("RT9013-33GB", "RT9193-33GB"));
        assertFalse(handler.isOfficialReplacement("RT8059GQW", "RT9059GQW"));
        assertFalse(handler.isOfficialReplacement("LM358", "LM358"));
        assertFalse(handler.isOfficialReplacement("RTQ6150", "RT6151"));
    }

    @Test
    void replacementNullArguments() {
        assertFalse(handler.isOfficialReplacement(null, "RT8059GQW"));
        assertFalse(handler.isOfficialReplacement("RT8059GQW", null));
    }

    @Test
    void replacementThrowsOnShortRtqInput() {
        // CHARACTERIZATION (looks wrong): areEquivalentParts takes substring(3, 7) of an RTQ part without a length
        // check, so a short RTQ string throws instead of answering false.
        assertThrows(StringIndexOutOfBoundsException.class, () -> handler.isOfficialReplacement("RTQ21", "RT2106"));
    }

    // ---- public helpers -----------------------------------------------------------------------------------

    @Test
    void seriesDescriptions() {
        assertEquals("LED Drivers/Backlight Controllers", handler.getSeriesDescription("RT4"));
        assertEquals("DC-DC Converters", handler.getSeriesDescription("RT5"));
        assertEquals("High-Efficiency DC-DC Converters", handler.getSeriesDescription("RT6"));
        assertEquals("DC-DC Converters/LED Drivers", handler.getSeriesDescription("RT8"));
        assertEquals("LDO/Linear Regulators", handler.getSeriesDescription("RT9"));
        assertEquals("Automotive Grade", handler.getSeriesDescription("RTQ"));
        assertEquals("", handler.getSeriesDescription("RT7"));
        // The lookup is case sensitive.
        assertEquals("", handler.getSeriesDescription("rt9"));
    }

    @Test
    void automotiveGrade() {
        assertTrue(handler.isAutomotiveGrade("RTQ2106GQW"));
        assertTrue(handler.isAutomotiveGrade("rtq6360"));
        assertTrue(handler.isAutomotiveGrade("RT8059-AEC"));
        assertFalse(handler.isAutomotiveGrade("RT8059GQW"));
        assertFalse(handler.isAutomotiveGrade(null));
    }

    @Test
    void batteryCharger() {
        assertTrue(handler.isBatteryCharger("RT9455GQW"));
        assertTrue(handler.isBatteryCharger("RT9466GQW"));
        assertTrue(handler.isBatteryCharger("rt9467"));
        assertTrue(handler.isBatteryCharger("RTQ9455"));
        assertFalse(handler.isBatteryCharger("RT9013-33GB"));
        assertFalse(handler.isBatteryCharger(null));
    }
}
