---
name: similarity-transistor
description: Use when working with transistor similarity calculations - comparing BJT MPNs, understanding NPN/PNP polarity gating, which types are decoded from which datasheet, or transistor-specific similarity logic.
---

# Transistor Similarity Calculator Skill

Guidance for working with `TransistorSimilarityCalculator` in the lib-electronic-components library.

---

**For metadata-driven similarity architecture**, see `/similarity-metadata`:
- SpecImportance levels (CRITICAL, HIGH, MEDIUM, LOW, OPTIONAL)
- ToleranceRule types (exactMatch, percentageTolerance, minimumRequired, etc.)
- SimilarityProfile contexts (DESIGN_PHASE, REPLACEMENT, COST_OPTIMIZATION, etc.)
- Calculator integration patterns and gotchas

---

## Overview

`TransistorSimilarityCalculator` scores two bipolar transistor part numbers from what
`TransistorPartNumberDecoder` can read, with the shared `GatedSpecScore`:

| Spec | Importance | Rule | Source |
|------|------------|------|--------|
| polarity | CRITICAL | exact | datasheet table, or the JIS letter (2SA/2SB PNP, 2SC/2SD NPN) |
| voltageRating (VCEO) | CRITICAL | candidate >= original | datasheet table |
| currentRating (IC) | CRITICAL | candidate >= original | datasheet table |
| package | HIGH | exact | datasheet table (empty when vendors differ, e.g. 2N2222A) |
| hfe | MEDIUM | same gain class | type, or the datasheet's gain group (A/B/C, -16/-25/-40, -10/-16) |

The second part number is the candidate replacement, so the score is directional for ratings.

## What the result means

| Situation | Result |
|-----------|--------|
| Same part number (ignoring case), after dropping a packaging suffix listed in `PackagingSuffix` | 1.0 |
| NPN against PNP (polarity known for both) | 0.0 |
| Both types in the table, a rating of the candidate is lower | 0.0 |
| Both in the table, ratings met, package differs or unknown | below 0.75 (REPLACEMENT minimum) |
| Both in the table, ratings and package met | 0.9 or above |
| Only one of the two is in the table | 0.0 (the other's ratings are unreadable) |
| Neither is in the table | string similarity capped at 0.4 (`UndecodedPartScore`; 0.0 when the two are detected as different families) |
| One side is not a 2N/PN/BC/BD/TIP/2SA/2SB/2SC/2SD/MPS number | 0.0 |

## Rules for changing it

- No default ratings, no equivalence groups. A type is added to the decoder's table only with the datasheet URL
  next to it and its row in `TransistorPartNumberDecoderTest`.
- A part number decodes only as type + documented gain group + a suffix of that datasheet's ordering table.
  An unknown suffix is not ignored (it may be another package: BC847BW is SOT-323).
- A JEDEC number (2N...) and the Pro Electron letters (BC, BD) do not encode polarity. Only JIS does.
- Hostile pairs are asserted at two levels in `TransistorHostilePairTest`: the calculator directly and
  `MPNUtils.calculateSimilarity`.

## Applicable Types

`ComponentType.TRANSISTOR`, any type named `TRANSISTOR_*`, and types whose base type is `TRANSISTOR`.
MOSFETs go to `MosfetSimilarityCalculator`.

## Known limits

- Through `MPNUtils.calculateSimilarity` several transistor numbers never reach this calculator, because the
  type detector does not classify them as transistors (BD139 is detected as a ROHM voltage regulator, TIP31C and
  2SC945 get no type). That is a detection problem, pinned by the facade assertions of the hostile-pair test.
- Only maximum ratings, package and gain class are compared. Transition frequency, noise and pinout are not.

<!-- Add new learnings above this line -->
