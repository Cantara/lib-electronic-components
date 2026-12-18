package no.cantara.electronic.component.lib.goldenmaster;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Determinism of type detection over the hostile families: part numbers for which the manufacturer's handler matches
 * several tied types, so that "the first match in {@code Set.of} order" used to give different answers in different
 * JVM runs.
 *
 * <p>{@code Set.of} order is fixed inside one JVM, so one JVM cannot show the problem. The test starts
 * {@value #JVMS} fresh JVMs with default options (no pinned identity hash) and requires the same answers from all of
 * them, equal to the documented winners. With the old first-match code each two-way tie agreed between two JVMs only
 * half of the time, so a regression fails here with near certainty.
 *
 * <p>Columns of {@link #EXPECTED}: part number, {@code ComponentTypeDetector.determineComponentType},
 * {@code ComponentTypeDetector.determineSpecificType}, {@code MPNUtils.getComponentType}. The values are what the
 * library answers, by rule (see {@code TypeTieBreak}); they are not a statement that the type is right for the part.
 */
class TieBreakDeterminismTest {

    private static final int JVMS = 3;

    // Column 4 (MPNUtils.getComponentType) is the answer after handlers are matched against their own patterns (S05):
    // for 15 of these part numbers it is more specific than determineComponentType used to allow (for example SENSOR
    // became ACCELEROMETER_BOSCH, MICROCONTROLLER became MICROCONTROLLER_ESPRESSIF).
    private static final String[][] EXPECTED = {
            {"ICM-20948", "ACCELEROMETER", "ACCELEROMETER", "ACCELEROMETER"},
            {"ICM-20602", "ACCELEROMETER", "ACCELEROMETER", "ACCELEROMETER"},
            {"BMI088", "ACCELEROMETER_BOSCH", "ACCELEROMETER_BOSCH", "ACCELEROMETER_BOSCH"},
            {"LM324N", "OPAMP_TI", "OPAMP_TI", "OPAMP_TI"},
            {"LM7805", "VOLTAGE_REGULATOR_LINEAR_TI", "VOLTAGE_REGULATOR_LINEAR_TI", "VOLTAGE_REGULATOR"},
            {"NH5032GA", "OSCILLATOR_OCXO_NDK", "OSCILLATOR_OCXO_NDK", "OSCILLATOR_OCXO_NDK"},
            {"NT2016SA", "OSCILLATOR_TCXO_NDK", "OSCILLATOR_TCXO_NDK", "OSCILLATOR_TCXO_NDK"},
            {"NV3225SD", "OSCILLATOR_VCXO_NDK", "OSCILLATOR_VCXO_NDK", "OSCILLATOR_VCXO_NDK"},
            {"AD590", "TEMPERATURE_SENSOR_AD", "TEMPERATURE_SENSOR_AD", "TEMPERATURE_SENSOR_AD"},
            {"54HC00", "IC", "IC", "LOGIC_IC"},
            {"CD4001", "IC", "IC", "LOGIC_IC"},
            {"CD4011BE", "IC", "IC", "LOGIC_IC"},
            {"ATMEGA328P", "MICROCONTROLLER_ATMEL", "MICROCONTROLLER_ATMEL", "MICROCONTROLLER_ATMEL"},
            {"CY8C4245", "MICROCONTROLLER_CYPRESS", "MICROCONTROLLER_CYPRESS", "MICROCONTROLLER_CYPRESS"},
            {"ESP32-C3", "MICROCONTROLLER_ESPRESSIF", "MICROCONTROLLER_ESPRESSIF", "MICROCONTROLLER_ESPRESSIF"},
            {"ESP32-S3", "MICROCONTROLLER_ESPRESSIF", "MICROCONTROLLER_ESPRESSIF", "MICROCONTROLLER_ESPRESSIF"},
            {"ESP32S2", "MICROCONTROLLER_ESPRESSIF", "MICROCONTROLLER_ESPRESSIF", "MICROCONTROLLER_ESPRESSIF"},
            {"ESP8266EX", "MICROCONTROLLER_ESPRESSIF", "MICROCONTROLLER_ESPRESSIF", "MICROCONTROLLER_ESPRESSIF"},
            {"ESP32-C6", "MICROCONTROLLER_ESPRESSIF", "MICROCONTROLLER_ESPRESSIF", "MICROCONTROLLER_ESPRESSIF"},
            {"XMC1202-T028X0064-AB", "MICROCONTROLLER_INFINEON", "MICROCONTROLLER_INFINEON", "MICROCONTROLLER_INFINEON"},
            {"LPC1768", "MICROCONTROLLER_NXP", "MICROCONTROLLER_NXP", "MICROCONTROLLER_NXP"},
            {"R5F100LEAFB", "MICROCONTROLLER_RENESAS", "MICROCONTROLLER_RENESAS", "MICROCONTROLLER_RENESAS"},
            {"EFM32GG230F1024G-C0", "MICROCONTROLLER_SILICON_LABS", "MICROCONTROLLER_SILICON_LABS", "MICROCONTROLLER_SILICON_LABS"},
            {"ELG-100-48", "LED_DRIVER_MEANWELL", "LED_DRIVER_MEANWELL", "LED_DRIVER_MEANWELL"},
            {"EDR-150-48", "POWER_SUPPLY_AC_DC_MEANWELL", "POWER_SUPPLY_AC_DC_MEANWELL", "POWER_SUPPLY_AC_DC_MEANWELL"},
            {"HDR-100-24", "POWER_SUPPLY_AC_DC_MEANWELL", "POWER_SUPPLY_AC_DC_MEANWELL", "POWER_SUPPLY_AC_DC_MEANWELL"},
            {"LRS-350-24", "POWER_SUPPLY_AC_DC_MEANWELL", "POWER_SUPPLY_AC_DC_MEANWELL", "POWER_SUPPLY_AC_DC_MEANWELL"},
            {"DDR-120D-24", "POWER_SUPPLY_DC_DC_MEANWELL", "POWER_SUPPLY_DC_DC_MEANWELL", "POWER_SUPPLY_DC_DC_MEANWELL"},
            {"G2R-1-DC12", "RELAY_POWER", "RELAY_POWER", "RELAY_POWER"},
            {"G6K-2F-DC5", "RELAY_SIGNAL", "RELAY_SIGNAL", "RELAY_SIGNAL"},
            {"G5V-1-DC12", "null", "null", "RELAY_SIGNAL"},
            {"G3MC-101P-DC12", "RELAY_SSR", "RELAY_SSR", "RELAY_SSR"},
            {"CRCW0603100KFKEA", "RESISTOR_CHIP_VISHAY", "RESISTOR_CHIP_VISHAY", "RESISTOR_CHIP_VISHAY"},
            {"RC0603FR-0710KL", "RESISTOR_CHIP_YAGEO", "RESISTOR_CHIP_YAGEO", "RESISTOR_CHIP_YAGEO"},
            {"AK09911", "MAGNETOMETER", "MAGNETOMETER", "CAPACITOR_ALUMINUM_KEMET"},
            {"HMC5883L", "MAGNETOMETER", "MAGNETOMETER", "MAGNETOMETER"},
            {"D6F-01N1-110", "SENSOR_FLOW_OMRON", "SENSOR_FLOW_OMRON", "SENSOR_FLOW_OMRON"},
            {"EE-SX1041", "SENSOR_OPTICAL_OMRON", "SENSOR_OPTICAL_OMRON", "SENSOR_OPTICAL_OMRON"},
            {"E2E-X10D1-M1", "SENSOR_PROXIMITY_OMRON", "SENSOR_PROXIMITY_OMRON", "SENSOR_PROXIMITY_OMRON"},
            {"D2F-01", "SWITCH_MICRO", "SWITCH_MICRO", "SWITCH_MICRO"},
            {"SS-10GL2", "SWITCH_SLIDE", "SWITCH_SLIDE", "SWITCH_SLIDE"},
            {"B3F-1002", "SWITCH_TACT", "SWITCH_TACT", "SWITCH_TACT"},
            {"BME280", "TEMPERATURE_SENSOR", "TEMPERATURE_SENSOR", "TEMPERATURE_SENSOR"},
            {"SHT31", "TEMPERATURE_SENSOR", "TEMPERATURE_SENSOR", "TEMPERATURE_SENSOR"},
            {"MC33063AD", "VOLTAGE_REGULATOR_LINEAR_ON", "VOLTAGE_REGULATOR_LINEAR_ON", "VOLTAGE_REGULATOR_LINEAR_ON"},
            {"NCP1117ST33T3G", "VOLTAGE_REGULATOR_LINEAR_ON", "VOLTAGE_REGULATOR_LINEAR_ON", "VOLTAGE_REGULATOR_LINEAR_ON"},
            {"MC7805", "VOLTAGE_REGULATOR_LINEAR_TI", "VOLTAGE_REGULATOR_LINEAR_ON", "VOLTAGE_REGULATOR_LINEAR_ON"},
            {"MAX17525AUP+", "VOLTAGE_REGULATOR_MAXIM", "VOLTAGE_REGULATOR_MAXIM", "VOLTAGE_REGULATOR_MAXIM"},
            {"LM358", "OPAMP_TI", "OPAMP_TI", "OPAMP_TI"},
            {"W25Q128", "MEMORY_FLASH_WINBOND", "MEMORY_FLASH_WINBOND", "MEMORY_FLASH_WINBOND"},
            {"W25Q32JV", "MEMORY_FLASH_WINBOND", "MEMORY_FLASH_WINBOND", "MEMORY_FLASH_WINBOND"},
            {"LM35A", "TEMPERATURE_SENSOR_TI", "TEMPERATURE_SENSOR_TI", "TEMPERATURE_SENSOR"},
            {"LM35DZ", "TEMPERATURE_SENSOR_TI", "TEMPERATURE_SENSOR_TI", "TEMPERATURE_SENSOR"},
            {"ADT7410", "TEMPERATURE_SENSOR_AD", "TEMPERATURE_SENSOR_AD", "TEMPERATURE_SENSOR_AD"},
            {"DS18B20", "TEMPERATURE_SENSOR_MAXIM", "TEMPERATURE_SENSOR_MAXIM", "TEMPERATURE_SENSOR_MAXIM"},
            {"TAR5S33", "VOLTAGE_REGULATOR_TOSHIBA", "VOLTAGE_REGULATOR_TOSHIBA", "VOLTAGE_REGULATOR"},
            {"L7805CV", "VOLTAGE_REGULATOR_LINEAR_ST", "VOLTAGE_REGULATOR_LINEAR_ST", "VOLTAGE_REGULATOR_LINEAR_ST"},
            {"MAX6675", "TEMPERATURE_SENSOR_MAXIM", "TEMPERATURE_SENSOR_MAXIM", "TEMPERATURE_SENSOR_MAXIM"},
    };

    @Test
    void hostileFamiliesGiveTheSameDocumentedAnswerInEveryJvm() throws Exception {
        StringBuilder expected = new StringBuilder();
        List<String> mpns = new ArrayList<>();
        for (String[] row : EXPECTED) {
            mpns.add(row[0]);
            expected.append(String.join("\t", row)).append('\n');
        }
        Map<Integer, String> outputs = new LinkedHashMap<>();
        for (int jvm = 1; jvm <= JVMS; jvm++) {
            outputs.put(jvm, probeInFreshJvm(mpns));
        }
        for (Map.Entry<Integer, String> e : outputs.entrySet()) {
            assertEquals(expected.toString(), e.getValue(),
                    "JVM " + e.getKey() + " of " + JVMS + " (columns: part number, determineComponentType, "
                            + "determineSpecificType, MPNUtils.getComponentType)");
        }
    }

    /** Runs {@link TieBreakProbe} in a new JVM with default options and returns its answer lines. */
    private static String probeInFreshJvm(List<String> mpns) throws Exception {
        Path log = Files.createTempFile("tie-break-probe-", ".log");
        try {
            List<String> cmd = new ArrayList<>();
            cmd.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
            cmd.add("-cp");
            cmd.add(GoldenMasterTest.classPath());
            cmd.add(TieBreakProbe.class.getName());
            cmd.addAll(mpns);
            Process p = new ProcessBuilder(cmd).redirectErrorStream(true).redirectOutput(log.toFile()).start();
            int code = p.waitFor();
            String all = Files.readString(log, StandardCharsets.UTF_8);
            int begin = all.indexOf("TIEBREAK-BEGIN\n");
            int end = all.indexOf("TIEBREAK-END\n");
            if (code != 0 || begin < 0 || end < begin) {
                fail("probe JVM exited with " + code + "\n" + all.substring(Math.max(0, all.length() - 3000)));
            }
            return all.substring(begin + "TIEBREAK-BEGIN\n".length(), end);
        } finally {
            Files.deleteIfExists(log);
        }
    }
}
