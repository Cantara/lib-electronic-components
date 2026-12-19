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
        String upper = mpn.trim().toUpperCase();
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
