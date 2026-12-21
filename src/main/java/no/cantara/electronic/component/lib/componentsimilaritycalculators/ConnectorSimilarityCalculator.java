package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.PatternRegistry;
import no.cantara.electronic.component.lib.similarity.config.ComponentTypeMetadata;
import no.cantara.electronic.component.lib.similarity.config.ComponentTypeMetadataRegistry;
import no.cantara.electronic.component.lib.specs.base.SpecUnit;
import no.cantara.electronic.component.lib.specs.base.SpecValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * Similarity calculator for connectors (S19). The first part number is the original, the second the candidate
 * replacement. Pitch, pin count, row count, mounting type, gender, orientation and plating come from
 * {@link ConnectorPartNumberDecoder}, which knows a part only from a manufacturer document, and are scored with
 * {@link GatedSpecScore}:
 * <ul>
 *   <li>pitch, pin count, row count, mounting type and gender are critical: 2.54 mm against 2.0 mm, 4 against 5 pins,
 *       a plug against a socket, through-hole against SMT are 0.0. (The earlier answer of 1.0 for the TE parts
 *       1-292161-0 and 1-284392-0 came from the TE handler: it read the pitch of 292161 as unknown, which the old
 *       calculator skipped, and 284392 as 2.54 mm; the TE pages say 2.00 mm AMP CT header against 3.81 mm
 *       Buchanan terminal block.)</li>
 *   <li>orientation is high; plating is low (a different plating alone keeps the score above the minimum).</li>
 *   <li>Another series with the same pitch (TE 282838 and 282842 are both 10 mm), another vendor and another variant
 *       (lead style, JST prefix and tail, Harwin size and finish code) are held below the profile minimum: no
 *       document states them interchangeable.</li>
 * </ul>
 * A spec one part states and the other does not is a mismatch (JST pages do not state mounting type or gender, so a
 * JST part against a Samtec part is 0.0). A part the decoder does not know is never a replacement for a known one (0.0);
 * when neither is known the result is {@link UndecodedPartScore}. The same text is the same part: 1.0.
 */
public class ConnectorSimilarityCalculator implements ComponentSimilarityCalculator {
    private static final Logger logger = LoggerFactory.getLogger(ConnectorSimilarityCalculator.class);
    private final ComponentTypeMetadataRegistry metadataRegistry;

    public ConnectorSimilarityCalculator() {
        this.metadataRegistry = ComponentTypeMetadataRegistry.getInstance();
    }

    @Override
    public boolean isApplicable(ComponentType type) {
        if (type == null) {
            return false;
        }
        return type == ComponentType.CONNECTOR || type.name().startsWith("CONNECTOR_");
    }

    @Override
    public double calculateSimilarity(String mpn1, String mpn2, PatternRegistry patternRegistry) {
        if (mpn1 == null || mpn2 == null || patternRegistry == null) {
            return 0.0;
        }
        if (GatedSpecScore.sameText(mpn1, mpn2)) {
            return GatedSpecScore.SAME_PART;
        }
        ConnectorPartNumberDecoder.Decoded a = ConnectorPartNumberDecoder.decode(mpn1);
        ConnectorPartNumberDecoder.Decoded b = ConnectorPartNumberDecoder.decode(mpn2);
        Optional<ComponentTypeMetadata> metadataOpt = metadataRegistry.getMetadata(ComponentType.CONNECTOR);
        if ((a.isEmpty() && b.isEmpty()) || metadataOpt.isEmpty()) {
            return UndecodedPartScore.score(mpn1, mpn2);
        }
        ComponentTypeMetadata metadata = metadataOpt.get();
        boolean both = !a.isEmpty() && !b.isEmpty();
        GatedSpecScore score = new GatedSpecScore(metadata.getDefaultProfile());

        score.add(metadata.getSpecConfig("pitch"), both ? text(a.pitchMm().orElse(null)) : null,
                both ? text(b.pitchMm().orElse(null)) : null);
        score.add(metadata.getSpecConfig("pinCount"),
                both && a.positions().isPresent() ? new SpecValue<>(a.positions().getAsInt(), SpecUnit.NONE) : null,
                both && b.positions().isPresent() ? new SpecValue<>(b.positions().getAsInt(), SpecUnit.NONE) : null);
        score.add(metadata.getSpecConfig("rows"),
                both && a.rows().isPresent() ? new SpecValue<>(a.rows().getAsInt(), SpecUnit.NONE) : null,
                both && b.rows().isPresent() ? new SpecValue<>(b.rows().getAsInt(), SpecUnit.NONE) : null);
        // mounting type and gender: a spec neither part's document states is not scored; one stated and the other
        // not is a mismatch
        if (a.mounting().isPresent() || b.mounting().isPresent()) {
            score.add(metadata.getSpecConfig("mountingType"), both ? text(a.mounting().orElse(null)) : null,
                    both ? text(b.mounting().orElse(null)) : null);
        }
        if (a.gender().isPresent() || b.gender().isPresent()) {
            score.add(metadata.getSpecConfig("gender"), both ? text(a.gender().orElse(null)) : null,
                    both ? text(b.gender().orElse(null)) : null);
        }
        if (a.orientation().isPresent() || b.orientation().isPresent()) {
            score.add(metadata.getSpecConfig("orientation"), both ? text(a.orientation().orElse(null)) : null,
                    both ? text(b.orientation().orElse(null)) : null);
        }
        if (a.plating().isPresent() || b.plating().isPresent()) {
            score.add(metadata.getSpecConfig("plating"), both ? text(a.plating().orElse(null)) : null,
                    both ? text(b.plating().orElse(null)) : null);
        }
        // Plating is directional for the Samtec TSW: its page (https://suddendocs.samtec.com/catalog_english/tsw_th.pdf)
        // rates "-55 C to +125 C with Gold" and "-55 C to +105 C with Tin", so tin does not replace a gold part
        // (gold may replace tin). The other series state no such rating.
        boolean tinForGold = both && a.series().equals(b.series()) && a.series().filter("TSW"::equals).isPresent()
                && a.plating().filter(p -> p.startsWith("Au")).isPresent() && b.plating().filter("Sn"::equals).isPresent();
        score.holdBelowMinimumIf(tinForGold);
        score.holdBelowMinimumIf(both && !a.series().equals(b.series()));
        score.holdBelowMinimumIf(both && !a.vendor().equals(b.vendor()));
        score.holdBelowMinimumIf(both && !a.variant().equals(b.variant()));
        double similarity = score.result();
        logger.debug("Connector similarity {} vs {}: {}", mpn1, mpn2, similarity);
        return similarity;
    }

    private static SpecValue<String> text(String s) {
        return s == null ? null : new SpecValue<>(s, SpecUnit.NONE);
    }
}
