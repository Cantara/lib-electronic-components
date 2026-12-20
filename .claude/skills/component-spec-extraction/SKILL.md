# Component Spec Extraction

Use this skill when working with component specification extraction, SpecValue wrappers, or type-specific extraction patterns.

## Spec Class Locations

Spec model classes under `lib/specs/` (checked against the source tree at 26.12.21-SNAPSHOT):

### base/ Package (Core Specs)
- `BaseComponentSpecs.java`, `ComponentSpecification.java` - Base types for specs
- `SpecUnit.java` - Enum of measurement units (`OHMS`, `MILLIOHMS`, `KILOOHMS`, ...)
- `SpecValue.java` - Type-safe unit-aware wrapper
- `ComponentTolerance.java`, `TemperatureCoefficient.java`

### passive/ Package
- `ResistorSpecs.java`, `CapacitorSpecs.java`, `InductorSpecs.java`, `PassiveComponentSpecs.java`, `PassiveComponentUtils.java`

### semiconductor/ Package
- `DiodeSpecs.java`, `BJTSpecs.java`, `MOSFETSpecs.java`, `OpAmpSpecs.java`, `ICSpecs.java`, `MCUSpecs.java`, `SemiconductorSpecs.java`, `SemiconductorPackage.java`, `SemiconductorTechnology.java`

### power/ Package
- `PowerSupplySpecs.java`, `VoltageRegulatorSpecs.java`, `RegulatorType.java`

There are no `MemorySpecs`, `SensorSpecs`, `ConnectorSpecs`, `LEDSpecs`, `LogicICSpecs` or `BatterySpecs` classes: those families carry their decoded values in the
`Decoded` record of their `*PartNumberDecoder` in `componentsimilaritycalculators/` (see "Reading specs from a part number" below).

## Reading specs from a part number (the rule since 26.12.20)

Spec extraction for similarity lives in the decoders (`CapacitorPartNumberDecoder`, `ResistorValueExtractor`, `DiodePartNumberDecoder`, `TransistorPartNumberDecoder`,
`MosfetPartNumberDecoder`, `VoltageRegulatorPartNumberDecoder`, `OpAmpPartNumberDecoder`, `LogicICPartNumberDecoder`, `LEDPartNumberDecoder`, `SensorPartNumberDecoder`,
`ConnectorPartNumberDecoder`, `MemoryPartNumberDecoder`). The rules:

1. **Read a code only from a manufacturer document** whose URL sits in a comment next to the table; a code that is in no table is not read.
2. **Unknown is empty, never a guess.** Return `Optional.empty()` / `OptionalDouble.empty()` / an `EMPTY` record. Never take the first digits of a part number as a value, never fall back to a default rating.
3. **Units are converted at decode time** to a base unit (ohms, farads, volts, amperes, millimetres) so that comparison needs no string handling.
4. **Do not share a table across vendors** unless a document says the codes mean the same; the same letters mean different things in different families.
5. A decoder is tested with the codes of its table, with neighbours not in the table, and with truncated input.

---

---

## SpecValue<T> Wrapper Pattern

**Purpose:** Type-safe, unit-aware value representation.

**Constructor (NO static factory method):**
```java
// ✅ CORRECT: Use constructor directly
SpecValue<Double> resistance = new SpecValue<>(1000.0, SpecUnit.OHMS);
SpecValue<String> dielectric = new SpecValue<>("X7R", SpecUnit.NONE);

// ❌ WRONG: No factory method exists
// SpecValue<Double> resistance = SpecValue.of(1000.0, SpecUnit.OHMS);  // DOESN'T EXIST!
```

**Implementation:**
```java
public class SpecValue<T> {
    private final T value;
    private final SpecUnit unit;
    private final T minValue;  // Optional range
    private final T maxValue;  // Optional range

    // Constructor
    public SpecValue(T value, SpecUnit unit) {
        this.value = value;
        this.unit = unit;
        this.minValue = null;
        this.maxValue = null;
    }

    // Constructor with range
    public SpecValue(T value, SpecUnit unit, T minValue, T maxValue) {
        this.value = value;
        this.unit = unit;
        this.minValue = minValue;
        this.maxValue = maxValue;
    }

    public T getValue() { return value; }
    public SpecUnit getUnit() { return unit; }
    public T getMinValue() { return minValue; }
    public T getMaxValue() { return maxValue; }
}
```

**Examples:**
```java
// Resistance with tolerance
SpecValue<Double> resistance = new SpecValue<>(10000.0, SpecUnit.OHMS, 9500.0, 10500.0);

// Capacitance
SpecValue<Double> capacitance = new SpecValue<>(100e-9, SpecUnit.FARAD);  // 100nF

// Voltage rating
SpecValue<Double> voltage = new SpecValue<>(50.0, SpecUnit.VOLT);

// Dielectric (no unit)
SpecValue<String> dielectric = new SpecValue<>("X7R", SpecUnit.NONE);
```

---

## Extraction Method Naming

**Convention:** Consistent camelCase method names across all files.

**Patterns:**
```java
// ✅ CORRECT: extractXxx() pattern
public String extractResistance(String mpn);
public String extractCapacitance(String mpn);
public String extractVoltage(String mpn);
public String extractPackage(String mpn);
public String extractTolerance(String mpn);
public String extractDielectric(String mpn);

// ❌ WRONG: Inconsistent naming
public String getResistance(String mpn);       // Don't mix get/extract
public String parseCapacitance(String mpn);   // Don't use parse
public String resistance(String mpn);          // Too terse
```

**Rationale:**
- `extract` implies parsing from MPN string
- `get` implies retrieving existing value
- Consistency aids navigation and maintenance

---

## Unit Awareness

**SpecUnit Enum Values:**
```java
public enum SpecUnit {
    // Electrical
    OHM("Ω"),           // Resistance
    FARAD("F"),         // Capacitance
    HENRY("H"),         // Inductance
    VOLT("V"),          // Voltage
    AMPERE("A"),        // Current
    WATT("W"),          // Power
    HERTZ("Hz"),        // Frequency

    // Dimensionless
    PERCENTAGE("%"),
    NONE("");

    private final String symbol;

    SpecUnit(String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() {
        return symbol;
    }
}
```

**Unit Conversion Patterns:**
```java
// Resistor values: k, M multipliers
"1k"  → 1000.0 Ω
"10k" → 10000.0 Ω
"1M"  → 1000000.0 Ω

// Capacitor values: p, n, u, m multipliers
"10pF" → 10e-12 F
"100nF" → 100e-9 F
"1uF" → 1e-6 F
"10mF" → 10e-3 F

// Voltage: m, k multipliers
"3.3V" → 3.3 V
"5V" → 5.0 V
"400kV" → 400000.0 V
```

---

## Type-Specific Extraction Patterns

### Resistor: Value from MPN Position

**Chip resistors (e.g., Yageo RC0805JR-0710KL):**
```java
public String extractResistance(String mpn) {
    // RC0805JR-0710KL
    // Positions 9-12: "10K" → 10kΩ

    if (mpn.length() < 13) return "";

    String valueCode = mpn.substring(9, 13);  // "10KL"
    // Parse "10K" → 10000Ω
}
```

### Capacitor: Value from Code (104 = 100nF)

**Ceramic capacitors use 3-digit codes:**
```java
public String extractCapacitance(String mpn) {
    // GRM188R71H104KA01D
    // "104" in MPN → 10 × 10^4 pF = 100,000pF = 100nF

    Pattern codePattern = Pattern.compile("(\\d{3})");
    Matcher matcher = codePattern.matcher(mpn);
    if (matcher.find()) {
        String code = matcher.group(1);
        int digit1 = code.charAt(0) - '0';
        int digit2 = code.charAt(1) - '0';
        int multiplier = code.charAt(2) - '0';

        double picofarads = (digit1 * 10 + digit2) * Math.pow(10, multiplier);
        return picofarads + "pF";
    }
}
```

**Examples:**
- 104 → 10 × 10^4 pF = 100nF
- 105 → 10 × 10^5 pF = 1µF
- 106 → 10 × 10^6 pF = 10µF

### MOSFET: Voltage/Current from Suffix

**Infineon IRFxxx series:**
```java
public String extractVoltage(String mpn) {
    // IRF530 → 100V
    // IRF540 → 100V
    // IRFZ44 → 55V

    // Known mappings for Infineon MOSFETs
    if (mpn.startsWith("IRF530")) return "100V";
    if (mpn.startsWith("IRF540")) return "100V";
    if (mpn.startsWith("IRFZ44")) return "55V";

    // Or parse from datasheet mapping table
}
```

---

## Null Handling Strategies

### Return null vs empty string vs Optional

**Pattern 1: Return empty string (most common)**
```java
public String extractPackage(String mpn) {
    if (mpn == null || mpn.isEmpty()) {
        return "";  // Empty string indicates "not found"
    }

    // Extraction logic...
    if (packageNotFound) {
        return "";
    }

    return packageCode;
}
```

**Pattern 2: Return null (for numeric values)**
```java
public Double extractCapacitance(String mpn) {
    if (mpn == null) {
        return null;  // null indicates "not found"
    }

    // Extraction logic...
    if (cannotParse) {
        return null;
    }

    return capacitanceValue;
}
```

**Pattern 3: Return Optional (modern approach)**
```java
public Optional<String> extractDielectric(String mpn) {
    if (mpn == null) {
        return Optional.empty();
    }

    // Extraction logic...
    if (dielectricNotFound) {
        return Optional.empty();
    }

    return Optional.of(dielectricType);
}
```

**Recommendation (current):** new decoders return `Optional` / `OptionalDouble` or a record whose fields are empty when unknown. The empty-string and null patterns exist in older extraction helpers; do not copy them into a decoder, and never replace "unknown" with a default value.

### Validation Before Extraction

```java
public String extractResistance(String mpn) {
    // ✅ CORRECT: Validate first
    if (mpn == null || mpn.isEmpty()) {
        return "";
    }

    if (mpn.length() < MINIMUM_LENGTH) {
        return "";  // MPN too short to contain resistance code
    }

    // Now safe to extract
    String valueCode = mpn.substring(startIndex, endIndex);
}
```

---

## Integration with Similarity Calculators

Calculators turn decoded values into `SpecValue`s and let `GatedSpecScore` compare them; an empty value is passed as `null`, which counts as a mismatch:

```java
OptionalDouble ohms1 = ResistorValueExtractor.ohms(mpn1), ohms2 = ResistorValueExtractor.ohms(mpn2);
score.add(metadata.getSpecConfig("resistance"),
        ohms1.isPresent() && ohms2.isPresent() ? new SpecValue<>(ohms1.getAsDouble(), SpecUnit.OHMS) : null,
        ohms1.isPresent() && ohms2.isPresent() ? new SpecValue<>(ohms2.getAsDouble(), SpecUnit.OHMS) : null);
```

The first argument is the original part, the second the replacement; the tolerance rule decides direction (see `/similarity`).

---

## Learnings & Quirks

### No SpecValue Factory Method
Use `new SpecValue<>(value, unit)` constructor, not a factory method (doesn't exist).

### camelCase Naming is Mandatory
All extraction methods use extractXxx() pattern. Don't mix with getXxx() or parseXxx().

### Null Handling Varies by Type
- String returns: empty string ""
- Numeric returns: null
- Modern APIs: Optional<T>

### Units Matter for Comparison
10kΩ and 10000Ω are the same value but different strings. Always convert to base unit (Ω) before comparison.

### Manufacturer-Specific Extraction
Each manufacturer has unique MPN encoding. Resistor extraction for Yageo differs from Vishay, KOA, etc.

---

## See Also

- `/similarity-metadata` - How specs are used in metadata-driven similarity
- `/metadata-driven-similarity-conversion` - Converting calculators to use spec extraction
- Spec model classes in `lib/specs/` (base/, passive/, semiconductor/, power/) and the `*PartNumberDecoder` classes
- `SpecValue.java` - Type-safe wrapper implementation
- `SpecUnit.java` - Measurement units enum
