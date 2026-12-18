package no.cantara.electronic.component.lib;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Handlers are matched against their own patterns, and detection does not depend on shared mutable state.
 * <p>
 * Three properties, all through the public entry points and over part numbers of the committed golden-master corpus:
 * <ol>
 *   <li>a part number that one of a handler's own patterns accepts is reported by
 *       {@code MPNUtils.getMatchingTypes};</li>
 *   <li>calling {@code MPNUtils.getManufacturerHandler} / {@code getPackageCode} does not change a later answer;</li>
 *   <li>4 to 8 threads running detection at the same time get exactly the single-threaded answers.</li>
 * </ol>
 * Before handlers were matched with {@code PatternRegistry.matchesForHandler}, the default
 * {@code ManufacturerHandler.matches} read a "current handler" that {@code getManufacturerHandler} moved, and all
 * three properties failed.
 * <p>
 * The first use of a manufacturer is not thread safe yet ({@code ComponentManufacturer.getHandler()} publishes the
 * handler before its patterns are initialised). The single-threaded reference pass runs first over the same part
 * numbers and so warms every handler up; the concurrent passes test steady-state detection only.
 */
class HandlerOwnPatternsConcurrencyTest {

    private static final String CORPUS = "/golden/corpus-mpns.txt";
    private static List<String> corpus;

    @BeforeAll
    static void readCorpus() throws Exception {
        try (InputStream in = HandlerOwnPatternsConcurrencyTest.class.getResourceAsStream(CORPUS)) {
            if (in == null) {
                throw new IllegalStateException("missing resource " + CORPUS);
            }
            List<String> lines = new ArrayList<>();
            for (String l : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n", -1)) {
                if (!l.isEmpty() && !l.startsWith("#")) {
                    lines.add(l);
                }
            }
            corpus = lines;
        }
        assertTrue(corpus.size() > 1000, "corpus too small: " + corpus.size());
    }

    private static List<String> everyNth(int stride, int offset) {
        List<String> out = new ArrayList<>();
        for (int i = offset; i < corpus.size(); i += stride) {
            out.add(corpus.get(i));
        }
        return out;
    }

    /** Everything detection answers for one part number, as one comparable line. */
    private static String detect(String mpn) {
        StringBuilder sb = new StringBuilder();
        sb.append("type=").append(call(() -> MPNUtils.getComponentType(mpn)));
        sb.append(" matching=").append(call(() -> sorted(MPNUtils.getMatchingTypes(mpn))));
        sb.append(" detector=").append(call(() -> ComponentTypeDetector.determineComponentType(mpn)));
        sb.append(" inText=").append(call(() -> MPNUtils.findMPNInText(mpn)));
        sb.append(" ownTypes=").append(call(() -> {
            ComponentManufacturer mfr = ComponentManufacturer.fromMPN(mpn);
            Set<String> own = new TreeSet<>();
            for (ComponentType t : mfr.getSupportedTypes()) {
                if (mfr.matchesPattern(mpn, t)) {
                    own.add(t.name());
                }
            }
            return mfr + ":" + own;
        }));
        return sb.toString();
    }

    /** The calls that used to move the shared cursor. */
    private static String handlerLookup(String mpn) {
        return "handler=" + call(() -> {
            ManufacturerHandler h = MPNUtils.getManufacturerHandler(mpn);
            return h == null ? null : h.getClass().getSimpleName();
        }) + " pkg=" + call(() -> MPNUtils.getPackageCode(mpn));
    }

    private interface Answer {
        Object get() throws Exception;
    }

    private static String call(Answer a) {
        try {
            return String.valueOf(a.get());
        } catch (Throwable e) {
            return "ERR:" + e.getClass().getSimpleName();
        }
    }

    private static Set<String> sorted(Set<ComponentType> types) {
        Set<String> out = new TreeSet<>();
        for (ComponentType t : types) {
            out.add(t.name());
        }
        return out;
    }

    // ---- 1. own patterns ---------------------------------------------------------------------

    /**
     * Handlers whose {@code matches} asks the registry for {@code getPattern(type)}: the first pattern any handler
     * registered for the type. In a shared registry that is not their own pattern, for another reason than the one
     * this test is about (it is the unordered "first of a set" choice), so they are not held to this property here.
     */
    private static final Set<String> FIRST_PATTERN_OF_ANY_HANDLER =
            Set.of("TEHandler", "LogicICHandler", "MurataHandler", "TDKHandler");

    @Test
    void aPartNumberAcceptedByAHandlersOwnPatternsIsReportedByMPNUtils() throws Exception {
        List<String> mpns = everyNth(5, 0);
        int ownHits = 0;
        int defaultMatchesHandlers = 0;
        int defaultMatchesHits = 0;
        int missingCount = 0;
        List<String> missing = new ArrayList<>();
        for (ManufacturerHandler handler : ManufacturerHandlerFactory.getHandlers()) {
            String name = handler.getClass().getSimpleName();
            if (FIRST_PATTERN_OF_ANY_HANDLER.contains(name)) {
                continue;
            }
            boolean defaultMatches = handler.getClass()
                    .getMethod("matches", String.class, ComponentType.class, PatternRegistry.class)
                    .getDeclaringClass() == ManufacturerHandler.class;
            if (defaultMatches) {
                defaultMatchesHandlers++;
            }
            // A registry that holds this handler's patterns only: the reference for "its own patterns".
            PatternRegistry own = new PatternRegistry();
            handler.initializePatterns(own);
            for (String mpn : mpns) {
                Set<ComponentType> reported = null;
                for (ComponentType type : handler.getSupportedTypes()) {
                    boolean ownMatch;
                    try {
                        ownMatch = handler.matches(mpn, type, own);
                    } catch (RuntimeException e) {
                        continue; // recorded as ERR by the golden master; not this test's subject
                    }
                    if (!ownMatch) {
                        continue;
                    }
                    ownHits++;
                    if (defaultMatches) {
                        defaultMatchesHits++;
                    }
                    if (reported == null) {
                        reported = MPNUtils.getMatchingTypes(mpn);
                    }
                    if (!reported.contains(type)) {
                        missingCount++;
                        if (missing.size() < 20) {
                            missing.add(name + " " + type + " " + mpn);
                        }
                    }
                }
            }
        }
        assertTrue(defaultMatchesHandlers > 0 && defaultMatchesHits > 100,
                "the sample must exercise handlers on the default matches(): handlers=" + defaultMatchesHandlers
                        + " hits=" + defaultMatchesHits);
        assertTrue(ownHits > 1000, "too few own-pattern hits to mean anything: " + ownHits);
        assertEquals(0, missingCount, missingCount + " of " + ownHits
                + " (handler, type, part number) own-pattern hits are not reported by MPNUtils.getMatchingTypes, first: "
                + missing);
    }

    // ---- 2. no dependence on earlier calls ------------------------------------------------------

    @Test
    void handlerLookupsDoNotChangeLaterDetectionResults() {
        List<String> mpns = everyNth(11, 3);
        List<String> before = new ArrayList<>();
        for (String mpn : mpns) {
            before.add(detect(mpn));
        }
        int changed = 0;
        String first = null;
        // A lookup of the same part number, then detection: the lookup used to leave the cursor on that part
        // number's handler, which made the handler's own patterns count for the next call only.
        for (int i = mpns.size() - 1; i >= 0; i--) { // other order than the reference pass, on purpose
            handlerLookup(mpns.get(i));
            String after = detect(mpns.get(i));
            if (!after.equals(before.get(i))) {
                changed++;
                first = mpns.get(i) + "\n  before: " + before.get(i) + "\n  after:  " + after;
            }
        }
        // And after lookups of unrelated part numbers.
        for (String mpn : everyNth(7, 1)) {
            handlerLookup(mpn);
        }
        for (int i = 0; i < mpns.size(); i++) {
            String after = detect(mpns.get(i));
            if (!after.equals(before.get(i))) {
                changed++;
                first = mpns.get(i) + "\n  before: " + before.get(i) + "\n  after:  " + after;
            }
        }
        assertEquals(0, changed, changed + " of " + 2 * mpns.size()
                + " detection results changed after handler lookups, for example " + first);
    }

    // ---- 3. concurrency ----------------------------------------------------------------------------

    @Test
    void concurrentDetectionEqualsSingleThreadedDetection() throws Exception {
        List<String> mpns = everyNth(19, 0); // a few hundred part numbers across every family
        assertTrue(mpns.size() >= 300, "sample too small: " + mpns.size());

        // Single-threaded reference. It also warms up every handler these part numbers touch (see class comment).
        List<String> expectedDetect = new ArrayList<>();
        List<String> expectedLookup = new ArrayList<>();
        for (String mpn : mpns) {
            expectedDetect.add(detect(mpn));
        }
        for (String mpn : mpns) {
            expectedLookup.add(handlerLookup(mpn));
        }

        int rounds = 0;
        long compared = 0;
        for (int threads : new int[]{4, 6, 8}) {
            for (int repeat = 0; repeat < 2; repeat++) {
                rounds++;
                ExecutorService pool = Executors.newFixedThreadPool(threads);
                try {
                    CountDownLatch start = new CountDownLatch(1);
                    List<Future<List<String>>> results = new ArrayList<>();
                    for (int t = 0; t < threads; t++) {
                        final int worker = t;
                        final int workers = threads;
                        results.add(pool.submit(() -> {
                            List<String> wrong = new ArrayList<>();
                            start.await();
                            // every worker starts at another part number, so different families overlap in time
                            int offset = worker * mpns.size() / workers;
                            for (int k = 0; k < mpns.size(); k++) {
                                int i = (k + offset) % mpns.size();
                                String mpn = mpns.get(i);
                                // odd workers also do the handler lookups that used to move the shared cursor
                                if (worker % 2 == 1) {
                                    String lookup = handlerLookup(mpn);
                                    if (!lookup.equals(expectedLookup.get(i))) {
                                        wrong.add(mpn + "\n  single: " + expectedLookup.get(i) + "\n  thread: " + lookup);
                                    }
                                }
                                String got = detect(mpn);
                                if (!got.equals(expectedDetect.get(i))) {
                                    wrong.add(mpn + "\n  single: " + expectedDetect.get(i) + "\n  thread: " + got);
                                }
                            }
                            return wrong;
                        }));
                    }
                    start.countDown();
                    List<String> wrong = new ArrayList<>();
                    for (Future<List<String>> f : results) {
                        wrong.addAll(f.get(10, TimeUnit.MINUTES));
                    }
                    compared += (long) threads * mpns.size();
                    if (!wrong.isEmpty()) {
                        fail(wrong.size() + " results with " + threads + " threads (round " + rounds + ", "
                                + mpns.size() + " part numbers per thread) differ from the single-threaded result, "
                                + "first: " + wrong.get(0));
                    }
                } finally {
                    pool.shutdownNow();
                }
            }
        }
        System.out.println("HandlerOwnPatternsConcurrencyTest: " + rounds + " rounds, " + compared
                + " detections compared with the single-threaded result, 0 differ");
    }
}
