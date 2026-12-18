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
| `baseline/pairs.txt` | one per pair in `corpus-pairs.txt` | `MPNUtils.calculateSimilarity` as 6 decimals in both directions, `isEquivalentMPN`, and the direct score of every public calculator that applies to a candidate type of either part. The `calc.Resistor` and `calc.Capacitor` columns carry the decoded values: `ResistorValueExtractor` (Vishay CRCW, Yageo RC, Panasonic ERJ, RKM and EIA codes, jumpers, case sizes) and `CapacitorPartNumberDecoder` (every Murata GRM size, voltage and temperature code, the R-decimal and 3-digit capacitance codes, every KEMET voltage code, dielectric and multiplier digit, including 9 and 8) through `GatedSpecScore` |
| `baseline/handlers.txt` | one per handler | the declared component types and manufacturer types |
| `baseline/bom-json.txt` | one per fixture | the JSON of five `BOMEntry` / `BOM` / `PCBABOM` fixtures built in code, and whether a read-back gives the same JSON. Catches class names, property names and ordering in persisted data |

An exception thrown by a library call is recorded as `ERR:<ExceptionClass>`, so a change from exception to value
(or back) shows as a diff.

## Why the capture is deterministic across JVMs

`Set.of` iteration order changes from one JVM run to the next. Several answers are "the first match in a set":
`MPNUtils.getComponentType`, `ComponentTypeDetector.determineComponentType` (a fold with a non-total
`isMoreSpecific`), `determineSpecificType`, the LM358 op-amp rule, and everything built on them
(`matchesType` for base types, the predicates, `calculateSimilarity`, which picks a calculator from the detected type).

For such a row the capture does **not** record the first-wins answer. It records the sorted set of tied candidates,
written `{A|B}`. A row whose answer does not depend on set order records a single value. No row is exempt from the
comparison and no JVM sampling is needed. The sets are computed by mirroring the production loops in
`GoldenMasterCapture` (`mpnUtilsCandidates`, `detectorCandidates`, `mirrorSimilarity`). Every real answer is checked to
be a member of the mirrored set; if it is not, the capture fails with "mirror diverged", which means production
changed in a way the mirror does not follow. Update the mirror in the same PR.

A fix that picks one value by rule (a stable tie-break) turns `{A|B}` into `A` for those rows. That is the explained
diff such a PR must show.

## Hermetic capture: a fresh JVM with a pinned identity hash

The library's answers depend on JVM state beyond the input and beyond `Set.of` order:

- `PatternRegistry` keeps patterns in `HashSet<Pattern>` and `HashMap<Class|ComponentType, ...>`, which iterate in
  identity-hash order. Four handlers (TE, LogicIC, Murata, TDK) use `registry.getPattern(type)`, the *first* pattern of
  that set, in `matches`. Which pattern comes first depends on how the JVM hands out identity hash codes (thread,
  CPU count, call history). Measured when the harness was written, over this corpus: with a different hash-code mode
  13 to 20 `columns-pure` rows, 4 to 43 `columns-cursor` rows and 0 to 1 `pairs` rows change
  (for example `C55x` is `UNKNOWN` in one mode and `TDK` in another; `C0603` has type `CAPACITOR_CERAMIC_TDK` or
  `CAPACITOR`). In production these answers are arbitrary.
- Static state from other tests in the same JVM (which registry initialised first, where the shared handler cursor
  stands) changed 17 rows in a full test-root run.

So the capture runs in a **fresh JVM** started with `-XX:+UnlockExperimentalVMOptions -XX:hashCode=2` (every identity
hash is 1, so these collections iterate in insertion order). `GoldenMasterTest` starts that JVM itself. The baseline
therefore pins one reproducible order for those rows; it does not claim it is the right one. If the JVM rejects the
option, the test fails with the JVM's message. The capture code makes no library call before `capture()` starts, so
first-touch order is the same everywhere. Do not add library calls to the test class.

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

## Corpus

- `corpus-mpns.txt`: one part number per line, sorted, no duplicates, ASCII, no personal data. It is every entry of the
  sorted source list of part numbers and similar literals found in the tests, except every fourth entry (a size cut so
  the baseline stays under 4 MB). The file is committed so that adding a test elsewhere does not move unrelated rows.
- `corpus-pairs.txt`: tab separated pairs, generated from the corpus by `make-pairs.py` (same-family neighbours,
  skip-one neighbours, cross-type pairs by a fixed stride, the hostile pairs from the independent review probe and
  the survey notes, and the decoder pairs). The header of the file says how many of each.
- Decoder coverage: `make-pairs.py` builds resistor and capacitor part numbers from small tables (every code in the
  decoders' tables, every notation, unreadable and truncated inputs, other vendors such as Samsung CL, tantalum T491,
  TDK) and pairs them: same value across vendors and notations, one decade apart, adjacent EIA values, other sizes,
  voltage in both directions, other dielectric, decoded vs undecoded, undecoded vs undecoded. The part numbers are in
  `corpus-mpns.txt`; `python3 make-pairs.py --decoder-mpns` prints them and the script stops if one is missing.
  To extend the decoders, extend the tables in `make-pairs.py`, merge the part numbers into the corpus, regenerate the
  pairs and the baseline. Regenerate with
  `python3 make-pairs.py > corpus-pairs.txt` from this directory.

## How to run

```bash
mvn test -Dtest=GoldenMasterTest                     # compare with the baseline (takes a few minutes)
GOLDEN_UPDATE=1 mvn test -Dtest=GoldenMasterTest     # rewrite baseline/ (or -Dgolden.update=true)
java -XX:+UnlockExperimentalVMOptions -XX:hashCode=2 -cp <test-classes:classes:dependencies> \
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
- The mirror of the tie-breaking loops is test code and must follow production changes to those loops.
