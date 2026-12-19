# Truth set

A labelled set of part-number pairs, and a measurement of how often `MPNUtils.calculateSimilarity` agrees with the
labels. The golden master records what the code does; this set checks the answers against documents that do not
come from the code.

## Files

| File | What |
|------|------|
| `truth-pairs.tsv` | The labelled pairs. Tab separated, no header. Lines starting with `#` and blank lines are ignored |
| `baseline-report.md` | The committed output of `TruthSetTest`, so a change in the numbers shows in review |
| `baseline-coverage.md` | The committed output of `CoverageReportTest`: detected types, manufacturers and decoder coverage over `golden/corpus-mpns.txt` |

## Columns of `truth-pairs.tsv`

`type`, `mpnA`, `mpnB`, `label`, `source-URL`, `reason`

- `type` is a lower-case word for the component class (resistor, capacitor, diode, led, voltage_regulator,
  transistor, mosfet, memory, opamp, logic). It only groups the report; it is not fed to the library.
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
  measured (`baseline-heldout-report.md`). The point is to see whether a gain on the development set holds for parts
  nobody studied.
- The split is by source document, not by pair: pairs from one ordering table are correlated, so a document feeds one
  set only. `TruthSetTest` fails if a source URL appears in both sets.
- The report adds a 95% Wilson interval per type at t=0.75. With few rows the interval is wide; read it before reading
  the fraction.

## How the held-out numbers are kept

The held-out report is written to `target/truth-heldout-report.md` only. It is not printed by the test and there is
no committed baseline for it, so a calculator change cannot be tuned against it by accident. The owner measures it
at release points and records the fractions in the PR text.

## Provenance of the rows, as checked on 2026-12-19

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
manufacturer states one with matching ratings); equivalent rows are mostly packaging-only differences.
