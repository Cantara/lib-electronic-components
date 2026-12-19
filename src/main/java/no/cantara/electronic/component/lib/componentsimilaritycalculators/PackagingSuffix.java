package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * The one rule for ordering and packaging suffixes: a suffix that only says how a part is delivered (bulk bag,
 * fan-fold, tape and reel, ammo box, lead-free finish) is not part of the device, so two part numbers that differ
 * only in such a suffix are scored as the same device.
 *
 * <p>A suffix is dropped <b>only</b> when it is listed in {@link #RULES}: each rule names the manufacturer family
 * and the device it was read for, the exact codes the manufacturer's ordering table lists for that device, and the
 * document they come from. The same letters on another device or from another manufacturer are not dropped (onsemi
 * {@code G} is "Pb-free" on a 2N3906, but nothing is known about a {@code G} after a 1N4148). Any suffix that is not
 * in a table stays part of the part number, so it still makes the pair a mismatch: this class never guesses.</p>
 *
 * <p>To add a code, read the manufacturer's ordering table, add the code to the rule of the device it belongs to
 * (or add a rule) with the URL of the document, and add a test. Do not add a code from memory.</p>
 */
final class PackagingSuffix {

    /** Packaging codes of one device family, as a manufacturer document lists them. */
    private record Rule(String family, String device, List<String> codes, String source) {
        Pattern pattern() {
            String alternatives = String.join("|", codes.stream()
                    .sorted(Comparator.comparingInt(String::length).reversed().thenComparing(Comparator.naturalOrder()))
                    .map(Pattern::quote).toList());
            return Pattern.compile("^(" + device + ")(" + alternatives + ")$", Pattern.CASE_INSENSITIVE);
        }
    }

    // Every source below is the ordering table (or ordering-code column) of the cited manufacturer document.
    private static final List<Rule> RULES = List.of(
            // onsemi 2N3904: TO-92-3 LF Pb-free, BU = bulk bag, TA/TAR = fan-fold, TF/TFR = tape and reel
            new Rule("onsemi 2N3904", "2N3904", List.of("BU", "TA", "TAR", "TF", "TFR"),
                    "https://www.onsemi.com/pdf/datasheet/2n3904-d.pdf"),
            // onsemi 2N3906: G = Pb-free, RL1/RLRA = tape and reel, RLRM/RLRP = tape and ammo box
            new Rule("onsemi 2N3906", "2N3906",
                    List.of("G", "RL1", "RL1G", "RLRA", "RLRAG", "RLRM", "RLRMG", "RLRP", "RLRPG"),
                    "https://www.onsemi.com/pdf/datasheet/2n3906-d.pdf"),
            // onsemi BC546/BC547/BC548: G = Pb-free, RL/RL1 = tape and reel, ZL1 = ammo box
            new Rule("onsemi BC546-BC548", "BC546B|BC547[ABC]|BC548[BC]",
                    List.of("G", "RL", "RLG", "RL1", "RL1G", "ZL1G"),
                    "https://www.onsemi.com/pdf/datasheet/bc546-d.pdf"),
            // onsemi 1N4001-1N4007: G = Pb-free bag, RL/RLG = tape and reel
            new Rule("onsemi 1N4001-1N4007", "1N400[1-7]", List.of("G", "RL", "RLG"),
                    "https://www.onsemi.com/pdf/datasheet/1n4001-d.pdf"),
            // onsemi 2N7002K: T1G = SOT-23 3000 per reel, T7G = SOT-23 3500 per reel (2V7002KT1G is the
            // automotive part and is not listed as a packaging variant)
            new Rule("onsemi 2N7002K", "2N7002K", List.of("T1G", "T7G"),
                    "https://www.onsemi.com/pdf/datasheet/2n7002k-d.pdf"),
            // Vishay 1N4148: ordering codes 1N4148-TAP (ammopack) or 1N4148TR (tape and reel)
            new Rule("Vishay 1N4148", "1N4148", List.of("-TAP", "TR"),
                    "https://www.vishay.com/docs/81857/1n4148.pdf"),
            // Vishay BAT54-V family: -GS18 (13 inch reel) or -GS08 (7 inch reel), both tape and reel
            new Rule("Vishay BAT54-V", "BAT54[ACS]?-V", List.of("-GS18", "-GS08"),
                    "https://sy-dep-epc-lpc.web.cern.ch/components/datasheets/epc-lpc%20(converters)/BAT54%20-%20Schottky%20Diode%20-%20VISHAY.pdf"),
            // Micro Commercial Components DO-41 zener 1N4736AP thru 1N4764AP: (Part Number)-TP tape and reel,
            // -AP ammo packing, -BP bulk. (Verified for this range only: the 1N4733A range is another document.)
            new Rule("Micro Commercial DO-41 zener", "1N47(?:3[6-9]|[45]\\d|6[0-4])AP?", List.of("-TP", "-AP", "-BP"),
                    "https://www.qdatasheet.com/pdf-view/1N4736AP-MCC.pdf")
    );

    private static final List<Pattern> PATTERNS = RULES.stream().map(Rule::pattern).toList();

    private PackagingSuffix() {
    }

    /**
     * The part number without a packaging suffix from {@link #RULES}, or the part number unchanged when it has no
     * such suffix (an unknown suffix is never dropped).
     */
    static String base(String mpn) {
        if (mpn == null) {
            return null;
        }
        String s = mpn.trim().toUpperCase(Locale.ROOT);
        for (Pattern p : PATTERNS) {
            var m = p.matcher(s);
            if (m.matches()) {
                return m.group(1);
            }
        }
        return mpn;
    }
}
