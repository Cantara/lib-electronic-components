package no.cantara.electronic.component.lib.netcheck;

/**
 * One pad of one placed component, as a design (netlist) states it. The check is pure: the caller reads its board
 * or netlist and hands over the pads of ONE designator.
 *
 * @param pin          pin or pad number as the design names it ("1", "01", "A1", "EP", "TAB"); normalised by the check
 * @param net          net name; null or blank means the pad is on no net (unconnected)
 * @param pinName      the pin function name the design carries (KiCad pinfunction, schematic pin name), or null
 * @param notConnected true when the design marks the pad as an explicit no-connect
 */
public record PadRecord(String pin, String net, String pinName, boolean notConnected) {

    public PadRecord(String pin, String net) {
        this(pin, net, null, false);
    }

    /** True when the pad is wired: on a net and not marked no-connect. */
    public boolean wired() {
        return !notConnected && net != null && !net.isBlank();
    }
}
