---
name: similarity-opamp
description: Use when working with op-amp similarity calculations - comparing op-amp MPNs, the op-amp part number decoder, channel count, input stage, supply range and temperature grade gates, or op-amp-specific similarity logic.
---

# Op-Amp Similarity Calculator Skill

Guidance for working with `OpAmpSimilarityCalculator` and `OpAmpPartNumberDecoder` in lib-electronic-components
(rewritten in S16; the older "equivalent families" behaviour is gone).

**For the scoring architecture**, see `/similarity-calculator-architecture` and `/similarity-metadata`.

## How it works

- `OpAmpPartNumberDecoder.decode(mpn)` reads channel count, input stage, supply range, gain-bandwidth product,
  temperature range and package, but only for the orderables of the documents cited in the class (TI Package Option
  Addendum tables in `OpAmpOrderables`, the onsemi LM358 ordering table, the Microchip MCP600x identification system).
  A value a document does not state is empty. Never fill a gap with a default (the old default input type BIPOLAR is
  gone). A part number not in a table gives an all-empty result.
- `OpAmpSimilarityCalculator` scores with `GatedSpecScore` (first argument = original, second = replacement):
  function (channel count) CRITICAL, inputType HIGH, supplyRange HIGH (candidate covers original), temperature HIGH
  (same range), package MEDIUM. Held at 0.74: different package, series, version letters, qualification letter, or
  gain-bandwidth more than a factor 2 apart. Two undecoded op-amps: `UndecodedPartScore` (at most 0.4).
- `PackagingSuffix` drops TI `E4`/`G4` only for orderables whose two table rows are identical (rules cite the document). Op-amps outside the decoder tables (LM339, LM2901, LM311, TLV906x, MC33078/9, LM393 family, MCP600x `T`) are covered by `PackagingRules` and the generated `ti-orderable-packaging.tsv`; the op-amp families the decoder already carries (LM358/324, TL07x/08x, NE553x, LMV3xx, OP07) are deliberately NOT in the generated table, because dropping R/T would leave an orderable the decoder does not know.
- `OpAmpCharacteristics` is deprecated; it only delegates.

## Results to expect

| Pair | Score |
|------|-------|
| LM358P / LM324N (dual / quad) | 0.0 |
| LM358P / TL071CP (dual / single) | 0.0 |
| LM358P / TL072CP (PNP bipolar / FET input) | below 0.75 |
| LM358P / NE5532P (3 V to 30 V, 0.7 MHz / plus or minus 5 V to 15 V, 12 MHz) | below 0.75 |
| LM358P / LM2904P, LM358P / LM258P (temperature grade, supply) | below 0.75 |
| LM358P / LM358DR (PDIP / SOIC) | 0.74 |
| TL072CP / TL072CPS (PS package is 10 V to 30 V) | below 0.75 |
| TL072CPS / TL072CPSR, LM358D / LM358DR (tube / reel) | about 1.0 |
| TL071CP / TL071CPE4, LM2904P / LM2904PE4 | 1.0 (E4 verified in the TI tables) |
| LM358DG / LM358DR2G (onsemi rail / reel) | about 1.0 |
| LM358P / MC1458P | 0.0 (MC1458 is not decoded; no document read says they are compatible) |

## Rules when extending

1. Fetch the datasheet and read the table. Cite the URL next to the table. Never invent a code or a URL.
2. Add the device to the decoder with only the values the document states; leave the rest empty.
3. The input stage is stated by few TI documents (TL07x/TL08x "FET-Input", OP07 "bipolar-input-transistor"); the ST
   LM158/LM324 datasheets say "input PNP transistor"; Microchip MCP6001 says CMOS. Do not infer it from the device name.
4. Different device numbers are never called equivalent without a document that says they are pin and function compatible.
5. Add hostile pairs to `OpAmpHostilePairTest` at both levels (calculator and `MPNUtils.calculateSimilarity`), truth rows
   to `truth-pairs.tsv`, and a section in `make-pairs.py`.

## Known quirks

- TI lm358.pdf gives LM258 as -25 to 85 C in the family table and the orderables, -20 to 85 C in section 5.3. The
  decoder follows the orderable rows (the onsemi table agrees).
- onsemi gives LM2904 as -40 to +105 C, TI -40 to 125 C; onsemi supply is 3 V to 32 V, TI 3 V to 30 V. The decoder keeps
  each vendor's numbers, so LM358DG (3 to 32) and LM358DR (3 to 30) differ in supply direction.
- There is no comparator type: LM339 and LM393 are still typed `OPAMP_TI`; LM2903, LM386 and LM3914 are typed null (they were
  `OPAMP_TI` before #200); LM337 is a voltage regulator. `LM339 / LM393` through the facade scores 0.24 (undecoded pair).
- TL07x and TL08x state identical electrical conditions in the TI documents, but are different series: held at 0.74.
- LM2904, LM2902, LM358B, NE5532, NE5534, LM741 and LMV3xx have no input stage in the documents read: empty. Two parts
  of the same device still count as equal on that spec.
