package no.cantara.electronic.component.lib;

import no.cantara.electronic.component.ElectronicPart;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.*;
import no.cantara.electronic.component.lib.manufacturers.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.regex.Pattern;

/**
 * Utility class for MPN (Manufacturer Part Number) operations
 */
public class MPNUtils {
    private static final Logger logger = LoggerFactory.getLogger(MPNUtils.class);
    private static final Pattern SPECIAL_CHARS = Pattern.compile("[^a-zA-Z0-9]");
    private static final PatternRegistry registry;

    /**
     * Longest part number (in characters) that the decoding entry points accept. Longer input is answered with
     * the "unknown" value of the method (empty, null, UNKNOWN or 0.0), never guessed and never scanned.
     *
     * <p>Why 128: the longest part number in the golden corpus ({@code golden/corpus-mpns.txt}, 6,733 real part
     * numbers) is 39 characters, so 128 is more than three times the longest real one, while still far below the
     * length (about 2,000 characters) at which java.util.regex recursion throws StackOverflowError in some
     * handler patterns, and below the sizes at which the edit distance in the undecoded-part score becomes slow.
     */
    public static final int MAX_MPN_LENGTH = 128;

    /** True when the part number is longer than {@link #MAX_MPN_LENGTH} and so is not decoded. */
    public static boolean isTooLong(String mpn) {
        return mpn != null && mpn.length() > MAX_MPN_LENGTH;
    }

    static {
        // Initialize registry with handlers in a deterministic order
        registry = new PatternRegistry();
        List<ManufacturerHandler> handlers = new ArrayList<>(ManufacturerHandlerFactory.initializeHandlers());
        handlers.sort(Comparator.comparing(h -> h.getClass().getName()));
        for (ManufacturerHandler handler : handlers) {
            registry.registerPatternsFor(handler.getClass());
            handler.initializePatterns(registry);
        }
    }







    private static final List<ComponentSimilarityCalculator> calculators = Arrays.asList(
            new VoltageRegulatorSimilarityCalculator(),
            new LEDSimilarityCalculator(),
            new OpAmpSimilarityCalculator(),
            new LogicICSimilarityCalculator(),
            new MemorySimilarityCalculator(),
            new DiodeSimilarityCalculator(),
            new SensorSimilarityCalculator(),
            new MosfetSimilarityCalculator(),
            new TransistorSimilarityCalculator(),
            new MicrocontrollerSimilarityCalculator(),
            new ResistorSimilarityCalculator(),
            new CapacitorSimilarityCalculator(),
            new ConnectorSimilarityCalculator()
    );

    /**
     * Normalize an MPN by removing special characters and converting to uppercase
     */
    public static String normalize(String mpn) {
        if (mpn == null || mpn.trim().isEmpty()) {
            return "";
        }
        return SPECIAL_CHARS.matcher(mpn.trim().toUpperCase(java.util.Locale.ROOT)).replaceAll("");
    }

    /**
     * Check if an MPN matches a specific component type.
     */
    public static boolean matchesType(String mpn, ComponentType type) {
        if (mpn == null || mpn.isEmpty() || type == null) {
            return false;
        }

        logger.trace("Checking MPN: {} against type: {}", mpn, type);

        ComponentManufacturer manufacturer = ComponentManufacturer.fromMPN(mpn);
        logger.trace("Found manufacturer: {}", manufacturer.getName());

        // If it's a manufacturer-specific type
        if (type.name().contains("_")) {
            boolean matches = manufacturer.matchesPattern(mpn, type);
            logger.trace("Pattern match result: {}", matches);
            return matches;
        }

        // For base types, check if any manufacturer matches
        ComponentManufacturer[] manufacturers = ComponentManufacturer.getManufacturersForType(type);
        for (ComponentManufacturer mfr : manufacturers) {
            if (mfr.matchesPattern(mpn, type)) {
                return true;
            }
        }

        // If no specific matches, check if it matches the base type
        ComponentType detectedType = ComponentTypeDetector.determineComponentType(mpn);
        return detectedType != null && type == detectedType.getBaseType();
    }

    /**
     * Calculate similarity between two MPNs
     */
    public static double calculateSimilarity(String mpn1, String mpn2) {
        if (mpn1 == null || mpn2 == null) {
            return 0.0;
        }

        // Blank text is no part number and is never the same part (GatedSpecScore.sameText). Surrounding blanks
        // and letter case do not make another part: the same text ignoring both is the same part, decoded or not.
        // The strings are only trimmed, not upper-cased, because some handlers read mixed-case prefixes (SiR, ...).
        if (mpn1.isBlank() || mpn2.isBlank()) {
            return 0.0;
        }
        mpn1 = mpn1.trim();
        mpn2 = mpn2.trim();
        if (mpn1.equalsIgnoreCase(mpn2)) {
            return 1.0;
        }

        // Input beyond any real part number length is not decoded (see MAX_MPN_LENGTH)
        if (isTooLong(mpn1) || isTooLong(mpn2)) {
            return 0.0;
        }

        logger.debug("Calculating similarity between {} and {}", mpn1, mpn2);

        // Two part numbers that differ only in a packaging suffix a manufacturer ordering document lists (see
        // PackagingSuffix) are one device, whether or not the library can detect the type of the family.
        String base1 = PackagingSuffix.base(mpn1);
        String base2 = PackagingSuffix.base(mpn2);
        boolean packagingPair = (!base1.equals(mpn1) || !base2.equals(mpn2)) && base1.equalsIgnoreCase(base2);
        boolean sameMaker = !packagingPair || sameRuleManufacturer(mpn1, base1, mpn2, base2);
        if (packagingPair && sameMaker) {
            return 1.0;
        }

        ComponentType type1 = ComponentTypeDetector.determineComponentType(mpn1);
        ComponentType type2 = ComponentTypeDetector.determineComponentType(mpn2);

        logger.debug("Types: {} and {}", type1, type2);

        // If either type is null, return 0 similarity
        if (type1 == null || type2 == null) {
            return 0.0;
        }

        // Create pattern registry
        PatternRegistry patternRegistry = new PatternRegistry();

        // Try specialized calculators
        for (ComponentSimilarityCalculator calculator : calculators) {
            logger.trace("Trying calculator: {}", calculator.getClass().getSimpleName());
            boolean applicable1 = calculator.isApplicable(type1);
            boolean applicable2 = calculator.isApplicable(type2);
            logger.trace("  isApplicable for type1: {}", applicable1);
            logger.trace("  isApplicable for type2: {}", applicable2);

            if (applicable1 || applicable2) {
                double similarity = calculator.calculateSimilarity(mpn1, mpn2, patternRegistry);
                logger.trace("Similarity: {}", similarity);
                // Trust the calculator's result, even if it's 0.0 (incompatible parts)
                logger.debug("  Returning similarity: {}", similarity);
                // A pair reduced to one base by the rules of two manufacturers is not known to be one device
                return sameMaker ? similarity : Math.min(similarity, CROSS_MAKER_CAP);
            }
        }
        logger.trace("  Returning calculateDefaultSimilarity");

        // Default similarity calculation
        double defaultSimilarity = calculateDefaultSimilarity(mpn1, mpn2, type1, type2);
        return sameMaker ? defaultSimilarity : Math.min(defaultSimilarity, CROSS_MAKER_CAP);
    }

    /**
     * Two part numbers whose suffixes were both dropped by packaging rules are one device only when the rules are of
     * the same manufacturer: a Diodes Inc. 2N7002K-7 and an onsemi 2N7002KT1G reduce to the same base, but neither
     * ordering table says they are the same device. When only one of the two had a suffix dropped, the other is the
     * bare base and the pair is one device.
     */
    /** Just below the 0.75 minimum of the replacement profile: "not a drop-in", never "equivalent". */
    private static final double CROSS_MAKER_CAP = 0.74;

    private static boolean sameRuleManufacturer(String mpn1, String base1, String mpn2, String base2) {
        if (base1.equals(mpn1) || base2.equals(mpn2)) {
            return true;
        }
        String m1 = PackagingSuffix.ruleManufacturer(mpn1);
        String m2 = PackagingSuffix.ruleManufacturer(mpn2);
        return m1 != null && m1.equals(m2);
    }

    private static double calculateDefaultSimilarity(String mpn1, String mpn2,
                                                     ComponentType type1, ComponentType type2) {
        double similarity = 0.0;

        // Same base type
        if (type1 != null && type2 != null && type1.getBaseType() == type2.getBaseType()) {
            similarity += 0.4;
        }

        // Get manufacturers
        ComponentManufacturer mfr1 = ComponentManufacturer.fromMPN(mpn1);
        ComponentManufacturer mfr2 = ComponentManufacturer.fromMPN(mpn2);

        // Same manufacturer
        if (mfr1 == mfr2 && mfr1 != ComponentManufacturer.UNKNOWN) {
            similarity += 0.3;

            // Compare series
            String series1 = mfr1.extractSeries(mpn1);
            String series2 = mfr2.extractSeries(mpn2);
            if (series1 != null && series2 != null && series1.equals(series2)) {
                similarity += 0.2;
            }
        }

        return Math.min(similarity, 1.0);
    }



    /**
     * Check if an MPN is from a specific manufacturer
     */
    public static boolean isFromManufacturer(String mpn, ComponentManufacturer expectedMfr) {
        if (mpn == null || expectedMfr == null) {
            return false;
        }
        return ComponentManufacturer.fromMPN(normalize(mpn)) == expectedMfr;
    }

    /**
     * Get the manufacturer for an MPN
     */
    public static ComponentManufacturer getManufacturer(String mpn) {
        if (mpn == null || mpn.isEmpty()) {
            return ComponentManufacturer.UNKNOWN;
        }
        String normalised = normalize(mpn);
        // A number that many manufacturers sell does not say who made the part (see MultiSourceNumbers).
        if (MultiSourceNumbers.isMultiSource(normalised)) {
            return ComponentManufacturer.UNKNOWN;
        }
        // A manufacturer's own numbering document, anchored on the whole documented structure.
        java.util.Optional<ComponentManufacturer> documented = ManufacturerNumberingRules.positiveFor(normalised);
        if (documented.isPresent()) {
            return documented.get();
        }
        // Shapes where the prefix guess was measured to be wrong: name no one.
        if (ManufacturerNumberingRules.isUnattributed(normalised)) {
            return ComponentManufacturer.UNKNOWN;
        }
        // Otherwise the prefix guess. It selects the decoding family; for a part that several makers sell it is
        // not a statement about who made it.
        return ComponentManufacturer.fromMPN(normalised);
    }

    /**
     * Checks if an MPN represents a MOSFET.
     */
    public static boolean isMosfet(String mpn) {
        ComponentType type = ComponentTypeDetector.determineComponentType(mpn);
        return type != null && type.getBaseType() == ComponentType.MOSFET;
    }

    /**
     * Checks if a BOM object represents a MOSFET.
     */
    public static boolean isMosfet(ElectronicPart electronicPart) {
        if (electronicPart == null || electronicPart.getMpn()==null) {
            return false;
        }
        return isMosfet(electronicPart.getMpn());
    }

    /**
     * Checks if an MPN represents an analog IC.
     */
    public static boolean isAnalogIC(String mpn) {
        ComponentType type = ComponentTypeDetector.determineComponentType(mpn);
        if (type == null) return false;

        // Check for analog-specific types
        return type == ComponentType.OPAMP ||
                type == ComponentType.VOLTAGE_REGULATOR ||
                type.getBaseType() == ComponentType.OPAMP ||
                type.getBaseType() == ComponentType.VOLTAGE_REGULATOR;
    }

    /**
     * Checks if an MPN represents a digital IC.
     */
    public static boolean isDigitalIC(String mpn) {
        if (mpn == null || mpn.isEmpty()) return false;

        // Check for common digital IC patterns
        if (mpn.startsWith("74")) return true;
        if (mpn.startsWith("CD4")) return true;

        ComponentType type = ComponentTypeDetector.determineComponentType(mpn);
        return type != null && type == ComponentType.IC && !isAnalogIC(mpn);
    }

    /**
     * Gets the manufacturer handler that matches this MPN.
     */
    public static ManufacturerHandler getManufacturerHandler(String mpn) {
        if (mpn == null || mpn.trim().isEmpty() || isTooLong(mpn)) {
            return null;
        }

        logger.debug("Looking for handler for MPN: {}", mpn);

        // Try each component type
        for (ComponentType type : ComponentType.values()) {
            if (registry.matches(mpn, type)) {
                logger.trace("Found match for type: {}", type);
                // Get all handlers for this type
                Set<ManufacturerHandler> handlers = ManufacturerHandlerFactory.getHandlers();
                for (ManufacturerHandler handler : handlers) {
                    if (handler.getSupportedTypes().contains(type)) {
                        logger.trace("Testing handler: {}", handler.getClass().getSimpleName());
                        // The handler is matched against its own patterns (PatternRegistry.matchesForHandler);
                        // nothing is written to the shared registry here.
                        if (handler.matches(mpn, type, registry)) {
                            logger.debug("Found matching handler: {}", handler.getClass().getSimpleName());
                            return handler;
                        }
                    }
                }
            }
        }

        logger.debug("No handler found for MPN: {}", mpn);
        return null;
    }



    /**
     * Attempts to extract the package code from an MPN.
     *
     * @param mpn The manufacturer part number
     * @return The package code if found, null otherwise
     */
    public static String getPackageCode(String mpn) {
        if (mpn == null || mpn.trim().isEmpty() || isTooLong(mpn)) {
            return "";
        }

        logger.debug("Extracting package code for MPN: {}", mpn);
        ManufacturerHandler handler = getManufacturerHandler(mpn);

        if (handler != null) {
            logger.debug("Using handler: {}", handler.getClass().getSimpleName());
            try {
                String packageCode = handler.extractPackageCode(mpn);
                logger.debug("Extracted package code: '{}'", packageCode);
                return packageCode;
            } catch (Exception e) {
                logger.error("Error extracting package code from MPN: {}", mpn, e);
            }
        }

        return "";
    }


    /**
     * Gets all handlers that support a specific component type.
     *
     * @param type The component type
     * @return Set of handlers supporting this type
     */
    public static Set<ManufacturerHandler> getHandlersForType(ComponentType type) {
        return registry.getHandlersForType(type);
    }

    /**
     * Gets all registered handlers.
     *
     * @return Set of all handlers
     */
    public static Set<ManufacturerHandler> getAllHandlers() {
        return registry.getAllHandlers();
    }


    /**
     * Attempts to find an MPN in the given text.
     *
     * @param text The text to search for an MPN
     * @return The found MPN, or null if none found
     */
    public static String findMPNInText(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }

        logger.debug("Searching for MPN in text: {}", text);
        String[] words = text.trim().split("\\s+|[;,|]");

        // Remove common prefixes and suffixes
        words = cleanWords(words);

        logger.trace("Cleaned words: {}", Arrays.toString(words));

        // Try each word with each handler
        Set<ManufacturerHandler> handlers = ManufacturerHandlerFactory.getHandlers();
        logger.trace("Number of handlers: {}", handlers.size());

        for (String word : words) {
            logger.trace("Trying word: {}", word);

            // First try manufacturer-specific types
            for (ManufacturerHandler handler : handlers) {
                logger.trace("Checking handler: {}", handler.getClass().getSimpleName());
                for (ComponentType type : handler.getSupportedTypes()) {
                    logger.trace("  Checking type: {}", type);
                    if (handler.matches(word, type, registry)) {
                        logger.debug("Found match using {} for type {}: {}",
                                handler.getClass().getSimpleName(), type, word);
                        return word;
                    }
                }
            }

            // Then try generic component types
            logger.trace("Trying generic types for word: {}", word);
            for (ComponentType type : ComponentType.values()) {
                if (!type.name().contains("_") && registry.matches(word, type)) {
                    logger.debug("Found match for generic type {}: {}", type, word);
                    return word;
                }
            }
        }

        logger.debug("No MPN found in text");
        return null;
    }


    /**
     * Clean words by removing common prefixes and suffixes.
     */
    private static String[] cleanWords(String[] words) {
        String[] result = new String[words.length];
        for (int i = 0; i < words.length; i++) {
            String word = words[i].trim().toUpperCase(java.util.Locale.ROOT);

            // Handle key-value pairs with equals sign
            if (word.contains("=")) {
                word = word.split("=")[1];
            }

            // Remove common prefixes
            String[] prefixes = {
                    "IC-", "IC ",
                    "PART-", "PART ",
                    "MPN-", "MPN:",
                    "PN:", "P/N:",
                    "REF:", "REF-",
                    "ITEM:", "ITEM-"
            };
            for (String prefix : prefixes) {
                if (word.startsWith(prefix)) {
                    word = word.substring(prefix.length());
                }
            }

            // Remove common suffixes that aren't part of the MPN
            String[] suffixes = {
                    "-SMD", "-THT",
                    " SMD", " THT",
                    "-ROHS", " ROHS"
            };
            for (String suffix : suffixes) {
                if (word.endsWith(suffix)) {
                    word = word.substring(0, word.length() - suffix.length());
                }
            }

            result[i] = word;
        }
        return result;
    }

    /**
     * Gets the component type for an MPN by checking all handlers.
     * Returns the most specific matching type (manufacturer-specific types before base types).
     * When several types of the winning handler share the top score, {@link TypeTieBreak} picks one by rule.
     *
     * @param mpn The manufacturer part number
     * @return The component type, or null if not determined
     */
    public static ComponentType getComponentType(String mpn) {
        if (mpn == null || mpn.trim().isEmpty() || isTooLong(mpn)) {
            return null;
        }

        logger.debug("Determining component type for MPN: {}", mpn);

        // Families from the manufacturers' published numbering schemes (see PartFamilyTypes)
        PartFamilyTypes.Rule familyRule = PartFamilyTypes.ruleFor(mpn);
        if (familyRule != null) {
            return familyRule.lookupType();
        }

        // Collect the types with the top specificity score. The first handler (class-name order) that reaches
        // the top score owns the answer; several of its types can share that score, and TypeTieBreak picks one
        // of them by rule, so the answer does not depend on the iteration order of getSupportedTypes().
        List<ComponentType> topTypes = new ArrayList<>();
        ManufacturerHandler topHandler = null;
        int mostSpecificScore = -1;

        Set<ManufacturerHandler> handlers = ManufacturerHandlerFactory.getHandlers();
        for (ManufacturerHandler handler : handlers) {
            for (ComponentType type : handler.getSupportedTypes()) {
                if (handler.matches(mpn, type, registry)) {
                    int score = getTypeSpecificityScore(type);
                    logger.trace("Found match using {} for type: {} (score: {})",
                            handler.getClass().getSimpleName(), type, score);
                    if (score > mostSpecificScore) {
                        mostSpecificScore = score;
                        topHandler = handler;
                        topTypes.clear();
                        topTypes.add(type);
                    } else if (score == mostSpecificScore && handler == topHandler) {
                        topTypes.add(type);
                    }
                }
            }
        }

        ComponentType mostSpecificType = TypeTieBreak.pick(topTypes);
        if (mostSpecificType != null) {
            logger.debug("Returning most specific type: {}", mostSpecificType);
            return mostSpecificType;
        }

        // Then try generic component types
        for (ComponentType type : ComponentType.values()) {
            if (!type.name().contains("_") && registry.matches(mpn, type)) {
                logger.debug("Found match for generic type: {}", type);
                return type;
            }
        }

        logger.debug("No component type found for MPN: {}", mpn);
        return null;
    }

    /**
     * Calculate a specificity score for a component type.
     * Higher scores are more specific types.
     * Manufacturer-specific types (containing "_") are more specific than base types.
     * Types like OPAMP are more specific than IC or ANALOG_IC.
     */
    private static int getTypeSpecificityScore(ComponentType type) {
        String name = type.name();
        int score = 0;

        // Manufacturer-specific types get highest base score
        if (name.contains("_")) {
            score += 100;
        }

        // Penalize very generic types
        if (name.equals("IC")) {
            score -= 50;
        } else if (name.equals("ANALOG_IC") || name.equals("DIGITAL_IC")) {
            score -= 40;
        }

        // Bonus for specific functional types
        if (name.contains("OPAMP") || name.contains("VOLTAGE_REGULATOR") ||
                name.contains("TEMPERATURE_SENSOR") || name.contains("LED") ||
                name.contains("MICROCONTROLLER") || name.contains("TRANSISTOR") ||
                name.contains("MOSFET") || name.contains("DIODE")) {
            score += 50;
        }

        return score;
    }

    /**
     * Gets all matching component types for an MPN.
     *
     * @param mpn The manufacturer part number
     * @return Set of matching component types, empty if none found
     */
    public static Set<ComponentType> getMatchingTypes(String mpn) {
        if (mpn == null || mpn.trim().isEmpty() || isTooLong(mpn)) {
            return Collections.emptySet();
        }

        // EnumSet: iterates in declaration order, the same in every JVM
        Set<ComponentType> matchingTypes = EnumSet.noneOf(ComponentType.class);

        // Check manufacturer-specific types
        Set<ManufacturerHandler> handlers = ManufacturerHandlerFactory.getHandlers();
        for (ManufacturerHandler handler : handlers) {
            for (ComponentType type : handler.getSupportedTypes()) {
                if (handler.matches(mpn, type, registry)) {
                    matchingTypes.add(type);
                }
            }
        }

        // Check generic types
        for (ComponentType type : ComponentType.values()) {
            if (!type.name().contains("_") && registry.matches(mpn, type)) {
                matchingTypes.add(type);
            }
        }

        return matchingTypes;
    }

    /**
     * Strip package/ordering suffix from MPN to get base part number.
     * Handles manufacturer-specific packaging codes.
     *
     * <p>Common package suffix patterns:
     * <ul>
     *   <li>Maxim/Analog Devices: {@code +} (lead-free)</li>
     *   <li>Linear Technology: {@code #PBF}, {@code #TR}, {@code #TRPBF} (RoHS, tape &amp; reel)</li>
     *   <li>NXP: {@code /CM,118} (ordering/package codes)</li>
     * </ul>
     *
     * <p>Examples:
     * <ul>
     *   <li>{@code "MAX3483EESA+"} → {@code "MAX3483EESA"}</li>
     *   <li>{@code "LTC2053HMS8#PBF"} → {@code "LTC2053HMS8"}</li>
     *   <li>{@code "TJA1050T/CM,118"} → {@code "TJA1050T"}</li>
     *   <li>{@code "ADS1115IDGSR"} → {@code "ADS1115IDGSR"} (no suffix)</li>
     * </ul>
     *
     * @param mpn Manufacturer part number (may include package suffix)
     * @return Base part number without package suffix, empty string if input is null/empty
     */
    public static String stripPackageSuffix(String mpn) {
        if (mpn == null || mpn.trim().isEmpty() || isTooLong(mpn)) {
            return "";
        }

        String trimmed = mpn.trim();

        // Pattern 1: + suffix (Maxim/Analog Devices lead-free)
        if (trimmed.endsWith("+")) {
            return trimmed.substring(0, trimmed.length() - 1);
        }

        // Pattern 2: # suffix (Linear Tech: #PBF, #TR, #TRPBF)
        int hashIndex = trimmed.indexOf('#');
        if (hashIndex > 0) {
            return trimmed.substring(0, hashIndex);
        }

        // Pattern 3: / suffix (NXP ordering codes: /CM,118)
        int slashIndex = trimmed.indexOf('/');
        if (slashIndex > 0) {
            return trimmed.substring(0, slashIndex);
        }

        // Pattern 4: , suffix (some ordering codes)
        int commaIndex = trimmed.indexOf(',');
        if (commaIndex > 0) {
            return trimmed.substring(0, commaIndex);
        }

        // No recognized suffix
        return trimmed;
    }

    /**
     * Generate search variations for an MPN.
     * Returns both original and base part number for flexible searching.
     *
     * <p>Useful for:
     * <ul>
     *   <li>Datasheet searches: try both {@code "MAX3483EESA+"} and {@code "MAX3483EESA"}</li>
     *   <li>Component searches: find equivalent packages</li>
     *   <li>Supplier matching: handle different packaging codes</li>
     * </ul>
     *
     * <p>Examples:
     * <ul>
     *   <li>{@code "MAX3483EESA+"} → {@code ["MAX3483EESA+", "MAX3483EESA"]}</li>
     *   <li>{@code "ADS1115"} → {@code ["ADS1115"]} (no variations)</li>
     * </ul>
     *
     * @param mpn Manufacturer part number
     * @return List of search variations (1-2 items), never null
     */
    public static List<String> getSearchVariations(String mpn) {
        List<String> variations = new ArrayList<>();

        if (mpn == null || mpn.trim().isEmpty()) {
            return variations;
        }

        // Always include original
        variations.add(mpn);

        // Add base part if different
        String base = stripPackageSuffix(mpn);
        if (!base.isEmpty() && !base.equals(mpn)) {
            variations.add(base);
        }

        return variations;
    }

    /**
     * Check if two MPNs refer to the same base component.
     * Ignores package/ordering suffixes.
     *
     * <p>Useful for component equivalence checking, BOM validation,
     * and supplier part matching.
     *
     * <p>Examples:
     * <ul>
     *   <li>{@code "MAX3483EESA+"} ≡ {@code "MAX3483EESA"} → {@code true}</li>
     *   <li>{@code "LTC2053HMS8#PBF"} ≡ {@code "LTC2053HMS8#TR"} → {@code true}</li>
     *   <li>{@code "NC7WZ485M8X"} ≡ {@code "NC7WZ240"} → {@code false}</li>
     * </ul>
     *
     * @param mpn1 First MPN
     * @param mpn2 Second MPN
     * @return {@code true} if same base component (ignoring packaging)
     */
    public static boolean isEquivalentMPN(String mpn1, String mpn2) {
        if (mpn1 == null || mpn2 == null) {
            return false;
        }

        String base1 = stripPackageSuffix(mpn1);
        String base2 = stripPackageSuffix(mpn2);

        if (base1.isEmpty() || base2.isEmpty()) {
            return false;
        }

        return base1.equalsIgnoreCase(base2);
    }

    /**
     * Extract the package suffix from an MPN, if present.
     *
     * <p>Examples:
     * <ul>
     *   <li>{@code "MAX3483EESA+"} → {@code Optional.of("+")}</li>
     *   <li>{@code "LTC2053HMS8#PBF"} → {@code Optional.of("#PBF")}</li>
     *   <li>{@code "TJA1050T/CM,118"} → {@code Optional.of("/CM,118")}</li>
     *   <li>{@code "ADS1115"} → {@code Optional.empty()}</li>
     * </ul>
     *
     * @param mpn Manufacturer part number
     * @return Package suffix if found, empty otherwise
     */
    public static Optional<String> getPackageSuffix(String mpn) {
        if (mpn == null || mpn.trim().isEmpty()) {
            return Optional.empty();
        }

        String base = stripPackageSuffix(mpn);
        if (base.equals(mpn.trim())) {
            return Optional.empty();
        }

        return Optional.of(mpn.trim().substring(base.length()));
    }

}