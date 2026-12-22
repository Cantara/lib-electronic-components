# Truth-set report

Measurement of `MPNUtils.calculateSimilarity(a, b)` against `truth-pairs.tsv`. Not a gate and not a statement about all parts: see README.md.

- false-equivalence = NOT_EQUIVALENT pairs scored >= t, out of all NOT_EQUIVALENT pairs
- recall = EQUIVALENT pairs scored >= t, out of all EQUIVALENT pairs
- the score is the one for (A, B); pairs where (B, A) differs are listed below

## Results by type

| type | rows | EQUIVALENT | NOT_EQUIVALENT | false-equiv t=0.50 | recall t=0.50 | false-equiv t=0.70 | recall t=0.70 | false-equiv t=0.75 | recall t=0.75 | false-equiv t=0.90 | recall t=0.90 |
|---|---|---|---|---|---|---|---|---|---|---|---|
| capacitor | 215 | 70 | 145 | 57/145 | 54/70 | 57/145 | 54/70 | 20/145 | 54/70 | 20/145 | 54/70 |
| connector | 38 | 1 | 37 | 10/37 | 1/1 | 10/37 | 1/1 | 0/37 | 1/1 | 0/37 | 1/1 |
| diode | 211 | 49 | 162 | 51/162 | 43/49 | 51/162 | 43/49 | 45/162 | 43/49 | 36/162 | 43/49 |
| easy-cross-type | 440 | 0 | 440 | 0/440 | 0/0 | 0/440 | 0/0 | 0/440 | 0/0 | 0/440 | 0/0 |
| led | 315 | 47 | 268 | 47/268 | 42/47 | 46/268 | 42/47 | 7/268 | 33/47 | 7/268 | 33/47 |
| logic | 276 | 112 | 164 | 125/164 | 102/112 | 125/164 | 102/112 | 0/164 | 96/112 | 0/164 | 96/112 |
| memory | 198 | 47 | 151 | 57/151 | 38/47 | 57/151 | 38/47 | 43/151 | 38/47 | 43/151 | 38/47 |
| mosfet | 213 | 42 | 171 | 5/171 | 38/42 | 5/171 | 38/42 | 5/171 | 38/42 | 5/171 | 38/42 |
| opamp | 354 | 148 | 206 | 54/206 | 71/148 | 40/206 | 71/148 | 0/206 | 71/148 | 0/206 | 71/148 |
| resistor | 299 | 93 | 206 | 38/206 | 56/93 | 38/206 | 56/93 | 13/206 | 56/93 | 13/206 | 56/93 |
| sensor | 45 | 16 | 29 | 13/29 | 16/16 | 13/29 | 16/16 | 0/29 | 16/16 | 0/29 | 16/16 |
| transistor | 299 | 82 | 217 | 58/217 | 67/82 | 58/217 | 67/82 | 26/217 | 67/82 | 26/217 | 67/82 |
| voltage_regulator | 335 | 92 | 243 | 55/243 | 76/92 | 55/243 | 76/92 | 0/243 | 76/92 | 0/243 | 76/92 |
| xvendor-diode | 55 | 41 | 14 | 0/14 | 5/41 | 0/14 | 5/41 | 0/14 | 5/41 | 0/14 | 5/41 |
| xvendor-logic | 53 | 46 | 7 | 5/7 | 42/46 | 5/7 | 42/46 | 0/7 | 15/46 | 0/7 | 15/46 |
| xvendor-mosfet | 1 | 1 | 0 | 0/0 | 0/1 | 0/0 | 0/1 | 0/0 | 0/1 | 0/0 | 0/1 |
| xvendor-opamp | 69 | 40 | 29 | 10/29 | 4/40 | 8/29 | 4/40 | 0/29 | 0/40 | 0/29 | 0/40 |
| xvendor-transistor | 34 | 23 | 11 | 1/11 | 3/23 | 1/11 | 3/23 | 1/11 | 3/23 | 1/11 | 3/23 |
| xvendor-voltage_regulator | 42 | 28 | 14 | 1/14 | 2/28 | 1/14 | 2/28 | 0/14 | 2/28 | 0/14 | 2/28 |
| **ALL** | 3492 | 978 | 2514 | 587/2514 | 660/978 | 570/2514 | 660/978 | 160/2514 | 614/978 | 151/2514 | 614/978 |
| **ALL excluding easy-* and xvendor-*** | 2798 | 799 | 1999 | 570/1999 | 604/799 | 555/1999 | 604/799 | 159/1999 | 589/799 | 150/1999 | 589/799 |

## Misclassified at t=0.75

524 of 3492 pairs.

| error kind | type | A | B | label | score | line | reason (from the label source) |
|---|---|---|---|---|---|---|---|
| false equivalence | capacitor | `C0805C102J5GACTU` | `C0805C102J1GACTU` | NOT_EQUIVALENT | 0.9874 | 21 | KEMET C0G: voltage code 5=50V vs 1=100V |
| false equivalence | capacitor | `C0603C101J5GACTU` | `C0603C101G5GACTU` | NOT_EQUIVALENT | 0.9975 | 22 | KEMET C0G: tolerance J=5% vs G=2% |
| false equivalence | capacitor | `C0603C102J5GACTU` | `C0603C102J2GACTU` | NOT_EQUIVALENT | 0.9874 | 28 | KEMET C0G: voltage code 5=50V vs 2=200V |
| false equivalence | capacitor | `C0805C104K8PACTU` | `C0805C104K4PACTU` | NOT_EQUIVALENT | 0.9874 | 46 | KEMET X5R: voltage code 8=10V vs 4=16V |
| false equivalence | capacitor | `C0805C104K8PACTU` | `C0805C104K3PACTU` | NOT_EQUIVALENT | 0.9874 | 48 | KEMET X5R: voltage code 8=10V vs 3=25V |
| false equivalence | capacitor | `C0805C104K6PACTU` | `C0805C104K5PACTU` | NOT_EQUIVALENT | 0.9874 | 50 | KEMET X5R: voltage code 6=35V vs 5=50V |
| false equivalence | capacitor | `C1206C107M9PACTU` | `C1206C107M8PACTU` | NOT_EQUIVALENT | 0.9874 | 52 | KEMET X5R: voltage code 9=6.3V vs 8=10V (100uF) |
| false equivalence | capacitor | `C0603C104K7PACTU` | `C0603C104K1PACTU` | NOT_EQUIVALENT | 0.9874 | 54 | KEMET X5R: voltage code 7=4V vs 1=100V |
| false equivalence | capacitor | `T491A475K010AT` | `T491A475K016AT` | NOT_EQUIVALENT | 0.9874 | 62 | KEMET T491: rated voltage 010=10V vs 016=16V |
| false equivalence | capacitor | `T491D226K025AT` | `T491D226K035AT` | NOT_EQUIVALENT | 0.9874 | 66 | KEMET T491: rated voltage 025=25V vs 035=35V |
| false equivalence | capacitor | `T491D106K020AT` | `T491D106K025AT` | NOT_EQUIVALENT | 0.9874 | 67 | KEMET T491: rated voltage 020=20V vs 025=25V |
| false equivalence | capacitor | `T491A226K006AT` | `T491A226K010AT` | NOT_EQUIVALENT | 0.9874 | 69 | KEMET T491: rated voltage 006=6.3V vs 010=10V |
| false equivalence | capacitor | `08055C103MAT2A` | `08055C103KAT2A` | NOT_EQUIVALENT | 0.9975 | 90 | AVX X7R: tolerance M=20% vs K=10% |
| false equivalence | capacitor | `08055C103KAT2A` | `08055C103JAT2A` | NOT_EQUIVALENT | 0.9975 | 91 | AVX X7R: tolerance K=10% vs J=5% |
| false equivalence | capacitor | `08055C103MAT2A` | `08051C103MAT2A` | NOT_EQUIVALENT | 0.9874 | 93 | AVX X7R: voltage code 5=50V vs 1=100V |
| false equivalence | capacitor | `08055C103MAT2A` | `08057C103MAT2A` | NOT_EQUIVALENT | 0.9874 | 98 | AVX X7R: voltage code 5=50V vs 7=500V |
| missed equivalent | capacitor | `08053G104ZAT2A` | `08053G104ZAT4A` | EQUIVALENT | 0.3714 | 99 | AVX Y5V ordering: only packaging digit differs (2 = 7in reel vs 4 = 13in reel); same size, voltage, dielectric, capacitance, tolerance |
| missed equivalent | capacitor | `06033G104ZAT2A` | `06033G104ZAT4A` | EQUIVALENT | 0.0000 | 100 | AVX Y5V ordering: only packaging digit differs (2 = 7in reel vs 4 = 13in reel); same size, voltage, dielectric, capacitance, tolerance |
| missed equivalent | capacitor | `08055G104ZAT2A` | `08055G104ZAT4A` | EQUIVALENT | 0.3714 | 101 | AVX Y5V ordering: only packaging digit differs (2 = 7in reel vs 4 = 13in reel); same size, voltage, dielectric, capacitance, tolerance |
| missed equivalent | capacitor | `12063G105ZAT2A` | `12063G105ZAT4A` | EQUIVALENT | 0.3714 | 102 | AVX Y5V ordering: only packaging digit differs (2 = 7in reel vs 4 = 13in reel); same size, voltage, dielectric, capacitance, tolerance |
| missed equivalent | capacitor | `TPMD337M004R0025` | `TPMD337M004S0025` | EQUIVALENT | 0.3750 | 109 | AVX TPM ordering: only packaging code differs (R = pure tin 7in reel vs S = 13in reel); same case, capacitance, voltage, ESR |
| missed equivalent | capacitor | `TPME687M004R0018` | `TPME687M004S0018` | EQUIVALENT | 0.3750 | 110 | AVX TPM ordering: only packaging code differs (R = pure tin 7in reel vs S = 13in reel); same case, capacitance, voltage, ESR |
| missed equivalent | capacitor | `TPME158M002R0015` | `TPME158M002S0015` | EQUIVALENT | 0.3750 | 111 | AVX TPM ordering: only packaging code differs (R = pure tin 7in reel vs S = 13in reel); same case, capacitance, voltage, ESR |
| missed equivalent | capacitor | `TPMD477M004R0035` | `TPMD477M004S0035` | EQUIVALENT | 0.3750 | 112 | AVX TPM ordering: only packaging code differs (R = pure tin 7in reel vs S = 13in reel); same case, capacitance, voltage, ESR |
| missed equivalent | capacitor | `TRJA106K006RRJ` | `TRJA106K006SRJ` | EQUIVALENT | 0.3714 | 120 | AVX TRJ ordering: only packaging code differs (R = pure tin 7in reel vs S = 13in reel); same case, capacitance, tolerance, voltage, standard suffix |
| missed equivalent | capacitor | `TRJB226K006RRJ` | `TRJB226K006SRJ` | EQUIVALENT | 0.3714 | 121 | AVX TRJ ordering: only packaging code differs (R = pure tin 7in reel vs S = 13in reel); same case, capacitance, tolerance, voltage, standard suffix |
| missed equivalent | capacitor | `TRJC336K004RRJ` | `TRJC336K004SRJ` | EQUIVALENT | 0.3714 | 122 | AVX TRJ ordering: only packaging code differs (R = pure tin 7in reel vs S = 13in reel); same case, capacitance, tolerance, voltage, standard suffix |
| missed equivalent | capacitor | `TRJA156K006RRJ` | `TRJA156K006SRJ` | EQUIVALENT | 0.3714 | 123 | AVX TRJ ordering: only packaging code differs (R = pure tin 7in reel vs S = 13in reel); same case, capacitance, tolerance, voltage, standard suffix |
| missed equivalent | capacitor | `TLJK476M004R1500` | `TLJK476M004S1500` | EQUIVALENT | 0.0000 | 130 | AVX TLJ ordering: only packaging code differs (R = pure tin 7in reel vs S = 13in reel); same case, capacitance, voltage, ESR |
| missed equivalent | capacitor | `TLJP476M004R3000` | `TLJP476M004S3000` | EQUIVALENT | 0.0000 | 131 | AVX TLJ ordering: only packaging code differs (R = pure tin 7in reel vs S = 13in reel); same case, capacitance, voltage, ESR |
| missed equivalent | capacitor | `TLJA107M004R0500` | `TLJA107M004S0500` | EQUIVALENT | 0.0000 | 132 | AVX TLJ ordering: only packaging code differs (R = pure tin 7in reel vs S = 13in reel); same case, capacitance, voltage, ESR |
| missed equivalent | capacitor | `TLJR686M004R2900` | `TLJR686M004S2900` | EQUIVALENT | 0.0000 | 133 | AVX TLJ ordering: only packaging code differs (R = pure tin 7in reel vs S = 13in reel); same case, capacitance, voltage, ESR |
| false equivalence | capacitor | `UHE1C102MHD6` | `UHE1E102MHD6` | NOT_EQUIVALENT | 0.9874 | 144 | Nichicon UHE: rated voltage code 1C=16V vs 1E=25V |
| false equivalence | capacitor | `UHE0J102MPD` | `UHE1A102MPD` | NOT_EQUIVALENT | 0.9874 | 148 | Nichicon UHE: rated voltage code 0J=6.3V vs 1A=10V |
| false equivalence | capacitor | `UHE1C471MPD6` | `UHE1E471MPD6` | NOT_EQUIVALENT | 0.9874 | 151 | Nichicon UHE: rated voltage code 1C=16V vs 1E=25V |
| false equivalence | diode | `1N4001` | `1N4002` | NOT_EQUIVALENT | 0.9857 | 3 | VRRM 50 V vs 100 V (Vishay 1N4001 maximum ratings) |
| false equivalence | diode | `1N4003` | `1N4004` | NOT_EQUIVALENT | 0.9857 | 4 | VRRM 200 V vs 400 V (Vishay 1N4001 maximum ratings) |
| false equivalence | diode | `1N4004` | `1N4005` | NOT_EQUIVALENT | 0.9857 | 5 | VRRM 400 V vs 600 V (Vishay 1N4001 maximum ratings) |
| false equivalence | diode | `1N4002` | `1N4005` | NOT_EQUIVALENT | 0.9857 | 6 | VRRM 100 V vs 600 V (Vishay 1N4001 maximum ratings) |
| false equivalence | diode | `1N4003` | `1N4005` | NOT_EQUIVALENT | 0.9857 | 7 | VRRM 200 V vs 600 V (Vishay 1N4001 maximum ratings) |
| false equivalence | diode | `1N4005` | `1N4007` | NOT_EQUIVALENT | 0.9857 | 8 | VRRM 600 V vs 1000 V (Vishay 1N4001 maximum ratings) |
| false equivalence | diode | `1N4006` | `1N4007` | NOT_EQUIVALENT | 0.9857 | 9 | VRRM 800 V vs 1000 V (Vishay 1N4001 maximum ratings) |
| false equivalence | diode | `1N4002` | `1N4004` | NOT_EQUIVALENT | 0.9857 | 10 | VRRM 100 V vs 400 V (Vishay 1N4001 maximum ratings) |
| false equivalence | diode | `1N4001` | `1N4005` | NOT_EQUIVALENT | 0.9857 | 11 | VRRM 50 V vs 600 V (Vishay 1N4001 maximum ratings) |
| false equivalence | diode | `1N4003` | `1N4007` | NOT_EQUIVALENT | 0.9857 | 12 | VRRM 200 V vs 1000 V (Vishay 1N4001 maximum ratings) |
| false equivalence | diode | `1N4004-E3/54` | `1N4007-E3/54` | NOT_EQUIVALENT | 0.9857 | 13 | VRRM 400 V vs 1000 V; same package code 54 (Vishay 1N4001 maximum ratings) |
| false equivalence | diode | `1N4004-E3/73` | `1N4005-E3/73` | NOT_EQUIVALENT | 0.9857 | 14 | VRRM 400 V vs 600 V; same package code 73 (Vishay 1N4001 maximum ratings) |
| false equivalence | diode | `1N5817` | `1N5818` | NOT_EQUIVALENT | 0.9857 | 16 | VRRM 20 V vs 30 V (Vishay 1N5817 maximum ratings) |
| false equivalence | diode | `1N5817-E3/54` | `1N5819-E3/54` | NOT_EQUIVALENT | 0.9857 | 17 | VRRM 20 V vs 40 V; same package code 54 |
| false equivalence | diode | `1N5818-E3/73` | `1N5819-E3/73` | NOT_EQUIVALENT | 0.9857 | 18 | VRRM 30 V vs 40 V; same package code 73 |
| false equivalence | diode | `P6KE10A` | `P6KE12A` | NOT_EQUIVALENT | 0.9000 | 64 | VWM 8.55 V vs 10.2 V (Vishay P6KE electrical table) |
| false equivalence | diode | `P6KE15A` | `P6KE18A` | NOT_EQUIVALENT | 0.9000 | 65 | VWM 12.8 V vs 15.3 V (Vishay P6KE electrical table) |
| false equivalence | diode | `P6KE20A` | `P6KE24A` | NOT_EQUIVALENT | 0.9000 | 66 | VWM 17.1 V vs 20.5 V (Vishay P6KE electrical table) |
| false equivalence | diode | `P6KE6.8A` | `P6KE10A` | NOT_EQUIVALENT | 0.9000 | 67 | VWM 5.8 V vs 8.55 V (Vishay P6KE electrical table) |
| false equivalence | diode | `P6KE24A` | `P6KE33A` | NOT_EQUIVALENT | 0.9000 | 68 | VWM 20.5 V vs 28.2 V (Vishay P6KE electrical table) |
| false equivalence | diode | `P6KE12A` | `P6KE12CA` | NOT_EQUIVALENT | 0.9000 | 69 | Unidirectional vs bidirectional: CA suffix = bidirectional (Vishay P6KE note) |
| false equivalence | diode | `P6KE15A` | `P6KE15CA` | NOT_EQUIVALENT | 0.9000 | 70 | Unidirectional vs bidirectional: CA suffix = bidirectional (Vishay P6KE note) |
| false equivalence | diode | `P6KE20A` | `P6KE20CA` | NOT_EQUIVALENT | 0.9000 | 71 | Unidirectional vs bidirectional: CA suffix = bidirectional (Vishay P6KE note) |
| false equivalence | diode | `BZX84C5V1LT1G` | `BZX84B5V1LT1G` | NOT_EQUIVALENT | 1.0000 | 94 | Tolerance class differs: C Vz 4.8-5.4 V vs B Vz 5.00-5.20 V (onsemi BZX84 electrical table) |
| false equivalence | diode | `BZX84C4V7LT1G` | `BZX84B4V7LT1G` | NOT_EQUIVALENT | 1.0000 | 95 | Tolerance class differs: C Vz 4.4-5.0 V vs B Vz 4.61-4.79 V (onsemi BZX84 electrical table) |
| false equivalence | diode | `BZX84C3V3LT1G` | `BZX84B3V3LT1G` | NOT_EQUIVALENT | 1.0000 | 96 | Tolerance class differs: C Vz 3.1-3.5 V vs B Vz 3.23-3.37 V (onsemi BZX84 electrical table) |
| false equivalence | diode | `BZX84C12LT1G` | `BZX84B12LT1G` | NOT_EQUIVALENT | 1.0000 | 97 | Tolerance class differs: C Vz 11.4-12.7 V vs B Vz 11.8-12.2 V (onsemi BZX84 electrical table) |
| false equivalence | diode | `B120-13-F` | `B120B-13-F` | NOT_EQUIVALENT | 1.0000 | 122 | Same 20 V 1 A part but package SMA vs SMB (Diodes Inc B120 ordering table) |
| false equivalence | diode | `B140-13-F-N` | `B140B-13-F-N` | NOT_EQUIVALENT | 1.0000 | 123 | Same 40 V 1 A part but package SMA vs SMB (Diodes Inc ordering table) |
| false equivalence | diode | `B120-13-F` | `B140-13-F` | NOT_EQUIVALENT | 1.0000 | 124 | VRRM 20 V vs 40 V (Diodes Inc B120-B160 product summary) |
| false equivalence | diode | `B130-13-F` | `B140-13-F` | NOT_EQUIVALENT | 1.0000 | 125 | VRRM 30 V vs 40 V (Diodes Inc product summary) |
| false equivalence | diode | `B140-13-F` | `B150-13-F` | NOT_EQUIVALENT | 1.0000 | 126 | VRRM 40 V vs 50 V; VF max 0.5 V vs 0.7 V (Diodes Inc product summary) |
| false equivalence | diode | `B150-13-F` | `B160-13-F` | NOT_EQUIVALENT | 1.0000 | 127 | VRRM 50 V vs 60 V (Diodes Inc product summary) |
| false equivalence | diode | `B120B-13-F` | `B140B-13-F` | NOT_EQUIVALENT | 1.0000 | 128 | VRRM 20 V vs 40 V (Diodes Inc product summary) |
| missed equivalent | led | `HLMP-4700-C0000` | `HLMP-4700-C0001` | EQUIVALENT | 0.0000 | 79 | Broadcom HLMP datasheet Part Numbering System / Mechanical Option Matrix: only the mechanical option suffix differs (00 bulk vs 01 tape-and-reel crimped leads); same Iv bins, color bin, die and T-1 package outline |
| missed equivalent | led | `HLMP-4700-C0001` | `HLMP-4700-C0002` | EQUIVALENT | 0.0000 | 81 | Broadcom HLMP datasheet Part Numbering System / Mechanical Option Matrix: only the mechanical option suffix differs (01 crimped vs 02 straight leads tape-and-reel); same Iv bins, color bin, die and T-1 package outline |
| missed equivalent | led | `HLMP-4740-A0001` | `HLMP-4740-A0002` | EQUIVALENT | 0.0000 | 83 | Broadcom HLMP datasheet Part Numbering System / Mechanical Option Matrix: only the mechanical option suffix differs (01 crimped vs 02 straight leads tape-and-reel); same Iv bins, color bin, die and T-1 package outline |
| missed equivalent | led | `HLMP-1700-B0001` | `HLMP-1700-B0002` | EQUIVALENT | 0.0000 | 85 | Broadcom HLMP datasheet Part Numbering System / Mechanical Option Matrix: only the mechanical option suffix differs (01 crimped vs 02 straight leads tape-and-reel); same Iv bins, color bin, die and T-1 package outline |
| missed equivalent | led | `HLMP-1719-A0000` | `HLMP-1719-A0001` | EQUIVALENT | 0.0000 | 86 | Broadcom HLMP datasheet Part Numbering System / Mechanical Option Matrix: only the mechanical option suffix differs (00 bulk vs 01 tape-and-reel crimped leads); same Iv bins, color bin, die and T-1 package outline |
| false equivalence | led | `HLMP-4700-C0000` | `HLMP-4700-D0000` | NOT_EQUIVALENT | 0.9918 | 97 | Broadcom HLMP datasheet: minimum Iv bin C (1.5-2.4 mcd) vs D (2.4-3.8 mcd) per Intensity Bin Limits |
| false equivalence | led | `HLMP-4740-A0000` | `HLMP-4740-AB000` | NOT_EQUIVALENT | 1.0000 | 102 | Broadcom HLMP datasheet: max Iv bin B (Iv max 3.2 mcd) vs no maximum limit |
| false equivalence | led | `VLMY1300-GS08` | `VLMY1301-GS08` | NOT_EQUIVALENT | 0.9918 | 108 | Vishay VLM1300 parts table: yellow 584.5-597 nm, Iv min 28 mcd, AlInGaP vs yellow 584.5-597 nm, Iv min 71 mcd, AlInGaP |
| false equivalence | led | `C503B-RAS-CY0B0AA2` | `C503B-RAS-CY0Z0AA2` | NOT_EQUIVALENT | 1.0000 | 149 | Cree C503B order code table: same color/angle/package but Iv range 5860-23500 mcd vs 5860-12000 mcd |
| false equivalence | led | `C503B-RBS-CW0Z0AA2` | `C503B-RBS-CW0X0AA2` | NOT_EQUIVALENT | 1.0000 | 153 | Cree C503B order code table: same color/angle/package but Iv range 3000-12000 mcd vs 3000-5860 mcd |
| false equivalence | led | `C503B-RBN-CW0Z0AA1` | `C503B-RBN-CW0X0AA1` | NOT_EQUIVALENT | 1.0000 | 154 | Cree C503B order code table: same color/angle/package but Iv range 3000-12000 mcd vs 3000-5860 mcd |
| false equivalence | led | `C503B-RBS-CW0Z0AA1` | `C503B-RBS-CX0Y0AA1` | NOT_EQUIVALENT | 0.9918 | 166 | Cree C503B red order code table: same 23 degree viewing angle and package; Iv range 3000-12000 mcd vs 4180-8200 mcd (a different selection; replacing CW0Z by the narrower CX0Y is acceptable one way, the labels are symmetric) |
| missed equivalent | led | `XPEBWT-P1-0000-008Z7` | `XPEBWT-P1-0000-008E7` | EQUIVALENT | 0.7400 | 224 | Cree XP-E2 order code table: spec-derived (Cree does not state the pair interchangeable): both rows list 3000 K and minimum flux 73.9 lm, same series and spec letters; only the chromaticity kit differs (Z7 vs E7) |
| missed equivalent | led | `XPEBWT-L1-0000-00C50` | `XPEBWT-L1-0000-00C51` | EQUIVALENT | 0.7400 | 234 | Cree XP-E2 order code table: spec-derived (Cree does not state the pair interchangeable): both rows list 6200 K and minimum flux 100 lm, same series and spec letters; only the chromaticity kit differs (50 vs 51) |
| missed equivalent | led | `XPEBWT-L1-0000-00FE5` | `XPEBWT-L1-0000-00FZ5` | EQUIVALENT | 0.7400 | 235 | Cree XP-E2 order code table: spec-derived (Cree does not state the pair interchangeable): both rows list 4000 K and minimum flux 122 lm, same series and spec letters; only the chromaticity kit differs (E5 vs Z5) |
| missed equivalent | led | `XPEBWT-P1-0000-006Z8` | `XPEBWT-P1-0000-006E8` | EQUIVALENT | 0.7400 | 236 | Cree XP-E2 order code table: spec-derived (Cree does not state the pair interchangeable): both rows list 2700 K and minimum flux 62 lm, same series and spec letters; only the chromaticity kit differs (Z8 vs E8) |
| missed equivalent | led | `XPGDWT-B1-0000-00K8E` | `XPGDWT-B1-0000-00KE8` | EQUIVALENT | 0.7400 | 241 | Cree XP-G3 order code table: spec-derived (Cree does not state the pair interchangeable): both rows list 2700 K and minimum flux 156 lm, same series and spec letters; only the chromaticity kit differs (8E vs E8) |
| missed equivalent | led | `XPGDWT-BS-0000-00NDV` | `XPGDWT-BS-0000-00N50` | EQUIVALENT | 0.7400 | 247 | Cree XP-G3 order code table: spec-derived (Cree does not state the pair interchangeable): both rows list 6000 K and minimum flux 180 lm, same series and spec letters; only the chromaticity kit differs (DV vs 50) |
| missed equivalent | led | `XPGDWT-BS-0000-00L4E` | `XPGDWT-BS-0000-00LE4` | EQUIVALENT | 0.7400 | 248 | Cree XP-G3 order code table: spec-derived (Cree does not state the pair interchangeable): both rows list 4500 K and minimum flux 164 lm, same series and spec letters; only the chromaticity kit differs (4E vs E4) |
| missed equivalent | led | `XMLBWT-00-0000-000PT3050` | `XMLBWT-00-0000-000PT3051` | EQUIVALENT | 0.7400 | 251 | Cree XM-L2 order code table: spec-derived (Cree does not state the pair interchangeable): both rows list 6200 K and minimum flux 220 lm, same series and spec letters; only the chromaticity kit differs (50 vs 51) |
| missed equivalent | led | `XMLBWT-00-0000-0000T5051` | `XMLBWT-00-0000-0000T5050` | EQUIVALENT | 0.7400 | 256 | Cree XM-L2 order code table: spec-derived (Cree does not state the pair interchangeable): both rows list 6200 K and minimum flux 260 lm, same series and spec letters; only the chromaticity kit differs (51 vs 50) |
| missed equivalent | logic | `MC14017B` | `CD4017B` | EQUIVALENT | 0.0000 | 205 | onsemi MC14017B feature list states "Pin-for-Pin Replacement for CD4017B" (cross-vendor, same function and pinout) |
| missed equivalent | logic | `MC14040B` | `CD4040B` | EQUIVALENT | 0.0000 | 208 | onsemi MC14040B feature list states "Pin-for-Pin Replacement for CD4040B" (cross-vendor, same function and pinout) |
| missed equivalent | logic | `MC14051B` | `CD4051B` | EQUIVALENT | 0.0000 | 212 | onsemi MC14051B feature list states "Pin-for-Pin Replacement for CD4051, CD4052, and CD4053" (cross-vendor, same function and pinout) |
| missed equivalent | logic | `MC14052B` | `CD4052B` | EQUIVALENT | 0.0000 | 213 | onsemi MC14051B feature list states "Pin-for-Pin Replacement for CD4051, CD4052, and CD4053" (cross-vendor, same function and pinout) |
| missed equivalent | logic | `MC14053B` | `CD4053B` | EQUIVALENT | 0.0000 | 214 | onsemi MC14051B feature list states "Pin-for-Pin Replacement for CD4051, CD4052, and CD4053" (cross-vendor, same function and pinout) |
| missed equivalent | logic | `MC14070B` | `CD4070B` | EQUIVALENT | 0.0000 | 222 | onsemi MC14070B feature list states "MC14070B - Replacement for CD4030B and CD4070B Types" (cross-vendor, same function and pinout) |
| missed equivalent | logic | `MC14077B` | `CD4077B` | EQUIVALENT | 0.0000 | 223 | onsemi MC14070B feature list states "MC14077B - Replacement for CD4077B Type" (cross-vendor, same function and pinout) |
| missed equivalent | logic | `MC14093B` | `CD4093B` | EQUIVALENT | 0.0000 | 228 | onsemi MC14093B feature list states "Pin-for-Pin Compatible with CD4093" (cross-vendor, same function and pinout) |
| missed equivalent | logic | `M74HC245M1R` | `M74HC245RM13TR` | EQUIVALENT | 0.3143 | 247 | ST M74HC245 order codes: same SOP package, M1R tube vs RM13TR tape and reel |
| missed equivalent | logic | `M74HC373M1R` | `M74HC373RM13TR` | EQUIVALENT | 0.3143 | 249 | ST M74HC373 order codes: same SOP package, M1R tube vs RM13TR tape and reel |
| false equivalence | memory | `W25Q128JVSIQ` | `W25Q128JVFIQ` | NOT_EQUIVALENT | 0.9562 | 40 | Winbond W25Q128JV sec.11 ordering: Package differs: SOIC-8 208-mil vs SOIC-16 300-mil |
| false equivalence | memory | `W25Q128JVSIQ` | `W25Q128JVPIQ` | NOT_EQUIVALENT | 0.9562 | 41 | Winbond W25Q128JV sec.11 ordering: Package differs: SOIC-8 208-mil vs WSON-8 6x5 |
| false equivalence | memory | `W25Q128JVPIQ` | `W25Q128JVEIQ` | NOT_EQUIVALENT | 0.9562 | 42 | Winbond W25Q128JV sec.11 ordering: Package differs: WSON-8 6x5 vs WSON-8 8x6 |
| false equivalence | memory | `W25Q128JVBIQ` | `W25Q128JVCIQ` | NOT_EQUIVALENT | 0.9562 | 43 | Winbond W25Q128JV sec.11 ordering: Package differs: TFBGA 5x5 ball array vs 6x4 ball array |
| false equivalence | memory | `W25Q128JVSIQ` | `W25Q128JVBIQ` | NOT_EQUIVALENT | 0.9562 | 44 | Winbond W25Q128JV sec.11 ordering: Package differs: SOIC-8 vs TFBGA-24 |
| false equivalence | memory | `W25Q128JVSIQ` | `W25Q128JVSJQ` | NOT_EQUIVALENT | 1.0000 | 45 | Winbond W25Q128JV sec.11 ordering: Temperature grade differs: I -40..85C vs J -40..105C |
| false equivalence | memory | `W25Q128JVFIQ` | `W25Q128JVFJQ` | NOT_EQUIVALENT | 1.0000 | 46 | Winbond W25Q128JV sec.11 ordering: Temperature grade differs: I -40..85C vs J -40..105C |
| false equivalence | memory | `W25Q128JVPIQ` | `W25Q128JVPJQ` | NOT_EQUIVALENT | 1.0000 | 47 | Winbond W25Q128JV sec.11 ordering: Temperature grade differs: I -40..85C vs J -40..105C |
| false equivalence | memory | `W25Q64JVSSIQ` | `W25Q64JVSFIQ` | NOT_EQUIVALENT | 0.9562 | 50 | Winbond W25Q64JV sec.11 ordering: Package differs: SOIC-8 208-mil vs SOIC-16 300-mil |
| false equivalence | memory | `W25Q64JVSSIQ` | `W25Q64JVZPIQ` | NOT_EQUIVALENT | 0.9562 | 51 | Winbond W25Q64JV sec.11 ordering: Package differs: SOIC-8 vs WSON-8 6x5 |
| false equivalence | memory | `W25Q64JVZPIQ` | `W25Q64JVZEIQ` | NOT_EQUIVALENT | 0.9562 | 52 | Winbond W25Q64JV sec.11 ordering: Package differs: WSON-8 6x5 vs 8x6 |
| false equivalence | memory | `W25Q64JVTBIQ` | `W25Q64JVTCIQ` | NOT_EQUIVALENT | 0.9562 | 53 | Winbond W25Q64JV sec.11 ordering: Package differs: TFBGA 5x5 vs 6x4 ball array |
| false equivalence | memory | `W25Q64JVSSIQ` | `W25Q64JVXGIQ` | NOT_EQUIVALENT | 0.9562 | 54 | Winbond W25Q64JV sec.11 ordering: Package differs: SOIC-8 vs XSON-8 4x4 |
| false equivalence | memory | `W25Q64JVSSIQ` | `W25Q64JVSSJQ` | NOT_EQUIVALENT | 1.0000 | 55 | Winbond W25Q64JV sec.11 ordering: Temperature grade differs: I -40..85C vs J -40..105C |
| false equivalence | memory | `W25Q64JVSFIQ` | `W25Q64JVSFJQ` | NOT_EQUIVALENT | 1.0000 | 56 | Winbond W25Q64JV sec.11 ordering: Temperature grade differs: I -40..85C vs J -40..105C |
| false equivalence | memory | `W25Q64JVZPIQ` | `W25Q64JVZPJQ` | NOT_EQUIVALENT | 1.0000 | 57 | Winbond W25Q64JV sec.11 ordering: Temperature grade differs: I -40..85C vs J -40..105C |
| false equivalence | memory | `W25Q32JVSNIQ` | `W25Q32JVSSIQ` | NOT_EQUIVALENT | 0.9562 | 59 | Winbond W25Q32JV sec.11 ordering: Package differs: SOIC-8 150-mil vs 208-mil |
| false equivalence | memory | `W25Q32JVSSIQ` | `W25Q32JVSFIQ` | NOT_EQUIVALENT | 0.9562 | 60 | Winbond W25Q32JV sec.11 ordering: Package differs: SOIC-8 208-mil vs SOIC-16 |
| false equivalence | memory | `W25Q32JVSSIQ` | `W25Q32JVDAIQ` | NOT_EQUIVALENT | 0.9562 | 61 | Winbond W25Q32JV sec.11 ordering: Package differs: SOIC-8 vs PDIP-8 |
| false equivalence | memory | `W25Q32JVSSIQ` | `W25Q32JVSTIQ` | NOT_EQUIVALENT | 0.9562 | 62 | Winbond W25Q32JV sec.11 ordering: Package differs: SOIC-8 208-mil vs VSOP-8 208-mil |
| false equivalence | memory | `24LC02B-I/SN` | `24LC02B-E/SN` | NOT_EQUIVALENT | 1.0000 | 67 | Microchip 24AA02/24LC02B Product Identification System: Temperature range I -40..85C vs E -40..125C |
| false equivalence | memory | `24LC02B-I/P` | `24LC02B-I/SN` | NOT_EQUIVALENT | 0.9562 | 68 | Microchip 24AA02/24LC02B Product Identification System: Package P PDIP vs SN SOIC |
| false equivalence | memory | `24LC02B-I/SN` | `24LC02B-I/ST` | NOT_EQUIVALENT | 0.9562 | 69 | Microchip 24AA02/24LC02B Product Identification System: Package SN SOIC 150 mil vs ST TSSOP |
| false equivalence | memory | `24LC02B-I/ST` | `24LC02B-I/MS` | NOT_EQUIVALENT | 0.9562 | 70 | Microchip 24AA02/24LC02B Product Identification System: Package ST TSSOP vs MS MSOP |
| false equivalence | memory | `24LC128` | `24FC128` | NOT_EQUIVALENT | 0.9562 | 73 | Microchip 24AA128/24LC128/24FC128 Product Identification System: Device list: 24LC128 2.5V vs 24FC128 High Speed I2C (separate family) |
| false equivalence | memory | `24LC128-I/P` | `24LC128-E/P` | NOT_EQUIVALENT | 1.0000 | 75 | Microchip 24AA128/24LC128/24FC128 Product Identification System: Temperature range I -40..85C vs E -40..125C |
| false equivalence | memory | `24LC128-I/SN` | `24LC128-I/MS` | NOT_EQUIVALENT | 0.9562 | 76 | Microchip 24AA128/24LC128/24FC128 Product Identification System: Package SOIC vs MSOP |
| false equivalence | memory | `24LC128-I/SN` | `24LC128-I/SM` | NOT_EQUIVALENT | 0.9562 | 77 | Microchip 24AA128/24LC128/24FC128 Product Identification System: Package SN 3.90 mm SOIC vs SM 5.28 mm SOIC |
| false equivalence | memory | `24LC128-I/MS` | `24LC128-I/MNY` | NOT_EQUIVALENT | 0.9562 | 78 | Microchip 24AA128/24LC128/24FC128 Product Identification System: Package MSOP vs TDFN 2x3 |
| false equivalence | memory | `24LC128-I/ST` | `24LC128-I/MF` | NOT_EQUIVALENT | 0.9562 | 79 | Microchip 24AA128/24LC128/24FC128 Product Identification System: Package TSSOP vs DFN-S 6x5 |
| false equivalence | memory | `24LC1025-I/P` | `24LC1025-I/SM` | NOT_EQUIVALENT | 0.9562 | 82 | Microchip 24AA1025/24LC1025/24FC1025 Product Identification System: Package PDIP vs SOIC 208 mil |
| false equivalence | memory | `93LC46A-I/MS` | `93LC46A-E/MS` | NOT_EQUIVALENT | 1.0000 | 91 | Microchip 93XX46 Product Identification System: Temperature range I -40..85C vs E -40..125C |
| false equivalence | memory | `93LC46A-I/MS` | `93LC46A-I/SN` | NOT_EQUIVALENT | 0.9562 | 92 | Microchip 93XX46 Product Identification System: Package MSOP vs SOIC |
| false equivalence | memory | `25LC010A-I/SN` | `25LC010A-E/SN` | NOT_EQUIVALENT | 1.0000 | 94 | Microchip 25AA010A/25LC010A Product Identification System: Temperature range I -40..85C vs E -40..125C |
| false equivalence | memory | `25LC010A-I/SN` | `25LC010A-I/ST` | NOT_EQUIVALENT | 0.9562 | 95 | Microchip 25AA010A/25LC010A Product Identification System: Package SN SOIC vs ST TSSOP |
| false equivalence | memory | `25LC010A-I/SN` | `25LC010A-I/MS` | NOT_EQUIVALENT | 0.9562 | 96 | Microchip 25AA010A/25LC010A Product Identification System: Package SOIC vs MSOP |
| false equivalence | memory | `25LC010A-I/ST` | `25LC010A-I/MNY` | NOT_EQUIVALENT | 0.9562 | 97 | Microchip 25AA010A/25LC010A Product Identification System: Package TSSOP vs TDFN 2x3 |
| false equivalence | memory | `25LC010A-I/P` | `25LC010A-I/SN` | NOT_EQUIVALENT | 0.9562 | 98 | Microchip 25AA010A/25LC010A Product Identification System: Package PDIP vs SOIC |
| missed equivalent | opamp | `TL084HIDYYR` | `TL084HIDYYRG4` | EQUIVALENT | 0.3385 | 36 | TI SLOS081 orderable addendum: both SOT-23-THIN 14, 3000 T&R, -40 to 125C, marking T084HDYY; only the G4 suffix differs |
| missed equivalent | opamp | `LM239ADR` | `LM239ADRG4` | EQUIVALENT | 0.3500 | 57 | TI SLCS006 orderable addendum: both SOIC(D) 14, 2500 T&R, -25 to 85C, marking LM239A; only the G4 suffix differs |
| missed equivalent | opamp | `LM311P` | `LM311PE4` | EQUIVALENT | 0.3000 | 85 | TI SLCS007 orderable addendum: both PDIP(P) 8, tube of 50, 0 to 70C; only the E4 suffix differs |
| missed equivalent | opamp | `LM211P` | `LM211PE4` | EQUIVALENT | 0.3000 | 86 | TI SLCS007 orderable addendum: both PDIP(P) 8, tube of 50, -40 to 85C; only the E4 suffix differs |
| missed equivalent | opamp | `OP07DP` | `OP07DPE4` | EQUIVALENT | 0.0000 | 99 | TI SLOS099 orderable addendum: both PDIP(P) 8, tube of 50, 0 to 70C, marking OP07DP; only the E4 suffix differs |
| missed equivalent | opamp | `OP-07DPS` | `OP-07DPSR` | EQUIVALENT | 0.0000 | 101 | TI SLOS099 orderable addendum: both SO(PS) 8, 0 to 70C, marking OP-07D; tube of 80 vs 2000 T&R is the only difference |
| missed equivalent | opamp | `MCP6001-I/OT` | `MCP6001T-I/OT` | EQUIVALENT | 0.0000 | 116 | Microchip DS20001733 product identification system: T = tape and reel only; 5-lead SOT-23, industrial |
| missed equivalent | opamp | `LM2904D` | `LM2904DT` | EQUIVALENT | 0.3500 | 143 | ST LM2904 order codes: both SO8, -40 to 125C, marking 2904; tube vs tape and reel is the only difference |
| missed equivalent | opamp | `LM393D` | `LM393DT` | EQUIVALENT | 0.3429 | 149 | ST LM193/LM293/LM393 ordering table: both SO8, 0 to 70C, marking 393; tube vs tape and reel is the only difference |
| missed equivalent | opamp | `LM293D` | `LM293DT` | EQUIVALENT | 0.3429 | 150 | ST LM193/LM293/LM393 ordering table: both SO8, -40 to 105C, marking 293; tube vs tape and reel is the only difference |
| missed equivalent | resistor | `AC0402FR-07100KL` | `AC0402FR-13100KL` | EQUIVALENT | 0.0000 | 2 | Yageo AC V.11 ordering code: only reel code differs (07 = 7 inch vs 13 = 13 inch reel); size, tolerance, value same |
| missed equivalent | resistor | `AC0402FR-0710KL` | `AC0402FR-1310KL` | EQUIVALENT | 0.0000 | 3 | Yageo AC V.11 ordering code: only reel code differs (07 = 7 inch vs 13 = 13 inch reel); size, tolerance, value same |
| missed equivalent | resistor | `AC0603FR-07100KL` | `AC0603FR-13100KL` | EQUIVALENT | 0.0000 | 4 | Yageo AC V.11 ordering code: only reel code differs (07 = 7 inch vs 13 = 13 inch reel); size, tolerance, value same |
| missed equivalent | resistor | `AC0603FR-0710KL` | `AC0603FR-1310KL` | EQUIVALENT | 0.0000 | 5 | Yageo AC V.11 ordering code: only reel code differs (07 = 7 inch vs 13 = 13 inch reel); size, tolerance, value same |
| missed equivalent | resistor | `AC0805FR-07100KL` | `AC0805FR-13100KL` | EQUIVALENT | 0.0000 | 6 | Yageo AC V.11 ordering code: only reel code differs (07 = 7 inch vs 13 = 13 inch reel); size, tolerance, value same |
| missed equivalent | resistor | `AC0805FR-0710KL` | `AC0805FR-1310KL` | EQUIVALENT | 0.0000 | 7 | Yageo AC V.11 ordering code: only reel code differs (07 = 7 inch vs 13 = 13 inch reel); size, tolerance, value same |
| missed equivalent | resistor | `AC1206FR-07100KL` | `AC1206FR-13100KL` | EQUIVALENT | 0.0000 | 8 | Yageo AC V.11 ordering code: only reel code differs (07 = 7 inch vs 13 = 13 inch reel); size, tolerance, value same |
| missed equivalent | resistor | `AC1206FR-0710KL` | `AC1206FR-1310KL` | EQUIVALENT | 0.0000 | 9 | Yageo AC V.11 ordering code: only reel code differs (07 = 7 inch vs 13 = 13 inch reel); size, tolerance, value same |
| missed equivalent | resistor | `AC0603JR-074K7L` | `AC0603JR-074K7` | EQUIVALENT | 0.0000 | 10 | Yageo AC V.11 ordering code: trailing L is the system default code for ordering only; all spec fields equal |
| missed equivalent | resistor | `AC0805JR-074K7L` | `AC0805JR-074K7` | EQUIVALENT | 0.0000 | 11 | Yageo AC V.11 ordering code: trailing L is the system default code for ordering only; all spec fields equal |
| missed equivalent | resistor | `AC1206JR-074K7L` | `AC1206JR-074K7` | EQUIVALENT | 0.0000 | 12 | Yageo AC V.11 ordering code: trailing L is the system default code for ordering only; all spec fields equal |
| missed equivalent | resistor | `AC0805FR-0710KL` | `AC0805FK-0710KL` | EQUIVALENT | 0.0000 | 13 | Yageo AC V.11 ordering code: only packaging type differs (R paper taping reel vs K embossed taping reel); 7 inch reel, F=1%, 10K same |
| missed equivalent | resistor | `AC1206FR-0710KL` | `AC1206FK-0710KL` | EQUIVALENT | 0.0000 | 14 | Yageo AC V.11 ordering code: only packaging type differs (R paper taping reel vs K embossed taping reel); 7 inch reel, F=1%, 10K same |
| missed equivalent | resistor | `AC1210FR-0710KL` | `AC1210FK-0710KL` | EQUIVALENT | 0.0000 | 15 | Yageo AC V.11 ordering code: only packaging type differs (R paper taping reel vs K embossed taping reel); 7 inch reel, F=1%, 10K same |
| false equivalence | resistor | `MCR01MZPF1002` | `MCR01MZPD1002` | NOT_EQUIVALENT | 0.9920 | 55 | Rohm MCR01 MZP product model: tolerance code differs (F = +/-1% vs D = +/-0.5%), resistance code identical |
| false equivalence | resistor | `MCR01MZPF1001` | `MCR01MZPD1001` | NOT_EQUIVALENT | 0.9920 | 56 | Rohm MCR01 MZP product model: tolerance code differs (F = +/-1% vs D = +/-0.5%), resistance code identical |
| false equivalence | resistor | `MCR01MZPF1003` | `MCR01MZPD1003` | NOT_EQUIVALENT | 0.9920 | 57 | Rohm MCR01 MZP product model: tolerance code differs (F = +/-1% vs D = +/-0.5%), resistance code identical |
| false equivalence | resistor | `MCR01MZPF4701` | `MCR01MZPD4701` | NOT_EQUIVALENT | 0.9920 | 58 | Rohm MCR01 MZP product model: tolerance code differs (F = +/-1% vs D = +/-0.5%), resistance code identical |
| false equivalence | resistor | `MCR01MZPF1000` | `MCR01MZPD1000` | NOT_EQUIVALENT | 0.9920 | 59 | Rohm MCR01 MZP product model: tolerance code differs (F = +/-1% vs D = +/-0.5%), resistance code identical |
| missed equivalent | resistor | `RMC1/10K103FTP` | `RMC1/10K103FB` | EQUIVALENT | 0.0000 | 69 | Kamaya RMC part number description (mirror copy at tvsat.com.pl): only packaging code differs (TP paper tape vs B bulk loose package); style, K=100ppm, 103, F=1% same |
| missed equivalent | resistor | `RMC1/10K103FTP` | `RMC1/10K103FBA` | EQUIVALENT | 0.0000 | 70 | Kamaya RMC part number description (mirror copy at tvsat.com.pl): only packaging code differs (TP paper tape vs BA bulk case); style, K=100ppm, 103, F=1% same |
| missed equivalent | resistor | `RMC1/16K103FTP` | `RMC1/16K103FB` | EQUIVALENT | 0.0000 | 71 | Kamaya RMC part number description (mirror copy at tvsat.com.pl): only packaging code differs (TP paper tape vs B bulk loose package); style, K=100ppm, 103, F=1% same |
| missed equivalent | resistor | `RMC1/16K103FTP` | `RMC1/16K103FBA` | EQUIVALENT | 0.0000 | 72 | Kamaya RMC part number description (mirror copy at tvsat.com.pl): only packaging code differs (TP paper tape vs BA bulk case); style, K=100ppm, 103, F=1% same |
| missed equivalent | resistor | `RMC1/8K103FTP` | `RMC1/8K103FB` | EQUIVALENT | 0.0000 | 73 | Kamaya RMC part number description (mirror copy at tvsat.com.pl): only packaging code differs (TP paper tape vs B bulk loose package); style, K=100ppm, 103, F=1% same |
| missed equivalent | resistor | `RMC1/8K103FTP` | `RMC1/8K103FBA` | EQUIVALENT | 0.0000 | 74 | Kamaya RMC part number description (mirror copy at tvsat.com.pl): only packaging code differs (TP paper tape vs BA bulk case); style, K=100ppm, 103, F=1% same |
| missed equivalent | resistor | `RMC1/10K103JTP` | `RMC1/10K103JB` | EQUIVALENT | 0.0000 | 75 | Kamaya RMC part number description (mirror copy at tvsat.com.pl): only packaging code differs (TP paper tape vs B bulk); J=5%, 103 same |
| missed equivalent | resistor | `RMC1/16K103JTP` | `RMC1/16K103JB` | EQUIVALENT | 0.0000 | 76 | Kamaya RMC part number description (mirror copy at tvsat.com.pl): only packaging code differs (TP paper tape vs B bulk); J=5%, 103 same |
| missed equivalent | resistor | `WR06X1002FTL` | `WR06X1002FBL` | EQUIVALENT | 0.0000 | 103 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only packaging code differs (T = 7 inch reel vs B = bulk) |
| missed equivalent | resistor | `WR06X1003FTL` | `WR06X1003FBL` | EQUIVALENT | 0.0000 | 106 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only packaging code differs (T = 7 inch reel vs B = bulk) |
| missed equivalent | resistor | `WR06X1001FTL` | `WR06X1001FT` | EQUIVALENT | 0.0000 | 107 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only termination code differs (L = Sn base lead free vs blank = SnPb base); size, 1001, F=1% same |
| missed equivalent | resistor | `WR08X1002FTL` | `WR08X1002FBL` | EQUIVALENT | 0.0000 | 110 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only packaging code differs (T = 7 inch reel vs B = bulk) |
| missed equivalent | resistor | `WR08X1003FTL` | `WR08X1003FBL` | EQUIVALENT | 0.0000 | 113 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only packaging code differs (T = 7 inch reel vs B = bulk) |
| missed equivalent | resistor | `WR08X1001FTL` | `WR08X1001FT` | EQUIVALENT | 0.0000 | 114 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only termination code differs (L = Sn base lead free vs blank = SnPb base); size, 1001, F=1% same |
| missed equivalent | resistor | `WR12X1002FTL` | `WR12X1002FBL` | EQUIVALENT | 0.0000 | 117 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only packaging code differs (T = 7 inch reel vs B = bulk) |
| missed equivalent | resistor | `WR12X1003FTL` | `WR12X1003FBL` | EQUIVALENT | 0.0000 | 120 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only packaging code differs (T = 7 inch reel vs B = bulk) |
| missed equivalent | resistor | `WR12X1001FTL` | `WR12X1001FT` | EQUIVALENT | 0.0000 | 121 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only termination code differs (L = Sn base lead free vs blank = SnPb base); size, 1001, F=1% same |
| false equivalence | capacitor | `GRM185R61A475KE11` | `GRM185R61C475KE11` | NOT_EQUIVALENT | 0.9874 | 156 | Murata GRM/GJM/GQM catalogue part number list (Farnell copy): 4.7uF X5R +/-10%: 10Vdc (1A) vs 16Vdc (1C) |
| false equivalence | resistor | `RC1210JR-07100RL` | `RC1210FR-07100RL` | NOT_EQUIVALENT | 0.9920 | 23 | Yageo RC_L ordering key: tolerance J=5% vs F=1% |
| false equivalence | resistor | `RC0603BR-0710KL` | `RC0603DR-0710KL` | NOT_EQUIVALENT | 1.0000 | 25 | Yageo RC_L ordering key: tolerance B=0.1% vs D=0.5% |
| missed equivalent | resistor | `RL0603FR-070R56L` | `RL0603FR-100R56L` | EQUIVALENT | 0.3500 | 39 | Yageo RL: only taping reel code differs (7/10/13 inch paper reel per ordering key and Table 3); size, tolerance, value same |
| missed equivalent | resistor | `RL0603FR-070R56L` | `RL0603FR-130R56L` | EQUIVALENT | 0.3500 | 40 | Yageo RL: only taping reel code differs (7/10/13 inch paper reel per ordering key and Table 3); size, tolerance, value same |
| missed equivalent | resistor | `RL0805FR-070R1L` | `RL0805FR-130R1L` | EQUIVALENT | 0.3467 | 41 | Yageo RL: only taping reel code differs (7/10/13 inch paper reel per ordering key and Table 3); size, tolerance, value same |
| missed equivalent | resistor | `RL1206FR-070R1L` | `RL1206FR-100R1L` | EQUIVALENT | 0.3467 | 42 | Yageo RL: only taping reel code differs (7/10/13 inch paper reel per ordering key and Table 3); size, tolerance, value same |
| missed equivalent | resistor | `RL0603JR-070R1L` | `RL0603JR-130R1L` | EQUIVALENT | 0.3467 | 43 | Yageo RL: only taping reel code differs (7/10/13 inch paper reel per ordering key and Table 3); size, tolerance, value same |
| missed equivalent | resistor | `RL1210FR-070R12L` | `RL1210FR-130R12L` | EQUIVALENT | 0.3500 | 44 | Yageo RL: only taping reel code differs (7/10/13 inch paper reel per ordering key and Table 3); size, tolerance, value same |
| false equivalence | resistor | `RK73H2BTTD1003F` | `RK73H2BTTD1003D` | NOT_EQUIVALENT | 0.9920 | 80 | KOA RK73H ordering information: tolerance F=1% vs D=0.5% |
| false equivalence | resistor | `RK73H1JTTD1002F` | `RK73H1JTTD1002D` | NOT_EQUIVALENT | 0.9920 | 86 | KOA RK73H ordering information: tolerance F=1% vs D=0.5% |
| false equivalence | resistor | `MCR03EZPFX1002` | `MCR03EZPD1002` | NOT_EQUIVALENT | 0.9920 | 90 | ROHM MCR03 EZP product model: tolerance F=1% vs D=0.5% (and special code X TCR +-100 vs D class +-50 ppm for 100R-1M) |
| missed equivalent | diode | `STPS3150` | `STPS3150RL` | EQUIVALENT | 0.3200 | 20 | STMicroelectronics STPS3150 ordering information (150 V 3 A Schottky): both DO-201AD, only delivery mode differs (ammopack vs tape and reel) |
| false equivalence | diode | `1N5820` | `1N5821` | NOT_EQUIVALENT | 0.9857 | 33 | STMicroelectronics 1N5820/1N5821/1N5822 (3 A DO-201AD): VRRM 20 V vs 30 V |
| false equivalence | diode | `1N5821` | `1N5822` | NOT_EQUIVALENT | 0.9857 | 34 | STMicroelectronics 1N5820/1N5821/1N5822 (3 A DO-201AD): VRRM 30 V vs 40 V |
| false equivalence | diode | `1N5820` | `1N5822` | NOT_EQUIVALENT | 0.9857 | 35 | STMicroelectronics 1N5820/1N5821/1N5822 (3 A DO-201AD): VRRM 20 V vs 40 V |
| missed equivalent | diode | `SR305-TP` | `SR305-BP` | EQUIVALENT | 0.0000 | 36 | Micro Commercial (MCC) SR305 thru SR3010 datasheet (3 A Schottky DO-201AD): ordering information: -TP tape and reel (1.2k) vs -BP bulk, same device |
| missed equivalent | diode | `SR306-TP` | `SR306-BP` | EQUIVALENT | 0.0000 | 37 | Micro Commercial (MCC) SR305 thru SR3010 datasheet (3 A Schottky DO-201AD): ordering information: -TP vs -BP only packaging |
| missed equivalent | diode | `SR3010-TP` | `SR3010-BP` | EQUIVALENT | 0.0000 | 38 | Micro Commercial (MCC) SR305 thru SR3010 datasheet (3 A Schottky DO-201AD): ordering information: -TP vs -BP only packaging |
| missed equivalent | diode | `SR305-TP` | `SR305-TP-HF` | EQUIVALENT | 0.0000 | 39 | Micro Commercial (MCC) SR305 thru SR3010 datasheet (3 A Schottky DO-201AD): "-HF" suffix only adds halogen-free; same ratings |
| false equivalence | diode | `P6KE440A` | `P6KE440CA` | NOT_EQUIVALENT | 0.9000 | 48 | STMicroelectronics P6KE TRANSIL datasheet (600 W, 6.8 V to 440 V breakdown, uni- and bidirectional): unidirectional vs bidirectional |
| missed equivalent | diode | `PMEG4002EJ,115` | `PMEG4002EJ,135` | EQUIVALENT | 0.0000 | 49 | Nexperia PMEG4002EJ packing information: SOD323F 4 mm pitch 8 mm tape and reel, -115 (3000) vs -135 (10000) only reel quantity |
| missed equivalent | logic | `CD4060BCM` | `CD4060BCMX` | EQUIVALENT | 0.7400 | 73 | Fairchild CD4020BC/CD4040BC/CD4060BC ordering code: suffix X = tape and reel of the same 16-lead SOIC part |
| missed equivalent | logic | `CD4040BCM` | `CD4040BCMX` | EQUIVALENT | 0.7400 | 74 | Fairchild CD4020BC/CD4040BC/CD4060BC ordering code: suffix X = tape and reel only |
| missed equivalent | logic | `CD4020BCM` | `CD4020BCMX` | EQUIVALENT | 0.7400 | 75 | Fairchild CD4020BC/CD4040BC/CD4060BC ordering code: suffix X = tape and reel only |
| missed equivalent | logic | `CD4040BCSJ` | `CD4040BCSJX` | EQUIVALENT | 0.7400 | 76 | Fairchild CD4020BC/CD4040BC/CD4060BC ordering code: suffix X = tape and reel of the same SOP part |
| missed equivalent | logic | `CD4066BCM` | `CD4066BCMX` | EQUIVALENT | 0.7400 | 82 | Fairchild CD4066BC ordering code: X suffix = tape and reel only |
| missed equivalent | logic | `CD4066BCSJ` | `CD4066BCSJX` | EQUIVALENT | 0.7400 | 83 | Fairchild CD4066BC ordering code: X suffix = tape and reel only |
| missed equivalent | memory | `AS4C256M16D3C-12BIN` | `AS4C256M16D3C-12BINTR` | EQUIVALENT | 0.3619 | 100 | Alliance AS4C256M16D3C datasheet ordering table and part numbering system (mirror on docs.rs-online.com): packing-type field only (none = tray, TR = reel); same org, speed, temperature, package |
| missed equivalent | memory | `AS4C256M16D3C-12BCN` | `AS4C256M16D3C-12BCNTR` | EQUIVALENT | 0.3619 | 101 | Alliance AS4C256M16D3C datasheet ordering table and part numbering system (mirror on docs.rs-online.com): packing-type field only (tray vs TR reel) |
| missed equivalent | memory | `AS4C256M16D3C-93BIN` | `AS4C256M16D3C-93BINTR` | EQUIVALENT | 0.3619 | 102 | Alliance AS4C256M16D3C datasheet ordering table and part numbering system (mirror on docs.rs-online.com): packing-type field only (tray vs TR reel) |
| missed equivalent | memory | `AS4C256M16D3C-10BCN` | `AS4C256M16D3C-10BCNTR` | EQUIVALENT | 0.3619 | 103 | Alliance AS4C256M16D3C datasheet ordering table and part numbering system (mirror on docs.rs-online.com): packing-type field only (tray vs TR reel) |
| missed equivalent | memory | `GD25Q32CSIG` | `GD25Q32CSIGR` | EQUIVALENT | 0.3667 | 126 | GigaDevice GD25Q32C datasheet section 9 ordering information (copy on cdn.components.ru): trailing packing code R = tape and reel, none = tube; same SOP8 208mil industrial -40..85C part |
| missed equivalent | memory | `GD25Q32CWIG` | `GD25Q32CWIGR` | EQUIVALENT | 0.3667 | 127 | GigaDevice GD25Q32C datasheet section 9 ordering information (copy on cdn.components.ru): packing code R tape and reel vs none (tube); same WSON8 part |
| missed equivalent | memory | `GD25Q32CSIGT` | `GD25Q32CSIGY` | EQUIVALENT | 0.3667 | 128 | GigaDevice GD25Q32C datasheet section 9 ordering information (copy on cdn.components.ru): packing code T (tube) vs Y (tray), same part |
| missed equivalent | memory | `GD25Q32CTIG` | `GD25Q32CTIGR` | EQUIVALENT | 0.3667 | 129 | GigaDevice GD25Q32C datasheet section 9 ordering information (copy on cdn.components.ru): packing code only (tape and reel), same SOP8 150mil part |
| missed equivalent | memory | `GD25Q32CSIGR` | `GD25Q32CSIGY` | EQUIVALENT | 0.3667 | 130 | GigaDevice GD25Q32C datasheet section 9 ordering information (copy on cdn.components.ru): packing code R tape and reel vs Y tray only |
| missed equivalent | mosfet | `RD3P130SPTL` | `RD3P130SPTL1` | EQUIVALENT | 0.0000 | 186 | Rohm RD3P130SP datasheet packaging specifications: taping codes TL and TL1 for the same 2500 pcs embossed-tape DPAK part |
| missed equivalent | opamp | `AD8510ARZ` | `AD8510ARZ-REEL` | EQUIVALENT | 0.2571 | 187 | Analog Devices AD8510/AD8512/AD8513: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8510ARZ-REEL` | `AD8510ARZ-REEL7` | EQUIVALENT | 0.3733 | 188 | Analog Devices AD8510/AD8512/AD8513: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8510BRZ-REEL` | `AD8510BRZ-REEL7` | EQUIVALENT | 0.3733 | 189 | Analog Devices AD8510/AD8512/AD8513: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8510BRZ` | `AD8510BRZ-REEL` | EQUIVALENT | 0.2571 | 190 | Analog Devices AD8510/AD8512/AD8513: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8510ARMZ` | `AD8510ARMZ-REEL` | EQUIVALENT | 0.2667 | 191 | Analog Devices AD8510/AD8512/AD8513: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8512ARZ-REEL` | `AD8512ARZ-REEL7` | EQUIVALENT | 0.3733 | 192 | Analog Devices AD8510/AD8512/AD8513: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8512ARZ` | `AD8512ARZ-REEL7` | EQUIVALENT | 0.2400 | 193 | Analog Devices AD8510/AD8512/AD8513: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8512BRZ` | `AD8512BRZ-REEL` | EQUIVALENT | 0.2571 | 194 | Analog Devices AD8510/AD8512/AD8513: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8513ARZ` | `AD8513ARZ-REEL7` | EQUIVALENT | 0.2400 | 195 | Analog Devices AD8510/AD8512/AD8513: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8513ARZ` | `AD8513ARZ-REEL` | EQUIVALENT | 0.2571 | 196 | Analog Devices AD8510/AD8512/AD8513: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8513ARUZ` | `AD8513ARUZ-REEL` | EQUIVALENT | 0.2667 | 197 | Analog Devices AD8510/AD8512/AD8513: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8610AR` | `AD8610AR-REEL` | EQUIVALENT | 0.2462 | 208 | Analog Devices AD8610/AD8620: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8610AR-REEL` | `AD8610AR-REEL7` | EQUIVALENT | 0.3714 | 209 | Analog Devices AD8610/AD8620: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8610BR` | `AD8610BR-REEL7` | EQUIVALENT | 0.2286 | 210 | Analog Devices AD8610/AD8620: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8610BR` | `AD8610BR-REEL` | EQUIVALENT | 0.2462 | 211 | Analog Devices AD8610/AD8620: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8610ARM-REEL` | `AD8610ARM-R2` | EQUIVALENT | 0.3143 | 212 | Analog Devices AD8610/AD8620: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8610AR` | `AD8610ARZ` | EQUIVALENT | 0.3556 | 216 | Analog Devices AD8610 ordering guide: AR vs ARZ, Z suffix marks the RoHS compliant version of the same A-grade SOIC_N |
| missed equivalent | opamp | `AD8610AR-REEL` | `AD8610ARZ-REEL` | EQUIVALENT | 0.3714 | 217 | Analog Devices AD8610 ordering guide: Z suffix = RoHS compliant version of the same reel part |
| missed equivalent | opamp | `AD8029ARZ` | `AD8029ARZ-REEL7` | EQUIVALENT | 0.2400 | 218 | Analog Devices AD8029/AD8030: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8029ARZ-REEL` | `AD8029ARZ-REEL7` | EQUIVALENT | 0.3733 | 219 | Analog Devices AD8029/AD8030: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8029AKSZ-R2` | `AD8029AKSZ-REEL` | EQUIVALENT | 0.3200 | 220 | Analog Devices AD8029/AD8030: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8029AKSZ-REEL` | `AD8029AKSZ-REEL7` | EQUIVALENT | 0.3750 | 221 | Analog Devices AD8029/AD8030: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8030ARZ-REEL` | `AD8030ARZ-REEL7` | EQUIVALENT | 0.3733 | 222 | Analog Devices AD8029/AD8030: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8030ARZ` | `AD8030ARZ-REEL` | EQUIVALENT | 0.2571 | 223 | Analog Devices AD8029/AD8030: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8029AR-REEL` | `AD8029ARZ-REEL` | EQUIVALENT | 0.3714 | 229 | Analog Devices AD8029 ordering guide: AR vs ARZ, Z = RoHS compliant, same 2,500-piece SOIC_N reel |
| missed equivalent | opamp | `AD8065ARZ` | `AD8065ARZ-REEL` | EQUIVALENT | 0.2571 | 230 | Analog Devices AD8065/AD8066: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8065ARZ-REEL` | `AD8065ARZ-REEL7` | EQUIVALENT | 0.3733 | 231 | Analog Devices AD8065/AD8066: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8065ARTZ-R2` | `AD8065ARTZ-REEL` | EQUIVALENT | 0.3200 | 232 | Analog Devices AD8065/AD8066: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8065ARTZ-REEL` | `AD8065ARTZ-REEL7` | EQUIVALENT | 0.3750 | 233 | Analog Devices AD8065/AD8066: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8066ARZ-RL` | `AD8066ARZ-R7` | EQUIVALENT | 0.3667 | 234 | Analog Devices AD8065/AD8066: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8066ARZ` | `AD8066ARZ-RL` | EQUIVALENT | 0.3000 | 235 | Analog Devices AD8065/AD8066: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8066ARMZ` | `AD8066ARMZ-REEL7` | EQUIVALENT | 0.2500 | 236 | Analog Devices AD8065/AD8066: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD829ARZ` | `AD829ARZ-REEL` | EQUIVALENT | 0.2462 | 243 | Analog Devices AD829: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD829ARZ` | `AD829ARZ-REEL7` | EQUIVALENT | 0.2286 | 244 | Analog Devices AD829: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD829JRZ` | `AD829JRZ-REEL` | EQUIVALENT | 0.2462 | 245 | Analog Devices AD829: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD829JRZ-REEL` | `AD829JRZ-REEL7` | EQUIVALENT | 0.3714 | 246 | Analog Devices AD829: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD829JR` | `AD829JRZ` | EQUIVALENT | 0.3500 | 250 | Analog Devices AD829 ordering guide: JR vs JRZ, Z = RoHS compliant version of the same 0 to 70 C SOIC_N |
| missed equivalent | opamp | `AD829AR` | `AD829ARZ` | EQUIVALENT | 0.3500 | 251 | Analog Devices AD829 ordering guide: AR vs ARZ, Z = RoHS compliant version of the same -40 to 125 C SOIC_N |
| missed equivalent | opamp | `ADA4077-1ARZ` | `ADA4077-1ARZ-RL` | EQUIVALENT | 0.0000 | 252 | Analog Devices ADA4077-1/-2/-4: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `ADA4077-1ARZ` | `ADA4077-1ARZ-R7` | EQUIVALENT | 0.0000 | 253 | Analog Devices ADA4077-1/-2/-4: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `ADA4077-1BRZ` | `ADA4077-1BRZ-RL` | EQUIVALENT | 0.0000 | 254 | Analog Devices ADA4077-1/-2/-4: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `ADA4077-1BRZ` | `ADA4077-1BRZ-R7` | EQUIVALENT | 0.0000 | 255 | Analog Devices ADA4077-1/-2/-4: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `ADA4077-1ARMZ` | `ADA4077-1ARMZ-RL` | EQUIVALENT | 0.0000 | 256 | Analog Devices ADA4077-1/-2/-4: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `ADA4077-1ARMZ` | `ADA4077-1ARMZ-R7` | EQUIVALENT | 0.0000 | 257 | Analog Devices ADA4077-1/-2/-4: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `ADA4077-2ARMZ` | `ADA4077-2ARMZ-R7` | EQUIVALENT | 0.0000 | 258 | Analog Devices ADA4077-1/-2/-4: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `ADA4077-2ARMZ-R7` | `ADA4077-2ARMZ-RL` | EQUIVALENT | 0.0000 | 259 | Analog Devices ADA4077-1/-2/-4: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `ADA4098-2BRZ` | `ADA4098-2BRZ-RL7` | EQUIVALENT | 0.0000 | 266 | Analog Devices ADA4098-1/-2: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `ADA4098-2HRZ` | `ADA4098-2HRZ-RL7` | EQUIVALENT | 0.0000 | 267 | Analog Devices ADA4098-1/-2: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `ADA4098-2BRMZ` | `ADA4098-2BRMZ-RL7` | EQUIVALENT | 0.0000 | 268 | Analog Devices ADA4098-1/-2: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `ADA4098-2BCPZ` | `ADA4098-2BCPZ-RL7` | EQUIVALENT | 0.0000 | 269 | Analog Devices ADA4098-1/-2: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `ADA4610-1ARZ` | `ADA4610-1ARZ-RL` | EQUIVALENT | 0.0000 | 276 | Analog Devices ADA4610-1/-2/-4: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `ADA4610-1ARZ-R7` | `ADA4610-1ARZ-RL` | EQUIVALENT | 0.0000 | 277 | Analog Devices ADA4610-1/-2/-4: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `ADA4610-1BRZ-R7` | `ADA4610-1BRZ-RL` | EQUIVALENT | 0.0000 | 278 | Analog Devices ADA4610-1/-2/-4: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `ADA4610-1BRZ` | `ADA4610-1BRZ-RL` | EQUIVALENT | 0.0000 | 279 | Analog Devices ADA4610-1/-2/-4: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `ADA4610-1ARJZ-R2` | `ADA4610-1ARJZ-RL` | EQUIVALENT | 0.0000 | 280 | Analog Devices ADA4610-1/-2/-4: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `ADA4610-1ARJZ-R7` | `ADA4610-1ARJZ-RL` | EQUIVALENT | 0.0000 | 281 | Analog Devices ADA4610-1/-2/-4: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `ADA4610-2ARMZ` | `ADA4610-2ARMZ-R7` | EQUIVALENT | 0.0000 | 282 | Analog Devices ADA4610-1/-2/-4: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `ADA4610-2ARMZ` | `ADA4610-2ARMZ-RL` | EQUIVALENT | 0.0000 | 283 | Analog Devices ADA4610-1/-2/-4: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `ADA4610-2ACPZ-R7` | `ADA4610-2ACPZ-RL` | EQUIVALENT | 0.0000 | 284 | Analog Devices ADA4610-1/-2/-4: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `ADA4510-2ARZ` | `ADA4510-2ARZ-R7` | EQUIVALENT | 0.0000 | 291 | Analog Devices ADA4510-2 ordering guide: same SOIC_N part, -R7 = 1000-piece reel |
| missed equivalent | opamp | `ADA4510-2ARZ` | `ADA4510-2ARZ-RL` | EQUIVALENT | 0.0000 | 292 | Analog Devices ADA4510-2 ordering guide: same SOIC_N part, -RL = 2500-piece reel |
| missed equivalent | opamp | `ADA4510-2ARZ-R7` | `ADA4510-2ARZ-RL` | EQUIVALENT | 0.0000 | 293 | Analog Devices ADA4510-2 ordering guide: 1000 vs 2500 piece reel only |
| missed equivalent | opamp | `AD8000YRDZ` | `AD8000YRDZ-REEL7` | EQUIVALENT | 0.2500 | 294 | Analog Devices AD8000: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8000YCPZ-REEL` | `AD8000YCPZ-REEL7` | EQUIVALENT | 0.3750 | 295 | Analog Devices AD8000: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD8000YCPZ-REEL` | `AD8000YCPZ-R2` | EQUIVALENT | 0.3200 | 296 | Analog Devices AD8000: packaging/reel suffix only (same grade, package, temperature range per the ordering table) |
| missed equivalent | opamp | `AD825AR` | `AD825AR-REEL` | EQUIVALENT | 0.2333 | 298 | Analog Devices AD825 ordering guide: same -40 to +85 C 8-lead SOIC, REEL = tape and reel |
| missed equivalent | opamp | `AD825AR-REEL` | `AD825AR-REEL7` | EQUIVALENT | 0.3692 | 299 | Analog Devices AD825 ordering guide: 13-inch REEL vs 7-inch REEL7, same part |
| false equivalence | transistor | `BC849B` | `BC850B` | NOT_EQUIVALENT | 0.9863 | 308 | Philips/Nexperia BC849;BC850 limiting values and marking table: VCEO 30 V (BC849) vs 45 V (BC850), both gain selection B |
| false equivalence | transistor | `BC849C` | `BC850C` | NOT_EQUIVALENT | 0.9863 | 309 | Philips/Nexperia BC849;BC850 limiting values and marking table: VCEO 30 V vs 45 V, both gain selection C |
| missed equivalent | transistor | `BC846,215` | `BC846,235` | EQUIVALENT | 0.3556 | 336 | NXP BC846/BC546 series: packing table: same SOT23 type, only 12NC packing code differs (-215 vs -235, reel quantity 3000 vs 10000) |
| missed equivalent | transistor | `BC846W,115` | `BC846W,135` | EQUIVALENT | 0.3600 | 337 | NXP BC846/BC546 series: packing table: -115 vs -135 only changes reel quantity, same SOT323 type |
| missed equivalent | transistor | `BC846T,115` | `BC846T,135` | EQUIVALENT | 0.3600 | 338 | NXP BC846/BC546 series: packing table: -115 vs -135 only changes reel quantity, same SOT416 type |
| missed equivalent | transistor | `BC546A,412` | `BC546A,126` | EQUIVALENT | 0.3200 | 339 | NXP BC846/BC546 series: packing table: SOT54 bulk (-412) vs tape ammopack (-126), same BC546A |
| missed equivalent | transistor | `BC546B,116` | `BC546B,126` | EQUIVALENT | 0.3600 | 340 | NXP BC846/BC546 series: packing table: tape and reel (-116) vs tape ammopack (-126), same BC546B |
| missed equivalent | transistor | `BC546A,412` | `BC546A,116` | EQUIVALENT | 0.3200 | 341 | NXP BC846/BC546 series: packing table: bulk (-412) vs tape and reel (-116), same BC546A |
| missed equivalent | transistor | `BCP56,115` | `BCP56,135` | EQUIVALENT | 0.0000 | 352 | NXP BC639;BCP56;BCX56 (80 V, 1 A NPN): packing table: 8 mm pitch 12 mm tape and reel, -115 vs -135 only changes reel quantity |
| missed equivalent | transistor | `BCX56,115` | `BCX56,135` | EQUIVALENT | 0.0000 | 353 | NXP BC639;BCP56;BCX56 (80 V, 1 A NPN): packing table: SOT89 T1 reel, -115 vs -135 only reel quantity |
| false equivalence | transistor | `TIP32` | `TIP32C` | NOT_EQUIVALENT | 0.9863 | 362 | differs: VCEO -40 V vs -100 V |
| false equivalence | transistor | `TIP32A` | `TIP32C` | NOT_EQUIVALENT | 0.9863 | 363 | differs: VCEO -60 V vs -100 V |
| false equivalence | transistor | `TIP32` | `TIP32B` | NOT_EQUIVALENT | 0.9863 | 364 | differs: VCEO -40 V vs -80 V |
| false equivalence | transistor | `TIP32B` | `TIP32C` | NOT_EQUIVALENT | 0.9863 | 365 | differs: VCEO -80 V vs -100 V |
| false equivalence | transistor | `TIP32A` | `TIP32B` | NOT_EQUIVALENT | 0.9863 | 366 | differs: VCEO -60 V vs -80 V |
| false equivalence | transistor | `TIP31` | `TIP31A` | NOT_EQUIVALENT | 0.9863 | 411 | Micro Commercial (MCC) TIP31/A/B/C datasheet ratings and ordering information: VCEO 40 V vs 60 V |
| false equivalence | transistor | `TIP31B` | `TIP31C` | NOT_EQUIVALENT | 0.9863 | 412 | Micro Commercial (MCC) TIP31/A/B/C datasheet ratings and ordering information: VCEO 80 V vs 100 V |
| false equivalence | transistor | `TIP31A` | `TIP31C` | NOT_EQUIVALENT | 0.9863 | 413 | Micro Commercial (MCC) TIP31/A/B/C datasheet ratings and ordering information: VCEO 60 V vs 100 V |
| missed equivalent | transistor | `TIP31C-BP` | `TIP31C-BP-HF` | EQUIVALENT | 0.3000 | 414 | Micro Commercial (MCC) TIP31/A/B/C datasheet ratings and ordering information: "-HF" suffix only adds halogen-free; same device, bulk packing |
| missed equivalent | transistor | `TIP31A-BP` | `TIP31A-BP-HF` | EQUIVALENT | 0.3000 | 415 | Micro Commercial (MCC) TIP31/A/B/C datasheet ratings and ordering information: "-HF" suffix only adds halogen-free; same device |
| false equivalence | transistor | `TIP41` | `TIP41A` | NOT_EQUIVALENT | 0.9863 | 417 | Micro Commercial (MCC) TIP41/A/B/C datasheet ratings and ordering information: VCEO 40 V vs 60 V |
| false equivalence | transistor | `TIP41B` | `TIP41C` | NOT_EQUIVALENT | 0.9863 | 418 | Micro Commercial (MCC) TIP41/A/B/C datasheet ratings and ordering information: VCEO 80 V vs 100 V |
| false equivalence | transistor | `TIP41A` | `TIP41C` | NOT_EQUIVALENT | 0.9863 | 419 | Micro Commercial (MCC) TIP41/A/B/C datasheet ratings and ordering information: VCEO 60 V vs 100 V |
| missed equivalent | transistor | `TIP41C-BP` | `TIP41C-BP-HF` | EQUIVALENT | 0.3000 | 420 | Micro Commercial (MCC) TIP41/A/B/C datasheet ratings and ordering information: "-HF" suffix only adds halogen-free; same device, bulk packing |
| missed equivalent | transistor | `TIP41A-BP` | `TIP41A-BP-HF` | EQUIVALENT | 0.3000 | 421 | Micro Commercial (MCC) TIP41/A/B/C datasheet ratings and ordering information: "-HF" suffix only adds halogen-free; same device |
| missed equivalent | transistor | `TIP42C-BP` | `TIP42C-BP-HF` | EQUIVALENT | 0.3000 | 423 | Micro Commercial (MCC) TIP42 series (PNP, IC -6 A): "-HF" suffix only adds halogen-free, same bulk device |
| missed equivalent | transistor | `TIP122-BP` | `TIP122-BP-HF` | EQUIVALENT | 0.0000 | 424 | Micro Commercial (MCC) TIP122 (NPN Darlington 100 V 5 A, TO-220): "-HF" suffix only adds halogen-free; same device |
| missed equivalent | voltage_regulator | `BD33IA5WEFJ-E2` | `BD33IA5WEFJ` | EQUIVALENT | 0.0000 | 441 | Rohm BDxxIA5WEFJ (0.5 A LDO, HTSOP-J8, output code table; mirror on docs.rs-online.com): ordering code ends -E2 = embossed tape reel; base type identical (HTSOP-J8, 3.3 V, 0.5 A) |
| missed equivalent | voltage_regulator | `LT3083EDF#PBF` | `LT3083EDF#TRPBF` | EQUIVALENT | 0.0000 | 443 | Linear Technology LT3083 order information: lead free finish part vs the same part in tape and reel, same package/temperature |
| missed equivalent | voltage_regulator | `LT3083ET#PBF` | `LT3083ET#TRPBF` | EQUIVALENT | 0.0000 | 444 | Linear Technology LT3083 order information: lead free finish part vs the same part in tape and reel, same package/temperature |
| missed equivalent | voltage_regulator | `LT3083IFE#PBF` | `LT3083IFE#TRPBF` | EQUIVALENT | 0.0000 | 445 | Linear Technology LT3083 order information: lead free finish part vs the same part in tape and reel, same package/temperature |
| missed equivalent | voltage_regulator | `LT3083EQ#PBF` | `LT3083EQ` | EQUIVALENT | 0.0000 | 446 | Linear Technology LT3083 order information: lead-free finish (#PBF) vs lead-based finish, same 5-lead DD-PAK, -40 to 125 C |
| missed equivalent | voltage_regulator | `LT3083ET` | `LT3083ET#TR` | EQUIVALENT | 0.0000 | 447 | Linear Technology LT3083 order information: lead based finish vs its tape and reel version, same TO-220 |
| missed equivalent | voltage_regulator | `LM317S` | `LM317SX` | EQUIVALENT | 0.3429 | 453 | National Semiconductor LM117/LM317 ordering information: TO-263: 45 units/rail vs 500 units tape and reel, same part |
| missed equivalent | voltage_regulator | `LM317EMP` | `LM317EMPX` | EQUIVALENT | 0.3556 | 454 | National Semiconductor LM117/LM317 ordering information: SOT-223: 1k vs 2k units tape and reel, same part |
| missed equivalent | voltage_regulator | `LM317AEMP` | `LM317AEMPX` | EQUIVALENT | 0.3600 | 455 | National Semiconductor LM117/LM317 ordering information: SOT-223 A grade: 1k vs 2k units reel |
| false equivalence | transistor | `BD135` | `BD139` | NOT_EQUIVALENT | 0.9863 | 27 | ST BD135/136/139/140 ratings: BD135/BD139 NPN, BD136/BD140 PNP; VCEO 45 V (BD135/136) vs 80 V (BD139/140); -16 order codes are hFE group 100-250 vs 40-250 ungrouped |
| false equivalence | transistor | `BD135` | `BD135-16` | NOT_EQUIVALENT | 0.9562 | 28 | ST BD135/136/139/140 ratings: BD135/BD139 NPN, BD136/BD140 PNP; VCEO 45 V (BD135/136) vs 80 V (BD139/140); -16 order codes are hFE group 100-250 vs 40-250 ungrouped |
| false equivalence | transistor | `BD139` | `BD139-10` | NOT_EQUIVALENT | 0.9562 | 29 | ST BD135/136/139/140 ratings: BD135/BD139 NPN, BD136/BD140 PNP; VCEO 45 V (BD135/136) vs 80 V (BD139/140); -16 order codes are hFE group 100-250 vs 40-250 ungrouped |
| false equivalence | transistor | `BD136` | `BD136-16` | NOT_EQUIVALENT | 0.9562 | 31 | ST BD135/136/139/140 ratings: BD135/BD139 NPN, BD136/BD140 PNP; VCEO 45 V (BD135/136) vs 80 V (BD139/140); -16 order codes are hFE group 100-250 vs 40-250 ungrouped |
| false equivalence | transistor | `BD136` | `BD140` | NOT_EQUIVALENT | 0.9863 | 34 | ST BD135/136/139/140 ratings: BD135/BD139 NPN, BD136/BD140 PNP; VCEO 45 V (BD135/136) vs 80 V (BD139/140); -16 order codes are hFE group 100-250 vs 40-250 ungrouped |
| false equivalence | transistor | `BC549CTA` | `BC550CTA` | NOT_EQUIVALENT | 0.9863 | 106 | Max ratings: NPN VCEO BC546 65 V, BC547/BC550 45 V, BC548/BC549 30 V |
| false equivalence | transistor | `BC547CBU` | `BC550CBU` | NOT_EQUIVALENT | 1.0000 | 115 | BC549/BC550 are low-noise types (noise figure spec) with VEBO 5 V; BC547 has VEBO 6 V and no noise figure limit; BC548 vs BC549 same VCEO 30 V |
| false equivalence | transistor | `BC548CTA` | `BC549CTA` | NOT_EQUIVALENT | 1.0000 | 116 | BC549/BC550 are low-noise types (noise figure spec) with VEBO 5 V; BC547 has VEBO 6 V and no noise figure limit; BC548 vs BC549 same VCEO 30 V |
| missed equivalent | transistor | `TIP42C` | `TIP42CTU` | EQUIVALENT | 0.0000 | 123 | onsemi/Fairchild TIP42C ordering table: same TO-220 PNP device, bulk vs rail only |
| false equivalence | transistor | `TIP42` | `TIP42C` | NOT_EQUIVALENT | 0.9863 | 124 | Max ratings: PNP TIP42 VCEO -40 V vs TIP42C -100 V |
| missed equivalent | voltage_regulator | `L7905CV` | `L7905CV-DG` | EQUIVALENT | 0.2800 | 28 | ST L79 Table 15 order codes: same TO-220 row (same negative output voltage and grade); only single-gauge vs dual-gauge column differs |
| missed equivalent | voltage_regulator | `L7912CV` | `L7912CV-DG` | EQUIVALENT | 0.2800 | 29 | ST L79 Table 15 order codes: same TO-220 row (same negative output voltage and grade); only single-gauge vs dual-gauge column differs |
| missed equivalent | voltage_regulator | `L7915CV` | `L7915CV-DG` | EQUIVALENT | 0.2800 | 30 | ST L79 Table 15 order codes: same TO-220 row (same negative output voltage and grade); only single-gauge vs dual-gauge column differs |
| missed equivalent | voltage_regulator | `L7908CV` | `L7908CV-DG` | EQUIVALENT | 0.2800 | 31 | ST L79 Table 15 order codes: same TO-220 row (same negative output voltage and grade); only single-gauge vs dual-gauge column differs |
| missed equivalent | voltage_regulator | `L7905ACV` | `L7905ACV-DG` | EQUIVALENT | 0.2909 | 32 | ST L79 Table 15 order codes: same TO-220 row (same negative output voltage and grade); only single-gauge vs dual-gauge column differs |
| missed equivalent | voltage_regulator | `L7912ACV` | `L7912ACV-DG` | EQUIVALENT | 0.2909 | 33 | ST L79 Table 15 order codes: same TO-220 row (same negative output voltage and grade); only single-gauge vs dual-gauge column differs |
| missed equivalent | voltage_regulator | `L7915ACV` | `L7915ACV-DG` | EQUIVALENT | 0.2909 | 34 | ST L79 Table 15 order codes: same TO-220 row (same negative output voltage and grade); only single-gauge vs dual-gauge column differs |
| missed equivalent | xvendor-opamp | `LM358ADRE4` | `LM358ADR2G` | EQUIVALENT | 0.0000 | 2 | onsemi cross-reference tool, search "LM358" (page https://www.onsemi.com/products/product-services/cross-references?search=LM358): TI LM358ADRE4 listed as Direct replacement for onsemi LM358ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM358ADE4` | `LM358ADR2G` | EQUIVALENT | 0.0000 | 3 | onsemi cross-reference tool, search "LM358" (page https://www.onsemi.com/products/product-services/cross-references?search=LM358): TI LM358ADE4 listed as Direct replacement for onsemi LM358ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM358ADG4` | `LM358ADR2G` | EQUIVALENT | 0.0000 | 4 | onsemi cross-reference tool, search "LM358" (page https://www.onsemi.com/products/product-services/cross-references?search=LM358): TI LM358ADG4 listed as Direct replacement for onsemi LM358ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM358AMX` | `LM358ADR2G` | EQUIVALENT | 0.0000 | 5 | onsemi cross-reference tool, search "LM358" (page https://www.onsemi.com/products/product-services/cross-references?search=LM358): TI LM358AMX listed as Direct replacement for onsemi LM358ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM358AM` | `LM358ADR2G` | EQUIVALENT | 0.0000 | 6 | onsemi cross-reference tool, search "LM358" (page https://www.onsemi.com/products/product-services/cross-references?search=LM358): TI LM358AM listed as Direct replacement for onsemi LM358ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM358AD` | `LM358ADR2G` | EQUIVALENT | 0.0000 | 7 | onsemi cross-reference tool, search "LM358" (page https://www.onsemi.com/products/product-services/cross-references?search=LM358): TI LM358AD listed as Direct replacement for onsemi LM358ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM358DR` | `LM358DR2G` | EQUIVALENT | 0.7400 | 8 | onsemi cross-reference tool, search "LM358" (page https://www.onsemi.com/products/product-services/cross-references?search=LM358): TI LM358DR listed as Direct replacement for onsemi LM358DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM358DT` | `LM358DR2G` | EQUIVALENT | 0.0000 | 9 | onsemi cross-reference tool, search "LM358" (page https://www.onsemi.com/products/product-services/cross-references?search=LM358): ST LM358DT listed as Direct replacement for onsemi LM358DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM358DRG3` | `LM358DR2G` | EQUIVALENT | 0.0000 | 10 | onsemi cross-reference tool, search "LM358" (page https://www.onsemi.com/products/product-services/cross-references?search=LM358): TI LM358DRG3 listed as Direct replacement for onsemi LM358DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM358DG4` | `LM358DR2G` | EQUIVALENT | 0.0000 | 11 | onsemi cross-reference tool, search "LM358" (page https://www.onsemi.com/products/product-services/cross-references?search=LM358): TI LM358DG4 listed as Direct replacement for onsemi LM358DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM358DRE4` | `LM358DR2G` | EQUIVALENT | 0.0000 | 12 | onsemi cross-reference tool, search "LM358" (page https://www.onsemi.com/products/product-services/cross-references?search=LM358): TI LM358DRE4 listed as Direct replacement for onsemi LM358DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM358M` | `LM358DR2G` | EQUIVALENT | 0.0000 | 13 | onsemi cross-reference tool, search "LM358" (page https://www.onsemi.com/products/product-services/cross-references?search=LM358): TI LM358M listed as Direct replacement for onsemi LM358DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM358DGKRG4` | `LM358DMR2G` | EQUIVALENT | 0.0000 | 14 | onsemi cross-reference tool, search "LM358" (page https://www.onsemi.com/products/product-services/cross-references?search=LM358): TI LM358DGKRG4 listed as Direct replacement for onsemi LM358DMR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM358DGKR` | `LM358DMR2G` | EQUIVALENT | 0.7400 | 15 | onsemi cross-reference tool, search "LM358" (page https://www.onsemi.com/products/product-services/cross-references?search=LM358): TI LM358DGKR listed as Direct replacement for onsemi LM358DMR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM324PT` | `LM324ADTBR2G` | EQUIVALENT | 0.2000 | 27 | onsemi cross-reference tool, search "LM324" (page https://www.onsemi.com/products/product-services/cross-references?search=LM324): ST LM324PT listed as Direct replacement for onsemi LM324ADTBR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM324KADR` | `LM324DR2G` | EQUIVALENT | 0.2222 | 28 | onsemi cross-reference tool, search "LM324" (page https://www.onsemi.com/products/product-services/cross-references?search=LM324): TI LM324KADR listed as Direct replacement for onsemi LM324DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM324KAD` | `LM324DR2G` | EQUIVALENT | 0.2222 | 29 | onsemi cross-reference tool, search "LM324" (page https://www.onsemi.com/products/product-services/cross-references?search=LM324): TI LM324KAD listed as Direct replacement for onsemi LM324DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM324KPW` | `LM324DTBR2G` | EQUIVALENT | 0.1818 | 30 | onsemi cross-reference tool, search "LM324" (page https://www.onsemi.com/products/product-services/cross-references?search=LM324): TI LM324KPW listed as Direct replacement for onsemi LM324DTBR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM324M` | `LM324DR2G` | EQUIVALENT | 0.2222 | 31 | onsemi cross-reference tool, search "LM324" (page https://www.onsemi.com/products/product-services/cross-references?search=LM324): TI LM324M listed as Direct replacement for onsemi LM324DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM324AMX` | `LM324ADR2G` | EQUIVALENT | 0.2400 | 32 | onsemi cross-reference tool, search "LM324" (page https://www.onsemi.com/products/product-services/cross-references?search=LM324): TI LM324AMX listed as Direct replacement for onsemi LM324ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM324AD` | `LM324ADR2G` | EQUIVALENT | 0.0000 | 33 | onsemi cross-reference tool, search "LM324" (page https://www.onsemi.com/products/product-services/cross-references?search=LM324): TI LM324AD listed as Direct replacement for onsemi LM324ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM324D` | `LM324DR2G` | EQUIVALENT | 0.0000 | 34 | onsemi cross-reference tool, search "LM324" (page https://www.onsemi.com/products/product-services/cross-references?search=LM324): TI LM324D listed as Direct replacement for onsemi LM324DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM324APW` | `LM324ADTBR2G` | EQUIVALENT | 0.2000 | 35 | onsemi cross-reference tool, search "LM324" (page https://www.onsemi.com/products/product-services/cross-references?search=LM324): TI LM324APW listed as Direct replacement for onsemi LM324ADTBR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM324PW` | `LM324DTBR2G` | EQUIVALENT | 0.0000 | 36 | onsemi cross-reference tool, search "LM324" (page https://www.onsemi.com/products/product-services/cross-references?search=LM324): TI LM324PW listed as Direct replacement for onsemi LM324DTBR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM324ADRG4` | `LM324ADR2G` | EQUIVALENT | 0.3200 | 37 | onsemi cross-reference tool, search "LM324" (page https://www.onsemi.com/products/product-services/cross-references?search=LM324): TI LM324ADRG4 listed as Direct replacement for onsemi LM324ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM324DRG4` | `LM324DR2G` | EQUIVALENT | 0.0000 | 38 | onsemi cross-reference tool, search "LM324" (page https://www.onsemi.com/products/product-services/cross-references?search=LM324): TI LM324DRG4 listed as Direct replacement for onsemi LM324DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM324DT` | `LM324DR2G` | EQUIVALENT | 0.2667 | 39 | onsemi cross-reference tool, search "LM324" (page https://www.onsemi.com/products/product-services/cross-references?search=LM324): ST LM324DT listed as Direct replacement for onsemi LM324DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `1N4148W-7` | `MMSD4148T1G` | EQUIVALENT | 0.0000 | 49 | onsemi cross-reference tool, search "1N4148" (page https://www.onsemi.com/products/product-services/cross-references?search=1N4148): Diodes Inc 1N4148W-7 listed as Direct replacement for onsemi MMSD4148T1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `1N4148W-7-F` | `MMSD4148T1G` | EQUIVALENT | 0.0000 | 50 | onsemi cross-reference tool, search "1N4148" (page https://www.onsemi.com/products/product-services/cross-references?search=1N4148): Diodes Inc 1N4148W-7-F listed as Direct replacement for onsemi MMSD4148T1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `1N4148W` | `MMSD4148T1G` | EQUIVALENT | 0.0000 | 51 | onsemi cross-reference tool, search "1N4148" (page https://www.onsemi.com/products/product-services/cross-references?search=1N4148): PANJIT 1N4148W listed as Direct replacement for onsemi MMSD4148T1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `1N4148,133` | `MMSD4148T1G` | EQUIVALENT | 0.0000 | 52 | onsemi cross-reference tool, search "1N4148" (page https://www.onsemi.com/products/product-services/cross-references?search=1N4148): Nexperia 1N4148,133 listed as Direct replacement for onsemi MMSD4148T1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `1N4148WQ` | `SMMSD4148T1G` | EQUIVALENT | 0.0000 | 53 | onsemi cross-reference tool, search "1N4148" (page https://www.onsemi.com/products/product-services/cross-references?search=1N4148): Yangzhou Yangjie 1N4148WQ listed as Direct replacement for onsemi SMMSD4148T1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `1N4148WS-V-GS08` | `1N4148WS` | EQUIVALENT | 0.2133 | 54 | onsemi cross-reference tool, search "1N4148" (page https://www.onsemi.com/products/product-services/cross-references?search=1N4148): Vishay 1N4148WS-V-GS08 listed as Direct replacement for onsemi 1N4148WS with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `1N4148WS-G` | `1N4148WS` | EQUIVALENT | 0.3200 | 55 | onsemi cross-reference tool, search "1N4148" (page https://www.onsemi.com/products/product-services/cross-references?search=1N4148): TSC 1N4148WS-G listed as Direct replacement for onsemi 1N4148WS with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `1N4148WSF` | `1N4148WS` | EQUIVALENT | 0.3556 | 56 | onsemi cross-reference tool, search "1N4148" (page https://www.onsemi.com/products/product-services/cross-references?search=1N4148): Lite-On 1N4148WSF listed as Direct replacement for onsemi 1N4148WS with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `1N4148WV` | `SMMSD4148T1G` | EQUIVALENT | 0.0000 | 57 | onsemi cross-reference tool, search "1N4148" (page https://www.onsemi.com/products/product-services/cross-references?search=1N4148): Rectron 1N4148WV listed as Direct replacement for onsemi SMMSD4148T1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `L1N4148WT1G` | `MMSD4148T1G` | EQUIVALENT | 0.0000 | 58 | onsemi cross-reference tool, search "1N4148" (page https://www.onsemi.com/products/product-services/cross-references?search=1N4148): LRC L1N4148WT1G listed as Direct replacement for onsemi MMSD4148T1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM2904VQDR` | `LM2904VDR2G` | EQUIVALENT | 0.7400 | 61 | onsemi cross-reference tool, search "LM2904" (page https://www.onsemi.com/products/product-services/cross-references?search=LM2904): TI LM2904VQDR listed as Direct replacement for onsemi LM2904VDR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM2904VQDRG4` | `LM2904VDR2G` | EQUIVALENT | 0.7400 | 62 | onsemi cross-reference tool, search "LM2904" (page https://www.onsemi.com/products/product-services/cross-references?search=LM2904): TI LM2904VQDRG4 listed as Direct replacement for onsemi LM2904VDR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM2904QDRG4Q1` | `NCV2904DR2G` | EQUIVALENT | 0.0000 | 63 | onsemi cross-reference tool, search "LM2904" (page https://www.onsemi.com/products/product-services/cross-references?search=LM2904): TI LM2904QDRG4Q1 listed as Direct replacement for onsemi NCV2904DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM2904DT` | `LM2904DR2G` | EQUIVALENT | 0.0000 | 64 | onsemi cross-reference tool, search "LM2904" (page https://www.onsemi.com/products/product-services/cross-references?search=LM2904): ST LM2904DT listed as Direct replacement for onsemi LM2904DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM2904D` | `LM2904DR2G` | EQUIVALENT | 0.0000 | 65 | onsemi cross-reference tool, search "LM2904" (page https://www.onsemi.com/products/product-services/cross-references?search=LM2904): ST LM2904D listed as Direct replacement for onsemi LM2904DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `TL431CDT` | `TL431CDR2G` | EQUIVALENT | 0.0000 | 71 | onsemi cross-reference tool, search "TL431" (page https://www.onsemi.com/products/product-services/cross-references?search=TL431): ST TL431CDT listed as Direct replacement for onsemi TL431CDR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC00D,652` | `MC74HC00ADR2G` | EQUIVALENT | 0.7400 | 74 | onsemi cross-reference tool, search "74HC00" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC00): Nexperia 74HC00D,652 listed as Direct replacement for onsemi MC74HC00ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC00PW,118` | `MC74HC00ADTR2G` | EQUIVALENT | 0.7400 | 75 | onsemi cross-reference tool, search "74HC00" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC00): Nexperia 74HC00PW,118 listed as Direct replacement for onsemi MC74HC00ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC00T14-13` | `MC74HC00ADTR2G` | EQUIVALENT | 0.7400 | 76 | onsemi cross-reference tool, search "74HC00" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC00): Diodes Inc 74HC00T14-13 listed as Direct replacement for onsemi MC74HC00ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `SN74HC14QDRQ1` | `MC74HC14ADR2G-Q` | EQUIVALENT | 0.7400 | 81 | onsemi cross-reference tool, search "74HC14" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC14): TI SN74HC14QDRQ1 listed as Direct replacement for onsemi MC74HC14ADR2G-Q with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC14T14-13` | `MC74HC14ADTR2G` | EQUIVALENT | 0.7400 | 82 | onsemi cross-reference tool, search "74HC14" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC14): Diodes Inc 74HC14T14-13 listed as Direct replacement for onsemi MC74HC14ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC14PW,118` | `MC74HC14ADTR2G` | EQUIVALENT | 0.7400 | 83 | onsemi cross-reference tool, search "74HC14" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC14): Nexperia 74HC14PW,118 listed as Direct replacement for onsemi MC74HC14ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC14D,652` | `MC74HC14ADR2G` | EQUIVALENT | 0.7400 | 84 | onsemi cross-reference tool, search "74HC14" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC14): Nexperia 74HC14D,652 listed as Direct replacement for onsemi MC74HC14ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `M74HC14TTR` | `MC74HC14ADTR2G` | EQUIVALENT | 0.0000 | 86 | onsemi cross-reference tool, search "74HC14" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC14): ST M74HC14TTR listed as Direct replacement for onsemi MC74HC14ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `TC74HC14AF` | `MC74HC14ADR2G` | EQUIVALENT | 0.0000 | 87 | onsemi cross-reference tool, search "74HC14" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC14): Toshiba TC74HC14AF listed as Direct replacement for onsemi MC74HC14ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC595D,112` | `MC74HC595ADR2G` | EQUIVALENT | 0.7400 | 88 | onsemi cross-reference tool, search "74HC595" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC595): Nexperia 74HC595D,112 listed as Direct replacement for onsemi MC74HC595ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC595PW,118` | `MC74HC595ADTR2G` | EQUIVALENT | 0.7400 | 89 | onsemi cross-reference tool, search "74HC595" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC595): Nexperia 74HC595PW,118 listed as Direct replacement for onsemi MC74HC595ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `M74HC595RM13TR` | `MC74HC595ADR2G` | EQUIVALENT | 0.0000 | 91 | onsemi cross-reference tool, search "74HC595" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC595): ST M74HC595RM13TR listed as Direct replacement for onsemi MC74HC595ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `BC857BS,115` | `BC857BDW1T1G` | EQUIVALENT | 0.2667 | 93 | onsemi cross-reference tool, search "BC857" (page https://www.onsemi.com/products/product-services/cross-references?search=BC857): Nexperia BC857BS,115 listed as Direct replacement for onsemi BC857BDW1T1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `BC857BT-7-F` | `BC857BTT1G` | EQUIVALENT | 0.2545 | 94 | onsemi cross-reference tool, search "BC857" (page https://www.onsemi.com/products/product-services/cross-references?search=BC857): Diodes Inc BC857BT-7-F listed as Direct replacement for onsemi BC857BTT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `BC857SH6827XTSA1` | `BC857BDW1T1G` | EQUIVALENT | 0.1500 | 95 | onsemi cross-reference tool, search "BC857" (page https://www.onsemi.com/products/product-services/cross-references?search=BC857): Infineon BC857SH6827XTSA1 listed as Direct replacement for onsemi BC857BDW1T1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `BC857CWH6433XTMA1` | `NSVBC857CWT1G` | EQUIVALENT | 0.0000 | 96 | onsemi cross-reference tool, search "BC857" (page https://www.onsemi.com/products/product-services/cross-references?search=BC857): Infineon BC857CWH6433XTMA1 listed as Direct replacement for onsemi NSVBC857CWT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `BC857CW` | `BC857CWT1G` | EQUIVALENT | 0.2800 | 97 | onsemi cross-reference tool, search "BC857" (page https://www.onsemi.com/products/product-services/cross-references?search=BC857): Diodes Inc BC857CW listed as Direct replacement for onsemi BC857CWT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| false equivalence | xvendor-transistor | `BC857` | `BC857BLT1G` | NOT_EQUIVALENT | 0.9562 | 102 | onsemi cross-reference tool, search "BC857": Nexperia BC857 listed only as Similar for onsemi BC857BLT1G, Electrical Equivalence=Mixed (not Direct); pinout and package Yes |
| missed equivalent | xvendor-diode | `1N4007GP-E3/54` | `1N4007RLG` | EQUIVALENT | 0.0000 | 106 | onsemi cross-reference tool, search "1N4007" (page https://www.onsemi.com/products/product-services/cross-references?search=1N4007): Vishay 1N4007GP-E3/54 listed as Direct replacement for onsemi 1N4007RLG with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `1N4007G-T` | `1N4007RLG` | EQUIVALENT | 0.0000 | 107 | onsemi cross-reference tool, search "1N4007" (page https://www.onsemi.com/products/product-services/cross-references?search=1N4007): Diodes Inc 1N4007G-T listed as Direct replacement for onsemi 1N4007RLG with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM2596SX-ADJ` | `LM2596DSADJR4G` | EQUIVALENT | 0.0000 | 110 | onsemi cross-reference tool, search "LM2596" (page https://www.onsemi.com/products/product-services/cross-references?search=LM2596): TI LM2596SX-ADJ listed as Direct replacement for onsemi LM2596DSADJR4G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM2596SX-ADJ/NOPB` | `LM2596DSADJR4G` | EQUIVALENT | 0.0000 | 111 | onsemi cross-reference tool, search "LM2596" (page https://www.onsemi.com/products/product-services/cross-references?search=LM2596): TI LM2596SX-ADJ/NOPB listed as Direct replacement for onsemi LM2596DSADJR4G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `MMBT3904T-7-F-01` | `MMBT3904LT1G` | EQUIVALENT | 0.0000 | 113 | onsemi cross-reference tool, search "MMBT3904" (page https://www.onsemi.com/products/product-services/cross-references?search=MMBT3904): Diodes Inc MMBT3904T-7-F-01 listed as Direct replacement for onsemi MMBT3904LT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `MMBT3904-AU` | `SMMBT3904LT1G` | EQUIVALENT | 0.0000 | 114 | onsemi cross-reference tool, search "MMBT3904" (page https://www.onsemi.com/products/product-services/cross-references?search=MMBT3904): PANJIT MMBT3904-AU listed as Direct replacement for onsemi SMMBT3904LT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `MMBT3904,215` | `MMBT3904LT1G` | EQUIVALENT | 0.0000 | 115 | onsemi cross-reference tool, search "MMBT3904" (page https://www.onsemi.com/products/product-services/cross-references?search=MMBT3904): Nexperia MMBT3904,215 listed as Direct replacement for onsemi MMBT3904LT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `MMBT3904-7` | `MMBT3904LT1G` | EQUIVALENT | 0.0000 | 116 | onsemi cross-reference tool, search "MMBT3904" (page https://www.onsemi.com/products/product-services/cross-references?search=MMBT3904): Diodes Inc MMBT3904-7 listed as Direct replacement for onsemi MMBT3904LT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-mosfet | `BSS138N` | `BSS138LT1G` | EQUIVALENT | 0.0000 | 117 | onsemi cross-reference tool, search "BSS138" (page https://www.onsemi.com/products/product-services/cross-references?search=BSS138): Infineon BSS138N listed as Direct replacement for onsemi BSS138LT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM337T` | `LM337TG` | EQUIVALENT | 0.3429 | 118 | onsemi cross-reference tool, search "LM337" (page https://www.onsemi.com/products/product-services/cross-references?search=LM337): Analog Devices LM337T listed as Direct replacement for onsemi LM337TG with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM337KTTRG3` | `LM337D2TR4G` | EQUIVALENT | 0.0000 | 119 | onsemi cross-reference tool, search "LM337" (page https://www.onsemi.com/products/product-services/cross-references?search=LM337): TI LM337KTTRG3 listed as Direct replacement for onsemi LM337D2TR4G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM337KCE3` | `LM337BTG` | EQUIVALENT | 0.2222 | 120 | onsemi cross-reference tool, search "LM337" (page https://www.onsemi.com/products/product-services/cross-references?search=LM337): TI LM337KCE3 listed as Direct replacement for onsemi LM337BTG with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM337SP` | `LM337TG` | EQUIVALENT | 0.2857 | 121 | onsemi cross-reference tool, search "LM337" (page https://www.onsemi.com/products/product-services/cross-references?search=LM337): ST LM337SP listed as Direct replacement for onsemi LM337TG with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC74D,652` | `MC74HC74ADR2G` | EQUIVALENT | 0.7400 | 124 | onsemi cross-reference tool, search "74HC74" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC74): Nexperia 74HC74D,652 listed as Direct replacement for onsemi MC74HC74ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC74PW,112` | `MC74HC74ADTR2G` | EQUIVALENT | 0.7400 | 125 | onsemi cross-reference tool, search "74HC74" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC74): Nexperia 74HC74PW,112 listed as Direct replacement for onsemi MC74HC74ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC08PW,112` | `MC74HC08ADTR2G` | EQUIVALENT | 0.7400 | 130 | onsemi cross-reference tool, search "74HC08" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC08): Nexperia 74HC08PW,112 listed as Direct replacement for onsemi MC74HC08ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC08T14-13` | `MC74HC08ADTR2G` | EQUIVALENT | 0.7400 | 131 | onsemi cross-reference tool, search "74HC08" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC08): Diodes Inc 74HC08T14-13 listed as Direct replacement for onsemi MC74HC08ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC32PW,118` | `MC74HC32ADTR2G` | EQUIVALENT | 0.7400 | 134 | onsemi cross-reference tool, search "74HC32" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC32): Nexperia 74HC32PW,118 listed as Direct replacement for onsemi MC74HC32ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC32T14-13` | `MC74HC32ADTR2G` | EQUIVALENT | 0.7400 | 135 | onsemi cross-reference tool, search "74HC32" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC32): Diodes Inc 74HC32T14-13 listed as Direct replacement for onsemi MC74HC32ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `MMBT3906LT1HTSA1` | `MMBT3906LT1G` | EQUIVALENT | 0.0000 | 137 | onsemi cross-reference tool, search "MMBT3906" (page https://www.onsemi.com/products/product-services/cross-references?search=MMBT3906): Infineon MMBT3906LT1HTSA1 listed as Direct replacement for onsemi MMBT3906LT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `MMBT3906-AU` | `SMMBT3906LT1G` | EQUIVALENT | 0.0000 | 138 | onsemi cross-reference tool, search "MMBT3906" (page https://www.onsemi.com/products/product-services/cross-references?search=MMBT3906): PANJIT MMBT3906-AU listed as Direct replacement for onsemi SMMBT3906LT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `MMBT3906-7-F` | `MMBT3906LT1G` | EQUIVALENT | 0.0000 | 139 | onsemi cross-reference tool, search "MMBT3906" (page https://www.onsemi.com/products/product-services/cross-references?search=MMBT3906): Diodes Inc MMBT3906-7-F listed as Direct replacement for onsemi MMBT3906LT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `MMBT3906Q-7-F` | `SMMBT3906LT1G` | EQUIVALENT | 0.0000 | 140 | onsemi cross-reference tool, search "MMBT3906" (page https://www.onsemi.com/products/product-services/cross-references?search=MMBT3906): Diodes Inc MMBT3906Q-7-F listed as Direct replacement for onsemi SMMBT3906LT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `MMBT3906` | `MMBT3906LT1G` | EQUIVALENT | 0.0000 | 141 | onsemi cross-reference tool, search "MMBT3906" (page https://www.onsemi.com/products/product-services/cross-references?search=MMBT3906): Micro Commercial MMBT3906 listed as Direct replacement for onsemi MMBT3906LT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `BC817K40E6359HTMA1` | `BC817-40LT3G` | EQUIVALENT | 0.0000 | 143 | onsemi cross-reference tool, search "BC817" (page https://www.onsemi.com/products/product-services/cross-references?search=BC817): Infineon BC817K40E6359HTMA1 listed as Direct replacement for onsemi BC817-40LT3G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `BC817K40WH6327XTSA1` | `BC817-40WT1G` | EQUIVALENT | 0.1895 | 144 | onsemi cross-reference tool, search "BC817" (page https://www.onsemi.com/products/product-services/cross-references?search=BC817): Infineon BC817K40WH6327XTSA1 listed as Direct replacement for onsemi BC817-40WT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `BC817-40,235` | `BC817-40LT1G` | EQUIVALENT | 0.0000 | 145 | onsemi cross-reference tool, search "BC817" (page https://www.onsemi.com/products/product-services/cross-references?search=BC817): Nexperia BC817-40,235 listed as Direct replacement for onsemi BC817-40LT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `SS14-M3/61T` | `SS14` | EQUIVALENT | 0.1455 | 152 | onsemi cross-reference tool, search "SS14" (page https://www.onsemi.com/products/product-services/cross-references?search=SS14): Vishay SS14-M3/61T listed as Direct replacement for onsemi SS14 with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `SS14A` | `SS14` | EQUIVALENT | 0.3200 | 153 | onsemi cross-reference tool, search "SS14" (page https://www.onsemi.com/products/product-services/cross-references?search=SS14): Yangzhou Yangjie SS14A listed as Direct replacement for onsemi SS14 with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM2903DR` | `LM2903DR2G` | EQUIVALENT | 0.0000 | 155 | onsemi cross-reference tool, search "LM2903" (page https://www.onsemi.com/products/product-services/cross-references?search=LM2903): ST LM2903DR listed as Direct replacement for onsemi LM2903DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM833DR` | `LM833DR2G` | EQUIVALENT | 0.3111 | 157 | onsemi cross-reference tool, search "LM833" (page https://www.onsemi.com/products/product-services/cross-references?search=LM833): TI LM833DR listed as Direct replacement for onsemi LM833DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM833MM/NOPB` | `LM833DR2G` | EQUIVALENT | 0.0000 | 158 | onsemi cross-reference tool, search "LM833" (page https://www.onsemi.com/products/product-services/cross-references?search=LM833): TI LM833MM/NOPB listed as Direct replacement for onsemi LM833DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM833DT` | `LM833DR2G` | EQUIVALENT | 0.2667 | 159 | onsemi cross-reference tool, search "LM833" (page https://www.onsemi.com/products/product-services/cross-references?search=LM833): ST LM833DT listed as Direct replacement for onsemi LM833DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `MC34063ABD-TR` | `MC34063ADR2G` | EQUIVALENT | 0.0000 | 162 | onsemi cross-reference tool, search "MC34063" (page https://www.onsemi.com/products/product-services/cross-references?search=MC34063): ST MC34063ABD-TR listed as Direct replacement for onsemi MC34063ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `MC34063AD` | `MC34063ADG` | EQUIVALENT | 0.0000 | 163 | onsemi cross-reference tool, search "MC34063" (page https://www.onsemi.com/products/product-services/cross-references?search=MC34063): TI MC34063AD listed as Direct replacement for onsemi MC34063ADG with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `MC34063ADR` | `MC34063ADR2G` | EQUIVALENT | 0.0000 | 164 | onsemi cross-reference tool, search "MC34063" (page https://www.onsemi.com/products/product-services/cross-references?search=MC34063): TI MC34063ADR listed as Direct replacement for onsemi MC34063ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC125PW,118` | `MC74HC125ADTR2G` | EQUIVALENT | 0.7400 | 165 | onsemi cross-reference tool, search "74HC125" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC125): Nexperia 74HC125PW,118 listed as Direct replacement for onsemi MC74HC125ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC125D,652` | `MC74HC125ADR2G` | EQUIVALENT | 0.7400 | 166 | onsemi cross-reference tool, search "74HC125" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC125): Nexperia 74HC125D,652 listed as Direct replacement for onsemi MC74HC125ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC125T14-13` | `MC74HC125ADTR2G` | EQUIVALENT | 0.7400 | 167 | onsemi cross-reference tool, search "74HC125" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC125): Diodes Inc 74HC125T14-13 listed as Direct replacement for onsemi MC74HC125ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM317MQDCYR` | `LM317MBSTT3G` | EQUIVALENT | 0.2000 | 169 | onsemi cross-reference tool, search "LM317" (page https://www.onsemi.com/products/product-services/cross-references?search=LM317): TI LM317MQDCYR listed as Direct replacement for onsemi LM317MBSTT3G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM317LD13TR-E` | `LM317LBDR2G` | EQUIVALENT | 0.2154 | 170 | onsemi cross-reference tool, search "LM317" (page https://www.onsemi.com/products/product-services/cross-references?search=LM317): ST LM317LD13TR-E listed as Direct replacement for onsemi LM317LBDR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM317LZ` | `LM317LZG` | EQUIVALENT | 0.3500 | 171 | onsemi cross-reference tool, search "LM317" (page https://www.onsemi.com/products/product-services/cross-references?search=LM317): ST LM317LZ listed as Direct replacement for onsemi LM317LZG with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM317LD13TR` | `LM317LDR2G` | EQUIVALENT | 0.2545 | 172 | onsemi cross-reference tool, search "LM317" (page https://www.onsemi.com/products/product-services/cross-references?search=LM317): ST LM317LD13TR listed as Direct replacement for onsemi LM317LDR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM317KC` | `LM317TG` | EQUIVALENT | 0.0000 | 173 | onsemi cross-reference tool, search "LM317" (page https://www.onsemi.com/products/product-services/cross-references?search=LM317): TI LM317KC listed as Direct replacement for onsemi LM317TG with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM317MDT` | `LM317MDTG` | EQUIVALENT | 0.3556 | 174 | onsemi cross-reference tool, search "LM317" (page https://www.onsemi.com/products/product-services/cross-references?search=LM317): ST LM317MDT listed as Direct replacement for onsemi LM317MDTG with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM317LCLPR` | `LM317LZRAG` | EQUIVALENT | 0.2400 | 175 | onsemi cross-reference tool, search "LM317" (page https://www.onsemi.com/products/product-services/cross-references?search=LM317): TI LM317LCLPR listed as Direct replacement for onsemi LM317LZRAG with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM317MDCY` | `LM317MBSTT3G` | EQUIVALENT | 0.2000 | 176 | onsemi cross-reference tool, search "LM317" (page https://www.onsemi.com/products/product-services/cross-references?search=LM317): TI LM317MDCY listed as Direct replacement for onsemi LM317MBSTT3G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM317LCD` | `LM317LDR2G` | EQUIVALENT | 0.2400 | 177 | onsemi cross-reference tool, search "LM317" (page https://www.onsemi.com/products/product-services/cross-references?search=LM317): TI LM317LCD listed as Direct replacement for onsemi LM317LDR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM317MDT-TR` | `LM317MDTRKG` | EQUIVALENT | 0.2909 | 178 | onsemi cross-reference tool, search "LM317" (page https://www.onsemi.com/products/product-services/cross-references?search=LM317): ST LM317MDT-TR listed as Direct replacement for onsemi LM317MDTRKG with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM317LIDR` | `LM317LBDR2G` | EQUIVALENT | 0.2909 | 180 | onsemi cross-reference tool, search "LM317" (page https://www.onsemi.com/products/product-services/cross-references?search=LM317): TI LM317LIDR listed as Direct replacement for onsemi LM317LBDR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM317LZ/NOPB` | `LM317LBZG` | EQUIVALENT | 0.2000 | 181 | onsemi cross-reference tool, search "LM317" (page https://www.onsemi.com/products/product-services/cross-references?search=LM317): TI LM317LZ/NOPB listed as Direct replacement for onsemi LM317LBZG with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM317S/NOPB` | `LM317D2TR4G` | EQUIVALENT | 0.0000 | 182 | onsemi cross-reference tool, search "LM317" (page https://www.onsemi.com/products/product-services/cross-references?search=LM317): TI LM317S/NOPB listed as Direct replacement for onsemi LM317D2TR4G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM317T/NOPB` | `LM317TG` | EQUIVALENT | 0.0000 | 183 | onsemi cross-reference tool, search "LM317" (page https://www.onsemi.com/products/product-services/cross-references?search=LM317): TI LM317T/NOPB listed as Direct replacement for onsemi LM317TG with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM317AT` | `LM317BTG` | EQUIVALENT | 0.0000 | 184 | onsemi cross-reference tool, search "LM317" (page https://www.onsemi.com/products/product-services/cross-references?search=LM317): TI LM317AT listed as Direct replacement for onsemi LM317BTG with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `BAT54,235` | `BAT54LT1G` | EQUIVALENT | 0.2222 | 195 | onsemi cross-reference tool, search "BAT54" (page https://www.onsemi.com/products/product-services/cross-references?search=BAT54): Nexperia BAT54,235 listed as Direct replacement for onsemi BAT54LT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `BAT54W,115` | `BAT54WT1G` | EQUIVALENT | 0.2800 | 196 | onsemi cross-reference tool, search "BAT54" (page https://www.onsemi.com/products/product-services/cross-references?search=BAT54): Nexperia BAT54W,115 listed as Direct replacement for onsemi BAT54WT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `BAT54CQ-7-F` | `SBAT54CLT1G` | EQUIVALENT | 0.0000 | 197 | onsemi cross-reference tool, search "BAT54" (page https://www.onsemi.com/products/product-services/cross-references?search=BAT54): Diodes Inc BAT54CQ-7-F listed as Direct replacement for onsemi SBAT54CLT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `BAT54C-E3-08` | `BAT54CLT1G` | EQUIVALENT | 0.2000 | 198 | onsemi cross-reference tool, search "BAT54" (page https://www.onsemi.com/products/product-services/cross-references?search=BAT54): Vishay BAT54C-E3-08 listed as Direct replacement for onsemi BAT54CLT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `BAT54SQ-7-F` | `SBAT54SLT1G` | EQUIVALENT | 0.0000 | 199 | onsemi cross-reference tool, search "BAT54" (page https://www.onsemi.com/products/product-services/cross-references?search=BAT54): Diodes Inc BAT54SQ-7-F listed as Direct replacement for onsemi SBAT54SLT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `BAT54` | `BAT54LT1G` | EQUIVALENT | 0.0000 | 200 | onsemi cross-reference tool, search "BAT54" (page https://www.onsemi.com/products/product-services/cross-references?search=BAT54): PANJIT BAT54 listed as Direct replacement for onsemi BAT54LT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `BAT54CW` | `BAT54CWT1G` | EQUIVALENT | 0.2800 | 201 | onsemi cross-reference tool, search "BAT54" (page https://www.onsemi.com/products/product-services/cross-references?search=BAT54): PANJIT BAT54CW listed as Direct replacement for onsemi BAT54CWT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `BAT54S-HE3-08` | `BAT54SLT1G` | EQUIVALENT | 0.0000 | 202 | onsemi cross-reference tool, search "BAT54" (page https://www.onsemi.com/products/product-services/cross-references?search=BAT54): Vishay BAT54S-HE3-08 listed as Direct replacement for onsemi BAT54SLT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `BAT54CWT-TP` | `BAT54CWT1G` | EQUIVALENT | 0.2909 | 203 | onsemi cross-reference tool, search "BAT54" (page https://www.onsemi.com/products/product-services/cross-references?search=BAT54): Micro Commercial BAT54CWT-TP listed as Direct replacement for onsemi BAT54CWT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `BAT54CFILM` | `BAT54CLT1G` | EQUIVALENT | 0.2400 | 204 | onsemi cross-reference tool, search "BAT54" (page https://www.onsemi.com/products/product-services/cross-references?search=BAT54): ST BAT54CFILM listed as Direct replacement for onsemi BAT54CLT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `BAT54APBF` | `BAT54ALT1G` | EQUIVALENT | 0.2400 | 205 | onsemi cross-reference tool, search "BAT54" (page https://www.onsemi.com/products/product-services/cross-references?search=BAT54): Infineon BAT54APBF listed as Direct replacement for onsemi BAT54ALT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `TBAT54S,LM` | `BAT54SLT1G` | EQUIVALENT | 0.0000 | 206 | onsemi cross-reference tool, search "BAT54" (page https://www.onsemi.com/products/product-services/cross-references?search=BAT54): Toshiba TBAT54S,LM listed as Direct replacement for onsemi BAT54SLT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `BAT54S,215` | `BAT54SLT1G` | EQUIVALENT | 0.0000 | 207 | onsemi cross-reference tool, search "BAT54" (page https://www.onsemi.com/products/product-services/cross-references?search=BAT54): NXP BAT54S,215 listed as Direct replacement for onsemi BAT54SLT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM393ADT` | `LM393DR2G` | EQUIVALENT | 0.3000 | 213 | onsemi cross-reference tool, search "LM393" (page https://www.onsemi.com/products/product-services/cross-references?search=LM393): ST LM393ADT listed as Direct replacement for onsemi LM393DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM393M` | `LM393DR2G` | EQUIVALENT | 0.3333 | 214 | onsemi cross-reference tool, search "LM393" (page https://www.onsemi.com/products/product-services/cross-references?search=LM393): TI LM393M listed as Direct replacement for onsemi LM393DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM393MX` | `LM393DR2G` | EQUIVALENT | 0.2857 | 215 | onsemi cross-reference tool, search "LM393" (page https://www.onsemi.com/products/product-services/cross-references?search=LM393): TI LM393MX listed as Direct replacement for onsemi LM393DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM393ADRG4` | `LM393DR2G` | EQUIVALENT | 0.2400 | 216 | onsemi cross-reference tool, search "LM393" (page https://www.onsemi.com/products/product-services/cross-references?search=LM393): TI LM393ADRG4 listed as Direct replacement for onsemi LM393DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC245D,652` | `MC74HC245ADWR2G` | EQUIVALENT | 0.7400 | 219 | onsemi cross-reference tool, search "74HC245" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC245): Nexperia 74HC245D,652 listed as Direct replacement for onsemi MC74HC245ADWR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC245PW` | `MC74HC245ADTR2G` | EQUIVALENT | 0.7400 | 220 | onsemi cross-reference tool, search "74HC245" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC245): Nexperia 74HC245PW listed as Direct replacement for onsemi MC74HC245ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `BAV99-TP` | `BAV99LT1G` | EQUIVALENT | 0.0000 | 223 | onsemi cross-reference tool, search "BAV99" (page https://www.onsemi.com/products/product-services/cross-references?search=BAV99): Micro Commercial BAV99-TP listed as Direct replacement for onsemi BAV99LT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `BAV99-7-F` | `BAV99LT1G` | EQUIVALENT | 0.0000 | 224 | onsemi cross-reference tool, search "BAV99" (page https://www.onsemi.com/products/product-services/cross-references?search=BAV99): Diodes Inc BAV99-7-F listed as Direct replacement for onsemi BAV99LT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `BAV99,235` | `BAV99LT1G` | EQUIVALENT | 0.0000 | 225 | onsemi cross-reference tool, search "BAV99" (page https://www.onsemi.com/products/product-services/cross-references?search=BAV99): Nexperia BAV99,235 listed as Direct replacement for onsemi BAV99LT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `BAV99-13-F` | `BAV99LT1G` | EQUIVALENT | 0.0000 | 226 | onsemi cross-reference tool, search "BAV99" (page https://www.onsemi.com/products/product-services/cross-references?search=BAV99): Diodes Inc BAV99-13-F listed as Direct replacement for onsemi BAV99LT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `BAV99-AU` | `SBAV99LT1G` | EQUIVALENT | 0.0000 | 227 | onsemi cross-reference tool, search "BAV99" (page https://www.onsemi.com/products/product-services/cross-references?search=BAV99): PANJIT BAV99-AU listed as Direct replacement for onsemi SBAV99LT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `BAV99E6706HTSA1` | `SBAV99LT1G` | EQUIVALENT | 0.0000 | 228 | onsemi cross-reference tool, search "BAV99" (page https://www.onsemi.com/products/product-services/cross-references?search=BAV99): Infineon BAV99E6706HTSA1 listed as Direct replacement for onsemi SBAV99LT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `BAV99-E3-08` | `SBAV99LT1G` | EQUIVALENT | 0.0000 | 229 | onsemi cross-reference tool, search "BAV99" (page https://www.onsemi.com/products/product-services/cross-references?search=BAV99): Vishay BAV99-E3-08 listed as Direct replacement for onsemi SBAV99LT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM1117MPX-3.3/NOPB` | `NCP1117ST33T3G` | EQUIVALENT | 0.0000 | 232 | onsemi cross-reference tool, search "LM1117" (page https://www.onsemi.com/products/product-services/cross-references?search=LM1117): TI LM1117MPX-3.3/NOPB listed as Direct replacement for onsemi NCP1117ST33T3G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `SN74HC04IPWRG4Q1` | `MC74HC04ADTR2G-Q` | EQUIVALENT | 0.7400 | 235 | onsemi cross-reference tool, search "74HC04" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC04): TI SN74HC04IPWRG4Q1 listed as Direct replacement for onsemi MC74HC04ADTR2G-Q with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC04PW,118` | `MC74HC04ADTR2G` | EQUIVALENT | 0.7400 | 236 | onsemi cross-reference tool, search "74HC04" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC04): Nexperia 74HC04PW,118 listed as Direct replacement for onsemi MC74HC04ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC04D,652` | `MC74HC04ADR2G` | EQUIVALENT | 0.7400 | 237 | onsemi cross-reference tool, search "74HC04" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC04): Nexperia 74HC04D,652 listed as Direct replacement for onsemi MC74HC04ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC04T14-13` | `MC74HC04ADTR2G` | EQUIVALENT | 0.7400 | 238 | onsemi cross-reference tool, search "74HC04" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC04): Diodes Inc 74HC04T14-13 listed as Direct replacement for onsemi MC74HC04ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC138D,653` | `MC74HC138ADR2G` | EQUIVALENT | 0.7400 | 241 | onsemi cross-reference tool, search "74HC138" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC138): Nexperia 74HC138D,653 listed as Direct replacement for onsemi MC74HC138ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `SN74HC138DR/BKN` | `MC74HC138ADR2G` | EQUIVALENT | 0.7400 | 242 | onsemi cross-reference tool, search "74HC138" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC138): TI SN74HC138DR/BKN listed as Direct replacement for onsemi MC74HC138ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `BC337-16` | `BC33716BU` | EQUIVALENT | 0.0000 | 245 | onsemi cross-reference tool, search "BC337" (page https://www.onsemi.com/products/product-services/cross-references?search=BC337): Toshiba BC337-16 listed as Direct replacement for onsemi BC33716BU with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `BC337-16` | `BC33740BU` | EQUIVALENT | 0.0000 | 246 | onsemi cross-reference tool, search "BC337" (page https://www.onsemi.com/products/product-services/cross-references?search=BC337): Diotec BC337-16 listed as Direct replacement for onsemi BC33740BU with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `BC337-25BK` | `BC33725BU` | EQUIVALENT | 0.3200 | 247 | onsemi cross-reference tool, search "BC337" (page https://www.onsemi.com/products/product-services/cross-references?search=BC337): Diotec BC337-25BK listed as Direct replacement for onsemi BC33725BU with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `1N4733A-TR` | `1N4733ATR` | EQUIVALENT | 0.0000 | 249 | onsemi cross-reference tool, search "1N4733" (page https://www.onsemi.com/products/product-services/cross-references?search=1N4733): Vishay 1N4733A-TR listed as Direct replacement for onsemi 1N4733ATR with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `1N4733A,113` | `1N4733ATR` | EQUIVALENT | 0.2545 | 250 | onsemi cross-reference tool, search "1N4733" (page https://www.onsemi.com/products/product-services/cross-references?search=1N4733): Nexperia 1N4733A,113 listed as Direct replacement for onsemi 1N4733ATR with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `M74HC165RM13TR` | `MC74HC165ADR2G` | EQUIVALENT | 0.0000 | 254 | onsemi cross-reference tool, search "74HC165" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC165): ST M74HC165RM13TR listed as Direct replacement for onsemi MC74HC165ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC165PW,112` | `MC74HC165ADTR2G` | EQUIVALENT | 0.7400 | 255 | onsemi cross-reference tool, search "74HC165" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC165): Nexperia 74HC165PW,112 listed as Direct replacement for onsemi MC74HC165ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| false equivalence | resistor | `CRCW0805562RJNEA` | `CRCW0805562RFKEA` | NOT_EQUIVALENT | 0.9763 | 12 | Vishay CRCW: tolerance J=5%/N=200ppm vs F=1%/K=100ppm |
| false equivalence | resistor | `ERJ-3EKF1002V` | `ERJ-3RBD1002V` | NOT_EQUIVALENT | 0.9920 | 23 | Panasonic: tolerance F=1% (3EK) vs D=0.5% (3R series, TCR B=50ppm) |
| false equivalence | resistor | `ERJ-3RBD1002V` | `ERJ-3RED1002V` | NOT_EQUIVALENT | 1.0000 | 24 | Panasonic ERJ3R: TCR code B=+-50ppm vs E=+-100ppm |
| false equivalence | diode | `1N4001` | `1N4004` | NOT_EQUIVALENT | 0.9857 | 64 | VRRM 50 V vs 400 V (ON Semi 1N4001/D maximum ratings) |
| false equivalence | diode | `1N4004` | `1N4007` | NOT_EQUIVALENT | 0.9857 | 65 | VRRM 400 V vs 1000 V (ON Semi 1N4001/D maximum ratings) |
| false equivalence | diode | `1N4002` | `1N4003` | NOT_EQUIVALENT | 0.9857 | 66 | VRRM 100 V vs 200 V (ON Semi 1N4001/D maximum ratings) |
| false equivalence | diode | `1N4005` | `1N4006` | NOT_EQUIVALENT | 0.9857 | 67 | VRRM 600 V vs 800 V (ON Semi 1N4001/D maximum ratings) |
| false equivalence | diode | `1N4001` | `1N4007` | NOT_EQUIVALENT | 0.9857 | 68 | VRRM 50 V vs 1000 V (ON Semi 1N4001/D maximum ratings) |
| false equivalence | diode | `1N5817` | `1N5819` | NOT_EQUIVALENT | 0.9857 | 69 | VRRM 20 V vs 40 V |
| false equivalence | diode | `1N5818` | `1N5819` | NOT_EQUIVALENT | 0.9857 | 70 | VRRM 30 V vs 40 V |
| false equivalence | transistor | `TIP31AG` | `TIP31BG` | NOT_EQUIVALENT | 0.9863 | 159 | Vceo 60 V vs 80 V |
| false equivalence | transistor | `TIP31BG` | `TIP31CG` | NOT_EQUIVALENT | 0.9863 | 160 | Vceo 80 V vs 100 V |
| false equivalence | transistor | `TIP32G` | `TIP32AG` | NOT_EQUIVALENT | 0.9863 | 161 | Vceo 40 V vs 60 V |
| false equivalence | transistor | `TIP31G` | `TIP31CG` | NOT_EQUIVALENT | 0.9863 | 162 | Vceo 40 V vs 100 V |
| false equivalence | mosfet | `IRF510` | `IRF520` | NOT_EQUIVALENT | 0.9836 | 169 | both 100 V N-ch TO-220AB; Rds(on) 0.54 vs 0.27 ohm (IRF510 doc 91015) |
| false equivalence | mosfet | `IRF520` | `IRF530` | NOT_EQUIVALENT | 0.9836 | 170 | Rds(on) 0.27 vs 0.16 ohm, both 100 V TO-220AB (IRF520 doc 91017) |
| false equivalence | mosfet | `IRF530` | `IRF540` | NOT_EQUIVALENT | 0.9836 | 171 | Rds(on) 0.16 vs 0.077 ohm, Qg 26 vs 72 nC (IRF530 doc 91019) |
| false equivalence | mosfet | `IRF510` | `IRF540` | NOT_EQUIVALENT | 0.9836 | 172 | Rds(on) 0.54 vs 0.077 ohm (IRF510 doc 91015) |
| missed equivalent | mosfet | `IRF530PbF` | `SiHF530-GE3` | EQUIVALENT | 0.0000 | 177 | Vishay ordering table lists both as lead-free versions of IRF530/SiHF530 |
| false equivalence | mosfet | `IRF540` | `IRF540N` | NOT_EQUIVALENT | 0.9836 | 182 | Vishay IRF540 0.077 ohm vs Infineon IRF540N 44 mohm 33 A |
| missed equivalent | mosfet | `BS170` | `BS170-D26Z` | EQUIVALENT | 0.2000 | 190 | ordering table: same TO-92 device, bulk vs tape and reel |
| missed equivalent | mosfet | `BS170-D74Z` | `BS170-D75Z` | EQUIVALENT | 0.3600 | 191 | ordering table: both TO-92 ammo forming |
| false equivalence | memory | `24LC256` | `24AA256` | NOT_EQUIVALENT | 0.9562 | 192 | Device selection table: 24LC256 VCC 2.5-5.5V, 24AA256 VCC 1.8-5.5V |
| false equivalence | memory | `24LC256` | `24FC256` | NOT_EQUIVALENT | 0.9562 | 193 | Device selection table: 24LC256 400 kHz, 24FC256 1 MHz (VCC 1.8-5.5V) |
| false equivalence | memory | `24AA256` | `24FC256` | NOT_EQUIVALENT | 0.9562 | 194 | Device selection table: 24AA256 400 kHz (100 kHz below 2.5V) vs 24FC256 1 MHz |
| false equivalence | memory | `24LC512` | `24FC512` | NOT_EQUIVALENT | 0.9562 | 198 | Device selection table: 24LC512 400 kHz vs 24FC512 1 MHz |
| false equivalence | memory | `W25Q32JVSSIQ` | `W25Q32JVSSJQ` | NOT_EQUIVALENT | 1.0000 | 200 | Ordering info: I = -40..+85C, J = Industrial Plus -40..+105C |

## Asymmetric scores (score(A,B) != score(B,A))

238/3492 pairs.

| type | A | B | label | score(A,B) | score(B,A) |
|---|---|---|---|---|---|
| capacitor | `C0805C102J5GACTU` | `C0805C102K5GACTU` | NOT_EQUIVALENT | 0.7400 | 0.9975 |
| capacitor | `C0805C102J5GACTU` | `C0805C102J3GACTU` | NOT_EQUIVALENT | 0.0000 | 0.9874 |
| capacitor | `C0805C102J5GACTU` | `C0805C102J1GACTU` | NOT_EQUIVALENT | 0.9874 | 0.0000 |
| capacitor | `C0603C101J5GACTU` | `C0603C101G5GACTU` | NOT_EQUIVALENT | 0.9975 | 0.7400 |
| capacitor | `C0603C101J5GACTU` | `C0603C101J4GACTU` | NOT_EQUIVALENT | 0.0000 | 0.9874 |
| capacitor | `C0603C509C5GACTU` | `C0603C509D5GACTU` | NOT_EQUIVALENT | 0.7400 | 0.9975 |
| capacitor | `C0603C102J5GACTU` | `C0603C102J2GACTU` | NOT_EQUIVALENT | 0.9874 | 0.0000 |
| capacitor | `C0805C104K8PACTU` | `C0805C104M8PACTU` | NOT_EQUIVALENT | 0.7400 | 0.9975 |
| capacitor | `C0805C104K8PACTU` | `C0805C104K4PACTU` | NOT_EQUIVALENT | 0.9874 | 0.0000 |
| capacitor | `C0805C104K8PACTU` | `C0805C104K9PACTU` | NOT_EQUIVALENT | 0.0000 | 0.9874 |
| capacitor | `C0805C104K8PACTU` | `C0805C104K3PACTU` | NOT_EQUIVALENT | 0.9874 | 0.0000 |
| capacitor | `C0805C104K6PACTU` | `C0805C104K5PACTU` | NOT_EQUIVALENT | 0.9874 | 0.0000 |
| capacitor | `C1206C107M9PACTU` | `C1206C107M8PACTU` | NOT_EQUIVALENT | 0.9874 | 0.0000 |
| capacitor | `C0603C104K7PACTU` | `C0603C104K1PACTU` | NOT_EQUIVALENT | 0.9874 | 0.0000 |
| capacitor | `T491A475K010AT` | `T491A475M010AT` | NOT_EQUIVALENT | 0.7400 | 0.9975 |
| capacitor | `T491A475K010AT` | `T491A475K016AT` | NOT_EQUIVALENT | 0.9874 | 0.0000 |
| capacitor | `T491D226K025AT` | `T491D226K035AT` | NOT_EQUIVALENT | 0.9874 | 0.0000 |
| capacitor | `T491D106K020AT` | `T491D106K025AT` | NOT_EQUIVALENT | 0.9874 | 0.0000 |
| capacitor | `T491C475K050AT` | `T491C475K025AT` | NOT_EQUIVALENT | 0.0000 | 0.9874 |
| capacitor | `T491A226K006AT` | `T491A226K010AT` | NOT_EQUIVALENT | 0.9874 | 0.0000 |
| capacitor | `08055C103MAT2A` | `08055C103KAT2A` | NOT_EQUIVALENT | 0.9975 | 0.7400 |
| capacitor | `08055C103KAT2A` | `08055C103JAT2A` | NOT_EQUIVALENT | 0.9975 | 0.7400 |
| capacitor | `08055C103MAT2A` | `08053C103MAT2A` | NOT_EQUIVALENT | 0.0000 | 0.9874 |
| capacitor | `08055C103MAT2A` | `08051C103MAT2A` | NOT_EQUIVALENT | 0.9874 | 0.0000 |
| capacitor | `08053C104KAT2A` | `0805YC104KAT2A` | NOT_EQUIVALENT | 0.0000 | 0.9874 |
| capacitor | `06033C104KAT2A` | `0603ZC104KAT2A` | NOT_EQUIVALENT | 0.0000 | 0.9874 |
| capacitor | `08055C103MAT2A` | `08057C103MAT2A` | NOT_EQUIVALENT | 0.9874 | 0.0000 |
| capacitor | `UHE1C102MHD6` | `UHE1E102MHD6` | NOT_EQUIVALENT | 0.9874 | 0.0000 |
| capacitor | `UHE0J102MPD` | `UHE1A102MPD` | NOT_EQUIVALENT | 0.9874 | 0.0000 |
| capacitor | `UHE1J471MHD6` | `UHE1H471MHD6` | NOT_EQUIVALENT | 0.0000 | 0.9874 |
| capacitor | `UHE1C471MPD6` | `UHE1E471MPD6` | NOT_EQUIVALENT | 0.9874 | 0.0000 |
| connector | `TSW-105-07-L-S` | `TSW-105-07-T-S` | NOT_EQUIVALENT | 0.7400 | 0.9928 |
| diode | `1N4001` | `1N4002` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| diode | `1N4003` | `1N4004` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| diode | `1N4004` | `1N4005` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| diode | `1N4002` | `1N4005` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| diode | `1N4003` | `1N4005` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| diode | `1N4005` | `1N4007` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| diode | `1N4006` | `1N4007` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| diode | `1N4002` | `1N4004` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| diode | `1N4001` | `1N4005` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| diode | `1N4003` | `1N4007` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| diode | `1N4004-E3/54` | `1N4007-E3/54` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| diode | `1N4004-E3/73` | `1N4005-E3/73` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| diode | `1N5817` | `1N5818` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| diode | `1N5817-E3/54` | `1N5819-E3/54` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| diode | `1N5818-E3/73` | `1N5819-E3/73` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| diode | `BZX84C5V1LT1G` | `BZX84B5V1LT1G` | NOT_EQUIVALENT | 1.0000 | 0.7400 |
| diode | `BZX84C4V7LT1G` | `BZX84B4V7LT1G` | NOT_EQUIVALENT | 1.0000 | 0.7400 |
| diode | `BZX84C3V3LT1G` | `BZX84B3V3LT1G` | NOT_EQUIVALENT | 1.0000 | 0.7400 |
| diode | `BZX84C12LT1G` | `BZX84B12LT1G` | NOT_EQUIVALENT | 1.0000 | 0.7400 |
| led | `HLMP-4700-C0000` | `HLMP-4700-D0000` | NOT_EQUIVALENT | 0.9918 | 0.7400 |
| led | `HLMP-4740-A0000` | `HLMP-4740-AB000` | NOT_EQUIVALENT | 1.0000 | 0.7400 |
| led | `VLMY1300-GS08` | `VLMY1301-GS08` | NOT_EQUIVALENT | 0.9918 | 0.7400 |
| led | `C503B-RAS-CY0B0AA2` | `C503B-RAS-CY0Z0AA2` | NOT_EQUIVALENT | 1.0000 | 0.7400 |
| led | `C503B-RBS-CW0Z0AA2` | `C503B-RBS-CW0X0AA2` | NOT_EQUIVALENT | 1.0000 | 0.7400 |
| led | `C503B-RBN-CW0Z0AA1` | `C503B-RBN-CW0X0AA1` | NOT_EQUIVALENT | 1.0000 | 0.7400 |
| led | `C503B-RBS-CW0Z0AA1` | `C503B-RBS-CX0Y0AA1` | NOT_EQUIVALENT | 0.9918 | 0.7400 |
| led | `HSMJ-A100-R40J1` | `HSMJ-A100-Q00J1` | NOT_EQUIVALENT | 0.7400 | 0.9918 |
| led | `ASMT-URB4-YV302` | `ASMT-URB4-YU802` | NOT_EQUIVALENT | 0.7400 | 0.9918 |
| led | `XPEBWT-P1-0000-008Z7` | `XPEBWT-P1-0000-007Z7` | NOT_EQUIVALENT | 0.7400 | 0.9918 |
| led | `XPEBWT-L1-0000-00FE1` | `XPEBWT-L1-0000-00EE1` | NOT_EQUIVALENT | 0.7400 | 0.9918 |
| led | `XPEBWT-L1-0000-00FE1` | `XPEBWT-L1-0000-00CE1` | NOT_EQUIVALENT | 0.7400 | 0.9918 |
| led | `XPEBWT-L1-0000-00FE1` | `XPEBWT-L1-0000-00DE1` | NOT_EQUIVALENT | 0.7400 | 0.9918 |
| led | `XPEBWT-01-0000-00HF4` | `XPEBWT-01-0000-00GF4` | NOT_EQUIVALENT | 0.7400 | 0.9918 |
| led | `XPGDWT-B1-0000-00K8E` | `XPGDWT-B1-0000-00J8E` | NOT_EQUIVALENT | 0.7400 | 0.9918 |
| led | `XPGDWT-BS-0000-00NDV` | `XPGDWT-BS-0000-00MDV` | NOT_EQUIVALENT | 0.7400 | 0.9918 |
| led | `XMLBWT-00-0000-000PT3050` | `XMLBWT-00-0000-000PT2050` | NOT_EQUIVALENT | 0.7400 | 0.9918 |
| led | `XMLBWT-00-0000-0000U30E2` | `XMLBWT-00-0000-0000U20E2` | NOT_EQUIVALENT | 0.7400 | 0.9918 |
| memory | `24AA02` | `24LC02B` | NOT_EQUIVALENT | 0.7400 | 0.9562 |
| memory | `24AA02T` | `24LC02BT` | NOT_EQUIVALENT | 0.7400 | 0.9562 |
| memory | `24AA02-I/SN` | `24LC02B-I/SN` | NOT_EQUIVALENT | 0.7400 | 1.0000 |
| memory | `24AA128` | `24LC128` | NOT_EQUIVALENT | 0.7400 | 0.9562 |
| memory | `24AA128T` | `24LC128T` | NOT_EQUIVALENT | 0.7400 | 0.9562 |
| memory | `24LC128` | `24FC128` | NOT_EQUIVALENT | 0.9562 | 0.7400 |
| memory | `24AA128-I/ST` | `24LC128-I/ST` | NOT_EQUIVALENT | 0.7400 | 1.0000 |
| memory | `24AA1025` | `24LC1025` | NOT_EQUIVALENT | 0.7400 | 0.9562 |
| memory | `24AA1025T-I/SM` | `24LC1025T-I/SM` | NOT_EQUIVALENT | 0.7400 | 1.0000 |
| memory | `25AA010A` | `25LC010A` | NOT_EQUIVALENT | 0.7400 | 0.9562 |
| opamp | `LM358DR` | `LM2904DR` | NOT_EQUIVALENT | 0.4411 | 0.6274 |
| opamp | `LM358DR` | `LM358BIDR` | NOT_EQUIVALENT | 0.6274 | 0.4411 |
| opamp | `LM2904DR` | `LM2904VQDR` | NOT_EQUIVALENT | 0.7400 | 0.6274 |
| opamp | `TL082CDR` | `TL082MJG` | NOT_EQUIVALENT | 0.5665 | 0.7400 |
| opamp | `TL084CN` | `TL084MJ` | NOT_EQUIVALENT | 0.5665 | 0.7400 |
| opamp | `LM741` | `LM741C` | NOT_EQUIVALENT | 0.3802 | 0.5665 |
| opamp | `LM741A` | `LM741C` | NOT_EQUIVALENT | 0.3802 | 0.5665 |
| resistor | `MCR01MZPF1002` | `MCR01MZPD1002` | NOT_EQUIVALENT | 0.9920 | 0.0000 |
| resistor | `MCR01MZPF1001` | `MCR01MZPD1001` | NOT_EQUIVALENT | 0.9920 | 0.0000 |
| resistor | `MCR01MZPF1003` | `MCR01MZPD1003` | NOT_EQUIVALENT | 0.9920 | 0.0000 |
| resistor | `MCR01MZPF4701` | `MCR01MZPD4701` | NOT_EQUIVALENT | 0.9920 | 0.0000 |
| resistor | `MCR01MZPF1000` | `MCR01MZPD1000` | NOT_EQUIVALENT | 0.9920 | 0.0000 |
| resistor | `MCR01MZPF1002` | `MCR01MZPJ103` | NOT_EQUIVALENT | 0.0000 | 0.9920 |
| resistor | `MCR01MZPD1002` | `MCR01MZPJ103` | NOT_EQUIVALENT | 0.0000 | 0.9920 |
| resistor | `MCR01MZPF1001` | `MCR01MZPJ102` | NOT_EQUIVALENT | 0.0000 | 0.9920 |
| capacitor | `GRM188R71H154KAC4` | `GRM188R71H154MAC4` | NOT_EQUIVALENT | 0.7400 | 0.9975 |
| capacitor | `GRM185R61C475KE11` | `GRM185R61C475ME11` | NOT_EQUIVALENT | 0.7400 | 0.9975 |
| capacitor | `GRM185R61A475KE11` | `GRM185R61C475KE11` | NOT_EQUIVALENT | 0.9874 | 0.0000 |
| capacitor | `GRM185R60J106ME15` | `GRM185R60G106ME15` | NOT_EQUIVALENT | 0.0000 | 0.9874 |
| resistor | `RC0402FR-0710KL` | `RC0402JR-0710KL` | NOT_EQUIVALENT | 0.0000 | 0.9920 |
| resistor | `RC1210JR-07100RL` | `RC1210FR-07100RL` | NOT_EQUIVALENT | 0.9920 | 0.0000 |
| resistor | `RC0603FR-0710KP` | `RC0603JR-0710KP` | NOT_EQUIVALENT | 0.0000 | 0.9920 |
| resistor | `PTN1206E1002BBT1` | `PTN1206H1002BBT1` | NOT_EQUIVALENT | 0.7400 | 0.9842 |
| resistor | `PTN1206E1002BBT1` | `PTN1206K1002BBT1` | NOT_EQUIVALENT | 0.7400 | 0.9842 |
| resistor | `PTN1206E1002BBT1` | `PTN1206E1002DBT1` | NOT_EQUIVALENT | 0.0000 | 0.9921 |
| resistor | `PTN1206E1002BBT1` | `PTN1206E1002FBT1` | NOT_EQUIVALENT | 0.0000 | 0.9921 |
| resistor | `PTN0603E1001BBT1` | `PTN0603E1001GBT1` | NOT_EQUIVALENT | 0.0000 | 0.9921 |
| resistor | `RK73H2BTTD1003F` | `RK73H2BTTD1003D` | NOT_EQUIVALENT | 0.9920 | 0.0000 |
| resistor | `RK73H1JTTD1002F` | `RK73H1JTTD1002D` | NOT_EQUIVALENT | 0.9920 | 0.0000 |
| resistor | `MCR03EZPFX1002` | `MCR03EZPD1002` | NOT_EQUIVALENT | 0.9920 | 0.0000 |
| resistor | `MCR03EZPFX1002` | `MCR03EZPJ103` | NOT_EQUIVALENT | 0.0000 | 0.9920 |
| resistor | `CR0603-FX-1004ELF` | `CR0603-FW-1004ELF` | NOT_EQUIVALENT | 0.7400 | 0.9842 |
| resistor | `CR0603-FX-1002ELF` | `CR0603-JW-103ELF` | NOT_EQUIVALENT | 0.0000 | 0.9763 |
| resistor | `CRM2512-FX-R100ELF` | `CRM2512-JX-R100ELF` | NOT_EQUIVALENT | 0.0000 | 0.9921 |
| resistor | `CRM2512-FX-1000ELF` | `CRM2512-FW-1000ELF` | NOT_EQUIVALENT | 0.7400 | 0.9842 |
| diode | `1N5820` | `1N5821` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| diode | `1N5821` | `1N5822` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| diode | `1N5820` | `1N5822` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| transistor | `BC849B` | `BC850B` | NOT_EQUIVALENT | 0.9863 | 0.0000 |
| transistor | `BC849C` | `BC850C` | NOT_EQUIVALENT | 0.9863 | 0.0000 |
| transistor | `BC849B` | `BC850C` | NOT_EQUIVALENT | 0.7400 | 0.0000 |
| transistor | `BC856B` | `BC857B` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC857B` | `BC858B` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC856B` | `BC858B` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC857C` | `BC858B` | NOT_EQUIVALENT | 0.0000 | 0.7400 |
| transistor | `TIP32` | `TIP32C` | NOT_EQUIVALENT | 0.9863 | 0.0000 |
| transistor | `TIP32A` | `TIP32C` | NOT_EQUIVALENT | 0.9863 | 0.0000 |
| transistor | `TIP32` | `TIP32B` | NOT_EQUIVALENT | 0.9863 | 0.0000 |
| transistor | `TIP32B` | `TIP32C` | NOT_EQUIVALENT | 0.9863 | 0.0000 |
| transistor | `TIP32A` | `TIP32B` | NOT_EQUIVALENT | 0.9863 | 0.0000 |
| transistor | `TIP31` | `TIP31A` | NOT_EQUIVALENT | 0.9863 | 0.0000 |
| transistor | `TIP31B` | `TIP31C` | NOT_EQUIVALENT | 0.9863 | 0.0000 |
| transistor | `TIP31A` | `TIP31C` | NOT_EQUIVALENT | 0.9863 | 0.0000 |
| transistor | `TIP41` | `TIP41A` | NOT_EQUIVALENT | 0.9863 | 0.0000 |
| transistor | `TIP41B` | `TIP41C` | NOT_EQUIVALENT | 0.9863 | 0.0000 |
| transistor | `TIP41A` | `TIP41C` | NOT_EQUIVALENT | 0.9863 | 0.0000 |
| sensor | `LM35CZ` | `LM35DZ` | NOT_EQUIVALENT | 0.7400 | 1.0000 |
| sensor | `LM35CAZ` | `LM35CZ` | NOT_EQUIVALENT | 0.7400 | 1.0000 |
| sensor | `LM35AH` | `LM35CAH` | NOT_EQUIVALENT | 0.7400 | 1.0000 |
| sensor | `TMP117AIDRVR` | `TMP117MAIDRVR` | NOT_EQUIVALENT | 0.7400 | 1.0000 |
| sensor | `SHT35-DIS-B2.5kS` | `SHT30-DIS-B2.5kS` | NOT_EQUIVALENT | 0.7400 | 1.0000 |
| sensor | `TMP36FS` | `TMP36GS` | NOT_EQUIVALENT | 0.7400 | 1.0000 |
| transistor | `MPSA42` | `MPSA43` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BD135` | `BD139` | NOT_EQUIVALENT | 0.9863 | 0.0000 |
| transistor | `BD135` | `BD135-16` | NOT_EQUIVALENT | 0.9562 | 0.7400 |
| transistor | `BD139` | `BD139-10` | NOT_EQUIVALENT | 0.9562 | 0.7400 |
| transistor | `BD136` | `BD136-16` | NOT_EQUIVALENT | 0.9562 | 0.7400 |
| transistor | `BD136` | `BD140` | NOT_EQUIVALENT | 0.9863 | 0.0000 |
| transistor | `BC846ALT1G` | `BC847ALT1G` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC847ALT1G` | `BC848ALT1G` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC846ALT1G` | `BC848ALT1G` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC846BLT1G` | `BC848BLT1G` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC847BLT1G` | `BC848BLT1G` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC847CLT1G` | `BC848CLT1G` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC846ALT3G` | `BC847ALT3G` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `MPSA92G` | `MPSA93G` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `MPSA92RL1G` | `MPSA93RLRMG` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `MPSA92RLRA` | `MPSA93G` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC546BTA` | `BC547BTA` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC547BTA` | `BC548BTA` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC549CTA` | `BC550CTA` | NOT_EQUIVALENT | 0.9863 | 0.0000 |
| transistor | `BC546ATA` | `BC547ATA` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC547CTA` | `BC548CTA` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC546BTA` | `BC548BTA` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC547CBU` | `BC550CBU` | NOT_EQUIVALENT | 1.0000 | 0.7400 |
| transistor | `BC548CTA` | `BC549CTA` | NOT_EQUIVALENT | 1.0000 | 0.7400 |
| transistor | `TIP42` | `TIP42C` | NOT_EQUIVALENT | 0.9863 | 0.0000 |
| xvendor-opamp | `LM358DR` | `LM358DR2G` | EQUIVALENT | 0.7400 | 0.6274 |
| xvendor-opamp | `LM358DGKR` | `LM358DMR2G` | EQUIVALENT | 0.7400 | 0.5665 |
| xvendor-opamp | `LM358APW` | `LM358ADR2G` | NOT_EQUIVALENT | 0.7400 | 0.5665 |
| xvendor-opamp | `LM358AP` | `LM358ADR2G` | NOT_EQUIVALENT | 0.7400 | 0.5665 |
| xvendor-opamp | `LM358PSR` | `LM358DR2G` | NOT_EQUIVALENT | 0.7400 | 0.5665 |
| xvendor-opamp | `LM358P` | `LM358DR2G` | NOT_EQUIVALENT | 0.7400 | 0.5665 |
| xvendor-opamp | `LM358PWR` | `LM358DMR2G` | NOT_EQUIVALENT | 0.7400 | 0.5665 |
| xvendor-opamp | `LM358PW` | `LM358DMR2G` | NOT_EQUIVALENT | 0.7400 | 0.5665 |
| xvendor-opamp | `LM358ADGKR` | `LM358ADR2G` | NOT_EQUIVALENT | 0.7400 | 0.5665 |
| xvendor-opamp | `LM2904VQDR` | `LM2904VDR2G` | EQUIVALENT | 0.7400 | 0.6274 |
| xvendor-opamp | `LM2904VQDRG4` | `LM2904VDR2G` | EQUIVALENT | 0.7400 | 0.6274 |
| xvendor-opamp | `LM2904VQPWRG4` | `LM2904VDR2G` | NOT_EQUIVALENT | 0.7400 | 0.5665 |
| xvendor-opamp | `LM2904BIDR` | `LM2904VDR2G` | NOT_EQUIVALENT | 0.6274 | 0.7400 |
| xvendor-opamp | `LM2904BAIDR` | `LM2904VDR2G` | NOT_EQUIVALENT | 0.6274 | 0.7400 |
| xvendor-transistor | `BC857` | `BC857BLT1G` | NOT_EQUIVALENT | 0.9562 | 0.7400 |
| resistor | `CRCW0603562RFKEA` | `CRCW0603562RJNEA` | NOT_EQUIVALENT | 0.0000 | 0.9763 |
| resistor | `CRCW0805562RJNEA` | `CRCW0805562RFKEA` | NOT_EQUIVALENT | 0.9763 | 0.0000 |
| resistor | `RC0603FR-0756RL` | `RC0603JR-0756RL` | NOT_EQUIVALENT | 0.0000 | 0.9920 |
| resistor | `ERJ-3EKF1002V` | `ERJ-3RBD1002V` | NOT_EQUIVALENT | 0.9920 | 0.0000 |
| resistor | `ERJ-3EKF1002V` | `ERJ-3GEYJ103V` | NOT_EQUIVALENT | 0.0000 | 0.9920 |
| capacitor | `C0805C104K5RACTU` | `C0805C104M5RACTU` | NOT_EQUIVALENT | 0.7400 | 0.9975 |
| capacitor | `C0805C104K5RACTU` | `C0805C104K3RACTU` | NOT_EQUIVALENT | 0.0000 | 0.9874 |
| capacitor | `GRM188B11H102KA01D` | `GRM188B11H102MA01D` | NOT_EQUIVALENT | 0.7400 | 0.9975 |
| capacitor | `GRM188B11H102KA01D` | `GRM188B11E102KA01D` | NOT_EQUIVALENT | 0.0000 | 0.9874 |
| diode | `1N4001` | `1N4004` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| diode | `1N4004` | `1N4007` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| diode | `1N4002` | `1N4003` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| diode | `1N4005` | `1N4006` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| diode | `1N4001` | `1N4007` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| diode | `1N5817` | `1N5819` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| diode | `1N5818` | `1N5819` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| transistor | `BC546` | `BC547` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC547` | `BC548` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC546` | `BC548` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC556` | `BC557` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC557` | `BC558` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `TIP31AG` | `TIP31BG` | NOT_EQUIVALENT | 0.9863 | 0.0000 |
| transistor | `TIP31BG` | `TIP31CG` | NOT_EQUIVALENT | 0.9863 | 0.0000 |
| transistor | `TIP32G` | `TIP32AG` | NOT_EQUIVALENT | 0.9863 | 0.0000 |
| transistor | `TIP31G` | `TIP31CG` | NOT_EQUIVALENT | 0.9863 | 0.0000 |
| mosfet | `IRF510` | `IRF520` | NOT_EQUIVALENT | 0.9836 | 0.0000 |
| mosfet | `IRF520` | `IRF530` | NOT_EQUIVALENT | 0.9836 | 0.0000 |
| mosfet | `IRF530` | `IRF540` | NOT_EQUIVALENT | 0.9836 | 0.0000 |
| mosfet | `IRF510` | `IRF540` | NOT_EQUIVALENT | 0.9836 | 0.0000 |
| mosfet | `IRF540` | `IRF540N` | NOT_EQUIVALENT | 0.9836 | 0.0000 |
| memory | `24LC256` | `24AA256` | NOT_EQUIVALENT | 0.9562 | 0.7400 |
| memory | `24LC256` | `24FC256` | NOT_EQUIVALENT | 0.9562 | 0.7400 |
| memory | `24AA512` | `24LC512` | NOT_EQUIVALENT | 0.7400 | 0.9562 |
| memory | `24LC512` | `24FC512` | NOT_EQUIVALENT | 0.9562 | 0.7400 |
| opamp | `LM358` | `NE5532` | NOT_EQUIVALENT | 0.5665 | 0.7400 |
| opamp | `LM358` | `LM2904` | NOT_EQUIVALENT | 0.3802 | 0.5665 |
| opamp | `LM358P` | `LM2904P` | NOT_EQUIVALENT | 0.4411 | 0.6274 |
| opamp | `LM358P` | `NE5532P` | NOT_EQUIVALENT | 0.6274 | 0.7400 |
| resistor | `CRCW0805100KFKEA` | `CRCW0805100KJNEA` | NOT_EQUIVALENT | 0.0000 | 0.9763 |
| resistor | `CRCW1206100KFKEA` | `CRCW1206100KJNEA` | NOT_EQUIVALENT | 0.0000 | 0.9763 |
| resistor | `CRCW040210K0FKEA` | `CRCW040210K0JNEA` | NOT_EQUIVALENT | 0.0000 | 0.9763 |
| resistor | `RC0603FR-07100KL` | `RC0603JR-07100KL` | NOT_EQUIVALENT | 0.0000 | 0.9920 |
| resistor | `RC0603FR-0710KL` | `RC0603JR-0710KL` | NOT_EQUIVALENT | 0.0000 | 0.9920 |
| resistor | `RC0603FR-07100RL` | `RC0603JR-07100RL` | NOT_EQUIVALENT | 0.0000 | 0.9920 |
| resistor | `ERJ-3EKF1003V` | `ERJ-3GEYJ104V` | NOT_EQUIVALENT | 0.0000 | 0.9920 |
| resistor | `ERJ-6ENF1002V` | `ERJ-6GEYJ103V` | NOT_EQUIVALENT | 0.0000 | 0.9920 |
| capacitor | `C0805C104J5RACTU` | `C0805C104K5RACTU` | NOT_EQUIVALENT | 0.7400 | 0.9975 |
| capacitor | `C0603C104K5RACTU` | `C0603C104M5RACTU` | NOT_EQUIVALENT | 0.7400 | 0.9975 |
| capacitor | `C0402C103K4RACTU` | `C0402C103M4RACTU` | NOT_EQUIVALENT | 0.7400 | 0.9975 |
| capacitor | `C0805C106K8PACTU` | `C0805C106M8PACTU` | NOT_EQUIVALENT | 0.7400 | 0.9975 |
| capacitor | `C0603C100J5GACTU` | `C0603C100K5GACTU` | NOT_EQUIVALENT | 0.7400 | 0.9975 |
| capacitor | `C0603C101F5GACTU` | `C0603C101J5GACTU` | NOT_EQUIVALENT | 0.7400 | 0.9975 |
| capacitor | `GRM188R71H104KA93D` | `GRM188R71H104MA93D` | NOT_EQUIVALENT | 0.7400 | 0.9975 |
| capacitor | `GRM1885C1H101GA01D` | `GRM1885C1H101JA01D` | NOT_EQUIVALENT | 0.7400 | 0.9975 |
| capacitor | `GRM1885C1H101FA01D` | `GRM1885C1H101JA01D` | NOT_EQUIVALENT | 0.7400 | 0.9975 |
| capacitor | `GRM1555C1H1R0BA01D` | `GRM1555C1H1R0CA01D` | NOT_EQUIVALENT | 0.7400 | 0.9975 |
| led | `C503B-RAS-CY0B0AA1` | `C503B-RBS-CW0Z0AA1` | NOT_EQUIVALENT | 0.6711 | 0.7400 |

## 95% intervals at t=0.75 (Wilson, per type)

| type | false-equivalence | interval | recall | interval |
|---|---|---|---|---|
| capacitor | 20/145 | 9-20% | 54/70 | 66-85% |
| connector | 0/37 | 0-9% | 1/1 | 21-100% |
| diode | 45/162 | 21-35% | 43/49 | 76-94% |
| easy-cross-type | 0/440 | 0-1% | 0/0 | n/a |
| led | 7/268 | 1-5% | 33/47 | 56-81% |
| logic | 0/164 | 0-2% | 96/112 | 78-91% |
| memory | 43/151 | 22-36% | 38/47 | 67-90% |
| mosfet | 5/171 | 1-7% | 38/42 | 78-96% |
| opamp | 0/206 | 0-2% | 71/148 | 40-56% |
| resistor | 13/206 | 4-10% | 56/93 | 50-70% |
| sensor | 0/29 | 0-12% | 16/16 | 81-100% |
| transistor | 26/217 | 8-17% | 67/82 | 72-89% |
| voltage_regulator | 0/243 | 0-2% | 76/92 | 74-89% |
| xvendor-diode | 0/14 | 0-22% | 5/41 | 5-26% |
| xvendor-logic | 0/7 | 0-35% | 15/46 | 21-47% |
| xvendor-mosfet | 0/0 | n/a | 0/1 | 0-79% |
| xvendor-opamp | 0/29 | 0-12% | 0/40 | 0-9% |
| xvendor-transistor | 1/11 | 2-38% | 3/23 | 5-32% |
| xvendor-voltage_regulator | 0/14 | 0-22% | 2/28 | 2-23% |
| **ALL** | 160/2514 | 5-7% | 614/978 | 60-66% |
| **ALL excluding easy-* and xvendor-*** | 159/1999 | 7-9% | 589/799 | 71-77% |

## Exceptions thrown by the library

None.
