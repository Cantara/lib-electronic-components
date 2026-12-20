package no.cantara.electronic.component.lib.truth;

import no.cantara.electronic.component.lib.PinCompatibility;
import no.cantara.electronic.component.lib.PinCompatibility.PinClass;
import no.cantara.electronic.component.lib.PinCompatibility.Result;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Classifies every row of {@code truth/compat-pairs.tsv} with the pin signatures and prints coverage, agreement and
 * every disagreement. The signatures come from the pin tables of the datasheets, not from these rows.
 *
 * <p>The human label of a row also weighs ratings and the device function; the model only sees footprint and pin
 * functions. Every disagreement is listed below with the reason, and the test fails if the set of disagreements
 * changes, so a changed signature cannot silently move a row.</p>
 */
class PinCompatibilityTest {

    /** Rows (by line number) where the model and the human label differ, with the reason. All were re-checked against the datasheets. */
    private static final Map<Integer, String> DISAGREEMENTS = new LinkedHashMap<>();

    static {
        String sameButRatings = "human D because ratings or device differ; pin tables are identical (model sees pins only): A";
        DISAGREEMENTS.put(35, sameButRatings + " (MCP1700 SOT-23 GND1 VOUT2 VIN3 = AP7333 SOT23R, quiescent current and Vin max differ)");
        DISAGREEMENTS.put(37, "human D (Vin max 16 V vs 5.5 V); model B: pin 4 BYP vs NC, both documents confirm that");
        DISAGREEMENTS.put(38, sameButRatings + " (MIC5205 pin 4 BYP, AP2210 pin 4 BYP/ADJ on the fixed version; Vin max differs)");
        DISAGREEMENTS.put(56, "human D (adjustable vs fixed, lead order differs); model B: the model has no fixed-versus-adjustable tag, "
                + "pins ADJ/VOUT/VIN vs VIN/GND/VOUT differ on the same TO-220 footprint");
        DISAGREEMENTS.put(60, sameButRatings + " (MCP6001 vs TLV271, SOT-23-5 OUT1 V-2 IN+3 IN-4 V+5)");
        DISAGREEMENTS.put(61, sameButRatings + " (MCP6001 vs TL071H)");
        DISAGREEMENTS.put(62, sameButRatings + " (TLV271 vs TL071H)");
        DISAGREEMENTS.put(63, sameButRatings + " (LMV321 vs MCP6001U, SOT-23-5 IN+1 V-2 IN-3 OUT4 V+5)");
        DISAGREEMENTS.put(88, sameButRatings + " (LM358 vs TL072, SOIC-8)");
        DISAGREEMENTS.put(89, sameButRatings + " (LM358 vs NE5532, SOIC-8)");
        DISAGREEMENTS.put(90, sameButRatings + " (TL072 vs NE5532, SOIC-8)");
        DISAGREEMENTS.put(91, sameButRatings + " (LM324 vs TL074, SOIC-14)");
        DISAGREEMENTS.put(94, sameButRatings + " (LM358 vs LMV358, SOIC-8)");
        DISAGREEMENTS.put(160, sameButRatings + " (BSS138 vs 2N7002, SOT-23 G1 S2 D3)");
    }

    @Test
    void classifiesEveryCompatRow() throws IOException {
        List<TruthCompatTest.Row> rows = TruthCompatTest.load();
        int covered = 0;
        int agree = 0;
        TreeSet<Integer> disagreeLines = new TreeSet<>();
        StringBuilder report = new StringBuilder();
        StringBuilder uncovered = new StringBuilder();
        for (TruthCompatTest.Row r : rows) {
            Result res = PinCompatibility.classify(r.mpnA(), r.mpnB());
            if (res.pinClass() == PinClass.UNKNOWN) {
                uncovered.append("  line ").append(r.line()).append(' ').append(r.mpnA()).append(" / ").append(r.mpnB())
                        .append(" (human ").append(r.cls()).append(")\n");
                continue;
            }
            covered++;
            if (res.pinClass().name().equals(r.cls())) {
                agree++;
            } else {
                disagreeLines.add(r.line());
                report.append("  line ").append(r.line()).append(' ').append(r.mpnA()).append(" / ").append(r.mpnB())
                        .append(": human ").append(r.cls()).append(", model ").append(res.pinClass())
                        .append(' ').append(res.differences()).append('\n');
            }
        }
        System.out.println("compat rows " + rows.size() + ", covered " + covered + ", agree " + agree
                + ", disagree " + (covered - agree));
        System.out.println("DISAGREEMENTS:\n" + report);
        System.out.println("UNCOVERED:\n" + uncovered);

        assertEquals(DISAGREEMENTS.keySet(), disagreeLines, "the set of rows where model and human label differ changed");
        assertEquals(166, rows.size());
        assertEquals(136, covered, "rows where both parts have a signature");
        assertEquals(122, agree, "covered rows where the model class equals the human class");
    }

    @Test
    void classAgreementPerClass() throws IOException {
        // Every covered row with human class A, B or C is reproduced by the model; the disagreements are all human D rows
        // (plus the adjustable-versus-fixed row 56) where the pins alone cannot say the parts differ.
        for (TruthCompatTest.Row r : TruthCompatTest.load()) {
            Result res = PinCompatibility.classify(r.mpnA(), r.mpnB());
            if (res.pinClass() != PinClass.UNKNOWN && !r.cls().equals("D") && r.line() != 56) {
                assertEquals(r.cls(), res.pinClass().name(), "line " + r.line() + " " + r.mpnA() + " / " + r.mpnB());
            }
        }
    }

    @Test
    void sameFootprintDifferentPinout() {
        Result r = PinCompatibility.classify("AP7333-33SA", "AP7333-33SR");
        assertEquals(PinClass.B, r.pinClass());
        assertEquals(List.of("package SOT23 (SA) vs SOT23R (SR)", "pin 1: VIN vs GND", "pin 3: GND vs VIN"), r.differences());
        assertEquals(3, r.a().pads());
        assertEquals("SOT-23-3", r.b().footprint());
        assertEquals("SOT23R (SR)", r.b().packageName());
    }

    @Test
    void newFootprintSameFunctionsAndNcAdded() {
        Result r = PinCompatibility.classify("AP7370-12SA-7", "AP7370-12W5-7");
        assertEquals(PinClass.C, r.pinClass());
        assertTrue(r.differences().contains("NC added"), r.differences().toString());
        assertTrue(r.differences().contains("footprint SOT-23-3 vs SOT-23-5"), r.differences().toString());
        assertEquals(3, r.a().pads());
        assertEquals(5, r.b().pads());
    }

    @Test
    void lostEnableIsClassD() {
        Result r = PinCompatibility.classify("AP2204K-3.3TRG1", "AP2204R-3.3TRG1");
        assertEquals(PinClass.D, r.pinClass());
        assertTrue(r.differences().contains("function EN lost"), r.differences().toString());
    }

    @Test
    void dropInIsClassA() {
        Result r = PinCompatibility.classify("TLV70233DBVR", "TLV73333PDBVR");
        assertEquals(PinClass.A, r.pinClass());
        assertTrue(r.differences().isEmpty(), r.differences().toString());
    }

    @Test
    void otherFunctionOnTheSamePinsIsClassD() {
        Result r = PinCompatibility.classify("SN74HC00DR", "SN74HC08DR");
        assertEquals(PinClass.D, r.pinClass());
        assertTrue(r.differences().contains("function NAND2 vs AND2"), r.differences().toString());
        assertEquals(PinClass.D, PinCompatibility.classify("L7805CV", "L7905CV").pinClass());
    }

    @Test
    void samePartIsClassA() {
        assertEquals(PinClass.A, PinCompatibility.classify("LM358DR", "LM358DR").pinClass());
        assertEquals(PinClass.A, PinCompatibility.classify("lm358dr", "LM358DR ").pinClass());
        assertEquals(PinClass.A, PinCompatibility.classify("SN74HC00D", "SN74HC00DR").pinClass());
    }

    @Test
    void unknownFamilyIsUnknown() {
        Result r = PinCompatibility.classify("LM358DR", "XYZ123-NOT-KNOWN");
        assertEquals(PinClass.UNKNOWN, r.pinClass());
        assertTrue(r.differences().get(0).contains("XYZ123-NOT-KNOWN"));
        assertEquals("", r.b().packageName());
        assertEquals(0, r.b().pads());
        assertEquals("SOIC (D)", r.a().packageName());
        // the same unknown part is still unknown, not "A"
        assertEquals(PinClass.UNKNOWN, PinCompatibility.classify("XYZ123", "XYZ123").pinClass());
        assertEquals(PinClass.UNKNOWN, PinCompatibility.classify(null, "LM358DR").pinClass());
    }

    @Test
    void differentTypeIsUnknown() {
        assertEquals(PinClass.UNKNOWN, PinCompatibility.classify("LM1117DT-3.3", "LM358DR").pinClass());
        assertEquals(PinClass.UNKNOWN, PinCompatibility.classify("SN74HC00DR", "LM324DR").pinClass());
        assertEquals(PinClass.UNKNOWN, PinCompatibility.classify("2N3904", "2N7000").pinClass());
    }
}
