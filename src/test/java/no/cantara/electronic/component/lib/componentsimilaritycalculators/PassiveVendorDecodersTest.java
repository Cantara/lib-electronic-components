package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.PatternRegistry;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Chip resistor and capacitor vendors added from fetched numbering documents (the URL of each table is in
 * {@link ResistorValueExtractor} and {@link CapacitorPartNumberDecoder}). The worked examples come from the documents; a
 * part number built by applying a document's tables is marked "built". Hostile pairs: a difference in value,
 * tolerance, size, voltage, dielectric or TCR must score below the acceptance threshold; a packaging-only difference
 * must score as the same device.
 */
class PassiveVendorDecodersTest {

    private static final double ACCEPT = 0.75;
    private final ResistorSimilarityCalculator resistors = new ResistorSimilarityCalculator();
    private final CapacitorSimilarityCalculator capacitors = new CapacitorSimilarityCalculator();
    private final PatternRegistry registry = new PatternRegistry();

    // ---- resistors: mpn, ohms, tolerance %, size, tcr ppm (0 = none) ----

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            // KOA RK73H datasheet example RK73H2BTTD1003F; RK73B2BTTD102J; RK73G1JTTD1003F (built); RN73H (built from the sheet)
            "RK73H2BTTD1003F,   100000, 1.0,  1206, 0",
            "RK73H1JTTD1002F,   10000,  1.0,  0603, 0",
            "RK73B2BTTD102J,    1000,   5.0,  1206, 0",
            "RK73G1JTTD1003F,   100000, 1.0,  0603, 0",
            "RN73H1ETTP1002B25, 10000,  0.1,  0402, 25",
            // ROHM MCR03/MCR01/MCR10 examples from the datasheets; the size is the series code
            "MCR03EZPFX1002,    10000,  1.0,  MCR03, 0",
            "MCR01MZPJ103,      10000,  5.0,  MCR01, 0",
            "MCR10EZPJ103,      10000,  5.0,  MCR10, 0",
            // Bourns CR/CRM/CRA examples
            "CR0603-FX-1002ELF, 10000,  1.0,  0603, 100",
            "CR0402-JW-103GLF,  10000,  5.0,  0402, 200",
            "CRM2512-FX-R100ELF, 0.1,   1.0,  2512, 100",
            "CRA2512-FZ-R020ELF, 0.02,  1.0,  2512, 50",
            // Stackpole RMCF
            "RMCF0603FT10K0,    10000,  1.0,  0603, 0",
            "RMCF0805JT10K0,    10000,  5.0,  0805, 0",
            "RMCF0603JT4K70,    4700,   5.0,  0603, 0",
            // Walsin WR, Kamaya RMC
            "WR06X1002FTL,      10000,  1.0,  0603, 0",
            "WR04X103JTL,       10000,  5.0,  0402, 0",
            "RMC10-103JT,       10000,  5.0,  0805, 0",
            // Vishay TNPW (doc example TNPW12061K32DEEA), MRS (doc example MRS16000C5119FCT00 = 51.1), PTN (doc example PTN1206E1002BBT1)
            "TNPW12061K32DEEA,  1320,   0.5,  1206, 25",
            "TNPW060310K0BEEA,  10000,  0.1,  0603, 25",
            "MRS16000C5119FCT00, 51.1,  1.0,  MRS16, 50",
            "MRS25000C1002FCT00, 10000, 1.0,  MRS25, 50",
            "PTN1206E1002BBT1,  10000,  0.1,  1206, 25",
            // Panasonic ERA (doc examples ERA3AEB102V, ERA3AEB1051V)
            "ERA3AEB102V,       1000,   0.1,  0603, 25",
            "ERA3AEB1051V,      1050,   0.1,  0603, 25",
            "ERA-2AEB103X,      10000,  0.1,  0402, 25",
            // Susumu RG, Yageo RT
            "RG1608P-103-B-T5,  10000,  0.1,  0603, 25",
            "RG2012P-1002-B-T5, 10000,  0.1,  0805, 25",
            "RT0603BRD0710KL,   10000,  0.1,  0603, 25",
    })
    void decodesResistors(String mpn, double ohms, double tol, String size, double tcr) {
        assertEquals(ohms, ResistorValueExtractor.ohms(mpn).orElseThrow(), ohms * 1e-9 + 1e-12, mpn);
        assertEquals(tol, ResistorValueExtractor.tolerancePercent(mpn).orElseThrow(), 1e-9, mpn);
        assertEquals(size, ResistorValueExtractor.caseSize(mpn).orElse(null), mpn);
        if (tcr == 0) {
            assertTrue(ResistorValueExtractor.tcrPpm(mpn).isEmpty(), mpn);
        } else {
            assertEquals(tcr, ResistorValueExtractor.tcrPpm(mpn).orElseThrow(), 1e-9, mpn);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "RK73H1JTTD100",        // truncated
            "RK73H1JXTD1002F",      // X is not a termination
            "RK73H1JTTD1002Q",      // tolerance not in the table
            "CR0603-FX-1002ELFX",   // text after the termination
            "TE CRGP0603F10K",      // TE CRGP numbering document was not readable
            "AC0603FR-0710KL",      // Yageo AC document was not readable
            "RMC1/16K103JTP",       // spelling and K code are in no document read
            "WR06X1002FXL",         // F tolerance fine, X packaging not in the table
            "MRS25000C1002FCT",     // special code missing is fine only as 2 digits or none: this is none and is allowed
    })
    void unreadableResistorsAreEmptyOrPartial(String mpn) {
        if (mpn.equals("MRS25000C1002FCT")) {
            assertTrue(ResistorValueExtractor.ohms(mpn).isPresent());
        } else {
            assertTrue(ResistorValueExtractor.ohms(mpn).isEmpty(), mpn);
        }
    }

    // ---- resistor hostile pairs: original, replacement, same device (true) or must score below the threshold ----

    @ParameterizedTest(name = "{0} -> {1}: same={2}")
    @CsvSource({
            "RK73H1JTTD1002F,    RK73H1JTTE1002F,     true",
            "RK73H1JTTD1002F,    RK73H1JTTD1003F,     false",
            "RK73H1JTTD1002F,    RK73H2BTTD1002F,     false",
            "RK73H1JTTD1002D,    RK73H1JTTD1002F,     false",
            "RN73H1ETTP1002B25,  RN73H1ETTP1002B50,    false",
            "RN73H1ETTP1002B25,  RN73H1ETTP1002D25,    false",
            "MCR03EZPFX1002,     MCR03EZPFX1003,      false",
            "MCR03EZPFX1002,     MCR10EZPF1002,       false",
            "MCR03EZPFX1002,     MCR03EZPJ100,        false",
            "CR0603-FX-1002ELF,  CR0603-FX-1002GLF,   true",
            "CR0603-FX-1002ELF,  CR0603-FX-1003ELF,   false",
            "CR0603-FX-1002ELF,  CR0805-FX-1002ELF,   false",
            "CR0603-FX-1002ELF,  CR0603-JX-103ELF,    false",
            "CR0603-FX-1002ELF,  CR0603-FW-1002ELF,   false",
            "RMCF0603FT10K0,     RMCF0603FG10K0,      true",
            "RMCF0603FT10K0,     RMCF0603FT4K70,      false",
            "RMCF0603FT10K0,     RMCF0805FT10K0,      false",
            "RMCF0603FT10K0,     RMCF0603JT10K0,      false",
            "WR06X1002FTL,       WR06X1002FQL,        true",
            "WR06X1002FTL,       WR06X1003FTL,        false",
            "WR06X1002FTL,       WR08X1002FTL,        false",
            "WR06X1002FTL,       WR06X103JTL,         false",
            "RMC10-103FT,        RMC10-103FB,         true",
            "RMC10-103JT,        RMC10-104JT,         false",
            "RMC10-103JT,        RMC16-103JT,         false",
            "RMC10-103FT,        RMC10-103JT,         false",
            "TNPW060310K0BEEA,   TNPW060310K0BEEC,    true",
            "TNPW060310K0BEEA,   TNPW06031K00BEEA,    false",
            "TNPW060310K0BEEA,   TNPW080510K0BEEA,    false",
            "TNPW060310K0BEEA,   TNPW060310K0FEEA,    false",
            "TNPW060310K0BEEA,   TNPW060310K0BHEA,    false",
            "MRS25000C1002FCT00, MRS25000C1002FRP00,  true",
            "MRS25000C1002FCT00, MRS25000C1003FCT00,  false",
            "MRS25000C1002FCT00, MRS16000C1002FCT00,  false",
            "PTN1206E1002BBT1,   PTN1206E1002BBT3,    true",
            "PTN1206E1002BBT1,   PTN1206E1003BBT1,    false",
            "PTN1206E1002BBT1,   PTN0805E1002BBT1,    false",
            "PTN1206E1002BBT1,   PTN1206E1002JBT1,    false",
            "PTN1206E1002BBT1,   PTN1206K1002BBT1,    false",
            "ERA-3AEB1002V,      ERA3AEB1002V,        true",
            "ERA-3AEB1002V,      ERA-3AEB1003V,       false",
            "ERA-3AEB1002V,      ERA-6AEB1002V,       false",
            "ERA-3AEB1002V,      ERA-3AED1002V,       false",
            "ERA-3AEB1002V,      ERA-3AKB1002V,       false",
            "RG1608P-103-B-T5,   RG1608P-103-B-T10,   true",
            "RG1608P-103-B-T5,   RG1608P-104-B-T5,    false",
            "RG1608P-103-B-T5,   RG2012P-103-B-T5,    false",
            "RG1608P-103-B-T5,   RG1608P-103-D-T5,    false",
            "RG1608P-103-B-T5,   RG1608R-103-B-T5,    false",
            "RT0603BRD0710KL,    RT0603BKD0710KL,     true",
            "RT0603BRD0710KL,    RT0603BRD0711KL,     false",
            "RT0603BRD0710KL,    RT0805BRD0710KL,     false",
            "RT0603BRD0710KL,    RT0603FRD0710KL,     false",
            "RT0603BRD0710KL,    RT0603BRE0710KL,     false",
    })
    void resistorPairs(String a, String b, boolean same) {
        double score = resistors.calculateSimilarity(a, b, registry);
        if (same) {
            assertTrue(score >= 0.95, a + " / " + b + " scored " + score);
        } else {
            assertTrue(score < ACCEPT, a + " / " + b + " scored " + score);
        }
    }

    // ---- capacitors: mpn, farads, volts, dielectric, size, tolerance % ----

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            // TDK: C1608X7R1H104K080AA long form (catalogue construction), C3216X7R1H105KT short form (product guide example)
            "C1608X7R1H104K080AA, 1.0e-7, 50,   X7R, 0603, 10",
            "C3216X7R1H105KT,     1.0e-6, 50,   X7R, 1206, 10",
            "C2012C0G1E103J,      1.0e-8, 25,   C0G, 0805, 5",
            // Samsung CL10A106MP8NNNC (the catalogue's own example), CL05B104KO5NNNC
            "CL10A106MP8NNNC,     1.0e-5, 10,   X5R, 0603, 20",
            "CL05B104KO5NNNC,     1.0e-7, 16,   X7R, 0402, 10",
            "CL21B104KBCNNNC,    1.0e-7, 50,   X7R, 0805, 10",
            // AVX: 08055A101JAT2A is the catalogue's own example
            "08055A101JAT2A,      1.0e-10, 50,  C0G, 0805, 5",
            "06035C104KAT2A,      1.0e-7, 50,   X7R, 0603, 10",
            "12063C106KAT2A,      1.0e-5, 25,   X7R, 1206, 10",
            "0402YC104KAT2A,      1.0e-7, 16,   X7R, 0402, 10",
            // Vishay 293D (doc example 293D107X9010D2WE3), 592D (doc example 592D106X0010B2T15H), KEMET T491 (doc example T491X157K020AT)
            "293D107X9010D2WE3,   1.0e-4, 10,   tantalum, 7343-31, 10",
            "592D106X0010B2T15H,  1.0e-5, 10,   tantalum, 592D-B, 20",
            "T491X157K020AT,      1.5e-4, 20,   tantalum, 7343-43, 10",
            "T491A106K016AT,      1.0e-5, 16,   tantalum, 3216-18, 10",
            // Nichicon (UCD 1C 101 M CL 1 GS is the sheet's example), Chemi-con (E MV E 250 A RA 470 M F55 G, E KMQ 101 E LL 101 M J16 S), Rubycon
            "UCD1C101MCL1GS,      1.0e-4, 16,   aluminium electrolytic, Nichicon-CL1, 20",
            "UHE1A102MPD,         1.0e-3, 10,   aluminium electrolytic, Nichicon-PD, 20",
            "EMVE250ARA470MF55G,  4.7e-5, 25,   aluminium electrolytic, Chemi-con-F55, 20",
            "EKMQ101ELL101MJ16S,  1.0e-4, 100,  aluminium electrolytic, Chemi-con-J16, 20",
            "25ZLH100MEFC5X11,    1.0e-4, 25,   aluminium electrolytic, Rubycon-5X11, 20",
    })
    void decodesCapacitors(String mpn, double farads, double volts, String dielectric, String size, double tol) {
        var d = CapacitorPartNumberDecoder.decode(mpn);
        assertEquals(farads, d.farads().orElseThrow(), farads * 1e-9, mpn);
        assertEquals(volts, d.volts().orElseThrow(), 1e-9, mpn);
        assertEquals(dielectric, d.dielectric().orElse(null), mpn);
        assertEquals(size, d.size().orElse(null), mpn);
        assertEquals(tol, d.tolerancePercent().orElseThrow(), 1e-9, mpn);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "CGA3E2X7R1H104K080AA",  // TDK automotive construction was not read
            "CC0603KRX7R9BB104",     // Yageo CC document was not readable
            "TAJB106K016RNJ",        // AVX tantalum document was not readable
            "C1608X7R1H104K080AX",   // internal code letter not in the table
            "CL10A106MP8NNN",        // too short
            "293D106X9016B2XX",      // packaging not in the table
            "T491A106K016BT",        // only failure rate A is listed
            "25ZLH100MEFCT5X11",     // lead-forming code is not explained in the sheet
    })
    void unreadableCapacitorsAreEmpty(String mpn) {
        assertTrue(CapacitorPartNumberDecoder.decode(mpn).isEmpty(), mpn);
    }

    // ---- capacitor hostile pairs ----

    @ParameterizedTest(name = "{0} -> {1}: same={2}")
    @CsvSource({
            "C1608X7R1H104K080AA, C1608X7R1H104K080AB, true",
            "C1608X7R1H104K080AA, C1608X7R1H105K080AA, false",
            "C1608X7R1H104K080AA, C2012X7R1H104K125AA, false",
            "C1608X7R1H104K080AA, C1608X7R1E104K080AA, false",
            "C1608X7R1H104K080AA, C1608X5R1H104K080AA, false",
            "C1608X7R1H104K080AA, C1608X7R1H104M080AA, false",
            "CL10B104KB8NNNC,     CL10B104KB8NNNL,     true",
            "CL10B104KB8NNNC,     CL10B105KB8NNNC,     false",
            "CL10B104KB8NNNC,     CL21B104KB8NNNC,     false",
            "CL10B104KB8NNNC,     CL10B104KO8NNNC,     false",
            "CL10B104KB8NNNC,     CL10A104KB8NNNC,     false",
            "CL10B104KB8NNNC,     CL10B104MB8NNNC,     false",
            "08055C104KAT2A,      08055C104KAT4A,      true",
            "08055C104KAT2A,      08055C105KAT2A,      false",
            "08055C104KAT2A,      06035C104KAT2A,      false",
            "08055C104KAT2A,      08053C104KAT2A,      false",
            "08055C104KAT2A,      08055D104KAT2A,      false",
            "08055C104KAT2A,      08055C104MAT2A,      false",
            "293D106X9016B2TE3,   293D106X9016B2WE3,   true",
            "293D106X9016B2TE3,   293D226X9016B2TE3,   false",
            "293D106X9016B2TE3,   293D106X9016C2TE3,   false",
            "293D106X9016B2TE3,   293D106X9010B2TE3,   false",
            "293D106X9016B2TE3,   293D106X0016B2TE3,   false",
            "293D106X9016B2TE3,   GRM188R61C106KA73D,  false",
            "592D106X0010B2T15H,  592D106X0010B2W15H,  true",
            "592D106X0010B2T15H,  592D107X0010B2T15H,  false",
            "592D106X0010B2T15H,  592D106X0010D2T15H,  false",
            "T491A106K016AT,      T491A106K016AT7280,  true",
            "T491A106K016AT,      T491A226K016AT,      false",
            "T491A106K016AT,      T491B106K016AT,      false",
            "T491A106K016AT,      T491A106K010AT,      false",
            "T491A106K016AT,      T491A106M016AT,      false",
            "UWT1V101MNL1GS,      UWT1V101MNL1GB,      true",
            "UWT1V101MNL1GS,      UWT1V221MNL1GS,      false",
            "UWT1V101MNL1GS,      UWT1E101MNL1GS,      false",
            "UWT1V101MNL1GS,      UWT1V101MCL1GS,      false",
            "EMVE250ARA470MF55G,  EMVE250ATR470MF55G,  true",
            "EMVE250ARA470MF55G,  EMVE250ARA471MF55G,  false",
            "EMVE250ARA470MF55G,  EMVE100ARA470MF55G,  false",
            "EMVE250ARA470MF55G,  EMVE250ARA470MH80G,  false",
            "25ZLH100MEFC5X11,    25ZLH220MEFC5X11,    false",
            "25ZLH100MEFC5X11,    16ZLH100MEFC5X11,    false",
            "25ZLH100MEFC5X11,    25ZLH100MEFC6.3X11,  false",
    })
    void capacitorPairs(String a, String b, boolean same) {
        double score = capacitors.calculateSimilarity(a, b, registry);
        if (same) {
            assertTrue(score >= 0.95, a + " / " + b + " scored " + score);
        } else {
            assertTrue(score < ACCEPT, a + " / " + b + " scored " + score);
        }
    }
}
