package no.cantara.electronic.component.lib.netcheck;

import no.cantara.electronic.component.lib.PinCompatibility;

import java.util.List;

/**
 * @param overall      PIN_COMPATIBLE only when every judged pin is COMPATIBLE and nothing is UNKNOWN. Pin level only:
 *                     ratings are not modelled
 * @param pins         one verdict per pad of the design, then one per signature pin the design has no pad for
 * @param notes        design-level remarks (footprint, device function, pad count, cross-check)
 * @param libraryClass what {@link PinCompatibility#classify} says of the two parts, for context
 */
public record NetlistResult(Overall overall, List<PinVerdict> pins, List<String> notes,
                            PinCompatibility.Result libraryClass) {

    public enum Overall { PIN_COMPATIBLE, NOT_PIN_COMPATIBLE, UNKNOWN }
}
