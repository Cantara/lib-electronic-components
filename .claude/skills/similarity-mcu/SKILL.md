---
name: similarity-mcu
description: Use when working with MCU/microcontroller similarity calculations - comparing microcontroller MPNs, what MicrocontrollerSimilarityCalculator does and does not know, why MCU scores are heuristic, or why an MCU pair is not decoded.
---

# MCU Similarity Calculator Skill

Guidance for the MCU-related calculators in the lib-electronic-components library.

**For metadata-driven similarity architecture**, see `/similarity-metadata` and `/similarity-calculator-architecture`.

## Status: not decoded

Microcontrollers are NOT on the documented-spec gated scoring of 26.12.20. There is no `McuPartNumberDecoder`, no cited
document per family, no `GatedSpecScore` and no `UndecodedPartScore`. Flash size, RAM, I/O count, clock and peripherals are
not read from any part number (the metadata declares them, but the calculator code says they are "not extracted yet").
Every MCU score is a heuristic over the manufacturer handler's series and package guess. Do not treat an MCU score as a
replacement verdict, and do not quote a figure for it as measured accuracy: the repository's truth set has no MCU rows.
Families the library detects as MCU (STM32, AVR, PIC, MSP430, ESP32, LPC and others) are detected, not decoded.

## Which calculator runs

- `MicrocontrollerSimilarityCalculator` is the only one registered in `MPNUtils.calculateSimilarity`. Applicable types:
  `MICROCONTROLLER`, `MICROCONTROLLER_ATMEL`, `MICROCONTROLLER_INFINEON`, `MICROCONTROLLER_ST`, `MCU_ATMEL`. Other MCU types
  (for example `MICROCONTROLLER_MICROCHIP`, `MICROCONTROLLER_NXP`) are not applicable here and fall through to the default
  similarity of `MPNUtils`.
- `MCUSimilarityCalculator` (family 50 %, series 30 %, feature letters 20 %, family groups PIC/STM/ATM/MSP) is not in the
  `MPNUtils` calculator list. It can be called directly; do not describe it as what the facade does.

## How `MicrocontrollerSimilarityCalculator` scores (metadata path)

1. `isOfficialReplacement` of the manufacturer handler in either direction: 0.9.
2. Otherwise a weighted average of two comparisons, normalised: series (same series 1.0, same manufacturer 0.7, other
   manufacturer 0.5) and package code (equal 1.0, different 0.3). Series and package come from the handler's
   `extractSeries` and `extractPackageCode`, which are pattern guesses, not documented decoders.
3. No spec compared: 0.5.

Measured through `MPNUtils.calculateSimilarity` on this repository's code (not on real BOMs, and not an accuracy figure):
ATMEGA328P-AU / ATMEGA328P-PU 0.9; ATMEGA328P / ATMEGA328 0.9; STM32F103C8T6 / STM32F103CBT6 0.77; PIC16F877A / PIC18F4550 0.7;
ATMEGA328P / STM32F103C8T6 0.5. Notably a different flash size or pin count within one STM32 line is not penalised by any
documented rule.

## Rules when changing it

- Follow the other families: add a decoder that reads only documented ordering schemes (URL beside each table), score with
  `GatedSpecScore`, unknown is a mismatch, and add hostile pairs at both levels (calculator and `MPNUtils`) and truth rows
  with the document URL. Until then, keep MCU scores out of any claim of "equivalent".
- Package codes vary by manufacturer and by position (STM32 second-to-last character, AVR after the hyphen).

<!-- Add new learnings above this line -->
