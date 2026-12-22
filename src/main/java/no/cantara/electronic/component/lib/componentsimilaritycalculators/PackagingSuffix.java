package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
public final class PackagingSuffix {

    /** Packaging codes of one device family, as a manufacturer document lists them. */
    private static final Logger logger = LoggerFactory.getLogger(PackagingSuffix.class);

    record Rule(String family, String device, List<String> codes, String tail, String replacement, String source) {
        /** A rule whose code is the last thing in the part number and is dropped. */
        Rule(String family, String device, List<String> codes, String source) {
            this(family, device, codes, "", "", source);
        }

        /** A rule whose code sits before a fixed ending that is kept, and is dropped. */
        Rule(String family, String device, List<String> codes, String tail, String source) {
            this(family, device, codes, tail, "", source);
        }

        /**
         * A rule whose codes are all replaced by one of them, so that the result is still a part number the
         * decoders read (onsemi {@code LT3G} 10,000 reel becomes {@code LT1G} 3,000 reel).
         */
        static Rule normalise(String family, String device, List<String> codes, String replacement, String source) {
            return new Rule(family, device, codes, "", replacement, source);
        }

        /**
         * With a {@code tail}, the code sits inside the part number, before a fixed ending that is kept (the
         * Microchip {@code T} of {@code MCP6002T-I/SN}): the base is the device plus the tail.
         */
        Pattern pattern() {
            String alternatives = String.join("|", codes.stream()
                    .sorted(Comparator.comparingInt(String::length).reversed().thenComparing(Comparator.naturalOrder()))
                    .map(Pattern::quote).toList());
            return Pattern.compile("^(?<d>" + device + ")(?<c>" + alternatives + ")(?<t>" + tail + ")$", Pattern.CASE_INSENSITIVE);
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
            // Diodes Incorporated AP2127 ordering information: TR = tape and reel, G1 = green (its "Packing" and
            // "RoHS/Green" columns); every listed part ends TRG1
            new Rule("Diodes AP2127", "AP2127(?:N3|N|K|R)-(?:ADJ|1\\.0|1\\.2|1\\.5|1\\.8|2\\.5|2\\.8|3\\.0|3\\.3|4\\.2|4\\.75)",
                    List.of("TRG1"), "https://www.diodes.com/assets/Datasheets/AP2127.pdf"),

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
                    "https://www.ti.com/lit/ds/symlink/lmv321.pdf"),

            // ===== BEGIN passive vendors (chip resistors and capacitors) =====================================
            // Rules for the trailing packaging codes of the passive numbering schemes read by ResistorValueExtractor and
            // CapacitorPartNumberDecoder. A packaging code that sits in the middle of a part number (KOA, ROHM,
            // Stackpole, Yageo RT, Nichicon, Chemi-con, AVX) is read by the decoder itself and is not listed here.
            // Capacitors
            new Rule("TDK C short form", "C(?:1005|1608|2012|3216|3225|4532|5750)(?:CH|C0G|JB|X5R|X6S|X7R|X7S|X7T|X8R|JF|Y5V)"
                    + "(?:0G|0J|1A|1C|1E|1V|1H|2A|2D|2E|2J|3A|3D|3F|2V|2W)(?:\\d{3}|\\dR\\d|R\\d{2})[CDFGJKM]",
                    List.of("B", "T", "C"),
                    "https://www.farnell.com/datasheets/1537204.pdf (TDK product guide, B = bulk, T = tape and reel, C = bulk cassette)"),
            new Rule("Samsung CL paper tape", "CL(?:03|05|10|21|31|32|42|43|55)[CGAXWBKYZFMEJ](?:\\d{3}|\\dR\\d|R\\d{2})"
                    + "[NABCDFGJKM][SRQPOALBCDEFGHIJK][0-9A-Z][A-Z][0-9A-Z][A-Z]",
                    List.of("8", "C", "H", "J", "Z", "Y", "O", "3", "D", "L", "2", "7", "E", "G", "R", "W", "S", "F"),
                    "https://m.samsungsem.com/resources/file/jp/support/product_catalog/MLCC_2512.pdf (Part Numbering, 11 Packaging: reel and tape codes, paper and embossed)"),
            new Rule("Vishay 293D matte tin", "293D\\d{2}[0-7]X[09](?:\\d{3}|\\dR\\d)[A-E]", List.of("2TE3", "2WE3", "2DE3", "2RE3"),
                    "https://www.vishay.com/docs/40002/293d.pdf (termination and packaging: 7 inch reel, 13 inch reel, dry pack)"),
            new Rule("Vishay 293D tin/lead", "293D\\d{2}[0-7]X[09](?:\\d{3}|\\dR\\d)[A-E]", List.of("8T", "8W", "8D", "8R"),
                    "https://www.vishay.com/docs/40002/293d.pdf (termination and packaging, tin/lead)"),
            new Rule("KEMET T491", "T491[ABCDEMSTUVWX]\\d{2}[0-7][KM](?:2R5|003|004|006|010|016|020|025|035|050)A[THGNM]", List.of("7280"),
                    "https://content.kemet.com/datasheets/KEM_T2005_T491.pdf (packaging C-Spec: blank = 7 inch reel, 7280 = 13 inch reel)"),
            // Resistors
            new Rule("Panasonic ERA 0201", "ERA-?1A[RPEHK][WBCD](?:\\d{3,4})", List.of("C"),
                    "https://industrial.panasonic.com/cdbs/www-data/pdf/RDM0000/AOA0000C307.pdf (C = pressed carrier tape, 2 mm pitch)"),
            new Rule("Panasonic ERA 0402", "ERA-?2A[RPEHK][WBCD](?:\\d{3,4})", List.of("X"),
                    "https://industrial.panasonic.com/cdbs/www-data/pdf/RDM0000/AOA0000C307.pdf (X = punched carrier tape, 2 mm pitch)"),
            new Rule("Panasonic ERA 0603-1206", "ERA-?(?:3A|6A|8A)[RPEHK][WBCD](?:\\d{3,4})", List.of("V"),
                    "https://industrial.panasonic.com/cdbs/www-data/pdf/RDM0000/AOA0000C307.pdf (V = punched carrier tape, 4 mm pitch)"),
            new Rule("Vishay TNPW 0201-0402", "TNPW(?:0201|0402)(?:\\d+[RKM]\\d*|[RKM]\\d+)[BDF][HEXY]", List.of("ED"),
                    "https://docs.rs-online.com/3272/A700000015009971.pdf (doc 28758: ED = 10000 pieces, 180 mm reel, 2 mm pitch)"),
            new Rule("Vishay TNPW 0603-1210", "TNPW(?:0603|0805|1206|1210)(?:\\d+[RKM]\\d*|[RKM]\\d+)[BDF][HEXY]", List.of("EA"),
                    "https://docs.rs-online.com/3272/A700000015009971.pdf (doc 28758: EA = 5000 pieces, 180 mm reel, 4 mm pitch)"),
            new Rule("Vishay TNPW 0603-1210 13 inch", "TNPW(?:0603|0805|1206|1210)(?:\\d+[RKM]\\d*|[RKM]\\d+)[BDF][HE]", List.of("EC"),
                    "https://docs.rs-online.com/3272/A700000015009971.pdf (doc 28758: EC = 20000 pieces, 330 mm reel, only for 25 and 50 ppm)"),
            new Rule("Vishay MRS", "MRS(?:16|25)000C\\d{4}F", List.of("RP", "CT", "C1"),
                    "https://docs.rs-online.com/b69a/A700000015807037.pdf (doc 28724: RP reel, CT and C1 fan-folded tape in a box)"),
            new Rule("Vishay PTN", "PTN\\d{4}[DEHKLY](?:\\d{4}|\\d+R\\d*|R\\d+)[ABDFGJ][BGS]", List.of("BS", "W0", "WS", "T0", "T1", "T3", "T5", "TF", "TS"),
                    "https://sy-dep-epc-lpc.web.cern.ch/components/datasheets/epc-lpc%20(converters)/PTN_SMD-Resistor-High-Precision-Series_(VISHAY).pdf (doc 60026 packaging table, single-lot codes not listed)"),
            new Rule("Susumu RG", "RG(?:0603|1005|1608|2012|3216)[VNPQR]-(?:\\d{3,4}|\\d+R\\d*|R\\d+)-[WBD]", List.of("-T5", "-T10"),
                    "https://rhopointcomponents.com/download/susumu-rg-series-datasheet (T5 = 5000, T10 = 10000 pieces)"),
            new Rule("Walsin WR", "WR(?:10|12|08|06|04)[XW](?:\\d{3,4}|\\d+R\\d*|R\\d+)[FJ]", List.of("TL", "QL", "GL", "DL"),
                    // The J (AEC-Q200 marker) variants are not listed: a grade code changes the part (PackagingRules policy)
                    "https://www.farnell.com/datasheets/3744488.pdf (packaging T 7 inch, Q 10 inch, G 13 inch, D 7 inch 20k; L = Sn termination)"),
            new Rule("Kamaya RMC", "RMC(?:16S|16|10|18|14|12|01)-?(?:\\d{3,4}|\\d+R\\d*|R\\d+)[FGJ]", List.of("T", "TP", "TH", "B", "BA"),
                    "https://assets.sourcengine.com/datasheets/d93d5be0-ca8c-489f-97d4-a301ac83fd27.pdf (B bulk, T tape and reel, TP plastic, TH 2 mm pitch, BA bulk cartridge)")
            // ===== END passive vendors ====================================================================
    );

    // LED (S17). Each code is a package column or mechanical option of the cited document, bound to the devices the
    // document lists it for.
    private static final List<Rule> LED_RULES = List.of(
            // Cree C503B order code table: the last digit of the kit number is the package column, 1 = Bulk, 2 = Ammo.
            // Only kit numbers the table lists with both rows (identical colour, angle, intensity, wavelength bins
            // and standoff) are bound.
            new Rule("Cree C503B", "(?:" + LEDPartNumberDecoder.C503B_PACKAGED_BASES + ")", List.of("1", "2"),
                    "https://mm.digikey.com/Volume0/opasdata/d220001/medias/docus/4176/C503B-RxS_RxN_AxS_AxN_2011.pdf"),
            // Broadcom HLMP-4700/1700 part numbering system, mechanical option matrix: 00 bulk, 02 tape and reel
            // with straight leads, BH tape and reel with straight leads (T-1 only). 01 (crimped leads), the right
            // angle housings, FH and R1 change the lead form or the selection and stay part of the part number.
            new Rule("Broadcom HLMP T-1 3/4", "HLMP-(?:4700|4719|4740)-[A-Z][A-Z0-9][0B]", List.of("00", "02"),
                    "https://users.ece.utexas.edu/~valvano/mspm0/HLMP-4700.pdf"),
            new Rule("Broadcom HLMP T-1", "HLMP-(?:1700|1719|1790)-[A-Z][A-Z0-9][0B]", List.of("00", "02", "BH"),
                    "https://users.ece.utexas.edu/~valvano/mspm0/HLMP-4700.pdf"),
            // Rohm SML-D12 data sheet: Taping (T86), 3,000 pcs per reel
            new Rule("Rohm SML-D12", "SML-D12(?:Y3W|FW)", List.of("T86"),
                    "https://www.farnell.com/datasheets/2943876.pdf")
    );


    private record Compiled(Pattern pattern, String replacement, String manufacturer) {
    }

    private static final List<Compiled> PATTERNS = allPatterns();

    private static List<Compiled> allPatterns() {
        List<Rule> all = new ArrayList<>(RULES);
        all.addAll(PackagingRules.RULES);
        all.addAll(LED_RULES);
        all.addAll(tiOrderableRules());
        // The manufacturer is the first word of the rule's family name ("onsemi 2N7002K" -> "onsemi")
        return all.stream().map(r -> new Compiled(r.pattern(), r.replacement(), r.family().split(" ")[0])).toList();
    }

    /**
     * The TI logic and op-amp orderables of {@code ti-orderable-packaging.tsv}: each line is one datasheet and one
     * code, with the base orderables the datasheet's Package Option Addendum shows with and without that code.
     */
    private static List<Rule> tiOrderableRules() {
        try (var in = PackagingSuffix.class.getResourceAsStream("/ti-orderable-packaging.tsv")) {
            if (in == null) {
                // Degrade to "no TI rules": every TI base stays unchanged (unknown stays unknown), the rest of the
                // library keeps working. Never fail the static initialiser: that kills PackagingSuffix for good.
                logger.error("ti-orderable-packaging.tsv is missing from the class path; "
                        + "the TI orderable packaging rules are disabled");
                return new ArrayList<>();
            }
            return parseTiOrderableRules(new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)));
        } catch (IOException | RuntimeException e) {
            logger.error("Could not read ti-orderable-packaging.tsv; the TI orderable packaging rules are disabled", e);
            return new ArrayList<>();
        }
    }

    /**
     * Parses the table. A row that does not have exactly four non-empty fields, whose datasheet is not a URL, or
     * whose rule does not compile is logged with its line number and skipped: it is never accepted as a rule.
     */
    static List<Rule> parseTiOrderableRules(BufferedReader reader) throws IOException {
        List<Rule> rules = new ArrayList<>();
        int lineNo = 0;
        for (String line = reader.readLine(); line != null; line = reader.readLine()) {
            lineNo++;
            if (line.isBlank() || line.startsWith("#")) {
                continue;
            }
            String[] f = line.split("\t", -1);
            if (f.length != 4 || f[0].isBlank() || f[1].isBlank() || f[2].isBlank() || f[3].isBlank()
                    || !f[1].startsWith("http")) {
                logger.warn("ti-orderable-packaging.tsv line {}: malformed row skipped (expected 4 tab separated "
                        + "fields: slug, datasheet URL, code, base orderables)", lineNo);
                continue;
            }
            String[] devices = f[3].split(",", -1);
            if (java.util.Arrays.stream(devices).anyMatch(String::isBlank)) {
                logger.warn("ti-orderable-packaging.tsv line {}: empty base orderable, row skipped", lineNo);
                continue;
            }
            try {
                String device = String.join("|", java.util.Arrays.stream(devices).map(Pattern::quote).toList());
                Rule rule = new Rule("TI " + f[0] + " orderables", device, List.of(f[2]), f[1]);
                rule.pattern();
                rules.add(rule);
            } catch (RuntimeException e) {
                logger.warn("ti-orderable-packaging.tsv line {}: row does not compile, skipped: {}", lineNo,
                        e.getMessage());
            }
        }
        return rules;
    }

    /**
     * The manufacturer whose rule drops a packaging suffix from this part number (the first word of the rule's
     * family name, for example {@code onsemi}), or null when no rule matches. Two part numbers whose suffixes were
     * dropped by rules of different manufacturers are not known to be one device, even when their bases are equal.
     */
    public static String ruleManufacturer(String mpn) {
        if (mpn == null || mpn.length() > no.cantara.electronic.component.lib.MPNUtils.MAX_MPN_LENGTH) {
            return null;
        }
        String s = mpn.trim().toUpperCase(Locale.ROOT);
        for (Compiled c : PATTERNS) {
            if (c.pattern().matcher(s).matches()) {
                return c.manufacturer();
            }
        }
        return null;
    }

    /**
     * The part number without a packaging suffix from {@link #RULES}, or the part number unchanged when it has no
     * such suffix (an unknown suffix is never dropped).
     */
    public static String base(String mpn) {
        if (mpn == null) {
            return null;
        }
        if (mpn.length() > no.cantara.electronic.component.lib.MPNUtils.MAX_MPN_LENGTH) {
            return mpn; // not decoded, see MPNUtils.MAX_MPN_LENGTH
        }
        String s = mpn.trim().toUpperCase(Locale.ROOT);
        for (Compiled c : PATTERNS) {
            var m = c.pattern().matcher(s);
            if (m.matches()) {
                return m.group("d") + c.replacement() + m.group("t");
            }
        }
        return mpn;
    }
}
