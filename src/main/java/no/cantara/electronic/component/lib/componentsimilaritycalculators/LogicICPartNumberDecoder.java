package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads the series, grade, technology, function, revision and package of a 74-series or 4000-series logic IC from
 * its part number.
 *
 * <p>Only the numbering schemes of the manufacturers below are decoded, and only with the package and packing codes
 * that a read document lists. Anything else gives {@link Decoded#EMPTY}: unknown, never a guess.</p>
 *
 * <h2>Texas Instruments: {@code SN54/SN74}, {@code CD74}, {@code CD4xxx}</h2>
 * <ul>
 *   <li>Anatomy of a TI logic part number (prefix 54 military / 74 commercial, family, special feature letter,
 *       bit width {@code 1G/2G/3G}, function, revision letter, package, tape and reel; blank = tube; the family
 *       list): TI SLYB236, "Interpreting TI Logic part numbers", https://ti.com/lit/ml/slyb236/slyb236.pdf</li>
 *   <li>{@code R} = large tape and reel, {@code T} = small tape and reel (same document, and the ordering tables
 *       of SN74LVC00A, 2500 against 250 per reel: https://www.ti.com/lit/ds/symlink/sn74lvc00a.pdf).</li>
 *   <li>{@code G4} and {@code E4}: "there will be no difference in performance between a device labelled SN74xxG4
 *       and SN74xx" (SLYB236, question 2). In the ordering tables the {@code DR} and {@code DRG4} lines have the
 *       same package, pin count, reel size, temperature range and marking
 *       (https://www.ti.com/lit/ds/symlink/sn74hc00.pdf). {@code G3} is listed in some tables but SLYB236 does
 *       not define it, so it is not decoded.</li>
 *   <li>Package codes, each from the "Packaging information" table of a datasheet that lists it:
 *       D SOIC (14 pin 3.90 mm body; SN74HC00, https://www.ti.com/lit/ds/symlink/sn74hc00.pdf), DW SOIC wide
 *       (SN74HC244, https://www.ti.com/lit/ds/symlink/sn74hc244.pdf), DB SSOP, N PDIP, NS SOP, PW TSSOP,
 *       J CDIP, W CFP (SN74HC00), DBV SOT-23, DCK SC70, DPW X2SON
 *       (SN74LVC1G00, https://www.ti.com/lit/ds/symlink/sn74lvc1g00.pdf), DGV TVSOP, RGY VQFN
 *       (SN74AHC00, https://www.ti.com/lit/ds/symlink/sn74ahc00.pdf).</li>
 *   <li>CD74HC/HCT: {@code E} PDIP, {@code M}/{@code M96}/{@code MT} SOIC (tube, reel, small reel), PW/PWR TSSOP,
 *       NSR SOP (https://www.ti.com/lit/ds/symlink/cd74hc00.pdf, https://www.ti.com/lit/ds/symlink/cd74hc4066.pdf).</li>
 *   <li>CD4000: buffered {@code B} (https://www.ti.com/lit/ds/symlink/cd4011b.pdf) and unbuffered {@code UB}
 *       (https://www.ti.com/lit/ds/symlink/cd4069ub.pdf); {@code E} PDIP, {@code M}/{@code M96}/{@code MT} SOIC,
 *       {@code F}/{@code F3A} ceramic DIP, {@code PW}/{@code PWR} TSSOP, {@code NSR} SOP.</li>
 *   <li>Standard TTL without a family letter ({@code SN7400}): https://www.ti.com/lit/ds/symlink/sn74ls00.pdf.</li>
 * </ul>
 *
 * <p>DCT SSOP (8 pin), DCU VSSOP and YZP DSBGA: SN74LVC2G00, https://www.ti.com/lit/ds/symlink/sn74lvc2g00.pdf.</p>
 *
 * <h2>onsemi: {@code MC74HC/HCT/VHC/VHCT/LCX/AC/ACT} and {@code MC14xxxB}</h2>
 * <p>Ordering tables of MC74HC00A, 04A, 08A, 138A, 244A, 245A, 574A (https://www.onsemi.com/pdf/datasheet/mc74hc00a-d.pdf
 * and the same path for the others), MC74VHC00 (mc74vhc00-d.pdf), MC74LCX00 (mc74lcx00-d.pdf), MC74AC00
 * (mc74ac00-d.pdf). The 4000-series {@code MC14017B}, {@code MC14040B}, {@code MC14051B/52B/53B} and {@code MC14093B}
 * are read as the 4000 B series with the same function number as the CD4xxx part: each of those data sheets
 * (https://www.onsemi.com/pdf/datasheet/mc14017b-d.pdf, mc14040b-d.pdf, mc14051b-d.pdf, mc14093b-d.pdf) states
 * "pin-for-pin replacement" or "compatible" for the CD4xxx part. Other MC14 numbers are not decoded. Codes: {@code D} SOIC narrow body, {@code DW} SOIC wide, {@code DT} TSSOP,
 * {@code G} Pb-free, {@code R2} tape and reel. {@code -Q} (automotive qualification) is not decoded, and
 * the {@code N} suffix (PDIP) of older MC74HC parts is not in any document that could be read, so it is not decoded.</p>
 *
 * <h2>Bare names</h2>
 * <p>{@code 74HC00} (no vendor prefix) is decoded with the TI family list and no package: a bare name states no
 * package, so a package is not compared. A package letter after a bare name is not decoded.</p>
 *
 * <p>Not decoded: Nexperia (no document could be fetched; the server refused every request), Texas Instruments
 * {@code SNJ54}/{@code 5962}, onsemi/Fairchild {@code NC7S}, {@code MM74}, other onsemi {@code MC14xxx}, ST {@code M74HC},
 * Nexperia {@code HEF40xx}, {@code 74LVC1G} with a vendor suffix and any family not in SLYB236.</p>
 */
final class LogicICPartNumberDecoder {

    enum PackageState { NOT_STATED, KNOWN, UNREADABLE }

    /**
     * One decoded logic IC.
     *
     * @param series     {@code 74xx} or {@code 4000}
     * @param grade      {@code 54} (military) or {@code 74} (commercial); empty for 4000 series
     * @param technology family and special feature, for example {@code HC}, {@code LVCH}, {@code STD}, {@code 4000B}
     * @param function   bit width and function number, for example {@code 00}, {@code 1G00}, {@code 245}
     * @param maker      {@code TI}, {@code ONSEMI} or {@code BARE}
     * @param revision   revision letter, empty when none
     * @param packageState whether the part number states a package, and whether it could be read
     * @param packageName canonical package name when known
     */
    record Decoded(Optional<String> series, Optional<String> grade, Optional<String> technology,
                   Optional<String> function, Optional<String> maker, String revision, PackageState packageState,
                   Optional<String> packageName) {

        static final Decoded EMPTY = new Decoded(Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), "", PackageState.NOT_STATED, Optional.empty());

        boolean isEmpty() {
            return function.isEmpty();
        }
    }

    /** Families listed in SLYB236 (the family column of "Anatomy of a Logic Part Number"). */
    private static final List<String> TI_FAMILIES = List.of("ABTE", "ABT", "AC", "ACT", "AHCT", "AHC", "ALB", "ALS",
            "ALVCH", "ALVC", "ALVT", "AS", "AUC", "AUP", "AVC", "AXC", "BCT", "FB", "FCT", "F", "GTLP", "GTL",
            "HCS", "HCT", "HC", "HSTL", "LS", "LVC", "LVT", "S");

    private static final String TI_FAMILY_RE = alternatives(TI_FAMILIES);

    /** Special feature letters of SLYB236: D level shifting diode, H bus hold, R damping resistor, S Schottky clamp, Z power-up 3-state. */
    private static final String FEATURE_RE = "([DHRSZ])?";

    /** TI packages as the SN74 and SN54 datasheets list them, canonical name by code. */
    private static final Map<String, String> TI_PACKAGES = Map.ofEntries(
            Map.entry("D", "SOIC"), Map.entry("DW", "SOIC-WIDE"), Map.entry("DB", "SSOP"), Map.entry("N", "PDIP"),
            Map.entry("NS", "SOP-NS"), Map.entry("PW", "TSSOP"), Map.entry("J", "CDIP"), Map.entry("W", "CFP"),
            Map.entry("DBV", "SOT-23"), Map.entry("DCK", "SC70"), Map.entry("DPW", "X2SON"),
            Map.entry("DGV", "TVSOP"), Map.entry("RGY", "VQFN"), Map.entry("DCT", "SSOP-DCT"),
            Map.entry("DCU", "VSSOP"), Map.entry("YZP", "DSBGA"));

    /** CD74HC, CD74HCT and CD4000 packages (TI Harris-heritage tables). */
    private static final Map<String, String> CD_PACKAGES = Map.ofEntries(
            Map.entry("E", "PDIP"), Map.entry("M", "SOIC"), Map.entry("M96", "SOIC"), Map.entry("MT", "SOIC"),
            Map.entry("PW", "TSSOP"), Map.entry("PWR", "TSSOP"), Map.entry("NSR", "SOP-NS"),
            Map.entry("F", "CDIP"), Map.entry("F3A", "CDIP"));

    /** onsemi MC74HC packages: ordering tables list DG, DR2G, DTR2G, DWG, DWR2G, DTG. */
    private static final Map<String, String> ONSEMI_PACKAGES = Map.of("D", "SOIC", "DW", "SOIC-WIDE", "DT", "TSSOP");

    private static final Pattern TI_SN = Pattern.compile("^SN(54|74)(" + TI_FAMILY_RE + ")?" + FEATURE_RE
            + "(1G|2G|3G)?(\\d{2,6})([A-C])?(.*)$");
    private static final Pattern BARE = Pattern.compile("^(54|74)(" + TI_FAMILY_RE + ")?" + FEATURE_RE
            + "(1G|2G|3G)?(\\d{2,6})([A-C])?(.*)$");
    private static final Pattern CD74 = Pattern.compile("^CD74(HCT|HC)(\\d{2,5})([A-C])?(.*)$");
    private static final Pattern CD4000 = Pattern.compile("^CD(4\\d{3,4})(UB|B)(.*)$");
    private static final Pattern ONSEMI = Pattern.compile("^MC(74)(VHCT|VHC|HCT|HC|LCX|ACT|AC)(\\d{2,5})(A)?(.*)$");
    private static final Pattern ONSEMI_4000 = Pattern.compile("^MC14(017|040|051|052|053|093)B(.*)$");

    private static final Pattern TI_SN_REST;
    private static final Pattern CD_REST;
    private static final Pattern ONSEMI_REST;

    static {
        TI_SN_REST = Pattern.compile("^(" + alternatives(TI_PACKAGES.keySet().stream().toList()) + ")(R|T)?(G4|E4)?$");
        CD_REST = Pattern.compile("^(" + alternatives(CD_PACKAGES.keySet().stream().toList()) + ")(G4|E4)?$");
        ONSEMI_REST = Pattern.compile("^(" + alternatives(ONSEMI_PACKAGES.keySet().stream().toList()) + ")(R2)?G?$");
    }

    private LogicICPartNumberDecoder() {
    }

    static Decoded decode(String mpn) {
        if (mpn == null) {
            return Decoded.EMPTY;
        }
        String s = mpn.trim().toUpperCase(Locale.ROOT);
        Matcher m = TI_SN.matcher(s);
        if (m.matches()) {
            return ti(m);
        }
        m = BARE.matcher(s);
        if (m.matches()) {
            return bare(m);
        }
        m = CD74.matcher(s);
        if (m.matches()) {
            return cd74(m);
        }
        m = CD4000.matcher(s);
        if (m.matches()) {
            return cd4000(m);
        }
        m = ONSEMI.matcher(s);
        if (m.matches()) {
            return onsemi(m);
        }
        m = ONSEMI_4000.matcher(s);
        if (m.matches()) {
            return build("ONSEMI", "4000", null, "4000B", "4" + m.group(1), "", m.group(2), ONSEMI_REST, ONSEMI_PACKAGES);
        }
        return Decoded.EMPTY;
    }

    private static Decoded ti(Matcher m) {
        String technology = (m.group(2) == null ? "STD" : m.group(2)) + (m.group(3) == null ? "" : m.group(3));
        String function = (m.group(4) == null ? "" : m.group(4)) + m.group(5);
        String revision = m.group(6) == null ? "" : m.group(6);
        String tail = m.group(7);
        if (m.group(2) == null && (m.group(3) != null || m.group(4) != null)) {
            return Decoded.EMPTY;   // a feature letter or bit width without a family is not a scheme we read
        }
        return build("TI", "74xx", m.group(1), technology, function, revision, tail, TI_SN_REST, TI_PACKAGES);
    }

    private static Decoded bare(Matcher m) {
        String technology = (m.group(2) == null ? "STD" : m.group(2)) + (m.group(3) == null ? "" : m.group(3));
        if (m.group(2) == null && (m.group(3) != null || m.group(4) != null)) {
            return Decoded.EMPTY;
        }
        String function = (m.group(4) == null ? "" : m.group(4)) + m.group(5);
        String revision = m.group(6) == null ? "" : m.group(6);
        String tail = m.group(7);
        // A bare name states no package; a letter after it is not a code we can attribute to a manufacturer
        PackageState state = tail.isEmpty() ? PackageState.NOT_STATED : PackageState.UNREADABLE;
        return new Decoded(Optional.of("74xx"), Optional.of(m.group(1)), Optional.of(technology),
                Optional.of(function), Optional.of("BARE"), revision, state, Optional.empty());
    }

    private static Decoded cd74(Matcher m) {
        return build("TI", "74xx", "74", m.group(1), m.group(2), m.group(3) == null ? "" : m.group(3), m.group(4),
                CD_REST, CD_PACKAGES);
    }

    private static Decoded cd4000(Matcher m) {
        return build("TI", "4000", null, "4000" + m.group(2), m.group(1), "", m.group(3), CD_REST, CD_PACKAGES);
    }

    private static Decoded onsemi(Matcher m) {
        return build("ONSEMI", "74xx", m.group(1), m.group(2), m.group(3), m.group(4) == null ? "" : m.group(4),
                m.group(5), ONSEMI_REST, ONSEMI_PACKAGES);
    }

    private static Decoded build(String maker, String series, String grade, String technology, String function,
                                 String revision, String tail, Pattern rest, Map<String, String> packages) {
        if (!tail.isEmpty() && Character.isDigit(tail.charAt(0))) {
            return Decoded.EMPTY;   // more digits than the function-number field holds: never a truncated function
        }
        PackageState state;
        Optional<String> pkg = Optional.empty();
        String letters = tail;
        if (letters.isEmpty()) {
            state = PackageState.NOT_STATED;
        } else {
            Matcher r = rest.matcher(letters);
            if (r.matches() && packages.containsKey(r.group(1))) {
                state = PackageState.KNOWN;
                pkg = Optional.of(packages.get(r.group(1)));
            } else {
                state = PackageState.UNREADABLE;
            }
        }
        return new Decoded(Optional.of(series), Optional.ofNullable(grade), Optional.of(technology),
                Optional.of(function), Optional.of(maker), revision, state, pkg);
    }

    private static String alternatives(List<String> codes) {
        return String.join("|", codes.stream()
                .sorted((a, b) -> a.length() != b.length() ? Integer.compare(b.length(), a.length()) : a.compareTo(b))
                .map(Pattern::quote).toList());
    }
}
