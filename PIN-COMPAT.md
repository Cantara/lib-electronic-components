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
| D | Same domain but another device function (NAND2 vs AND2, positive vs negative regulator), or another footprint and another set of pin functions (EN or BYP added or lost). Needs a design review. |
| UNKNOWN | Either part has no signature, or the parts are in another domain. Nothing is said. |

## Where the data comes from

`PinSignatures` holds one rule per family and package: a part-number pattern, the footprint, the pin-to-function map and the
URL of the manufacturer's document the pin table or figure was read from. A part that matches no rule has no signature and
the answer is `UNKNOWN`; there is no guessing. Covered today: Diodes AP7311/7313/7315/7333/7335/7343/7365/7370/7381/2112/2204/2210,
TI TLV702/TLV733P/LM1117/LM317/L78/L79 (TO-220, DPAK, D2PAK), LD1117 (ST), MCP1700, MIC5205, op-amps MCP6001 (U, R),
LMV321/358, TLV271, TL071H, TL072/074, LM358/2904, LM324/2902, NE5532, TI SN74HC00/02/04/08/14/32/74/86/138/595
(D, PW, N, NS), and 2N3904, BC337, 2N7000, 2N7002, BSS138.

Limits:

- Footprint identity is by outline name (the 5-pin SOT-23 that Diodes calls SOT25 and TI calls DBV is `SOT-23-5`); land
  patterns are not overlaid.
- Ratings (current, input voltage) and fixed-versus-adjustable are not modelled except through the pin functions, so an A means
  pin-compatible, not electrically equivalent. Rows 35, 38 and 60 to 63 of `compat-pairs.tsv` show it.
- Datasheet figures without pin numbers (Diodes SOT-23 diode and transistor figures, MOSFET top-view figures, IRF TO-220 figures)
  are not modelled. ST L78 and L79 draw the lead order without numbers: the keys there are lead positions from the bottom of
  the drawing, as in the numbered ST LD1117 figure in the same orientation.
- Not covered by a signature: AP7335 and AP7311 codes without a package letter that has two packages, the BAT54/BAS40/BAV
  diodes, MMBT SOT-23 transistors, DMG2301L, DMN3404L, AO3400A and the IRF/IRL TO-220 MOSFETs.

## Test

`PinSignatureTest` checks every family against the pin table it cites. `PinCompatibilityTest` classifies all 166 rows of
`src/test/resources/truth/compat-pairs.tsv` (see `COMPAT-README.md`): 136 rows have a signature on both sides, the model
equals the human class on 122, and the 14 differences are listed in the test with the reason (13 are pin-identical parts
the human labelled D for ratings or function, one is an adjustable-versus-fixed regulator).
