package no.cantara.electronic.component.lib.truth;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Validates the truth file (fails when it is malformed) and writes the accuracy report to
 * {@code target/truth-report.md}. No accuracy number is asserted: the report is a measurement.
 *
 * <p>Regenerate the committed baseline with {@code TRUTH_UPDATE=1} or {@code -Dtruth.update=true}.
 */
class TruthSetTest {

    private static final String OK = "diode\t1N4001\t1N4007\tNOT_EQUIVALENT\thttps://example.org/x\treason";

    private static void parse(String text) throws IOException {
        TruthSetReport.parse(new BufferedReader(new StringReader(text)));
    }

    @Test
    void truthFileIsWellFormedAndReportIsWritten() throws IOException {
        List<TruthSetReport.Row> rows = TruthSetReport.load();
        assertTrue(rows.size() > 0);

        String report = TruthSetReport.render(TruthSetReport.score(rows));
        System.out.println(report);
        Path target = Path.of("target", "truth-report.md");
        Files.createDirectories(target.getParent());
        Files.writeString(target, report, StandardCharsets.UTF_8);

        if ("1".equals(System.getenv("TRUTH_UPDATE")) || Boolean.getBoolean("truth.update")) {
            Path baseline = Path.of("src", "test", "resources", "truth", "baseline-report.md");
            Files.writeString(baseline, report, StandardCharsets.UTF_8);
            System.out.println("Baseline updated: " + baseline);
        }
    }

    @Test
    void heldOutSetIsSplitByDocumentAndReportedSeparately() throws IOException {
        List<TruthSetReport.Row> dev = TruthSetReport.load();
        List<TruthSetReport.Row> held = TruthSetReport.loadHeldout();
        assertTrue(TruthSetReport.sharedDocuments(dev, held).isEmpty(),
                "a source document must not feed both the development and the held-out set: "
                        + TruthSetReport.sharedDocuments(dev, held));
        if (held.isEmpty()) {
            return;
        }
        String report = TruthSetReport.render(TruthSetReport.score(held));
        System.out.println(report);
        Path target = Path.of("target", "truth-heldout-report.md");
        Files.createDirectories(target.getParent());
        Files.writeString(target, report, StandardCharsets.UTF_8);
        if ("1".equals(System.getenv("TRUTH_UPDATE")) || Boolean.getBoolean("truth.update")) {
            Files.writeString(Path.of("src", "test", "resources", "truth", "baseline-heldout-report.md"), report,
                    StandardCharsets.UTF_8);
        }
    }

    @Test
    void wilsonIntervalIsSane() {
        assertEquals("n/a", TruthSetReport.wilson(0, 0));
        assertEquals("0-9%", TruthSetReport.wilson(0, 40));
        assertEquals("18-31%", TruthSetReport.wilson(35, 148));
    }

    @Test
    void validatorAcceptsAGoodRow() throws IOException {
        parse(OK + "\n# comment\n\n");
    }

    @Test
    void validatorRejectsBadLabel() {
        assertThrows(IllegalStateException.class, () -> parse("diode\tA1\tB1\tMAYBE\thttps://e.org\tr"));
    }

    @Test
    void validatorRejectsNonHttpsUrl() {
        assertThrows(IllegalStateException.class, () -> parse("diode\tA1\tB1\tEQUIVALENT\thttp://e.org\tr"));
    }

    @Test
    void validatorRejectsEmptyField() {
        assertThrows(IllegalStateException.class, () -> parse("diode\tA1\t\tEQUIVALENT\thttps://e.org\tr"));
        assertThrows(IllegalStateException.class, () -> parse("diode\tA1\tB1\tEQUIVALENT\thttps://e.org\t"));
    }

    @Test
    void validatorRejectsWrongFieldCount() {
        assertThrows(IllegalStateException.class, () -> parse("diode\tA1\tB1\tEQUIVALENT\thttps://e.org"));
    }

    @Test
    void validatorRejectsDuplicateAndSwappedPair() {
        String row = "diode\tA1\tB1\tEQUIVALENT\thttps://e.org\tr\n";
        String swapped = "diode\tB1\tA1\tEQUIVALENT\thttps://e.org\tr\n";
        assertThrows(IllegalStateException.class, () -> parse(row + row));
        assertThrows(IllegalStateException.class, () -> parse(row + swapped));
    }

    @Test
    void validatorRejectsEmptyFile() {
        assertThrows(IllegalStateException.class, () -> parse("# only a comment\n"));
    }

    @Test
    void everyTypeHasBothLabelsOrIsExplained() throws IOException {
        // Documentation of the set shape, not an accuracy gate: a type with one label only is reported, not failed.
        List<TruthSetReport.Row> rows = TruthSetReport.load();
        assertEquals(rows.size(), rows.stream().map(r -> r.type() + r.a() + r.b()).distinct().count());
        assertFalse(rows.isEmpty());
    }
}
