package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * Gives channel, drain-source voltage, continuous drain current, on-resistance and package for a power MOSFET
 * part number, from the manufacturer's datasheet.
 *
 * <p>The ratings of a MOSFET are not encoded in its part number in a way a manufacturer documents as exact:
 * {@code IRF3205} is a 55 V, 110 A part and {@code IRF520} a 100 V, 9.2 A part; {@code STP80NF70} is rated 68 V and
 * 98 A, not 70 V and 80 A; {@code IRF5305} and {@code IRF4905} are P-channel without any letter saying so. So nothing
 * is read from digits or letters. A part number is known only when it is an order code of a datasheet listed below.
 * For every other input all fields are empty: unknown, never a guess and never a default.</p>
 *
 * <p>Values per entry: the absolute value of V(BR)DSS / VDS in volts, the continuous drain current at 25 °C in
 * amperes (case temperature; ambient for the SO-8 parts, as their datasheets rate them), the maximum RDS(on) at
 * |VGS| = 10 V in ohms, and the package. P-channel ratings are stored as magnitudes; the channel is a field of its
 * own.</p>
 *
 * <p>Order codes: the device name itself and the suffixed order codes the same datasheet lists ({@code PbF},
 * {@code PbF-BE3}, one {@code SiHF...-GE3} code). Other suffixes are other devices or other packages
 * ({@code IRF540NS} is a D2PAK part, {@code IRF540Z} another die, {@code FQP50N06L} a logic-level part) and are
 * not known here.</p>
 *
 * <p>Package names: the 3-lead TO-220 is written {@code TO-220}. Vishay prints {@code TO-220AB}; the Infineon
 * IRF640N datasheet (URL below) uses both names for the same IRF640NPbF part.</p>
 */
public final class MosfetPartNumberDecoder {

    /** Channel polarity. */
    public enum Channel { N, P }

    /** Decoded fields. Either all are present (a datasheet entry was found) or all are empty. */
    public record Decoded(Optional<String> device, Optional<Channel> channel, OptionalDouble volts,
                          OptionalDouble amps, OptionalDouble rdsOnOhms, Optional<String> packageName) {
        static final Decoded EMPTY = new Decoded(Optional.empty(), Optional.empty(), OptionalDouble.empty(),
                OptionalDouble.empty(), OptionalDouble.empty(), Optional.empty());

        /** True when the part number is not an order code of a listed datasheet. */
        public boolean isEmpty() {
            return device.isEmpty();
        }
    }

    private static final String TO220 = "TO-220";
    private static final String SO8 = "SO-8";

    private static final List<String> NO_SUFFIX = List.of("");
    /** Infineon (International Rectifier) datasheets name the part with the lead-free suffix: IRF540NPbF. */
    private static final List<String> INFINEON_CODES = List.of("", "PBF");
    /** Vishay ordering information: IRF520PbF (lead-free), IRF520PbF-BE3 (lead-free and halogen-free). */
    private static final List<String> VISHAY_CODES = List.of("", "PBF", "PBF-BE3");

    private static final Map<String, Decoded> BY_ORDER_CODE = new HashMap<>();

    private static void add(String device, Channel channel, double volts, double amps, double rdsOnOhms,
                            String packageName, List<String> suffixes) {
        Decoded decoded = new Decoded(Optional.of(device), Optional.of(channel), OptionalDouble.of(volts),
                OptionalDouble.of(amps), OptionalDouble.of(rdsOnOhms), Optional.of(packageName));
        for (String suffix : suffixes) {
            if (BY_ORDER_CODE.put(device + suffix, decoded) != null) {
                throw new IllegalStateException("duplicate order code " + device + suffix);
            }
        }
    }

    static {
        // Vishay Siliconix power MOSFET datasheets (product summary, absolute maximum ratings, ordering information).
        // https://www.vishay.com/docs/91015/irf510.pdf   IRF510: N-channel, 100 V, 5.6 A, 0.54 Ohm, TO-220AB
        add("IRF510", Channel.N, 100, 5.6, 0.54, TO220, VISHAY_CODES);
        // https://www.vishay.com/docs/91017/irf520.pdf   IRF520: N-channel, 100 V, 9.2 A, 0.27 Ohm, TO-220AB
        add("IRF520", Channel.N, 100, 9.2, 0.27, TO220, VISHAY_CODES);
        // https://www.vishay.com/docs/91019/irf530.pdf   IRF530: N-channel, 100 V, 14 A, 0.16 Ohm, TO-220AB
        add("IRF530", Channel.N, 100, 14, 0.16, TO220, VISHAY_CODES);
        // https://www.vishay.com/docs/91021/irf540.pdf   IRF540: N-channel, 100 V, 28 A, 0.077 Ohm, TO-220AB
        add("IRF540", Channel.N, 100, 28, 0.077, TO220, VISHAY_CODES);
        // https://www.vishay.com/docs/91036/irf640.pdf   IRF640: N-channel, 200 V, 18 A, 0.18 Ohm, TO-220AB
        add("IRF640", Channel.N, 200, 18, 0.18, TO220, VISHAY_CODES);
        // https://www.vishay.com/docs/91076/irf9530.pdf  IRF9530: P-channel, -100 V, -12 A, 0.30 Ohm, TO-220AB
        add("IRF9530", Channel.P, 100, 12, 0.30, TO220, VISHAY_CODES);
        // https://www.vishay.com/docs/91078/91078.pdf    IRF9540: P-channel, -100 V, -19 A, 0.20 Ohm, TO-220AB
        add("IRF9540", Channel.P, 100, 19, 0.20, TO220, VISHAY_CODES);
        // The IRF530 datasheet (91019) also lists SiHF530-GE3 under "Lead (Pb)-free and halogen-free".
        BY_ORDER_CODE.put("SIHF530-GE3", BY_ORDER_CODE.get("IRF530"));

        // Infineon (International Rectifier HEXFET) datasheets (V(BR)DSS, RDS(on) max., ID on page 1).
        // https://www.infineon.com/assets/row/public/documents/24/49/infineon-irf3205-datasheet-en.pdf
        //   IRF3205PbF: N-channel, 55 V, 110 A, 8.0 mOhm, TO-220
        add("IRF3205", Channel.N, 55, 110, 0.008, TO220, INFINEON_CODES);
        // https://www.infineon.com/assets/row/public/documents/24/49/infineon-irf4905-datasheet-en.pdf
        //   IRF4905PbF: P-channel, -55 V, -74 A, 0.02 Ohm, TO-220
        add("IRF4905", Channel.P, 55, 74, 0.02, TO220, INFINEON_CODES);
        // https://www.infineon.com/assets/row/public/documents/24/49/infineon-irf5305-datasheet-en.pdf
        //   IRF5305PbF: P-channel, -55 V, -31 A, 0.06 Ohm, TO-220
        add("IRF5305", Channel.P, 55, 31, 0.06, TO220, INFINEON_CODES);
        // https://www.infineon.com/assets/row/public/documents/24/49/infineon-irf530n-datasheet-en.pdf
        //   IRF530NPbF: N-channel, 100 V, 17 A, 90 mOhm, TO-220
        add("IRF530N", Channel.N, 100, 17, 0.090, TO220, INFINEON_CODES);
        // https://www.infineon.com/assets/row/public/documents/24/49/infineon-irf540n-datasheet-en.pdf
        //   IRF540NPbF: N-channel, 100 V, 33 A, 44 mOhm, TO-220
        add("IRF540N", Channel.N, 100, 33, 0.044, TO220, INFINEON_CODES);
        // https://www.infineon.com/assets/row/public/documents/24/49/infineon-irf640n-datasheet-en.pdf
        //   IRF640NPbF: N-channel, 200 V, 18 A, 0.15 Ohm, TO-220AB / TO-220 (both names, same part).
        //   The IRF640NS (D2-Pak) and IRF640NL (TO-262) of the same datasheet are not listed here.
        add("IRF640N", Channel.N, 200, 18, 0.15, TO220, INFINEON_CODES);
        // https://www.infineon.com/assets/row/public/documents/24/49/infineon-irf9530n-datasheet-en.pdf
        //   IRF9530NPbF: P-channel, -100 V, -14 A, 0.20 Ohm, TO-220
        add("IRF9530N", Channel.P, 100, 14, 0.20, TO220, INFINEON_CODES);
        // https://www.infineon.com/assets/row/public/documents/24/49/infineon-irf9540n-datasheet-en.pdf
        //   IRF9540NPbF: P-channel, -100 V, -23 A, 0.117 Ohm, TO-220
        add("IRF9540N", Channel.P, 100, 23, 0.117, TO220, INFINEON_CODES);
        // https://www.infineon.com/assets/row/public/documents/24/49/infineon-irfz44n-datasheet-en.pdf
        //   IRFZ44NPbF: N-channel, 55 V, 49 A, 17.5 mOhm, TO-220
        add("IRFZ44N", Channel.N, 55, 49, 0.0175, TO220, INFINEON_CODES);

        // onsemi (Fairchild QFET and PowerTrench) datasheets (features line, absolute maximum ratings).
        // https://www.onsemi.com/pdf/datasheet/fqp30n06-d.pdf   FQP30N06: N-channel, 60 V, 30 A, 40 mOhm, TO-220
        add("FQP30N06", Channel.N, 60, 30, 0.040, TO220, NO_SUFFIX);
        // https://www.onsemi.com/pdf/datasheet/fqp50n06-d.pdf   FQP50N06: N-channel, 60 V, 50 A, 0.022 Ohm, TO-220
        add("FQP50N06", Channel.N, 60, 50, 0.022, TO220, NO_SUFFIX);
        // https://www.onsemi.com/pdf/datasheet/fqp13n10-d.pdf   FQP13N10: N-channel, 100 V, 12.8 A, 180 mOhm, TO-220
        add("FQP13N10", Channel.N, 100, 12.8, 0.180, TO220, NO_SUFFIX);
        // https://www.onsemi.com/pdf/datasheet/fqp44n10-d.pdf   FQP44N10: N-channel, 100 V, 43.5 A, 39 mOhm, TO-220
        add("FQP44N10", Channel.N, 100, 43.5, 0.039, TO220, NO_SUFFIX);
        // https://www.onsemi.com/pdf/datasheet/fqp47p06-d.pdf   FQP47P06: P-channel, -60 V, -47 A, 26 mOhm, TO-220
        add("FQP47P06", Channel.P, 60, 47, 0.026, TO220, NO_SUFFIX);
        // https://www.onsemi.com/pdf/datasheet/fds6680a-d.pdf   FDS6680A: N-channel, 30 V, 12.5 A, 9.5 mOhm, SO-8
        add("FDS6680A", Channel.N, 30, 12.5, 0.0095, SO8, NO_SUFFIX);
        // https://www.onsemi.com/pdf/datasheet/fds4435bz-d.pdf  FDS4435BZ: P-channel, -30 V, -8.8 A, 20 mOhm, SOIC8
        add("FDS4435BZ", Channel.P, 30, 8.8, 0.020, SO8, NO_SUFFIX);

        // STMicroelectronics datasheets (features table on page 1).
        // https://www.st.com/resource/en/datasheet/stp55nf06.pdf  STP55NF06: N-channel, 60 V, 50 A, < 0.018 Ohm, TO-220
        //   The STB55NF06 (D2PAK) and STP55NF06FP (TO-220FP) of the same datasheet are not listed here.
        add("STP55NF06", Channel.N, 60, 50, 0.018, TO220, NO_SUFFIX);
        // https://www.st.com/resource/en/datasheet/stp80nf70.pdf  STP80NF70: N-channel, 68 V, 98 A, < 0.0098 Ohm, TO-220
        add("STP80NF70", Channel.N, 68, 98, 0.0098, TO220, NO_SUFFIX);
    }

    private MosfetPartNumberDecoder() {
    }

    /** Looks the part number up as an order code, ignoring case and surrounding blanks. Never null. */
    public static Decoded decode(String mpn) {
        if (mpn == null) {
            return Decoded.EMPTY;
        }
        Decoded decoded = BY_ORDER_CODE.get(mpn.trim().toUpperCase(Locale.ROOT));
        return decoded != null ? decoded : Decoded.EMPTY;
    }

    /** Number of order codes known, for tests. */
    static int orderCodeCount() {
        return BY_ORDER_CODE.size();
    }
}
