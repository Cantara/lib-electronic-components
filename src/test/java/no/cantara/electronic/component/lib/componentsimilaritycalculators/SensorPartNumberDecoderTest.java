package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.componentsimilaritycalculators.SensorPartNumberDecoder.Decoded;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.SensorPartNumberDecoder.Interface;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.SensorPartNumberDecoder.Measurand;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SensorPartNumberDecoderTest {

    @Test
    void lm35GradesPackagesAndAccuracy() {
        Decoded d = SensorPartNumberDecoder.decode("LM35DZ");
        assertEquals(Measurand.TEMPERATURE, d.measurand().get());
        assertEquals(Interface.ANALOG, d.iface().get());
        assertEquals("TO-92", d.packageName().get());
        assertEquals(1.5, d.accuracy().getAsDouble());
        assertEquals(0.0, d.tempMinC().getAsDouble());
        assertEquals(100.0, d.tempMaxC().getAsDouble());
        assertEquals(0.5, SensorPartNumberDecoder.decode("LM35CAZ/NOPB").accuracy().getAsDouble());
        assertEquals("TO-220", SensorPartNumberDecoder.decode("LM35DT").packageName().get());
        assertEquals("SOIC-8", SensorPartNumberDecoder.decode("LM35DMX/NOPB").packageName().get());
        assertEquals("LFT1", SensorPartNumberDecoder.decode("LM35DZ/LFT1").variant());
        assertEquals("", SensorPartNumberDecoder.decode("LM35DZ/NOPB").variant());
    }

    @Test
    void lm35CombinationsNotInTheOrderableTableAreUnknown() {
        assertTrue(SensorPartNumberDecoder.decode("LM35AZ").isEmpty());
        assertTrue(SensorPartNumberDecoder.decode("LM35DM").isEmpty());
        assertTrue(SensorPartNumberDecoder.decode("LM35CZ/LFT4").isEmpty());
        assertTrue(SensorPartNumberDecoder.decode("LM35DH/LFT1").isEmpty());
    }

    @Test
    void ds18b20() {
        assertEquals("TO-92", SensorPartNumberDecoder.decode("DS18B20+").packageName().get());
        assertEquals("SO-8", SensorPartNumberDecoder.decode("DS18B20Z+T&R").packageName().get());
        assertEquals("uSOP-8", SensorPartNumberDecoder.decode("DS18B20U/T&R").packageName().get());
        assertEquals(Interface.ONE_WIRE, SensorPartNumberDecoder.decode("DS18B20").iface().get());
        assertEquals("straight leads", SensorPartNumberDecoder.decode("DS18B20").variant());
        assertEquals("formed leads", SensorPartNumberDecoder.decode("DS18B20/T&R").variant());
        assertEquals("straight leads", SensorPartNumberDecoder.decode("DS18B20-SL/T&R").variant());
        assertTrue(SensorPartNumberDecoder.decode("DS18B20Z-SL/T&R").isEmpty(), "-SL is listed for the TO-92 only");
        assertTrue(SensorPartNumberDecoder.decode("DS18B20X").isEmpty());
    }

    @Test
    void tmp117() {
        assertEquals(0.1, SensorPartNumberDecoder.decode("TMP117AIDRVR").accuracy().getAsDouble());
        assertEquals(0.15, SensorPartNumberDecoder.decode("TMP117MAIDRVR").accuracy().getAsDouble());
        assertEquals(0.25, SensorPartNumberDecoder.decode("TMP117NAIYBGR").accuracy().getAsDouble());
        assertEquals("DSBGA-6", SensorPartNumberDecoder.decode("TMP117AIYBGT").packageName().get());
        assertTrue(SensorPartNumberDecoder.decode("TMP117AIDRVT").isEmpty(), "DRV with T is not in the table");
        assertTrue(SensorPartNumberDecoder.decode("TMP117XAIDRVR").isEmpty());
    }

    @Test
    void otherFamilies() {
        assertEquals(Measurand.HUMIDITY_PRESSURE_TEMPERATURE, SensorPartNumberDecoder.decode("BME280").measurand().get());
        assertEquals(Measurand.PRESSURE_TEMPERATURE, SensorPartNumberDecoder.decode("BMP280").measurand().get());
        assertEquals(Interface.I2C, SensorPartNumberDecoder.decode("BMP180").iface().get());
        assertEquals(1.5, SensorPartNumberDecoder.decode("SHT35-DIS-B2.5kS").accuracy().getAsDouble());
        assertEquals("+-20 A", SensorPartNumberDecoder.decode("ACS712ELCTR-20A-T").range().get());
        assertEquals("LGA-16", SensorPartNumberDecoder.decode("LIS3DHTR").packageName().get());
        assertEquals("-5", SensorPartNumberDecoder.decode("LM75BIMMX-5/NOPB").variant());
        assertEquals(Measurand.ACCELERATION_3_AXIS, SensorPartNumberDecoder.decode("ADXL345BCCZ-RL7").measurand().get());
    }

    @Test
    void unknownIsEmpty() {
        for (String p : new String[]{"TMP36GRTZ", "MPU6050", "ADXL335", "BME680", "SHT40-AD1B", "SHT31-ARP-B",
                "ACS712ELC-05A", "ACS758LCB-050B-PFF-T", "", "  ", "LM358"}) {
            assertTrue(SensorPartNumberDecoder.decode(p).isEmpty(), p);
        }
        assertTrue(SensorPartNumberDecoder.decode(null).isEmpty());
    }

    @Test
    void tmp36OrderingGuideRowsAndMpu60x0DeviceNames() {
        Decoded f = SensorPartNumberDecoder.decode("TMP36FSZ-REEL");
        assertEquals("Analog Devices", f.vendor().get());
        assertEquals(2.0, f.accuracy().getAsDouble());
        assertEquals("SOIC_N", f.packageName().get());
        assertEquals(3.0, SensorPartNumberDecoder.decode("TMP36GT9").accuracy().getAsDouble());
        assertEquals("TO-92", SensorPartNumberDecoder.decode("TMP36GT9Z").packageName().get());
        assertEquals("SOT-23", SensorPartNumberDecoder.decode("TMP36GRTZ-REEL7").packageName().get());
        // rows the Ordering Guide does not list
        assertTrue(SensorPartNumberDecoder.decode("TMP36FT9").isEmpty());
        assertTrue(SensorPartNumberDecoder.decode("TMP36GRT").isEmpty());
        assertTrue(SensorPartNumberDecoder.decode("TMP36").isEmpty());
        assertEquals(Interface.I2C, SensorPartNumberDecoder.decode("MPU-6050").iface().get());
        assertEquals(Interface.I2C_SPI, SensorPartNumberDecoder.decode("MPU-6000").iface().get());
        assertTrue(SensorPartNumberDecoder.decode("MPU6050").isEmpty());
        assertTrue(SensorPartNumberDecoder.decode("MPU-6050C").isEmpty());
    }
}
