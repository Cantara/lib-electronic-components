package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The {@link PackagingSuffix} rules added for the regulator ordering tables (the document is named in the class). */
class VoltageRegulatorPackagingSuffixTest {

    @ParameterizedTest(name = "{0} -> {1}")
    @DisplayName("Packaging codes of the cited ordering tables are dropped")
    @CsvSource({
            "MC7805CTG, MC7805CT",
            "MC7805CD2TG, MC7805CD2T",
            "MC7805CD2TR4G, MC7805CD2T",
            "MC7805BDTG, MC7805BDT",
            "MC7805BDTRKG, MC7805BDT",
            "MC7808AEBTG, MC7808AEBT",
            "MC7905ACD2TR4G, MC7905ACD2T",
            "MC7912BTG, MC7912BT",
            "LM317TG, LM317T",
            "LM317BD2TR4G, LM317BD2T",
            "LM317D2TG, LM317D2T",
            "L7805CD2T-TR, L7805CD2T",
            "L7805CDT-TR, L7805CDT",
            "L78L05ABD-TR, L78L05ABD",
            "L78L05ACD13TR, L78L05ACD13",
            "L78L05ACZ-AP, L78L05ACZ",
            "L78L05ACZTR, L78L05ACZ",
            "L78L05ACUTR, L78L05ACU",
            "AP2112K-3.3TRG1, AP2112K-3.3",
            "AP2112R5A-1.8TRG1, AP2112R5A-1.8",
    })
    void dropsDocumentedCodes(String mpn, String base) {
        assertEquals(base, PackagingSuffix.base(mpn));
    }

    @ParameterizedTest
    @DisplayName("Codes no table lists for that device are not dropped")
    @ValueSource(strings = {"MC7805CTR4G", "MC7805CD2TRKG", "MC7805CDTR4G", "MC7805CTGX", "LM317TR4G",
            "L7805CVTR", "L78L05ACZ-XX", "AP2112K-3.3TR", "LM1117MPX-3.3/NOPB", "MC7805CK"})
    void keepsUnknownSuffixes(String mpn) {
        assertEquals(mpn, PackagingSuffix.base(mpn));
    }
}
