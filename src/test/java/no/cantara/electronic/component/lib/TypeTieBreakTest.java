package no.cantara.electronic.component.lib;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Stream;

import static no.cantara.electronic.component.lib.ComponentType.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The tie-break rule of {@link TypeTieBreak}: a descendant wins, a longer name wins over the name it extends, the
 * table decides the measured families, a single candidate is unchanged, and the order of the candidates never matters.
 */
class TypeTieBreakTest {

    private static final int PERMUTATIONS = 100;

    /**
     * Every tie family measured on the golden-master corpus (detector, determineSpecificType, MPNUtils and the
     * LM358 rule), as "winner, then the candidates it wins over". When the corpus grows and a new family appears,
     * add it here and, if steps 1 and 2 of the rule do not decide it, add a line to the table in TypeTieBreak.
     */
    static Stream<List<ComponentType>> measuredFamilies() {
        return Stream.of(
                // step 1: descendant in the getBaseType chain
                List.of(OPAMP_TI, OPAMP),
                List.of(VOLTAGE_REGULATOR_LINEAR_ST, VOLTAGE_REGULATOR),
                List.of(LED_DRIVER_MEANWELL, LED_DRIVER),
                // step 2: longer name over the name it extends
                List.of(MEMORY_FLASH_WINBOND, MEMORY_FLASH),
                List.of(TEMPERATURE_SENSOR_TI, TEMPERATURE_SENSOR),
                List.of(TEMPERATURE_SENSOR_AD, TEMPERATURE_SENSOR),
                List.of(TEMPERATURE_SENSOR_MAXIM, TEMPERATURE_SENSOR),
                List.of(VOLTAGE_REGULATOR_TOSHIBA, VOLTAGE_REGULATOR),
                // steps 1 or 2 first, then the table
                List.of(POWER_SUPPLY_AC_DC_MEANWELL, POWER_SUPPLY_AC_DC, POWER_SUPPLY_MEANWELL),
                List.of(POWER_SUPPLY_DC_DC_MEANWELL, POWER_SUPPLY_DC_DC, POWER_SUPPLY_MEANWELL),
                List.of(TEMPERATURE_SENSOR_AD, DAC_AD, TEMPERATURE_SENSOR),
                List.of(VOLTAGE_REGULATOR_MAXIM, VOLTAGE_REGULATOR, BATTERY_MANAGEMENT_MAXIM),
                // step 3: the table
                List.of(ACCELEROMETER, GYROSCOPE, MAGNETOMETER),
                List.of(ACCELEROMETER, GYROSCOPE),
                List.of(ACCELEROMETER_BOSCH, GYROSCOPE_BOSCH),
                List.of(TEMPERATURE_SENSOR, HUMIDITY_SENSOR, PRESSURE_SENSOR),
                List.of(TEMPERATURE_SENSOR, HUMIDITY_SENSOR),
                List.of(MAGNETOMETER, SENSOR),
                List.of(OPAMP_TI, ANALOG_IC),
                List.of(VOLTAGE_REGULATOR_LINEAR_TI, ANALOG_IC),
                List.of(IC, LOGIC_IC),
                List.of(TEMPERATURE_SENSOR_AD, DAC_AD),
                List.of(VOLTAGE_REGULATOR_MAXIM, BATTERY_MANAGEMENT_MAXIM),
                List.of(MICROCONTROLLER_ATMEL, MCU_ATMEL),
                List.of(MICROCONTROLLER_CYPRESS, MCU_CYPRESS),
                List.of(MICROCONTROLLER_INFINEON, MCU_INFINEON),
                List.of(MICROCONTROLLER_NXP, MCU_NXP),
                List.of(MICROCONTROLLER_RENESAS, MCU_RENESAS),
                List.of(MICROCONTROLLER_SILICON_LABS, MCU_SILICON_LABS),
                List.of(MICROCONTROLLER_ESPRESSIF, MCU_ESPRESSIF),
                List.of(MICROCONTROLLER_ESPRESSIF, MCU_ESPRESSIF, ESP8266_SOC),
                List.of(MICROCONTROLLER_ESPRESSIF, MCU_ESPRESSIF, ESP32_SOC),
                List.of(MICROCONTROLLER_ESPRESSIF, MCU_ESPRESSIF, ESP32_S3_SOC),
                List.of(MICROCONTROLLER_ESPRESSIF, MCU_ESPRESSIF, ESP32_C3_SOC),
                List.of(POWER_SUPPLY_AC_DC_MEANWELL, POWER_SUPPLY_MEANWELL),
                List.of(POWER_SUPPLY_DC_DC_MEANWELL, POWER_SUPPLY_MEANWELL),
                List.of(LED_DRIVER_MEANWELL, POWER_SUPPLY_MEANWELL),
                List.of(RELAY_POWER, RELAY_OMRON),
                List.of(RELAY_SIGNAL, RELAY_OMRON),
                List.of(RELAY_SSR, RELAY_OMRON),
                List.of(SWITCH_MICRO, SWITCH_OMRON),
                List.of(SWITCH_SLIDE, SWITCH_OMRON),
                List.of(SWITCH_TACT, SWITCH_OMRON),
                List.of(SENSOR_FLOW_OMRON, SENSOR_OMRON),
                List.of(SENSOR_OPTICAL_OMRON, SENSOR_OMRON),
                List.of(SENSOR_PROXIMITY_OMRON, SENSOR_OMRON),
                List.of(OSCILLATOR_TCXO_NDK, CRYSTAL_NDK),
                List.of(OSCILLATOR_OCXO_NDK, CRYSTAL_NDK),
                List.of(OSCILLATOR_VCXO_NDK, OSCILLATOR_NDK),
                List.of(RESISTOR_CHIP_VISHAY, RESISTOR_THT_VISHAY),
                List.of(RESISTOR_CHIP_YAGEO, RESISTOR_THT_YAGEO),
                List.of(VOLTAGE_REGULATOR_LINEAR_ON, VOLTAGE_REGULATOR_SWITCHING_ON));
    }

    @Test
    void descendantInTheBaseTypeChainWins() {
        assertSame(OPAMP, OPAMP_TI.getBaseType(), "premise: OPAMP_TI descends from OPAMP");
        assertSame(OPAMP_TI, TypeTieBreak.pick(List.of(OPAMP, OPAMP_TI)));

        assertSame(POWER_SUPPLY, POWER_SUPPLY_AC_DC_MEANWELL.getBaseType());
        assertSame(POWER_SUPPLY_AC_DC_MEANWELL, TypeTieBreak.pick(List.of(POWER_SUPPLY, POWER_SUPPLY_AC_DC_MEANWELL)));

        assertSame(VOLTAGE_REGULATOR, VOLTAGE_REGULATOR_LINEAR_ST.getBaseType());
        assertSame(VOLTAGE_REGULATOR_LINEAR_ST,
                TypeTieBreak.pick(List.of(VOLTAGE_REGULATOR, VOLTAGE_REGULATOR_LINEAR_ST)));

        // two links: SENSOR_FLOW_OMRON -> SENSOR_FLOW -> ... is walked, not only the direct base type
        assertTrue(TypeTieBreak.isDescendantOf(SENSOR_FLOW_OMRON, SENSOR_FLOW));
        assertFalse(TypeTieBreak.isDescendantOf(SENSOR_FLOW, SENSOR_FLOW_OMRON));
        assertFalse(TypeTieBreak.isDescendantOf(OPAMP, OPAMP), "a type is not its own descendant");
    }

    @Test
    void longerNameWinsOverTheNameItExtends() {
        // getBaseType does not link these, so step 1 cannot decide them
        assertFalse(TypeTieBreak.isDescendantOf(MEMORY_FLASH_WINBOND, MEMORY_FLASH));
        assertSame(MEMORY_FLASH_WINBOND, TypeTieBreak.pick(List.of(MEMORY_FLASH, MEMORY_FLASH_WINBOND)));
        assertSame(TEMPERATURE_SENSOR_MAXIM, TypeTieBreak.pick(List.of(TEMPERATURE_SENSOR_MAXIM, TEMPERATURE_SENSOR)));
        assertSame(MEMORY_FLASH_WINBOND, TypeTieBreak.pick(List.of(MEMORY, MEMORY_FLASH, MEMORY_FLASH_WINBOND)));

        // a name that merely starts with the same letters is not an extension
        assertFalse(TypeTieBreak.extendsNameOf(LOGIC_IC, IC));
        assertFalse(TypeTieBreak.extendsNameOf(SENSOR_OMRON, SENSOR_FLOW));
    }

    @Test
    void ledDriverDoesNotWinOverLedByName() {
        assertFalse(TypeTieBreak.extendsNameOf(LED_DRIVER, LED));
        assertFalse(TypeTieBreak.extendsNameOf(LED_DRIVER_MEANWELL, LED));
        assertTrue(TypeTieBreak.extendsNameOf(LED_ROHM, LED), "a manufacturer LED type still extends LED");
        assertEquals(EnumSet.of(LED, LED_DRIVER), TypeTieBreak.narrow(List.of(LED_DRIVER, LED)),
                "undecided by rule: falls to declaration order");
        assertSame(LED, TypeTieBreak.pick(List.of(LED_DRIVER, LED)));
    }

    @ParameterizedTest
    @MethodSource("measuredFamilies")
    void everyMeasuredFamilyIsDecidedByARuleAndNotByDeclarationOrder(List<ComponentType> family) {
        ComponentType expectedWinner = family.get(0);
        assertEquals(EnumSet.of(expectedWinner), TypeTieBreak.narrow(family),
                "steps 1 to 3 must leave exactly the documented winner for " + family);
        assertSame(expectedWinner, TypeTieBreak.pick(family));
    }

    @ParameterizedTest
    @MethodSource("measuredFamilies")
    void sameAnswerForEveryOrderOfAMeasuredFamily(List<ComponentType> family) {
        ComponentType expected = TypeTieBreak.pick(family);
        Random random = new Random(family.hashCode());
        List<ComponentType> shuffled = new ArrayList<>(family);
        for (int i = 0; i < PERMUTATIONS; i++) {
            Collections.shuffle(shuffled, random);
            assertSame(expected, TypeTieBreak.pick(shuffled), "order " + shuffled);
        }
    }

    @Test
    void sameAnswerForEveryOrderOfRandomCandidateSets() {
        ComponentType[] all = ComponentType.values();
        Random random = new Random(20261218L);
        for (int round = 0; round < 300; round++) {
            List<ComponentType> candidates = new ArrayList<>();
            int size = 2 + random.nextInt(7);
            for (int i = 0; i < size; i++) {
                candidates.add(all[random.nextInt(all.length)]); // duplicates on purpose
            }
            ComponentType expected = TypeTieBreak.pick(candidates);
            assertTrue(candidates.contains(expected), "the winner is one of the candidates: " + candidates);
            for (int i = 0; i < PERMUTATIONS; i++) {
                Collections.shuffle(candidates, random);
                assertSame(expected, TypeTieBreak.pick(candidates), "order " + candidates);
            }
            // the same candidates as an unordered Set.of (its iteration order differs between JVM runs)
            assertSame(expected, TypeTieBreak.pick(Set.copyOf(candidates)));
        }
    }

    @Test
    void sameAnswerForEveryOrderOfAllTypesOfOneFamilyName() {
        // large realistic sets: every type whose name starts with the same word
        for (String prefix : List.of("SENSOR", "POWER_SUPPLY", "VOLTAGE_REGULATOR", "MEMORY", "LED", "MICROCONTROLLER",
                "MCU", "OSCILLATOR", "RELAY", "SWITCH", "RESISTOR", "TEMPERATURE_SENSOR")) {
            List<ComponentType> candidates = new ArrayList<>();
            for (ComponentType type : ComponentType.values()) {
                if (type.name().startsWith(prefix)) {
                    candidates.add(type);
                }
            }
            ComponentType expected = TypeTieBreak.pick(candidates);
            assertTrue(candidates.contains(expected));
            Random random = new Random(prefix.hashCode());
            for (int i = 0; i < PERMUTATIONS; i++) {
                Collections.shuffle(candidates, random);
                assertSame(expected, TypeTieBreak.pick(candidates), prefix + " order " + candidates);
            }
        }
    }

    @Test
    void singleCandidateIsReturnedUnchanged() {
        for (ComponentType type : ComponentType.values()) {
            assertSame(type, TypeTieBreak.pick(List.of(type)));
            assertSame(type, TypeTieBreak.pick(Arrays.asList(type, type)), "a duplicate is one candidate");
            assertEquals(EnumSet.of(type), TypeTieBreak.narrow(List.of(type)));
        }
    }

    @Test
    void emptyAndNullGiveNull() {
        assertNull(TypeTieBreak.pick(List.of()));
        assertNull(TypeTieBreak.pick(null));
        assertNull(TypeTieBreak.pick(Collections.singletonList(null)));
        assertSame(OPAMP, TypeTieBreak.pick(Arrays.asList(null, OPAMP)), "null elements are ignored");
    }

    @Test
    void unmeasuredFamilyFallsBackToDeclarationOrder() {
        // RESISTOR and CAPACITOR have no relation in any step; RESISTOR is declared first
        assertTrue(RESISTOR.ordinal() < CAPACITOR.ordinal(), "premise");
        assertEquals(EnumSet.of(RESISTOR, CAPACITOR), TypeTieBreak.narrow(List.of(CAPACITOR, RESISTOR)));
        assertSame(RESISTOR, TypeTieBreak.pick(List.of(CAPACITOR, RESISTOR)));
        assertSame(RESISTOR, TypeTieBreak.pick(List.of(RESISTOR, CAPACITOR)));
    }

    @Test
    void theWinnerDoesNotDependOnUnrelatedCandidates() {
        // a table loser stays a loser when a third, unrelated type is also a candidate
        assertSame(RELAY_SSR, TypeTieBreak.pick(List.of(RELAY_OMRON, RELAY_SSR, RELAY)));
        assertEquals(EnumSet.of(RELAY_SSR, CAPACITOR), TypeTieBreak.narrow(List.of(RELAY_OMRON, CAPACITOR, RELAY_SSR)));
    }
}
