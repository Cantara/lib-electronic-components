package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.similarity.config.ComponentTypeMetadata;
import no.cantara.electronic.component.lib.similarity.config.SimilarityProfile;
import no.cantara.electronic.component.lib.similarity.config.SpecImportance;
import no.cantara.electronic.component.lib.specs.base.SpecValue;

/**
 * Weighted spec score with the gates that the importance levels document.
 *
 * <ul>
 *   <li>A spec that cannot be read from either part number counts as a mismatch, never as a match.</li>
 *   <li>A mismatch on a mandatory (CRITICAL) spec gives 0.0: "missing critical specs result in zero similarity".</li>
 *   <li>A mismatch on a HIGH spec (for example case size) keeps the score below the profile's minimum, so the
 *       part is not accepted as a form/fit/function replacement.</li>
 *   <li>Otherwise the score is the weighted average of the spec scores.</li>
 * </ul>
 */
final class GatedSpecScore {

    /** Score of two part numbers that are the same text. */
    static final double SAME_PART = 1.0;

    private static final double MISMATCH = 1e-9;
    private static final double JUST_BELOW = 0.01;

    private final SimilarityProfile profile;
    private double total;
    private double max;
    private boolean criticalMismatch;
    private boolean highMismatch;
    private boolean heldBelowMinimum;

    GatedSpecScore(SimilarityProfile profile) {
        this.profile = profile;
    }

    /** Adds one spec. A null value on either side means the spec could not be read. */
    void add(ComponentTypeMetadata.SpecConfig config, SpecValue<?> original, SpecValue<?> candidate) {
        if (config == null) {
            return;
        }
        SpecImportance importance = config.getImportance();
        double weight = profile.getEffectiveWeight(importance);
        double score = (original != null && candidate != null)
                ? config.getToleranceRule().compare(original, candidate)
                : 0.0;
        total += score * weight;
        max += weight;
        if (score <= MISMATCH) {
            if (importance.isMandatory()) {
                criticalMismatch = true;
            } else if (importance == SpecImportance.HIGH) {
                highMismatch = true;
            }
        }
    }

    /**
     * The one rule for "same part number": two part numbers that are the same text, ignoring case and surrounding
     * blanks, are the same part, known or not. Blank text is no part number and is never the same part. Calculators answer {@link #SAME_PART} before they decode.
     */
    static boolean sameText(String a, String b) {
        return !a.isBlank() && a.trim().equalsIgnoreCase(b.trim());
    }

    /**
     * The one rule for "not a drop-in replacement": when {@code condition} is true the final score is held just
     * below the profile's minimum (the profile minimum 0.75 gives 0.74), whatever the weighted average is. Used for
     * deviations the metadata rules alone let through (a rating up to 10 % low is "marginal", the package spec is
     * MEDIUM).
     */
    void holdBelowMinimumIf(boolean condition) {
        heldBelowMinimum |= condition;
    }

    double result() {
        if (max <= 0 || criticalMismatch) {
            return 0.0;
        }
        double score = total / max;
        if (highMismatch || heldBelowMinimum) {
            score = Math.min(score, profile.getMinimumScore() - JUST_BELOW);
        }
        return score;
    }
}
