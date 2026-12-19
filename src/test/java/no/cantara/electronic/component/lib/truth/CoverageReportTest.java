package no.cantara.electronic.component.lib.truth;

import no.cantara.electronic.component.lib.ComponentManufacturer;
import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.ComponentTypeDetector;
import no.cantara.electronic.component.lib.MPNUtils;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.CapacitorPartNumberDecoder;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.MosfetPartNumberDecoder;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.ResistorValueExtractor;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Coverage report over the golden-master corpus: what the detectors and decoders answer, not whether the answers
 * are right. Writes {@code target/coverage-report.md}; no number is asserted.
 * Regenerate the committed baseline with {@code TRUTH_UPDATE=1} or {@code -Dtruth.update=true}.
 */
class CoverageReportTest {

    private static final String CORPUS = "/golden/corpus-mpns.txt";

    private static <T> T safe(Supplier<T> s) {
        try {
            return s.get();
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static String pct(long n, long d) {
        return d == 0 ? "n/a" : String.format(Locale.ROOT, "%.1f%%", 100.0 * n / d);
    }

    private static Map<String, Long> count(List<String> mpns, java.util.function.Function<String, String> f) {
        Map<String, Long> m = new TreeMap<>();
        for (String s : mpns) {
            m.merge(f.apply(s), 1L, Long::sum);
        }
        return m;
    }

    private static void table(StringBuilder sb, String head, Map<String, Long> m, long total) {
        sb.append("| ").append(head).append(" | MPNs | share |\n|---|---|---|\n");
        m.entrySet().stream().sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .forEach(e -> sb.append("| ").append(e.getKey()).append(" | ").append(e.getValue()).append(" | ")
                        .append(pct(e.getValue(), total)).append(" |\n"));
        sb.append('\n');
    }

    private static void decoder(StringBuilder sb, String name, String scope, List<String> mpns,
                                Predicate<String> inScope, Predicate<String> nonEmpty) {
        List<String> scoped = new ArrayList<>();
        for (String s : mpns) {
            if (inScope.test(s)) {
                scoped.add(s);
            }
        }
        long ok = scoped.stream().filter(s -> Boolean.TRUE.equals(safe(() -> nonEmpty.test(s)))).count();
        sb.append("| ").append(name).append(" | ").append(scope).append(" | ").append(scoped.size()).append(" | ")
                .append(ok).append("/").append(scoped.size()).append(" (").append(pct(ok, scoped.size()))
                .append(") | ").append(scoped.size() - ok).append(" |\n");
    }

    private static boolean baseIs(String mpn, ComponentType base) {
        ComponentType t = safe(() -> MPNUtils.getComponentType(mpn));
        return t != null && t.getBaseType() == base;
    }

    @Test
    void writeCoverageReport() throws IOException {
        List<String> mpns;
        try (InputStream in = CoverageReportTest.class.getResourceAsStream(CORPUS)) {
            mpns = new String(in.readAllBytes(), StandardCharsets.UTF_8).lines()
                    .map(String::trim).filter(l -> !l.isEmpty() && !l.startsWith("#")).toList();
        }
        assertFalse(mpns.isEmpty());
        long total = mpns.size();

        StringBuilder sb = new StringBuilder("# Detection and decoder coverage\n\n");
        sb.append("Corpus: `golden/corpus-mpns.txt`, ").append(total).append(" part numbers. This counts what the ")
                .append("library answers, not whether the answers are right (see truth/README.md).\n\n");

        sb.append("## Detected type: `MPNUtils.getComponentType`\n\n");
        Map<String, Long> types = count(mpns, s -> {
            ComponentType t = safe(() -> MPNUtils.getComponentType(s));
            return t == null ? "(none)" : t.name();
        });
        table(sb, "type", types, total);

        sb.append("## Detected base type (`getBaseType` of the above)\n\n");
        table(sb, "base type", count(mpns, s -> {
            ComponentType t = safe(() -> MPNUtils.getComponentType(s));
            return t == null ? "(none)" : t.getBaseType().name();
        }), total);

        sb.append("## Detected type: `ComponentTypeDetector.determineComponentType`\n\n");
        Map<String, Long> det = count(mpns, s -> {
            ComponentType t = safe(() -> ComponentTypeDetector.determineComponentType(s));
            return t == null ? "(none)" : t.name();
        });
        long noneDet = det.getOrDefault("(none)", 0L);
        sb.append("No type: ").append(noneDet).append("/").append(total).append(" (").append(pct(noneDet, total))
                .append(").\n\n");
        table(sb, "type", det, total);

        sb.append("## Manufacturer: `ComponentManufacturer.fromMPN`\n\n");
        Map<String, Long> mf = count(mpns, s -> {
            ComponentManufacturer m = safe(() -> ComponentManufacturer.fromMPN(s));
            return m == null ? "(exception)" : m.name();
        });
        long unknown = mf.getOrDefault("UNKNOWN", 0L) + mf.getOrDefault("(exception)", 0L);
        sb.append("No manufacturer (UNKNOWN): ").append(unknown).append("/").append(total).append(" (")
                .append(pct(unknown, total)).append(").\n\n");
        table(sb, "manufacturer", mf, total);

        sb.append("## Decoders over the corpus\n\n");
        sb.append("Scope = corpus MPNs whose `MPNUtils.getComponentType` has the stated base type. ")
                .append("Decoded = non-empty result.\n\n");
        sb.append("| decoder | scope | MPNs in scope | decoded | empty |\n|---|---|---|---|---|\n");
        decoder(sb, "ResistorValueExtractor.ohms", "base type RESISTOR", mpns,
                s -> baseIs(s, ComponentType.RESISTOR), s -> ResistorValueExtractor.ohms(s).isPresent());
        decoder(sb, "ResistorValueExtractor.caseSize", "base type RESISTOR", mpns,
                s -> baseIs(s, ComponentType.RESISTOR), s -> ResistorValueExtractor.caseSize(s).isPresent());
        decoder(sb, "CapacitorPartNumberDecoder.decode", "base type CAPACITOR", mpns,
                s -> baseIs(s, ComponentType.CAPACITOR), s -> !CapacitorPartNumberDecoder.decode(s).isEmpty());
        decoder(sb, "MosfetPartNumberDecoder.decode", "base type MOSFET", mpns,
                s -> baseIs(s, ComponentType.MOSFET), s -> !MosfetPartNumberDecoder.decode(s).isEmpty());
        decoder(sb, "ResistorValueExtractor.ohms", "all corpus MPNs (false-positive view)", mpns,
                s -> true, s -> ResistorValueExtractor.ohms(s).isPresent());
        decoder(sb, "CapacitorPartNumberDecoder.decode", "all corpus MPNs (false-positive view)", mpns,
                s -> true, s -> !CapacitorPartNumberDecoder.decode(s).isEmpty());
        decoder(sb, "MosfetPartNumberDecoder.decode", "all corpus MPNs (false-positive view)", mpns,
                s -> true, s -> !MosfetPartNumberDecoder.decode(s).isEmpty());
        sb.append("\nOther calculators in `componentsimilaritycalculators` (Op-amp, Memory, Transistor, Diode, LED, ")
                .append("Logic, Regulator, MCU, Sensor, Connector) have no separate decoder class that exposes ")
                .append("an empty/non-empty result; they are covered by the truth set and the golden master only.\n");

        String report = sb.toString();
        System.out.println(report);
        Path target = Path.of("target", "coverage-report.md");
        Files.createDirectories(target.getParent());
        Files.writeString(target, report, StandardCharsets.UTF_8);
        if ("1".equals(System.getenv("TRUTH_UPDATE")) || Boolean.getBoolean("truth.update")) {
            Files.writeString(Path.of("src", "test", "resources", "truth", "baseline-coverage.md"), report,
                    StandardCharsets.UTF_8);
        }
    }
}
