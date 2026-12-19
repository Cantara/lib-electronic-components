---
name: similarity-memory
description: Use when working with memory IC similarity calculations - comparing EEPROM/Flash MPNs, understanding I2C/SPI interface matching, equivalent groups across manufacturers, or memory-specific similarity logic.
---

# Memory Similarity Calculator Skill

Guidance for working with `MemorySimilarityCalculator` in the lib-electronic-components library.

---

**For metadata-driven similarity architecture**, see `/similarity-metadata`:
- SpecImportance levels (CRITICAL, HIGH, MEDIUM, LOW, OPTIONAL)
- ToleranceRule types (exactMatch, percentageTolerance, minimumRequired, etc.)
- SimilarityProfile contexts (DESIGN_PHASE, REPLACEMENT, COST_OPTIMIZATION, etc.)
- Calculator integration patterns and gotchas

---

## Overview (December 2026, step S13)

`MemorySimilarityCalculator` scores two serial memory part numbers. The first argument is the original part, the
second the candidate replacement. Values come from `MemoryPartNumberDecoder`, which reads only numbering schemes
documented by the manufacturer (the document URL is next to each table in the source). The score is built by the
shared `GatedSpecScore`; when neither part number decodes it is `UndecodedPartScore` (at most 0.4, 0.0 across detected component families).

There are no equivalent groups and no fallback regex any more. A value that cannot be read is unknown, and unknown
counts as a mismatch.

## Applicable Types

```java
ComponentType.MEMORY
// Any type starting with "MEMORY_"
// Returns true for null to handle unrecognized memory devices
```

## Specs and gates

| Spec | Importance | What is compared | On mismatch or unknown |
|------|-----------|------------------|------------------------|
| type | CRITICAL | EEPROM or NOR Flash, equal | 0.0 |
| capacity | CRITICAL | bits, equal (a larger part is not accepted) | 0.0 |
| interface | CRITICAL | bus; for I2C the address pins the device decodes; for Microwire word size and pinout | 0.0 |
| voltage | HIGH | candidate supply range covers the original's; EEPROM: candidate page size at least the original's; flash: same series and factory option | below the profile minimum (0.74) |
| package | MEDIUM | normalised package, equal | 0.956 when everything else matches |

Speed (clock rate) and temperature grade are not scored. The registry declares `capacity` as `minimumRequired`;
the calculator passes capacity as text so that the rule compares for equality.

## Decoded families

| Family | Document |
|--------|----------|
| Microchip 24AA/24LC/24FC/24C (I2C) | DS21930B, DS20001941L |
| Microchip 25AA/25LC (SPI) | DS22040A |
| Microchip 93AA/93LC/93C (Microwire) | DS21929D |
| Atmel AT24C01C to AT24CM02, AT25010B/020B/040B/128B/256B | Atmel-8700, 8787, 8719, 8866, 8734, 8568, 8720, 8812, 8828, 8707, 8698 |
| Atmel AT24C01A/02/04/08A/16A, AT24C32/64, AT24C128/256, AT24C256B, AT24C512, AT25128A/256A | doc0180, doc0336, doc0670, doc5279, doc1116, doc3368 |
| Winbond W25Q16JV, 32JV, 64JV, 128JV, 128FV, 256JV | the six datasheets, chapter "Ordering Information" |
| Macronix MX25L3233F, MX25L6433F (J/K grade), MX25L12833F, MX25L12835F, MX25U12835F, MX25R6435F | "Part Name Description" of each datasheet |

Everything else is undecoded: ISSI IS25, Winbond W25Q..JW/FW and other densities, ST M24/M95, onsemi CAT24, SST25,
S25FL, GD25, parallel memories, SRAM, DRAM. A device name that is not in a table, or an ordering suffix that does not
follow the documented scheme, also gives nothing.

## Examples (measured, calculator called directly)

```java
calc("24LC256", "24LC512")                    // 0.0   other capacity, both directions
calc("24LC256", "25LC256")                    // 0.0   I2C against SPI
calc("24LC02B", "AT24C02C")                   // 0.0   no address pins against A0 A1 A2
calc("24LC256", "AT24C256")                   // 0.0   earlier AT24C256 decodes A0 A1 only
calc("24LC256", "AT24C256C")                  // 0.956 replacement accepted (package unknown)
calc("AT24C256C", "24LC256")                  // 0.74  1.7 V original, 2.5 V candidate
calc("24LC256-I/SN", "AT24C256C-SSHL-T")      // 1.0
calc("24LC256-I/SN", "24LC256T-I/SN")         // 1.0   tape and reel
calc("W25Q32JVSSIQ", "W25Q64JVSSIQ")          // 0.0
calc("W25Q32JVSSIQ", "W25Q32JVSFIQ")          // 0.956 other package
calc("W25Q32JVSSIQ", "W25Q32JVSSIM")          // 0.74  other factory option (QE, device ID)
calc("W25Q32JVSSIQ", "MX25L3233FM2I-08G")     // 0.74  other vendor
calc("W25Q128JV", "W25Q128JVSIQ")             // 0.74  family name: option unknown
calc("24LC256", "M24C256")                    // 0.0   decoded against undecoded
calc("M24C256", "CAT24C256")                  // at most 0.4, undecoded pair
```

Tests: `MemoryHostilePairTest` (calculator and `MPNUtils.calculateSimilarity`), `MemoryPartNumberDecoderTest`
(every table entry), `MemorySimilarityCalculatorTest`.

## Known limits

- `MPNUtils.calculateSimilarity` only reaches this calculator when type detection gives a memory type for one of the
  parts. For some decoded part numbers (for example bare 93xx names, AT24CM01, Macronix ordering codes) detection
  gives no type or another type and the facade returns 0.0.
- To add a family: add the device table with the document URL to `MemoryPartNumberDecoder`, every entry to
  `MemoryPartNumberDecoderTest`, and the part numbers to `memory_pairs()` in `src/test/resources/golden/make-pairs.py`.
