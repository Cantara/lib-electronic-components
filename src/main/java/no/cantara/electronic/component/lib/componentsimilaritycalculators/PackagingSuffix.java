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
                    "https://www.qdatasheet.com/pdf-view/1N4736AP-MCC.pdf"),
            // onsemi MC7800 ordering table: G = Pb-free (rail, TO-220 T and D2PAK D2T and DPAK DT), R4G = D2PAK
            // 800 per tape and reel, RKG = DPAK 2500 per tape and reel
            new Rule("onsemi MC7800 TO-220", "MC78\\d\\d(?:AE|A)?[BC]T", List.of("G"),
                    "https://www.onsemi.com/pdf/datasheet/mc7800-d.pdf"),
            new Rule("onsemi MC7800 D2PAK", "MC78\\d\\d(?:AE|A)?[BC]D2T", List.of("G", "R4G"),
                    "https://www.onsemi.com/pdf/datasheet/mc7800-d.pdf"),
            new Rule("onsemi MC7800 DPAK", "MC78\\d\\d(?:AE|A)?[BC]DT", List.of("G", "RKG"),
                    "https://www.onsemi.com/pdf/datasheet/mc7800-d.pdf"),
            // onsemi MC7900 ordering table: (Pb-Free) G, R4G = D2PAK 800 per tape and reel
            new Rule("onsemi MC7900 TO-220", "MC79\\d\\dA?[BC]T", List.of("G"),
                    "https://www.onsemi.com/pdf/datasheet/mc7900-d.pdf"),
            new Rule("onsemi MC7900 D2PAK", "MC79\\d\\dA?[BC]D2T", List.of("G", "R4G"),
                    "https://www.onsemi.com/pdf/datasheet/mc7900-d.pdf"),
            // onsemi LM317 ordering table: TG = TO-220 Pb-free rail, D2TG = D2PAK-3 rail, D2TR4G = 800 tape and reel
            new Rule("onsemi LM317 TO-220", "LM317B?T", List.of("G"),
                    "https://www.onsemi.com/download/data-sheet/pdf/lm317-d.pdf"),
            new Rule("onsemi LM317 D2PAK", "LM317B?D2T", List.of("G", "R4G"),
                    "https://www.onsemi.com/download/data-sheet/pdf/lm317-d.pdf"),
            // STMicroelectronics L78 order codes (Table 27): DPAK and D2PAK parts end -TR (tape and reel)
            new Rule("ST L78 DPAK/D2PAK", "L78\\d\\d(?:AB|AC|C)(?:DT|D2T)", List.of("-TR"),
                    "https://www.st.com/resource/en/datasheet/l78.pdf"),
            // STMicroelectronics L78L order codes (Table 29): SO-8 -TR / TR on D13, TO-92 -AP (ammopack) or -TR / TR
            // (tape and reel), SOT-89 TR
            new Rule("ST L78L SO-8", "L78L\\d\\d(?:AB|AC|C)D", List.of("-TR"),
                    "https://www.st.com/resource/en/datasheet/l78l.pdf"),
            new Rule("ST L78L SO-8 13 inch", "L78L\\d\\d(?:AB|AC|C)D13", List.of("TR"),
                    "https://www.st.com/resource/en/datasheet/l78l.pdf"),
            new Rule("ST L78L TO-92", "L78L\\d\\d(?:AB|AC|C)Z", List.of("-AP", "-TR", "TR"),
                    "https://www.st.com/resource/en/datasheet/l78l.pdf"),
            new Rule("ST L78L SOT-89", "L78L\\d\\d(?:AB|AC|C)U", List.of("TR"),
                    "https://www.st.com/resource/en/datasheet/l78l.pdf"),
            // Diodes Incorporated AP2112 ordering information: TR = tape and reel, G1 = green; every listed part ends TRG1
            new Rule("Diodes AP2112", "AP2112(?:K|M|R5A|R5)-(?:1\\.2|1\\.8|2\\.5|2\\.6|3\\.3)", List.of("TRG1"),
                    "https://www.diodes.com/assets/Datasheets/AP2112.pdf"),

            // Texas Instruments op-amps (S16). TI's "Package Option Addendum" lists both an orderable and the same
            // orderable with E4 or G4 appended. The code is dropped only for the orderables whose two rows, both
            // Active, show the same package and pin count, the same quantity and carrier and the same operating
            // temperature range (checked row by row in the fetched table, one rule per document and code). The
            // documents do not define the letters; the identical rows are the evidence. E3/G3 rows, Obsolete
            // rows and rows that differ stay a mismatch.
            new Rule("TI LM158-LM2904 dual (SLOS068AB) E4", "LM258AP|LM258P|LM2904P|LM358AP|LM358P", List.of("E4"),
                    "https://www.ti.com/lit/ds/symlink/lm358.pdf"),
            new Rule("TI LM158-LM2904 dual (SLOS068AB) G4", "LM258ADR|LM258DR|LM2904AVQDR|LM2904AVQPWR|LM2904BIDR|LM2904VQDR|LM2904VQPWR|LM358BAIDDFR|LM358BAIDR|LM358BIDR|LM358BIPWR", List.of("G4"),
                    "https://www.ti.com/lit/ds/symlink/lm358.pdf"),
            new Rule("TI LM124-LM2902 quad (SLOS066AE) E4", "LM224ADR|LM224N|LM2902DR|LM2902PWR|LM324DR|LM324NSR|LM324PWR", List.of("E4"),
                    "https://www.ti.com/lit/ds/symlink/lm324.pdf"),
            new Rule("TI LM124-LM2902 quad (SLOS066AE) G4", "LM124DR|LM224ADR|LM224DR|LM224KADR|LM2902DR|LM2902KAVQPWR|LM2902KNSR|LM2902PWR|LM324ANSR|LM324APWR|LM324DR|LM324KADR|LM324NSR|LM324PWR", List.of("G4"),
                    "https://www.ti.com/lit/ds/symlink/lm324.pdf"),
            new Rule("TI TL071-TL074 (SLOS080W) E4", "TL071CDR|TL071CP|TL072ACDR|TL072ACP|TL072CPWR|TL072IP|TL074BCDR|TL074CPWR|TL074IDR", List.of("E4"),
                    "https://www.ti.com/lit/ds/symlink/tl072.pdf"),
            new Rule("TI TL071-TL074 (SLOS080W) G4", "TL071CDR|TL071HIDBVR|TL071IDR|TL072ACDR|TL072CPSR|TL072CPWR|TL074BCDR|TL074CDR|TL074CPWR|TL074HIDR|TL074IDR|TL074IN", List.of("G4"),
                    "https://www.ti.com/lit/ds/symlink/tl072.pdf"),
            new Rule("TI TL081-TL084 (SLOS081O) E4", "TL081CP|TL082ACDR|TL082BCP|TL082CDR|TL082IDR|TL082IP|TL084BCN|TL084IDR", List.of("E4"),
                    "https://www.ti.com/lit/ds/symlink/tl081.pdf"),
            new Rule("TI TL081-TL084 (SLOS081O) G4", "TL082BCDR|TL082CDR|TL082CPSR|TL082CPWR|TL084BCDR|TL084IDR|TL084QDR", List.of("G4"),
                    "https://www.ti.com/lit/ds/symlink/tl081.pdf"),
            new Rule("TI NE5532 (SLOS075K) E4", "NE5532APSR|NE5532DR|NE5532P|SA5532AP", List.of("E4"),
                    "https://www.ti.com/lit/ds/symlink/ne5532.pdf"),
            new Rule("TI NE5532 (SLOS075K) G4", "NE5532DR|SA5532ADR", List.of("G4"),
                    "https://www.ti.com/lit/ds/symlink/ne5532.pdf"),
            new Rule("TI NE5534 (SLOS070D) E4", "NE5534ADR|NE5534AP|NE5534DR|NE5534P|SA5534AP", List.of("E4"),
                    "https://www.ti.com/lit/ds/symlink/ne5534.pdf"),
            new Rule("TI NE5534 (SLOS070D) G4", "NE5534ADR|NE5534DR", List.of("G4"),
                    "https://www.ti.com/lit/ds/symlink/ne5534.pdf"),
            new Rule("TI LMV321-LMV324 (SLOS263Y) E4", "LMV321IDBVR|LMV324IDR|LMV324IPWR|LMV324QPWR|LMV358IDR", List.of("E4"),
                    "https://www.ti.com/lit/ds/symlink/lmv321.pdf"),
            new Rule("TI LMV321-LMV324 (SLOS263Y) G4", "LMV321IDBVR|LMV324IDR|LMV324IPWR|LMV324QDR|LMV358IDGKR|LMV358IDR|LMV358IPWR|LMV358QDGKR", List.of("G4"),
                    "https://www.ti.com/lit/ds/symlink/lmv321.pdf")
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
