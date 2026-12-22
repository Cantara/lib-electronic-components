package no.cantara.electronic.component.lib;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Manufacturer attributions that are read from a published numbering or ordering document, and prefixes that
 * {@link ComponentManufacturer#fromMPN} attributes wrongly. {@link MPNUtils#getManufacturer} consults them before the prefix
 * guess. {@code fromMPN} itself is unchanged: it selects the decoding family, which type detection and similarity depend on
 * (answering UNKNOWN there sent 1N4001 to 1N4002 from 0.9 to 0.0).
 *
 * <p>{@link #POSITIVE} claims a manufacturer for a number whose structure the manufacturer's own document defines.
 * Each rule names the document and the field breakdown it was read from, and is anchored on the whole documented
 * structure, not on a bare prefix (a bare {@code SI} also starts Silicon Labs numbers).</p>
 *
 * <p>{@link #UNATTRIBUTED} claims nothing. It lists number shapes where the prefix guess was measured to be wrong
 * (third-party library listings name another maker) or the shape is shared by several makers; the answer there is
 * {@link ComponentManufacturer#UNKNOWN}. Every entry says what it was checked against.</p>
 *
 * <p>All patterns run on the normalised MPN (upper case, punctuation removed): {@code -T1-GE3} is {@code T1GE3}.</p>
 */
public final class ManufacturerNumberingRules {

    private record Positive(Pattern pattern, ComponentManufacturer manufacturer, String source) { }

    private record Unattributed(Pattern pattern, String reason) { }

    private static Positive positive(String regex, ComponentManufacturer manufacturer, String source) {
        return new Positive(Pattern.compile(regex), manufacturer, source);
    }

    private static Unattributed unattributed(String regex, String reason) {
        return new Unattributed(Pattern.compile(regex), reason);
    }

    private static final List<Positive> POSITIVE = List.of(
            positive("^S[A-Z]{1,2}[0-9]{3,5}[A-Z0-9]{0,6}T[0-9](E3|GE3|BE3)$", ComponentManufacturer.VISHAY,
                    "Vishay Siliconix 'Low Voltage MOSFET Ordering Information', document 78217 "
                            + "(https://www.vishay.com/docs/78217/lvmorderinginformation.pdf): the ordering part number is "
                            + "the datasheet part number plus -T1-E3, -T1-GE3 or -T1-BE3 (example Si2301BDS-T1-GE3). Anchored "
                            + "on that suffix: a bare Si prefix is also used by Silicon Labs (Si5351)."),
            positive("^ILD2(05|06|07|11|13)T?$", ComponentManufacturer.VISHAY,
                    "Vishay ILD205T/ILD206T/ILD207T/ILD211T/ILD213T datasheet, document 83647 "
                            + "(https://www.vishay.com/docs/83647/ild205t.pdf): ordering table, and 'to order surface mount "
                            + "ILD2XX optocoupler on tape and reel, add a suffix T'."),
            positive("^NTCS0402E3[0-9]{3}[JHGF](MT|HT|XT|L1T|LT)$", ComponentManufacturer.VISHAY,
                    "Vishay NTCS0402E3 thermistors, document 29003 (https://www.vishay.com/docs/29003/ntcs0402e3t.pdf): "
                            + "NTCS0402E3103*L1T, tolerance letter J/H/G/F, packaging MT/HT/XT/L1T/LT. A bare NTC prefix is "
                            + "used by other makers."),
            positive("^SFH[0-9]{3,4}", ComponentManufacturer.OSRAM,
                    "Osram SFH 203 FA datasheet v1.5, 2020-03-30 (https://static.chipdip.ru/lib/287/DOC011287313.pdf): "
                            + "ordering table 'SFH 203 FA ... Q62702P0956', published by OSRAM Opto Semiconductors GmbH."),
            positive("^LD1117", ComponentManufacturer.ST,
                    "ST LD1117 datasheet, table 'Order codes' (https://www.st.com/resource/en/datasheet/ld1117.pdf): "
                            + "LD1117S33TR, LD1117D33TR, LD1117DT33TR, LD1117V33, LD1117S50TR. AMS1117, LM1117 and NCP1117 "
                            + "are other makers' numbers and do not match."),
            positive("^LSM303C(TR)?$", ComponentManufacturer.ST,
                    "ST LSM303C datasheet, order codes: LSM303C (tray) and LSM303CTR (tape and reel)."),
            positive("^SIT[0-9]{4}[A-Z]{2}[A-Z0-9]{2}[A-Z0-9]{3}[0-9]{4,}[A-Z]?$", ComponentManufacturer.SITIME,
                    "SiTime SiT1533 datasheet rev 1.4 (https://www.sitime.com/datasheet/SiT1533): SiT1533AI-H4-DCC-32.768E, "
                            + "LVCMOS output coding always DCC. Silicon Labs uses Si5xx, which does not match."),
            positive("^AT25(DF|SF|XE|SL|QL)[0-9]", ComponentManufacturer.RENESAS,
                    "Renesas product page for AT25DF321A-SH-B (https://www.renesas.com/en/products/at25df321a/part-details/"
                            + "at25df321a-sh-b): brand Renesas Electronics Corporation, Adesto lineage. A bare AT25 prefix is "
                            + "also used by Microchip/Atmel EEPROMs (AT25640B) and does not match."),
            positive("^A(13|39|49)[0-9]{2}[A-Z]{2,8}T$", ComponentManufacturer.ALLEGRO,
                    "Allegro datasheets: A1324 (https://www.allegromicro.com/-/media/files/datasheets/a1324-5-6-datasheet.pdf) "
                            + "'A1324LUA-T', A4988 'A4988SETTR-T' (lead (Pb) free suffix -T), A3967 'A3967SLBTR-T'. Anchored on "
                            + "the documented families A13xx, A39xx, A49xx with the package letters and the -T suffix."),
            positive("^(LP2985|LP5907|TCA9548A|TPD2E001|ADS1115)", ComponentManufacturer.TI,
                    "TI datasheet order tables: LP2985 section 8.1.1 'Device Nomenclature' (https://www.ti.com/lit/ds/symlink/"
                            + "lp2985.pdf), LP5907MFX-1.2/NOPB, TCA9548APWR, TPD2E001DRLR, ADS1115IDGST. Listed by family; the "
                            + "package and reel suffixes are not used."),
            positive("^C(0402|0603|0805|1206|1210|1805|1808|1812|1825|2220|2225)C[0-9]{3}[JKM][0-9A]RA[A-Z]", ComponentManufacturer.KEMET,
                    "KEMET C1002_X7R 'SMD MLCCs X7R, 6.3-250 VDC' (https://content.kemet.com/datasheets/KEM_C1002_X7R_SMD.pdf): "
                            + "C 1206 C 106 M 4 R A C TU = case size (EIA), series C, capacitance code, tolerance J/K/M, voltage "
                            + "code, dielectric R (X7R), failure rate A, termination C, packaging. TDK uses metric sizes and a "
                            + "dielectric block (C1608C0G1H101J080AA) and does not match. X7R only: other dielectrics are not read."),
            positive("^S(XH|VH|PH|EH|ZH)[0-9]{2,3}TP[0-9]{2}[A-Z]?$", ComponentManufacturer.JST,
                    "JST XH/VH/PH/EH/ZH connector catalogs (https://www.jst-mfg.com/product/pdf/eng/eXH.pdf, eVH.pdf, ePH.pdf, "
                            + "eEH.pdf, eZH.pdf): contacts SXH-001T-P0.6, SVH-21T-P1.1, SPH-002T-P0.5, SEH-001T-P0.6, SZH-002T-P0.5. "
                            + "Contacts only: housing names such as XHP are also Cree LED numbers and are not claimed."),
            positive("^PEC11R[124][0-3](15|20|25|30)[FK][SN](0012|0018|0024)$", ComponentManufacturer.BOURNS,
                    "Bourns PEC11R datasheet 'How To Order': PEC11R-4215F-S0024 = terminal configuration 1/2/4, detent 0-3, "
                            + "shaft length 15/20/25/30, shaft style F/K, switch S/N, resolution 0012/0018/0024."));

    private static final List<Unattributed> UNATTRIBUTED = List.of(
            unattributed("^C[0-9]{4}(X5R|X7R|X7S|X8R|X6S|X5S|X8L|C0G|NP0|CH|JB)",
                    "A dielectric block straight after a four-digit size (C1005X5R0J475K050BC, C1608C0G1H101J080AA) is the "
                            + "TDK style with metric sizes. KEMET's documented structure (C1002 X7R datasheet: case size, series "
                            + "letter C, three-digit capacitance code) has no dielectric block there, yet the old prefix guess "
                            + "(C plus four digits) named KEMET. The TDK datasheet timed out and was not read, so no maker is claimed."),
            unattributed("^CC(0201|0402|0603|0805|1206|1210|1812)[A-Z]",
                    "Yageo-group MLCC numbers are 'CC' plus the EIA case size (CC0402JRNPO9BN100). The TI wireless family "
                            + "pattern CCnnnn matched them and named TI (29 parts in open parts libraries). The Yageo datasheet "
                            + "was not read, so no manufacturer is claimed."),
            unattributed("^MCP[0-9]",
                    "MCP6001, MCP1402, MCP2221A and similar are listed as Microchip by Digi-Key's and CPL's public part "
                            + "libraries; the prefix guess named ON Semi (its MC family). Microchip's product identification "
                            + "document returned 403 and was not read, so no manufacturer is claimed."),
            unattributed("^SM[BC]J[0-9]",
                    "DO-214 TVS series (Littelfuse SMBJ/SMCJ and others); the prefix guess named JST (SM04B... connectors)."),
            unattributed("^(?!61[0-9]{8}$|62[0-9]{8}$|(43|53|55)[0-9]{4}$)[0-9]{6,}$",
                    "Purely numeric part numbers (digits only once punctuation is removed) are used by several connector makers (Molex 0015912120, TE 1744057-2, "
                            + "Amphenol ICC 12401610E4#2A); the prefix guess named Jinling, AVX or Molex."),
            unattributed("^(BAT|BAS|BAV)[0-9]",
                    "Pro Electron numbers sold by several makers; the old default named Vishay."));

    private ManufacturerNumberingRules() {
    }

    /** The manufacturer a published numbering document claims for this number, if any. */
    public static Optional<ComponentManufacturer> positiveFor(String normalisedMpn) {
        if (normalisedMpn != null) {
            for (Positive rule : POSITIVE) {
                if (rule.pattern().matcher(normalisedMpn).find()) {
                    return Optional.of(rule.manufacturer());
                }
            }
        }
        return Optional.empty();
    }

    /** True when no manufacturer may be named for this number shape. */
    public static boolean isUnattributed(String normalisedMpn) {
        if (normalisedMpn != null) {
            for (Unattributed rule : UNATTRIBUTED) {
                if (rule.pattern().matcher(normalisedMpn).find()) {
                    return true;
                }
            }
        }
        return false;
    }

    /** The document or reason behind the rule that answers this number, or empty text (used by tests and reports). */
    public static String sourceFor(String normalisedMpn) {
        if (normalisedMpn != null) {
            for (Positive rule : POSITIVE) {
                if (rule.pattern().matcher(normalisedMpn).find()) {
                    return rule.source();
                }
            }
            for (Unattributed rule : UNATTRIBUTED) {
                if (rule.pattern().matcher(normalisedMpn).find()) {
                    return rule.reason();
                }
            }
        }
        return "";
    }
}
