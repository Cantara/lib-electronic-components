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
 * Similarity calculator for sensors (S18). The first part number is the original, the second the candidate
 * replacement. Measured quantity, interface, package, accuracy, supply range, temperature range and full-scale range
 * come from {@link SensorPartNumberDecoder}, which knows a part only from a manufacturer document, and are scored with
 * {@link GatedSpecScore}:
 * <ul>
 *   <li>measured quantity, interface and package are critical: a BME280 (humidity, pressure, temperature) is not a
 *       BMP280 (pressure, temperature), an analog LM35 is not an I2C TMP117, SOIC-8 is not TO-92: 0.0.</li>
 *   <li>accuracy, supply range, temperature range and full-scale range are high and directional. A tighter accuracy
 *       (smaller maximum error) is accepted, a looser one is held below the profile minimum. The replacement's supply
 *       range and temperature range must contain the original's. A full-scale range (ACS712 +-5 A against +-20 A,
 *       which changes the sensitivity) must be identical.</li>
 *   <li>Another device (an LM75B is not a TMP117 although both are I2C temperature sensors in SOIC or similar packages:
 *       register map and addresses are not stated interchangeable by any document), another vendor, and another
 *       variant (lead form, the -3 or -5 supply condition of the LM75B) are held below the profile minimum.</li>
 * </ul>
 * A spec one part states and the other does not is a mismatch. A part the decoder does not know is never a replacement
 * for a known one (0.0); when neither is known the result is {@link UndecodedPartScore}. The same text is the same
 * part: 1.0.
 */
public class SensorSimilarityCalculator implements ComponentSimilarityCalculator {
    private static final Logger logger = LoggerFactory.getLogger(SensorSimilarityCalculator.class);
    private final ComponentTypeMetadataRegistry metadataRegistry;

    public SensorSimilarityCalculator() {
        this.metadataRegistry = ComponentTypeMetadataRegistry.getInstance();
    }

    @Override
    public boolean isApplicable(ComponentType type) {
        if (type == null) return false;
        return type == ComponentType.SENSOR ||
                type == ComponentType.TEMPERATURE_SENSOR ||
                type.name().startsWith("TEMPERATURE_SENSOR_") ||
                type == ComponentType.HUMIDITY_SENSOR ||
                type.name().startsWith("HUMIDITY_SENSOR_") ||
                type == ComponentType.PRESSURE_SENSOR ||
                type.name().startsWith("PRESSURE_SENSOR_") ||
                type == ComponentType.ACCELEROMETER ||
                type.name().startsWith("ACCELEROMETER_") ||
                type.name().startsWith("SENSOR_");
    }

    @Override
    public double calculateSimilarity(String mpn1, String mpn2, PatternRegistry registry) {
        if (mpn1 == null || mpn2 == null) return 0.0;
        if (GatedSpecScore.sameText(mpn1, mpn2)) {
            return GatedSpecScore.SAME_PART;
        }
        SensorPartNumberDecoder.Decoded a = SensorPartNumberDecoder.decode(mpn1);
        SensorPartNumberDecoder.Decoded b = SensorPartNumberDecoder.decode(mpn2);
        Optional<ComponentTypeMetadata> metadataOpt = metadataRegistry.getMetadata(ComponentType.SENSOR);
        if ((a.isEmpty() && b.isEmpty()) || metadataOpt.isEmpty()) {
            return UndecodedPartScore.score(mpn1, mpn2);
        }
        ComponentTypeMetadata metadata = metadataOpt.get();
        boolean both = !a.isEmpty() && !b.isEmpty();

        GatedSpecScore score = new GatedSpecScore(metadata.getDefaultProfile());
        score.add(metadata.getSpecConfig("sensorType"),
                both ? text(a.measurand().get().name()) : null, both ? text(b.measurand().get().name()) : null);
        score.add(metadata.getSpecConfig("interface"),
                both ? text(a.iface().get().name()) : null, both ? text(b.iface().get().name()) : null);
        score.add(metadata.getSpecConfig("package"),
                both ? text(a.packageName().orElse(null)) : null, both ? text(b.packageName().orElse(null)) : null);

        if (both && (a.accuracy().isPresent() || b.accuracy().isPresent())) {
            boolean ok = a.accuracy().isPresent() && b.accuracy().isPresent();
            // directional: a replacement with a smaller maximum error is accepted; the same error only within the
            // same accuracy class (SHT30 and SHT31 state the same typical value but different maximum curves)
            boolean accepted = ok && (b.accuracy().getAsDouble() < a.accuracy().getAsDouble()
                    || (b.accuracy().getAsDouble() == a.accuracy().getAsDouble()
                    && a.accuracyClass().equals(b.accuracyClass())));
            score.add(metadata.getSpecConfig("accuracy"), ok ? text("accuracy") : null,
                    ok ? text(accepted ? "accuracy" : "accuracy-worse") : null);
        }
        if (both) {
            boolean supplyOk = a.supplyMinV().isPresent() && b.supplyMinV().isPresent()
                    && b.supplyMinV().getAsDouble() <= a.supplyMinV().getAsDouble()
                    && b.supplyMaxV().getAsDouble() >= a.supplyMaxV().getAsDouble();
            boolean haveSupply = a.supplyMinV().isPresent() && b.supplyMinV().isPresent();
            score.add(metadata.getSpecConfig("supplyVoltage"), haveSupply ? text("supply") : null,
                    haveSupply ? text(supplyOk ? "supply" : "supply-narrower") : null);
            boolean haveTemp = a.tempMinC().isPresent() && b.tempMinC().isPresent();
            boolean tempOk = haveTemp && b.tempMinC().getAsDouble() <= a.tempMinC().getAsDouble()
                    && b.tempMaxC().getAsDouble() >= a.tempMaxC().getAsDouble();
            score.add(metadata.getSpecConfig("temperatureRange"), haveTemp ? text("temp") : null,
                    haveTemp ? text(tempOk ? "temp" : "temp-narrower") : null);
        }
        if (a.range().isPresent() || b.range().isPresent()) {
            boolean ok = both && a.range().isPresent() && b.range().isPresent();
            score.add(metadata.getSpecConfig("range"), ok ? text(a.range().get()) : null,
                    ok ? text(b.range().get()) : null);
        }
        score.holdBelowMinimumIf(both && !a.device().equals(b.device()));
        score.holdBelowMinimumIf(both && !a.vendor().equals(b.vendor()));
        score.holdBelowMinimumIf(both && !a.variant().equals(b.variant()));
        double similarity = score.result();
        logger.debug("Sensor similarity {} vs {}: {}", mpn1, mpn2, similarity);
        return similarity;
    }

    private static SpecValue<String> text(String s) {
        return s == null ? null : new SpecValue<>(s, SpecUnit.NONE);
    }
}
