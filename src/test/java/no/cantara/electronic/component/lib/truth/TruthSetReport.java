package no.cantara.electronic.component.lib.truth;

import no.cantara.electronic.component.lib.MPNUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeMap;

/**
 * Loads the labelled truth set, validates it and renders the measurement report. The report is a measurement,
 * not a gate: nothing here asserts an accuracy number. See {@code src/test/resources/truth/README.md}.
 */
public final class TruthSetReport {

    public static final double[] THRESHOLDS = {0.50, 0.70, 0.75, 0.90};
    public static final double REPORT_THRESHOLD = 0.75;
    private static final double ASYMMETRY = 1e-9;

    /** One labelled row. {@code line} is the 1-based line number in the file. */
    public record Row(int line, String type, String a, String b, String label, String url, String reason) {
        public boolean equivalent() {
            return "EQUIVALENT".equals(label);
        }
    }

    /** A row with the scores the library gave. A negative {@code error} marker is kept in {@code error}. */
    public record Scored(Row row, double ab, double ba, String error) {
    }

    private TruthSetReport() {
    }

    private static final Path DIR = Path.of("src", "test", "resources", "truth");

    /**
     * The development set: {@code truth-pairs.tsv} and every {@code dev-*.tsv}. Calculator work may look at these
     * rows and tune against them.
     */
    public static List<Row> load() throws IOException {
        return loadFiles(false);
    }

    /**
     * The held-out set: every {@code heldout-*.tsv}. It is split from the development set by source document, so
     * it never shares a document with a development row. It is only measured, never tuned against.
     */
    public static List<Row> loadHeldout() throws IOException {
        return loadFiles(true);
    }

    /** Parses and validates the files of one set. Throws {@link IllegalStateException} listing every problem. */
    private static List<Row> loadFiles(boolean heldout) throws IOException {
        List<Path> files = new ArrayList<>();
        try (var stream = Files.list(DIR)) {
            stream.filter(f -> {
                String n = f.getFileName().toString();
                return n.endsWith(".tsv") && (heldout ? n.startsWith("heldout-")
                        : n.equals("truth-pairs.tsv") || n.startsWith("dev-"));
            }).sorted().forEach(files::add);
        }
        if (files.isEmpty() && !heldout) {
            throw new IllegalStateException("truth file not found: " + DIR.resolve("truth-pairs.tsv"));
        }
        List<Row> rows = new ArrayList<>();
        List<String> problems = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (Path f : files) {
            try (BufferedReader r = Files.newBufferedReader(f, StandardCharsets.UTF_8)) {
                try {
                    for (Row row : parse(r)) {
                        String k = row.type() + "|" + pairKey(row.a(), row.b());
                        if (!seen.add(k)) {
                            problems.add(f.getFileName() + " line " + row.line() + ": duplicate pair across files "
                                    + row.a() + " / " + row.b());
                        }
                        rows.add(row);
                    }
                } catch (IllegalStateException e) {
                    problems.add(f.getFileName() + ": " + e.getMessage());
                }
            }
        }
        if (!problems.isEmpty()) {
            throw new IllegalStateException(String.join("\n", problems));
        }
        return rows;
    }

    private static String pairKey(String a, String b) {
        String x = a.toUpperCase(Locale.ROOT);
        String y = b.toUpperCase(Locale.ROOT);
        return x.compareTo(y) <= 0 ? x + "|" + y : y + "|" + x;
    }

    /** Source documents (URLs) that appear in both sets by exact string; the split is by document, so this must be empty. */
    public static Set<String> sharedDocuments(List<Row> dev, List<Row> heldout) {
        Set<String> d = new HashSet<>();
        for (Row r : dev) {
            d.add(r.url());
        }
        Set<String> shared = new HashSet<>();
        for (Row r : heldout) {
            if (d.contains(r.url())) {
                shared.add(r.url());
            }
        }
        return shared;
    }

    /**
     * Normal form of a source URL for comparing documents: scheme dropped, host lower-cased without a leading
     * {@code www.} and without a default port, path without a trailing slash, fragment and query dropped.
     */
    public static String normalizeUrl(String url) {
        String u = url.trim();
        int hash = u.indexOf('#');
        if (hash >= 0) {
            u = u.substring(0, hash);
        }
        int q = u.indexOf('?');
        if (q >= 0) {
            u = u.substring(0, q);
        }
        int scheme = u.indexOf("://");
        if (scheme >= 0) {
            u = u.substring(scheme + 3);
        }
        int slash = u.indexOf('/');
        String host = slash >= 0 ? u.substring(0, slash) : u;
        String path = slash >= 0 ? u.substring(slash) : "";
        host = host.toLowerCase(Locale.ROOT);
        if (host.startsWith("www.")) {
            host = host.substring(4);
        }
        if (host.endsWith(":443") || host.endsWith(":80")) {
            host = host.substring(0, host.lastIndexOf(':'));
        }
        while (path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        return host + path;
    }

    /** Normalised source documents that appear in both sets (see {@link #normalizeUrl}). */
    public static Set<String> sharedDocumentsNormalized(List<Row> dev, List<Row> heldout) {
        Set<String> d = new HashSet<>();
        for (Row r : dev) {
            d.add(normalizeUrl(r.url()));
        }
        Set<String> shared = new HashSet<>();
        for (Row r : heldout) {
            String n = normalizeUrl(r.url());
            if (d.contains(n)) {
                shared.add(n);
            }
        }
        return shared;
    }

    /** Number of held-out rows whose normalised document is also a development document. */
    public static long rowsOnSharedDocuments(List<Row> dev, List<Row> heldout) {
        Set<String> shared = sharedDocumentsNormalized(dev, heldout);
        return heldout.stream().filter(r -> shared.contains(normalizeUrl(r.url()))).count();
    }

    /**
     * Pairs present in both sets, in either order and whatever the type word (an xvendor row and a plain row of the
     * same two parts count). The pair itself is returned upper-cased as {@code A|B} in sorted order.
     */
    public static Set<String> sharedPairs(List<Row> dev, List<Row> heldout) {
        Set<String> d = new HashSet<>();
        for (Row r : dev) {
            d.add(pairKey(r.a(), r.b()));
        }
        Set<String> shared = new HashSet<>();
        for (Row r : heldout) {
            String k = pairKey(r.a(), r.b());
            if (d.contains(k)) {
                shared.add(k);
            }
        }
        return shared;
    }

    /** Wilson score interval (95%) for k of n, as a percent string; "n/a" when n is 0. */
    static String wilson(long k, long n) {
        if (n == 0) {
            return "n/a";
        }
        double z = 1.96;
        double p = (double) k / n;
        double den = 1 + z * z / n;
        double centre = (p + z * z / (2 * n)) / den;
        double half = z * Math.sqrt(p * (1 - p) / n + z * z / (4.0 * n * n)) / den;
        return String.format(Locale.ROOT, "%.0f-%.0f%%", 100 * Math.max(0, centre - half), 100 * Math.min(1, centre + half));
    }

    static List<Row> parse(BufferedReader reader) throws IOException {
        List<Row> rows = new ArrayList<>();
        List<String> problems = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        String text;
        int n = 0;
        while ((text = reader.readLine()) != null) {
            n++;
            if (text.isBlank() || text.startsWith("#")) {
                continue;
            }
            String[] f = text.split("\t", -1);
            if (f.length != 6) {
                problems.add("line " + n + ": expected 6 tab separated fields, found " + f.length);
                continue;
            }
            boolean empty = false;
            for (int i = 0; i < 6; i++) {
                f[i] = f[i].trim();
                if (f[i].isEmpty()) {
                    problems.add("line " + n + ": empty field " + (i + 1));
                    empty = true;
                }
            }
            if (empty) {
                continue;
            }
            if (!f[3].equals("EQUIVALENT") && !f[3].equals("NOT_EQUIVALENT")) {
                problems.add("line " + n + ": label must be EQUIVALENT or NOT_EQUIVALENT, found '" + f[3] + "'");
            }
            if (!f[4].startsWith("https://")) {
                problems.add("line " + n + ": source URL must start with https://");
            }
            if (f[1].equalsIgnoreCase(f[2])) {
                problems.add("line " + n + ": both part numbers are the same");
            }
            String k1 = f[0] + "|" + f[1].toUpperCase(Locale.ROOT) + "|" + f[2].toUpperCase(Locale.ROOT);
            String k2 = f[0] + "|" + f[2].toUpperCase(Locale.ROOT) + "|" + f[1].toUpperCase(Locale.ROOT);
            if (!seen.add(k1) || seen.contains(k2) && !k1.equals(k2)) {
                problems.add("line " + n + ": duplicate pair (also checked swapped) " + f[1] + " / " + f[2]);
            }
            rows.add(new Row(n, f[0], f[1], f[2], f[3], f[4], f[5]));
        }
        if (rows.isEmpty()) {
            problems.add("the truth file has no rows");
        }
        if (!problems.isEmpty()) {
            throw new IllegalStateException("malformed truth file (" + problems.size() + " problems):\n  "
                    + String.join("\n  ", problems));
        }
        return rows;
    }

    public static List<Scored> score(List<Row> rows) {
        List<Scored> out = new ArrayList<>();
        for (Row r : rows) {
            try {
                out.add(new Scored(r, MPNUtils.calculateSimilarity(r.a(), r.b()),
                        MPNUtils.calculateSimilarity(r.b(), r.a()), null));
            } catch (RuntimeException e) {
                out.add(new Scored(r, 0.0, 0.0, e.getClass().getSimpleName() + ": " + e.getMessage()));
            }
        }
        return out;
    }

    private static String frac(long n, long d) {
        return n + "/" + d;
    }

    private static String t(double v) {
        return String.format(Locale.ROOT, "%.2f", v);
    }

    /** Deterministic markdown report (no timestamps), so the committed baseline only changes when numbers do. */
    public static String render(List<Scored> scored) {
        StringBuilder sb = new StringBuilder();
        sb.append("# Truth-set report\n\n");
        sb.append("Measurement of `MPNUtils.calculateSimilarity(a, b)` against `truth-pairs.tsv`. Not a gate and not ")
                .append("a statement about all parts: see README.md.\n\n");
        sb.append("- false-equivalence = NOT_EQUIVALENT pairs scored >= t, out of all NOT_EQUIVALENT pairs\n");
        sb.append("- recall = EQUIVALENT pairs scored >= t, out of all EQUIVALENT pairs\n");
        sb.append("- the score is the one for (A, B); pairs where (B, A) differs are listed below\n\n");

        TreeMap<String, List<Scored>> byType = new TreeMap<>();
        for (Scored s : scored) {
            byType.computeIfAbsent(s.row().type(), k -> new ArrayList<>()).add(s);
        }

        sb.append("## Results by type\n\n");
        sb.append("| type | rows | EQUIVALENT | NOT_EQUIVALENT |");
        for (double th : THRESHOLDS) {
            sb.append(" false-equiv t=").append(t(th)).append(" | recall t=").append(t(th)).append(" |");
        }
        sb.append("\n|---|---|---|---|");
        sb.append("---|---|".repeat(THRESHOLDS.length)).append("\n");
        for (var e : byType.entrySet()) {
            sb.append(line(e.getKey(), e.getValue()));
        }
        sb.append(line("**ALL**", scored));
        List<Scored> hard = new ArrayList<>();
        for (Scored x : scored) {
            String ty = x.row().type();
            if (!ty.startsWith("easy-") && !ty.startsWith("xvendor-")) {
                hard.add(x);
            }
        }
        if (hard.size() != scored.size()) {
            sb.append(line("**ALL excluding easy-* and xvendor-***", hard));
        }

        sb.append("\n## Misclassified at t=").append(t(REPORT_THRESHOLD)).append("\n\n");
        List<Scored> wrong = new ArrayList<>();
        for (Scored s : scored) {
            boolean predictedEq = s.ab() >= REPORT_THRESHOLD;
            if (predictedEq != s.row().equivalent()) {
                wrong.add(s);
            }
        }
        if (wrong.isEmpty()) {
            sb.append("None.\n");
        } else {
            sb.append(wrong.size()).append(" of ").append(scored.size()).append(" pairs.\n\n");
            sb.append("| error kind | type | A | B | label | score | line | reason (from the label source) |\n");
            sb.append("|---|---|---|---|---|---|---|---|\n");
            for (Scored s : wrong) {
                Row r = s.row();
                sb.append("| ").append(r.equivalent() ? "missed equivalent" : "false equivalence").append(" | ")
                        .append(r.type()).append(" | `").append(r.a()).append("` | `").append(r.b()).append("` | ")
                        .append(r.label()).append(" | ").append(String.format(Locale.ROOT, "%.4f", s.ab()))
                        .append(" | ").append(r.line()).append(" | ").append(r.reason().replace("|", "/"))
                        .append(" |\n");
            }
        }

        List<Scored> asym = new ArrayList<>();
        List<Scored> errs = new ArrayList<>();
        for (Scored s : scored) {
            if (s.error() != null) {
                errs.add(s);
            } else if (Math.abs(s.ab() - s.ba()) > ASYMMETRY) {
                asym.add(s);
            }
        }
        sb.append("\n## Asymmetric scores (score(A,B) != score(B,A))\n\n");
        if (asym.isEmpty()) {
            sb.append("None.\n");
        } else {
            sb.append(frac(asym.size(), scored.size())).append(" pairs.\n\n");
            sb.append("| type | A | B | label | score(A,B) | score(B,A) |\n|---|---|---|---|---|---|\n");
            for (Scored s : asym) {
                Row r = s.row();
                sb.append("| ").append(r.type()).append(" | `").append(r.a()).append("` | `").append(r.b())
                        .append("` | ").append(r.label()).append(" | ")
                        .append(String.format(Locale.ROOT, "%.4f", s.ab())).append(" | ")
                        .append(String.format(Locale.ROOT, "%.4f", s.ba())).append(" |\n");
            }
        }
        sb.append("\n## 95% intervals at t=").append(t(REPORT_THRESHOLD)).append(" (Wilson, per type)\n\n");
        sb.append("| type | false-equivalence | interval | recall | interval |\n|---|---|---|---|---|\n");
        for (var e : byType.entrySet()) {
            sb.append(intervalLine(e.getKey(), e.getValue()));
        }
        sb.append(intervalLine("**ALL**", scored));
        if (hard.size() != scored.size()) {
            sb.append(intervalLine("**ALL excluding easy-* and xvendor-***", hard));
        }

        sb.append("\n## Exceptions thrown by the library\n\n");
        if (errs.isEmpty()) {
            sb.append("None.\n");
        } else {
            for (Scored s : errs) {
                sb.append("- `").append(s.row().a()).append("` / `").append(s.row().b()).append("`: ")
                        .append(s.error()).append(" (scored as 0.0)\n");
            }
        }
        return sb.toString();
    }

    private static String intervalLine(String name, List<Scored> list) {
        long eq = list.stream().filter(s -> s.row().equivalent()).count();
        long ne = list.size() - eq;
        long fe = list.stream().filter(s -> !s.row().equivalent() && s.ab() >= REPORT_THRESHOLD).count();
        long rc = list.stream().filter(s -> s.row().equivalent() && s.ab() >= REPORT_THRESHOLD).count();
        return "| " + name + " | " + frac(fe, ne) + " | " + wilson(fe, ne) + " | " + frac(rc, eq) + " | "
                + wilson(rc, eq) + " |\n";
    }

    private static String line(String name, List<Scored> list) {
        long eq = list.stream().filter(s -> s.row().equivalent()).count();
        long ne = list.size() - eq;
        StringBuilder sb = new StringBuilder("| " + name + " | " + list.size() + " | " + eq + " | " + ne + " |");
        for (double th : THRESHOLDS) {
            long fe = list.stream().filter(s -> !s.row().equivalent() && s.ab() >= th).count();
            long rc = list.stream().filter(s -> s.row().equivalent() && s.ab() >= th).count();
            sb.append(' ').append(frac(fe, ne)).append(" | ").append(frac(rc, eq)).append(" |");
        }
        return sb.append('\n').toString();
    }
}
