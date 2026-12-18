package no.cantara.electronic.component.lib.handlers;

import no.cantara.electronic.component.lib.ComponentManufacturer;
import no.cantara.electronic.component.lib.ManufacturerHandler;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pins which handler classes in the manufacturers package are wired to the {@link ComponentManufacturer} enum
 * (step S08 of the refactor plan). Step S07 wires the two that are not wired today.
 * <p>
 * Today NichiconHandler and SpansionHandler exist but no enum constant creates them. The NICHICON constant is inside
 * a comment on line 66 of ComponentManufacturer.java and Spansion has no constant. Both still answer through
 * MPNUtils, because the handler factory scans the package, but ComponentManufacturer.fromMPN does not know them.
 */
class ManufacturerHandlerWiringTest {

    private static final String PACKAGE = "no.cantara.electronic.component.lib.manufacturers";

    /**
     * Handlers that exist but are not wired to the enum. S07 removes entries from this set when it wires them.
     * A handler that is not in the enum and not in this set fails the test, so the next unwired handler is caught.
     */
    private static final Set<String> ALLOWED_UNWIRED = Set.of("NichiconHandler", "SpansionHandler");

    @Test
    void everyConcreteHandlerClassIsWiredOrInTheAllowList() {
        Set<String> wired = wiredHandlerNames();
        Set<String> unwired = new TreeSet<>();
        for (String name : concreteHandlerNames()) {
            if (!wired.contains(name)) {
                unwired.add(name);
            }
        }
        assertEquals(new TreeSet<>(ALLOWED_UNWIRED), unwired,
                "Handlers not wired to the ComponentManufacturer enum must be exactly the allow-list. "
                        + "A new unwired handler needs an enum constant (CLAUDE.md, step S07). "
                        + "If S07 wired one of the allow-listed handlers, remove it from ALLOWED_UNWIRED.");
    }

    @Test
    void allowListedHandlersAreNotWiredToday() {
        Set<String> wired = wiredHandlerNames();
        for (String name : ALLOWED_UNWIRED) {
            assertFalse(wired.contains(name),
                    name + " is now wired to ComponentManufacturer. Step S07 did this: remove it from "
                            + "ALLOWED_UNWIRED and update the golden baseline with an explained diff.");
        }
    }

    @Test
    void nichiconAndSpansionAreNotWiredToday() {
        Set<String> wired = wiredHandlerNames();
        assertFalse(wired.contains("NichiconHandler"),
                "NichiconHandler is wired now. Step S07 wired it: update this pin and the allow-list.");
        assertFalse(wired.contains("SpansionHandler"),
                "SpansionHandler is wired now. Step S07 wired it: update this pin and the allow-list.");
        for (ComponentManufacturer m : ComponentManufacturer.values()) {
            assertNotEquals("NICHICON", m.name(), "A NICHICON constant exists now. See step S07.");
            assertNotEquals("SPANSION", m.name(), "A SPANSION constant exists now. See step S07.");
        }
    }

    @Test
    void theAllowListNamesRealHandlerClasses() {
        Set<String> all = concreteHandlerNames();
        for (String name : ALLOWED_UNWIRED) {
            assertTrue(all.contains(name), name + " is in ALLOWED_UNWIRED but is not a concrete handler class");
        }
    }

    @Test
    void theClassScanSeesTheHandlers() {
        // Guards the scan itself: an empty scan would make the tests above pass for the wrong reason.
        Set<String> all = concreteHandlerNames();
        assertTrue(all.size() >= 130, "expected at least 130 handler classes, found " + all.size());
        assertTrue(all.contains("TIHandler"));
        assertTrue(all.contains("UnknownHandler"));
        assertFalse(all.contains("AbstractManufacturerHandler"));
    }

    private static Set<String> wiredHandlerNames() {
        Set<String> names = new HashSet<>();
        for (ComponentManufacturer m : ComponentManufacturer.values()) {
            names.add(m.getHandler().getClass().getSimpleName());
        }
        return names;
    }

    /** Simple names of every concrete class in the package that implements ManufacturerHandler. */
    private static Set<String> concreteHandlerNames() {
        Set<String> result = new TreeSet<>();
        for (String className : classNamesInPackage()) {
            try {
                Class<?> c = Class.forName(className, false, ManufacturerHandler.class.getClassLoader());
                if (ManufacturerHandler.class.isAssignableFrom(c)
                        && !c.isInterface()
                        && !Modifier.isAbstract(c.getModifiers())) {
                    result.add(c.getSimpleName());
                }
            } catch (ClassNotFoundException e) {
                fail("scanned class cannot be loaded: " + className);
            }
        }
        return result;
    }

    private static Set<String> classNamesInPackage() {
        try {
            File location = new File(ManufacturerHandler.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            String dir = PACKAGE.replace('.', '/');
            if (location.isDirectory()) {
                Path pkg = location.toPath().resolve(dir);
                try (Stream<Path> files = Files.list(pkg)) {
                    return files.map(p -> p.getFileName().toString())
                            .filter(n -> n.endsWith(".class") && !n.contains("$"))
                            .map(n -> PACKAGE + "." + n.substring(0, n.length() - ".class".length()))
                            .collect(Collectors.toSet());
                }
            }
            Set<String> names = new HashSet<>();
            try (JarFile jar = new JarFile(location)) {
                Enumeration<JarEntry> entries = jar.entries();
                while (entries.hasMoreElements()) {
                    String n = entries.nextElement().getName();
                    if (n.startsWith(dir + "/") && n.endsWith(".class") && !n.contains("$")
                            && n.indexOf('/', dir.length() + 1) < 0) {
                        names.add(n.substring(0, n.length() - ".class".length()).replace('/', '.'));
                    }
                }
            }
            return names;
        } catch (URISyntaxException | java.io.IOException e) {
            throw new IllegalStateException("cannot scan " + PACKAGE, e);
        }
    }
}

