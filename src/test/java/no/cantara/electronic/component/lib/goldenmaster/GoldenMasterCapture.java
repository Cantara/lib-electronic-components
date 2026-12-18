package no.cantara.electronic.component.lib.goldenmaster;

import no.cantara.electronic.component.BOM;
import no.cantara.electronic.component.BOMEntry;
import no.cantara.electronic.component.BOMType;
import no.cantara.electronic.component.PCBABOM;
import no.cantara.electronic.component.TechnicalAsset;
import no.cantara.electronic.component.lib.ComponentManufacturer;
import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.ComponentTypeDetector;
import no.cantara.electronic.component.lib.MPNUtils;
import no.cantara.electronic.component.lib.ManufacturerComponentType;
import no.cantara.electronic.component.lib.ManufacturerHandler;
import no.cantara.electronic.component.lib.ManufacturerHandlerFactory;
import no.cantara.electronic.component.lib.PatternRegistry;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.CapacitorSimilarityCalculator;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.ComponentSimilarityCalculator;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.ConnectorSimilarityCalculator;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.DiodeSimilarityCalculator;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.LEDSimilarityCalculator;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.LogicICSimilarityCalculator;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.MemorySimilarityCalculator;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.MicrocontrollerSimilarityCalculator;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.MosfetSimilarityCalculator;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.OpAmpSimilarityCalculator;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.ResistorSimilarityCalculator;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.SensorSimilarityCalculator;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.TransistorSimilarityCalculator;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.VoltageRegulatorSimilarityCalculator;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.Callable;

/**
 * Golden-master capture for lib-electronic-components (test scope only, no production code changes).
 *
 * <p>Writes plain-text, line-oriented, sorted files that are byte-identical across JVM runs.
 * Where a result is "the first match of an unordered set" ({@code Set.of} iteration order changes
 * between JVMs) the capture does NOT record the first-wins answer. It records the sorted set of tied
 * candidates, written {@code {A|B}}; a row whose answer does not depend on set order records one value.
 * The tied sets are computed by mirroring the production loops (see {@link #mpnUtilsCandidates},
 * {@link #detectorCandidates}); every real answer is checked to be a member of the mirrored set, and the
 * capture fails loudly if it is not (the mirror has diverged from production and must be updated).
 *
 * <p>Cursor: {@code PatternRegistry} holds one mutable "current handler class". Until handlers were matched with
 * {@code PatternRegistry.matchesForHandler}, {@code MPNUtils.getManufacturerHandler} (and so {@code getPackageCode})
 * moved it and the default {@code ManufacturerHandler.matches} read it, so a later result could depend on an earlier
 * call. Nothing on the read path reads or writes it any more. The capture still resets it before every row and
 * records it after the calls that used to move it (the separate {@value #CURSOR} file), so that a change which
 * brings the dependence back shows as a diff: {@code curHandler} and {@code curPkg} must stay at the reset value and
 * the {@code *After} columns must equal their pure counterparts.
 *
 * <p>Identity-hash order: {@code PatternRegistry} keeps patterns in {@code HashSet<Pattern>} and
 * {@code HashMap<Class|ComponentType, ...>}, whose iteration order follows identity hash codes, and four handlers
 * (TE, LogicIC, Murata, TDK) take {@code registry.getPattern(type)}, the first pattern of that set. Their answers
 * therefore depend on JVM hash-code generation (thread, CPU count, call history), not on the input only. The capture
 * pins this with {@code -XX:+UnlockExperimentalVMOptions -XX:hashCode=2} (every identity hash is 1, so such
 * collections iterate in insertion order). The capture must run in a fresh JVM with these options; the test starts one.
 *
 * <p>Usage: {@code java -XX:+UnlockExperimentalVMOptions -XX:hashCode=2 GoldenMasterCapture <output-dir> [stride [reverse]]}.
 */
public final class GoldenMasterCapture {

    public static final String PURE = "columns-pure.txt";
    public static final String CURSOR = "columns-cursor.txt";
    public static final String PAIRS = "pairs.txt";
    public static final String HANDLERS = "handlers.txt";
    public static final String BOM_JSON = "bom-json.txt";
    public static final List<String> FILES = List.of(PURE, CURSOR, PAIRS, HANDLERS, BOM_JSON);

    private static final String CORPUS = "/golden/corpus-mpns.txt";
    private static final String CORPUS_PAIRS = "/golden/corpus-pairs.txt";

    private GoldenMasterCapture() {
    }

    /** JVM options the capture must run with; see the class comment. */
    public static final List<String> JVM_OPTIONS = List.of("-XX:+UnlockExperimentalVMOptions", "-XX:hashCode=2");

    /** Set by the launcher to say the JVM was started with {@link #JVM_OPTIONS}. */
    public static final String PINNED_PROPERTY = "golden.pinned";

    public static void main(String[] args) throws Exception {
        if (args.length < 1 || args.length > 3) {
            System.err.println("usage: GoldenMasterCapture <output-dir> [stride [reverse]]");
            System.err.println("run with: java " + String.join(" ", JVM_OPTIONS) + " -cp <test+main+deps> ...");
            System.exit(2);
        }
        if (!Boolean.getBoolean(PINNED_PROPERTY)) {
            System.err.println("WARNING: not started with " + String.join(" ", JVM_OPTIONS)
                    + " (the launcher sets -D" + PINNED_PROPERTY + "=true): rows that depend on identity-hash order of HashSet/HashMap keys may differ from the baseline");
        }
        Path dir = Path.of(args[0]);
        Files.createDirectories(dir);
        int stride = args.length > 1 ? Integer.parseInt(args[1]) : 1;
        boolean reverse = args.length > 2 && Boolean.parseBoolean(args[2]);
        long t0 = System.nanoTime();
        Map<String, String> files = capture(stride, reverse);
        for (Map.Entry<String, String> e : files.entrySet()) {
            Files.writeString(dir.resolve(e.getKey()), e.getValue(), StandardCharsets.UTF_8);
        }
        System.out.println("golden-master capture ms=" + (System.nanoTime() - t0) / 1_000_000);
    }

    /** Captures all files into memory. Deterministic across JVM runs. */
    public static Map<String, String> capture() throws Exception {
        return capture(1, false);
    }

    /**
     * Captures every {@code stride}-th corpus row and pair, optionally in reverse order. Used by the test to prove
     * that rows do not depend on each other: a reversed subset capture must reproduce the full capture's rows.
     * Row order of a reversed capture is reversed (not sorted); compare by the first cells, not by position.
     */
    public static Map<String, String> capture(int stride, boolean reverse) throws Exception {
        long t0 = System.nanoTime();
        Capture c = new Capture(stride, reverse);
        Map<String, String> out = new LinkedHashMap<>();
        // Deliberately single-threaded: ComponentManufacturer.getHandler() publishes the handler before its patterns are
        // initialised, so concurrent first use gives wrong answers (seen as C55x -> UNKNOWN in some runs).
        // Pure columns first, then the cursor-moving columns (each row starts from a reset cursor).
        out.put(PURE, c.pure());
        out.put(CURSOR, c.cursor());
        out.put(PAIRS, c.pairs());
        out.put(HANDLERS, c.handlers());
        out.put(BOM_JSON, c.bomJson());
        System.out.println("golden-master capture total ms=" + (System.nanoTime() - t0) / 1_000_000
                + " (timing only, not compared)");
        StringBuilder slow = new StringBuilder();
        new TreeMap<>(Capture.NANOS).forEach((k, v) -> slow.append(' ').append(k).append('=').append(v / 1_000_000));
        System.out.println("golden-master column ms:" + slow);
        Capture.NANOS.clear();
        return out;
    }

    // ------------------------------------------------------------------------------------------

    private static final class Capture {
        private final List<String> corpus;
        private final List<String[]> pairs;
        private final PatternRegistry registry;
        private final Field cursorField;
        private final Class<?> initialCursor;
        private final Method score;
        private final Method moreSpecific;
        private final List<ComponentSimilarityCalculator> mpnUtilsCalculators;
        private final Method defaultSimilarity;
        private final List<ComponentSimilarityCalculator> directCalculators = List.of(
                new VoltageRegulatorSimilarityCalculator(), new LEDSimilarityCalculator(),
                new OpAmpSimilarityCalculator(), new LogicICSimilarityCalculator(),
                new MemorySimilarityCalculator(), new DiodeSimilarityCalculator(),
                new SensorSimilarityCalculator(), new MosfetSimilarityCalculator(),
                new TransistorSimilarityCalculator(), new MicrocontrollerSimilarityCalculator(),
                new ResistorSimilarityCalculator(), new CapacitorSimilarityCalculator(),
                new ConnectorSimilarityCalculator());
        private final Map<String, Set<ComponentType>> detectorCache = new java.util.concurrent.ConcurrentHashMap<>();

        @SuppressWarnings("unchecked")
        Capture(int stride, boolean reverse) throws Exception {
            List<String> allCorpus = readLines(CORPUS, false);
            List<String[]> allPairs = new ArrayList<>();
            for (String l : readLines(CORPUS_PAIRS, true)) {
                String[] p = l.split("\t", -1);
                if (p.length != 2) {
                    throw new IllegalStateException("bad pair line: " + l);
                }
                allPairs.add(p);
            }
            corpus = new ArrayList<>();
            for (int i = 0; i < allCorpus.size(); i += stride) {
                corpus.add(allCorpus.get(i));
            }
            pairs = new ArrayList<>();
            for (int i = 0; i < allPairs.size(); i += stride) {
                pairs.add(allPairs.get(i));
            }
            if (reverse) {
                Collections.reverse(corpus);
                Collections.reverse(pairs);
            }
            MPNUtils.normalize("x"); // force class initialisation
            Field rf = MPNUtils.class.getDeclaredField("registry");
            rf.setAccessible(true);
            registry = (PatternRegistry) rf.get(null);
            Field cf = null;
            try {
                cf = PatternRegistry.class.getDeclaredField("currentHandlerClass");
                cf.setAccessible(true);
            } catch (NoSuchFieldException e) {
                // cursor removed by a later refactor: nothing to reset or record
            }
            cursorField = cf;
            List<ManufacturerHandler> hs = new ArrayList<>(ManufacturerHandlerFactory.getHandlers());
            hs.sort(Comparator.comparing(h -> h.getClass().getName()));
            initialCursor = hs.get(hs.size() - 1).getClass(); // what MPNUtils' static initialiser leaves behind
            score = MPNUtils.class.getDeclaredMethod("getTypeSpecificityScore", ComponentType.class);
            score.setAccessible(true);
            moreSpecific = ComponentTypeDetector.class.getDeclaredMethod("isMoreSpecific",
                    ComponentType.class, ComponentType.class);
            moreSpecific.setAccessible(true);
            Field calcs = MPNUtils.class.getDeclaredField("calculators");
            calcs.setAccessible(true);
            mpnUtilsCalculators = (List<ComponentSimilarityCalculator>) calcs.get(null);
            defaultSimilarity = MPNUtils.class.getDeclaredMethod("calculateDefaultSimilarity",
                    String.class, String.class, ComponentType.class, ComponentType.class);
            defaultSimilarity.setAccessible(true);
        }

        private static List<String> readLines(String resource, boolean keepDuplicates) throws IOException {
            try (InputStream in = GoldenMasterCapture.class.getResourceAsStream(resource)) {
                if (in == null) {
                    throw new IllegalStateException("missing resource " + resource);
                }
                List<String> lines = new ArrayList<>();
                for (String l : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n", -1)) {
                    if (l.isEmpty() || l.startsWith("#")) {
                        continue;
                    }
                    lines.add(l);
                }
                if (!keepDuplicates) {
                    return new ArrayList<>(new TreeSet<>(lines)); // sorted, no duplicates
                }
                return lines;
            }
        }

        // ---- cursor ------------------------------------------------------------------------

        @SuppressWarnings("removal") // the deprecated cursor is reset on purpose until it is removed
        void resetCursor() {
            registry.setCurrentHandlerClass(initialCursor);
        }

        String readCursor() {
            if (cursorField == null) {
                return "n/a";
            }
            try {
                Object c = cursorField.get(registry);
                return c == null ? "null" : ((Class<?>) c).getSimpleName();
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        }

        // ---- value formatting -----------------------------------------------------------------

        static String esc(String s) {
            return s == null ? "null" : s.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n").replace("\r", "\\r");
        }

        static String fmt6(double d) {
            return String.format(Locale.ROOT, "%.6f", d);
        }

        /** Single value, or {A|B} for a tied candidate set. */
        static String fmtSet(Set<String> s) {
            List<String> l = new ArrayList<>(new TreeSet<>(s));
            return l.size() == 1 ? l.get(0) : "{" + String.join("|", l) + "}";
        }

        static Set<String> names(Set<ComponentType> s) {
            Set<String> r = new TreeSet<>();
            for (ComponentType t : s) {
                r.add(String.valueOf(t));
            }
            return r;
        }

        static String sortedList(Collection<String> c) {
            return "[" + String.join(",", new TreeSet<>(c)) + "]";
        }

        static String err(Throwable e) {
            return "ERR:" + e.getClass().getSimpleName();
        }

        static final Map<String, Long> NANOS = new java.util.concurrent.ConcurrentHashMap<>();

        static void col(StringBuilder sb, String key, Callable<?> c) {
            String v;
            long t0 = System.nanoTime();
            try {
                v = esc(String.valueOf(c.call()));
            } catch (Throwable e) {
                v = err(e);
            }
            NANOS.merge(key.startsWith("calc.") ? "calc.*" : key, System.nanoTime() - t0, Long::sum);
            sb.append('\t').append(key).append('=').append(v);
        }

        // ---- tie mirrors ---------------------------------------------------------------------

        /**
         * Mirrors {@code MPNUtils.getComponentType}: the winner is the first handler (TreeSet order, stable)
         * that reaches the top specificity score, and inside that handler the first type in
         * {@code getSupportedTypes()} order (unstable) with that score. Returns the set of types that can win.
         * Empty means "no handler type matched"; the generic fall-through is returned as a one-element set.
         */
        Set<ComponentType> mpnUtilsCandidates(String x) throws Exception {
            int best = -1;
            ManufacturerHandler bh = null;
            Set<ComponentType> bt = new TreeSet<>();
            for (ManufacturerHandler h : ManufacturerHandlerFactory.getHandlers()) {
                for (ComponentType t : h.getSupportedTypes()) {
                    if (h.matches(x, t, registry)) {
                        int s = (int) score.invoke(null, t);
                        if (s > best) {
                            best = s;
                            bh = h;
                            bt = new TreeSet<>();
                            bt.add(t);
                        } else if (s == best && h == bh) {
                            bt.add(t);
                        }
                    }
                }
            }
            if (!bt.isEmpty()) {
                return bt;
            }
            for (ComponentType t : ComponentType.values()) {
                if (!t.name().contains("_") && registry.matches(x, t)) {
                    return new TreeSet<>(Set.of(t));
                }
            }
            return new TreeSet<>();
        }

        private static boolean isOpAmp(ComponentType type) {
            return type == ComponentType.OPAMP || type == ComponentType.OPAMP_TI
                    || type == ComponentType.OPAMP_ON || (type != null && type.name().startsWith("OPAMP_"));
        }

        /**
         * Mirrors {@code ComponentTypeDetector.determineComponentType}: fixed early returns, the LM358
         * "first op-amp type in set order" rule, and the fold over matched types with the non-total
         * {@code isMoreSpecific}. Returns every type any iteration order can produce (empty = null result).
         */
        Set<ComponentType> detectorCandidates(String x) {
            return detectorCache.computeIfAbsent(x, k -> {
                try {
                    return computeDetectorCandidates(k);
                } catch (Exception e) {
                    throw new IllegalStateException("detector mirror failed for " + k, e);
                }
            });
        }

        private Set<ComponentType> computeDetectorCandidates(String x) throws Exception {
            Set<ComponentType> res = new TreeSet<>();
            if (x == null || x.isEmpty()) {
                return res;
            }
            ComponentManufacturer mf = ComponentManufacturer.fromMPN(x);
            if (x.matches("^(?:LM|MC)?(?:78|79)\\d{2}.*") || x.matches("^LM317.*")) {
                res.add(ComponentType.VOLTAGE_REGULATOR_LINEAR_TI);
                return res;
            }
            if (x.matches("^74.*")) {
                res.add(ComponentType.IC);
                return res;
            }
            ManufacturerHandler handler = mf.getHandler();
            Set<ComponentType> supported = handler.getSupportedTypes();
            if (x.startsWith("LM358")) {
                for (ComponentType t : supported) {
                    if (isOpAmp(t)) {
                        res.add(t);
                    }
                }
                if (!res.isEmpty()) {
                    return res;
                }
            }
            List<ComponentType> matched = new ArrayList<>();
            for (ComponentType t : supported) {
                if (handler.matches(x, t, mf.getPatterns())) {
                    matched.add(t);
                }
            }
            if (matched.isEmpty()) {
                return res;
            }
            matched.sort(Comparator.comparing(ComponentType::name));
            for (ComponentType t : foldResults(matched)) {
                res.add(t == ComponentType.LOGIC_IC && x.matches("^74.*") ? ComponentType.IC : t);
            }
            return res;
        }

        /** All values of {@code b=first; for t: if more(t,b) b=t} over every permutation (exact up to 16 types). */
        private Set<ComponentType> foldResults(List<ComponentType> m) throws Exception {
            int n = m.size();
            Set<ComponentType> out = new TreeSet<>();
            if (n == 1) {
                out.add(m.get(0));
                return out;
            }
            boolean[][] more = new boolean[n][n];
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    more[i][j] = i != j && (boolean) moreSpecific.invoke(null, m.get(i), m.get(j));
                }
            }
            if (n <= 16) {
                int full = (1 << n) - 1;
                Set<Integer> seen = new HashSet<>();
                ArrayDeque<Integer> q = new ArrayDeque<>();
                for (int i = 0; i < n; i++) {
                    int s = ((1 << i) << 4) | i;
                    seen.add(s);
                    q.add(s);
                }
                while (!q.isEmpty()) {
                    int s = q.poll();
                    int mask = s >>> 4;
                    int b = s & 15;
                    if (mask == full) {
                        out.add(m.get(b));
                        continue;
                    }
                    for (int t = 0; t < n; t++) {
                        if ((mask & (1 << t)) == 0) {
                            int nb = more[t][b] ? t : b;
                            int ns = ((mask | (1 << t)) << 4) | nb;
                            if (seen.add(ns)) {
                                q.add(ns);
                            }
                        }
                    }
                }
                return out;
            }
            // More than 16 matched types: seeded shuffles (deterministic, may under-report rare outcomes).
            Random rnd = new Random(0x5eedL);
            List<Integer> idx = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                idx.add(i);
            }
            for (int k = 0; k < 3000; k++) {
                Collections.shuffle(idx, rnd);
                int b = idx.get(0);
                for (int t : idx) {
                    if (more[t][b]) {
                        b = t;
                    }
                }
                out.add(m.get(b));
            }
            return out;
        }

        /** Real answer and mirrored candidate set; returns the value or the tied set, verifying membership. */
        String tied(String what, String x, Callable<?> real, Callable<Set<ComponentType>> cands) throws Exception {
            Object r;
            try {
                r = real.call();
            } catch (Throwable e) {
                return err(e);
            }
            Set<ComponentType> c = cands.call();
            String rs = String.valueOf(r);
            if (c.isEmpty()) {
                if (r != null) {
                    throw diverged(what, x, rs, c);
                }
                return "null";
            }
            if (!names(c).contains(rs)) {
                throw diverged(what, x, rs, c);
            }
            return fmtSet(names(c));
        }

        private static IllegalStateException diverged(String what, String x, String real, Set<ComponentType> c) {
            return new IllegalStateException("golden-master mirror diverged from production for " + what + " on '"
                    + x + "': real=" + real + " mirrored candidates=" + c
                    + " (update the mirror in GoldenMasterCapture)");
        }

        /** Predicate evaluated on every candidate type (tied rows) or called directly (single-valued rows). */
        String pred(String what, String x, Set<ComponentType> cands, Callable<Boolean> real,
                    java.util.function.Function<ComponentType, Boolean> mirror) throws Exception {
            boolean r;
            try {
                r = real.call();
            } catch (Throwable e) {
                return err(e);
            }
            if (cands.size() <= 1) {
                return String.valueOf(r);
            }
            Set<String> outcomes = new TreeSet<>();
            for (ComponentType t : cands) {
                outcomes.add(String.valueOf(mirror.apply(t)));
            }
            if (!outcomes.contains(String.valueOf(r))) {
                throw new IllegalStateException("golden-master predicate mirror diverged: " + what + " on '" + x + "'");
            }
            return fmtSet(outcomes);
        }

        private static boolean detAnalog(ComponentType type) {
            if (type == null) {
                return false;
            }
            boolean known = type == ComponentType.TEMPERATURE_SENSOR || type == ComponentType.OPAMP
                    || type == ComponentType.OPAMP_TI || type == ComponentType.OPAMP_ON || type.name().startsWith("OPAMP_");
            if (known) {
                return true;
            }
            return type == ComponentType.ANALOG_IC || type == ComponentType.OPAMP || type == ComponentType.VOLTAGE_REGULATOR
                    || (type.getBaseType() != null && (type.getBaseType() == ComponentType.OPAMP
                    || type.getBaseType() == ComponentType.VOLTAGE_REGULATOR
                    || type.getBaseType() == ComponentType.ANALOG_IC));
        }

        private static boolean mpnAnalog(ComponentType type) {
            return type != null && (type == ComponentType.OPAMP || type == ComponentType.VOLTAGE_REGULATOR
                    || type.getBaseType() == ComponentType.OPAMP || type.getBaseType() == ComponentType.VOLTAGE_REGULATOR);
        }

        /** isDigitalIC makes two independent determineComponentType calls: evaluate all pairs. */
        String digitalPred(String what, String x, Set<ComponentType> cands, Callable<Boolean> real,
                           boolean mpnUtilsVariant) throws Exception {
            boolean r;
            try {
                r = real.call();
            } catch (Throwable e) {
                return err(e);
            }
            if (cands.size() <= 1) {
                return String.valueOf(r);
            }
            Set<String> outcomes = new TreeSet<>();
            for (ComponentType t1 : cands) {
                for (ComponentType t2 : cands) {
                    boolean v;
                    if (mpnUtilsVariant) {
                        if (x.startsWith("74") || x.startsWith("CD4")) {
                            v = true;
                        } else {
                            v = t1 == ComponentType.IC && !mpnAnalog(t2);
                        }
                    } else {
                        if (detAnalog(t1)) {
                            v = false;
                        } else if (x.startsWith("74") || x.startsWith("CD4")) {
                            v = true;
                        } else {
                            v = t2 == ComponentType.DIGITAL_IC || (t2 == ComponentType.IC && !detAnalog(t2));
                        }
                    }
                    outcomes.add(String.valueOf(v));
                }
            }
            if (!outcomes.contains(String.valueOf(r))) {
                throw new IllegalStateException("golden-master predicate mirror diverged: " + what + " on '" + x + "'");
            }
            return fmtSet(outcomes);
        }

        // ---- pure columns -----------------------------------------------------------------------

        String pure() throws Exception {
            StringBuilder sb = new StringBuilder();
            sb.append("# golden master: pure columns, one row per part number (tab separated key=value).\n");
            sb.append("# {A|B} = sorted set of tied candidates (result depends on Set.of iteration order); a single value = order independent.\n");
            sb.append("# Cursor is reset to its post-initialisation value before every row. See README.md.\n");
            for (String x : corpus) {
                resetCursor();
                Set<ComponentType> det = detectorCandidates(x);
                StringBuilder r = new StringBuilder(esc(x));
                col(r, "mfr", () -> MPNUtils.getManufacturer(x));
                col(r, "mfrRaw", () -> ComponentManufacturer.fromMPN(x));
                col(r, "norm", () -> MPNUtils.normalize(x));
                typesColumns(r, x, det);
                tiedCol(r, "det", () -> tied("determineComponentType", x,
                        () -> ComponentTypeDetector.determineComponentType(x), () -> det));
                col(r, "fromMPN", () -> ComponentType.fromMPN(x));
                tiedCol(r, "mpnType", () -> tied("MPNUtils.getComponentType", x,
                        () -> MPNUtils.getComponentType(x), () -> mpnUtilsCandidates(x)));
                tiedCol(r, "specific", () -> specific(x));
                col(r, "matching", () -> sortedList(names(MPNUtils.getMatchingTypes(x))));
                tiedCol(r, "mAnalog", () -> pred("MPNUtils.isAnalogIC", x, det, () -> MPNUtils.isAnalogIC(x), Capture::mpnAnalog));
                tiedCol(r, "mDigital", () -> digitalPred("MPNUtils.isDigitalIC", x, det, () -> MPNUtils.isDigitalIC(x), true));
                tiedCol(r, "mMosfet", () -> pred("MPNUtils.isMosfet", x, det, () -> MPNUtils.isMosfet(x),
                        t -> t != null && t.getBaseType() == ComponentType.MOSFET));
                tiedCol(r, "dAnalog", () -> pred("Detector.isAnalogIC", x, det, () -> ComponentTypeDetector.isAnalogIC(x), Capture::detAnalog));
                tiedCol(r, "dDigital", () -> digitalPred("Detector.isDigitalIC", x, det, () -> ComponentTypeDetector.isDigitalIC(x), false));
                tiedCol(r, "dMosfet", () -> pred("Detector.isMosfet", x, det, () -> ComponentTypeDetector.isMosfet(x),
                        t -> t != null && (t == ComponentType.MOSFET || t.getBaseType() == ComponentType.MOSFET)));
                col(r, "isRes", () -> ComponentTypeDetector.isResistor(x));
                col(r, "isCap", () -> ComponentTypeDetector.isCapacitor(x));
                col(r, "isTrans", () -> ComponentTypeDetector.isTransistor(x));
                col(r, "isDiode", () -> ComponentTypeDetector.isDiode(x));
                col(r, "isIC", () -> ComponentTypeDetector.isIC(x));
                col(r, "isInd", () -> ComponentTypeDetector.isInductor(x));
                col(r, "isXtal", () -> ComponentTypeDetector.isCrystal(x));
                col(r, "strip", () -> MPNUtils.stripPackageSuffix(x));
                col(r, "suffix", () -> MPNUtils.getPackageSuffix(x).orElse(null));
                col(r, "mfrPkg", () -> extracted(ComponentManufacturer.fromMPN(x).getHandler(), x, false));
                col(r, "mfrSeries", () -> extracted(ComponentManufacturer.fromMPN(x).getHandler(), x, true));
                col(r, "findInText", () -> MPNUtils.findMPNInText(x));
                sb.append(r).append('\n');
            }
            return sb.toString();
        }

        private static void tiedCol(StringBuilder r, String key, Callable<String> c) {
            String v;
            long t0 = System.nanoTime();
            try {
                v = esc(c.call());
            } catch (RuntimeException e) {
                throw e;
            } catch (Exception e) {
                v = err(e);
            }
            NANOS.merge(key, System.nanoTime() - t0, Long::sum);
            r.append('\t').append(key).append('=').append(v);
        }

        /** determineSpecificType returns the first match in set order: record all types that can win. */
        private String specific(String x) throws Exception {
            Object real;
            try {
                real = ComponentTypeDetector.determineSpecificType(x);
            } catch (Throwable e) {
                return err(e);
            }
            ComponentManufacturer mf = ComponentManufacturer.fromMPN(x);
            ManufacturerHandler h = mf.getHandler();
            Set<ComponentType> c = new TreeSet<>();
            for (ComponentType t : h.getSupportedTypes()) {
                if (h.matches(x, t, mf.getPatterns())) {
                    c.add(t);
                }
            }
            if (c.isEmpty() ? real != null : !names(c).contains(String.valueOf(real))) {
                throw diverged("determineSpecificType", x, String.valueOf(real), c);
            }
            return c.isEmpty() ? "null" : fmtSet(names(c));
        }

        /** Types for which MPNUtils.matchesType is true; base types depend on the detector result (tie aware). */
        private void typesColumns(StringBuilder r, String x, Set<ComponentType> det) throws Exception {
            Set<String> yes = new TreeSet<>();
            Set<String> tiedTypes = new TreeSet<>();
            Set<String> errs = new TreeSet<>();
            // Cost bound: matchesType for a manufacturer-specific type (name contains "_") is the resolved
            // manufacturer's own handler.matches(x, t). Types the handler does not declare are skipped (they
            // cost 285 handler calls per row and were verified false for the whole committed corpus).
            Set<ComponentType> declared = ComponentManufacturer.fromMPN(x).getHandler().getSupportedTypes();
            for (ComponentType t : ComponentType.values()) {
                if (t.name().contains("_") && !declared.contains(t)) {
                    continue;
                }
                boolean real;
                try {
                    real = MPNUtils.matchesType(x, t);
                } catch (Throwable e) {
                    errs.add(t.name());
                    continue;
                }
                if (t.name().contains("_") || det.size() <= 1) {
                    if (real) {
                        yes.add(t.name());
                    }
                    continue;
                }
                boolean byManufacturer = false;
                for (ComponentManufacturer m : ComponentManufacturer.getManufacturersForType(t)) {
                    if (m.matchesPattern(x, t)) {
                        byManufacturer = true;
                        break;
                    }
                }
                Set<Boolean> outcomes = new HashSet<>();
                if (byManufacturer) {
                    outcomes.add(true);
                } else {
                    for (ComponentType c : det) {
                        outcomes.add(c != null && t == c.getBaseType());
                    }
                }
                if (!outcomes.contains(real)) {
                    throw new IllegalStateException("golden-master matchesType mirror diverged on '" + x + "' type " + t);
                }
                if (outcomes.size() == 2) {
                    tiedTypes.add(t.name());
                } else if (outcomes.contains(true)) {
                    yes.add(t.name());
                }
            }
            r.append("\ttypes=").append(sortedList(yes));
            if (!tiedTypes.isEmpty()) {
                r.append("\ttypesTied=").append(sortedList(tiedTypes));
            }
            if (!errs.isEmpty()) {
                r.append("\ttypesErr=").append(sortedList(errs));
            }
        }

        // ---- unordered handler extractors ---------------------------------------------------------

        /**
         * A few handlers return the first entry of a {@code Map.ofEntries} that matches (JSTHandler.extractSeries,
         * ASMediaHandler and GoodArkHandler.extractPackageCode), so the answer depends on the JVM's map order.
         * The candidates are the values of every matching entry of that map. If the real answer is one of them and
         * there is more than one distinct candidate, the sorted candidate set is recorded: the set is a function of
         * the part number only, so it is the same in every JVM whether the loop or an earlier branch produced it.
         */
        String extracted(ManufacturerHandler h, String x, boolean series) {
            String real;
            try {
                real = series ? h.extractSeries(x) : h.extractPackageCode(x);
            } catch (Throwable e) {
                return err(e);
            }
            Set<String> cands = unorderedCandidates(h, x, series);
            if (cands.size() > 1 && cands.contains(real)) {
                return fmtSet(cands);
            }
            return esc(real);
        }

        private Set<String> unorderedCandidates(ManufacturerHandler h, String x, boolean series) {
            String name = h.getClass().getSimpleName();
            String field;
            boolean upper;
            if (series && name.equals("JSTHandler")) {
                field = "SERIES_FAMILIES";
                upper = false;
            } else if (!series && (name.equals("ASMediaHandler") || name.equals("GoodArkHandler"))) {
                field = "PACKAGE_CODES";
                upper = true;
            } else {
                return Set.of();
            }
            try {
                Field f = h.getClass().getDeclaredField(field);
                f.setAccessible(true);
                Map<?, ?> m = (Map<?, ?>) f.get(null);
                String in = upper ? x.toUpperCase() : x;
                if (name.equals("ASMediaHandler")) {
                    String clean = in.replaceAll("-?(REEL|TRAY|TR)$", "");
                    int hy = clean.indexOf('-');
                    if (hy <= 0 || hy >= clean.length() - 1) {
                        return Set.of();
                    }
                    in = clean.substring(hy + 1);
                }
                Set<String> out = new TreeSet<>();
                for (Map.Entry<?, ?> e : m.entrySet()) {
                    String k = String.valueOf(e.getKey());
                    boolean hit = series ? in.startsWith(k) : name.equals("ASMediaHandler") ? in.contains(k) : in.endsWith(k);
                    if (hit) {
                        out.add(series ? k : String.valueOf(e.getValue()));
                    }
                }
                return out;
            } catch (ReflectiveOperationException e) {
                return Set.of();
            }
        }

        // ---- cursor-moving columns ---------------------------------------------------------------

        String cursor() throws Exception {
            StringBuilder sb = new StringBuilder();
            sb.append("# golden master: columns that go through MPNUtils.getManufacturerHandler and getPackageCode. These calls used\n");
            sb.append("# to move the shared PatternRegistry cursor (current handler class), which the default ManufacturerHandler.matches\n");
            sb.append("# read. Handlers are now matched against their own patterns and nothing on the read path touches the cursor:\n");
            sb.append("# cur* must stay at the value the capture resets to, and *After must equal the pure column of the same name.\n");
            for (String x : corpus) {
                StringBuilder r = new StringBuilder(esc(x));
                resetCursor();
                col(r, "handler", () -> {
                    ManufacturerHandler h = MPNUtils.getManufacturerHandler(x);
                    return h == null ? "null" : h.getClass().getSimpleName();
                });
                r.append("\tcurHandler=").append(esc(readCursor()));
                resetCursor();
                col(r, "pkgCode", () -> {
                    String real = MPNUtils.getPackageCode(x);
                    ManufacturerHandler h = MPNUtils.getManufacturerHandler(x);
                    Set<String> c = h == null ? Set.of() : unorderedCandidates(h, x, false);
                    return c.size() > 1 && c.contains(real) ? fmtSet(c) : real;
                });
                r.append("\tcurPkg=").append(esc(readCursor()));
                resetCursor();
                col(r, "series", () -> {
                    ManufacturerHandler h = MPNUtils.getManufacturerHandler(x);
                    return h == null ? "null" : extracted(h, x, true);
                });
                resetCursor();
                try {
                    MPNUtils.getManufacturerHandler(x);
                } catch (Throwable e) {
                    // recorded by the handler column
                }
                tiedCol(r, "mpnTypeAfter", () -> tied("MPNUtils.getComponentType after cursor move", x,
                        () -> MPNUtils.getComponentType(x), () -> mpnUtilsCandidates(x)));
                col(r, "matchingAfter", () -> sortedList(names(MPNUtils.getMatchingTypes(x))));
                col(r, "findInTextAfter", () -> MPNUtils.findMPNInText(x));
                sb.append(r).append('\n');
            }
            resetCursor();
            return sb.toString();
        }

        // ---- pairs ---------------------------------------------------------------------------------

        String pairs() throws Exception {
            StringBuilder sb = new StringBuilder();
            sb.append("# golden master: pair columns (A, B, then key=value). sim = MPNUtils.calculateSimilarity as 6 decimals for A,B / B,A.\n");
            sb.append("# {x|y} = tied: the pair result depends on which type a Set.of-order tie picks. calc.* = the calculator called directly\n");
            sb.append("# (new PatternRegistry()), only for calculators applicable to a candidate type of A or B.\n");
            for (String[] p : pairs) {
                String a = p[0];
                String b = p[1];
                Set<ComponentType> ca = detectorCandidates(a);
                Set<ComponentType> cb = detectorCandidates(b);
                StringBuilder r = new StringBuilder(esc(a)).append('\t').append(esc(b));
                r.append("\tsim=").append(sim(a, b, ca, cb)).append('/').append(sim(b, a, cb, ca));
                col(r, "equiv", () -> MPNUtils.isEquivalentMPN(a, b) + "/" + MPNUtils.isEquivalentMPN(b, a));
                Set<ComponentType> union = new TreeSet<>(ca);
                union.addAll(cb);
                for (ComponentSimilarityCalculator calc : directCalculators) {
                    boolean applicable = false;
                    for (ComponentType t : union) {
                        if (calc.isApplicable(t)) {
                            applicable = true;
                            break;
                        }
                    }
                    if (applicable) {
                        String name = calc.getClass().getSimpleName().replace("SimilarityCalculator", "");
                        col(r, "calc." + name, () -> fmt6(calc.calculateSimilarity(a, b, new PatternRegistry()))
                                + "/" + fmt6(calc.calculateSimilarity(b, a, new PatternRegistry())));
                    }
                }
                sb.append(r).append('\n');
            }
            return sb.toString();
        }

        private String sim(String a, String b, Set<ComponentType> ca, Set<ComponentType> cb) throws Exception {
            double real;
            try {
                real = MPNUtils.calculateSimilarity(a, b);
            } catch (Throwable e) {
                return err(e);
            }
            if (ca.size() <= 1 && cb.size() <= 1) {
                return fmt6(real);
            }
            Set<String> outcomes = new TreeSet<>();
            if (a.equals(b)) {
                outcomes.add(fmt6(1.0));
            } else {
                List<ComponentType> la = ca.isEmpty() ? Collections.singletonList(null) : new ArrayList<>(ca);
                List<ComponentType> lb = cb.isEmpty() ? Collections.singletonList(null) : new ArrayList<>(cb);
                for (ComponentType t1 : la) {
                    for (ComponentType t2 : lb) {
                        outcomes.add(fmt6(mirrorSimilarity(a, b, t1, t2)));
                    }
                }
            }
            if (!outcomes.contains(fmt6(real))) {
                throw new IllegalStateException("golden-master similarity mirror diverged on '" + a + "' / '" + b
                        + "': real=" + fmt6(real) + " mirrored=" + outcomes);
            }
            return fmtSet(outcomes);
        }

        /** Mirrors MPNUtils.calculateSimilarity after the two type lookups. */
        private double mirrorSimilarity(String a, String b, ComponentType t1, ComponentType t2) throws Exception {
            if (t1 == null || t2 == null) {
                return 0.0;
            }
            PatternRegistry pr = new PatternRegistry();
            for (ComponentSimilarityCalculator calc : mpnUtilsCalculators) {
                if (calc.isApplicable(t1) || calc.isApplicable(t2)) {
                    return calc.calculateSimilarity(a, b, pr);
                }
            }
            return (double) defaultSimilarity.invoke(null, a, b, t1, t2);
        }

        // ---- handlers --------------------------------------------------------------------------------

        String handlers() {
            StringBuilder sb = new StringBuilder();
            sb.append("# golden master: per handler (sorted by class name): declared component types and manufacturer types.\n");
            List<ManufacturerHandler> hs = new ArrayList<>(ManufacturerHandlerFactory.getHandlers());
            hs.sort(Comparator.comparing(h -> h.getClass().getName()));
            for (ManufacturerHandler h : hs) {
                StringBuilder r = new StringBuilder(h.getClass().getName());
                col(r, "types", () -> sortedList(names(h.getSupportedTypes())));
                col(r, "mfrTypes", () -> {
                    Set<String> s = new TreeSet<>();
                    for (ManufacturerComponentType t : h.getManufacturerTypes()) {
                        s.add(t.name());
                    }
                    return sortedList(s);
                });
                sb.append(r).append('\n');
            }
            return sb.toString();
        }

        // ---- BOM / PCBABOM / BOMEntry JSON fixtures -------------------------------------------------

        String bomJson() throws Exception {
            JsonMapper mapper = JsonMapper.builder().enable(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS).build();
            Map<String, Object> fixtures = new TreeMap<>();
            fixtures.put("1-bomEntry", entry("ATTINY84A-SSU", "Microchip", "SOIC-14", "1", "U1", "Core", "AVR"));
            BOM basic = new BOM();
            basic.setId("bom-1");
            basic.setProductionNo("TSM-2024-001");
            basic.setCustomerName("Example Customer");
            basic.setOrderNo("ORD-1");
            basic.setBomType(BOMType.PLANNING);
            basic.setVersion("1.0");
            basic.setQuantity("100");
            basic.setBomEntries(new ArrayList<>(List.of(
                    entry("ATTINY84A-SSU", "Microchip", "SOIC-14", "1", "U1", "Flash", "8KB"),
                    entry("RC0603FR-0710KL", "Yageo", "0603", "4", "R1", "Tolerance", "1%"))));
            fixtures.put("2-bom", basic);
            PCBABOM pcba = new PCBABOM("TSM-2024-002", "Example Customer", "ORD-2",
                    new ArrayList<>(List.of(entry("STM32F103C8T6", "STMicroelectronics", "LQFP-48", "1", "U2", "Core", "Cortex-M3"))));
            pcba.setId("pcba-1");
            pcba.setVersion("2.1");
            pcba.setQuantity("25");
            pcba.setPlannedProductionDate(java.time.LocalDate.of(2026, 1, 15));
            pcba.getTestJigDetails().put("level", "FUNCTIONAL");
            pcba.getAssemblyDetails().put("ipcClass", "3");
            TechnicalAsset asset = TechnicalAsset.createPCBDesign("PCB-1", "1.0", "gerber/PCB-1.zip");
            asset.setName("Example board");
            pcba.setPcbReference(asset);
            fixtures.put("3-pcbaBom", pcba);
            PCBABOM bare = new PCBABOM();
            bare.setId("pcba-2");
            fixtures.put("4-pcbaBomBare", bare);
            BOM empty = new BOM();
            empty.setId("bom-2");
            fixtures.put("5-bomEmpty", empty);

            StringBuilder sb = new StringBuilder();
            sb.append("# golden master: JSON of BOM / PCBABOM / BOMEntry fixtures built in code (Jackson, map keys ordered).\n");
            sb.append("# Catches class-name, property-name and ordering changes in persisted data. rt = serialise, read back, serialise again.\n");
            for (Map.Entry<String, Object> e : fixtures.entrySet()) {
                Object o = e.getValue();
                String json;
                String rt;
                try {
                    json = mapper.writeValueAsString(o);
                    Object back = mapper.readValue(json, o.getClass());
                    rt = json.equals(mapper.writeValueAsString(back)) ? "same" : "differs:" + mapper.writeValueAsString(back);
                } catch (Throwable ex) {
                    json = err(ex) + ":" + String.valueOf(ex.getMessage()).split("\n")[0];
                    rt = "n/a";
                }
                sb.append(e.getKey()).append('\t').append(o.getClass().getName()).append('\t').append(esc(json))
                        .append("\trt=").append(esc(rt)).append('\n');
            }
            return sb.toString();
        }

        private static BOMEntry entry(String mpn, String mfr, String pkg, String qty, String designator,
                                      String specKey, String specValue) {
            BOMEntry e = new BOMEntry();
            e.setMpn(mpn);
            e.setManufacturer(mfr);
            e.setPkg(pkg);
            e.setQty(qty);
            e.getDesignators().add(designator);
            e.getSpecs().put(specKey, specValue);
            return e;
        }
    }
}
