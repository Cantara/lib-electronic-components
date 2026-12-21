package no.cantara.electronic.component.lib.netcheck;

import no.cantara.electronic.component.lib.PinCompatibility;
import no.cantara.electronic.component.lib.PinCompatibility.PinClass;
import no.cantara.electronic.component.lib.PinSignature;
import no.cantara.electronic.component.lib.PinSignatures;
import no.cantara.electronic.component.lib.netcheck.NetlistResult.Overall;
import no.cantara.electronic.component.lib.netcheck.PinVerdict.State;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Synthetic nets only: designators, nets and pads are invented here, no board or customer data. */
class NetlistCheckTest {

    private static List<PadRecord> pads(String... pinNet) {
        List<PadRecord> l = new ArrayList<>();
        for (String s : pinNet) {
            String[] a = s.split("=", -1);
            l.add(new PadRecord(a[0], a[1]));
        }
        return l;
    }

    private static PinVerdict at(NetlistResult r, String pin) {
        return r.pins().stream().filter(v -> v.pin().equals(pin)).findFirst().orElseThrow();
    }

    /** Records for every pad of the signature, every pad wired (NC pads on their own net). */
    private static List<PadRecord> fromSignature(PinSignature s) {
        List<PadRecord> l = new ArrayList<>();
        for (int i = 1; i <= s.pads(); i++) {
            String k = Integer.toString(i);
            l.add(new PadRecord(k, "NET_" + s.functionAt(k) + "_" + k));
        }
        if (s.pins().containsKey("TAB")) {
            l.add(new PadRecord("TAB", "NET_" + s.functionAt("TAB") + "_TAB"));
        }
        return l;
    }

    @Test
    void samePartThreePinRegulatorIsPinCompatible() {
        NetlistResult r = NetlistCheck.check("AP7333-33SA", "AP7333-33SA",
                pads("1=VIN_TEST", "2=VOUT_TEST", "3=GND_TEST"));
        assertEquals(Overall.PIN_COMPATIBLE, r.overall());
        assertTrue(r.pins().stream().allMatch(v -> v.state() == State.COMPATIBLE));
    }

    @Test
    void mirroredPinoutNamesTheSwappedPinsAndNets() {
        NetlistResult r = NetlistCheck.check("AP7333-33SA", "AP7333-33SR",
                pads("1=VIN_TEST", "2=VOUT_TEST", "3=GND_TEST"));
        assertEquals(Overall.NOT_PIN_COMPATIBLE, r.overall());
        assertEquals(State.INCOMPATIBLE, at(r, "1").state());
        assertEquals("VIN_TEST", at(r, "1").net());
        assertEquals("VIN", at(r, "1").originalFunction());
        assertEquals("GND", at(r, "1").substituteFunction());
        assertEquals(State.COMPATIBLE, at(r, "2").state());
        assertEquals(State.INCOMPATIBLE, at(r, "3").state());
        assertTrue(at(r, "3").reason().contains("GND_TEST"));
    }

    @Test
    void missingSignatureIsUnknownOnEitherSide() {
        List<PadRecord> p = pads("1=A", "2=B", "3=C");
        for (NetlistResult r : List.of(NetlistCheck.check("NOT-A-PART-1", "AP7333-33SA", p),
                NetlistCheck.check("AP7333-33SA", "NOT-A-PART-2", p),
                NetlistCheck.check(null, null, p))) {
            assertEquals(Overall.UNKNOWN, r.overall());
            assertTrue(r.pins().stream().allMatch(v -> v.state() == State.UNKNOWN));
            assertTrue(r.pins().stream().allMatch(v -> v.reason().contains("no pin signature")));
        }
    }

    @Test
    void noPadsIsUnknown() {
        assertEquals(Overall.UNKNOWN, NetlistCheck.check("AP7333-33SA", "AP7333-33SA", List.of()).overall());
        assertEquals(Overall.UNKNOWN, NetlistCheck.check("AP7333-33SA", "AP7333-33SA", null).overall());
    }

    @Test
    void positionalSignatureIsUnknownNeverCompatible() {
        NetlistResult r = NetlistCheck.check("BAT54-7-F", "BAT54A-7-F", pads("1=A", "2=B", "3=C"));
        assertEquals(Overall.UNKNOWN, r.overall());
        assertTrue(r.pins().stream().allMatch(v -> v.state() == State.UNKNOWN && v.reason().contains("positions")));
        // also for the very same positional part
        assertEquals(Overall.UNKNOWN, NetlistCheck.check("BAT54-7-F", "BAT54-7-F", pads("1=A", "2=B", "3=C")).overall());
    }

    @Test
    void differentKindOfDeviceIsUnknown() {
        assertEquals(Overall.UNKNOWN, NetlistCheck.check("AP7333-33SA", "2N3904", pads("1=A", "2=B", "3=C")).overall());
    }

    @Test
    void differentFootprintIsNotPinCompatibleAndPinsAreNotMapped() {
        NetlistResult r = NetlistCheck.check("TLV70033DDCR", "TLV70033DCKR",
                pads("1=VIN_TEST", "2=GND_TEST", "3=EN_TEST", "4=", "5=VOUT_TEST"));
        assertEquals(PinClass.C, r.libraryClass().pinClass());
        assertEquals(Overall.NOT_PIN_COMPATIBLE, r.overall());
        assertTrue(r.notes().get(0).contains("footprint"));
        assertTrue(r.pins().stream().allMatch(v -> v.state() == State.UNKNOWN));
    }

    @Test
    void fixedVersusAdjustableOnOneFootprintIsNotPinCompatible() {
        NetlistResult r = NetlistCheck.check("LM1117T-3.3", "LM1117T-ADJ",
                pads("1=GND_TEST", "2=VOUT_TEST", "3=VIN_TEST", "TAB=VOUT_TEST"));
        assertEquals(Overall.NOT_PIN_COMPATIBLE, r.overall());
        assertEquals(State.INCOMPATIBLE, at(r, "1").state());
        assertTrue(r.notes().stream().anyMatch(n -> n.contains("adjustable")));
    }

    @Test
    void padWiredWhereSubstituteHasNoFunctionIsIncompatible() {
        // TLV700 SOT-23-5 has NC at pin 4; AP7333 differs in footprint, so build the case on one footprint:
        // original AP7370 W5 (VIN1 GND2 NC3 NC4 VOUT5) vs WR (VIN2 GND1 VOUT3 NC4 NC5), same SOT25 body
        NetlistResult r = NetlistCheck.check("AP7370-12W5-7", "AP7370-12WR-7",
                pads("1=VIN_TEST", "2=GND_TEST", "3=", "4=", "5=VOUT_TEST"));
        assertEquals(Overall.NOT_PIN_COMPATIBLE, r.overall());
        PinVerdict p5 = at(r, "5");
        assertEquals(State.INCOMPATIBLE, p5.state());
        assertEquals("VOUT", p5.originalFunction());
        assertEquals("NC", p5.substituteFunction());
    }

    @Test
    void unconnectedPadWithDifferingFunctionIsNeverIncompatible() {
        // mirrored pinout, but pins 1 and 3 are not on any net: nothing is wired to a changed function
        NetlistResult r = NetlistCheck.check("AP7333-33SA", "AP7333-33SR", pads("1=", "2=VOUT_TEST", "3="));
        assertEquals(State.UNKNOWN, at(r, "1").state());
        assertEquals(State.UNKNOWN, at(r, "3").state());
        assertTrue(r.pins().stream().noneMatch(v -> v.state() == State.INCOMPATIBLE));
        assertEquals(Overall.UNKNOWN, r.overall());
    }

    @Test
    void unconnectedPadIsCompatibleWhenSubstitutePinIsNc() {
        // original W5 has VOUT at 5, WR has NC at 5; the pad is not wired, so nothing is lost
        NetlistResult r = NetlistCheck.check("AP7370-12W5-7", "AP7370-12WR-7",
                List.of(new PadRecord("5", "", null, false)));
        assertEquals(State.COMPATIBLE, at(r, "5").state());
    }

    @Test
    void explicitNoConnectIsNotWired() {
        NetlistResult r = NetlistCheck.check("AP7333-33SA", "AP7333-33SR", List.of(
                new PadRecord("1", "SOME_NET", null, true), new PadRecord("2", "VOUT_TEST"),
                new PadRecord("3", "SOME_NET", null, true)));
        assertTrue(r.pins().stream().noneMatch(v -> v.state() == State.INCOMPATIBLE));
        assertEquals(State.UNKNOWN, at(r, "1").state());
    }

    @Test
    void missingPadForPinWithFunctionIsUnknown() {
        NetlistResult r = NetlistCheck.check("AP7333-33SA", "AP7333-33SA", pads("1=VIN_TEST", "2=VOUT_TEST"));
        assertEquals(Overall.UNKNOWN, r.overall());
        PinVerdict p3 = at(r, "3");
        assertEquals(State.UNKNOWN, p3.state());
        assertTrue(p3.reason().contains("no pad record"));
    }

    @Test
    void tabAliasesMapToTabPad() {
        for (String alias : List.of("TAB", "tab", "EP", "0")) {
            NetlistResult r = NetlistCheck.check("LM1117T-3.3", "LM1117T-3.3",
                    pads("1=GND_TEST", "2=VOUT_TEST", "3=VIN_TEST", alias + "=VOUT_TEST"));
            assertEquals(Overall.PIN_COMPATIBLE, r.overall(), alias);
            assertEquals(State.COMPATIBLE, at(r, "TAB").state(), alias);
        }
    }

    @Test
    void designWithoutTabPadIsNotApplicableOnTab() {
        NetlistResult r = NetlistCheck.check("LM1117T-3.3", "LM1117T-3.3",
                pads("1=GND_TEST", "2=VOUT_TEST", "3=VIN_TEST"));
        assertEquals(State.NOT_APPLICABLE, at(r, "TAB").state());
        assertEquals(Overall.PIN_COMPATIBLE, r.overall());
    }

    @Test
    void designWithoutTabPadIsUnknownWhenTheTabsDiffer() {
        // SOT-223 on both, pins 1 GND 2 VOUT 3 VIN on both; AP7365 (EV) is silent on the tab, LD1117 says VOUT
        NetlistResult r = NetlistCheck.check("AP7365-33EVG-13", "LD1117S33TR",
                pads("1=GND_TEST", "2=VOUT_TEST", "3=VIN_TEST"));
        assertEquals(State.UNKNOWN, at(r, "TAB").state());
        assertEquals(Overall.UNKNOWN, r.overall());
        // the reverse direction too
        NetlistResult back = NetlistCheck.check("LD1117S33TR", "AP7365-33EVG-13",
                pads("1=GND_TEST", "2=VOUT_TEST", "3=VIN_TEST"));
        assertEquals(State.UNKNOWN, at(back, "TAB").state());
        assertEquals(Overall.UNKNOWN, back.overall());
    }

    @Test
    void lm2596FixedAgainstAdjustableIsNotPinCompatible() {
        List<PadRecord> p = pads("1=VIN_TEST", "2=SW_TEST", "3=GND_TEST", "4=FB_TEST", "5=ONOFF_TEST");
        assertEquals(Overall.NOT_PIN_COMPATIBLE, NetlistCheck.check("LM2596S-5.0", "LM2596S-ADJ", p).overall());
        assertEquals(Overall.NOT_PIN_COMPATIBLE, NetlistCheck.check("LM2596S-ADJ/NOPB", "LM2596SX-12/NOPB", p).overall());
        assertEquals(Overall.PIN_COMPATIBLE, NetlistCheck.check("LM2596S-5.0", "LM2596SX-3.3", p).overall());
    }

    @Test
    void tabDescribedByOneDocumentOnlyIsUnknownNotIncompatible() {
        java.util.Map<String, String> withTab = new java.util.LinkedHashMap<>();
        withTab.put("1", "GND");
        withTab.put("2", "VOUT");
        withTab.put("3", "VIN");
        withTab.put("TAB", "VOUT");
        java.util.Map<String, String> silent = new java.util.LinkedHashMap<>(withTab);
        silent.remove("TAB");
        PinSignature o = new PinSignature("regulator", "positive-regulator", "TO-220", "TO-220 (X)", 3, withTab, "synthetic");
        PinSignature s = new PinSignature("regulator", "positive-regulator", "TO-220", "TO-220 (Y)", 3, silent, "synthetic");
        List<PadRecord> p = pads("1=GND_TEST", "2=VOUT_TEST", "3=VIN_TEST", "TAB=VOUT_TEST");
        NetlistResult r = NetlistCheck.check("SYN-X", "SYN-Y", java.util.Optional.of(o), java.util.Optional.of(s), p);
        assertEquals(State.UNKNOWN, at(r, "TAB").state());
        assertTrue(r.pins().stream().noneMatch(v -> v.state() == State.INCOMPATIBLE));
        assertEquals(Overall.UNKNOWN, r.overall());
    }

    @Test
    void multiGateQuadNandChecksAllFourteenPads() {
        NetlistResult r = NetlistCheck.check("SN74HC00D", "SN74HC00D", padsOf("SN74HC00D"));
        assertEquals(14, r.pins().size());
        assertEquals(Overall.PIN_COMPATIBLE, r.overall());
        // D (SOIC-14) against PW (TSSOP-14): other land pattern, never a pass
        NetlistResult r2 = NetlistCheck.check("SN74HC00D", "SN74HC00PW", padsOf("SN74HC00D"));
        assertEquals(Overall.NOT_PIN_COMPATIBLE, r2.overall());
        // NAND against AND: same pins in the family tables or not, the device function differs
        NetlistResult r3 = NetlistCheck.check("SN74HC00D", "SN74HC08D", padsOf("SN74HC00D"));
        assertEquals(Overall.NOT_PIN_COMPATIBLE, r3.overall());
    }

    @Test
    void dualOpAmpSwapOfSamePinoutIsPinCompatible() {
        NetlistResult r = NetlistCheck.check("LM358DR", "TL072CDR", padsOf("LM358DR"));
        assertEquals(PinClass.A, r.libraryClass().pinClass());
        assertEquals(Overall.PIN_COMPATIBLE, r.overall());
        assertEquals(8, r.pins().size());
    }

    @Test
    void opAmpWithOtherPinoutNamesTheDifferingPins() {
        // SOT-23-5: MCP6001T OUT1 V-2 IN+3 IN-4 V+5  vs  MCP6001UT IN+1 V-2 IN-3 OUT4 V+5
        NetlistResult r = NetlistCheck.check("MCP6001T-I/OT", "MCP6001UT-E/OT", padsOf("MCP6001T-I/OT"));
        assertEquals(Overall.NOT_PIN_COMPATIBLE, r.overall());
        assertEquals(State.INCOMPATIBLE, at(r, "1").state());
        assertEquals(State.COMPATIBLE, at(r, "2").state());
        assertEquals(State.COMPATIBLE, at(r, "5").state());
    }

    @Test
    void padNumbersAreNormalised() {
        NetlistResult r = NetlistCheck.check("AP7333-33SA", "AP7333-33SA",
                pads(" 01 =VIN_TEST", "02=VOUT_TEST", "3=GND_TEST"));
        assertEquals(Overall.PIN_COMPATIBLE, r.overall());
    }

    @Test
    void twoLayerCopiesOfOnePadCollapseButConflictingNetsAreUnknown() {
        NetlistResult same = NetlistCheck.check("AP7333-33SA", "AP7333-33SA",
                pads("1=VIN_TEST", "1=VIN_TEST", "2=VOUT_TEST", "3=GND_TEST"));
        assertEquals(Overall.PIN_COMPATIBLE, same.overall());
        NetlistResult conflict = NetlistCheck.check("AP7333-33SA", "AP7333-33SA",
                pads("1=VIN_TEST", "1=OTHER_TEST", "2=VOUT_TEST", "3=GND_TEST"));
        assertEquals(State.UNKNOWN, at(conflict, "1").state());
        assertEquals(Overall.UNKNOWN, conflict.overall());
    }

    @Test
    void unknownPadNumberIsUnknown() {
        NetlistResult r = NetlistCheck.check("AP7333-33SA", "AP7333-33SA",
                pads("1=VIN_TEST", "2=VOUT_TEST", "3=GND_TEST", "9=X_TEST"));
        assertEquals(State.UNKNOWN, at(r, "9").state());
        assertEquals(Overall.UNKNOWN, r.overall());
    }

    @Test
    void designPinNameThatContradictsTheTableIsUnknown() {
        NetlistResult r = NetlistCheck.check("AP7333-33SA", "AP7333-33SA", List.of(
                new PadRecord("1", "VIN_TEST", "VOUT", false), new PadRecord("2", "VOUT_TEST", "VOUT", false),
                new PadRecord("3", "GND_TEST", "GND", false)));
        assertEquals(State.UNKNOWN, at(r, "1").state());
        assertTrue(at(r, "1").reason().contains("design names pin 1 VOUT"));
        assertEquals(Overall.UNKNOWN, r.overall());
        // a pin name the table does not use (other vendor spelling) is ignored, not an error
        NetlistResult ok = NetlistCheck.check("AP7333-33SA", "AP7333-33SA", List.of(
                new PadRecord("1", "VIN_TEST", "IN", false), new PadRecord("2", "VOUT_TEST", "OUT", false),
                new PadRecord("3", "GND_TEST", "GND", false)));
        assertEquals(Overall.PIN_COMPATIBLE, ok.overall());
    }

    @Test
    void differentPadCountThanTheOriginalIsUnknown() {
        // a 5-pad design checked as if it were the 3-pad part
        NetlistResult r = NetlistCheck.check("AP7333-33SA", "AP7333-33SA",
                pads("1=VIN_TEST", "2=VOUT_TEST", "3=GND_TEST", "4=A_TEST", "5=B_TEST"));
        assertEquals(Overall.UNKNOWN, r.overall());
        assertTrue(r.notes().stream().anyMatch(n -> n.contains("numbered pads")));
    }

    @Test
    void everyPartAgainstItselfIsPinCompatible() throws IOException {
        int n = 0;
        for (String mpn : mpnsWithSignature()) {
            PinSignature s = PinSignatures.lookup(mpn).orElseThrow();
            if (s.positional()) {
                continue;
            }
            NetlistResult r = NetlistCheck.check(mpn, mpn, fromSignature(s));
            assertEquals(Overall.PIN_COMPATIBLE, r.overall(), mpn + " " + r);
            n++;
        }
        assertTrue(n > 50, "parts checked: " + n);
    }

    @Test
    void agreesWithClassifyOnEveryCompatPair() throws IOException {
        int agree = 0;
        for (String[] pair : compatPairs()) {
            PinCompatibility.Result c = PinCompatibility.classify(pair[0], pair[1]);
            PinSignature o = PinSignatures.lookup(pair[0]).orElse(null);
            NetlistResult r = o == null ? NetlistCheck.check(pair[0], pair[1], pads("1=A"))
                    : NetlistCheck.check(pair[0], pair[1], fromSignature(o));
            String what = pair[0] + " -> " + pair[1] + " class " + c.pinClass() + " overall " + r.overall();
            boolean tabOnly = !c.differences().isEmpty() && c.differences().stream()
                    .filter(d -> d.startsWith("pin ") || d.startsWith("position ") || d.startsWith("tab: "))
                    .allMatch(d -> d.startsWith("tab: ")) && c.pinClass() == PinClass.B;
            PinSignature sb = PinSignatures.lookup(pair[1]).orElse(null);
            if (o != null && sb != null && (o.positional() || sb.positional())) {
                // classify compares positions with positions; a netlist has pin numbers, so the check says UNKNOWN
                assertEquals(Overall.UNKNOWN, r.overall(), what);
                agree++;
                continue;
            }
            switch (c.pinClass()) {
                case UNKNOWN -> assertEquals(Overall.UNKNOWN, r.overall(), what);
                case A -> assertEquals(Overall.PIN_COMPATIBLE, r.overall(), what);
                case B -> {
                    if (tabOnly) {
                        assertTrue(r.pins().stream().noneMatch(v -> v.state() == State.COMPATIBLE
                                && v.pin().equals("TAB") && !v.originalFunction().equals(v.substituteFunction())), what);
                    } else {
                        assertEquals(Overall.NOT_PIN_COMPATIBLE, r.overall(), what);
                    }
                }
                default -> assertEquals(Overall.NOT_PIN_COMPATIBLE, r.overall(), what);
            }
            agree++;
        }
        assertTrue(agree >= 160, "pairs: " + agree);
    }

    // ---- helpers

    private static List<PadRecord> padsOf(String mpn) {
        return fromSignature(PinSignatures.lookup(mpn).orElseThrow());
    }

    private static List<String[]> compatPairs() throws IOException {
        List<String[]> l = new ArrayList<>();
        Path p = Path.of("src/test/resources/truth/compat-pairs.tsv");
        for (String line : Files.readAllLines(p, StandardCharsets.UTF_8)) {
            if (line.startsWith("#") || line.isBlank()) {
                continue;
            }
            String[] f = line.split("\t");
            l.add(new String[]{f[1], f[2]});
        }
        return l;
    }

    private static Set<String> mpnsWithSignature() throws IOException {
        Set<String> s = new LinkedHashSet<>();
        for (String[] p : compatPairs()) {
            for (String m : p) {
                if (PinSignatures.lookup(m).isPresent()) {
                    s.add(m);
                }
            }
        }
        return s;
    }
}
