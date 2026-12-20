# Golden master

A characterization test. `GoldenMasterTest` captures what the library answers today over a committed corpus and
compares it, file by file, with the committed baseline in `baseline/`. It records wrong answers too: it is **not** a
statement that the answers are right. It covers only the committed corpus.

## The rule

- **A refactor PR shows zero diff.** The test passes without touching `baseline/`.
- **A behaviour-changing PR shows an explained diff.** Every changed row is named by its cause in the PR text, the
  baseline is updated in the same PR, and a reviewer has read the diff.
- **An unexplained diff blocks the merge.** Do not update the baseline to make the test pass.

## What is recorded

| File | Rows | Content |
|------|------|---------|
| `baseline/columns-pure.txt` | one per part number | manufacturer (`MPNUtils.getManufacturer`, `ComponentManufacturer.fromMPN`), `normalize`, the types `MPNUtils.matchesType` accepts, `ComponentTypeDetector.determineComponentType` / `determineSpecificType`, `ComponentType.fromMPN`, `MPNUtils.getComponentType`, `getMatchingTypes`, the predicates (`isAnalogIC`, `isDigitalIC`, `isMosfet` in both classes, `isResistor` ... `isCrystal`), `stripPackageSuffix`, `getPackageSuffix`, manufacturer package and series, `findMPNInText` |
| `baseline/columns-cursor.txt` | one per part number | columns that go through `getManufacturerHandler`, which used to move the shared cursor: handler, `getPackageCode`, series, the cursor after each call, and the type, matching types and text search computed after the lookup. Kept as a regression guard, see "The cursor" below |
| `baseline/pairs.txt` | one per pair in `corpus-pairs.txt` | `MPNUtils.calculateSimilarity` as 6 decimals in both directions, `isEquivalentMPN`, and the direct score of every public calculator that applies to a type the detector matched for either part at top specificity (the detected type and the candidates the tie-break rule did not pick, so those calculators stay covered). The `calc.Resistor` and `calc.Capacitor` columns carry the decoded values: `ResistorValueExtractor` (Vishay CRCW, Yageo RC, Panasonic ERJ, RKM and EIA codes, jumpers, case sizes) and `CapacitorPartNumberDecoder` (every Murata GRM size, voltage and temperature code, the R-decimal and 3-digit capacitance codes, every KEMET voltage code, dielectric and multiplier digit, including 9 and 8) through `GatedSpecScore`. The `calc.Diode` column carries `DiodePartNumberDecoder`: neighbours inside every rectifier, Schottky, signal and registered zener table, the same voltage across families, spelled zener voltages across BZX55, BZX84 and BZX85, ordering suffixes, decoded against undecoded. The `calc.Memory` column carries `MemoryPartNumberDecoder` (Microchip 24/25/93, Atmel AT24C/AT25, Winbond W25Q, Macronix MX25: every device, package, voltage and option code of its tables) through `GatedSpecScore`. The `calc.OpAmp` column carries `OpAmpPartNumberDecoder` (the TI orderable tables of LM358/LM324/TL07x/TL08x/NE5532/NE5534/LMV3xx/OP07, the onsemi LM358 ordering table, Microchip MCP6001/2/4: channel count, input stage, supply range, temperature grade, package, tube against reel, E4 and G4 variants, undecoded parts) through `GatedSpecScore`. The `calc.LED` column carries `LEDPartNumberDecoder` (Kingbright, Broadcom HSMx and HLMP, Vishay VLM and TLC, Cree C503B, Osram M676, Rohm SML-D12, Everlight 19-217: colour family, package, viewing angle, intensity bin, packaging codes) through `GatedSpecScore` The `calc.Sensor` column carries `SensorPartNumberDecoder` (TI LM35, TMP117, LM75B, Maxim DS18B20, Bosch BME280/BMP280/BMP180, Sensirion SHT3x-DIS, ADXL345, LIS3DH, ACS712, ADI TMP36, InvenSense MPU-6050/6000: measured quantity, interface, package, accuracy grade, supply range, full scale) and the `calc.Connector` column `ConnectorPartNumberDecoder` (TE Buchanan and AMP CT, Samtec TSW/SSW, JST XH/PH/SH/GH/ZH, Harwin M20-999: pitch, pin count, rows, gender, mounting, orientation, plating), both through `GatedSpecScore` |
| `baseline/handlers.txt` | one per handler | the declared component types and manufacturer types |
| `baseline/bom-json.txt` | one per fixture | the JSON of five `BOMEntry` / `BOM` / `PCBABOM` fixtures built in code, and whether a read-back gives the same JSON. Catches class names, property names and ordering in persisted data |

An exception thrown by a library call is recorded as `ERR:<ExceptionClass>`, so a change from exception to value
(or back) shows as a diff.

## Why the capture is deterministic across JVMs

`Set.of` iteration order changes from one JVM run to the next, and several type lookups used to return "the first
match in a set": `MPNUtils.getComponentType`, `ComponentTypeDetector.determineComponentType` (a fold with a non-total
`isMoreSpecific`), `determineSpecificType`, the LM358 op-amp rule, and everything built on them (`matchesType` for
base types, the predicates, `calculateSimilarity`, which picks a calculator from the detected type).

These lookups now collect their tied candidates and let `TypeTieBreak` pick one by rule (descendant in the base-type
chain, longer name over the name it extends, a table of measured tie families, declaration order). The answer is a
function of the part number, so the capture records the real, single answer. No row is exempt from the comparison and
no JVM sampling is needed.

The capture still mirrors the lookups (`mpnUtilsCandidates`, `detectorExpected`, `mostSpecific` in
`GoldenMasterCapture`): it collects the candidates itself, applies the same `TypeTieBreak` rule and requires the real
answer to be equal. It also requires the real answer to be one of the answers the old order-dependent code could give
(`detectorPossible`), so the rule can narrow the answers but not add new ones. If either check fails the capture stops
with "mirror diverged", which means production changed in a way the mirror does not follow. Update the mirror in the
same PR.

`{A|B}` (a sorted set of tied candidates) is left in two columns only, `mfrPkg` and `mfrSeries` (and `pkgCode`
in the cursor file): `JSTHandler.extractSeries`, `ASMediaHandler.extractPackageCode` and
`GoodArkHandler.extractPackageCode` still return the first matching entry of a `Map.ofEntries`. A fix in those handlers
turns `{A|B}` into `A` for those rows.

`TieBreakDeterminismTest` checks the same property without the baseline: it starts three JVMs with default options and
requires the same documented answers from all of them for part numbers of every measured tie family.

## Hermetic capture: a fresh JVM, no JVM options

`PatternRegistry` used to keep patterns in `HashSet<Pattern>` and `HashMap<Class|ComponentType, ...>`, which iterate
in identity-hash order. Four handlers (TE, LogicIC, Murata, TDK) use `registry.getPattern(type)`, the *first* pattern,
in `matches`, so their answers depended on how the JVM hands out identity hash codes. The registry now iterates in a
defined order (types in declaration order, handler classes and patterns in registration order), and `getPattern`
returns the first registered pattern.

The capture used to be started with `-XX:+UnlockExperimentalVMOptions -XX:hashCode=2` (every identity hash is 1) to pin
that order. After the registry order was fixed, 12 captures in fresh JVMs without the option were byte-identical to
each other and to the pinned baseline, for all five files, so the option changed no row of this corpus. It has been
removed: the capture now runs with default JVM options, and a JDK that rejects an experimental flag can no longer
fail the test.

A fresh JVM is still needed: static state from other tests in the same JVM (which registry initialised first, where
the shared handler cursor stands) changed 17 rows in a full test-root run when the harness was written.
`GoldenMasterTest` starts that JVM itself. The capture code makes no library call before `capture()` starts, so
first-touch order is the same everywhere. Do not add library calls to the test class.

One order is still not defined by the library: `KemetHandler` registers its size-specific ceramic patterns in a loop
over a `Set.of`. No answer in this corpus depends on it (`getPattern` returns the pattern registered before the loop).

## The cursor

`PatternRegistry` keeps one mutable "current handler class". It used to be shared state on the read path:
`getManufacturerHandler` (and so `getPackageCode`) moved it and the default `ManufacturerHandler.matches` read it, so a
result could depend on an earlier call (reversing the corpus changed hundreds of rows in an independent review), and
most handlers were matched against another handler's patterns.

Handlers are now matched with `PatternRegistry.matchesForHandler(mpn, type, getClass())`, which reads the handler's own
patterns and no shared state. Nothing on the read path reads or writes the cursor; it is only set while a registry is
filled. The deprecated `setCurrentHandlerClass` / `matchesForCurrentHandler` remain until the next major release.

`columns-cursor.txt` is kept as a regression guard. The capture still resets the cursor before every row and records
it after each lookup. In a correct baseline `curHandler` and `curPkg` have the same value in every row (the reset
value) and `mpnTypeAfter`, `matchingAfter`, `findInTextAfter` equal `mpnType`, `matching`, `findInText` of
`columns-pure.txt`. A diff that breaks either says the dependence is back. The file can be dropped when the cursor is
removed.

## Part families typed from numbering schemes

`PartFamilyTypes` (one rule per family, document URL beside each) is read before the manufacturer handlers by
`ComponentTypeDetector.determineComponentType` and `MPNUtils.getComponentType`, and by `TIHandler.matches`. The capture
mirrors it in `mpnUtilsCandidates`, `detectorExpected` and `computeDetectorPossible` (it calls the production table, whose
rules have their own test, `PartFamilyTypesTest`). Parts of those families used to be typed null (similarity 0.0 before any
calculator ran) or, for LM337, as an op-amp.

## Shared scoring rules (consolidation)

One home for the rules that every calculator used to repeat: `GatedSpecScore.sameText` / `SAME_PART` (same text is 1.0),
`GatedSpecScore.holdBelowMinimumIf` (held at profile minimum minus 0.01, 0.74 for 0.75), `PackagingSuffix` (a suffix is
dropped only if a cited manufacturer ordering table lists it for that device family) and `UndecodedPartScore` (capped
string score, 0.0 when the two parts are detected as different component families). The refactor commit that moved the
first two showed zero golden diff; the commit that added the last two changed 181 `pairs.txt` rows, every one from a
small positive cross-family score to 0.0 (see HISTORY.md).

## Corpus

- `corpus-mpns.txt`: one part number per line, sorted, no duplicates, ASCII, no personal data. It is every entry of the
  sorted source list of part numbers and similar literals found in the tests, except every fourth entry (a size cut so
  the baseline stays under about 5 MB). The file is committed so that adding a test elsewhere does not move unrelated rows.
- `corpus-pairs.txt`: tab separated pairs, generated from the corpus by `make-pairs.py` (same-family neighbours,
  skip-one neighbours, cross-type pairs by a fixed stride, the hostile pairs from the independent review probe and
  the survey notes, the decoder pairs, the transistor pairs and the memory decoder pairs). The header of the file says how many of each.
- Decoder coverage: `make-pairs.py` builds resistor and capacitor part numbers from small tables (every code in the
  decoders' tables, every notation, unreadable and truncated inputs, other vendors such as Samsung CL, tantalum T491,
  TDK) and pairs them: same value across vendors and notations, one decade apart, adjacent EIA values, other sizes,
  voltage in both directions, other dielectric, decoded vs undecoded, undecoded vs undecoded. The part numbers are in
  `corpus-mpns.txt`; `python3 make-pairs.py --decoder-mpns` prints them and the script stops if one is missing.
  The memory section (`memory_pairs`) does the same for `MemoryPartNumberDecoder`: supply range in both directions,
  neighbouring capacities, address pins, page size, package, factory option, cross-vendor, decoded vs undecoded. The
  memory part numbers added for it are left out of the neighbour and cross-type strides (`MEMORY_BEFORE` lists the ones
  that were in the corpus already), so adding them moved no other pair.
- MOSFET coverage: `make-pairs.py` lists every device and order code of `MosfetPartNumberDecoder` (a datasheet table)
  and part numbers it must not know (other devices with the same prefix, other packages, logic-level variants,
  suffixes no cited datasheet prints, other vendors) and pairs them: order code against device, every device against
  every other, unknown against known, unknown against unknown, MOSFET against other component types.
  To extend the decoders, extend the tables in `make-pairs.py`, merge the part numbers into the corpus, regenerate the
  pairs and the baseline.
- Transistor coverage: `make-pairs.py` appends transistor pairs after every other section (every type of
  `TransistorPartNumberDecoder` against the next one, NPN against PNP, lower and higher ratings, ordering suffixes,
  gain groups, undecoded types). Their part numbers are not merged into `corpus-mpns.txt`: the neighbour and cross-type
  sections index the corpus, so new corpus entries would move those rows. They therefore have pair rows only. - Voltage regulator coverage: `make-pairs.py` appends regulator pairs after the transistor pairs
  (`vreg_pairs`: every part of `VoltageRegulatorPartNumberDecoder`'s tables against the next one, voltage, polarity,
  fixed against adjustable, package, grade, buck against linear, the same spec across onsemi, ST and TI, ordering
  suffixes, unknown against known, unknown against unknown). Their part numbers are not in `corpus-mpns.txt` either.
  Regenerate with
  sections index the corpus, so new corpus entries would move those rows. They therefore have pair rows only.
  The tolerance section (`tolerance_pairs`, appended after the transistor pairs, pair rows only) pairs every tolerance
  letter of the Vishay CRCW, Yageo RC, Panasonic ERJ, Murata GRM and KEMET C tables against the others, letters no cited
  document lists, bare values against part numbers and cross-vendor pairs. `calc.Resistor` / `calc.Capacitor` are directional
  since the tolerance spec (second argument = replacement): a looser replacement scores 0.0 (resistor) or 0.74 (capacitor). Regenerate with
  `python3 make-pairs.py > corpus-pairs.txt` from this directory.
- Op-amp coverage: `make-pairs.py` appends `opamp_pairs()` after the transistor pairs: every pair inside each group of orderables of
  the decoded families, the groups against each other, E4 and G4 variants, undecoded parts. Their part numbers are not
  in `corpus-mpns.txt` (pair rows only).

## How to run

```bash
mvn test -Dtest=GoldenMasterTest                     # compare with the baseline (takes a few minutes)
GOLDEN_UPDATE=1 mvn test -Dtest=GoldenMasterTest     # rewrite baseline/ (or -Dgolden.update=true)
java -cp <test-classes:classes:dependencies> \
  no.cantara.electronic.component.lib.goldenmaster.GoldenMasterCapture /tmp/gm-out
```

`GoldenMasterCapture <dir> [stride [reverse]]` writes the five files to `<dir>` without comparing; run it in several JVMs and
`diff -r` the directories to check cross-JVM determinism. The total milliseconds are printed and never compared.

On a failure the test prints, per file, the counts (changed rows, rows only in baseline, rows only in actual) and the
first 40 differing rows as baseline versus actual, with the changed column names.

`GoldenMasterTest` also checks that a second JVM, capturing every 7th row and pair in reverse order, reproduces the full
capture's rows (rows do not depend on order or on earlier calls).

## Known limits

- It records wrong answers too. Zero diff means "unchanged", not "correct".
- It covers only the committed corpus and pairs. A change that only affects other inputs is invisible.
- Only public calculators and `MPNUtils` / `ComponentTypeDetector` / `ComponentType` / `ComponentManufacturer` entry points
  are captured. Matches of manufacturer-specific types the resolved manufacturer does not declare are not queried
  (checked false for the whole corpus when the harness was written).
- The capture is single-threaded on purpose. `ComponentManufacturer.getHandler()` publishes the handler before its
  patterns are initialised, so two threads using a manufacturer for the first time can see an empty pattern set
  (a two-thread capture gave `C55x -> UNKNOWN` in some runs and `TDK` in others). Do not parallelise the capture
  until that is fixed.
- The mirror of the type lookups is test code and must follow production changes to those lookups. It calls the
  production `TypeTieBreak.pick`, so it checks which candidates a lookup hands to the rule, not the rule itself; the
  rule has its own unit test (`TypeTieBreakTest`).
- LED coverage: `make-pairs.py` appends `led_pairs()` after every other section (every part of each decoded family against its neighbours, colour and package mismatches, angle, intensity bins in both directions, packaging codes, unknown against known, unknown against unknown). Pair rows only, the part numbers are not in `corpus-mpns.txt`.
