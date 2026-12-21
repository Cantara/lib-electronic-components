package no.cantara.electronic.component.lib.netcheck;

import no.cantara.electronic.component.lib.PinCompatibility;
import no.cantara.electronic.component.lib.PinSignature;
import no.cantara.electronic.component.lib.PinSignatures;
import no.cantara.electronic.component.lib.netcheck.NetlistResult.Overall;
import no.cantara.electronic.component.lib.netcheck.PinVerdict.State;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Does replacing the original part by a substitute work on THIS design, pin by pin? It uses the pin signatures of
 * {@link PinSignatures} and the pads of one designator, and knows nothing about boards, files or any other library.
 *
 * <p>Rules (see PIN-COMPAT.md): a missing signature, another kind of device or a positional signature (pins keyed by
 * drawing position, not number) gives UNKNOWN; there is no guessing, and PIN_COMPATIBLE needs every judged pin to be
 * COMPATIBLE. Another footprint, another device function or fixed-versus-adjustable output is NOT_PIN_COMPATIBLE. A pad
 * that is not wired is never INCOMPATIBLE: a different function there is UNKNOWN (review) or COMPATIBLE.
 * PIN_COMPATIBLE is a statement about pins, not about ratings.</p>
 */
public final class NetlistCheck {

    private static final String TAB = "TAB";
    private static final Set<String> TAB_ALIASES = Set.of("TAB", "EP", "EPAD", "PAD", "TAB1", "0", "00", "THERMAL");

    private NetlistCheck() {
    }

    public static NetlistResult check(String originalMpn, String substituteMpn, List<PadRecord> pads) {
        return check(originalMpn, substituteMpn, PinSignatures.lookup(originalMpn), PinSignatures.lookup(substituteMpn), pads);
    }

    /** The check on given signatures; the public entry looks them up. Package-private so tests can use synthetic ones. */
    static NetlistResult check(String originalMpn, String substituteMpn, Optional<PinSignature> so,
                               Optional<PinSignature> ss, List<PadRecord> pads) {
        List<String> notes = new ArrayList<>();
        PinCompatibility.Result lib = PinCompatibility.classify(nz(originalMpn), nz(substituteMpn));
        Map<String, List<PadRecord>> byPin = group(pads);

        if (byPin.isEmpty()) {
            notes.add("no pad data for this designator");
            return new NetlistResult(Overall.UNKNOWN, List.of(), notes, lib);
        }
        if (so.isEmpty() || ss.isEmpty()) {
            if (so.isEmpty()) {
                notes.add("no pin signature for " + originalMpn);
            }
            if (ss.isEmpty()) {
                notes.add("no pin signature for " + substituteMpn);
            }
            return allUnknown(byPin, "no pin signature for " + (so.isEmpty() ? originalMpn : substituteMpn), notes, lib);
        }
        PinSignature o = so.get();
        PinSignature s = ss.get();
        if (!o.domain().equals(s.domain())) {
            notes.add("different kinds of device: " + o.domain() + " vs " + s.domain());
            return allUnknown(byPin, "different kinds of device", notes, lib);
        }
        if (o.positional() || s.positional()) {
            String r = "pin signature gives drawing positions, not pin numbers: pads of the design cannot be mapped";
            notes.add(r);
            return allUnknown(byPin, r, notes, lib);
        }

        boolean sameMpn = nz(originalMpn).trim().equalsIgnoreCase(nz(substituteMpn).trim());
        boolean notPinCompatible = false;
        boolean sameFootprint = o.footprint().equals(s.footprint()) && o.pads() == s.pads();
        if (!sameMpn) {
            if (!sameFootprint) {
                notPinCompatible = true;
                notes.add("footprint " + o.footprint() + " (" + o.pads() + " pads) vs " + s.footprint() + " (" + s.pads()
                        + " pads): the design's land pattern does not fit the substitute");
            }
            if (!o.function().equals(s.function())) {
                notPinCompatible = true;
                notes.add("device function " + o.function() + " vs " + s.function());
            }
            if ("regulator".equals(o.domain()) && o.adjustable() != s.adjustable()) {
                notPinCompatible = true;
                notes.add(o.adjustable() ? "adjustable output vs fixed output" : "fixed output vs adjustable output");
            }
        }

        List<PinVerdict> out = new ArrayList<>();
        if (!sameFootprint && !sameMpn) {
            for (Map.Entry<String, List<PadRecord>> e : byPin.entrySet()) {
                out.add(new PinVerdict(e.getKey(), netOf(e.getValue()), "", "", State.UNKNOWN,
                        "different footprint: pin numbers do not map between the parts"));
            }
            return new NetlistResult(Overall.NOT_PIN_COMPATIBLE, out, notes, lib);
        }

        Set<String> known = new LinkedHashSet<>();
        for (PinSignature sig : List.of(o, s)) {
            for (int i = 1; i <= sig.pads(); i++) {
                known.add(Integer.toString(i));
            }
            known.addAll(sig.pins().keySet());
        }
        long numbered = byPin.keySet().stream().filter(k -> !TAB.equals(k)).count();
        if (numbered != o.pads()) {
            notes.add("design has " + numbered + " numbered pads, the original's signature has " + o.pads());
        }

        for (Map.Entry<String, List<PadRecord>> e : byPin.entrySet()) {
            out.add(judge(e.getKey(), e.getValue(), o, s, known));
        }
        for (String k : known) {
            if (byPin.containsKey(k)) {
                continue;
            }
            String fo = o.functionAt(k);
            String fs = s.functionAt(k);
            if (TAB.equals(k)) {
                if (fo.equals(fs)) {
                    out.add(new PinVerdict(k, "", fo, fs, State.NOT_APPLICABLE,
                            "design has no tab pad, both documents give the tab the same function"));
                } else {
                    out.add(new PinVerdict(k, "", fo, fs, State.UNKNOWN,
                            "design has no tab pad and the tab differs (" + fo + " vs " + fs
                                    + "; a silent document compares as not connected)"));
                }
            } else if (PinSignature.NC.equals(fo) && PinSignature.NC.equals(fs)) {
                continue;
            } else {
                out.add(new PinVerdict(k, "", fo, fs, State.UNKNOWN, "no pad record for pin " + k));
            }
        }

        boolean incompatible = out.stream().anyMatch(v -> v.state() == State.INCOMPATIBLE);
        boolean unknown = out.stream().anyMatch(v -> v.state() == State.UNKNOWN);
        boolean anyCompatible = out.stream().anyMatch(v -> v.state() == State.COMPATIBLE);
        Overall overall;
        if (incompatible || notPinCompatible) {
            overall = Overall.NOT_PIN_COMPATIBLE;
        } else if (unknown || !anyCompatible || numbered != o.pads()) {
            overall = Overall.UNKNOWN;
        } else {
            overall = Overall.PIN_COMPATIBLE;
        }
        return new NetlistResult(overall, out, notes, lib);
    }

    private static PinVerdict judge(String key, List<PadRecord> recs, PinSignature o, PinSignature s, Set<String> known) {
        String net = netOf(recs);
        if (!known.contains(key)) {
            return new PinVerdict(key, net, "", "", State.UNKNOWN, "pad " + key + " is not a pin of either signature");
        }
        if (recs.size() > 1) {
            return new PinVerdict(key, net, o.functionAt(key), s.functionAt(key), State.UNKNOWN,
                    "several differing records for pad " + key);
        }
        PadRecord p = recs.get(0);
        String fo = o.functionAt(key);
        String fs = s.functionAt(key);
        if (TAB.equals(key) && o.pins().containsKey(TAB) != s.pins().containsKey(TAB)) {
            return new PinVerdict(key, net, fo, fs, State.UNKNOWN,
                    "only one document describes the tab; a silent document compares as not connected");
        }
        String named = p.pinName() == null ? "" : p.pinName().trim().toUpperCase(java.util.Locale.ROOT);
        if (!named.isEmpty() && !named.equals(fo) && o.connectedFunctions().contains(named)) {
            return new PinVerdict(key, net, fo, fs, State.UNKNOWN,
                    "design names pin " + key + " " + named + ", the original's table says " + fo);
        }
        if (fo.equals(fs)) {
            return new PinVerdict(key, net, fo, fs, State.COMPATIBLE, "same function " + fo);
        }
        if (p.wired()) {
            return new PinVerdict(key, net, fo, fs, State.INCOMPATIBLE,
                    "pin " + key + " on net " + p.net() + ": original " + fo + ", substitute " + fs);
        }
        if (PinSignature.NC.equals(fs)) {
            return new PinVerdict(key, net, fo, fs, State.COMPATIBLE, "pad not wired, substitute pin is not connected");
        }
        return new PinVerdict(key, net, fo, fs, State.UNKNOWN,
                "pad not wired; substitute function " + fs + " (original " + fo + ") needs a design review");
    }

    private static NetlistResult allUnknown(Map<String, List<PadRecord>> byPin, String reason, List<String> notes,
                                            PinCompatibility.Result lib) {
        List<PinVerdict> out = new ArrayList<>();
        for (Map.Entry<String, List<PadRecord>> e : byPin.entrySet()) {
            out.add(new PinVerdict(e.getKey(), netOf(e.getValue()), "", "", State.UNKNOWN, reason));
        }
        return new NetlistResult(Overall.UNKNOWN, out, notes, lib);
    }

    private static String netOf(List<PadRecord> recs) {
        PadRecord p = recs.get(0);
        return p.net() == null ? "" : p.net();
    }

    /** Groups by normalised pin key; identical duplicate records (two layers of one pad) collapse to one. */
    private static Map<String, List<PadRecord>> group(List<PadRecord> pads) {
        Map<String, List<PadRecord>> m = new LinkedHashMap<>();
        if (pads == null) {
            return m;
        }
        for (PadRecord p : pads) {
            if (p == null || p.pin() == null || p.pin().isBlank()) {
                continue;
            }
            List<PadRecord> l = m.computeIfAbsent(normalisePin(p.pin()), k -> new ArrayList<>());
            if (!l.contains(p)) {
                l.add(p);
            }
        }
        return m;
    }

    /** Trim, upper-case, strip leading zeros of pure numbers, map tab and exposed-pad names to TAB. */
    static String normalisePin(String pin) {
        String k = pin.trim().toUpperCase(java.util.Locale.ROOT);
        if (TAB_ALIASES.contains(k)) {
            return TAB;
        }
        if (k.chars().allMatch(Character::isDigit)) {
            k = k.replaceFirst("^0+(?=.)", "");
        }
        return k;
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}
