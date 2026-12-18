package no.cantara.electronic.component.lib.componentsimilaritycalculators;

/**
 * Score for two part numbers whose format a calculator cannot decode.
 *
 * <p>Nothing about the electrical values is known, so this is a pattern score only: the string similarity of the
 * two part numbers, capped well below any profile's acceptance threshold. It tells two near-identical part
 * numbers (same part, different packaging suffix) from unrelated ones, and never says "equivalent".</p>
 */
final class UndecodedPartScore {

    /** No pair of undecoded part numbers scores above this. */
    static final double CAP = 0.4;

    private UndecodedPartScore() {
    }

    static double score(String a, String b) {
        if (a == null || b == null || a.isEmpty() || b.isEmpty()) {
            return 0.0;
        }
        String x = a.toUpperCase();
        String y = b.toUpperCase();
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
