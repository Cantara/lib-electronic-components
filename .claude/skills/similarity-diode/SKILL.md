---
name: similarity-diode
description: Use when working with diode similarity calculations - comparing signal/rectifier/zener/Schottky diode MPNs, understanding equivalent groups like 1N4148/1N914, or diode-specific similarity logic.
---

# Diode Similarity Calculator Skill

Guidance for working with `DiodeSimilarityCalculator` in the lib-electronic-components library.

---

**For metadata-driven similarity architecture**, see `/similarity-metadata`:
- SpecImportance levels (CRITICAL, HIGH, MEDIUM, LOW, OPTIONAL)
- ToleranceRule types (exactMatch, percentageTolerance, minimumRequired, etc.)
- SimilarityProfile contexts (DESIGN_PHASE, REPLACEMENT, COST_OPTIMIZATION, etc.)
- Calculator integration patterns and gotchas

---

## Overview

`DiodeSimilarityCalculator.calculateSimilarity(original, candidate, registry)` answers "can the candidate replace the
original". It is not symmetric.

0. Shared rules first: a packaging suffix listed in `PackagingSuffix` / `PackagingRules` (cited ordering tables only; onsemi `T1G`/`T3G`, `LT1G`/`LT3G`, `BRLG`, Diodes `-A`/`-T`, ST `RL`) is dropped from both
   part numbers (`MPNUtils.calculateSimilarity` also answers 1.0 for a pair that differs only in such a suffix, even when no type is detected); the same text (ignoring case and blanks) is 1.0 (`GatedSpecScore.sameText`).
1. `DiodePartNumberDecoder.decode` reads function, voltage, current (zener: power) and package from each part number.
   It only knows type numbers and ordering suffixes that a manufacturer document lists; each table in the class cites
   its document. Anything else is `Decoded.EMPTY`: no guess, no default.
2. Neither part decodes: `UndecodedPartScore` (string similarity, never above 0.4, and 0.0 when the two parts are
   detected as different component families), or 0.0 when a part number does not start with a diode prefix.
3. Otherwise `GatedSpecScore` with the `DIODE` metadata:

| Spec | Importance | Rule | Mismatch gives |
|------|------------|------|----------------|
| `type` (SIGNAL, RECTIFIER, ULTRAFAST_RECTIFIER, SCHOTTKY, ZENER) | CRITICAL | exact | 0.0 |
| `voltageRating` | CRITICAL | candidate >= original; zener: exact | 0.0 |
| `currentRating` (zener: power, since IZ = Ptot / VZ) | CRITICAL | candidate >= original | 0.0 |
| `package` (for BAT54 also the circuit: single, common anode, common cathode, series) | HIGH | exact | below the profile minimum (0.74) |

One part decoded and the other not is a mismatch on every spec: 0.0.

## Applicable Types

`ComponentType.DIODE`, any type starting with `DIODE_`, any type whose base type is `DIODE`. `null` gives `false`.

## What is decoded

| Family | Document |
|--------|----------|
| 1N4001..1N4007 | onsemi 1N4001/D, Vishay 88503, Diodes Inc. ds28002 |
| 1N5400..1N5408 | Vishay 88516, onsemi 1N5400/D |
| RL201..RL207 (2 A, DO-15) | MCC RL201 THRU RL207 |
| 1N5817..1N5819, 1N5820..1N5822 | onsemi 1N5817/D and 1N5820/D, Vishay 88525, Diodes Inc. ds23001 |
| BAT42, BAT43, BAT46, BAT48 | Vishay 85660 and 85662, ST BAT48 |
| BAT54, BAT54A, BAT54C, BAT54S | Diodes Inc. ds11005, onsemi BAT54SLT1/D |
| MUR105..MUR160, MUR180E, MUR1100E, MUR405..MUR460, MUR805..MUR860 | onsemi MUR120/D, MUR180E/D, MUR420/D, MUR820/D |
| UF4001..UF4007 | Vishay 88755 |
| 1N914, 1N4148 | onsemi 1N914/D, Vishay 81857 and 85622 |
| 1N4728A..1N4761A, 1N5221..1N5267 (B, C) | Vishay 85816 and 85588 |
| BZX55B/C, BZX85C, BZX84C (onsemi LT1G, Diodes Inc. -7-F), BZX84B (onsemi) | Vishay 85604 and 85607, onsemi BZX84C2V4LT1/D, Diodes Inc. ds18001 |

Not decoded, so capped or 0.0: BAV/BAS/BAW, BAT41/BAT85, SS/SB/SR/MBR, FR10x, MUR15xx, BZX79, BZX384, BZT52, the
hyphenated `BZX84-C5V1` form, `1N4733` without the A, the surface-mount `1N4148W` variants, 1N914A/B, 1N4448 and any
ordering suffix the cited documents do not list (`1N4148-TR`, `1N4007W`).

## Examples (measured)

```java
calculator.calculateSimilarity("1N5819", "1N5817", registry);  // 0.0   40 V replaced by 20 V
calculator.calculateSimilarity("1N5817", "1N5819", registry);  // 0.986 20 V replaced by 40 V
calculator.calculateSimilarity("1N4148", "1N914", registry);   // 1.0   same ratings, one onsemi data sheet
calculator.calculateSimilarity("1N4148", "1N4007", registry);  // 0.0   signal diode vs rectifier
calculator.calculateSimilarity("1N4007", "RL207", registry);   // 0.74  DO-41 vs DO-15
calculator.calculateSimilarity("BAT54A", "BAT54S", registry);  // 0.74  common anode vs series
calculator.calculateSimilarity("1N4733A", "1N4742A", registry); // 0.0  5.1 V vs 12 V zener
calculator.calculateSimilarity("1N4733A", "BZX85C5V1", registry); // 1.0
calculator.calculateSimilarity("SS14", "SS16", registry);      // 0.3   not decoded, capped
```

Tests: `DiodeHostilePairTest` (calculator and facade), `DiodePartNumberDecoderTest` (every table entry).

---

## Learnings & Quirks

### 1N400x Series Pattern
- 1N = JEDEC prefix
- 400x = 1A rectifier series
- x = voltage code (1=50V through 7=1000V)

### Zener Voltage Codes
- 1N47xxA and 1N52xx are registered numbers: the voltage comes from the tables in `DiodePartNumberDecoder`
- BZX55/BZX84/BZX85 spell the voltage (`5V1` = 5.1 V); only the voltages the series document lists are accepted

### Schottky Configurations
- BAT54 = Single diode
- BAT54S = Series dual (2 diodes in series)
- BAT54A = Common anode
- BAT54C = Common cathode
- Same die and ratings, different circuit in the same SOT-23 body: not interchangeable

### Signal vs Rectifier
- Signal diodes (1N4148): Fast switching, low current
- Rectifier diodes (1N4007): Higher current, slower

<!-- Add new learnings above this line -->
