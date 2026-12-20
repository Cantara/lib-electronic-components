package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.ComponentTypeDetector;

/**
 * Score for two part numbers whose format a calculator cannot decode.
 *
 * <p>Nothing about the electrical values is known, so this is a pattern score only: the string similarity of the
 * two part numbers, capped well below any profile's acceptance threshold. It tells two near-identical part
 * numbers from unrelated ones, and never says "equivalent".</p>
 *
 * <p>Cross-type rule: the string similarity is only meaningful inside one component type family. Two parts that are
 * both detected, as different families (the base type of {@link ComponentTypeDetector#determineComponentType}),
 * score 0.0: a MOSFET and an SRAM, or a ceramic capacitor and an SRAM, are never
 * "a little alike" because their part numbers share characters.</p>
 */
final class UndecodedPartScore {

    /** No pair of undecoded part numbers scores above this. */
    static final double CAP = 0.4;

    private UndecodedPartScore() {
    }

    /**
     * True when both part numbers are detected as a type and the two types have different base types. A part
     * that is not detected at all is no evidence of another family (the calling calculator decides what it is
     * comparing), so it is not a conflict.
     */
    static boolean familiesConflict(String a, String b) {
        ComponentType ta = ComponentTypeDetector.determineComponentType(a);
        ComponentType tb = ComponentTypeDetector.determineComponentType(b);
        return ta != null && tb != null && ta.getBaseType() != tb.getBaseType();
    }

    static double score(String a, String b) {
        if (a == null || b == null || a.isEmpty() || b.isEmpty()) {
            return 0.0;
        }
        if (familiesConflict(a, b)) {
            return 0.0;
        }
        String x = a.toUpperCase(java.util.Locale.ROOT);
        String y = b.toUpperCase(java.util.Locale.ROOT);
        int[] prev = new int[y.length() + 1];
        int[] cur = new int[y.length() + 1];
        for (int j = 0; j <= y.length(); j++) {
            prev[j] = j;
        }
        for (int i = 1; i <= x.length(); i++) {
            cur[0] = i;
            for (int j = 1; j <= y.length(); j++) {
                int cost = x.charAt(i - 1) == y.charAt(j - 1) ? 0 : 1;
                cur[j] = Math.min(Math.min(cur[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
            }
            int[] t = prev;
            prev = cur;
            cur = t;
        }
        double ratio = 1.0 - (double) prev[y.length()] / Math.max(x.length(), y.length());
        return Math.min(CAP, CAP * ratio);
    }
}
