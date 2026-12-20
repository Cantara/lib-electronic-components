---
name: semiconductor
description: Use when working with discrete semiconductor components - diodes, transistors, MOSFETs, IGBTs. Includes adding patterns, parsing MPNs, extracting voltage/current ratings, and package codes.
---

# Semiconductor Component Skill

Guidance for working with discrete semiconductor components (diodes, transistors, MOSFETs) in the lib-electronic-components library.

## Diodes

### Supported Manufacturers & Patterns

| Manufacturer | Handler | MPN Patterns | Example |
|--------------|---------|--------------|---------|
| Vishay | `VishayHandler` | `1N4###`, `1N5###`, `BAT#`, `BZX#` | `1N4007`, `BAT54S` |
| ON Semi | `OnSemiHandler` | `1N47##`, `MUR###` | `1N4742A` |
| Diodes Inc | `DiodesIncHandler` | `1N#`, `BAV#`, `BAS#` | `1N4148W` |
| Nexperia | `NexteriaHandler` | `BZX#`, `BAT#`, `BAV#` | `BZX84C5V1` |

### ComponentTypes

```java
ComponentType.DIODE
ComponentType.DIODE_VISHAY
ComponentType.DIODE_ON
ComponentType.DIODE_ROHM
```

### Common Diode Series

| Series | Type | Typical Specs |
|--------|------|---------------|
| 1N400x | Rectifier | 1A, 50-1000V |
| 1N5400 | Rectifier | 3A, 50-1000V |
| 1N4148 | Signal | 100mA, 75V |
| 1N47xx | Zener | Various voltages |
| BAT54 | Schottky | 200mA, 30V |
| BZX84 | Zener SMD | Various voltages |

## Transistors

### Supported Manufacturers & Patterns

| Manufacturer | Handler | MPN Patterns | Example |
|--------------|---------|--------------|---------|
| Vishay | `VishayHandler` | `2N####`, `BC###` | `2N2222A`, `BC547B` |
| ON Semi | `OnSemiHandler` | `2N####`, `BC###`, `MMBT#` | `MMBT3904` |
| Nexperia | `NexteriaHandler` | `PMBT#`, `PBSS#` | `PMBT2222A` |

### ComponentTypes

```java
ComponentType.TRANSISTOR
ComponentType.TRANSISTOR_VISHAY
ComponentType.TRANSISTOR_NXP
ComponentType.BIPOLAR_TRANSISTOR_NEXPERIA
```

### Common Transistor Series

| Series | Type | Typical Use |
|--------|------|-------------|
| 2N2222 | NPN | General purpose |
| 2N3904 | NPN | Low power |
| 2N3906 | PNP | Low power |
| BC547 | NPN | General purpose SMD |
| MMBT3904 | NPN | SMD version of 2N3904 |

## MOSFETs

### Supported Manufacturers & Patterns

| Manufacturer | Handler | MPN Patterns | Example |
|--------------|---------|--------------|---------|
| Infineon | `InfineonHandler` | `IRF#`, `IRL#`, `IRFP#`, `IRFB#` | `IRF540N`, `IRL3803` |
| Vishay | `VishayHandler` | `SI#`, `SIS#`, `SIR#` | `SI2302CDS` |
| ON Semi | `OnSemiHandler` | `FQP#`, `NTD#` | `FQP30N06L` |
| ST | `STHandler` | `STF#`, `STP#`, `STD#` | `STP55NF06` |
| Nexperia | `NexteriaHandler` | `PMV#`, `PSMN#` | `PMV45EN` |
| Toshiba | `ToshibaHandler` | `TPC#`, `TPN#` | `TPC8107` |
| ROHM | `RohmHandler` | `RQ#`, `RGT#` | `RQ5E050AJ` |

### ComponentTypes

```java
ComponentType.MOSFET
ComponentType.MOSFET_INFINEON
ComponentType.MOSFET_VISHAY
ComponentType.MOSFET_ONSEMI
ComponentType.MOSFET_ST
ComponentType.MOSFET_NEXPERIA
ComponentType.MOSFET_TOSHIBA
ComponentType.MOSFET_ROHM
ComponentType.MOSFET_NXP
ComponentType.MOSFET_DIODES
```

### MPN Structure - Infineon IRF Series
```
IRF 540 N
│   │   │
│   │   └── Package (N=TO-220, S=D2PAK, L=TO-262)
│   └────── Part number (voltage/current encoding)
└────────── Series (IRF=Standard, IRL=Logic Level)
```

### MOSFET Key Parameters

| Parameter | Description |
|-----------|-------------|
| Vds | Drain-Source Voltage |
| Rds(on) | On-Resistance |
| Id | Continuous Drain Current |
| Qg | Total Gate Charge |

## IGBTs

### ComponentTypes

```java
ComponentType.IGBT_INFINEON
ComponentType.IGBT_ONSEMI
ComponentType.IGBT_TOSHIBA
```

### Patterns
- Infineon: `IKP#`, `IKW#`
- Toshiba: `GT#`

## Adding New Semiconductor Patterns

1. In the manufacturer handler's `initializePatterns()`:
```java
registry.addPattern(ComponentType.MOSFET, "^NEWMOS[0-9].*");
registry.addPattern(ComponentType.MOSFET_MANUFACTURER, "^NEWMOS[0-9].*");
```

2. Add to `getSupportedTypes()`:
```java
types.add(ComponentType.MOSFET);
types.add(ComponentType.MOSFET_MANUFACTURER);
```

## Type detection

`PartFamilyTypes` is read before the handlers: BD135 to BD140 and onsemi PNP codes are transistors (BD135 to BD140 were typed
as voltage regulators before #200), and LED families listed in `/similarity-led` are typed from their documents.

## Similarity Calculators

All three are on documented-spec gated scoring: a part is decoded only from a datasheet table cited in the decoder, unknown is
a mismatch, and the first argument is the original, the second the replacement (ratings are directional).

- `DiodeSimilarityCalculator` (`/similarity-diode`): type (signal, rectifier, Schottky, zener) CRITICAL, voltage and current
  CRITICAL (zener voltage exact). Only the families in that skill are decoded; SS/SB/SR/MBR, BAV/BAS/BAW, BZX79, BZT52 are not.
- `TransistorSimilarityCalculator` (`/similarity-transistor`): polarity, VCEO and IC CRITICAL; another gain group is held at 0.74.
  NPN against PNP is 0.0. SMD MMBT/PMBT numbers are not in the decoder tables.
- `MosfetSimilarityCalculator` (`/similarity-mosfet`): channel, voltage and current CRITICAL. Only 25 listed devices
  (Vishay, Infineon, onsemi, ST) are decoded; there are no cross-manufacturer equivalence groups.
- IGBTs have no similarity calculator.

## Common Packages

| Package | Description |
|---------|-------------|
| TO-220 | Through-hole power |
| TO-247 | High power |
| D2PAK | SMD power |
| SOT-23 | Small SMD |
| SOT-223 | Medium SMD |
| DPAK | SMD power |

---

## Learnings & Quirks

<!-- Record component-specific discoveries, edge cases, and quirks here -->
