package no.cantara.electronic.component.lib;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

/**
 * How two alternative parts differ at the PCB, not only a score: a class, the list of differences and the pad
 * count and package of both. It reads the pin signatures of {@link PinSignatures}; it does not change any
 * similarity score of this library.
 *
 * <h2>Classes</h2>
 * The class answers "what happens on the board if {@code mpnA} (the part in the design) is replaced by {@code mpnB} (the
 * alternative)". The replacement direction is A to B. In this model the class is the same for B to A (the rules compare
 * footprints and pin functions, which are symmetric); only the wording of the differences follows the direction.
 * <ul>
 *   <li><b>A</b>: same footprint (same outline name and pad count) and every pin has the same function by position,
 *       or the same part number. Pin-level drop-in only: ratings (current, input voltage, tolerance) are not modelled, so
 *       an A here is not an electrical guarantee.</li>
 *   <li><b>B</b>: same footprint, but at least one pin carries another function. The netlist or the footprint
 *       rotation changes, the land pattern does not.</li>
 *   <li><b>C</b>: another footprint, and the same set of connected pin functions (a pin the document calls not
 *       connected is not a function). A new land pattern, the same netlist apart from the pin numbers.</li>
 *   <li><b>D</b>: functionally similar only: both signatures are known and in the same domain (regulator, op-amp, logic,
 *       ...), but the signatures name another device function (NAND2 vs AND2, positive vs negative regulator) or another
 *       set of connected pin functions on another footprint (a pin such as EN or BYP is added or lost). A design review
 *       is needed.</li>
 *   <li><b>UNKNOWN</b>: either part has no pin signature, or the parts are in another domain, or both are on the same
 *       footprint but one document labels the pins by drawing position and the other by pin number (the positions
 *       cannot be mapped to numbers from the documents). Nothing is said about them.</li>
 * </ul>
 * <h2>Rule: fixed versus adjustable output (class D)</h2>
 * Two regulators in the same domain are class D, whatever their footprints and pin positions, when exactly one of them has
 * an {@code ADJ} pin ({@link PinSignature#adjustable()}): an adjustable regulator needs a feedback divider, a fixed one
 * must not get one, so swapping them changes the circuit, not only the pins. Both fixed or both adjustable is judged by
 * the footprint and pin rules above. Output voltage, current and the other ratings are not modelled.
 * Footprint identity is decided by the outline name the signature carries (for example the 5-pin SOT-23 that Diodes
 * calls SOT25, TI calls DBV and Microchip calls OT is {@code SOT-23-5}); land patterns are not overlaid.
 */
public final class PinCompatibility {

    private PinCompatibility() {
    }

    /** The class of an alternative. */
    public enum PinClass { A, B, C, D, UNKNOWN }

    /** One side of the comparison: the part, its package and footprint and the number of pads; empty fields when unknown. */
    public record Side(String mpn, String packageName, String footprint, int pads) {
    }

    /**
     * @param pinClass    the class
     * @param differences human-readable differences ("pin 1: VIN vs GND", "package SOT23 (SA) vs SOT25 (W5)", "NC added");
     *                    empty for a class A of two different parts only when nothing differs
     * @param a           the part being replaced
     * @param b           the alternative
     */
    public record Result(PinClass pinClass, List<String> differences, Side a, Side b) {
    }

    public static Result classify(String mpnA, String mpnB) {
        Optional<PinSignature> sa = PinSignatures.lookup(mpnA);
        Optional<PinSignature> sb = PinSignatures.lookup(mpnB);
        Side a = side(mpnA, sa.orElse(null));
        Side b = side(mpnB, sb.orElse(null));
        List<String> diff = new ArrayList<>();
        if (sa.isEmpty() || sb.isEmpty()) {
            if (sa.isEmpty()) {
                diff.add("no pin signature for " + mpnA);
            }
            if (sb.isEmpty()) {
                diff.add("no pin signature for " + mpnB);
            }
            return new Result(PinClass.UNKNOWN, diff, a, b);
        }
        PinSignature x = sa.get();
        PinSignature y = sb.get();
        if (!x.domain().equals(y.domain())) {
            diff.add("different kinds of device: " + x.domain() + " vs " + y.domain());
            return new Result(PinClass.UNKNOWN, diff, a, b);
        }
        if (mpnA.trim().equalsIgnoreCase(mpnB.trim())) {
            return new Result(PinClass.A, diff, a, b);
        }
        boolean sameFootprint = x.footprint().equals(y.footprint()) && x.pads() == y.pads();
        if (sameFootprint && x.positional() != y.positional()) {
            diff.add("pins of one part are given by drawing position, of the other by pin number: not comparable");
            return new Result(PinClass.UNKNOWN, diff, a, b);
        }
        if (!x.packageName().equals(y.packageName())) {
            diff.add("package " + x.packageName() + " vs " + y.packageName());
        }
        if (!sameFootprint) {
            diff.add("footprint " + x.footprint() + " vs " + y.footprint());
            if (x.pads() != y.pads()) {
                diff.add("pads " + x.pads() + " vs " + y.pads());
            }
        }
        if (!x.function().equals(y.function())) {
            diff.add("function " + x.function() + " vs " + y.function());
        }
        boolean adjustableVsFixed = "regulator".equals(x.domain()) && x.adjustable() != y.adjustable();
        if (adjustableVsFixed) {
            diff.add(x.adjustable() ? "adjustable output vs fixed output" : "fixed output vs adjustable output");
        }
        if (sameFootprint) {
            boolean pinsDiffer = false;
            Set<String> keys = new LinkedHashSet<>(x.allPinKeys());
            keys.addAll(y.allPinKeys());
            for (String k : keys) {
                String fx = x.functionAt(k);
                String fy = y.functionAt(k);
                if (!fx.equals(fy)) {
                    pinsDiffer = true;
                    diff.add(("TAB".equals(k) ? "tab: " : x.positional() ? "position " + k + ": " : "pin " + k + ": ")
                            + fx + " vs " + fy);
                }
            }
            if (!x.function().equals(y.function()) || adjustableVsFixed) {
                return new Result(PinClass.D, diff, a, b);
            }
            return new Result(pinsDiffer ? PinClass.B : PinClass.A, diff, a, b);
        }
        Set<String> fa = x.connectedFunctions();
        Set<String> fb = y.connectedFunctions();
        long ncA = x.pins().values().stream().filter(PinSignature.NC::equals).count();
        long ncB = y.pins().values().stream().filter(PinSignature.NC::equals).count();
        if (ncB > ncA) {
            diff.add("NC added");
        } else if (ncB < ncA) {
            diff.add("NC removed");
        }
        for (String f : fa) {
            if (!fb.contains(f)) {
                diff.add("function " + f + " lost");
            }
        }
        for (String f : fb) {
            if (!fa.contains(f)) {
                diff.add("function " + f + " added");
            }
        }
        boolean sameFunctions = fa.equals(fb) && x.function().equals(y.function()) && !adjustableVsFixed;
        return new Result(sameFunctions ? PinClass.C : PinClass.D, diff, a, b);
    }

    private static Side side(String mpn, PinSignature s) {
        return s == null ? new Side(mpn, "", "", 0) : new Side(mpn, s.packageName(), s.footprint(), s.pads());
    }
}
