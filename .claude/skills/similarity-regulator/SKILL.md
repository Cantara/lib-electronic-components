---
name: similarity-regulator
description: Use when working with voltage regulator similarity - VoltageRegulatorPartNumberDecoder (78xx/79xx, LM317/LM337, 1117 family, LM2940/LM2937, AP2112, AP2127, NCP115, TI TLV758P/TLV755P/TPS731/TLV733P/TLV700/TLV62569, LM2596/LM2576), GatedSpecScore gates, PackagingSuffix rules, truth rows for regulators.
---

# Voltage Regulator Similarity Skill

`VoltageRegulatorSimilarityCalculator` scores regulators with `GatedSpecScore` from fields given by
`VoltageRegulatorPartNumberDecoder`. The first part number is the original, the second the candidate replacement.

For the metadata architecture see `/similarity-metadata`; for the shared gates see `/similarity-calculator-architecture`.

## What is decoded, and from which document

A part number is decoded only if it is an ordering code or device name printed in a manufacturer document (the URL is
next to each rule in the decoder). Anything else is `Decoded.EMPTY`: unknown, never a guess.

| Series (group) | Parts | Document |
|----------------|-------|----------|
| `78xx` (1 A, positive) | onsemi `MC78xx`, ST `L78xx`, TI `LM7805/12/15`, `LM340` | mc7800-d, l78, lm340 |
| `79xx` (1 A, negative) | onsemi `MC79xx` | mc7900-d |
| `78Lxx` (100 mA) | ST `L78Lxx` | l78l |
| `LM317` / `LM337` (1.5 A, adjustable, +/-) | onsemi, TI | lm317-d, lm317, lm337 |
| `1117` (800 mA) | TI `LM1117`, `AMS1117`, ST `LD1117` | lm1117, AMS1117 datasheet, ld1117 |
| `LM2940` (1 A), `LM2937` (500 mA) | TI | lm2940-n, lm2937 |
| `AP2112` (600 mA) | Diodes Inc | AP2112 |
| `LM2596`, `LM2576`, `LM2576HV` (3 A buck) | TI | lm2596, lm2576 |
| `TLV758P` (500 mA, adjustable), `TLV755P` (500 mA), `TPS731` (150 mA), `TLV733P` (300 mA), `TLV700` (200 mA) | TI | tlv758p, tlv755p, tps731, tlv733p, tlv700 |
| `TLV62569`, `TLV62569P` (2 A buck, adjustable; P = power good) | TI | tlv62569 |
| `AP2127` (300 mA) | Diodes Inc | AP2127 |
| `NCP115A`, `NCP115C` (300 mA; normal and slow slew rate) | onsemi | ncp115-d |

TI LDO voltage codes follow each Device Nomenclature table: two digits = d.d V, three = d.dd V (`185` = 1.85 V,
`075` = 0.75 V), `01` = adjustable where the table says so (TLV758P, TPS731). A name decodes only when it, or its device
and package with the quantity letter (R, T, J) and the named suffixes (M3, the TLV733P orientation `3`) removed, is in
the package option addendum (`VoltageRegulatorOrderables`). G4 rows are printed and decode, but no table explains G4,
so it is not a packaging code. The 5-pin SOT-23 is written `SOT-25` (TI DBV, AP2127 K), as the AP2112 document names
it; TLV755P DYD (with a thermal pad) is a package of its own. NCP115's T1G/T2G/TBG/TCG endings are printed names the
table does not explain.

Fields: series, topology (LINEAR / BUCK), kind (FIXED / ADJUSTABLE), polarity, volts (empty for adjustable), amps
(current class), package (`TO-220`, `TO-263` = D2PAK/DDPAK, `TO-252` = DPAK, `SOT-223` ...), temperature range, tolerance
class. A bare `LM7805` gives series, voltage, polarity and current but no package or grade.

Not decoded (unknown, documents not read or not readable): bare `7805`/`7812`/`7905`, `LM7808`, `LM7809`, `LM79xx`,
`LM338`, `LM350`, `LM317T` variants not in a table (`LM317LZ`), `NCV78xx`, Microchip `MCP1700/1702`, the TPS7 and
TLV7 families not in the table above (`TPS732`, `TLV702`, the automotive `Q1` parts), `MP1584`, `AMS1117-ADJ`.

## Scoring (all through `GatedSpecScore`)

- Critical (mismatch is 0.0): regulator type (topology + fixed/adjustable), output voltage, polarity. 7805 vs 7812 = 0.0,
  7805 vs 7905 = 0.0, fixed vs adjustable = 0.0, buck vs linear = 0.0.
- Held below the profile minimum (0.74): candidate current below the original's, another package (TO-220 vs D2PAK; a
  package one part number does not name counts), another temperature range or tolerance class, another series.
- Unknown against known is 0.0; unknown against unknown is `UndecodedPartScore` (capped 0.4) only when both carry a
  regulator family stem, else 0.0 (the type detector sends `BD139` here).
- Same text is 1.0. `LM7805CT/NOPB`, `MC7805CTG`, `L7805CV` (same voltage, TO-220, 0..125 C, 1 A class) are equal.

## Packaging suffix

`PackagingSuffix` drops only codes of a read table: onsemi `G`/`R4G`/`RKG` on MC78, MC79, LM317; ST `-TR` on L78
DPAK/D2PAK; ST L78L `-TR`/`TR`/`-AP`; Diodes `TRG1`; since 2026-12 also onsemi MC78M `RKG`/`G`, MC78L `R2G`/`RAG`/`REG`/`RMG`/`RPG`, LM2931 `R2G`/`RAG`/`RPG`, and TI `X` (large reel) on LM2576/LM2937/LM2940/LM1117, TLV755P `R`/`T`, TPS5430/31 `R` (`PackagingRules`). ST L79 `-DG` (dual gauge lead frame) is NOT dropped: it is a lead-frame variant, not packaging.

## Routing

`MPNUtils.calculateSimilarity` answers 1.0 before type detection for a pair that differs only in a documented packaging
suffix. Otherwise it needs a type for both parts. Since #196 and #200 `PartFamilyTypes` (read before the handlers, one rule
per family with its document URL) types `LM340`, `LM1117`, `AMS1117`, `LD1117`, `LM2596`, `LM2576`, `LM2940`, `LM2937` and
`LM337` as voltage regulators; `LM337` is no longer an op-amp and `BD135` to `BD140` are no longer regulators (they are
transistors). Measured through `MPNUtils.calculateSimilarity` on this repository's code (not on real BOMs): LM7805 / LM7812 0.0,
LM7805 / LM7905 0.0, LM317 / LM337 0.0, LM317 / LM317K 0.0, LM7805MP / LM7805T 0.0, LM7805CT/NOPB / MC7805CTG 1.0,
L7805CV / MC7805CTG 1.0. A regulator family that has no `PartFamilyTypes` rule can still get no type or a wrong type from
the handlers, and the facade then answers 0.0 even when the calculator would score the pair; check with
`MPNUtils.getComponentType` first.

## Adding a part

Read the ordering table, add the rule with the URL and the fields the document gives, add a decoder test row and a
hostile pair in both levels (calculator and `MPNUtils`), add truth rows with the URL you read.
