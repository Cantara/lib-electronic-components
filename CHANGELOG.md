# Changelog

Entries for 1.0.0 and for 26.12.20 are documented in this file. Releases in between (10.x to 26.12.0) are in the git history and HISTORY.md.

For detailed technical notes, implementation patterns, bug analyses, and learnings, see:
- **[HISTORY.md](HISTORY.md)** - Chronological timeline with technical details
- **[.docs/history/](.docs/history/)** - Deep dives into bugs, handler patterns, and architectural decisions

## [26.12.20] - 2026-12-20

Covers everything merged after the 26.12.0 release tag (`lib-electronics-components-26.12.0`, 2026-12-19): PRs #191 to #209. CHANGELOG was not maintained between 1.0.0 and this entry; earlier history is in git and HISTORY.md.

**Evidence base.** Every score figure below is quoted from the PR body that made the change and was measured on the repository's own truth set: labelled part pairs with a source document per row, split into a development part and a held-out part by source document, at threshold 0.75. It is not a test on real BOMs. Rows were written by the same agents that built the decoders, and for sensors and connectors the held-out documents also fed the decoder tables (#205), so those held-out figures say less about generalisation. "FE" means false equivalences (not-equivalent pairs scored at or above 0.75).

### Added
- Pin-compatibility data: `compat-pairs.tsv`, 166 datasheet-classified pairs in classes A to D, with README and validation test (#197).
- Pin-signature model: `PinSignature`, `PinSignatures.lookup(mpn)`, `PinCompatibility.classify(a, b)` returning class A to D or UNKNOWN plus a list of pin differences. No similarity score changes (#202). Step 2 raised coverage to 164 of the 166 compat rows (the model agrees with the human class on 141) and added the rule that a fixed-vs-adjustable regulator pair is class D (#203). See `PIN-COMPAT.md`.
- New package `netcheck` (`NetlistCheck`, `NetlistResult`, `PadRecord`, `PinVerdict`): pure check of a substitute against the pads and nets of one designator. UNKNOWN, never COMPATIBLE, when data is missing; positional-only signatures (SOT-23 diodes, BJTs, MOSFETs) return UNKNOWN (#208).
- Documented part-number decoders, each citing its source document in the Javadoc: voltage regulators (#191), op-amps with `OpAmpOrderables` (#192), logic ICs (#194), LEDs for seven vendor families (#201), sensors and connectors (#205), 27 chip resistor and capacitor vendor families with packaging codes (#198), TMP36 and MPU-6050/6000 (#209).
- LED step 2: Broadcom PLCC-2 (HSMx-A10x, ASMT-UxB4), Cree XLamp (588 order codes) and one Everlight entry; wavelength window, CCT and directional CRI rules (#206).
- Tolerance as a scored spec for resistors and capacitors, directional (replacement must be equal or tighter): `ResistorValueExtractor.tolerancePercent`, `CapacitorPartNumberDecoder.Decoded.tolerancePercent` (#193). `ResistorValueExtractor.tcrPpm`, `terminationCode` (#198, #204).
- Packaging-suffix rules per vendor in `PackagingRules` and generated `ti-orderable-packaging.tsv` (396 rows from 150+ TI addenda); `PackagingSuffix` is now public, with `base()` (#199).
- `PartFamilyTypes`: one type-detection rule per family with its document URL, read before the handlers (#196, #200, #201, #205, #206, #209).
- Truth set growth: 687 semiconductor rows (#195), 12 rows (#209), 92 sensor and connector rows (#205), 143 LED rows (#206), 21 LED rows (#201).

### Changed
- Similarity calculators moved onto the documented-spec gated scoring (`GatedSpecScore`): voltage regulator (#191), op-amp (#192), logic IC (#194), LED (#201), sensor and connector (#205). Unknown or undocumented is a mismatch, not a guess.
- `OpAmpCharacteristics` is deprecated and delegates to `OpAmpPartNumberDecoder` and `OpAmpSimilarityCalculator` (#192). Its constructor and `extractBaseFamily` are gone (see API check below).
- `CapacitorPartNumberDecoder.Decoded` gained a fifth component, `tolerancePercent` (#193).
- Type detection (see Behaviour changes): new families typed, some types removed (#196, #200).
- `MPNUtils.calculateSimilarity` returns 1.0 before type detection when both parts reduce to the same documented packaging base and at least one changed (#199).
- `ResistorSimilarityCalculator`: two decoded, different values score 0.0 (#204). `TransistorSimilarityCalculator`: different or missing gain groups held at 0.74 (#204).
- TE connector handler pitch tables corrected (282838 is 10 mm, 292161 is 2.00 mm) (#205).

### Fixed
- MRS16/MRS25 (Vishay MELF resistors) were typed as Nippon Chemi-Con capacitors (#200, #207).
- RN73H was typed as a transistor; BD135 to BD140 as voltage regulators; BD137/BD138 and onsemi PNP codes were untyped (#200, #209).
- `LM337` was typed as an op-amp; `LM2903`, `LM386`, `LM3914` were typed as op-amps (#196, #200). LM339/LM393 still answer `OPAMP_TI` because there is no comparator type (#207).
- JST connector forms such as `B4B-XH-A` had no type and the lookup said diode (#205).
- 1.0 scores for different MRS16 values (`5119` vs `5129`), different PTN termination letters, and BD139 gain groups (#204).
- A wrong Cree C503B truth-row reason (the pair differs in intensity bin, not viewing angle) (#204).

### API check against 26.12.0 (src/main, `javap -public`)
BREAKING (3 items, all compile-time):
1. `OpAmpCharacteristics(Function, InputType, boolean, boolean, boolean)`: public constructor removed; the class now has a private constructor and only static methods (#192).
2. `OpAmpCharacteristics.extractBaseFamily(String)`: public static method removed (#192).
3. `CapacitorPartNumberDecoder.Decoded`: canonical record constructor changed from 4 to 5 arguments, new accessor `tolerancePercent()` (#193). Only code that constructs `Decoded` itself is affected; accessors are unchanged.

ADDITIVE: new public classes `PartFamilyTypes`, `PinSignature`, `PinSignatures`, `PinCompatibility` (with nested types), the `netcheck` package, `PackagingRules`, `BroadcomPlcc2`, `CreeXLamp`, `CreeXLampCodes`, `OpAmpOrderables`, and the decoders for LED, logic IC, op-amp, voltage regulator, sensor and connector; `PackagingSuffix` became public and gained `base`, `Rule.tail`, `Rule.replacement`; `ResistorValueExtractor.tolerancePercent`, `tcrPpm`, `terminationCode`; `Decoded.tolerancePercent`. No public enum constant or public field was removed or changed, and no public constant value changed.

Not API: four non-public nested types disappeared (`OpAmpSimilarityCalculator$OpAmpChars` and its two enums, `SensorSimilarityCalculator$SensorFamily`). `OpAmpCharacteristics.fromMPN`, `calculateSimilarity`, `areEquivalent` and `isSameFunction` keep their signatures but now delegate, so their results changed (behavioural).
Limits: signatures only, from javac plus `javap -public` on both trees. It does not see behaviour, annotations such as `@Deprecated`, resource files, `module-info` exports (unchanged in the diff), or protected members beyond a `-protected` spot check (no change). Binary and source compatibility were not tested against a real consumer.

### Behaviour changes that the API check cannot see
Scores and detected types changed even where no signature did. Examples are from the PR bodies (golden-master pairs, own corpus):
- Op-amps: the dual-op-amp boost is gone. LM358/MC1458 now 0.0 (no document says any two op-amp device numbers are pin-compatible) and LM358/TL072 0.900 to 0.380 (#192). LM358AN/LM358D 0.977 to 0.0 because the vendor suffix is in no document read (#192).
- Voltage regulators: LM7805/LM7812 and LM7805/LM7905 0.30 to 0.00; LM317/LM317K 1.0 to 0.0; LM7805MP/LM7805T 0.956 to 0.0 (#191).
- Logic: 74HC00/74LS00 0.903 to 0.74 (technology held); CD4001BE/CD4001BM 0.974 to 0.74; bare `74HC` prefix against a part 1.0 to 0.0 (#194).
- Tolerance: ERJ 5% to a 1% Vishay/Yageo part 0.99 forward and 0.0 reverse; bare `10K` against a full part number 0.67 to 0.0 (#193).
- Sensors and connectors: BME280/BMP280 0.9 to 0.0 (#205). TE `1-292161-0` vs `1-284392-0` (2.00 mm header against 3.81 mm terminal block) no longer scores 1.0 (#205).
- Resistors: MRS16 `5119` vs `5129`, ERJ-3EKF1001V/1011V, RC0603FR-0710K/10K1 1.0 to 0.0 (#204). Transistors: BD139-10 vs BD139-16 held at 0.74; BC547 A/B/C and BC337/BC807/BC817 gain groups change the same way (#204).
- LED: the generic calculator is replaced; vendors the decoders do not read now score 0.0 (#201). Held-out LED recall went from 11/29 to 0/29 and held-out LED FE from 8/88 to 0/88 (#201), and #206 did not recover it (still 0/29).
- Packaging-only suffixes (tape and reel, finish) no longer separate parts where a cited ordering document says so: development recall 347/756 to 529/756, held-out 124/335 to 168/335 on the hard rows, with held-out FE unchanged at 57/798 (#199). Cross-vendor example: SN74HC00DR vs MC74HC00ADR2G 0.0 to 1.0 (#196).
- Type detection (#196, #200, #209): newly typed LM340, LM1117, AMS1117, LD1117, LM2940, LM2937, LM2596, LMV321/324/358, MCP6001/2/4, TI SN74/SN54, CD74HC/HCT, onsemi MC74, passive vendor families (RK73H, MCR, RMCF, WR, TNPW, PTN and others), BD135 to BD140, LED families. LM337 moves from `OPAMP_TI` to `VOLTAGE_REGULATOR_LINEAR_TI`; MRS16/25 from capacitor to resistor; LM2903, LM386, LM3914 to a null type (formerly `OPAMP_TI`); RN73H from transistor to resistor. Pairs that scored 0.0 because a part was untyped can now score high, and 20 golden pairs rose from 0.0 to 1.0 in #196 (mostly the same part with a packing suffix).
- Some directional pairs count as false equivalences on the symmetric truth labels; the PR bodies list them as one-way-valid replacements (a tighter tolerance, higher voltage, brighter LED bin), for example BD135 to BD139 0.9863 and BD139 to BD135 0.0 (#207).

Measured on the own truth set at 0.75, hard rows, development / held-out (PR #209, the last merge): false equivalences 151/1,988 and 48/865, recall 594/794 and 173/338 (about 51% held out). The figures at the 26.12.0 tag are not recorded in one place; the per-PR tables above show each step.

### Migration
- Replace `new OpAmpCharacteristics(...)` and `OpAmpCharacteristics.extractBaseFamily(...)` with `OpAmpPartNumberDecoder.decode(mpn)` and `OpAmpSimilarityCalculator`. Expect `OpAmpCharacteristics.fromMPN` to return null where no cited document gives the channel count.
- If you construct `CapacitorPartNumberDecoder.Decoded`, pass `tolerancePercent` as a fifth `OptionalDouble` (use `OptionalDouble.empty()`).
- Re-run any tests that pin an equivalence score or a `ComponentType` for these families: op-amps (LM358, MC1458, RC4558, TL072/TL082, NE5532), 78xx/79xx regulators, 74-series logic, LEDs, sensors, connectors, resistors and capacitors with tolerance letters, BD13x transistors, and any vendor-prefixed logic or regulator name. Old "same family" or "dual op-amp" equivalences now score 0.0 or 0.74.
- If you depend on a part that used to score above 0.75 but is not in a decoder (an undecoded vendor suffix, an LED from an unread vendor), it now scores 0.0 (unknown is a mismatch).
- Consumers who relied on `MPNUtils.getComponentType` returning null or a wrong type for the families above will see the corrected type.

## [1.0.0] - 2026-01-11

First major release of lib-electronic-components library.

### Features

#### Manufacturer Handler Testing Framework
- Added comprehensive test suite for manufacturer handlers using parameterized tests
- Created manufacturer-agent skill for automated handler test generation
- Added handler tests for 20+ manufacturers:
  - **Batch 1**: TI, Atmel, ST
  - **Batch 2**: NXP, Infineon, Microchip, Maxim, ON Semiconductor
  - **Batch 3**: Murata, Vishay, Panasonic, Kemet, Yageo, Samsung, TDK, Rohm, Nordic, Espressif

#### New Skills and Documentation
- Added manufacturer skills in `.claude/skills/manufacturers/` for:
  - TI, Atmel, NXP, Infineon, Microchip, Maxim, ON Semiconductor
  - Murata, Vishay, Panasonic, Kemet, Yageo, Samsung, TDK, Rohm, Nordic, Espressif
- Added architecture skill with refactoring guidance
- Added Claude Code documentation and component skills
- Added Git workflow policy documentation
- Added handler test learnings and cleanup checklist

#### MPN Utilities
- Added `MPNUtils.findMPNInText()` for extracting MPNs from text strings
- Improved package code extraction across all handlers
- Enhanced component type detection

### Bug Fixes

- **Fixed circular dependency in EspressifHandler** - Removed `EspressifComponentType.values()` loop that caused initialization issues
- **Fixed deterministic handler ordering** - Resolved flaky tests caused by non-deterministic handler iteration
- **Fixed TIHandler suffix ordering bug** - Corrected package code extraction for TI components
- **Fixed ComponentType.getManufacturer()** - Added explicit mapping to avoid fragile string matching

### Refactoring

- Cleaned up TIHandler and introduced PackageCodeRegistry
- Reduced technical debt in package code extraction and type detection
- Improved handler initialization patterns

### Dependencies

Updated to latest versions:
- JUnit Jupiter 6.0.2
- Jackson 2.20.1
- Guava 33.5.0-jre
- Commons IO 2.21.0
- Commons Compress 1.28.0
- SLF4J 2.0.17
- ModelMapper 3.2.6
- Maven Compiler Plugin 3.14.1
- Maven Surefire Plugin 3.5.4

### Test Improvements

- 21 of 58 handler classes have a test class
- Tests use documentation pattern (System.out.println) for behavior that varies
- Tests use assertions for stable methods (extractPackageCode, extractSeries, null handling)

---

## [0.8.1] - Previous Release

See git history for changes prior to 1.0.0.
