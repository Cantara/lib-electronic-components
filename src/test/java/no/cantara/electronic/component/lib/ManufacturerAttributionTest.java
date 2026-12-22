package no.cantara.electronic.component.lib;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * {@link MPNUtils#getManufacturer} must not name a maker for numbers that many makers sell, and must name the maker
 * where the maker's own numbering document defines the number. Samples and near-misses come from the documents named
 * in {@link MultiSourceNumbers} and {@link ManufacturerNumberingRules}.
 */
class ManufacturerAttributionTest {

    @ParameterizedTest
    @ValueSource(strings = {
            // JEDEC / JEITA / Pro Electron registered numbers
            "1N4148", "1N4148WS", "1N4007", "1N4007-E3/54", "1N4728A", "1N5819", "2N7002", "2N3904", "2N3904RLRAG",
            "2SC5200", "2SA1943", "BC847B", "BC817-40,215", "BC807",
            // second-sourced house numbers
            "MMBT3904", "MMBT2222A", "PN2222A", "BSS138", "BSS123", "BSS84", "BS170", "BAT54", "BAT54S-7-F", "BAS16",
            "BAV99", "BAV70", "LM317T", "LM324N", "LM339DR", "LM358DT", "NE555DR", "TL431ACDBZR", "TL072CDR",
            "TIP120", "TIP125G", "SMAJ58A",
            // shapes where the prefix guess was measured to be wrong
            "CC0402JRNPO9BN100", "CC0603KRX7R9BB102", "MCP6022-I/P", "MCP1402T-E/OT", "SMBJ33CA", "SMCJ15CA",
            "0015912120", "1744057-2", "22-28-4034", "BAT43"})
    void numbersThatSeveralMakersSellNameNoMaker(String mpn) {
        assertEquals(ComponentManufacturer.UNKNOWN, MPNUtils.getManufacturer(mpn), mpn);
    }

    @ParameterizedTest
    @CsvSource({
            "SI7149ADP-T1-GE3, VISHAY", "SIP32510DT-T1-GE3, VISHAY", "SIS472DN-T1-GE3, VISHAY", "ILD207T, VISHAY",
            "ILD205T, VISHAY", "NTCS0402E3103FL1T, VISHAY",
            "SFH 203 FA, OSRAM", "SFH 213, OSRAM", "SFH4550, OSRAM",
            "LD1117S33TR, ST", "LD1117V33, ST", "LSM303CTR, ST",
            "SIT1533AI-H4-DCC-32.768E, SITIME",
            "AT25DF321A-SH-B, RENESAS", "AT25SF041-SSHD-B, RENESAS",
            "A1324LUA-T, ALLEGRO", "A4988SETTR-T, ALLEGRO", "A3967SLBTR-T, ALLEGRO",
            "LP2985-33DBVR, TI", "LP5907MFX-3.3/NOPB, TI", "TCA9548APWR, TI", "TPD2E001DRLR, TI", "ADS1115IDGST, TI",
            "C0805C104K5RACTU, KEMET", "C1206C106M4RACTU, KEMET",
            "SXH-001T-P0.6, JST", "SVH-21T-P1.1, JST", "SPH-002T-P0.5S, JST",
            "PEC11R-4215F-S0024, BOURNS", "PEC11R-4215K-N0024, BOURNS"})
    void numbersDefinedByTheMakersOwnDocumentNameThatMaker(String mpn, ComponentManufacturer expected) {
        assertEquals(expected, MPNUtils.getManufacturer(mpn), mpn);
    }

    @ParameterizedTest
    @CsvSource({
            // near-misses named in the documents: a rule must not claim them
            "SI5351A-B-GT, VISHAY", "SI7149ADP, VISHAY", "NTC0402E3103FL1T, VISHAY", "ILD74, VISHAY",
            "SFH, OSRAM", "AMS1117-3.3, ST", "LM1117MPX-3.3, ST", "NCP1117ST33T3G, ST",
            "AT25640B-SSHL-T, RENESAS", "A1234, ALLEGRO", "ADS1115, ALLEGRO",
            "C1005X5R0J475K050BC, KEMET", "CC0603KRX7R9BB102, KEMET", "C1608C0G1H101J080AA, KEMET",
            "PEC11R-5215F-S0024, BOURNS", "PEC11-4215F-S0024, BOURNS", "XHP-2, JST", "PH, JST"})
    void nearMissesAreNotClaimed(String mpn, ComponentManufacturer notExpected) {
        assertNotEquals(notExpected, MPNUtils.getManufacturer(mpn), mpn);
    }

    @ParameterizedTest
    @ValueSource(strings = {"6100000000", "6200000000", "430000", "550000"})
    void documentedNumericConnectorRulesKeepTheirAnswers(String mpn) {
        assertNotEquals(ComponentManufacturer.UNKNOWN, MPNUtils.getManufacturer(mpn), mpn);
    }

    @Test
    void fuseNumbersWithLettersAreNotNumericOnly() {
        assertNotEquals(ComponentManufacturer.UNKNOWN, MPNUtils.getManufacturer("0451001.MRL"));
    }

    @Test
    void everyAnsweredRuleNamesItsSource() {
        for (String mpn : new String[] {"1N4148", "2N7002", "BC847B", "LM317T", "SI7149ADP-T1-GE3", "SFH 203 FA",
                "LD1117V33", "PEC11R-4215F-S0024", "CC0402JRNPO9BN100", "MCP6022-I/P", "0015912120"}) {
            String normalised = MPNUtils.normalize(mpn);
            String source = MultiSourceNumbers.sourceFor(normalised);
            if (source.isEmpty()) {
                source = ManufacturerNumberingRules.sourceFor(normalised);
            }
            assertTrue(source.length() > 40, mpn + " has no recorded source");
        }
    }

    @Test
    void theDecodingFamilyIsStillAvailableForTypeAndSimilarity() {
        // fromMPN selects the decoding family and type detection depends on it; only getManufacturer changed.
        assertNotEquals(ComponentManufacturer.UNKNOWN, ComponentManufacturer.fromMPN("1N4001"));
        assertTrue(MPNUtils.calculateSimilarity("1N4001", "1N4002") > 0.5);
    }
}
