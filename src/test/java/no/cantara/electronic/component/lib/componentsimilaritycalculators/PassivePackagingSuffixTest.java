package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/** The packaging rules of the passive vendors: a documented code is dropped, a code that is not listed is not. */
class PassivePackagingSuffixTest {

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "C3216X7R1H105KT,       C3216X7R1H105K",
            "C3216X7R1H105KB,       C3216X7R1H105K",
            "CL10B104KB8NNNC,       CL10B104KB8NNN",
            "293D107X9010D2WE3,     293D107X9010D",
            "293D107X9010D8T,       293D107X9010D",
            "T491X157K020AT7280,    T491X157K020AT",
            "ERA3AEB102V,           ERA3AEB102",
            "ERA-2AEB103X,          ERA-2AEB103",
            "ERA1AEB102C,           ERA1AEB102",
            "TNPW060310K0BEEA,      TNPW060310K0BE",
            "TNPW040210K0BEED,      TNPW040210K0BE",
            "TNPW060310K0BEEC,      TNPW060310K0BE",
            "MRS25000C1002FCT,      MRS25000C1002F",
            "PTN1206E1002BBT1,      PTN1206E1002BB",
            "RG1608P-103-B-T5,      RG1608P-103-B",
            "WR06X1002FTL,          WR06X1002F",
            "RMC10-103JT,           RMC10-103J",
    })
    void documentedCodesAreDropped(String mpn, String base) {
        assertEquals(base, PackagingSuffix.base(mpn));
    }

    @ParameterizedTest(name = "{0} stays")
    @CsvSource({
            "C3216X7R1H105KX",       // code not in the table
            "TNPW060310K0BEED",      // ED is the 0201/0402 reel, not listed for 0603
            "TNPW060310K0BYEC",      // EC is only listed for 25 and 50 ppm
            "PTN1206E1002BBTI",      // single-lot code is not listed
            "ERA-3AEB1002X",         // X is the 0402 code
            "T491X157K020AT7281",
    })
    void unlistedCodesStay(String mpn) {
        assertEquals(mpn, PackagingSuffix.base(mpn));
        assertNotEquals(null, PackagingSuffix.base(mpn));
    }
}
