![GitHub tag (latest SemVer)](https://img.shields.io/github/v/tag/Cantara/lib-electronic-components) ![Build Status](https://jenkins.cantara.no/buildStatus/icon?job=/Cantara%20lib-electronic-components) ![GitHub commit activity](https://img.shields.io/github/commit-activity/y/Cantara/lib-electronic-components)   [![Project Status: Active – The project has reached a stable, usable state and is being actively developed.](http://www.repostatus.org/badges/latest/active.svg)](http://www.repostatus.org/#active) 
[![Known Vulnerabilities](https://snyk.io/test/github/Cantara/lib-electronic-components/badge.svg)](https://snyk.io/test/github/Cantara/lib-electronic-components)


# lib-electronic-components

Java library for working with electronic component part numbers (MPNs): normalisation, manufacturer and type detection,
similarity scoring between two part numbers, pin-compatibility classification, a pure netlist check, and a small BOM model.

Current release: **26.12.20** (calendar versioning, published to the Cantara Maven repository). Changes are in
[CHANGELOG.md](CHANGELOG.md) and [RELEASE-NOTES-26.12.20.md](RELEASE-NOTES-26.12.20.md).

## Features

- **Type detection**: `ComponentTypeDetector` and `MPNUtils.getComponentType` classify a part number; for the families in
  `PartFamilyTypes` the rule cites its numbering document and is read before the manufacturer handlers.
- **Similarity scoring**: `MPNUtils.calculateSimilarity(a, b)` returns 0.0 to 1.0, from document-sourced decoders for
  several families (see "Documented-spec scoring" below).
- **Normalisation and manufacturer detection**: `MPNUtils.normalize`, `getManufacturer`, `isEquivalentMPN`; 137 handler
  classes are loaded by `ManufacturerHandlerFactory`.
- **Pin compatibility**: `PinCompatibility.classify` (class A to D or UNKNOWN) from document-backed pin signatures
  ([PIN-COMPAT.md](PIN-COMPAT.md)).
- **Netlist check**: package `netcheck` (`NetlistCheck`), a pure check of a substitute against the pads and nets of one
  designator.
- **BOM model**: `BOMEntry`, `PCBABOM`, `MechanicalBOM`, `PlannedProductionBatch`.

### Installation

Add the following dependency to your `pom.xml` (Java library, Maven coordinates as in this repository's `pom.xml`):

```xml
<dependency>
    <groupId>no.cantara.electronics</groupId>
    <artifactId>lib-electronics-components</artifactId>
    <version>26.12.20</version>
</dependency>
```

The artifacts are published to the Cantara repository, which the pom lists for both releases and snapshots. Add it to
your build if it is not already configured:

```xml
<repositories>
    <repository>
        <id>cantara-releases</id>
        <url>https://mvnrepo.cantara.no/content/repositories/releases/</url>
    </repository>
</repositories>
```

### Documented-spec scoring (what it does, and how far to trust it)

For voltage regulators, op-amps, logic ICs, LEDs, sensors and connectors, and for the resistor and capacitor vendor
families with a numbering document, the part number is read by a decoder whose Javadoc cites the manufacturer document
(ordering table, numbering scheme or datasheet) for each rule. The calculators then use the gated scoring of
`GatedSpecScore`:

- A spec that cannot be read from a document is a mismatch, not a guess. A part from a vendor no decoder reads scores 0.0
  against any other part, even a sensible alternative.
- Some rules are directional: a replacement must be equal or tighter (tolerance), have an equal or higher voltage rating,
  or guarantee at least the original's intensity bin or CRI. `1N4001` to `1N4007` scores 0.986; the reverse scores 0.0.
- Packaging-only suffixes (tape and reel, lead finish) are dropped per vendor where a cited ordering document says so
  (`PackagingRules`), so `TL072CPS` and `TL072CPSR` score 1.0.
- Type detection has one rule per family with its document URL (`PartFamilyTypes`).
- `PinCompatibility` and `netcheck` answer UNKNOWN, never "compatible", when a signature is missing.

**How the scores are evaluated.** The repository carries its own truth set (`src/test/resources/truth/`): part pairs
labelled equivalent or not equivalent, each row with a source document, split into a development part and a held-out part
by source document, plus a golden-master test that pins what the library answers. Numbers for the 26.12.20 release are in
[CHANGELOG.md](CHANGELOG.md), measured at threshold 0.75 on the hard rows of that set (development / held-out): false
equivalences 151/1,988 and 48/865, recall 594/794 and 173/338. They are measurements on the repository's own set, not on
real BOMs, and the held-out part is not an independent test. After the review fixes (#217 to #221) and the move of the
93 shared-document rows from the held-out to the development set (see `src/test/resources/truth/README.md`), the same
measurement gives 159/1,994 and 53/859 false equivalences and 600/794 and 175/338 recall (development / held-out); these
are not comparable one to one with the 26.12.20 figures because both sets changed. Confirmed limits (counts re-run on the 26.12.20 tree; details
in the CHANGELOG, "Corrections"):
- Held-out contamination: 332 of the 1,203 hard held-out rows cite a document that `src/main` also cites. Recall on those
  rows is 94/114; on the other 224 held-out equivalents it is 79/224 (35%). Read the 35%, not the pooled 173/338, as the
  generalisation figure.
- Recall measures recognition of packaging and finish suffixes. About 93% of the hard EQUIVALENT rows are packaging-only
  (keyword count over the reason column: 752/794 development, 327/338 held-out). Cross-vendor recall is 17/116 development
  and 9/64 held-out.
- False equivalences exist only at a cut of 0.75 or above: scores are held at 0.74 by construction. At 0.70 the counts are
  528/1,988 (development) and 170/865 (held-out), against 151/1,988 and 48/865 at 0.75.
- Labels are symmetric but scoring is one-way: 219 of 3,389 development and 52 of 1,481 held-out pairs score differently
  in the two orders, so a false-equivalence count depends on the order a row was written in.
- Held-out is not outside the development loop: 63 hard held-out pairs have committed golden-master scores.
- Third-party mirrors (distributor, university and hobby-shop hosts) supply 472 of the 1,203 hard held-out rows (39%) and
  about 30% of the hard development rows (hand-classified hosts).
- The pin-compatibility agreement figure (141 of 164 rows) is an in-sample fit: the signatures were built from the same
  documents the labels come from. It is not an accuracy estimate for other parts.
- For sensors and connectors the held-out documents also fed the decoder tables.

**Known limits.**
- Held-out recall is 173/338 pooled and 79/224 on documents `src/main` does not cite. Pairs that are valid alternatives but are
  not decoded score 0.0.
- Most vendors are not decoded. Molex and Amphenol connectors decode nothing; held-out LED recall is 0/29.
- Many source datasheets were read from third-party mirrors (see above); treat the cited URLs as evidence to re-check.
- Ratings are mostly not modelled: a pin-compatibility class A means the pins match, not that the parts are electrically
  equivalent.
- Scores and detected types changed for several families in 26.12.20 and three public signatures were removed (see the
  CHANGELOG, "API check" and "Migration"); re-run tests that pin an old score or type.

## Using the Electronics BOM System

### Core Classes
#### BOMEntry
Basic building block for components:
```java
// Creating a basic component
BOMEntry entry = new BOMEntry();
entry.setMpn("LTC7132");  // Manufacturer Part Number
entry.setDescription("Power Distribution Controller");
entry.addSpec("power_type", "Marine grade");
entry.addSpec("redundant_power", "yes");
```

#### PCBABOM & MechanicalBOM
Assemblies for electronic and mechanical components:
```java
// Creating a PCBA assembly
List<BOMEntry> pcbaEntries = new ArrayList<>();
// ... add entries ...
PCBABOM pcba = new PCBABOM("PWR-MAIN-01", "Power Management Board", "R1.0", pcbaEntries);

// Creating a mechanical assembly
List<BOMEntry> mechEntries = new ArrayList<>();
// ... add entries ...
MechanicalBOM mech = new MechanicalBOM();
mech.setBomEntries(mechEntries);
mech.setProductionNo("PWR-MECH-01");
```

#### PlannedProductionBatch
Container for complete systems:
```java
// Creating a production batch
PlannedProductionBatch batch = new PlannedProductionBatch(
    "BATCH-2024-001",  // Batch ID
    "SUBMARINE-V1",    // Product ID
    "R1.0",           // Revision
    1                 // Quantity
);

// Adding assemblies
batch.addPCBA(powerBoard);
batch.addMechanical(powerMechanicals);
```

#### Example: Complete System Creation
See full example as JUnit test
```java
// Create entries with required specs
BOMEntry powerIC = new BOMEntry()
    .setMpn("BQ40Z80RSMR")
    .setDescription("Battery Management IC")
    .addSpec("power_type", "Marine grade")
    .addSpec("redundant_power", "yes")
    .addSpec("waterproof", "yes")
    .addSpec("protection_rating", "IP68");

// Create PCBA with entries
List<BOMEntry> entries = new ArrayList<>();
entries.add(powerIC);
PCBABOM powerBoard = new PCBABOM("PWR-01", "Power Board", "R1.0", entries);

// Create production batch
PlannedProductionBatch batch = new PlannedProductionBatch(
    "BATCH-2024-001",
    "SUBMARINE-V1",
    "R1.0",
    1
);
batch.addPCBA(powerBoard);
```


### MPNUtils
MPNUtils is a utility class for handling Manufacturer Part Numbers (MPNs) in electronic component management. It provides functionality for normalization, type detection, similarity comparison, and manufacturer identification.

#### Key Features
- MPN normalization
- Component type detection
- Similarity calculation between MPNs
- Manufacturer detection
- MOSFET and IC type validation

#### Usage Examples
```java
// Normalize MPNs by removing special characters and converting to uppercase
String normalized1 = MPNUtils.normalize("LM358-N");     // Returns "LM358N"
String normalized2 = MPNUtils.normalize("2N2222A/TO");  // Returns "2N2222ATO"
String normalized3 = MPNUtils.normalize("GRM188R71H104KA93D"); // Returns "GRM188R71H104KA93D"

// Check if an MPN matches a specific component type
boolean isOpAmp = MPNUtils.matchesType("LM358N", ComponentType.OPAMP);  // true
boolean isResistor = MPNUtils.matchesType("RC0603FR-0710KL", ComponentType.RESISTOR);  // true
boolean isMosfet = MPNUtils.matchesType("IRF530N", ComponentType.MOSFET);  // true

// Compare similar components
double similarity;
// Op-amps: the same device in tube and tape and reel (TI orderable table)
similarity = MPNUtils.calculateSimilarity("TL072CPS", "TL072CPSR");  // 1.0 (dual against quad is 0.0)

// MOSFETs
similarity = MPNUtils.calculateSimilarity("IRF530", "IRF530N");  // 0.984 (same family)

// Resistors
similarity = MPNUtils.calculateSimilarity(
    "CRCW060310K0FKEA",  // Vishay 10kΩ 0603
            "RC0603FR-0710KL"    // Yageo 10kΩ 0603
);  // 1.0 (equivalent parts)
similarity = MPNUtils.calculateSimilarity("RC0603FR-071KL", "RC0603FR-0747KL");  // 0.0 (1 kΩ vs 47 kΩ)

// Capacitors
similarity = MPNUtils.calculateSimilarity(
    "GRM188R71H104KA93D",  // Murata 100 nF 50 V X7R 0603
    "C0603C104K5RACTU"     // KEMET 100 nF 50 V X7R 0603
);  // 1.0 (equivalent parts)
similarity = MPNUtils.calculateSimilarity("GRM188R71H104KA93D", "GRM188R71H105KA12D");  // 0.0 (100 nF vs 1 µF)

// Identify manufacturer from MPN
ComponentManufacturer mfr1 = MPNUtils.getManufacturer("STM32F103C8T6");  // STMicroelectronics
ComponentManufacturer mfr2 = MPNUtils.getManufacturer("ATMEGA328P-PU");  // Atmel
// Numbers that several makers sell name no maker: MPNUtils.getManufacturer("1N4148") is UNKNOWN
ComponentManufacturer mfr3 = MPNUtils.getManufacturer("GRM188R71H104KA93D");  // Murata

// Check if MPN is from specific manufacturer
boolean isSTMicro = MPNUtils.isFromManufacturer("STM32F103", ComponentManufacturer.ST);  // true
boolean isTI = MPNUtils.isFromManufacturer("LM358", ComponentManufacturer.TI);  // true

// Compare MPNs
boolean same = MPNUtils.isEquivalentMPN("MAX3483EESA+", "MAX3483EESA");  // true

// MOSFET validation
boolean isMosfet1 = MPNUtils.isMosfet("IRF530N");  // true
boolean isMosfet2 = MPNUtils.isMosfet("2N2222");   // false

// Analog IC detection
boolean isAnalog1 = MPNUtils.isAnalogIC("LM358");   // true (op-amp)
boolean isAnalog2 = MPNUtils.isAnalogIC("74HC00");  // false (digital IC)

// Digital IC detection
boolean isDigital1 = MPNUtils.isDigitalIC("74LS00");  // true
boolean isDigital2 = MPNUtils.isDigitalIC("LM317");   // false
```

### Similarity System

#### Metadata-Driven Architecture (January 2026)

The similarity system uses a **metadata-driven architecture** with configurable, type-specific rules. Several calculator classes use this approach (the list below is historical and incomplete: it predates the documented-spec scoring, and the voltage regulator, op-amp, logic IC, LED, sensor and connector calculators now use `GatedSpecScore`, see above; CLAUDE.md has the current calculator table):

**Converted Calculators:**
- ✅ **ResistorSimilarityCalculator** (pre-existing) - Resistance value, package, tolerance comparison
- ✅ **CapacitorSimilarityCalculator** (pre-existing) - Capacitance value, voltage rating, dielectric type, package
- ✅ **TransistorSimilarityCalculator** (pre-existing) - Polarity (NPN/PNP), voltage/current ratings, hFE, package
- ✅ **DiodeSimilarityCalculator** (pre-existing) - Diode type, voltage/current ratings, package
- ✅ **MosfetSimilarityCalculator** (pre-existing) - Channel (N/P), voltage/current ratings, RdsOn, package
- ✅ **VoltageRegulatorSimilarityCalculator** (pre-existing) - Regulator type, output voltage, polarity, current rating
- ✅ **OpAmpSimilarityCalculator** (PR #116) - Configuration, family, package comparison
- ✅ **MemorySimilarityCalculator** (PR #117) - Memory type, capacity, interface, package
- ✅ **LEDSimilarityCalculator** (PR #118, S17) - Colour family, package, viewing angle, minimum intensity, read from cited datasheets
- ✅ **ConnectorSimilarityCalculator** (S19) - Pitch, pin count, rows, gender, mounting, orientation, plating, read from cited documents
- ✅ **LogicICSimilarityCalculator** (PR #119) - Function, series, technology, package
- ✅ **SensorSimilarityCalculator** (PR #120, S18) - Measured quantity, interface, package, accuracy grade, supply range, read from cited ordering tables
- ✅ **MCUSimilarityCalculator** (PR #123) - Family, series, features weighted comparison
- ✅ **MicrocontrollerSimilarityCalculator** (PR #123) - Manufacturer registry with metadata weights

**Core Components:**
- **ComponentTypeMetadata**: Defines critical specs, importance levels, and tolerance rules per component type
- **SpecImportance**: 5 levels (CRITICAL, HIGH, MEDIUM, LOW, OPTIONAL) with base weights
- **ToleranceRule**: 5 comparison strategies (ExactMatch, Percentage, MinRequired, MaxAllowed, Range)
- **SimilarityProfile**: 5 context-aware profiles (DESIGN_PHASE, REPLACEMENT, COST_OPTIMIZATION, PERFORMANCE_UPGRADE, EMERGENCY_SOURCING)
- **Pre-registered types**: RESISTOR, CAPACITOR, MOSFET, TRANSISTOR, DIODE, OPAMP, MICROCONTROLLER, MEMORY, LED, CONNECTOR, VOLTAGE_REGULATOR, LOGIC_IC, SENSOR (13 types)

```java
// Get metadata for a component type
ComponentTypeMetadataRegistry registry = ComponentTypeMetadataRegistry.getInstance();
Optional<ComponentTypeMetadata> metadata = registry.getMetadata(ComponentType.RESISTOR);

// Check if spec is critical
boolean critical = metadata.get().isCritical("resistance"); // true

// Use context-aware profiles
SimilarityProfile profile = SimilarityProfile.REPLACEMENT;
boolean passes = profile.meetsThreshold(0.78); // threshold: 0.75

// Converted calculators use weighted scoring
// similarity = totalScore / maxPossibleScore
// where totalScore = Σ(specScore × effectiveWeight)
```

**Key Benefits:**
- Short-circuit checks for critical mismatches (e.g., dual vs quad op-amps)
- Configurable importance weights per spec
- Context-aware thresholds for different use cases
- Better documentation of comparison logic

#### Similarity Calculators

The library includes 17 similarity calculator classes. MPNUtils.calculateSimilarity uses these 13:

| Calculator | Component Type | Key Matching Criteria |
|------------|---------------|----------------------|
| ResistorSimilarityCalculator | Resistors | Value, package (0603, 0805), tolerance |
| CapacitorSimilarityCalculator | Capacitors | Capacitance (104=100nF), voltage, dielectric (X7R) |
| TransistorSimilarityCalculator | BJT Transistors | Polarity (NPN/PNP), equivalent groups (2N2222≈PN2222) |
| DiodeSimilarityCalculator | Diodes | Type (signal/rectifier/zener), voltage, equivalents (1N4148≈1N914) |
| MosfetSimilarityCalculator | MOSFETs | Channel type (N/P), voltage/current ratings, IRF families |
| OpAmpSimilarityCalculator | Op-Amps | Channel count (single/dual/quad), input stage, supply range, temperature grade, package; decoded from TI, onsemi and Microchip documents |
| MicrocontrollerSimilarityCalculator | Microcontrollers | Series, package |
| MemorySimilarityCalculator | Memory ICs | Interface (I2C/SPI), density, package |
| SensorSimilarityCalculator | Sensors | Measured quantity, interface, package (gated); accuracy, supply, range (directional) |
| LEDSimilarityCalculator | LEDs | Colour family, package, viewing angle, intensity bin (directional) |
| ConnectorSimilarityCalculator | Connectors | Pitch, pin count, rows, gender, mounting type (gated); orientation, plating |
| VoltageRegulatorSimilarityCalculator | Regulators | Fixed (78xx) vs adjustable (LM317), voltage |
| LogicICSimilarityCalculator | Logic ICs | Function (NAND/NOR), technology (LS/HC/HCT) |

#### Similarity Thresholds

```java
// Illustrative bands only: these constants are private to MCUSimilarityCalculator, not a library-wide API.
HIGH_SIMILARITY = 0.9;    // Equivalent/interchangeable parts
MEDIUM_SIMILARITY = 0.7;  // Same family
LOW_SIMILARITY = 0.3;     // Same type, different specs
```

Do not read 0.7 as "compatible": the gated calculators hold a same-family, not-drop-in pair at 0.74 (just under 0.75), so a cut
at 0.70 accepts those pairs (see the evaluation limits above).

#### Usage Examples

```java
// Cross-manufacturer transistor equivalents
double sim = MPNUtils.calculateSimilarity("2N2222A", "PN2222A");  // 0.74 (different or missing gain groups are held at 0.74)

// Op-amp, same device, E4 lead-finish variant listed in the TI orderable table
sim = MPNUtils.calculateSimilarity("TL071CP", "TL071CPE4");  // 1.0

// Rectifier diode, higher voltage rating in the same series and package
sim = MPNUtils.calculateSimilarity("1N4001", "1N4007");  // 0.986 (50 V replaced by 1000 V; the reverse is 0.0)

// Logic IC - same function, different technology (technology is held)
sim = MPNUtils.calculateSimilarity("74LS00", "74HC00"); // 0.74

// MCU - same family, different series
sim = MPNUtils.calculateSimilarity("STM32F103C8T6", "STM32F407VGT6"); // 0.77
```

### ComponentType
```java
ComponentType type = ComponentType.MOSFET_INFINEON;
ComponentType base = type.getBaseType();   // MOSFET
boolean passive = type.isPassive();
boolean semi = type.isSemiconductor();
```
### ComponentTypeDetector
```java
ComponentType type = ComponentTypeDetector.determineComponentType("ADXL345");  // ACCELEROMETER_AD
```





## Pin compatibility

`PinCompatibility.classify(mpnA, mpnB)` says how an alternative differs at the PCB (same footprint and pinout, same footprint with
another pinout, new footprint with the same pin functions, similar only) for the families that have a document-backed pin
signature, and answers `UNKNOWN` for the rest. See [PIN-COMPAT.md](PIN-COMPAT.md).

## Manufacturer Coverage

The library has **137 handler classes** (as loaded by `ManufacturerHandlerFactory`); the table below lists the manufacturers they cover, and a handler recognising a part number is not the same as a decoder that reads its specs (see the limits above) for MPN parsing, type detection, and component matching:

| Category | Manufacturers |
|----------|---------------|
| **MCUs & Processors** | TI, ST, Microchip, Atmel, NXP, Renesas, Silicon Labs, Espressif, Nordic, Cypress, Infineon, Nuvoton, Holtek, WCH, Artery |
| **Analog & Power** | Analog Devices, Maxim, ON Semi, Toshiba, ROHM, Richtek, Silergy, Torex, ABLIC, SGMicro, 3PEAK, MPS, Vicor, Power Integrations |
| **Discrete Semiconductors** | Vishay, Nexperia, Alpha & Omega, Fairchild, Good-Ark, Yangjie, Panjit |
| **Memory** | Micron, Winbond, ISSI, Macronix, GigaDevice, Alliance Memory, Puya, XMC, ESMT |
| **Passives** | Murata, KEMET, Samsung, TDK, Panasonic, AVX, Vishay, Yageo, Bourns, Lelon, Rubycon, Elna, Nippon Chemi-Con, Viking Tech |
| **Inductors** | Coilcraft, Sumida, Pulse Electronics, Sunlord, Chilisin, Cyntec |
| **Connectors** | TE, Amphenol, Wurth, Molex, Hirose, JST, Jinling, Phoenix Contact, Harting, Samtec, Mill-Max, Sullins |
| **RF & Wireless** | Qorvo, Skyworks, Nordic, Qualcomm, Semtech, Airoha, Beken, Telink |
| **Sensors** | Bosch, InvenSense, Melexis, Sensirion, Honeywell, ams-OSRAM |
| **Audio** | Cirrus Logic, Realtek, ESS Technology, C-Media |
| **Interface ICs** | FTDI, Genesys Logic, ASMedia, Prolific, JMicron, VIA Labs |
| **Display/LED Drivers** | Macroblock, Chipone, Sitronix, Raydium, Novatek |
| **Crystals & Timing** | Epson, NDK, Abracon, IQD, SiTime, TXC, Kyocera, KDS |
| **LEDs** | Cree, OSRAM, Lumileds, Kingbright, Seoul Semi, Everlight |
| **Motor Control** | Trinamic |
| **Optocouplers** | Isocom, Cosmo Electronics |
| **Circuit Protection** | Littelfuse, ProTek Devices |

Each handler provides:
- MPN pattern matching and validation
- Package code extraction
- Series identification
- Replacement/equivalent detection

As the market changes daily, this will never be 100% - but we believe that it
should bring value to systems dealing with electronic components.

