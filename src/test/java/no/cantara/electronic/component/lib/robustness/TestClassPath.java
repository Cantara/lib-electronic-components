package no.cantara.electronic.component.lib.robustness;

import java.io.File;
import java.net.URL;
import java.nio.file.Path;
import java.security.CodeSource;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Class path entries for tests that build their own class loader. Under Maven surefire the {@code java.class.path}
 * of the forked JVM can be a single launcher jar, so the entries are also taken from surefire's own property and
 * from the code sources of the classes the library needs.
 */
final class TestClassPath {

    private TestClassPath() {
    }

    static URL[] urls() throws Exception {
        Set<String> entries = new LinkedHashSet<>();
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
        for (Class<?> marker : List.of(
                TestClassPath.class,
                no.cantara.electronic.component.lib.MPNUtils.class,
                org.slf4j.LoggerFactory.class,
                tools.jackson.databind.ObjectMapper.class,
                tools.jackson.core.JsonParser.class,
                com.fasterxml.jackson.annotation.JsonTypeInfo.class)) {
            CodeSource cs = marker.getProtectionDomain().getCodeSource();
            if (cs != null) {
                entries.add(Path.of(cs.getLocation().toURI()).toString());
            }
        }
        URL[] urls = new URL[entries.size()];
        int i = 0;
        for (String e : entries) {
            urls[i++] = new File(e).toURI().toURL();
        }
        return urls;
    }
}
