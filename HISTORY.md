# Project History

Chronological timeline of major milestones, PRs, and learnings for the lib-electronic-components project.

## Navigation
- [January 2026](#january-2026)
- [December 2025 and Earlier](#december-2025-and-earlier)
- [Deep Dives](#deep-dives)

---

## December 2026

### Release 26.12.20 prepared: CHANGELOG, release notes, README and manifest brought up to date (docs only)

- The changes since 26.12.0 (PRs #191 to #209) are written up in `CHANGELOG.md` under 26.12.20, with the API check and migration
  steps; `RELEASE-NOTES-26.12.20.md` has the owner checklist. This entry does not repeat them.
- `README.md`: installation snippet now uses the coordinates in `pom.xml` (`no.cantara.electronics:lib-electronics-components`)
  and the Cantara repository, the feature list names what the code does today, and a new section says how the scores are
  evaluated (own document-sourced truth set, development and held-out split) and what the limits are. Examples that had gone
  stale were re-run: `2N2222A`/`PN2222A` is 0.74 (was documented 0.9), `74LS00`/`74HC00` 0.74 (was 0.9), `STM32F103C8T6`/`STM32F407VGT6`
  0.77 (was ~0.7).
- `knowledge.yaml`: units added for `netcheck`, the changelog and the release notes; sensor, connector and part-family
  descriptions updated; `updated` set to 2026-12-20.

### Sensors TMP36, MPU-6050/6000 and BD137/BD138 typing (step/decoders-4)

- **TMP36 is an Analog Devices part, not TI.** Decoded from the Ordering Guide of TMP35/TMP36/TMP37 Rev. F (read from a
  sparkfun mirror, analog.com does not answer): F grade +-2 C, G grade +-3 C, SOIC_N, SOT-23 and TO-92, Z (RoHS) and REEL
  codes; names not in the table (TMP36FT9, TMP36GRT, bare TMP36) are unknown. `PartFamilyTypes` types them
  TEMPERATURE_SENSOR_AD.
- **MPU-6050 and MPU-6000** from PS-MPU-6000A-00 Rev. 3.4 (invensense.tdk.com answers 503; a components101 copy was read).
  Only the two device names decode (the document has no ordering table): 6-axis, VDD 2.375 to 3.46 V, MPU-6050 I2C only,
  MPU-6000 I2C and SPI. `MPU6050` and suffixed names are unknown.
- **BD137 and BD138 were not typed** (the rule listed 135, 136, 139, 140), so BD137G scored 0.0 against everything. The rule now
  covers BD135 to BD140; the transistor decoder already held Vceo 60 V for BD137 and -60 V for BD138 (onsemi bd135-d and
  bd136-d, read again this step).
- **Not decoded:** Molex (molex.com resets the connection, no mirror of a Molex document was readable) and Amphenol (403).
  No connector change.

### LED decoder widened: Broadcom PLCC-2 keys and Cree XLamp order codes, cross-vendor LED scoring (behaviour change, step/led-2)

- **New readable families.** Broadcom HSMx-A10x PLCC-2 (part numbering system of AV02-0198EN: chip colour, minimum intensity
  bin, number of bins, colour bin selection, test current), Broadcom ASMT-UxB4 PLCC-2 (DS101 numbering), Cree XLamp XP-E2, XP-G3
  and XM-L2 white order codes (CCT, minimum flux, CRI minimum from the order-code tables and format keys of CLD-DS56, CLD-DS139,
  CLD-DS61), Cree XP-E2 colour order codes, Everlight 17-21SYGC/S530-E2/TR8. Not read: Wurth WL-S*, Lite-On LTST (host refuses
  automated requests), Osram LS/LO/LY, Lumileds, Samsung, Nichia, Seoul (no reachable numbering document), Kingbright beyond the old tables.
- **Calculator.** Wavelength window only when both parts state a wavelength (one stating, one not: mismatch); white parts need the
  same nominal CCT and the replacement must guarantee at least the original's CRI minimum; parts of different manufacturers are no
  longer blocked by the vendor, only by a lens, chip-material or bin-selection variant on either side.
- **Detection.** `PartFamilyTypes` rules for HSMx-A10x, ASMT-UxB4, XPEB, XPGD and XMLB order codes, each citing its document.
- **Truth set.** 100 dev rows (Broadcom and Cree data sheets, labels from the documents) and 43 held-out rows from the Broadcom LED
  Selection Guide (AV00-0244EN), a document no decoder table was built from. Held-out EQUIVALENT rows: none new, no document states
  two of these parts interchangeable; Cree same-CCT, same-flux pairs are marked spec-derived in the dev set.

### Calculator fixes from the truth set: MRS values, PTN termination, hFE groups, C503B rows (behaviour change, step/fix-calc-errors)

- **Resistor value is exact.** `ResistorSimilarityCalculator` returns 0.0 when both part numbers decode a value and the values differ.
  The 1 % tolerance rule of the metadata is for measured values; Vishay MRS16 `5119` (51.1 ohm) and `5129` (51.2 ohm) (doc 28724,
  3 digits plus multiplier 9 = 10^-1) scored 1.0 because 0.2 % is inside 1 %. This also separates `ERJ-3EKF1001V`/`ERJ-3EKF1011V` and
  the `RC0603FR-0710K`/`10K1` pairs, which scored 1.0 or 0.61.
- **PTN termination.** `ResistorValueExtractor.terminationCode` reads the termination letter of Vishay PTN (doc 60026, Global Part
  Number table: B = Sn63 solder with nickel barrier, G = gold over Ni, S = matte tin). A different or unreadable termination is 0.0;
  the reel codes T0/T1/T3/T5/TF stay a packaging-only difference.
- **hFE groups.** `TransistorSimilarityCalculator` holds a replacement below 0.75 when the two gain groups of one scheme differ, or
  an ungrouped part replaces a grouped one (ST BD135/136/139/140: -10 is 63-160, -16 is 100-250, ungrouped 40-250). A grouped part
  replacing an ungrouped one is unchanged. The same rule applies to the other schemes (BC547 A/B/C, BC817/BC807/BC337 -16/-25/-40).
  The `BD140` / `BD14016STU` row left `sameTypeOtherPackingDirect` because it expected the opposite.
- **C503B rows.** No code change: `C503B-RBS-CW0Z0AA1` and `CX0Y0AA1` are both 23 degrees in the order code table; they differ in the
  intensity bin (3000-12000 against 4180-8200 mcd). The calculator already accepts CW0Z -> CX0Y (higher minimum, lower maximum) and
  rejects the reverse; the two dev-led truth rows (CW0Z/CX0Y and CW0Z/CW0X) had the wide bin as the original and a wrong reason, and
  are now written in the direction they are NOT_EQUIVALENT.
- Truth dev (t=0.75 false equivalence): resistor 17 to 13, transistor 40 to 10, led 18 to 16; recall unchanged. Held-out: resistor 7
  to 6, transistor 12 to 4.

### Pin signatures and pin compatibility (no behaviour change, step/pin-signature)

New `PinSignature`, `PinSignatures` and `PinCompatibility` (see `PIN-COMPAT.md`): for a family pattern and package code an ordered
map pin to function, each rule with the datasheet URL, and `PinCompatibility.classify(mpnA, mpnB)` that returns class A (same
footprint, same pin functions), B (same footprint, other pinout), C (other footprint, same pin functions), D (same domain,
other function or pin set) or UNKNOWN, with the list of differences and the pad count and package of both parts. No similarity
score changed: nothing else reads the table, and the golden master and the truth baselines are at zero diff. Of the 166 rows of
`compat-pairs.tsv`, 136 have a signature on both sides and the model equals the human class on 122; the 14 differences are
listed in `PinCompatibilityTest` with the reason. 30 rows are not covered (unnumbered datasheet figures for diodes, SOT-23
transistors and some MOSFETs, and two AP7335 codes without a package letter).

### Pin signatures, step 2 (no behaviour change, step/pin-signature-2)

The 28 `compat-pairs.tsv` rows without a signature are covered (Diodes SOT-23 Schottky and switching diodes, MMBT transistors,
DMG2301L, DMN3404L, AO3400A, IRF540/IRFZ44/IRLZ44 and the N variants); the Diodes SOT-23 figures print no pin numbers, so those
signatures are keyed by position (`TOP`, `BL`, `BR`) and are never compared with numbered ones. New rule: a regulator with an
`ADJ` pin against a fixed one is class D (LM317KCS vs L7805CV now agrees with the human label). Ten more families have signatures
and tests but no compat rows: LM2596, TLV700, AMS1117, L78L, TL431/TL432, LM393, LM339, NE555, 24xx256. Of the 166 rows, 164 have a
signature on both sides and the model equals the human class on 141; the 23 differences are all pin-identical parts labelled D for
ratings, gate drive or speed class (listed in `PinCompatibilityTest`). No similarity score changed.

### Part families, step 2: passives, BD139/BD140 and the broad TI fallback (behaviour change, step/detect-2)

`PartFamilyTypes` gained rules (URL beside each) for: KOA RK73H/B/G and RN73H (RN73H was TRANSISTOR), ROHM MCR01/03/10/18/25,
Stackpole RMCF/RMCP, Walsin WR, Kamaya RMC, Vishay TNPW/PTN (RESISTOR_CHIP_VISHAY) and MRS16/25 (was CAPACITOR, a resistor),
Susumu RG, Vishay 293D/592D, TDK C (metric size + dielectric + voltage code; Cree C503B no longer typed as a TDK capacitor, now untyped),
AVX MLCC, Nichicon UWT/UHE, Chemi-con EMVE, Rubycon ZLH;
BD135/136/139/140 are TRANSISTOR (were VOLTAGE_REGULATOR_ROHM; the pinning test was rewritten with a comment); LM2576 is
VOLTAGE_REGULATOR_SWITCHING_TI; LM2903 (comparator), LM386 (audio amplifier), LM3914 (display driver) are claimed with a null
type because ComponentType has none of those, so they are no longer OPAMP_TI. A claimed family now answers its rule's type
even when that type is null (call sites changed from `detectorTypeOf != null` to `ruleFor != null`).

- **LED families deliberately left out**: the delivered change also typed Kingbright APT, Broadcom HLMP/HSMx, Vishay VLMx/TLC/TLH,
  Osram LG/LP M676, Lite-On LTST, Everlight 19-217, ROHM SML-D12 and Cree C503B as LEDs. That sends them to the generic LED
  calculator, which does not read colour, option or package: development false equivalences led 0/168 -> 37/168, held-out
  8/88 -> 37/88, recall 0/26 -> 9/26. Those rules shipped with the S17 LED decoder and calculator.
- Not done: LM339/LM393 (comparators, still OPAMP_TI, pinned by a test), 592D/AVX tantalum families beyond the cited sizes.

### Compatibility pairs, data first (step 1 of the compatibility-class plan, no behaviour change)

New `src/test/resources/truth/compat-pairs.tsv`: 166 part-number pairs classified from datasheet pin tables, pin figures and
package drawings (61 vendor documents: Diodes, TI, ST, Microchip, Vishay, Infineon, onsemi, Alpha and Omega, Diotec). Class A
drop-in (22 rows), B same footprint with another pinout (33), C other footprint with the same pin functions (67), D similar
only (44). Each row names the differing pins or footprints and the URL of the document read; `COMPAT-README.md` gives the
class definitions, the label rules, how to add a row and the limits (class A is judged on the ratings named in the row only;
diode topology and SOT23 pad positions come from figures). `TruthCompatTest` validates the file (seven fields, class letter,
https URLs, no duplicate pair also when swapped, differing-pins field present) and prints the count per class. Nothing in
`src/main` changed and no existing truth file or report changed: `TruthSetReport` does not load the new file, so the
accuracy numbers are the same. Not covered because the documents could not be fetched: BC547, XC6206, AMS1117 over https.
### Part families typed from published numbering schemes (behaviour change, step/detect)

The detector answered no type for LM340, LM1117, AMS1117, LD1117, LM2596, LM2940, LM2937, LMV321/324/358, MCP6001/2/4
and the vendor-prefixed logic SN74/SN54, MC74, CD74HC/HCT/AC and M74HC, so `MPNUtils.calculateSimilarity` answered 0.0
before any calculator ran; LM337 (a negative adjustable regulator) and LM1117 without a dot were typed as op-amps by the
broad TI fallback pattern (`LM` + three digits). New `PartFamilyTypes`: one rule per family, the document URL beside each
(TI datasheets and the TI logic part-number guide SLYB236, Advanced Monolithic ds1117, ST LD1117 and M74HC08, Microchip
DS20001733, onsemi MC74 datasheets). It is read by `determineComponentType`, `MPNUtils.getComponentType` (both before the
handlers) and `TIHandler.matches` (which no longer lets the fallback op-amp pattern claim a claimed family). Logic
families answer IC from `determineComponentType` (its 74-series policy) and LOGIC_IC from `getComponentType`.
Guards: LM339, LM393, LM358, LM317, TL431, LMV331 (comparator), MCP6003, BD139/BD140 (still ROHM regulators, unchanged),
2N/BC transistors and the 74xx IC answer are unchanged.

- **Golden**: `columns-pure.txt` and `columns-cursor.txt` 1 row each (LM337: OPAMP_TI -> VOLTAGE_REGULATOR_LINEAR_TI);
  `pairs.txt` 240 rows, all of them pairs with a part of these families (null type -> typed, a calculator now runs).
- **Truth (development set, t=0.75, ALL excluding easy-* and xvendor-*)**: false equivalence 144/1481 -> 230/1481,
  recall 235/642 -> 295/642. voltage_regulator recall 21/78 -> 36/78, opamp 33/81 -> 39/81, logic recall 7/106 -> 46/106.
  Logic false equivalence 15/156 -> 101/156: the logic calculator does not read package or family letters of
  SN74/MC74 parts and scores them 0.9 to 1.0 (SN74HC04DR vs SN74HC04N, MC74HC04ADG vs MC74HCT04ADG); two easy-cross-type
  rows (MC74HC14ADR2G vs MPSA42ZL1G, M74HC245M1R vs 2N5550TFR) now score 1.0 through the same calculator. These are
  calculator gaps the detector change exposed, not detector answers.

### Passive decoders: 27 chip resistor and capacitor families from fetched numbering documents (behaviour change)

`ResistorValueExtractor` and `CapacitorPartNumberDecoder` read more vendors, each pattern with the URL of the document it was
read from (several are distributor mirrors of the vendor document; the class says which):
- Resistors: KOA RK73H/B/G and RN73H, ROHM MCR01/03/10, Bourns CR/CRM/CRA, Stackpole RMCF/RMCP, Walsin WR, Kamaya RMC, Vishay
  TNPW, MRS16/25 and PTN, Panasonic ERA, Susumu RG, Yageo RT (2004 sheet). New `tcrPpm`; TCR is a LOW spec scored when both parts
  read one, a larger replacement coefficient is held at 0.74.
- Capacitors: TDK C-series (short and long form), Samsung CL, AVX MLCC, Vishay 293D and 592D tantalum, KEMET T491 tantalum,
  Nichicon UWT/UCD/UHE/UWX, Chemi-con MVE and KMQ, Rubycon ZLH. Tantalum and aluminium return the dielectric `tantalum` and
  `aluminium electrolytic`, so they never match a ceramic part.
- Not decoded (document not readable): TE CRGP, Yageo AC, Yageo CC, TDK CGA/CGJ, AVX TAJ/TPS, KEMET COTS T-series, Kamaya `RMC1/16K..`.
- `PackagingSuffix`: new block at the end of the rule list (trailing packaging codes only, each bound to its device pattern).
- Tests: `PassiveVendorDecodersTest` (worked examples and hostile pairs), `PassivePackagingSuffixTest`.
- Golden (`pairs.txt`): 54 changed rows (undecoded to decoded, or a string-similarity fragment to 0.0 where a decoded part meets an
  undecoded one), 216 new rows from the new `passive_vendor_pairs` section; no other baseline file changed.
- Truth (dev, t=0.75): capacitor false-equivalence 9/145 to 17/145 (eight pairs scored in the allowed direction: a higher voltage or
  a tighter tolerance as the second part, same convention as the Murata and KEMET C rows), recall 39/70 to 49/70; resistor 6/206
  and 30/93 unchanged; ALL excluding easy-* and xvendor-* 144/1481 to 152/1481 and 235/642 to 245/642.
- Open: the type detector returns null for many of these part numbers (RK73H, MCR, RMCF, WR, RMC, TNPW, PTN, RG, TDK C1608, AVX
  0603, 293D, 592D, Nichicon UWT/UHE, Chemi-con EMVE, Rubycon ZLH) and TRANSISTOR/CAPACITOR for RN73H and MRS, so
  `MPNUtils.calculateSimilarity` still answers 0.0 for them; the decoders work when called through the calculators.
### Packaging suffix tables from manufacturers' ordering documents (behaviour change, step/pkg-tables)

`PackagingSuffix` had a few dozen rules, so most documented packaging-only pairs (reel, tube, ammo, Pb-free, lead
finish, tape width) scored as mismatches after "unknown is a mismatch". New `PackagingRules` (one `Rule` per vendor
family and device pattern, URL beside each, no capturing groups) and a generated `ti-orderable-packaging.tsv` (TI Package
Option Addendum rows: same package, pins, RoHS and temperature, only carrier or lead finish differ). Documents were fetched
as PDF from the manufacturer sites (onsemi, Diodes Inc, ST, Microchip, TI, Vishay, Infineon, KEMET, Kyocera AVX; GigaDevice
through the espruino.com mirror; Vishay PTN through the CERN component archive). Vendors covered: onsemi (TIP12x, MMSZ4xxx,
BZX84, BAS16L, MMBZ52xxB, 1N53xxB, MC74 logic, MC14xxxB, MC33078/9, LM393 family, MC78M/L, LM2931), Diodes Inc (-7/-13 reel
size with optional -F on DM*, BSS, 2N7002, MMBT; 1N4148/1N4448 -A/-T), ST (STTH1L06 RL, M24C64/M24256 T and P/G),
Microchip (T before the temperature range: MCP600x, 93xx46), GigaDevice GD25Q64C (R/T/Y), Vishay (PbF-BE3, T1-E3/GE3, PTN
T0..TF), Infineon IRLML2502, TI (CSD25402Q3A T, TLV755P R/T, TPS5430/31 R, X on LM2576/LM2937/LM2940/LM1117, generated
E4/G4/R/T/96 for the logic and op-amp datasheets), KEMET T491 7280, AVX TPS R/S and X7R 2/4. `PackagingSuffix.base` gets an
optional `tail` (a code inside the part number, before a fixed ending), is public, and `MPNUtils.calculateSimilarity`
answers 1.0 before type detection for a pair whose documented bases are equal (TIP120, SN74*, TLV755 and others have no
detected type, so every such pair scored 0.0). The logic, resistor and capacitor calculators now apply `base` like the others.

- **Left out on purpose:** ST L79 `-DG` (dual-gauge lead frame, a package variant), onsemi BS170 `-D26Z/-D27Z/-D74Z/-D75Z`
  (straight bulk against formed leads, and the table does not say how D74Z differs from D75Z), ST M74HC `M1R`/`RM13TR`
  (two unrelated schemes), the op-amp families already in the decoder tables (LM358/324, TL07x/08x, NE553x, LMV3xx, OP07), TI
  rows that are Obsolete, Vishay SiHF530-GE3 against IRF530PbF (two part families), passives with packaging in the middle
  of the code that were not read (Yageo AC/RL, Kamaya RMC, Walsin WR, Vishay MRS), Cree/Broadcom/Vishay LED mechanical options.
- **Ambiguity:** `-7`/`-13` (Diodes reel size, Diotec voltage code), `-A`/`-T` (Diodes 1N4148, not Vishay), `T` (Microchip
  tape and reel, TI small reel, but ST M24 `T` only after the temperature digit) and `R` (TI large reel, Microchip pinout
  variant `MCP6001RT`, GigaDevice reel): every rule is bound to its device pattern and a hostile guard in
  `PackagingSuffixTableTest` covers each.

### Voltage regulator decoder and calculator on GatedSpecScore (behaviour change, S14)

New `VoltageRegulatorPartNumberDecoder`, read from the manufacturers' ordering documents (URL beside each grammar):
onsemi MC7800, MC7900, LM317; ST L78, L78L, LD1117; TI LM340/LM7805/12/15, LM317, LM337, LM1117, LM2940, LM2937, LM2596,
LM2576; AMS1117; Diodes AP2112. It gives topology (linear or step-down), fixed or adjustable, polarity, output voltage,
current class, package, temperature range and tolerance class; every other part number is empty (bare `7805`, `LM7809`,
`LM338`, `LM350`, `LM337T`, `NCV78xx`, Microchip MCP1700/1702, TPS7xxxx, TLV7xx and MP1584 are not decoded).
`VoltageRegulatorSimilarityCalculator` is rewritten on `GatedSpecScore`: regulator type, output voltage and polarity are
CRITICAL (7805 vs 7812 = 0.0, 7805 vs 7905 = 0.0, fixed vs adjustable = 0.0, buck vs linear = 0.0); a lower current, another
package (TO-220 vs D2PAK, or a package one part does not name), another temperature range or tolerance class, or another
series is held at 0.74; unknown against known is 0.0. New `PackagingSuffix` rules (onsemi `G`/`R4G`/`RKG`, ST `-TR`, L78L
`-TR`/`TR`/`-AP`, Diodes `TRG1`), each with its table URL.

- **The two package regexes** (`CT|T|KC|KV|MP|DT` for the base part, `... |K|H|S` for the package code) are removed, not
  merged. The base-part boost ("same base or same voltage and polarity: at least 0.9, whatever the package") is replaced by
  the package gate. `K` (TO-3) and `H` (TO-39) are in no document read and are unknown.
- **Golden (`pairs.txt`, 12 changed rows, 257 new rows from the new `vreg_pairs` section, no other baseline file changed).**
  Better (a critical mismatch is 0.0 instead of 0.3): `LM7805/LM7905`, `LM7805/LM7812`, `MC7812CT/MC7815CT`, `MC7805/MC7812CT`
  (0.300 to 0.000), `LM317T/LM337T` (0.300 to 0.000: LM337T is in no document read). Worse, because the name is in no
  document read: `LM317/LM317K` 1.000 to 0.000, `LM350/LM350T` 1.000 to 0.333, `LM7805MP/LM7805T` 0.956 to 0.000, and
  `MC7912CT/MC7924CT` 0.300 to 0.000 (no MC7924 in the MC7900 table; this one is 0.0 for the right reason). Neutral or other:
  `L7805ABD2T/L7805CV` 0.000 to 0.740 (both now decoded, different package and grade, held below the minimum), `LM7905CT/LM7912`
  0.300 to 0.200 and `MP1584/MP1584DN` 0.000 to 0.300 (both undecoded: capped string score).
- **Truth set (30 new voltage_regulator rows, 63 in all).** voltage_regulator, false-equivalence / recall at t=0.50, 0.70,
  0.75, 0.90: old code 6/42, 11/21 at every t; new code 11/42, 15/21 at t=0.50 and 0.70, 0/42, 15/21 at t=0.75 and 0.90 (the
  five extra false equivalences at 0.50 are package or grade pairs held at 0.74). ALL: 47/166, 67/85 to 52/166, 71/85 at
  t=0.50; 37/166, 67/85 to 31/166, 71/85 at t=0.75 and t=0.90. The six missed equivalents (LM340, LM1117, LM2940, LM2937,
  LM2596 tape-and-reel pairs) are the routing gap below.
- **Routing gap (not fixed here):** `ComponentTypeDetector` gives no type to `LM340`, `LM1117`, `AMS1117`, `LD1117`,
  `LM2596`, `LM2940`, `LM2937`, and `LM337*` is an op amp; `MPNUtils.calculateSimilarity` answers 0.0 for pairs of these
  although the calculator scores them correctly.
### Sensor and connector similarity: documented decoding and gated scoring (S18 and S19, behaviour change)

`SensorSimilarityCalculator` no longer uses a sensor-type short circuit (different type: 0.3), "equivalent sensor family"
groups or a family boost. It scored `BME280` against `BMP280` 0.900, `LM35DT` against `LM35DZ` (TO-220 with another pinout
against TO-92) 1.000, `DS18B20` against `DS18B20PAR` 1.000. `SensorPartNumberDecoder` reads measured quantity, interface,
package, accuracy, supply range, temperature range and full scale only for parts of the cited documents: TI LM35 (SNIS159H
orderable table, grades and package letters as listed), TMP117 (grades none, M, N; DRV, YBG), LM75B, Maxim DS18B20, Bosch
BME280, BMP280, BMP180, Sensirion SHT30/31/35-DIS-B, ADI ADXL345BCCZ, ST LIS3DHTR, Allegro ACS712ELCTR. Measured quantity,
interface and package are CRITICAL; accuracy, supply range, temperature range (the replacement's must contain the
original's) and full scale are HIGH and directional (a tighter accuracy is accepted, a looser one is held at 0.74); another
device, vendor or variant (LM35 `/LFT1`, LM75B `-3` against `-5`, DS18B20 formed against straight leads) is held at 0.74.
`PartFamilyTypes` types LM35 names with a `/` suffix, LM75B, LIS3DH and the DS18B20 suffix forms.

`ConnectorSimilarityCalculator` no longer asks the connector handlers (pitch and pin count of unknown series counted as
"not scored", so only the mounting type was compared). The TE trace: `1-292161-0` against `1-284392-0` was 1.000 because
the TE handler gave 292161 no pitch (skipped) and 284392 a pitch of 2.54 mm (an "edge header"); the TE product pages say
2.00 mm AMP CT vertical header against 3.81 mm Buchanan terminal block, and that the number after the last dash is the
position count with `1-` adding ten (1-284392-0 is 10 positions, 1-284392-2 is 12). The same handler had 282838 as 7.5 mm
(TE page: 10 mm); both tables were corrected. `ConnectorPartNumberDecoder` reads pitch, positions, rows, gender, mounting,
orientation and plating for TE Buchanan 282836/282837/282838/282842/284392 and AMP CT 292161, Samtec TSW/SSW (catalog key),
JST XH, PH, SH, GH, ZH (series page tables: the pages state pitch and circuits but not mounting type or gender, so those
stay empty and the prefix and tail are compared as a variant) and Harwin M20-999. Pitch, pin count, row count, gender and
mounting type are CRITICAL, orientation HIGH, plating LOW. `PartFamilyTypes` types the JST forms of the tables and Harwin
M20-999 (the detector gave `B4B-XH-A` no type; the lookup said diode).

Not decoded: Molex Micro-Fit/KK/PicoBlade (molex.com did not answer), Amphenol, other TE series, Wuerth WR-PHD (no
document read; the handler's guessed series pitches are no longer used), TMP36 (datasheet not readable), MPU-6050 (only a
register map read), every other sensor. Wuerth, Hirose DF/FH/FI, Molex and other connector parts now score as undecoded
(at most 0.4) where the handlers used to answer 0.0 or 0.3.

Golden master (`pairs.txt`, 202 existing rows changed, 595 added: 182 sensor pairs and 186 connector pairs appended by
`make-pairs.py`, and the 227 LED pairs of #201 whose `corpus-pairs.txt` had not been regenerated): 19 rows fall from 0.7 to 1.0 to below 0.75 (BME280/BMP280 0.900 to 0.0; 1-292161-0/1-284392-0 1.000 to 0.0;
1-284392-0/1-284392-1 0.800 to 0.0; LM35DT/LM35DZ 1.000 to 0.0; DS18B20/DS18B20PAR 1.000 to 0.0; SHT31-DIS-B/SHT35 and
SHT31-DIS-B/SHT35-DIS-F 0.900 to 0.0; LM35A/LM35AZ and LM35C/LM35CZ 0.976 to 0.33 and 0.0 (LM35AZ and LM35CZ are not in
the orderable table; LM35C is not an orderable name); BMI270/BMI270-FL, BMI088/BMI270, TMP36/TMP36GT9Z, SHT85/SHT85-DIS,
SHT30/SHT31, SHT40-AD1B-R2/SHT41, HIH6130-021-001/-022-001, HSCD.., MPRLS.., BME690/BME695 from 0.9 or 1.0 to 0.15 to
0.38: undecoded families that the old boost called equivalent; no document was read for them, so these are not claims
that the parts differ). 108 rows go from 0.0 to 0.07 to 0.38 (the capped string score of two undecoded parts) and 4
`DS18S20`/`ADXL346` rows fall from 0.703 to 0.0 (one part decoded, the other not). One row rises to 1.0:
`27310202AnSnSuT` against `27310202ansnsut` (the same text in another case is the same part). No row reaches 0.75.

Truth set (hard rows at t=0.75, before on origin/main with the new rows, after on this branch): sensor dev (37 rows) false
equivalences 13/24 to 0/24, recall 8/13 to 13/13; held-out (11 rows) 2/9 to 0/9, recall 1/2 to 2/2; connector dev (32 rows)
false equivalences 5/31 to 1/31, recall 0/1 to 1/1; held-out (12 rows) 0/12 to 0/12 (3/12 at t=0.5 to 0.7 are the 0.74
holds), no EQUIVALENT held-out connector row exists. The remaining dev false equivalence is `TSW-105-07-L-S` against
`TSW-105-07-T-S` (gold against matte tin, 0.993): plating is LOW by design of this step. Six asymmetric rows (the looser
part second, scored 0.74 forward and 1.0 backward) are the directional rules at work. The connector set has one EQUIVALENT
row only: no manufacturer document states two connector part numbers interchangeable apart from a plating option.
Tests: `SensorPartNumberDecoderTest`, `SensorHostilePairTest`, `ConnectorPartNumberDecoderTest` (decoder and hostile
pairs), `ComponentMatchingTest` sensor and connector expectations rewritten (they asserted 0.8 or more for 2 against 5
positions and for TO-92 against TO-220). 48 sensor and 44 connector truth rows added.
### LED similarity: documented decoding and gated scoring (S17, behaviour change)

`LEDSimilarityCalculator` no longer uses equivalence groups that no document lists (TLHR5400/5401, LG R971, LM301B,
LW E67C, NCSW170, L130, XPERED), a colour guessed from letters in the part number, or a boost of 0.9 for two parts
with the same prefix. The boost scored `333-2SUBC/C530-A3` against `333-2SURC/S400-A3` (blue against red) 1.0 and
two power supplies (`HLG-240H-48B`, `LPV-60-12`) 0.9. `LEDPartNumberDecoder` reads colour family, package, viewing
angle, minimum luminous intensity (and the upper limit of a maximum bin) and one forward-voltage group, only for
parts of the cited documents: Kingbright WP7113, WP710A10, APT1608, APT2012, APT3216, APTD3216 (per-part tables),
Broadcom HSMx-C110 to C265 and HLMP-4700/1700 (the part numbering system and the intensity bin tables), Vishay
VLMx1300 and TLCR5800/TLCY5800, Cree C503B (order code table), Osram LG M676 and LP M676, Rohm SML-D12Y3W/FW and
Everlight 19-217/BHC-ZL1M2RY/3T. The score comes from `GatedSpecScore`: colour family (colour word plus dominant
wavelength within 5 nm, a library rule) and package/size are CRITICAL (0603 against 0805, red against green: 0.0);
viewing angle and minimum intensity are HIGH. Intensity is directional: a replacement with the same or a higher
guaranteed minimum is accepted, a dimmer one is held at 0.74; an original with a maximum bin is not replaced by a part
with a higher or no maximum. Parts of another manufacturer, another lens or chip material, another reverse-voltage
behaviour (VLMB1310) and colour bin B against 0 are held at 0.74. A spec that neither part states is not scored.
One part decoded and the other not is 0.0; neither decoded is `UndecodedPartScore` (at most 0.4).

`PackagingSuffix`: HLMP `00`, `02` (and `BH` on the T-1 parts), Cree C503B kit digit `1`/`2` (bulk/ammo, 42 kit bases
the table lists both ways) and Rohm SML-D12Y3W/FW `T86`. HLMP `01` (crimped leads) and the right angle options are
lead forms and stay part of the part number, so three existing EQUIVALENT rows with `01` stay missed.

Golden master (`pairs.txt`, 85 existing rows changed, 227 added): 15 rows from 0.9 or 1.0 to 0.25 to 0.38 (undecoded
LED-like parts that the old boost called equivalent; better), 70 rows from 0.0 to a small positive value (the capped
string score of two undecoded parts; 45 in `sim`, 25 only in the `calc.LED` column for pairs the facade does not route
to the LED calculator; worse in sign, all below 0.4). No row reaches 0.75. The new rows only cover the Kingbright families that the
detector types as LED; the other families have no `calc.LED` column because the detector gives them no type.

Detector gap (not fixed here): `ComponentTypeDetector` gives no type to HLMP, HSMx, VLMx, TLC/TLH, LG/LP M676, SML-D12,
APT1608/2012/3216, 19-217 and LTST, and types C503B as a TDK capacitor, so `MPNUtils.calculateSimilarity` never reaches
the LED calculator for them (truth recall for led stays 0/38 at 0.75). Not decoded: Lite-On LTST-C150/170/190 and Vishay
TLH.54 (their only documents are held-out), Osram LS/LT/LW T676, Kingbright APTL3216 and WP7113 parts without a read
datasheet, Cree XP/CLV, Lumileds, Samsung, Nichia, Kingbright intensity (no bin code is printed).

Tests: `LEDHostilePairTest` (both levels for the detected Kingbright families), `LEDPartNumberDecoderTest`, the old
`LEDSimilarityCalculatorTest` rewritten (its same-family 0.9 expectations asserted the old behaviour). 21 truth rows
added (12 EQUIVALENT packaging pairs, 9 NOT_EQUIVALENT).
### Op-amp similarity: documented decoding and gated scoring (S16, behaviour change)

`OpAmpSimilarityCalculator` no longer uses a table of "equivalent families", a channel count guessed from digits in
the part number, a default input type of BIPOLAR, or a boost of 0.9 for two parts in the same list. The boost was the
false equivalence: LM358, MC1458, RC4558, TL072, TL082 and NE5532 were all "equivalent duals", although the datasheets
differ on input stage (PNP bipolar against FET), supply range (3 V to 30 V single supply against plus or minus 5 V to
15 V), gain-bandwidth product (0.7 MHz against 12 MHz) and temperature grade. `OpAmpPartNumberDecoder` reads channel
count, input stage, supply range, gain-bandwidth product, temperature range and package, only for the orderables of
the cited documents: the TI Package Option Addendum tables (LM158/258/358/2904, LM124/224/324/2902, TL071/72/74,
TL081/82/84, NE5532, NE5534, LMV321/358/324, OP07C/D), the onsemi LM258/LM358/LM2904 ordering table and the Microchip
MCP6001/2/4 ordering system. A value the documents do not state is empty (the input stage of LM358B, LM2904, NE5532
and others is unknown; the TI documents do not say). The score comes from `GatedSpecScore`: channel count is CRITICAL
(0.0), input stage, supply range (the candidate must cover the original's) and temperature range are HIGH, package is
MEDIUM; a different package, series, version or qualification letter, or a gain-bandwidth product more than a factor 2
apart, is held at 0.74. Two undecoded op-amps get `UndecodedPartScore` (at most 0.4).

`PackagingSuffix`: TI `E4` and `G4` are now verified and dropped, for the orderables whose two rows in the fetched TI
addendum tables are both Active and identical in package, pin count, quantity, carrier and temperature range (one rule
per document and code; E3, G3, Obsolete rows and rows that differ stay a mismatch). The documents do not define the
letters; the identical rows are the evidence.

Tests: `OpAmpHostilePairTest` (22 tests, both levels), `OpAmpPartNumberDecoderTest` (11), the old
`OpAmpSimilarityCalculatorTest` rewritten (its LM358/TL072 = 0.9 and LM358N/LM358D >= 0.9 expectations asserted the
old behaviour). `OpAmpCharacteristics` is deprecated and delegates. 30 truth rows added (13 EQUIVALENT, 17
NOT_EQUIVALENT). Not decoded: MC1458, RC4558, MC3403, OP27/OP37, OPA1xx/2xx/3xx, AD8xxx, MCP62xx, LMV7xx, ST and NXP
suffixes (LM358N), LM324K/LM2902K versions. No document read says that any two different device numbers are
pin and function compatible, so none is called equivalent.
### Tolerance is a scored spec for resistors and capacitors (behaviour change)

`CRCW0603562RFKEA` against `...562RJNEA` (1 % against 5 %) and `C0805C104K5RACTU` against `...M5RACTU` (10 % against 20 %)
scored 1.0 because no tolerance was read.

- **Decoding** (from the numbering documents the decoders cite, URL next to each table): Vishay CRCW F 1 % / J 5 %, Yageo RC
  F / J, Panasonic ERJ D 0.5 % / F 1 % / J 5 % (series 1, 2, 3, 6, 8, 12, 14), Murata GRM F/G/J/K/M and D from 10 pF, KEMET
  X7R J/K/M, X5R K/M, C0G F/G/J/K/M. Absolute pF tolerances (Murata B/C/W, D below 10 pF; KEMET C0G B/C/D) are converted to a
  percentage of the decoded capacitance. Any other letter (Vishay Z jumper, D; Yageo B/D/G; Panasonic G; Murata R) is empty.
- **Scoring** through `GatedSpecScore`, directional like voltage: the second argument is the replacement, a tighter or equal
  tolerance is accepted (0.98 on that spec), a looser one is not. Resistor tolerance stays CRITICAL (a BOM line names the
  tolerance; looser = 0.0). Capacitor tolerance moves from MEDIUM (never scored) to HIGH: a looser capacitor is held at 0.74,
  not 0.0, because a 20 % part can still decouple. Neither part reads one: not scored. Only one reads it: the other is a
  mismatch (a bare `562R` against `CRCW0603562RFKEA` is now 0.0, was 0.67).
- **TCR** is readable in the Vishay (K 100 / N 200 ppm) and Panasonic 3R (B/E) numbers but is not scored: the spec is LOW and
  the Yageo and most Panasonic numbers do not carry it.
- **Golden:** 293 existing rows changed (163 resistor, 130 capacitor), 64 new rows; the causes are listed in the PR text.
- **Truth set:** 18 new tolerance rows (each with its source URL). All 239 rows, false equivalence at t=0.75: 53/166 before,
  30/166 after; recall unchanged 65/73.

### Consolidation: shared packaging-suffix rule, one home for same-text and 0.74, cross-type undecoded is 0 (behaviour change)

The rules that every calculator repeated now live in `GatedSpecScore` / `UndecodedPartScore` / the new `PackagingSuffix`.

- **Refactor (zero golden diff):** `GatedSpecScore.sameText` (same text is 1.0; was a copy in the MOSFET, transistor and
  memory calculators) and `GatedSpecScore.holdBelowMinimumIf` (hold at the profile minimum minus 0.01 = 0.74; was a copy in
  the MOSFET calculator).
- **`PackagingSuffix`:** a suffix is dropped only if it is in a table of codes read from a manufacturer ordering document
  (onsemi 2N3904, 2N3906, BC546-BC548, 1N4001-1N4007, 2N7002K; Vishay 1N4148 and BAT54-V; Micro Commercial DO-41 zener
  1N4736A-1N4764A), each rule with its URL. Unknown suffixes stay mismatches; codes do not leak across families.
  Not verified and therefore not included: `-TP` on 2N3904 and 1N4733, `-TR` on 1N4148 (Vishay prints `1N4148TR`),
  TI `E4`/`G4` (TL071CPE4), Microchip and Winbond reel codes.
- **Same text** is now 1.0 in the diode, resistor and capacitor calculators too (blank text never).
- **Murata GRM:** the dielectric codes B1 and B3 (JIS B, Murata part numbering document) are decoded. The "GRM packaging
  code" misses were this missing dielectric, not the packaging code (the decoder ignores the trailing code).
- **`UndecodedPartScore`:** 0.0 when both parts are detected and the detected base types differ. Same family keeps the
  capped Levenshtein. Golden: 181 `pairs.txt` rows, all from 0.02-0.18 to 0.0 (cross-family). No row got worse.
- **Truth set (ALL, false-equivalence / recall):** t=0.50 42/148, 58/73 to 45/148, 65/73; t=0.75 34/148, 58/73 to
  35/148, 65/73. Worse: three Murata NOT_EQUIVALENT rows are now decoded (two held at 0.74, one tolerance K vs M at 1.0;
  tolerance is not a scored spec, as for the KEMET row already listed).

### Truth set and coverage report (test only, no behaviour change)

A labelled truth set measures `MPNUtils.calculateSimilarity` against labels that come from documents (datasheet
ordering tables, manufacturer numbering schemes), not from the library's own code. `TruthSetTest` validates
`src/test/resources/truth/truth-pairs.tsv` (221 rows, 73 EQUIVALENT and 148 NOT_EQUIVALENT, every row with a source URL),
fails only on a malformed file, and writes `target/truth-report.md`: per type and overall, false-equivalence and recall
as fractions at t = 0.50, 0.70, 0.75 and 0.90, plus every misclassified pair at 0.75. `CoverageReportTest` counts detected
types, manufacturers and decoder results over the golden-master corpus into `target/coverage-report.md`. Both baselines are
committed beside the set (`baseline-report.md`, `baseline-coverage.md`) and regenerated with `TRUTH_UPDATE=1`. No main code
and no golden file changed. See `src/test/resources/truth/README.md` for the label rule and what the numbers do not mean.

### Four broad handler patterns narrowed (behaviour change, S05b)

Since handlers are matched against their own patterns, four broad patterns counted for the first time and made 41
golden-master rows worse. The pattern data of those four handlers is narrowed. Measured on the golden master: 75 rows
changed, all 41 fixed, 34 other rows changed (none worse), 0 worse.

- **NXPHandler**: `^P[0-9]+.*` (any P + digit) is replaced by three families: QorIQ P-series
  (`^P[1-5]0[0-9]{2}(?![0-9]).*`, device list from the NXP P-series page), the 80C51 family
  (`^P8[0379](?:C|CV|V|LV|LPC)[0-9].*`) and SmartMX (`^P(?:5C[CDN]|60D|71D)[0-9]{3}.*`). Puya P25Q/P25D flash is
  `MEMORY_FLASH` again (18 rows); Littelfuse TVS, Pulse P-series inductors and Seoul P4/P7 LEDs no longer carry
  `MICROCONTROLLER_NXP`. Other NXP names of the form P + digit (for example P3T1755) are no longer claimed.
- **AVXHandler**: the four `CAPACITOR_TANTALUM_AVX` patterns (`^TA[A-Z][0-9].*` and the same for TP, TR, TC) now
  require the order code from the AVX data sheets (type, optional case size, three-digit capacitance, tolerance letter,
  three-digit voltage). TI TPS/TCA, ams TCS and Toshiba TPD parts are no longer tantalum capacitors (16 rows). The old
  patterns did not match a real AVX part with a case size letter (`TAJA106K016RNJ`); the new ones do, so 5 AVX rows
  go from `CAPACITOR` to `CAPACITOR_TANTALUM_AVX`.
- **PulseElectronicsHandler**: the registered PA pattern ends with letters only
  (`^PA[-]?\d+(?:\.\d{3})?[A-Z]*$`), so chip resistor numbers such as `PA0805-10R0F` are `RESISTOR` again (4 rows).
  `PA4332.102NLT` (data sheet form) still matches.
- **SamsungHandler**: `^STW[0-9].*` is `^STW[0-7].*`. STW8 / STW9 are Seoul Semiconductor LEDs; they are `LED` and
  resolve to `SeoulSemiHandler` (3 rows). This is a narrowing by exclusion: no Samsung document was found for any
  STW, STP or STR part number, and the rest of those patterns is unchanged.
- Each pattern has a comment in the handler that says what comes from a manufacturer document (with the URL) and what
  is a narrowing by exclusion. New test: `BroadPatternNarrowingTest` (foreign part numbers are not matched, own part
  numbers are). `NXPHandlerTest.qoriqPatternTooBroad` pinned the old pattern as a string and is replaced.
- Golden-master baseline regenerated: `columns-pure.txt` and `columns-cursor.txt` 75 rows each, `pairs.txt` 1 row.

### MOSFET similarity reads ratings from datasheets, not from digits (behaviour change)

`MosfetSimilarityCalculator` took the drain current from the first two digits of the part number, called a part
P-channel when its part number contained the letter P, used 100 V and TO-220 as defaults and skipped every spec it
could not read. `IRF3205` (55 V, 110 A) against `IRF520` (100 V, 9.2 A) scored 0.984, `IRF530` against the P-channel
`IRF5305` 0.984, and `IRF3205` against its own order code `IRF3205PBF` 0.0.

- **`MosfetPartNumberDecoder`** (new): a table of 25 devices and 49 order codes, each with channel, drain-source
  voltage, continuous drain current at 25 °C, maximum on-resistance at 10 V and package, copied from the
  manufacturer datasheet whose URL stands next to the entry (Vishay IRF510, IRF520, IRF530, IRF540, IRF640, IRF9530,
  IRF9540; Infineon IRF3205, IRF4905, IRF5305, IRF530N, IRF540N, IRF640N, IRF9530N, IRF9540N, IRFZ44N; onsemi
  FQP30N06, FQP50N06, FQP13N10, FQP44N10, FQP47P06, FDS6680A, FDS4435BZ; ST STP55NF06, STP80NF70). Nothing is read
  from digits or letters. Every other part number is unknown: all fields empty.
- **Scoring**: the five specs go through `GatedSpecScore`. Another channel, or a voltage or current rating more than
  10 % below the original's, gives 0.0. Any lower voltage or current rating, another package, or an on-resistance
  above 1.2 times the original's keeps the score at 0.74, below the 0.75 minimum of the replacement profile. A known
  part against an unknown one gives 0.0. Two unknown parts get `UndecodedPartScore` (string similarity, at most 0.4).
  The same part number in another case is 1.0.
- **Measured** (golden master, direct call and `MPNUtils.calculateSimilarity`): `IRF3205`/`IRF520` 0.984/0.684 to
  0.0/0.0; `IRF530`/`IRF5305` 0.984/0.684 to 0.0/0.0; `IRF530` to `IRF530PBF` 0.0 to 1.0; `IRF540` to `IRF540N`
  stays 0.984 and the reverse (33 A original, 28 A candidate) goes from 0.9 to 0.0. On the 810 pair rows the
  calculator answers, 499 changed, which is 968 changed scores counted per direction: 288 datasheet mismatches now
  0.0 (141 of them were 0.75 or more), 30 held at 0.74, 64 same-device order codes now 1.0, 54 datasheet-valid
  replacements at 0.9 or more, 4 held at 0.74 for on-resistance, 166 known-against-unknown now 0.0 (99 were 0.75 or
  more), 362 unknown-against-unknown now the capped string score (41 were 0.75 or more).
- **What this costs**: a MOSFET that is not in the table is never reported as a replacement, and never gets one.
  `IRF530` against `STF530` was 1.0 from a hard-coded group and is now 0.0: no ST datasheet for an STF530 was found.
  Same-die parts in another package (`IRF540NS`), logic-level variants (`FQP50N06L`) and order codes no cited
  datasheet prints (`IRF540NTRPBF`) are unknown until someone adds their datasheet row.
- **Tests**: `MosfetPartNumberDecoderTest` asserts every table entry as absolute values; `MosfetHostilePairTest`
  asserts each pair on the calculator and on `MPNUtils.calculateSimilarity`. Against the old calculator 49 of its 64
  cases fail. The golden-master corpus gained 83 part numbers and 651 MOSFET pairs (`make-pairs.py`).
### Transistor similarity reads documented ratings only (S10, behaviour change)

`TransistorSimilarityCalculator` skipped every spec it could not read, filled in 40 V, 600 mA and TO-92 (or TO-18) for
types it did not know, and raised hand-written "equivalent groups" to 0.9. Called directly it gave 1.0 for BD139 /
BD140, TIP31C / TIP32C and 2SC945 / 2SA733, which are NPN / PNP pairs.

- `TransistorPartNumberDecoder` (new): 74 types with polarity, VCEO, collector current, package and gain groups,
  each with the URL of the datasheet it was read from (onsemi, ST, Diotec, MCC). A part number decodes only as a
  type of the table plus a gain group and an ordering suffix of that datasheet; anything else is empty.
  JIS numbers give polarity only (2SA / 2SB PNP, 2SC / 2SD NPN, Renesas type designation document). JEDEC and
  Pro Electron numbers do not encode polarity.
- The calculator uses `GatedSpecScore`: NPN against PNP is 0.0; a candidate with a lower VCEO or collector current is
  0.0; an unreadable rating is 0.0; another or unknown package is held below 0.75. When neither part number is in the
  table the result is `UndecodedPartScore` (at most 0.4). The same part number is 1.0. The defaults, the equivalence
  groups and the unused legacy branch are deleted. Public API and `isApplicable` are unchanged.
- The score is directional: the second part number is the replacement (BC548 replaced by BC547 is accepted, BC547
  replaced by BC548 is 0.0).
- Tests first: `TransistorHostilePairTest` asserts each pair on the calculator and on `MPNUtils.calculateSimilarity`.
  Against the old calculator 41 of its 69 cases failed, all on the direct assertion; all 69 pass now.
  `TransistorPartNumberDecoderTest` asserts every table entry as an absolute value.
- `MPNUtilsTest` and `ComponentMatchingTest` asserted the 2N2222 / PN2222 group through the facade; they now assert
  documented pairs (BC548 replaced by BC547, 2N3904 / 2N3904RLRAG) and that the undocumented pairs stay low.
- Golden master: 144 transistor pairs appended to `corpus-pairs.txt` (4,172 to 4,316 rows). 15 existing rows of
  `pairs.txt` changed, all in `calc.Transistor` and `sim`; the other four baseline files are unchanged.
- Not fixed here: through `MPNUtils.calculateSimilarity` BD139 / BD140, TIP31C / TIP32C and 2SC945 / 2SA733 never
  reach this calculator (BD139 is detected as `VOLTAGE_REGULATOR_ROHM`, the others get no type), so the facade
  answered 0.0 before and after. The facade assertions pin 0.0 for the day detection is fixed.
- Parts that lost a high score because no datasheet was found for one side: 2N2222 / 2N2222A, 2N2907 / 2N2907A,
  PN2222 / PN2222A, 2N3904 / PN3904, 2N3904 / 2N3904-TP.
### Diode similarity reads documented type numbers only (behaviour change, S12)

`DiodeSimilarityCalculator` guessed: a base-part regex that turned `1N5819` into `1` (so the Schottky voltage table
never matched), a default current per prefix, a package from the last letter with `DO-41` as fallback, and a loop that
skipped every spec it could not read. `1N5819` to `1N5817` (40 V replaced by 20 V), `BAT46` to `BAT43` and `MUR160`
to `MUR1100` scored 1.000.

- **New `DiodePartNumberDecoder`**: function, voltage, current (zener: power) and package for the type numbers and
  ordering suffixes a manufacturer document lists; each table cites its document (onsemi, Vishay, Diodes Inc.,
  STMicroelectronics, Micro Commercial Components). Families: 1N4001..7, 1N5400..8, RL201..7, 1N5817..22, BAT42/43/46/48,
  BAT54/A/C/S, MUR1xx/4xx/8xx, UF4001..7, 1N914, 1N4148, 1N4728A..61A, 1N5221..67, BZX55, BZX85, BZX84. Anything else
  is empty: no guess, no default.
- **Scoring**: `GatedSpecScore`. Another function, a lower voltage or current, another zener voltage, or a part number
  that cannot be read gives 0.0. Another package (for BAT54 also another circuit) stays below the profile minimum
  (0.74). When neither part number decodes: `UndecodedPartScore`, at most 0.4. The first argument is the original, the
  second the candidate: `1N4001` to `1N4007` scores 0.986, `1N4007` to `1N4001` scores 0.0.
- **Removed**: the family-matching fallback, the 100 V / 200 mA / 500 mA / 1000 mA / 3000 mA and `DO-41` defaults, the
  1N4148/1N914 and 1N400x/RL20x boosts.
- **No longer equivalent**: `1N4007` and `RL207` (MCC data sheet: RL207 is 2 A in DO-15; scores 0.74 and 0.0),
  `BAT54` and `BAT54S`. Not decoded and therefore low: `1N4733` without the A, `BZX84-C5V1` (hyphenated), `1N4148W`,
  `1N4148-TR`, BAV/BAS, SS/SB/MBR, BZX79, BZT52, MUR15xx.
- **Tests**: `DiodeHostilePairTest` asserts every pair on the calculator and on `MPNUtils.calculateSimilarity`
  (99 cases; 55 of the 95 written first failed on the old calculator). `DiodePartNumberDecoderTest` asserts every table
  entry as an absolute value (379 entries, 48 suffix forms, 74 part numbers that must stay empty).
- **Golden master**: 259 diode part numbers and 474 diode pairs added to the corpus (`make-pairs.py`). On the new
  corpus 370 of 4695 pair rows change, all in `calc.Diode`: 150 hostile pairs fixed, 62 equivalent pairs kept, 152
  other (unknown or already low), 6 worse (same part with a suffix or grade no read document lists). The other four
  baseline files are unchanged.
### Memory similarity: documented decoding and gated scoring (S13, behaviour change)

`MemorySimilarityCalculator` no longer uses equivalent groups, a capacity read from the first digits, or a loop
that skips unreadable specs. `MemoryPartNumberDecoder` reads type, capacity, bus (with I2C address pins and Microwire
word size), supply range, write page size and package from the numbering schemes of Microchip 24/25/93, Atmel
AT24C/AT25, six Winbond W25Q devices and six Macronix MX25 devices; each table cites the manufacturer document. The
score comes from `GatedSpecScore`; two undecoded part numbers get `UndecodedPartScore` (at most 0.4).

Measured, calculator called directly:

| Pair | Before | After |
|------|--------|-------|
| 24LC256 / 24LC512 | 0.934, reverse 0.633 | 0.000 both ways |
| AT24C02 / AT24C256 | 0.934, reverse 0.633 | 0.000 both ways |
| W25Q16JV / W25Q128JV | 0.934, reverse 0.633 | 0.000 both ways |
| W25Q32JVSSIQ / W25Q64JVSSIQ | 0.984, reverse 0.684 | 0.000 both ways |
| 24LC256 to AT24C256C | 0.956 | 0.956 (reverse 0.740: 1.7 V original, 2.5 V candidate) |
| 24FC512 / 24FC512-E/SM | 0.926 | 0.956 |
| W25Q128JV / W25Q128JVSIQ | 0.949 | 0.740 (family name, factory option unknown) |

Capacity must be equal: a larger part is not accepted. Golden master: 149 of the 4,172 existing pair rows changed
and 447 memory decoder pairs were added (324 part numbers added to the corpus). `MemoryHostilePairTest` has 27
tests; 23 of them fail on the previous calculator.

Not decoded, so capped or 0.0 against a decoded part: ISSI IS25, Winbond 1.8 V series, ST M24/M95, onsemi CAT24,
SST25, S25FL, GD25. Speed and temperature grade are not scored.

### Golden master no longer pins the identity hash

The capture was started with `-XX:+UnlockExperimentalVMOptions -XX:hashCode=2` because four handlers took the first
element of a `HashSet<Pattern>`. After `PatternRegistry` iterates in registration order (S04), the capture gives the
same files without the option, and the option is removed. A JDK that rejects the experimental flag can no longer fail
the test. The baseline is unchanged.

### Deterministic type detection: one tie-break rule (behaviour change)

Several lookups returned the first match of an unordered collection. Handlers declare their types with `Set.of`, whose
iteration order changes between JVM runs, so the same part number could get a different type, and a pair a different
similarity score, in two runs. The lookups now collect the tied candidates and ask one class, `TypeTieBreak`, which
one wins. The answer is a function of the part number.

- **The rule** (Javadoc of `TypeTieBreak`): a descendant in the `getBaseType` chain wins over its ancestor
  (`OPAMP_TI` over `OPAMP`); a longer name wins over the name it extends (`MEMORY_FLASH_WINBOND` over `MEMORY_FLASH`,
  needed because `getBaseType` does not link many manufacturer types); then a table with one line and one reason per
  tie family measured on the golden-master corpus; then declaration order for families nobody has measured.
  A single candidate is returned unchanged, and the winner is always one of the candidates. The choice is made by
  rule, not by proof that the type is right for every part.
- **Sites**: `ComponentTypeDetector.determineComponentType` (the matched types no other matched type is more specific
  than, and the op-amp types of the LM358 rule), `ComponentTypeDetector.determineSpecificType` (now the same choice
  as `determineComponentType` without its special cases; it used to return the first matching type of any
  specificity), `MPNUtils.getComponentType` (the top-score types of the first handler that reaches the top score).
- **Ordered collections**: `PatternRegistry` iterates types in declaration order and handler classes and patterns in
  registration order, so `getPattern` (used by the TE, LogicIC, Murata and TDK handlers), `getHandlerForMPN` and
  `getHandlerForType` return the same answer in every JVM. `ElectronicComponentManufacturer.Registry.fromMPN` gives
  the manufacturer registered first on equal scores. `ComponentManufacturer.getPossibleManufacturers` lists
  manufacturers of one confidence level in declaration order. `MPNUtils.getMatchingTypes` returns a set that iterates
  in declaration order. No public signature changed.
- **Golden master**: the tied-set rows `{A|B}` of these sites became single values. 3,262 of 6,067 rows of
  `columns-pure.txt`, 398 of `columns-cursor.txt` and 69 of 4,172 pair rows changed; every changed cell has a named
  cause (site and tie family). Every new answer is one the old code could already give in some run, except 6 rows
  where `getPattern` now returns the first registered pattern and 9 pair rows where the microcontroller calculator
  resolves a manufacturer tie by registration order.
- **Proof**: 12 captures in fresh JVMs without the `-XX:hashCode=2` pin are byte-identical to each other and to the
  baseline. `TieBreakDeterminismTest` starts three unpinned JVMs and compares their answers for every measured tie
  family; `TypeTieBreakTest` covers the rule (descendant, name, table, single candidate, 100 random orders).
  The pin is still passed by the golden-master test; removing it is a separate decision.
- Not changed here: the handlers' `getSupportedTypes`, the shared handler cursor, and three handler extractors that
  return the first match of a `Map.ofEntries` (still recorded as `{A|B}`).

### Handler tests for the untested handlers, wiring pins, Coilcraft crash pin (tests and docs only)

Step S08 of the refactor plan. No production code changed and the golden baseline is untouched.

- `RichtekHandlerTest`, `SGMicroHandlerTest`, `UnknownHandlerTest` and `AbstractManufacturerHandlerTest` pin today's
  behaviour with value assertions: declared types, `matches`, package code, series, replacement and the public helpers.
  Where the behaviour looks wrong (Richtek and SG Micro overrides disagree with their own registered patterns; the
  Unknown 74-series pattern misses 74HC595; `UnknownHandler.isOfficialReplacement` throws on null; Richtek throws on a
  short RTQ string) the test says so and asserts the current value.
- `ManufacturerHandlerWiringTest` pins that `NichiconHandler` and `SpansionHandler` are not wired to the
  `ComponentManufacturer` enum, and fails for any other handler class that is neither wired nor in its allow-list.
  Step S07 wires the two and empties the list.
- `CoilcraftExtractSeriesCrashTest` pins `StringIndexOutOfBoundsException` from `CoilcraftHandler.extractSeries("MSS1048")`.
  Step S09 fixes it and flips the test.
- `knowledge.yaml` has a `golden-master` unit that points at `src/test/resources/golden/README.md`.

### Valid KCP manifest

`kcp validate knowledge.yaml` reported 7 errors: the required `project` field was missing, and the three units had
no `intent` or `audience`. The manifest now declares one unit per question an agent asks (build and test, contributor
rules, library usage, part number normalisation, resistor and capacitor value decoding, similarity scoring, adding a
handler, handler patterns and tests, the manufacturer data file, change history). Each unit points at one existing
file and carries an intent written as a question. No unit states a count, so the manifest does not go stale when the
test or handler totals change. `signing.signature` is now the relative path `knowledge.yaml.sig`; the signing workflow
re-signs the manifest on main.

### Golden-master harness (test scope only)

A characterization test records what the library answers today, so a refactor can prove it changed nothing.
No production code changed.

- `GoldenMasterCapture` writes sorted plain-text files: per part number the manufacturer, the types
  `matchesType` accepts, normalised form, the answers of `ComponentTypeDetector`, `ComponentType.fromMPN` and
  `MPNUtils.getComponentType`, the detector predicates and package-suffix columns; per pair the 6-decimal
  `calculateSimilarity` in both directions plus the direct calculator scores; per handler the declared types; and
  the JSON of BOM, PCBABOM and BOMEntry fixtures.
- Where a result is the first match of a `Set.of` (its order changes between JVMs), the capture records the sorted
  set of tied candidates instead of the first-wins answer, so the files are byte-identical across JVMs and no row
  needs an exemption.
- `PatternRegistry` has one shared "current handler" cursor. Columns that move it are captured in a separate file,
  each row starting from a reset cursor.
- `GoldenMasterTest` compares with the committed baseline and prints the first 40 differing rows;
  `GOLDEN_UPDATE=1` rewrites the baseline. See `src/test/resources/golden/README.md`.
- The baseline records wrong answers too. It is not a statement that they are right.
### Golden master covers the resistor and capacitor decoders (test scope only)

The first harness recorded only 54 `calc.Resistor` pair rows, so a change of the `M` multiplier or
of the default for bare `R` codes in `ResistorValueExtractor` was not caught. The corpus now holds part numbers for every
branch of `ResistorValueExtractor` and `CapacitorPartNumberDecoder` (Vishay CRCW, Yageo RC, Panasonic ERJ, Murata GRM,
KEMET C-series, every code in their tables, hostile, truncated and undecoded part numbers) and `make-pairs.py` puts every
decoded value through `calculateSimilarity` in pairs (across vendors, one decade apart, adjacent EIA values, other sizes,
voltage both ways, other dielectric, decoded vs undecoded). Mutations of the decoders and of `GatedSpecScore` now fail the
test. No production code changed. See `src/test/resources/golden/README.md`.

### Handlers are matched against their own patterns (behaviour change)

`MPNUtils.getComponentType`, `getMatchingTypes` and `findMPNInText` ask every handler whether a part number matches
one of its types. The default `ManufacturerHandler.matches` (44 handlers) and the last line of 56 overriding handlers
answered from `PatternRegistry.matchesForCurrentHandler`, which reads a shared "current handler class". The detection
loops never set it, so it stayed where the last registration or the last `getManufacturerHandler` call left it, and
those handlers were matched against another handler's patterns. Measured over the golden-master corpus (6,067 part
numbers): handlers on the default `matches` produced 142 (handler, type, part number) hits through `MPNUtils`; with
their own patterns they produce 2,699.

- New `PatternRegistry.matchesForHandler(mpn, type, handlerClass)`: matches against the patterns that handler class
  registered and reads no shared state. The default `matches` and the 56 overriding handlers call it with
  `getClass()`. No pattern and no supported type changed.
- `MPNUtils.getManufacturerHandler` (and so `getPackageCode`) no longer writes the current handler class. Nothing on
  the read path reads or writes it, so a result no longer depends on earlier calls or on other threads. Setting it
  inside the detection loops instead was measured to be a data race (97 of 1,280 results wrong with 4 threads in the
  new concurrency test) and was not done.
- **Deprecated, removed in 11.0:** `PatternRegistry.setCurrentHandlerClass` and
  `PatternRegistry.matchesForCurrentHandler`. A handler outside this library that calls `matchesForCurrentHandler`
  from its own `matches` should call `matchesForHandler(mpn, type, getClass())`: the library no longer points the
  cursor at a handler before asking it.
- Golden master, explained diff: `columns-pure.txt` 831 of 6,067 rows (`mpnType` 751, `matching` 767, `findInText`
  23). `getComponentType` changed for 751 part numbers: 23 from null to a type, 728 to another type, none to null.
  725 rows are caused by handlers on the default `matches`, 91 by overriding handlers, 15 by both.
  `columns-cursor.txt` 5,386 rows: the recorded cursor is now the same in every row, and the columns computed after a
  lookup equal the plain ones. `pairs.txt`, `handlers.txt`, `bom-json.txt` are unchanged: no similarity score moved.
- Not every new answer is better. Broad patterns that did not count before now do: 41 of the changed rows were read
  as worse (for example Puya `P25Q` flash now gets an NXP microcontroller type from the pattern `^P[0-9]+.*`, and TI
  `TPS` parts that were null now get an AVX tantalum type). The patterns are unchanged here and need their own fix.
- Tests: `PatternRegistryMatchesForHandlerTest`; `HandlerOwnPatternsConcurrencyTest` (own patterns are reported by
  `MPNUtils`, lookups do not change later results, and 4, 6 and 8 threads get the single-threaded answers). The first
  use of a manufacturer is still not thread safe (`ComponentManufacturer.getHandler()`); the concurrency test warms
  the handlers up single-threaded first.

### Build and test on every pull request

`.github/workflows/build.yml` runs `mvn -B -ntp verify` on Java 21 for every pull request and every push to main.
Before this, no workflow ran the tests. The first run of the workflow is the first Maven run recorded for this
repository; until then test results came from `javac` plus the JUnit launcher outside Maven.

### Resistor and capacitor values read from the part number

`ResistorSimilarityCalculator` and `CapacitorSimilarityCalculator` took the first number they found in the part
number, which is usually the case size, so parts with different values scored as equivalent
(RC0603FR-071KL vs RC0603FR-0747KL = 1.0; GRM188R71H104KA93D vs GRM188R71H105KA12D = 1.0).

- `ResistorValueExtractor`: Vishay CRCW, Yageo RC, Panasonic ERJ part numbers and bare RKM / EIA value codes.
- `CapacitorPartNumberDecoder`: Murata GRM and KEMET C-series capacitance, voltage and dielectric.
- Formats that are not decoded give "unknown". Unknown on a critical spec counts as a mismatch.
- Spec scoring is gated as `SpecImportance` documents: a mismatch on a mandatory spec (resistance, capacitance,
  voltage, dielectric) gives 0.0, and a case size mismatch is held below the REPLACEMENT threshold. Shared by both
  calculators in `GatedSpecScore`. The voltage rule is directional: the second part number is the replacement.
- Part numbers in a format that is not decoded score at most 0.4 (string similarity), never "equivalent".
- Decode tables were checked against the manufacturers' documents by an independent review, which also found
  sub-10 pF KEMET codes and low-resistance Panasonic parts that the first version read wrongly.
- Tests were written first.

## January 2026

### Week 4 (January 24)

#### PR #128: MPN Package Suffix Support
- **Type:** Feature
- **Summary:** Add package suffix extraction and normalization for better component matching
- **Key Changes:**
  - 4 new MPNUtils methods: `stripPackageSuffix()`, `getSearchVariations()`, `isEquivalentMPN()`, `getPackageSuffix()`
  - Support for +, #, /, , delimiters (Maxim, Linear Tech, NXP, ON Semi patterns)
  - 32 comprehensive tests in MPNPackageSuffixTest.java
- **Impact:** Improved datasheet searches, component deduplication, BOM validation, inventory matching
- **Learning:** Conservative pattern approach prevents false positives
- **Documentation:** See CLAUDE.md "MPN Package Suffix Support" section

---

### Week 3 (January 14-19)

#### PR #125: Test Coverage Expansion with Haiku (January 16, 2026)
- **Type:** Test Infrastructure
- **Summary:** Autonomous test expansion using Haiku model for cost-effective development
- **Key Results:**
  - 114 tests across 3 files (DefaultSimilarityCalculatorTest, LevenshteinCalculatorTest, MetadataIntegrationTest)
  - 840 lines of code written autonomously
  - All tests passing on first run
- **Task Delegation Pattern:**
  - Structured 50-line prompt with clear task breakdown
  - Quantifiable targets (35+ tests per file)
  - Reference patterns (existing test files)
  - Code structure guidance (@Nested classes, assertion style)
  - Verification step (mvn clean test)
- **Quality Observations:**
  - Tests followed existing patterns perfectly
  - Descriptive test names (shouldXxxWhenYyy)
  - Proper use of nested classes
  - No compilation errors, 100% pass rate
- **Lesson Learned:** Default to Haiku delegation for pattern-following work
- **Deep Dive:** See CLAUDE.md "Detailed Learnings from PR #125" section

#### PR #114-115: Critical Similarity Bug Fixes (January 14, 2026)
- **Type:** Bug Fix (CRITICAL)
- **Severity:** HIGH - Caused incompatible parts to receive high similarity scores
- **Bugs Fixed:**

**Bug 1: MPNUtils Ignoring 0.0 Calculator Results**
- **Problem:** `if (similarity > 0)` check ignored 0.0 results, falling back to default similarity
- **Impact Examples:**
  - IRF530 vs IRF9530 (N-ch vs P-ch): 0.9 instead of 0.0 ❌
  - 2N2222 vs 2N3904 (different specs): 1.0 instead of 0.547 ❌
- **Fix:** Removed the `> 0` check, trust all calculator results including 0.0
- **Location:** MPNUtils.java line 132-138

**Bug 2: TransistorSimilarityCalculator getBasePart() Regex Failure**
- **Problem:** Broken regex `([A-Z0-9]+)[A-Z].*$` extracted only first character ("2N2222" → "2")
- **Impact:** All transistors used default characteristics (600mA, TO-18) instead of actual specs
- **Fix:** Replaced complex regex with simple suffix stripping
- **Example:** 2N2222 (800mA, TO-18) vs 2N3904 (200mA, TO-92) now correctly scores 0.547 ✅

**Bug 3: OpAmpSimilarityCalculator Intercepting Generic IC Types (PR #115)**
- **Problem:** `isApplicable(ComponentType.IC)` returned true, intercepting ALL ICs before LogicICSimilarityCalculator
- **Impact:** CD4001 vs CD4001BE: 0.0 instead of 0.9 ❌
- **Root Cause:** Calculator registration order - first applicable calculator wins
- **Fix:** Changed `isApplicable()` to only handle specific OPAMP types, not generic IC
- **Test Update:** Changed assertion from `assertTrue(isApplicable(IC))` to `assertFalse(isApplicable(IC))`

- **Lessons Learned:**
  1. Always trust calculator results - 0.0 means "incompatible," not "I don't know"
  2. Regex for part number extraction must preserve full base part
  3. Calculator order matters - first applicable wins and returns immediately
  4. Be specific in isApplicable() - don't claim generic types unless you handle ALL subtypes
- **Results:** All 13,314 tests passing ✅
- **Deep Dive:** See `.docs/history/BUG_FIX_ANALYSIS.md`

---

### Week 2 (January 7-13)

#### PR #102: Jinling Handler Implementation
- **Type:** New Handler
- **Summary:** Position-based MPN encoding for Jinling connector part numbers
- **Critical Discovery:** Strict 15-character elprint format where EVERY position has meaning
- **MPN Format:**
  ```
  27 31 0 2 02 A N G3 S U T
  │  │  │ │ │  │ │ │  │ │ └─ [14] Packing
  │  │  │ │ │  │ │ │  │ └─── [13] ContactType
  │  │  │ │ │  │ │ │  └───── [12] ConnectorType
  │  │  │ │ │  │ │ └─────── [10-11] ContactPlating
  │  │  │ │ │  │ └────────── [9] Post
  │  │  │ │ │  └─────────── [8] InsulatorMaterial
  │  │  │ │ └──────────── [6-7] PinsPerRow
  │  │  │ └────────────── [5] Rows
  │  │  └──────────────── [4] HouseCount
  │  └─────────────────── [2-3] PlasticsHeight
  └────────────────────── [0-1] Family
  ```
- **Key Gotchas:**
  1. Exact length required (15 chars, not 13-17 variable)
  2. Positions 2-7 MUST be numeric digits
  3. No placeholders - test MPNs must use real encoding
  4. Position alignment matters - off by one breaks everything
- **Dual Format Complexity:**
  - Elprint format (15 chars): `27310202ANG3SUT` - internal encoding
  - Distributor format (15-18 chars): `22850102ANG1SYA02` - LCSC/JLCPCB
  - Handler must support BOTH with different extraction logic
- **Test Suite Journey:**
  - Initial: 91/131 (69%) - MPN format violations
  - After pattern fix: 106/131 (81%) - Test MPNs still wrong
  - After MPN corrections: 122/131 (93%) - Orientation, distributor patterns
  - After distributor fix: 127/131 (97%) - Pin count, replacement logic
  - Final: 131/131 (100%) ✓
- **Files Created:**
  - JinlingHandler.java (~560 lines)
  - JinlingHandlerTest.java (~550 lines, 131 tests)
  - `.claude/skills/connector/` skill updated
  - ComponentManufacturer.java: Added JINLING enum
- **Lessons Learned:**
  1. Pattern design: Validate EXACT length upfront for position-based MPNs
  2. Test data: Use REAL distributor MPNs, not invented examples
  3. Incremental testing: Fix patterns first, then test MPNs, then extraction logic
  4. Documentation: ASCII diagrams showing position meanings are invaluable
- **Deep Dive:** See `.docs/history/HANDLER_IMPLEMENTATION_PATTERNS.md`

#### Similarity Metadata Conversion (PRs #110-113)
- **Type:** Architecture Refactoring
- **Summary:** Converted 4 similarity calculators to metadata-driven architecture
- **Converted Calculators:**
  1. ✅ DiodeSimilarityCalculator (PR #110)
  2. ✅ MosfetSimilarityCalculator (PR #111)
  3. ✅ TransistorSimilarityCalculator (PR #112)
  4. ✅ VoltageRegulatorSimilarityCalculator (PR #113)
- **Key Benefits:**
  - More accurate scoring based on actual specs (0.95-0.99 for similar, 1.0 for identical)
  - Better differentiation for compatible but non-identical parts
  - Proper incompatibility detection (critical spec mismatches return 0.0)
  - Threshold-based testing (`>= HIGH_SIMILARITY` instead of `assertEquals(0.9)`)
- **Conversion Pattern:**
  ```java
  1. Extract specs from both MPNs
  2. Short-circuit check for critical mismatches → return 0.0
  3. Weighted spec comparison using ToleranceRule
  4. Optional boost for known equivalent groups
  ```
- **Test Expectation Updates:**
  - Changed from `assertEquals(0.9)` to `assertTrue(similarity >= 0.9)`
  - Adjusted borderline thresholds from `< 0.5` to `< 0.55`
- **Next Candidates:** OpAmpSimilarityCalculator, MemorySimilarityCalculator, LEDSimilarityCalculator
- **Deep Dive:** See `.claude/skills/similarity-metadata/SKILL.md`

#### PR #116-120: Additional Similarity Conversions
- **Converted:**
  - ✅ OpAmpSimilarityCalculator (PR #116)
  - ✅ MemorySimilarityCalculator (PR #117)
  - ✅ LEDSimilarityCalculator (PR #118)
  - ✅ LogicICSimilarityCalculator (PR #119)
  - ✅ SensorSimilarityCalculator (PR #120)
- **Status at the time:** 12 of 17 calculators converted
- **Remaining:** MCUSimilarityCalculator, MicrocontrollerSimilarityCalculator, PassiveComponentCalculator, DefaultSimilarityCalculator, LevenshteinCalculator

---

### Week 1 (January 1-6)

#### Codebase Analysis (January 2026)
- **Type:** Technical Debt Audit
- **Findings:**

**Test Coverage Status:**
- Handlers: 61/67 (91.0%) - Missing: AbstractManufacturerHandler (base class), FairchildHandler, LogicICHandler, QualcommHandler, SpansionHandler, UnknownHandler
- Similarity Calculators: 17/17 (100%) - All tested with 302 total tests

**Technical Debt Inventory:**
- System.out.println debug statements: 181 instances (19 files)
- printStackTrace() calls: 9 instances
- Magic numbers in scoring: 108+ instances
- Inconsistent getSupportedTypes(): 34 use HashSet, 23 use Set.of()

**Pattern Inconsistencies:**
- Type Declaration vs Pattern Registration Mismatches:
  - MaximHandler: Declares INTERFACE_IC_MAXIM, RTC_MAXIM but doesn't register patterns
  - EspressifHandler: Declares ESP8266_SOC, ESP32_SOC but only registers MICROCONTROLLER patterns
  - PanasonicHandler: Declares capacitor/inductor types but registers NO patterns

**Priority Action Items:**
1. IMMEDIATE: Replace 181 debug statements with SLF4J logging
2. IMMEDIATE: Replace 9 printStackTrace() calls with logger.error()
3. HIGH: Add tests for remaining 15 handlers
4. HIGH: Standardize all getSupportedTypes() to Set.of()
5. HIGH: Fix type/pattern mismatches
6. ~~MEDIUM: Add similarity calculator test suite~~ ✓ DONE (302 tests)
7. MEDIUM: Extract magic numbers to configurable constants

#### PR #89: Handler Bug Fixes
- **Type:** Bug Fix (HIGH)
- **Summary:** Fixed 6 critical handler patterns and cross-handler matching issues
- **Bugs Fixed:**

**1. NPE Prevention in substring() Operations (EspressifHandler)**
```java
// BAD
String base = mpn.substring(0, mpn.indexOf('-'));  // Throws if no dash

// GOOD
int dash = mpn.indexOf('-');
String base = dash >= 0 ? mpn.substring(0, dash) : mpn;
```

**2. Pattern Ordering for Series Extraction (VishayHandler)**
```java
// BAD - generic pattern matches first
if (mpn.matches("1N4[0-9]{3}.*")) return "1N4000";  // Matches 1N4148!
if (mpn.matches("1N4148.*")) return "1N4148";       // Never reached

// GOOD - specific patterns before generic
if (mpn.matches("1N4148.*")) return "1N4148";
if (mpn.matches("1N4[0-9]{3}.*")) return "1N4000";
```

**3. Type/Pattern Registration Mismatch (EspressifHandler, MaximHandler, PanasonicHandler)**
- Problem: Declares type in getSupportedTypes() but doesn't register patterns
- Fix: Add patterns for all declared types

**4. Hyphenated MPN Normalization (PanasonicHandler)**
- Problem: Hyphen breaks position-based extraction (`ERJ-3GEYJ103V` position 3 = '-')
- Fix: Normalize first: `mpn.replace("-", "")`

**5. Missing matches() Override for Manufacturer-Specific Types (VishayHandler)**
- Problem: Falls through to registry which may not find MOSFET_VISHAY
- Fix: Explicit check in matches()

**6. Cross-Handler Pattern Matching (CRITICAL)**
- **Problem:** Default matches() used `getPattern(type)` which returns FIRST pattern from ANY handler
- **Root Cause:** CypressHandler (alphabetically before STHandler) didn't override matches(). When testing STM32F103C8T6, it used STHandler's pattern and incorrectly matched
- **Symptom:** Tests pass locally but fail in CI (different HashMap iteration order)
- **Fix:** Added `matchesForCurrentHandler()` to PatternRegistry

**Handler Bug Checklist:**
| Check | Issue | Fix |
|-------|-------|-----|
| indexOf() without guard | NPE risk | Add >= 0 check before substring |
| Generic pattern before specific | Wrong match | Reorder: specific first |
| Type in getSupportedTypes() | Missing pattern | Add to initializePatterns() |
| Position-based extraction | Hyphen breaks it | Normalize: mpn.replace("-", "") |
| Base type matches, specific doesn't | Missing override | Add explicit check in matches() |
| Handler doesn't override matches() | Cross-handler false match | Override matches() or use matchesForCurrentHandler() |

**CI vs Local Test Differences:**
- If tests pass locally but fail in CI, check for HashMap/HashSet iteration order dependencies
- Check for cross-handler pattern matching
- Verify handler alphabetical order (first matching handler wins)
- Ensure TreeSet comparators are deterministic

- **Deep Dive:** See `.docs/history/BUG_FIX_ANALYSIS.md`

---

## December 2025 and Earlier

### Handler Cleanup Campaign (PRs #73-88)

#### Infrastructure PRs (PR #74)
- **Type:** Infrastructure
- **Summary:** Created shared infrastructure for handler development
- **Created:**
  - `PackageCodeRegistry` - Centralized package code mappings (PU→PDIP, AU→TQFP, etc.)
  - `AbstractManufacturerHandler` - Base class with helper methods:
    - `extractSuffixAfterHyphen()`
    - `extractTrailingSuffix()`
    - `findFirstDigitIndex()`
    - `findLastDigitIndex()`
- **Impact:** Reduced duplication across all handlers

#### TI Handler Cleanup (PR #77)
- **Type:** Refactoring
- **Summary:** Established handler cleanup pattern followed by all subsequent handlers
- **Changes:**
  1. Replaced HashSet with Set.of() in getSupportedTypes()
  2. Migrated local package code maps to PackageCodeRegistry
  3. Removed unused enums and methods (TIHandlerPatterns.java deleted)
  4. Fixed suffix ordering bug (DT before T - longer suffixes first)
  5. Added comprehensive tests with nested test classes
- **Before:** ~170 lines of duplicate COMPONENT_SERIES entries
- **After:** Clean, deduplicated, well-tested
- **Test Coverage:** TIHandlerTest with nested categories

#### Batch Cleanups
**PR #75-76:** STHandler and AtmelHandler
- Fixed multi-pattern matching bugs
- Fixed package extraction bugs (STM32, AVR)
- Standardized getSupportedTypes() to Set.of()

**PR #78-81:** InfineonHandler, MicrochipHandler, AnalogDevicesHandler, NXPHandler
- All bugs fixed: Uses Set.of(), comprehensive patterns, proper package extraction
- Total: 12,632 tests passing ✅

**PR #87-88 (Batch 6):** Molex, Hirose, JST, Winbond, ISSI, Qorvo, Skyworks, Bosch, InvenSense, Melexis
- **Learnings:**
  - **Connector Handlers:** Pin count in first 2 digits, mounting in last 2, odd=male, even=female
  - **Memory Handlers:** Multiple types (MEMORY, MEMORY_FLASH, MEMORY_EEPROM), suffix package codes
  - **RF Handlers:** Register under ComponentType.IC, must include IC in getSupportedTypes()
  - **Sensor Handlers:** Need many types (SENSOR, ACCELEROMETER, GYROSCOPE, etc.)
  - **General Bug Pattern:** When handler registers patterns for ComponentType.IC, MUST include IC in getSupportedTypes()

### Known Technical Debt (All Completed ✅)
- ~~TIHandler duplicate COMPONENT_SERIES entries~~ - Consolidated (PR #77)
- ~~No AbstractManufacturerHandler base class~~ - Created (PR #74)
- ~~Package code mappings duplicated~~ - Created PackageCodeRegistry (PR #74)
- ~~Flaky tests due to handler order~~ - Fixed with deterministic TreeSet (PR #76)
- ~~ComponentType.getManufacturer() fragile~~ - Fixed with explicit mapping (PR #75)
- ~~All 8 handler bugs documented~~ - Fixed in PRs #75-88 ✅

**Final Status:** All handlers fixed

---

## Deep Dives

For detailed technical analyses of significant implementations:

- **BUG_FIX_ANALYSIS.md** - Comprehensive analysis of critical bugs (PR #89, PR #114-115)
  - Bug patterns, before/after code examples, prevention strategies

- **HANDLER_IMPLEMENTATION_PATTERNS.md** - Handler development best practices
  - Jinling handler case study, position-based encoding, dual format support
  - Handler cleanup checklist, testing strategies

---

## Statistics

### Overall Project Metrics
- **Total Tests:** 13,461 (13,458 passing, 3 skipped)
- **Handler Test Coverage:** 134/138 handler classes
- **Similarity Calculator Test Coverage:** 17/17 (100%)
- **Metadata Conversion Progress:** 14/17 calculator classes

### Code Quality Improvements
- **System.out.println in src/main:** 4
- **Handlers with Set.of():** 23+ (up from 0)
- **Cross-Handler Bugs Fixed:** 1 critical (PatternRegistry.matchesForCurrentHandler)

---

## Legend

- ✅ - Completed
- ⏳ - In Progress
- ❌ - Bug / Issue
- 🔧 - Fix Applied
- 📊 - Metrics / Analysis

---

**Last Updated:** January 24, 2026

For active development guidance, see [CLAUDE.md](CLAUDE.md).
For specific feature documentation, see `.claude/skills/`.
