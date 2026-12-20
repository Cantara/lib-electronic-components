# Equivalent Group Identification

Use this skill when you want to know why two part numbers score as the same or as replacements, or when someone asks to add an "equivalent group" such as 2N2222 = PN2222 or LM358 = MC1458.

## There are no equivalent-group tables any more

Until 26.12.0 the transistor, diode, MOSFET and memory calculators held hard-coded `EQUIVALENT_GROUPS` sets, and `OpAmpCharacteristics` held a
table of "equivalent families" (LM358, MC1458, TL072, ...). They are gone (26.12.20; see `CHANGELOG.md`, "Behaviour changes"). They said parts were
interchangeable although the datasheets differ (input stage, supply range, gain-bandwidth, grade). `PrefixRegistry` (prefix groups such as IRF/STF/FQP)
is not read by any calculator, and the proposed `EquivalentPartRegistry` was never built. **Do not add a group, a prefix pair or an equivalence boost.**

## How equivalence is decided now

Two part numbers score as replacements only through documents:

1. **Same text, or same after a documented packaging suffix** is 1.0 (`GatedSpecScore.sameText`, `PackagingSuffix.base`). A suffix is dropped only when `PackagingSuffix`
   or `PackagingRules` lists it for that device family, with the ordering document that lists it (TI orderable codes are in `ti-orderable-packaging.tsv`). Example:
   `SN74HC00DR` and `MC74HC00ADR2G` are 1.0 because the two vendors' tables say the suffixes are reel and finish codes; `LM317` and `LM317K` are 0.0 because `K` is a package.
2. **Same decoded device**: a decoder can map several vendors' part numbers to one device. The voltage regulator decoder puts onsemi MC78xx, ST L78xx and TI LM78xx/LM340 in series
   `78xx`, and the 800 mA 1117 families (TI LM1117, AMS1117, ST LD1117) in series `1117`, because the vendors' documents say they share output voltage, pinout and package names.
   Anything else is its own series, so `LM2940` (1 A) against `LM1117` (800 mA) is held below the minimum.
3. **Different devices** score through their documented ratings: polarity, voltage, current, channel, capacity, package (`GatedSpecScore`). Critical mismatch 0.0; HIGH mismatch or
   "not a drop-in" held at 0.74; directional specs accept a tighter or higher replacement only in the stated direction.
4. **Nothing documented**: `UndecodedPartScore` (capped at 0.4) or 0.0.

Examples measured on 26.12.21-SNAPSHOT: `LM358` to `MC1458` 0.0, `LM7805` to `LM7812` 0.0, `74HC00` to `74LS00` 0.74, `BD135` to `BD139` 0.986 and `BD139` to `BD135` 0.0
(a one-way-valid replacement; the truth labels are symmetric, so it counts as a false equivalence in the truth report).

## When someone asks for a new equivalence

1. Find the document that states it (a datasheet with both order codes, or a manufacturer pin-compatible statement). A cross-reference tool is weaker evidence (it states "similar"
   with flags, not ratings): say so in the truth row.
2. Put the facts in the decoder tables with the URL beside each (ratings, series, package), not the conclusion. The calculator derives "replacement" from the facts.
3. Add truth rows (`dev-<type>.tsv` and `heldout-<type>.tsv`, split by source document) for the equivalent pair and for look-alike negatives (same prefix, other voltage or polarity).
4. Regenerate the golden master and truth baseline and explain every changed row (root `CLAUDE.md`, "Adding or extending a family").
5. If no document can be read, leave the pair unscored (0.0). Never "everyone knows".

## Packaging and grade are not equivalence

- A packaging suffix that changes nothing about the device (tape and reel, lead-free finish) is dropped through `PackagingSuffix`; one that changes package, grade, voltage or tolerance is kept.
- Package: `1N4148` (leaded) and `1N4148W` (SMD) are different packages; a package difference holds the score below the minimum, it does not make 0.0.
- Voltage class: `1N4001` (50 V) and `1N4007` (1000 V) are different ratings; the replacement direction decides.

## Testing

- Pairs that must stay apart go in the calculator's `*HostilePairTest` (same prefix, other device).
- Equivalences need a truth row with a source URL; a unit test alone is not evidence.
- `GoldenMasterTest` shows every changed score for the committed pairs.

## See Also

- `/similarity` - how scores are produced (gated scoring, directional)
- `/similarity-transistor`, `/similarity-diode`, `/similarity-mosfet`, `/similarity-memory` - per-family details
- `VoltageRegulatorPartNumberDecoder.java` - the `series` field
- `PackagingSuffix.java`, `PackagingRules.java` - documented packaging codes
- `src/test/resources/truth/README.md` - label rules
