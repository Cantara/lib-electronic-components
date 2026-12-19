#!/usr/bin/env python3
"""Regenerates corpus-pairs.txt from corpus-mpns.txt (deterministic, no randomness library).

Usage (from this directory):
    python3 make-pairs.py > corpus-pairs.txt          # pairs
    python3 make-pairs.py --decoder-mpns              # the decoder part numbers this script pairs (all are in corpus-mpns.txt)

The decoder sections build part numbers for ResistorValueExtractor (Vishay CRCW, Yageo RC, Panasonic ERJ),
CapacitorPartNumberDecoder (Murata GRM, KEMET C-series) and DiodePartNumberDecoder from small tables, so that every branch of both decoders
(every size, voltage, temperature and dielectric code in their tables, every multiplier digit, the R/K/M notations,
the jumper forms and unreadable or truncated inputs) is in the corpus and every decoded value goes through
calculateSimilarity in pairs.
"""
import sys

corpus = [l.rstrip("\n") for l in open("corpus-mpns.txt", encoding="utf-8") if l.strip()]
n = len(corpus)

# Hostile pairs: the same-family and near-miss pairs from the independent review probe (PC.java)
# and the survey notes (A-similarity-calculators.md): parts that look alike but must not be treated as
# interchangeable, plus a few that should be.
HOSTILE = """
1N5819 1N5817|MUR160 MUR1100|BAT54A BAT54S|BAT46 BAT43|1N4007 1N4001|LTST-C190KRKT LTST-C190KGKT
74HC04 74AHC04|74HC00 74LS00|74HC00 74HC08|74HC244 74HC245|CD4011 CD4081
STM32F103C8T6 STM32F103CBT6|ATMEGA328P-PU ATMEGA32U4-PU|PIC16F877A PIC16F876A|STM32F103C8T6 STM32F407VGT6
24LC256 24LC512|W25Q16JV W25Q128JV|AT24C02 AT24C256
IRF3205 IRF520|FDS6680 FDS4435|IRF530 IRF5305|STP55NF06 IRF540N|IRF540N IRF9540N
BD139 BD140|2N3055 2N3906|2SC945 2SA733|TIP31C TIP32C
LM358 TL072|LM358 LM324|LM358 LM741|LM358 TL071
DS18B20 DS18S20|BME280 BMP280|TLHR5400 TLHG5400
1-292161-0 1-284392-0|1-284392-0 1-284392-1|61300211021 61300411121
LM7805 LM7905|LM7805 LM7812|LM317T LM337T|LM7805 LM78L05
RC0603FR-0710KL RC0603FR-07100KL|CRCW060310K0FKEA CRCW06031K00FKEA
""".replace("\n", "|").split("|")
hostile = [tuple(p.split()) for p in HOSTILE if p.strip()]


# ---------------------------------------------------------------------------------------------------------------
# Decoder coverage: part numbers for ResistorValueExtractor and CapacitorPartNumberDecoder.
# ---------------------------------------------------------------------------------------------------------------
def crcw(size, val, tol="F", tail="KEA"):
    return "CRCW" + size + val + tol + tail

def yageo(size, val, tp="FR", reel="07", suf="L"):
    return "RC" + size + tp + "-" + reel + val + suf

def erj(size, series, val, suf="V", dash="-"):
    return "ERJ" + dash + size + series + val + suf

def grm(size, thick, temp, volt, cap, tail="KA01D"):
    return "GRM" + size + thick + temp + volt + cap + tail

def kemet(size, cap, tol="K", volt="5", diel="R", tail="ACTU"):
    return "C" + size + "C" + cap + tol + volt + diel + tail

SIZES4 = ["0402", "0603", "0805", "1206"]
RKM_VALUES = ["10K0", "4K70", "1K00", "100K", "100R", "49R9", "4R70", "1M00", "2M20", "10M0", "0R", "1M0"]
YAGEO_VALUES = ["10K", "1K", "4K7", "100R", "0R", "1M", "2M2", "100K", "47K", "4R7", "10M", "1K5", "49R9", "R100", "1M0"]
ERJ_SIZE = [("2", "0402", "RKF", "GEJ"), ("3", "0603", "EKF", "GEY"), ("6", "0805", "ENF", "GEY"), ("8", "1206", "ENF", "GEY")]
ERJ_EIA4 = ["1002", "1001", "1003", "4701", "1004", "1000", "0000", "1R00"]
ERJ_EIA3 = ["103", "472", "101", "105", "106", "100", "000", "479"]
ERJ_RKM = ["10K0", "4K70", "1M00", "R047", "R22", "R102", "R100", "R005", "0R00", "100R", "49R9", "4R7", "1M0", "2M2"]

MURATA_SIZE_CODES = [("03", "3", "0201"), ("15", "5", "0402"), ("18", "8", "0603"), ("21", "B", "0805"), ("31", "B", "1206"),
                     ("32", "M", "1210"), ("42", "M", "1808"), ("43", "M", "1812"), ("55", "M", "2220")]
MURATA_VOLT_CODES = ["0D", "0E", "0G", "0J", "1A", "1C", "1E", "YA", "1H", "1J", "1K", "2A", "2D", "2E", "BB", "2W",
                     "2H", "2J", "3A", "3B", "3D", "3F"]
MURATA_VOLT_UNKNOWN = ["ZZ", "0A", "9Z"]
MURATA_TEMP_CODES = ["5C", "5G", "7U", "C6", "C7", "C8", "D6", "D7", "D8", "E7", "R6", "R7", "R9"]
MURATA_TEMP_UNKNOWN = ["ZZ", "B1", "X7"]
MURATA_CAPS = ["100", "101", "102", "103", "104", "105", "106", "107", "226", "475", "476", "470", "109", "108",
               "1R0", "2R2", "9R9", "0R5", "R50", "R75", "R10", "4R7", "000"]
MURATA_SIZE_UNKNOWN = [("02", "3"), ("22", "8"), ("1M", "5"), ("ZZ", "8")]

KEMET_VOLT_CODES = ["7", "9", "8", "4", "3", "6", "5", "1", "2", "A", "0"]
KEMET_DIEL = ["R", "P", "G", "C", "U"]
KEMET_CAPS = ["100", "101", "102", "103", "104", "105", "106", "107", "109", "108", "229", "339", "479", "689", "909",
              "508", "128", "228", "000", "471"]
KEMET_SIZES = ["0201", "0402", "0603", "0805", "1206", "1210", "1812", "2220"]

# ---------------------------------------------------------------------------------------------------------------
# MOSFET decoder coverage: every order code of MosfetPartNumberDecoder (a datasheet table, nothing is read from
# digits), and part numbers it must not know: other devices sharing a prefix, other packages, logic-level
# variants, suffixes no listed datasheet prints, other vendors.
# ---------------------------------------------------------------------------------------------------------------
MOSFET_VISHAY = ["IRF510", "IRF520", "IRF530", "IRF540", "IRF640", "IRF9530", "IRF9540"]          # "", PBF, PBF-BE3
MOSFET_INFINEON = ["IRF3205", "IRF4905", "IRF5305", "IRF530N", "IRF540N", "IRF640N", "IRF9530N", "IRF9540N",
                   "IRFZ44N"]                                                                       # "", PBF
MOSFET_OTHER = ["FQP30N06", "FQP50N06", "FQP13N10", "FQP44N10", "FQP47P06", "FDS6680A", "FDS4435BZ",
                "STP55NF06", "STP80NF70"]                                                           # exact only
MOSFET_DEVICES = MOSFET_VISHAY + MOSFET_INFINEON + MOSFET_OTHER
MOSFET_UNKNOWN = [
    "IRF1404", "IRF1405", "IRF540Z", "IRF540A", "IRF540S", "IRF540NS", "IRF540NL", "IRF640NS", "IRFI540N",
    "IRL540N", "IRL530N", "IRFP150N", "IRFP260N", "IRFB3077", "IRFB4227", "IRL7833", "IRL2203N", "IRLZ44",
    "FQP30N06L", "FQP50N06L", "FQP13N10L", "FQD30N06", "FQU30N06", "FQPF30N06", "FQP19P10", "FQP9N25",
    "FDS6680", "FDS4435", "FDS6680P", "FDP30N06L", "STB55NF06", "STP55NF06FP", "STF530", "STF530N", "STF540",
    "STP20N20", "STD20N20", "STB80NF55", "IRF540NTRPBF", "FQP30N06PBF", "IRF3205PBF-BE3", "SIHF540-GE3",
    "IRF530-BE3", "IRF53", "IRF", "AO3401", "AO3401A", "PSMN3R5-30YL", "IPP060N06N", "BSC0902NS", "TK39A60W",
    "DMP3099L", "2N7000", "2N7002", "BSS138", "BSS84"]

def mosfet_order_codes(device):
    if device in MOSFET_VISHAY:
        codes = [device, device + "PBF", device + "PBF-BE3"]
        return codes + ["SIHF530-GE3"] if device == "IRF530" else codes
    if device in MOSFET_INFINEON:
        return [device, device + "PBF"]
    return [device]

def mosfet_pairs():
    """Pairs that put every MOSFET table entry through calculateSimilarity (lists of (a, b))."""
    P = []
    def add(a, b):
        P.append((a, b))
    # the same device under each of its order codes, and in lower case
    for d in MOSFET_DEVICES:
        codes = mosfet_order_codes(d)
        for c in codes[1:]:
            add(d, c)
        add(codes[-1], d.lower())
    add("IRF530PBF", "SIHF530-GE3"); add("SiHF530-GE3", "IRF530PBF-BE3"); add("Fqp30N06", "FQP30N06")
    # every device against every other device (the capture records both directions)
    for i, a in enumerate(MOSFET_DEVICES):
        for b in MOSFET_DEVICES[i + 1:]:
            add(a, b)
    # order code against order code of another device
    add("IRF540PBF", "IRF540NPBF"); add("IRF530PBF-BE3", "IRF530NPBF"); add("IRF9540PBF", "IRF540PBF")
    add("IRF3205PBF", "IRF520PBF"); add("IRF5305PBF", "IRF530PBF"); add("IRFZ44NPBF", "IRF3205PBF")
    # unknown against known, both directions recorded
    for u in MOSFET_UNKNOWN:
        for d in ("IRF530", "IRF540N", "FQP50N06"):
            add(u, d)
    # unknown against unknown
    for a, b in zip(MOSFET_UNKNOWN, MOSFET_UNKNOWN[1:] + MOSFET_UNKNOWN[:1]):
        add(a, b)
    for a, b in zip(MOSFET_UNKNOWN, MOSFET_UNKNOWN[9:] + MOSFET_UNKNOWN[:9]):
        add(a, b)
    add("IRF1404", "irf1404"); add("FDS6680", "FDS6680A"); add("FDS4435", "FDS4435BZ")
    # other component types
    for d in ("IRF530", "FDS6680A", "IRF1404"):
        for o in ("LM358", "CRCW060310K0FKEA", "GRM188R71H104KA93D", "BC547", "2N2222"):
            add(d, o)
    return P

def mosfet_mpns():
    out = set(["Fqp30N06", "SiHF530-GE3", "irf1404", "LM358", "CRCW060310K0FKEA", "GRM188R71H104KA93D", "BC547",
               "2N2222"])
    for a, b in mosfet_pairs():
        out.add(a); out.add(b)
    return out


def decoder_mpns():
    out = set()
    out.update(mosfet_mpns())
    # Vishay CRCW: sizes x RKM values, jumper 0000, other sizes, tolerance letters, tails
    for sz in SIZES4:
        for v in RKM_VALUES:
            out.add(crcw(sz, v))
        out.add(crcw(sz, "0000", "Z", "0EA" if sz != "0402" else "0ED"))
        out.add(crcw(sz, "10K0", "D", "KEA")); out.add(crcw(sz, "10K0", "J", "KEA")); out.add(crcw(sz, "R047", "F", "KEA"))
    for sz in ["0201", "1210", "2010", "2512"]:
        for v in ["10K0", "100R", "1M00", "0000"]:
            out.add(crcw(sz, v, "Z" if v == "0000" else "F", "0EA" if v == "0000" else "KEA"))
    out.update([
        "CRCW0603", "CRCW060310K0", "CRCW06031", "CRCW0603F", "CRCW06", "CRCW", "CRCW0603FKEA", "CRCW06030000",
        "CRCW060310K0FKEA", "crcw060310k0fkea", "CRCW0603 10K0 FKEA", "CRCW06031M00FKEA", "CRCW060310M0FKEA",
        "CRCW0603100KFKEA", "CRCW12060RFKEA", "CRCW1206R100FKEA"])
    # Yageo RC: reel codes, tolerance/packaging letters, values
    for sz in SIZES4:
        for v in YAGEO_VALUES:
            out.add(yageo(sz, v))
    for sz in ["0201", "1210", "2512"]:
        for v in ["10K", "100R", "1M"]:
            out.add(yageo(sz, v))
    for reel in ["07", "10", "13"]:
        for tp in ["FR", "JR", "FK", "JK", "BR", "F", "J"]:
            out.add(yageo("0603", "10K", tp, reel))
            out.add(yageo("0805", "4K7", tp, reel))
        for v in ["100R", "1M", "0R"]:
            out.add(yageo("0402", v, "FR", reel))
    for suf in ["", "L", "LF", "A", "G"]:
        out.add(yageo("0603", "10K", "FR", "07", suf))
    out.update(["RC0603FR-07", "RC0603FR-0710", "RC0603F", "RC0603", "RC", "RC0603FR-", "RC0603FR-07L",
                "RC0603FR-0710K", "RC0603FR-0710KL", "rc0603fr-0710kl", "RC0603FR-07 10K L", "RC0603FRX-0710KL",
                "RC0603FR-7710KL", "RC0603FR-0710K1L", "RC0603FR-071K0L"])
    # Panasonic ERJ: sizes 2, 3, 6, 8; 3- and 4-digit EIA; RKM, low resistance, jumper; other size codes
    for code, size, s4, s3 in ERJ_SIZE:
        for v in ERJ_EIA4:
            out.add(erj(code, s4, v))
        for v in ERJ_EIA3:
            out.add(erj(code, s3 + "J", v))
        for v in ERJ_RKM:
            out.add(erj(code, "BWF" if v.startswith("R") else "3KF", v))
        out.add(erj(code, "EKF", "1002", "")); out.add(erj(code, "EKF", "1002", dash=""))
    out.update([
        "ERJ2BWGR047X", "ERJ-3BWFR020V", "ERJ-8BWFR010V", "ERJ-6BWFR100V", "ERJ-8RQFR102V", "ERJ-3LWFR005V",
        "ERJ-3RQFR22V", "ERJ-3GEY0R00V", "ERJ-1GNF1002C", "ERJ-14NF1002U", "ERJ-12ZQF1002U", "ERJ-P06KF1002V",
        "ERJ-P08KF1002V", "ERJ-P06F1002V", "ERJ-3EKF1002V", "ERJ-3GEYJ103V", "ERJ-2RKF1001X", "ERJ-6ENF1002V",
        "ERJ-8ENF1001V", "ERJ", "ERJ-3", "ERJ-3EKF", "ERJ-3EKF100", "ERJ-3EKF10", "ERJ-3E", "ERJ-3EKF1002VV",
        "erj-3ekf1002v", "ERJ-3EKF10001V", "ERJ-3EKF1V", "ERJ-9EKF1002V", "ERJ-0EKF1002V"])
    # Resistors the extractor does not decode, bare values and hostile inputs
    out.update([
        "RK73H1JTTD1002F", "RK73H2ATTD1002F", "RMCF0603FT10K0", "RMCF0805JT4K70", "ERA-3AEB103V", "ERA-2AEB1002X",
        "MCR03EZPFX1002", "MCR10EZPF1002", "RG1608P-103-B-T5", "CR0603-FX-1002ELF", "CR0805-JW-103ELF",
        "WR06X1002FTL", "ESR03EZPF1002", "TNPW060310K0BEEA", "MRS25000C1002FCT00", "RNCP0603FTD10K0",
        "10K", "4K7", "100R", "1M", "0R", "R047", "R22", "1K5", "2M2", "47K", "4R70", "10k", "4k7", "100r", "1m",
        "10KOHM", "4K7OHMS", "10K OHM", "4.7K", "10 K", "10m", "10mOhm", "4m7", "R", "K", "M", "ROHM", "R2512",
        "103", "1002", "0603", "1608", "0075", "000", "7805", "555", "100", "0R0", "00R", "K47", "M47", "R1000",
        "1R", "1K0K", "KM", "100RR"])
    # Murata GRM
    for sz, th, size in MURATA_SIZE_CODES:
        out.add(grm(sz, th, "R7", "1H", "104"))
        out.add(grm(sz, th, "R6", "1C", "106", "MA73D"))
    for sz, th in MURATA_SIZE_UNKNOWN:
        out.add(grm(sz, th, "R7", "1H", "104"))
    for vc in MURATA_VOLT_CODES + MURATA_VOLT_UNKNOWN:
        out.add(grm("18", "8", "R7", vc, "104"))
        out.add(grm("21", "B", "R7", vc, "103"))
    for tc in MURATA_TEMP_CODES + MURATA_TEMP_UNKNOWN:
        out.add(grm("18", "8", tc, "1H", "104"))
        out.add(grm("15", "5", tc, "1C", "103"))
    for cap in MURATA_CAPS:
        out.add(grm("18", "8", "R7", "1H", cap))
        out.add(grm("15", "5", "5C", "1H", cap))
        out.add(grm("21", "B", "R6", "1E", cap))
    for tol in ["B", "C", "D", "J", "K", "M", "Z"]:
        out.add(grm("18", "8", "R7", "1H", "104", tol + "A93D"))
    out.update([
        "GRM188R71H104KA93D", "GRM188R71H105KA12D", "GRM188R71H103KA01D", "GRM188R61E106MA73D", "GRM188R61H104KA93D",
        "GRM188R71C104KA93D", "GRM1555C1H100JA01D", "GRM1885C1H101JA01D", "GRM1555C1H1R0BA01D",
        "GRM188R71H104", "GRM188R71H104K", "GRM188R71H10", "GRM188R71H", "GRM188R7", "GRM188", "GRM18", "GRM", "GR",
        "grm188r71h104ka93d", "GRM188R71H1O4KA93D", "GRM188R71H1044KA93D", "GRM188R71H104ka93d", "GRM188R71H104-KA93D",
        "GRM188R71H104 KA93D", "GRM31CR71E106KA12L", "GRM32ER71H106KA12L", "GRM21BR61E106KA73L", "GRM155R71C104KA88D",
        "GRM0335C1E100JA01D", "GRM219R71H104KA93D", "GRM033R71C103KA01D", "GRM1555C1H1R5WA01D", "GRM1555C1HR50WA01D"])
    # KEMET C-series
    for vc in KEMET_VOLT_CODES:
        out.add(kemet("0603", "104", "K", vc, "R"))
        out.add(kemet("0805", "106", "K", vc, "P"))
    for d in KEMET_DIEL:
        out.add(kemet("0603", "104", "K", "5", d))
        out.add(kemet("1206", "100", "J", "3", d))
    for cap in KEMET_CAPS:
        out.add(kemet("0603", cap, "K", "5", "R"))
        out.add(kemet("0603", cap, "C", "5", "G"))
        out.add(kemet("0805", cap, "J", "3", "P"))
    for sz in KEMET_SIZES:
        out.add(kemet(sz, "104", "K", "5", "R"))
        out.add(kemet(sz, "100", "J", "5", "G"))
    for tol in ["B", "C", "D", "F", "G", "J", "K", "M"]:
        out.add(kemet("0603", "104", tol, "5", "R"))
    out.update([
        "C0603C104K5RACTU", "C0603C105K5RACTU", "C0805C106K8PACTU", "C0402C103K4RACTU", "C0603C100J5GACTU",
        "C1206C229C5GACTU", "C0603C109C5GACTU", "C0603C508C5GACTU", "C0603C104K9RACTU", "C0603C104KARACTU",
        "C0603C104K5RAC7867", "C0603C104K5R", "C0603C104K5", "C0603C104K", "C0603C104", "C0603C10", "C0603C", "C0603", "C060", "C",
        "c0603c104k5ractu", "C0603X104K5RACTU", "C0603C104K5X", "C0603C1O4K5RACTU", "C06033104K5RACTU", "C603C104K5RACTU",
        "C0603C1045K5RACTU", "C0603C104K50", "C0603C104KaRACTU"])
    # Other vendors and families the decoders do not read
    out.update([
        "CL10B104KB8NNNC", "CL21A106KAYNNNE", "CL05B104KO5NNNC", "CL31B106KBHNNNE", "CL03A104KQ3NNNC",
        "T491A106K016AT", "T491C226K025AT", "T491B475K035AT", "T520B107M006ATE045", "T495D107K016ATE100",
        "C1608X7R1H104K080AA", "C2012X5R1E106K125AB", "CGA3E2X7R1H104K080AA", "C3216X7R1H105K160AA", "CGA2B3X7R1H103K050BB",
        "UMK107B7104KA-T", "EMK212BJ106KG-T", "TMK107BJ105KA-T", "06035C104KAT2A", "0603YC104KAT2A", "08055C104KAT2A",
        "CC0603KRX7R9BB104", "CC0402JRNPO9BN100", "CC0805KKX7R8BB106", "VJ0603Y104KXAAC", "VJ0805A101JXAAC",
        "885012206020", "GCM188R71H104KA57D", "GCJ188R71H104KA12D", "GRT188R71H104KE13D", "GJM1555C1H1R0BB01D",
        "KRM55WR71H225MH01K", "LLL185R71E104MA01D", "NFM18PC105R0J3D"])
    out.update(DIODE_UNDECODED)
    for a, b in decoder_pairs():
        out.add(a); out.add(b)
    for a, b in diode_pairs():
        out.add(a); out.add(b)
    return sorted(out)

# ---------------------------------------------------------------------------------------------------------------
# Diodes: the type numbers DiodePartNumberDecoder reads (tables with the manufacturer documents cited there).
# ---------------------------------------------------------------------------------------------------------------
DIODE_FAMILIES = [
    ["1N400%d" % i for i in range(1, 8)], ["1N540%d" % i for i in range(0, 9)], ["RL20%d" % i for i in range(1, 8)],
    ["1N5817", "1N5818", "1N5819"], ["1N5820", "1N5821", "1N5822"], ["BAT42", "BAT43", "BAT46", "BAT48"],
    ["MUR105", "MUR110", "MUR115", "MUR120", "MUR130", "MUR140", "MUR160", "MUR180E", "MUR1100E"],
    ["MUR405", "MUR410", "MUR415", "MUR420", "MUR440", "MUR460"],
    ["MUR805", "MUR810", "MUR815", "MUR820", "MUR840", "MUR860"],
    ["UF400%d" % i for i in range(1, 8)], ["1N914", "1N4148"], ["BAT54", "BAT54A", "BAT54C", "BAT54S"],
    ["1N47%dA" % i for i in range(28, 62)], ["1N52%dB" % i for i in range(21, 68)]]
ZENER_CODES = ["2V4", "3V3", "5V1", "9V1", "10", "12", "51", "75"]
DIODE_SUFFIXED = [
    ("1N4007", ["1N4007G", "1N4007RL", "1N4007RLG", "1N4007FFG", "1N4007-E3/54", "1N4007-E3/73", "1N4007-T"]),
    ("1N5408", ["1N5408G", "1N5408RLG", "1N5408-E3/54"]), ("RL207", ["RL207-TP", "RL207-AP", "RL207-BP"]),
    ("1N5819", ["1N5819G", "1N5819RL", "1N5819RLG", "1N5819-E3/54", "1N5819-T"]), ("1N5822", ["1N5822G", "1N5822RLG"]),
    ("BAT42", ["BAT42-TR", "BAT42-TAP"]), ("BAT46", ["BAT46-TR", "BAT46-TAP"]), ("BAT48", ["BAT48RL"]),
    ("MUR160", ["MUR160G", "MUR160RL", "MUR160RLG"]), ("MUR1100E", ["MUR1100EG", "MUR1100ERLG"]),
    ("MUR460", ["MUR460G", "MUR460RLG", "MUR460FFG"]), ("MUR860", ["MUR860G"]), ("UF4007", ["UF4007-E3/54", "UF4007-E3/73"]),
    ("1N4148", ["1N4148TR", "1N4148TA", "1N4148-TAP", "1N4148-T26A", "1N4148-T50A", "1N4148-T50R"]),
    ("1N914", ["1N914TR", "1N914TAP", "1N914-T50A"]),
    ("BAT54S", ["BAT54S-7-F", "BAT54S-13-F", "BAT54SLT1G"]), ("BAT54", ["BAT54-7-F"]), ("BAT54A", ["BAT54A-7-F"]),
    ("BAT54C", ["BAT54C-7-F"]),
    ("1N4733A", ["1N4733A-TR", "1N4733A-TAP"]), ("1N5231B", ["1N5231", "1N5231C", "1N5231B-TR", "1N5231B-TAP"]),
    ("BZX55C5V1", ["BZX55C5V1-TR", "BZX55C5V1-TAP", "BZX55B5V1"]), ("BZX85C5V1", ["BZX85C5V1-TR", "BZX85C5V1-TAP"]),
    ("BZX84C5V1", ["BZX84C5V1-7-F", "BZX84C5V1-13-F", "BZX84C5V1LT1", "BZX84C5V1LT1G", "BZX84B5V1LT1G", "bzx84c5v1"])]
DIODE_UNDECODED = [
    "1N4007W", "1N4008", "1N4148W", "1N4148WS", "1N4148W-7-F", "1N914A", "1N914B", "1N4448", "LL4148", "1N4733", "1N4737",
    "1N4762A", "1N5268B", "BAT41", "BAT85", "BAT86", "BAT54W", "BAT54SW", "BAT54SLT1", "BAT48ZFILM", "MUR1100", "MUR180",
    "MUR1520", "MUR1560", "MURF860G", "UF5408", "RL208", "BAV20", "BAV21", "BAS16", "SS14", "SS16", "SB160", "MBR0520",
    "FR107", "BZX84-C5V1", "BZX84-C12", "BZX84C82", "BZX84C56-7-F", "BZX84B11LT1G", "BZX84C5V1LT3G", "BZX55C82",
    "BZX85C2V7", "BZX79C5V1", "BZX79C6V2", "BZX384C5V1", "BZT52C5V1", "BZT52C12"]

def diode_pairs():
    """Pairs that put the decoded diode values through calculateSimilarity (lists of (a, b))."""
    P = []
    def add(a, b):
        P.append((a, b))
    # neighbours and first-to-last inside every table
    for fam in DIODE_FAMILIES:
        for a, b in zip(fam, fam[1:]):
            add(a, b)
        add(fam[0], fam[-1])
    # zener series whose type number spells the voltage
    series = [("BZX55C", ""), ("BZX55B", ""), ("BZX85C", ""), ("BZX84C", "LT1G"), ("BZX84C", ""), ("BZX84C", "-7-F")]
    for pre, suf in series:
        codes = [c for c in ZENER_CODES if not (pre == "BZX85C" and c == "2V4") and not (pre == "BZX84C" and suf != "LT1G" and c == "75")]
        for a, b in zip(codes, codes[1:]):
            add(pre + a + suf, pre + b + suf)
    for c in ZENER_CODES:
        add("BZX55C" + c, "BZX55B" + c); add("BZX84C" + c + "LT1G", "BZX55C" + c)
        if c != "2V4":
            add("BZX55C" + c, "BZX85C" + c)
        if c != "75":
            add("BZX84C" + c + "LT1G", "BZX84C" + c); add("BZX84C" + c, "BZX84C" + c + "-7-F")
    for c in ["3V3", "5V1", "10", "12"]:
        add("BZX84C" + c + "LT1G", "BZX84B" + c + "LT1G")
    add("BZX84B5V1LT1G", "BZX84B12LT1G")
    # the same voltage in a registered zener number and in a spelled one
    for n47, n52, c in [("1N4728A", "1N5226B", "3V3"), ("1N4733A", "1N5231B", "5V1"), ("1N4739A", "1N5239B", "9V1"),
                        ("1N4740A", "1N5240B", "10"), ("1N4742A", "1N5242B", "12"), ("1N4757A", "1N5262B", "51"),
                        ("1N4761A", "1N5267B", "75")]:
        add(n47, "BZX85C" + c); add(n52, "BZX55C" + c); add(n47, n52); add(n47, "BZX55C" + c)
    add("1N4733A", "1N4742A"); add("1N5231B", "1N5242B"); add("1N4733A", "1N4733"); add("1N4733", "1N4737")
    # the same voltage in other families: current, package and function differ
    for i in range(1, 8):
        add("1N400%d" % i, "RL20%d" % i); add("1N400%d" % i, "UF400%d" % i)
    for a, b in [("1N4001", "1N5400"), ("1N4002", "1N5401"), ("1N4003", "1N5402"), ("1N4004", "1N5404"), ("1N4005", "1N5406"),
                 ("1N4006", "1N5407"), ("1N4007", "1N5408"), ("RL207", "1N5408"), ("1N5817", "1N5820"), ("1N5818", "1N5821"),
                 ("1N5819", "1N5822"), ("MUR120", "MUR420"), ("MUR420", "MUR820"), ("MUR160", "MUR460"), ("MUR460", "MUR860"),
                 ("MUR160", "UF4005"), ("MUR1100E", "UF4007"), ("MUR1100E", "1N4007"), ("MUR160", "MUR1100E"), ("MUR160", "MUR120"),
                 ("1N5819", "1N5817"), ("1N5822", "1N5820"), ("1N4007", "1N5819"), ("1N4148", "1N4007"), ("1N4148", "BAT42"),
                 ("1N4148", "BAT46"), ("BAT46", "BAT43"), ("BAT42", "BAT54"), ("BAT48", "1N5819"), ("1N4733A", "1N4007"),
                 ("1N4733A", "1N4001"), ("1N5231B", "1N4148"), ("BAT54S", "BZX84C5V1"), ("BAT54A", "BAT54S"), ("BAT54C", "BAT54S"),
                 ("BAT54A", "BAT54C"), ("BAT54", "BAT54S")]:
        add(a, b)
    # ordering suffixes against the type number and against each other
    for base, variants in DIODE_SUFFIXED:
        for v in variants:
            add(base, v)
        for a, b in zip(variants, variants[1:]):
            add(a, b)
    add("1N5818RLG", "1N5817G"); add("BAT46-TR", "BAT42-TR"); add("1N4007G", "1N4001G"); add("BZX84C12LT1G", "BZX84C5V1LT1G")
    add("1N4001G", "1N4001"); add("1N4004-E3/54", "1N4004-E3/73"); add("1N4001-T", "1N4007-T")
    # decoded against undecoded, undecoded against undecoded
    for u, d in [("1N4007W", "1N4007"), ("1N4008", "1N4007"), ("1N4148W", "1N4148"), ("1N4148WS", "1N4148"), ("1N914A", "1N914"),
                 ("1N914B", "1N4148"), ("1N4448", "1N4148"), ("LL4148", "1N4148"), ("1N4762A", "1N4761A"), ("1N5268B", "1N5267B"),
                 ("BAT41", "BAT42"), ("BAT85", "BAT42"), ("BAT54W", "BAT54"), ("BAT54SW", "BAT54S"), ("BAT54SLT1", "BAT54SLT1G"),
                 ("BAT48ZFILM", "BAT48"), ("MUR1100", "MUR160"), ("MUR1100", "MUR1100E"), ("MUR180", "MUR180E"), ("MUR1520", "MUR120"),
                 ("MURF860G", "MUR860G"), ("UF5408", "UF4007"), ("RL208", "RL207"), ("BAV21", "1N4148"), ("BAS16", "1N4148"),
                 ("SS14", "1N5819"), ("SB160", "1N5819"), ("MBR0520", "1N5817"), ("FR107", "UF4007"), ("FR107", "1N4007"),
                 ("BZX84-C5V1", "BZX84C5V1"), ("BZX84-C12", "BZX84C12"), ("BZX84C82", "BZX84C75LT1G"), ("BZX84C56-7-F", "BZX84C51-7-F"),
                 ("BZX84B11LT1G", "BZX84C11LT1G"), ("BZX84C5V1LT3G", "BZX84C5V1LT1G"), ("BZX55C82", "BZX55C75"),
                 ("BZX85C2V7", "BZX85C3V3"), ("BZX79C5V1", "BZX55C5V1"), ("BZX384C5V1", "BZX84C5V1"), ("BZT52C5V1", "BZX84C5V1"),
                 ("LM358", "1N4148"), ("GRM188R71H104KA93D", "1N4007")]:
        add(u, d)
    for a, b in [("1N4148W", "1N4148WS"), ("1N914A", "1N914B"), ("BAT85", "BAT86"), ("BAV20", "BAV21"), ("SS14", "SS16"),
                 ("MUR1520", "MUR1560"), ("BZX79C6V2", "BZX79C5V1"), ("BZX84-C5V1", "BZX84-C12"), ("BZT52C5V1", "BZT52C12"),
                 ("BZX79C5V1", "BZX384C5V1"), ("BZT52C5V1", "BZX79C5V1"), ("1N4448", "1N914B"), ("BAT54W", "BAT54SW"),
                 ("SB160", "SS16"), ("BAS16", "BAV21"), ("1N4148W", "1N4148W-7-F")]:
        add(a, b)
    return P

def decoder_pairs():
    """Pairs that put every decoded value through calculateSimilarity (lists of (a, b))."""
    P = []
    def add(a, b):
        P.append((a, b))
    # ---- resistors: same value across vendors and notations, per size
    ERJ = {sz: (code, s4) for code, sz, s4, s3 in ERJ_SIZE}
    same = [("10K0", "10K", "1002", "10K0"), ("4K70", "4K7", "4701", "4K70"), ("1K00", "1K", "1001", "1K00"),
            ("100K", "100K", "1003", "100K"), ("100R", "100R", "1000", "100R"), ("1M00", "1M", "1004", "1M00"),
            ("10M0", "10M", "1005", "10M0"), ("0R", "0R", "0000", "0R00"), ("49R9", "49R9", "499", "49R9")]
    for sz in SIZES4:
        code, s4 = ERJ[sz]
        for cv, yv, ev, rv in same:
            c = crcw(sz, cv); y = yageo(sz, yv); e = erj(code, s4, ev)
            add(c, y); add(c, e); add(y, e)
    # EIA 3 digit vs RKM
    for code, sz, s4, s3 in ERJ_SIZE:
        for cv, yv, ev in [("10K0", "10K", "103"), ("4K70", "4K7", "472"), ("100R", "100R", "101"), ("1M00", "1M", "105"),
                           ("10M0", "10M", "106"), ("0R", "0R", "000")]:
            add(erj(code, s3 + "J", ev), crcw(sz, cv)); add(erj(code, s3 + "J", ev), yageo(sz, yv))
    # one decade apart and adjacent EIA values, within and across vendors
    seq_y = ["100R", "1K", "10K", "100K", "1M", "10M"]
    seq_c = ["100R", "1K00", "10K0", "100K", "1M00", "10M0"]
    for sz in ["0603", "0805"]:
        for a, b in zip(seq_y, seq_y[1:]):
            add(yageo(sz, a), yageo(sz, b))
        for a, b in zip(seq_c, seq_c[1:]):
            add(crcw(sz, a), crcw(sz, b))
        for a, b in zip(seq_c, seq_y[1:]):
            add(crcw(sz, a), yageo(sz, b))
    for a, b in zip(seq_y, seq_y[2:]):
        add(yageo("0603", a), yageo("0603", b))
    for (ya, yb), (ca, cb) in zip([("10K", "11K"), ("4K7", "5K1"), ("47K", "51K"), ("100R", "110R"), ("1K", "1K1"), ("2M2", "2M4"), ("1M", "1M1"), ("10K", "10K2")],
                                  [("10K0", "11K0"), ("4K70", "5K10"), ("47K0", "51K0"), ("100R", "110R"), ("1K00", "1K10"), ("2M20", "2M40"), ("1M00", "1M10"), ("10K0", "10K2")]):
        add(yageo("0603", ya), yageo("0603", yb)); add(yageo("0603", yb), yageo("0603", ya))
        add(crcw("0603", ca), crcw("0603", cb)); add(crcw("0603", ca), yageo("0603", yb))
    for a, b in [("1002", "1022"), ("4701", "5101"), ("1003", "1103"), ("1001", "1011")]:
        add(erj("3", "EKF", a), erj("3", "EKF", b)); add(erj("3", "EKF", b), erj("3", "EKF", a))
    # different sizes, same value (both directions), size vs other vendor
    CRCW_OF = {"10K": "10K0", "4K7": "4K70", "1M": "1M00", "100R": "100R"}
    for v in ["10K", "4K7", "1M", "100R"]:
        for a, b in [("0402", "0603"), ("0603", "0805"), ("0805", "1206"), ("0402", "1206"), ("0603", "1206")]:
            add(yageo(a, v), yageo(b, v)); add(crcw(a, CRCW_OF[v]), yageo(b, v))
    for code, sz, s4, s3 in ERJ_SIZE:
        for code2, sz2, s42, s32 in ERJ_SIZE:
            if code < code2:
                add(erj(code, s4, "1002"), erj(code2, s42, "1002"))
                add(erj(code, s4, "1002"), crcw(sz2, "10K0"))
    # jumpers
    for sz in SIZES4:
        j = crcw(sz, "0000", "Z", "0EA" if sz != "0402" else "0ED")
        add(j, crcw(sz, "0R")); add(j, yageo(sz, "0R")); add(j, crcw(sz, "10K0")); add(j, j.replace("Z0", "Z1"))
    add(erj("3", "GEY", "0R00"), erj("3", "GEY", "000")); add(erj("3", "GEY", "0000"), erj("3", "GEY", "0R00"))
    add(erj("3", "GEY", "0R00"), crcw("0603", "0000", "Z", "0EA")); add(erj("3", "GEY", "0R00"), yageo("0603", "0R"))
    # low resistance R forms
    lows = [erj("2", "BWG", "R047", "X"), erj("3", "BWF", "R020"), erj("8", "BWF", "R010"), erj("6", "BWF", "R100"),
            erj("8", "RQF", "R102"), erj("3", "LWF", "R005"), erj("3", "RQF", "R22")]
    for a, b in zip(lows, lows[1:]):
        add(a, b); add(b, a)
    add(lows[0], crcw("0402", "R047")); add(lows[3], crcw("0805", "R100")); add(lows[3], yageo("0805", "R100"))
    add(lows[3], erj("6", "ENF", "1R00")); add(lows[6], crcw("0603", "R22"))
    # M notation and bare R codes against equal values in other notations
    for sz in SIZES4:
        code, s4 = ERJ[sz]
        add(crcw(sz, "1M00"), erj(code, s4, "1004")); add(yageo(sz, "1M"), erj(code, s4, "1004"))
        add(crcw(sz, "2M20"), yageo(sz, "2M2")); add(crcw(sz, "10M0"), erj(code, s4, "1005"))
        add(crcw(sz, "100R"), erj(code, s4, "1000")); add(yageo(sz, "4R7"), crcw(sz, "4R70"))
        add(yageo(sz, "1M"), yageo(sz, "1K")); add(yageo(sz, "10M"), yageo(sz, "10K")); add(crcw(sz, "4R70"), crcw(sz, "4K70"))
    # bare codes against part numbers
    for bare, other in [("10K", crcw("0603", "10K0")), ("10K", yageo("0603", "10K")), ("4K7", yageo("0603", "4K7")),
                        ("100R", crcw("0603", "100R")), ("1M", yageo("0603", "1M")), ("0R", yageo("0603", "0R")),
                        ("R047", erj("2", "BWG", "R047", "X")), ("1M", erj("3", "EKF", "1004")), ("2M2", crcw("0603", "2M20")),
                        ("4R70", yageo("0603", "4R7")), ("10K", "10K"), ("103", erj("3", "GEYJ", "103")), ("0603", crcw("0603", "10K0"))]:
        add(bare, other); add(other, bare)
    for a, b in [("10K", "4K7"), ("10K", "10k"), ("10K", "10KOHM"), ("1M", "1000K"), ("10m", "10K"), ("R", "10K")]:
        add(a, b)
    # decoded vs undecoded, undecoded vs undecoded
    und_r = ["RK73H1JTTD1002F", "RMCF0603FT10K0", "ERA-3AEB103V", "MCR03EZPFX1002", "CR0603-FX-1002ELF", "TNPW060310K0BEEA",
             "CRCW0603", "RC0603FR-07", "ERJ-3EKF", "ERJ-1GNF1002C", "ERJ-9EKF1002V", "crcw060310k0fkea", "RC0603FRX-0710KL"]
    dec_r = [crcw("0603", "10K0"), yageo("0603", "10K"), erj("3", "EKF", "1002"), crcw("0805", "1M00"), erj("6", "ENF", "1002")]
    for u in und_r:
        for d in dec_r[:3]:
            add(u, d); add(d, u)
    for a, b in zip(und_r, und_r[3:] + und_r[:3]):
        add(a, b)
    add("ERJ-14NF1002U", erj("3", "EKF", "1002")); add("ERJ-P06KF1002V", crcw("0603", "10K0")); add("ERJ-1GNF1002C", crcw("0201", "10K0"))
    add("ERJ-12ZQF1002U", "ERJ-P06KF1002V"); add("ERJ-3EKF1002V", "erj-3ekf1002v"); add("ERJ-3EKF1002V", "ERJ3EKF1002V")
    # reels, tolerance letters, packaging
    for reel in ["10", "13"]:
        add(yageo("0603", "10K", "FR", "07"), yageo("0603", "10K", "FR", reel))
    for tp in ["JR", "FK", "JK", "BR", "F", "J"]:
        add(yageo("0603", "10K", "FR", "07"), yageo("0603", "10K", tp, "07")); add(yageo("0805", "4K7", tp, "10"), crcw("0805", "4K70"))
    for suf in ["", "LF", "A", "G"]:
        add(yageo("0603", "10K", "FR", "07", "L"), yageo("0603", "10K", "FR", "07", suf))
    for tol in ["D", "J"]:
        add(crcw("0603", "10K0"), crcw("0603", "10K0", tol))
    for sz in ["0201", "1210", "2010", "2512"]:
        add(crcw(sz, "10K0"), crcw("0603", "10K0")); add(crcw(sz, "10K0"), yageo("0603", "10K"))
    add(yageo("2512", "10K"), yageo("1210", "10K")); add(yageo("0201", "10K"), yageo("0402", "10K"))
    # ---- capacitors
    base = grm("18", "8", "R7", "1H", "104")
    kbase = kemet("0603", "104", "K", "5", "R")
    add(base, kbase); add(kbase, base)
    # every Murata size, voltage, temperature code against the base, both directions
    for sz, th, size in MURATA_SIZE_CODES:
        add(base, grm(sz, th, "R7", "1H", "104")); add(grm(sz, th, "R7", "1H", "104"), base)
    for sz, th in MURATA_SIZE_UNKNOWN:
        add(base, grm(sz, th, "R7", "1H", "104")); add(grm(sz, th, "R7", "1H", "104"), base)
    for vc in MURATA_VOLT_CODES + MURATA_VOLT_UNKNOWN:
        add(base, grm("18", "8", "R7", vc, "104")); add(grm("18", "8", "R7", vc, "104"), base)
    for a, b in zip(MURATA_VOLT_CODES, MURATA_VOLT_CODES[1:]):
        add(grm("21", "B", "R7", a, "103"), grm("21", "B", "R7", b, "103"))
        add(grm("21", "B", "R7", b, "103"), grm("21", "B", "R7", a, "103"))
    for a in ["1C", "1E", "1H", "2A", "3A"]:
        for b in ["1E", "1H", "1J", "2D"]:
            add(grm("18", "8", "R7", a, "104"), grm("18", "8", "R7", b, "104"))
    for tc in MURATA_TEMP_CODES + MURATA_TEMP_UNKNOWN:
        add(base, grm("18", "8", tc, "1H", "104")); add(grm("18", "8", tc, "1H", "104"), base)
    for a, b in zip(MURATA_TEMP_CODES, MURATA_TEMP_CODES[1:]):
        add(grm("15", "5", a, "1C", "103"), grm("15", "5", b, "1C", "103"))
    # capacitance: every Murata code vs the base, vs the next decade, vs KEMET equal value
    for cap in MURATA_CAPS:
        add(base, grm("18", "8", "R7", "1H", cap)); add(grm("18", "8", "R7", "1H", cap), base)
    for a, b in zip(MURATA_CAPS, MURATA_CAPS[1:]):
        add(grm("15", "5", "5C", "1H", a), grm("15", "5", "5C", "1H", b))
    for mc, kc in [("100", "100"), ("101", "101"), ("102", "102"), ("103", "103"), ("104", "104"), ("105", "105"), ("106", "106"),
                   ("107", "107"), ("1R0", "109"), ("2R2", "229"), ("0R5", "508"), ("R50", "508"), ("R75", "758"), ("4R7", "479"),
                   ("9R9", "999"), ("R10", "109"), ("R10", "108"), ("1R0", "108"), ("1R0", "100")]:
        add(grm("15", "5", "5C", "1H", mc), kemet("0402", kc, "C", "5", "G")); add(kemet("0402", kc, "C", "5", "G"), grm("15", "5", "5C", "1H", mc))
        add(grm("18", "8", "R7", "1H", mc), kemet("0603", kc, "K", "5", "R"))
    # KEMET: every voltage, dielectric, multiplier digit, size, against the base
    for vc in KEMET_VOLT_CODES:
        add(kbase, kemet("0603", "104", "K", vc, "R")); add(kemet("0603", "104", "K", vc, "R"), kbase)
        add(base, kemet("0603", "104", "K", vc, "R")); add(kemet("0603", "104", "K", vc, "R"), base)
    for a, b in zip(KEMET_VOLT_CODES, KEMET_VOLT_CODES[1:]):
        add(kemet("0805", "106", "K", a, "P"), kemet("0805", "106", "K", b, "P"))
        add(kemet("0805", "106", "K", b, "P"), kemet("0805", "106", "K", a, "P"))
    for d in KEMET_DIEL:
        add(kbase, kemet("0603", "104", "K", "5", d)); add(kemet("0603", "104", "K", "5", d), kbase)
    for a, b in [("R", "P"), ("R", "G"), ("P", "G"), ("G", "C"), ("U", "R")]:
        add(kemet("0603", "104", "K", "5", a), kemet("0603", "104", "K", "5", b))
    for cap in KEMET_CAPS:
        add(kbase, kemet("0603", cap, "K", "5", "R")); add(kemet("0603", cap, "K", "5", "R"), kbase)
    for a, b in zip(KEMET_CAPS, KEMET_CAPS[1:]):
        add(kemet("0603", a, "J", "5", "G"), kemet("0603", b, "J", "5", "G"))
    for sz in KEMET_SIZES:
        add(kbase, kemet(sz, "104", "K", "5", "R")); add(kemet(sz, "104", "K", "5", "R"), kbase)
        add(base, kemet(sz, "104", "K", "5", "R"))
    for tol in ["B", "C", "D", "F", "G", "J", "M"]:
        add(kbase, kemet("0603", "104", tol, "5", "R"))
    # same value across vendors, one decade apart, adjacent EIA, different sizes, different voltage, different dielectric
    for sz_m, th, sz_k in [("15", "5", "0402"), ("18", "8", "0603"), ("21", "B", "0805"), ("31", "B", "1206")]:
        for cap in ["103", "104", "105", "106", "100", "101"]:
            add(grm(sz_m, th, "R7", "1H", cap), kemet(sz_k, cap, "K", "5", "R"))
            add(grm(sz_m, th, "R7", "1H", cap), grm(sz_m, th, "R7", "1H", cap[:2] + str((int(cap[2]) + 1) % 10)))
            add(grm(sz_m, th, "R7", "1H", cap), grm(sz_m, th, "R7", "1H", "22" + cap[2]))
            add(kemet(sz_k, cap, "K", "5", "R"), kemet(sz_k, "22" + cap[2], "K", "5", "R"))
        add(grm(sz_m, th, "R7", "1H", "104"), grm(sz_m, th, "R7", "1H", "105"))
        add(grm(sz_m, th, "R7", "1H", "104"), grm(sz_m, th, "R7", "1H", "224"))
        add(grm(sz_m, th, "R7", "1H", "226"), grm(sz_m, th, "R7", "1H", "476"))
        add(grm(sz_m, th, "R7", "1H", "106"), grm(sz_m, th, "R7", "1H", "107"))
    for a, b in [("0402", "0603"), ("0603", "0805"), ("0805", "1206"), ("1206", "1210"), ("1210", "1812"), ("1812", "2220"), ("0201", "0402")]:
        add(kemet(a, "104", "K", "5", "R"), kemet(b, "104", "K", "5", "R")); add(kemet(b, "104", "K", "5", "R"), kemet(a, "104", "K", "5", "R"))
    for a, b in [("1C", "1H"), ("1E", "2A"), ("0J", "1C"), ("1H", "3A"), ("2A", "1H")]:
        add(grm("18", "8", "R7", a, "104"), grm("18", "8", "R7", b, "104")); add(grm("18", "8", "R7", b, "104"), grm("18", "8", "R7", a, "104"))
    for a, b in [("R7", "R6"), ("R7", "5C"), ("R6", "C6"), ("5C", "7U")]:
        add(grm("18", "8", "R7", "1H", "104").replace("R71H", a + "1H"), grm("18", "8", "R7", "1H", "104").replace("R71H", b + "1H"))
    # undecoded vs decoded, undecoded vs undecoded
    und_c = ["CL10B104KB8NNNC", "CL21A106KAYNNNE", "T491A106K016AT", "T520B107M006ATE045", "C1608X7R1H104K080AA",
             "C2012X5R1E106K125AB", "CGA3E2X7R1H104K080AA", "UMK107B7104KA-T", "06035C104KAT2A", "CC0603KRX7R9BB104",
             "VJ0603Y104KXAAC", "GCM188R71H104KA57D", "GRM188R71H104", "GRM188", "GRM", "C0603C104", "C0603", "C",
             "c0603c104k5ractu", "grm188r71h104ka93d", "104", "0603", "1608", "10m", "100", "GRM188R71H1O4KA93D"]
    dec_c = [base, kbase, grm("15", "5", "5C", "1H", "100"), kemet("0805", "106", "K", "8", "P")]
    for u in und_c:
        for d in dec_c[:3]:
            add(u, d); add(d, u)
    for a, b in zip(und_c, und_c[7:] + und_c[:7]):
        add(a, b)
    for u in und_c[:6]:
        add(u, und_c[(und_c.index(u) + 1) % len(und_c)])
    add(base, base.lower()); add(kbase, kbase.lower()); add(base, "GRM188R71H104KA93D"); add(kbase, "C0603C104K5RACTU")
    add(base, crcw("0603", "10K0")); add(kbase, yageo("0603", "10K")); add(crcw("0603", "10K0"), base); add(erj("3", "EKF", "1002"), kbase)
    add(base, "LM358"); add("LM358", kbase); add(crcw("0603", "10K0"), "LM358")
    return P

pairs = []
seen = set()

def add(a, b):
    if a == b or (a, b) in seen or (b, a) in seen:
        return
    seen.add((a, b))
    pairs.append((a, b))

for a, b in hostile:
    add(a, b)
n_hostile = len(pairs)

# Decoder pairs: every decoded resistor and capacitor value through calculateSimilarity.
if "--decoder-mpns" in sys.argv:
    sys.stdout.write("\n".join(decoder_mpns()) + "\n")
    sys.exit(0)
in_corpus = set(corpus)
missing = [m for m in decoder_mpns() if m not in in_corpus]
if missing:
    sys.exit("decoder part numbers missing from corpus-mpns.txt (merge python3 make-pairs.py --decoder-mpns): %s" % missing[:5])
for a, b in decoder_pairs():
    add(a, b)
n_decoder = len(pairs) - n_hostile
for a, b in mosfet_pairs():
    add(a, b)
n_mosfet = len(pairs) - n_hostile - n_decoder
for a, b in diode_pairs():
    add(a, b)
n_diode = len(pairs) - n_hostile - n_decoder - n_mosfet

# Same-family neighbours: adjacent entries of the sorted corpus that share the first 4 characters
# (case-insensitive); every 3rd qualifying neighbour and every 4th qualifying skip-one neighbour is kept.
fam = 0
fam_seen = 0
skip_seen = 0
for i in range(n - 1):
    if corpus[i][:4].upper() == corpus[i + 1][:4].upper() and len(corpus[i]) >= 5:
        fam_seen += 1
        if fam_seen % 3 == 0:
            before = len(pairs); add(corpus[i], corpus[i + 1]); fam += len(pairs) - before
skip = 0
for i in range(0, n - 2, 2):
    if corpus[i][:3].upper() == corpus[i + 2][:3].upper() and len(corpus[i]) >= 4:
        skip_seen += 1
        if skip_seen % 4 == 0:
            before = len(pairs); add(corpus[i], corpus[i + 2]); skip += len(pairs) - before

# Cross-type: deterministic multiplicative stride over the sorted corpus, only pairs whose first
# characters differ, so the two parts are almost always from different families.
cross = 0
i = 0
k = 0
while cross < 1500 and k < 100000:
    a = corpus[(k * 37) % n]
    b = corpus[(k * 7919 + 13) % n]
    k += 1
    if a[:1].upper() != b[:1].upper():
        before = len(pairs); add(a, b); cross += len(pairs) - before

# ---------------------------------------------------------------------------------------------------------------
# Transistor pairs for TransistorPartNumberDecoder / TransistorSimilarityCalculator. They are appended after every
# other section so that no earlier row moves, and they are not merged into corpus-mpns.txt (the neighbour and
# cross-type sections index the corpus, so adding part numbers there would move those rows).
# ---------------------------------------------------------------------------------------------------------------
TRANSISTOR_TYPES = """
2N3903 2N3904 2N3906 2N4401 2N4403 2N5550 2N5401 2N2222A 2N2907A PN2222A PN2907 MPS2222 MPS2222A
MPSA05 MPSA06 MPSA55 MPSA56 MPSA42 MPSA43 MPSA92 MPSA93
BC546 BC547 BC548 BC549 BC550 BC556 BC557 BC558 BC337 BC338 BC327 BC328
BC846 BC847 BC848 BC849 BC850 BC856 BC857 BC858 BC859 BC817 BC807
BD135 BD137 BD139 BD136 BD138 BD140
TIP29 TIP29A TIP29B TIP29C TIP30 TIP30A TIP30B TIP30C TIP31 TIP31A TIP31B TIP31C TIP32 TIP32A TIP32B TIP32C
TIP41 TIP41A TIP41B TIP41C TIP42 TIP42A TIP42B TIP42C
""".split()
TRANSISTOR_PAIRS = """
BD135 BD136|TIP41C TIP42C|TIP29A TIP30A|2SC1815 2SA1015|2SC5200 2SA1943|2SD882 2SB772|2N3904 2N3906|2N4401 2N4403
2N5550 2N5401|BC547 BC557|BC547B BC557B|BC847B BC857B|BC337 BC327|BC817-25 BC807-25|MPSA42 MPSA92|MPSA06 MPSA56
PN2222A PN2907|2N2222A 2N2907A
BC546 BC548|BC548 BC546|BC547 BC548|BC548 BC547|BC556 BC558|BC558 BC557|BC846B BC848B|BC848B BC846B
2N4401 2N3904|2N3904 2N4401|PN2222A 2N3904|2N5550 2N3904|MPSA42 MPSA06|TIP31C TIP31A|TIP31A TIP31C|TIP41C TIP31C
BD139 BD135|BD135 BD139|BD136 BD140|BC337 BC338|BC337 BC547|BC547 BC337|BC548B BC546B|TIP29 TIP29C
2N3904 2N3904BU|2N3904 2N3904TA|2N3904 2N3904TFR|2N3904 2N3904RLRAG|2N3904 2N3904-AP|2N3904 2N3904-TP|2N3906 2N3906G
2N4401 2N4401RLRAG|BC547B BC547BTA|BC547C BC547CZL1G|BC557B BC557BZL1G|PN2222A PN2222ATFR|BC847B BC847BLT1G
MPSA42 MPSA42RLRAG|TIP31C TIP31CG|BD139 BD139G|BD139 BD139-16|BD140 BD14016STU|BC337 BC337-25|BC337-16 BC337-40
BC327-25 BC32725BU|BC817-25 BC817-25LT1G|BC817-16 BC817-40|BC547 BC547B|BC547A BC547C|2N3904 2n3904
2N7000 2N7002|2N3904 BC547B|2N3904 PN3904|2SC945 2SC1815|2N3904 2N3904X|BC847B BC847BW|BC847B BC847BPN
TIP31C TIP120|BD139 BD9215AFV|2N2222A PN2222A|2N2222A 2N4401|2N2222 2N2222A|2N2222 PN2222|2N2907 PN2907
2N2222 2N2222-T|2N2222 2N2907|2N2222 BC547|BC547 BC847|BC547B BC847B|2N3904 MMBT3904|2N3904 LM358|2SC945 2SC945-Y
""".replace("\n", "|").split("|")

def transistor_pairs():
    """Every type of the decoder's table against the next one, then the named pairs (both directions are captured)."""
    P = [(TRANSISTOR_TYPES[i], TRANSISTOR_TYPES[(i + 1) % len(TRANSISTOR_TYPES)]) for i in range(len(TRANSISTOR_TYPES))]
    P += [tuple(p.split()) for p in TRANSISTOR_PAIRS if p.strip()]
    return P

n_before_transistor = len(pairs)
for a, b in transistor_pairs():
    add(a, b)
n_transistor = len(pairs) - n_before_transistor

out = []
out.append("# corpus-pairs.txt: part number pairs for the golden master (tab separated: A<TAB>B).")
out.append("# Generated by make-pairs.py from corpus-mpns.txt (sorted, C locale), no randomness:")
out.append("#   %d hostile pairs (independent review probe PC.java and survey notes A-similarity-calculators.md)" % n_hostile)
out.append("#   %d decoder pairs (resistor and capacitor values from ResistorValueExtractor and CapacitorPartNumberDecoder: same value across vendors and notations, one decade apart, adjacent EIA values, other sizes, voltage in both directions, other dielectric, every table code, decoded vs undecoded, undecoded vs undecoded)" % n_decoder)
out.append("#   %d MOSFET pairs (MosfetPartNumberDecoder: every order code against its device, every device against every other, unknown against known, unknown against unknown, other component types)" % n_mosfet)
out.append("#   %d diode pairs (DiodePartNumberDecoder: neighbours inside every table, the same voltage across families, zener voltages across series, ordering suffixes, decoded vs undecoded, undecoded vs undecoded)" % n_diode)
out.append("#   %d same-family neighbours (every 3rd adjacent sorted pair sharing the first 4 characters)" % fam)
out.append("#   %d skip-one neighbours (every 4th pair i, i+2 sharing the first 3 characters)" % skip)
out.append("#   %d cross-type pairs (stride (k*37)%%N and (k*7919+13)%%N, first characters differ)" % cross)
out.append("#   %d transistor pairs (TransistorPartNumberDecoder: every type of the table against the next one, NPN against PNP, lower and higher ratings, ordering suffixes, gain groups, undecoded types; appended last, part numbers not in corpus-mpns.txt)" % n_transistor)
out.append("# Lines starting with # are ignored. Do not edit by hand: change make-pairs.py and regenerate.")
for a, b in pairs:
    out.append(a + "\t" + b)
sys.stdout.write("\n".join(out) + "\n")
