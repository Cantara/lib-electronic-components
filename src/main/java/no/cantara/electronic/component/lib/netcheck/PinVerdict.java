package no.cantara.electronic.component.lib.netcheck;

/**
 * The verdict for one pad of the design.
 *
 * @param pin                  the pin key as normalised by the check (TAB for a tab or exposed pad)
 * @param net                  the net on the pad, empty when none
 * @param originalFunction     function of the original part at this pin, empty when not known
 * @param substituteFunction   function of the substitute part at this pin, empty when not known
 * @param state                the verdict
 * @param reason               why
 */
public record PinVerdict(String pin, String net, String originalFunction, String substituteFunction,
                         State state, String reason) {

    /** COMPATIBLE: same function on both parts. INCOMPATIBLE: a wired pin gets another function. UNKNOWN: cannot tell.
     *  NOT_APPLICABLE: nothing to judge on this pin (for example a tab the design has no pad for). */
    public enum State { COMPATIBLE, INCOMPATIBLE, UNKNOWN, NOT_APPLICABLE }
}
