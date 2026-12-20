---
name: similarity
description: Use when working with component similarity calculations - comparing MPNs, finding equivalent parts, implementing new similarity calculators, or understanding how component matching works.
---

# Component Similarity Calculator Skill

This skill provides guidance for working with component similarity calculators in the lib-electronic-components library.

---

**For metadata-driven similarity architecture**, see `/similarity-metadata`:
- SpecImportance levels (CRITICAL, HIGH, MEDIUM, LOW, OPTIONAL)
- ToleranceRule types (exactMatch, percentageTolerance, minimumRequired, etc.)
- SimilarityProfile contexts (DESIGN_PHASE, REPLACEMENT, COST_OPTIMIZATION, etc.)
- Calculator integration patterns and gotchas

---

## Overview

Similarity calculators determine how good a replacement the second part number is for the first, from the MPNs alone. They return a value between 0.0 (not a replacement) and 1.0 (the same part).

**Rules since 26.12.20** (full text: root `CLAUDE.md`, "How scoring works now"; behaviour changes: `CHANGELOG.md`):
- A decoder reads a part number only from a manufacturer's published document (URL in a comment beside each table); unknown is empty, never a guess.
- An unreadable spec is a mismatch. A mismatch on a CRITICAL spec gives 0.0; on a HIGH spec, or when the calculator calls `holdBelowMinimumIf`, the score is held at the profile minimum minus 0.01 (0.74).
- **Directional**: argument 1 is the original, argument 2 the replacement. `sim(A,B) != sim(B,A)` is correct (tighter tolerance, higher rating, brighter LED bin, wider supply range are accepted one way only).
- Same text (ignoring case and blanks) is 1.0, known or not (`GatedSpecScore.sameText`); a pair that differs only in a documented packaging suffix is 1.0 (`PackagingSuffix.base`).
- Nothing decodes: `UndecodedPartScore` (string similarity capped at 0.4, 0.0 across detected component families). Only one decodes: 0.0.
- There are no equivalence-group tables.

## Core Interfaces

### SimilarityCalculator (Simple)
```java
public interface SimilarityCalculator {
    double calculateSimilarity(String normalizedMpn1, String normalizedMpn2);
}
```
Used for generic calculators that don't need component type context.

### ComponentSimilarityCalculator (Type-Aware)
```java
public interface ComponentSimilarityCalculator {
    boolean isApplicable(ComponentType type);
    double calculateSimilarity(String mpn1, String mpn2, PatternRegistry registry);
}
```
Used for component-specific calculators that need to check applicability.

## Similarity Thresholds

The REPLACEMENT profile (default) has minimum 0.75: a score at or above it means "acceptable replacement". The truth-set report measures at 0.75
(and 0.50, 0.70, 0.90). Constants such as `HIGH_SIMILARITY = 0.9` still exist in older calculators and tests; the gated calculators
return exact values (1.0, 0.74, 0.0, or the weighted average), so assert those rather than ranges where the rule is a gate.

## Available Calculators

Registered in `MPNUtils.calculators` in this order (first applicable wins; the order matters):

| Calculator | Decoder | Component Types | What is scored |
|------------|---------|-----------------|----------------|
| `VoltageRegulatorSimilarityCalculator` | `VoltageRegulatorPartNumberDecoder` | VOLTAGE_REGULATOR* | type, output voltage, polarity (critical); current class, package, grade (directional/held) |
| `LEDSimilarityCalculator` | `LEDPartNumberDecoder` (+ `BroadcomPlcc2`, `CreeXLamp*`) | LED, LED_* | colour family, package (critical); angle, minimum intensity (directional) |
| `OpAmpSimilarityCalculator` | `OpAmpPartNumberDecoder`, `OpAmpOrderables` | OPAMP, OPAMP_* | channel count (critical); input stage, supply range, grade, package |
| `LogicICSimilarityCalculator` | `LogicICPartNumberDecoder` | LOGIC_IC, IC | function (critical); series, technology, package, grade |
| `MemorySimilarityCalculator` | `MemoryPartNumberDecoder` | MEMORY* | type, capacity, interface (critical); supply range, package |
| `DiodeSimilarityCalculator` | `DiodePartNumberDecoder` | DIODE, DIODE_* | function, voltage, current (critical); package |
| `SensorSimilarityCalculator` | `SensorPartNumberDecoder` | SENSOR, TEMPERATURE_SENSOR, ACCELEROMETER | quantity, interface, package (critical); accuracy, ranges (directional) |
| `MosfetSimilarityCalculator` | `MosfetPartNumberDecoder` | MOSFET, MOSFET_* | channel, voltage, current (critical); Rds(on), package |
| `TransistorSimilarityCalculator` | `TransistorPartNumberDecoder` | TRANSISTOR, TRANSISTOR_* | polarity, VCEO, current (critical); package, gain group |
| `MicrocontrollerSimilarityCalculator` | - | MICROCONTROLLER* | series, package, manufacturer (not on `GatedSpecScore`) |
| `ResistorSimilarityCalculator` | `ResistorValueExtractor` | RESISTOR, RESISTOR_* | value (different decoded values 0.0), case size, tolerance (directional), TCR, termination |
| `CapacitorSimilarityCalculator` | `CapacitorPartNumberDecoder` | CAPACITOR, CAPACITOR_* | capacitance, voltage, dielectric, case size, tolerance (directional) |
| `ConnectorSimilarityCalculator` | `ConnectorPartNumberDecoder` | CONNECTOR, CONNECTOR_* | pitch, pins, rows, mounting, gender (critical); orientation, plating |

Not registered: `MCUSimilarityCalculator`, `PassiveComponentCalculator`, `LevenshteinCalculator` and `DefaultSimilarityCalculator` (simple interface, string or prefix scoring); `MPNUtils.calculateDefaultSimilarity` is the fallback when no calculator applies. Check the calculator class Javadoc for the exact rules of a family.

## Creating a New Similarity Calculator

### 1. Implement the Interface

```java
public class NewComponentSimilarityCalculator implements ComponentSimilarityCalculator {
    private static final double HIGH_SIMILARITY = 0.9;
    private static final double MEDIUM_SIMILARITY = 0.7;
    private static final double LOW_SIMILARITY = 0.3;

    @Override
    public boolean isApplicable(ComponentType type) {
        if (type == null) return false;
        return type == ComponentType.NEW_COMPONENT ||
               type.name().startsWith("NEW_COMPONENT_");
    }

    @Override
    public double calculateSimilarity(String mpn1, String mpn2, PatternRegistry registry) {
        if (mpn1 == null || mpn2 == null) return 0.0;

        // Check if both are the component type we handle
        if (!isComponentType(mpn1) || !isComponentType(mpn2)) {
            return 0.0;
        }

        // Compare components
        // ...
        return similarity;
    }
}
```

### 2. Key Design Principles

1. **Return 0.0 for null inputs** - Always check for null MPNs and registry
2. **Same text is the same part** - `GatedSpecScore.sameText` first, `PackagingSuffix.base` for documented packaging suffixes, before decoding
3. **Decode from documents only** - a `*PartNumberDecoder` with a URL beside every table; empty for anything else, no defaults
4. **Score through `GatedSpecScore`** - add each spec (null when unreadable), use `holdBelowMinimumIf` for "not a drop-in", never add your own boost
5. **Nothing decodes** - `UndecodedPartScore.score(a, b)`; only one decodes - 0.0
6. **Directional** - first argument original, second replacement; do not force symmetry
7. **Keep in [0.0, 1.0]**

### 3. Common Patterns

#### Skeleton of a gated calculator
```java
if (GatedSpecScore.sameText(PackagingSuffix.base(mpn1), PackagingSuffix.base(mpn2))) return GatedSpecScore.SAME_PART;
Decoded a = Decoder.decode(mpn1), b = Decoder.decode(mpn2);
if (a.isEmpty() && b.isEmpty()) return UndecodedPartScore.score(mpn1, mpn2);
GatedSpecScore score = new GatedSpecScore(profile);
score.add(metadata.getSpecConfig("voltage"), valueOrNull(a), valueOrNull(b));   // null = unreadable = mismatch
score.holdBelowMinimumIf(b.volts() < a.volts());                                // a lower rating is no drop-in
return score.result();
```
(See `TransistorSimilarityCalculator` or `OpAmpSimilarityCalculator` for the complete shape.)

#### Packaging suffixes
Do not strip suffixes with a regex. A suffix is dropped only when `PackagingSuffix` / `PackagingRules` lists it for that device with the
ordering document that lists it. To add a code, read the ordering table, add it to the rule with the URL, add a test.

#### Polarity/Type checking
Polarity is read only where a document gives it (a JEDEC 2N number or a Pro Electron BC/BD number does not encode polarity; JIS 2SA/2SB/2SC/2SD do).

## Testing

### Test Structure
```java
@Nested
@DisplayName("isApplicable tests")
class IsApplicableTests { /* ... */ }

@Nested
@DisplayName("Directional and gate tests")
class DirectionalTests { /* (A, B) and (B, A) are scored differently on purpose */ }

@Nested
@DisplayName("Edge cases and null handling")
class EdgeCaseTests { /* ... */ }

@Nested
@DisplayName("Property tests (range [0,1], same text is 1.0, never above the cap when undecoded)")
class PropertyTests { /* ... */ }
```

### Run Tests
```bash
# All similarity calculator tests
mvn test -Dtest="*SimilarityCalculatorTest,PassiveComponentCalculatorTest"

# Specific calculator
mvn test -Dtest=TransistorSimilarityCalculatorTest
```

## Related Skills

- `/similarity-resistor` - Resistor similarity details
- `/similarity-transistor` - Transistor polarity, ratings, gain groups
- `/similarity-mosfet` - MOSFET N/P channel comparison
- `/similarity-opamp` - Op-amp channel count, input stage, supply range
- `/similarity-memory` - Serial EEPROM and NOR flash (I2C/SPI)
- `/similarity-sensor` - Sensor family comparison
- `/similarity-led` - LED bins and color temperature
- `/similarity-regulator` - Voltage regulator comparison (78xx, LM317)
- `/similarity-logic` - Logic IC function groups (74xx, CD4000)

---

## Metadata-Driven Architecture

Every spec-scoring calculator takes importance levels, tolerance rules and profile from `ComponentTypeMetadata`, and scores through `GatedSpecScore`.

**Status**: 12 of the 13 registered calculators score through `GatedSpecScore` (all except `MicrocontrollerSimilarityCalculator`). `MCUSimilarityCalculator`,
`PassiveComponentCalculator`, `LevenshteinCalculator` and `DefaultSimilarityCalculator` are not registered and not metadata-gated. The older per-calculator
PR/date table was removed: it recorded the January 2026 conversion, not the current behaviour.

### Core Metadata Classes

| Class | Purpose |
|-------|---------|
| `ComponentTypeMetadata` | Defines specs, importance levels, tolerance rules per component type |
| `ComponentTypeMetadataRegistry` | Singleton registry mapping ComponentType → metadata |
| `SpecImportance` | Enum: CRITICAL (1.0), HIGH (0.7), MEDIUM (0.4), LOW (0.2), OPTIONAL (0.0) |
| `ToleranceRule` | Interface for comparing spec values (ExactMatch, Percentage, MinRequired, MaxAllowed, Range) |
| `SimilarityProfile` | Context-aware profiles (DESIGN_PHASE, REPLACEMENT, COST_OPTIMIZATION, PERFORMANCE_UPGRADE, EMERGENCY_SOURCING) |

### Retrieving Metadata

```java
ComponentTypeMetadataRegistry registry = ComponentTypeMetadataRegistry.getInstance();

// Get metadata for a component type
Optional<ComponentTypeMetadata> metadata = registry.getMetadata(ComponentType.RESISTOR);

// Query specs
if (metadata.isPresent()) {
    ComponentTypeMetadata meta = metadata.get();

    // Check if spec is critical
    boolean critical = meta.isCritical("resistance"); // true

    // Get tolerance rule for a spec
    SpecConfig config = meta.getSpecConfig("resistance");
    if (config != null) {
        ToleranceRule rule = config.getToleranceRule();
        SpecImportance importance = config.getImportance();
    }

    // Get all configured specs
    Set<String> allSpecs = meta.getAllSpecs();
}
```

### Pre-Registered Types (13)

RESISTOR, CAPACITOR, MOSFET, TRANSISTOR, DIODE, OPAMP, MICROCONTROLLER, MEMORY, LED, CONNECTOR, VOLTAGE_REGULATOR, LOGIC_IC, SENSOR (`ComponentTypeMetadataRegistry`)

Each type has:
- Critical specs (must match for similarity)
- High/Medium/Low importance specs (contribute to score)
- Tolerance rules (how to compare values)
- Default similarity profile

### Context-Aware Profiles

Adjust importance multipliers based on use case:

| Profile | Threshold | CRITICAL | HIGH | MEDIUM | LOW | Use Case |
|---------|-----------|----------|------|--------|-----|----------|
| DESIGN_PHASE | 0.85 | 1.0 | 0.9 | 0.7 | 0.4 | Exact match for new designs |
| REPLACEMENT | 0.75 | 1.0 | 0.7 | 0.4 | 0.2 | **Default**: Direct replacement |
| PERFORMANCE_UPGRADE | 0.70 | 1.0 | 0.8 | 0.5 | 0.2 | Accept better specs |
| COST_OPTIMIZATION | 0.60 | 1.0 | 0.4 | 0.2 | 0.0 | Maintain critical specs only |
| EMERGENCY_SOURCING | 0.50 | 0.8 | 0.4 | 0.2 | 0.0 | Urgent, relaxed requirements |

```java
// Check if similarity meets threshold for a profile
SimilarityProfile profile = SimilarityProfile.REPLACEMENT;
double similarity = 0.78;
boolean passes = profile.meetsThreshold(similarity); // true

// Get effective weight for a spec
double effectiveWeight = profile.getEffectiveWeight(SpecImportance.HIGH); // 0.7 × 0.7 = 0.49
```

### Converted Calculator Implementation Pattern

See "Skeleton of a gated calculator" above and `GatedSpecScore`. The older "dual path" (metadata first, legacy fallback, boost by equivalent group)
described in earlier versions of this skill is gone from the gated calculators; `Resistor` and `Capacitor` keep a legacy path that runs only when no metadata is registered.

**Key features of gated calculators:**
1. **Gates, not boosts** - CRITICAL mismatch 0.0, HIGH mismatch or `holdBelowMinimumIf` held at minimum minus 0.01
2. **Unreadable = mismatch** - a null `SpecValue` scores 0 for that spec
3. **Weighted score** - `totalScore / maxPossibleScore` with `profile.getEffectiveWeight(importance)`
4. **Spec extraction in the decoder** - documented tables only
5. **Directional compare** - original first, replacement second

The per-calculator spec table that used to be here listed specs that no longer match the decoders (for example an "equivalent family" spec for op-amps); read the class Javadoc of the calculator instead.

### Migration Path (historical)

**For converting existing calculators:**
1. Add imports: `SimilarityProfile`, `ToleranceRule`, `SpecUnit`, `SpecValue`
2. Modify `calculateSimilarity()` to check for metadata first
3. Implement `calculateMetadataDrivenSimilarity()` method
4. Add spec extraction helper methods
5. Update tests to use threshold assertions (`>= HIGH_SIMILARITY`)
6. Run full test suite to verify backward compatibility

**For new calculators:**
1. Start with metadata-driven approach from the beginning
2. Define specs in `ComponentTypeMetadataRegistry`
3. Implement spec extraction methods
4. Use `SpecValue` wrapper for type-safe comparison
5. Apply context-aware profiles with `SimilarityProfile`

See CLAUDE.md § "Metadata-Driven Similarity Framework" for complete architecture details.

---

## Learnings & Quirks

### General Patterns
- Always normalize MPNs to uppercase before comparison
- Package suffixes vary by manufacturer - don't assume consistency
- Identical part numbers (same text, or same after a documented packaging suffix) are 1.0 in every gated calculator

### Edge Cases
- Parts starting with digits (e.g., "2N2222") need special regex handling - `^[A-Za-z]+` won't match
- Some MPNs have significant hyphens (Molex) vs decorative hyphens (TI)
- Reel/tape suffixes (-RL, -T, -TR) should generally be ignored

### Metadata System Gotchas (January 2026)

**SpecValue Instantiation**:
```java
// NO static factory - use constructor
SpecValue<Double> v = new SpecValue<>(100.0, SpecUnit.FARAD); // ✓
SpecValue<Double> v = SpecValue.of(100.0); // ✗ Does not exist
```

**API Return Types**:
```java
// Registry returns Optional, metadata methods return direct values
Optional<ComponentTypeMetadata> meta = registry.getMetadata(type); // Optional
SpecConfig config = metadata.getSpecConfig("resistance"); // Can be null
boolean critical = metadata.isCritical("resistance"); // false if not found
```

**Singleton Side Effects**:
- Registry is shared across all tests
- Custom registrations persist
- Use unregistered types (CRYSTAL, FUSE) for tests, not RESISTOR/CAPACITOR

**Profile Multiplier Values**:
- COST_OPTIMIZATION maintains CRITICAL=1.0 (safety specs never compromised)
- EMERGENCY_SOURCING relaxes CRITICAL to 0.8 (only for urgent scenarios)

**Builder Validation**:
```java
ComponentTypeMetadata.builder(null).build(); // IllegalArgumentException
ComponentTypeMetadata.builder(ComponentType.IC).build(); // IllegalStateException (no specs)
```

<!-- Add new learnings above this line -->

---

## See Also

### Advanced Skills
- `/similarity-calculator-architecture` - Calculator registration, ordering, and the OpAmp IC interception bug
- `/metadata-driven-similarity-conversion` - Converting calculators to metadata-driven approach
- `/component-spec-extraction` - How to extract specs from MPNs for comparison
- `/equivalent-group-identification` - How equivalence is decided now (no hard-coded groups)
