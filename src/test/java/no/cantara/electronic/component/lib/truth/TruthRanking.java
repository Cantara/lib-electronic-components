package no.cantara.electronic.component.lib.truth;

import no.cantara.electronic.component.lib.MPNUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Ranking view of the truth set: for a part with a documented equivalent, rank every other part of the same type
 * in the set by {@code MPNUtils.calculateSimilarity}; the documented equivalent should come first. The result does
 * not depend on how negatives were sampled, only on which parts are in the set. Other parts known to be equivalent
 * to the query (same connected component of EQUIVALENT rows) are not counted as competitors.
 *
 * <p>Ties are counted against the library (a part with the same score ranks ahead), so the numbers are a floor.
 * Candidates are capped by a fixed stride so the run stays bounded and deterministic.
 */
public final class TruthRanking {

    static final int MAX_QUERIES = 150;
    static final int MAX_CANDIDATES = 400;
    static final int[] KS = {1, 5, 10};

    private TruthRanking() {
    }

    record Stats(int queries, int[] hits, double reciprocalSum) {
    }

    public static String render(List<TruthSetReport.Row> rows, String title) {
        Map<String, List<TruthSetReport.Row>> byType = new TreeMap<>();
        for (TruthSetReport.Row r : rows) {
            if (r.type().startsWith("easy-")) {
                continue;
            }
            byType.computeIfAbsent(r.type(), k -> new ArrayList<>()).add(r);
        }
        StringBuilder sb = new StringBuilder("# Truth ranking: ").append(title).append("\n\n");
        sb.append("For each documented EQUIVALENT pair (A, B): rank of B among the other parts of the same type in the set, ")
                .append("by score(A, x). Parts equivalent to A are not competitors; ties count against the library. ")
                .append("Queries per type are capped at ").append(MAX_QUERIES).append(" and candidates at ")
                .append(MAX_CANDIDATES).append(" (fixed stride).\n\n");
        sb.append("| type | queries | candidates | recall@1 | recall@5 | recall@10 | MRR |\n|---|---|---|---|---|---|---|\n");
        int tq = 0;
        int[] th = new int[KS.length];
        double tr = 0;
        for (var e : byType.entrySet()) {
            List<TruthSetReport.Row> list = e.getValue();
            List<String> parts = new ArrayList<>();
            Map<String, Integer> id = new HashMap<>();
            for (TruthSetReport.Row r : list) {
                for (String p : new String[]{r.a(), r.b()}) {
                    String k = p.toUpperCase(Locale.ROOT);
                    if (!id.containsKey(k)) {
                        id.put(k, parts.size());
                        parts.add(p);
                    }
                }
            }
            int[] comp = components(list, id, parts.size());
            List<TruthSetReport.Row> queries = new ArrayList<>();
            for (TruthSetReport.Row r : list) {
                if (r.equivalent()) {
                    queries.add(r);
                }
            }
            List<TruthSetReport.Row> picked = stride(queries, MAX_QUERIES);
            int stepC = Math.max(1, (int) Math.ceil(parts.size() / (double) MAX_CANDIDATES));
            int q = 0;
            int[] hits = new int[KS.length];
            double rec = 0;
            for (TruthSetReport.Row r : picked) {
                int ia = id.get(r.a().toUpperCase(Locale.ROOT));
                int ib = id.get(r.b().toUpperCase(Locale.ROOT));
                double target = score(r.a(), r.b());
                int ahead = 0;
                for (int c = 0; c < parts.size(); c += stepC) {
                    if (c == ia || c == ib || comp[c] == comp[ia]) {
                        continue;
                    }
                    if (score(r.a(), parts.get(c)) >= target && target < Double.MAX_VALUE) {
                        ahead++;
                    }
                }
                if (target <= 0.0) {
                    ahead = Math.max(ahead, 0);
                }
                int rank = 1 + ahead;
                q++;
                rec += 1.0 / rank;
                for (int i = 0; i < KS.length; i++) {
                    if (rank <= KS[i]) {
                        hits[i]++;
                    }
                }
            }
            tq += q;
            tr += rec;
            for (int i = 0; i < KS.length; i++) {
                th[i] += hits[i];
            }
            sb.append(line(e.getKey(), q, Math.min(parts.size(), MAX_CANDIDATES), hits, rec));
        }
        sb.append(line("**ALL**", tq, 0, th, tr));
        return sb.toString();
    }

    private static String line(String name, int q, int cand, int[] hits, double rec) {
        StringBuilder sb = new StringBuilder("| " + name + " | " + q + " | " + (cand == 0 ? "" : String.valueOf(cand)) + " |");
        for (int h : hits) {
            sb.append(' ').append(h).append('/').append(q).append(" |");
        }
        sb.append(' ').append(q == 0 ? "n/a" : String.format(Locale.ROOT, "%.3f", rec / q)).append(" |\n");
        return sb.toString();
    }

    private static double score(String a, String b) {
        try {
            return MPNUtils.calculateSimilarity(a, b);
        } catch (RuntimeException e) {
            return 0.0;
        }
    }

    private static <T> List<T> stride(List<T> list, int max) {
        if (list.size() <= max) {
            return list;
        }
        List<T> out = new ArrayList<>();
        double step = list.size() / (double) max;
        for (int i = 0; i < max; i++) {
            out.add(list.get((int) (i * step)));
        }
        return out;
    }

    /** Union-find over EQUIVALENT rows: parts in one component are all known to be equivalent to each other. */
    private static int[] components(List<TruthSetReport.Row> list, Map<String, Integer> id, int n) {
        int[] parent = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i;
        }
        for (TruthSetReport.Row r : list) {
            if (r.equivalent()) {
                int x = find(parent, id.get(r.a().toUpperCase(Locale.ROOT)));
                int y = find(parent, id.get(r.b().toUpperCase(Locale.ROOT)));
                parent[x] = y;
            }
        }
        int[] comp = new int[n];
        for (int i = 0; i < n; i++) {
            comp[i] = find(parent, i);
        }
        return comp;
    }

    private static int find(int[] p, int x) {
        while (p[x] != x) {
            p[x] = p[p[x]];
            x = p[x];
        }
        return x;
    }
}
