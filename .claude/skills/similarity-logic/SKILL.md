---
name: similarity-logic
description: Use when working with logic IC similarity - 74-series and 4000-series part numbers, technology families (HC, HCT, LS, AHC, LVC), function numbers, single-gate parts, packages, and the decoder tables.
---

# Logic IC Similarity Calculator Skill

`LogicICSimilarityCalculator` scores two logic ICs from what `LogicICPartNumberDecoder` reads. Metadata architecture
is in `/similarity-metadata`. The first argument is the original, the second the candidate.

## What is decoded

`LogicICPartNumberDecoder` (Javadoc cites every document):

| Vendor / form | Decoded | Source |
|---|---|---|
| TI `SN54/SN74` | grade, family (SLYB236 list), special feature (D H R S Z), width `1G/2G/3G`, function, revision A-C, package, `R`/`T` reel, `G4`/`E4` | TI SLYB236 numbering guide and the ordering tables of the SN74HC00, HCT00, LS00, AHC00, AHCT00, LVC00A, LVC1G00, HC244 datasheets |
| TI `CD74HC/HCT` | family, function, `E` PDIP, `M`/`M96`/`MT` SOIC, `PW`/`PWR`, `NSR` | cd74hc00, cd74hc4066 datasheets |
| TI `CD4xxx` | `B` buffered, `UB` unbuffered, packages as above, `F`/`F3A` ceramic | cd4011b, cd4069ub datasheets |
| onsemi `MC74HC/HCT` | function, revision `A`, `D` SOIC, `DW` wide, `DT` TSSOP, `G`, `R2` | MC74HC00A/04A/08A/138A/244A/245A/574A data sheets |
| bare `74HC00` | family, function, no package | TI family list |

Not decoded (empty, so the pair falls to `UndecodedPartScore`, at most 0.4, or to a mismatch if the other side
decodes): Nexperia (no document could be fetched), onsemi `N` (PDIP) suffix, `-Q`, TI `G3`, `SNJ54`, `5962`, ST `M74`,
`HEF4xxx`, `NC7S`, `MC14xxx`, `LV`, `CBT`, `CD4xxx` without B/UB, any other suffix.

## Scoring (GatedSpecScore, REPLACEMENT profile)

- function (CRITICAL) includes the gate count: `74LVC1G00` against `74LVC00A` is 0.0, 74HC00 against 74HC04 is 0.0.
- technology: a different family keeps the score at 0.74 at most. HC (2-6 V, VIH 3.15 V at 4.5 V) against HCT
  (4.5-5.5 V, VIH 2 V), LS (4.75-5.25 V bipolar), AHC (2-5.5 V), LVC (1.65-3.6 V) are not silent swaps. `74HC00` against
  `74LS00` is 0.74, not 0.9.
- package: different or unreadable package is held at 0.74 (DIP against SOIC). A bare name states no package and is not compared.
- grade 54 against 74, and revision letter (same vendor only), are held at 0.74.
- Tube against reel (`R`, `T`, `M96`, `R2`) and `G4`/`E4` are the same device: 1.0 (TI SLYB236: no difference in performance).
- Same text is 1.0.

## Known limit

`ComponentTypeDetector` returns null for vendor-prefixed names (`SN74HC00DR`, `MC74HC00ADR2G`, `CD74HC00E`), and
`MPNUtils.calculateSimilarity` answers 0.0 when a type is null. The calculator is correct when called directly; the
facade only reaches it for bare names and `CD4xxx`. Tests assert the facade for rejected pairs (0.0 is rejected) and the
calculator for accepted pairs of vendor-prefixed names.

## Tests

`LogicICHostilePairTest` (calculator and facade), `LogicICPartNumberDecoderTest` (every table code),
`LogicICSimilarityCalculatorTest`. Truth rows: `truth-pairs.tsv`, type `logic`.

## Adding a code

Read the ordering table or numbering document, add the code to the table in the decoder with the URL, add it to the
decoder test. Do not add a code from memory.
