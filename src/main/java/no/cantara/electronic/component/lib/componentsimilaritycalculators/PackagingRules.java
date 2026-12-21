package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.componentsimilaritycalculators.PackagingSuffix.Rule;

import java.util.List;

/**
 * Packaging, carrier, reel-size and lead-finish rules read from manufacturers' ordering and packaging documents
 * (2026-12 pass). Every rule is bound to its own device pattern, so the same letters in another family are not
 * affected: a {@code -13} after a Diodes Incorporated MOSFET is a 13 inch reel, a {@code -13} after a Diotec diode
 * is a voltage code, and only the first is listed here.
 *
 * <p>The documents were fetched as PDF from the manufacturer sites (onsemi, Diodes Incorporated, STMicroelectronics,
 * Microchip, KEMET, Kyocera AVX, Vishay, Infineon, TI, GigaDevice through the espruino.com mirror, and the CERN
 * component archive for Vishay PTN) and the ordering table or the ordering-code legend was read. A code is listed
 * only when the document shows it as shipping (rail, tube, reel, ammo, tray, bulk), reel size, lead finish or
 * Pb-free marking of the same device. Codes that change grade, temperature, package body, lead form, voltage or
 * tolerance are not listed. Device patterns contain no capturing groups.</p>
 */
final class PackagingRules {

    private PackagingRules() {
    }

    private static final String ONSEMI_MC74 = "MC74(?:HCT?|VHCT?|LCX|ACT?)\\d{2,3}A?";
    private static final String NOPB_VOLTAGE = "-(?:\\d+(?:\\.\\d+)?|ADJ)/NOPB";

    static final List<Rule> RULES = List.of(
            // ---- onsemi ----
            // TIP120 ordering table: TIP12x and TIP12xG are the same TO-220, 50 units per rail; G = Pb-Free
            new Rule("onsemi TIP120-TIP127", "TIP12[0-7]", List.of("G"),
                    "https://www.onsemi.com/pdf/datasheet/tip120-d.pdf"),
            // MMSZ4xxx ordering table: T1G 3,000 and T3G 10,000 per tape and reel (SZ prefix is automotive: kept)
            Rule.normalise("onsemi MMSZ4xxx", "(?:SZ)?MMSZ4\\d{3}", List.of("T1G", "T3G"), "T1G",
                    "https://www.onsemi.com/pdf/datasheet/mmsz4678t1-d.pdf"),
            // BZX84C/B ordering table: LT1G 3,000 and LT3G 10,000 per tape and reel
            Rule.normalise("onsemi BZX84", "(?:SZ)?BZX84[BC]\\d+(?:V\\d+)?", List.of("LT1G", "LT3G"), "LT1G",
                    "https://www.onsemi.com/pdf/datasheet/bzx84c2v4lt1-d.pdf"),
            // BAS16L ordering table: LT1G 3,000 and LT3G 10,000 per tape and reel
            Rule.normalise("onsemi BAS16L", "S?BAS16", List.of("LT1G", "LT3G"), "LT1G",
                    "https://www.onsemi.com/pdf/datasheet/bas16lt1-d.pdf"),
            // MMBZ52xxB ordering table: LT1G 3,000 and LT3G 10,000 per tape and reel
            Rule.normalise("onsemi MMBZ52xxB", "(?:SZ)?MMBZ52\\d\\dB", List.of("LT1G", "LT3G"), "LT1G",
                    "https://www.onsemi.com/pdf/datasheet/mmbz5221blt1-d.pdf"),
            // 1N53xxB ordering table: "1N53xxB, G" 1000 units per box (Pb-Free), "1N53xxBRL, G" 4000 tape and reel
            new Rule("onsemi 1N5333B-1N5388B", "1N53\\d\\dB", List.of("G", "RLG"),
                    "https://www.onsemi.com/pdf/datasheet/1n5333b-d.pdf"),
            // MC74 logic ordering tables (HC00A, VHC00, LCX00 read; HC/HCT/VHC/VHCT/LCX/AC/ACT use the same scheme):
            // package letters D (SOIC), DT (TSSOP), DW (SOIC wide) are kept; G = rail, R2G = 2500 tape and reel
            new Rule("onsemi MC74 logic", ONSEMI_MC74 + "(?:DT|DW|D)", List.of("G", "R2G"),
                    "https://www.onsemi.com/pdf/datasheet/mc74hc00a-d.pdf"),
            // MC14xxxB ordering table (MC14017B read): DG = 48 per rail, DR2G = 2500 tape and reel, SOIC kept
            new Rule("onsemi MC14xxxB", "MC14\\d{3}B(?:D|DW|DT)", List.of("G", "R2G"),
                    "https://www.onsemi.com/pdf/datasheet/mc14017b-d.pdf"),
            // MC33078/MC33079 ordering table: DG rail, DR2G reel, P and PG (Pb-Free) 50 / 25 per rail
            new Rule("onsemi MC33078/9 SOIC", "MC3307[89]D", List.of("G", "R2G"),
                    "https://www.onsemi.com/pdf/datasheet/mc33078-d.pdf"),
            new Rule("onsemi MC33078/9 PDIP", "MC3307[89]P", List.of("G"),
                    "https://www.onsemi.com/pdf/datasheet/mc33078-d.pdf"),
            // LM393/LM293/LM2903 ordering table: DG 98 per rail, DR2G 2500 tape and reel (Micro8 DMR2G is another package)
            new Rule("onsemi LM393 family SOIC-8", "LM(?:293|393|2903V?)D", List.of("G", "R2G"),
                    "https://www.onsemi.com/pdf/datasheet/lm393-d.pdf"),
            // MC78M00 ordering table: DTG 75 per rail, DTRKG 2500 tape and reel, DPAK-3 and the same device suffix
            new Rule("onsemi MC78M00 DPAK", "MC78M\\d\\d(?:AB|AC|B|C)DT", List.of("G", "RKG"),
                    "https://www.onsemi.com/pdf/datasheet/mc78m00-d.pdf"),
            // MC78L00A ordering table: SOIC-8 DG rail / DR2G reel; TO-92 PG bag / PRAG, PREG reel / PRMG, PRPG ammo
            new Rule("onsemi MC78L00A SOIC-8", "MC78L\\d\\d(?:AB|AC)D", List.of("G", "R2G"),
                    "https://www.onsemi.com/pdf/datasheet/mc78l00a-d.pdf"),
            new Rule("onsemi MC78L00A TO-92", "MC78L\\d\\d(?:AB|AC)P", List.of("G", "RAG", "REG", "RMG", "RPG"),
                    "https://www.onsemi.com/pdf/datasheet/mc78l00a-d.pdf"),
            // LM2931 ordering table: D-5.0G rail / D-5.0R2G reel; Z-5.0G inner bag / Z-5.0RAG reel / Z-5.0RPG ammo
            new Rule("onsemi LM2931 SOIC-8", "LM2931A?D-5\\.0", List.of("G", "R2G"),
                    "https://www.onsemi.com/pdf/datasheet/lm2931-d.pdf"),
            new Rule("onsemi LM2931 TO-92", "LM2931A?Z-5\\.0", List.of("G", "RAG", "RPG"),
                    "https://www.onsemi.com/pdf/datasheet/lm2931-d.pdf"),

            // ---- Diodes Incorporated: Reel Size (inches) 7 and 13 are listed as separate orderable part numbers ----
            // (DMN2310U, MMBT3904 ordering information; -F is the green / lead-free marking of the same part)
            new Rule("Diodes Inc MOSFET", "(?:DM[NPGCT][A-Z0-9]{2,12}|BSS(?:84|123|138)|2N7002(?:DW|K|A)?|ZXMN[A-Z0-9]+)",
                    List.of("-7", "-13", "-7-F", "-13-F"),
                    "https://www.diodes.com/assets/Datasheets/DMN2310U.pdf"),
            new Rule("Diodes Inc MMBT", "MMBT\\d{4}[A-Z]?", List.of("-7", "-13", "-7-F", "-13-F"),
                    "https://www.diodes.com/assets/Datasheets/MMBT3904.pdf"),
            // 1N4148 / 1N4448 ordering information: -A ammo pack, -T 13 inch tape and reel (10K each)
            new Rule("Diodes Inc 1N4148/1N4448", "1N4[14]48", List.of("-A", "-T"),
                    "https://www.diodes.com/assets/Datasheets/ds12019.pdf"),

            // ---- STMicroelectronics ----
            // STTH1L06 ordering information: STTH1L06 DO-41 ammopack 2000, STTH1L06RL DO-41 tape and reel 5000
            new Rule("ST STTH1L06 DO-41", "STTH1L06", List.of("RL"),
                    "https://www.st.com/resource/en/datasheet/stth1l06.pdf"),
            // M24C64 ordering scheme: T = tape and reel (blank = tube), P or G = ECOPACK2 (RoHS, halogen free)
            new Rule("ST M24C64", "M24C64-(?:D)?[WRF](?:MN|DW|MC|MH)6", List.of("T", "P", "G", "TP", "TG"),
                    "https://www.st.com/resource/en/datasheet/m24c64-f.pdf"),
            new Rule("ST M24256-B", "M24256-B[WRF](?:MN|DW|MC)6", List.of("T", "P", "G", "TP", "TG"),
                    "https://www.st.com/resource/en/datasheet/m24256-bw.pdf"),

            // ---- Microchip: product identification system, "Tape & Reel: T" sits before the temperature range ----
            // DS20001733L lists tape and reel only for these device/package pairs: MCP6002T with SOIC (SN), MSOP (MS)
            // and DFN (MC) (examples f, g), MCP6004T with SL and ST (examples e, f); PDIP is not listed as tape and reel.
            // MCP6001 is orderable only as MCP6001T (SC-70, SOT-23): its T is part of the orderable code, not a packaging
            // code, so there is deliberately no rule for it. MCP6001R/U keep their letters (pinout variants).
            new Rule("Microchip MCP6002", "MCP6002", List.of("T"), "-[IE]/(?:SN|MS|MC)",
                    "https://ww1.microchip.com/downloads/en/DeviceDoc/MCP6001-1R-1U-2-4-1-MHz-Low-Power-Op-Amp-DS20001733L.pdf"),
            new Rule("Microchip MCP6004", "MCP6004", List.of("T"), "-[IE]/(?:SL|ST)",
                    "https://ww1.microchip.com/downloads/en/DeviceDoc/MCP6001-1R-1U-2-4-1-MHz-Low-Power-Op-Amp-DS20001733L.pdf"),
            new Rule("Microchip 93xx46", "93(?:AA|LC|C)46[ABC]", List.of("T"), "-[IE]/[A-Z]{1,2}",
                    "https://ww1.microchip.com/downloads/en/DeviceDoc/21749F.pdf"),

            // ---- GigaDevice GD25Q64C ordering information: Packing T or no mark = tube, Y = tray, R = tape and reel ----
            new Rule("GigaDevice GD25Q64C", "GD25Q64C[A-Z][IJ]G", List.of("R", "T", "Y"),
                    "https://www.espruino.com/datasheets/GD25Q64C.pdf"),

            // ---- Vishay ----
            // IRL540 / IRFZ44 / IRLZ44 ordering information: PbF = Pb-free, PbF-BE3 = Pb-free and halogen-free
            new Rule("Vishay IRL540/IRFZ44/IRLZ44", "IR(?:L540|FZ44|LZ44)PbF", List.of("-BE3"),
                    "https://www.vishay.com/docs/91300/irl540.pdf"),
            // Si2301CDS ordering information: -T1-E3 Pb-free, -T1-GE3 Pb-free and halogen-free (same -T1 reel)
            new Rule("Vishay Si2301CDS", "SI2301CDS-T1", List.of("-E3", "-GE3"),
                    "https://www.vishay.com/docs/68741/si2301cd.pdf"),
            // PTN ordering key: packaging T0/T1/T3/T5 = minimum order quantity of tape and reel, TF = full reel
            new Rule("Vishay PTN", "PTN\\d{4}[A-Z]\\d{4}[A-Z]B", List.of("T0", "T1", "T3", "T5", "TF"),
                    "https://sy-dep-epc-lpc.web.cern.ch/components/datasheets/epc-lpc%20(converters)/PTN_SMD-Resistor-High-Precision-Series_(VISHAY).pdf"),

            // ---- Infineon / International Rectifier ----
            // IRLML2502 ordering table: base part IRLML2502PbF, orderable IRLML2502TRPbF (tape and reel 3000)
            new Rule("Infineon IRLML2502", "IRLML2502", List.of("TRPBF", "PBF"),
                    "https://www.infineon.com/dgdl/irlml2502pbf.pdf?fileId=5546d462533600a4015355e0fb2f1950"),

            // ---- Texas Instruments (package option addenda): X = large tape and reel, R/T = large/small reel ----
            // CSD25402Q3A: 2500 large T&R vs CSD25402Q3AT 250 small T&R, same VSONP (DNH) 8
            new Rule("TI CSD25402Q3A", "CSD25402Q3A", List.of("T"),
                    "https://www.ti.com/lit/ds/symlink/csd25402q3a.pdf"),
            // TLV755P: R 3000 large T&R, T 250 small T&R, same X2SON (DQN) 4
            new Rule("TI TLV755P", "TLV755\\d\\dPDQN", List.of("R", "T"),
                    "https://www.ti.com/lit/ds/symlink/tlv755p.pdf"),
            // TPS5430/31 SO PowerPAD (DDA) 8: DDA tube 75, DDAR 2500 large T&R (DDAG4/DDARG4 lead-finish rows)
            new Rule("TI TPS5430/31", "TPS543[01]DDA", List.of("R", "G4", "RG4"),
                    "https://www.ti.com/lit/ds/symlink/tps5430.pdf"),
            // DDPAK/TO-263 regulators: tube row vs the same name with X inserted (large T&R). LM1117 (SOT-223 MP / TO-252 DT, same
            // X rows in lm1117.pdf) is deliberately NOT listed: VoltageRegulatorHostilePairTest pins LM1117MP-3.3/NOPB against
            // LM1117MPX-3.3/NOPB as a pair MPNUtils answers 0.0 for (no detected type), and that test must stay unchanged
            new Rule("TI LM2576", "LM2576(?:HV)?S", List.of("X"), NOPB_VOLTAGE,
                    "https://www.ti.com/lit/ds/symlink/lm2576.pdf"),
            new Rule("TI LM2937", "LM2937ES", List.of("X"), NOPB_VOLTAGE,
                    "https://www.ti.com/lit/ds/symlink/lm2937.pdf"),
            new Rule("TI LM2940", "LM2940C?S", List.of("X"), NOPB_VOLTAGE,
                    "https://www.ti.com/lit/ds/symlink/lm2940-n.pdf"),

            // ---- KEMET T491 ordering information: packaging C-Spec blank = 7 inch reel, 7280 = 13 inch reel ----
            new Rule("KEMET T491", "T491[A-Z]\\d{3}[KM][0-9R]{3}A[THGNM]", List.of("7280"),
                    "https://content.kemet.com/datasheets/KEM_T2005_T491.pdf"),
            // ---- Kyocera AVX ----
            // TPS ordering information: R = pure tin 7 inch reel, S = pure tin 13 inch reel (same device)
            new Rule("AVX TPS", "TPS[A-Z]\\d{3}[KM]\\d{3}", List.of("R", "S"), "\\d{4}",
                    "https://datasheets.kyocera-avx.com/TPS.pdf"),
            // X7R MLCC (dielectric code C) ordering information: packaging 2 = 7 inch reel, 4 = 13 inch reel
            new Rule("AVX X7R MLCC", "\\d{4}[0-9ZYXWVA]C\\d{3}[JKM]A[TZ]", List.of("2", "4"), "A",
                    "https://datasheets.kyocera-avx.com/X7RDielectric.pdf")
    );
}
