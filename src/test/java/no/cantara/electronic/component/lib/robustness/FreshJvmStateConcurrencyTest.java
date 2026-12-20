package no.cantara.electronic.component.lib.robustness;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;

/**
 * First concurrent use must not throw. Each round loads the whole library into a brand new class loader (so
 * every static and lazily built handler/registry is in its first-use state, as in a fresh JVM) and lets many
 * threads released together make their first calls to MPNUtils.calculateSimilarity.
 *
 * <p>Before the fix (ComponentManufacturer published its handler before its registry was filled) this threw
 * ConcurrentModificationException / NullPointerException in a fraction of the rounds; it is a race, so the old
 * code does not fail on every run, only on most runs of this many rounds.
 */
class FreshJvmStateConcurrencyTest {

    private static final int ROUNDS = 8;
    private static final int THREADS = 16;

    @Test
    void firstConcurrentUseDoesNotThrow() throws Exception {
        List<URL> urls = new ArrayList<>();
        for (String e : System.getProperty("java.class.path").split(File.pathSeparator)) {
            urls.add(new File(e).toURI().toURL());
        }
        List<String> mpns = Files.readAllLines(Path.of(
                getClass().getResource("/golden/corpus-mpns.txt").toURI()), StandardCharsets.UTF_8)
                .stream().filter(s -> !s.isBlank()).limit(600).toList();

        ConcurrentLinkedQueue<Throwable> failures = new ConcurrentLinkedQueue<>();
        for (int round = 0; round < ROUNDS; round++) {
            // parent = platform loader: nothing of the library or slf4j is shared between rounds
            try (URLClassLoader cl = new URLClassLoader(urls.toArray(URL[]::new),
                    ClassLoader.getPlatformClassLoader())) {
                Method sim = cl.loadClass("no.cantara.electronic.component.lib.MPNUtils")
                        .getMethod("calculateSimilarity", String.class, String.class);
                CountDownLatch go = new CountDownLatch(1);
                List<Thread> ts = new ArrayList<>();
                for (int t = 0; t < THREADS; t++) {
                    final int off = t;
                    Thread th = new Thread(() -> {
                        try {
                            go.await();
                            for (int i = 0; i < mpns.size(); i++) {
                                String a = mpns.get((i + off * 7) % mpns.size());
                                String b = mpns.get((i * 3 + off + 1) % mpns.size());
                                try {
                                    sim.invoke(null, a, b);
                                } catch (java.lang.reflect.InvocationTargetException e) {
                                    failures.add(e.getCause());
                                }
                            }
                        } catch (Throwable e) {
                            failures.add(e);
                        }
                    });
                    th.start();
                    ts.add(th);
                }
                go.countDown();
                for (Thread th : ts) th.join();
            }
        }
        assertTrue(failures.isEmpty(), failures.size() + " calls threw, first: " + failures.peek());
    }
}
