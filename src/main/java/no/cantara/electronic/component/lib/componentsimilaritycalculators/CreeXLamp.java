package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.componentsimilaritycalculators.LEDPartNumberDecoder.ColourClass;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.LEDPartNumberDecoder.Decoded;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Cree XLamp XP-E2, XP-G3 and XM-L2 white LEDs and the XP-E2 colour LEDs, read from the order-code tables and the
 * "Bin and Order Code Formats" sections of the Cree data sheets (documents listed in {@link CreeXLampCodes}).
 *
 * <p>Order code SSSCCC-BD-HHHH-NNNNN: series (XPE, XPG, XML), colour code (WT white, XP-E2 colours BRY, BBL, BGR,
 * BAM, BPA, BRO, BRD), B colour/CRI specification, D version (1 standard, S S Line), and the kit number (flux group
 * and chromaticity kit). Only order codes the tables list decode; the CCT and the minimum flux come from the table.
 * The minimum luminous flux (lm, at the series' test current) is carried in the minimum-intensity field of the decoded
 * record; the package string names the series, so a flux is never compared with an intensity in mcd.
 * XP-E2 CRI: L standard (no minimum), H 80, P 85, U 90 minimum, 0 outdoor white. XP-G3 CRI: 0 none, L standard,
 * B 70, H 80, U 90 minimum.</p>
 */
final class CreeXLamp {
    private CreeXLamp() {
    }

    private static final Map<String, double[]> WHITE = new HashMap<>();
    private static final Map<String, Boolean> COLOUR = new HashMap<>();
    private static final Pattern KEY = Pattern.compile(
            "^(XPE|XPG|XML)([A-Z])([A-Z]{2})-([A-Z0-9])([A-Z0-9])-([0-9A-Z]{4})-([0-9A-Z]{5,9})$");

    static {
        for (String row : CreeXLampCodes.WHITE) {
            String[] f = row.split("\\|");
            if (WHITE.put(f[0], new double[]{Double.parseDouble(f[1]), Double.parseDouble(f[2])}) != null) {
                throw new IllegalStateException("duplicate Cree order code " + f[0]);
            }
        }
        for (String code : CreeXLampCodes.XPE2_COLOUR) {
            COLOUR.put(code, Boolean.TRUE);
        }
    }

    static Decoded decode(String mpn) {
        Matcher m = KEY.matcher(mpn);
        if (!m.matches()) {
            return Decoded.EMPTY;
        }
        String series = m.group(1);
        String colourCode = m.group(3);
        char spec = m.group(4).charAt(0);
        char version = m.group(5).charAt(0);
        String variant = version == 'S' ? "S Line" : null;
        boolean xml = series.equals("XML");
        if (xml ? (spec != '0' || version != '0') : (version != '1' && version != 'S')) {
            return Decoded.EMPTY;
        }
        if (colourCode.equals("WT")) {
            double[] row = WHITE.get(mpn);
            if (row == null) {
                return Decoded.EMPTY;
            }
            double cri = 0;
            switch (series) {
                case "XPE" -> {
                    switch (spec) {
                        case 'L' -> cri = 0;
                        case 'H' -> cri = 80;
                        case 'P' -> cri = 85;
                        case 'U' -> cri = 90;
                        case '0' -> variant = join(variant, "outdoor white");
                        default -> { return Decoded.EMPTY; }
                    }
                }
                case "XPG" -> {
                    switch (spec) {
                        case '0', 'L' -> cri = 0;
                        case 'B' -> cri = 70;
                        case 'H' -> cri = 80;
                        case 'U' -> cri = 90;
                        default -> { return Decoded.EMPTY; }
                    }
                }
                default -> {
                    // XM-L2 (CLD-DS61 REV 15B, Bin and Order Code Formats SSSSCC-BD-HHHH-NNNGFFWWW): position B is 0
                    // (cool white) in every listed code; G, the character six from the end, is the CRI specification
                    // (0 and L none; B 70, H 80, U 90 minimum as the format section says; P is listed in the table
                    // column headed "85 CRI Minimum").
                    if (spec != '0') {
                        return Decoded.EMPTY;
                    }
                    switch (mpn.charAt(mpn.length() - 6)) {
                        case '0', 'L' -> cri = 0;
                        case 'B' -> cri = 70;
                        case 'H' -> cri = 80;
                        case 'P' -> cri = 85;
                        case 'U' -> cri = 90;
                        default -> { return Decoded.EMPTY; }
                    }
                }
            }
            // The chromaticity kit (the last two characters, three on the XM-L2 where they are WWW) fixes which
            // chromaticity bins are shipped ("Shipments will always adhere to the chromaticity bin restrictions
            // specified by the order code", Standard Chromaticity Kits tables of the three documents). Kits of
            // different bin sets are not interchangeable, so the kit is part of the variant and must agree.
            variant = join(variant, "chromaticity kit " + mpn.substring(mpn.length() - (xml ? 3 : 2)));
            double angle = switch (series) { case "XPE" -> 110; case "XPG" -> 125; default -> 120; };
            String pkg = switch (series) { case "XPE" -> "XLamp XP-E2"; case "XPG" -> "XLamp XP-G3"; default -> "XLamp XM-L2"; };
            return new Decoded(Optional.of(mpn), Optional.of(ColourClass.WHITE), OptionalDouble.empty(),
                    Optional.of(pkg), OptionalDouble.of(angle), OptionalDouble.of(row[1]), OptionalDouble.empty(),
                    Optional.empty(), Optional.ofNullable(variant), Optional.of("Cree"), OptionalDouble.of(row[0]),
                    OptionalDouble.of(cri));
        }
        if (!COLOUR.containsKey(mpn)) {
            return Decoded.EMPTY;
        }
        ColourClass colour;
        double angle;
        switch (colourCode) {
            case "RY" -> { colour = ColourClass.ROYAL_BLUE; angle = 135; }
            case "BL" -> { colour = ColourClass.BLUE; angle = 135; }
            case "GR" -> { colour = ColourClass.GREEN; angle = 135; }
            case "AM" -> { colour = ColourClass.AMBER; angle = 130; }
            case "PA" -> { colour = ColourClass.AMBER; angle = 105; variant = join(variant, "PC amber"); }
            case "RO" -> { colour = ColourClass.RED_ORANGE; angle = 130; }
            case "RD" -> { colour = ColourClass.RED; angle = 130; }
            default -> { return Decoded.EMPTY; }
        }
        // The order code's last five characters are the kit number: flux group letter, wavelength group. Both are kept
        // as bin codes (the data sheet's flux column is not tied to the code in the extracted text).
        String kit = mpn.substring(mpn.length() - 3);
        variant = join(variant, "kit " + kit);
        return new Decoded(Optional.of(mpn), Optional.of(colour), OptionalDouble.empty(), Optional.of("XLamp XP-E2"),
                OptionalDouble.of(angle), OptionalDouble.empty(), OptionalDouble.empty(), Optional.empty(),
                Optional.ofNullable(variant), Optional.of("Cree"), OptionalDouble.empty(), OptionalDouble.empty());
    }

    private static String join(String a, String b) {
        return a == null ? b : a + ", " + b;
    }
}
