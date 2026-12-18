package no.cantara.electronic.component.lib.goldenmaster;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Golden-master (characterization) test. Captures current behaviour over the committed corpus and compares it
 * with the committed baseline in {@code src/test/resources/golden/baseline}. A refactor PR must show zero diff.
 *
 * <p>Update the baseline with {@code GOLDEN_UPDATE=1} (or {@code -Dgolden.update=true}); see golden/README.md.
 */
class GoldenMasterTest {

    private static final int MAX_SHOWN = 40;
    private static final Path BASELINE_DIR = Path.of("src", "test", "resources", "golden", "baseline");

    private static Map<String, String> fullCapture;

    /** The full capture takes minutes: both tests share one. */
    private static synchronized Map<String, String> full() throws Exception {
        if (fullCapture == null) {
            fullCapture = isolatedCapture(1, false);
        }
        return fullCapture;
    }

    /**
     * Runs the capture in a fresh JVM started with {@link GoldenMasterCapture#JVM_OPTIONS}. The library's answers depend
     * on JVM state a shared test JVM cannot control: identity-hash order, which registry initialised first, where the
     * shared handler cursor stands, what other tests did. A fresh JVM makes the capture independent of all that.
     */
    static Map<String, String> isolatedCapture(int stride, boolean reverse) throws Exception {
        Path out = Files.createTempDirectory("golden-master-");
        try {
            List<String> cmd = new ArrayList<>();
            cmd.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
            cmd.addAll(GoldenMasterCapture.JVM_OPTIONS);
            cmd.add("-D" + GoldenMasterCapture.PINNED_PROPERTY + "=true");
            cmd.add("-cp");
            cmd.add(classPath());
            cmd.add(GoldenMasterCapture.class.getName());
            cmd.add(out.toString());
            cmd.add(String.valueOf(stride));
            cmd.add(String.valueOf(reverse));
            Path log = out.resolve("capture.log");
            Process p = new ProcessBuilder(cmd).redirectErrorStream(true).redirectOutput(log.toFile()).start();
            int code = p.waitFor();
            if (code != 0) {
                List<String> l = Files.readAllLines(log);
                fail("capture JVM exited with " + code + " (command: " + String.join(" ", cmd) + ")\n"
                        + String.join("\n", l.subList(Math.max(0, l.size() - 30), l.size())));
            }
            for (String l : Files.readAllLines(log)) {
                if (l.startsWith("golden-master")) {
                    System.out.println(l);
                }
            }
            Map<String, String> result = new java.util.LinkedHashMap<>();
            for (String name : GoldenMasterCapture.FILES) {
                result.put(name, Files.readString(out.resolve(name), StandardCharsets.UTF_8));
            }
            return result;
        } finally {
            try (var walk = Files.walk(out)) {
                walk.sorted(java.util.Comparator.reverseOrder()).forEach(f -> f.toFile().delete());
            }
        }
    }

    /**
     * Class path of the capture JVM. Under plain javac or an IDE the class path of this JVM is enough. Under Maven the
     * tests can run inside a class loader (surefire, or the Maven JVM itself) whose {@code java.class.path} is only a
     * launcher jar, so the entries are also collected from the class loader chain, surefire's own property, and the
     * code sources of the classes the library needs.
     */
    private static String classPath() throws Exception {
        java.util.LinkedHashSet<String> entries = new java.util.LinkedHashSet<>();
        for (String prop : List.of("java.class.path", "jdk.module.path", "surefire.test.class.path")) {
            String v = System.getProperty(prop);
            if (v != null) {
                for (String e : v.split(File.pathSeparator)) {
                    if (!e.isEmpty()) {
                        entries.add(e);
                    }
                }
            }
        }
        for (ClassLoader cl = GoldenMasterTest.class.getClassLoader(); cl != null; cl = cl.getParent()) {
            if (cl instanceof java.net.URLClassLoader u) {
                for (java.net.URL url : u.getURLs()) {
                    if ("file".equals(url.getProtocol())) {
                        entries.add(Path.of(url.toURI()).toString());
                    }
                }
            }
        }
        for (Class<?> marker : List.of(
                GoldenMasterTest.class,
                no.cantara.electronic.component.lib.MPNUtils.class,
                org.slf4j.LoggerFactory.class,
                tools.jackson.databind.ObjectMapper.class,
                tools.jackson.core.JsonParser.class,
                com.fasterxml.jackson.annotation.JsonTypeInfo.class)) {
            java.security.CodeSource cs = marker.getProtectionDomain().getCodeSource();
            if (cs != null) {
                entries.add(Path.of(cs.getLocation().toURI()).toString());
            }
        }
        return String.join(File.pathSeparator, entries);
    }

    private static boolean updateMode() {
        return "1".equals(System.getenv("GOLDEN_UPDATE")) || Boolean.getBoolean("golden.update");
    }

    /**
     * Determinism across JVMs, and row independence: a second capture, in another JVM, of every 7th row and pair in
     * REVERSE order must reproduce exactly the rows of the full capture (a row that changes with call order, with
     * what ran earlier or with this JVM's {@code Set.of} order shows up here). The README describes the wider
     * cross-JVM check (the capture in several JVMs, byte-identical).
     */
    @Test
    void captureIsDeterministicAndRowsAreIndependent() throws Exception {
        Map<String, String> full = full();
        Map<String, String> subset = isolatedCapture(7, true);
        StringBuilder report = new StringBuilder();
        for (String name : GoldenMasterCapture.FILES) {
            Map<String, String> fullRows = byKey(lines(full.get(name)));
            List<String> bad = new ArrayList<>();
            int checked = 0;
            for (String row : lines(subset.get(name))) {
                checked++;
                String expected = fullRows.get(key(row));
                if (!row.equals(expected)) {
                    bad.add("  full capture:     " + expected + "\n  reversed subset:  " + row + "\n");
                }
            }
            if (!bad.isEmpty()) {
                report.append(name).append(": ").append(bad.size()).append(" of ").append(checked)
                        .append(" rows differ between the full and the reversed subset capture (first ")
                        .append(Math.min(MAX_SHOWN, bad.size())).append(")\n");
                bad.stream().limit(MAX_SHOWN).forEach(report::append);
            }
        }
        if (report.length() > 0) {
            fail("capture is not deterministic or rows depend on each other\n" + report);
        }
    }

    private static Map<String, String> byKey(List<String> rows) {
        Map<String, String> m = new java.util.HashMap<>();
        for (String r : rows) {
            m.putIfAbsent(key(r), r);
        }
        return m;
    }

    @Test
    void behaviourMatchesCommittedBaseline() throws Exception {
        Map<String, String> actual = full();
        if (updateMode()) {
            Files.createDirectories(BASELINE_DIR);
            for (Map.Entry<String, String> e : actual.entrySet()) {
                Files.writeString(BASELINE_DIR.resolve(e.getKey()), e.getValue(), StandardCharsets.UTF_8);
            }
            System.out.println("golden master baseline rewritten in " + BASELINE_DIR.toAbsolutePath());
            return;
        }
        StringBuilder report = new StringBuilder();
        int differingFiles = 0;
        for (String name : GoldenMasterCapture.FILES) {
            String baseline = readBaseline(name);
            String d = baseline == null
                    ? name + ": baseline file is missing (run with GOLDEN_UPDATE=1 and review the result)\n"
                    : diff(name, lines(baseline), lines(actual.get(name)), "baseline", "actual");
            if (d != null) {
                differingFiles++;
                report.append(d).append('\n');
            }
        }
        if (differingFiles > 0) {
            fail("golden master differs from the baseline in " + differingFiles + " file(s). A refactor PR must show zero diff; "
                    + "a behaviour change must explain every changed row and update the baseline in the same PR "
                    + "(GOLDEN_UPDATE=1). See src/test/resources/golden/README.md.\n" + report);
        }
        assertEquals(0, differingFiles);
    }

    private static String readBaseline(String name) throws IOException {
        try (InputStream in = GoldenMasterTest.class.getResourceAsStream("/golden/baseline/" + name)) {
            return in == null ? null : new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static List<String> lines(String s) {
        List<String> l = new ArrayList<>(List.of(s.split("\n", -1)));
        if (!l.isEmpty() && l.get(l.size() - 1).isEmpty()) {
            l.remove(l.size() - 1);
        }
        return l;
    }

    /** Row-wise diff (rows are keyed by position; the first tab-separated cell is the key, so sorted rows align). */
    static String diff(String file, List<String> a, List<String> b, String aName, String bName) {
        int changed = 0;
        int onlyA = 0;
        int onlyB = 0;
        List<String> shown = new ArrayList<>();
        Map<String, String> bByKey = new java.util.LinkedHashMap<>();
        for (String l : b) {
            bByKey.putIfAbsent(key(l), l);
        }
        Map<String, String> aByKey = new java.util.LinkedHashMap<>();
        for (String l : a) {
            aByKey.putIfAbsent(key(l), l);
        }
        for (Map.Entry<String, String> e : aByKey.entrySet()) {
            String other = bByKey.get(e.getKey());
            if (other == null) {
                onlyA++;
                if (shown.size() < MAX_SHOWN) {
                    shown.add("  only in " + aName + ": " + e.getValue() + "\n");
                }
            } else if (!other.equals(e.getValue())) {
                changed++;
                if (shown.size() < MAX_SHOWN) {
                    shown.add("  row " + e.getKey().replace("\t", " | ") + "  columns: " + changedColumns(e.getValue(), other) + "\n"
                            + "    " + aName + ": " + e.getValue() + "\n    " + bName + ": " + other + "\n");
                }
            }
        }
        for (Map.Entry<String, String> e : bByKey.entrySet()) {
            if (!aByKey.containsKey(e.getKey())) {
                onlyB++;
                if (shown.size() < MAX_SHOWN) {
                    shown.add("  only in " + bName + ": " + e.getValue() + "\n");
                }
            }
        }
        if (changed + onlyA + onlyB == 0 && a.equals(b)) {
            return null;
        }
        if (changed + onlyA + onlyB == 0) {
            return file + ": rows are equal but order or duplicates differ\n";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(file).append(": ").append(changed).append(" changed rows, ").append(onlyA).append(" only in ").append(aName)
                .append(", ").append(onlyB).append(" only in ").append(bName).append(" (showing ")
                .append(shown.size()).append(" of ").append(changed + onlyA + onlyB).append(")\n");
        shown.forEach(sb::append);
        return sb.toString();
    }

    /** Key of a row: comment lines and rows without a tab are keyed whole; pair rows (two plain cells) by both cells. */
    static String key(String line) {
        String[] c = line.split("\t", -1);
        if (c.length < 2) {
            return line;
        }
        // pair rows have a second cell without '='; every other file has key=value cells after the first cell
        return c[1].contains("=") || c[0].startsWith("#") ? c[0] : c[0] + "\t" + c[1];
    }

    private static String changedColumns(String a, String b) {
        String[] x = a.split("\t", -1);
        String[] y = b.split("\t", -1);
        List<String> names = new ArrayList<>();
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            String cx = i < x.length ? x[i] : "";
            String cy = i < y.length ? y[i] : "";
            if (!cx.equals(cy)) {
                int eq = cx.indexOf('=');
                names.add(eq > 0 ? cx.substring(0, eq) : "cell" + i);
            }
        }
        return String.join(",", names);
    }
}
