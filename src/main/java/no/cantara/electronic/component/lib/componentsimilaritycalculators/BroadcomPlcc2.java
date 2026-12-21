package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.componentsimilaritycalculators.LEDPartNumberDecoder.ColourClass;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.LEDPartNumberDecoder.Decoded;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Broadcom PLCC-2 indicator LEDs, read from the part numbering systems of two data sheets:
 * <ul>
 *   <li>HSMx-A10x-xxxxx, https://docs.broadcom.com/doc/HSMx-A10x-xxxxx-PLCC-2-SMT-LED-Indicator-DS (AV02-0198EN):
 *       H S M x1 - A x2 x3 x4 - x5 x6 x7 x8 x9. x1 chip colour, x5 minimum intensity bin, x6 number of intensity bins,
 *       x7 colour bin selection, x8x9 packaging option (J1 20 mA test current, J2 10 mA). Typical dominant wavelength
 *       per colour from the Optical Characteristics table, intensity bins from the Intensity Bin Limits table,
 *       viewing angle 120 degrees.</li>
 *   <li>ASMT-UxB4-Yxxxx, https://docs.broadcom.com/doc/ASMT-UxB4-Yxxxx-DS (DS101): A S M T - U x1 B 4 - Y x2 x3 x4 x5.
 *       x1 colour (R red, A amber, H red orange), x2 minimum intensity bin, x3 intensity bin selection, x4 colour bin
 *       selection, x5 packaging option (2 = 20 mA, top mount, 7 inch reel). Viewing angle 120 degrees.</li>
 * </ul>
 * Both documents call the package the industry-standard PLCC-2. A part number outside these keys is unknown.
 */
final class BroadcomPlcc2 {
    private BroadcomPlcc2() {
    }

    /** Ordered intensity bins of the HSMx-A10x data sheet (Intensity Bin Limits), "id lower upper". */
    private static final String[] HSM_BINS = {"G1 1.80 2.24", "G2 2.24 2.80", "H1 2.80 3.55", "H2 3.55 4.50",
            "J1 4.50 5.60", "J2 5.60 7.20", "K1 7.20 9.00", "K2 9.00 11.20", "L1 11.20 14.00", "L2 14.00 18.00",
            "M1 18.00 22.40", "M2 22.40 28.50", "N1 28.50 35.50", "N2 35.50 45.00", "P1 45.00 56.00",
            "P2 56.00 71.50", "Q1 71.50 90.00", "Q2 90.00 112.50", "R1 112.50 140.00", "R2 140.00 180.00",
            "S1 180.00 224.00", "S2 224.00 285.00", "T1 285.00 355.00", "T2 355.00 450.00", "U1 450.00 560.00",
            "U2 560.00 715.00", "V1 715.00 900.00", "V2 900.00 1125.00", "W1 1125.00 1400.00",
            "W2 1400.00 1800.00", "X1 1800.00 2240.00", "X2 2240.00 2850.00"};

    /** Ordered flux bins of the ASMT-UxB4 data sheet (Flux Bin Limits). */
    private static final String[] ASMT_BINS = {"U1 450.00 560.00", "U2 560.00 715.00", "V1 715.00 900.00",
            "V2 900.00 1125.00", "W1 1125.00 1400.00", "W2 1400.00 1800.00", "X1 1800.00 2240.00",
            "X2 2240.00 2850.00", "Y1 2850.00 3550.00", "Y2 3550.00 4500.00", "Z1 4500.00 5600.00",
            "Z2 5600.00 7150.00"};

    /** Colour bins (A..H) that each colour bin selection code x7 of the HSMx-A10x sheet keeps. */
    private static final Map<Character, String> HSM_COLOUR_SELECT = new LinkedHashMap<>();

    static {
        String[][] rows = {{"0", ""}, {"Z", "AB"}, {"Y", "BC"}, {"W", "CD"}, {"V", "DE"}, {"U", "EF"}, {"T", "FG"},
                {"S", "GH"}, {"Q", "ABC"}, {"P", "BCD"}, {"N", "CDE"}, {"M", "DEF"}, {"L", "EFG"}, {"K", "FGH"},
                {"1", "ABCD"}, {"2", "EFGH"}, {"3", "BCDE"}, {"4", "CDEF"}, {"5", "ABCDE"}, {"6", "BCDEF"}};
        for (String[] r : rows) {
            HSM_COLOUR_SELECT.put(r[0].charAt(0), r[1]);
        }
    }

    private static final Pattern HSM = Pattern.compile(
            "^HSM([A-Z])-A10([01])-([G-X])([02-9])([0-9A-Z])(J[12])$");
    private static final Pattern ASMT = Pattern.compile("^ASMT-U([RAH])B4-Y([U-Z])([0-9])([0-9A-Z])(2)$");

    private static int indexOf(String[] bins, String id) {
        for (int i = 0; i < bins.length; i++) {
            if (bins[i].startsWith(id + " ")) {
                return i;
            }
        }
        return -1;
    }

    /** Min and max (NaN for none) in mcd for min bin letter + digit, number-of-bins code n: 0 all, 2..5 from 1, 6..9 from 2. */
    private static double[] range(String[] bins, char letter, char n) {
        if (n == '1') {
            return null;
        }
        int sub = n >= '6' ? 2 : 1;
        int start = indexOf(bins, "" + letter + sub);
        if (start < 0) {
            return null;
        }
        double min = Double.parseDouble(bins[start].split(" ")[1]);
        if (n == '0') {
            return new double[]{min, Double.NaN};
        }
        int count = n >= '6' ? n - '6' + 2 : n - '2' + 2;
        int end = start + count - 1;
        if (end >= bins.length) {
            return null;
        }
        return new double[]{min, Double.parseDouble(bins[end].split(" ")[2])};
    }

    static Decoded decode(String mpn) {
        Matcher m = HSM.matcher(mpn);
        if (m.matches()) {
            return decodeHsm(mpn, m);
        }
        m = ASMT.matcher(mpn);
        if (m.matches()) {
            return decodeAsmt(mpn, m);
        }
        return Decoded.EMPTY;
    }

    private static Decoded decodeHsm(String mpn, Matcher m) {
        char x1 = m.group(1).charAt(0);
        char x7 = m.group(5).charAt(0);
        String sel = HSM_COLOUR_SELECT.get(x7);
        ColourClass colour;
        double nm;
        switch (x1) {
            case 'S', 'C', 'Z' -> { colour = ColourClass.RED; nm = 626; }
            case 'H' -> { colour = ColourClass.RED; nm = 637; }
            case 'J' -> { colour = ColourClass.RED_ORANGE; nm = 615; }
            case 'V' -> { colour = ColourClass.RED_ORANGE; nm = 617; }
            case 'D', 'L' -> { colour = ColourClass.ORANGE; nm = 605; }
            case 'Y' -> { colour = ColourClass.AMBER; nm = 589; }
            case 'A' -> { colour = ColourClass.AMBER; nm = 590; }
            case 'U' -> { colour = ColourClass.AMBER; nm = 592; }
            case 'M' -> { colour = ColourClass.GREEN; nm = 525; }
            case 'N' -> { colour = ColourClass.BLUE; nm = 470; }
            case 'G', 'E' -> {
                // The sheet lists both a yellow green (colour bins E to H, 570 nm) and an emerald green (bins A to D,
                // 560 nm) HSMG/HSME; only a colour bin selection inside one of the two groups tells which.
                if (sel == null || sel.isEmpty()) {
                    return Decoded.EMPTY;
                }
                if (sel.chars().allMatch(c -> c >= 'A' && c <= 'D')) {
                    colour = ColourClass.PURE_GREEN; nm = 560;
                } else if (sel.chars().allMatch(c -> c >= 'E' && c <= 'H')) {
                    colour = ColourClass.YELLOW_GREEN; nm = 570;
                } else {
                    return Decoded.EMPTY;
                }
            }
            default -> { return Decoded.EMPTY; }
        }
        if (sel == null) {
            return Decoded.EMPTY;
        }
        double[] r = range(HSM_BINS, m.group(3).charAt(0), m.group(4).charAt(0));
        if (r == null) {
            return Decoded.EMPTY;
        }
        // The device (x1 chip letter) is part of the variant: AV02-0198EN lists chip groups with different electrical
        // characteristics (HSMH/S/D/Y/G: VF typ 2.0 V, max 2.6 V, thermal resistance 180; HSMC/J/L/A/E: 1.9 V, 2.4 V,
        // 280), so HSMS and HSMC are different devices, not bins of one device, and must agree.
        StringBuilder variant = new StringBuilder("device HSM" + x1);
        if (m.group(2).equals("1")) {
            variant.append("device configuration A101");
        }
        if (x7 != '0') {
            variant.append(variant.length() > 0 ? ", " : "").append("colour bins ").append(sel);
        }
        if (m.group(6).equals("J2")) {
            variant.append(variant.length() > 0 ? ", " : "").append("10 mA test current");
        }
        return new Decoded(Optional.of("HSM" + x1 + "-A10" + m.group(2)), Optional.of(colour), OptionalDouble.of(nm),
                Optional.of("PLCC-2"), OptionalDouble.of(120), OptionalDouble.of(r[0]),
                Double.isNaN(r[1]) ? OptionalDouble.empty() : OptionalDouble.of(r[1]), Optional.empty(),
                variant.length() == 0 ? Optional.empty() : Optional.of(variant.toString()), Optional.of("Broadcom"));
    }

    private static Decoded decodeAsmt(String mpn, Matcher m) {
        char x1 = m.group(1).charAt(0);
        ColourClass colour;
        double nm;
        String colourBins;
        switch (x1) {
            case 'R' -> { colour = ColourClass.RED; nm = Double.NaN; colourBins = null; }
            case 'A' -> { colour = ColourClass.AMBER; nm = 590.5; colourBins = "2-6"; }
            default -> { colour = ColourClass.RED_ORANGE; nm = 618; colourBins = "1-3"; }
        }
        double[] r = range(ASMT_BINS, m.group(2).charAt(0), m.group(3).charAt(0));
        if (r == null) {
            return Decoded.EMPTY;
        }
        char x4 = m.group(4).charAt(0);
        // ASMT-UxB4 is another device family than the HSMx-A10x (its DS101 states "Not designed for reverse bias
        // operation"), and each x1 is its own device, so the device is part of the variant.
        String variant = "device ASMT-U" + x1 + "B4" + (x4 == '0' ? "" : ", colour bin selection " + x4);
        return new Decoded(Optional.of("ASMT-U" + x1 + "B4"), Optional.of(colour),
                Double.isNaN(nm) ? OptionalDouble.empty() : OptionalDouble.of(nm), Optional.of("PLCC-2"),
                OptionalDouble.of(120), OptionalDouble.of(r[0]),
                Double.isNaN(r[1]) ? OptionalDouble.empty() : OptionalDouble.of(r[1]), Optional.empty(),
                Optional.ofNullable(variant), Optional.of("Broadcom"));
    }
}
