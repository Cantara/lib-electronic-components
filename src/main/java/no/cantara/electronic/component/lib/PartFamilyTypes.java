package no.cantara.electronic.component.lib;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Component types of part families, taken from the manufacturers' published numbering schemes and datasheet
 * family names. Every rule names the document it was read from. A rule claims a family by its family name followed
 * by a character that is not a digit (so {@code LM1117} is claimed, {@code LM11170} is not), or, for the logic
 * prefixes, by prefix, a family letter group from the manufacturer's family list, and a digit.
 *
 * <p>The table is consulted by {@link ComponentTypeDetector#determineComponentType} and
 * {@link MPNUtils#getComponentType} before the manufacturer handlers, because the manufacturer lookup is a guess
 * from the prefix (MCP6001 resolves to ON_SEMI, LD1117 to AVX, CD74HC to UNKNOWN) and several handlers declare
 * no pattern for these parts. {@code TIHandler} reads it too, so that the broad TI fallback op-amp pattern
 * ({@code LM}, three digits, anything) no longer claims a regulator.</p>
 *
 * <p>Order does not matter: no two rules claim the same part number (checked by {@code PartFamilyTypesTest}).</p>
 */
public final class PartFamilyTypes {

    /** One family: a pattern, the type {@code determineComponentType} answers, the type {@code getComponentType} answers. */
    public static final class Rule {
        final Pattern pattern;
        final ComponentType detectorType;
        final ComponentType lookupType;
        final boolean analog;
        final String source;

        Rule(String regex, ComponentType detectorType, ComponentType lookupType, boolean analog, String source) {
            this.pattern = Pattern.compile(regex);
            this.detectorType = detectorType;
            this.lookupType = lookupType;
            this.analog = analog;
            this.source = source;
        }

        public ComponentType detectorType() {
            return detectorType;
        }

        public ComponentType lookupType() {
            return lookupType;
        }

        public boolean analog() {
            return analog;
        }

        public String source() {
            return source;
        }
    }

    // TI logic families, "Interpreting TI Logic part numbers" (family list of the SN74 anatomy figure)
    private static final String TI_LOGIC_FAMILIES =
            "ABT|ACT|AC|AHCT|AHC|ALB|ALS|ALVC|ALVT|AS|AUC|AUP|AVC|AXC|BCT|FB|FCT|F|GTLP|GTL|HCS|HCT|HC|HSTL|LS|LVC|LVT|LV|S";

    private static Rule analog(String regex, ComponentType type, String source) {
        return new Rule(regex, type, type, true, source);
    }

    private static Rule part(String regex, ComponentType type, String source) {
        return new Rule(regex, type, type, false, source);
    }

    /** A family whose document names no component type this library has: claimed, typed null (never a guess). */
    private static Rule untyped(String regex, String source) {
        return new Rule(regex, null, null, true, source);
    }

    private static Rule logic(String regex, String source) {
        // determineComponentType answers IC for every logic family (the 74-series policy of that method);
        // getComponentType answers LOGIC_IC, as it does for CD4001B.
        return new Rule(regex, ComponentType.IC, ComponentType.LOGIC_IC, false, source);
    }

    private static final List<Rule> RULES = List.of(
            // --- linear regulators, TI ---
            // LM340 positive fixed regulator: ti.com/lit/ds/symlink/lm340.pdf (LM340T-5.0, LM340K-5.0, LM340MP-5.0)
            analog("^LM340(?![0-9])", ComponentType.VOLTAGE_REGULATOR_LINEAR_TI,
                    "https://www.ti.com/lit/ds/symlink/lm340.pdf"),
            // LM1117 800 mA LDO: LM1117-3.3, LM1117MPX-ADJ, LM1117DT-5.0, LM1117IMPX-3.3
            analog("^LM1117(?![0-9])", ComponentType.VOLTAGE_REGULATOR_LINEAR_TI,
                    "https://www.ti.com/lit/ds/symlink/lm1117.pdf"),
            // LM2940 / LM2940-N / LM2940C 1 A LDO: LM2940T-5.0, LM2940CS-12, LM2940IMPX-5.0
            analog("^LM2940(?![0-9])", ComponentType.VOLTAGE_REGULATOR_LINEAR_TI,
                    "https://www.ti.com/lit/ds/symlink/lm2940-n.pdf"),
            // LM2937 500 mA LDO: LM2937ET-5.0, LM2937ESX-12, LM2937IMP-3.3
            analog("^LM2937(?![0-9])", ComponentType.VOLTAGE_REGULATOR_LINEAR_TI,
                    "https://www.ti.com/lit/ds/symlink/lm2937.pdf"),
            // LM137 / LM237 / LM337 are 3-terminal ADJUSTABLE NEGATIVE regulators (not op-amps): LM337T, LM337IMP, LM137H
            analog("^LM[123]37(?![0-9])", ComponentType.VOLTAGE_REGULATOR_LINEAR_TI,
                    "https://www.ti.com/lit/ds/symlink/lm137.pdf"),
            // --- switching regulator, TI ---
            // LM2596 SIMPLE SWITCHER 3 A step-down: LM2596S-5.0, LM2596T-ADJ, LM2596SX-12
            analog("^LM2596(?![0-9])", ComponentType.VOLTAGE_REGULATOR_SWITCHING_TI,
                    "https://www.ti.com/lit/ds/symlink/lm2596.pdf"),
            // --- TI LDOs whose voltage digits follow the family name directly (TPS73101, TLV75533P): the rule is the
            // family name, the voltage digits and what follows them in the document's nomenclature table ---
            // TLV758P 500 mA adjustable LDO: TLV75801PDBVR, TLV75801PDRVT
            analog("^TLV758\\d{2}P", ComponentType.VOLTAGE_REGULATOR_LINEAR_TI,
                    "https://www.ti.com/lit/ds/symlink/tlv758p.pdf"),
            // TLV755P 500 mA LDO: TLV75533PDBVR, TLV755185PDQNR
            analog("^TLV755\\d{2,3}P", ComponentType.VOLTAGE_REGULATOR_LINEAR_TI,
                    "https://www.ti.com/lit/ds/symlink/tlv755p.pdf"),
            // TPS731 150 mA LDO: TPS73101DBVR, TPS731125DBVR
            analog("^TPS731\\d{2,3}DBV", ComponentType.VOLTAGE_REGULATOR_LINEAR_TI,
                    "https://www.ti.com/lit/ds/symlink/tps731.pdf"),
            // TLV733P 300 mA LDO: TLV73333PDBVR, TLV733285PDQNR
            analog("^TLV733\\d{2,3}P", ComponentType.VOLTAGE_REGULATOR_LINEAR_TI,
                    "https://www.ti.com/lit/ds/symlink/tlv733p.pdf"),
            // TLV700 200 mA LDO: TLV70033DCKR, TLV70018DSET
            analog("^TLV700\\d{2}(?:DCK|DSE)", ComponentType.VOLTAGE_REGULATOR_LINEAR_TI,
                    "https://www.ti.com/lit/ds/symlink/tlv700.pdf"),
            // --- switching regulator, TI ---
            // TLV62569 2 A synchronous step-down: TLV62569DBVR, TLV62569PDRLR
            analog("^TLV62569(?![0-9])", ComponentType.VOLTAGE_REGULATOR_SWITCHING_TI,
                    "https://www.ti.com/lit/ds/symlink/tlv62569.pdf"),
            // --- linear regulators, other vendors ---
            // AMS1117 1 A LDO (Advanced Monolithic Systems): AMS1117-3.3, AMS1117CD-3.3
            analog("^AMS1117(?![0-9])", ComponentType.VOLTAGE_REGULATOR,
                    "http://www.advanced-monolithic.com/pdf/ds1117.pdf"),
            // LD1117 LDO (ST): LD1117S33TR, LD1117V33, LD1117DT33CTR
            analog("^LD1117(?![0-9])", ComponentType.VOLTAGE_REGULATOR_LINEAR_ST,
                    "https://www.st.com/resource/en/datasheet/ld1117.pdf"),
            // --- op-amps ---
            // LMV321 / LMV358 / LMV324 (and A, S, Q grades): LMV321IDBVR, LMV324IDR, LMV358IDR.
            // LMV331/339/393 are comparators in a different document and stay unclaimed.
            analog("^LMV(?:321|324|358)(?![0-9])", ComponentType.OPAMP_TI,
                    "https://www.ti.com/lit/ds/symlink/lmv321.pdf"),
            // MCP6001/1R/1U/2/4 1 MHz op-amps (Microchip DS20001733): MCP6001T-I/OT, MCP6002-I/SN, MCP6004-I/P
            analog("^MCP600[124](?![0-9])", ComponentType.OPAMP,
                    "https://ww1.microchip.com/downloads/en/DeviceDoc/MCP6001-1R-1U-2-4-1-MHz-Low-Power-Op-Amp-DS20001733L.pdf"),
            // LM2576 SIMPLE SWITCHER 3 A step-down: LM2576T-5.0, LM2576HVS-ADJ, LM2576SX-12
            analog("^LM2576(?![0-9])", ComponentType.VOLTAGE_REGULATOR_SWITCHING_TI,
                    "https://www.ti.com/lit/ds/symlink/lm2576.pdf"),
            // --- TI parts that are not op-amps and for which ComponentType has no type: claimed, typed null ---
            // LM2903 dual comparator (no COMPARATOR type exists): LM2903DR, LM2903N, LM2903VQDR
            untyped("^LM2903(?![0-9])", "https://www.ti.com/lit/ds/symlink/lm2903.pdf"),
            // LM386 audio power amplifier (no audio amplifier type exists): LM386N-1, LM386M-1
            untyped("^LM386(?![0-9])", "https://www.ti.com/lit/ds/symlink/lm386.pdf"),
            // LM3914 dot/bar display driver (no display driver type exists): LM3914N-1, LM3914V
            untyped("^LM3914(?![0-9])", "https://www.ti.com/lit/ds/symlink/lm3914.pdf"),
            // --- bipolar transistors ---
            // BD135/BD136/BD137/BD138/BD139/BD140 complementary low voltage bipolar transistors (ROHM's BD-prefixed
            // parts are ICs with 4 or more digits): BD139, BD139-16, BD140-10 (ST), BD135G, BD137G, BD139G (onsemi
            // NPN: VCEO 45/60/80 V), BD13610S, BD138, BD14016STU (onsemi PNP: VCEO -45/-60/-80 V)
            part("^BD1(?:3[5-9]|40)(?:(?:10|16)S(?:TU)?(?![0-9A-Z])|(?![0-9]))", ComponentType.TRANSISTOR,
                    "https://www.st.com/resource/en/datasheet/bd135.pdf"),
            // onsemi BD135G/BD137G/BD139G: https://www.onsemi.com/pdf/datasheet/bd135-d.pdf
            // onsemi BD136/BD138/BD140: https://www.onsemi.com/pdf/datasheet/bd136-d.pdf
            // onsemi TIP29/TIP30 (1 A), TIP31/TIP32 (3 A), TIP41/TIP42 (6 A) power transistors, TO-220; voltage class
            // letter none/A/B/C, ordering suffix G: TIP31C, TIP41CG, TIP42
            part("^TIP(?:29|30|31|32|41|42)[ABC]?G?(?![0-9A-Z])", ComponentType.TRANSISTOR,
                    "https://www.onsemi.com/pdf/datasheet/tip31a-d.pdf"),
            // --- chip resistors ---
            // KOA RK73H/RK73B/RK73G/RN73H: series, size code, termination, packaging (TD, TE, TP, ...), value, tolerance
            part("^RK73H(?:1F|1H|1E|1J|2A|2B|2E|W3A2|W3A|W2H|2H|3A)[TG]T", ComponentType.RESISTOR,
                    "https://www.koaspeer.com/pdfs/RK73H.pdf"),
            part("^RK73B(?:1F|1H|1E|1J|2A|2B|2E|W3A2|W3A|W2H|2H|3A)[TG]T", ComponentType.RESISTOR,
                    "https://www.koaspeer.com/pdfs/RK73B.pdf"),
            part("^RK73G(?:1F|1H|1E|1J|2A|2B|2E|W3A2|W3A|W2H|2H|3A)[TL]T", ComponentType.RESISTOR,
                    "https://www.koaspeer.com/pdfs/RK73G.pdf"),
            part("^RN73H(?:1H|1E|1J|2A|2B|2E)[TG]T", ComponentType.RESISTOR,
                    "https://www.koaspeer.com/pdfs/RN73H.pdf"),
            // ROHM MCR01/03/10/18/25 ("Part No. Explanation": series, 3 letter packaging/power code, tolerance D/F/J):
            // MCR03EZPFX1002, MCR01MZPJ103, MCR10EZPJ103, MCR18EZPJ103, MCR25JZHJ103
            part("^MCR(?:01|03|10|18|25)[A-Z]{3}[DFJ]", ComponentType.RESISTOR,
                    "https://fscdn.rohm.com/en/products/databook/datasheet/passive/resistor/chip_resistor/mcr03-e.pdf"),
            // Stackpole RMCF/RMCP ("Part number": series, size, tolerance F/J/Z, packaging T/G/B, value): RMCF0603FT10K0
            part("^RMC[FP](?:0201|0402|0603|0805|1206|1210|2010|2512)[FJZ][TGB]", ComponentType.RESISTOR,
                    "https://www.mouser.com/datasheet/3/1099/1/SEI_RMCF_RMCP.pdf"),
            // Walsin WR (size code, X or W, value, tolerance, packaging): WR06X1002FTL, WR04X103JTL
            part("^WR(?:10|12|08|06|04)[XW][0-9R]", ComponentType.RESISTOR,
                    "https://www.farnell.com/datasheets/3744488.pdf"),
            // Kamaya RMC (size code, optional dash, value, tolerance F/G/J, packaging): RMC10-103JT
            part("^RMC(?:16S|16|10|18|14|12|01)-?(?:[0-9]{3,4}|[0-9]+R[0-9]*|R[0-9]+)[FGJ](?:TH|TP|BA|T|B)",
                    ComponentType.RESISTOR,
                    "https://assets.sourcengine.com/datasheets/d93d5be0-ca8c-489f-97d4-a301ac83fd27.pdf"),
            // Vishay TNPW e3 thin film chip (doc 28758: series, size, value, tolerance, TCR, packaging): TNPW12061K32DEEA
            part("^TNPW(?:0201|0402|0603|0805|1206|1210)[0-9R]", ComponentType.RESISTOR_CHIP_VISHAY,
                    "https://www.vishay.com/en/product/28758"),
            // Vishay PTN thin film chip (doc 60026: case, TCR, value, tolerance): PTN1206E1002BBT1
            part("^PTN(?:0402|0502|0505|0603|0805|1005|1010|1206|1505|2208|2010|2512)[DEHKLY][0-9R]",
                    ComponentType.RESISTOR_CHIP_VISHAY, "https://www.vishay.com/docs/60026/ptn.pdf"),
            // Vishay MRS16/MRS25 thin film MELF (doc 28724: type, 000, TCR, value, tolerance): MRS25000C1002FCT00.
            // A resistor; the CAPACITOR answer the C of the TCR code used to give was wrong.
            part("^MRS(?:16|25)000C[0-9]", ComponentType.RESISTOR,
                    "https://docs.rs-online.com/b69a/A700000015807037.pdf"),
            // Susumu RG thin film chip (size, TCR, value, tolerance, packaging): RG1608P-1002-B-T5
            part("^RG(?:0603|1005|1608|2012|3216)[VNPQR]-", ComponentType.RESISTOR,
                    "https://rhopointcomponents.com/download/susumu-rg-series-datasheet"),
            // --- capacitors ---
            // Vishay 293D / 592D solid tantalum (docs 40002, 40004: capacitance code, tolerance X0/X9, voltage, case):
            // 293D106X9016B2TE3, 592D107X0010R2T
            part("^293D[0-9]{2}[0-7](?:X0|X9)", ComponentType.CAPACITOR,
                    "https://www.vishay.com/docs/40002/293d.pdf"),
            part("^592D[0-9]{2}[0-7](?:X0|X9)", ComponentType.CAPACITOR,
                    "https://www.vishay.com/docs/40004/592d.pdf"),
            // TDK C series MLCC: C + metric size + temperature characteristic + voltage code: C1608X7R1H104K080AA,
            // C3216X7R1E106K160AB. The Cree LED C503B-RAN-... has no such size and is claimed below.
            part("^C(?:1005|1608|2012|3216|3225|4532|5750)(?:CH|C0G|JB|X5R|X6S|X7R|X7S|X7T|X8R|JF|Y5V)"
                            + "(?:0G|0J|1A|1C|1E|1V|1H|2A|2D|2E|2J|3A|3D|3F|2V|2W)",
                    ComponentType.CAPACITOR_CERAMIC_TDK, "https://www.farnell.com/datasheets/3184272.pdf"),
            // AVX MLCC: size, voltage code, dielectric code, capacitance code, tolerance, then the 4 fixed codes:
            // 0603YC104KAT2A, 0805ZC106KAT2A
            part("^(?:0101|0201|0402|0603|0805|1206|1210|1812|1825|2220)[46ZY3D5127FEV9X8][ACDFGUWZ]"
                            + "[0-9R]{3}[BCDFGJKM][A4][T7UZX1][24U][AKHJ1]",
                    ComponentType.CAPACITOR_CERAMIC_AVX, "https://www.farnell.com/datasheets/2118263.pdf"),
            // Nichicon UWT (chip type) and UHE (radial): series, voltage code, capacitance code, tolerance K/M:
            // UWT1V101MCL1GS, UHE1V101MPD
            part("^UWT(?:0E|0G|0L|0J|1A|1C|1D|1E|1V|1H|1J|1K|2A|2Q|2B|2C|2Z|2D|2P|2E|2F|2V|2G|W6|2W|2H|2L|2X)"
                            + "[0-9]{3}[KM]",
                    ComponentType.CAPACITOR_ELECTROLYTIC_NICHICON,
                    "https://www.nichicon.com/getmedia/a7a75426-cecc-4dfa-8e50-a9e2541da7cb/e-chip.pdf"),
            part("^UHE(?:0E|0G|0L|0J|1A|1C|1D|1E|1V|1H|1J|1K|2A|2Q|2B|2C|2Z|2D|2P|2E|2F|2V|2G|W6|2W|2H|2L|2X)"
                            + "[0-9]{3}[KM]",
                    ComponentType.CAPACITOR_ELECTROLYTIC_NICHICON,
                    "https://sy-dep-epc-lpc.web.cern.ch/components/datasheets/epc-lpc%20(converters)/UHE-Aluminium-Capacitor_Nichicon.pdf"),
            // Chemi-con EMVE (MVE series, SMD): EMVE160ARA101MF55G
            part("^EMVE(?:[0-9]{3}|[0-9]R[0-9])[AGJ](?:RA|TR)[0-9]{3}M", ComponentType.CAPACITOR,
                    "https://www.chemi-con.co.jp/products/relatedfiles/capacitor/catalog/al-pns_all-e.pdf"),
            // Rubycon ZLH (voltage, ZLH, microfarads, M): 16ZLH100MEFC5X11
            part("^(?:6\\.3|10|16|25|35|50|63|80|100)ZLH[0-9]+M", ComponentType.CAPACITOR,
                    "https://sy-dep-epc-lpc.web.cern.ch/components/datasheets/epc-lpc%20(converters)/ZLH-Aluminium-Capacitor_Rubycon.pdf"),
            // --- LEDs ---
            // Kingbright WP7113 (5 mm T-1 3/4) and WP710A10 (WP710A10 family sheet): WP7113SRD/D, WP710A10SRD/D
            part("^WP7113[A-Z]", ComponentType.LED_STANDARD_KINGBRIGHT,
                    "https://www.kingbrightusa.com/images/catalog/SPEC/WP7113SRD-D.pdf"),
            part("^WP710A10[A-Z]", ComponentType.LED_STANDARD_KINGBRIGHT,
                    "https://www.kingbrightusa.com/images/catalog/SPEC/WP710A10SRD-D.pdf"),
            // Kingbright APT chip LEDs (size, colour code): APT2012SURCK, APT1608SYCK
            part("^APT(?:1608|2012|3216)[A-Z]", ComponentType.LED_SMD_KINGBRIGHT,
                    "https://www.kingbrightusa.com/images/catalog/SPEC/APT2012SURCK.pdf"),
            // Broadcom/Avago HLMP lamps: HLMP-1700, HLMP-4700, HLMP-K150
            part("^HLMP-[A-Z0-9]{4}", ComponentType.LED,
                    "https://www.broadcom.com/pages/en/leds/standard_brightness_through_hole_lamps/3mm_yellow/hlmp-1719/"),
            // Broadcom HSMx-C170 chip LEDs (AV02-0551EN; HSMS-2820 style Schottky diodes have a digit after the dash)
            part("^HSM[ACDEGHMNSY]-[A-Z][0-9]{3}", ComponentType.LED,
                    "https://docs.broadcom.com/doc/AV02-0551EN"),
            // Broadcom HSMx-A10x PLCC-2 indicator LEDs, part numbering system of AV02-0198EN: HSMC-A100-Q00J1
            part("^HSM[A-Z]-A10[01]-[G-X][02-9][0-9A-Z]J[12]$", ComponentType.LED,
                    "https://docs.broadcom.com/doc/HSMx-A10x-xxxxx-PLCC-2-SMT-LED-Indicator-DS"),
            // Broadcom ASMT-UxB4 PLCC-2 indicator LEDs, part numbering system of DS101: ASMT-URB4-YU802
            part("^ASMT-U[RAH]B4-Y[U-Z][0-9][0-9A-Z]2$", ComponentType.LED,
                    "https://docs.broadcom.com/doc/ASMT-UxB4-Yxxxx-DS"),
            // Cree XLamp XP-E2, XP-G3 and XM-L2 order codes (Bin and Order Code Formats of CLD-DS56, CLD-DS139, CLD-DS61)
            part("^XPEB[A-Z]{2}-[A-Z0-9]{2}-[0-9A-Z]{4}-[0-9A-Z]{5}$", ComponentType.LED,
                    "https://downloads.cree-led.com/files/ds/x/XLamp-XPE2.pdf"),
            part("^XPGD[A-Z]{2}-[A-Z0-9]{2}-[0-9A-Z]{4}-[0-9A-Z]{5}$", ComponentType.LED,
                    "https://downloads.cree-led.com/files/ds/x/XLamp-XPG3.pdf"),
            part("^XMLB[A-Z]{2}-[A-Z0-9]{2}-[0-9A-Z]{4}-[0-9A-Z]{9}$", ComponentType.LED,
                    "https://downloads.cree-led.com/files/ds/x/XLamp-XML2.pdf"),
            // Vishay VLMx SMD LEDs (colour letter, 4 digits): VLMS3100, VLMB1300
            part("^VLM[A-Z][0-9]{4}", ComponentType.LED, "https://www.vishay.com/docs/81709/vlma3100.pdf"),
            // Vishay TLC 5 mm and TLH 3 mm lamps (colour letter, 4 digits): TLCR5800, TLHR5400
            part("^TLC[A-Z][0-9]{4}", ComponentType.LED, "https://www.vishay.com/en/product/83178/"),
            part("^TLH[A-Z][0-9]{4}", ComponentType.LED, "https://www.farnell.com/datasheets/2049542.pdf"),
            // Osram Mini TOPLED LG M676 / LP M676: LG M676-N2Q1-24, LP M676-K2M1-25
            part("^L[GP] ?M676", ComponentType.LED_SMD_OSRAM,
                    "https://mm.digikey.com/Volume0/opasdata/d220001/medias/docus/694/LP_M676_v1.5_7-15-19.pdf"),
            // Lite-On LTST SMD LEDs: LTST-C150KGKT, LTST-S270KGKT
            part("^LTST-[A-Z]?[0-9]{3}", ComponentType.LED_SMD_LITEON,
                    "https://optoelectronics.liteon.com/upload/download/DS22-2000-223/LTST-C150KGKT.pdf"),
            // Everlight 19-217 SMD chip LEDs: 19-217/GHC-YR1S2/3T
            part("^19-217/", ComponentType.LED,
                    "https://www.mouser.com/datasheet/2/143/19-217-GHC-YR1S2-3T-1663276.pdf"),
            // ROHM SML-D12 mini-mold chip LEDs: SML-D12U1WT86, SML-D12Y1WT86
            part("^SML-D12[A-Z0-9]", ComponentType.LED_ROHM,
                    "https://fscdn.rohm.com/en/products/databook/datasheet/opto/led/chip_mono/sml-d12y1wt86-e.pdf"),
            // Cree C503B 5 mm round LEDs, order code table of the C503B-RxS/RxN/AxS/AxN document: C503B-RAN-CZ0Z0AA1,
            // C503B-ACS-CX0Z0251. The C503C is the same 5 mm C503 name family; no C503C document was read, it is
            // claimed only so that it is not typed as a TDK capacitor (it is typed LED, nothing about it is decoded).
            part("^C503[BC]-[A-Z]{3}", ComponentType.LED,
                    "https://mm.digikey.com/Volume0/opasdata/d220001/medias/docus/4176/C503B-RxS_RxN_AxS_AxN_2011.pdf"),
            // --- sensors (S18): families the decoder reads, typed when the detector gave them no type ---
            // TI LM35 orderable names with a "/" suffix (/NOPB, /LFT1, /LFT4); the graded names without one
            // (LM35AH, LM35CAZ, ...) are typed by the TI handler, the grade-less ones are claimed by the next rule
            part("^LM35(?:CA|A|C|D)?(?:H|Z|T|MX)/(?:NOPB|LFT1|LFT4)$", ComponentType.TEMPERATURE_SENSOR_TI,
                    "https://www.ti.com/lit/ds/symlink/lm35.pdf"),
            // TI LM35 orderable table (SNIS159H), grade-less rows without a suffix: LM35H, LM35Z, LM35T, LM35MX
            // (the graded rows are typed by the TI handler: detector TEMPERATURE_SENSOR_TI, lookup TEMPERATURE_SENSOR)
            new Rule("^LM35(?:H|Z|T|MX)$", ComponentType.TEMPERATURE_SENSOR_TI, ComponentType.TEMPERATURE_SENSOR, false,
                    "https://www.ti.com/lit/ds/symlink/lm35.pdf"),
            // TI LM75B orderable table: LM75BIM-3/NOPB, LM75BIMMX-5/NOPB
            part("^LM75BI(?:MM|M)X?-[35](?:/NOPB)?$", ComponentType.TEMPERATURE_SENSOR_TI,
                    "https://www.ti.com/lit/ds/symlink/lm75b.pdf"),
            // Maxim DS18B20 ordering information: +, /T&R, +T&R, -SL/T&R, -SL+T&R after DS18B20, DS18B20U, DS18B20Z
            part("^DS18B20[UZ]?(?:\\+|/T&R|\\+T&R|-SL/T&R|-SL\\+T&R)$", ComponentType.TEMPERATURE_SENSOR_MAXIM,
                    "https://cdn-shop.adafruit.com/datasheets/DS18B20.pdf"),
            // ST LIS3DH device summary: order code LIS3DHTR
            part("^LIS3DH(?:TR)?$", ComponentType.ACCELEROMETER, "https://www.st.com/resource/en/datasheet/lis3dh.pdf"),
            // Analog Devices TMP36 Ordering Guide (TMP35/TMP36/TMP37 Rev. F): TMP36FS, TMP36GRT-REEL7, TMP36GT9Z, ...
            part("^TMP36(?:FSZ?(?:-REEL)?|GRTZ?-REEL7|GSZ?(?:-REEL7|-REEL)?|GT9Z?)$", ComponentType.TEMPERATURE_SENSOR_AD,
                    "https://cdn.sparkfun.com/datasheets/Sensors/Temp/TMP35_36_37.pdf"),
            // InvenSense MPU-6000/MPU-6050 Product Specification PS-MPU-6000A-00 Rev. 3.4: the two device names
            part("^MPU-60[05]0$", ComponentType.ACCELEROMETER,
                    "https://components101.com/sites/default/files/component_datasheet/MPU6050-DataSheet.pdf"),
            // The unhyphenated spelling (MPU6050, MPU6000) is not a name the document prints and the decoder does not
            // read it; it is claimed with no type so that no handler guesses one (the capacitor handler did)
            new Rule("^MPU60[05]0$", null, null, false,
                    "https://components101.com/sites/default/files/component_datasheet/MPU6050-DataSheet.pdf"),
            // --- connectors (S19) ---
            // JST XH, PH, SH, GH and ZH series pages: part number tables by circuit count
            // (https://www.jst-mfg.com/product/detail_e.php?series=277 XH, 199 PH, 231 SH, 105 GH, 287 ZH)
            // An optional trailing "(LF)(SN)" is the form of the names the review reproduced (B4B-XH-A(LF)(SN)); the
            // JST pages could not be read when this was written, so the suffix is typed, not decoded.
            part("^(?:XHP-\\d{1,2}|PHR-\\d{1,2}|ZHR-\\d{1,2}|SHR-\\d{2}V-S(?:-B)?|GHR-\\d{2}V-S"
                            + "|B\\d{1,2}B-(?:XH-(?:A|2|AM)|PH-(?:K-S|SM4-TB)|ZR(?:-3\\.4|-SM4-TF)?)"
                            + "|S\\d{1,2}B-(?:XH-(?:A|A-1)|PH-(?:K-S|SM4-TB)|ZR(?:-3\\.4|-SM2-TF|-SM4A-TF)?)"
                            + "|BM\\d{2}B-(?:SRSS-TB|GHS-TBT)|SM\\d{2}B-(?:SRSS-TB|GHS-TB))(?:\\(LF\\)\\(SN\\))?$",
                    ComponentType.CONNECTOR_JST, "https://www.jst-mfg.com/product/detail_e.php?series=277"),
            // Harwin M20-999 technical drawing / datasheet: M20-999 + positions + size/finish
            part("^M20-999\\d{4}$", ComponentType.CONNECTOR_HARWIN,
                    "https://content.harwin.com/asset/640f59f4-1860-40fe-82ef-f2a104ffa7d8/DRG-00479-Technical-Drawing-Datasheet-M20-999-pdf.pdf"),
            // --- logic with a vendor prefix ---
            // TI: SN74/SN54 + optional family + function digits (SN7404N, SN74LS04N, SN74HC00DR, SN74LVC1G08DBVR)
            logic("^SN(?:74|54)(?:" + TI_LOGIC_FAMILIES + ")?[0-9]",
                    "https://www.ti.com/lit/ml/slyb236/slyb236.pdf"),
            // TI CD74HC / CD74HCT / CD74AC high-speed CMOS: CD74HC00E, CD74HCT4051M96, CD74AC00M96
            logic("^CD74(?:HCT|HC|AC)[0-9]",
                    "https://www.ti.com/lit/ds/symlink/cd74hc00.pdf"),
            // onsemi MC74 families HC, HCT, AC, ACT, LCX, VHC, VHCT: MC74HC00ADR2G, MC74LCX245DTR2G, MC74VHC00DTR2G
            logic("^MC74(?:HCT|HC|ACT|AC|LCX|VHCT|VHC)[0-9]",
                    "https://www.onsemi.com/pdf/datasheet/mc74hc00a-d.pdf"),
            // ST M74HC high-speed CMOS: M74HC08RM13TR, M74HC08TTR
            logic("^M74HC[0-9]",
                    "https://www.st.com/resource/en/datasheet/m74hc08.pdf")
    );

    private PartFamilyTypes() {
    }

    /** The rule that claims this part number, or null. */
    public static Rule ruleFor(String mpn) {
        if (mpn == null || mpn.isEmpty()) {
            return null;
        }
        String upper = mpn.trim().toUpperCase(java.util.Locale.ROOT);
        for (Rule rule : RULES) {
            if (rule.pattern.matcher(upper).find()) {
                return rule;
            }
        }
        return null;
    }

    /** The type {@code ComponentTypeDetector.determineComponentType} answers for a claimed part, or null. */
    public static ComponentType detectorTypeOf(String mpn) {
        Rule rule = ruleFor(mpn);
        return rule == null ? null : rule.detectorType;
    }

    /** The type {@code MPNUtils.getComponentType} answers for a claimed part, or null. */
    public static ComponentType lookupTypeOf(String mpn) {
        Rule rule = ruleFor(mpn);
        return rule == null ? null : rule.lookupType;
    }

    static List<Rule> rules() {
        return RULES;
    }
}
