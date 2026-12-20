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

Widened (S20, step/led-2), key based: Broadcom HSMx-A10x PLCC-2 (AV02-0198EN numbering: x1 colour, x5 min bin, x6 number of
bins, x7 colour bins, x8x9 test current J1 20 mA / J2 10 mA; HSMG/HSME only with a colour-bin selection that separates yellow
green from emerald green), Broadcom ASMT-UxB4-Y (DS101), Cree XLamp XP-E2 / XP-G3 / XM-L2 white (order-code tables: CCT from the
chromaticity kit, minimum flux in lm carried in the min-intensity field, CRI minimum from the format key) and XP-E2 colour codes,
Everlight 17-21SYGC/S530-E2/TR8. White parts need the same nominal CCT; CRI minimum is directional; wavelength window only when
both parts state one. Parts of different manufacturers can match when neither has a variant.

Not decoded (score as undecoded): Lite-On LTST (host refuses automated requests), Wurth WL-S* (data sheets are per part, no key),
Vishay TLH.54 (TLHR5400 ...), Osram LS/LT/LW T676, Kingbright APTL3216, WP7113 parts not in a read datasheet, Cree CLV and XP
colour codes other than XP-E2, Lumileds, Samsung, Nichia, Seoul, ASMT-U..-P... (selection guide prints P where the data sheet key has Y).
Add a family only after reading its document; put the URL next to the table and add a decoder test.

## Packaging codes (`PackagingSuffix`)

Dropped only where a document lists them for that device: HLMP `00` bulk, `02` tape and reel straight leads, `BH`
T-1 tape and reel; C503B kit digit 1 Bulk / 2 Ammo; Rohm SML-D12Y3W/FW `T86`. HLMP `01` (crimped leads) and the right
angle options stay part of the part number (lead form).

## What was measured (own truth set, not real BOMs)

Figures quoted from the PR bodies (#201, #206, CHANGELOG 26.12.20), measured on the repository's own truth set at 0.75:
held-out LED recall went from 11/29 to 0/29 and held-out LED false equivalences from 8/88 to 0/88 when the generic
calculator was replaced (#201), and #206 (Broadcom PLCC-2, Cree XLamp, one Everlight entry) did not recover it (still 0/29).
Parts of vendors the decoder does not read score 0.0 by design, so recall on unread vendors is low and false equivalences
are not the risk. The truth rows were written by the same agents that built the decoders.

## Gotchas

- Every decoded family has a `PartFamilyTypes` rule citing its document; a family without a document gets no rule.
- The old equivalence groups (TLHR5400/5401, LG R971, LM301B, LW E67C, NCSW170, L130, XPERED) and the old 0.9 boost
  for "same family" are gone: no document lists them as interchangeable.
- Truth labels are symmetric, the library is directional: put the dimmer part second in a NOT_EQUIVALENT intensity row.
