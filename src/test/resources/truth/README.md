# Truth set

A labelled set of part-number pairs, and a measurement of how often `MPNUtils.calculateSimilarity` agrees with the
labels. The golden master records what the code does; this set checks the answers against documents that do not
come from the code.

## Files

| File | What |
|------|------|
| `truth-pairs.tsv`, `dev-*.tsv` | The development rows. Tab separated, no header. Lines starting with `#` and blank lines are ignored |
| `heldout-*.tsv` | The held-out rows, same format. See "Development set and held-out set" |
| `compat-pairs.tsv` | Pin-compatibility classes; see `COMPAT-README.md` |
| `baseline-report.md` | The committed output of `TruthSetTest`, so a change in the numbers shows in review |
| `baseline-coverage.md` | The committed output of `CoverageReportTest`: detected types, manufacturers and decoder coverage over `golden/corpus-mpns.txt` |

## Columns of `truth-pairs.tsv`

`type`, `mpnA`, `mpnB`, `label`, `source-URL`, `reason`

- `type` is a lower-case word for the component class (resistor, capacitor, diode, led, voltage_regulator,
  transistor, mosfet, memory, opamp, logic, sensor, connector; `easy-cross-type` and `xvendor-<type>` are strata, see below). It only groups the report; it is not fed to the library.
- `label` is `EQUIVALENT` or `NOT_EQUIVALENT`.
- `source-URL` starts with `https://` and is the page or PDF the label comes from.
- `reason` is one line: which field in the document makes the pair equivalent or not.

## The label rule

**Every label comes from a document someone read**: a datasheet ordering table, a manufacturer cross-reference
page, a standards body table, or a manufacturer numbering-scheme document. A label is never derived from running
this library or from reading its decoders; that would be circular.

- `EQUIVALENT`: the document states the parts are interchangeable for the stated spec (same electrical ratings,
  package and polarity). Packaging and suffix-only differences (tape and reel, lead-free) count.
- `NOT_EQUIVALENT`: the document shows a differing critical spec (voltage, current, polarity, capacity, value,
  package, pinout).
- JEDEC and Pro-Electron transistor numbers do not encode polarity. Resistor and capacitor values must come from
  the cited vendor scheme document, not from guessing the code.
- If you cannot verify a pair, leave it out.

## Add a row

1. Open the document and read the ordering table or scheme. Do not rely on memory.
2. Append one line to `truth-pairs.tsv` with the exact URL you read.
3. Run `TruthSetTest`. It fails on a malformed file: wrong number of fields, an empty field, a label that is not one
   of the two, a URL that does not start with `https://`, or a duplicate pair (a swapped pair counts as a duplicate).
4. Regenerate the baseline reports and commit them with the change: `TRUTH_UPDATE=1 mvn test -Dtest='TruthSetTest,CoverageReportTest'`
   (or `-Dtruth.update=true`). The reports are also written to `target/truth-report.md` and `target/coverage-report.md`
   on every run.

## What the numbers mean

For each type and overall, at thresholds 0.50, 0.70, 0.75 and 0.90 the report shows:

- **false-equivalence**: NOT_EQUIVALENT pairs the library scored at or above the threshold, out of all
  NOT_EQUIVALENT pairs (`3/41`).
- **recall**: EQUIVALENT pairs the library scored at or above the threshold, out of all EQUIVALENT pairs.

It also lists every pair the library got wrong at 0.75 with its score, the pairs whose score differs between
`(A, B)` and `(B, A)`, and any exception thrown by the library.

## Packaging suffixes

Rows whose only difference is a packaging or ordering suffix are the test of `PackagingSuffix`: a suffix is dropped
only when a manufacturer ordering table that someone read lists it (the table and URL are in the class). A row whose
suffix is not in that table stays a mismatch and shows in the report as a missed equivalent. Do not add a code to
make a row pass: read the table first.

## Tolerance rows are directional in the library, symmetric in the labels

A row such as `CRCW0603562RFKEA` / `CRCW0603562RJNEA` (1 % against 5 %) is `NOT_EQUIVALENT` as a pair. The library scores
tolerance in one direction: the second part is the replacement, so a tighter or equal replacement is accepted and a looser one
is not. The truth test scores `(A, B)`, so a row whose first part is the looser one (`...RJNEA` then `...RFKEA`) is a false
equivalence in the report by design, not by error; the reverse order is the missed-looser case the test is for.

This makes the false-equivalence count depend on the order a row was written in: 219 of 3,389 development and 52 of 1,481
held-out pairs score differently in the two orders, and only `(A, B)` is counted. Do not choose the order of a row to move
a count; the report also lists the asymmetric pairs.

## What the numbers do NOT mean

- They are measured **only on this set**. They are not a statement about all parts.
- The set is small and skewed toward what could be sourced from documents that are freely readable. Some types
  have few rows or none; a fraction over a handful of pairs is weak evidence. Always read the counts.
- No threshold is asserted and the report is not a gate. A number moving is information for a reviewer, not a
  failure. Only a malformed truth file fails the test.
- A label is only as good as its document. If you find a wrong label, fix the row and name the document.

## Development set and held-out set

- Development set: `truth-pairs.tsv` and every `dev-*.tsv`. Calculator work may read these rows and tune against them.
- Held-out set: every `heldout-*.tsv`. Calculator work must not read these files or tune against them; they are only
  measured (`target/truth-heldout-report.md`, not committed). The point is to see whether a gain on the development set holds for parts
  nobody studied.
- The split is by source document, not by pair: pairs from one ordering table are correlated, so a document feeds one
  set only. `TruthSetTest` fails if an exact source URL appears in both sets. It also compares normalised URLs (scheme, host
  case, `www.`, trailing slash, fragment and query ignored) and pairs in either order, and prints a warning instead of
  failing, because the current data does not pass: 94 held-out rows share a normalised document with development (the onsemi
  cross-reference tool, where one search page is treated as one document, and one JST detail page) and one pair is in both
  sets. Run with `-Dtruth.strict=true` (or `TRUTH_STRICT=1`) to make both checks fail; the owner decides whether to move rows.
- The report adds a 95% Wilson interval per type at t=0.75. With few rows the interval is wide; read it before reading
  the fraction. The intervals treat rows as independent, but rows cluster by document, so they are narrower than they
  should be.
- Scores are held at 0.74 by construction for pairs that are same family but not a drop-in, one hundredth under the report
  threshold, so false equivalences exist only at a cut of 0.75 or above. At 0.70 they are 528/1,988 (development) and
  170/865 (held-out), against 151/1,988 and 48/865 at 0.75.

## How the held-out numbers are kept, and where they are not

The held-out report is written to `target/truth-heldout-report.md` only. It is not printed by the test and there is
no committed baseline for it. That does not keep held-out outside the development loop:

- 63 hard held-out pairs also occur (in either order) in `golden/corpus-pairs.txt`, and `golden/baseline/pairs.txt`
  commits their scores, so every calculator PR sees them.
- HISTORY.md records held-out fractions per PR and per type.
- 332 of the 1,203 hard held-out rows cite a document that `src/main` also cites (decoder Javadoc, `PartFamilyTypes`,
  `PackagingSuffix`, `OpAmpOrderables`, `ti-orderable-packaging.tsv`). Recall on those rows is 94/114; on the other
  held-out equivalents it is 79/224 (35%). Quote the second figure as the generalisation figure.

Held-out figures are therefore not an independent test.

## Provenance of the rows, as checked on 2026-12-19

Scope: this check and the relabelling below cover the 457 distinct URLs and 2,499 rows that existed on 2026-12-19. The set
now has 679 distinct URLs (475 development, 204 held-out) and 4,870 rows (3,389 development, 1,481 held-out). Rows added
later (#190, #195, #205, #206, #209) are not recorded as content-hashed or independently relabelled, so these statements
cover about half of the set.

Every row cites one source URL. All 457 distinct URLs were fetched again; 455 answered HTTP 200, one 403 and one
no answer. No two documents with identical content appear on both sides of the split (content hash). In 1,650 of
2,499 new rows both part numbers appear literally in the cited document. The remaining rows are of three kinds and
rest on the research agent's reading, not on a literal match: part numbers composed from the numbering scheme the
document explains (most resistor and capacitor rows, Microchip memory), pairs whose second part comes from another
document in the same set (MOSFET, LED), and a few mirror copies of a manufacturer document. Treat a disagreement
between the library and one of these rows as "check the row first".

Known limits of the set: skewed to onsemi, TI, Vishay, ST, Diodes Inc, Microchip, KEMET and AVX (documents of
Nexperia, TDK, Samsung, Yageo and Wuerth could not be fetched); very few easy negatives (different function), so
false-equivalence rates are higher than a real BOM would show; almost no cross-vendor equivalent pairs (no
manufacturer states one with matching ratings); equivalent rows are mostly packaging-only differences (about 93% of the
hard EQUIVALENT rows by a keyword count over the reason column, 752/794 development and 327/338 held-out), so recall
measures recognition of packaging and finish suffixes. Cross-vendor recall is 17/116 development and 9/64 held-out.
Third-party mirrors (distributor, university and hobby-shop hosts) supply 472 of 1,203 hard held-out rows (39%) and about
30% of the hard development rows.

## Typing of the families (December 2026)

Rows of LM340, LM1117, AMS1117, LD1117, LM2596, LM2940, LM2937, LM337, LMV3xx, MCP600x and the vendor-prefixed logic
(SN74, MC74, CD74, M74HC) used to score 0.0 because the detector returned no type (`PartFamilyTypes` now types them). Read a
change in these rows as "the calculator now runs": the logic calculator does not yet read package or family letters of
vendor-prefixed parts, so logic false equivalence rose with logic recall (see HISTORY.md).

## Strata: hard, easy and cross-vendor rows

- Rows with an ordinary type (`diode`, `resistor` ...) are the main set: same-family pairs documented by one source.
- `easy-cross-type` (`dev-easy.tsv`, `heldout-easy.tsv`): pairs of two parts of different component types, generated
  with a fixed seed from part numbers that appear literally in their own cited documents (the reason names the second
  document). They are trivially NOT_EQUIVALENT and exist so the false-equivalence rate is not measured on look-alike
  negatives only. There are 440 easy rows against 1,988 hard negatives in development and 190 against 865 in held-out
  (about one to four and a half). The generator is not in the repository, so the easy rows cannot be regenerated.
- `xvendor-<type>` (`dev-xvendor.tsv`, `heldout-xvendor.tsv`): cross-vendor pairs taken from onsemi's competitor
  cross-reference tool (one search page = one document). Weaker evidence: the tool states "Direct replacement" or
  "Similar" with flags (pinout, package, electrical), not numeric ratings, and onsemi calls its list a best estimate.
  They are reported as their own types and are left out of the "ALL excluding easy-* and xvendor-*" line.
- The report prints "ALL" and "ALL excluding easy-* and xvendor-*": read the second one for the hard-case rates.

## Ranking view (opt-in)

`TRUTH_RANKING=1` runs `TruthRankingTest`, which ranks, for each documented equivalent pair (A, B), B among the other
parts of the same type by `score(A, x)`, and writes `target/truth-ranking-report.md` (and a held-out one that is
never printed). Recall@1/5/10 and MRR do not depend on how negatives were sampled.

## Independent re-labelling (2026-12-19)

Two agents that never saw the labels re-labelled a random 250 of the 2,499 new rows from the cited documents alone.
37 rows could not be decided from the single cited document (mostly LED and MOSFET rows whose second part is
documented elsewhere). On the other 213 rows the independent label matched in 212 (99.5%); the one difference was
a TI "drop-in replacement" B-version pair, and both such pairs were removed. This measures that the labels can be
reproduced from the documents, by the same kind of reader; it does not prove the documents are right.  `TruthSetTest` fails if an exact source URL appears in both sets, and also compares normalised URLs (scheme, host
  case, `www.`, trailing slash, fragment and query ignored) and pairs in either order; both fail the build. Until
  2026-12-21 the second check was report-only because 94 held-out rows shared a normalised document with development
  (the onsemi cross-reference tool, where one search page is one document, and one JST detail page) and one pair was in
  both sets. 93 of those rows were moved to the matching development file and the one duplicate pair was dropped from
  the held-out set; no labels were changed. All 88 held-out cross-vendor rows were on the shared onsemi document, so `heldout-xvendor.tsv` no longer exists and the held-out set has no cross-vendor rows. The held-out set is therefore 94 rows smaller and the development set 93
  rows larger than in 26.12.20/26.12.21, so figures quoted for those releases are not comparable with later ones.
- The report adds a 95% Wilson interval per type at t=0.75. With few rows the interval is wide; read it before reading
  the fraction. The intervals treat rows as independent, but rows cluster by document, so they are narrower than they
  should be.
- Scores are held at 0.74 by construction for pairs that are same family but not a drop-in, one hundredth under the report
  threshold, so false equivalences exist only at a cut of 0.75 or above. At 0.70 they are 528/1,988 (development) and
  170/865 (held-out), against 151/1,988 and 48/865 at 0.75.

## How the held-out numbers are kept, and where they are not

The held-out report is written to `target/truth-heldout-report.md` only. It is not printed by the test and there is
no committed baseline for it. That does not keep held-out outside the development loop:

- 63 hard held-out pairs also occur (in either order) in `golden/corpus-pairs.txt`, and `golden/baseline/pairs.txt`
  commits their scores, so every calculator PR sees them.
- HISTORY.md records held-out fractions per PR and per type.
- 332 of the 1,203 hard held-out rows cite a document that `src/main` also cites (decoder Javadoc, `PartFamilyTypes`,
  `PackagingSuffix`, `OpAmpOrderables`, `ti-orderable-packaging.tsv`). Recall on those rows is 94/114; on the other
  held-out equivalents it is 79/224 (35%). Quote the second figure as the generalisation figure.

Held-out figures are therefore not an independent test.

## Provenance of the rows, as checked on 2026-12-19

Scope: this check and the relabelling below cover the 457 distinct URLs and 2,499 rows that existed on 2026-12-19. The set
now has 679 distinct URLs (475 development, 204 held-out) and 4,870 rows (3,389 development, 1,481 held-out). Rows added
later (#190, #195, #205, #206, #209) are not recorded as content-hashed or independently relabelled, so these statements
cover about half of the set.

Every row cites one source URL. All 457 distinct URLs were fetched again; 455 answered HTTP 200, one 403 and one
no answer. No two documents with identical content appear on both sides of the split (content hash). In 1,650 of
2,499 new rows both part numbers appear literally in the cited document. The remaining rows are of three kinds and
rest on the research agent's reading, not on a literal match: part numbers composed from the numbering scheme the
document explains (most resistor and capacitor rows, Microchip memory), pairs whose second part comes from another
document in the same set (MOSFET, LED), and a few mirror copies of a manufacturer document. Treat a disagreement
between the library and one of these rows as "check the row first".

Known limits of the set: skewed to onsemi, TI, Vishay, ST, Diodes Inc, Microchip, KEMET and AVX (documents of
Nexperia, TDK, Samsung, Yageo and Wuerth could not be fetched); very few easy negatives (different function), so
false-equivalence rates are higher than a real BOM would show; almost no cross-vendor equivalent pairs (no
manufacturer states one with matching ratings); equivalent rows are mostly packaging-only differences (about 93% of the
hard EQUIVALENT rows by a keyword count over the reason column, 752/794 development and 327/338 held-out), so recall
measures recognition of packaging and finish suffixes. Cross-vendor recall is 17/116 development and 9/64 held-out.
Third-party mirrors (distributor, university and hobby-shop hosts) supply 472 of 1,203 hard held-out rows (39%) and about
30% of the hard development rows.

## Typing of the families (December 2026)

Rows of LM340, LM1117, AMS1117, LD1117, LM2596, LM2940, LM2937, LM337, LMV3xx, MCP600x and the vendor-prefixed logic
(SN74, MC74, CD74, M74HC) used to score 0.0 because the detector returned no type (`PartFamilyTypes` now types them). Read a
change in these rows as "the calculator now runs": the logic calculator does not yet read package or family letters of
vendor-prefixed parts, so logic false equivalence rose with logic recall (see HISTORY.md).

## Strata: hard, easy and cross-vendor rows

- Rows with an ordinary type (`diode`, `resistor` ...) are the main set: same-family pairs documented by one source.
- `easy-cross-type` (`dev-easy.tsv`, `heldout-easy.tsv`): pairs of two parts of different component types, generated
  with a fixed seed from part numbers that appear literally in their own cited documents (the reason names the second
  document). They are trivially NOT_EQUIVALENT and exist so the false-equivalence rate is not measured on look-alike
  negatives only. There are 440 easy rows against 1,988 hard negatives in development and 190 against 865 in held-out
  (about one to four and a half). The generator is not in the repository, so the easy rows cannot be regenerated.
- `xvendor-<type>` (`dev-xvendor.tsv`, `heldout-xvendor.tsv`): cross-vendor pairs taken from onsemi's competitor
  cross-reference tool (one search page = one document). Weaker evidence: the tool states "Direct replacement" or
  "Similar" with flags (pinout, package, electrical), not numeric ratings, and onsemi calls its list a best estimate.
  They are reported as their own types and are left out of the "ALL excluding easy-* and xvendor-*" line.
- The report prints "ALL" and "ALL excluding easy-* and xvendor-*": read the second one for the hard-case rates.

## Ranking view (opt-in)

`TRUTH_RANKING=1` runs `TruthRankingTest`, which ranks, for each documented equivalent pair (A, B), B among the other
parts of the same type by `score(A, x)`, and writes `target/truth-ranking-report.md` (and a held-out one that is
never printed). Recall@1/5/10 and MRR do not depend on how negatives were sampled.

## Independent re-labelling (2026-12-19)

Two agents that never saw the labels re-labelled a random 250 of the 2,499 new rows from the cited documents alone.
37 rows could not be decided from the single cited document (mostly LED and MOSFET rows whose second part is
documented elsewhere). On the other 213 rows the independent label matched in 212 (99.5%); the one difference was
a TI "drop-in replacement" B-version pair, and both such pairs were removed. This measures that the labels can be
reproduced from the documents, by the same kind of reader; it does not prove the documents are right.
