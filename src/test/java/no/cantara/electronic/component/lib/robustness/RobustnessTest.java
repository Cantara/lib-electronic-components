package no.cantara.electronic.component.lib.robustness;

import no.cantara.electronic.component.lib.ComponentManufacturer;
import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.ComponentTypeDetector;
import no.cantara.electronic.component.lib.MPNUtils;
import no.cantara.electronic.component.lib.netcheck.NetlistCheck;
import no.cantara.electronic.component.lib.netcheck.NetlistResult;
import no.cantara.electronic.component.lib.netcheck.PadRecord;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

/** Locale safety and input length guard (Fable review, robustness section). */
class RobustnessTest {

    @Test
    void lowerCasePartNumbersKeepTheirTypeAndScoreUnderTurkishLocale() {
        Locale saved = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            assertEquals("BID139", MPNUtils.normalize("bid139"));
            assertEquals("TIP31C", MPNUtils.normalize("tip31c"));
            assertEquals("IRF540N", MPNUtils.normalize("irf540n"));
            assertEquals(ComponentTypeDetector.determineComponentType("IRF540N"),
                    ComponentTypeDetector.determineComponentType("irf540n"));
            assertNotNull(ComponentTypeDetector.determineComponentType("irf540n"));
            assertEquals(ComponentManufacturer.INFINEON, ComponentManufacturer.fromMPN("irf540n"));
            for (String p : List.of("irf540n", "lis3dh", "si2302", "mic5205-3.3ym5")) {
                assertEquals(1.0, MPNUtils.calculateSimilarity(p, p.toUpperCase(Locale.ROOT)), p);
            }
            assertTrue(MPNUtils.calculateSimilarity("pic16f877a-i/p", "PIC16F877A-I/P") > 0.0);
        } finally {
            Locale.setDefault(saved);
        }
    }

    @Test
    void netlistPinNameCheckIsLocaleIndependent() {
        List<PadRecord> pads = List.of(new PadRecord("1", "N1"), new PadRecord("2", "N2"),
                new PadRecord("3", "N3", "vin", false));
        NetlistResult expected = NetlistCheck.check("AP7333-33SA-7", "AP7333-18SA-7", pads);
        Locale saved = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            NetlistResult tr = NetlistCheck.check("AP7333-33SA-7", "AP7333-18SA-7", pads);
            assertEquals(expected.overall(), tr.overall());
            assertEquals(expected.pins(), tr.pins());
        } finally {
            Locale.setDefault(saved);
        }
    }

    @Test
    void overLongInputIsUnknownAndFast() {
        String longMpn = "MP1584-" + "Z".repeat(5000);
        long t0 = System.nanoTime();
        assertEquals("", MPNUtils.getPackageCode(longMpn));
        assertTrue(MPNUtils.getMatchingTypes("PI3301" + "-1".repeat(5000)).isEmpty());
        assertTrue(MPNUtils.getMatchingTypes("PI3301" + "-1".repeat(2000)).isEmpty());
        assertNull(MPNUtils.getComponentType(longMpn));
        assertNull(ComponentTypeDetector.determineComponentType(longMpn));
        assertNull(MPNUtils.getManufacturerHandler(longMpn));
        assertEquals(ComponentManufacturer.UNKNOWN, ComponentManufacturer.fromMPN(longMpn));
        String s = "GRM188".repeat(8000);
        assertEquals(0.0, MPNUtils.calculateSimilarity(s, s + "X"));
        assertEquals(1.0, MPNUtils.calculateSimilarity(s, s)); // identical strings stay 1.0 as before
        assertTrue((System.nanoTime() - t0) / 1_000_000 < 5_000, "guarded calls must return quickly");
    }

    @Test
    void limitIsAboveLongestRealPartNumberOfTheCorpus() throws Exception {
        try (var in = getClass().getResourceAsStream("/golden/corpus-mpns.txt")) {
            assertNotNull(in);
            int max = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).lines()
                    .mapToInt(String::length).max().orElseThrow();
            assertTrue(max * 3 <= MPNUtils.MAX_MPN_LENGTH, "corpus longest " + max);
        }
        String atLimit = "LM358N" + "X".repeat(MPNUtils.MAX_MPN_LENGTH - 6);
        assertFalse(MPNUtils.isTooLong(atLimit));
        assertTrue(MPNUtils.isTooLong(atLimit + "X"));
    }
}
