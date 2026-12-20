# Component Type Detection Hierarchy

Use this skill when working with ComponentType enum, type detection from MPNs, specificity scoring, or getBaseType() mapping.

## Specificity Levels

The 309 component types are organized into 4 specificity levels:

### Level 4: Manufacturer-Specific Types (Most Specific)

**Pattern:** `{BASE_TYPE}_{MANUFACTURER}`

**Examples:**
- `MOSFET_INFINEON` → IRF530, IRFZ44
- `OPAMP_TI` → LM358, LM324, TL072
- `MICROCONTROLLER_ST` → STM32F103, STM8S103
- `VOLTAGE_REGULATOR_LINEAR_TI` → LM7805, LM317
- `CAPACITOR_CERAMIC_MURATA` → GRM188, GRM31

**Specificity score:** 150 points

**Use when:**
- Need manufacturer-specific characteristics
- Comparing parts from same manufacturer
- Manufacturer has unique MPN patterns

---

### Level 3: Base Types (Moderately Specific)

**Examples:**
- `MOSFET` (base for all MOSFET variants)
- `OPAMP` (base for all op-amp variants)
- `MICROCONTROLLER` (base for all MCU variants)
- `RESISTOR` (base for all resistor variants)
- `CAPACITOR` (base for all capacitor variants)

**Specificity score:** 100 points

**Use when:**
- Generic component search
- Cross-manufacturer comparison
- Handler registration (always register both base + specific)

---

### Level 2: Category Types (Generic)

**Examples:**
- `IC` (generic integrated circuit)
- `ANALOG_IC` (analog integrated circuits)
- `SEMICONDUCTOR` (generic semiconductor)
- `PASSIVE` (passive components)
- `SENSOR` (generic sensors)

**Specificity score:** 50 points

**Use when:**
- High-level classification
- Broad searches
- Inventory categorization

---

### Level 1: Unknown/Generic (Least Specific)

**Examples:**
- `UNKNOWN` (could not determine type)
- `COMPONENT` (generic component)

**Specificity score:** -50 points

**Use when:**
- Type detection failed
- Generic placeholder

---

## getBaseType() Mapping

**Purpose:** Map manufacturer-specific types back to base types for cross-manufacturer comparison.

**Implementation pattern (ComponentType.java):**
```java
public ComponentType getBaseType() {
    return switch (this) {
        // Resistors
        case RESISTOR_CHIP_YAGEO,
             RESISTOR_CHIP_KOA,
             RESISTOR_CHIP_VISHAY,
             RESISTOR_CHIP_PANASONIC -> RESISTOR;

        // MOSFETs
        case MOSFET_INFINEON,
             MOSFET_ST,
             MOSFET_NXP,
             MOSFET_ON_SEMI -> MOSFET;

        // Op-Amps
        case OPAMP_TI,
             OPAMP_ANALOG_DEVICES,
             OPAMP_ST,
             OPAMP_NXP -> OPAMP;

        // Microcontrollers
        case MICROCONTROLLER_ATMEL,
             MICROCONTROLLER_ST,
             MICROCONTROLLER_TI,
             MICROCONTROLLER_NXP,
             MICROCONTROLLER_MICROCHIP -> MICROCONTROLLER;

        // Voltage Regulators
        case VOLTAGE_REGULATOR_LINEAR_TI,
             VOLTAGE_REGULATOR_LINEAR_ST,
             VOLTAGE_REGULATOR_SWITCHING_TI -> VOLTAGE_REGULATOR;

        // If not manufacturer-specific, return self
        default -> this;
    };
}
```

**CRITICAL:** All manufacturer-specific types MUST be in the switch statement. Missing types fall through to `default -> this`, returning the specific type instead of the base type.

### Verification Test Pattern

```java
@Test
void allManufacturerSpecificTypesShouldHaveBaseType() {
    for (ComponentType type : ComponentType.values()) {
        if (type.name().contains("_")) {
            // Manufacturer-specific type
            ComponentType base = type.getBaseType();
            assertNotEquals(type, base,
                type + " should map to a base type, not itself");
            assertFalse(base.name().contains("_"),
                base + " should be a base type without manufacturer suffix");
        }
    }
}
```

---

## Type Detection from MPN

### Detection Flow (order matters)

`ComponentTypeDetector.determineComponentType(mpn)` (the type `MPNUtils.calculateSimilarity` uses):

```
1. null/empty                      -> null
2. 78xx/79xx (optional LM|MC)      -> VOLTAGE_REGULATOR_LINEAR_TI
   LM317...                        -> VOLTAGE_REGULATOR_LINEAR_TI
3. PartFamilyTypes.ruleFor(mpn)    -> that rule's detectorType(), even if it is null
4. 74...                           -> IC
5. LM358...                        -> an op-amp type the handler declares (TypeTieBreak picks)
6. manufacturer handler            -> all declared+matching types, most specific by rule,
                                      ties by TypeTieBreak
   (LOGIC_IC for a 74-series       -> IC)
```

`MPNUtils.getComponentType(mpn)` (a different entry point, used for lookups) reads `PartFamilyTypes.ruleFor(mpn)` first and answers
the rule's `lookupType()` (for logic families `LOGIC_IC`, where the detector answers `IC`); only then it scores the types of all handlers
and lets `TypeTieBreak` pick among the top-scoring types of the first handler that reaches the top score. `determineSpecificType`
is step 6 alone, without the special cases.

**Why `PartFamilyTypes` comes before the handlers.** `ComponentManufacturer.fromMPN` is a guess from the prefix (MCP6001 resolves to
ON_SEMI, LD1117 to AVX, CD74HC to UNKNOWN) and several handlers declare no pattern for these parts. Each rule is bound to the
family name followed by a non-digit (`LM1117` yes, `LM11170` no) and carries the URL of the manufacturer document it was read from.
A family whose document names no type this library has is declared with `untyped(...)`: claimed, typed `null`, never guessed
(LM2903, LM386, LM3914). `TIHandler.matches` reads the table too, so its broad op-amp fallback does not claim a regulator.

**Adding a family type**: add one rule to `PartFamilyTypes` with its document URL and a part-number example in a comment. No two
rules may claim the same part number (`PartFamilyTypesTest`). Type changes move scores (a part that was untyped scored 0.0 before any
calculator ran): regenerate the golden master and state each changed row (root `CLAUDE.md`, "Adding or extending a family").

**Example (handler path):**
```java
String mpn = "LM358N";
ComponentManufacturer mfr = ComponentManufacturer.fromMPN(mpn);   // TI
ManufacturerHandler handler = mfr.getHandler();                   // TIHandler
// the LM358 special case picks among the op-amp types the handler declares (OPAMP, OPAMP_TI);
// TypeTieBreak decides, so the answer does not depend on Set.of iteration order
```

### Specificity Scoring (ComponentTypeDetector.getSpecificityLevel)

```java
if (name.equals("LOGIC_IC")) return 1;                  // like IC, for 74-series
if (name.contains("_")) return 4;                       // manufacturer-specific (OPAMP_TI)
if (name.equals("IC")) return 1;                        // most generic
if (name.equals("ANALOG_IC") || name.equals("DIGITAL_IC")) return 2;   // category
return 3;                                               // component-specific (OPAMP, TRANSISTOR, ...)
```

`isMoreSpecific` also prefers a voltage regulator over an op-amp (LM317) and an op-amp over a temperature sensor (LM358), and a
descendant in the `getBaseType()` chain over its ancestor. `isMoreSpecific` is not a total order, so the candidates nothing beats
go to `TypeTieBreak.pick`. (`MPNUtils.getTypeSpecificityScore` uses its own numeric scale: +100 for a name with an underscore, -50 for IC.)

---

## Why Specificity Scoring Matters

> The point values in this skill (150/100/50) are an illustration. The code uses levels 1 to 4 in `ComponentTypeDetector` and a different numeric scale in `MPNUtils.getTypeSpecificityScore`, and breaks ties with `TypeTieBreak`.

**Without scoring (using HashSet iteration):**
```java
// LM358N could match any of these:
Set<ComponentType> matches = Set.of(
    ComponentType.IC,         // Generic
    ComponentType.ANALOG_IC,  // Generic
    ComponentType.OPAMP,      // Base
    ComponentType.OPAMP_TI    // Specific
);

// HashSet iteration is UNPREDICTABLE!
// Could return IC, ANALOG_IC, OPAMP, or OPAMP_TI randomly!
```

**With scoring (returns most specific):**
```java
// LM358N matches:
// IC         →  50 points
// ANALOG_IC  →  50 points
// OPAMP      → 100 points
// OPAMP_TI   → 150 points ← WINNER!

// Always returns OPAMP_TI (most specific)
```

---

## Type Flags

**Purpose:** Quick classification without pattern matching.

**Implementation (ComponentType enum):**
```java
public enum ComponentType {
    // Passive components
    RESISTOR(true, false),
    CAPACITOR(true, false),
    INDUCTOR(true, false),

    // Semiconductors
    MOSFET(false, true),
    TRANSISTOR(false, true),
    DIODE(false, true),

    // ICs (not semiconductors for our classification)
    IC(false, false),
    OPAMP(false, false),
    MICROCONTROLLER(false, false);

    private final boolean isPassive;
    private final boolean isSemiconductor;

    ComponentType(boolean isPassive, boolean isSemiconductor) {
        this.isPassive = isPassive;
        this.isSemiconductor = isSemiconductor;
    }

    public boolean isPassive() {
        return isPassive;
    }

    public boolean isSemiconductor() {
        return isSemiconductor;
    }
}
```

**Usage:**
```java
if (type.isPassive()) {
    // Handle resistors, capacitors, inductors
}

if (type.isSemiconductor()) {
    // Handle diodes, transistors, MOSFETs
}
```

---

## Component Type Statistics

**Total types:** 309 enum constants in `ComponentType` (counted from the source). Manufacturer-specific types contain an underscore
(`OPAMP_TI`); the per-level and per-handler counts that used to be listed here were estimates and are not kept. Count from the
code when you need them.

---

## Learnings & Quirks

### getBaseType() Completeness is Critical
Missing manufacturer-specific types in the switch statement cause subtle bugs. The type returns itself instead of the base type, breaking cross-manufacturer comparison.

### Specificity Scoring Prevents Non-Determinism
Without scoring, HashSet iteration could return any matching type randomly. Scoring ensures the most specific type always wins.

### Type Flags Are Fast
`isPassive()` and `isSemiconductor()` are O(1) boolean checks, much faster than pattern matching or instanceof checks.

### Category Types Are Ambiguous
`IC` can mean many things (op-amp, MCU, memory, logic IC). Prefer base types (OPAMP, MICROCONTROLLER) or specific types (OPAMP_TI) for clarity.

---

## See Also

- `/component` - Base skill for general component work
- `/similarity` - How types are used in similarity calculation
- `/handler-pattern-design` - How handlers register patterns for types
- `ComponentType.java` - Full enum definition
- `PartFamilyTypes.java` - Documented type rules per family, read before the handlers
- `TypeTieBreak.java` - The one rule for tied candidates
- `ComponentTypeDetector.java` - Type detection logic
