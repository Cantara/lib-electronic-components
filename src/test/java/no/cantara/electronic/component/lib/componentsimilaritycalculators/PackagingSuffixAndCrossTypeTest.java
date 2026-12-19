package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.MPNUtils;
import no.cantara.electronic.component.lib.PatternRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The shared packaging-suffix rule ({@link PackagingSuffix}), the shared same-text rule and the cross-type rule of
 * {@link UndecodedPartScore}. Each positive pair names the manufacturer document that lists the suffix.
 */
class PackagingSuffixAndCrossTypeTest {

    private static final PatternRegistry REGISTRY = new PatternRegistry();

    // ---- base(): table-driven, family-specific, never guesses ----

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "2N3904BU, 2N3904",               // onsemi 2N3904 ordering table
            "2N3904TFR, 2N3904",
            "2N3906RL1G, 2N3906",              // onsemi 2N3906 ordering table
            "2N3906RLRPG, 2N3906",
            "BC547ARLG, BC547A",               // onsemi BC546 ordering table
            "BC548BZL1G, BC548B",
            "1N4001RLG, 1N4001",               // onsemi 1N4001 ordering table
            "1N4007G, 1N4007",
            "2N7002KT7G, 2N7002K",             // onsemi 2N7002K ordering table
            "1N4148-TAP, 1N4148",              // Vishay 1N4148 ordering code column
            "1N4148TR, 1N4148",
            "BAT54-V-GS18, BAT54-V",           // Vishay BAT54-V ordering code column
            "BAT54A-V-GS08, BAT54A-V",
            "1N4736AP-TP, 1N4736AP",           // Micro Commercial DO-41 zener ordering information
            "1N4764A-BP, 1N4764A",
            "2n3904bu, 2N3904",                // case does not matter
    })
    void tableSuffixIsDropped(String mpn, String base) {
        assertEquals(base, PackagingSuffix.base(mpn));
    }

    @ParameterizedTest(name = "{0} stays {0}")
    @CsvSource({
            "2N3904-TP",       // no cited document lists this code for the 2N3904: never guessed
            "2N3904G",         // G is a code of the onsemi 2N3906 table, not of the 2N3904 table
            "2N3906BU",        // BU is a code of the 2N3904 table, not of the 2N3906 table
            "1N4148G",         // G is onsemi 1N400x: not leaked to a Vishay 1N4148
            "1N4148-TP",       // -TP is Micro Commercial: not leaked to a Vishay 1N4148
            "1N4733-TP",       // 1N4733 is outside the verified Micro Commercial range 1N4736A..1N4764A
            "1N4148-TR",       // Vishay prints 1N4148TR and 1N4148-TAP, not 1N4148-TR
            "BC546BXX",
            "2N7002KT5G",
            "LM324NE4",        // TI lm324.pdf lists LM324N and LM324NE4 but the N row is Obsolete: not dropped
            "LM358PE3",        // TI E3: the table row is Obsolete and E3 is not verified
    })
    void unknownOrOtherFamilySuffixIsKept(String mpn) {
        assertEquals(mpn, PackagingSuffix.base(mpn));
    }

    // ---- regression pairs from the consolidation ----

    @ParameterizedTest(name = "{0} vs {1} is the same device")
    @CsvSource({
            "BAT54-V-GS18, BAT54-V-GS08",
            "BAT54A-V-GS18, BAT54A-V-GS08",
            "2N7002KT1G, 2N7002KT7G",
            "2N3904, 2N3904BU",
            "1N4001G, 1N4001RLG",
            "1N4148-TAP, 1N4148TR",
            "1N4736A, 1N4736A-TP",
    })
    void packagingOnlyDifferenceIsOne(String a, String b) {
        assertEquals(1.0, MPNUtils.calculateSimilarity(a, b), 1e-9);
        assertEquals(1.0, MPNUtils.calculateSimilarity(b, a), 1e-9);
    }

    @ParameterizedTest(name = "{0} vs {1} is still no match")
    @CsvSource({
            "2N3904, 2N3904-TP",
            "1N4148, 1N4148-TR",
            "2N3904, 2N3906",
    })
    void unverifiedSuffixIsStillAMismatch(String a, String b) {
        assertTrue(MPNUtils.calculateSimilarity(a, b) < 0.75, a + " vs " + b);
    }

    @Test
    @DisplayName("Murata GRM: B1 is the JIS B dielectric, so packaging codes D/J/L/T give the same part")
    void murataPackagingCodes() {
        for (String code : new String[]{"J", "L", "T"}) {
            assertEquals(1.0, MPNUtils.calculateSimilarity("GRM188B11H102KA01D", "GRM188B11H102KA01" + code), 1e-9);
        }
    }

    // ---- same text is one rule for every calculator ----

    @Test
    void sameTextIsOneForEveryCalculator() {
        assertEquals(1.0, new DiodeSimilarityCalculator().calculateSimilarity("BAT54-V", " bat54-v ", REGISTRY));
        assertEquals(1.0, new ResistorSimilarityCalculator().calculateSimilarity("XYZ", "xyz", REGISTRY));
        assertEquals(1.0, new CapacitorSimilarityCalculator().calculateSimilarity("XYZ", "xyz", REGISTRY));
    }

    // ---- cross-type undecoded is 0.0 ----

    @Test
    void crossTypeUndecodedIsZero() {
        assertEquals(0.0, UndecodedPartScore.score("irf9530", "CY62128ELL-45SXI"));
        assertEquals(0.0, UndecodedPartScore.score("GRM188R71H104KA93D", "AS6C4008-55PCN"));
        assertEquals(0.0, MPNUtils.calculateSimilarity("irf9530", "CY62128ELL-45SXI"));
    }

    @Test
    void sameTypeUndecodedKeepsTheCappedStringScore() {
        double s = UndecodedPartScore.score("CY62128ELL-45SXI", "CY62128ELL-55SXI");
        assertTrue(s > 0.0 && s <= UndecodedPartScore.CAP, "score " + s);
    }
}
