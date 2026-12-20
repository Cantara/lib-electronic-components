package no.cantara.electronic.component.lib.truth;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Validates {@code truth/compat-pairs.tsv} (see {@code COMPAT-README.md}): seven tab separated fields, a class letter
 * A to D, https URLs, a non-empty differing-pins field and no duplicate pair, also with the two part numbers swapped.
 * Prints the number of rows per class. No accuracy number is computed: the file is data for a later step.
 */
class TruthCompatTest {

    static final String RESOURCE = "/truth/compat-pairs.tsv";

    record Row(int line, String type, String mpnA, String mpnB, String cls, String differing, List<String> urls,
               String reason) {
    }

    static List<Row> parse(BufferedReader in) throws IOException {
        List<Row> rows = new ArrayList<>();
        String line;
        int n = 0;
        while ((line = in.readLine()) != null) {
            n++;
            if (line.isBlank() || line.startsWith("#")) {
                continue;
            }
            String[] f = line.split("\t", -1);
            if (f.length != 7) {
                fail("line " + n + ": expected 7 tab separated fields, found " + f.length + ": " + line);
            }
            rows.add(new Row(n, f[0].trim(), f[1].trim(), f[2].trim(), f[3].trim(), f[4].trim(),
                    List.of(f[5].trim().split(" +")), f[6].trim()));
        }
        return rows;
    }

    static List<Row> load() throws IOException {
        try (InputStream is = TruthCompatTest.class.getResourceAsStream(RESOURCE)) {
            assertTrue(is != null, "missing resource " + RESOURCE);
            return parse(new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8)));
        }
    }

    @Test
    void compatFileIsWellFormed() throws IOException {
        List<Row> rows = load();
        assertTrue(rows.size() >= 120, "expected at least 120 rows, found " + rows.size());

        Set<String> pairs = new HashSet<>();
        Map<String, Integer> perClass = new TreeMap<>();
        for (Row r : rows) {
            String where = "line " + r.line() + " (" + r.mpnA() + " / " + r.mpnB() + "): ";
            assertFalse(r.type().isEmpty(), where + "empty type");
            assertFalse(r.mpnA().isEmpty() || r.mpnB().isEmpty(), where + "empty part number");
            assertFalse(r.mpnA().equalsIgnoreCase(r.mpnB()), where + "a part number paired with itself");
            assertTrue(r.cls().matches("[ABCD]"), where + "class must be one letter A, B, C or D, was '" + r.cls() + "'");
            assertFalse(r.differing().isEmpty(), where + "empty differing-pins-or-package field");
            assertFalse(r.reason().isEmpty(), where + "empty reason");
            for (String u : r.urls()) {
                assertTrue(u.startsWith("https://") && u.length() > "https://".length() + 3 && !u.contains("\t"),
                        where + "source must be an https URL, was '" + u + "'");
            }
            String a = r.mpnA().toUpperCase();
            String b = r.mpnB().toUpperCase();
            String key = a.compareTo(b) < 0 ? a + "\t" + b : b + "\t" + a;
            assertTrue(pairs.add(key), where + "duplicate pair (also when swapped)");
            perClass.merge(r.cls(), 1, Integer::sum);
        }

        StringBuilder sb = new StringBuilder("compat-pairs.tsv: " + rows.size() + " rows;");
        for (Map.Entry<String, Integer> e : perClass.entrySet()) {
            sb.append(" ").append(e.getKey()).append("=").append(e.getValue());
        }
        System.out.println(sb);
        assertEquals(4, perClass.size(), "all four classes must be present: " + perClass);
        for (Map.Entry<String, Integer> e : perClass.entrySet()) {
            assertTrue(e.getValue() >= 20, "class " + e.getKey() + " has only " + e.getValue() + " rows");
        }
    }

    @Test
    void parserRejectsBrokenRows() {
        String good = "diode\tA\tB\tB\t1<->3\thttps://example.org/x.pdf\treason";
        assertTrue(rejects("diode\tA\tB\tB\t1<->3\thttps://example.org/x.pdf"), "six fields");
        assertTrue(rejects(good + "\textra"), "eight fields");
        try {
            assertEquals(1, parse(new BufferedReader(new java.io.StringReader("# header\n\n" + good))).size());
        } catch (IOException e) {
            fail(e);
        }
    }

    private static boolean rejects(String text) {
        try {
            parse(new BufferedReader(new java.io.StringReader(text)));
            return false;
        } catch (AssertionError | IOException e) {
            return true;
        }
    }
}
