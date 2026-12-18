package no.cantara.electronic.component.lib.goldenmaster;

import no.cantara.electronic.component.lib.ComponentTypeDetector;
import no.cantara.electronic.component.lib.MPNUtils;

/**
 * Prints the three tie-broken type lookups for the part numbers given as arguments, one line per part number.
 * {@link TieBreakDeterminismTest} runs it in several fresh JVMs with default options and compares the output.
 */
public final class TieBreakProbe {

    private TieBreakProbe() {
    }

    public static void main(String[] args) {
        StringBuilder out = new StringBuilder();
        for (String mpn : args) {
            out.append(mpn)
                    .append('\t').append(ComponentTypeDetector.determineComponentType(mpn))
                    .append('\t').append(ComponentTypeDetector.determineSpecificType(mpn))
                    .append('\t').append(MPNUtils.getComponentType(mpn))
                    .append('\n');
        }
        System.out.print("TIEBREAK-BEGIN\n" + out + "TIEBREAK-END\n");
    }
}
