---
name: memory
description: Use when working with memory components - Flash, EEPROM, SRAM, DRAM. Includes adding patterns, parsing memory MPNs, extracting capacity, interface type, and speed information.
---

# Memory Component Skill

Guidance for working with memory components in the lib-electronic-components library.

## Supported Manufacturers & Patterns

| Manufacturer | Handler | MPN Patterns | Example |
|--------------|---------|--------------|---------|
| Winbond | `WinbondHandler` | `W25Q#`, `W25X#`, `W##` | `W25Q128JVSIQ` |
| Micron | `MicronHandler` | `MT#`, `N25Q#`, `M25P#` | `MT25QL128ABA` |
| ISSI | `ISSIHandler` | `IS#`, `IS25LP#`, `IS25WP#` | `IS25LP128F` |
| Microchip | `MicrochipHandler` | `AT24C#`, `AT25#`, `SST26#` | `AT24C256` |
| Macronix | Various | `MX25#` | `MX25L12835F` |
| Cypress/Infineon | `CypressHandler` | `S25FL#`, `FM24#` | `S25FL128S` |

## ComponentTypes

```java
// Base types
ComponentType.MEMORY
ComponentType.MEMORY_FLASH
ComponentType.MEMORY_EEPROM

// Manufacturer-specific types
ComponentType.MEMORY_FLASH_WINBOND
ComponentType.MEMORY_EEPROM_WINBOND
ComponentType.MEMORY_MICRON
ComponentType.MEMORY_ISSI
ComponentType.MEMORY_MICROCHIP
ComponentType.MEMORY_ATMEL
ComponentType.MEMORY_INFINEON
ComponentType.MEMORY_NXP
ComponentType.MEMORY_ST
ComponentType.MEMORY_RENESAS
ComponentType.MEMORY_MAXIM
```

## Flash Memory

### Winbond W25Q Series (SPI NOR Flash)

```
W25Q 128 JV SIQ
│    │   │  │
│    │   │  └── Package + temperature + option (S=SOIC-8 208mil, I=industrial, Q=factory option that sets
│    │   │      the device ID and QE default; the package code differs by density, see the decoder table)
│    │   └───── Series/option (JV and FV are 3.3 V parts; the 1.8 V series is JW/FW, which the decoder does not read)
│    └───────── Density (128=128Mbit)
└────────────── Series
```

### Common Densities

| Code | Size |
|------|------|
| 32 | 32Mbit (4MB) |
| 64 | 64Mbit (8MB) |
| 128 | 128Mbit (16MB) |
| 256 | 256Mbit (32MB) |
| 512 | 512Mbit (64MB) |

### Interfaces

| Type | Description | Speed |
|------|-------------|-------|
| SPI | Serial Peripheral Interface | 50-133MHz |
| QSPI | Quad SPI | 104-133MHz |
| DSPI | Dual SPI | 80-104MHz |
| Parallel | Parallel interface | Various |

## EEPROM

### Microchip AT24C Series (I2C EEPROM)

```
AT24C 256 C
│     │   │
│     │   └── Temperature range (C=Commercial)
│     └────── Density (256=256Kbit)
└──────────── Series (I2C EEPROM)
```

### Common EEPROM Series

| Series | Interface | Organization |
|--------|-----------|--------------|
| AT24C | I2C | x8 |
| AT25 | SPI | x8 |
| 93C | Microwire | x8/x16 |

## SRAM

### Patterns

| Manufacturer | Pattern | Example |
|--------------|---------|---------|
| ISSI | `IS61#`, `IS62#` | `IS62WV12816BLL` |
| Cypress | `CY62#`, `CY7C#` | `CY62256NLL` |

## Adding New Memory Patterns

1. In the manufacturer handler's `initializePatterns()`:
```java
registry.addPattern(ComponentType.MEMORY, "^NEWMEM[0-9].*");
registry.addPattern(ComponentType.MEMORY_FLASH, "^NEWMEM[0-9].*");
registry.addPattern(ComponentType.MEMORY_MANUFACTURER, "^NEWMEM[0-9].*");
```

2. Add to `getSupportedTypes()`:
```java
types.add(ComponentType.MEMORY);
types.add(ComponentType.MEMORY_FLASH);
types.add(ComponentType.MEMORY_MANUFACTURER);
```

## Similarity Calculation

`MemorySimilarityCalculator` scores serial EEPROM and NOR flash through `MemoryPartNumberDecoder` and `GatedSpecScore` (see
`/similarity-memory` for the gates and measured examples). Type, capacity and interface are CRITICAL and must be equal (a
larger part is not accepted); the supply range, EEPROM page size and flash device option are directional; package is exact;
speed grade and temperature grade are NOT scored. It only knows the families listed in that skill (Microchip 24/25/93,
Atmel AT24/AT25, six Winbond W25Q parts, six Macronix MX25 parts). NOT decoded: ISSI IS25, Winbond 1.8 V series, ST M24/M95,
onsemi CAT24, SST25, S25FL, GD25, Micron, parallel memories, SRAM and DRAM. Those score as undecoded (at most 0.4, or 0.0 against
a decoded part).

## Package Codes

Package codes are not universal. Winbond W25Q32JV: `SN` SOIC-8 150mil, `SS` SOIC-8 208mil, `SF` SOIC-16 300mil, `ZP` WSON-8 6x5mm;
W25Q128JV: `S` SOIC-8 208mil, `F` SOIC-16 300mil, `P` WSON-8 6x5mm. Microchip EEPROM: `SN` SOIC-8 3.90mm, `P` PDIP-8,
`ST` TSSOP-8. Read the per-density table in `MemoryPartNumberDecoder` (each cites its datasheet) instead of a general list.

## Memory Type Detection

The library can detect memory types from MPN patterns:

```java
// Detect flash memory
ComponentType type = ComponentType.fromMPN("W25Q128JVSIQ");
// Returns MEMORY_FLASH_WINBOND

// Detect EEPROM
ComponentType type = ComponentType.fromMPN("AT24C256");
// MPNUtils.getComponentType gives MEMORY_ATMEL, ComponentTypeDetector gives MEMORY_MICROCHIP:
// the two paths can disagree, and the similarity facade needs a type for both parts
```

---

## Learnings & Quirks

<!-- Record component-specific discoveries, edge cases, and quirks here -->
