# Truth-set report

Measurement of `MPNUtils.calculateSimilarity(a, b)` against `truth-pairs.tsv`. Not a gate and not a statement about all parts: see README.md.

- false-equivalence = NOT_EQUIVALENT pairs scored >= t, out of all NOT_EQUIVALENT pairs
- recall = EQUIVALENT pairs scored >= t, out of all EQUIVALENT pairs
- the score is the one for (A, B); pairs where (B, A) differs are listed below

## Results by type

| type | rows | EQUIVALENT | NOT_EQUIVALENT | false-equiv t=0.50 | recall t=0.50 | false-equiv t=0.70 | recall t=0.70 | false-equiv t=0.75 | recall t=0.75 | false-equiv t=0.90 | recall t=0.90 |
|---|---|---|---|---|---|---|---|---|---|---|---|
| capacitor | 22 | 8 | 14 | 2/14 | 4/8 | 2/14 | 4/8 | 1/14 | 4/8 | 1/14 | 4/8 |
| diode | 30 | 8 | 22 | 16/22 | 8/8 | 16/22 | 8/8 | 16/22 | 8/8 | 14/22 | 8/8 |
| led | 7 | 0 | 7 | 0/7 | 0/0 | 0/7 | 0/0 | 0/7 | 0/0 | 0/7 | 0/0 |
| logic | 8 | 3 | 5 | 0/5 | 0/3 | 0/5 | 0/3 | 0/5 | 0/3 | 0/5 | 0/3 |
| memory | 10 | 0 | 10 | 6/10 | 0/0 | 6/10 | 0/0 | 6/10 | 0/0 | 6/10 | 0/0 |
| mosfet | 23 | 10 | 13 | 7/13 | 7/10 | 7/13 | 7/10 | 7/13 | 7/10 | 7/13 | 7/10 |
| opamp | 13 | 5 | 8 | 1/8 | 3/5 | 1/8 | 3/5 | 1/8 | 3/5 | 1/8 | 3/5 |
| resistor | 32 | 15 | 17 | 9/17 | 15/15 | 7/17 | 15/15 | 7/17 | 15/15 | 7/17 | 15/15 |
| transistor | 43 | 15 | 28 | 15/28 | 15/15 | 13/28 | 14/15 | 13/28 | 14/15 | 13/28 | 11/15 |
| voltage_regulator | 33 | 9 | 24 | 4/24 | 9/9 | 4/24 | 9/9 | 4/24 | 9/9 | 4/24 | 9/9 |
| **ALL** | 221 | 73 | 148 | 60/148 | 61/73 | 56/148 | 60/73 | 55/148 | 60/73 | 53/148 | 57/73 |

## Misclassified at t=0.75

68 of 221 pairs.

| error kind | type | A | B | label | score | line | reason (from the label source) |
|---|---|---|---|---|---|---|---|
| false equivalence | resistor | `CRCW0603562RFKEA` | `CRCW0603560RFKEA` | NOT_EQUIVALENT | 1.0000 | 7 | Vishay CRCW: resistance field 562R vs 560R |
| false equivalence | resistor | `CRCW0603562RFKEA` | `CRCW0603562RJNEA` | NOT_EQUIVALENT | 1.0000 | 10 | Vishay CRCW: tolerance F=1% vs J=5% and TCR K=100ppm vs N=200ppm |
| false equivalence | resistor | `CRCW0805562RJNEA` | `CRCW0805562RFKEA` | NOT_EQUIVALENT | 1.0000 | 12 | Vishay CRCW: tolerance J=5%/N=200ppm vs F=1%/K=100ppm |
| false equivalence | resistor | `RC0603FR-0756RL` | `RC0603JR-0756RL` | NOT_EQUIVALENT | 1.0000 | 17 | Yageo RC0603: tolerance F=1% vs J=5% |
| false equivalence | resistor | `ERJ-3EKF1002V` | `ERJ-3RBD1002V` | NOT_EQUIVALENT | 1.0000 | 23 | Panasonic: tolerance F=1% (3EK) vs D=0.5% (3R series, TCR B=50ppm) |
| false equivalence | resistor | `ERJ-3RBD1002V` | `ERJ-3RED1002V` | NOT_EQUIVALENT | 1.0000 | 24 | Panasonic ERJ3R: TCR code B=+-50ppm vs E=+-100ppm |
| false equivalence | resistor | `ERJ-3EKF1002V` | `ERJ-3GEYJ103V` | NOT_EQUIVALENT | 1.0000 | 25 | Panasonic: 3EK 1% (F) 4-digit 1002 vs 3GE 5% (J) 3-digit 103; same 10k nominal, tolerance differs (3EK doc P1 also cited: https://docs.rs-online.com/7dc0/A700000015191638.pdf) |
| false equivalence | capacitor | `C0805C104K5RACTU` | `C0805C104M5RACTU` | NOT_EQUIVALENT | 1.0000 | 33 | KEMET: tolerance K=10% vs M=20% |
| missed equivalent | capacitor | `GRM329B11H433KA01D` | `GRM329B11H433KA01J` | EQUIVALENT | 0.0000 | 38 | Murata product spec: only packaging code differs (D 180mm reel 4000 vs J 330mm reel 10000); GRM32 9 B1 1H 433 K A01 same |
| missed equivalent | capacitor | `GRM188B11H102KA01D` | `GRM188B11H102KA01J` | EQUIVALENT | 0.0000 | 39 | Murata GRM: only packaging code differs (D 180mm paper vs J/F 330mm paper) |
| missed equivalent | capacitor | `GRM188B11H102KA01D` | `GRM188B11H102KA01L` | EQUIVALENT | 0.0000 | 40 | Murata GRM: only packaging code differs (D 180mm paper vs L 180mm embossed) |
| missed equivalent | capacitor | `GRM188B11H102KA01D` | `GRM188B11H102KA01T` | EQUIVALENT | 0.0000 | 41 | Murata GRM: only packaging code differs (D paper reel vs T bulk tray) |
| false equivalence | diode | `1N4001` | `1N4004` | NOT_EQUIVALENT | 0.9857 | 64 | VRRM 50 V vs 400 V (ON Semi 1N4001/D maximum ratings) |
| false equivalence | diode | `1N4004` | `1N4007` | NOT_EQUIVALENT | 0.9857 | 65 | VRRM 400 V vs 1000 V (ON Semi 1N4001/D maximum ratings) |
| false equivalence | diode | `1N4002` | `1N4003` | NOT_EQUIVALENT | 0.9857 | 66 | VRRM 100 V vs 200 V (ON Semi 1N4001/D maximum ratings) |
| false equivalence | diode | `1N4005` | `1N4006` | NOT_EQUIVALENT | 0.9857 | 67 | VRRM 600 V vs 800 V (ON Semi 1N4001/D maximum ratings) |
| false equivalence | diode | `1N4001` | `1N4007` | NOT_EQUIVALENT | 0.9857 | 68 | VRRM 50 V vs 1000 V (ON Semi 1N4001/D maximum ratings) |
| false equivalence | diode | `1N5817` | `1N5819` | NOT_EQUIVALENT | 1.0000 | 69 | VRRM 20 V vs 40 V |
| false equivalence | diode | `1N5818` | `1N5819` | NOT_EQUIVALENT | 1.0000 | 70 | VRRM 30 V vs 40 V |
| false equivalence | diode | `SS14` | `SS12` | NOT_EQUIVALENT | 1.0000 | 71 | VRRM 40 V vs 20 V (SS12-S100 table) |
| false equivalence | diode | `SS14` | `SS16` | NOT_EQUIVALENT | 1.0000 | 72 | VRRM 40 V vs 60 V (SS12-S100 table) |
| false equivalence | diode | `SS13` | `SS14` | NOT_EQUIVALENT | 1.0000 | 73 | VRRM 30 V vs 40 V (SS12-S100 table) |
| false equivalence | diode | `SS15` | `SS14` | NOT_EQUIVALENT | 1.0000 | 74 | VRRM 50 V vs 40 V (SS12-S100 table) |
| false equivalence | diode | `SS18` | `SS19` | NOT_EQUIVALENT | 1.0000 | 75 | VRRM 80 V vs 90 V (SS12-S100 table) |
| false equivalence | diode | `BAT54` | `BAT54A` | NOT_EQUIVALENT | 1.0000 | 76 | SOT-23 configuration differs: single diode vs common anode (Diotec pin table; marking L4/L42/L43/L44) |
| false equivalence | diode | `BAT54A` | `BAT54C` | NOT_EQUIVALENT | 0.8596 | 77 | SOT-23 configuration differs: common anode vs common cathode (Diotec pin table; marking L4/L42/L43/L44) |
| false equivalence | diode | `BAT54C` | `BAT54S` | NOT_EQUIVALENT | 1.0000 | 78 | SOT-23 configuration differs: common cathode vs series connection (Diotec pin table; marking L4/L42/L43/L44) |
| false equivalence | diode | `BAT54` | `BAT54S` | NOT_EQUIVALENT | 0.8032 | 79 | SOT-23 configuration differs: single diode vs series dual (Diotec pin table; marking L4/L42/L43/L44) |
| false equivalence | voltage_regulator | `MC7805CTG` | `MC7805BTG` | NOT_EQUIVALENT | 1.0000 | 101 | both 5.0 V TO-220 but C is 0-125 C vs B -40..125 C (different tolerance/temp class) |
| false equivalence | voltage_regulator | `MC7805CTG` | `MC7805CD2TG` | NOT_EQUIVALENT | 1.0000 | 102 | same 5.0 V C grade but TO-220 vs D2PAK package |
| false equivalence | voltage_regulator | `MC7905CTG` | `MC7905BTG` | NOT_EQUIVALENT | 1.0000 | 109 | both -5 V TO-220; 0-125 C vs -40..125 C temperature range |
| false equivalence | voltage_regulator | `LM317TG` | `LM317BTG` | NOT_EQUIVALENT | 1.0000 | 110 | both TO-220; 0-125 C vs -40..125 C |
| missed equivalent | transistor | `2N3904BU` | `2N3904TA` | EQUIVALENT | 0.5731 | 131 | same die/rating, bulk vs fan-fold packaging per ordering table |
| false equivalence | transistor | `BC547` | `BC548` | NOT_EQUIVALENT | 0.9000 | 138 | Vceo 45 V vs 30 V per max ratings table |
| false equivalence | transistor | `BC546` | `BC548` | NOT_EQUIVALENT | 1.0000 | 139 | Vceo 65 V vs 30 V per max ratings table |
| false equivalence | transistor | `BC547A` | `BC547B` | NOT_EQUIVALENT | 0.9000 | 140 | hFE group A 110-220 vs group B 200-450 at Ic 2 mA |
| false equivalence | transistor | `BC547B` | `BC547C` | NOT_EQUIVALENT | 1.0000 | 141 | hFE group B 200-450 vs group C 420-800 |
| false equivalence | transistor | `BC557` | `BC558` | NOT_EQUIVALENT | 0.9000 | 149 | Vceo -45 V vs -30 V per max ratings |
| false equivalence | transistor | `BC847` | `BC857` | NOT_EQUIVALENT | 1.0000 | 152 | Table 1 lists BC857 as PNP complement of NPN BC847 |
| false equivalence | transistor | `BC847A` | `BC857A` | NOT_EQUIVALENT | 1.0000 | 153 | Table 1: BC857A is PNP complement of NPN BC847A |
| false equivalence | transistor | `BC847` | `BC847W` | NOT_EQUIVALENT | 1.0000 | 154 | package SOT23 vs SOT323 per Table 1 |
| false equivalence | transistor | `BC847A` | `BC847AM` | NOT_EQUIVALENT | 1.0000 | 155 | package SOT23 vs SOT883 per Table 1 |
| false equivalence | transistor | `BC847A` | `BC847B` | NOT_EQUIVALENT | 1.0000 | 156 | hFE group A 110-220 vs B 200-450 |
| false equivalence | transistor | `BC847B` | `BC847C` | NOT_EQUIVALENT | 1.0000 | 157 | hFE group B 200-450 vs C 420-800 |
| false equivalence | transistor | `2N2219A` | `2N2222A` | NOT_EQUIVALENT | 0.9799 | 167 | same family datasheet: 2N2219A TO-39 vs 2N2222A TO-18 package |
| false equivalence | transistor | `2N2905A` | `2N2907A` | NOT_EQUIVALENT | 0.9799 | 168 | 2N2905A TO-39 vs 2N2907A TO-18 package |
| false equivalence | mosfet | `IRF510` | `IRF520` | NOT_EQUIVALENT | 0.9836 | 169 | both 100 V N-ch TO-220AB; Rds(on) 0.54 vs 0.27 ohm (IRF510 doc 91015) |
| false equivalence | mosfet | `IRF520` | `IRF530` | NOT_EQUIVALENT | 0.9836 | 170 | Rds(on) 0.27 vs 0.16 ohm, both 100 V TO-220AB (IRF520 doc 91017) |
| false equivalence | mosfet | `IRF530` | `IRF540` | NOT_EQUIVALENT | 0.9836 | 171 | Rds(on) 0.16 vs 0.077 ohm, Qg 26 vs 72 nC (IRF530 doc 91019) |
| false equivalence | mosfet | `IRF510` | `IRF540` | NOT_EQUIVALENT | 0.9836 | 172 | Rds(on) 0.54 vs 0.077 ohm (IRF510 doc 91015) |
| missed equivalent | mosfet | `IRF530PbF` | `SiHF530-GE3` | EQUIVALENT | 0.0000 | 177 | Vishay ordering table lists both as lead-free versions of IRF530/SiHF530 |
| false equivalence | mosfet | `IRF540` | `IRF540N` | NOT_EQUIVALENT | 0.9836 | 182 | Vishay IRF540 0.077 ohm vs Infineon IRF540N 44 mohm 33 A |
| false equivalence | mosfet | `2N7000` | `2N7002` | NOT_EQUIVALENT | 1.0000 | 184 | TO-92 ID 200 mA vs SOT-23 ID 115 mA |
| false equivalence | mosfet | `2N7002` | `2N7002K` | NOT_EQUIVALENT | 1.0000 | 187 | 2N7002K: 380 mA 1.6 ohm (2n7002k-d) vs 2N7002 115 mA 7.5 ohm (nds7002a-d) |
| missed equivalent | mosfet | `BS170` | `BS170-D26Z` | EQUIVALENT | 0.2000 | 190 | ordering table: same TO-92 device, bulk vs tape and reel |
| missed equivalent | mosfet | `BS170-D74Z` | `BS170-D75Z` | EQUIVALENT | 0.3600 | 191 | ordering table: both TO-92 ammo forming |
| false equivalence | memory | `24LC256` | `24FC256` | NOT_EQUIVALENT | 0.9259 | 193 | Device selection table: 24LC256 400 kHz, 24FC256 1 MHz (VCC 1.8-5.5V) |
| false equivalence | memory | `24LC256` | `24LC512` | NOT_EQUIVALENT | 0.9335 | 195 | 256 Kbit (32K x 8) per 21203M vs 512 Kbit (64K x 8) per 24XX512 datasheet |
| false equivalence | memory | `24LC512` | `24FC512` | NOT_EQUIVALENT | 0.9259 | 198 | Device selection table: 24LC512 400 kHz vs 24FC512 1 MHz |
| false equivalence | memory | `W25Q32JV` | `W25Q64JV` | NOT_EQUIVALENT | 0.9335 | 199 | W25Q32JV is 32M-bit/4M-byte; W25Q64JV datasheet (pjrc copy) states 64M-bit |
| false equivalence | memory | `W25Q32JVSSIQ` | `W25Q32JVSSJQ` | NOT_EQUIVALENT | 0.9494 | 200 | Ordering info: I = -40..+85C, J = Industrial Plus -40..+105C |
| false equivalence | memory | `AT24C32D` | `AT24C64D` | NOT_EQUIVALENT | 0.9335 | 201 | Combined datasheet: density code 32 = 32 Kbit vs 64 = 64 Kbit |
| false equivalence | opamp | `LM358` | `NE5532` | NOT_EQUIVALENT | 1.0000 | 206 | NE5532 unity-gain BW 12 MHz typ; LM358 datasheet GBW 0.7 MHz (non-B) |
| missed equivalent | opamp | `TL071CP` | `TL071CPE4` | EQUIVALENT | 0.0000 | 212 | TI orderable table: both PDIP(P) 8 tube 0 to 70C; E4 suffix variant |
| missed equivalent | opamp | `LM2904P` | `LM2904PE4` | EQUIVALENT | 0.0000 | 214 | TI orderable table: both PDIP(P) 8 tube -40 to 125C; E4 suffix variant |
| missed equivalent | logic | `SN74HC00DR` | `SN74HC00DRG4` | EQUIVALENT | 0.0000 | 220 | TI orderable table: both SOIC(D) 14 T&R 2500, -40 to 85C; G4 suffix variant |
| missed equivalent | logic | `SN74HC00N` | `SN74HC00NE4` | EQUIVALENT | 0.0000 | 221 | TI orderable table: both PDIP(N) 14 tube 25; E4 suffix variant |
| missed equivalent | logic | `MC74HC00ADG` | `MC74HC00ADR2G` | EQUIVALENT | 0.0000 | 222 | onsemi ordering table: both SOIC-14 NB HC00A; rail (55) vs tape and reel (2500) |

## Asymmetric scores (score(A,B) != score(B,A))

20/221 pairs.

| type | A | B | label | score(A,B) | score(B,A) |
|---|---|---|---|---|---|
| capacitor | `C0805C104K5RACTU` | `C0805C104K3RACTU` | NOT_EQUIVALENT | 0.0000 | 0.9857 |
| diode | `1N4001` | `1N4004` | NOT_EQUIVALENT | 0.9857 | 0.7135 |
| diode | `1N4004` | `1N4007` | NOT_EQUIVALENT | 0.9857 | 0.7135 |
| diode | `1N4002` | `1N4003` | NOT_EQUIVALENT | 0.9857 | 0.7135 |
| diode | `1N4005` | `1N4006` | NOT_EQUIVALENT | 0.9857 | 0.7135 |
| diode | `1N4001` | `1N4007` | NOT_EQUIVALENT | 0.9857 | 0.7135 |
| transistor | `2N3904` | `2N3904BU` | EQUIVALENT | 0.8453 | 0.5731 |
| transistor | `2N3904BU` | `2N3904TA` | EQUIVALENT | 0.5731 | 0.8453 |
| transistor | `2N3906` | `2N3906RL1` | EQUIVALENT | 0.8453 | 0.5731 |
| transistor | `2N3906G` | `2N3906RLRMG` | EQUIVALENT | 0.8453 | 0.5731 |
| transistor | `2N2219A` | `2N2222A` | NOT_EQUIVALENT | 0.9799 | 0.5984 |
| transistor | `2N2905A` | `2N2907A` | NOT_EQUIVALENT | 0.9799 | 0.5984 |
| mosfet | `IRF510` | `IRF520` | NOT_EQUIVALENT | 0.9836 | 0.0000 |
| mosfet | `IRF520` | `IRF530` | NOT_EQUIVALENT | 0.9836 | 0.0000 |
| mosfet | `IRF530` | `IRF540` | NOT_EQUIVALENT | 0.9836 | 0.0000 |
| mosfet | `IRF510` | `IRF540` | NOT_EQUIVALENT | 0.9836 | 0.0000 |
| mosfet | `IRF540` | `IRF540N` | NOT_EQUIVALENT | 0.9836 | 0.0000 |
| memory | `24LC256` | `24LC512` | NOT_EQUIVALENT | 0.9335 | 0.6329 |
| memory | `W25Q32JV` | `W25Q64JV` | NOT_EQUIVALENT | 0.9335 | 0.6329 |
| memory | `AT24C32D` | `AT24C64D` | NOT_EQUIVALENT | 0.9335 | 0.6329 |

## Exceptions thrown by the library

None.
