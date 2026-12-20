package no.cantara.electronic.component.lib.robustness;

import no.cantara.electronic.component.lib.ManufacturerHandler;
import no.cantara.electronic.component.lib.ManufacturerHandlerFactory;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.*;

/** The explicit handler list must equal the concrete handler classes that exist (no class-path scanning). */
class ManufacturerHandlerFactoryTest {

    @Test
    void explicitListMatchesEveryConcreteHandlerClassOnDisk() throws Exception {
        Path dir = Path.of(ManufacturerHandler.class.getProtectionDomain().getCodeSource().getLocation().toURI())
                .resolve("no/cantara/electronic/component/lib/manufacturers");
        Set<String> onDisk = new TreeSet<>();
        File[] files = dir.toFile().listFiles((d, n) -> n.endsWith(".class") && !n.contains("$"));
        assertNotNull(files, "test needs the compiled classes as a directory");
        for (File f : files) {
            String n = f.getName().substring(0, f.getName().length() - 6);
            Class<?> c = Class.forName("no.cantara.electronic.component.lib.manufacturers." + n);
            if (ManufacturerHandler.class.isAssignableFrom(c) && !Modifier.isAbstract(c.getModifiers())
                    && !c.isInterface()) {
                onDisk.add(c.getName());
            }
        }
        Set<String> listed = new TreeSet<>();
        ManufacturerHandlerFactory.getHandlers().forEach(h -> listed.add(h.getClass().getName()));
        assertEquals(onDisk, listed, "a handler class is missing from ManufacturerHandlerFactory.HANDLER_CLASSES");
        assertTrue(listed.size() > 100);
    }
}
