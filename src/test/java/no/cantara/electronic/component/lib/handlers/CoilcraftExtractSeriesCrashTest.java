package no.cantara.electronic.component.lib.handlers;

import no.cantara.electronic.component.lib.manufacturers.CoilcraftHandler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pins the exception that CoilcraftHandler.extractSeries throws today (step S08 of the refactor plan).
 * <p>
 * CHARACTERIZATION (a defect): the fallback at CoilcraftHandler.java:255 takes
 * {@code substring(0, indexOf('4') + 4)}. For "MSS1048" the first '4' is at index 5, so the end index is 9 on a string
 * of length 7. The golden baseline records this as {@code ERR:StringIndexOutOfBoundsException} in the
 * {@code MSS1048 / MSS1048-222MEB} pair. Step S09 guards the substring; that step flips this test to the fixed value.
 */
class CoilcraftExtractSeriesCrashTest {

    private final CoilcraftHandler handler = new CoilcraftHandler();

    @Test
    void shortMss1048ThrowsToday() {
        assertThrows(StringIndexOutOfBoundsException.class, () -> handler.extractSeries("MSS1048"),
                "extractSeries(MSS1048) no longer throws. If step S09 fixed it, change this test to assert the new value.");
    }

    @Test
    void sameFamilyWithSuffixDoesNotThrowToday() {
        // The suffix makes the string long enough, so the same fallback returns the part before the hyphen.
        assertEquals("MSS1048", handler.extractSeries("MSS1048-222MEB"));
    }

    @Test
    void otherShortInputsOfTheSameShape() {
        // Any two or three letters plus four digits that reach the fallback and contain a '4' near the end throw.
        assertThrows(StringIndexOutOfBoundsException.class, () -> handler.extractSeries("MSS1234"));
        // CHARACTERIZATION (looks wrong): with no '4' the index is -1, so the end index is 3 and the answer is the
        // three letters, not a series.
        assertEquals("MSS", handler.extractSeries("MSS1038"));
    }
}
