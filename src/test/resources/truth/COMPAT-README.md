# Compatibility pairs (step 1 of the compatibility-class plan)

`compat-pairs.tsv` labels pairs of part numbers by how one can be replaced by the other on a board. The older
`truth-pairs.tsv` has only EQUIVALENT / NOT_EQUIVALENT; every pair here that differs in pinout or footprint is
NOT_EQUIVALENT there. This file splits that second group. Data only: nothing in the library reads it yet, and
`TruthSetReport` does not load it (it loads `truth-pairs.tsv`, `dev-*.tsv` and `heldout-*.tsv` only), so no accuracy
number changes.

## Classes

The class describes replacing `mpnA` by `mpnB` (the original is `mpnA`). A reverse replacement is not implied.

| Class | Name | Meaning |
|-------|------|---------|
| A | drop-in | Same footprint, same pin functions on the same pins, and the headline ratings named in the reason are equal or better for `mpnB`. Also the same device in another packing or grade. |
| B | rewire | Same footprint (package outline), but at least one pin carries another function. The board needs another netlist or a rotated footprint, no new land pattern. |
| C | new footprint | Another footprint (package, pin count or pad layout) with the same pin functions. A new land pattern and the same netlist. Extra pins that are NC in the document count as the same functions. |
| D | similar only | Same family or same pad layout, but the function, polarity, a headline rating or the pin set differs so that a swap is not safe without a design review. Pin-for-pin identical parts that are different functions (74HC00 vs 74HC08) are D. |

## Columns

Tab separated, a header comment line first, lines starting with `#` and blank lines ignored.

`type`, `mpnA`, `mpnB`, `class`, `differing-pins-or-package`, `source-URL(s)`, `reason`

- `type`: component class, same words as `truth-pairs.tsv` (voltage_regulator, opamp, logic, diode, transistor, mosfet).
- `class`: one letter, A, B, C or D.
- `differing-pins-or-package`: which pins differ (`1<->3`, `OUT 5 vs 3`), or the footprints (`SOT-23-5 vs SOIC-8`), or
  `none (...)` plus the shared pin table for class A and for D rows with an identical pin table. Never empty.
- `source-URL(s)`: `https://` URLs of the datasheets read. When the pin tables come from two documents, both URLs are in
  the column separated by one space.
- `reason`: one line saying what the document shows, with the pin numbers as the document states them.

## Label rules

1. Every row comes from a pin table, a pin-connection figure or a package drawing of the cited document. If the
   document does not state it, the row is not written.
2. Pin numbers are written only where the document numbers the pins. Where a figure shows positions without numbers
   (Diodes SOT23 diode and transistor figures, ST L78 and L79 lead order) the reason says so and uses the labels.
3. Class A is judged only on the ratings named in the reason (output current and input voltage range, or the grade
   table). Quiescent current, dropout, noise, PSRR, accuracy, speed and temperature range are not compared unless named.
   A pair whose named rating is worse for `mpnB` is D, not A.
4. A different function (NAND against NOR) is D even when the pinout is identical. Opposite polarity is D.
5. One row per unordered pair. The test rejects a pair that appears twice, also with `mpnA` and `mpnB` swapped.
6. Mirrors are not used: every URL is the vendor's own datasheet link, fetched when the row was written.

## How to add a row

1. Open the datasheet or datasheets and find the pin table or pin figure for both parts in the same package.
2. Pick the class from the table above. When unsure between A and D, choose D.
3. Add one line, tab separated, with all seven fields. Use a part number that appears in the document (ordering
   table), not a family name.
4. Run `TruthCompatTest`. It checks seven fields, the class letter, `https://` URLs, a non-empty differing-pins field and
   duplicate pairs, and prints the count per class.

## Limits

- 166 rows from 61 vendor documents (Diodes, TI, ST, Microchip, Vishay, Infineon, onsemi, Alpha and Omega, Diotec). They
  cover regulators, op amps, 74HC logic, Schottky and switching diodes, a few transistors and MOSFETs. This is a seed set,
  not a sample of the corpus.
- The labels are not used by the similarity score. They are the data the later steps (compatibility classes in the
  calculators) need.
- Diode topology (single, common anode, common cathode, series) and the Diodes SOT23 transistor and MOSFET pad
  positions are read from figures, not from text tables.
- Documents not retrievable without a browser (some onsemi and Nexperia PDFs, the Advanced Monolithic AMS1117 page over
  https) are not used. BC547 and XC6206 have no row for that reason.
- Package names follow the document: Diodes `SOT25` is the name the AP2112 datasheet gives to what it used to call SOT-23-5, so it is treated as TI `SOT-23-5`; TI `DPAK` and `TO-252`, and
  Diodes `SOT23R` (a reversed-pin variant of SOT23), are named as the document names them.
