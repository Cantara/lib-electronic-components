package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.MPNUtils;
import no.cantara.electronic.component.lib.PatternRegistry;
import no.cantara.electronic.component.lib.similarity.config.SimilarityProfile;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Hostile pairs for {@link MosfetSimilarityCalculator}: MOSFETs that are not interchangeable and must not score as a
 * replacement, asserted at two levels: the calculator called directly, and {@link MPNUtils#calculateSimilarity}.
 *
 * <p>The first argument is the original, the second the candidate replacement. The ratings in the comments are from
 * the manufacturer datasheets cited in {@code MosfetPartNumberDecoder}.</p>
 */
class MosfetHostilePairTest {

    private final MosfetSimilarityCalculator calculator = new MosfetSimilarityCalculator();

    private double direct(String original, String candidate) {
        return calculator.calculateSimilarity(original, candidate, new PatternRegistry());
    }

    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @DisplayName("A mismatch on channel, voltage or current gives 0.0, direct and through MPNUtils")
    @CsvSource(delimiter = '|', value = {
            "IRF3205   | IRF520    | 110 A original, 9.2 A candidate",
            "IRF520    | IRF3205   | 100 V original, 55 V candidate",
            "IRF530    | IRF5305   | N-channel 100 V, P-channel 55 V",
            "IRF5305   | IRF530    | P-channel, N-channel",
            "IRF540N   | IRF9540N  | N-channel, P-channel",
            "IRF9540N  | IRF540N   | P-channel, N-channel",
            "IRF530    | IRF9530   | N-channel, P-channel",
            "IRF540    | IRF4905   | N-channel 100 V, P-channel 55 V",
            "IRF4905   | IRF540    | P-channel, N-channel",
            "IRFZ44N   | IRF4905   | N-channel, P-channel",
            "FDS6680A  | FDS4435BZ | N-channel, P-channel",
            "FDS4435BZ | FDS6680A  | P-channel, N-channel",
            "IRF540    | IRF530    | 28 A original, 14 A candidate",
            "IRF520    | IRF510    | 9.2 A original, 5.6 A candidate",
            "IRF540N   | IRF540    | 33 A and 44 mOhm original, 28 A and 77 mOhm candidate",
            "IRF530N   | IRF530    | 17 A and 90 mOhm original, 14 A and 160 mOhm candidate",
            "IRF530N   | FQP30N06  | 100 V original, 60 V candidate",
            "FQP30N06  | IRF530N   | 30 A original, 17 A candidate",
            "IRF540    | FQP50N06  | 100 V original, 60 V candidate",
            "FQP50N06  | IRF540    | 50 A original, 28 A candidate",
            "IRF640    | FQP44N10  | 200 V original, 100 V candidate",
            "FQP44N10  | IRF640    | 43.5 A original, 18 A candidate",
            "STP55NF06 | IRF540N   | 50 A original, 33 A candidate",
            "IRF540N   | STP55NF06 | 100 V original, 60 V candidate",
            "STP80NF70 | STP55NF06 | 68 V 98 A original, 60 V 50 A candidate",
    })
    void criticalMismatchIsZero(String original, String candidate, String why) {
        assertEquals(0.0, direct(original, candidate), 1e-9, "direct: " + why);
        assertEquals(0.0, MPNUtils.calculateSimilarity(original, candidate), 1e-9, "MPNUtils: " + why);
    }

    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @DisplayName("A slightly lower rating or another package stays below the replacement minimum, direct and through MPNUtils")
    @CsvSource(delimiter = '|', value = {
            "IRF530    | FQP13N10  | 14 A original, 12.8 A candidate",
            "FQP30N06  | IRF3205   | 60 V original, 55 V candidate",
            "FQP47P06  | IRF4905   | P-channel, 60 V original, 55 V candidate",
            "STP55NF06 | IRF3205   | 60 V original, 55 V candidate",
            "FQP50N06  | IRFZ44N   | 60 V 50 A original, 55 V 49 A candidate",
            "FDS6680A  | IRF3205   | SO-8 original, TO-220 candidate",
            "FDS6680A  | STP80NF70 | SO-8 original, TO-220 candidate",
            "FDS4435BZ | IRF4905   | SO-8 original, TO-220 candidate",
    })
    void lowerRatingOrOtherPackageIsBelowMinimum(String original, String candidate, String why) {
        double minimum = SimilarityProfile.REPLACEMENT.getMinimumScore();
        double d = direct(original, candidate);
        assertTrue(d < minimum, "direct " + d + ": " + why);
        double f = MPNUtils.calculateSimilarity(original, candidate);
        assertTrue(f < minimum, "MPNUtils " + f + ": " + why);
    }

    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @DisplayName("A part whose ratings are not in a cited datasheet table is never a replacement for a known one")
    @CsvSource(delimiter = '|', value = {
            "IRF530    | STF530    | no ST datasheet for an STF530 was found",
            "STF530    | IRF530    | no ST datasheet for an STF530 was found",
            "IRF540    | STF540    | no ST datasheet for an STF540 was found",
            "FQP50N06  | FQP50N06L | the L part is a separate logic-level device with its own datasheet",
            "FQP50N06L | FQP50N06  | a standard-level gate cannot replace a logic-level one",
            "FQP13N10  | FQP13N10L | the L part is a separate logic-level device with its own datasheet",
            "IRF540N   | IRF540NS  | the S part is the D2PAK version, not in the table",
            "IRF540N   | IRF540Z   | another device, not in the table",
    })
    void unknownAgainstKnownIsZero(String original, String candidate, String why) {
        assertEquals(0.0, direct(original, candidate), 1e-9, "direct: " + why);
        assertEquals(0.0, MPNUtils.calculateSimilarity(original, candidate), 1e-9, "MPNUtils: " + why);
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @DisplayName("Two part numbers without a cited datasheet entry are capped at 0.4, whatever their digits say")
    @CsvSource(delimiter = '|', value = {
            "FDS6680   | FDS4435",
            "FDS4435   | FDS6680",
            "IRF1404   | IRF1405",
            "IRF1405   | IRF1404",
            "IRFB3077  | IRFB4227",
            "IRL7833   | IRL2203N",
            "STP20N20  | STD20N20",
            "FQP9N25   | FQP19P10",
            "IRFP150N  | IRFP260N",
    })
    void undecodedPairsAreCapped(String original, String candidate) {
        double d = direct(original, candidate);
        assertTrue(d <= UndecodedPartScore.CAP + 1e-9, "direct " + d);
        assertEquals(UndecodedPartScore.score(original, candidate), d, 1e-9, "direct is the capped string score");
        double f = MPNUtils.calculateSimilarity(original, candidate);
        assertTrue(f <= UndecodedPartScore.CAP + 1e-9, "MPNUtils " + f);
    }

    @Test
    @DisplayName("The same part number in another case is the same part, also when no datasheet entry exists")
    void samePartNumberInAnotherCase() {
        assertEquals(1.0, direct("IRF1404", "irf1404"), 1e-9);
        assertEquals(1.0, direct(" IRF1404 ", "IRF1404"), 1e-9);
        assertEquals(1.0, direct("IRF1404", "IRF1404"), 1e-9);
        assertEquals(1.0, direct("irf540n", "IRF540N"), 1e-9);
        assertEquals(1.0, MPNUtils.calculateSimilarity("IRF1404", "irf1404"), 1e-9);
        assertEquals(1.0, MPNUtils.calculateSimilarity("IRF1404", "IRF1404"), 1e-9);
    }

    @Test
    @DisplayName("SiHF530-GE3 is an order code on the Vishay IRF530 datasheet: same device for the calculator")
    void vishaySihfOrderCode() {
        assertEquals(1.0, direct("IRF530", "SIHF530-GE3"), 1e-9);
        assertEquals(1.0, direct("SiHF530-GE3", "IRF530PBF"), 1e-9);
        // Through MPNUtils this pair is 0.0 before any calculator runs: the type detector does not know
        // SIHF530-GE3 (ComponentTypeDetector.determineComponentType gives null). That is outside this calculator.
        assertEquals(0.0, MPNUtils.calculateSimilarity("IRF530", "SIHF530-GE3"), 1e-9);
    }

    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @DisplayName("The same device under another documented order code, and documented upgrades, score 0.9 or more")
    @CsvSource(delimiter = '|', value = {
            "IRF530    | IRF530PBF      | lead-free order code on the Vishay IRF530 datasheet",
            "IRF530PBF | IRF530         | same device",
            "IRF520    | IRF520PBF-BE3  | lead-free and halogen-free order code on the Vishay IRF520 datasheet",
            "IRF540N   | IRF540NPBF     | Infineon IRF540NPbF datasheet",
            "IRF540NPBF| irf540n        | same device, lower case",
            "IRF3205   | IRF3205PBF     | Infineon IRF3205PbF datasheet",
            "IRF9540N  | IRF9540NPBF    | Infineon IRF9540NPbF datasheet",
            "IRF540    | IRF540N        | same 100 V, 28 A to 33 A, 77 to 44 mOhm, same package",
            "IRF530    | IRF530N        | same 100 V, 14 A to 17 A, 160 to 90 mOhm, same package",
            "IRF530    | IRF540         | same 100 V, 14 A to 28 A, 160 to 77 mOhm, same package",
            "IRF9530   | IRF9540        | P-channel, same 100 V, 12 A to 19 A, 0.30 to 0.20 Ohm",
            "IRFZ44N   | IRF3205        | same 55 V, 49 A to 110 A, 17.5 to 8 mOhm, same package",
    })
    void equivalentsStayHigh(String original, String candidate, String why) {
        double d = direct(original, candidate);
        assertTrue(d >= 0.9, "direct " + d + ": " + why);
        double f = MPNUtils.calculateSimilarity(original, candidate);
        assertTrue(f >= 0.9, "MPNUtils " + f + ": " + why);
    }
}
