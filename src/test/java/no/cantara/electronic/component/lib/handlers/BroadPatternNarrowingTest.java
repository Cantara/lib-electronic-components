package no.cantara.electronic.component.lib.handlers;

import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.ManufacturerHandler;
import no.cantara.electronic.component.lib.PatternRegistry;
import no.cantara.electronic.component.lib.manufacturers.AVXHandler;
import no.cantara.electronic.component.lib.manufacturers.NXPHandler;
import no.cantara.electronic.component.lib.manufacturers.PulseElectronicsHandler;
import no.cantara.electronic.component.lib.manufacturers.SamsungHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The four broad patterns that were narrowed in December 2026 (step S05b). For each pattern: the part numbers of other
 * manufacturers that it used to claim are NOT matched by the handler for any type the pattern was registered for,
 * and real part numbers of the handler's own manufacturer still ARE.
 *
 * The foreign part numbers are the rows of the golden-master corpus that S05 made worse. The own part numbers come
 * from the manufacturer documents named in the handlers, from the handlers' own tests and from the corpus.
 */
class BroadPatternNarrowingTest {

    private static PatternRegistry registryOf(ManufacturerHandler handler) {
        PatternRegistry registry = new PatternRegistry();
        handler.initializePatterns(registry);
        return registry;
    }

    private static void assertNoType(ManufacturerHandler handler, String mpn, ComponentType... types) {
        PatternRegistry registry = registryOf(handler);
        for (ComponentType type : types) {
            assertFalse(handler.matches(mpn, type, registry),
                    handler.getClass().getSimpleName() + " must not match " + mpn + " as " + type);
        }
    }

    private static void assertAllTypes(ManufacturerHandler handler, String mpn, ComponentType... types) {
        PatternRegistry registry = registryOf(handler);
        for (ComponentType type : types) {
            assertTrue(handler.matches(mpn, type, registry),
                    handler.getClass().getSimpleName() + " must match " + mpn + " as " + type);
        }
    }

    @Nested
    @DisplayName("NXP: P + digit is QorIQ P-series, 80C51 or SmartMX only")
    class Nxp {
        private final NXPHandler handler = new NXPHandler();

        @ParameterizedTest
        @DisplayName("Puya SPI flash is not an NXP microcontroller")
        @ValueSource(strings = {"P25D32H", "P25D64H", "P25D80H", "P25Q128H", "P25Q128H-SSH", "P25Q128SH", "P25Q128U",
                "P25Q16H", "P25Q32H", "P25Q64H", "P25Q80H", "P25Q80H-SSH", "P25Q80SH", "P25Q80SU", "P25Q80U",
                "P25q80H", "p25d80h", "p25q80h", "P25D"})
        void puyaFlashIsNotNxp(String mpn) {
            assertNoType(handler, mpn, ComponentType.MICROCONTROLLER, ComponentType.MICROCONTROLLER_NXP);
        }

        @ParameterizedTest
        @DisplayName("Littelfuse TVS diodes, Pulse inductors and Seoul LEDs are not NXP microcontrollers")
        @ValueSource(strings = {"P4KE15A", "P6KE6.8CA", "P4SMA10A", "P6SMB33CA", "P0751NLT", "P1166NL", "P4-W0-00",
                "P7-R0"})
        void otherPDigitFamiliesAreNotNxp(String mpn) {
            assertNoType(handler, mpn, ComponentType.MICROCONTROLLER, ComponentType.MICROCONTROLLER_NXP);
        }

        @ParameterizedTest
        @DisplayName("QorIQ P-series devices and orderable numbers")
        @ValueSource(strings = {"P1010", "P1020", "P1025", "P2010", "P2020", "P2041", "P3041", "P4040", "P4080",
                "P4081", "P5010", "P5021", "P5040", "P1020NSE2DFB", "P1020NXN2FFB", "P1011NXE2HFB", "p2041"})
        void qoriqIsNxp(String mpn) {
            assertAllTypes(handler, mpn, ComponentType.MICROCONTROLLER, ComponentType.MICROCONTROLLER_NXP);
        }

        @ParameterizedTest
        @DisplayName("80C51 family")
        @ValueSource(strings = {"P80C31X2", "P80C51X2", "P87C52X2FA", "P87C52SBAA", "P89V51RD2", "P89LPC932A1FDH",
                "P83C552", "P89C51RD2", "P89LV51RD2", "P87LPC764"})
        void p8xIsNxp(String mpn) {
            assertAllTypes(handler, mpn, ComponentType.MICROCONTROLLER, ComponentType.MICROCONTROLLER_NXP);
        }

        @ParameterizedTest
        @DisplayName("SmartMX secure microcontrollers")
        @ValueSource(strings = {"P5CD016", "P5CD041", "P5CD081", "P5CC081", "P5CN081", "P60D080", "P60D144",
                "P71D321"})
        void smartMxIsNxp(String mpn) {
            assertAllTypes(handler, mpn, ComponentType.MICROCONTROLLER, ComponentType.MICROCONTROLLER_NXP);
        }
    }

    @Nested
    @DisplayName("AVX: a tantalum type needs the order code (capacitance, tolerance, voltage)")
    class Avx {
        private final AVXHandler handler = new AVXHandler();

        @ParameterizedTest
        @DisplayName("TI, ams and Toshiba parts are not AVX tantalum capacitors")
        @ValueSource(strings = {"TCA9548A", "TCS3400", "TCS3472", "TCS34725", "TPD4152F", "TPD4206F", "TPD7104F",
                "TPS2595xx", "TPS51125A", "TPS54331", "TPS62200", "TPS62840", "TPS62912", "TPS65023",
                "TPS65261RHAR", "TPS65281", "TPC8107", "TPC6101", "TAR5S33", "TAR5SB50", "TPH3206PD",
                "TPH4R606NH"})
        void foreignPartsAreNotAvxTantalum(String mpn) {
            assertNoType(handler, mpn, ComponentType.CAPACITOR_TANTALUM_AVX, ComponentType.CAPACITOR);
        }

        @ParameterizedTest
        @DisplayName("AVX tantalum order codes (data sheet examples and the handler's own test parts)")
        @ValueSource(strings = {"TAJC106M035RNJ", "TPSC107M010R0100", "TAJA106K016RNJ", "TPSB107M010R0100",
                "TPMD227M006R0035", "TRJA476K020RNJ", "TCJA476K016RNJ", "TAJE107K016RNJ", "tajb106k006rnj"})
        void avxTantalumIsMatched(String mpn) {
            assertAllTypes(handler, mpn, ComponentType.CAPACITOR_TANTALUM_AVX, ComponentType.CAPACITOR);
        }

        @ParameterizedTest
        @DisplayName("An order code written without a case size letter is still matched (the form the old pattern took)")
        @ValueSource(strings = {"TAP106K016SCS"})
        void orderCodeWithoutCaseSizeLetter(String mpn) {
            assertAllTypes(handler, mpn, ComponentType.CAPACITOR_TANTALUM_AVX);
        }
    }

    @Nested
    @DisplayName("Pulse: PA number ends with letters only")
    class Pulse {
        private final PulseElectronicsHandler handler = new PulseElectronicsHandler();

        @ParameterizedTest
        @DisplayName("Chip resistor numbers (size code, dash, value code) are not Pulse magnetics")
        @ValueSource(strings = {"PA0805-10R0F", "PA1206-1R00J", "PA2010-100RF", "PA2512-0R100F"})
        void chipResistorIsNotPulse(String mpn) {
            assertNoType(handler, mpn, ComponentType.TRANSFORMER_BOURNS, ComponentType.INDUCTOR, ComponentType.IC);
        }

        @ParameterizedTest
        @DisplayName("Pulse PA parts (data sheet P761 and the handler's own test parts)")
        @ValueSource(strings = {"PA4332.102NLT", "PA4332.472NLT", "PA4332.103NLT", "PA-1000NL", "PA-2512NL",
                "PA1000NL", "PA2512G", "pa4332.102nlt"})
        void pulsePaIsMatched(String mpn) {
            assertAllTypes(handler, mpn, ComponentType.TRANSFORMER_BOURNS, ComponentType.INDUCTOR, ComponentType.IC);
        }
    }

    @Nested
    @DisplayName("Samsung: STW8 / STW9 are Seoul Semiconductor")
    class Samsung {
        private final SamsungHandler handler = new SamsungHandler();

        @ParameterizedTest
        @DisplayName("Seoul Semiconductor mid-power LEDs are not Samsung LEDs")
        @ValueSource(strings = {"STW8C3B-W", "STW8Q14BE", "STW9Q14-W5", "STW9Q14C", "STW8C2SB", "stw8q14be"})
        void seoulLedIsNotSamsung(String mpn) {
            assertNoType(handler, mpn, ComponentType.LED_HIGHPOWER_SAMSUNG, ComponentType.LED);
        }

        @ParameterizedTest
        @DisplayName("Samsung MLCC detection is untouched")
        @ValueSource(strings = {"CL10B104KB8NNNC", "CL05B104KO5NNNC", "CL21B106KOQNNNE"})
        void samsungMlccIsMatched(String mpn) {
            assertAllTypes(handler, mpn, ComponentType.CAPACITOR, ComponentType.CAPACITOR_CERAMIC_SAMSUNG);
        }

        @ParameterizedTest
        @DisplayName("The part of the STW pattern that was not verified is unchanged")
        @ValueSource(strings = {"STW0123", "STW7ABC"})
        void unverifiedRestOfStwPatternIsUnchanged(String mpn) {
            assertAllTypes(handler, mpn, ComponentType.LED_HIGHPOWER_SAMSUNG, ComponentType.LED);
        }
    }
}
