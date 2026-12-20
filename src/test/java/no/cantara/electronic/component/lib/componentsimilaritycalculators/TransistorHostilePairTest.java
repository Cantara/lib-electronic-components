package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.MPNUtils;
import no.cantara.electronic.component.lib.PatternRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pairs of transistors that are not interchangeable, and pairs that are, asserted at two levels: the calculator
 * called directly and the {@link MPNUtils#calculateSimilarity} facade.
 *
 * <p>The reason each pair differs is in the datasheet named in the row (see the URLs in
 * {@link TransistorPartNumberDecoder}). Some pairs never reach the transistor calculator through the facade,
 * because the type detector does not classify them as transistors (BD139 is detected as a ROHM voltage regulator,
 * TIP31C and 2SC945 get no type): the facade answer for those is 0.0 for a reason that has nothing to do with the
 * calculator, so only the direct assertion proves anything for them. They are asserted at both levels anyway, so
 * that a later detector fix cannot turn them into a high score unnoticed.</p>
 */
class TransistorHostilePairTest {

    /** Nothing that is not a replacement may reach this. REPLACEMENT profile minimum is far above it. */
    private static final double NOT_A_REPLACEMENT = UndecodedPartScore.CAP;

    private final TransistorSimilarityCalculator calculator = new TransistorSimilarityCalculator();

    private double direct(String a, String b) {
        return calculator.calculateSimilarity(a, b, new PatternRegistry());
    }

    @ParameterizedTest(name = "{0} vs {1}: {2}")
    @DisplayName("NPN against PNP is 0.0, both directions, direct and through the facade")
    @CsvSource({
            "BD139,   BD140,   ST BD135-BD140 datasheet: BD139 NPN and BD140 PNP",
            "BD135,   BD136,   ST BD135-BD140 datasheet: BD135 NPN and BD136 PNP",
            "TIP31C,  TIP32C,  onsemi TIP31/TIP32 datasheet: TIP31C NPN and TIP32C PNP",
            "TIP41C,  TIP42C,  onsemi TIP41/TIP42 datasheet: TIP41C NPN and TIP42C PNP",
            "TIP29A,  TIP30A,  onsemi TIP29/TIP30 datasheet: TIP29A NPN and TIP30A PNP",
            "2SC945,  2SA733,  JIS C 7012: 2SC is NPN and 2SA is PNP",
            "2SC1815, 2SA1015, JIS C 7012: 2SC is NPN and 2SA is PNP",
            "2SC5200, 2SA1943, JIS C 7012: 2SC is NPN and 2SA is PNP",
            "2N3904,  2N3906,  onsemi 2N3903/2N3904 and 2N3906 datasheets",
            "2N4401,  2N4403,  onsemi 2N4401 and 2N4403 datasheets",
            "2N5550,  2N5401,  onsemi 2N5550 (NPN) and 2N5401 (PNP) datasheets",
            "BC547,   BC557,   onsemi BC546-BC550 (NPN) and BC556-BC558 (PNP) datasheets",
            "BC547B,  BC557B,  onsemi BC546-BC550 (NPN) and BC556-BC558 (PNP) datasheets",
            "BC847B,  BC857B,  onsemi BC846-BC850 (NPN) and BC856-BC859 (PNP) datasheets",
            "BC337,   BC327,   Diotec BC337/BC338 (NPN) and BC327/BC328 (PNP) datasheets",
            "BC817-25, BC807-25, onsemi BC817 (NPN) and BC807 (PNP) datasheets",
            "MPSA42,  MPSA92,  onsemi MPSA42 (NPN) and MPSA92 (PNP) datasheets",
            "MPSA06,  MPSA56,  onsemi MPSA05/06/55/56 datasheet",
            "PN2222A, PN2907,  onsemi PN2222A (NPN) and PN2907 (PNP) datasheets",
            "2N2222A, 2N2907A, ST 2N2222A (NPN) and 2N2907A (PNP) datasheets",
    })
    void oppositePolarity(String a, String b, String why) {
        assertEquals(0.0, direct(a, b), 1e-9, "direct " + a + " -> " + b + ": " + why);
        assertEquals(0.0, direct(b, a), 1e-9, "direct " + b + " -> " + a + ": " + why);
        assertEquals(0.0, MPNUtils.calculateSimilarity(a, b), 1e-9, "facade " + a + " -> " + b + ": " + why);
        assertEquals(0.0, MPNUtils.calculateSimilarity(b, a), 1e-9, "facade " + b + " -> " + a + ": " + why);
    }

    @ParameterizedTest(name = "{0} replaced by {1}: {2}")
    @DisplayName("A replacement with a lower documented rating is 0.0, direct and through the facade")
    @CsvSource({
            "BC546,   BC548,   VCEO 65 V replaced by 30 V (onsemi BC546-BC550)",
            "BC547,   BC548,   VCEO 45 V replaced by 30 V (onsemi BC546-BC550)",
            "BC556,   BC558,   VCEO 65 V replaced by 30 V (onsemi BC556-BC558)",
            "BC846B,  BC848B,  VCEO 65 V replaced by 30 V (onsemi BC846-BC850)",
            "2N4401,  2N3904,  IC 600 mA replaced by 200 mA (onsemi 2N4401 and 2N3904)",
            "PN2222A, 2N3904,  IC 1 A replaced by 200 mA (onsemi PN2222A and 2N3904)",
            "2N5550,  2N3904,  VCEO 140 V replaced by 40 V (onsemi 2N5550 and 2N3904)",
            "MPSA42,  MPSA06,  VCEO 300 V replaced by 80 V (onsemi MPSA42 and MPSA06)",
            "TIP31C,  TIP31A,  VCEO 100 V replaced by 60 V (onsemi TIP31/TIP32)",
            "TIP41C,  TIP31C,  IC 6 A replaced by 3 A (onsemi TIP41 and TIP31)",
            "BD139,   BD135,   VCEO 80 V replaced by 45 V (onsemi BD135/137/139)",
            "BC337,   BC338,   VCEO 45 V replaced by 25 V (Diotec BC337/BC338)",
            "BC337,   BC547,   IC 800 mA replaced by 100 mA (Diotec BC337 and onsemi BC547)",
    })
    void lowerRating(String original, String candidate, String why) {
        assertEquals(0.0, direct(original, candidate), 1e-9, "direct: " + why);
        assertEquals(0.0, MPNUtils.calculateSimilarity(original, candidate), 1e-9, "facade: " + why);
    }

    @ParameterizedTest(name = "{0} vs {1}: {2}")
    @DisplayName("Not a replacement: below the cap in both directions, direct and through the facade")
    @CsvSource({
            "2N7000,  2N7002,  MOSFETs under a JEDEC 2N number: nothing is decoded so nothing is known",
            "2N3904,  BC547B,  IC 200 mA against 100 mA one way and VCEO 45 V against 40 V the other",
            "2N3904,  PN3904,  no PN3904 document was found: one side is unknown",
            "2SC945,  2SC1815, same JIS polarity but no ratings are known from the number",
            "2N3904,  2N3904X, the suffix X is in no ordering table: not decoded",
            "BC847B,  BC847BW, the W suffix is another package (SOT-323) and is not decoded",
            "BC847B,  BC847BPN, BC847BPN is an NPN/PNP double transistor and is not decoded",
            "TIP31C,  TIP120,  TIP120 is a Darlington and is not in the tables",
            "BD139,   BD9215AFV, a ROHM regulator that starts with BD",
    })
    void notAReplacement(String a, String b, String why) {
        assertTrue(direct(a, b) <= NOT_A_REPLACEMENT, "direct " + a + " -> " + b + " = " + direct(a, b) + ": " + why);
        assertTrue(direct(b, a) <= NOT_A_REPLACEMENT + 0.35 && direct(b, a) < 0.75,
                "direct " + b + " -> " + a + " = " + direct(b, a) + ": " + why);
        assertTrue(MPNUtils.calculateSimilarity(a, b) < 0.75,
                "facade " + a + " -> " + b + " = " + MPNUtils.calculateSimilarity(a, b) + ": " + why);
        assertTrue(MPNUtils.calculateSimilarity(b, a) < 0.75,
                "facade " + b + " -> " + a + " = " + MPNUtils.calculateSimilarity(b, a) + ": " + why);
    }

    @ParameterizedTest(name = "{0} vs {1}: {2}")
    @DisplayName("Package not known for one side: held below the REPLACEMENT minimum of 0.75, both directions")
    @CsvSource({
            "2N2222A, PN2222A, the 2N2222A package differs by vendor (TO-18 at ST and TO-92 at Diotec)",
            "2N2222A, 2N4401,  the same: ratings match but the package of 2N2222A is not known",
    })
    void packageNotKnown(String a, String b, String why) {
        assertTrue(direct(a, b) < 0.75, "direct " + a + " -> " + b + " = " + direct(a, b) + ": " + why);
        assertTrue(direct(b, a) < 0.75, "direct " + b + " -> " + a + " = " + direct(b, a) + ": " + why);
        assertTrue(MPNUtils.calculateSimilarity(a, b) < 0.75, "facade: " + why);
        assertTrue(MPNUtils.calculateSimilarity(b, a) < 0.75, "facade: " + why);
    }

    @ParameterizedTest(name = "{0} vs {1}: {2}")
    @DisplayName("Same type with a documented ordering suffix stays at 0.9 or above, direct and through the facade")
    @CsvSource({
            "2N3904,  2N3904BU,    onsemi 2N3904/MMBT3904/PZT3904 ordering table: BU is bulk",
            "2N3904,  2N3904TA,    same table: TA is ammo",
            "2N3904,  2N3904TFR,   same table: TFR is tape and reel",
            "2N3904,  2N3904RLRAG, onsemi 2N3903/2N3904 ordering table: tape and reel and Pb-free",
            "2N3904,  2N3904-AP,   MCC 2N3904 ordering information: -AP is ammo packing and -BP is bulk",
            "2N3906,  2N3906G,     onsemi 2N3906 ordering table: G is Pb-free",
            "2N4401,  2N4401RLRAG, onsemi 2N4401 ordering table",
            "BC547B,  BC547BTA,    onsemi BC546-BC550 ordering table",
            "BC547C,  BC547CZL1G,  onsemi BC546/BC547/BC548 ordering table",
            "BC557B,  BC557BZL1G,  onsemi BC556-BC558 ordering table",
            "PN2222A, PN2222ATFR,  onsemi PN2222A ordering table",
            "BC847B,  BC847BLT1G,  onsemi BC846-BC850 ordering table (SOT-23)",
            "MPSA42,  MPSA42RLRAG, onsemi MPSA42 ordering table",
    })
    void sameTypeOtherPacking(String a, String b, String why) {
        assertTrue(direct(a, b) >= 0.9, "direct " + a + " -> " + b + " = " + direct(a, b) + ": " + why);
        assertTrue(direct(b, a) >= 0.9, "direct " + b + " -> " + a + " = " + direct(b, a) + ": " + why);
        assertTrue(MPNUtils.calculateSimilarity(a, b) >= 0.9,
                "facade " + a + " -> " + b + " = " + MPNUtils.calculateSimilarity(a, b) + ": " + why);
        assertTrue(MPNUtils.calculateSimilarity(b, a) >= 0.9,
                "facade " + b + " -> " + a + " = " + MPNUtils.calculateSimilarity(b, a) + ": " + why);
    }

    @ParameterizedTest(name = "{0} vs {1}: {2}")
    @DisplayName("Same type with a documented suffix, direct only (the detector does not route these to the calculator)")
    @CsvSource({
            "TIP31C,  TIP31CG,   onsemi TIP31/TIP32 ordering table: G is Pb-free",
            "BD139,   BD139G,    onsemi BD135/137/139 ordering table",
            // BD140 vs BD14016STU left this table: group 16 (hFE 100-250) is a narrower guaranteed range than the
            // ungrouped BD140 (40-250), so the ungrouped part is no replacement for it (see gainGroupRanges below).
            "BC337-25, BC337-25, Diotec BC337/BC338: the same gain group",
    })
    void sameTypeOtherPackingDirect(String a, String b, String why) {
        assertTrue(direct(a, b) >= 0.9, "direct " + a + " -> " + b + " = " + direct(a, b) + ": " + why);
        assertTrue(direct(b, a) >= 0.9, "direct " + b + " -> " + a + " = " + direct(b, a) + ": " + why);
    }

    @ParameterizedTest(name = "{0} replaced by {1}: {2}")
    @DisplayName("Different hFE group, or an ungrouped part replacing a grouped one, is held below 0.75")
    @CsvSource({
            "BD139-10, BD139-16, ST BD135/136/139/140: group 10 is hFE 63-160, group 16 is 100-250",
            "BD139-16, BD139-10, ST BD135/136/139/140: group 16 is hFE 100-250, group 10 is 63-160",
            "BD140-16, BD140-10, ST BD135/136/139/140: PNP groups 16 (100-250) and 10 (63-160)",
            "BD139-16, BD139,    ST BD135/136/139/140: ungrouped is hFE 40-250, wider than group 16 (100-250)",
            "BD14016STU, BD140STU, onsemi BD136/138/140 ordering table: group 16 replaced by ungrouped 40-250",
    })
    void gainGroupRanges(String original, String candidate, String why) {
        assertTrue(direct(original, candidate) < 0.75,
                "direct = " + direct(original, candidate) + ": " + why);
    }

    @ParameterizedTest(name = "{0} replaced by {1}: {2}")
    @DisplayName("Same polarity and package with a higher documented rating is accepted (0.9 or above)")
    @CsvSource({
            "BC548,   BC547,   VCEO 30 V replaced by 45 V (onsemi BC546-BC550)",
            "BC548B,  BC546B,  VCEO 30 V replaced by 65 V and the same gain group",
            "BC558,   BC557,   VCEO 30 V replaced by 45 V (onsemi BC556-BC558)",
            "2N3904,  2N4401,  IC 200 mA replaced by 600 mA and the same 40 V and TO-92",
    })
    void higherRating(String original, String candidate, String why) {
        assertTrue(direct(original, candidate) >= 0.9,
                "direct = " + direct(original, candidate) + ": " + why);
        assertTrue(MPNUtils.calculateSimilarity(original, candidate) >= 0.9,
                "facade = " + MPNUtils.calculateSimilarity(original, candidate) + ": " + why);
    }

    @ParameterizedTest(name = "{0} replaced by {1}")
    @DisplayName("Higher rating, direct only (TIP and BD numbers do not reach the calculator through the facade)")
    @CsvSource({"TIP31A, TIP31C", "TIP29, TIP29C", "BD135, BD139", "BD136, BD140"})
    void higherRatingDirect(String original, String candidate) {
        assertTrue(direct(original, candidate) >= 0.9, "direct = " + direct(original, candidate));
    }
}
