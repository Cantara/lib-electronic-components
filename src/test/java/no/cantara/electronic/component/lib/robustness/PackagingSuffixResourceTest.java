package no.cantara.electronic.component.lib.robustness;

import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.io.BufferedReader;
import java.io.File;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** ti-orderable-packaging.tsv: a malformed row is skipped, a missing file disables only the TI rules. */
class PackagingSuffixResourceTest {

    private static final String PKG = "no.cantara.electronic.component.lib.componentsimilaritycalculators.";

    /** Class loader that loads the library itself (child first) and hides the TSV. */
    private static final class HidingLoader extends URLClassLoader {
        HidingLoader(URL[] urls) {
            super(urls, ClassLoader.getPlatformClassLoader());
        }

        @Override
        public URL getResource(String name) {
            return name.endsWith("ti-orderable-packaging.tsv") ? null : super.getResource(name);
        }

        @Override
        public InputStream getResourceAsStream(String name) {
            return name.endsWith("ti-orderable-packaging.tsv") ? null : super.getResourceAsStream(name);
        }
    }

    @Test
    void missingFileDegradesToNoTiRulesNotADeadLibrary() throws Exception {
        List<URL> urls = new ArrayList<>();
        for (String e : System.getProperty("java.class.path").split(File.pathSeparator)) {
            urls.add(new File(e).toURI().toURL());
        }
        try (HidingLoader cl = new HidingLoader(urls.toArray(URL[]::new))) {
            assertNull(cl.getResourceAsStream("/ti-orderable-packaging.tsv".substring(1)));
            Class<?> mpn = cl.loadClass("no.cantara.electronic.component.lib.MPNUtils");
            Method sim = mpn.getMethod("calculateSimilarity", String.class, String.class);
            // Repeated calls: before the fix the first threw ExceptionInInitializerError, later ones NoClassDefFoundError
            for (int i = 0; i < 3; i++) {
                double d = (double) sim.invoke(null, "LM358N", "LM358DR");
                assertTrue(d >= 0.0 && d <= 1.0);
            }
            assertEquals(1.0, (double) sim.invoke(null, "2N3904", "2N3904TA"), "built-in rules still work");
            Method base = cl.loadClass(PKG + "PackagingSuffix").getMethod("base", String.class);
            assertEquals("LM358DR", base.invoke(null, "LM358DR"), "no TI rule: unknown suffix is not dropped");
        }
    }

    @Test
    void malformedRowsAreSkippedAndValidRowsKept() throws Exception {
        Class<?> c = Class.forName(PKG + "PackagingSuffix");
        Method parse = c.getDeclaredMethod("parseTiOrderableRules", BufferedReader.class);
        parse.setAccessible(true);
        String tsv = String.join("\n",
                "# comment",
                "slugok\thttps://www.ti.com/lit/ds/x.pdf\tR\tLM358,LM258",
                "three\tfields\tonly",
                "badurl\tnot-a-url\tR\tLM358",
                "emptycode\thttps://www.ti.com/lit/ds/y.pdf\t\tLM358",
                "emptydev\thttps://www.ti.com/lit/ds/z.pdf\tR\tLM358,",
                "five\thttps://www.ti.com/lit/ds/w.pdf\tR\tLM358\textra",
                "slugok2\thttps://www.ti.com/lit/ds/v.pdf\tDR\tSN74HC00");
        List<?> rules = (List<?>) parse.invoke(null, new BufferedReader(new StringReader(tsv)));
        assertEquals(2, rules.size(), rules.toString());
    }

    @Test
    void shippedFileHasNoMalformedRow() throws Exception {
        Class<?> c = Class.forName(PKG + "PackagingSuffix");
        Method parse = c.getDeclaredMethod("parseTiOrderableRules", BufferedReader.class);
        parse.setAccessible(true);
        long rows;
        try (var in = getClass().getResourceAsStream("/ti-orderable-packaging.tsv")) {
            var text = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            rows = text.lines().filter(l -> !l.isBlank() && !l.startsWith("#")).count();
            List<?> rules = (List<?>) parse.invoke(null, new BufferedReader(new StringReader(text)));
            assertEquals(rows, rules.size(), "every shipped row must parse");
        }
    }
}
