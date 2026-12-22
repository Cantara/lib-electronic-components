package no.cantara.electronic.component.lib;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Part numbers that many manufacturers sell under the same number, so the number alone does not say who made the part.
 * {@link MPNUtils#getManufacturer} answers {@link ComponentManufacturer#UNKNOWN} for them instead of guessing
 * a manufacturer from the prefix (1N4148 used to resolve to VISHAY, LM317 to TI, MMBT3904 to GOOD_ARK).
 *
 * <p>Two kinds of number are listed, and each rule names what it was read from:</p>
 * <ul>
 *   <li>numbers registered with an industry registry that any maker may request (JEDEC 1N/2N, JEITA 2SA/2SB/2SC/2SD,
 *       Pro Electron BC), where every manufacturer's datasheet carries the same number;</li>
 *   <li>house numbers that became industry function numbers through second-sourcing (LM317, LM358, NE555, TL431,
 *       TL072, BSS138, ...), listed only where at least two manufacturers' own datasheets for the same number were
 *       read.</li>
 * </ul>
 *
 * <p>This is only about the manufacturer. The decoding handlers still read package and series from the number, so
 * 1N4001 still answers DO-41. A suffix that names the maker (onsemi's trailing G, Diodes' -7-F, Nexperia's ",215")
 * is not used: a rule that needs it must cite the manufacturer's packing or marking document.</p>
 */
public final class MultiSourceNumbers {

    private record Rule(Pattern pattern, String source) { }

    private static Rule rule(String regex, String source) {
        return new Rule(Pattern.compile(regex), source);
    }

    // Patterns run on the normalised MPN (upper case, punctuation removed): see MPNUtils#normalize.
    private static final List<Rule> RULES = List.of(
            rule("^1N[0-9]{3,4}",
                    "EIA-370 / JEDEC JESD370B registers 1N numbers; any maker may request a number "
                            + "(https://secondrise.jedec.org/node/2831, summary only, JEDEC pages blocked). "
                            + "Datasheet footnote: onsemi 1N4001 'Indicates JEDEC Registered Data' "
                            + "(https://www.onsemi.com/pdf/datasheet/1n4001-d.pdf). Same number at Vishay (1N4004-E3/54), "
                            + "onsemi (1N4001G) and Diodes Inc (1N4001-T); 1N4148 at Vishay, onsemi, Diodes Inc; "
                            + "1N5817/19 at onsemi, Vishay, Diodes Inc."),
            rule("^2N[0-9]{3,4}",
                    "EIA-370 / JEDEC JESD370B registers 2N numbers. Vishay 2N7002 sheet says 'This parameter not "
                            + "registered with JEDEC' (https://www.vishay.com/docs/70226/70226.pdf); 2N7002 also at "
                            + "Diodes Inc (2N7002-7-F); 2N3906 at onsemi (2N3906G) and Diodes Inc (MMBT3906-7-F)."),
            rule("^2S[ABCD][0-9]{3,4}",
                    "JIS C 7012 designation; the number after 2SA/2SB/2SC/2SD is assigned by the Japanese registration "
                            + "centre, not owned by one maker. Originated at Toshiba, sold by several makers "
                            + "(https://en.wikipedia.org/wiki/JIS_semiconductor_designation, pointer only). Decision "
                            + "recorded in the PR: registered number, many sellers, so UNKNOWN."),
            rule("^BC8[0-9]{2}",
                    "Pro Electron registered numbers. BC817 at onsemi (BC817-16L) and Nexperia (BC817-40,215); "
                            + "BC846/BC847 at onsemi (BC846CLT1G, BC847ALT3G) and Diodes Inc (BC847B-7-F)."),
            rule("^(MMBT|PN|P2N)(2222|2907|3904|3906)",
                    "SOT-23/TO-92 forms of the registered 2N2222/2N2907/2N3904/2N3906. onsemi (P2N2222AG, PN2222, "
                            + "2N3904) and Diodes Inc (MMBT2222A-7-F, MMBT3904-7-F, MMBT3906-7-F)."),
            rule("^(BSS138|BSS123|BS170)",
                    "BSS138: onsemi datasheet and Diodes Inc BSS138-7-F. BSS123: onsemi BSS123 / BSS123-G and Diodes "
                            + "Inc BSS123-7-F. BS170: onsemi BS170 and Vishay Siliconix combined 2N7000/BS170 sheet."),
            rule("^BSS84(?!P)",
                    "onsemi BSS84 sheet and Diodes Inc BSS84-7-F. BSS84P is a different Infineon part and is excluded."),
            rule("^BAT54|^BAS16|^BAV99|^BAV70",
                    "BAT54 at Diodes Inc (BAT54-7-F, BAT54A-7-F) and onsemi (BAT54LT3G); BAS16 at Diodes Inc and "
                            + "onsemi (BAS16LT1); BAV99 at Diodes Inc (BAV99-7-F) and onsemi (SBAV99LT1G). "
                            + "BAV70 at Diodes Inc; the onsemi BAV70 sheet was not opened."),
            rule("^(LM317|LM324|LM339|LM358)",
                    "TI (LM317DCY, LM324DR, LM339DR, LM358DR), ST (LM317, LM324APT, LM339ADT, LM358DT) and onsemi "
                            + "(LM317TG, LM324DR2G, LM339DR2G, LM358DR2G) all sell these numbers."),
            rule("^NE555",
                    "TI NE555DR and Diodes Inc NE555 S-13."),
            rule("^TL431|^TL072|^TL082",
                    "TL431: TI (TL431ACDBZR), ST (TL431ACZ), onsemi (TL431CDG), Diodes Inc. TL072/TL082: TI "
                            + "(TL072CDR, TL082CDR) and ST (TL072IDT, TL082CDT)."),
            rule("^TIP12[05]",
                    "TIP120/TIP125 at ST (TIP120) and onsemi (TIP120G, TIP125G)."),
            rule("^SMAJ[0-9]",
                    "DO-214AC TVS series: Diodes Inc SMAJxxxA-13-F, ST SMAJxxxA-TR (summary only), Littelfuse and "
                            + "Vishay SMAJ5.0A (summary only)."));

    private MultiSourceNumbers() {
    }

    /** True when the normalised number is sold by several manufacturers, so the manufacturer cannot be read from it. */
    public static boolean isMultiSource(String normalisedMpn) {
        if (normalisedMpn == null || normalisedMpn.isEmpty()) {
            return false;
        }
        for (Rule rule : RULES) {
            if (rule.pattern().matcher(normalisedMpn).find()) {
                return true;
            }
        }
        return false;
    }

    /** The evidence for the rule that claims this number, or empty text when none does (used by tests and reports). */
    public static String sourceFor(String normalisedMpn) {
        if (normalisedMpn != null) {
            for (Rule rule : RULES) {
                if (rule.pattern().matcher(normalisedMpn).find()) {
                    return rule.source();
                }
            }
        }
        return "";
    }
}
