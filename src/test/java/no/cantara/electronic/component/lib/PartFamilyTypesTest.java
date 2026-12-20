package no.cantara.electronic.component.lib;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Types of the part families of {@link PartFamilyTypes}. The expected type of each part comes from the document the
 * family rule cites (the part numbers are orderable names printed in those documents). Before the table, the detector
 * answered null for these parts, so {@code MPNUtils.calculateSimilarity} answered 0.0 whatever the calculator would say.
 */
class PartFamilyTypesTest {

    private static void detector(ComponentType expected, String... mpns) {
        for (String mpn : mpns) {
            assertEquals(expected, ComponentTypeDetector.determineComponentType(mpn), mpn);
        }
    }

    private static void lookup(ComponentType expected, String... mpns) {
        for (String mpn : mpns) {
            assertEquals(expected, MPNUtils.getComponentType(mpn), mpn);
        }
    }

    @Test
    void tiLinearRegulators() {
        String[] parts = {"LM340T-5.0", "LM340K-5.0", "LM340MPX-5.0", "LM1117MPX-3.3", "LM1117-ADJ", "LM1117DT-3.3/NOPB",
                "LM1117IMPX-ADJ", "LM2940T-5.0", "LM2940CS-12/NOPB", "LM2940IMPX-5.0", "LM2937ET-5.0/NOPB",
                "LM2937ESX-12/NOPB", "LM337T", "LM337IMP/NOPB", "LM337KCSE3", "LM237KCSE3", "LM137H"};
        detector(ComponentType.VOLTAGE_REGULATOR_LINEAR_TI, parts);
        lookup(ComponentType.VOLTAGE_REGULATOR_LINEAR_TI, parts);
    }

    @Test
    void lm337IsNotAnOpAmp() {
        assertNotEquals(ComponentType.OPAMP_TI, ComponentTypeDetector.determineComponentType("LM337T"));
        assertFalse(MPNUtils.matchesType("LM337T", ComponentType.OPAMP_TI));
        assertFalse(MPNUtils.matchesType("LM1117-3.3", ComponentType.OPAMP_TI));
    }

    @Test
    void lm2596IsASwitchingRegulator() {
        detector(ComponentType.VOLTAGE_REGULATOR_SWITCHING_TI, "LM2596S-5.0", "LM2596T-ADJ", "LM2596SX-12/NOPB");
        lookup(ComponentType.VOLTAGE_REGULATOR_SWITCHING_TI, "LM2596S-5.0");
    }

    @Test
    void otherVendorLinearRegulators() {
        detector(ComponentType.VOLTAGE_REGULATOR, "AMS1117-3.3", "AMS1117CD-3.3", "AMS1117");
        detector(ComponentType.VOLTAGE_REGULATOR_LINEAR_ST, "LD1117S33TR", "LD1117V33", "LD1117DT33CTR");
        lookup(ComponentType.VOLTAGE_REGULATOR, "AMS1117-3.3");
        lookup(ComponentType.VOLTAGE_REGULATOR_LINEAR_ST, "LD1117S33TR", "LD1117V33");
    }

    @Test
    void opAmps() {
        detector(ComponentType.OPAMP_TI, "LMV321IDBVR", "LMV324IDR", "LMV358IDR", "LMV324AIDR", "LMV358");
        detector(ComponentType.OPAMP, "MCP6001-I/OT", "MCP6001T-I/OT", "MCP6002-I/SN", "MCP6004-I/P", "MCP6004T-I/ST");
        lookup(ComponentType.OPAMP_TI, "LMV321IDBVR", "LMV358IDR");
        lookup(ComponentType.OPAMP, "MCP6002-I/SN");
    }

    @Test
    void vendorPrefixedLogic() {
        String[] parts = {"SN74HC00N", "SN74LS00N", "SN54LS00J", "SN7404N", "SN74AHC1G00DBVR", "SN74LVC1G08DBVR",
                "SN74ALS00AN", "SN74S04N", "SN74HCT04DR", "MC74HC00AN", "MC74HC595ADR2G", "MC74LCX245DTR2G",
                "MC74VHC00DTR2G", "MC74ACT00DG", "CD74HC00E", "CD74HCT4051M96", "CD74AC00M96", "M74HC08TTR"};
        // determineComponentType answers IC for every logic family (its 74-series policy), getComponentType LOGIC_IC
        detector(ComponentType.IC, parts);
        lookup(ComponentType.LOGIC_IC, parts);
    }

    @Test
    void sameFamilyPairsAreNoLongerZero() {
        // pairs of the development set; the answer of the calculator is not asserted, only that it ran
        String[][] pairs = {{"LM1117MP-3.3/NOPB", "LM1117MPX-3.3/NOPB"}, {"LM2940CS-5.0/NOPB", "LM2940CSX-5.0/NOPB"},
                {"LM2937ES-5.0/NOPB", "LM2937ESX-5.0/NOPB"}, {"AMS1117-3.3", "AMS1117-5.0"},
                {"LM337KCSE3", "LM237KCSE3"}, {"SN74HC04DR", "SN74HC04DRG4"}, {"MC74HC04ADG", "MC74HC04ADR2G"},
                {"CD74HC4051E", "CD74HC4051M96"}, {"MCP6002-I/SN", "MCP6002T-I/SN"}, {"LMV321IDBVR", "LMV321IDBVT"}};
        for (String[] p : pairs) {
            assertNotNull(ComponentTypeDetector.determineComponentType(p[0]), p[0]);
            assertNotNull(ComponentTypeDetector.determineComponentType(p[1]), p[1]);
        }
        assertTrue(MPNUtils.calculateSimilarity("MC74HC04ADG", "MC74HC04ADR2G") > 0.0);
        assertTrue(MPNUtils.calculateSimilarity("LMV321IDBVR", "LMV321IDBVT") > 0.0);
        assertTrue(MPNUtils.calculateSimilarity("MCP6002-I/SN", "MCP6002T-I/SN") > 0.0);
        assertTrue(MPNUtils.calculateSimilarity("LM1117MP-3.3/NOPB", "LM1117MPX-3.3/NOPB") > 0.0);
    }

    @Test
    void guardsStayAsToday() {
        // not claimed: other parts with a similar start
        assertNull(PartFamilyTypes.ruleFor("LM339N"));
        assertNull(PartFamilyTypes.ruleFor("LM393DR"));
        assertNull(PartFamilyTypes.ruleFor("LM358N"));
        assertNull(PartFamilyTypes.ruleFor("LM317T"));
        assertNull(PartFamilyTypes.ruleFor("LM3400"));
        assertNull(PartFamilyTypes.ruleFor("LM11170"));
        assertNull(PartFamilyTypes.ruleFor("LM29400"));
        assertNull(PartFamilyTypes.ruleFor("LM3370"));
        assertNull(PartFamilyTypes.ruleFor("LMV331IDBVR"));
        assertNull(PartFamilyTypes.ruleFor("LMV3210"));
        assertNull(PartFamilyTypes.ruleFor("MCP6003"));
        assertNull(PartFamilyTypes.ruleFor("MCP60010"));
        assertNull(PartFamilyTypes.ruleFor("TL431"));
        assertNull(PartFamilyTypes.ruleFor("BD139"));
        assertNull(PartFamilyTypes.ruleFor("BD140"));
        assertNull(PartFamilyTypes.ruleFor("2N3904"));
        assertNull(PartFamilyTypes.ruleFor("BC547"));
        assertNull(PartFamilyTypes.ruleFor("SN75176"));
        assertNull(PartFamilyTypes.ruleFor("SN74"));
        assertNull(PartFamilyTypes.ruleFor("SN74XX00"));
        assertNull(PartFamilyTypes.ruleFor("MC7805"));
        assertNull(PartFamilyTypes.ruleFor("MC74"));
        assertNull(PartFamilyTypes.ruleFor("MC1458"));
        assertNull(PartFamilyTypes.ruleFor("CD74"));
        assertNull(PartFamilyTypes.ruleFor("CD4001BE"));
        assertNull(PartFamilyTypes.ruleFor("74HC00"));
        assertNull(PartFamilyTypes.ruleFor(""));
        assertNull(PartFamilyTypes.ruleFor(null));
        // the types answered today stay
        assertEquals(ComponentType.VOLTAGE_REGULATOR_LINEAR_TI, ComponentTypeDetector.determineComponentType("LM317T"));
        assertEquals(ComponentType.VOLTAGE_REGULATOR_LINEAR_TI, ComponentTypeDetector.determineComponentType("L7805CV".replace("L", "LM")));
        assertEquals(ComponentType.OPAMP_TI, ComponentTypeDetector.determineComponentType("LM339N"));
        assertEquals(ComponentType.OPAMP_TI, ComponentTypeDetector.determineComponentType("LM393DR"));
        assertEquals(ComponentType.OPAMP_TI, ComponentTypeDetector.determineComponentType("LM358N"));
        assertEquals(ComponentType.VOLTAGE_REGULATOR_LINEAR_TI, ComponentTypeDetector.determineComponentType("TL431"));
        assertEquals(ComponentType.TRANSISTOR_VISHAY, ComponentTypeDetector.determineComponentType("2N3904"));
        assertEquals(ComponentType.TRANSISTOR_VISHAY, ComponentTypeDetector.determineComponentType("BC547"));
        assertEquals(ComponentType.IC, ComponentTypeDetector.determineComponentType("74HC00"));
    }

    @Test
    void bd139AndBd140AreNotChangedByTheTable() {
        // BD139/BD140 are claimed as ROHM voltage regulators by the ROHM handler today (wrong, outside this change);
        // the table must neither add to nor remove from that
        assertEquals(ComponentType.VOLTAGE_REGULATOR_ROHM, ComponentTypeDetector.determineComponentType("BD139"));
        assertEquals(ComponentType.VOLTAGE_REGULATOR_ROHM, ComponentTypeDetector.determineComponentType("BD140"));
    }

    @Test
    void everyRuleCitesADocument() {
        for (PartFamilyTypes.Rule rule : PartFamilyTypes.rules()) {
            assertTrue(rule.source().startsWith("https://") || rule.source().startsWith("http://"), rule.source());
        }
    }

    @Test
    void noPartIsClaimedByTwoRules() {
        String[] parts = {"LM340T-5.0", "LM1117-3.3", "LM2940T-5.0", "LM2937ET-5.0", "LM337T", "LM2596S-5.0", "AMS1117-3.3",
                "LD1117V33", "LMV321IDBVR", "MCP6001-I/OT", "SN74HC00N", "CD74HC00E", "MC74HC00AN", "M74HC08TTR", "SN7404N"};
        for (String part : parts) {
            int claims = 0;
            for (PartFamilyTypes.Rule rule : PartFamilyTypes.rules()) {
                if (rule.pattern.matcher(part).find()) {
                    claims++;
                }
            }
            assertEquals(1, claims, part);
        }
    }
}
