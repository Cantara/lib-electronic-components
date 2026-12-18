package no.cantara.electronic.component.lib;

import java.util.Collection;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;

import static no.cantara.electronic.component.lib.ComponentType.*;

/**
 * The one place that decides which {@link ComponentType} wins when several candidates are tied.
 *
 * <h2>Why this class exists</h2>
 * Type detection collects candidate types from a handler's {@code getSupportedTypes()}. Handlers return
 * {@code Set.of(...)}, and the iteration order of such a set changes from one JVM run to the next. Code that
 * returned "the first match" therefore gave different answers for the same part number in different runs.
 * Every such site now collects its tied candidates and asks {@link #pick(Collection)}. The answer depends only on
 * <em>which</em> types are candidates, never on the order they arrive in.
 *
 * <h2>The rule</h2>
 * {@link #pick(Collection)} applies four steps, each to the candidates the previous step left:
 * <ol>
 *   <li><b>A descendant wins over its ancestor ({@link ComponentType#getBaseType()} chain).</b>
 *       {@code OPAMP_TI} over {@code OPAMP}, {@code POWER_SUPPLY_AC_DC_MEANWELL} over {@code POWER_SUPPLY}.</li>
 *   <li><b>A longer name wins over the name it extends.</b> {@code X_SUFFIX} wins over {@code X}:
 *       {@code MEMORY_FLASH_WINBOND} over {@code MEMORY_FLASH}, {@code TEMPERATURE_SENSOR_MAXIM} over
 *       {@code TEMPERATURE_SENSOR}, {@code VOLTAGE_REGULATOR_LINEAR_ST} over {@code VOLTAGE_REGULATOR}.
 *       This step exists because {@code getBaseType()} does not link many manufacturer types to the type whose
 *       name they extend (for example {@code MEMORY_FLASH_WINBOND.getBaseType()} is itself). One pair is excluded:
 *       {@code LED_DRIVER...} does not win over {@code LED}, because an LED driver is not a kind of LED.</li>
 *   <li><b>The table below.</b> One line per tie family that steps 1 and 2 leave undecided on the golden-master
 *       corpus ({@code src/test/resources/golden}). A line says "the first type wins over the others" and gives
 *       the reason. The choice is made by rule, not by proof that it is the right type for every part.</li>
 *   <li><b>Declaration order.</b> If candidates still remain tied (a family nobody has measured yet), the one
 *       declared first in {@link ComponentType} wins. This is arbitrary but stable. When such a family turns up,
 *       add a table line for it; {@code TypeTieBreakTest} fails when a corpus family reaches this step.</li>
 * </ol>
 * A single candidate is returned unchanged. The result is always one of the candidates.
 *
 * <h2>Who uses it</h2>
 * <ul>
 *   <li>{@link ComponentTypeDetector#determineComponentType(String)} and
 *       {@link ComponentTypeDetector#determineSpecificType(String)}: among the matched types that no other matched
 *       type is "more specific" than (the detector's own preference comes first, this class breaks what is left),
 *       and among the op-amp types of the LM358 rule.</li>
 *   <li>{@link MPNUtils#getComponentType(String)}: among the types with the top specificity score of the first
 *       handler (class-name order) that reaches that score.</li>
 * </ul>
 * Related ordering rule, kept where the data lives: {@link PatternRegistry#getPattern(ComponentType)} returns the
 * first pattern registered for the type (registration order), see its Javadoc.
 */
final class TypeTieBreak {

    /** winner -> the types it wins over (step 3). */
    private static final Map<ComponentType, EnumSet<ComponentType>> WINS_OVER = new EnumMap<>(ComponentType.class);

    static {
        // --- combined sensors: no combined type exists, so one member has to stand for the part -----------------
        // 6- and 9-axis motion sensors (ICM-206xx, ICM-209xx). ACCELEROMETER is the member the sensor similarity
        // calculator applies to, so pairs of these parts stay on that calculator.
        prefer(ACCELEROMETER, GYROSCOPE, MAGNETOMETER);
        // Bosch BMI055/BMI088/BMI160/BMI270 (accelerometer + gyroscope). Same reason.
        prefer(ACCELEROMETER_BOSCH, GYROSCOPE_BOSCH);
        // Humidity/temperature (SHT3x, SHT4x) and humidity/pressure/temperature (BME280, BME68x) sensors.
        // TEMPERATURE_SENSOR is the member the sensor similarity calculator applies to.
        prefer(TEMPERATURE_SENSOR, HUMIDITY_SENSOR, PRESSURE_SENSOR);
        // AKM AK099xx and Honeywell HMC58xx compasses: the function type over the catch-all SENSOR.
        prefer(MAGNETOMETER, SENSOR);

        // --- a function type wins over a category type --------------------------------------------------------
        // LM324 and friends: an op-amp, not just "an analog IC".
        prefer(OPAMP_TI, ANALOG_IC);
        // LM78xx/LM79xx: a linear regulator, not just "an analog IC".
        prefer(VOLTAGE_REGULATOR_LINEAR_TI, ANALOG_IC);
        // 54xx, 74xx and CD4xxx logic: the detector already reports 74-series logic as IC, and both isDigitalIC
        // predicates test for IC. Picking LOGIC_IC would make 54xx and CD4xxx parts "not digital".
        prefer(IC, LOGIC_IC);
        // AD590 is a temperature transducer; the DAC pattern of the same handler is too wide.
        prefer(TEMPERATURE_SENSOR_AD, DAC_AD);
        // MAX175xx are DC-DC converters; the battery-management pattern of the same handler is too wide.
        prefer(VOLTAGE_REGULATOR_MAXIM, BATTERY_MANAGEMENT_MAXIM);

        // --- two names for the same thing: MICROCONTROLLER_x and MCU_x ------------------------------------------
        // MICROCONTROLLER_x is what MPNUtils.getComponentType already answers (its score prefers that name).
        prefer(MICROCONTROLLER_ATMEL, MCU_ATMEL);
        prefer(MICROCONTROLLER_CYPRESS, MCU_CYPRESS);
        prefer(MICROCONTROLLER_INFINEON, MCU_INFINEON);
        prefer(MICROCONTROLLER_NXP, MCU_NXP);
        prefer(MICROCONTROLLER_RENESAS, MCU_RENESAS);
        prefer(MICROCONTROLLER_SILICON_LABS, MCU_SILICON_LABS);
        // Espressif also declares per-chip SoC types. Same answer as for the other vendors and as MPNUtils.
        prefer(MICROCONTROLLER_ESPRESSIF, MCU_ESPRESSIF, ESP8266_SOC, ESP32_SOC, ESP32_S3_SOC, ESP32_C3_SOC);

        // --- a function subtype wins over the manufacturer's catch-all type -------------------------------------
        // Mean Well: EDR/HDR/LRS/... are AC-DC, DDR/SD are DC-DC, ELG/HLG/LPV are LED drivers.
        prefer(POWER_SUPPLY_AC_DC_MEANWELL, POWER_SUPPLY_MEANWELL);
        prefer(POWER_SUPPLY_DC_DC_MEANWELL, POWER_SUPPLY_MEANWELL);
        prefer(LED_DRIVER_MEANWELL, POWER_SUPPLY_MEANWELL);
        // Omron relays (G2R/G5RL power, G5V/G6K signal, G3MC/G3NA solid state).
        prefer(RELAY_POWER, RELAY_OMRON);
        prefer(RELAY_SIGNAL, RELAY_OMRON);
        prefer(RELAY_SSR, RELAY_OMRON);
        // Omron switches (D2F micro, SS slide, B3F tactile).
        prefer(SWITCH_MICRO, SWITCH_OMRON);
        prefer(SWITCH_SLIDE, SWITCH_OMRON);
        prefer(SWITCH_TACT, SWITCH_OMRON);
        // Omron sensors (D6F flow, EE-Sx optical, E2E/E2K proximity).
        prefer(SENSOR_FLOW_OMRON, SENSOR_OMRON);
        prefer(SENSOR_OPTICAL_OMRON, SENSOR_OMRON);
        prefer(SENSOR_PROXIMITY_OMRON, SENSOR_OMRON);
        // NDK: NT is a TCXO series, NH an OCXO series, NV a VCXO series; the crystal and plain oscillator
        // patterns of the same handler also accept them.
        prefer(OSCILLATOR_TCXO_NDK, CRYSTAL_NDK);
        prefer(OSCILLATOR_OCXO_NDK, CRYSTAL_NDK);
        prefer(OSCILLATOR_VCXO_NDK, OSCILLATOR_NDK);

        // --- one pattern registered for two sibling types -------------------------------------------------------
        // Vishay CRCW and Yageo RC are chip resistor series; the handlers register the same pattern for THT.
        prefer(RESISTOR_CHIP_VISHAY, RESISTOR_THT_VISHAY);
        prefer(RESISTOR_CHIP_YAGEO, RESISTOR_THT_YAGEO);
        // ON Semiconductor MC78xx/MC79xx, NCP1117 (linear) and MC33063/MC33167/MC33262 (switching) match both.
        // Most of the measured parts are linear regulators, so the three switching controllers get the linear
        // subtype. Both subtypes have the base type VOLTAGE_REGULATOR.
        prefer(VOLTAGE_REGULATOR_LINEAR_ON, VOLTAGE_REGULATOR_SWITCHING_ON);

        assertNoCycle();
    }

    private TypeTieBreak() {
    }

    /**
     * Returns the candidate that wins, or {@code null} for an empty or {@code null} collection.
     * The answer is the same for every iteration order of {@code candidates}; {@code null} elements are ignored.
     */
    static ComponentType pick(Collection<ComponentType> candidates) {
        EnumSet<ComponentType> left = narrow(candidates);
        // Step 4: EnumSet iterates in declaration order.
        return left.isEmpty() ? null : left.iterator().next();
    }

    /**
     * Steps 1 to 3. More than one element in the result means the family is not decided by a rule and
     * {@link #pick(Collection)} falls back to declaration order.
     */
    static EnumSet<ComponentType> narrow(Collection<ComponentType> candidates) {
        EnumSet<ComponentType> left = EnumSet.noneOf(ComponentType.class);
        if (candidates != null) {
            for (ComponentType candidate : candidates) {
                if (candidate != null) {
                    left.add(candidate);
                }
            }
        }
        left = dropLosers(left, Step.BASE_TYPE_CHAIN);
        left = dropLosers(left, Step.NAME_EXTENSION);
        left = dropLosers(left, Step.TABLE);
        return left;
    }

    private enum Step { BASE_TYPE_CHAIN, NAME_EXTENSION, TABLE }

    /** Removes every candidate that another candidate of the same set wins over in the given step. */
    private static EnumSet<ComponentType> dropLosers(EnumSet<ComponentType> candidates, Step step) {
        if (candidates.size() < 2) {
            return candidates;
        }
        EnumSet<ComponentType> kept = EnumSet.noneOf(ComponentType.class);
        for (ComponentType candidate : candidates) {
            boolean loses = false;
            for (ComponentType other : candidates) {
                if (other != candidate && winsOver(other, candidate, step)) {
                    loses = true;
                    break;
                }
            }
            if (!loses) {
                kept.add(candidate);
            }
        }
        // Each step is a strict partial order (the table is checked for cycles), so something always remains.
        return kept.isEmpty() ? candidates : kept;
    }

    private static boolean winsOver(ComponentType winner, ComponentType loser, Step step) {
        switch (step) {
            case BASE_TYPE_CHAIN:
                return isDescendantOf(winner, loser);
            case NAME_EXTENSION:
                return extendsNameOf(winner, loser);
            default:
                EnumSet<ComponentType> losers = WINS_OVER.get(winner);
                return losers != null && losers.contains(loser);
        }
    }

    /** True when {@code ancestor} is reached by walking {@code getBaseType()} up from {@code type}. */
    static boolean isDescendantOf(ComponentType type, ComponentType ancestor) {
        ComponentType current = type;
        // The chain is at most a few links long; the bound only guards against a cycle in getBaseType().
        for (int i = 0; i < 16 && current != null; i++) {
            ComponentType base = current.getBaseType();
            if (base == null || base == current) {
                return false;
            }
            if (base == ancestor) {
                return true;
            }
            current = base;
        }
        return false;
    }

    /** True when the name of {@code type} is the name of {@code shorter} plus {@code _SUFFIX}. */
    static boolean extendsNameOf(ComponentType type, ComponentType shorter) {
        if (shorter == LED && type.name().startsWith("LED_DRIVER")) {
            return false; // an LED driver is not a kind of LED
        }
        return type.name().startsWith(shorter.name() + "_");
    }

    private static void prefer(ComponentType winner, ComponentType... losers) {
        EnumSet<ComponentType> set = WINS_OVER.computeIfAbsent(winner, k -> EnumSet.noneOf(ComponentType.class));
        for (ComponentType loser : losers) {
            set.add(loser);
        }
    }

    /** The table must not say "A over B" and, directly or through other lines, "B over A". */
    private static void assertNoCycle() {
        for (ComponentType start : WINS_OVER.keySet()) {
            EnumSet<ComponentType> reached = EnumSet.noneOf(ComponentType.class);
            EnumSet<ComponentType> frontier = EnumSet.copyOf(WINS_OVER.get(start));
            while (!frontier.isEmpty()) {
                ComponentType next = frontier.iterator().next();
                frontier.remove(next);
                if (next == start) {
                    throw new IllegalStateException("TypeTieBreak table has a cycle through " + start);
                }
                if (reached.add(next) && WINS_OVER.containsKey(next)) {
                    frontier.addAll(WINS_OVER.get(next));
                }
            }
        }
    }
}
