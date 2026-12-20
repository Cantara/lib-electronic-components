package no.cantara.electronic.component.lib.truth;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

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
        // Written to a file only, never printed and never committed: calculator work must not see held-out results.
        String report = TruthSetReport.render(TruthSetReport.score(held));
        Path target = Path.of("target", "truth-heldout-report.md");
        Files.createDirectories(target.getParent());
        Files.writeString(target, report, StandardCharsets.UTF_8);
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
    void developmentRowsHaveDistinctTypePairs() throws IOException {
        // Shape check only: no two development rows share a type and part pair as written. Swapped pairs and
        // duplicates across files are rejected by TruthSetReport.load itself.
        List<TruthSetReport.Row> rows = TruthSetReport.load();
        assertEquals(rows.size(), rows.stream().map(r -> r.type() + r.a() + r.b()).distinct().count());
        assertFalse(rows.isEmpty());
    }

    @Test
    void typesWithOneLabelOnlyAreReportedNotFailed() throws IOException {
        // Report-only: a type whose rows carry a single label says nothing about the other class (for example the
        // held-out connector rows are all NOT_EQUIVALENT, so they give no recall).
        for (var entry : List.of(Map.entry("development", TruthSetReport.load()),
                Map.entry("held-out", TruthSetReport.loadHeldout()))) {
            Map<String, Set<String>> labels = new TreeMap<>();
            for (TruthSetReport.Row r : entry.getValue()) {
                labels.computeIfAbsent(r.type(), k -> new HashSet<>()).add(r.label());
            }
            labels.forEach((type, set) -> {
                if (set.size() < 2) {
                    System.out.println("TRUTH WARNING (report-only): " + entry.getKey() + " type " + type + " has only "
                            + set + " rows");
                }
            });
        }
    }

    @Test
    void normalizeUrlIgnoresSchemeHostCaseSlashFragmentAndQuery() {
        String base = TruthSetReport.normalizeUrl("https://www.Example.org/a/b.pdf");
        assertEquals("example.org/a/b.pdf", base);
        assertEquals(base, TruthSetReport.normalizeUrl("http://example.org/a/b.pdf/"));
        assertEquals(base, TruthSetReport.normalizeUrl("https://EXAMPLE.org:443/a/b.pdf#page=3"));
        assertEquals(base, TruthSetReport.normalizeUrl("https://example.org/a/b.pdf?download=1"));
    }

    @Test
    void sharedDocumentCheckSeesDifferencesThatAreOnlyNormalisation() {
        var dev = List.of(new TruthSetReport.Row(1, "diode", "A1", "B1", "EQUIVALENT", "https://Example.org/x.pdf", "r"));
        var held = List.of(new TruthSetReport.Row(1, "diode", "A2", "B2", "EQUIVALENT", "http://www.example.org/x.pdf/#p2", "r"));
        assertTrue(TruthSetReport.sharedDocuments(dev, held).isEmpty(), "exact comparison cannot see it");
        assertEquals(1, TruthSetReport.sharedDocumentsNormalized(dev, held).size());
        assertEquals(1, TruthSetReport.rowsOnSharedDocuments(dev, held));
    }

    @Test
    void sharedPairCheckSeesSwappedPairsAndOtherTypeWords() {
        var dev = List.of(new TruthSetReport.Row(1, "voltage_regulator", "LM7805", "LM7812", "NOT_EQUIVALENT", "https://a.org/1", "r"));
        var held = List.of(new TruthSetReport.Row(1, "xvendor-voltage_regulator", "lm7812", "LM7805", "NOT_EQUIVALENT", "https://b.org/2", "r"));
        assertEquals(1, TruthSetReport.sharedPairs(dev, held).size());
        assertTrue(TruthSetReport.sharedPairs(dev, List.of(new TruthSetReport.Row(
                1, "diode", "X1", "Y1", "NOT_EQUIVALENT", "https://b.org/2", "r"))).isEmpty());
    }

    /**
     * The split must be by normalised document and no pair may be in both sets. The exact-string check in
     * {@link #heldOutSetIsSplitByDocumentAndReportedSeparately} fails the build; these two checks are report-only
     * because the current data does not pass them (counts only, no row content). The owner decides whether to move
     * rows or to accept "one search page = one document" for the onsemi cross-reference tool and the JST detail page.
     * Set {@code -Dtruth.strict=true} (or TRUTH_STRICT=1) to make them fail.
     */
    @Test
    void normalisedDocumentSplitAndCrossSetPairsAreChecked() throws IOException {
        List<TruthSetReport.Row> dev = TruthSetReport.load();
        List<TruthSetReport.Row> held = TruthSetReport.loadHeldout();
        int docs = TruthSetReport.sharedDocumentsNormalized(dev, held).size();
        long rows = TruthSetReport.rowsOnSharedDocuments(dev, held);
        int pairs = TruthSetReport.sharedPairs(dev, held).size();
        boolean strict = "1".equals(System.getenv("TRUTH_STRICT")) || Boolean.getBoolean("truth.strict");
        String msg = "dev/held-out overlap after URL normalisation (query and fragment dropped): " + docs
                + " documents covering " + rows + " held-out rows; pairs present in both sets (either order): " + pairs;
        if (docs == 0 && pairs == 0) {
            return;
        }
        if (strict) {
            fail(msg);
        }
        System.out.println("TRUTH WARNING (report-only until the owner decides): " + msg);
    }
}
