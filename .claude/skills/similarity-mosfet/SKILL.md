---
name: similarity-mosfet
description: Use when working with MOSFET similarity calculations - comparing MOSFET MPNs, MosfetPartNumberDecoder order codes, N-channel/P-channel gating, voltage, current, Rds(on) and package gates, or why a MOSFET pair scores 0.0 or is not decoded.
---

# MOSFET Similarity Calculator Skill

Guidance for working with `MosfetSimilarityCalculator` and `MosfetPartNumberDecoder` in the lib-electronic-components
library. The old behaviour (equivalent groups such as IRF530 = STF530, a 0.9 boost for "same part, other maker",
0.3 for different channel) is gone: no equivalence group drives a score.

**For metadata-driven similarity architecture**, see `/similarity-metadata` and `/similarity-calculator-architecture`.

## How it scores

The first part number is the original, the second the candidate replacement, so the score is directional.

1. `PackagingSuffix.base` drops documented packaging suffixes from both. The same text (ignoring case and blanks) is 1.0.
2. `MosfetPartNumberDecoder.decode` knows a part only if it is an order code of a listed datasheet (the URL is next to each
   entry). Nothing is read from digits or letters: `IRF3205` is 55 V / 110 A, `STP80NF70` is 68 V / 98 A, and
   `IRF5305`/`IRF4905` are P-channel without any letter saying so. Anything else is `Decoded.EMPTY`.
3. Neither part decoded: `UndecodedPartScore` (string similarity, at most 0.4). One decoded and one not: every spec is
   unreadable, so 0.0 (a part the library does not know is never a replacement for a known part).
4. Both decoded: `GatedSpecScore` with the `MOSFET` metadata over channel, voltage rating, current rating, Rds(on) and
   package.

| Spec | Rule | Mismatch gives |
|------|------|----------------|
| channel | exact | 0.0 |
| voltage rating, current rating | candidate at least the original's; more than 10 % below | 0.0 |
| Rds(on) | candidate not above what the metadata allows | held below 0.75 |
| package | exact | held below 0.75 |

Any lower voltage or current rating (the metadata calls the last 10 % "marginal") and any other package is also held below
the profile minimum by `holdBelowMinimumIf`. Measured through `MPNUtils.calculateSimilarity` on this repository's code
(not on real BOMs): IRF530 / IRF9530 0.0 (N against P); IRF540 / IRF530 0.0 (14 A replacing 28 A); IRF530 / IRF540 and
IRF530 / IRF530N about 0.98; IRF540N / IRF540NPBF 1.0; IRF530 / STF530 0.0 (STF530 is not decoded).

## Decoded order codes (the whole list; everything else is undecoded)

| Vendor | Parts |
|--------|-------|
| Vishay (with `PbF`, `PbF-BE3`; `SiHF530-GE3`) | IRF510, IRF520, IRF530, IRF540, IRF640, IRF9530, IRF9540 |
| Infineon (with `PbF`) | IRF3205, IRF4905, IRF5305, IRF530N, IRF540N, IRF640N, IRF9530N, IRF9540N, IRFZ44N |
| onsemi | FQP30N06, FQP50N06, FQP13N10, FQP44N10, FQP47P06, FDS6680A, FDS4435BZ |
| ST | STP55NF06, STP80NF70 |

Other suffixes are other devices or packages (`IRF540NS` is D2PAK, `IRF540Z` another die, `FQP50N06L` logic level) and are
not known. Not decoded: every Nexperia, Toshiba, Rohm, Diodes, Vishay Si-prefix and other MOSFET; the D2PAK/TO-262/TO-220FP
variants of the listed datasheets.

## Applicable types

`ComponentType.MOSFET`, any type named `MOSFET_*`, any type whose base type is `MOSFET`. `null` gives `true` (so
unrecognised MOSFETs reach the calculator).

## Gotchas

- The decoder is the only source of ratings; add a part only with the datasheet URL beside it and a row in the decoder
  test. Never add a default rating.
- `MPNUtils.calculateSimilarity` only reaches this calculator when type detection gives a MOSFET type for one part.
- Truth labels are symmetric, the library is directional: put the lower-rated part second in a NOT_EQUIVALENT row.

<!-- Add new learnings above this line -->
