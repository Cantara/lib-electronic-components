package no.cantara.electronic.component.lib;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * What each pin of one device in one package does, as the manufacturer's document states it: an ordered map from
 * pin to pin function, plus the footprint the package lands on. It is the pin-function half of the picture that
 * {@link PackageStandardizer} (package geometry only) does not have. Built by {@link PinSignatures}, compared by
 * {@link PinCompatibility}.
 *
 * <p>Conventions:</p>
 * <ul>
 *   <li>Pin keys are the pin numbers as the document numbers them ({@code "1"}, {@code "2"}, ...). The metal tab of a
 *       power package is the key {@code "TAB"}. Where a document draws the lead order without numbers (ST L78/L79) the
 *       keys are the lead positions counted from the bottom of the drawing, the way the numbered ST LD1117 figure in the
 *       same drawing orientation counts them; that is stated beside the rule.</li>
 *   <li>Where a document labels the pins by letter at a position of the top-view figure and prints no pin numbers
 *       (the Diodes SOT-23 diode, transistor and MOSFET figures) the keys are those positions: {@code TOP} (the single
 *       lead), {@code BL} and {@code BR} (bottom left and bottom right of the figure with the single lead at the top).
 *       Such a signature is {@link #positional() positional}. It is never compared with a numbered one, because the
 *       document does not say which number is which position.</li>
 *   <li>Pin functions are normalised across vendors: IN/VIN to {@code VIN}, OUT/VOUT to {@code VOUT}, VCC+/VDD/VCC to
 *       {@code V+}, VCC-/VSS/GND on an op-amp to {@code V-}. The document's own label is in the comment of the rule.
 *       {@code NC} is a pin the document says is not connected.</li>
 *   <li>A pin of the footprint that the document does not list is not in the map. {@link #functionAt(String)} answers
 *       {@code NC} for it, so a listed NC and an unlisted pad compare equal.</li>
 * </ul>
 *
 * @param domain      the kind of device, only parts of the same domain are compared: regulator, opamp, logic, bjt, mosfet
 * @param function    what the device is within the domain (positive-regulator, negative-regulator, opamp, NAND2, ...);
 *                    two parts with another function are at most class D even when the pins agree
 * @param footprint   the land pattern the package needs, by outline name (SOT-23-5, SOIC-14, TO-220, ...)
 * @param packageName the package as the manufacturer's document names it (SOT23R, SOT89-5, D (SOIC), ...)
 * @param pads        number of numbered pads of the footprint, the tab not counted
 * @param pins        pin to function, in the order the document lists the pins
 * @param source      URL of the document the pin table or figure was read from
 * @param adjustableOutput true for a regulator whose output voltage is set by an external divider; see {@link #adjustable()}
 */
public record PinSignature(String domain, String function, String footprint, String packageName, int pads,
                           Map<String, String> pins, String source, boolean adjustableOutput) {

    public static final String NC = "NC";

    public PinSignature {
        pins = Collections.unmodifiableMap(new LinkedHashMap<>(pins));
    }

    /** A signature whose adjustable-output flag follows the pins: true when a pin has the function {@code ADJ}. */
    public PinSignature(String domain, String function, String footprint, String packageName, int pads,
                        Map<String, String> pins, String source) {
        this(domain, function, footprint, packageName, pads, pins, source, pins.containsValue("ADJ"));
    }

    /** The function of a pin, {@code NC} when the document does not list it. */
    public String functionAt(String pin) {
        return pins.getOrDefault(pin, NC);
    }

    /** True when the pins are keyed by drawing position ({@code TOP}, {@code BL}, {@code BR}) and not by pin number. */
    public boolean positional() {
        return pins.keySet().stream().anyMatch(k -> !k.equals("TAB") && !k.chars().allMatch(Character::isDigit));
    }

    /**
     * True for a regulator with an adjust pin ({@code ADJ}: the output voltage is set by an external divider), false for a
     * fixed-output part or a part without such a pin. Usually the pin functions carry it: a fixed part lists {@code GND}
     * (or {@code NC}) where the adjustable part of the same package lists {@code ADJ}. Where the same pin is the feedback
     * pin on every version (LM2596) the rule states the flag explicitly.
     */
    public boolean adjustable() {
        return adjustableOutput;
    }

    /** The distinct functions that are connected (every function but NC). */
    public Set<String> connectedFunctions() {
        Set<String> s = new TreeSet<>(pins.values());
        s.remove(NC);
        return s;
    }

    /** Pin numbers of the footprint, then the tab if the package has one. */
    Set<String> allPinKeys() {
        Set<String> keys = new TreeSet<>((x, y) -> {
            boolean nx = x.chars().allMatch(Character::isDigit);
            boolean ny = y.chars().allMatch(Character::isDigit);
            if (nx && ny) {
                return Integer.compare(Integer.parseInt(x), Integer.parseInt(y));
            }
            return nx ? -1 : ny ? 1 : x.compareTo(y);
        });
        if (!positional()) {
            for (int i = 1; i <= pads; i++) {
                keys.add(Integer.toString(i));
            }
        }
        keys.addAll(pins.keySet());
        return keys;
    }
}
