package no.cantara.electronic.component.lib;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pin signatures against the tables they were read from. The expected pins below are copied from the pin tables of
 * the documents named in the rules (see {@link PinSignatures}); they are checked here one by one so that an edit of a
 * rule that no longer matches its document fails.
 */
class PinSignatureTest {

    private static PinSignature sig(String mpn) {
        return PinSignatures.lookup(mpn).orElseThrow(() -> new AssertionError("no signature for " + mpn));
    }

    private static void pins(String mpn, String footprint, String expected) {
        PinSignature s = sig(mpn);
        assertEquals(footprint, s.footprint(), mpn + " footprint");
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : s.pins().entrySet()) {
            sb.append(sb.length() == 0 ? "" : " ").append(e.getKey()).append(':').append(e.getValue());
        }
        assertEquals(expected, sb.toString(), mpn + " pins");
    }

    @Test
    void diodesRegulators() {
        pins("AP7333-33SA", "SOT-23-3", "1:VIN 2:VOUT 3:GND");
        pins("AP7333-33SR", "SOT-23-3", "1:GND 2:VOUT 3:VIN");
        pins("AP7333-33SAG-7", "SOT-23-3", "1:VIN 2:VOUT 3:GND");
        pins("AP7313-33SR", "SOT-23-3", "1:GND 2:VOUT 3:VIN");
        pins("AP7315-12SA-7", "SOT-23-3", "1:VIN 2:VOUT 3:GND");
        pins("AP7315-12SR-7", "SOT-23-3", "1:GND 2:VOUT 3:VIN");
        pins("AP7315-30W5-7", "SOT-23-5", "1:VIN 2:GND 3:EN 4:NC 5:VOUT");
        pins("AP7370-12W5-7", "SOT-23-5", "1:VIN 2:GND 3:NC 4:NC 5:VOUT");
        pins("AP7370-12WR-7", "SOT-23-5", "1:GND 2:VIN 3:VOUT 4:NC 5:NC");
        pins("AP7370-12WW-7", "SOT-23-5", "1:VIN 2:GND 3:VOUT 4:NC 5:NC");
        pins("AP7370-12Y-13", "SOT-89-3", "1:VOUT 2:GND 3:VIN");
        pins("AP7381-33V-A", "TO-92", "1:VOUT 2:GND 3:VIN");
        pins("AP7381-33SA-7", "SOT-23-3", "1:VIN 2:VOUT 3:GND");
        pins("AP2204K-3.3TRG1", "SOT-23-5", "1:VIN 2:GND 3:EN 4:NC 5:VOUT");
        pins("AP2204RA-3.3TRG1", "SOT-89-3", "1:GND 2:VIN 3:VOUT");
        pins("AP2204RB-3.3TRG1", "SOT-89-3", "1:VOUT 2:GND 3:VIN");
        pins("AP2112K-3.3TRG1", "SOT-23-5", "1:VIN 2:GND 3:EN 5:VOUT");
        pins("AP2112R5-3.3TRG1", "SOT-89-5", "1:NC 2:GND 3:EN 4:VIN 5:VOUT");
        pins("AP2112R5A-3.3TRG1", "SOT-89-5", "1:EN 2:GND 3:NC 4:VIN 5:VOUT");
        pins("AP2210K-3.3TRG1", "SOT-23-5", "1:VIN 2:GND 3:EN 4:BYP 5:VOUT");
        pins("AP2210N-3.3TRG1", "SOT-23-3", "1:GND 2:VOUT 3:VIN");
        pins("AP7365-30WG-7", "SOT-23-5", "1:VIN 2:GND 3:EN 4:NC 5:VOUT");
        pins("AP7365-33YG-13", "SOT-89-3", "1:VOUT 2:GND 3:VIN");
        pins("AP7365-33YRG-13", "SOT-89-3", "1:GND 2:VIN 3:VOUT");
        pins("AP7311-30WG-7", "SOT-23-5", "1:VIN 2:GND 3:EN 4:NC 5:VOUT");
        pins("AP7343-30W5-7", "SOT-23-5", "1:VIN 2:GND 3:EN 4:NC 5:VOUT");
    }

    @Test
    void otherVendorRegulators() {
        pins("TLV70233DBVR", "SOT-23-5", "1:VIN 2:GND 3:EN 4:NC 5:VOUT");
        pins("TLV70233DSER", "WSON-6", "1:VIN 2:GND 3:VOUT 4:NC 5:NC 6:EN");
        pins("TLV73333PDBVR", "SOT-23-5", "1:VIN 2:GND 3:EN 4:NC 5:VOUT");
        pins("TLV73333PDQNR", "X2SON-4", "1:VOUT 2:GND 3:EN 4:VIN");
        pins("MCP1700T-3302E/TT", "SOT-23-3", "1:GND 2:VOUT 3:VIN");
        pins("MCP1700T-3302E/MB", "SOT-89-3", "1:GND 2:VIN 3:VOUT");
        pins("MCP1700-3302E/TO", "TO-92", "1:GND 2:VIN 3:VOUT");
        pins("MIC5205-3.3YM5", "SOT-23-5", "1:VIN 2:GND 3:EN 4:BYP 5:VOUT");
        pins("LD1117S33TR", "SOT-223", "1:GND 2:VOUT 3:VIN TAB:VOUT");
        pins("LD1117D33TR", "SO-8", "1:GND 2:VOUT 3:VOUT 4:VIN 5:NC 6:VOUT 7:VOUT 8:NC");
        pins("LD1117DT33TR", "TO-252", "1:GND 2:VOUT 3:VIN TAB:VOUT");
        pins("LD1117V33", "TO-220", "1:GND 2:VOUT 3:VIN TAB:VOUT");
        pins("LM1117DT-3.3", "TO-252", "1:GND 2:VOUT 3:VIN TAB:VOUT");
        pins("LM1117DTX-3.3", "TO-252", "1:GND 2:VOUT 3:VIN TAB:VOUT");
        pins("LM1117MPX-ADJ", "SOT-223", "1:ADJ 2:VOUT 3:VIN TAB:VOUT");
        pins("LM317DCYR", "SOT-223", "1:ADJ 2:VOUT 3:VIN TAB:VOUT");
        pins("LM317KCS", "TO-220", "1:ADJ 2:VOUT 3:VIN TAB:VOUT");
        pins("LM317KTTR", "TO-263", "1:ADJ 2:VOUT 3:VIN TAB:VOUT");
        pins("L7805CV", "TO-220", "1:VIN 2:GND 3:VOUT TAB:GND");
        pins("L7805CDT-TR", "TO-252", "1:VIN 3:VOUT TAB:GND");
        pins("L7805CD2T-TR", "TO-263", "1:VIN 3:VOUT TAB:GND");
        pins("L7905CV", "TO-220", "1:GND 2:VIN 3:VOUT TAB:VIN");
        assertEquals("negative-regulator", sig("L7905CV").function());
        assertEquals("positive-regulator", sig("L7805CV").function());
    }

    @Test
    void opAmps() {
        pins("MCP6001T-I/OT", "SOT-23-5", "1:OUT 2:V- 3:IN+ 4:IN- 5:V+");
        pins("MCP6001RT-I/OT", "SOT-23-5", "1:OUT 2:V+ 3:IN+ 4:IN- 5:V-");
        pins("MCP6001UT-E/OT", "SOT-23-5", "1:IN+ 2:V- 3:IN- 4:OUT 5:V+");
        pins("LMV321IDBVR", "SOT-23-5", "1:IN+ 2:V- 3:IN- 4:OUT 5:V+");
        pins("LMV321IDCKR", "SC-70-5", "1:IN+ 2:V- 3:IN- 4:OUT 5:V+");
        pins("TLV271CDBVR", "SOT-23-5", "1:OUT 2:V- 3:IN+ 4:IN- 5:V+");
        pins("TLV271CDR", "SOIC-8", "1:NC 2:IN- 3:IN+ 4:V- 5:NC 6:OUT 7:V+ 8:NC");
        pins("TL071HIDBVR", "SOT-23-5", "1:OUT 2:V- 3:IN+ 4:IN- 5:V+");
        String dual = "1:OUT1 2:IN1- 3:IN1+ 4:V- 5:IN2+ 6:IN2- 7:OUT2 8:V+";
        pins("LM358DR", "SOIC-8", dual);
        pins("LM358ADR", "SOIC-8", dual);
        pins("LM358BAIDR", "SOIC-8", dual);
        pins("LM2904BIDR", "SOIC-8", dual);
        pins("LM358PWR", "TSSOP-8", dual);
        pins("LM358P", "PDIP-8", dual);
        pins("LM358DGKR", "VSSOP-8", dual);
        pins("LM358PSR", "SO-8-5.3mm", dual);
        pins("TL072CDR", "SOIC-8", dual);
        pins("TL072CP", "PDIP-8", dual);
        pins("NE5532PSR", "SO-8-5.3mm", dual);
        String quad = "1:OUT1 2:IN1- 3:IN1+ 4:V+ 5:IN2+ 6:IN2- 7:OUT2 8:OUT3 9:IN3- 10:IN3+ 11:V- 12:IN4+ 13:IN4- 14:OUT4";
        pins("LM324DR", "SOIC-14", quad);
        pins("LM324BAIDR", "SOIC-14", quad);
        pins("LM2902BIDR", "SOIC-14", quad);
        pins("LM324N", "PDIP-14", quad);
        pins("LM324NSR", "SO-14-5.3mm", quad);
        pins("TL074CDR", "SOIC-14", quad);
        pins("TL074CN", "PDIP-14", quad);
    }

    @Test
    void logic() {
        pins("SN74HC00DR", "SOIC-14", "1:1A 2:1B 3:1Y 4:2A 5:2B 6:2Y 7:GND 8:3Y 9:3A 10:3B 11:4Y 12:4A 13:4B 14:VCC");
        pins("SN74HC02PWR", "TSSOP-14", "1:1Y 2:1A 3:1B 4:2Y 5:2A 6:2B 7:GND 8:3A 9:3B 10:3Y 11:4A 12:4B 13:4Y 14:VCC");
        pins("SN74HC04N", "PDIP-14", "1:1A 2:1Y 3:2A 4:2Y 5:3A 6:3Y 7:GND 8:4Y 9:4A 10:5Y 11:5A 12:6Y 13:6A 14:VCC");
        pins("SN74HC86NSR", "SO-14-5.3mm", "1:1A 2:1B 3:1Y 4:2A 5:2B 6:2Y 7:GND 8:3Y 9:3A 10:3B 11:4Y 12:4A 13:4B 14:VCC");
        pins("SN74HC74DR", "SOIC-14",
                "1:1CLR 2:1D 3:1CLK 4:1PRE 5:1Q 6:1QN 7:GND 8:2QN 9:2Q 10:2PRE 11:2CLK 12:2D 13:2CLR 14:VCC");
        pins("SN74HC138DR", "SOIC-16",
                "1:A 2:B 3:C 4:G2A 5:G2B 6:G1 7:Y7 8:GND 9:Y6 10:Y5 11:Y4 12:Y3 13:Y2 14:Y1 15:Y0 16:VCC");
        pins("SN74HC595N", "PDIP-16",
                "1:QB 2:QC 3:QD 4:QE 5:QF 6:QG 7:QH 8:GND 9:QH' 10:SRCLR 11:SRCLK 12:RCLK 13:OE 14:SER 15:QA 16:VCC");
        assertEquals("NAND2", sig("SN74HC00D").function());
        assertEquals("AND2", sig("SN74HC08DR").function());
        assertEquals("SCHMITT-INV", sig("SN74HC14DR").function());
    }

    @Test
    void discretes() {
        pins("2N3904", "TO-92", "1:E 2:B 3:C");
        pins("BC337-25", "TO-92", "1:C 2:B 3:E");
        pins("2N7000", "TO-92", "1:S 2:G 3:D");
        pins("2N7002", "SOT-23-3", "1:G 2:S 3:D");
        pins("BSS138", "SOT-23-3", "1:G 2:S 3:D");
    }

    @Test
    void sot23DiodesTransistorsAndMosfetsArePositional() {
        // pin figures with letters at positions (TOP = the single lead, BL, BR = bottom left, bottom right), no numbers
        pins("BAT54-7-F", "SOT-23-3", "BL:A TOP:K BR:NC");
        pins("BAT54A-7-F", "SOT-23-3", "BL:K TOP:A BR:K");
        pins("BAT54C-7-F", "SOT-23-3", "BL:A TOP:K BR:A");
        pins("BAT54S-7-F", "SOT-23-3", "BL:A TOP:K/A BR:K");
        pins("BAS40-7-F", "SOT-23-3", "BL:A TOP:K BR:NC");
        pins("BAS40-04-7-F", "SOT-23-3", "BL:A TOP:K/A BR:K");
        pins("BAS40-05-7-F", "SOT-23-3", "BL:A TOP:K BR:A");
        pins("BAS40-06-7-F", "SOT-23-3", "BL:K TOP:A BR:K");
        pins("BAV99-7-F", "SOT-23-3", "BL:A TOP:K/A BR:K");
        pins("BAV70-7-F", "SOT-23-3", "BL:A TOP:K BR:A");
        pins("BAW56-7-F", "SOT-23-3", "BL:K TOP:A BR:K");
        assertEquals("schottky-diode", sig("BAT54S-7-F").function());
        assertEquals("switching-diode", sig("BAV99-7-F").function());
        for (String t : new String[] {"MMBT3904-7-F", "MMBT3906-13-F", "MMBT2222A-7-F", "MMBT5551-7-F"}) {
            pins(t, "SOT-23-3", "BL:B TOP:C BR:E");
        }
        assertEquals("NPN", sig("MMBT3904-7-F").function());
        assertEquals("PNP", sig("MMBT3906-7-F").function());
        pins("DMG2301L-7", "SOT-23-3", "BL:G TOP:D BR:S");
        pins("DMN3404L-7", "SOT-23-3", "BL:G TOP:D BR:S");
        pins("AO3400A", "SOT-23-3", "BL:G TOP:D BR:S");
        assertEquals("PMOS", sig("DMG2301L-7").function());
        assertEquals("NMOS", sig("AO3400A").function());
        assertTrue(sig("BAT54-7-F").positional());
        assertFalse(sig("BSS138").positional());
        assertFalse(sig("L7805CV").positional());
    }

    @Test
    void to220PowerMosfets() {
        for (String m : new String[] {"IRF540PbF", "IRF540NPbF", "IRFZ44PbF", "IRLZ44PbF", "IRLZ44NPbF", "IRF540"}) {
            pins(m, "TO-220", "1:G 2:D 3:S TAB:D");
            assertEquals("NMOS", sig(m).function());
        }
        assertTrue(PinSignatures.lookup("IRFZ44NPbF").isEmpty(), "IRFZ44N is a different document, no rule");
        assertTrue(PinSignatures.lookup("IRF540SPbF").isEmpty(), "the D2PAK part has another package");
    }

    @Test
    void adjustableFlagFollowsTheAdjPin() {
        assertTrue(sig("LM317KCS").adjustable());
        assertTrue(sig("LD1117V").adjustable());
        assertTrue(sig("AMS1117CD").adjustable());
        assertFalse(sig("LD1117V33").adjustable());
        assertFalse(sig("L7805CV").adjustable());
        assertFalse(sig("AMS1117CD-3.3").adjustable());
        assertTrue(sig("LM2596S-ADJ/NOPB").adjustable(), "LM2596 -ADJ is adjustable although its pin is called FB");
        assertTrue(sig("LM2596SX-ADJ/NOPB").adjustable());
        assertFalse(sig("LM2596S-5.0/NOPB").adjustable());
        assertFalse(sig("LM2596SX-12/NOPB").adjustable());
    }

    @Test
    void lm2596FixedAgainstAdjustableIsClassD() {
        assertEquals(PinCompatibility.PinClass.D, PinCompatibility.classify("LM2596S-5.0", "LM2596S-ADJ").pinClass());
        assertEquals(PinCompatibility.PinClass.D,
                PinCompatibility.classify("LM2596S-ADJ/NOPB", "LM2596SX-12/NOPB").pinClass());
        assertEquals(PinCompatibility.PinClass.A, PinCompatibility.classify("LM2596S-5.0", "LM2596SX-3.3").pinClass());
    }

    @Test
    void ordersCodesMustUseTheVoltageCodesTheDocumentsList() {
        // AP7333 ordering table: 10 12 15 18 20 25 28 30 33
        assertTrue(PinSignatures.lookup("AP7333-00SA").isEmpty());
        assertTrue(PinSignatures.lookup("AP7333-99SRG-7").isEmpty());
        assertTrue(PinSignatures.lookup("AP7333-33SAG-7").isPresent());
        // ST L78: 5 6 8 8.5 9 12 15 18 24 V
        assertTrue(PinSignatures.lookup("L7800CV").isEmpty());
        assertTrue(PinSignatures.lookup("L7899CV").isEmpty());
        assertTrue(PinSignatures.lookup("L7885CV").isPresent());
        // TI LM1117 ordering list
        assertTrue(PinSignatures.lookup("LM1117MP-9.9").isEmpty());
        assertTrue(PinSignatures.lookup("LM1117T-1.8").isEmpty(), "T lists 2.5, 3.3 and 5.0 only");
        assertTrue(PinSignatures.lookup("LM1117IMP-1.8").isEmpty(), "IMP lists 3.3 and 5.0 only");
        assertTrue(PinSignatures.lookup("LM1117MPX-1.8").isPresent());
        // Microchip MCP1700 ordering lists: 1202 1802 2502 2802 2902 3002 3302 5002
        assertTrue(PinSignatures.lookup("MCP1700T-0000E/TT").isEmpty());
        assertTrue(PinSignatures.lookup("MCP1700T-3302E/TT").isPresent());
        // TI LM2596: 3.3, 5.0, 12 and ADJ
        assertTrue(PinSignatures.lookup("LM2596S-99.9").isEmpty());
        assertTrue(PinSignatures.lookup("LM2596S-33").isEmpty());
        assertTrue(PinSignatures.lookup("LM2596S-12.5").isEmpty());
    }

    @Test
    void sixteenPinLogicInTheSoNsPackageIsCoveredWhereTheDocumentListsIt() {
        // SN74HC138 and SN74HC595 data sheets: "D, N, NS, PW" share one pin table; NS = SO, 16 pins
        pins("SN74HC138NSR", "SO-16-5.3mm",
                "1:A 2:B 3:C 4:G2A 5:G2B 6:G1 7:Y7 8:GND 9:Y6 10:Y5 11:Y4 12:Y3 13:Y2 14:Y1 15:Y0 16:VCC");
        pins("SN74HC595NSR", "SO-16-5.3mm",
                "1:QB 2:QC 3:QD 4:QE 5:QF 6:QG 7:QH 8:GND 9:QH' 10:SRCLR 11:SRCLK 12:RCLK 13:OE 14:SER 15:QA 16:VCC");
        assertEquals(PinCompatibility.PinClass.C, PinCompatibility.classify("SN74HC595D", "SN74HC595NSR").pinClass());
    }

    @Test
    void furtherFamilies() {
        pins("LM2596S-5.0/NOPB", "TO-263-5", "1:VIN 2:SW 3:GND 4:FB 5:ON/OFF");
        pins("LM2596SX-ADJ/NOPB", "TO-263-5", "1:VIN 2:SW 3:GND 4:FB 5:ON/OFF");
        assertEquals("buck-regulator", sig("LM2596S-3.3").function());
        pins("TLV70012DDCR", "SOT-23-5", "1:VIN 2:GND 3:EN 4:NC 5:VOUT");
        pins("TLV70012DCKR", "SC-70-5", "1:VIN 2:GND 3:EN 4:NC 5:VOUT");
        pins("AMS1117CD-3.3", "TO-252", "1:GND 2:VOUT 3:VIN TAB:VOUT");
        pins("AMS1117CD", "TO-252", "1:ADJ 2:VOUT 3:VIN TAB:VOUT");
        pins("AMS1117CS-3.3", "SO-8", "1:GND 2:VOUT 3:VOUT 4:VIN 5:NC 6:VOUT 7:VOUT 8:NC");
        pins("AMS1117CS", "SO-8", "1:ADJ 2:VOUT 3:VOUT 4:VIN 5:NC 6:VOUT 7:VOUT 8:NC");
        pins("L78L05ACZ", "TO-92", "1:VOUT 2:GND 3:VIN");
        pins("L78L05ACUTR", "SOT-89-3", "1:VOUT 2:GND 3:VIN TAB:GND");
        pins("L78L05ACD13TR", "SO-8", "1:VOUT 2:GND 3:GND 4:NC 5:NC 6:GND 7:GND 8:VIN");
        pins("TL431IDBZR", "SOT-23-3", "1:CATHODE 2:REF 3:ANODE");
        pins("TL432IDBZR", "SOT-23-3", "1:REF 2:CATHODE 3:ANODE");
        String cmp2 = "1:OUT1 2:IN1- 3:IN1+ 4:GND 5:IN2+ 6:IN2- 7:OUT2 8:VCC";
        pins("LM393DR", "SOIC-8", cmp2);
        pins("LM393BIDR", "SOIC-8", cmp2);
        pins("LM393PWR", "TSSOP-8", cmp2);
        pins("LM393DGKR", "VSSOP-8", cmp2);
        pins("LM393P", "PDIP-8", cmp2);
        String cmp4 = "1:OUT1 2:OUT2 3:VCC 4:IN2- 5:IN2+ 6:IN1- 7:IN1+ 8:IN3- 9:IN3+ 10:IN4- 11:IN4+ 12:GND 13:OUT4 14:OUT3";
        pins("LM339DR", "SOIC-14", cmp4);
        pins("LM339PWR", "TSSOP-14", cmp4);
        pins("LM339N", "PDIP-14", cmp4);
        pins("LM339NSR", "SO-14-5.3mm", cmp4);
        String t555 = "1:GND 2:TRIG 3:OUT 4:RESET 5:CONT 6:THRES 7:DISCH 8:VCC";
        pins("NE555DR", "SOIC-8", t555);
        pins("NE555P", "PDIP-8", t555);
        pins("NE555PSR", "SO-8-5.3mm", t555);
        pins("NE555PWR", "TSSOP-8", t555);
        String eep = "1:A0 2:A1 3:A2 4:GND 5:SDA 6:SCL 7:WP 8:VCC";
        pins("24LC256-I/SN", "SOIC-8", eep);
        pins("24AA256T-I/SN", "SOIC-8", eep);
        pins("24FC256-E/P", "PDIP-8", eep);
        pins("24LC256-I/ST", "TSSOP-8", eep);
    }

    @Test
    void unknownIsEmptyNeverAGuess() {
        assertTrue(PinSignatures.lookup(null).isEmpty());
        assertTrue(PinSignatures.lookup("").isEmpty());
        assertTrue(PinSignatures.lookup("XYZ-NOT-A-PART").isEmpty());
        // a family we have a table for, in a package we have none for
        assertTrue(PinSignatures.lookup("AP7333-33XX").isEmpty());
        assertTrue(PinSignatures.lookup("LM358XYZ").isEmpty());
        // fixed-voltage code without the package letter where the ordering code has two packages
        assertTrue(PinSignatures.lookup("AP7335-30").isEmpty());
        // AP7311: the ordering code prints the W package letter in every device line, so a code without it has no rule
        assertTrue(PinSignatures.lookup("AP7311-30").isEmpty());
        // an automotive Q variant, a package not in the table and a SOT-223 AMS1117 (tab not described) have no rule
        assertTrue(PinSignatures.lookup("BAT54Q-7-F").isEmpty());
        assertTrue(PinSignatures.lookup("MMBT3904-3-F").isEmpty());
        assertTrue(PinSignatures.lookup("AMS1117-3.3").isEmpty());
        assertTrue(PinSignatures.lookup("TL431IDBVR").isEmpty());
    }

    @Test
    void lookupIgnoresCaseAndSpaces() {
        assertEquals(sig("LM358DR"), PinSignatures.lookup("  lm358dr ").orElseThrow());
    }

    @Test
    void rulesAreWellFormedAndDoNotOverlap() {
        for (PinSignature s : PinSignatures.signatures()) {
            String where = s.footprint() + " / " + s.packageName();
            assertTrue(s.source().startsWith("http"), where + ": source URL");
            assertFalse(s.pins().isEmpty(), where);
            assertTrue(s.pads() >= 3, where);
            for (String k : s.pins().keySet()) {
                if (s.positional()) {
                    assertTrue(java.util.Set.of("TOP", "BL", "BR", "TAB").contains(k), where + ": position " + k);
                } else if (!k.equals("TAB")) {
                    int n = Integer.parseInt(k);
                    assertTrue(n >= 1 && n <= s.pads(), where + ": pin " + k + " outside the " + s.pads() + " pads");
                }
            }
        }
        // no part number of the sample is claimed by two rules
        List<String> sample = List.of("AP7333-33SA", "AP7333-33SR", "AP7370-12W5-7", "AP7370-12WR-7", "AP7370-12WW-7",
                "AP7365-33YG-13", "AP7365-33YRG-13", "AP2204R-3.3TRG1", "AP2204RA-3.3TRG1", "AP2204RB-3.3TRG1",
                "AP2112R5-3.3TRG1", "AP2112R5A-3.3TRG1", "LD1117D33TR", "LD1117DT33TR", "LD1117V33", "LD1117V", "LD1117DTTR",
                "LM1117DT-3.3", "LM1117IDT-3.3", "LM1117DTX-3.3", "LM1117MPX-ADJ", "LM317DCYR", "L7805CDT-TR",
                "L7805CD2T-TR", "L7805CV", "L7905CV", "MCP6001T-I/OT", "MCP6001RT-I/OT", "MCP6001UT-E/OT", "LM358DR",
                "LM358PWR", "LM358PSR", "LM358P", "LM358DGKR", "LM358BAIDR", "LM324NSR", "LM324N", "LM324BAIDR", "TL072CPSR",
                "TL072CPWR", "TL074CN", "NE5532PSR", "NE5532DR", "SN74HC00D", "SN74HC00DR", "SN74HC00NSR", "SN74HC595N",
                "SN74HC138PWR", "SN74HC138NSR", "SN74HC595NSR", "LM2596S-ADJ/NOPB", "LM2596SX-12", "2N7000", "2N7002", "BSS138", "2N3904", "BC337-25",
                "BAT54-7-F", "BAT54A-7-F", "BAT54C-13-F", "BAT54S-7-F-N", "BAS40-7-F", "BAS40-04-7-F", "BAS40-05-7-F",
                "BAS40-06-7-F", "BAV99-7-F", "BAV70-7-F", "BAW56-7-F", "MMBT3904-7-F", "MMBT3906-7-F", "MMBT2222A-7-F",
                "MMBT5551-7-F", "DMG2301L-7", "DMN3404L-7", "AO3400A", "IRF540PbF", "IRF540NPbF", "IRFZ44PbF", "IRLZ44PbF",
                "IRLZ44NPbF", "LM2596S-5.0/NOPB", "LM2596SX-ADJ/NOPB", "TLV70012DDCR", "TLV70012DCKR", "AMS1117CD",
                "AMS1117CD-3.3", "AMS1117CS", "AMS1117CS-5.0", "L78L05ACZ", "L78L05ACUTR", "L78L05ACD13TR", "L78L05CZ",
                "TL431IDBZR", "TL432IDBZR", "LM393DR", "LM393BIDR", "LM393PWR", "LM393P", "LM339DR", "LM339PWR", "LM339N",
                "LM339NSR", "NE555DR", "NE555P", "NE555PSR", "NE555PWR", "24LC256-I/SN", "24LC256T-I/SN", "24LC256-I/P",
                "24AA256-I/ST");
        for (String m : sample) {
            assertEquals(1, PinSignatures.matchCount(m), m + " is claimed by " + PinSignatures.matchCount(m) + " rules");
        }
    }

    @Test
    void functionAtAnswersNcForUnlistedPin() {
        PinSignature s = sig("AP2112K-3.3TRG1");
        assertEquals("NC", s.functionAt("4"));
        assertEquals(5, s.pads());
        assertEquals(java.util.Set.of("EN", "GND", "VIN", "VOUT"), s.connectedFunctions());
    }
}
