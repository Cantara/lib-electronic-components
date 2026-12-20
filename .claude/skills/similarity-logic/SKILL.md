---
name: similarity-logic
description: Use when working with logic IC similarity calculations - comparing 74xx series and CD4000 CMOS part numbers, LogicICPartNumberDecoder, technology family (LS, HC, HCT, AHC, LVC), package, grade and revision gates, or why a logic pair scores 0.0, 0.74 or is not decoded.
---

# Logic IC Similarity Calculator Skill

Guidance for `LogicICSimilarityCalculator` and `LogicICPartNumberDecoder` (S15, behaviour change in 26.12.20, PR #194).
The older behaviour (technology groups "interchangeable" at 0.9, function groups, 0.3 for different functions,
`CD4001BE`/`CD4001BM` at 0.96) is gone: no document calls those families interchangeable.

**For the scoring architecture**, see `/similarity-metadata` and `/similarity-calculator-architecture`.

## Applicable types

`LOGIC_IC`, `LOGIC_IC_NEXPERIA`, `LOGIC_IC_DIODES` and `IC`. `null` gives `false`. Logic families are typed by
`PartFamilyTypes` (one rule per family with its document URL), which is read before the manufacturer handlers; TI
`SN74`/`SN54`, `CD74HC`/`HCT` and onsemi `MC74` are typed `LOGIC_IC` by `MPNUtils.getComponentType`
(`ComponentTypeDetector.determineComponentType` answers `IC` for the 74-series by policy).

## How it scores

The first part number is the original, the second the candidate replacement. `PackagingSuffix.base` drops tube/reel
codes and the `G4`/`E4` finish codes that the cited TI and onsemi documents say do not change the device. Then
`LogicICPartNumberDecoder.decode` reads the part, but only from a numbering document cited in the class Javadoc.
A value it cannot read is unknown, and unknown is a mismatch in `GatedSpecScore`. Neither part decoded: `UndecodedPartScore`
(at most 0.4). Same text: 1.0.

| Spec | Importance | Rule |
|------|-----------|------|
| function | CRITICAL | function number together with the bit width (`1G`, `2G`, `3G`): a single gate is not the quad gate with the same number. Different function: 0.0 |
| series | HIGH | 74xx against 4000: 0.0 |
| technology | MEDIUM and a gate | family and special feature (`HC`, `HCT`, `LS`, `AHC`, `LVC`, `LVCH`, 4000 `B`/`UB`). Another technology is held at 0.74, also HC against HCT in both directions (different supply range and input thresholds in the TI datasheets) |
| package | LOW and a gate | canonical package name; another or unreadable package is held at 0.74. A bare name (`74HC00`) states no package and is not compared on package |
| grade | gate | 54 (military) against 74 (commercial): held below the minimum |
| revision letter | gate | compared only between the same manufacturer (`SN74HC574` and `SN74HC574A` are two devices in the TI tables) |

Measured through `MPNUtils.calculateSimilarity` on this repository's code (not on real BOMs):

| Pair | Score |
|------|-------|
| 74HC00 / 74LS00, either direction | 0.74 |
| CD4001BE / CD4001BM (DIP against SOIC) | 0.74 |
| SN74HC00N / SN74HC00D | 0.74 |
| SN74HC00N / SN74HCT00N | 0.74 |
| 74LS00 / 74LS74, 74HC00 / 74HC02, CD4001BE / CD4011BE | 0.0 |
| 74LS00 / CD4001 (74xx against 4000) | 0.0 |
| bare `74HC` against `74HC00` | 0.0 |
| SN74HC00DR / SN74HC00D (reel) | 1.0 |
| SN74HC00DR / MC74HC00ADR2G (TI against onsemi, both documented) | 1.0 |

## Decoded, and not decoded

Decoded (document URL next to each table in the class): TI `SN74`/`SN54` with the families of the SLYB236 list and the
package codes of the cited datasheets; `CD74HC`/`HCT`; `CD4000` buffered `B` and unbuffered `UB`; standard TTL without a
family letter (`SN7400`); onsemi `MC74HC/HCT/VHC/VHCT/LCX/AC/ACT` and `MC14017B`, `MC14040B`, `MC14051B/52B/53B`, `MC14093B`
(read as the same function as the `CD4xxx` part, because those data sheets say pin-for-pin replacement); bare names such
as `74HC00` with the TI family list and no package.

Not decoded (every field empty): Nexperia (the server refused every request), TI `SNJ54`/`5962`, onsemi/Fairchild `NC7S`,
`MM74`, other onsemi `MC14xxx`, ST `M74HC`, Nexperia `HEF40xx`, `74LVC1G` with a vendor suffix, onsemi `N` (PDIP) and `-Q`
suffixes, and any family not in SLYB236.

## Rules when extending

1. Read the document and put its URL next to the table. Never invent a code or a URL.
2. Add the decoder test row, a hostile pair at both levels (calculator and `MPNUtils`), and truth rows with the URL.
3. Different technology families are never called equivalent without a document that says so.

<!-- Add new learnings above this line -->
