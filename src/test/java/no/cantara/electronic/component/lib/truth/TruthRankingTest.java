package no.cantara.electronic.component.lib.truth;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Ranking metrics over the truth set. Opt-in because it scores a few hundred thousand pairs:
 * {@code TRUTH_RANKING=1} (or {@code -Dtruth.ranking=true}). Writes {@code target/truth-ranking-report.md} and, for
 * the held-out set, {@code target/truth-ranking-heldout-report.md}; nothing is printed or committed for the
 * held-out set. No accuracy number is asserted.
 */
class TruthRankingTest {

    private static boolean enabled() {
        return "1".equals(System.getenv("TRUTH_RANKING")) || Boolean.getBoolean("truth.ranking");
    }

    @Test
    void rankingReportIsWritten() throws IOException {
        if (!enabled()) {
            return;
        }
        List<TruthSetReport.Row> dev = TruthSetReport.load();
        String devReport = TruthRanking.render(dev, "development set");
        System.out.println(devReport);
        Path t = Path.of("target", "truth-ranking-report.md");
        Files.createDirectories(t.getParent());
        Files.writeString(t, devReport, StandardCharsets.UTF_8);
        List<TruthSetReport.Row> held = TruthSetReport.loadHeldout();
        if (!held.isEmpty()) {
            Files.writeString(Path.of("target", "truth-ranking-heldout-report.md"),
                    TruthRanking.render(held, "held-out set"), StandardCharsets.UTF_8);
        }
    }

    @Test
    void rendersAMinimalSetWithoutRunningAnything() {
        List<TruthSetReport.Row> rows = List.of(
                new TruthSetReport.Row(1, "diode", "1N4001", "1N4001G", "EQUIVALENT", "https://e.org", "r"),
                new TruthSetReport.Row(2, "diode", "1N4001", "1N4007", "NOT_EQUIVALENT", "https://e.org", "r"));
        String out = TruthRanking.render(rows, "unit");
        assertTrue(out.contains("| diode | 1 |"), out);
    }
}
