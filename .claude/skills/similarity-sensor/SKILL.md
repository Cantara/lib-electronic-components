---
name: similarity-sensor
description: Use when working with sensor similarity calculations - comparing temperature, humidity, pressure, accelerometer or current sensor MPNs, measured quantity, interface, package, accuracy grade, supply range, or why a sensor pair scores 0.0, below 0.75 or is not decoded.
---

# Sensor Similarity Calculator Skill

Guidance for `SensorSimilarityCalculator` and `SensorPartNumberDecoder` (S18, behaviour change). For the scoring
architecture see `/similarity-metadata` and `/similarity-calculator-architecture`.

## What it does now

The first part number is the original, the second the candidate replacement. `SensorPartNumberDecoder` knows a part
only from a cited manufacturer document; everything else decodes to empty (unknown, never a guess).

| Spec | Importance | Rule |
|------|-----------|------|
| measured quantity | CRITICAL | BME280 (humidity, pressure, temperature) against BMP280 (pressure, temperature) is 0.0 |
| interface | CRITICAL | analog, 1-Wire, I2C, I2C+SPI. LM35 against TMP117: 0.0 |
| package | CRITICAL | exact string: TO-92 against TO-220, SO-8 against uSOP-8, WSON-6 against DSBGA-6: 0.0 |
| accuracy | HIGH, directional | smaller maximum error accepted (LM35 CA +-0.5 C replaces C +-1 C; TMP117 +-0.1 C replaces M +-0.15 C and N +-0.25 C; SHT35 replaces SHT30); looser is held at 0.74. Equal typical value only inside one class (SHT30 against SHT31 is held) |
| supply range, temperature range | HIGH, directional | the replacement's range must contain the original's |
| full-scale range | HIGH | exact (ACS712 +-5 A / 185 mV/A against +-20 A / 100 mV/A changes the sensitivity) |

Another device (LM75B against TMP117), another vendor and another variant (LM35 lead form `/LFT1`, LM75B `-3` against
`-5` supply condition, DS18B20 formed against straight leads) are held below 0.75. One part decoded and the other not:
0.0. Neither decoded: `UndecodedPartScore` (at most 0.4). Same text: 1.0.

## Decoded families (document URL in the Javadoc of `SensorPartNumberDecoder`)

TI LM35 (SNIS159H orderable table; only the grade and package combinations listed), Maxim DS18B20 (ordering
information, `+` lead-free, `/T&R` and `+T&R` reel, `-SL` straight leads), TI TMP117 (grades none, M, N; DRV and YBG),
TI LM75B (IM/IMM, X reel, -3/-5), Bosch BME280, BMP280, BMP180, Sensirion SHT30/31/35-DIS-B (Table 23), ADI ADXL345BCCZ
(-RL, -RL7), ST LIS3DHTR, Allegro ACS712ELCTR-05B/20A/30A-T, Analog Devices TMP36 (Ordering Guide of
TMP35/36/37 Rev. F, grades F +-2 C and G +-3 C; an ADI part, not TI), InvenSense MPU-6050 and MPU-6000 (Product Specification
PS-MPU-6000A-00 Rev. 3.4; device names only, the document has no ordering table).

Not decoded: TMP35 and TMP37 (same document, not asked for), MPU-6050 package or reel suffixes and the spelling MPU6050 (the document has neither), BME680, SHT4x, ADXL335, ACS758, every
other sensor. Add a family only after reading its ordering table; put the URL next to the pattern and add a decoder test.

Measured through `MPNUtils.calculateSimilarity` on this repository's code (not on real BOMs): BME280 / BMP280 0.0, LM35CAZ /
LM35CZ 0.74, TMP36GT9Z / TMP36FT9Z 0.0, MPU-6050 / MPU-6000 0.0. The sensor and connector held-out documents also fed the
decoder tables (#205), so held-out figures for these families say less about generalisation.

## Gotchas

- Truth labels are symmetric and a swapped pair counts as a duplicate row, the library is directional: put the looser
  part second in a NOT_EQUIVALENT accuracy or range row and do not add the reverse row.
- `PartFamilyTypes` types LM35 names with a `/` suffix, LM75B and LIS3DH; the other families were typed already.
- The old sensor-type short-circuit (different type gave 0.3) and the "equivalent sensor family" groups (DS18B20 variants,
  LM35 grades) are gone: BME280 against BMP280 was 0.900 through the family boost.
