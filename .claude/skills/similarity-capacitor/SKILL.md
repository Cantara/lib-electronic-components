---
name: similarity-capacitor
description: Use when working with capacitor similarity calculations - comparing ceramic/electrolytic/film capacitor MPNs, understanding value/voltage/dielectric matching, or capacitor-specific similarity logic.
---

# Capacitor Similarity Calculator Skill

Guidance for working with `CapacitorSimilarityCalculator` in the lib-electronic-components library.

---

**For metadata-driven similarity architecture**, see `/similarity-metadata`:
- SpecImportance levels (CRITICAL, HIGH, MEDIUM, LOW, OPTIONAL)
- ToleranceRule types (exactMatch, percentageTolerance, minimumRequired, etc.)
- SimilarityProfile contexts (DESIGN_PHASE, REPLACEMENT, COST_OPTIMIZATION, etc.)
- Calculator integration patterns and gotchas

---

## Overview

`CapacitorSimilarityCalculator` scores two capacitor part numbers from what `CapacitorPartNumberDecoder.decode` reads, with the
shared `GatedSpecScore` (first argument = original, second = candidate replacement). The decoder reads a part only from a
numbering scheme documented by the manufacturer (URL next to each scheme in the class); anything else is empty, and a spec
that cannot be read is a mismatch, not a guess.

| Spec | Importance | Rule |
|------|-----------|------|
| capacitance | CRITICAL | within 5 % |
| voltage | CRITICAL | candidate rating at least the original's |
| dielectric | CRITICAL | exact (tantalum, aluminium electrolytic and ceramic dielectrics never match each other) |
| package (case size) | HIGH | exact; another size is held at 0.74 |
| tolerance | HIGH, directional | see Tolerance below |

The same text after `PackagingSuffix.base` is 1.0. Neither part decoded: `UndecodedPartScore` (string similarity, at most 0.4,
0.0 when the two are detected as different families). One decoded and one not: 0.0. The score is not "same value gives about
0.8": any CRITICAL mismatch is 0.0, a package mismatch is held at 0.74, and a pair that agrees on every spec scores close to 1.0.
The old `calculateLegacySimilarity` (0.3 package, 0.4 value, 0.2 voltage) runs only if the metadata registry has no
`CAPACITOR` entry.

Measured through `MPNUtils.calculateSimilarity` on this repository's code (not on real BOMs):

| Pair | Score |
|------|-------|
| GRM188R71H104KA01D / GRM188R71H104KA93D (packaging/special code only) | 1.0 |
| GRM188R71H104KA01D / GRM21BR71H104KA01D (0603 against 0805) | 0.74 |
| GRM188R71H104KA01D / GRM188R71H103KA01D (100 nF against 10 nF) | 0.0 |
| GRM188R71H104KA93D / GRM188R61H104KA93D (X7R against X5R) | 0.0 |
| GRM188R71H104KA93D / GRM188R71E104KA93D (50 V replaced by 25 V) | 0.0 |
| GRM188R71E104KA93D / GRM188R71H104KA93D (25 V replaced by 50 V) | 0.987 |
| GRM188R71H104MA93D / GRM188R71H104KA93D (20 % replaced by 10 %) | 0.9975 |
| GRM188R71H104KA93D / GRM188R71H104MA93D (10 % replaced by 20 %) | 0.74 |

**Quirk found while writing this skill (not fixed here):** `GRM188R71H104KA01D` against the Samsung `CL10B104KB8NNNC` scores
0.0 although both decode to 100 nF, 50 V, X7R, 0603, 10 %. The calculator runs `PackagingSuffix.base` first, which drops the
final `C` of `...NNNC`; `CapacitorPartNumberDecoder.decode("CL10B104KB8NNN")` is then empty, so one part is decoded and the
other not. The full Samsung number decodes on its own. Check `PackagingSuffix` before relying on Samsung CL numbers.

## Applicable Types

```java
ComponentType.CAPACITOR
ComponentType.CAPACITOR_CERAMIC_MURATA
ComponentType.CAPACITOR_CERAMIC_KEMET
// Any type starting with "CAPACITOR_"
```

Returns `false` for `null` type.

## Capacitance Value Extraction

| MPN Pattern | Value |
|-------------|-------|
| `104` in a Murata/Samsung/KEMET ceramic number | 100 nF (10 x 10^4 pF) |
| `103` | 10 nF |
| electrolytics (Nichicon, Chemi-con, Rubycon) | read in microfarads from the documented code (two digits and a power of ten) |

A bare `10U` or `100N` outside a documented scheme is not decoded.

## Common Manufacturers & Patterns

### Murata GRM Series
```
GRM 188 R 71 H 104 K A01 D
│   │   │  │  │ │   │ │   │
│   │   │  │  │ │   │ │   └── Packaging
│   │   │  │  │ │   │ └────── Termination
│   │   │  │  │ │   └──────── Tolerance (K=10%)
│   │   │  │  │ └──────────── Value (104=100nF)
│   │   │  │  └────────────── Voltage (H=50V)
│   │   │  └───────────────── Dielectric (71=X7R)
│   │   └──────────────────── Thickness
│   └──────────────────────── Size (188=0603)
└──────────────────────────── Series
```

### Samsung CL Series
```
CL 10 B 104 K B8 NNNC
│  │  │ │   │ │  │
│  │  │ │   │ │  └── Packaging
│  │  │ │   │ └───── Voltage (B8=25V)
│  │  │ │   └─────── Tolerance (K=10%)
│  │  │ └─────────── Value (104=100nF)
│  │  └────────────── Dielectric (B=X7R)
│  └───────────────── Size (10=0603)
└──────────────────── Series
```

### Yageo CC Series (layout only: the decoder does NOT read it, see the December 2026 section)
```
CC 0603 KRX 7R 9 BB 104
│  │    │   │  │ │  │
│  │    │   │  │ │  └── Value (104=100nF)
│  │    │   │  │ └───── Voltage (BB=50V)
│  │    │   │  └─────── TCC code
│  │    │   └────────── Dielectric (7R=X7R)
│  │    └──────────────  Tolerance (K=10%)
│  └───────────────────  Size (0603)
└──────────────────────  Series
```

## Dielectric Types

| Type | Characteristics | Temp Range |
|------|-----------------|------------|
| C0G/NP0 | Stable, low loss | -55 to +125°C |
| X5R | Higher capacity | -55 to +85°C |
| X7R | General purpose | -55 to +125°C |
| Y5V | High capacity, variable | -30 to +85°C |

---

## Learnings & Quirks

### Value Notation
- E-series notation: `104` = 10×10⁴ pF = 100nF
- Last digit is multiplier (power of 10)
- `473` = 47×10³ pF = 47nF

### Package Size Mapping
| Imperial | Metric | Murata Code |
|----------|--------|-------------|
| 0402 | 1005 | 155 |
| 0603 | 1608 | 188 |
| 0805 | 2012 | 21 |
| 1206 | 3216 | 31 |

### Voltage Code Variations
- Different manufacturers use different voltage codes
- Murata: H=50V, Samsung: B8=25V
- Always verify voltage compatibility

### Dielectric Compatibility
- Dielectric is a CRITICAL exact match: X7R against X5R scores 0.0, even though they are often interchangeable in a given
  design. The library only says what a document states; it does not decide that a design tolerates the swap.

### Unicode Gotcha: Micro Sign (Milestone 2, January 2026)
**Critical Bug**: The micro sign µ (U+00B5) becomes Greek capital MU Μ (U+039C) when uppercased:
```java
"0.1µF".toUpperCase() // Returns "0.1ΜF" NOT "0.1µF"!
```

**Impact**: If parseCapacitanceValue() uses toUpperCase() before checking for "µF", the check fails silently, returning null. This causes capacitance comparison to be skipped, reducing similarity from ~1.0 to ~0.33 (package match only).

**Solution**: Replace µ→u and Μ→u before normalizing:
```java
String normalized = value.replace("µ", "u").replace("Μ", "u");
normalized = normalizeValue(normalized); // Now safe to toUpperCase
if (normalized.contains("UF")) { // Matches both µF and plain UF
```

**Lesson**: Always handle Greek-origin SI prefixes (µ, Ω) carefully in string normalization logic.

### Tolerance (scored, directional)
- `CapacitorPartNumberDecoder.Decoded.tolerancePercent`: Murata F/G/J/K/M (1/2/5/10/20 %), D 0.5 % from 10 pF; KEMET by dielectric (X7R J/K/M, X5R K/M, C0G F/G/J/K/M). pF tolerances (Murata B/C/W, D below 10 pF; KEMET C0G B/C/D) are turned into a percentage of the decoded capacitance. Letters the part's own table does not list (Murata R, KEMET F on X7R) are unreadable: empty.
- Scored as the `tolerance` spec (HIGH, `maximumAllowed(1.0)`): the second argument is the replacement and must be as tight or tighter. A looser replacement is held at 0.74 (not a drop-in, but not 0.0: a 20 % decoupling capacitor can still stand in). Equal or tighter is accepted.
- Skipped when neither part reads a tolerance; if only one does, the other is a mismatch (held at 0.74).
- Tests: `ToleranceHostilePairTest`, `ToleranceDecoderTest`.

<!-- Add new learnings above this line -->

### Passive vendor schemes (December 2026)

`CapacitorPartNumberDecoder.SCHEMES` decodes, from numbering documents that were fetched and read (URL beside each scheme in the
class): TDK C-series short and long form (C1608X7R1H104K080AA), Samsung CL, AVX MLCC (08055A101JAT2A), Vishay 293D and 592D tantalum,
KEMET T491 tantalum, Nichicon UWT/UCD/UHE/UWX, Chemi-con MVE (SMD) and KMQ (radial), Rubycon ZLH. Not decoded because the document
could not be read: TDK CGA/CGJ automotive, Yageo CC, AVX TAJ/TPS, KEMET COTS T-series, Nichicon UWX code tables, Rubycon lead-forming codes.
- Tantalum and aluminium electrolytic return the dielectric `tantalum` / `aluminium electrolytic`, so they never match a ceramic part
  (dielectric is CRITICAL). Capacitance of electrolytics is read in microfarads (2 digits and a power of ten); ceramics in picofarads.
- Samsung `K` is `X7R(S)` (X7R with a DC-bias spec), a different dielectric from `B` = X7R. Asymmetric tolerance letters (Z, P, H, L, U, V) are empty.
- A configuration or case code the document does not map to an inch size (592D letters, Nichicon configuration, Chemi-con size) is
  returned with its series as an opaque size key.
- Tests: `PassiveVendorDecodersTest`, `PassivePackagingSuffixTest`.
