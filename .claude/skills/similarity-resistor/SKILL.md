---
name: similarity-resistor
description: Use when working with resistor similarity calculations - comparing resistor MPNs, understanding value/tolerance/package matching, or implementing resistor-specific similarity logic.
---

# Resistor Similarity Calculator Skill

Guidance for working with `ResistorSimilarityCalculator` in the lib-electronic-components library.

---

**For metadata-driven similarity architecture**, see `/similarity-metadata`:
- SpecImportance levels (CRITICAL, HIGH, MEDIUM, LOW, OPTIONAL)
- ToleranceRule types (exactMatch, percentageTolerance, minimumRequired, etc.)
- SimilarityProfile contexts (DESIGN_PHASE, REPLACEMENT, COST_OPTIMIZATION, etc.)
- Calculator integration patterns and gotchas

---

## Overview

`ResistorSimilarityCalculator` scores two resistor part numbers from what `ResistorValueExtractor` reads (value, case size,
tolerance, TCR, termination), with the shared `GatedSpecScore` (first argument = original, second = candidate replacement).
The old fixed weights (0.3 package, 0.5 value, maximum 0.8) are gone: two parts that agree on every spec both state score
1.0, not 0.8.

Order of decisions:

1. The same text after `PackagingSuffix.base` is 1.0. Neither part decodes (no value, no size): `UndecodedPartScore` (string
   similarity, at most 0.4).
2. Two decoded values that differ at all are 0.0 (PR #204): values are read exactly from the numbering documents, so
   51.1 ohm and 51.2 ohm (Vishay MRS16) are different parts. The 1 % `percentageTolerance` of the metadata is not used for
   this.
3. Termination (Vishay PTN: B Sn/Pb solder, G gold, S matte tin): different or unreadable on one side is 0.0.
4. `GatedSpecScore` over package (HIGH, exact; another case size is held at 0.74), resistance (CRITICAL), tolerance
   (CRITICAL, directional, see below) and temperature coefficient (LOW, directional).

A value one part states and the other does not is a mismatch (bare `10K` against a full part number is 0.0).

## Applicable Types

```java
ComponentType.RESISTOR
ComponentType.RESISTOR_CHIP_VISHAY
ComponentType.RESISTOR_CHIP_YAGEO
// Any type starting with "RESISTOR_"
```

Measured through `MPNUtils.calculateSimilarity` on this repository's code (not on real BOMs):

| Pair | Score |
|------|-------|
| CRCW060310K0FKEA / CRCW060310K0FKEA | 1.0 |
| CRCW060310K0FKEA / CRCW080510K0FKEA (0603 against 0805) | 0.74 |
| CRCW060310K0FKEA / CRCW0603100KFKEA (10 k against 100 k) | 0.0 |
| ERJ-3EKF1001V / ERJ-3EKF1011V (1.00 k against 1.01 k) | 0.0 |
| RC0603FR-0710KL / RC0603FR-0710K1L (10 k against 10.1 k) | 0.0 |

## Value Extraction

The calculator extracts resistance values from MPNs:

| MPN | Extracted Value |
|-----|-----------------|
| `CRCW060310K0FKEA` | 10K (10kΩ) |
| `RC0603FR-0710KL` | 10K (10kΩ) |
| `ERJ3GEYJ103V` | 10K (103 = 10×10³) |

## Package Size Extraction

Common package codes in MPNs:

| Pattern | Package |
|---------|---------|
| `0603` | 0603 (1608 metric) |
| `0805` | 0805 (2012 metric) |
| `1206` | 1206 (3216 metric) |

## Implementation Notes

- Returns 0.0 for null MPNs or null registry
- Returns 0.0 for empty strings
- An unrecognised format on both sides gives `UndecodedPartScore` (at most 0.4); on one side only, 0.0

---

## Learnings & Quirks

### Value Notation
- E96 notation: `103` = 10×10³ = 10kΩ, `4R7` = 4.7Ω
- Yageo TCR code `-07` is NOT a separator, it's temperature coefficient

### Package Extraction
- Some MPNs embed package in series name (e.g., `RC0603`)
- Others have separate position (e.g., `CRCW` + `0603`)

### Tolerance (scored, directional)
- `ResistorValueExtractor.tolerancePercent` reads the tolerance letter: Vishay CRCW (F 1 %, J 5 %), Yageo RC (F, J), Panasonic ERJ (D 0.5 %, F 1 %, J 5 %, last series letter before the value, series 1/2/3/6/8/12/14 only). Any other letter (Vishay Z jumper, Yageo B/D/G, Panasonic G) is unreadable: empty, never a guess. Sources are in the Javadoc.
- Scored as the `tolerance` spec (CRITICAL, `maximumAllowed(1.0)`): the second argument is the replacement and must be as tight or tighter. Looser replacement = 0.0; tighter = ~0.99 (0.98 on that spec); equal = unchanged.
- Skipped when neither part reads a tolerance (bare values on both sides). If only one part reads one, the other is a mismatch: a bare `562R` against `CRCW0603562RFKEA` is 0.0.
- TCR (Vishay K 100 ppm / N 200 ppm, Panasonic 3R B/E and the vendors in the December 2026 section) is scored only when both parts read one (LOW spec); a replacement with a larger coefficient is held at 0.74. A part with no TCR code is a spec gap, not a mismatch.
- Tests: `ToleranceHostilePairTest`, `ToleranceDecoderTest`.

<!-- Add new learnings above this line -->

### Passive vendor schemes (December 2026)

`ResistorValueExtractor.SCHEMES` decodes, from numbering documents that were fetched and read (URL beside each pattern in the
class): KOA RK73H/B/G and RN73H, ROHM MCR01/03/10, Bourns CR/CRM/CRA, Stackpole RMCF/RMCP, Walsin WR, Kamaya RMC, Vishay TNPW,
MRS16/25 and PTN, Panasonic ERA, Susumu RG, Yageo RT (2004 sheet). Not decoded because the document could not be read: TE CRGP,
Yageo AC, KOA RN73 old sheet, Kamaya `RMC1/16K...` spelling.
- Value, tolerance, case size and TCR (`tcrPpm`) are read; a code that the document does not list gives an empty result and a mismatch.
- Where a document does not give the inch size (ROHM MCR, Vishay MRS) the size is the series code (`MCR03`): it equals only the same series.
- TCR is scored when both parts read one (LOW spec); a replacement with a larger coefficient is held at 0.74.
- Packaging that sits at the end is dropped by `PackagingSuffix` (separate marked block at the end of the rule list); packaging in the
  middle of the number (KOA, ROHM, Stackpole, Yageo RT) is read by the decoder and never part of the score.
- Tests: `PassiveVendorDecodersTest` (worked examples and hostile pairs per vendor), `PassivePackagingSuffixTest`.
