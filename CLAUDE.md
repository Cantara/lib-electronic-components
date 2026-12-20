# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

Agent navigation: `knowledge.yaml` (KCP manifest) lists where each question is answered.

## How scoring works now (read this first)

`MPNUtils.calculateSimilarity(a, b)` answers "how good a replacement is `b` for `a`", from the part numbers alone. Since
release 26.12.20 (details and behaviour changes: `CHANGELOG.md`) the rules below hold for the decoded families. Evidence for
any accuracy claim is the repository's own truth set, not real BOMs; never quote a score or recall figure that you did not
measure or that is not in `CHANGELOG.md`.

### Rules

1. **Decode only from a published document.** A decoder (`*PartNumberDecoder`, `ResistorValueExtractor`) reads a part number
   only where a manufacturer's numbering or ordering document says what the code means. The URL of that document is in a
   comment next to each table. A code not in a table is not read.
2. **Unknown is empty, never a guess.** An undecodable part gives empty fields. No default ratings, no "probably 50 V", no value
   taken from the first digits found.
3. **An unreadable spec is a mismatch.** In `GatedSpecScore` a spec that cannot be read from either part scores 0 for that spec.
4. **A mismatch on a critical spec gives 0.0.** `SpecImportance.isMandatory()` (CRITICAL) mismatch: the whole score is 0.0.
   A mismatch on a HIGH spec, or a call to `holdBelowMinimumIf(true)`, holds the score just below the profile minimum
   (0.74 for the REPLACEMENT profile, minimum 0.75). Otherwise the score is the weighted average of the spec scores.
5. **Directional: the first argument is the original, the second the replacement.** A tighter tolerance, a higher voltage or
   current rating, a brighter LED bin, a supply range that covers the original's are accepted; the reverse is not
   (`CRCW060310K0JNEA` to `CRCW060310K0FKEA` 0.99, the reverse 0.0; `BD135` to `BD139` 0.986, `BD139` to `BD135` 0.0).
6. **Same text is the same part (1.0)**, `GatedSpecScore.sameText`, also for parts the library cannot decode. Two parts that
   differ only in a packaging suffix that a cited ordering table lists are also one device (`PackagingSuffix.base`; the
   `MPNUtils.calculateSimilarity` shortcut runs before type detection). A suffix that is in no table stays part of the part number.
7. **Nothing decodes: `UndecodedPartScore`.** A string similarity capped at 0.4, and 0.0 when the two parts are detected as
   different component families. It never says "equivalent". When only one of two parts decodes, the other has unreadable
   specs: 0.0.
8. **No equivalence tables.** The old hard-coded groups (2N2222 = PN2222, LM358 = MC1458 = TL072, 78xx of any voltage) are gone.
   Two different devices score as replacements only through documented ratings. `LM358` to `MC1458` is 0.0, `LM7805` to
   `LM7812` 0.0, `74HC00` to `74LS00` 0.74 (technology differs), `BME280` to `BMP280` 0.0.

### Order of type detection (`ComponentTypeDetector.determineComponentType`)

1. Special cases `78xx/79xx` (with optional `LM`/`MC` prefix) and `LM317` give `VOLTAGE_REGULATOR_LINEAR_TI`.
2. `PartFamilyTypes.ruleFor(mpn)`: one rule per family, each with the URL of the document it was read from, read **before**
   the manufacturer handlers because the manufacturer lookup is a guess from the prefix. A claimed family answers its rule's
   type, also when that type is `null` (no suitable `ComponentType` exists: LM2903, LM386, LM3914 stay untyped, never guessed).
3. Other `74...` parts give `IC`.
4. The manufacturer's handler: `LM358` as op-amp, then all matching types, chosen by specificity and `TypeTieBreak`.

`MPNUtils.getComponentType` consults `PartFamilyTypes` first, then the handlers. `TIHandler.matches` reads the table too, so the
broad TI fallback op-amp pattern does not claim a regulator. No two `PartFamilyTypes` rules may claim the same part number
(`PartFamilyTypesTest`).

### Where calculators are chosen

`MPNUtils.calculateSimilarity`: null gives 0.0, same text 1.0, same documented packaging base 1.0, then both types are
detected (either `null` gives 0.0) and the first calculator in the `MPNUtils.calculators` list for which `isApplicable` holds
for either type answers, even with 0.0. List order: voltage regulator, LED, op-amp, logic IC, memory, diode, sensor, MOSFET,
transistor, microcontroller, resistor, capacitor, connector. No match: `calculateDefaultSimilarity` (a coarse base-type and
manufacturer score). All of the first twelve except microcontroller use `GatedSpecScore`.

### Adding or extending a family (checklist)

1. **Read the document.** Fetch the manufacturer's numbering or ordering document. Do not work from memory or a mirror if the
   manufacturer's own copy can be read; if a mirror is the only copy, say so in the PR.
2. **Decoder** (`componentsimilaritycalculators/*PartNumberDecoder`): tables with the document URL in a comment beside each;
   anything not in a table returns empty. Packaging, reel and finish codes go into `PackagingSuffix` / `PackagingRules` only when
   the ordering table says they do not change the device.
3. **Calculator**: score through `GatedSpecScore`, say which specs are CRITICAL/HIGH, which are directional, and use
   `UndecodedPartScore` when nothing decodes. First argument original, second replacement. Add the calculator to the list in
   `MPNUtils` only if it is new, and mind the order.
4. **Type rule**: add one rule to `PartFamilyTypes` with its document URL (family name followed by a non-digit, or a prefix and
   family letters for logic). `PartFamilyTypesTest` fails when two rules overlap.
5. **Truth rows**: append rows to `src/test/resources/truth/dev-<type>.tsv` **and** `heldout-<type>.tsv`. The split is by source
   document: a document feeds one set only (`TruthSetTest` fails if a URL is on both sides). Columns: type, mpnA, mpnB, label,
   source-URL, reason. See `src/test/resources/truth/README.md`.
6. **Golden master**: extend the tables in `src/test/resources/golden/make-pairs.py` (and merge new part numbers into
   `corpus-mpns.txt` only if the script says so), then from `src/test/resources/golden/` run `python3 make-pairs.py > corpus-pairs.txt`,
   then `GOLDEN_UPDATE=1 mvn test -Dtest=GoldenMasterTest`. Read the diff; every changed row needs a cause in the PR text.
7. **Truth baseline**: `TRUTH_UPDATE=1 mvn test -Dtest='TruthSetTest,CoverageReportTest'` and commit `baseline-report.md` and
   `baseline-coverage.md`.
8. **Tests, CHANGELOG, skill**: decoder test, calculator test, hostile pairs (same prefix, other device), the skill of the
   family, and a `CHANGELOG.md` entry that names every behaviour change.

### Truth-set discipline

- Every label comes from a document someone read, never from running this library or reading its decoders.
- **Never tune a label to the model.** If the library and a row disagree, check the row against its document first; fix the row
  only by naming the document that shows it was wrong.
- The held-out files (`heldout-*.tsv`) are not read for calculator work. The held-out report is written to
  `target/truth-heldout-report.md` only: it is not printed and has no committed baseline, and must not be committed.
- Labels are symmetric (`EQUIVALENT` / `NOT_EQUIVALENT`) while scoring is directional. A one-way-valid replacement (a tighter
  tolerance, a higher voltage) therefore counts as a false equivalence in the report when it is listed in the valid direction.
  Put the looser part second when you add a tolerance row.
- Report counts, not just fractions, and say which set (development or held-out) a number is from.

### Pin compatibility (separate from the score)

`PinSignatures.lookup(mpn)` gives the pin function of each pin as a document states it; `PinCompatibility.classify(a, b)`
returns class A to D or UNKNOWN plus the list of differences; `netcheck.NetlistCheck` checks a substitute against the pads and
nets of one designator and answers UNKNOWN, never COMPATIBLE, when data is missing. None of them changes a similarity score.
See `PIN-COMPAT.md`.

---

## Build Commands

```bash
# Build the project
mvn clean install

# Run all tests
mvn test

# Run a single test class
mvn test -Dtest=MPNUtilsTest

# Run a single test method
mvn test -Dtest=MPNUtilsTest#testNormalize

# Skip tests during build
mvn install -DskipTests

# Package without running tests
mvn package -DskipTests
```

## Testing: golden master

`GoldenMasterTest` compares current behaviour over a committed corpus with `src/test/resources/golden/baseline`.
A refactor PR must show zero diff; a behaviour change must explain every changed row and update the baseline in
the same PR (`GOLDEN_UPDATE=1 mvn test -Dtest=GoldenMasterTest`; pairs are regenerated first with `python3 make-pairs.py > corpus-pairs.txt`, run from `src/test/resources/golden/`). Details: `src/test/resources/golden/README.md`.

## Testing: truth set

`TruthSetTest` measures `MPNUtils.calculateSimilarity` against labelled pairs whose labels come from documents (`src/test/resources/truth/`, development rows `truth-pairs.tsv` + `dev-*.tsv`, held-out rows `heldout-*.tsv`). It is a measurement, not a gate. Commit the new reports with `TRUTH_UPDATE=1 mvn test -Dtest='TruthSetTest,CoverageReportTest'`. Rules: see "Truth-set discipline" above and `src/test/resources/truth/README.md`.
Handler tests that pin today's behaviour, including known defects, are listed in HISTORY.md (December 2026); `ManufacturerHandlerWiringTest` fails when a handler class is neither wired to the enum nor in its allow-list.

## Git Workflow

**Always use Pull Requests** - never commit directly to main.

**🚨 CRITICAL: Update documentation BEFORE committing!**

```bash
# 0. Update documentation FIRST (use checklist)
# Run: /documentation-maintenance
# - Update relevant skill files with learnings
# - Add examples for new patterns
# - Update CLAUDE.md for cross-cutting changes
# - Update HISTORY.md for significant features

# 1. Create feature branch
git checkout -b feature/short-description

# 2. Make changes and commit
git add <files>
git commit -m "feat: description"

# 3. Push and create PR
git push -u origin feature/short-description
gh pr create --title "feat: description" --body "## Summary\n..."
```

## Cost-Effective Task Delegation

**IMPORTANT:** Use the Task tool with cheaper models (Haiku) for straightforward work to minimize costs and reserve Sonnet for complex reasoning.

### When to Delegate to Haiku

**Always delegate to Haiku for:**
- Test fixes (updating assertions, adding test cases)
- Simple refactoring (renaming, extracting methods)
- Documentation updates (README, CLAUDE.md, skills)
- Straightforward bug fixes with clear root cause
- Adding logging or error messages
- Code formatting and style fixes
- Simple pattern application (e.g., converting getSupportedTypes() from HashSet to Set.of())

**Example delegation:**
```javascript
Task(
  subagent_type="general-purpose",
  model="haiku",
  prompt="Fix the 2 failing tests in ResistorSimilarityCalculatorTest.java.
  Update assertions to use >= HIGH_SIMILARITY (0.9) instead of assertEquals(0.9, ...).
  Run the tests to verify they pass."
)
```

### When NOT to Delegate (Use Sonnet Directly)

**Use Sonnet directly for:**
- Architectural decisions (new handler design, metadata system changes)
- Complex debugging (circular initialization, flaky tests, cross-handler issues)
- Ambiguous requirements (need to explore codebase first)
- Multi-step planning requiring coordination
- Performance optimization requiring deep analysis
- Security-sensitive changes (input validation, injection prevention)
- **Creating new handlers or similarity calculators** (requires understanding patterns)

### Successful Haiku Delegations in This Project

**PR #125: Test Coverage Expansion** ✅
- 114 tests across 3 files
- 840 lines of code written autonomously
- All tests passing on first run

**Tasks completed:**
- DefaultSimilarityCalculatorTest: +11 edge case tests
- LevenshteinCalculatorTest: +10 advanced substitution tests
- MetadataIntegrationTest: Created new file with 43 integration tests

### Best Practices

1. **Default to delegation** - When in doubt about complexity, try Haiku first
2. **Clear success criteria** - Specify what "done" looks like (e.g., "all tests pass")
3. **Single responsibility** - One focused task per delegation
4. **Include verification** - Always add "run tests and verify" to the prompt
5. **Escalate if stuck** - If Haiku can't solve it, that signals it needs Sonnet

### Red Flags for Delegation

Don't delegate if the task involves:
- "Investigate why..." (requires exploration)
- "Design an approach for..." (requires architectural thinking)
- Multiple handlers or calculators (cross-cutting changes)
- Unclear requirements ("make it better")
- First-time patterns (no existing examples to follow)

### Known Limitations

**Resource limits:**
- Haiku may hit rate limits during high concurrency
- Fallback: Complete work directly with Sonnet if delegation fails
- Document attempts in PR description for tracking


## Project Overview

This is a Java 21 library for working with electronic components in software systems. It provides functionality for:

- **MPN (Manufacturer Part Number) operations**: Normalization, type detection, similarity calculation, manufacturer identification
- **BOM (Bill of Materials) management**: PCBA and mechanical assemblies, production batch planning
- **Component classification**: Passive/active categorization, manufacturer-specific type detection
- **Similarity analysis**: Finding equivalent components across manufacturers

## Architecture

### Core Domain Model (`no.cantara.electronic.component`)

- `ElectronicPart` - Base class for electronic components with MPN, value, package, and specs
- `BOMEntry` - Component entry in a bill of materials (extends ElectronicPart)
- `PCBABOM` / `MechanicalBOM` - Assemblies for PCB and mechanical components
- `PlannedProductionBatch` (in `advanced/`) - Container for complete production systems

### Component Library (`no.cantara.electronic.component.lib`)

- `MPNUtils` - Static utility methods for MPN normalization, similarity, and type matching
- `ComponentType` - Enum with 309 component types including manufacturer-specific variants (e.g., `MOSFET_INFINEON`, `CAPACITOR_CERAMIC_MURATA`)
- `ComponentManufacturer` - Enum of manufacturers with regex patterns and handler references
- `ComponentTypeDetector` - Determines component type from MPN string
- `ManufacturerHandler` - Interface for manufacturer-specific pattern matching and extraction

### Manufacturer Handlers (`no.cantara.electronic.component.lib.manufacturers`)

Each major manufacturer (TI, ST, Microchip, Murata, etc.) has a handler implementing `ManufacturerHandler`:
- Initializes regex patterns for component types via `PatternRegistry`
- Extracts package codes and series information from MPNs
- Defines supported component types for that manufacturer

### Similarity Calculators (`no.cantara.electronic.component.lib.componentsimilaritycalculators`)

Component-type-specific calculators (e.g., `ResistorSimilarityCalculator`, `MosfetSimilarityCalculator`) that compare MPNs based on electrical characteristics rather than just string matching. Most pair with a `*PartNumberDecoder` (documented tables only) and score through `GatedSpecScore`; `UndecodedPartScore`, `PackagingSuffix` and `PackagingRules` hold the shared rules.

Other packages: `PartFamilyTypes` (type per family, in `lib`), `PinSignatures` / `PinCompatibility` (in `lib`) and `netcheck/` (pin-level substitution check).

## Key Patterns

### Adding a New Manufacturer
1. Create handler class in `manufacturers/` implementing `ManufacturerHandler`
2. Add enum entry to `ComponentManufacturer` with regex pattern and handler instance
3. Define component type patterns in `initializePatterns()`

### Component Type Hierarchy
`ComponentType` enum uses a base type pattern. Manufacturer-specific types like `MOSFET_INFINEON` map to base type `MOSFET` via `getBaseType()`.

### MPN Processing Flow
1. `PartFamilyTypes` (one documented rule per family) is consulted first for the type; the 78xx/79xx and LM317 special cases come before it (see "Order of type detection")
2. Otherwise `ComponentManufacturer.fromMPN()` identifies the manufacturer and its handler matches patterns to determine `ComponentType`
3. `MPNUtils.calculateSimilarity()` answers same text and documented-packaging-suffix pairs with 1.0, then uses the first applicable type-specific calculator, which decodes both part numbers (`*PartNumberDecoder`) and scores them with `GatedSpecScore`

## Component Skills

Specialized skills are available in `.claude/skills/` for working with specific component types:
- `/component` - Base skill for general component work
- `/resistor`, `/capacitor`, `/inductor` - Passive components
- `/semiconductor` - Diodes, transistors, MOSFETs
- `/ic` - Microcontrollers, op-amps, voltage regulators
- `/connector` - Headers, sockets, wire-to-board
- `/memory` - Flash, EEPROM, SRAM
- `/lifecycle` - **Component lifecycle tracking** (obsolescence, NRFND, LTB, replacements)
- `/architecture` - **Refactoring and cleanup guidance** (critical issues, duplication hotspots)
- `/task-delegation` - **Cost-effective task delegation** (Haiku vs Sonnet, when to delegate, proven patterns)
- `/documentation-maintenance` - **🚨 Pre-PR documentation checklist** (MANDATORY before commits, ensures skills/learnings updated)

### Advanced Component Skills

Deep-dive skills for complex subsystems and architectural patterns:
- `/handler-pattern-design` - **Handler patterns and anti-patterns** (Set.of() vs HashSet, dual type registration, matches() override, testing strategies)
- `/mpn-normalization` - **MPN suffix handling and normalization** (stripPackageSuffix, getSearchVariations, Unicode µ→Μ gotcha)
- `/similarity-calculator-architecture` - **Calculator ordering and bugs** (OpAmp IC interception, first-applicable-wins, isApplicable() patterns)
- `/component-type-detection-hierarchy` - **Type hierarchy and detection** (309 types, specificity levels, getBaseType() mapping)
- `/component-spec-extraction` - **Spec extraction patterns** (SpecValue wrapper, camelCase naming, type-specific extraction)
- `/metadata-driven-similarity-conversion` - **Metadata migration guide** (5-step conversion, dual-path implementation, weighted scoring)
- `/manufacturer-detection-from-mpn` - **Manufacturer regex patterns** (detection ordering, shared prefixes; a guess from the prefix, so type detection reads `PartFamilyTypes` first)
- `/equivalent-group-identification` - **Equivalence today** (no hard-coded groups; decoder tables and documented packaging suffixes decide)

## Similarity Calculator Skills

Skills for working with component similarity calculations in `.claude/skills/similarity*/`:
- `/similarity` - **Main skill**: Architecture, interfaces, calculator selection
- `/similarity-resistor` - Value, package, tolerance matching
- `/similarity-capacitor` - Capacitance, voltage, dielectric matching
- `/similarity-transistor` - NPN/PNP, documented ratings, gain groups
- `/similarity-mosfet` - N/P channel, IRF/IRFP families
- `/similarity-diode` - Function (signal/rectifier/zener/Schottky), voltage, current, package
- `/similarity-opamp` - Channel count, input stage, supply range, grade (no "equivalent family" table)
- `/similarity-mcu` - Family/series/feature weighted comparison
- `/similarity-memory` - I2C/SPI EEPROM, Flash equivalents
- `/similarity-sensor` - Temperature, accelerometer, humidity families
- `/similarity-led` - Color bin, brightness bin, family matching
- `/similarity-connector` - Pin count, pitch, mounting type
- `/similarity-regulator` - 78xx/79xx fixed, LM317 adjustable
- `/similarity-logic` - 74xx/CD4000 series, LS/HC/HCT technologies

---

## Metadata-Driven Similarity Framework

Every calculator that scores specs takes its importance levels, tolerance rules and profile from `ComponentTypeMetadata`
(`similarity/config/`). The scoring itself, with the gates of "How scoring works now", is in `GatedSpecScore`.

### Calculator status (from the code)

| Calculator | Scoring |
|-----------|---------|
| Resistor, Capacitor | decoder + `GatedSpecScore`; tolerance directional (replacement equal or tighter) |
| Transistor, Diode, Mosfet | decoder + `GatedSpecScore` |
| VoltageRegulator, OpAmp, LogicIC, LED, Sensor, Connector, Memory | decoder + `GatedSpecScore` |
| Microcontroller (registered), MCU (not registered), PassiveComponentCalculator, DefaultSimilarityCalculator, LevenshteinCalculator | not on `GatedSpecScore`; older metadata or string scoring |

`ResistorSimilarityCalculator` and `CapacitorSimilarityCalculator` still contain a legacy path used only when no metadata is
registered for the type.

### Core Architecture Classes

```
ComponentTypeMetadataRegistry (Singleton)
├── ComponentTypeMetadata (per component type)
│   ├── SpecConfig (per spec: importance + tolerance rule)
│   │   ├── SpecImportance (enum: CRITICAL, HIGH, MEDIUM, LOW, OPTIONAL)
│   │   └── ToleranceRule (interface: exactMatch, percentage, range, etc.)
│   └── SimilarityProfile (context-aware: REPLACEMENT, DESIGN_PHASE, etc.)
└── SpecValue<T> (type-safe wrapper: value + unit)
```

### Implementation pattern (current)

```java
GatedSpecScore score = new GatedSpecScore(profile);
score.add(metadata.getSpecConfig("resistance"), specValueOrNull(orig), specValueOrNull(candidate)); // null = unreadable = mismatch
score.holdBelowMinimumIf(candidateIsLooserThanOriginal);   // not a drop-in: held at profile minimum - 0.01
double similarity = score.result();                        // 0.0 on a CRITICAL mismatch
```

Order inside a calculator: same text 1.0 (after `PackagingSuffix.base`), decode both, `UndecodedPartScore` when nothing decodes,
then `GatedSpecScore`. The old dual-path "metadata first, legacy fallback" and the "boost known equivalent groups to HIGH_SIMILARITY" steps are gone.

### Key Features

**1. Spec Importance Levels** (base weights from `SpecImportance`)
- **CRITICAL** (1.0, mandatory): a mismatch makes the whole score 0.0
- **HIGH** (0.7): a mismatch holds the score below the profile minimum
- **MEDIUM** (0.4), **LOW** (0.2): weighted
- **OPTIONAL** (0.0): informational only

**2. Tolerance Rules**
- `exactMatch()` - Strings must be identical
- `percentageTolerance(double)` - Within percentage range
- `minimumRequired()` - Must meet minimum value
- `maximumAllowed(double)` - Must not exceed maximum
- `rangeTolerance(double, double)` - Within min/max range

**3. Context-Aware Profiles** (`SimilarityProfile`; calculators use the default, `REPLACEMENT`). The columns are multipliers: effective weight = base weight x multiplier (REPLACEMENT, HIGH: 0.7 x 0.7 = 0.49).

| Profile | Minimum | CRITICAL | HIGH | MEDIUM | LOW |
|---------|---------|----------|------|--------|-----|
| DESIGN_PHASE | 0.85 | 1.0 | 0.9 | 0.7 | 0.4 |
| REPLACEMENT (default) | 0.75 | 1.0 | 0.7 | 0.4 | 0.2 |
| PERFORMANCE_UPGRADE | 0.70 | 1.0 | 0.8 | 0.5 | 0.2 |
| COST_OPTIMIZATION | 0.60 | 1.0 | 0.4 | 0.2 | 0.0 |
| EMERGENCY_SOURCING | 0.50 | 0.8 | 0.4 | 0.2 | 0.0 |

**4. Weighted Scoring Formula**
```
similarity = totalScore / maxPossibleScore
  totalScore = sum(specScore x effectiveWeight)
  maxPossibleScore = sum(effectiveWeight)
  effectiveWeight = profile.getEffectiveWeight(specImportance)
```
An unreadable spec adds its weight to `maxPossibleScore` and nothing to `totalScore`.

### Converting or adding a calculator

See "Adding or extending a family" above and the skills `/metadata-driven-similarity-conversion` and `/similarity-calculator-architecture`. Update tests with threshold assertions (`>= HIGH_SIMILARITY`) only where the rule is a range; pin exact values (0.0, 0.74, 1.0) where the rule is a gate.

**See `/similarity` skill for complete documentation.**

---

## Manufacturer Skills

Manufacturer-specific skills for complex MPN encoding patterns:
- `/manufacturers/ti` - **Texas Instruments** MPN decoding (LM, TL, TPS prefixes; package/temp suffixes)
- `/manufacturers/atmel` - **Atmel/Microchip AVR** MPN decoding (ATmega, ATtiny, SAM; -PU/-AU package codes)
- `/manufacturers/st` - **STMicroelectronics** MPN decoding (STM32, STM8, MOSFETs, regulators)
- `/manufacturers/nxp` - **NXP Semiconductors** MPN decoding (LPC, S32K, audio codecs, sensors)
- `/manufacturers/infineon` - **Infineon Technologies** MPN decoding (IRF, BSC, IFX MOSFETs; Cypress PSoC)
- `/manufacturers/microchip` - **Microchip Technology** MPN decoding (PIC, dsPIC, AVR, SAM; package suffixes)
- `/manufacturers/onsemi` - **ON Semiconductor** MPN decoding (FQP, NTD MOSFETs; 2N transistors; MC78xx regulators)
- `/manufacturers/analogdevices` - **Analog Devices** MPN decoding (AD8xxx op-amps, ADCs, DACs, ADXL accelerometers)
- `/manufacturers/maxim` - **Maxim Integrated** MPN decoding (MAX232, DS18B20, DS1307 RTC; temp+package suffixes)
- `/manufacturers/renesas` - **Renesas Electronics** MPN decoding (RL78, RX, RA, RH850 MCUs; R5F/R7F prefixes)
- `/manufacturers/toshiba` - **Toshiba Semiconductor** MPN decoding (TK MOSFETs, TLP optocouplers, TB motor drivers, 2SC transistors)

## Recording Learnings

When you discover quirks, edge cases, or important patterns while working on this codebase, record them:
1. **General learnings** → Add to this file under "Learnings & Quirks" section below
2. **Component-specific learnings** → Add to the relevant skill file in `.claude/skills/`

This ensures institutional knowledge is preserved for future sessions.

---

## Learnings & Quirks

### Pattern Matching
- Manufacturer detection order matters in `ComponentManufacturer.fromMPN()` - more specific patterns (like `DSPIC`, `STM32`) are checked before generic prefix matching
- Some manufacturers share part number prefixes (e.g., `LM` series used by TI, ST, ON Semi) - the code handles this with explicit manufacturer indicators in the MPN

### Handler Implementation
- Always register patterns for both the base type AND the manufacturer-specific type (e.g., both `RESISTOR` and `RESISTOR_CHIP_YAGEO`)
- The `matches()` method in handlers should include direct pattern checks for performance, falling back to `PatternRegistry` lookup

### Testing
- `MPNUtilsTest` and `MPNExtractionTest` are the primary tests for MPN parsing logic
- Many test MPNs are real-world part numbers from datasheets
- **Test coverage**: handler tests are in `src/test/java/.../lib/handlers/` (`ManufacturerHandlerWiringTest` fails when a handler class is neither wired to the enum nor in its allow-list); calculator, decoder and hostile-pair tests are in `.../componentsimilaritycalculators/`; truth-set tests in `.../truth/`. The 26.12.20 release notes record 16,122 tests found in a whole-root run; do not copy test counts into docs, they drift
- **Flaky tests**: If tests pass individually but fail in suite, check for non-deterministic iteration (HashSet → TreeSet)

### Handler Test Gotchas (IMPORTANT)

**Classpath Shadowing**:
- NEVER put handler tests in the `manufacturers` package (e.g., `no.cantara.electronic.component.lib.manufacturers`)
- Test-classes directory shadows main-classes directory, causing `ManufacturerHandlerFactory` to find 0 handlers
- Solution: Put handler tests in a different package (e.g., `no.cantara.electronic.component.lib.handlers`)

**Circular Initialization (UPDATED)**:
- Direct instantiation (`new TIHandler()`) works in `@BeforeAll` when the test class doesn't trigger ComponentManufacturer loading first
- If you get `ExceptionInInitializerError`, it's due to circular deps: ComponentType ↔ ComponentManufacturer ↔ Handler
- **Recommended approach**: Use direct instantiation in `@BeforeAll` - simpler and avoids MPN lookup dependency
- **Alternative**: Use `MPNUtils.getManufacturerHandler("LM358")` if direct instantiation fails

**Test Isolation vs Full Suite**:
- Running a single handler test may fail while full suite passes
- This is due to class loading order - other tests initialize classes first
- If single test fails with initialization errors, run full suite to verify

**EspressifComponentType Latent Bug**:
- `EnumSet.allOf(EspressifComponentType.class)` can throw "class not an enum" in certain loading orders
- This is a circular initialization issue that only manifests in specific test scenarios

### Critical Implementation Details

**Handler Ordering (IMPORTANT)**:
- `ManufacturerHandlerFactory` MUST use `TreeSet` with deterministic comparator
- `HashSet` causes flaky tests because iteration order varies between runs
- First matching handler wins in `getManufacturerHandler()` - order matters!

**Type Detection Specificity**:
- `PartFamilyTypes` is read before any handler (see "Order of type detection"); the rest of this applies to parts no family rule claims
- `MPNUtils.getComponentType()` uses specificity scoring to return most specific type; ties are broken by `TypeTieBreak`, not by set iteration order
- Manufacturer-specific types (OPAMP_TI) score higher than generic (IC, ANALOG_IC)
- Without scoring, HashSet iteration could return IC instead of OPAMP_TI

**ComponentType.getBaseType() Completeness**:
- All manufacturer-specific types MUST be in the switch statement
- Missing types fall through to `default -> this` (returns self, not base type)
- Check when adding new types: TRANSISTOR_*, OPAMP_*, MOSFET_*, etc.

### Handler Cleanup Checklist

When cleaning up a manufacturer handler, follow this pattern (established in PR #77):

1. **Replace `HashSet` with `Set.of()` in `getSupportedTypes()`** - Prevents duplicates, immutable
2. **Migrate local package code maps to `PackageCodeRegistry`** - Centralized, consistent
3. **Remove unused enums and methods** - Dead code cleanup
4. **Check suffix ordering** - Longer suffixes must be checked before shorter ones (e.g., "DT" before "T")
5. **Add comprehensive tests** - Use nested test classes by category (see TIHandlerTest)

### Known Technical Debt

**Fixed (PR #74, #75, #76, #77, #78, #80, #81, Pre-2026)**:
- ~~TIHandler duplicate COMPONENT_SERIES entries~~ - Consolidated, removed ~170 lines of duplicates
- ~~No AbstractManufacturerHandler base class~~ - Created with shared helper methods
- ~~Package code mappings duplicated~~ - Created `PackageCodeRegistry` with centralized mappings
- ~~Flaky tests due to handler order~~ - Fixed with deterministic TreeSet ordering
- ~~`ComponentType.getManufacturer()` fragile string matching~~ - Fixed with explicit suffix→enum mapping
- ~~Unused `TIHandlerPatterns.java`~~ - Deleted
- ~~TIHandler: HashSet in getSupportedTypes()~~ - Changed to Set.of()
- ~~TIHandler: suffix ordering bug (DT vs T)~~ - Longer suffixes checked first
- ~~AtmelHandler: multi-pattern matching bug~~ - Uses registry.matches() now
- ~~AtmelHandler: speed grade in package extraction~~ - Strips leading digits
- ~~AtmelHandler: AT25 pattern too restrictive~~ - Now allows 0-2 letters
- ~~STHandler: HashSet in getSupportedTypes()~~ - Changed to Set.of()
- ~~STHandler: package extraction bugs~~ - Fixed STM32 (returns LQFP not T6), MOSFET, regulators
- ~~STHandler: multi-pattern matching bug~~ - Added explicit type checks
- ~~AtmelHandler: cross-handler pattern matching~~ - Don't fall through for base MICROCONTROLLER type
- ~~InfineonHandler: All 5 bugs fixed~~ - Uses Set.of(), package extraction works, series extraction order fixed, has XMC/OptiMOS patterns
- ~~MicrochipHandler: All 5 bugs fixed~~ - Uses Set.of(), has AVR32 patterns, package extraction decodes properly
- ~~AnalogDevicesHandler: All 5 bugs fixed~~ - Uses Set.of(), has ADC/DAC patterns, package extraction comprehensive

**All Handler Bugs Fixed! (8 handlers)** ✅

All handlers documented with bugs have been fixed in previous work:

*NXPHandler* ✅ (115 tests passing):
- Uses Set.of()
- Has MX25 and S25FL memory patterns with MEMORY type
- Has MPX pressure sensor patterns
- Package extraction comprehensive (LPC, Kinetis, iMX, MOSFETs, transistors)
- Series extraction complete (audio codecs, sensors, all product lines)
- Uses matchesForHandler() to prevent cross-handler matching

*OnSemiHandler* ✅ (119 tests passing):
- Uses Set.of()
- Has NTD/FQP/FDP MOSFET patterns
- Has 2N/MMBT/MPSA transistor patterns
- Has NCP regulator patterns
- Package extraction handles diodes, MOSFETs, and transistors
- Series extraction complete for all product lines

*MaximHandler* ✅ (60 tests passing):
- Uses Set.of()
- Has comprehensive patterns for interface ICs, thermocouples, power management
- Package extraction comprehensive
- Series extraction complete

*RenesasHandler* ✅ (110 tests passing):
- Uses Set.of()
- Package extraction properly handles version suffixes
- Pattern overlaps resolved
- Version suffix handling correct

*ToshibaHandler* ✅ (116 tests passing):
- Uses Set.of()
- Has TRANSISTOR and IC types in getSupportedTypes()
- Package extraction complete for all series
- Series extraction complete
- Has 2SK and digital transistor patterns

**Medium**:
- Some handlers have commented-out patterns in `ComponentManufacturer.java` - unclear if deprecated
- `MPNUtils.getManufacturerHandler` relies on alphabetical handler order - could be fragile

**Low**:
- Use existing handler tests as templates: TIHandlerTest, STHandlerTest, NXPHandlerTest, etc.

*BroadcomHandler*: Fixed - uses Set.of(), includes IC type
*SiliconLabsHandler*: Fixed - uses Set.of(), includes all MCU, IC, CRYSTAL, OSCILLATOR types
*AVXHandler*: Fixed - uses Set.of(); Note: Ceramic package extraction reads positions 2-3 after 08/12 prefix (design choice, not bug)
*TEHandler*: Fixed - uses Set.of()
*AmphenolHandler*: Fixed - uses Set.of()
*NichiconHandler*: Fixed - uses Set.of()
*WurthHandler*: Fixed - uses Set.of(), HEADER_PATTERN now matches both 61xxx and 62xxx
*MicronHandler*: Fixed - uses Set.of()

**Batch 6 Handlers (PR #87):**
*MolexHandler*: Fixed - uses Set.of()
*HiroseHandler*: Fixed - uses Set.of()
*JSTHandler*: Fixed - uses Set.of()
*WinbondHandler*: Fixed - uses Set.of()
*ISSIHandler*: Fixed - uses Set.of(), includes IC for LED drivers
*QorvoHandler*: Fixed - uses Set.of(), includes IC
*SkyworksHandler*: Fixed - uses Set.of(), includes IC and MICROCONTROLLER
*BoschHandler*: Fixed - uses Set.of()
*InvSenseHandler*: Fixed - uses Set.of(), includes IC for audio/motion processors
*MelexisHandler*: Fixed - uses Set.of()


### Architecture Notes
- `PatternRegistry` supports multi-handler per ComponentType but this is largely unused
- Similarity calculators are registered in the `calculators` list of `MPNUtils` (13 calculators, order matters: first applicable wins)
- `ManufacturerHandlerFactory` uses reflection-based classpath scanning with TreeSet for deterministic order

### MPN Package Suffix Support (January 2026)

**Feature**: MPNUtils now supports stripping manufacturer-specific package suffixes from MPNs for better component matching and searching.

**Supported Patterns**:
| Pattern | Delimiter | Example | Manufacturers |
|---------|-----------|---------|---------------|
| Plus suffix | `+` | MAX3483EESA**+** → MAX3483EESA | Maxim, Analog Devices (lead-free) |
| Hash suffix | `#` | LTC2053HMS8**#PBF** → LTC2053HMS8 | Linear Technology (RoHS, Tape & Reel) |
| Slash suffix | `/` | TJA1050T**/CM,118** → TJA1050T | NXP (ordering codes) |
| Comma suffix | `,` | NC7WZ04**,315** → NC7WZ04 | Various (ordering codes) |

**API Methods**:
```java
// Strip package suffix to get base part
String base = MPNUtils.stripPackageSuffix("MAX3483EESA+");  // → "MAX3483EESA"

// Generate search variations for datasheet/component searches
List<String> vars = MPNUtils.getSearchVariations("LTC2053HMS8#PBF");  // → ["LTC2053HMS8#PBF", "LTC2053HMS8"]

// Check component equivalence (ignoring packaging)
boolean equiv = MPNUtils.isEquivalentMPN("LTC2053HMS8#PBF", "LTC2053HMS8#TR");  // → true

// Extract the package suffix
Optional<String> suffix = MPNUtils.getPackageSuffix("MAX3483EESA+");  // → Optional.of("+")
```

**Use Cases**:
- **Datasheet searches**: Try both "MAX3483EESA+" and "MAX3483EESA" for better search results
- **Component deduplication**: Recognize "LTC2053HMS8#PBF" and "LTC2053HMS8#TR" as same component
- **BOM validation**: Match supplier parts to design MPNs despite different packaging codes
- **Inventory matching**: Improve supplier part number matching accuracy

**Implementation Details**:
- **Conservative approach**: Only strips well-known patterns (+, #, /, ,) to avoid false positives
- **Single-letter suffixes NOT stripped**: "NC7WZ04G" remains unchanged (ambiguous - could be part of base MPN)
- **Pattern priority**: + → # → / → , (first matching delimiter wins)
- **Performance**: simple string operations, no regex
- **Case-insensitive**: Equivalence checks ignore case differences

**Test Coverage**:
- `MPNPackageSuffixTest.java` (real-world MPNs: Maxim, Linear Tech, NXP, ON Semi; datasheet search, BOM validation, deduplication)

**Not the similarity rule**: `stripPackageSuffix` is a generic delimiter strip for search and deduplication. `MPNUtils.calculateSimilarity` and the calculators drop a suffix only through `PackagingSuffix` / `PackagingRules`, where each code is listed per device family with the ordering document that lists it. Do not add a code to either from memory.

**Gotchas**:
1. **No manufacturer-specific logic**: Uses generic patterns, not ManufacturerHandler integration
2. **First delimiter wins**: "PART#ABC/XYZ" → "PART" (stops at #, not /)
3. **Conservative by design**: Ambiguous cases preserved to avoid breaking existing MPNs
4. **No multiple suffix support**: Designed for single suffix per MPN

**Future Enhancements** (if needed):
- Manufacturer-aware suffix detection via ManufacturerHandler
- Package code registry for more accurate detection
- Support for manufacturer-specific single-letter suffixes (T, G, etc.)

---


## Similarity Metadata System

The library uses a **metadata-driven architecture** for component similarity calculations with configurable, type-specific rules.

**Key Features:**
- Spec importance levels (CRITICAL, HIGH, MEDIUM, LOW, OPTIONAL)
- Tolerance rules (exactMatch, percentageTolerance, minimumRequired, etc.)
- Context-aware profiles (DESIGN_PHASE, REPLACEMENT, COST_OPTIMIZATION, etc.)
- 12 of the 13 registered calculators score through `GatedSpecScore` (see "Calculator status")

**For complete documentation**, see `.claude/skills/similarity-metadata/SKILL.md`:
- ComponentTypeMetadata architecture
- SpecImportance levels and weights
- ToleranceRule types and scoring
- SimilarityProfile contexts
- Calculator integration patterns
- Gotchas and learnings

---

## Jackson 3 Migration

This project uses **Jackson 3.2.2** for JSON serialization.

**Key changes from 2.x:**
- GroupId: `com.fasterxml.jackson.core` → `tools.jackson.core`
- Main class: `ObjectMapper` → `JsonMapper` (builder pattern)
- Java 8 date/time: Built-in (no JavaTimeModule needed)
- Annotations: Stay on 2.x (`com.fasterxml.jackson.annotation`)

**For complete migration guidance**, see `.claude/skills/jackson/SKILL.md`.

---

## Key Changes from Jackson 2.x

| Aspect | Jackson 2.x | Jackson 3.x |
|--------|-------------|-------------|
| GroupId | `com.fasterxml.jackson.core` | `tools.jackson.core` |
| Main class | `ObjectMapper` | `JsonMapper` |
| Construction | `new ObjectMapper()` | `JsonMapper.builder().build()` |
| Package | `com.fasterxml.jackson.databind` | `tools.jackson.databind.json` |
| Java 8 date/time | Requires `JavaTimeModule` | Built-in |
| Annotations | `com.fasterxml.jackson.annotation` | Stays on 2.x (`2.20`) |

### Maven Dependencies

```xml
<!-- Jackson 3.x databind -->
<dependency>
    <groupId>tools.jackson.core</groupId>
    <artifactId>jackson-databind</artifactId>
    <version>3.2.2</version>
</dependency>
<!-- Annotations stay on 2.x for compatibility -->
<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-annotations</artifactId>
    <version>2.22</version>
</dependency>
```

### Module System (module-info.java)

```java
// Jackson 3.x module names
requires transitive tools.jackson.core;
requires transitive tools.jackson.databind;
requires transitive com.fasterxml.jackson.annotation; // Still 2.x

// Opens for reflection
opens my.package to tools.jackson.databind;
```

### Code Migration Examples

```java
// BEFORE (Jackson 2.x)
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

ObjectMapper mapper = new ObjectMapper();
mapper.registerModule(new JavaTimeModule());

// AFTER (Jackson 3.x)
import tools.jackson.databind.json.JsonMapper;

JsonMapper mapper = JsonMapper.builder().build();
// Java 8 date/time support is built-in, no module needed
```

### Gotchas

1. **Annotations package unchanged** - `@JsonProperty`, `@JsonCreator` etc. stay at `com.fasterxml.jackson.annotation`
2. **ObjectMapper still exists** but `JsonMapper` is preferred and provides the builder pattern
3. **JavaTimeModule not needed** - LocalDate, LocalDateTime, Instant work out of the box
4. **SerializationFeature** - Use builder: `JsonMapper.builder().enable(SerializationFeature.INDENT_OUTPUT).build()`
5. **Maven Central API lag** - Search API may not show latest versions, but they download fine with Maven

### Jackson 3 Skills

See `.claude/skills/jackson/SKILL.md` for detailed migration guidance.

---

## Component Lifecycle Tracking

The library supports tracking component lifecycle status for obsolescence management.

**Lifecycle statuses:** ACTIVE → NRFND → LAST_TIME_BUY → OBSOLETE → EOL

**Key features:**
- Replacement part tracking with compatibility levels
- Status change history
- LTB deadline tracking
- JSON serialization support

**For complete documentation**, see `.claude/skills/lifecycle/SKILL.md`.

---

## Core Classes

| Class | Purpose |
|-------|---------|
| `ComponentLifecycleStatus` | Enum: ACTIVE, NRFND, LAST_TIME_BUY, OBSOLETE, EOL, UNKNOWN |
| `ComponentLifecycle` | Full lifecycle data: status, dates, replacements, history |
| `ReplacementPart` | Suggested replacement with compatibility level |
| `StatusChange` | Audit trail for status transitions |

### Lifecycle Status Flow

```
ACTIVE → NRFND → LAST_TIME_BUY → OBSOLETE → EOL
```

- **ACTIVE**: Component in production, available
- **NRFND**: Not Recommended For New Designs (still available)
- **LAST_TIME_BUY**: Final order window before discontinuation
- **OBSOLETE**: No longer manufactured (may have remaining stock)
- **EOL**: Complete end of life, no longer available

### Usage Examples

```java
// Create part with active lifecycle
ElectronicPart part = new ElectronicPart()
    .setMpn("STM32F407VGT6")
    .setManufacturer("STMicroelectronics")
    .setLifecycle(ComponentLifecycle.active());

// Create obsolete part with replacement
ElectronicPart obsolete = new ElectronicPart()
    .setMpn("LM7805CT")
    .setLifecycle(ComponentLifecycle.obsoleteWithReplacement(
        "LM7805CT/NOPB", "Texas Instruments"));

// Create Last Time Buy with deadline
ComponentLifecycle ltb = ComponentLifecycle.lastTimeBuy(LocalDate.of(2024, 9, 30));
ltb.setSource("Manufacturer PCN");
ltb.addReplacementPart("NEW-PART-001", "Same Corp",
    ReplacementPart.CompatibilityLevel.FORM_FIT_FUNCTION);

// Check lifecycle risk
if (part.isLifecycleAtRisk()) {
    // Alert: component needs replacement planning
    ComponentLifecycle lifecycle = part.getLifecycle();
    if (lifecycle.isLtbApproaching(90)) {
        // LTB deadline within 90 days
    }
}
```

### Replacement Compatibility Levels

| Level | Description |
|-------|-------------|
| `FORM_FIT_FUNCTION` | Drop-in replacement, same footprint and pinout |
| `FUNCTIONAL_EQUIVALENT` | Same function, may have different form factor |
| `SIMILAR` | Similar specs, may require design changes |
| `CROSS_REFERENCE` | Equivalent from different manufacturer |
| `UPGRADE` | Better specifications than original |

### Convenience Methods on ElectronicPart

| Method | Returns | Purpose |
|--------|---------|---------|
| `getLifecycle()` | `ComponentLifecycle` | Full lifecycle data |
| `getLifecycleStatus()` | `ComponentLifecycleStatus` | Current status (or UNKNOWN) |
| `hasLifecycleInfo()` | `boolean` | True if lifecycle data exists and is not UNKNOWN |
| `isLifecycleAtRisk()` | `boolean` | True if LTB, OBSOLETE, or EOL |

### JSON Serialization

Lifecycle data serializes cleanly with Jackson 3:

```json
{
  "mpn": "MC34063ADR",
  "manufacturer": "Texas Instruments",
  "lifecycle": {
    "status": "LAST_TIME_BUY",
    "statusDate": "2026-01-12",
    "lastTimeBuyDate": "2024-09-30",
    "replacementParts": [
      {
        "mpn": "MC34063ADR-NEW",
        "manufacturer": "Texas Instruments",
        "compatibility": "FORM_FIT_FUNCTION"
      }
    ],
    "source": "Manufacturer PCN"
  }
}
```

### Status History Tracking

Status changes are automatically recorded:

```java
ComponentLifecycle lifecycle = ComponentLifecycle.active();
lifecycle.setStatus(ComponentLifecycleStatus.NRFND);
lifecycle.setStatus(ComponentLifecycleStatus.LAST_TIME_BUY);

// History now contains 2 StatusChange entries
List<StatusChange> history = lifecycle.getStatusHistory();
// [ACTIVE→NRFND, NRFND→LAST_TIME_BUY]
```

### Gotchas and Best Practices

1. **Always check for null lifecycle**: Use `hasLifecycleInfo()` or `getLifecycleStatus()` which safely returns UNKNOWN
2. **LTB deadline checks**: Use `isLtbApproaching(days)` with appropriate threshold (e.g., 90 days)
3. **Multiple replacements**: Add replacements in priority order - `getPrimaryReplacement()` returns first
4. **Source attribution**: Always set `setSource()` to track where lifecycle info came from
5. **Status changes**: Use `setStatus()` to trigger automatic history recording

### Lifecycle Skills

See `.claude/skills/lifecycle/SKILL.md` for detailed guidance.

---

## Parametric Search

Unit-aware parametric search for filtering components by specifications.

**Query syntax:** `>= 10nF`, `<= 50V`, `10nF..1uF`, `IN(X7R, X5R)`
**Supported units:** pF/nF/µF, Ω/kΩ/MΩ, mV/V/kV, mA/A, %

**For complete documentation**, see applicable skill or codebase.

---

## Query Syntax

| Syntax | Example | Description |
|--------|---------|-------------|
| `>= value` | `>= 10nF` | Greater than or equal |
| `<= value` | `<= 50V` | Less than or equal |
| `> value` | `> 1k` | Greater than |
| `< value` | `< 1uF` | Less than |
| `= value` | `= X7R` | Exact match |
| `!= value` | `!= X5R` | Not equal |
| `min..max` | `10nF..1uF` | Range (inclusive) |
| `IN(a, b, c)` | `IN(X7R, X5R, C0G)` | Set membership |

### Supported Units

Values are automatically parsed with unit awareness:
- **Capacitance**: pF, nF, uF/µF, mF, F
- **Resistance**: Ω, kΩ/k, MΩ/M, GΩ
- **Voltage**: mV, V, kV
- **Current**: nA, µA, mA, A
- **Percentage**: %

### Usage Examples

```java
// Static filter method
List<ElectronicPart> results = ParametricSearch.filter(capacitors, Map.of(
    "capacitance", ">= 10nF",
    "voltage", ">= 25V",
    "dielectric", "IN(X7R, X5R)"
));

// Fluent builder
List<ElectronicPart> results = ParametricSearch.search(capacitors)
    .min("capacitance", "10nF")
    .max("voltage", "50V")
    .in("dielectric", "X7R", "X5R")
    .find();

// Range query
List<ElectronicPart> results = ParametricSearch.search(resistors)
    .range("resistance", "1k", "100k")
    .where("tolerance", "<= 1%")
    .find();

// Check single part
boolean matches = ParametricSearch.meets(part, "capacitance", ">= 10nF");

// Utility methods
long count = ParametricSearch.search(parts).min("voltage", "25V").count();
boolean any = ParametricSearch.search(parts).equals("dielectric", "X7R").anyMatch();
Optional<ElectronicPart> first = ParametricSearch.search(parts).min("capacitance", "1uF").findFirst();
```

### Built-in Fields

The search also checks common ElectronicPart fields:
- `value` - Component value
- `package` / `pkg` - Package type
- `manufacturer` / `mfr` - Manufacturer name
- `description` / `desc` - Description
- `mpn` - Manufacturer part number

### Gotchas

1. **Unit prefixes are case-sensitive for some**: `k` and `K` both work for kilo, but `m` is milli, `M` is mega
2. **Missing specs return no match**: Parts without the requested spec are filtered out
3. **String comparisons are case-insensitive**: `= X7R` matches `x7r`
4. **IN clause is case-insensitive**: `IN(x7r, X5R)` works

---

## Historical Documentation

For historical information about implemented features, bug fixes, and decisions:

- **HISTORY.md** - Chronological timeline of all PRs and milestones
- **.docs/history/** - Detailed analysis of significant implementations
  - **BUG_FIX_ANALYSIS.md** - Critical bugs discovered and fixed (PR #89, PR #114-115)
  - **HANDLER_IMPLEMENTATION_PATTERNS.md** - Handler development patterns and best practices
- **Skills** - Component-specific and feature-specific documentation in `.claude/skills/`

