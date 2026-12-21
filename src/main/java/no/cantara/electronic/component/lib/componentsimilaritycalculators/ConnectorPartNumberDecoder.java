package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import java.util.Optional;
import java.util.OptionalInt;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pitch, pin count, row count, mounting type, gender, orientation and plating of a connector part number, read only
 * from the manufacturers' documents listed below. A part number that is not an entry (or a documented key) of those
 * documents decodes to {@link Decoded#EMPTY}: unknown, never a guess and never a default.
 *
 * <p>Fields a document does not state for a part stay empty (the JST series pages give pitch and circuits per part
 * number but do not say what the {@code B}/{@code S}/{@code BM}/{@code SM} prefixes mean, so mounting type and gender
 * of JST parts are empty and the prefix and tail are kept in {@link Decoded#variant()}).</p>
 *
 * <p>Documents read:</p>
 * <ul>
 *   <li>Samtec TSW/HTSW and SSW/SSQ catalog pages (series - pin centers - pins per row - lead style - plating - row
 *       option - other option; TSW/SSW are through-hole post header / socket).
 *       https://suddendocs.samtec.com/catalog_english/tsw_th.pdf and .../ssw_th.pdf</li>
 *   <li>TE Connectivity product pages of the Buchanan PCB terminal blocks 282836 (5.00 mm), 282837 (5.08 mm), 282838
 *       and 282842 (10.00 mm), 284392 (3.81 mm) and of the AMP CT header 292161 (2.00 mm): the number after the
 *       last dash is the position count, a prefix {@code 1-} adds ten (1-284392-0 is 10 positions, 1-284392-2 is 12,
 *       1-282836-0 is 10). https://www.te.com/en/product-1-284392-0.html and the pages of the other parts</li>
 *   <li>JST series pages (part number tables by circuit count): XH 2.5 mm, PH 2.0 mm, SH 1.0 mm, GH 1.25 mm, ZH 1.5
 *       mm. https://www.jst-mfg.com/product/detail_e.php?series=277 (XH), 199 (PH), 231 (SH), 105 (GH), 287 (ZH)</li>
 *   <li>Harwin M20-999 technical drawing / datasheet: M20-999 + two digits positions + two digits size/finish; pitch,
 *       single row, male, straight, through-hole from the product pages.
 *       https://content.harwin.com/asset/640f59f4-1860-40fe-82ef-f2a104ffa7d8/DRG-00479-Technical-Drawing-Datasheet-M20-999-pdf.pdf</li>
 * </ul>
 * <p>Not decoded: Molex (Micro-Fit 43045, KK, PicoBlade: molex.com did not answer), Amphenol, other TE series (the
 * handler's earlier values for 284392 "2.54 mm edge header" and 282838 "7.5 mm" contradicted the TE product pages and are
 * not used), Wuerth WR-PHD (no document read).</p>
 */
public final class ConnectorPartNumberDecoder {

    /** Decoded fields; every field is empty when no document states it. */
    public record Decoded(Optional<String> series, Optional<String> vendor, Optional<String> pitchMm,
                          OptionalInt positions, OptionalInt rows, Optional<String> mounting, Optional<String> gender,
                          Optional<String> orientation, Optional<String> plating, String variant) {
        static final Decoded EMPTY = new Decoded(Optional.empty(), Optional.empty(), Optional.empty(),
                OptionalInt.empty(), OptionalInt.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), "");

        /** True when the part number is not in a listed document. */
        public boolean isEmpty() {
            return series.isEmpty();
        }
    }

    private ConnectorPartNumberDecoder() {
    }

    private static Optional<String> o(String s) {
        return Optional.ofNullable(s);
    }

    private static Decoded d(String vendor, String series, String pitch, int positions, int rows, String mounting,
                             String gender, String orientation, String plating, String variant) {
        return new Decoded(Optional.of(series), Optional.of(vendor), o(pitch), OptionalInt.of(positions),
                rows > 0 ? OptionalInt.of(rows) : OptionalInt.empty(), o(mounting), o(gender), o(orientation),
                o(plating), variant);
    }

    // TE: [prefix-]series-suffix
    private static final Pattern TE = Pattern.compile("^(?:(\\d)-)?(282836|282837|282838|282842|284392|292161)-(\\d)$");
    // Samtec: series-centers pins-per-row - lead style - plating - row option [- other options]
    private static final Pattern SAMTEC = Pattern.compile(
            "^(TSW|SSW)-([12])(\\d{2})-(\\d{2})-(F|GF|L|G|T)-([SDTQ])(?:-([A-Z0-9-]+))?$");
    private static final java.util.Set<Integer> HARWIN_POSITIONS = java.util.Set.of(2, 3, 4, 5, 6, 7, 8, 9, 10, 12,
            13, 14, 15, 16, 18, 20, 25, 30, 32, 36, 40);
    private static final Pattern HARWIN = Pattern.compile("^M20-999(\\d{2})(\\d{2})$");

    /** One JST form: regex with the circuit count in group 1, series, pitch, variant label. */
    private record JstForm(Pattern pattern, String series, String pitch, String form) {
    }

    private static JstForm jst(String regex, String series, String pitch, String form) {
        return new JstForm(Pattern.compile(regex), series, pitch, form);
    }

    private static final JstForm[] JST = {
            // XH (series page 277): XHP-n, BnB-XH-A / -2 / -AM, SnB-XH-A / -A-1
            jst("^XHP-(\\d{1,2})$", "XH", "2.5", "XHP"),
            jst("^B(\\d{1,2})B-XH-(A|2|AM)$", "XH", "2.5", "B-XH-$2"),
            jst("^S(\\d{1,2})B-XH-(A|A-1)$", "XH", "2.5", "S-XH-$2"),
            // PH (199): PHR-n, BnB-PH-K-S, SnB-PH-K-S, BnB-PH-SM4-TB, SnB-PH-SM4-TB
            jst("^PHR-(\\d{1,2})$", "PH", "2.0", "PHR"),
            jst("^B(\\d{1,2})B-PH-(K-S|SM4-TB)$", "PH", "2.0", "B-PH-$2"),
            jst("^S(\\d{1,2})B-PH-(K-S|SM4-TB)$", "PH", "2.0", "S-PH-$2"),
            // SH (231): SHR-nnV-S, SHR-nnV-S-B, BMnnB-SRSS-TB, SMnnB-SRSS-TB
            jst("^SHR-(\\d{2})V-S(-B)?$", "SH", "1.0", "SHR-S$2"),
            jst("^BM(\\d{2})B-SRSS-TB$", "SH", "1.0", "BM-SRSS-TB"),
            jst("^SM(\\d{2})B-SRSS-TB$", "SH", "1.0", "SM-SRSS-TB"),
            // GH (105): GHR-nnV-S, BMnnB-GHS-TBT, SMnnB-GHS-TB
            jst("^GHR-(\\d{2})V-S$", "GH", "1.25", "GHR-S"),
            jst("^BM(\\d{2})B-GHS-TBT$", "GH", "1.25", "BM-GHS-TBT"),
            jst("^SM(\\d{2})B-GHS-TB$", "GH", "1.25", "SM-GHS-TB"),
            // ZH (287): ZHR-n, BnB-ZR, SnB-ZR, with -3.4 and the SM tails of the table
            jst("^ZHR-(\\d{1,2})$", "ZH", "1.5", "ZHR"),
            jst("^B(\\d{1,2})B-ZR(-3\\.4|-SM4-TF)?$", "ZH", "1.5", "B-ZR$2"),
            jst("^S(\\d{1,2})B-ZR(-3\\.4|-SM2-TF|-SM4A-TF)?$", "ZH", "1.5", "S-ZR$2"),
    };

    /** Decodes a part number; {@link Decoded#EMPTY} when no listed document has it. */
    public static Decoded decode(String mpn) {
        if (mpn == null) {
            return Decoded.EMPTY;
        }
        String p = mpn.trim().toUpperCase(java.util.Locale.ROOT);
        Matcher m;
        if ((m = TE.matcher(p)).matches()) {
            return te(m);
        }
        if ((m = SAMTEC.matcher(p)).matches()) {
            return samtec(m);
        }
        if ((m = HARWIN.matcher(p)).matches()) {
            int n = Integer.parseInt(m.group(1));
            String xx = m.group(2);
            // positions listed in the datasheet: 02 to 10, 12 to 16, 18, 20, 25, 30, 32, 36, 40
            if (!HARWIN_POSITIONS.contains(n)) {
                return Decoded.EMPTY;
            }
            // the product pages for XX = 45 say: gold on contact and termination
            return d("Harwin", "M20-999", "2.54", n, 1, "THT", "male", "straight", xx.equals("45") ? "Au" : null,
                    "XX" + xx);
        }
        for (JstForm f : JST) {
            m = f.pattern().matcher(p);
            if (m.matches()) {
                int n = Integer.parseInt(m.group(1));
                if (n < 1 || n > 20) {
                    return Decoded.EMPTY;
                }
                String form = f.form();
                for (int g = 2; g <= m.groupCount(); g++) {
                    form = form.replace("$" + g, m.group(g) == null ? "" : m.group(g));
                }
                return d("JST", f.series(), f.pitch(), n, 1, null, null, null, null, form);
            }
        }
        return Decoded.EMPTY;
    }

    private static Decoded te(Matcher m) {
        int prefix = m.group(1) == null ? 0 : Integer.parseInt(m.group(1));
        int suffix = Integer.parseInt(m.group(3));
        String series = m.group(2);
        // only the prefix 1- is read (1-284392-0, 1-284392-2, 1-282836-0, 1-282837-0 on the TE pages)
        if (prefix > 1) {
            return Decoded.EMPTY;
        }
        int positions = prefix * 10 + suffix;
        if (positions < 2) {
            return Decoded.EMPTY;
        }
        return switch (series) {
            case "282836" -> d("TE Connectivity", "Buchanan 282836", "5.00", positions, 1, "THT", null, "90 degree", "Sn", "");
            case "282837" -> d("TE Connectivity", "Buchanan 282837", "5.08", positions, 1, "THT", null, "90 degree", "Sn", "");
            case "282838" -> d("TE Connectivity", "Buchanan 282838", "10.00", positions, 1, "THT", null, "90 degree", "Sn", "");
            case "282842" -> d("TE Connectivity", "Buchanan 282842", "10.00", positions, 1, "THT", null, "90 degree", "Sn", "");
            case "284392" -> d("TE Connectivity", "Buchanan 284392", "3.81", positions, 1, "THT", null, "side entry", "Sn", "");
            default -> d("TE Connectivity", "AMP CT 292161", "2.00", positions, 1, "THT", "male", "vertical", "Sn", "");
        };
    }

    private static Decoded samtec(Matcher m) {
        String series = m.group(1);
        boolean tsw = series.equals("TSW");
        String centres = m.group(2).equals("1") ? "2.54" : "5.08";
        if (!tsw && m.group(2).equals("2")) {
            return Decoded.EMPTY; // SSW page lists -1 only
        }
        int perRow = Integer.parseInt(m.group(3));
        if (perRow < 1 || perRow > 50 || (m.group(2).equals("2") && perRow > 25)) {
            return Decoded.EMPTY;
        }
        String row = m.group(6);
        int rows = switch (row) {
            case "S" -> 1;
            case "D", "Q" -> 2;
            default -> 3;
        };
        String plating = switch (m.group(5)) {
            case "F" -> tsw ? "Au flash post, Sn tail" : "Au flash contact, Sn tail";
            case "GF" -> tsw ? "Au 3u post and tail" : null;
            case "L" -> "Au 10u contact, Sn tail";
            case "G" -> tsw ? null : "Au 20u contact, Au flash tail";
            default -> "Sn";
        };
        if (plating == null) {
            return Decoded.EMPTY; // code not in this series' plating table
        }
        String option = m.group(7);
        String orientation = "straight";
        String extra = "";
        if (option != null) {
            // TSW page, OTHER OPTION: "-LA = -RA Option with -LL Option", so LA is a right-angle option too
            if (option.equals("RA") || option.equals("RE") || option.equals("NA") || option.equals("LA")) {
                orientation = "right angle";
            } else if (!option.equals("LL") && !option.equals("LC") && !option.equals("LA")) {
                return Decoded.EMPTY; // option not in the page's other-option list
            }
            extra = "-" + option;
        }
        // row option Q is double row at 5.08 mm row space, a different footprint from D
        String variant = "lead " + m.group(4) + (row.equals("Q") ? " row-space 5.08" : "") + extra;
        return d("Samtec", series, centres, perRow * rows, rows, "THT", tsw ? "male" : "female", orientation, plating,
                variant);
    }
}
