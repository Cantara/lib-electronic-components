---
name: similarity-led
description: Use when working with LED similarity calculations - comparing LED MPNs, colour family, package, viewing angle, intensity bins, packaging codes, or why an LED pair scores 0.0, below 0.75 or is not decoded.
---

# LED Similarity Calculator Skill

Guidance for `LEDSimilarityCalculator` and `LEDPartNumberDecoder` (S17, behaviour change). For the scoring
architecture see `/similarity-metadata` and `/similarity-calculator-architecture`.

## What it does now

The first part number is the original, the second the candidate replacement. Both are cleaned of packaging suffixes
that a manufacturer document lists (`PackagingSuffix`), then decoded by `LEDPartNumberDecoder`, which knows a part only
from a cited document. Everything else decodes to empty (unknown, never a guess).

| Spec | Importance | Rule |
|------|-----------|------|
| colour family | CRITICAL | the document's colour word (RED, ORANGE, AMBER, YELLOW, YELLOW_GREEN, GREEN, PURE_GREEN, BLUE) and the typical dominant wavelengths within 5 nm (a library design rule, not a manufacturer statement). Red against green, 525 nm green against 568 nm green: 0.0 |
| package / size | CRITICAL | exact string from the document (1.6x0.8x0.75 SMD against 2.0x1.25x0.75 SMD, T-1 against T-1 3/4, standoff against none): 0.0 |
| viewing angle (2 theta 1/2) | HIGH | exact; another angle is held below 0.75 |
| minimum luminous intensity | HIGH, directional | replacement minimum at or above the original's is accepted (a brighter bin replaces a dimmer one); dimmer is held below 0.75. If the original has a maximum bin, the replacement must have one that is not higher |
| forward-voltage group | MEDIUM | only where a document names the group (Everlight R) |

A spec that neither part states is not scored (Kingbright print no bin code, Rohm no angle in the table). A spec one part
states and the other does not is a mismatch. Another manufacturer, another lens or chip material, another reverse
voltage behaviour (VLMB1310), colour bin B against 0 are held below 0.75: no document calls them interchangeable.
One part decoded and the other not: 0.0 (unreadable is a mismatch). Neither decoded: `UndecodedPartScore` (at most 0.4).
Same text: 1.0.

## Decoded families (document next to each table in `LEDPartNumberDecoder`)

Kingbright WP7113, WP710A10, APT1608, APT2012, APT3216, APTD3216 (per-part table from each datasheet, no intensity);
Broadcom HSMx-C110 to C265 (selection guide), HLMP-4700/4719/4740/1700/1719/1790 (part numbering system with the
intensity bin tables); Vishay VLMx1300 and TLCR5800/TLCY5800 (parts tables); Cree C503B (order code table, 42 kit
bases, last digit 1 bulk / 2 ammo); Osram LG M676 and LP M676 (ordering information, brightness groups); Rohm
SML-D12Y3W/FW; Everlight 19-217/BHC-ZL1M2RY/3T.

Not decoded (score as undecoded): Lite-On LTST-C150/170/190, Vishay TLH.54 (TLHR5400 ...), Osram LS/LT/LW T676,
Kingbright APTL3216, WP7113 parts not in a read datasheet, Cree XP/CLV, Lumileds, Samsung, Nichia.
Add a family only after reading its document; put the URL next to the table and add a decoder test.

## Packaging codes (`PackagingSuffix`)

Dropped only where a document lists them for that device: HLMP `00` bulk, `02` tape and reel straight leads, `BH`
T-1 tape and reel; C503B kit digit 1 Bulk / 2 Ammo; Rohm SML-D12Y3W/FW `T86`. HLMP `01` (crimped leads) and the right
angle options stay part of the part number (lead form).

## Gotchas

- The detector gives a type only to the Kingbright WP7113 and WP710A10 families; the other families are decoded and
  scored by the calculator but `MPNUtils.calculateSimilarity` answers 0.0 for them until detection patterns exist.
  C503B is detected as a TDK capacitor.
- The old equivalence groups (TLHR5400/5401, LG R971, LM301B, LW E67C, NCSW170, L130, XPERED) and the old 0.9 boost
  for "same family" are gone: no document lists them as interchangeable.
- Truth labels are symmetric, the library is directional: put the dimmer part second in a NOT_EQUIVALENT intensity row.
