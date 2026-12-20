# Pin compatibility (pin signatures)

A similarity score says how alike two parts are, not how they differ on the board. `PinCompatibility.classify(mpnA, mpnB)`
answers the second question for the part families that have a pin signature: a class, the list of differences and the pad
count and package of both parts. It does not change any similarity score (nothing else reads it).

```java
PinCompatibility.Result r = PinCompatibility.classify("AP7333-33SA", "AP7333-33SR");
r.pinClass();     // B
r.differences();  // [package SOT23 (SA) vs SOT23R (SR), pin 1: VIN vs GND, pin 3: GND vs VIN]
r.a().pads();     // 3
r.b().footprint();// SOT-23-3
```

## Classes

The class answers "what happens if `mpnA` (in the design) is replaced by `mpnB`": the direction is A to B. The model
compares footprints and pin functions, so the class is the same in the other direction; only the wording of the
differences follows the direction.

| Class | Meaning |
|-------|---------|
| A | Same footprint and every pin has the same function by position (or the same part). Pin-level drop-in only: ratings are not modelled. |
| B | Same footprint, at least one pin has another function. Another netlist or a rotated footprint, no new land pattern. |
| C | Another footprint, the same set of connected pin functions (pins the document calls not connected are not functions). New land pattern. |
| D | Same domain but another device function (NAND2 vs AND2, NPN vs PNP, Schottky vs switching diode, positive vs negative regulator), or a regulator with an `ADJ` pin against a fixed one, or another footprint and another set of pin functions (EN or BYP added or lost). Needs a design review. |
| UNKNOWN | Either part has no signature, or the parts are in another domain, or both are on one footprint but one document labels the pins by drawing position and the other by pin number. Nothing is said. |

Rule for the fixed-versus-adjustable D: two regulators of the same domain are D when exactly one has an `ADJ` pin (a feedback
divider must be fitted or must not be), on the same footprint or not. Output voltage and the other ratings are not modelled.

## Where the data comes from

`PinSignatures` holds one rule per family and package: a part-number pattern, the footprint, the pin-to-function map and the
URL of the manufacturer's document the pin table or figure was read from. A part that matches no rule has no signature and
the answer is `UNKNOWN`; there is no guessing. Covered today: Diodes AP7311/7313/7315/7333/7335/7343/7365/7370/7381/2112/2204/2210,
TI TLV702/TLV733P/LM1117/LM317/L78/L79 (TO-220, DPAK, D2PAK), LD1117 (ST), MCP1700, MIC5205, op-amps MCP6001 (U, R),
LMV321/358, TLV271, TL071H, TL072/074, LM358/2904, LM324/2902, NE5532, TI SN74HC00/02/04/08/14/32/74/86/138/595
(D, PW, N, NS), and 2N3904, BC337, 2N7000, 2N7002, BSS138.

Added with the second step (pin tables read from the datasheet cited beside each rule): the Diodes SOT-23 Schottky and
switching diodes BAT54/A/C/S, BAS40/-04/-05/-06, BAV99, BAV70, BAW56, the transistors MMBT3904, MMBT3906, MMBT2222A,
MMBT5551, the MOSFETs DMG2301L, DMN3404L, AO3400A, and the TO-220 MOSFETs IRF540, IRF540N, IRFZ44, IRLZ44, IRLZ44N.
Further families without a compat row (tests only): LM2596 (TO-263), TLV700 (SOT-23-5, SC-70-5), AMS1117 (TO-252, SO-8),
L78L (TO-92, SOT-89, SO-8), TL431 and TL432 (SOT-23-3), LM393 and LM339 comparators, NE555 timer, 24AA/LC/FC256 EEPROM.

The Diodes SOT-23 figures label the pins by letter at a position and print no pin numbers, so those signatures are keyed
`TOP` (the single lead), `BL` and `BR` (bottom left and right of the figure). They are only compared with each other.

Limits:

- Footprint identity is by outline name (the 5-pin SOT-23 that Diodes calls SOT25 and TI calls DBV is `SOT-23-5`); land
  patterns are not overlaid.
- Ratings (current, voltage, gate threshold, speed class) are not modelled, so an A means pin-compatible, not electrically
  equivalent. Rows 35, 38, 60 to 63, 88 to 94, 147 to 150, 157, 158, 160, 162 and 164 to 166 of `compat-pairs.tsv` show it.
  Fixed versus adjustable output is modelled (rule above); output voltage is not.
- ST L78 and L79 draw the lead order without numbers: the keys there are lead positions from the bottom of the drawing, as in
  the numbered ST LD1117 figure in the same orientation. The Vishay IRF540, IRFZ44 and IRLZ44 figures label the leads G, D, S
  without numbers: they are numbered 1, 2, 3 in that order, as in the numbered Infineon photograph of the same package.
- A tab the document does not describe is not in the signature and compares as not connected, so a part whose document names
  the tab can show a tab difference against one whose document is silent.
- Not covered by a signature: AP7335 and AP7311 codes without a package letter that has two packages, automotive Q
  variants, AMS1117 in SOT-223, TL431 in SOT-23-5, IRFZ44N.

## Test

`PinSignatureTest` checks every family against the pin table it cites. `PinCompatibilityTest` classifies all 166 rows of
`src/test/resources/truth/compat-pairs.tsv` (see `COMPAT-README.md`): 164 rows have a signature on both sides (the two
others are AP7311-30 and AP7335-30 without a package letter), the model equals the human class on 141, and the 23
differences are listed in the test with the reason. All 23 are pin-identical parts that the human labelled D for ratings,
gate drive or speed class; each was checked against the datasheets and the human label is right, the signature is not wrong.
