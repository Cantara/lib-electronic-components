package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/**
 * The packaging rules of {@link PackagingRules} and the TI orderable table. Every positive pair is a pair of
 * orderable part numbers that the cited manufacturer document lists for the same device; every negative guard is a
 * similar-looking suffix that the same document, or another family, uses for something that is not packaging.
 */
class PackagingSuffixTableTest {

    @ParameterizedTest(name = "{0} and {1} are the same device")
    @CsvSource({
            // onsemi ordering tables
            "TIP120, TIP120G",                          // tip120-d.pdf: Pb-Free, same rail
            "MMSZ4690T1G, MMSZ4690T3G",                 // mmsz4678t1-d.pdf: 3,000 vs 10,000 reel
            "SZMMSZ4687T1G, SZMMSZ4687T3G",
            "BZX84C4V7LT1G, BZX84C4V7LT3G",             // bzx84c2v4lt1-d.pdf
            "SBAS16LT1G, SBAS16LT3G",                   // bas16lt1-d.pdf
            "MMBZ5231BLT1G, MMBZ5231BLT3G",             // mmbz5221blt1-d.pdf
            "1N5338BG, 1N5338BRLG",                     // 1n5333b-d.pdf: box vs tape and reel
            "MC74HC00ADG, MC74HC00ADR2G",               // mc74hc00a-d.pdf: rail vs reel, SOIC-14
            "MC74HC244ADTG, MC74HC244ADTR2G",
            "MC74LCX245DWG, MC74LCX245DWR2G",           // mc74lcx00-d.pdf scheme
            "MC14017BDG, MC14017BDR2G",                 // mc14017b-d.pdf
            "MC33078P, MC33078PG",                      // mc33078-d.pdf
            "LM393DG, LM393DR2G",                       // lm393-d.pdf
            "MC78M05CDTG, MC78M05CDTRKG",               // mc78m00-d.pdf
            "MC78L05ABPG, MC78L05ABPRMG",               // mc78l00a-d.pdf: bag vs ammo pack
            "LM2931AZ-5.0G, LM2931AZ-5.0RPG",           // lm2931-d.pdf
            // Diodes Incorporated reel size
            "DMN2310U-7, DMN2310U-13",                  // DMN2310U.pdf: 7 inch vs 13 inch reel
            "BSS123-7-F, BSS123-13-F",
            "MMBT3904-7-F, MMBT3904-13-F",              // MMBT3904.pdf
            "1N4148-A, 1N4148-T",                       // ds12019.pdf
            // ST
            "STTH1L06, STTH1L06RL",                     // stth1l06.pdf
            "M24C64-RMN6P, M24C64-RMN6TP",              // m24c64-f.pdf: T tape and reel, P or G ECOPACK2
            "M24C64-RMN6TP, M24C64-RMN6TG",
            "M24256-BWMN6P, M24256-BWMN6TP",
            // Microchip: T before the temperature range
            "MCP6002-I/SN, MCP6002T-I/SN",
            "MCP6002-I/MS, MCP6002T-I/MS",
            "MCP6004-I/SL, MCP6004T-I/SL",
            "93AA46B-I/SN, 93AA46BT-I/SN",
            // GigaDevice
            "GD25Q64CSIG, GD25Q64CSIGR",
            "GD25Q64CSIGR, GD25Q64CSIGT",
            // Vishay, Infineon
            "IRL540PbF, IRL540PbF-BE3",
            "Si2301CDS-T1-E3, Si2301CDS-T1-GE3",
            "IRLML2502PbF, IRLML2502TRPbF",
            "PTN1206E1002BBT1, PTN1206E1002BBT5",
            // TI package option addenda
            "CSD25402Q3A, CSD25402Q3AT",
            "TLV75507PDQNR, TLV75507PDQNT",
            "TPS5430DDA, TPS5430DDAR",
            "LM2576S-5.0/NOPB, LM2576SX-5.0/NOPB",
            "LM2940CS-12/NOPB, LM2940CSX-12/NOPB",
            "SN74HC00N, SN74HC00NE4",                   // sn74hc00.pdf: Active rows, same PDIP 14, 25 per tube
            "SN74HC00DR, SN74HC00DRG4",
            // KEMET, AVX
            "T491A475K010AT, T491A475K010AT7280",       // KEM_T2005_T491.pdf: blank 7 inch, 7280 13 inch reel
            "TPSB107M004R0200, TPSB107M004S0200",       // TPS.pdf: R 7 inch, S 13 inch reel, pure tin
            "08055C103MAT2A, 08055C103MAT4A",           // X7RDielectric.pdf: 2 = 7 inch, 4 = 13 inch
    })
    void samePartAfterBase(String a, String b) {
        assertEquals(PackagingSuffix.base(a).toUpperCase(), PackagingSuffix.base(b).toUpperCase(), a + " / " + b);
    }

    @ParameterizedTest(name = "{0} is not {1}")
    @CsvSource({
            "DMN2310U-7, DMN2310U-8",                   // not a listed reel size
            "BAV99-13, BAV99-7",                        // no Diodes Inc rule for this family; -13 is not read as a reel
            "BYV27-200-13, BYV27-200-7",
            "1N4148-A, 1N4148-B",
            "MC74HC00ADG, MC74HC00ADTG",                // SOIC against TSSOP: package letters are kept
            "MC74HC245ADWG, MC74HC245ADG",              // wide SOIC against SOIC
            "MC78M05CDTG, MC78M12CDTG",                 // voltage
            "M24C64-RMN6P, M24C64-WMN6P",               // R = 1.8 V and W = 2.5 V are supply codes, not packaging
            "M24C64-RMN6P, M24C64-RDW6P",               // package (SO8N against TSSOP8)
            "GD25Q64CSIG, GD25Q64CSIS",                 // S = green plus SRP1 is a function code
            "GD25Q64CSIG, GD25Q64CSJG",                 // I and J are temperature ranges
            "MCP6001-I/OT, MCP6001RT-I/OT",             // R is a pinout variant, not packaging
            "MCP6001T-I/OT, MCP6001-I/OT",              // T is part of the orderable MCP6001T code (DS20001733L)
            "MCP6002-I/P, MCP6002T-I/P",                // tape and reel is not listed for PDIP
            "MCP6002-I/SN, MCP6002-E/SN",               // temperature grade
            "T491A475K010AT, T491A475K016AT7280",       // voltage differs
            "TPSB107M004R0200, TPSB107M004H0200",       // H = tin lead is a finish with other content
            "08055C103MAT2A, 08055C103KAT4A",           // tolerance differs
            "TLV75507PDQNR, TLV75509PDQNT",             // voltage differs
            "LM2576S-5.0/NOPB, LM2576SX-12/NOPB",       // voltage differs
            "TIP120, TIP121G",                          // device differs
            "BZX84C4V7LT1G, BZX84C5V1LT3G",             // voltage differs
    })
    void notTheSamePart(String a, String b) {
        assertNotEquals(PackagingSuffix.base(a).toUpperCase(), PackagingSuffix.base(b).toUpperCase(), a + " / " + b);
    }

    @ParameterizedTest(name = "{0} stays {0}")
    @CsvSource({
            "2N3904-13",        // Diodes Inc reel code is bound to Diodes MOSFET and MMBT patterns, not to an onsemi 2N3904
            "TIP120T1G",        // T1G is a code of the onsemi small-signal tables, not of the TIP120 table
            "1N4001-T",         // -T belongs to the Diodes 1N4148/1N4448 table only
            "LM324NE4",         // the N row of lm324.pdf is Obsolete: not dropped
            "DMN2310U-7-X",
            "MC74HC00ADX",
    })
    void otherFamilyOrUnknownCodeIsKept(String mpn) {
        assertEquals(mpn, PackagingSuffix.base(mpn));
    }

    @Test
    void tiOrderableTableIsLoaded() {
        // a code of the table, with its package letters kept
        assertEquals("SN74LVC1G00DBV", PackagingSuffix.base("SN74LVC1G00DBVR"));
        assertEquals(PackagingSuffix.base("SN74LVC1G00DBVT"), PackagingSuffix.base("SN74LVC1G00DBVR"));
        // the DCK package is another body: not the same device as DBV
        assertNotEquals(PackagingSuffix.base("SN74LVC1G00DBVR"), PackagingSuffix.base("SN74LVC1G00DCKR"));
    }
}
