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
        // LM339 (quad) and LM393 (dual) are comparators, not op-amps (TI SLCS006 https://www.ti.com/lit/ds/symlink/lm339.pdf,
        // SLCS005 https://www.ti.com/lit/ds/symlink/lm393.pdf). ComponentType has no COMPARATOR (nor a generic
        // analog-IC type for TI other than OPAMP_TI), and inventing one is out of scope, so the existing answer
        // is pinned as "nearest existing TI analog family", not as a claim that they are op-amps.
        assertEquals(ComponentType.OPAMP_TI, ComponentTypeDetector.determineComponentType("LM339N"));
        assertEquals(ComponentType.OPAMP_TI, ComponentTypeDetector.determineComponentType("LM393DR"));
        assertEquals(ComponentType.OPAMP_TI, ComponentTypeDetector.determineComponentType("LM358N"));
        assertEquals(ComponentType.VOLTAGE_REGULATOR_LINEAR_TI, ComponentTypeDetector.determineComponentType("TL431"));
        assertEquals(ComponentType.TRANSISTOR_VISHAY, ComponentTypeDetector.determineComponentType("2N3904"));
        assertEquals(ComponentType.TRANSISTOR_VISHAY, ComponentTypeDetector.determineComponentType("BC547"));
        assertEquals(ComponentType.IC, ComponentTypeDetector.determineComponentType("74HC00"));
    }

    @Test
    void bd139AndBd140AreBipolarTransistors() {
        // Until step 2 these were answered VOLTAGE_REGULATOR_ROHM by the ROHM handler (wrong): BD139 (NPN) and BD140
        // (PNP) are complementary TO-126 bipolar transistors (ST datasheet bd135.pdf covers BD135/136/139/140).
        // ROHM's own BD parts are ICs with 4 or more digits and stay with the handler.
        detector(ComponentType.TRANSISTOR, "BD139", "BD140", "BD139-16", "BD140-10", "BD135", "BD136");
        lookup(ComponentType.TRANSISTOR, "BD139", "BD140");
        assertNull(PartFamilyTypes.ruleFor("BD1390"));
        // onsemi bd135-d (BD135G/BD137G/BD139G) and bd136-d (BD136/BD138/BD140, BD13610STU ...) cover BD137 and BD138
        detector(ComponentType.TRANSISTOR, "BD137", "BD138", "BD137G", "BD139G", "BD13810STU", "BD14016S");
        assertNull(PartFamilyTypes.ruleFor("BD13710"));
        assertNull(PartFamilyTypes.ruleFor("BD13820S"));
        assertEquals(ComponentType.VOLTAGE_REGULATOR_ROHM, ComponentTypeDetector.determineComponentType("BD9001F"));
    }

    @Test
    void tiPartsThatAreNotOpAmps() {
        detector(ComponentType.VOLTAGE_REGULATOR_SWITCHING_TI, "LM2576T-5.0", "LM2576HVS-ADJ", "LM2576SX-12/NOPB");
        lookup(ComponentType.VOLTAGE_REGULATOR_SWITCHING_TI, "LM2576T-5.0", "LM2576HVS-ADJ");
        // comparator, audio amplifier, display driver: no suitable type exists, so null (never OPAMP_TI)
        for (String mpn : new String[]{"LM2903DR", "LM2903N", "LM386N-1", "LM386M-1", "LM3914N-1", "LM3914V"}) {
            assertNotNull(PartFamilyTypes.ruleFor(mpn), mpn);
            assertNull(ComponentTypeDetector.determineComponentType(mpn), mpn);
            assertNull(MPNUtils.getComponentType(mpn), mpn);
            assertFalse(MPNUtils.matchesType(mpn, ComponentType.OPAMP_TI), mpn);
            assertFalse(MPNUtils.matchesType(mpn, ComponentType.OPAMP), mpn);
        }
        // neighbours keep their answer
        assertNull(PartFamilyTypes.ruleFor("LM25760"));
        assertNull(PartFamilyTypes.ruleFor("LM29030"));
        assertNull(PartFamilyTypes.ruleFor("LM3860"));
        assertNull(PartFamilyTypes.ruleFor("LM39140"));
        assertEquals(ComponentType.OPAMP_TI, ComponentTypeDetector.determineComponentType("LM324N"));
    }

    @Test
    void chipResistorFamilies() {
        detector(ComponentType.RESISTOR, "RK73H2BTTD1003F", "RK73H1JTTD1002F", "RK73B2BTTD102J", "RK73G1JTTD1003F",
                "RN73H1ETTP1002B25", "MCR01MZPJ103", "MCR03EZPFX1002", "MCR10EZPJ103", "MCR18EZPJ103",
                "MCR25JZHJ103", "RMCF0603FT10K0", "RMCF0805JT10K0", "RMCP0603FT10K0", "WR06X1002FTL", "WR04X103JTL",
                "RMC10-103JT", "MRS25000C1002FCT00", "MRS16000C5119FCT00", "RG1608P-1002-B-T5", "RG2012P-103-B-T5");
        detector(ComponentType.RESISTOR_CHIP_VISHAY, "TNPW12061K32DEEA", "TNPW060310K0BEEA", "PTN1206E1002BBT1");
        lookup(ComponentType.RESISTOR, "RK73H2BTTD1003F", "RN73H1ETTP1002B25", "MCR03EZPFX1002", "RMCF0603FT10K0",
                "WR06X1002FTL", "RMC10-103JT", "MRS25000C1002FCT00", "RG1608P-1002-B-T5");
        lookup(ComponentType.RESISTOR_CHIP_VISHAY, "TNPW12061K32DEEA", "PTN1206E1002BBT1");
        // RN73H was TRANSISTOR and MRS25 CAPACITOR before
        assertNotEquals(ComponentType.TRANSISTOR, ComponentTypeDetector.determineComponentType("RN73H1ETTP1002B25"));
        assertNotEquals(ComponentType.CAPACITOR, ComponentTypeDetector.determineComponentType("MRS25000C1002FCT00"));
        // no handler may claim the resistor as a capacitor either (Nippon Chemi-Con's generic M-prefix pattern did)
        assertFalse(MPNUtils.matchesType("MRS25000C1002FCT00", ComponentType.CAPACITOR));
        assertFalse(MPNUtils.matchesType("MRS16000C5119FCT00", ComponentType.CAPACITOR));
        assertTrue(MPNUtils.matchesType("MRS25000C1002FCT00", ComponentType.RESISTOR));
    }

    @Test
    void chipResistorNegatives() {
        // not claimed: a size or series code the cited documents do not list, or a different family
        for (String mpn : new String[]{"RK73Z1JTTD", "RK73H9ZTTD1003F", "RK73", "RN73F1ETTP1002B25", "MCR006YZPF1002",
                "MCR50JZHJ103", "MCR03", "RMCF9999FT10K0", "RMCF0603", "RMCX0603FT10K0", "WR03X1002FTL", "WR06",
                "RMC99-103JT", "RMC", "TNPW9999", "TNPW", "PTN9999E1002", "MRS99000C1002", "MRS25", "RG9999P-1002",
                "RG1608X-1002", "RC0603FR-0710KL", "RT0603BRD0710KL"}) {
            assertNull(PartFamilyTypes.ruleFor(mpn), mpn);
        }
    }

    @Test
    void capacitorFamilies() {
        detector(ComponentType.CAPACITOR, "293D106X9016B2TE3", "293D227X0010D2TE3", "592D107X0010R2T",
                "EMVE160ARA101MF55G", "16ZLH100MEFC5X11");
        detector(ComponentType.CAPACITOR_CERAMIC_TDK, "C1608X7R1H104K080AA", "C3216X7R1E106K160AB",
                "C1608C0G1H101J080AA", "C2012X5R1A106K125AA", "C3216X7R1H105KT");
        detector(ComponentType.CAPACITOR_CERAMIC_AVX, "0603YC104KAT2A", "0805ZC106KAT2A", "0603YD105KAT2A");
        detector(ComponentType.CAPACITOR_ELECTROLYTIC_NICHICON, "UWT1V101MCL1GS", "UHE1V101MPD");
        lookup(ComponentType.CAPACITOR_CERAMIC_TDK, "C1608X7R1H104K080AA", "C3216X7R1E106K160AB");
        lookup(ComponentType.CAPACITOR_CERAMIC_AVX, "0603YC104KAT2A");
        lookup(ComponentType.CAPACITOR_ELECTROLYTIC_NICHICON, "UWT1V101MCL1GS", "UHE1V101MPD");
        lookup(ComponentType.CAPACITOR, "293D106X9016B2TE3", "592D107X0010R2T", "EMVE160ARA101MF55G");
    }

    @Test
    void capacitorNegatives() {
        for (String mpn : new String[]{"293D", "293D10", "293DX", "592D107Y0010R2T", "C1608", "C0603X7R1H104K",
                "C1608ZZZ1H104K", "C1608X7R9Z104K", "0603", "0603YC", "0603QQ104KAT2A", "UWT", "UWT9Z101M", "UHE1V1",
                "UCD1V101MCL1GS", "EMVE", "EMVE160XRA101M", "ZLH101M1VE", "7ZLH100M", "T491A106K016AT"}) {
            assertNull(PartFamilyTypes.ruleFor(mpn), mpn);
        }
    }

    @Test
    void cree503IsAnLedNotATdkCapacitor() {
        // C503B-... was typed CAPACITOR_CERAMIC_TDK; the TDK rule needs a metric size and a dielectric
        detector(ComponentType.LED, "C503B-RAN-CZ0Z0AA1", "C503B-WAN-CZ0Z0AA1", "C503C-WAN-CBBBB");
        lookup(ComponentType.LED, "C503B-RAN-CZ0Z0AA1");
        assertNull(PartFamilyTypes.ruleFor("C503B"));
        assertNull(PartFamilyTypes.ruleFor("C503"));
        assertNotNull(PartFamilyTypes.ruleFor("C1608X7R1H104K080AA"));
        assertEquals(ComponentType.CAPACITOR_CERAMIC_TDK, PartFamilyTypes.detectorTypeOf("C1608X7R1H104K080AA"));
    }

    @Test
    void ledFamilies() {
        detector(ComponentType.LED_STANDARD_KINGBRIGHT, "WP7113SRD/D", "WP7113ID", "WP710A10SRD/D");
        detector(ComponentType.LED_SMD_KINGBRIGHT, "APT2012SURCK", "APT1608SYCK", "APT3216SECK");
        detector(ComponentType.LED, "HLMP-1700", "HLMP-4700", "HLMP-K150", "HSMH-C170", "HSMS-C170", "HSMG-C170",
                "VLMS3100", "VLMB1300", "VLMW1300", "TLCR5800", "TLHR5400", "TLHG5400", "19-217/GHC-YR1S2/3T");
        // Broadcom HSMx-A10x and ASMT-UxB4 (numbering systems), Cree XLamp XP-E2 / XP-G3 / XM-L2 order codes
        detector(ComponentType.LED, "HSMC-A100-Q00J1", "HSMJ-A100-T40J1", "HSMN-A100-S4YJ1", "ASMT-UAB4-YU4C2",
                "XPEBWT-L1-0000-00K51", "XPEBRD-L1-0000-00502", "XPGDWT-B1-0000-00NDT", "XMLBWT-00-0000-0000U4051");
        detector(ComponentType.LED_SMD_OSRAM, "LG M676-N2Q1-24", "LP M676-K2M1-25", "LGM676");
        detector(ComponentType.LED_SMD_LITEON, "LTST-C150KGKT", "LTST-S270KGKT", "LTST-C190KRKT");
        detector(ComponentType.LED_ROHM, "SML-D12U1WT86", "SML-D12Y1WT86", "SML-D12M8WT86");
        lookup(ComponentType.LED_STANDARD_KINGBRIGHT, "WP7113SRD/D");
        lookup(ComponentType.LED_SMD_KINGBRIGHT, "APT2012SURCK");
        lookup(ComponentType.LED, "HLMP-1700", "VLMS3100", "TLHR5400", "19-217/GHC-YR1S2/3T");
        lookup(ComponentType.LED_ROHM, "SML-D12U1WT86");
        // TLHR5400 was LED_TI
        assertNotEquals(ComponentType.LED_TI, ComponentTypeDetector.determineComponentType("TLHR5400"));
    }

    @Test
    void ledNegatives() {
        // HSMS-2820 / HSMP-3820 are Schottky and PIN diodes: a digit after the dash, not claimed as LEDs
        for (String mpn : new String[]{"HSMS-2820", "HSMP-3820", "HSMZ-C170", "HLMP", "HLMP-17", "VLM", "VLM3100",
                "VLMS31", "TLC555", "TLC2272", "TLCR58", "TLH", "TLV431", "LM M676", "LGX M676", "LG M677", "LTST",
                "LTST-", "ASMT-URB4", "XPEBWT-L1", "XPEBWT-L1-0000", "XMLBWT-00-0000-0000U", "19-216/GHC", "SML-D", "SML-D13U1WT86", "C503", "WP7113", "WP", "APT", "APT9999SURCK"}) {
            assertNull(PartFamilyTypes.ruleFor(mpn), mpn);
        }
        assertNotEquals(ComponentType.LED, ComponentTypeDetector.determineComponentType("HSMS-2820"));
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
                "LD1117V33", "LM2576T-5.0", "LM2903DR", "LM386N-1", "LM3914N-1", "BD139", "RK73H1JTTD1002F", "RN73H1ETTP1002B25",
                "MCR03EZPFX1002", "RMCF0603FT10K0", "WR06X1002FTL", "RMC10-103JT", "TNPW060310K0BEEA", "PTN1206E1002BBT1",
                "MRS25000C1002FCT00", "RG1608P-1002-B-T5", "293D106X9016B2TE3", "592D107X0010R2T", "C1608X7R1H104K080AA",
                "0603YC104KAT2A", "UWT1V101MCL1GS", "UHE1V101MPD", "EMVE160ARA101MF55G", "16ZLH100MEFC5X11",
                "WP7113SRD/D", "APT2012SURCK", "HLMP-1700", "HSMH-C170", "VLMS3100", "TLCR5800", "TLHR5400",
                "LG M676-N2Q1-24", "LTST-C150KGKT", "19-217/GHC-YR1S2/3T", "SML-D12U1WT86", "C503B-RAN-CZ0Z0AA1", "LMV321IDBVR", "MCP6001-I/OT", "SN74HC00N", "CD74HC00E", "MC74HC00AN", "M74HC08TTR", "SN7404N"};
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
