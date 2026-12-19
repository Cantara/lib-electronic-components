# Truth-set report

Measurement of `MPNUtils.calculateSimilarity(a, b)` against `truth-pairs.tsv`. Not a gate and not a statement about all parts: see README.md.

- false-equivalence = NOT_EQUIVALENT pairs scored >= t, out of all NOT_EQUIVALENT pairs
- recall = EQUIVALENT pairs scored >= t, out of all EQUIVALENT pairs
- the score is the one for (A, B); pairs where (B, A) differs are listed below

## Results by type

| type | rows | EQUIVALENT | NOT_EQUIVALENT | false-equiv t=0.50 | recall t=0.50 | false-equiv t=0.70 | recall t=0.70 | false-equiv t=0.75 | recall t=0.75 | false-equiv t=0.90 | recall t=0.90 |
|---|---|---|---|---|---|---|---|---|---|---|---|
| capacitor | 215 | 70 | 145 | 37/145 | 39/70 | 37/145 | 39/70 | 9/145 | 39/70 | 9/145 | 39/70 |
| diode | 211 | 49 | 162 | 51/162 | 18/49 | 51/162 | 18/49 | 45/162 | 18/49 | 36/162 | 18/49 |
| easy-cross-type | 440 | 0 | 440 | 0/440 | 0/0 | 0/440 | 0/0 | 0/440 | 0/0 | 0/440 | 0/0 |
| led | 194 | 26 | 168 | 0/168 | 0/26 | 0/168 | 0/26 | 0/168 | 0/26 | 0/168 | 0/26 |
| logic | 299 | 120 | 179 | 21/179 | 14/120 | 21/179 | 14/120 | 0/179 | 8/120 | 0/179 | 8/120 |
| memory | 198 | 47 | 151 | 57/151 | 23/47 | 57/151 | 23/47 | 43/151 | 23/47 | 43/151 | 23/47 |
| mosfet | 213 | 42 | 171 | 5/171 | 7/42 | 5/171 | 7/42 | 5/171 | 7/42 | 5/171 | 7/42 |
| opamp | 354 | 148 | 206 | 43/206 | 33/148 | 32/206 | 33/148 | 0/206 | 33/148 | 0/206 | 33/148 |
| resistor | 299 | 93 | 206 | 12/206 | 30/93 | 12/206 | 30/93 | 6/206 | 30/93 | 6/206 | 30/93 |
| transistor | 299 | 82 | 217 | 36/217 | 59/82 | 36/217 | 59/82 | 34/217 | 59/82 | 34/217 | 59/82 |
| voltage_regulator | 325 | 87 | 238 | 21/238 | 21/87 | 21/238 | 21/87 | 0/238 | 21/87 | 0/238 | 21/87 |
| xvendor-diode | 26 | 19 | 7 | 0/7 | 5/19 | 0/7 | 5/19 | 0/7 | 5/19 | 0/7 | 5/19 |
| xvendor-logic | 36 | 32 | 4 | 1/4 | 0/32 | 1/4 | 0/32 | 0/4 | 0/32 | 0/4 | 0/32 |
| xvendor-mosfet | 1 | 1 | 0 | 0/0 | 0/1 | 0/0 | 0/1 | 0/0 | 0/1 | 0/0 | 0/1 |
| xvendor-opamp | 61 | 36 | 25 | 10/25 | 4/36 | 8/25 | 4/36 | 0/25 | 0/36 | 0/25 | 0/36 |
| xvendor-transistor | 28 | 18 | 10 | 1/10 | 1/18 | 1/10 | 1/18 | 1/10 | 1/18 | 1/10 | 1/18 |
| xvendor-voltage_regulator | 15 | 10 | 5 | 0/5 | 0/10 | 0/5 | 0/10 | 0/5 | 0/10 | 0/5 | 0/10 |
| **ALL** | 3214 | 880 | 2334 | 295/2334 | 254/880 | 282/2334 | 254/880 | 143/2334 | 244/880 | 134/2334 | 244/880 |
| **ALL excluding easy-* and xvendor-*** | 2607 | 764 | 1843 | 283/1843 | 244/764 | 272/1843 | 244/764 | 142/1843 | 238/764 | 133/1843 | 238/764 |

## Misclassified at t=0.75

779 of 3214 pairs.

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
| missed equivalent | capacitor | `T491A475K010AT` | `T491A475K010AT7280` | EQUIVALENT | 0.3111 | 55 | KEMET T491 ordering: only packaging differs (blank = 7in reel vs 7280 = 13in reel); same case, capacitance, tolerance, voltage, termination |
| missed equivalent | capacitor | `T491B226K016AT` | `T491B226K016AT7280` | EQUIVALENT | 0.3111 | 56 | KEMET T491 ordering: only packaging differs (blank = 7in reel vs 7280 = 13in reel); same case, capacitance, tolerance, voltage, termination |
| missed equivalent | capacitor | `T491C106K016AT` | `T491C106K016AT7280` | EQUIVALENT | 0.3111 | 57 | KEMET T491 ordering: only packaging differs (blank = 7in reel vs 7280 = 13in reel); same case, capacitance, tolerance, voltage, termination |
| missed equivalent | capacitor | `T491D226K025AT` | `T491D226K025AT7280` | EQUIVALENT | 0.3111 | 58 | KEMET T491 ordering: only packaging differs (blank = 7in reel vs 7280 = 13in reel); same case, capacitance, tolerance, voltage, termination |
| missed equivalent | capacitor | `T491B475K025AT` | `T491B475K025AT7280` | EQUIVALENT | 0.3111 | 59 | KEMET T491 ordering: only packaging differs (blank = 7in reel vs 7280 = 13in reel); same case, capacitance, tolerance, voltage, termination |
| missed equivalent | capacitor | `T491A226K006AT` | `T491A226K006AT7280` | EQUIVALENT | 0.3111 | 60 | KEMET T491 ordering: only packaging differs (blank = 7in reel vs 7280 = 13in reel); same case, capacitance, tolerance, voltage, termination |
| missed equivalent | capacitor | `TPSB107M004R0200` | `TPSB107M004S0200` | EQUIVALENT | 0.0000 | 72 | AVX TPS ordering: only packaging code differs (R = pure tin 7in reel vs S = 13in reel); same case, capacitance, voltage, ESR |
| missed equivalent | capacitor | `TPSB476M006R0250` | `TPSB476M006S0250` | EQUIVALENT | 0.0000 | 73 | AVX TPS ordering: only packaging code differs (R = pure tin 7in reel vs S = 13in reel); same case, capacitance, voltage, ESR |
| missed equivalent | capacitor | `TPSA106M006R1500` | `TPSA106M006S1500` | EQUIVALENT | 0.0000 | 74 | AVX TPS ordering: only packaging code differs (R = pure tin 7in reel vs S = 13in reel); same case, capacitance, voltage, ESR |
| missed equivalent | capacitor | `TPSB107M004R0500` | `TPSB107M004S0500` | EQUIVALENT | 0.0000 | 75 | AVX TPS ordering: only packaging code differs (R = pure tin 7in reel vs S = 13in reel); same case, capacitance, voltage, ESR |
| missed equivalent | capacitor | `08055C103MAT2A` | `08055C103MAT4A` | EQUIVALENT | 0.3714 | 84 | AVX X7R ordering: only packaging digit differs (2 = 7in reel vs 4 = 13in reel); same size, voltage, dielectric, capacitance, tolerance |
| missed equivalent | capacitor | `06033C104KAT2A` | `06033C104KAT4A` | EQUIVALENT | 0.0000 | 85 | AVX X7R ordering: only packaging digit differs (2 = 7in reel vs 4 = 13in reel); same size, voltage, dielectric, capacitance, tolerance |
| missed equivalent | capacitor | `08055C102KAT2A` | `08055C102KAT4A` | EQUIVALENT | 0.3714 | 86 | AVX X7R ordering: only packaging digit differs (2 = 7in reel vs 4 = 13in reel); same size, voltage, dielectric, capacitance, tolerance |
| missed equivalent | capacitor | `12065C106KAT2A` | `12065C106KAT4A` | EQUIVALENT | 0.3714 | 87 | AVX X7R ordering: only packaging digit differs (2 = 7in reel vs 4 = 13in reel); same size, voltage, dielectric, capacitance, tolerance |
| missed equivalent | capacitor | `08053C104MAT2A` | `08053C104MAT4A` | EQUIVALENT | 0.3714 | 88 | AVX X7R ordering: only packaging digit differs (2 = 7in reel vs 4 = 13in reel); same size, voltage, dielectric, capacitance, tolerance |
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
| missed equivalent | diode | `MMSZ4690T1G` | `MMSZ4690T3G` | EQUIVALENT | 0.0000 | 19 | onsemi MMSZ4xxx ordering table: T1G 3000 vs T3G 10000 tape and reel only; same Vz and SOD-123 |
| missed equivalent | diode | `MMSZ4678T1G` | `MMSZ4678T3G` | EQUIVALENT | 0.0000 | 20 | onsemi MMSZ4xxx ordering table: T1G 3000 vs T3G 10000 tape and reel only; same Vz and SOD-123 |
| missed equivalent | diode | `MMSZ4682T1G` | `MMSZ4682T3G` | EQUIVALENT | 0.0000 | 21 | onsemi MMSZ4xxx ordering table: T1G 3000 vs T3G 10000 tape and reel only; same Vz and SOD-123 |
| missed equivalent | diode | `MMSZ4695T1G` | `MMSZ4695T3G` | EQUIVALENT | 0.0000 | 22 | onsemi MMSZ4xxx ordering table: T1G 3000 vs T3G 10000 tape and reel only; same Vz and SOD-123 |
| missed equivalent | diode | `MMSZ4699T1G` | `MMSZ4699T3G` | EQUIVALENT | 0.0000 | 23 | onsemi MMSZ4xxx ordering table: T1G 3000 vs T3G 10000 tape and reel only; same Vz and SOD-123 |
| missed equivalent | diode | `MMSZ4705T1G` | `MMSZ4705T3G` | EQUIVALENT | 0.0000 | 24 | onsemi MMSZ4xxx ordering table: T1G 3000 vs T3G 10000 tape and reel only; same Vz and SOD-123 |
| missed equivalent | diode | `SZMMSZ4687T1G` | `SZMMSZ4687T3G` | EQUIVALENT | 0.0000 | 25 | onsemi ordering table: SZ T1G 3000 vs T3G 10000 reel only; same Vz 4.3 V |
| missed equivalent | diode | `1N4148-A` | `1N4148-T` | EQUIVALENT | 0.3500 | 36 | Diodes Inc 1N4148/1N4448 ordering table: -A ammo pack vs -T 13in tape and reel, 10K each; same DO-35 part |
| missed equivalent | diode | `1N4448-A` | `1N4448-T` | EQUIVALENT | 0.3500 | 37 | Diodes Inc ordering table: -A ammo pack vs -T tape and reel, 10K each; same part |
| false equivalence | diode | `P6KE10A` | `P6KE12A` | NOT_EQUIVALENT | 0.9000 | 64 | VWM 8.55 V vs 10.2 V (Vishay P6KE electrical table) |
| false equivalence | diode | `P6KE15A` | `P6KE18A` | NOT_EQUIVALENT | 0.9000 | 65 | VWM 12.8 V vs 15.3 V (Vishay P6KE electrical table) |
| false equivalence | diode | `P6KE20A` | `P6KE24A` | NOT_EQUIVALENT | 0.9000 | 66 | VWM 17.1 V vs 20.5 V (Vishay P6KE electrical table) |
| false equivalence | diode | `P6KE6.8A` | `P6KE10A` | NOT_EQUIVALENT | 0.9000 | 67 | VWM 5.8 V vs 8.55 V (Vishay P6KE electrical table) |
| false equivalence | diode | `P6KE24A` | `P6KE33A` | NOT_EQUIVALENT | 0.9000 | 68 | VWM 20.5 V vs 28.2 V (Vishay P6KE electrical table) |
| false equivalence | diode | `P6KE12A` | `P6KE12CA` | NOT_EQUIVALENT | 0.9000 | 69 | Unidirectional vs bidirectional: CA suffix = bidirectional (Vishay P6KE note) |
| false equivalence | diode | `P6KE15A` | `P6KE15CA` | NOT_EQUIVALENT | 0.9000 | 70 | Unidirectional vs bidirectional: CA suffix = bidirectional (Vishay P6KE note) |
| false equivalence | diode | `P6KE20A` | `P6KE20CA` | NOT_EQUIVALENT | 0.9000 | 71 | Unidirectional vs bidirectional: CA suffix = bidirectional (Vishay P6KE note) |
| missed equivalent | diode | `BAS16LT1G` | `BAS16LT3G` | EQUIVALENT | 0.0000 | 88 | onsemi BAS16L ordering table: 3000 vs 10000 tape and reel only; same part, SOT-23, A6 |
| missed equivalent | diode | `SBAS16LT1G` | `SBAS16LT3G` | EQUIVALENT | 0.0000 | 89 | onsemi BAS16L ordering table: 3000 vs 10000 tape and reel only; same S-prefix part |
| missed equivalent | diode | `BZX84C4V7LT1G` | `BZX84C4V7LT3G` | EQUIVALENT | 0.0000 | 90 | onsemi BZX84C ordering table: LT1G 3000 vs LT3G 10000 tape and reel only; same Vz |
| missed equivalent | diode | `BZX84C5V1LT1G` | `BZX84C5V1LT3G` | EQUIVALENT | 0.0000 | 91 | onsemi BZX84C ordering table: LT1G 3000 vs LT3G 10000 tape and reel only; same Vz |
| missed equivalent | diode | `BZX84C5V6LT1G` | `BZX84C5V6LT3G` | EQUIVALENT | 0.0000 | 92 | onsemi BZX84C ordering table: LT1G 3000 vs LT3G 10000 tape and reel only; same Vz |
| missed equivalent | diode | `BZX84C12LT1G` | `BZX84C12LT3G` | EQUIVALENT | 0.0000 | 93 | onsemi BZX84C ordering table: LT1G 3000 vs LT3G 10000 tape and reel only; same Vz |
| false equivalence | diode | `BZX84C5V1LT1G` | `BZX84B5V1LT1G` | NOT_EQUIVALENT | 1.0000 | 94 | Tolerance class differs: C Vz 4.8-5.4 V vs B Vz 5.00-5.20 V (onsemi BZX84 electrical table) |
| false equivalence | diode | `BZX84C4V7LT1G` | `BZX84B4V7LT1G` | NOT_EQUIVALENT | 1.0000 | 95 | Tolerance class differs: C Vz 4.4-5.0 V vs B Vz 4.61-4.79 V (onsemi BZX84 electrical table) |
| false equivalence | diode | `BZX84C3V3LT1G` | `BZX84B3V3LT1G` | NOT_EQUIVALENT | 1.0000 | 96 | Tolerance class differs: C Vz 3.1-3.5 V vs B Vz 3.23-3.37 V (onsemi BZX84 electrical table) |
| false equivalence | diode | `BZX84C12LT1G` | `BZX84B12LT1G` | NOT_EQUIVALENT | 1.0000 | 97 | Tolerance class differs: C Vz 11.4-12.7 V vs B Vz 11.8-12.2 V (onsemi BZX84 electrical table) |
| missed equivalent | diode | `MMBZ5231BLT1G` | `MMBZ5231BLT3G` | EQUIVALENT | 0.0000 | 102 | onsemi MMBZ52xxB ordering table: LT1G 3000 vs LT3G 10000 tape and reel only; same Vz |
| missed equivalent | diode | `MMBZ5232BLT1G` | `MMBZ5232BLT3G` | EQUIVALENT | 0.0000 | 103 | onsemi MMBZ52xxB ordering table: LT1G 3000 vs LT3G 10000 tape and reel only; same Vz |
| missed equivalent | diode | `MMBZ5234BLT1G` | `MMBZ5234BLT3G` | EQUIVALENT | 0.0000 | 104 | onsemi MMBZ52xxB ordering table: LT1G 3000 vs LT3G 10000 tape and reel only; same Vz |
| missed equivalent | diode | `MMBZ5221BLT1G` | `MMBZ5221BLT3G` | EQUIVALENT | 0.0000 | 105 | onsemi MMBZ52xxB ordering table: LT1G 3000 vs LT3G 10000 tape and reel only; same Vz |
| missed equivalent | diode | `1N5338BG` | `1N5338BRLG` | EQUIVALENT | 0.3200 | 112 | onsemi 1N53xx ordering table: 1N53xxB,G 1000/box vs 1N53xxBRL,G 4000 tape and reel; same 5 W zener |
| missed equivalent | diode | `1N5340BG` | `1N5340BRLG` | EQUIVALENT | 0.3200 | 113 | onsemi 1N53xx ordering table: 1N53xxB,G 1000/box vs 1N53xxBRL,G 4000 tape and reel; same 5 W zener |
| missed equivalent | diode | `1N5342BG` | `1N5342BRLG` | EQUIVALENT | 0.3200 | 114 | onsemi 1N53xx ordering table: 1N53xxB,G 1000/box vs 1N53xxBRL,G 4000 tape and reel; same 5 W zener |
| missed equivalent | diode | `1N5334BG` | `1N5334BRLG` | EQUIVALENT | 0.3200 | 115 | onsemi 1N53xx ordering table: 1N53xxB,G 1000/box vs 1N53xxBRL,G 4000 tape and reel; same 5 W zener |
| missed equivalent | diode | `1N5336BG` | `1N5336BRLG` | EQUIVALENT | 0.3200 | 116 | onsemi 1N53xx ordering table: 1N53xxB,G 1000/box vs 1N53xxBRL,G 4000 tape and reel; same 5 W zener |
| false equivalence | diode | `B120-13-F` | `B120B-13-F` | NOT_EQUIVALENT | 1.0000 | 122 | Same 20 V 1 A part but package SMA vs SMB (Diodes Inc B120 ordering table) |
| false equivalence | diode | `B140-13-F-N` | `B140B-13-F-N` | NOT_EQUIVALENT | 1.0000 | 123 | Same 40 V 1 A part but package SMA vs SMB (Diodes Inc ordering table) |
| false equivalence | diode | `B120-13-F` | `B140-13-F` | NOT_EQUIVALENT | 1.0000 | 124 | VRRM 20 V vs 40 V (Diodes Inc B120-B160 product summary) |
| false equivalence | diode | `B130-13-F` | `B140-13-F` | NOT_EQUIVALENT | 1.0000 | 125 | VRRM 30 V vs 40 V (Diodes Inc product summary) |
| false equivalence | diode | `B140-13-F` | `B150-13-F` | NOT_EQUIVALENT | 1.0000 | 126 | VRRM 40 V vs 50 V; VF max 0.5 V vs 0.7 V (Diodes Inc product summary) |
| false equivalence | diode | `B150-13-F` | `B160-13-F` | NOT_EQUIVALENT | 1.0000 | 127 | VRRM 50 V vs 60 V (Diodes Inc product summary) |
| false equivalence | diode | `B120B-13-F` | `B140B-13-F` | NOT_EQUIVALENT | 1.0000 | 128 | VRRM 20 V vs 40 V (Diodes Inc product summary) |
| missed equivalent | diode | `STTH1L06` | `STTH1L06RL` | EQUIVALENT | 0.0000 | 129 | ST STTH1L06 ordering table: DO-41 ammopack 2000 vs DO-41 tape and reel 5000; same part |
| missed equivalent | led | `HLMP-4700-C0000` | `HLMP-4700-C0001` | EQUIVALENT | 0.0000 | 79 | Broadcom HLMP datasheet Part Numbering System / Mechanical Option Matrix: only the mechanical option suffix differs (00 bulk vs 01 tape-and-reel crimped leads); same Iv bins, color bin, die and T-1 package outline |
| missed equivalent | led | `HLMP-4700-C0000` | `HLMP-4700-C0002` | EQUIVALENT | 0.0000 | 80 | Broadcom HLMP datasheet Part Numbering System / Mechanical Option Matrix: only the mechanical option suffix differs (00 bulk vs 02 tape-and-reel straight leads); same Iv bins, color bin, die and T-1 package outline |
| missed equivalent | led | `HLMP-4700-C0001` | `HLMP-4700-C0002` | EQUIVALENT | 0.0000 | 81 | Broadcom HLMP datasheet Part Numbering System / Mechanical Option Matrix: only the mechanical option suffix differs (01 crimped vs 02 straight leads tape-and-reel); same Iv bins, color bin, die and T-1 package outline |
| missed equivalent | led | `HLMP-4719-A0000` | `HLMP-4719-A0002` | EQUIVALENT | 0.0000 | 82 | Broadcom HLMP datasheet Part Numbering System / Mechanical Option Matrix: only the mechanical option suffix differs (00 bulk vs 02 tape-and-reel straight leads); same Iv bins, color bin, die and T-1 package outline |
| missed equivalent | led | `HLMP-4740-A0001` | `HLMP-4740-A0002` | EQUIVALENT | 0.0000 | 83 | Broadcom HLMP datasheet Part Numbering System / Mechanical Option Matrix: only the mechanical option suffix differs (01 crimped vs 02 straight leads tape-and-reel); same Iv bins, color bin, die and T-1 package outline |
| missed equivalent | led | `HLMP-1700-B0000` | `HLMP-1700-B00BH` | EQUIVALENT | 0.0000 | 84 | Broadcom HLMP datasheet Part Numbering System / Mechanical Option Matrix: only the mechanical option suffix differs (00 bulk vs BH tape-and-reel straight leads (T-1)); same Iv bins, color bin, die and T-1 package outline |
| missed equivalent | led | `HLMP-1700-B0001` | `HLMP-1700-B0002` | EQUIVALENT | 0.0000 | 85 | Broadcom HLMP datasheet Part Numbering System / Mechanical Option Matrix: only the mechanical option suffix differs (01 crimped vs 02 straight leads tape-and-reel); same Iv bins, color bin, die and T-1 package outline |
| missed equivalent | led | `HLMP-1719-A0000` | `HLMP-1719-A0001` | EQUIVALENT | 0.0000 | 86 | Broadcom HLMP datasheet Part Numbering System / Mechanical Option Matrix: only the mechanical option suffix differs (00 bulk vs 01 tape-and-reel crimped leads); same Iv bins, color bin, die and T-1 package outline |
| missed equivalent | led | `HLMP-1790-A0000` | `HLMP-1790-A0002` | EQUIVALENT | 0.0000 | 87 | Broadcom HLMP datasheet Part Numbering System / Mechanical Option Matrix: only the mechanical option suffix differs (00 bulk vs 02 tape-and-reel straight leads); same Iv bins, color bin, die and T-1 package outline |
| missed equivalent | led | `TLCR5800` | `TLCR5800-AS21` | EQUIVALENT | 0.0000 | 103 | Vishay TLC.58 parts table: identical row (Iv min 7500 mcd, 611-622 nm); only AS21 ammopack option differs |
| missed equivalent | led | `C503B-ABS-CW0X0341` | `C503B-ABS-CW0X0342` | EQUIVALENT | 0.3778 | 123 | Cree C503B order code table: identical color, Iv 3000-5860 mcd, angle 23, wavelength bins, standoff Yes; only Package Bulk vs Ammo (order-code suffix 1 vs 2) differs |
| missed equivalent | led | `C503B-RAS-CZ0A0AA1` | `C503B-RAS-CZ0A0AA2` | EQUIVALENT | 0.3778 | 124 | Cree C503B order code table: identical color, Iv 8200-16800 mcd, angle 15, wavelength bins, standoff Yes; only Package Bulk vs Ammo (order-code suffix 1 vs 2) differs |
| missed equivalent | led | `C503B-RBN-CX0Y0AA1` | `C503B-RBN-CX0Y0AA2` | EQUIVALENT | 0.3778 | 125 | Cree C503B order code table: identical color, Iv 4180-8200 mcd, angle 23, wavelength bins, standoff No; only Package Bulk vs Ammo (order-code suffix 1 vs 2) differs |
| missed equivalent | led | `C503B-RAS-CY0Z0AA1` | `C503B-RAS-CY0Z0AA2` | EQUIVALENT | 0.3778 | 126 | Cree C503B order code table: identical color, Iv 5860-12000 mcd, angle 15, wavelength bins, standoff Yes; only Package Bulk vs Ammo (order-code suffix 1 vs 2) differs |
| missed equivalent | led | `C503B-ACN-CX0Y0341` | `C503B-ACN-CX0Y0342` | EQUIVALENT | 0.3778 | 127 | Cree C503B order code table: identical color, Iv 4180-8200 mcd, angle 30, wavelength bins, standoff No; only Package Bulk vs Ammo (order-code suffix 1 vs 2) differs |
| missed equivalent | led | `C503B-ACS-CY0Z0251` | `C503B-ACS-CY0Z0252` | EQUIVALENT | 0.3778 | 128 | Cree C503B order code table: identical color, Iv 5860-12000 mcd, angle 30, wavelength bins, standoff Yes; only Package Bulk vs Ammo (order-code suffix 1 vs 2) differs |
| missed equivalent | led | `C503B-RAN-CZ0A0AA1` | `C503B-RAN-CZ0A0AA2` | EQUIVALENT | 0.3778 | 129 | Cree C503B order code table: identical color, Iv 8200-16800 mcd, angle 15, wavelength bins, standoff No; only Package Bulk vs Ammo (order-code suffix 1 vs 2) differs |
| missed equivalent | led | `C503B-RBN-CW0Z0AA1` | `C503B-RBN-CW0Z0AA2` | EQUIVALENT | 0.3778 | 130 | Cree C503B order code table: identical color, Iv 3000-12000 mcd, angle 23, wavelength bins, standoff No; only Package Bulk vs Ammo (order-code suffix 1 vs 2) differs |
| missed equivalent | led | `C503B-RCN-CX0Y0AA1` | `C503B-RCN-CX0Y0AA2` | EQUIVALENT | 0.3778 | 131 | Cree C503B order code table: identical color, Iv 4180-8200 mcd, angle 30, wavelength bins, standoff No; only Package Bulk vs Ammo (order-code suffix 1 vs 2) differs |
| missed equivalent | led | `C503B-ACS-CX0Z0341` | `C503B-ACS-CX0Z0342` | EQUIVALENT | 0.3778 | 132 | Cree C503B order code table: identical color, Iv 4180-12000 mcd, angle 30, wavelength bins, standoff Yes; only Package Bulk vs Ammo (order-code suffix 1 vs 2) differs |
| missed equivalent | led | `C503B-ACN-CX0Z0251` | `C503B-ACN-CX0Z0252` | EQUIVALENT | 0.3778 | 133 | Cree C503B order code table: identical color, Iv 4180-12000 mcd, angle 30, wavelength bins, standoff No; only Package Bulk vs Ammo (order-code suffix 1 vs 2) differs |
| missed equivalent | led | `C503B-AAN-CY0B0251` | `C503B-AAN-CY0B0252` | EQUIVALENT | 0.3778 | 134 | Cree C503B order code table: identical color, Iv 5860-23500 mcd, angle 15, wavelength bins, standoff No; only Package Bulk vs Ammo (order-code suffix 1 vs 2) differs |
| missed equivalent | led | `C503B-ACN-CY0Z0251` | `C503B-ACN-CY0Z0252` | EQUIVALENT | 0.3778 | 135 | Cree C503B order code table: identical color, Iv 5860-12000 mcd, angle 30, wavelength bins, standoff No; only Package Bulk vs Ammo (order-code suffix 1 vs 2) differs |
| missed equivalent | led | `C503B-AAN-CZ0A0341` | `C503B-AAN-CZ0A0342` | EQUIVALENT | 0.3778 | 136 | Cree C503B order code table: identical color, Iv 8200-16800 mcd, angle 15, wavelength bins, standoff No; only Package Bulk vs Ammo (order-code suffix 1 vs 2) differs |
| missed equivalent | led | `C503B-ABN-CX0Y0341` | `C503B-ABN-CX0Y0342` | EQUIVALENT | 0.3778 | 137 | Cree C503B order code table: identical color, Iv 4180-8200 mcd, angle 23, wavelength bins, standoff No; only Package Bulk vs Ammo (order-code suffix 1 vs 2) differs |
| missed equivalent | led | `C503B-ABS-CW0Z0251` | `C503B-ABS-CW0Z0252` | EQUIVALENT | 0.3778 | 138 | Cree C503B order code table: identical color, Iv 3000-12000 mcd, angle 23, wavelength bins, standoff Yes; only Package Bulk vs Ammo (order-code suffix 1 vs 2) differs |
| missed equivalent | logic | `SN74HC04N` | `SN74HC04NE4` | EQUIVALENT | 0.0000 | 2 | TI Hex Inverters orderable table: same PDIP (N) 14-pin, temp -40 to 85, lead finish NIPDAU; ordering suffix only; qty/carrier identical (25 TUBE) |
| missed equivalent | logic | `SN74HC04NSR` | `SN74HC04NSRG4` | EQUIVALENT | 0.0000 | 3 | TI Hex Inverters orderable table: same SOP (NS) 14-pin, temp -40 to 85, lead finish NIPDAU; ordering suffix only; qty/carrier identical (2000 LARGE T&R) |
| missed equivalent | logic | `MC74HC04ADG` | `MC74HC04ADR2G` | EQUIVALENT | 0.0000 | 6 | onsemi Hex Inverter ordering table: same SOIC-14 NB package and part code, only shipping differs (55 Units / Rail vs 2500 / Tape & Reel) |
| missed equivalent | logic | `MC74HCT04ADG` | `MC74HCT04ADR2G` | EQUIVALENT | 0.0000 | 7 | onsemi Hex Inverter ordering table: same SOIC-14 NB package and part code, only shipping differs (55 Units / Rail vs 2500 / Tape & Reel) |
| missed equivalent | logic | `SN74LS04D` | `SN74LS04DR` | EQUIVALENT | 0.0000 | 11 | TI Hex Inverters orderable table: same SOIC (D) 14-pin, temp 0 to 70, lead finish NIPDAU; package qty/carrier differs (50 TUBE vs 2500 LARGE T&R) |
| missed equivalent | logic | `SN7404N` | `SN7404NE4` | EQUIVALENT | 0.0000 | 12 | TI Hex Inverters orderable table: same PDIP (N) 14-pin, temp 0 to 70, lead finish NIPDAU; ordering suffix only; qty/carrier identical (25 TUBE) |
| missed equivalent | logic | `SN74LS04DR` | `SN74LS04DRG4` | EQUIVALENT | 0.0000 | 13 | TI Hex Inverters orderable table: same SOIC (D) 14-pin, temp 0 to 70, lead finish NIPDAU; ordering suffix only; qty/carrier identical (2500 LARGE T&R) |
| missed equivalent | logic | `SN74HC08N` | `SN74HC08NE4` | EQUIVALENT | 0.0000 | 20 | TI Quadruple 2-Input AND Gates orderable table: same PDIP (N) 14-pin, temp -40 to 85, lead finish NIPDAU; ordering suffix only; qty/carrier identical (25 TUBE) |
| missed equivalent | logic | `SN74HC32N` | `SN74HC32NE4` | EQUIVALENT | 0.0000 | 23 | TI Quadruple 2-Input OR Gates orderable table: same PDIP (N) 14-pin, temp -40 to 85, lead finish NIPDAU; ordering suffix only; qty/carrier identical (25 TUBE) |
| missed equivalent | logic | `SN74HC32NSR` | `SN74HC32NSRG4` | EQUIVALENT | 0.0000 | 24 | TI Quadruple 2-Input OR Gates orderable table: same SOP (NS) 14-pin, temp -40 to 85, lead finish NIPDAU; ordering suffix only; qty/carrier identical (2000 LARGE T&R) |
| missed equivalent | logic | `MC74HC08ADG` | `MC74HC08ADR2G` | EQUIVALENT | 0.0000 | 27 | onsemi Quad 2-Input AND ordering table: same SOIC-14 NB package and part code, only shipping differs (55 Units / Rail vs 2500 / Tape & Reel) |
| missed equivalent | logic | `MC74HCT08ADG` | `MC74HCT08ADR2G` | EQUIVALENT | 0.0000 | 28 | onsemi Quad 2-Input AND ordering table: same SOIC-14 NB package and part code, only shipping differs (55 Units / Rail vs 2500 / Tape & Reel) |
| missed equivalent | logic | `MC74HC14ADG` | `MC74HC14ADR2G` | EQUIVALENT | 0.0000 | 32 | onsemi Hex Schmitt Inverter ordering table: same SOIC-14 NB package and part code, only shipping differs (55 Units / Rail vs 2500 / Tape & Reel) |
| missed equivalent | logic | `MC74HC14ADTG` | `MC74HC14ADTR2G` | EQUIVALENT | 0.0000 | 33 | onsemi Hex Schmitt Inverter ordering table: same TSSOP-14 package and part code, only shipping differs (96 Units / Rail vs 2500 / Tape & Reel) |
| missed equivalent | logic | `SN74HC74DBR` | `SN74HC74DBRG4` | EQUIVALENT | 0.0000 | 37 | TI Dual D-Type Flip-Flops orderable table: same SSOP (DB) 14-pin, temp -40 to 85, lead finish NIPDAU; ordering suffix only; qty/carrier identical (2000 LARGE T&R) |
| missed equivalent | logic | `SN74HC74N` | `SN74HC74NE4` | EQUIVALENT | 0.0000 | 38 | TI Dual D-Type Flip-Flops orderable table: same PDIP (N) 14-pin, temp -40 to 85, lead finish NIPDAU; ordering suffix only; qty/carrier identical (25 TUBE) |
| missed equivalent | logic | `SN74HC74NSR` | `SN74HC74NSRG4` | EQUIVALENT | 0.0000 | 39 | TI Dual D-Type Flip-Flops orderable table: same SOP (NS) 14-pin, temp -40 to 85, lead finish NIPDAU; ordering suffix only; qty/carrier identical (2000 LARGE T&R) |
| missed equivalent | logic | `SN74HC125N` | `SN74HC125NE4` | EQUIVALENT | 0.0000 | 42 | TI Quadruple 3-State Buffers orderable table: same PDIP (N) 14-pin, temp -40 to 85, lead finish NIPDAU; ordering suffix only; qty/carrier identical (25 TUBE) |
| missed equivalent | logic | `SN74HC138N` | `SN74HC138NE4` | EQUIVALENT | 0.0000 | 45 | TI 3-to-8 Line Decoders orderable table: same PDIP (N) 16-pin, temp -40 to 85, lead finish NIPDAU; ordering suffix only; qty/carrier identical (25 TUBE) |
| missed equivalent | logic | `SN74HC244DWR` | `SN74HC244DWRG4` | EQUIVALENT | 0.0000 | 48 | TI Octal Buffers/Line Drivers orderable table: same SOIC (DW) 20-pin, temp -40 to 85, lead finish NIPDAU; ordering suffix only; qty/carrier identical (2000 LARGE T&R) |
| missed equivalent | logic | `SN74HC244NSR` | `SN74HC244NSRG4` | EQUIVALENT | 0.0000 | 49 | TI Octal Buffers/Line Drivers orderable table: same SOP (NS) 20-pin, temp -40 to 85, lead finish NIPDAU; ordering suffix only; qty/carrier identical (2000 LARGE T&R) |
| missed equivalent | logic | `SN74HC244PWR` | `SN74HC244PWRG4` | EQUIVALENT | 0.0000 | 50 | TI Octal Buffers/Line Drivers orderable table: same TSSOP (PW) 20-pin, temp -40 to 85, lead finish NIPDAU; ordering suffix only; qty/carrier identical (2000 LARGE T&R) |
| missed equivalent | logic | `SN74HC245DBR` | `SN74HC245DBRG4` | EQUIVALENT | 0.0000 | 53 | TI Octal Bus Transceivers orderable table: same SSOP (DB) 20-pin, temp -40 to 85, lead finish NIPDAU; ordering suffix only; qty/carrier identical (2000 LARGE T&R) |
| missed equivalent | logic | `SN74HC245DWR` | `SN74HC245DWRG4` | EQUIVALENT | 0.0000 | 54 | TI Octal Bus Transceivers orderable table: same SOIC (DW) 20-pin, temp -40 to 85, lead finish NIPDAU; ordering suffix only; qty/carrier identical (2000 LARGE T&R) |
| missed equivalent | logic | `SN74HC245PWR` | `SN74HC245PWRG4` | EQUIVALENT | 0.0000 | 55 | TI Octal Bus Transceivers orderable table: same TSSOP (PW) 20-pin, temp -40 to 85, lead finish NIPDAU; ordering suffix only; qty/carrier identical (2000 LARGE T&R) |
| missed equivalent | logic | `SN74HC595DBR` | `SN74HC595DBRG4` | EQUIVALENT | 0.0000 | 58 | TI 8-Bit Shift Registers orderable table: same SSOP (DB) 16-pin, temp -40 to 85, lead finish NIPDAU; ordering suffix only; qty/carrier identical (2000 LARGE T&R) |
| missed equivalent | logic | `SN74HC595N` | `SN74HC595NE4` | EQUIVALENT | 0.0000 | 59 | TI 8-Bit Shift Registers orderable table: same PDIP (N) 16-pin, temp -40 to 85, lead finish NIPDAU; ordering suffix only; qty/carrier identical (25 TUBE) |
| missed equivalent | logic | `SN74AHC00DR` | `SN74AHC00DRG4` | EQUIVALENT | 0.0000 | 64 | TI Quadruple 2-Input NAND Gates orderable table: same SOIC (D) 14-pin, temp -40 to 125, lead finish NIPDAU; ordering suffix only; qty/carrier identical (2500 LARGE T&R) |
| missed equivalent | logic | `SN74AHC00RGYR` | `SN74AHC00RGYRG4` | EQUIVALENT | 0.0000 | 65 | TI Quadruple 2-Input NAND Gates orderable table: same VQFN (RGY) 14-pin, temp -40 to 125, lead finish NIPDAU; ordering suffix only; qty/carrier identical (3000 LARGE T&R) |
| missed equivalent | logic | `SN74AHCT00N` | `SN74AHCT00NE4` | EQUIVALENT | 0.0000 | 68 | TI Quadruple 2-Input NAND Gates orderable table: same PDIP (N) 14-pin, temp -40 to 85, lead finish NIPDAU; ordering suffix only; qty/carrier identical (25 TUBE) |
| missed equivalent | logic | `SN74AHC14DR` | `SN74AHC14DRG4` | EQUIVALENT | 0.0000 | 71 | TI Hex Schmitt-Trigger Inverters orderable table: same SOIC (D) 14-pin, temp -40 to 125, lead finish NIPDAU; ordering suffix only; qty/carrier identical (2500 LARGE T&R) |
| missed equivalent | logic | `SN74AHC14RGYR` | `SN74AHC14RGYRG4` | EQUIVALENT | 0.0000 | 72 | TI Hex Schmitt-Trigger Inverters orderable table: same VQFN (RGY) 14-pin, temp -40 to 125, lead finish NIPDAU; ordering suffix only; qty/carrier identical (3000 LARGE T&R) |
| missed equivalent | logic | `SN74AHC374PWR` | `SN74AHC374PWRG4` | EQUIVALENT | 0.0000 | 75 | TI Octal D-Type Flip-Flops orderable table: same TSSOP (PW) 20-pin, temp -40 to 125, lead finish NIPDAU; ordering suffix only; qty/carrier identical (2000 LARGE T&R) |
| missed equivalent | logic | `SN74ACT00N` | `SN74ACT00NE4` | EQUIVALENT | 0.0000 | 78 | TI Quadruple 2-Input NAND Gates orderable table: same PDIP (N) 14-pin, temp -40 to 85, lead finish NIPDAU; ordering suffix only; qty/carrier identical (25 TUBE) |
| missed equivalent | logic | `SN74LVC125AD` | `SN74LVC125ADT` | EQUIVALENT | 0.0000 | 83 | TI Quadruple 3-State Bus Buffers orderable table: same SOIC (D) 14-pin, temp -40 to 125, lead finish NIPDAU; package qty/carrier differs (50 TUBE vs 250 SMALL T&R) |
| missed equivalent | logic | `SN74LVC125APW` | `SN74LVC125APWT` | EQUIVALENT | 0.0000 | 84 | TI Quadruple 3-State Bus Buffers orderable table: same TSSOP (PW) 14-pin, temp -40 to 125, lead finish NIPDAU; package qty/carrier differs (90 TUBE vs 250 SMALL T&R) |
| missed equivalent | logic | `SN74LVC138AD` | `SN74LVC138ADR` | EQUIVALENT | 0.0000 | 87 | TI 3-to-8 Line Decoders orderable table: same SOIC (D) 16-pin, temp -40 to 85, lead finish NIPDAU; package qty/carrier differs (40 TUBE vs 2500 LARGE T&R) |
| missed equivalent | logic | `SN74LVC138ADR` | `SN74LVC138ADT` | EQUIVALENT | 0.0000 | 88 | TI 3-to-8 Line Decoders orderable table: same SOIC (D) 16-pin, temp -40 to 85, lead finish NIPDAU; package qty/carrier differs (2500 LARGE T&R vs 250 SMALL T&R) |
| missed equivalent | logic | `SN74LVC1G00DBVR` | `SN74LVC1G00DBVT` | EQUIVALENT | 0.0000 | 91 | TI Single 2-Input NAND Gate orderable table: same SOT-23 (DBV) 5-pin, temp -40 to 125, lead finish NIPDAU / SN; package qty/carrier differs (3000 LARGE T&R vs 250 SMALL T&R) |
| missed equivalent | logic | `SN74LVC1G00DCKR` | `SN74LVC1G00DCKT` | EQUIVALENT | 0.0000 | 92 | TI Single 2-Input NAND Gate orderable table: same SC70 (DCK) 5-pin, temp -40 to 125, lead finish NIPDAU / SN; package qty/carrier differs (3000 LARGE T&R vs 250 SMALL T&R) |
| missed equivalent | logic | `SN74LVC1G08DBVR` | `SN74LVC1G08DBVT` | EQUIVALENT | 0.0000 | 95 | TI Single 2-Input AND Gate orderable table: same SOT-23 (DBV) 5-pin, temp -40 to 125, lead finish NIPDAU / SN; package qty/carrier differs (3000 LARGE T&R vs 250 SMALL T&R) |
| missed equivalent | logic | `SN74LVC1G08DCKR` | `SN74LVC1G08DCKT` | EQUIVALENT | 0.0000 | 96 | TI Single 2-Input AND Gate orderable table: same SC70 (DCK) 5-pin, temp -40 to 125, lead finish NIPDAU / SN; package qty/carrier differs (3000 LARGE T&R vs 250 SMALL T&R) |
| missed equivalent | logic | `SN74LVC245ADW` | `SN74LVC245ADWR` | EQUIVALENT | 0.0000 | 99 | TI Octal Bus Transceivers orderable table: same SOIC (DW) 20-pin, temp -40 to 125, lead finish NIPDAU; package qty/carrier differs (25 TUBE vs 2000 LARGE T&R) |
| missed equivalent | logic | `SN74LVC245APW` | `SN74LVC245APWT` | EQUIVALENT | 0.0000 | 100 | TI Octal Bus Transceivers orderable table: same TSSOP (PW) 20-pin, temp -40 to 125, lead finish NIPDAU; package qty/carrier differs (70 TUBE vs 250 SMALL T&R) |
| missed equivalent | logic | `SN74LVC2G00DCUR` | `SN74LVC2G00DCUT` | EQUIVALENT | 0.0000 | 103 | TI Dual 2-Input NAND Gate orderable table: same VSSOP (DCU) 8-pin, temp -40 to 125, lead finish NIPDAU / SN; package qty/carrier differs (3000 LARGE T&R vs 250 SMALL T&R) |
| missed equivalent | logic | `SN74LVC3G04DCUR` | `SN74LVC3G04DCUT` | EQUIVALENT | 0.0000 | 106 | TI Triple Inverter orderable table: same VSSOP (DCU) 8-pin, temp -40 to 125, lead finish NIPDAU / SN; package qty/carrier differs (3000 LARGE T&R vs 250 SMALL T&R) |
| missed equivalent | logic | `SN74LVC573ADW` | `SN74LVC573ADWR` | EQUIVALENT | 0.0000 | 109 | TI Octal Transparent Latches orderable table: same SOIC (DW) 20-pin, temp -40 to 125, lead finish NIPDAU; package qty/carrier differs (25 TUBE vs 2000 LARGE T&R) |
| missed equivalent | logic | `SN74LVC573APW` | `SN74LVC573APWT` | EQUIVALENT | 0.0000 | 110 | TI Octal Transparent Latches orderable table: same TSSOP (PW) 20-pin, temp -40 to 125, lead finish NIPDAU; package qty/carrier differs (70 TUBE vs 250 SMALL T&R) |
| missed equivalent | logic | `SN74AUP1G00DBVR` | `SN74AUP1G00DBVT` | EQUIVALENT | 0.0000 | 113 | TI Single 2-Input NAND Gate orderable table: same SOT-23 (DBV) 5-pin, temp -40 to 85, lead finish NIPDAU / SN; package qty/carrier differs (3000 LARGE T&R vs 250 SMALL T&R) |
| missed equivalent | logic | `SN74LS08D` | `SN74LS08DR` | EQUIVALENT | 0.0000 | 120 | TI Quad 2-Input AND (LS) orderable table: same SOIC (D) 14-pin, temp 0 to 70, lead finish NIPDAU; package qty/carrier differs (50 TUBE vs 2500 LARGE T&R) |
| missed equivalent | logic | `SN74LS74AN` | `SN74LS74ANE4` | EQUIVALENT | 0.0000 | 123 | TI Dual D Flip-Flop (LS) orderable table: same PDIP (N) 14-pin, temp 0 to 70, lead finish NIPDAU; ordering suffix only; qty/carrier identical (25 TUBE) |
| missed equivalent | logic | `SN74LS245N` | `SN74LS245NE4` | EQUIVALENT | 0.0000 | 126 | TI Octal Bus Transceivers (LS) orderable table: same PDIP (N) 20-pin, temp 0 to 70, lead finish NIPDAU; ordering suffix only; qty/carrier identical (20 TUBE) |
| missed equivalent | logic | `SN74LS373N` | `SN74LS373NE4` | EQUIVALENT | 0.0000 | 129 | TI Octal Latches (LS) orderable table: same PDIP (N) 20-pin, temp 0 to 70, lead finish NIPDAU; ordering suffix only; qty/carrier identical (20 TUBE) |
| missed equivalent | logic | `SN74LS374N` | `SN74LS374NE4` | EQUIVALENT | 0.0000 | 130 | TI Octal Latches (LS) orderable table: same PDIP (N) 20-pin, temp 0 to 70, lead finish NIPDAU; ordering suffix only; qty/carrier identical (20 TUBE) |
| missed equivalent | logic | `CD74HCT4051M96` | `CD74HCT4051M96E4` | EQUIVALENT | 0.0000 | 155 | TI Analog Mux HC/HCT orderable table: same SOIC (D) 16-pin, temp -55 to 125, lead finish NIPDAU; ordering suffix only; qty/carrier identical (2500 LARGE T&R) |
| missed equivalent | logic | `CD74HCT4052M96` | `CD74HCT4052M96G4` | EQUIVALENT | 0.0000 | 156 | TI Analog Mux HC/HCT orderable table: same SOIC (D) 16-pin, temp -55 to 125, lead finish NIPDAU; ordering suffix only; qty/carrier identical (2500 LARGE T&R) |
| missed equivalent | logic | `MC74HC245ADWG` | `MC74HC245ADWR2G` | EQUIVALENT | 0.0000 | 161 | onsemi Octal Bus Transceiver ordering table: same SOIC-20 WIDE package and part code, only shipping differs (38 Units / Rail vs 1000 Units / Tape & Reel) |
| missed equivalent | logic | `MC74HCT245ADWG` | `MC74HCT245ADWR2G` | EQUIVALENT | 0.0000 | 162 | onsemi Octal Bus Transceiver ordering table: same SOIC-20 WIDE package and part code, only shipping differs (38 Units / Rail vs 1000 Units / Tape & Reel) |
| missed equivalent | logic | `MC74HC244ADWG` | `MC74HC244ADWR2G` | EQUIVALENT | 0.0000 | 166 | onsemi Octal Buffer/Line Driver ordering table: same SOIC-20 WIDE package and part code, only shipping differs (38 Units / Rail vs 1000 / Tape & Reel) |
| missed equivalent | logic | `MC74HC244ADTG` | `MC74HC244ADTR2G` | EQUIVALENT | 0.0000 | 167 | onsemi Octal Buffer/Line Driver ordering table: same TSSOP-20 package and part code, only shipping differs (75 Units / Rail vs 2500 / Tape & Reel) |
| missed equivalent | logic | `MC74HC595ADG` | `MC74HC595ADR2G` | EQUIVALENT | 0.0000 | 171 | onsemi 8-bit Shift Register ordering table: same SOIC-16 package and part code, only shipping differs (48 Units / Rail vs 2500 / Tape & Reel) |
| missed equivalent | logic | `MC74HCT595ADG` | `MC74HCT595ADR2G` | EQUIVALENT | 0.0000 | 172 | onsemi 8-bit Shift Register ordering table: same SOIC-16 package and part code, only shipping differs (48 Units / Rail vs 2500 / Tape & Reel) |
| missed equivalent | logic | `MC74HC573ADWG` | `MC74HC573ADWR2G` | EQUIVALENT | 0.0000 | 176 | onsemi Octal Transparent Latch ordering table: same SOIC-20 WIDE package and part code, only shipping differs (38 Units / Rail vs 1000 / Tape & Reel) |
| missed equivalent | logic | `MC74HC573ADTG` | `MC74HC573ADTR2G` | EQUIVALENT | 0.0000 | 177 | onsemi Octal Transparent Latch ordering table: same TSSOP-20 package and part code, only shipping differs (75 Units / Rail vs 2500 / Tape & Reel) |
| missed equivalent | logic | `MC74VHC00DTG` | `MC74VHC00DTR2G` | EQUIVALENT | 0.0000 | 181 | onsemi Quad 2-Input NAND ordering table: same TSSOP-14 package and part code, only shipping differs (96 Units / Rail vs 2500 / Tape & Reel) |
| missed equivalent | logic | `MC74VHC125DG` | `MC74VHC125DR2G` | EQUIVALENT | 0.0000 | 184 | onsemi Quad 3-State Buffer ordering table: same SOIC-14 NB package and part code, only shipping differs (55 Units / Tube vs 2500 / Tape & Reel) |
| missed equivalent | logic | `MC74VHC74DTG` | `MC74VHC74DTR2G` | EQUIVALENT | 0.0000 | 187 | onsemi Dual D Flip-Flop ordering table: same TSSOP-14 package and part code, only shipping differs (96 Units / Rail vs 2500 / Tape & Reel) |
| missed equivalent | logic | `MC74HC74ADG` | `MC74HC74ADR2G` | EQUIVALENT | 0.0000 | 189 | onsemi Dual D Flip-Flop ordering table: same SOIC-14 NB package and part code, only shipping differs (55 Units / Rail vs 2500 / Tape & Reel) |
| missed equivalent | logic | `MC74LCX00DG` | `MC74LCX00DR2G` | EQUIVALENT | 0.0000 | 191 | onsemi Quad 2-Input NAND ordering table: same SOIC-14 NB package and part code, only shipping differs (55 Units / Rail vs 2500 / Tape & Reel) |
| missed equivalent | logic | `MC74LCX00DTG` | `MC74LCX00DTR2G` | EQUIVALENT | 0.0000 | 192 | onsemi Quad 2-Input NAND ordering table: same TSSOP-14 package and part code, only shipping differs (96 Units / Rail vs 2500 / Tape & Reel) |
| missed equivalent | logic | `MC74LCX04DG` | `MC74LCX04DR2G` | EQUIVALENT | 0.0000 | 194 | onsemi Hex Inverter ordering table: same SOIC-14 NB package and part code, only shipping differs (55 Units / Rail vs 2500 / Tape & Reel) |
| missed equivalent | logic | `MC74LCX04DTG` | `MC74LCX04DTR2G` | EQUIVALENT | 0.0000 | 195 | onsemi Hex Inverter ordering table: same TSSOP-14 package and part code, only shipping differs (96 Units / Rail vs 2500 / Tape & Reel) |
| missed equivalent | logic | `MC74LCX245DWG` | `MC74LCX245DWR2G` | EQUIVALENT | 0.0000 | 197 | onsemi Octal Bus Transceiver ordering table: same SOIC-20 WB package and part code, only shipping differs (38 Units / Rail vs 1000 / Tape & Reel) |
| missed equivalent | logic | `MC74LCX245DTG` | `MC74LCX245DTR2G` | EQUIVALENT | 0.0000 | 198 | onsemi Octal Bus Transceiver ordering table: same TSSOP-20 package and part code, only shipping differs (75 Units / Rail vs 2500 / Tape & Reel) |
| missed equivalent | logic | `MC74AC00DG` | `MC74AC00DR2G` | EQUIVALENT | 0.0000 | 200 | onsemi Quad 2-Input NAND ordering table: same SOIC-14 NB package and part code, only shipping differs (55 Units / Rail vs 2500 / Tape and Reel) |
| missed equivalent | logic | `MC74ACT00DG` | `MC74ACT00DR2G` | EQUIVALENT | 0.0000 | 201 | onsemi Quad 2-Input NAND ordering table: same SOIC-14 NB package and part code, only shipping differs (55 Units / Rail vs 2500 / Tape and Reel) |
| missed equivalent | logic | `MC14017BDG` | `MC14017BDR2G` | EQUIVALENT | 0.0000 | 204 | onsemi Decade Counter ordering table: same SOIC-16 package and part code, only shipping differs (48 Units / Rail vs 2500 Units / Tape & Reel) |
| missed equivalent | logic | `MC14017B` | `CD4017B` | EQUIVALENT | 0.0000 | 205 | onsemi MC14017B feature list states "Pin-for-Pin Replacement for CD4017B" (cross-vendor, same function and pinout) |
| missed equivalent | logic | `MC14040BDG` | `MC14040BDR2G` | EQUIVALENT | 0.0000 | 206 | onsemi 12-bit Binary Counter ordering table: same SOIC-16 package and part code, only shipping differs (48 Units / Rail vs 2500 Units / Tape & Reel) |
| missed equivalent | logic | `MC14040B` | `CD4040B` | EQUIVALENT | 0.0000 | 208 | onsemi MC14040B feature list states "Pin-for-Pin Replacement for CD4040B" (cross-vendor, same function and pinout) |
| missed equivalent | logic | `MC14051BDG` | `MC14051BDR2G` | EQUIVALENT | 0.0000 | 209 | onsemi Analog Mux ordering table: same SOIC-16 package and part code, only shipping differs (48 Units / Rail vs 2500 / Tape & Reel) |
| missed equivalent | logic | `MC14052BDG` | `MC14052BDR2G` | EQUIVALENT | 0.0000 | 210 | onsemi Analog Mux ordering table: same SOIC-16 package and part code, only shipping differs (48 Units / Rail vs 2500 / Tape & Reel) |
| missed equivalent | logic | `MC14051B` | `CD4051B` | EQUIVALENT | 0.0000 | 212 | onsemi MC14051B feature list states "Pin-for-Pin Replacement for CD4051, CD4052, and CD4053" (cross-vendor, same function and pinout) |
| missed equivalent | logic | `MC14052B` | `CD4052B` | EQUIVALENT | 0.0000 | 213 | onsemi MC14051B feature list states "Pin-for-Pin Replacement for CD4051, CD4052, and CD4053" (cross-vendor, same function and pinout) |
| missed equivalent | logic | `MC14053B` | `CD4053B` | EQUIVALENT | 0.0000 | 214 | onsemi MC14051B feature list states "Pin-for-Pin Replacement for CD4051, CD4052, and CD4053" (cross-vendor, same function and pinout) |
| missed equivalent | logic | `MC14066BDG` | `MC14066BDR2G` | EQUIVALENT | 0.0000 | 218 | onsemi Quad Analog Switch ordering table: same SOIC-14 package and part code, only shipping differs (55 Units / Rail vs 2500 / Tape & Reel) |
| missed equivalent | logic | `MC14070BDG` | `MC14070BDR2G` | EQUIVALENT | 0.0000 | 220 | onsemi Quad XOR ordering table: same SOIC-14 package and part code, only shipping differs (55 Units / Rail vs 2500 / Tape & Reel) |
| missed equivalent | logic | `MC14077BDG` | `MC14077BDR2G` | EQUIVALENT | 0.0000 | 221 | onsemi Quad XOR ordering table: same SOIC-14 package and part code, only shipping differs (55 Units / Rail vs 2500 / Tape & Reel) |
| missed equivalent | logic | `MC14070B` | `CD4070B` | EQUIVALENT | 0.0000 | 222 | onsemi MC14070B feature list states "MC14070B - Replacement for CD4030B and CD4070B Types" (cross-vendor, same function and pinout) |
| missed equivalent | logic | `MC14077B` | `CD4077B` | EQUIVALENT | 0.0000 | 223 | onsemi MC14070B feature list states "MC14077B - Replacement for CD4077B Type" (cross-vendor, same function and pinout) |
| missed equivalent | logic | `MC14093BDG` | `MC14093BDR2G` | EQUIVALENT | 0.0000 | 226 | onsemi Quad Schmitt NAND ordering table: same SOIC-14 package and part code, only shipping differs (55 Units / Rail vs 2500 Units / Tape & Reel) |
| missed equivalent | logic | `MC14093B` | `CD4093B` | EQUIVALENT | 0.0000 | 228 | onsemi MC14093B feature list states "Pin-for-Pin Compatible with CD4093" (cross-vendor, same function and pinout) |
| missed equivalent | logic | `MC14538BDG` | `MC14538BDR2G` | EQUIVALENT | 0.0000 | 229 | onsemi Dual Monostable ordering table: same SOIC-16 package and part code, only shipping differs (48 Units / Rail vs 2500 Units / Tape & Reel) |
| missed equivalent | logic | `MC14538BDWG` | `MC14538BDWR2G` | EQUIVALENT | 0.0000 | 230 | onsemi Dual Monostable ordering table: same SOIC-16 WB package and part code, only shipping differs (47 Units / Rail vs 1000 Units / Tape & Reel) |
| missed equivalent | logic | `M74HC245M1R` | `M74HC245RM13TR` | EQUIVALENT | 0.0000 | 247 | ST M74HC245 order codes: same SOP package, M1R tube vs RM13TR tape and reel |
| missed equivalent | logic | `M74HC373M1R` | `M74HC373RM13TR` | EQUIVALENT | 0.0000 | 249 | ST M74HC373 order codes: same SOP package, M1R tube vs RM13TR tape and reel |
| missed equivalent | memory | `93AA46B-I/SN` | `93AA46BT-I/SN` | EQUIVALENT | 0.0000 | 19 | Microchip 93XX46 Product Identification System: T = Tape & Reel (Tape & Reel field: Blank = standard packaging); device, temperature, package identical |
| missed equivalent | memory | `93C46C-I/MS` | `93C46CT-I/MS` | EQUIVALENT | 0.0000 | 20 | Microchip 93XX46 Product Identification System: T = Tape & Reel (Tape & Reel field: Blank = standard packaging); device, temperature, package identical |
| missed equivalent | memory | `M24C64-RMN6P` | `M24C64-RMN6TP` | EQUIVALENT | 0.0000 | 27 | ST M24C64 Table 28 ordering scheme: Option T = tape and reel packing, blank = tube packing; device, voltage, package, grade identical |
| missed equivalent | memory | `M24C64-WMN6P` | `M24C64-WMN6TP` | EQUIVALENT | 0.0000 | 28 | ST M24C64 Table 28 ordering scheme: Option T = tape and reel packing, blank = tube packing; device, voltage, package, grade identical |
| missed equivalent | memory | `M24C64-RDW6P` | `M24C64-RDW6TP` | EQUIVALENT | 0.0000 | 29 | ST M24C64 Table 28 ordering scheme: Option T = tape and reel packing, blank = tube packing; device, voltage, package, grade identical |
| missed equivalent | memory | `M24C64-RMN6TP` | `M24C64-RMN6TG` | EQUIVALENT | 0.0000 | 30 | ST M24C64 Table 28 ordering scheme: Plating technology P or G both = ECOPACK2 RoHS halogen-free; all else identical |
| missed equivalent | memory | `M24256-BWMN6P` | `M24256-BWMN6TP` | EQUIVALENT | 0.0000 | 31 | ST M24256 Table 24 ordering scheme: Option T = tape and reel packing, blank = tube packing; device, voltage, package, grade identical |
| missed equivalent | memory | `M24256-BRMN6P` | `M24256-BRMN6TP` | EQUIVALENT | 0.0000 | 32 | ST M24256 Table 24 ordering scheme: Option T = tape and reel packing, blank = tube packing; device, voltage, package, grade identical |
| missed equivalent | memory | `M24256-BWMN6TP` | `M24256-BWMN6TG` | EQUIVALENT | 0.0000 | 33 | ST M24256 Table 24 ordering scheme: Plating technology P or G both = ECOPACK2; all else identical |
| missed equivalent | memory | `GD25Q64CSIG` | `GD25Q64CSIGR` | EQUIVALENT | 0.3667 | 34 | GigaDevice GD25Q64C sec.9 ordering information: Packing letter only (T or no mark = Tube, R = Tape and Reel); same GD25Q64C, package, temperature, green code |
| missed equivalent | memory | `GD25Q64CSIG` | `GD25Q64CSIGT` | EQUIVALENT | 0.3667 | 35 | GigaDevice GD25Q64C sec.9 ordering information: Packing letter only (T or no mark = Tube, R = Tape and Reel); same GD25Q64C, package, temperature, green code |
| missed equivalent | memory | `GD25Q64CSIGR` | `GD25Q64CSIGT` | EQUIVALENT | 0.3667 | 36 | GigaDevice GD25Q64C sec.9 ordering information: Packing letter only (T or no mark = Tube, R = Tape and Reel); same GD25Q64C, package, temperature, green code |
| missed equivalent | memory | `GD25Q64CWIG` | `GD25Q64CWIGR` | EQUIVALENT | 0.3667 | 37 | GigaDevice GD25Q64C sec.9 ordering information: Packing letter only (T or no mark = Tube, R = Tape and Reel); same GD25Q64C, package, temperature, green code |
| missed equivalent | memory | `GD25Q64CFIG` | `GD25Q64CFIGR` | EQUIVALENT | 0.3667 | 38 | GigaDevice GD25Q64C sec.9 ordering information: Packing letter only (T or no mark = Tube, R = Tape and Reel); same GD25Q64C, package, temperature, green code |
| missed equivalent | memory | `GD25Q64CSJG` | `GD25Q64CSJGR` | EQUIVALENT | 0.3667 | 39 | GigaDevice GD25Q64C sec.9 ordering information: Packing letter only (T or no mark = Tube, R = Tape and Reel); same GD25Q64C, package, temperature, green code |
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
| missed equivalent | mosfet | `IRL540PbF` | `IRL540PbF-BE3` | EQUIVALENT | 0.2769 | 113 | ordering table: Pb-free vs Pb-free and halogen-free version of the same TO-220AB device |
| missed equivalent | mosfet | `IRFZ44PbF` | `IRFZ44PbF-BE3` | EQUIVALENT | 0.2769 | 114 | ordering table: Pb-free vs Pb-free and halogen-free version of the same TO-220AB device |
| missed equivalent | mosfet | `IRLZ44PbF` | `IRLZ44PbF-BE3` | EQUIVALENT | 0.2769 | 115 | ordering table: Pb-free vs Pb-free and halogen-free version of the same TO-220AB device |
| missed equivalent | mosfet | `IRLML2502PbF` | `IRLML2502TRPbF` | EQUIVALENT | 0.3429 | 116 | ordering table: base part IRLML2502PbF is orderable as TRPbF, tape and reel 3000, same Micro3 SOT-23 device |
| missed equivalent | mosfet | `CSD25402Q3A` | `CSD25402Q3AT` | EQUIVALENT | 0.0000 | 117 | ordering table: same SON 3.3x3.3 device, 2500 13-inch reel vs 250 7-inch reel |
| missed equivalent | mosfet | `Si2301CDS-T1-E3` | `Si2301CDS-T1-GE3` | EQUIVALENT | 0.3750 | 118 | ordering line: Pb-free vs Pb-free and halogen-free version of the same SOT-23 device |
| missed equivalent | mosfet | `2N7002K-7` | `2N7002K-13` | EQUIVALENT | 0.3200 | 119 | ordering table: same device and package, 7-inch reel (3000) vs 13-inch reel (10000) packaging code only |
| missed equivalent | mosfet | `BSS123-7-F` | `BSS123-13-F` | EQUIVALENT | 0.0000 | 120 | ordering table: same device and package, 7-inch reel (3000) vs 13-inch reel (10000) packaging code only |
| missed equivalent | mosfet | `BSS84-7-F` | `BSS84-13-F` | EQUIVALENT | 0.0000 | 121 | ordering table: same device and package, 7-inch reel (3000) vs 13-inch reel (10000) packaging code only |
| missed equivalent | mosfet | `DMG2305UX-7` | `DMG2305UX-13` | EQUIVALENT | 0.0000 | 122 | ordering table: same device and package, 7-inch reel (3000) vs 13-inch reel (10000) packaging code only |
| missed equivalent | mosfet | `DMN10H220L-7` | `DMN10H220L-13` | EQUIVALENT | 0.3385 | 123 | ordering table: same device and package, 7-inch reel (3000) vs 13-inch reel (10000) packaging code only |
| missed equivalent | mosfet | `DMP3099L-7` | `DMP3099L-13` | EQUIVALENT | 0.3273 | 124 | ordering table: same device and package, 7-inch reel (3000) vs 13-inch reel (10000) packaging code only |
| missed equivalent | mosfet | `DMN2310U-7` | `DMN2310U-13` | EQUIVALENT | 0.3273 | 125 | ordering table: same device and package, 7-inch reel (3000) vs 13-inch reel (10000) packaging code only |
| missed equivalent | mosfet | `DMN2400UV-7` | `DMN2400UV-13` | EQUIVALENT | 0.3333 | 126 | ordering table: same device and package, 7-inch reel (3000) vs 13-inch reel (10000) packaging code only |
| missed equivalent | mosfet | `DMN3115UDM-7` | `DMN3115UDM-13` | EQUIVALENT | 0.3385 | 127 | ordering table: same device and package, 7-inch reel (3000) vs 13-inch reel (10000) packaging code only |
| missed equivalent | mosfet | `DMN6075S-7` | `DMN6075S-13` | EQUIVALENT | 0.3273 | 128 | ordering table: same device and package, 7-inch reel (3000) vs 13-inch reel (10000) packaging code only |
| missed equivalent | mosfet | `DMN6140L-7` | `DMN6140L-13` | EQUIVALENT | 0.3273 | 129 | ordering table: same device and package, 7-inch reel (3000) vs 13-inch reel (10000) packaging code only |
| missed equivalent | mosfet | `DMN63D8L-7` | `DMN63D8L-13` | EQUIVALENT | 0.3273 | 130 | ordering table: same device and package, 7-inch reel (3000) vs 13-inch reel (10000) packaging code only |
| missed equivalent | mosfet | `DMN65D8L-7` | `DMN65D8L-13` | EQUIVALENT | 0.3273 | 131 | ordering table: same device and package, 7-inch reel (3000) vs 13-inch reel (10000) packaging code only |
| missed equivalent | mosfet | `DMP2035U-7` | `DMP2035U-13` | EQUIVALENT | 0.3273 | 132 | ordering table: same device and package, 7-inch reel (3000) vs 13-inch reel (10000) packaging code only |
| missed equivalent | mosfet | `DMP6350S-7` | `DMP6350S-13` | EQUIVALENT | 0.3273 | 133 | ordering table: same device and package, 7-inch reel (3000) vs 13-inch reel (10000) packaging code only |
| missed equivalent | mosfet | `2N7002-7-F` | `2N7002-13-F` | EQUIVALENT | 0.3273 | 134 | ordering table: same device and package, 7-inch reel (3000) vs 13-inch reel (10000) packaging code only |
| missed equivalent | mosfet | `2N7002DW-7-F` | `2N7002DW-13-F` | EQUIVALENT | 0.3385 | 135 | ordering table: same device and package, 7-inch reel (3000) vs 13-inch reel (10000) packaging code only |
| missed equivalent | mosfet | `DMG3402L-7` | `DMG3402L-13` | EQUIVALENT | 0.0000 | 136 | ordering table: same device and package, 7-inch reel (3000) vs 13-inch reel (10000) packaging code only |
| missed equivalent | mosfet | `DMG3406L-7` | `DMG3406L-13` | EQUIVALENT | 0.0000 | 137 | ordering table: same device and package, 7-inch reel (3000) vs 13-inch reel (10000) packaging code only |
| missed equivalent | mosfet | `DMN2004VK-7` | `DMN2004VK-13` | EQUIVALENT | 0.3333 | 138 | ordering table: same device and package, 7-inch reel (3000) vs 13-inch reel (10000) packaging code only |
| missed equivalent | mosfet | `DMN2058U-7` | `DMN2058U-13` | EQUIVALENT | 0.3273 | 139 | ordering table: same device and package, 7-inch reel (3000) vs 13-inch reel (10000) packaging code only |
| missed equivalent | mosfet | `DMN2230UQ-7` | `DMN2230UQ-13` | EQUIVALENT | 0.3333 | 140 | ordering table: same device and package, 7-inch reel (3000) vs 13-inch reel (10000) packaging code only |
| missed equivalent | mosfet | `DMN3060L-7` | `DMN3060L-13` | EQUIVALENT | 0.3273 | 141 | ordering table: same device and package, 7-inch reel (3000) vs 13-inch reel (10000) packaging code only |
| missed equivalent | mosfet | `DMP2008UFG-7` | `DMP2008UFG-13` | EQUIVALENT | 0.3385 | 142 | ordering table: same device and package, -7 vs -13 reel packaging code only |
| missed equivalent | mosfet | `DMP3099LQ-7` | `DMP3099LQ-13` | EQUIVALENT | 0.3333 | 143 | ordering table: same device and package, 7-inch reel (3000) vs 13-inch reel (10000) packaging code only |
| missed equivalent | opamp | `TL084HIDYYR` | `TL084HIDYYRG4` | EQUIVALENT | 0.3385 | 36 | TI SLOS081 orderable addendum: both SOT-23-THIN 14, 3000 T&R, -40 to 125C, marking T084HDYY; only the G4 suffix differs |
| missed equivalent | opamp | `LM139ADR` | `LM139ADRG4` | EQUIVALENT | 0.3200 | 55 | TI SLCS006 orderable addendum: both SOIC(D) 14, 2500 T&R, -55 to 125C, marking LM139A; only the G4 suffix differs |
| missed equivalent | opamp | `LM139DR` | `LM139DRG4` | EQUIVALENT | 0.3111 | 56 | TI SLCS006 orderable addendum: both SOIC(D) 14, 2500 T&R, -55 to 125C, marking LM139; only the G4 suffix differs |
| missed equivalent | opamp | `LM239ADR` | `LM239ADRG4` | EQUIVALENT | 0.3200 | 57 | TI SLCS006 orderable addendum: both SOIC(D) 14, 2500 T&R, -25 to 85C, marking LM239A; only the G4 suffix differs |
| missed equivalent | opamp | `LM339DR` | `LM339DRG4` | EQUIVALENT | 0.3111 | 58 | TI SLCS006 orderable addendum: both SOIC(D) 14, 2500 T&R, 0 to 70C, marking LM339; only the G4 suffix differs |
| missed equivalent | opamp | `LM339APWR` | `LM339APWRG4` | EQUIVALENT | 0.3273 | 59 | TI SLCS006 orderable addendum: both TSSOP(PW) 14, 2000 T&R, 0 to 70C, marking L339A; only the G4 suffix differs |
| missed equivalent | opamp | `LM339PWR` | `LM339PWRG4` | EQUIVALENT | 0.3200 | 60 | TI SLCS006 orderable addendum: both TSSOP(PW) 14, 2000 T&R, 0 to 70C, marking L339; only the G4 suffix differs |
| missed equivalent | opamp | `LM339N` | `LM339NE4` | EQUIVALENT | 0.3000 | 61 | TI SLCS006 orderable addendum: both PDIP(N) 14, tube of 25, 0 to 70C, marking LM339N; only the E4 suffix differs |
| missed equivalent | opamp | `LM2901PWR` | `LM2901PWRG4` | EQUIVALENT | 0.3273 | 62 | TI SLCS006 orderable addendum: both TSSOP(PW) 14, 2000 T&R, -40 to 125C, marking L2901; only the G4 suffix differs |
| missed equivalent | opamp | `LM2901DR` | `LM2901DRG4` | EQUIVALENT | 0.3200 | 63 | TI SLCS006 orderable addendum: both SOIC(D) 14, 2500 T&R, -40 to 125C, marking LM2901; only the G4 suffix differs |
| missed equivalent | opamp | `LM2901AVQDR` | `LM2901AVQDRG4` | EQUIVALENT | 0.3385 | 64 | TI SLCS006 orderable addendum: both SOIC(D) 14, 2500 T&R, -40 to 125C; only the G4 suffix differs |
| missed equivalent | opamp | `LM2901VQPWR` | `LM2901VQPWRG4` | EQUIVALENT | 0.3385 | 65 | TI SLCS006 orderable addendum: both TSSOP(PW) 14, 2000 T&R, -40 to 125C, marking L2901V; only the G4 suffix differs |
| missed equivalent | opamp | `LM211DR` | `LM211DRG4` | EQUIVALENT | 0.3111 | 81 | TI SLCS007 orderable addendum: both SOIC(D) 8, 2500 T&R, -40 to 85C, marking LM211; only the G4 suffix differs |
| missed equivalent | opamp | `LM211QDR` | `LM211QDRG4` | EQUIVALENT | 0.3200 | 82 | TI SLCS007 orderable addendum: both SOIC(D) 8, 2500 T&R, -40 to 125C, marking LM211Q; only the G4 suffix differs |
| missed equivalent | opamp | `LM311PWR` | `LM311PWRG4` | EQUIVALENT | 0.3200 | 83 | TI SLCS007 orderable addendum: both TSSOP(PW) 8, 2000 T&R, 0 to 70C, marking L311; only the G4 suffix differs |
| missed equivalent | opamp | `LM311PW` | `LM311PWG4` | EQUIVALENT | 0.3111 | 84 | TI SLCS007 orderable addendum: both TSSOP(PW) 8, tube of 150, 0 to 70C; only the G4 suffix differs |
| missed equivalent | opamp | `LM311P` | `LM311PE4` | EQUIVALENT | 0.3000 | 85 | TI SLCS007 orderable addendum: both PDIP(P) 8, tube of 50, 0 to 70C; only the E4 suffix differs |
| missed equivalent | opamp | `LM211P` | `LM211PE4` | EQUIVALENT | 0.3000 | 86 | TI SLCS007 orderable addendum: both PDIP(P) 8, tube of 50, -40 to 85C; only the E4 suffix differs |
| missed equivalent | opamp | `LM311D` | `LM311DR` | EQUIVALENT | 0.3429 | 87 | TI SLCS007 orderable addendum: both SOIC(D) 8, 0 to 70C, marking LM311; tube of 75 vs 2500 T&R is the only difference |
| missed equivalent | opamp | `LM211D` | `LM211DR` | EQUIVALENT | 0.3429 | 88 | TI SLCS007 orderable addendum: both SOIC(D) 8, -40 to 85C, marking LM211; tube of 75 vs 2500 T&R is the only difference |
| missed equivalent | opamp | `LM211PW` | `LM211PWR` | EQUIVALENT | 0.3500 | 89 | TI SLCS007 orderable addendum: both TSSOP(PW) 8, -40 to 85C, marking L211; tube of 150 vs 2000 T&R is the only difference |
| missed equivalent | opamp | `LM311PW` | `LM311PWR` | EQUIVALENT | 0.3500 | 90 | TI SLCS007 orderable addendum: both TSSOP(PW) 8, 0 to 70C, marking L311; tube of 150 vs 2000 T&R is the only difference |
| missed equivalent | opamp | `OP07DP` | `OP07DPE4` | EQUIVALENT | 0.0000 | 99 | TI SLOS099 orderable addendum: both PDIP(P) 8, tube of 50, 0 to 70C, marking OP07DP; only the E4 suffix differs |
| missed equivalent | opamp | `OP-07DPS` | `OP-07DPSR` | EQUIVALENT | 0.0000 | 101 | TI SLOS099 orderable addendum: both SO(PS) 8, 0 to 70C, marking OP-07D; tube of 80 vs 2000 T&R is the only difference |
| missed equivalent | opamp | `MCP6002-I/SN` | `MCP6002T-I/SN` | EQUIVALENT | 0.0000 | 111 | Microchip DS20001733 product identification system: T = tape and reel; same device, -40 to 85C, 8-lead SOIC |
| missed equivalent | opamp | `MCP6002-I/MS` | `MCP6002T-I/MS` | EQUIVALENT | 0.0000 | 112 | Microchip DS20001733 product identification system and ordering examples: T = tape and reel only; 8-lead MSOP, industrial |
| missed equivalent | opamp | `MCP6002-E/MC` | `MCP6002T-E/MC` | EQUIVALENT | 0.0000 | 113 | Microchip DS20001733 product identification system and ordering examples: T = tape and reel only; 8-lead DFN, extended |
| missed equivalent | opamp | `MCP6004-I/SL` | `MCP6004T-I/SL` | EQUIVALENT | 0.0000 | 114 | Microchip DS20001733 ordering examples: T = tape and reel only; 14-lead SOIC, industrial |
| missed equivalent | opamp | `MCP6004-I/ST` | `MCP6004T-I/ST` | EQUIVALENT | 0.0000 | 115 | Microchip DS20001733 ordering examples: T = tape and reel only; 14-lead TSSOP, industrial |
| missed equivalent | opamp | `MCP6001-I/OT` | `MCP6001T-I/OT` | EQUIVALENT | 0.0000 | 116 | Microchip DS20001733 product identification system: T = tape and reel only; 5-lead SOT-23, industrial |
| missed equivalent | opamp | `LM2904D` | `LM2904DT` | EQUIVALENT | 0.3500 | 143 | ST LM2904 order codes: both SO8, -40 to 125C, marking 2904; tube vs tape and reel is the only difference |
| missed equivalent | opamp | `LM393D` | `LM393DT` | EQUIVALENT | 0.3429 | 149 | ST LM193/LM293/LM393 ordering table: both SO8, 0 to 70C, marking 393; tube vs tape and reel is the only difference |
| missed equivalent | opamp | `LM293D` | `LM293DT` | EQUIVALENT | 0.3429 | 150 | ST LM193/LM293/LM393 ordering table: both SO8, -40 to 105C, marking 293; tube vs tape and reel is the only difference |
| missed equivalent | opamp | `MC33078DG` | `MC33078DR2G` | EQUIVALENT | 0.0000 | 158 | onsemi MC33078/D ordering information: both SOIC-8 Pb-free; 98 units per rail vs 2500 tape and reel is the only difference |
| missed equivalent | opamp | `MC33079DG` | `MC33079DR2G` | EQUIVALENT | 0.0000 | 159 | onsemi MC33078/D ordering information: both SOIC-14 Pb-free; 55 units per rail vs 2500 tape and reel is the only difference |
| missed equivalent | opamp | `MC33078P` | `MC33078PG` | EQUIVALENT | 0.0000 | 160 | onsemi MC33078/D ordering information: both PDIP-8, 50 units per rail; PG is the Pb-free version of P |
| missed equivalent | opamp | `MC33079P` | `MC33079PG` | EQUIVALENT | 0.0000 | 161 | onsemi MC33078/D ordering information: both PDIP-14, 25 units per rail; PG is the Pb-free version of P |
| missed equivalent | opamp | `LM393DG` | `LM393DR2G` | EQUIVALENT | 0.3111 | 167 | onsemi LM393/D ordering information: both SOIC-8, 0 to +70C; 98 units per rail vs 2500 tape and reel is the only difference |
| missed equivalent | opamp | `LM293DG` | `LM293DR2G` | EQUIVALENT | 0.3111 | 168 | onsemi LM393/D ordering information: both SOIC-8, -25 to +85C; rail vs tape and reel is the only difference |
| missed equivalent | opamp | `LM2903DG` | `LM2903DR2G` | EQUIVALENT | 0.3200 | 169 | onsemi LM393/D ordering information: both SOIC-8, -40 to +105C; rail vs tape and reel is the only difference |
| missed equivalent | opamp | `LM2903VDG` | `LM2903VDR2G` | EQUIVALENT | 0.3273 | 170 | onsemi LM393/D ordering information: both SOIC-8, -40 to +125C; rail vs tape and reel is the only difference |
| missed equivalent | opamp | `TLV9062IDGKR` | `TLV9062IDGKRG4` | EQUIVALENT | 0.0000 | 177 | TI SBOS839 orderable addendum: both VSSOP(DGK) 8, 2500 T&R, -40 to 125C, marking T062; only the G4 suffix differs |
| missed equivalent | opamp | `TLV9062IDR` | `TLV9062IDRG4` | EQUIVALENT | 0.0000 | 178 | TI SBOS839 orderable addendum: both SOIC(D) 8, 2500 T&R, -40 to 125C, marking TL9062; only the G4 suffix differs |
| missed equivalent | opamp | `TLV9061IDBVR` | `TLV9061IDBVRG4` | EQUIVALENT | 0.0000 | 179 | TI SBOS839 orderable addendum: both SOT-23(DBV) 5, 3000 T&R, -40 to 125C, marking 1OAF; only the G4 suffix differs |
| missed equivalent | opamp | `TLV9062IDGKR` | `TLV9062IDGKT` | EQUIVALENT | 0.0000 | 180 | TI SBOS839 orderable addendum: both VSSOP(DGK) 8, -40 to 125C, marking T062; large (2500) vs small (250) reel is the only difference |
| missed equivalent | opamp | `TLV9062IDSGR` | `TLV9062IDSGT` | EQUIVALENT | 0.0000 | 181 | TI SBOS839 orderable addendum: both WSON(DSG) 8, -40 to 125C, marking T062; large (3000) vs small (250) reel is the only difference |
| missed equivalent | opamp | `TLV9064IPWR` | `TLV9064IPWT` | EQUIVALENT | 0.0000 | 182 | TI SBOS839 orderable addendum: both TSSOP(PW) 14, -40 to 125C, marking TLV9064; large (2000) vs small (250) reel is the only difference |
| missed equivalent | opamp | `TLV9064IRUCR` | `TLV9064IRUCRG4` | EQUIVALENT | 0.0000 | 183 | TI SBOS839 orderable addendum: both QFN(RUC) 14, 3000 T&R, -40 to 125C; only the G4 suffix differs |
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
| missed equivalent | resistor | `RMC1/10K103FTP` | `RMC1/10K103FB` | EQUIVALENT | 0.0000 | 69 | Kamaya RMC part number description (mirror copy at tvsat.com.pl): only packaging code differs (TP paper tape vs B bulk loose package); style, K=100ppm, 103, F=1% same |
| missed equivalent | resistor | `RMC1/10K103FTP` | `RMC1/10K103FBA` | EQUIVALENT | 0.0000 | 70 | Kamaya RMC part number description (mirror copy at tvsat.com.pl): only packaging code differs (TP paper tape vs BA bulk case); style, K=100ppm, 103, F=1% same |
| missed equivalent | resistor | `RMC1/16K103FTP` | `RMC1/16K103FB` | EQUIVALENT | 0.0000 | 71 | Kamaya RMC part number description (mirror copy at tvsat.com.pl): only packaging code differs (TP paper tape vs B bulk loose package); style, K=100ppm, 103, F=1% same |
| missed equivalent | resistor | `RMC1/16K103FTP` | `RMC1/16K103FBA` | EQUIVALENT | 0.0000 | 72 | Kamaya RMC part number description (mirror copy at tvsat.com.pl): only packaging code differs (TP paper tape vs BA bulk case); style, K=100ppm, 103, F=1% same |
| missed equivalent | resistor | `RMC1/8K103FTP` | `RMC1/8K103FB` | EQUIVALENT | 0.0000 | 73 | Kamaya RMC part number description (mirror copy at tvsat.com.pl): only packaging code differs (TP paper tape vs B bulk loose package); style, K=100ppm, 103, F=1% same |
| missed equivalent | resistor | `RMC1/8K103FTP` | `RMC1/8K103FBA` | EQUIVALENT | 0.0000 | 74 | Kamaya RMC part number description (mirror copy at tvsat.com.pl): only packaging code differs (TP paper tape vs BA bulk case); style, K=100ppm, 103, F=1% same |
| missed equivalent | resistor | `RMC1/10K103JTP` | `RMC1/10K103JB` | EQUIVALENT | 0.0000 | 75 | Kamaya RMC part number description (mirror copy at tvsat.com.pl): only packaging code differs (TP paper tape vs B bulk); J=5%, 103 same |
| missed equivalent | resistor | `RMC1/16K103JTP` | `RMC1/16K103JB` | EQUIVALENT | 0.0000 | 76 | Kamaya RMC part number description (mirror copy at tvsat.com.pl): only packaging code differs (TP paper tape vs B bulk); J=5%, 103 same |
| missed equivalent | resistor | `WR06X1002FTL` | `WR06X1002FQL` | EQUIVALENT | 0.0000 | 101 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only packaging code differs (T = 7 inch reel vs Q = 10 inch reel) |
| missed equivalent | resistor | `WR06X1002FTL` | `WR06X1002FGL` | EQUIVALENT | 0.0000 | 102 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only packaging code differs (T = 7 inch reel vs G = 13 inch reel) |
| missed equivalent | resistor | `WR06X1002FTL` | `WR06X1002FBL` | EQUIVALENT | 0.0000 | 103 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only packaging code differs (T = 7 inch reel vs B = bulk) |
| missed equivalent | resistor | `WR06X1003FTL` | `WR06X1003FQL` | EQUIVALENT | 0.0000 | 104 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only packaging code differs (T = 7 inch reel vs Q = 10 inch reel) |
| missed equivalent | resistor | `WR06X1003FTL` | `WR06X1003FGL` | EQUIVALENT | 0.0000 | 105 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only packaging code differs (T = 7 inch reel vs G = 13 inch reel) |
| missed equivalent | resistor | `WR06X1003FTL` | `WR06X1003FBL` | EQUIVALENT | 0.0000 | 106 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only packaging code differs (T = 7 inch reel vs B = bulk) |
| missed equivalent | resistor | `WR06X1001FTL` | `WR06X1001FT` | EQUIVALENT | 0.0000 | 107 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only termination code differs (L = Sn base lead free vs blank = SnPb base); size, 1001, F=1% same |
| missed equivalent | resistor | `WR08X1002FTL` | `WR08X1002FQL` | EQUIVALENT | 0.0000 | 108 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only packaging code differs (T = 7 inch reel vs Q = 10 inch reel) |
| missed equivalent | resistor | `WR08X1002FTL` | `WR08X1002FGL` | EQUIVALENT | 0.0000 | 109 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only packaging code differs (T = 7 inch reel vs G = 13 inch reel) |
| missed equivalent | resistor | `WR08X1002FTL` | `WR08X1002FBL` | EQUIVALENT | 0.0000 | 110 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only packaging code differs (T = 7 inch reel vs B = bulk) |
| missed equivalent | resistor | `WR08X1003FTL` | `WR08X1003FQL` | EQUIVALENT | 0.0000 | 111 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only packaging code differs (T = 7 inch reel vs Q = 10 inch reel) |
| missed equivalent | resistor | `WR08X1003FTL` | `WR08X1003FGL` | EQUIVALENT | 0.0000 | 112 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only packaging code differs (T = 7 inch reel vs G = 13 inch reel) |
| missed equivalent | resistor | `WR08X1003FTL` | `WR08X1003FBL` | EQUIVALENT | 0.0000 | 113 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only packaging code differs (T = 7 inch reel vs B = bulk) |
| missed equivalent | resistor | `WR08X1001FTL` | `WR08X1001FT` | EQUIVALENT | 0.0000 | 114 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only termination code differs (L = Sn base lead free vs blank = SnPb base); size, 1001, F=1% same |
| missed equivalent | resistor | `WR12X1002FTL` | `WR12X1002FQL` | EQUIVALENT | 0.0000 | 115 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only packaging code differs (T = 7 inch reel vs Q = 10 inch reel) |
| missed equivalent | resistor | `WR12X1002FTL` | `WR12X1002FGL` | EQUIVALENT | 0.0000 | 116 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only packaging code differs (T = 7 inch reel vs G = 13 inch reel) |
| missed equivalent | resistor | `WR12X1002FTL` | `WR12X1002FBL` | EQUIVALENT | 0.0000 | 117 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only packaging code differs (T = 7 inch reel vs B = bulk) |
| missed equivalent | resistor | `WR12X1003FTL` | `WR12X1003FQL` | EQUIVALENT | 0.0000 | 118 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only packaging code differs (T = 7 inch reel vs Q = 10 inch reel) |
| missed equivalent | resistor | `WR12X1003FTL` | `WR12X1003FGL` | EQUIVALENT | 0.0000 | 119 | Walsin WR12X/WR08X/WR06X v17 catalogue numbers (mirror copy at pccomponents.com): only packaging code differs (T = 7 inch reel vs G = 13 inch reel) |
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
| missed equivalent | resistor | `MRS16000C5119FCT00` | `MRS16000C5119FRP00` | EQUIVALENT | 0.3556 | 51 | Vishay MRS16/MRS25: only packaging code differs (CT/RP/C1 per packaging table); type, TCR C=50ppm/K, F=1%, value same |
| missed equivalent | resistor | `MRS16000C5119FCT00` | `MRS16000C5119FC100` | EQUIVALENT | 0.3778 | 52 | Vishay MRS16/MRS25: only packaging code differs (CT/RP/C1 per packaging table); type, TCR C=50ppm/K, F=1%, value same |
| missed equivalent | resistor | `MRS16000C1001FCT00` | `MRS16000C1001FRP00` | EQUIVALENT | 0.3556 | 53 | Vishay MRS16/MRS25: only packaging code differs (CT/RP/C1 per packaging table); type, TCR C=50ppm/K, F=1%, value same |
| missed equivalent | resistor | `MRS25000C5119FCT00` | `MRS25000C5119FRP00` | EQUIVALENT | 0.3556 | 54 | Vishay MRS16/MRS25: only packaging code differs (CT/RP/C1 per packaging table); type, TCR C=50ppm/K, F=1%, value same |
| missed equivalent | resistor | `MRS25000C5119FRP00` | `MRS25000C5119FC100` | EQUIVALENT | 0.3556 | 55 | Vishay MRS16/MRS25: only packaging code differs (CT/RP/C1 per packaging table); type, TCR C=50ppm/K, F=1%, value same |
| missed equivalent | resistor | `MRS25000C1001FCT00` | `MRS25000C1001FC100` | EQUIVALENT | 0.3778 | 56 | Vishay MRS16/MRS25: only packaging code differs (CT/RP/C1 per packaging table); type, TCR C=50ppm/K, F=1%, value same |
| missed equivalent | resistor | `PTN1206E1002BBT1` | `PTN1206E1002BBT5` | EQUIVALENT | 0.0000 | 62 | Vishay PTN: only tape-and-reel packaging code differs (T0/T1/T3/T5/TF = reel quantities per Global Part Number table); size, TCR, value, tolerance, termination same |
| missed equivalent | resistor | `PTN1206E1002BBT1` | `PTN1206E1002BBT3` | EQUIVALENT | 0.0000 | 63 | Vishay PTN: only tape-and-reel packaging code differs (T0/T1/T3/T5/TF = reel quantities per Global Part Number table); size, TCR, value, tolerance, termination same |
| missed equivalent | resistor | `PTN1206E1002BBT0` | `PTN1206E1002BBT1` | EQUIVALENT | 0.0000 | 64 | Vishay PTN: only tape-and-reel packaging code differs (T0/T1/T3/T5/TF = reel quantities per Global Part Number table); size, TCR, value, tolerance, termination same |
| missed equivalent | resistor | `PTN0805H4991DBT1` | `PTN0805H4991DBT5` | EQUIVALENT | 0.0000 | 65 | Vishay PTN: only tape-and-reel packaging code differs (T0/T1/T3/T5/TF = reel quantities per Global Part Number table); size, TCR, value, tolerance, termination same |
| missed equivalent | resistor | `PTN0603E1001BBT1` | `PTN0603E1001BBT3` | EQUIVALENT | 0.0000 | 66 | Vishay PTN: only tape-and-reel packaging code differs (T0/T1/T3/T5/TF = reel quantities per Global Part Number table); size, TCR, value, tolerance, termination same |
| missed equivalent | resistor | `PTN0603E1001BST1` | `PTN0603E1001BST5` | EQUIVALENT | 0.0000 | 67 | Vishay PTN: only tape-and-reel packaging code differs (T0/T1/T3/T5/TF = reel quantities per Global Part Number table); size, TCR, value, tolerance, termination same |
| missed equivalent | resistor | `PTN0402H1002FBT1` | `PTN0402H1002FBT5` | EQUIVALENT | 0.0000 | 68 | Vishay PTN: only tape-and-reel packaging code differs (T0/T1/T3/T5/TF = reel quantities per Global Part Number table); size, TCR, value, tolerance, termination same |
| missed equivalent | resistor | `PTN1206E1002BBTF` | `PTN1206E1002BBT1` | EQUIVALENT | 0.0000 | 69 | Vishay PTN: only tape-and-reel packaging code differs (T0/T1/T3/T5/TF = reel quantities per Global Part Number table); size, TCR, value, tolerance, termination same |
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
| false equivalence | transistor | `BC849B` | `BC849C` | NOT_EQUIVALENT | 0.9562 | 310 | Philips/Nexperia BC849;BC850 limiting values and marking table: same 30 V type, gain selection B vs C (marking 2B vs 2C) |
| false equivalence | transistor | `BC850B` | `BC850C` | NOT_EQUIVALENT | 0.9562 | 311 | Philips/Nexperia BC849;BC850 limiting values and marking table: same 45 V type, gain selection B vs C (marking 2F vs 2G) |
| false equivalence | transistor | `BC849B` | `BC850C` | NOT_EQUIVALENT | 0.9425 | 312 | Philips/Nexperia BC849;BC850 limiting values and marking table: VCEO 30 V vs 45 V and gain selection B vs C |
| false equivalence | transistor | `BC857A` | `BC857B` | NOT_EQUIVALENT | 0.9562 | 318 | NXP BC856;BC857;BC858 limiting values/hFE: gain selection A vs B |
| false equivalence | transistor | `BC857B` | `BC857C` | NOT_EQUIVALENT | 0.9562 | 319 | NXP BC856;BC857;BC858 limiting values/hFE: gain selection B (200-450) vs C (420-800) |
| false equivalence | transistor | `BC856A` | `BC856B` | NOT_EQUIVALENT | 0.9562 | 320 | NXP BC856;BC857;BC858 limiting values/hFE: gain selection A vs B |
| false equivalence | transistor | `BC846A` | `BC846B` | NOT_EQUIVALENT | 0.9562 | 327 | NXP BC846/BC546 series: gain group A (110-220) vs B (200-450) |
| false equivalence | transistor | `BC546A` | `BC546B` | NOT_EQUIVALENT | 0.9562 | 328 | NXP BC846/BC546 series: gain group A vs B |
| missed equivalent | transistor | `BC846,215` | `BC846,235` | EQUIVALENT | 0.3556 | 336 | NXP BC846/BC546 series: packing table: same SOT23 type, only 12NC packing code differs (-215 vs -235, reel quantity 3000 vs 10000) |
| missed equivalent | transistor | `BC846W,115` | `BC846W,135` | EQUIVALENT | 0.3600 | 337 | NXP BC846/BC546 series: packing table: -115 vs -135 only changes reel quantity, same SOT323 type |
| missed equivalent | transistor | `BC846T,115` | `BC846T,135` | EQUIVALENT | 0.3600 | 338 | NXP BC846/BC546 series: packing table: -115 vs -135 only changes reel quantity, same SOT416 type |
| missed equivalent | transistor | `BC546A,412` | `BC546A,126` | EQUIVALENT | 0.3200 | 339 | NXP BC846/BC546 series: packing table: SOT54 bulk (-412) vs tape ammopack (-126), same BC546A |
| missed equivalent | transistor | `BC546B,116` | `BC546B,126` | EQUIVALENT | 0.3600 | 340 | NXP BC846/BC546 series: packing table: tape and reel (-116) vs tape ammopack (-126), same BC546B |
| missed equivalent | transistor | `BC546A,412` | `BC546A,116` | EQUIVALENT | 0.3200 | 341 | NXP BC846/BC546 series: packing table: bulk (-412) vs tape and reel (-116), same BC546A |
| missed equivalent | transistor | `BCP56,115` | `BCP56,135` | EQUIVALENT | 0.0000 | 352 | NXP BC639;BCP56;BCX56 (80 V, 1 A NPN): packing table: 8 mm pitch 12 mm tape and reel, -115 vs -135 only changes reel quantity |
| missed equivalent | transistor | `BCX56,115` | `BCX56,135` | EQUIVALENT | 0.0000 | 353 | NXP BC639;BCP56;BCX56 (80 V, 1 A NPN): packing table: SOT89 T1 reel, -115 vs -135 only reel quantity |
| missed equivalent | transistor | `TIP31C-BP` | `TIP31C-BP-HF` | EQUIVALENT | 0.0000 | 414 | Micro Commercial (MCC) TIP31/A/B/C datasheet ratings and ordering information: "-HF" suffix only adds halogen-free; same device, bulk packing |
| missed equivalent | transistor | `TIP31A-BP` | `TIP31A-BP-HF` | EQUIVALENT | 0.0000 | 415 | Micro Commercial (MCC) TIP31/A/B/C datasheet ratings and ordering information: "-HF" suffix only adds halogen-free; same device |
| missed equivalent | transistor | `TIP41C-BP` | `TIP41C-BP-HF` | EQUIVALENT | 0.0000 | 420 | Micro Commercial (MCC) TIP41/A/B/C datasheet ratings and ordering information: "-HF" suffix only adds halogen-free; same device, bulk packing |
| missed equivalent | transistor | `TIP41A-BP` | `TIP41A-BP-HF` | EQUIVALENT | 0.0000 | 421 | Micro Commercial (MCC) TIP41/A/B/C datasheet ratings and ordering information: "-HF" suffix only adds halogen-free; same device |
| missed equivalent | transistor | `TIP42C-BP` | `TIP42C-BP-HF` | EQUIVALENT | 0.0000 | 423 | Micro Commercial (MCC) TIP42 series (PNP, IC -6 A): "-HF" suffix only adds halogen-free, same bulk device |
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
| missed equivalent | transistor | `TIP120` | `TIP120G` | EQUIVALENT | 0.0000 | 9 | onsemi TIP120 ordering table: G suffix = Pb-Free, same TO-220 package and 50/rail |
| missed equivalent | transistor | `TIP121` | `TIP121G` | EQUIVALENT | 0.0000 | 10 | onsemi TIP120 ordering table: G suffix = Pb-Free, same TO-220 package and 50/rail |
| missed equivalent | transistor | `TIP122` | `TIP122G` | EQUIVALENT | 0.0000 | 11 | onsemi TIP120 ordering table: G suffix = Pb-Free, same TO-220 package and 50/rail |
| missed equivalent | transistor | `TIP125` | `TIP125G` | EQUIVALENT | 0.0000 | 12 | onsemi TIP120 ordering table: G suffix = Pb-Free, same TO-220 package and 50/rail |
| missed equivalent | transistor | `TIP126` | `TIP126G` | EQUIVALENT | 0.0000 | 13 | onsemi TIP120 ordering table: G suffix = Pb-Free, same TO-220 package and 50/rail |
| missed equivalent | transistor | `TIP127` | `TIP127G` | EQUIVALENT | 0.0000 | 14 | onsemi TIP120 ordering table: G suffix = Pb-Free, same TO-220 package and 50/rail |
| false equivalence | transistor | `BC817-16LT1G` | `BC817-25LT1G` | NOT_EQUIVALENT | 0.9562 | 49 | Electrical table: hFE groups -16 100-250, -25 160-400, -40 250-600 (marking 6A/6B/6C) |
| false equivalence | transistor | `BC817-25LT1G` | `BC817-40LT1G` | NOT_EQUIVALENT | 0.9562 | 50 | Electrical table: hFE groups -16 100-250, -25 160-400, -40 250-600 (marking 6A/6B/6C) |
| false equivalence | transistor | `BC817-16LT1G` | `BC817-40LT1G` | NOT_EQUIVALENT | 0.9562 | 51 | Electrical table: hFE groups -16 100-250, -25 160-400, -40 250-600 (marking 6A/6B/6C) |
| false equivalence | transistor | `BC817-16LT3G` | `BC817-25LT3G` | NOT_EQUIVALENT | 0.9562 | 52 | Electrical table: hFE groups -16 100-250, -25 160-400, -40 250-600 (marking 6A/6B/6C) |
| false equivalence | transistor | `BC817-25LT3G` | `BC817-40LT3G` | NOT_EQUIVALENT | 0.9562 | 53 | Electrical table: hFE groups -16 100-250, -25 160-400, -40 250-600 (marking 6A/6B/6C) |
| false equivalence | transistor | `BC817-16LT3G` | `BC817-40LT3G` | NOT_EQUIVALENT | 0.9562 | 54 | Electrical table: hFE groups -16 100-250, -25 160-400, -40 250-600 (marking 6A/6B/6C) |
| false equivalence | transistor | `BC817-16LT1G` | `BC817-40LT3G` | NOT_EQUIVALENT | 0.9562 | 55 | Electrical table: hFE groups -16 100-250, -25 160-400, -40 250-600 (marking 6A/6B/6C) |
| false equivalence | transistor | `BC847ALT1G` | `BC847BLT1G` | NOT_EQUIVALENT | 0.9562 | 81 | Electrical table: hFE at 2 mA group A 110-220, B 200-450, C 420-800 |
| false equivalence | transistor | `BC847BLT1G` | `BC847CLT1G` | NOT_EQUIVALENT | 0.9562 | 82 | Electrical table: hFE at 2 mA group A 110-220, B 200-450, C 420-800 |
| false equivalence | transistor | `BC846BLT1G` | `BC846CLT1G` | NOT_EQUIVALENT | 0.9562 | 83 | Electrical table: hFE at 2 mA group A 110-220, B 200-450, C 420-800 |
| false equivalence | transistor | `BC847ALT3G` | `BC847CLT3G` | NOT_EQUIVALENT | 0.9562 | 84 | Electrical table: hFE at 2 mA group A 110-220, B 200-450, C 420-800 |
| false equivalence | transistor | `BC848BLT1G` | `BC848CLT1G` | NOT_EQUIVALENT | 0.9562 | 85 | Electrical table: hFE at 2 mA group A 110-220, B 200-450, C 420-800 |
| false equivalence | transistor | `BC549CTA` | `BC550CTA` | NOT_EQUIVALENT | 0.9863 | 106 | Max ratings: NPN VCEO BC546 65 V, BC547/BC550 45 V, BC548/BC549 30 V |
| false equivalence | transistor | `BC547BTA` | `BC547CTA` | NOT_EQUIVALENT | 0.9562 | 110 | hFE classification: A 110-220, B 200-450, C 420-800 |
| false equivalence | transistor | `BC547ATA` | `BC547BTA` | NOT_EQUIVALENT | 0.9562 | 111 | hFE classification: A 110-220, B 200-450, C 420-800 |
| false equivalence | transistor | `BC546ATA` | `BC546BTA` | NOT_EQUIVALENT | 0.9562 | 112 | hFE classification: A 110-220, B 200-450, C 420-800 |
| false equivalence | transistor | `BC548BTA` | `BC548CTA` | NOT_EQUIVALENT | 0.9562 | 113 | hFE classification: A 110-220, B 200-450, C 420-800 |
| false equivalence | transistor | `BC549BTA` | `BC549CTA` | NOT_EQUIVALENT | 0.9562 | 114 | hFE classification: A 110-220, B 200-450, C 420-800 |
| false equivalence | transistor | `BC547CBU` | `BC550CBU` | NOT_EQUIVALENT | 1.0000 | 115 | BC549/BC550 are low-noise types (noise figure spec) with VEBO 5 V; BC547 has VEBO 6 V and no noise figure limit; BC548 vs BC549 same VCEO 30 V |
| false equivalence | transistor | `BC548CTA` | `BC549CTA` | NOT_EQUIVALENT | 1.0000 | 116 | BC549/BC550 are low-noise types (noise figure spec) with VEBO 5 V; BC547 has VEBO 6 V and no noise figure limit; BC548 vs BC549 same VCEO 30 V |
| missed equivalent | transistor | `TIP42C` | `TIP42CTU` | EQUIVALENT | 0.0000 | 123 | onsemi/Fairchild TIP42C ordering table: same TO-220 PNP device, bulk vs rail only |
| missed equivalent | transistor | `MMBT2222A-7-F` | `MMBT2222A-13-F` | EQUIVALENT | 0.0000 | 126 | Diodes MMBT2222A ordering table: same SOT23 part, reel size 7 in (3000) vs 13 in (10000) only |
| missed equivalent | transistor | `MMBT3904-7-F` | `MMBT3904-13-F` | EQUIVALENT | 0.0000 | 128 | Diodes MMBT3904 ordering table: same SOT23 part, reel size 7 in (3000) vs 13 in (10000) only |
| missed equivalent | voltage_regulator | `L7905CV` | `L7905CV-DG` | EQUIVALENT | 0.2800 | 28 | ST L79 Table 15 order codes: same TO-220 row (same negative output voltage and grade); only single-gauge vs dual-gauge column differs |
| missed equivalent | voltage_regulator | `L7912CV` | `L7912CV-DG` | EQUIVALENT | 0.2800 | 29 | ST L79 Table 15 order codes: same TO-220 row (same negative output voltage and grade); only single-gauge vs dual-gauge column differs |
| missed equivalent | voltage_regulator | `L7915CV` | `L7915CV-DG` | EQUIVALENT | 0.2800 | 30 | ST L79 Table 15 order codes: same TO-220 row (same negative output voltage and grade); only single-gauge vs dual-gauge column differs |
| missed equivalent | voltage_regulator | `L7908CV` | `L7908CV-DG` | EQUIVALENT | 0.2800 | 31 | ST L79 Table 15 order codes: same TO-220 row (same negative output voltage and grade); only single-gauge vs dual-gauge column differs |
| missed equivalent | voltage_regulator | `L7905ACV` | `L7905ACV-DG` | EQUIVALENT | 0.2909 | 32 | ST L79 Table 15 order codes: same TO-220 row (same negative output voltage and grade); only single-gauge vs dual-gauge column differs |
| missed equivalent | voltage_regulator | `L7912ACV` | `L7912ACV-DG` | EQUIVALENT | 0.2909 | 33 | ST L79 Table 15 order codes: same TO-220 row (same negative output voltage and grade); only single-gauge vs dual-gauge column differs |
| missed equivalent | voltage_regulator | `L7915ACV` | `L7915ACV-DG` | EQUIVALENT | 0.2909 | 34 | ST L79 Table 15 order codes: same TO-220 row (same negative output voltage and grade); only single-gauge vs dual-gauge column differs |
| missed equivalent | voltage_regulator | `LM2576HVS-12/NOPB` | `LM2576HVSX-12/NOPB` | EQUIVALENT | 0.0000 | 62 | TI LM2576 package option addendum: same DDPAK/TO-263 (KTT) 5-pin, output and -40 to 125 C; only carrier differs (tube 45 vs large T&R 500) |
| missed equivalent | voltage_regulator | `LM2576HVS-3.3/NOPB` | `LM2576HVSX-3.3/NOPB` | EQUIVALENT | 0.0000 | 63 | TI LM2576 package option addendum: same DDPAK/TO-263 (KTT) 5-pin, output and -40 to 125 C; only carrier differs (tube 45 vs large T&R 500) |
| missed equivalent | voltage_regulator | `LM2576HVS-5.0/NOPB` | `LM2576HVSX-5.0/NOPB` | EQUIVALENT | 0.0000 | 64 | TI LM2576 package option addendum: same DDPAK/TO-263 (KTT) 5-pin, output and -40 to 125 C; only carrier differs (tube 45 vs large T&R 500) |
| missed equivalent | voltage_regulator | `LM2576HVS-ADJ/NOPB` | `LM2576HVSX-ADJ/NOPB` | EQUIVALENT | 0.0000 | 65 | TI LM2576 package option addendum: same DDPAK/TO-263 (KTT) 5-pin, output and -40 to 125 C; only carrier differs (tube 45 vs large T&R 500) |
| missed equivalent | voltage_regulator | `LM2576S-3.3/NOPB` | `LM2576SX-3.3/NOPB` | EQUIVALENT | 0.0000 | 66 | TI LM2576 package option addendum: same DDPAK/TO-263 (KTT) 5-pin, output and -40 to 125 C; only carrier differs (tube 45 vs large T&R 500) |
| missed equivalent | voltage_regulator | `LM2576S-5.0/NOPB` | `LM2576SX-5.0/NOPB` | EQUIVALENT | 0.0000 | 67 | TI LM2576 package option addendum: same DDPAK/TO-263 (KTT) 5-pin, output and -40 to 125 C; only carrier differs (tube 45 vs large T&R 500) |
| missed equivalent | voltage_regulator | `LM2937ES-12/NOPB` | `LM2937ESX-12/NOPB` | EQUIVALENT | 0.0000 | 82 | TI LM2937 package option addendum: same DDPAK/TO-263 (KTT) 3-pin, output and -40 to 125 C; only carrier differs (tube 45 vs large T&R 500) |
| missed equivalent | voltage_regulator | `LM2937ES-15/NOPB` | `LM2937ESX-15/NOPB` | EQUIVALENT | 0.0000 | 83 | TI LM2937 package option addendum: same DDPAK/TO-263 (KTT) 3-pin, output and -40 to 125 C; only carrier differs (tube 45 vs large T&R 500) |
| missed equivalent | voltage_regulator | `LM2940CS-12/NOPB` | `LM2940CSX-12/NOPB` | EQUIVALENT | 0.0000 | 93 | TI LM2940 package option addendum: same DDPAK/TO-263 (KTT) 3-pin, output and temperature range; only carrier differs (tube 45 vs large T&R 500) |
| missed equivalent | voltage_regulator | `LM2940CS-15/NOPB` | `LM2940CSX-15/NOPB` | EQUIVALENT | 0.0000 | 94 | TI LM2940 package option addendum: same DDPAK/TO-263 (KTT) 3-pin, output and temperature range; only carrier differs (tube 45 vs large T&R 500) |
| missed equivalent | voltage_regulator | `LM2940CS-9.0/NOPB` | `LM2940CSX-9.0/NOPB` | EQUIVALENT | 0.0000 | 95 | TI LM2940 package option addendum: same DDPAK/TO-263 (KTT) 3-pin, output and temperature range; only carrier differs (tube 45 vs large T&R 500) |
| missed equivalent | voltage_regulator | `LM2940S-5.0/NOPB` | `LM2940SX-5.0/NOPB` | EQUIVALENT | 0.0000 | 96 | TI LM2940 package option addendum: same DDPAK/TO-263 (KTT) 3-pin, output and temperature range; only carrier differs (tube 45 vs large T&R 500) |
| missed equivalent | voltage_regulator | `LM2940S-8.0/NOPB` | `LM2940SX-8.0/NOPB` | EQUIVALENT | 0.0000 | 97 | TI LM2940 package option addendum: same DDPAK/TO-263 (KTT) 3-pin, output and temperature range; only carrier differs (tube 45 vs large T&R 500) |
| missed equivalent | voltage_regulator | `LM2940S-9.0/NOPB` | `LM2940SX-9.0/NOPB` | EQUIVALENT | 0.0000 | 98 | TI LM2940 package option addendum: same DDPAK/TO-263 (KTT) 3-pin, output and temperature range; only carrier differs (tube 45 vs large T&R 500) |
| missed equivalent | voltage_regulator | `LM2940S-10/NOPB` | `LM2940SX-10/NOPB` | EQUIVALENT | 0.0000 | 99 | TI LM2940 package option addendum: same DDPAK/TO-263 (KTT) 3-pin, output and temperature range; only carrier differs (tube 45 vs large T&R 500) |
| missed equivalent | voltage_regulator | `LM2940S-12/NOPB` | `LM2940SX-12/NOPB` | EQUIVALENT | 0.0000 | 100 | TI LM2940 package option addendum: same DDPAK/TO-263 (KTT) 3-pin, output and temperature range; only carrier differs (tube 45 vs large T&R 500) |
| missed equivalent | voltage_regulator | `TLV75507PDQNR` | `TLV75507PDQNT` | EQUIVALENT | 0.0000 | 135 | TI TLV755P device nomenclature and addendum: last letter is package quantity (R reel 3000, T tape 250); same X2SON DQN package, voltage and -40 to 125 C |
| missed equivalent | voltage_regulator | `TLV75509PDQNR` | `TLV75509PDQNT` | EQUIVALENT | 0.0000 | 136 | TI TLV755P device nomenclature and addendum: last letter is package quantity (R reel 3000, T tape 250); same X2SON DQN package, voltage and -40 to 125 C |
| missed equivalent | voltage_regulator | `TLV75510PDQNR` | `TLV75510PDQNT` | EQUIVALENT | 0.0000 | 137 | TI TLV755P device nomenclature and addendum: last letter is package quantity (R reel 3000, T tape 250); same X2SON DQN package, voltage and -40 to 125 C |
| missed equivalent | voltage_regulator | `TLV75512PDQNR` | `TLV75512PDQNT` | EQUIVALENT | 0.0000 | 138 | TI TLV755P device nomenclature and addendum: last letter is package quantity (R reel 3000, T tape 250); same X2SON DQN package, voltage and -40 to 125 C |
| missed equivalent | voltage_regulator | `TLV75515PDQNR` | `TLV75515PDQNT` | EQUIVALENT | 0.0000 | 139 | TI TLV755P device nomenclature and addendum: last letter is package quantity (R reel 3000, T tape 250); same X2SON DQN package, voltage and -40 to 125 C |
| missed equivalent | voltage_regulator | `TLV75518PDQNR` | `TLV75518PDQNT` | EQUIVALENT | 0.0000 | 140 | TI TLV755P device nomenclature and addendum: last letter is package quantity (R reel 3000, T tape 250); same X2SON DQN package, voltage and -40 to 125 C |
| missed equivalent | voltage_regulator | `TLV75525PDQNR` | `TLV75525PDQNT` | EQUIVALENT | 0.0000 | 141 | TI TLV755P device nomenclature and addendum: last letter is package quantity (R reel 3000, T tape 250); same X2SON DQN package, voltage and -40 to 125 C |
| missed equivalent | voltage_regulator | `TLV75528PDQNR` | `TLV75528PDQNT` | EQUIVALENT | 0.0000 | 142 | TI TLV755P device nomenclature and addendum: last letter is package quantity (R reel 3000, T tape 250); same X2SON DQN package, voltage and -40 to 125 C |
| missed equivalent | voltage_regulator | `TLV75530PDQNR` | `TLV75530PDQNT` | EQUIVALENT | 0.0000 | 143 | TI TLV755P device nomenclature and addendum: last letter is package quantity (R reel 3000, T tape 250); same X2SON DQN package, voltage and -40 to 125 C |
| missed equivalent | voltage_regulator | `TLV75533PDQNR` | `TLV75533PDQNT` | EQUIVALENT | 0.0000 | 144 | TI TLV755P device nomenclature and addendum: last letter is package quantity (R reel 3000, T tape 250); same X2SON DQN package, voltage and -40 to 125 C |
| missed equivalent | voltage_regulator | `TPS5430DDA` | `TPS5430DDAR` | EQUIVALENT | 0.0000 | 160 | TI TPS5430/31 package option addendum: same SO PowerPAD (DDA) 8-pin and -40 to 125 C; only carrier differs (tube 75 vs large T&R 2500) |
| missed equivalent | voltage_regulator | `TPS5431DDA` | `TPS5431DDAR` | EQUIVALENT | 0.0000 | 161 | TI TPS5430/31 package option addendum: same SO PowerPAD (DDA) 8-pin and -40 to 125 C; only carrier differs (tube 75 vs large T&R 2500) |
| missed equivalent | voltage_regulator | `MC78M05CDTG` | `MC78M05CDTRKG` | EQUIVALENT | 0.0000 | 165 | onsemi MC78M00 ordering information: same DPAK-3, voltage and temperature range; only shipping differs (75 units/rail vs 2500 tape and reel) |
| missed equivalent | voltage_regulator | `MC78M05ABDTG` | `MC78M05ABDTRKG` | EQUIVALENT | 0.0000 | 166 | onsemi MC78M00 ordering information: same DPAK-3, voltage and temperature range; only shipping differs (75 units/rail vs 2500 tape and reel) |
| missed equivalent | voltage_regulator | `MC78M05BDTG` | `MC78M05BDTRKG` | EQUIVALENT | 0.0000 | 167 | onsemi MC78M00 ordering information: same DPAK-3, voltage and temperature range; only shipping differs (75 units/rail vs 2500 tape and reel) |
| missed equivalent | voltage_regulator | `MC78M12CDTG` | `MC78M12CDTRKG` | EQUIVALENT | 0.0000 | 168 | onsemi MC78M00 ordering information: same DPAK-3, voltage and temperature range; only shipping differs (75 units/rail vs 2500 tape and reel) |
| missed equivalent | voltage_regulator | `MC78M12BDTG` | `MC78M12BDTRKG` | EQUIVALENT | 0.0000 | 169 | onsemi MC78M00 ordering information: same DPAK-3, voltage and temperature range; only shipping differs (75 units/rail vs 2500 tape and reel) |
| missed equivalent | voltage_regulator | `MC78M15CDTG` | `MC78M15CDTRKG` | EQUIVALENT | 0.0000 | 170 | onsemi MC78M00 ordering information: same DPAK-3, voltage and temperature range; only shipping differs (75 units/rail vs 2500 tape and reel) |
| missed equivalent | voltage_regulator | `MC78L05ABDG` | `MC78L05ABDR2G` | EQUIVALENT | 0.0000 | 186 | onsemi MC78L00A ordering information: same package, voltage and temperature range; only shipping differs (rail/bag vs tape and reel/ammo pack) |
| missed equivalent | voltage_regulator | `MC78L05ACDG` | `MC78L05ACDR2G` | EQUIVALENT | 0.0000 | 187 | onsemi MC78L00A ordering information: same package, voltage and temperature range; only shipping differs (rail/bag vs tape and reel/ammo pack) |
| missed equivalent | voltage_regulator | `MC78L05ABPG` | `MC78L05ABPRAG` | EQUIVALENT | 0.0000 | 188 | onsemi MC78L00A ordering information: same package, voltage and temperature range; only shipping differs (rail/bag vs tape and reel/ammo pack) |
| missed equivalent | voltage_regulator | `MC78L05ACPG` | `MC78L05ACPRAG` | EQUIVALENT | 0.0000 | 189 | onsemi MC78L00A ordering information: same package, voltage and temperature range; only shipping differs (rail/bag vs tape and reel/ammo pack) |
| missed equivalent | voltage_regulator | `MC78L05ABPG` | `MC78L05ABPRMG` | EQUIVALENT | 0.0000 | 190 | onsemi MC78L00A ordering information: same package, voltage and temperature range; only shipping differs (rail/bag vs tape and reel/ammo pack) |
| missed equivalent | voltage_regulator | `MC78L08ABDG` | `MC78L08ABDR2G` | EQUIVALENT | 0.0000 | 191 | onsemi MC78L00A ordering information: same package, voltage and temperature range; only shipping differs (rail/bag vs tape and reel/ammo pack) |
| missed equivalent | voltage_regulator | `LM2931AD-5.0G` | `LM2931AD-5.0R2G` | EQUIVALENT | 0.0000 | 199 | onsemi LM2931 ordering information: same package, 5.0 V and tolerance; only shipping differs (rail/inner bag vs tape and reel/ammo pack) |
| missed equivalent | voltage_regulator | `LM2931AZ-5.0G` | `LM2931AZ-5.0RAG` | EQUIVALENT | 0.0000 | 200 | onsemi LM2931 ordering information: same package, 5.0 V and tolerance; only shipping differs (rail/inner bag vs tape and reel/ammo pack) |
| missed equivalent | voltage_regulator | `LM2931AZ-5.0G` | `LM2931AZ-5.0RPG` | EQUIVALENT | 0.0000 | 201 | onsemi LM2931 ordering information: same package, 5.0 V and tolerance; only shipping differs (rail/inner bag vs tape and reel/ammo pack) |
| missed equivalent | voltage_regulator | `LM2931Z-5.0G` | `LM2931Z-5.0RAG` | EQUIVALENT | 0.0000 | 202 | onsemi LM2931 ordering information: same package, 5.0 V and tolerance; only shipping differs (rail/inner bag vs tape and reel/ammo pack) |
| missed equivalent | voltage_regulator | `LM2931Z-5.0G` | `LM2931Z-5.0RPG` | EQUIVALENT | 0.0000 | 203 | onsemi LM2931 ordering information: same package, 5.0 V and tolerance; only shipping differs (rail/inner bag vs tape and reel/ammo pack) |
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
| missed equivalent | xvendor-logic | `74HC00D,652` | `MC74HC00ADR2G` | EQUIVALENT | 0.0000 | 74 | onsemi cross-reference tool, search "74HC00" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC00): Nexperia 74HC00D,652 listed as Direct replacement for onsemi MC74HC00ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC00PW,118` | `MC74HC00ADTR2G` | EQUIVALENT | 0.0000 | 75 | onsemi cross-reference tool, search "74HC00" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC00): Nexperia 74HC00PW,118 listed as Direct replacement for onsemi MC74HC00ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC00T14-13` | `MC74HC00ADTR2G` | EQUIVALENT | 0.0000 | 76 | onsemi cross-reference tool, search "74HC00" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC00): Diodes Inc 74HC00T14-13 listed as Direct replacement for onsemi MC74HC00ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `CD74HC00M96E4` | `MC74HC00ADR2G` | EQUIVALENT | 0.0000 | 77 | onsemi cross-reference tool, search "74HC00" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC00): TI CD74HC00M96E4 listed as Direct replacement for onsemi MC74HC00ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `SN74HC00PWRE4` | `MC74HC00ADTR2G` | EQUIVALENT | 0.0000 | 78 | onsemi cross-reference tool, search "74HC00" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC00): TI SN74HC00PWRE4 listed as Direct replacement for onsemi MC74HC00ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `SN74HC00DRE4` | `MC74HC00ADR2G` | EQUIVALENT | 0.0000 | 79 | onsemi cross-reference tool, search "74HC00" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC00): TI SN74HC00DRE4 listed as Direct replacement for onsemi MC74HC00ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `SN74HC14QDRQ1` | `MC74HC14ADR2G-Q` | EQUIVALENT | 0.0000 | 81 | onsemi cross-reference tool, search "74HC14" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC14): TI SN74HC14QDRQ1 listed as Direct replacement for onsemi MC74HC14ADR2G-Q with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC14T14-13` | `MC74HC14ADTR2G` | EQUIVALENT | 0.0000 | 82 | onsemi cross-reference tool, search "74HC14" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC14): Diodes Inc 74HC14T14-13 listed as Direct replacement for onsemi MC74HC14ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC14PW,118` | `MC74HC14ADTR2G` | EQUIVALENT | 0.0000 | 83 | onsemi cross-reference tool, search "74HC14" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC14): Nexperia 74HC14PW,118 listed as Direct replacement for onsemi MC74HC14ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC14D,652` | `MC74HC14ADR2G` | EQUIVALENT | 0.0000 | 84 | onsemi cross-reference tool, search "74HC14" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC14): Nexperia 74HC14D,652 listed as Direct replacement for onsemi MC74HC14ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `CD74HC14M96E4` | `MC74HC14ADR2G` | EQUIVALENT | 0.0000 | 85 | onsemi cross-reference tool, search "74HC14" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC14): TI CD74HC14M96E4 listed as Direct replacement for onsemi MC74HC14ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `M74HC14TTR` | `MC74HC14ADTR2G` | EQUIVALENT | 0.0000 | 86 | onsemi cross-reference tool, search "74HC14" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC14): ST M74HC14TTR listed as Direct replacement for onsemi MC74HC14ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `TC74HC14AF` | `MC74HC14ADR2G` | EQUIVALENT | 0.0000 | 87 | onsemi cross-reference tool, search "74HC14" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC14): Toshiba TC74HC14AF listed as Direct replacement for onsemi MC74HC14ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC595D,112` | `MC74HC595ADR2G` | EQUIVALENT | 0.0000 | 88 | onsemi cross-reference tool, search "74HC595" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC595): Nexperia 74HC595D,112 listed as Direct replacement for onsemi MC74HC595ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC595PW,118` | `MC74HC595ADTR2G` | EQUIVALENT | 0.0000 | 89 | onsemi cross-reference tool, search "74HC595" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC595): Nexperia 74HC595PW,118 listed as Direct replacement for onsemi MC74HC595ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `SN74HC595DRG4` | `MC74HC595ADR2G` | EQUIVALENT | 0.0000 | 90 | onsemi cross-reference tool, search "74HC595" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC595): TI SN74HC595DRG4 listed as Direct replacement for onsemi MC74HC595ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `M74HC595RM13TR` | `MC74HC595ADR2G` | EQUIVALENT | 0.0000 | 91 | onsemi cross-reference tool, search "74HC595" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC595): ST M74HC595RM13TR listed as Direct replacement for onsemi MC74HC595ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `BC857BS,115` | `BC857BDW1T1G` | EQUIVALENT | 0.2667 | 93 | onsemi cross-reference tool, search "BC857" (page https://www.onsemi.com/products/product-services/cross-references?search=BC857): Nexperia BC857BS,115 listed as Direct replacement for onsemi BC857BDW1T1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `BC857BT-7-F` | `BC857BTT1G` | EQUIVALENT | 0.2545 | 94 | onsemi cross-reference tool, search "BC857" (page https://www.onsemi.com/products/product-services/cross-references?search=BC857): Diodes Inc BC857BT-7-F listed as Direct replacement for onsemi BC857BTT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `BC857SH6827XTSA1` | `BC857BDW1T1G` | EQUIVALENT | 0.1500 | 95 | onsemi cross-reference tool, search "BC857" (page https://www.onsemi.com/products/product-services/cross-references?search=BC857): Infineon BC857SH6827XTSA1 listed as Direct replacement for onsemi BC857BDW1T1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `BC857CWH6433XTMA1` | `NSVBC857CWT1G` | EQUIVALENT | 0.0000 | 96 | onsemi cross-reference tool, search "BC857" (page https://www.onsemi.com/products/product-services/cross-references?search=BC857): Infineon BC857CWH6433XTMA1 listed as Direct replacement for onsemi NSVBC857CWT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `BC857CW` | `BC857CWT1G` | EQUIVALENT | 0.2800 | 97 | onsemi cross-reference tool, search "BC857" (page https://www.onsemi.com/products/product-services/cross-references?search=BC857): Diodes Inc BC857CW listed as Direct replacement for onsemi BC857CWT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| false equivalence | xvendor-transistor | `BC857` | `BC857BLT1G` | NOT_EQUIVALENT | 0.9562 | 102 | onsemi cross-reference tool, search "BC857": Nexperia BC857 listed only as Similar for onsemi BC857BLT1G, Electrical Equivalence=Mixed (not Direct); pinout and package Yes |
| missed equivalent | xvendor-diode | `1N4007GP-E3/54` | `1N4007RLG` | EQUIVALENT | 0.0000 | 106 | onsemi cross-reference tool, search "1N4007" (page https://www.onsemi.com/products/product-services/cross-references?search=1N4007): Vishay 1N4007GP-E3/54 listed as Direct replacement for onsemi 1N4007RLG with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-diode | `1N4007G-T` | `1N4007RLG` | EQUIVALENT | 0.0000 | 107 | onsemi cross-reference tool, search "1N4007" (page https://www.onsemi.com/products/product-services/cross-references?search=1N4007): Diodes Inc 1N4007G-T listed as Direct replacement for onsemi 1N4007RLG with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM2596SX-ADJ` | `LM2596DSADJR4G` | EQUIVALENT | 0.2286 | 110 | onsemi cross-reference tool, search "LM2596" (page https://www.onsemi.com/products/product-services/cross-references?search=LM2596): TI LM2596SX-ADJ listed as Direct replacement for onsemi LM2596DSADJR4G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM2596SX-ADJ/NOPB` | `LM2596DSADJR4G` | EQUIVALENT | 0.0000 | 111 | onsemi cross-reference tool, search "LM2596" (page https://www.onsemi.com/products/product-services/cross-references?search=LM2596): TI LM2596SX-ADJ/NOPB listed as Direct replacement for onsemi LM2596DSADJR4G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `MMBT3904T-7-F-01` | `MMBT3904LT1G` | EQUIVALENT | 0.0000 | 113 | onsemi cross-reference tool, search "MMBT3904" (page https://www.onsemi.com/products/product-services/cross-references?search=MMBT3904): Diodes Inc MMBT3904T-7-F-01 listed as Direct replacement for onsemi MMBT3904LT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `MMBT3904-AU` | `SMMBT3904LT1G` | EQUIVALENT | 0.0000 | 114 | onsemi cross-reference tool, search "MMBT3904" (page https://www.onsemi.com/products/product-services/cross-references?search=MMBT3904): PANJIT MMBT3904-AU listed as Direct replacement for onsemi SMMBT3904LT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `MMBT3904,215` | `MMBT3904LT1G` | EQUIVALENT | 0.0000 | 115 | onsemi cross-reference tool, search "MMBT3904" (page https://www.onsemi.com/products/product-services/cross-references?search=MMBT3904): Nexperia MMBT3904,215 listed as Direct replacement for onsemi MMBT3904LT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-transistor | `MMBT3904-7` | `MMBT3904LT1G` | EQUIVALENT | 0.0000 | 116 | onsemi cross-reference tool, search "MMBT3904" (page https://www.onsemi.com/products/product-services/cross-references?search=MMBT3904): Diodes Inc MMBT3904-7 listed as Direct replacement for onsemi MMBT3904LT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-mosfet | `BSS138N` | `BSS138LT1G` | EQUIVALENT | 0.0000 | 117 | onsemi cross-reference tool, search "BSS138" (page https://www.onsemi.com/products/product-services/cross-references?search=BSS138): Infineon BSS138N listed as Direct replacement for onsemi BSS138LT1G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM337T` | `LM337TG` | EQUIVALENT | 0.3429 | 118 | onsemi cross-reference tool, search "LM337" (page https://www.onsemi.com/products/product-services/cross-references?search=LM337): Analog Devices LM337T listed as Direct replacement for onsemi LM337TG with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM337KTTRG3` | `LM337D2TR4G` | EQUIVALENT | 0.2545 | 119 | onsemi cross-reference tool, search "LM337" (page https://www.onsemi.com/products/product-services/cross-references?search=LM337): TI LM337KTTRG3 listed as Direct replacement for onsemi LM337D2TR4G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM337KCE3` | `LM337BTG` | EQUIVALENT | 0.2222 | 120 | onsemi cross-reference tool, search "LM337" (page https://www.onsemi.com/products/product-services/cross-references?search=LM337): TI LM337KCE3 listed as Direct replacement for onsemi LM337BTG with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `LM337SP` | `LM337TG` | EQUIVALENT | 0.2857 | 121 | onsemi cross-reference tool, search "LM337" (page https://www.onsemi.com/products/product-services/cross-references?search=LM337): ST LM337SP listed as Direct replacement for onsemi LM337TG with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC74D,652` | `MC74HC74ADR2G` | EQUIVALENT | 0.0000 | 124 | onsemi cross-reference tool, search "74HC74" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC74): Nexperia 74HC74D,652 listed as Direct replacement for onsemi MC74HC74ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC74PW,112` | `MC74HC74ADTR2G` | EQUIVALENT | 0.0000 | 125 | onsemi cross-reference tool, search "74HC74" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC74): Nexperia 74HC74PW,112 listed as Direct replacement for onsemi MC74HC74ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `CD74HC74M96E4` | `MC74HC74ADR2G` | EQUIVALENT | 0.0000 | 126 | onsemi cross-reference tool, search "74HC74" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC74): TI CD74HC74M96E4 listed as Direct replacement for onsemi MC74HC74ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `SN74HC74DRE4` | `MC74HC74ADR2G` | EQUIVALENT | 0.0000 | 127 | onsemi cross-reference tool, search "74HC74" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC74): TI SN74HC74DRE4 listed as Direct replacement for onsemi MC74HC74ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC08PW,112` | `MC74HC08ADTR2G` | EQUIVALENT | 0.0000 | 130 | onsemi cross-reference tool, search "74HC08" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC08): Nexperia 74HC08PW,112 listed as Direct replacement for onsemi MC74HC08ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC08T14-13` | `MC74HC08ADTR2G` | EQUIVALENT | 0.0000 | 131 | onsemi cross-reference tool, search "74HC08" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC08): Diodes Inc 74HC08T14-13 listed as Direct replacement for onsemi MC74HC08ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `CD74HC08MG4` | `MC74HC08ADR2G` | EQUIVALENT | 0.0000 | 132 | onsemi cross-reference tool, search "74HC08" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC08): TI CD74HC08MG4 listed as Direct replacement for onsemi MC74HC08ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `SN74HC32DTE4` | `MC74HC32ADR2G` | EQUIVALENT | 0.0000 | 133 | onsemi cross-reference tool, search "74HC32" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC32): TI SN74HC32DTE4 listed as Direct replacement for onsemi MC74HC32ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC32PW,118` | `MC74HC32ADTR2G` | EQUIVALENT | 0.0000 | 134 | onsemi cross-reference tool, search "74HC32" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC32): Nexperia 74HC32PW,118 listed as Direct replacement for onsemi MC74HC32ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC32T14-13` | `MC74HC32ADTR2G` | EQUIVALENT | 0.0000 | 135 | onsemi cross-reference tool, search "74HC32" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC32): Diodes Inc 74HC32T14-13 listed as Direct replacement for onsemi MC74HC32ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `CD74HC32MG4` | `MC74HC32ADR2G` | EQUIVALENT | 0.0000 | 136 | onsemi cross-reference tool, search "74HC32" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC32): TI CD74HC32MG4 listed as Direct replacement for onsemi MC74HC32ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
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
| missed equivalent | xvendor-opamp | `LM2903DR` | `LM2903DR2G` | EQUIVALENT | 0.3200 | 155 | onsemi cross-reference tool, search "LM2903" (page https://www.onsemi.com/products/product-services/cross-references?search=LM2903): ST LM2903DR listed as Direct replacement for onsemi LM2903DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM833DR` | `LM833DR2G` | EQUIVALENT | 0.3111 | 157 | onsemi cross-reference tool, search "LM833" (page https://www.onsemi.com/products/product-services/cross-references?search=LM833): TI LM833DR listed as Direct replacement for onsemi LM833DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM833MM/NOPB` | `LM833DR2G` | EQUIVALENT | 0.0000 | 158 | onsemi cross-reference tool, search "LM833" (page https://www.onsemi.com/products/product-services/cross-references?search=LM833): TI LM833MM/NOPB listed as Direct replacement for onsemi LM833DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-opamp | `LM833DT` | `LM833DR2G` | EQUIVALENT | 0.2667 | 159 | onsemi cross-reference tool, search "LM833" (page https://www.onsemi.com/products/product-services/cross-references?search=LM833): ST LM833DT listed as Direct replacement for onsemi LM833DR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `MC34063ABD-TR` | `MC34063ADR2G` | EQUIVALENT | 0.0000 | 162 | onsemi cross-reference tool, search "MC34063" (page https://www.onsemi.com/products/product-services/cross-references?search=MC34063): ST MC34063ABD-TR listed as Direct replacement for onsemi MC34063ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `MC34063AD` | `MC34063ADG` | EQUIVALENT | 0.0000 | 163 | onsemi cross-reference tool, search "MC34063" (page https://www.onsemi.com/products/product-services/cross-references?search=MC34063): TI MC34063AD listed as Direct replacement for onsemi MC34063ADG with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-voltage_regulator | `MC34063ADR` | `MC34063ADR2G` | EQUIVALENT | 0.0000 | 164 | onsemi cross-reference tool, search "MC34063" (page https://www.onsemi.com/products/product-services/cross-references?search=MC34063): TI MC34063ADR listed as Direct replacement for onsemi MC34063ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC125PW,118` | `MC74HC125ADTR2G` | EQUIVALENT | 0.0000 | 165 | onsemi cross-reference tool, search "74HC125" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC125): Nexperia 74HC125PW,118 listed as Direct replacement for onsemi MC74HC125ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC125D,652` | `MC74HC125ADR2G` | EQUIVALENT | 0.0000 | 166 | onsemi cross-reference tool, search "74HC125" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC125): Nexperia 74HC125D,652 listed as Direct replacement for onsemi MC74HC125ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `74HC125T14-13` | `MC74HC125ADTR2G` | EQUIVALENT | 0.0000 | 167 | onsemi cross-reference tool, search "74HC125" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC125): Diodes Inc 74HC125T14-13 listed as Direct replacement for onsemi MC74HC125ADTR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| missed equivalent | xvendor-logic | `SN74HC125DR` | `MC74HC125ADR2G` | EQUIVALENT | 0.0000 | 168 | onsemi cross-reference tool, search "74HC125" (page https://www.onsemi.com/products/product-services/cross-references?search=74HC125): TI SN74HC125DR listed as Direct replacement for onsemi MC74HC125ADR2G with Pinout=Yes, Package=Yes, Electrical=Direct |
| false equivalence | resistor | `CRCW0603562RFKEA` | `CRCW0603560RFKEA` | NOT_EQUIVALENT | 1.0000 | 7 | Vishay CRCW: resistance field 562R vs 560R |
| false equivalence | resistor | `CRCW0805562RJNEA` | `CRCW0805562RFKEA` | NOT_EQUIVALENT | 0.9920 | 12 | Vishay CRCW: tolerance J=5%/N=200ppm vs F=1%/K=100ppm |
| false equivalence | resistor | `ERJ-3EKF1002V` | `ERJ-3RBD1002V` | NOT_EQUIVALENT | 0.9920 | 23 | Panasonic: tolerance F=1% (3EK) vs D=0.5% (3R series, TCR B=50ppm) |
| false equivalence | resistor | `ERJ-3RBD1002V` | `ERJ-3RED1002V` | NOT_EQUIVALENT | 1.0000 | 24 | Panasonic ERJ3R: TCR code B=+-50ppm vs E=+-100ppm |
| false equivalence | diode | `1N4001` | `1N4004` | NOT_EQUIVALENT | 0.9857 | 64 | VRRM 50 V vs 400 V (ON Semi 1N4001/D maximum ratings) |
| false equivalence | diode | `1N4004` | `1N4007` | NOT_EQUIVALENT | 0.9857 | 65 | VRRM 400 V vs 1000 V (ON Semi 1N4001/D maximum ratings) |
| false equivalence | diode | `1N4002` | `1N4003` | NOT_EQUIVALENT | 0.9857 | 66 | VRRM 100 V vs 200 V (ON Semi 1N4001/D maximum ratings) |
| false equivalence | diode | `1N4005` | `1N4006` | NOT_EQUIVALENT | 0.9857 | 67 | VRRM 600 V vs 800 V (ON Semi 1N4001/D maximum ratings) |
| false equivalence | diode | `1N4001` | `1N4007` | NOT_EQUIVALENT | 0.9857 | 68 | VRRM 50 V vs 1000 V (ON Semi 1N4001/D maximum ratings) |
| false equivalence | diode | `1N5817` | `1N5819` | NOT_EQUIVALENT | 0.9857 | 69 | VRRM 20 V vs 40 V |
| false equivalence | diode | `1N5818` | `1N5819` | NOT_EQUIVALENT | 0.9857 | 70 | VRRM 30 V vs 40 V |
| false equivalence | transistor | `BC547A` | `BC547B` | NOT_EQUIVALENT | 0.9562 | 140 | hFE group A 110-220 vs group B 200-450 at Ic 2 mA |
| false equivalence | transistor | `BC547B` | `BC547C` | NOT_EQUIVALENT | 0.9562 | 141 | hFE group B 200-450 vs group C 420-800 |
| false equivalence | transistor | `BC847A` | `BC847B` | NOT_EQUIVALENT | 0.9562 | 156 | hFE group A 110-220 vs B 200-450 |
| false equivalence | transistor | `BC847B` | `BC847C` | NOT_EQUIVALENT | 0.9562 | 157 | hFE group B 200-450 vs C 420-800 |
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
| missed equivalent | logic | `SN74HC00DR` | `SN74HC00DRG4` | EQUIVALENT | 0.0000 | 220 | TI orderable table: both SOIC(D) 14 T&R 2500, -40 to 85C; G4 suffix variant |
| missed equivalent | logic | `SN74HC00N` | `SN74HC00NE4` | EQUIVALENT | 0.0000 | 221 | TI orderable table: both PDIP(N) 14 tube 25; E4 suffix variant |
| missed equivalent | logic | `MC74HC00ADG` | `MC74HC00ADR2G` | EQUIVALENT | 0.0000 | 222 | onsemi ordering table: both SOIC-14 NB HC00A; rail (55) vs tape and reel (2500) |
| missed equivalent | voltage_regulator | `LM7805CT/NOPB` | `LM340T-5.0/NOPB` | EQUIVALENT | 0.0000 | 223 | TI lists both as TO-220 (NDE), 0 to 125 C with the same marking LM340T5 7805: one device under two orderable names |
| missed equivalent | voltage_regulator | `LM1117MP-3.3/NOPB` | `LM1117MPX-3.3/NOPB` | EQUIVALENT | 0.0000 | 225 | same 3.3 V SOT-223 (DCY), 0 to 125 C; small (1000) vs large (2000) tape and reel |
| missed equivalent | voltage_regulator | `LM1117DT-3.3/NOPB` | `LM1117DTX-3.3/NOPB` | EQUIVALENT | 0.0000 | 226 | same 3.3 V TO-252 (NDP), 0 to 125 C; tube (75) vs large tape and reel (2500) |
| missed equivalent | voltage_regulator | `LM2940CS-5.0/NOPB` | `LM2940CSX-5.0/NOPB` | EQUIVALENT | 0.0000 | 227 | same 5.0 V DDPAK/TO-263, 0 to 125 C; tube vs large tape and reel |
| missed equivalent | voltage_regulator | `LM2937ES-5.0/NOPB` | `LM2937ESX-5.0/NOPB` | EQUIVALENT | 0.0000 | 228 | same 5.0 V DDPAK/TO-263, -40 to 125 C; tube vs large tape and reel |
| missed equivalent | logic | `SN74LVC00ADR` | `SN74LVC00ADT` | EQUIVALENT | 0.0000 | 304 | both SOIC (D) 14 LVC00A; SLYB236: R = large tape and reel, T = small tape and reel |
| missed equivalent | logic | `SN74LVC00ADR` | `SN74LVC00ADRG4` | EQUIVALENT | 0.0000 | 305 | SLYB236 question 2: no difference in performance between a device labelled G4 and the same without it |
| missed equivalent | logic | `SN74LVC1G00DCKR` | `SN74LVC1G00DCKRG4` | EQUIVALENT | 0.0000 | 306 | both SC70 (DCK) 5 pin; SLYB236: G4 suffix makes no difference in performance |
| missed equivalent | logic | `SN74LS00N` | `SN74LS00NE4` | EQUIVALENT | 0.0000 | 307 | both PDIP (N) 14 tube of 25 (sn74ls00 table); SLYB236: E4 suffix makes no difference in performance |
| missed equivalent | logic | `SN74HC138DRE4` | `SN74HC138DRG4` | EQUIVALENT | 0.0000 | 308 | both SOIC (D) 16 reel of 2500 (sn74hc138 table); SLYB236: E4 and G4 make no difference in performance |
| missed equivalent | logic | `SN74HC574PWR` | `SN74HC574PWRG4` | EQUIVALENT | 0.0000 | 309 | both TSSOP (PW) 20 reel of 2000 (sn74hc574 table); SLYB236: G4 makes no difference |
| missed equivalent | logic | `CD74HC00M96` | `CD74HC00M96G4` | EQUIVALENT | 0.0000 | 311 | both SOIC (D) 14 reel of 2500 (cd74hc00 table); SLYB236: G4 makes no difference |

## Asymmetric scores (score(A,B) != score(B,A))

146/3214 pairs.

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
| capacitor | `GRM188R71H154KAC4` | `GRM188R71H154MAC4` | NOT_EQUIVALENT | 0.7400 | 0.9975 |
| capacitor | `GRM185R61C475KE11` | `GRM185R61C475ME11` | NOT_EQUIVALENT | 0.7400 | 0.9975 |
| capacitor | `GRM185R61A475KE11` | `GRM185R61C475KE11` | NOT_EQUIVALENT | 0.9874 | 0.0000 |
| capacitor | `GRM185R60J106ME15` | `GRM185R60G106ME15` | NOT_EQUIVALENT | 0.0000 | 0.9874 |
| resistor | `RC0402FR-0710KL` | `RC0402JR-0710KL` | NOT_EQUIVALENT | 0.0000 | 0.9920 |
| resistor | `RC1210JR-07100RL` | `RC1210FR-07100RL` | NOT_EQUIVALENT | 0.9920 | 0.0000 |
| resistor | `RC0603FR-0710KP` | `RC0603JR-0710KP` | NOT_EQUIVALENT | 0.0000 | 0.9920 |
| diode | `1N5820` | `1N5821` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| diode | `1N5821` | `1N5822` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| diode | `1N5820` | `1N5822` | NOT_EQUIVALENT | 0.9857 | 0.0000 |
| transistor | `BC849B` | `BC850B` | NOT_EQUIVALENT | 0.9863 | 0.0000 |
| transistor | `BC849C` | `BC850C` | NOT_EQUIVALENT | 0.9863 | 0.0000 |
| transistor | `BC849B` | `BC850C` | NOT_EQUIVALENT | 0.9425 | 0.0000 |
| transistor | `BC856B` | `BC857B` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC857B` | `BC858B` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC856B` | `BC858B` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC857C` | `BC858B` | NOT_EQUIVALENT | 0.0000 | 0.9425 |
| transistor | `MPSA42` | `MPSA43` | NOT_EQUIVALENT | 0.0000 | 0.9425 |
| transistor | `BC846ALT1G` | `BC847ALT1G` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC847ALT1G` | `BC848ALT1G` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC846ALT1G` | `BC848ALT1G` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC846BLT1G` | `BC848BLT1G` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC847BLT1G` | `BC848BLT1G` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC847CLT1G` | `BC848CLT1G` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC846ALT3G` | `BC847ALT3G` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `MPSA92G` | `MPSA93G` | NOT_EQUIVALENT | 0.0000 | 0.9425 |
| transistor | `MPSA92RL1G` | `MPSA93RLRMG` | NOT_EQUIVALENT | 0.0000 | 0.9425 |
| transistor | `MPSA92RLRA` | `MPSA93G` | NOT_EQUIVALENT | 0.0000 | 0.9425 |
| transistor | `BC546BTA` | `BC547BTA` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC547BTA` | `BC548BTA` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC549CTA` | `BC550CTA` | NOT_EQUIVALENT | 0.9863 | 0.0000 |
| transistor | `BC546ATA` | `BC547ATA` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC547CTA` | `BC548CTA` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
| transistor | `BC546BTA` | `BC548BTA` | NOT_EQUIVALENT | 0.0000 | 0.9863 |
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
| resistor | `CRCW0603562RFKEA` | `CRCW0603562RJNEA` | NOT_EQUIVALENT | 0.0000 | 0.9920 |
| resistor | `CRCW0805562RJNEA` | `CRCW0805562RFKEA` | NOT_EQUIVALENT | 0.9920 | 0.0000 |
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
| resistor | `CRCW0805100KFKEA` | `CRCW0805100KJNEA` | NOT_EQUIVALENT | 0.0000 | 0.9920 |
| resistor | `CRCW1206100KFKEA` | `CRCW1206100KJNEA` | NOT_EQUIVALENT | 0.0000 | 0.9920 |
| resistor | `CRCW040210K0FKEA` | `CRCW040210K0JNEA` | NOT_EQUIVALENT | 0.0000 | 0.9920 |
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

## 95% intervals at t=0.75 (Wilson, per type)

| type | false-equivalence | interval | recall | interval |
|---|---|---|---|---|
| capacitor | 9/145 | 3-11% | 39/70 | 44-67% |
| diode | 45/162 | 21-35% | 18/49 | 25-51% |
| easy-cross-type | 0/440 | 0-1% | 0/0 | n/a |
| led | 0/168 | 0-2% | 0/26 | 0-13% |
| logic | 0/179 | 0-2% | 8/120 | 3-13% |
| memory | 43/151 | 22-36% | 23/47 | 35-63% |
| mosfet | 5/171 | 1-7% | 7/42 | 8-31% |
| opamp | 0/206 | 0-2% | 33/148 | 16-30% |
| resistor | 6/206 | 1-6% | 30/93 | 24-42% |
| transistor | 34/217 | 11-21% | 59/82 | 61-81% |
| voltage_regulator | 0/238 | 0-2% | 21/87 | 16-34% |
| xvendor-diode | 0/7 | 0-35% | 5/19 | 12-49% |
| xvendor-logic | 0/4 | 0-49% | 0/32 | 0-11% |
| xvendor-mosfet | 0/0 | n/a | 0/1 | 0-79% |
| xvendor-opamp | 0/25 | 0-13% | 0/36 | 0-10% |
| xvendor-transistor | 1/10 | 2-40% | 1/18 | 1-26% |
| xvendor-voltage_regulator | 0/5 | 0-43% | 0/10 | 0-28% |
| **ALL** | 143/2334 | 5-7% | 244/880 | 25-31% |
| **ALL excluding easy-* and xvendor-*** | 142/1843 | 7-9% | 238/764 | 28-35% |

## Exceptions thrown by the library

None.
