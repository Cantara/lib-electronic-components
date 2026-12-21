package no.cantara.electronic.component.lib;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Pin signatures of part families: one rule per family and package, each with the document the pin table or figure was
 * read from (the {@code source} argument, which is the URL beside the rule). Only what a document states is here: a part
 * that matches no rule has no signature, and {@link #lookup} answers empty for it, never a guess. The rules do not
 * change what any other class in this library answers (nothing else reads this table).
 *
 * <p>Order does not matter: no two rules match the same part number (checked by {@code PinSignatureTest}).</p>
 * <p>Pin keys, function names and the footprint names are described in {@link PinSignature}.</p>
 */
public final class PinSignatures {

    private PinSignatures() {
    }

    private record Rule(Pattern pattern, PinSignature signature) {
    }

    private static final String POS = "positive-regulator";
    private static final String NEG = "negative-regulator";

    private static final List<Rule> RULES = new ArrayList<>();

    private static Map<String, String> pins(String spec) {
        Map<String, String> m = new LinkedHashMap<>();
        for (String token : spec.trim().split("\\s+")) {
            int colon = token.indexOf(':');
            m.put(token.substring(0, colon), token.substring(colon + 1));
        }
        return m;
    }

    private static void rule(String regex, String domain, String function, String footprint, String packageName,
                             int pads, String pinSpec, String source) {
        RULES.add(new Rule(Pattern.compile(regex), new PinSignature(domain, function, footprint, packageName, pads,
                pins(pinSpec), source)));
    }

    /** A regulator rule whose output is adjustable although no pin is called ADJ (a feedback pin on every version). */
    private static void regAdjustable(String regex, String function, String footprint, String packageName, int pads,
                                      String pinSpec, String source) {
        RULES.add(new Rule(Pattern.compile(regex), new PinSignature("regulator", function, footprint, packageName, pads,
                pins(pinSpec), source, true)));
    }

    private static void reg(String regex, String function, String footprint, String packageName, int pads,
                            String pinSpec, String source) {
        rule(regex, "regulator", function, footprint, packageName, pads, pinSpec, source);
    }

    private static void amp(String regex, String footprint, String packageName, int pads, String pinSpec,
                            String source) {
        rule(regex, "opamp", "opamp", footprint, packageName, pads, pinSpec, source);
    }

    static {
        // =========================== Diodes Inc. LDOs (ordering code: family-VVPPG-packing) ===========================
        // AP7333 300 mA LDO. Voltage codes as the ordering table lists them: 10 12 15 18 20 25 28 30 33. Pin table: SOT23 IN1 OUT2 GND3; SOT23R GND1 OUT2 IN3. Ordering: SA = SOT23, SR = SOT23R.
        String ap7333 = "https://www.diodes.com/assets/Datasheets/AP7333.pdf";
        reg("^AP7333-(?:10|12|15|18|20|25|28|30|33)SAG?(?:-\\d+)?$", POS, "SOT-23-3", "SOT23 (SA)", 3, "1:VIN 2:VOUT 3:GND", ap7333);
        reg("^AP7333-(?:10|12|15|18|20|25|28|30|33)SRG?(?:-\\d+)?$", POS, "SOT-23-3", "SOT23R (SR)", 3, "1:GND 2:VOUT 3:VIN", ap7333);
        // AP7313 300 mA LDO, same table as AP7333: SOT23 IN1 OUT2 GND3; SOT23R GND1 OUT2 IN3.
        String ap7313 = "https://www.diodes.com/assets/Datasheets/AP7313.pdf";
        reg("^AP7313-\\d{2}SAG?(?:-\\d+)?$", POS, "SOT-23-3", "SOT23 (SA)", 3, "1:VIN 2:VOUT 3:GND", ap7313);
        reg("^AP7313-\\d{2}SRG?(?:-\\d+)?$", POS, "SOT-23-3", "SOT23R (SR)", 3, "1:GND 2:VOUT 3:VIN", ap7313);
        // AP7315 LDO. Pin table: SOT25 (W5) VOUT5 GND2 EN3 VIN1 NC4; SOT23 (SA) VIN1 VOUT2 GND3; SOT23 (SR) GND1 VOUT2 VIN3.
        String ap7315 = "https://www.diodes.com/assets/Datasheets/AP7315.pdf";
        reg("^AP7315D?-\\d{2,3}W5-\\d+$", POS, "SOT-23-5", "SOT25 (W5)", 5, "1:VIN 2:GND 3:EN 4:NC 5:VOUT", ap7315);
        reg("^AP7315D?-\\d{2,3}SA-\\d+$", POS, "SOT-23-3", "SOT23 (SA)", 3, "1:VIN 2:VOUT 3:GND", ap7315);
        reg("^AP7315D?-\\d{2,3}SR-\\d+$", POS, "SOT-23-3", "SOT23 (SR)", 3, "1:GND 2:VOUT 3:VIN", ap7315);
        // AP7370 LDO. Pin table columns: SOT25 W5 VIN1 GND2 NC3,4 VOUT5; SOT25 WR GND1 VIN2 VOUT3 NC4,5;
        // SOT25 WW VIN1 GND2 VOUT3 NC4,5; SOT89 (Y) VOUT1 GND2 VIN3; SOT23 (SA) GND1 VOUT2 VIN3.
        String ap7370 = "https://www.diodes.com/assets/Datasheets/AP7370.pdf";
        reg("^AP7370-\\d{2}W5(?:-\\d+)?$", POS, "SOT-23-5", "SOT25 (W5)", 5, "1:VIN 2:GND 3:NC 4:NC 5:VOUT", ap7370);
        reg("^AP7370-\\d{2}WR(?:-\\d+)?$", POS, "SOT-23-5", "SOT25 (WR)", 5, "1:GND 2:VIN 3:VOUT 4:NC 5:NC", ap7370);
        reg("^AP7370-\\d{2}WW(?:-\\d+)?$", POS, "SOT-23-5", "SOT25 (WW)", 5, "1:VIN 2:GND 3:VOUT 4:NC 5:NC", ap7370);
        reg("^AP7370-\\d{2}Y(?:-\\d+)?$", POS, "SOT-89-3", "SOT89 (Y)", 3, "1:VOUT 2:GND 3:VIN", ap7370);
        reg("^AP7370-\\d{2}SA(?:-\\d+)?$", POS, "SOT-23-3", "SOT23 (SA)", 3, "1:GND 2:VOUT 3:VIN", ap7370);
        // AP7381 LDO. Pin table: TO92 (V) VOUT1 GND2 VIN3; SOT89 (Y) VOUT1 GND2 VIN3; SOT23 (SA) VIN1 VOUT2 GND3.
        String ap7381 = "https://www.diodes.com/assets/Datasheets/AP7381.pdf";
        reg("^AP7381-\\d{2}V-\\w+$", POS, "TO-92", "TO92 (V)", 3, "1:VOUT 2:GND 3:VIN", ap7381);
        reg("^AP7381-\\d{2}Y-\\w+$", POS, "SOT-89-3", "SOT89 (Y)", 3, "1:VOUT 2:GND 3:VIN", ap7381);
        reg("^AP7381-\\d{2}SA-\\w+$", POS, "SOT-23-3", "SOT23 (SA)", 3, "1:VIN 2:VOUT 3:GND", ap7381);
        // AP2204 fixed versions. Pin table: SOT-23-5 (K) VIN1 GND2 EN3 ADJ/NC4 (NC for fixed) VOUT5;
        // SOT-89 R VIN1 GND2 VOUT3; RA GND1 VIN2 VOUT3; RB VOUT1 GND2 VIN3 (no EN pin on SOT-89).
        String ap2204 = "https://www.diodes.com/assets/Datasheets/AP2204.pdf";
        reg("^AP2204K-\\d\\.\\dTRG1$", POS, "SOT-23-5", "SOT-23-5 (K)", 5, "1:VIN 2:GND 3:EN 4:NC 5:VOUT", ap2204);
        reg("^AP2204R-\\d\\.\\dTRG1$", POS, "SOT-89-3", "SOT-89 (R)", 3, "1:VIN 2:GND 3:VOUT", ap2204);
        reg("^AP2204RA-\\d\\.\\dTRG1$", POS, "SOT-89-3", "SOT-89 (RA)", 3, "1:GND 2:VIN 3:VOUT", ap2204);
        reg("^AP2204RB-\\d\\.\\dTRG1$", POS, "SOT-89-3", "SOT-89 (RB)", 3, "1:VOUT 2:GND 3:VIN", ap2204);
        // AP2112 600 mA LDO. Pin table: SOT25 (K) VIN1 GND2 EN3 VOUT5 (pin 4 not listed); SOT89-5 (R5) NC1 GND2 EN3 VIN4 VOUT5;
        // R5A EN1 GND2 NC3 VIN4 VOUT5; SO-8 (M) VOUT1 NC2,3,4 EN5 GND6,7 VIN8.
        String ap2112 = "https://www.diodes.com/assets/Datasheets/AP2112.pdf";
        reg("^AP2112K-\\d\\.\\dTRG1$", POS, "SOT-23-5", "SOT25 (K)", 5, "1:VIN 2:GND 3:EN 5:VOUT", ap2112);
        reg("^AP2112R5-\\d\\.\\dTRG1$", POS, "SOT-89-5", "SOT89-5 (R5)", 5, "1:NC 2:GND 3:EN 4:VIN 5:VOUT", ap2112);
        reg("^AP2112R5A-\\d\\.\\dTRG1$", POS, "SOT-89-5", "SOT89-5 (R5A)", 5, "1:EN 2:GND 3:NC 4:VIN 5:VOUT", ap2112);
        reg("^AP2112M-\\d\\.\\dTRG1$", POS, "SO-8", "SO-8 (M)", 8,
                "1:VOUT 2:NC 3:NC 4:NC 5:EN 6:GND 7:GND 8:VIN", ap2112);
        // AP2210 300 mA LDO. Pin table: SOT23-3 (N) GND1 VOUT2 VIN3; SOT23-5 (K) VIN1 GND2 EN3 BYP/ADJ4 (BYP on fixed) VOUT5.
        String ap2210 = "https://www.diodes.com/assets/Datasheets/AP2210.pdf";
        reg("^AP2210N-\\d\\.\\dTRG1$", POS, "SOT-23-3", "SOT-23-3 (N)", 3, "1:GND 2:VOUT 3:VIN", ap2210);
        reg("^AP2210K-\\d\\.\\dTRG1$", POS, "SOT-23-5", "SOT-23-5 (K)", 5, "1:VIN 2:GND 3:EN 4:BYP 5:VOUT", ap2210);
        // AP7365 600 mA LDO, fixed versions. Pin table: SOT25 (W) IN1 GND2 EN3 NC4 OUT5; SOT89 (Y) OUT1 GND2 IN3;
        // SOT89 (YR) GND1 IN2 OUT3; SOT223 (E) OUT1 GND2 IN3; (ER) GND1 IN2 OUT3; (EV) GND1 OUT2 IN3;
        // U-DFN2020-6 (SN) EN1 GND2 IN3 OUT4 NC5,6.
        String ap7365 = "https://www.diodes.com/assets/Datasheets/AP7365.pdf";
        reg("^AP7365-\\d{2}WG?(?:-\\d+)?$", POS, "SOT-23-5", "SOT25 (W)", 5, "1:VIN 2:GND 3:EN 4:NC 5:VOUT", ap7365);
        reg("^AP7365-\\d{2}YG?(?:-\\d+)?$", POS, "SOT-89-3", "SOT89 (Y)", 3, "1:VOUT 2:GND 3:VIN", ap7365);
        reg("^AP7365-\\d{2}YRG?(?:-\\d+)?$", POS, "SOT-89-3", "SOT89 (YR)", 3, "1:GND 2:VIN 3:VOUT", ap7365);
        reg("^AP7365-\\d{2}EG?(?:-\\d+)?$", POS, "SOT-223", "SOT223 (E)", 3, "1:VOUT 2:GND 3:VIN", ap7365);
        reg("^AP7365-\\d{2}ERG?(?:-\\d+)?$", POS, "SOT-223", "SOT223 (ER)", 3, "1:GND 2:VIN 3:VOUT", ap7365);
        reg("^AP7365-\\d{2}EVG?(?:-\\d+)?$", POS, "SOT-223", "SOT223 (EV)", 3, "1:GND 2:VOUT 3:VIN", ap7365);
        reg("^AP7365-\\d{2}SNG?(?:-\\d+)?$", POS, "U-DFN2020-6", "U-DFN2020-6 (SN)", 6,
                "1:EN 2:GND 3:VIN 4:VOUT 5:NC 6:NC", ap7365);
        // AP7311 150 mA LDO, fixed versions: SOT25 IN1 GND2 EN3 NC4 OUT5. The ordering code prints the package letter in
        // every device line (AP7311-XXWG-7, W = SOT25), so a code without it is not a code the document prints and has
        // no signature, as for AP7335.
        reg("^AP7311-\\d{2}WG?(?:-\\d+)?$", POS, "SOT-23-5", "SOT25 (W)", 5, "1:VIN 2:GND 3:EN 4:NC 5:VOUT",
                "https://www.diodes.com/assets/Datasheets/AP7311.pdf");
        // AP7335 LDO, fixed versions in SOT25 (W): IN1 GND2 EN3 NC4 OUT5. A code without the package letter is not
        // matched because the ordering code has two packages (W, SN).
        reg("^AP7335-\\d{2}WG?(?:-\\d+)?$", POS, "SOT-23-5", "SOT25 (W)", 5, "1:VIN 2:GND 3:EN 4:NC 5:VOUT",
                "https://www.diodes.com/assets/Datasheets/AP7335.pdf");
        // AP7343 LDO. Pin table: SOT25 (W5) VIN1 GND2 EN3 NC4 VOUT5; X2-DFN1010-4 (FS4) VOUT1 GND2 EN3 VIN4.
        String ap7343 = "https://www.diodes.com/assets/Datasheets/AP7343.pdf";
        reg("^AP7343D?-\\d{2,3}W5-\\d+$", POS, "SOT-23-5", "SOT25 (W5)", 5, "1:VIN 2:GND 3:EN 4:NC 5:VOUT", ap7343);
        reg("^AP7343D?-\\d{2,3}FS4-\\w+$", POS, "X2-DFN1010-4", "X2-DFN1010-4 (FS4)", 4, "1:VOUT 2:GND 3:EN 4:VIN", ap7343);

        // =========================== TI, Microchip, Microchip/Micrel regulators ===========================
        // TLV702 300 mA LDO. Pin table: SOT-23 (DBV) IN1 GND2 EN3 NC4 OUT5; WSON-6 (DSE) IN1 GND2 OUT3 NC4,5 EN6.
        String tlv702 = "https://www.ti.com/lit/ds/symlink/tlv702.pdf";
        reg("^TLV702\\d{2}P?DBV[RT]$", POS, "SOT-23-5", "SOT-23 (DBV)", 5, "1:VIN 2:GND 3:EN 4:NC 5:VOUT", tlv702);
        reg("^TLV702\\d{2}P?DSE[RT]$", POS, "WSON-6", "WSON (DSE)", 6, "1:VIN 2:GND 3:VOUT 4:NC 5:NC 6:EN", tlv702);
        // TLV733P 300 mA LDO. Pin table: SOT-23 (DBV) IN1 GND2 EN3 NC4 OUT5; X2SON (DQN) OUT1 GND2 EN3 IN4.
        String tlv733p = "https://www.ti.com/lit/ds/symlink/tlv733p.pdf";
        reg("^TLV733\\d{2}PDBV[RT]$", POS, "SOT-23-5", "SOT-23 (DBV)", 5, "1:VIN 2:GND 3:EN 4:NC 5:VOUT", tlv733p);
        reg("^TLV733\\d{2}PDQN[RT]$", POS, "X2SON-4", "X2SON (DQN)", 4, "1:VOUT 2:GND 3:EN 4:VIN", tlv733p);
        // MCP1700 250 mA LDO. Voltage codes as the ordering lists print them: 1202 1802 2502 2802 2902 3002 3302 5002. Table 3-1: SOT-23 (TT) GND1 VOUT2 VIN3; SOT-89 (MB) GND1 VIN2 VOUT3; TO-92 (TO) GND1 VIN2 VOUT3;
        // 2x2 DFN-6 (MAY) VIN1 NC2 GND3 NC4 NC5 VOUT6 (EP not modelled).
        String mcp1700 = "https://ww1.microchip.com/downloads/en/DeviceDoc/MCP1700-Low-Quiescent-Current-LDO-20001826E.pdf";
        reg("^MCP1700T?-(?:1202|1802|2502|2802|2902|3002|3302|5002)[EI]/TT$", POS, "SOT-23-3", "SOT-23 (TT)", 3, "1:GND 2:VOUT 3:VIN", mcp1700);
        reg("^MCP1700T?-(?:1202|1802|2502|2802|2902|3002|3302|5002)[EI]/MB$", POS, "SOT-89-3", "SOT-89 (MB)", 3, "1:GND 2:VIN 3:VOUT", mcp1700);
        reg("^MCP1700T?-(?:1202|1802|2502|2802|2902|3002|3302|5002)[EI]/TO$", POS, "TO-92", "TO-92 (TO)", 3, "1:GND 2:VIN 3:VOUT", mcp1700);
        reg("^MCP1700T?-(?:1202|1802|2502|2802|2902|3002|3302|5002)[EI]/MAY$", POS, "DFN-6-2x2", "2x2 DFN-6 (MAY)", 6,
                "1:VIN 2:NC 3:GND 4:NC 5:NC 6:VOUT", mcp1700);
        // MIC5205 150 mA LDO, fixed version. Table 3-1: SOT-23-5 (YM5) IN1 GND2 EN3 BYP4 OUT5.
        reg("^MIC5205-\\d\\.\\dYM5(?:-TR)?$", POS, "SOT-23-5", "SOT-23-5 (YM5)", 5, "1:VIN 2:GND 3:EN 4:BYP 5:VOUT",
                "https://ww1.microchip.com/downloads/en/DeviceDoc/20005785A.pdf");

        // LD1117 (ST). Figure 2 "Pin connections (top view)": SOT-223 ADJ/GND1 VOUT2 VIN3 (tab VOUT); SO-8 ADJ/GND1 VOUT2,3,6,7 VIN4
        // NC5,8; DPAK and TO-220 ADJ/GND1 VOUT2 VIN3 (note under the figure: the tab is connected to VOUT).
        // "ADJ/GND" is the adjust pin of the adjustable parts and ground on the fixed ones (order codes table).
        String ld1117 = "https://www.st.com/resource/en/datasheet/ld1117.pdf";
        reg("^LD1117S\\d{2}C?TR$", POS, "SOT-223", "SOT-223 (S)", 3, "1:GND 2:VOUT 3:VIN TAB:VOUT", ld1117);
        reg("^LD1117D\\d{2}C?TR$", POS, "SO-8", "SO-8 (D)", 8,
                "1:GND 2:VOUT 3:VOUT 4:VIN 5:NC 6:VOUT 7:VOUT 8:NC", ld1117);
        reg("^LD1117DT\\d{2}C?TR$", POS, "TO-252", "DPAK (DT)", 3, "1:GND 2:VOUT 3:VIN TAB:VOUT", ld1117);
        reg("^LD1117V\\d{2}C?(?:-DG)?$", POS, "TO-220", "TO-220 (V)", 3, "1:GND 2:VOUT 3:VIN TAB:VOUT", ld1117);
        reg("^LD1117(?:STR|SC-R)$", POS, "SOT-223", "SOT-223 (S)", 3, "1:ADJ 2:VOUT 3:VIN TAB:VOUT", ld1117);
        reg("^LD1117DTTR$", POS, "TO-252", "DPAK (DT)", 3, "1:ADJ 2:VOUT 3:VIN TAB:VOUT", ld1117);
        reg("^LD1117V(?:-DG)?$", POS, "TO-220", "TO-220 (V)", 3, "1:ADJ 2:VOUT 3:VIN TAB:VOUT", ld1117);
        // LM1117 (TI). Table 6-1: ADJ/GND (ground on the fixed option) 1; VOUT 2 and TAB (TO-252, TO-263, TO-220), 2 and 4
        // (SOT-223); VIN 3. Order codes: DT, IDT, DTX, IDTX = TO-252 (NDP); MP, IMP, MPX, IMPX = SOT-223 (DCY);
        // T = TO-220 (NDE); S, SX = TO-263 (KTT). Fixed-voltage codes are only the ones the ordering list prints per package:
        // DT/DTX/MP/MPX 1.8 2.5 3.3 5.0; IDT/IDTX/IMP/IMPX 3.3 5.0; T 2.5 3.3 5.0; SX 3.3 5.0 (S, SX and the others add -ADJ).
        String lm1117 = "https://www.ti.com/lit/ds/symlink/lm1117.pdf";
        reg("^LM1117(?:DTX?-(?:1\\.8|2\\.5|3\\.3|5\\.0)|IDTX?-(?:3\\.3|5\\.0))(?:/NOPB)?$", POS, "TO-252", "TO-252 (NDP)", 3, "1:GND 2:VOUT 3:VIN TAB:VOUT", lm1117);
        reg("^LM1117I?DTX?-ADJ(?:/NOPB)?$", POS, "TO-252", "TO-252 (NDP)", 3, "1:ADJ 2:VOUT 3:VIN TAB:VOUT", lm1117);
        reg("^LM1117(?:MPX?-(?:1\\.8|2\\.5|3\\.3|5\\.0)|IMPX?-(?:3\\.3|5\\.0))(?:/NOPB)?$", POS, "SOT-223", "SOT-223 (DCY)", 3, "1:GND 2:VOUT 3:VIN TAB:VOUT", lm1117);
        reg("^LM1117I?MPX?-ADJ(?:/NOPB)?$", POS, "SOT-223", "SOT-223 (DCY)", 3, "1:ADJ 2:VOUT 3:VIN TAB:VOUT", lm1117);
        reg("^LM1117T-(?:2\\.5|3\\.3|5\\.0)(?:/NOPB)?$", POS, "TO-220", "TO-220 (NDE)", 3, "1:GND 2:VOUT 3:VIN TAB:VOUT", lm1117);
        reg("^LM1117T-ADJ(?:/NOPB)?$", POS, "TO-220", "TO-220 (NDE)", 3, "1:ADJ 2:VOUT 3:VIN TAB:VOUT", lm1117);
        reg("^LM1117SX-(?:3\\.3|5\\.0)(?:/NOPB)?$", POS, "TO-263", "TO-263 (KTT)", 3, "1:GND 2:VOUT 3:VIN TAB:VOUT", lm1117);
        reg("^LM1117SX?-ADJ(?:/NOPB)?$", POS, "TO-263", "TO-263 (KTT)", 3, "1:ADJ 2:VOUT 3:VIN TAB:VOUT", lm1117);
        // LM317 (TI). Pin functions table: ADJUST 1; OUTPUT 2 and TAB; INPUT 3 (TO-220 KCS, TO-263 KTT, SOT-223 DCY).
        String lm317 = "https://www.ti.com/lit/ds/symlink/lm317.pdf";
        reg("^LM317DCYR?$", POS, "SOT-223", "SOT-223 (DCY)", 3, "1:ADJ 2:VOUT 3:VIN TAB:VOUT", lm317);
        reg("^LM317KCS$", POS, "TO-220", "TO-220 (KCS)", 3, "1:ADJ 2:VOUT 3:VIN TAB:VOUT", lm317);
        reg("^LM317KTTR?$", POS, "TO-263", "TO-263 (KTT)", 3, "1:ADJ 2:VOUT 3:VIN TAB:VOUT", lm317);
        // L78 (ST). Figure 2 "Pin connections (top view)" has no pin numbers: TO-220 leads top to bottom OUTPUT, GROUND,
        // INPUT, tab GND; DPAK and D2PAK leads OUTPUT (top), INPUT (bottom), middle lead not labelled, tab GND.
        // Keys here are the lead positions counted from the bottom of the drawing (1 = bottom), as in the numbered
        // LD1117 figure drawn in the same orientation. Order codes (Table 27): L7805CV TO-220, L7805CDT-TR DPAK,
        // L7805CD2T-TR D2PAK.
        String l78 = "https://www.st.com/resource/en/datasheet/l78.pdf";
        // Output voltages the document lists: 5, 6, 8, 8.5, 9, 12, 15, 18, 24 V (codes 05 06 08 85 09 12 15 18 24).
        String L78V = "(?:05|06|08|85|09|12|15|18|24)";
        reg("^L78" + L78V + "(?:A?[BC])V(?:-DG)?$", POS, "TO-220", "TO-220 (V)", 3, "1:VIN 2:GND 3:VOUT TAB:GND", l78);
        reg("^L78" + L78V + "(?:A?[BC])DT-TR$", POS, "TO-252", "DPAK (DT)", 3, "1:VIN 3:VOUT TAB:GND", l78);
        reg("^L78" + L78V + "(?:A?[BC])D2T-TR$", POS, "TO-263", "D2PAK (D2T)", 3, "1:VIN 3:VOUT TAB:GND", l78);
        // L79 (ST). Figure 2 (no pin numbers): TO-220 leads top to bottom OUT, IN, GND; tab IN. Positions from the bottom
        // as for L78. Order code L7905CV = TO-220.
        reg("^L79\\d{2}CV(?:-DG)?$", NEG, "TO-220", "TO-220 (V)", 3, "1:GND 2:VIN 3:VOUT TAB:VIN",
                "https://www.st.com/resource/en/datasheet/l79.pdf");

        // =========================== op-amps ===========================
        // MCP6001 family (Microchip DS20001733L), Table 3-1: MCP6001 (SC70, SOT-23) VOUT1 VSS2 VIN+3 VIN-4 VDD5;
        // MCP6001R (SOT-23) VOUT1 VDD2 VIN+3 VIN-4 VSS5; MCP6001U (SOT-23) VIN+1 VSS2 VIN-3 VOUT4 VDD5.
        // Package codes (Product Identification System): OT = SOT-23, LT = SC-70 (MCP6001T only).
        String mcp6001 = "https://ww1.microchip.com/downloads/en/DeviceDoc/MCP6001-1R-1U-2-4-1-MHz-Low-Power-Op-Amp-DS20001733L.pdf";
        amp("^MCP6001T-[IE]/OT$", "SOT-23-5", "SOT-23 (OT)", 5, "1:OUT 2:V- 3:IN+ 4:IN- 5:V+", mcp6001);
        amp("^MCP6001T-[IE]/LT$", "SC-70-5", "SC-70 (LT)", 5, "1:OUT 2:V- 3:IN+ 4:IN- 5:V+", mcp6001);
        amp("^MCP6001RT-[IE]/OT$", "SOT-23-5", "SOT-23 (OT)", 5, "1:OUT 2:V+ 3:IN+ 4:IN- 5:V-", mcp6001);
        amp("^MCP6001UT-[IE]/OT$", "SOT-23-5", "SOT-23 (OT)", 5, "1:IN+ 2:V- 3:IN- 4:OUT 5:V+", mcp6001);
        // LMV321 (TI SLOS263Y), Table 5-2: DBV SOT-23 and DCK SC-70, 5 pins: IN+1 GND2 IN-3 OUT4 VCC+5.
        String lmv = "https://www.ti.com/lit/ds/symlink/lmv321.pdf";
        amp("^LMV321A?I?DBV[RT]?$", "SOT-23-5", "SOT-23 (DBV)", 5, "1:IN+ 2:V- 3:IN- 4:OUT 5:V+", lmv);
        amp("^LMV321A?I?DCK[RT]?$", "SC-70-5", "SC-70 (DCK)", 5, "1:IN+ 2:V- 3:IN- 4:OUT 5:V+", lmv);
        // LMV358 (same document), Table 5-1: D SOIC, DGK VSSOP, PW TSSOP, 8 pins: OUT1 IN1-2 IN1+3 GND4 IN2+5 IN2-6 OUT2 7 VCC+8.
        String dual = "1:OUT1 2:IN1- 3:IN1+ 4:V- 5:IN2+ 6:IN2- 7:OUT2 8:V+";
        amp("^LMV358A?I?D[RT]?$", "SOIC-8", "SOIC (D)", 8, dual, lmv);
        amp("^LMV358A?I?DGK[RT]?$", "VSSOP-8", "VSSOP (DGK)", 8, dual, lmv);
        amp("^LMV358A?I?PW[RT]?$", "TSSOP-8", "TSSOP (PW)", 8, dual, lmv);
        // TLV271 (TI SLOS351E), section 6: DBV SOT-23 OUT1 GND2 IN+3 IN-4 VDD5; D SOIC and P PDIP NC1 IN-2 IN+3 GND4 NC5 OUT6 VDD7 NC8.
        String tlv271 = "https://www.ti.com/lit/ds/symlink/tlv271.pdf";
        amp("^TLV271[CI]DBV[RT]?$", "SOT-23-5", "SOT-23 (DBV)", 5, "1:OUT 2:V- 3:IN+ 4:IN- 5:V+", tlv271);
        amp("^TLV271[CI]D[RT]?$", "SOIC-8", "SOIC (D)", 8, "1:NC 2:IN- 3:IN+ 4:V- 5:NC 6:OUT 7:V+ 8:NC", tlv271);
        amp("^TLV271[CI]P$", "PDIP-8", "PDIP (P)", 8, "1:NC 2:IN- 3:IN+ 4:V- 5:NC 6:OUT 7:V+ 8:NC", tlv271);
        // TL071H (TI SLOS080W), Table 4-1: DBV SOT-23 OUT1 VCC-2 IN+3 IN-4 VCC+5.
        amp("^TL071H[IQ]?DBV[RT]?$", "SOT-23-5", "SOT-23 (DBV)", 5, "1:OUT 2:V- 3:IN+ 4:IN- 5:V+",
                "https://www.ti.com/lit/ds/symlink/tl072.pdf");
        // LM358 / LM2904 families (TI SLOS068AB), Table 4-1: SOIC D, SOT23-8 DDF, VSSOP DGK, PDIP P, SO PS, TSSOP PW,
        // 8 pins: OUT1 1, IN1- 2, IN1+ 3, V- 4, IN2+ 5, IN2- 6, OUT2 7, V+ 8.
        String lm358 = "https://www.ti.com/lit/ds/symlink/lm358.pdf";
        amp("^LM(?:358|2904)(?:A|B|BA|V)?I?D[RT]?$", "SOIC-8", "SOIC (D)", 8, dual, lm358);
        amp("^LM(?:358|2904)(?:A|B|BA|V)?I?DGK[RT]?$", "VSSOP-8", "VSSOP (DGK)", 8, dual, lm358);
        amp("^LM(?:358|2904)(?:A|B|BA|V)?I?PW[RT]?$", "TSSOP-8", "TSSOP (PW)", 8, dual, lm358);
        amp("^LM(?:358|2904)(?:A|B|BA|V)?I?P$", "PDIP-8", "PDIP (P)", 8, dual, lm358);
        amp("^LM(?:358|2904)(?:A|B|BA|V)?I?PS[RT]?$", "SO-8-5.3mm", "SO (PS)", 8, dual, lm358);
        // TL072 (TI SLOS080W), Table 4-3: D SOIC, P PDIP, PS SO, PW TSSOP, 8 pins as the LM358 table above.
        String tl07 = "https://www.ti.com/lit/ds/symlink/tl072.pdf";
        amp("^TL072[ABCIMH]{1,2}D[RT]?$", "SOIC-8", "SOIC (D)", 8, dual, tl07);
        amp("^TL072[ABCIMH]{1,2}P$", "PDIP-8", "PDIP (P)", 8, dual, tl07);
        amp("^TL072[ABCIMH]{1,2}PW[RT]?$", "TSSOP-8", "TSSOP (PW)", 8, dual, tl07);
        amp("^TL072[ABCIMH]{1,2}PS[RT]?$", "SO-8-5.3mm", "SO (PS)", 8, dual, tl07);
        // LM324 / LM2902 (TI), Table 5-1, and TL074 (Table 4-6): D SOIC, N PDIP, NS SO, PW TSSOP, 14 pins:
        // 1OUT1 1IN-2 1IN+3 VCC+4 2IN+5 2IN-6 2OUT7 3OUT8 3IN-9 3IN+10 VCC-11 4IN+12 4IN-13 4OUT14.
        String quad = "1:OUT1 2:IN1- 3:IN1+ 4:V+ 5:IN2+ 6:IN2- 7:OUT2 8:OUT3 9:IN3- 10:IN3+ 11:V- 12:IN4+ 13:IN4- 14:OUT4";
        String lm324 = "https://www.ti.com/lit/ds/symlink/lm324.pdf";
        amp("^LM(?:324|2902)(?:A|B|BA|K|KA)?I?D[RT]?$", "SOIC-14", "SOIC (D)", 14, quad, lm324);
        amp("^LM(?:324|2902)(?:A|B|BA|K|KA)?I?PW[RT]?$", "TSSOP-14", "TSSOP (PW)", 14, quad, lm324);
        amp("^LM(?:324|2902)(?:A|B|BA|K|KA)?I?N$", "PDIP-14", "PDIP (N)", 14, quad, lm324);
        amp("^LM(?:324|2902)(?:A|B|BA|K|KA)?I?NS[RT]?$", "SO-14-5.3mm", "SO (NS)", 14, quad, lm324);
        amp("^TL074[ABCIMH]{1,2}D[RT]?$", "SOIC-14", "SOIC (D)", 14, quad, tl07);
        amp("^TL074[ABCIMH]{1,2}PW[RT]?$", "TSSOP-14", "TSSOP (PW)", 14, quad, tl07);
        amp("^TL074[ABCIMH]{1,2}N$", "PDIP-14", "PDIP (N)", 14, quad, tl07);
        amp("^TL074[ABCIMH]{1,2}NS[RT]?$", "SO-14-5.3mm", "SO (NS)", 14, quad, tl07);
        // NE5532 (TI SLOS075K), Figure 4-1: D SOIC, P PDIP, PS SO, 8 pins as the LM358 table.
        String ne5532 = "https://www.ti.com/lit/ds/symlink/ne5532.pdf";
        amp("^NE5532A?D[RT]?$", "SOIC-8", "SOIC (D)", 8, dual, ne5532);
        amp("^NE5532A?P$", "PDIP-8", "PDIP (P)", 8, dual, ne5532);
        amp("^NE5532A?PS[RT]?$", "SO-8-5.3mm", "SO (PS)", 8, dual, ne5532);

        // =========================== 74HC logic (TI), D = SOIC, PW = TSSOP, N = PDIP, NS = SO (5.30 mm body) ===========
        // Pin tables "Pin Functions" of each datasheet (D, DB, N, NS, PW, J or W column).
        String quad2 = "1:1A 2:1B 3:1Y 4:2A 5:2B 6:2Y 7:GND 8:3Y 9:3A 10:3B 11:4Y 12:4A 13:4B 14:VCC";
        logic14("00", "NAND2", quad2, "https://www.ti.com/lit/ds/symlink/sn74hc00.pdf");
        logic14("08", "AND2", quad2, "https://www.ti.com/lit/ds/symlink/sn74hc08.pdf");
        logic14("32", "OR2", quad2, "https://www.ti.com/lit/ds/symlink/sn74hc32.pdf");
        logic14("86", "XOR2", quad2, "https://www.ti.com/lit/ds/symlink/sn74hc86.pdf");
        logic14("02", "NOR2", "1:1Y 2:1A 3:1B 4:2Y 5:2A 6:2B 7:GND 8:3A 9:3B 10:3Y 11:4A 12:4B 13:4Y 14:VCC",
                "https://www.ti.com/lit/ds/symlink/sn74hc02.pdf");
        String hex = "1:1A 2:1Y 3:2A 4:2Y 5:3A 6:3Y 7:GND 8:4Y 9:4A 10:5Y 11:5A 12:6Y 13:6A 14:VCC";
        logic14("04", "INV", hex, "https://www.ti.com/lit/ds/symlink/sn74hc04.pdf");
        logic14("14", "SCHMITT-INV", hex, "https://www.ti.com/lit/ds/symlink/sn74hc14.pdf");
        logic14("74", "DFF2", "1:1CLR 2:1D 3:1CLK 4:1PRE 5:1Q 6:1QN 7:GND 8:2QN 9:2Q 10:2PRE 11:2CLK 12:2D 13:2CLR 14:VCC",
                "https://www.ti.com/lit/ds/symlink/sn74hc74.pdf");
        // 74HC138 3-to-8 decoder: A1 B2 C3 G2A4 G2B5 G1 6 Y7 7 GND8 Y6 9 Y5 10 Y4 11 Y3 12 Y2 13 Y1 14 Y0 15 VCC16.
        logic16("138", "DECODER-3TO8",
                "1:A 2:B 3:C 4:G2A 5:G2B 6:G1 7:Y7 8:GND 9:Y6 10:Y5 11:Y4 12:Y3 13:Y2 14:Y1 15:Y0 16:VCC",
                "https://www.ti.com/lit/ds/symlink/sn74hc138.pdf");
        // 74HC595 shift register: QB1 QC2 QD3 QE4 QF5 QG6 QH7 GND8 QH'9 SRCLR10 SRCLK11 RCLK12 OE13 SER14 QA15 VCC16
        // (VCC 16 is read from the pin figure; the pin table prints no number for VCC). D, N, NS and PW share the table
        // ("D, N, NS, J, DB, or PW Package"); DB, DW, J and FK are not modelled.
        logic16("595", "SHIFTREG-8",
                "1:QB 2:QC 3:QD 4:QE 5:QF 6:QG 7:QH 8:GND 9:QH' 10:SRCLR 11:SRCLK 12:RCLK 13:OE 14:SER 15:QA 16:VCC",
                "https://www.ti.com/lit/ds/symlink/sn74hc595.pdf");

        // =========================== more regulators, references, comparators, timer, memory ===========================
        // LM2596 (TI SNVS124G), Table 6-1: TO-263 (KTT, 5 pins) VIN1 OUTPUT2 (the switch node) GROUND3 FEEDBACK4 ON/OFF5.
        // The tab is not described in the pin table and is not modelled. Order codes: S, SX = TO-263.
        String lm2596 = "https://www.ti.com/lit/ds/symlink/lm2596.pdf";
        // Fixed versions 3.3, 5.0 and 12 (Figure 9-10, internal divider) and the -ADJ version (Figure 9-13, external divider
        // R1/R2 on the same feedback pin): same pins, but the adjustable part needs a divider, so the flag is explicit.
        reg("^LM2596SX?-(?:3\\.3|5\\.0|12)(?:/NOPB)?$", "buck-regulator", "TO-263-5", "TO-263 (KTT)", 5,
                "1:VIN 2:SW 3:GND 4:FB 5:ON/OFF", lm2596);
        regAdjustable("^LM2596SX?-ADJ(?:/NOPB)?$", "buck-regulator", "TO-263-5", "TO-263 (KTT)", 5,
                "1:VIN 2:SW 3:GND 4:FB 5:ON/OFF", lm2596);
        // TLV700 (TI SLVSA00E), Pin Functions: SOT (DDC) and SC70 (DCK) IN1 GND2 EN3 NC4 OUT5 (WSON-6 not modelled).
        String tlv700 = "https://www.ti.com/lit/ds/symlink/tlv700.pdf";
        reg("^TLV700\\d{2}DDC[RT]$", POS, "SOT-23-5", "SOT-23 (DDC)", 5, "1:VIN 2:GND 3:EN 4:NC 5:VOUT", tlv700);
        reg("^TLV700\\d{2}DCK[RT]$", POS, "SC-70-5", "SC-70 (DCK)", 5, "1:VIN 2:GND 3:EN 4:NC 5:VOUT", tlv700);
        // AMS1117 (Advanced Monolithic Systems), Pin Connections: 8L SOIC GND/ADJ1 VOUT2,3,6,7 VIN4 NC5,8;
        // TO-252 GND/ADJ1 VOUT2 VIN3, "TAB IS OUTPUT". The code without a voltage is the adjustable part (GND/ADJ is ADJ).
        // The SOT-223 figure draws the tab without saying what it is: not modelled.
        String ams1117 = "http://www.advanced-monolithic.com/pdf/ds1117.pdf";
        reg("^AMS1117CD-\\d\\.\\d{1,2}$", POS, "TO-252", "TO-252 (CD)", 3, "1:GND 2:VOUT 3:VIN TAB:VOUT", ams1117);
        reg("^AMS1117CD$", POS, "TO-252", "TO-252 (CD)", 3, "1:ADJ 2:VOUT 3:VIN TAB:VOUT", ams1117);
        reg("^AMS1117CS-\\d\\.\\d{1,2}$", POS, "SO-8", "8L SOIC (CS)", 8,
                "1:GND 2:VOUT 3:VOUT 4:VIN 5:NC 6:VOUT 7:VOUT 8:NC", ams1117);
        reg("^AMS1117CS$", POS, "SO-8", "8L SOIC (CS)", 8, "1:ADJ 2:VOUT 3:VOUT 4:VIN 5:NC 6:VOUT 7:VOUT 8:NC", ams1117);
        // L78L (ST DS0424), Figure 2 (top view, bottom view for TO-92): TO-92 (Z) 1 VOUT 2 GND 3 VIN; SOT-89 (U) 1 VOUT
        // 2 GND 3 VIN, tab GND; SO-8 (D13) VOUT1 GND2,3,6,7 NC4,5 VIN8.
        String l78l = "https://www.st.com/resource/en/datasheet/l78l.pdf";
        reg("^L78L\\d{2}(?:AB|AC|C)Z(?:-AP|-TR|TR)?$", POS, "TO-92", "TO-92 (Z)", 3, "1:VOUT 2:GND 3:VIN", l78l);
        reg("^L78L\\d{2}(?:AB|AC)UTR$", POS, "SOT-89-3", "SOT-89 (U)", 3, "1:VOUT 2:GND 3:VIN TAB:GND", l78l);
        reg("^L78L\\d{2}(?:AB|AC|C)D13(?:TR)?$", POS, "SO-8", "SO-8 (D13)", 8,
                "1:VOUT 2:GND 3:GND 4:NC 5:NC 6:GND 7:GND 8:VIN", l78l);
        // TL431 and TL432 (TI SLVS543S), Table 5-1, DBZ (SOT-23-3): TL431 CATHODE1 REF2 ANODE3; TL432 REF1 CATHODE2 ANODE3.
        // (The DBV SOT-23-5 pin 2 "attached to substrate, connect to ANODE or leave open" is not modelled.)
        String tl431 = "https://www.ti.com/lit/ds/symlink/tl431.pdf";
        rule("^TL431[AB]?[CIQ]DBZ[RT]$", "reference", "shunt-reference", "SOT-23-3", "SOT-23 (DBZ)", 3,
                "1:CATHODE 2:REF 3:ANODE", tl431);
        rule("^TL432[AB]?[CIQ]DBZ[RT]$", "reference", "shunt-reference", "SOT-23-3", "SOT-23 (DBZ)", 3,
                "1:REF 2:CATHODE 3:ANODE", tl431);
        // LM393 comparator (TI SLCS005AH), Table 4-1: D SOIC, DGK VSSOP, P PDIP, PS SO, PW TSSOP, 8 pins:
        // 1OUT1 1IN-2 1IN+3 GND4 2IN+5 2IN-6 2OUT7 VCC8.
        String lm393 = "https://www.ti.com/lit/ds/symlink/lm393.pdf";
        String cmp2 = "1:OUT1 2:IN1- 3:IN1+ 4:GND 5:IN2+ 6:IN2- 7:OUT2 8:VCC";
        rule("^LM393[AB]?I?D[RT]?$", "comparator", "comparator", "SOIC-8", "SOIC (D)", 8, cmp2, lm393);
        rule("^LM393[AB]?I?DGK[RT]?$", "comparator", "comparator", "VSSOP-8", "VSSOP (DGK)", 8, cmp2, lm393);
        rule("^LM393[AB]?I?PW[RT]?$", "comparator", "comparator", "TSSOP-8", "TSSOP (PW)", 8, cmp2, lm393);
        rule("^LM393[AB]?I?P$", "comparator", "comparator", "PDIP-8", "PDIP (P)", 8, cmp2, lm393);
        // LM339 comparator (TI SLCS006Z), Table 5-1 (the document's channel names, which it says some manufacturers
        // transpose): D SOIC, N PDIP, NS SO, PW TSSOP, 14 pins: OUT1 1, OUT2 2, VCC3, IN2- 4, IN2+ 5, IN1- 6, IN1+ 7,
        // IN3- 8, IN3+ 9, IN4- 10, IN4+ 11, GND12, OUT4 13, OUT3 14.
        String lm339 = "https://www.ti.com/lit/ds/symlink/lm339.pdf";
        String cmp4 = "1:OUT1 2:OUT2 3:VCC 4:IN2- 5:IN2+ 6:IN1- 7:IN1+ 8:IN3- 9:IN3+ 10:IN4- 11:IN4+ 12:GND 13:OUT4 14:OUT3";
        rule("^LM339[AB]?I?D[RT]?$", "comparator", "comparator", "SOIC-14", "SOIC (D)", 14, cmp4, lm339);
        rule("^LM339[AB]?I?PW[RT]?$", "comparator", "comparator", "TSSOP-14", "TSSOP (PW)", 14, cmp4, lm339);
        rule("^LM339[AB]?I?N$", "comparator", "comparator", "PDIP-14", "PDIP (N)", 14, cmp4, lm339);
        rule("^LM339[AB]?I?NS[RT]?$", "comparator", "comparator", "SO-14-5.3mm", "SO (NS)", 14, cmp4, lm339);
        // NE555 timer (TI SLFS022), Table 4-1: D SOIC, P PDIP, PS SO, PW TSSOP, 8 pins: GND1 TRIG2 OUT3 RESET4 CONT5
        // THRES6 DISCH7 VCC8.
        String ne555 = "https://www.ti.com/lit/ds/symlink/ne555.pdf";
        String t555 = "1:GND 2:TRIG 3:OUT 4:RESET 5:CONT 6:THRES 7:DISCH 8:VCC";
        rule("^NE555D[RT]?$", "timer", "timer-555", "SOIC-8", "SOIC (D)", 8, t555, ne555);
        rule("^NE555P$", "timer", "timer-555", "PDIP-8", "PDIP (P)", 8, t555, ne555);
        rule("^NE555PS[RT]?$", "timer", "timer-555", "SO-8-5.3mm", "SO (PS)", 8, t555, ne555);
        rule("^NE555PW[RT]?$", "timer", "timer-555", "TSSOP-8", "TSSOP (PW)", 8, t555, ne555);
        // 24AA256 / 24LC256 / 24FC256 I2C EEPROM (Microchip 21203R), Table 2-1: PDIP, SOIC, TSSOP 8 pins:
        // A0 1, A1 2, A2 3, VSS 4, SDA 5, SCL 6, WP 7, VCC 8. Package codes (Product Identification System): P = PDIP,
        // SN = SOIC, ST = TSSOP; T after the device is tape and reel.
        String ee256 = "https://ww1.microchip.com/downloads/en/DeviceDoc/21203R.pdf";
        String eep = "1:A0 2:A1 3:A2 4:GND 5:SDA 6:SCL 7:WP 8:VCC";
        rule("^24(?:AA|LC|FC)256T?-[IE]/SN$", "memory", "i2c-eeprom-256k", "SOIC-8", "SOIC (SN)", 8, eep, ee256);
        rule("^24(?:AA|LC|FC)256-[IE]/P$", "memory", "i2c-eeprom-256k", "PDIP-8", "PDIP (P)", 8, eep, ee256);
        rule("^24(?:AA|LC|FC)256T?-[IE]/ST$", "memory", "i2c-eeprom-256k", "TSSOP-8", "TSSOP (ST)", 8, eep, ee256);

        // =========================== Diodes SOT-23 diodes (figures with no pin numbers: keys are positions) ===========================
        // The top-view figures of the Diodes SOT-23 diodes draw one lead at the top (TOP) and two at the bottom (BL, BR) and
        // print no pin numbers. A = anode, K = cathode, K/A = the junction of two series diodes; a lead the figure leaves
        // unconnected is NC. Figures read as follows (arrow = anode to cathode):
        //   single:        BL anode, TOP cathode, BR not connected      (BAT54, BAS40)
        //   common anode:  TOP anode, BL cathode, BR cathode            (BAT54A, BAS40-06, BAW56)
        //   common cathode: TOP cathode, BL anode, BR anode             (BAT54C, BAS40-05, BAV70)
        //   series pair:   BL anode, TOP junction, BR cathode           (BAT54S, BAS40-04, BAV99)
        String dSingle = "BL:A TOP:K BR:NC";
        String dCommonAnode = "BL:K TOP:A BR:K";
        String dCommonCathode = "BL:A TOP:K BR:A";
        String dSeries = "BL:A TOP:K/A BR:K";
        String bat54 = "https://www.diodes.com/assets/Datasheets/ds11005.pdf";
        rule("^BAT54-(?:7|13)-F(?:-N)?$", "diode", "schottky-diode", "SOT-23-3", "SOT23", 3, dSingle, bat54);
        rule("^BAT54A-(?:7|13)-F(?:-N)?$", "diode", "schottky-diode", "SOT-23-3", "SOT23", 3, dCommonAnode, bat54);
        rule("^BAT54C-(?:7|13)-F(?:-N)?$", "diode", "schottky-diode", "SOT-23-3", "SOT23", 3, dCommonCathode, bat54);
        rule("^BAT54S-(?:7|13)-F(?:-N)?$", "diode", "schottky-diode", "SOT-23-3", "SOT23", 3, dSeries, bat54);
        String bas40 = "https://www.diodes.com/assets/Datasheets/ds11006.pdf";
        rule("^BAS40-(?:7|13)-F(?:-N)?$", "diode", "schottky-diode", "SOT-23-3", "SOT23", 3, dSingle, bas40);
        rule("^BAS40-04-(?:7|13)-F(?:-N)?$", "diode", "schottky-diode", "SOT-23-3", "SOT23", 3, dSeries, bas40);
        rule("^BAS40-05-(?:7|13)-F(?:-N)?$", "diode", "schottky-diode", "SOT-23-3", "SOT23", 3, dCommonCathode, bas40);
        rule("^BAS40-06-(?:7|13)-F(?:-N)?$", "diode", "schottky-diode", "SOT-23-3", "SOT23", 3, dCommonAnode, bas40);
        // BAV99 series pair, BAV70 common cathode, BAW56 common anode (the datasheet text says "common anode configuration").
        rule("^BAV99-(?:7|13)-F(?:-N)?$", "diode", "switching-diode", "SOT-23-3", "SOT23", 3, dSeries,
                "https://www.diodes.com/assets/Datasheets/BAV99.pdf");
        rule("^BAV70-(?:7|13)-F(?:-N)?$", "diode", "switching-diode", "SOT-23-3", "SOT23", 3, dCommonCathode,
                "https://www.diodes.com/assets/Datasheets/BAV70.pdf");
        rule("^BAW56-(?:7|13)-F(?:-N)?$", "diode", "switching-diode", "SOT-23-3", "SOT23", 3, dCommonAnode,
                "https://www.diodes.com/assets/Datasheets/BAW56.pdf");
        // Diodes SOT-23 transistors, "Top View Pinout": C at the single lead (TOP), B bottom left, E bottom right. The
        // MMBT2222A and MMBT5551 pinout is drawn turned by a quarter turn (C left, E top right, B bottom right); the same
        // pads turned back are C TOP, B BL, E BR (a quarter turn counter-clockwise takes TOP to left and BL to bottom right).
        String mmbt = "BL:B TOP:C BR:E";
        rule("^MMBT3904-(?:7|13)-F$", "bjt", "NPN", "SOT-23-3", "SOT23", 3, mmbt, "https://www.diodes.com/assets/Datasheets/MMBT3904.pdf");
        rule("^MMBT3906-(?:7|13)-F$", "bjt", "PNP", "SOT-23-3", "SOT23", 3, mmbt, "https://www.diodes.com/assets/Datasheets/MMBT3906.pdf");
        rule("^MMBT2222A-(?:7|13)-F$", "bjt", "NPN", "SOT-23-3", "SOT23", 3, mmbt, "https://www.diodes.com/assets/Datasheets/MMBT2222A.pdf");
        rule("^MMBT5551-(?:7|13)-F$", "bjt", "NPN", "SOT-23-3", "SOT23", 3, mmbt, "https://www.diodes.com/assets/Datasheets/MMBT5551.pdf");
        // SOT-23 MOSFETs, top-view figures: D at the single lead (TOP), G bottom left, S bottom right.
        // DMG2301L is a P-channel part (document title), DMN3404L and AO3400A are N-channel. AO3400A: the top view of the
        // photograph labels G, S and D on the leads, the bottom view mirrors it.
        String mos = "BL:G TOP:D BR:S";
        rule("^DMG2301L-(?:7|13)$", "mosfet", "PMOS", "SOT-23-3", "SOT23", 3, mos, "https://www.diodes.com/assets/Datasheets/DMG2301L.pdf");
        rule("^DMN3404L-7$", "mosfet", "NMOS", "SOT-23-3", "SOT23", 3, mos, "https://www.diodes.com/assets/Datasheets/DMN3404L.pdf");
        rule("^AO3400A$", "mosfet", "NMOS", "SOT-23-3", "SOT23", 3, mos, "https://aosmd.com/res/data_sheets/AO3400A.pdf");
        // TO-220 power MOSFETs. Infineon (IRF540N, IRLZ44N): first page "Gate Pin 1, Drain Pin 2, Tab, Source Pin 3", tab
        // drain. Vishay (IRF540, IRFZ44, IRLZ44): the TO-220AB figure labels the leads G, D, S in the same drawing orientation
        // as the numbered Infineon photograph (pin 1 nearest), and the thermal table names the case "(drain)": 1 G 2 D 3 S,
        // tab D. The Vishay sheets print no pin numbers; the numbering here follows the lead order of the figure.
        String to220 = "1:G 2:D 3:S TAB:D";
        rule("^IRF540(?:PBF)?$", "mosfet", "NMOS", "TO-220", "TO-220AB", 3, to220, "https://www.vishay.com/docs/91021/irf540.pdf");
        rule("^IRF540N(?:PBF)?$", "mosfet", "NMOS", "TO-220", "TO-220", 3, to220, "https://www.infineon.com/dgdl/irf540npbf.pdf");
        rule("^IRFZ44(?:PBF)?$", "mosfet", "NMOS", "TO-220", "TO-220AB", 3, to220, "https://www.vishay.com/docs/91291/irfz44.pdf");
        rule("^IRLZ44(?:PBF)?$", "mosfet", "NMOS", "TO-220", "TO-220AB", 3, to220, "https://www.vishay.com/docs/91328/irlz44.pdf");
        rule("^IRLZ44N(?:PBF)?$", "mosfet", "NMOS", "TO-220", "TO-220", 3, to220, "https://www.infineon.com/dgdl/irlz44npbf.pdf");

        // =========================== discretes with numbered pins ===========================
        // 2N3904 (onsemi 2N3904-D): TO-92, 1 Emitter 2 Base 3 Collector.
        rule("^2N3904$", "bjt", "NPN", "TO-92", "TO-92", 3, "1:E 2:B 3:C", "https://www.onsemi.com/pdf/datasheet/2n3904-d.pdf");
        // BC337 (Diotec): TO-92, schematic C (1) B (2) E (3).
        rule("^BC337(?:-16|-25|-40)?$", "bjt", "NPN", "TO-92", "TO-92", 3, "1:C 2:B 3:E",
                "https://diotec.com/request/datasheet/bc337.pdf");
        // 2N7000 (onsemi NDS7002A-D): TO-92, 1 Source 2 Gate 3 Drain. 2N7002: SOT-23, 1 Gate 2 Source 3 Drain.
        String nds = "https://www.onsemi.com/pdf/datasheet/nds7002a-d.pdf";
        rule("^2N7000$", "mosfet", "NMOS", "TO-92", "TO-92", 3, "1:S 2:G 3:D", nds);
        rule("^2N7002$", "mosfet", "NMOS", "SOT-23-3", "SOT-23", 3, "1:G 2:S 3:D", nds);
        // BSS138 (onsemi BSS138-D): SOT-23, 1 Gate 2 Source 3 Drain.
        rule("^BSS138$", "mosfet", "NMOS", "SOT-23-3", "SOT-23", 3, "1:G 2:S 3:D",
                "https://www.onsemi.com/pdf/datasheet/bss138-d.pdf");
    }

    private static void logic14(String type, String function, String pinSpec, String source) {
        String base = "^SN74HC" + type;
        rule(base + "D[RT]?$", "logic", function, "SOIC-14", "SOIC (D)", 14, pinSpec, source);
        rule(base + "PW[RT]?$", "logic", function, "TSSOP-14", "TSSOP (PW)", 14, pinSpec, source);
        rule(base + "N$", "logic", function, "PDIP-14", "PDIP (N)", 14, pinSpec, source);
        rule(base + "NS[RT]?$", "logic", function, "SO-14-5.3mm", "SO (NS)", 14, pinSpec, source);
    }

    private static void logic16(String type, String function, String pinSpec, String source) {
        String base = "^SN74HC" + type;
        rule(base + "D[RT]?$", "logic", function, "SOIC-16", "SOIC (D)", 16, pinSpec, source);
        rule(base + "PW[RT]?$", "logic", function, "TSSOP-16", "TSSOP (PW)", 16, pinSpec, source);
        rule(base + "N$", "logic", function, "PDIP-16", "PDIP (N)", 16, pinSpec, source);
        // SN74HC138 and SN74HC595 list NS (SO, 16 pins, 5.30 mm body) in the same pin table column as D, N and PW.
        rule(base + "NS[RT]?$", "logic", function, "SO-16-5.3mm", "SO (NS)", 16, pinSpec, source);
    }

    /** The pin signature of a part number, empty when no document-backed rule covers it. */
    public static Optional<PinSignature> lookup(String mpn) {
        if (mpn == null) {
            return Optional.empty();
        }
        String m = mpn.trim().toUpperCase(Locale.ROOT);
        for (Rule r : RULES) {
            if (r.pattern().matcher(m).matches()) {
                return Optional.of(r.signature());
            }
        }
        return Optional.empty();
    }

    /** The signature of every rule, for tests. */
    static List<PinSignature> signatures() {
        return RULES.stream().map(Rule::signature).toList();
    }

    /** All rules' patterns that match the part number, for the no-overlap test. */
    static int matchCount(String mpn) {
        String m = mpn.trim().toUpperCase(Locale.ROOT);
        int n = 0;
        for (Rule r : RULES) {
            if (r.pattern().matcher(m).matches()) {
                n++;
            }
        }
        return n;
    }
}
