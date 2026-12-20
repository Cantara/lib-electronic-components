package no.cantara.electronic.component.lib;

import java.util.Set;
import java.util.regex.Pattern;

public interface ManufacturerHandler {
    void initializePatterns(PatternRegistry registry);
    String extractPackageCode(String mpn);
    String extractSeries(String mpn);
    boolean isOfficialReplacement(String mpn1, String mpn2);
    Set<ManufacturerComponentType> getManufacturerTypes();
    Set<ComponentType> getSupportedTypes();


    /**
     * Check if an MPN matches a specific component type.
     * This allows handlers to implement custom matching logic beyond simple pattern matching.
     *
     * NOTE: The default implementation uses only patterns registered by THIS handler
     * (the class returned by {@code getClass()}), not patterns from other handlers. It reads no shared
     * state of the registry, so the answer does not depend on earlier calls or on other threads.
     */
    default boolean matches(String mpn, ComponentType type, PatternRegistry patterns) {
        if (mpn == null || type == null) return false;
        // Use handler-specific patterns to avoid matching patterns from other handlers
        return patterns.matchesForHandler(mpn.toUpperCase(java.util.Locale.ROOT), type, getClass());
    }
}