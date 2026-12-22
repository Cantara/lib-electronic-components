package no.cantara.electronic.component.lib;

import no.cantara.electronic.component.ElectronicPart;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The number {@link ComponentValueStandardizer#standardize} reads from a value text, and the value
 * {@link ParametricSearch} compares. Before: {@code 4k7} and {@code 4u7} were no value, {@code 100nF} asked for as a
 * resistor was 100 nano-ohm, the micro sign U+00B5 was not read, a call without a type threw (and ParametricSearch
 * swallowed it), and ParametricSearch read {@code 4k7} as 4000.
 */
class ComponentValueNumericTest {

    private final ComponentValueStandardizer standardizer = new ComponentValueStandardizer();

    private double value(String text, ComponentType type) {
        ComponentValueStandardizer.StandardizedValue v = standardizer.standardize(text, type);
        assertTrue(v.isValid(), text + " should be read");
        return v.value().doubleValue();
    }

    private boolean invalid(String text, ComponentType type) {
        return !standardizer.standardize(text, type).isValid();
    }

    @Test
    @DisplayName("the letter as the decimal point, in either case")
    void letterAsDecimalPoint() {
        assertEquals(4_700, value("4k7", ComponentType.RESISTOR), 1e-9);
        assertEquals(4_700, value("4K7", ComponentType.RESISTOR), 1e-9);
        assertEquals(2.2, value("2R2", ComponentType.RESISTOR), 1e-9);
        assertEquals(2.2, value("2r2", ComponentType.RESISTOR), 1e-9);
        assertEquals(1_500_000, value("1M5", ComponentType.RESISTOR), 1e-6);
        assertEquals(100, value("100R", ComponentType.RESISTOR), 1e-9);
        assertEquals(4.7e-6, value("4u7", ComponentType.CAPACITOR), 1e-15);
        assertEquals(4.7e-9, value("4n7", ComponentType.CAPACITOR), 1e-18);
        assertEquals(2.2e-12, value("2p2", ComponentType.CAPACITOR), 1e-21);
        assertEquals(4.7e-6, value("4\u00B57", ComponentType.INDUCTOR), 1e-15);
    }

    @Test
    @DisplayName("both micro signs: U+00B5 (micro sign) and U+03BC (Greek mu)")
    void microSigns() {
        assertEquals(10e-6, value("10\u00B5F", ComponentType.CAPACITOR), 1e-15);
        assertEquals(10e-6, value("10\u03BCF", ComponentType.CAPACITOR), 1e-15);
        assertEquals(4.7e-6, value("4.7uF", ComponentType.CAPACITOR), 1e-15);
    }

    @Test
    @DisplayName("a unit or letter that is not the type's gives no value: unknown is empty, never a guess")
    void otherTypesUnitIsNoValue() {
        assertTrue(invalid("100nF", ComponentType.RESISTOR));
        assertTrue(invalid("10uH", ComponentType.CAPACITOR));
        assertTrue(invalid("4u7", ComponentType.RESISTOR));
        assertTrue(invalid("4k7", ComponentType.CAPACITOR));
        assertEquals(100e-9, value("100nF", ComponentType.CAPACITOR), 1e-18);
        assertEquals("F", standardizer.standardize("100nF", ComponentType.CAPACITOR).unit());
    }

    @Test
    @DisplayName("text around the value is no value; a call without a type reads the number and throws nothing")
    void strictAndUntyped() {
        assertFalse(standardizer.standardize("10K, 0402", ComponentType.RESISTOR).isValid());
        assertFalse(standardizer.standardize("4.7uF 16V", ComponentType.CAPACITOR).isValid());
        ComponentValueStandardizer.StandardizedValue untyped = standardizer.standardize("4k7", null);
        assertTrue(untyped.isValid());
        assertEquals(0, new BigDecimal("4700").compareTo(untyped.value()));
        assertEquals("", untyped.unit());
    }

    @Test
    @DisplayName("ParametricSearch reads 4k7 as 4.7k, not 4k")
    void parametricSearchLetterAsDecimalPoint() {
        List<ElectronicPart> parts = List.of(
                new ElectronicPart().setMpn("A").addSpec("resistance", "4k7"),
                new ElectronicPart().setMpn("B").addSpec("resistance", "4k"));
        List<ElectronicPart> found = ParametricSearch.search(parts).min("resistance", "4.5k").find();
        assertEquals(List.of("A"), found.stream().map(ElectronicPart::getMpn).toList());
        assertTrue(ParametricSearch.meets(parts.get(0), "resistance", "= 4.7k")
                || ParametricSearch.meets(parts.get(0), "resistance", "4.6k..4.8k"));
    }
}
