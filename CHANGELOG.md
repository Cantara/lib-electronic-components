# Changelog

Entries for 1.0.0 and for 26.12.20 are documented in this file. Releases in between (10.x to 26.12.0) are in the git history and HISTORY.md.

For detailed technical notes, implementation patterns, bug analyses, and learnings, see:
- **[HISTORY.md](HISTORY.md)** - Chronological timeline with technical details
- **[.docs/history/](.docs/history/)** - Deep dives into bugs, handler patterns, and architectural decisions

## [Unreleased]

### Added

- **Regulator families (`VoltageRegulatorPartNumberDecoder`).** Each family is read from its manufacturer's ordering
  document, fetched and read for this change. Only names printed there decode.
  - **TI LDOs:** `TLV758P` (500 mA, adjustable), `TLV755P` (500 mA), `TPS731` (150 mA), `TLV733P` (300 mA) and
    `TLV700` (200 mA), from each package option addendum and device nomenclature table. Voltage codes: two digits
    = d.d V, three = d.dd V, `01` = adjustable where the table says so. All are -40..125 C.
  - **TI buck:** `TLV62569` (2 A, adjustable). Its power good version `TLV62569P` is a series of its own.
  - **Diodes Incorporated `AP2127`** (300 mA, -40..85 C), with a `PackagingSuffix` rule for `TRG1` (the table's tape
    and reel and green codes).
  - **onsemi `NCP115A` and `NCP115C`** (300 mA, normal and slow slew rate, -40..85 C).
  - **What does not decode:** names the tables do not print stay unknown, e.g. `TLV75533PDCKR`, `TLV70033DBVR`,
    `TLV62569PDBVR` (the P version is printed in DRL only), the automotive `TLV73312PQDRVRQ1`, `TPS73233DBVR`, and
    `NCP115AMX330` without its shipping code.
  - **Package names:** the 5-pin SOT-23 is written `SOT-25`, as the AP2112 document names it. TLV755P's DYD, a SOT-23
    with a thermal pad, is a package of its own.
- **Types (`PartFamilyTypes`).** The six TI families were untyped, so any pair of them scored 0.0. They are now typed
  `VOLTAGE_REGULATOR_LINEAR_TI` / `VOLTAGE_REGULATOR_SWITCHING_TI`. The rules match the family name, the voltage
  digits and what follows them, because TI's voltage digits follow the family name directly.
- **Scores:**
  - another quantity or a named suffix of the same device: 1.0;
  - another voltage: 0.0;
  - another package, series, slew rate or the power good variant: held at 0.74.
- **Found by:** lib-pcb's board test plan, which reads regulators from board files. These are the regulator families
  most used on its corpus of open-source boards that this library did not decode.
- **Tests:** `VoltageRegulatorNewFamiliesTest` (45 cases). 10 development and 8 held-out truth rows, split by
  document; 26 TLV755P rows were already in the development set. 200 golden-master pairs appended, with no existing
  row changed. Development set, voltage_regulator, at 0.75: recall 76/92 (was 71/87), false equivalence 0/243.
- **Truth baseline:** the regenerated `baseline-report.md` also records an op-amp change that main's committed report
  had not caught up with: `MCP6001-I/OT` against `MCP6001T-I/OT` is now a missed equivalent, from #224, which made
  `MCP6001-I/OT` decode empty. Unchanged main gives the same line.

### Fixed

- **Value texts (`ComponentValueStandardizer.standardize`, `ParametricSearch`).**
  - `standardize(value, type)` now reads the letter as the decimal point in either case: `4k7` and `2r2` (only
    `4K7` was read), and `4u7`, `4n7`, `2p2` and `4µ7` for capacitance and inductance (not read before).
  - It reads the micro sign U+00B5 as well as the Greek mu U+03BC.
  - A unit or letter that is not the type's gives no value. Before, `100nF` asked for as a resistor was 100 nano-ohm,
    and `4u7` as a resistor is now no value either.
  - A call without a type reads the number with no unit. Before, it threw a `NullPointerException`, which
    `ParametricSearch` swallowed.
  - `ParametricSearch` reads `4k7` as 4.7k; before, it took 4k and dropped the 7, so a `>= 4.5k` filter missed a
    4k7 part.
  - Text around a value (`10K, 0402`, `4.7uF 16V`) is still no value, as before.
  - Found while lib-pcb read component values from board files. `ComponentValueNumericTest` is the first test of
    `standardize` and covers each case.
- **`MPNUtils.getManufacturer` no longer guesses a maker from the prefix for numbers that many makers sell.** 1N and 2N (JEDEC), 2SA/2SB/2SC/2SD (JIS), BC8xx (Pro Electron), MMBT/PN/P2N 2222 2907 3904 3906, BSS138, BSS123, BSS84, BS170, BAT54, BAS16, BAV99, BAV70, LM317, LM324, LM339, LM358, NE555, TL431, TL072, TL082, TIP120, TIP125 and SMAJ now answer `UNKNOWN` (1N4148 used to be VISHAY, LM317 TI, MMBT3904 GOOD_ARK, BSS138 INFINEON). Each rule names the datasheets or registry it was read from (`MultiSourceNumbers`).
- **Wrong prefix guesses now answer `UNKNOWN`** for Yageo-style `CC0402...` MLCC numbers (were TI), `MCP...` (were ON_SEMI), `SMBJ`/`SMCJ` (were JST), purely numeric connector numbers (were JINLING, AVX, MOLEX), BAT/BAS/BAV numbers (default VISHAY), and TDK-style `C1005X5R...` numbers (were KEMET). `ManufacturerNumberingRules` records what each was checked against.
- **Numbers a maker's own document defines now name that maker:** Vishay Siliconix `-T1-E3/-GE3/-BE3` (was SILICON_LABS), Vishay ILD2xx optocouplers and NTCS0402E3 thermistors, Osram SFH (was SEOUL_SEMI), ST LD1117 and LSM303C, SiTime SiT (was SILICON_LABS), Renesas AT25DF/SF/XE/SL/QL (was MICROCHIP), Allegro A13xx/A39xx/A49xx with the -T suffix (was KEMET), TI LP2985, LP5907, TCA9548A, TPD2E001, ADS1115, KEMET X7R `C1206C106M4RACTU`, JST contacts `SXH-001T-P0.6`, Bourns PEC11R.

### Migration

- `getManufacturer` answers `UNKNOWN` more often. `ComponentManufacturer.fromMPN` is unchanged: it selects the decoding family that type detection, package, series and similarity depend on, so 1N4001 still decodes DO-41 and still scores against 1N4002. Code that treated `fromMPN` as "who made it" for these numbers should call `getManufacturer`.
- Golden master: 372 rows changed, all in the `mfr` column; no other column changed.

## [26.12.22] - 2026-12-21

Fixes from the independent review of the 26.12.20 tag (PRs #217 to #224); the corrections to the evaluation claims are under 26.12.21 below. Every fix has a test and, where scores changed, the changed golden-master rows were inspected one by one; the PR bodies list them. Maven was not run by the author; the CI result of each PR is the check. Several fixes make scores lower or stricter, so consumer tests that pin the old scores can fail (see Migration).

### Fixed

- **MCP600x (#224).** Only the orderable forms of Microchip DS20001733L decode: MCP6001 requires the T (LT or OT); the dual and quad take the T only with the packages the document lists; no T with PDIP. `PackagingSuffix` no longer strips the T of MCP6001T, and strips it for MCP6002/4 only with those packages. MCP6001-I/OT, MCP6002T-I/P and MCP6004T-I/P now decode empty.
- **Capacitors (#221).** Two different decoded capacitances are different parts (0.0, as for resistors). A replacement rated below the original's voltage is held at 0.74 (500 V to 450 V scored 0.95). Samsung CL, Kyocera AVX MLCC (including X7R with packaging digits) and Vishay 293D are now decoded in the similarity path; before, the packaging base was stripped before decoding, so GRM188R71H104KA01D vs CL10B104KB8NNNC scored 0.0 and now scores 1.0 (same 100 nF, 50 V, X7R, 0603 part).
- **Logic, regulators, op-amps (#220).** The logic decoder no longer truncates long function numbers (SN74ABT162244 vs 162245 and MC74HC4051 vs 4053 scored 0.74). LM2940IMP and LM2937IMP (SOT-223) decode -40..85 C as TI states. Regulator families with an ordering table decode only the names the table prints; unlisted grade/package/voltage combinations are unknown. LM1117, AMS1117 and LD1117 are separate series (cross-vendor pairs scored 1.000, now held at 0.74). The LM158/258/358 and LM124/224/324 input stage is no longer taken from ST datasheets. An op-amp bare device name against an orderable is held below the minimum (was 0.939).
- **Resistors, diodes, transistors, entry point (#219).** Zener tolerance grade is compared directionally (looser does not replace tighter); the bare 1N52xx number no longer decodes. BAT42 and BAT43 are held at 0.74 both ways. TO-92 lead order, hFE scheme across type numbers and the low-noise class gate transistor replacement (held at 0.74); TIP29 to TIP42 are typed as transistors. Vishay CRCW decodes the TCR letter and only the tails of doc 20035; Panasonic ERJ decodes only the series the two cited documents explain; EIA multiplier digits above 6 decode empty; 0 ohm has no tolerance. Walsin WR J (AEC-Q200) is no longer a packaging code. `MPNUtils.calculateSimilarity` trims, scores the same text ignoring case 1.0, scores blank input 0.0 and caps pairs reduced to a base by packaging rules of two different manufacturers at 0.74. The 78xx/79xx, LM317 and 74xx type special cases claim only documented shapes.
- **Sensors, LEDs, connectors (#218).** TMP117M (0..85 C) no longer replaces TMP117N or the plain part. Cree XLamp white parts carry the chromaticity kit and must agree; XM-L2 CRI is read from the kit number. C503B amber wavelength-bin kits and Broadcom PLCC-2 chip devices must agree. Samtec TSW: tin no longer replaces gold; -LA decodes as right angle. MPU6050/MPU6000 are no longer typed as capacitors; JST names with (LF)(SN) and LM35H/Z/T/MX are typed. The C503B rule no longer cites alldatasheet.com. `CreeXLampCodes` documents that it is a subset (588 of 816 white codes) and that its generating script is not in the repository.
- **Pin signatures and netlist check (#217).** LM2596 fixed vs adjustable output is pin class D and NOT_PIN_COMPATIBLE. `NetlistCheck` returns UNKNOWN on the tab when the design has no tab pad and the tab functions differ. AP7311 codes without the W package letter have no pin signature. Pin rules for AP7333, MCP1700, LM1117, L78 and LM2596 accept only the voltage codes the cited documents list. SN74HC138NS and SN74HC595NS (SO-16) have signatures. Pin-compatibility rows covered by a signature went from 164 to 163 (141 to 140 agree).

### Migration

- Expect lower scores, not higher: unlisted regulator names, different capacitances, lower-voltage capacitors, looser zener grades, cross-vendor 1117 pairs and several transistor pairs now score 0.0 or are held at 0.74. Held-out recall for regulators may fall; it was not measured.
- Typing TIP29 to TIP42 as transistors adds one-way "false equivalences" in the development set (transistor false equivalence at 0.75: 10/217 to 26/217, recall unchanged 67/82): a higher-voltage part replacing a lower one scores 0.986 while the symmetric labels say not equivalent, the same artefact as BD135 to BD139. On the held-out set transistor false equivalence at 0.75 went 7/82 to 11/82 with recall unchanged (aggregates only; measured against baselines taken in other worktrees, not a clean main run).

### Changed

- **Truth set (#223).** The two truth-set validators that were report-only now fail the build. To make the data pass, 93 held-out rows whose normalised source document is also a development document (the onsemi cross-reference tool and one JST detail page) were moved to the matching development files, and one held-out row whose pair is already in the development set was dropped; no labels were changed. `heldout-xvendor.tsv` no longer exists (all 88 of its rows were on the shared document), so the held-out set has no cross-vendor rows. Measured at threshold 0.75 on the hard rows after #217 to #221 and this move (development / held-out): false equivalences 159/1,994 and 53/859, recall 600/794 and 175/338. Not comparable one to one with the 26.12.20 figures, because the sets changed.

### Not fixed

- Wuerth/Molex 74-prefix strings (744043100 and similar) still reach the logic handler and type as IC.
- Different Panasonic ERJ series that share size, tolerance and power rating compare equal.
- Seven "part numbers no document lists still decode" sub-items (ASMT, HSMN colour bins, TMP117 RG4, TSW 99/201, SSW RE, Harwin finish, LG M676) and the JST circuit counts (pages return 403).
- Molex and Amphenol are not decoded (hosts unreachable).

## [26.12.21] - 2026-12-21

Release 26.12.21 (tag `lib-electronics-components-26.12.21`) contains #214, #215 and #216. Published to https://mvnrepo.cantara.no/content/repositories/releases/ (not Maven Central). 26.12.20 has a concurrency bug on first use; use 26.12.21 or later.

### Fixed

- First concurrent use no longer throws (`ComponentManufacturer` publishes one immutable state with a single volatile write; `ManufacturerHandlerFactory.initialized` is volatile). Covered by `FreshJvmStateConcurrencyTest` (a race test: it failed on the old code on its one run, not on every run).
- Case conversions use `Locale.ROOT` (632 calls in 143 files); under a Turkish default locale `I`/`i` no longer change meaning. `RobustnessTest` runs under tr-TR; it has not been shown to fail on the old code.
- `MPNUtils` guards inputs longer than 128 characters (longest in the corpus is 39): similarity is 0.0, or 1.0 for identical strings. This avoids the stack overflow; the regex recursion itself is not removed.
- A malformed row in `ti-orderable-packaging.tsv` is skipped and logged, and a missing file disables only the TI rules.
- `module-info`: `lib.netcheck` is exported and opened to `tools.jackson.databind` (compiled with plain `javac`; Maven and jlink images were not built by the author).
- `ManufacturerHandlerFactory` lists all 137 handler classes explicitly (no class path scan), and a test guards drift.

### Corrections (2026-12-20)

Corrections to what the 26.12.20 entry and release notes say about the evaluation, from an independent review of the 26.12.20 tag. The 26.12.20 entry below is left as published; where it conflicts with this section, this section applies. The "about 51% held out" headline in the 26.12.20 entry is withdrawn as a generalisation figure: see the first two bullets. Counts were re-run on the 26.12.20 tree (hard rows, threshold 0.75, development / held-out) unless marked.

- **Held-out contamination.** 332 of the 1,203 hard held-out rows cite a document that `src/main` also cites (44 of 189 distinct held-out URLs, matched after normalising scheme, host case, `www.`, query and fragment). The 26.12.20 text disclosed this only for sensors and connectors. Held-out recall is 94/114 on those rows and 79/224 on the rest; the pooled 173/338 is not a generalisation figure, 79/224 (35%) is closer to one. The packaging-suffix gain claimed for #199 on held-out (124/335 to 168/335) is partly a lookup of tables extracted from held-out documents (`ti-orderable-packaging.tsv`).
- **What recall measures.** About 93% of hard EQUIVALENT rows are packaging-only (keyword count over the reason column: 752/794 development, 327/338 held-out; a heuristic). Recall is mainly recognition of packaging and finish suffixes. Cross-vendor rows are excluded from the headline; recall there is 17/116 development and 9/64 held-out.
- **False equivalence exists only at 0.75.** Scores are held at 0.74 by construction (`GatedSpecScore`, one hundredth under the report threshold), so 0.74 means "same family, not a drop-in". At a cut of 0.70 the counts are 528/1,988 (development) and 170/865 (held-out), against 151/1,988 and 48/865 at 0.75. At 0.50 they are 540/1,988 and 173/865. A consumer cutting at 0.70 gets the first figures.
- **False-equivalence counts depend on row order.** Labels are symmetric, scoring is one-way and only `(A, B)` is scored. 219 of 3,389 development and 52 of 1,481 held-out pairs score differently in the two orders. The truth-set README no longer tells authors to put the looser part second.
- **Held-out is not outside the development loop.** 63 hard held-out pairs have committed golden-master scores (`golden/corpus-pairs.txt`, `golden/baseline/pairs.txt`), and HISTORY.md records per-PR held-out fractions.
- **Third-party mirrors.** Distributor, university and hobby-shop hosts supply 472 of the 1,203 hard held-out rows (39%) and about 30% of the hard development rows (hosts classified by hand).
- **Pin compatibility 141 of 164 is an in-sample fit.** `PinSignatures` was written from the same documents the `compat-pairs.tsv` labels were read from, and `PinCompatibilityTest` pins the figure by assertion. It is not an accuracy estimate for other parts; there is no held-out compat set.
- **Provenance statements in `truth/README.md` covered about half of the set** (457 URLs and 2,499 rows at the time of the check; the set now has 679 distinct URLs and 4,870 rows). Which later rows were content-hashed or independently relabelled is not recorded. The README now says so.
- **Validators.** The dev/held-out split was checked by exact URL string. It is now also checked on a normalised URL and for pairs present in both sets; see the test notes in `truth/README.md`. A test named `everyTypeHasBothLabelsOrIsExplained` did not check labels and has been renamed.

### Migration (additions for 26.12.20)

- `ComponentType.fromMPN` changed in 26.12.20 and the entry above does not list it. It does not consult `PartFamilyTypes`, so it now disagrees with `MPNUtils.getComponentType` for re-typed parts: LM337 and LM1117 (`fromMPN` IC, `getComponentType` VOLTAGE_REGULATOR_LINEAR_TI), LM2903, LM386, LM3914 (IC against null), MRS16000C5119FCT00 and MRS25000C1003FCT00 (GENERIC against RESISTOR), AMS1117-3.3 (IC against VOLTAGE_REGULATOR). Not yet fixed. Use `MPNUtils.getComponentType` with a null check where you need the corrected type.
- `MPNUtils.getManufacturer` disagrees with the new type for parts this release re-typed (LTST-C190KRKT: LED_SMD_LITEON with manufacturer ANALOG_DEVICES; TMP36GT9Z: TEMPERATURE_SENSOR_AD with TI; RN73H2ATTD1002B25: RESISTOR with TOSHIBA; BD139: TRANSISTOR with ROHM). The manufacturer values are the same as in 26.12.0; the type side changed. Not yet fixed.
- The deprecated `OpAmpCharacteristics.calculateSimilarity` and `areEquivalent` no longer check that the inputs are op-amps: identical non-op-amp strings (`LM7805`/`LM7805`, `10K`/`10K`) now give 1.0 (0.0 in 26.12.0); `areEquivalent(null, null)` and `areEquivalent("LM3914", "LM3914N")` went from true to false.
- Six consumer-pinned pairs changed between 10.7.3 and 26.12.0, not between 26.12.0 and 26.12.20, so the 26.12.20 entry does not cover them (score 10.7.3 / 26.12.0 / 26.12.20): IRF530 vs STF530 1.000 / 0.000 / 0.000; 2N2222 vs PN2222 0.900 / 0.333 / 0.333; 1N4733A vs 1N4733 1.000 / 0.000 / 0.000; W25Q32 vs W25Q64 0.934 / 0.267 / 0.267; GRM188R71H104KA93D vs C0603C104K5RACTU 0.598 / 1.000 / 1.000; CRCW060310K0FKEA vs CRCW06031K00FKEA 0.329 / 0.000 / 0.000. MOSFET, small-signal BJT, diode, memory and capacitor-cross-vendor scores changed with them.
- Consumer tests that pin old equivalences will fail. Measured on 26.12.0 / 26.12.20: LM358N vs LM358 0.977 / 0.000 and LM358 vs MC1458 0.977 / 0.000 (both 0.977 in 10.7.3). Decide per pinned pair whether the consumer (for example elprint-commons) still wants it treated as an alternative before bumping.
- The `netcheck` package is not exported in `module-info.java`, so modular consumers cannot compile against `NetlistCheck`, `NetlistResult`, `PadRecord` or `PinVerdict`; classpath consumers are not affected. Fixed in 26.12.21 (`lib.netcheck` is exported and opened to `tools.jackson.databind`).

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
