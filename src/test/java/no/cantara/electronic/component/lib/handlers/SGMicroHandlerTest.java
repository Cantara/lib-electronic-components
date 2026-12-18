package no.cantara.electronic.component.lib.handlers;

import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.PatternRegistry;
import no.cantara.electronic.component.lib.manufacturers.SGMicroHandler;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Characterization test for SGMicroHandler (step S08 of the refactor plan).
 * <p>
 * It pins what the handler does today. Where the behaviour looks wrong, the test says so in a comment and still
 * asserts the current value. Production code is not changed by this step.
 */
class SGMicroHandlerTest {

    private static SGMicroHandler handler;
    private static PatternRegistry registry;

    @BeforeAll
    static void setUp() {
        handler = new SGMicroHandler();
        registry = new PatternRegistry();
        registry.setCurrentHandlerClass(SGMicroHandler.class);
        handler.initializePatterns(registry);
    }

    @Test
    void declaredTypes() {
        assertEquals(Set.of(ComponentType.IC, ComponentType.VOLTAGE_REGULATOR, ComponentType.OPAMP),
                handler.getSupportedTypes());
        assertTrue(handler.getManufacturerTypes().isEmpty());
        assertEquals(Set.of(ComponentType.IC, ComponentType.VOLTAGE_REGULATOR, ComponentType.OPAMP),
                registry.getSupportedTypes());
    }

    // ---- matches(): the override --------------------------------------------------------------------------

    @ParameterizedTest
    @ValueSource(strings = {"SGM2019-3.3YN5G/TR", "SGM2036", "SGM6603AYTD6G/TR", "SGM6132", "sgm2019-3.3yn5g/tr"})
    void ldoAndDcDcMatchVoltageRegulatorAndIc(String mpn) {
        assertTrue(handler.matches(mpn, ComponentType.VOLTAGE_REGULATOR, registry), mpn);
        assertTrue(handler.matches(mpn, ComponentType.IC, registry), mpn);
        assertFalse(handler.matches(mpn, ComponentType.OPAMP, registry), mpn);
    }

    @ParameterizedTest
    @ValueSource(strings = {"SGM8051XN5G/TR", "SGM8262", "SGM8521", "SGM8000", "SGM8599"})
    void opAmpsMatchOpampAndIc(String mpn) {
        assertTrue(handler.matches(mpn, ComponentType.OPAMP, registry), mpn);
        assertTrue(handler.matches(mpn, ComponentType.IC, registry), mpn);
        assertFalse(handler.matches(mpn, ComponentType.VOLTAGE_REGULATOR, registry), mpn);
    }

    @ParameterizedTest
    @ValueSource(strings = {"SGM8711", "SGM8722", "SGM4567", "SGM58031"})
    void otherSeriesMatchIcOnly(String mpn) {
        // Comparators (SGM87xx and up), SGM4xxx and SGM58xxx are only ICs: there is no comparator type.
        assertTrue(handler.matches(mpn, ComponentType.IC, registry), mpn);
        assertFalse(handler.matches(mpn, ComponentType.OPAMP, registry), mpn);
        assertFalse(handler.matches(mpn, ComponentType.VOLTAGE_REGULATOR, registry), mpn);
    }

    @Test
    void opampBoundary() {
        assertTrue(handler.matches("SGM8599", ComponentType.OPAMP, registry));
        assertFalse(handler.matches("SGM8600", ComponentType.OPAMP, registry));
        assertFalse(handler.matches("SGM8700", ComponentType.OPAMP, registry));
    }

    @Test
    void nonSgmPartsMatchNothing() {
        for (ComponentType type : ComponentType.values()) {
            assertFalse(handler.matches("LM358", type, registry), "LM358 " + type);
            assertFalse(handler.matches("RT8059GQW", type, registry), "RT8059GQW " + type);
        }
    }

    @Test
    void nullArgumentsDoNotMatch() {
        assertFalse(handler.matches(null, ComponentType.IC, registry));
        assertFalse(handler.matches("SGM2019", null, registry));
    }

    @Test
    void typesOutsideTheDeclaredSetMatchNothing() {
        assertFalse(handler.matches("SGM2019", ComponentType.RESISTOR, registry));
        assertFalse(handler.matches("SGM2019", ComponentType.LED_DRIVER, registry));
    }

    @Test
    void overrideAndRegisteredPatternsDisagree() {
        // CHARACTERIZATION: SGM3001 is an IC by the override (any SGM plus 4 or 5 digits) but no registered pattern
        // covers an SGM3 part.
        assertTrue(handler.matches("SGM3001", ComponentType.IC, registry));
        assertFalse(registry.matchesForCurrentHandler("SGM3001", ComponentType.IC));
        // The registered patterns agree on the documented series.
        assertTrue(registry.matchesForCurrentHandler("SGM2019-3.3YN5G/TR", ComponentType.VOLTAGE_REGULATOR));
        assertTrue(registry.matchesForCurrentHandler("SGM8051XN5G/TR", ComponentType.OPAMP));
        assertTrue(registry.matchesForCurrentHandler("SGM8711", ComponentType.IC));
        assertFalse(registry.matchesForCurrentHandler("SGM8711", ComponentType.OPAMP));
    }

    // ---- extractPackageCode -------------------------------------------------------------------------------

    @ParameterizedTest
    @CsvSource({
            "SGM2019-3.3YN5G/TR, SOT-23-5",
            "SGM8051XN5G/TR, SC70-5",
            "SGM6603AYTD6G/TR, DFN-6",
            "SGM6132YQN16G/TR, QFN-16",
            "SGM8262YS8G/TR, SOIC-8",
            "SGM8262XS8G/TR, MSOP-8",
            "SGM2019-1.8UTD, WLCSP",
            "sgm8051xn5g/tr, SC70-5",
    })
    void packageCodeMapped(String mpn, String expected) {
        assertEquals(expected, handler.extractPackageCode(mpn));
    }

    @Test
    void packageCodeUnmappedReturnsRawLetters() {
        // CHARACTERIZATION: a code that is not in the table comes back as the raw letters and digits.
        assertEquals("YUDH4", handler.extractPackageCode("SGM2036-3.0YUDH4G/TR"));
    }

    @Test
    void packageCodeEmptyWhenAbsent() {
        assertEquals("", handler.extractPackageCode(null));
        assertEquals("", handler.extractPackageCode(""));
        assertEquals("", handler.extractPackageCode("SGM2019"));
    }

    // ---- extractSeries ------------------------------------------------------------------------------------

    @ParameterizedTest
    @CsvSource({
            "SGM2019-3.3YN5G/TR, SGM2",
            "SGM4567, SGM4",
            "SGM58031, SGM58",
            "SGM6603AYTD6G/TR, SGM6",
            "SGM8051XN5G/TR, SGM8",
            "sgm8711, SGM8",
    })
    void seriesExtracted(String mpn, String expected) {
        assertEquals(expected, handler.extractSeries(mpn));
    }

    @Test
    void seriesEdgeCases() {
        // SGM58 needs 8 characters; a 7 character SGM58xx falls back to the four character prefix.
        assertEquals("SGM5", handler.extractSeries("SGM5803"));
        assertEquals("", handler.extractSeries(null));
        assertEquals("", handler.extractSeries(""));
        assertEquals("", handler.extractSeries("SGM"));
        assertEquals("", handler.extractSeries("LM358"));
    }

    // ---- isOfficialReplacement ----------------------------------------------------------------------------

    @Test
    void sameBasePartWithOtherVoltageOrPackageIsReplacement() {
        assertTrue(handler.isOfficialReplacement("SGM2019-3.3YN5G/TR", "SGM2019-1.8XN5G/TR"));
        assertTrue(handler.isOfficialReplacement("SGM8051XN5G/TR", "SGM8051YN5G/TR"));
        assertTrue(handler.isOfficialReplacement("SGM58031", "SGM58031YS8"));
    }

    @Test
    void differentBaseOrSeriesIsNotReplacement() {
        assertFalse(handler.isOfficialReplacement("SGM2019", "SGM2036"));
        assertFalse(handler.isOfficialReplacement("SGM8051", "SGM8262"));
        assertFalse(handler.isOfficialReplacement("SGM2019", "SGM6603"));
        assertFalse(handler.isOfficialReplacement("LM358", "LM358"));
        // The five-digit SGM58xxx parts differ by base.
        assertFalse(handler.isOfficialReplacement("SGM58031", "SGM58032"));
    }

    @Test
    void replacementNullArguments() {
        assertFalse(handler.isOfficialReplacement(null, "SGM2019"));
        assertFalse(handler.isOfficialReplacement("SGM2019", null));
    }

    // ---- public helpers -----------------------------------------------------------------------------------

    @Test
    void seriesDescriptions() {
        assertEquals("LDO Regulators", handler.getSeriesDescription("SGM2"));
        assertEquals("ADCs/DACs/Analog Switches", handler.getSeriesDescription("SGM4"));
        assertEquals("High-Precision ADCs", handler.getSeriesDescription("SGM58"));
        assertEquals("DC-DC Converters", handler.getSeriesDescription("SGM6"));
        assertEquals("Op-Amps/Comparators", handler.getSeriesDescription("SGM8"));
        assertEquals("", handler.getSeriesDescription("SGM3"));
        assertEquals("", handler.getSeriesDescription("sgm2"));
    }

    @Test
    void partKindHelpers() {
        assertTrue(handler.isOpAmpPart("SGM8051"));
        assertTrue(handler.isOpAmpPart("sgm8262"));
        assertFalse(handler.isOpAmpPart("SGM8711"));
        assertFalse(handler.isOpAmpPart(null));

        assertTrue(handler.isComparatorPart("SGM8711"));
        assertTrue(handler.isComparatorPart("SGM8722"));
        assertFalse(handler.isComparatorPart("SGM8051"));
        assertFalse(handler.isComparatorPart(null));

        assertTrue(handler.isLDOPart("SGM2019-3.3YN5G/TR"));
        assertFalse(handler.isLDOPart("SGM6603"));
        assertFalse(handler.isLDOPart(null));

        assertTrue(handler.isDCDCPart("SGM6603AYTD6G/TR"));
        assertFalse(handler.isDCDCPart("SGM2019"));
        assertFalse(handler.isDCDCPart(null));
    }
}
