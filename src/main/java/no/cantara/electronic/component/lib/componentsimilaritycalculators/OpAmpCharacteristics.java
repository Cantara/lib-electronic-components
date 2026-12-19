package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.PatternRegistry;

/**
 * Op-amp helpers kept for source compatibility.
 *
 * <p>This class used to hold a table of "known op-amps" and "equivalent families" (LM358 = MC1458 = RC4558,
 * TL072 = TL082) and guessed the channel count from digits in the part number. Nothing in the library uses it any
 * more. The values now come from {@link OpAmpPartNumberDecoder}, which reads only the documents it cites, and the
 * score from {@link OpAmpSimilarityCalculator}. The methods below delegate to those two.</p>
 *
 * @deprecated use {@link OpAmpPartNumberDecoder} and {@link OpAmpSimilarityCalculator}
 */
@Deprecated
public class OpAmpCharacteristics {
    public enum Function {
        SINGLE,
        DUAL,
        QUAD,
        TRIPLE
    }

    public enum InputType {
        BIPOLAR,
        JFET,
        CMOS
    }

    private OpAmpCharacteristics() {
    }

    /** The channel count the decoder reads from the part number, or null when no cited document gives it. */
    public static Function fromMPN(String mpn) {
        OpAmpPartNumberDecoder.Decoded decoded = OpAmpPartNumberDecoder.decode(mpn);
        if (decoded.channels().isEmpty()) {
            return null;
        }
        return switch (decoded.channels().getAsInt()) {
            case 1 -> Function.SINGLE;
            case 2 -> Function.DUAL;
            default -> Function.QUAD;
        };
    }

    public static double calculateSimilarity(String mpn1, String mpn2) {
        return new OpAmpSimilarityCalculator().calculateSimilarity(mpn1, mpn2, new PatternRegistry());
    }

    /** True when the similarity calculator accepts the second part as a replacement (0.75 or more). */
    public static boolean areEquivalent(String mpn1, String mpn2) {
        return calculateSimilarity(mpn1, mpn2) >= 0.75;
    }

    public static boolean isSameFunction(String mpn1, String mpn2) {
        Function a = fromMPN(mpn1);
        return a != null && a == fromMPN(mpn2);
    }
}
