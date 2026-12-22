#!/usr/bin/env python3
"""Regenerates corpus-pairs.txt from corpus-mpns.txt (deterministic, no randomness library).

Usage (from this directory):
    python3 make-pairs.py > corpus-pairs.txt          # pairs
    python3 make-pairs.py --decoder-mpns              # the decoder part numbers this script pairs (all are in corpus-mpns.txt)

The decoder sections build part numbers for ResistorValueExtractor (Vishay CRCW, Yageo RC, Panasonic ERJ),
CapacitorPartNumberDecoder (Murata GRM, KEMET C-series) and DiodePartNumberDecoder from small tables, so that every branch of both decoders
(every size, voltage, temperature and dielectric code in their tables, every multiplier digit, the R/K/M notations,
the jumper forms and unreadable or truncated inputs) is in the corpus and every decoded value goes through
calculateSimilarity in pairs. The memory section does the same for MemoryPartNumberDecoder.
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


# ---------------------------------------------------------------------------------------------------------------
# Memory decoder coverage: part numbers for MemoryPartNumberDecoder (Microchip 24/25/93, Atmel AT24C/AT25,
# Winbond W25Q, Macronix MX25). Every device of the decoder's tables, the documented ordering suffixes, and
# pairs: supply range in both directions, neighbouring capacities, other address pins, other page size,
# other package, other factory option, cross-vendor, decoded vs undecoded, undecoded vs undecoded.
# ---------------------------------------------------------------------------------------------------------------
M24_TWINS = [("24AA01", "24LC01B"), ("24AA014", "24LC014"), ("24AA02", "24LC02B"), ("24AA024", "24LC024"),
             ("24AA025", "24LC025"), ("24AA04", "24LC04B"), ("24AA08", "24LC08B"), ("24AA16", "24LC16B"),
             ("24AA32A", "24LC32A"), ("24AA64", "24LC64"), ("24AA128", "24LC128"), ("24AA256", "24LC256"),
             ("24AA512", "24LC512"), ("24AA1025", "24LC1025")]
M24_OTHER = ["24C01C", "24C02C", "24FC64", "24FC128", "24FC256", "24FC512", "24FC1025"]
M24_PKG = ["P", "SN", "SM", "ST", "MS", "OT", "MC", "MF", "ST14", "ZZ"]
M25_CODES = ["010A", "020A", "040A", "080A", "080B", "160A", "160B", "320A", "640A", "128", "256", "512", "1024"]
M25_PKG = ["P", "SN", "SM", "ST", "MS", "MC", "MF"]
M93_PKG = ["P", "SN", "ST", "MS", "MC", "OT", "CH"]
ATMEL_NOW = [("AT24C01C", "M"), ("AT24C02C", "M"), ("AT24C04C", "M"), ("AT24C08C", "M"), ("AT24C16C", "M"),
             ("AT24C32D", "M"), ("AT24C128C", "M"), ("AT24C256C", "L"), ("AT24C512C", "M"), ("AT24C512C", "D"),
             ("AT24CM01", "M"), ("AT24CM01", "D"), ("AT24CM02", "M"), ("AT24CM02", "D"), ("AT25010B", "M"),
             ("AT25020B", "M"), ("AT25040B", "M"), ("AT25128B", "L"), ("AT25256B", "L")]
ATMEL_PKG = ["SS", "S", "X", "P", "ST", "MA", "ME", "C"]
ATMEL_EARLIER = ["AT24C01A", "AT24C02", "AT24C04", "AT24C08A", "AT24C16A", "AT24C32", "AT24C64", "AT24C128",
                 "AT24C256", "AT24C512", "AT25128A", "AT25256A"]
WINBOND = {"16J": (["SN", "SS", "UX", "UU", "XG", "ZP", "BY"], "IJ", "QM"),
           "32J": (["SN", "SS", "ST", "SF", "DA", "ZP", "ZE", "XG", "TB", "TC"], "IJ", "QM"),
           "64J": (["SS", "SF", "ZP", "ZE", "XG", "TB", "TC", "BY"], "IJ", "QM"),
           "128J": (["S", "F", "P", "E", "B", "C", "Y"], "IJ", "QMN"),
           "128F": (["S", "T", "A", "F", "P", "E", "B", "C"], "I", "GQF"),
           "256J": (["F", "E", "B", "C"], "I", "QM")}
MACRONIX = {"MX25L3233F": (["M1", "M2", "ZB", "M", "ZN", "ZC"], "I", ["-08G", "-08Q"]),
            "MX25L6433F": (["M", "M2", "ZN", "Z2", "XD"], "JK", ["-08G", "-08Q", "-09G", "-09Q"]),
            "MX25L12833F": (["M2", "M", "ZN", "Z2"], "I", ["-10G"]),
            "MX25L12835F": (["M2", "M", "ZN", "Z2"], "I", ["-10G"]),
            "MX25U12835F": (["M", "ZN", "Z2", "BB", "M2", "XD"], "I", ["-10G", "-08G"]),
            "MX25R6435F": (["M2", "ZN", "ZA", "ZB", "BD", "BF"], "I", ["L0", "L1", "H0", "H1"])}
MEMORY_UNDECODED = ["M24C256", "M24256-BWMN6TP", "M95256-WMN6TP", "CAT24C256", "CAT24C512", "SST25VF512",
                    "IS25LP128F", "IS25LP064D", "W25Q32JW", "W25Q80DV", "W25Q32JVSSIX", "W25Q128FVSJQ",
                    "24LC257", "24AA00", "24LC256X", "24LC256-I", "24LC256/SN", "93LC46", "93LC96B", "25C256",
                    "AT24C256C-SSHM-T", "AT24C256C-XYZ", "AT24C1024", "AT25256", "MX25L12835FMI-08G",
                    "MX25L12835FMI"]
# Memory part numbers that were in the corpus before the memory decoder pairs were added. Every other memory
# decoder part number is left out of the neighbour and cross-type strides below, so that adding them moved no
# other pair.
MEMORY_BEFORE = set("""24AA1025 24AA256 24AA512 24FC1025 24FC512 24LC256 24LC256-E/SN 24LC256-I/P 24LC32A 24LC512 25AA1024 25AA256 25AA512 25LC1024 25LC256 25LC512 93AA46B 93LC46B-I/OT 93LC56B 93LC66B AT24C02 AT24C256 AT24C32 AT24C512 CRCW060310K0FKEA IS25LP128F LM358 M24C256 MX25L12833F MX25L12835F MX25L12835FMI-10G MX25L3233F MX25L6433F MX25R6435F MX25U12835F MX25U12835FMI-10G W25Q128JV W25Q128JVSIQ W25Q256JVEIQ W25Q32JV W25Q32JVSSIQ W25Q64JVSSIQ""".split())

def memory_pairs():
    P = []
    def add(a, b):
        P.append((a, b))
    # Microchip 24xx: AA against LC (supply range, both directions are recorded), next density, packages
    names = []
    for aa, lc in M24_TWINS:
        add(lc, aa); names += [aa, lc]
    names += M24_OTHER
    for i in range(len(M24_TWINS) - 1):
        add(M24_TWINS[i][1], M24_TWINS[i + 1][1]); add(M24_TWINS[i][0], M24_TWINS[i + 1][0])
    add("24C01C", "24LC014"); add("24C02C", "24LC025"); add("24LC024", "24LC025"); add("24LC02B", "24LC024")
    add("24FC64", "24LC64"); add("24FC128", "24AA128"); add("24FC256", "24LC256"); add("24FC512", "24AA512")
    add("24FC1025", "24AA1025"); add("24C01C", "24C02C")
    for i, pk in enumerate(M24_PKG):
        add("24LC256-I/" + pk, "24LC256-I/" + M24_PKG[(i + 1) % len(M24_PKG)])
    add("24LC256-I/SN", "24LC256T-I/SN"); add("24LC256-I/SN", "24LC256-E/SN"); add("24LC256", "24LC256T")
    add("24LC256", "24LC256-I/SN"); add("24lc256-i/sn", "24LC256-I/SM"); add("24AA02T-I/OT", "24LC02B-I/OT")
    # Microchip 25xx
    for i, c in enumerate(M25_CODES):
        add("25LC" + c, "25AA" + c)
        if i + 1 < len(M25_CODES):
            add("25LC" + c, "25LC" + M25_CODES[i + 1])
    for i, pk in enumerate(M25_PKG):
        add("25LC256-I/" + pk, "25LC256-I/" + M25_PKG[(i + 1) % len(M25_PKG)])
    add("25LC256-I/SN", "25LC256T-E/SN"); add("25LC256", "24LC256"); add("25AA256", "24AA256")
    # Microchip 93xx: voltage, density, word size, rotated pinout
    dens = ["46", "56", "66", "76", "86"]
    for d in dens:
        add("93LC" + d + "A", "93LC" + d + "B"); add("93LC" + d + "B", "93LC" + d + "C")
        add("93LC" + d + "B", "93AA" + d + "B"); add("93C" + d + "B", "93LC" + d + "B")
        add("93AA" + d + "A", "93C" + d + "A"); add("93AA" + d + "C", "93C" + d + "C")
    for i in range(len(dens) - 1):
        add("93LC" + dens[i] + "B", "93LC" + dens[i + 1] + "B")
    add("93LC46B", "93LC46BX"); add("93LC46BX", "93LC46BXT-I/SN"); add("93LC46B", "93LC46BT")
    for i, pk in enumerate(M93_PKG):
        add("93LC46B-I/" + pk, "93LC46B-I/" + M93_PKG[(i + 1) % len(M93_PKG)])
    add("93LC46B", "25LC010A"); add("93LC56B", "24LC02B")
    # Atmel, current scheme: bare against ordering code, both voltage letters, packages, carriers
    for dev, v in ATMEL_NOW:
        add(dev, dev + "-SSH" + v + "-T")
    for i in range(len(ATMEL_NOW) - 1):
        a, va = ATMEL_NOW[i]; b, vb = ATMEL_NOW[i + 1]
        add(a + "-SSH" + va + "-T", b + "-SSH" + vb + "-T")
    for i, pk in enumerate(ATMEL_PKG):
        add("AT24C02C-" + pk + "HM-T", "AT24C02C-" + ATMEL_PKG[(i + 1) % len(ATMEL_PKG)] + "HM-T")
    add("AT24C256C-SSHL-T", "AT24C256C-SSHL-B"); add("AT24C256C-SSHL-T", "AT24C256C-MAHL-E")
    add("AT24C02C-PUM", "AT24C02C-SSHM-B"); add("AT24C256C-CUL-T", "AT24C256C-XHL-T")
    add("AT24CM02-U1UM-T", "AT24CM02-SSHM-T")
    # Atmel, earlier scheme: supply range only from the -2.7 / -1.8 ending
    for i, dev in enumerate(ATMEL_EARLIER):
        add(dev + "-10PU-2.7", dev + "-10PU-1.8"); add(dev, dev + "-10PU-2.7")
        if i + 1 < len(ATMEL_EARLIER):
            add(dev + "-10PU-2.7", ATMEL_EARLIER[i + 1] + "-10PU-2.7")
    add("AT24C256B", "AT24C256BN-SH-T"); add("AT24C256B", "AT24C256C"); add("AT24C256N-10SU-2.7", "AT24C256C")
    add("AT24C512C1-10CU-1.8", "AT24C512W-10SU-2.7"); add("AT24C256", "AT24C256C")
    # Cross-vendor EEPROM: same capacity, the address pins, page size and supply range decide
    for m, a in [("24LC01B", "AT24C01C"), ("24LC02B", "AT24C02C"), ("24LC024", "AT24C02C"), ("24LC04B", "AT24C04C"),
                 ("24LC08B", "AT24C08C"), ("24LC16B", "AT24C16C"), ("24LC32A", "AT24C32D"), ("24LC64", "AT24C64-10PU-2.7"),
                 ("24LC128", "AT24C128C"), ("24LC256", "AT24C256C"), ("24AA256", "AT24C256C"), ("24LC256", "AT24C256B"),
                 ("24LC512", "AT24C512C-SSHD-T"), ("24AA512", "AT24C512C-SSHM-T"), ("24LC1025", "AT24CM01-SSHD-T"),
                 ("24LC256-I/SN", "AT24C256C-SSHL-T"), ("24LC256-I/ST", "AT24C256C-XHL-T"),
                 ("24LC256-I/P", "AT24C256C-SSHL-T"), ("25LC010A", "AT25010B"), ("25LC020A", "AT25020B"),
                 ("25LC040A", "AT25040B"), ("25LC128", "AT25128B"), ("25LC256", "AT25256B"),
                 ("25LC256-I/SN", "AT25256B-SSHL-T"), ("25LC256", "AT25256A-10PU-2.7"), ("25LC1024", "AT24CM01-SSHD-T")]:
        add(m, a)
    # Winbond: every package letter, temperature and option of every device; next density
    wb = list(WINBOND)
    for k in wb:
        pk, temps, opts = WINBOND[k]
        base = "W25Q" + k + "V"
        add(base, base + pk[0] + "I" + opts[0])
        for i in range(len(pk)):
            add(base + pk[i] + "I" + opts[0], base + pk[(i + 1) % len(pk)] + "I" + opts[0])
        for o in opts[1:]:
            add(base + pk[0] + "I" + opts[0], base + pk[0] + "I" + o)
        if "J" in temps:
            add(base + pk[0] + "I" + opts[0], base + pk[0] + "J" + opts[0])
    for i in range(len(wb) - 1):
        add("W25Q" + wb[i] + "V", "W25Q" + wb[i + 1] + "V")
    add("W25Q32JVSSIQ", "W25Q16JVSSIQ"); add("W25Q128JVSIQ", "W25Q128FVSIQ"); add("W25Q64JVSSIQ", "W25Q128JVSIQ")
    # Macronix
    mx = list(MACRONIX)
    for k in mx:
        pk, temps, opts = MACRONIX[k]
        add(k, k + pk[0] + temps[0] + opts[0])
        for i in range(len(pk)):
            add(k + pk[i] + temps[0] + opts[0], k + pk[(i + 1) % len(pk)] + temps[0] + opts[0])
        for o in opts[1:]:
            add(k + pk[0] + temps[0] + opts[0], k + pk[0] + temps[0] + o)
        for t in temps[1:]:
            add(k + pk[0] + temps[0] + opts[0], k + pk[0] + t + opts[0])
    for i in range(len(mx) - 1):
        add(mx[i], mx[i + 1])
    add("MX25L12835F", "MX25U12835F"); add("MX25L12835FM2I-10G", "MX25U12835FM2I-10G")
    add("MX25L12833FM2I-10G", "MX25L12835FM2I-10G"); add("MX25L6433FM2J-08G", "MX25R6435FM2IL0")
    # Flash across vendors, flash against EEPROM
    add("W25Q32JVSSIQ", "MX25L3233FM2I-08G"); add("W25Q32JV", "MX25L3233F"); add("W25Q64JV", "MX25L6433F")
    add("W25Q128JV", "MX25L12833F"); add("W25Q128JV", "MX25L12835F"); add("W25Q64JV", "MX25R6435F")
    add("25LC256", "W25Q128JV"); add("25LC1024", "W25Q16JV"); add("AT25256B", "MX25L3233F")
    # Decoded against undecoded, undecoded against undecoded
    und = MEMORY_UNDECODED
    for i, u in enumerate(und):
        add(["24LC256", "25LC256", "AT24C256C", "W25Q32JV", "MX25L12835F", "93LC46B"][i % 6], u)
        add(u, und[(i + 1) % len(und)])
    add("24LC256", "LM358"); add("LM358", "W25Q32JVSSIQ"); add("W25Q32JVSSIQ", "CRCW060310K0FKEA")
    return P

def memory_mpns():
    out = set()
    for a, b in memory_pairs():
        out.add(a); out.add(b)
    return sorted(out)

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
    sys.stdout.write("\n".join(sorted(set(decoder_mpns()) | set(memory_mpns()))) + "\n")
    sys.exit(0)
in_corpus = set(corpus)
missing = [m for m in decoder_mpns() + memory_mpns() if m not in in_corpus]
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
for a, b in memory_pairs():
    add(a, b)
n_memory = len(pairs) - n_hostile - n_decoder - n_mosfet - n_diode

# The strides below run over the corpus without the memory decoder part numbers added for the pairs above.
_memory_added = set(memory_mpns()) - MEMORY_BEFORE
corpus = [m for m in corpus if m not in _memory_added]
n = len(corpus)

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

# ---------------------------------------------------------------------------------------------------------------
# Voltage regulator pairs for VoltageRegulatorPartNumberDecoder / VoltageRegulatorSimilarityCalculator (S14). Appended
# after the transistor section so that no earlier row moves; the part numbers are not merged into corpus-mpns.txt.
# ---------------------------------------------------------------------------------------------------------------
VREG_TYPES = """
MC7805CTG MC7805ACTG MC7805BTG MC7805ABTG MC7805CD2TG MC7805CD2TR4G MC7805BD2TR4G MC7805ABD2TR4G MC7805CDTG MC7805CDTRKG MC7805BDTG
MC7808CTG MC7808AEBTG MC7809CTG MC7812CTG MC7812ACTG MC7812BTG MC7815CTG MC7815CD2TG MC7818CTG MC7824CTG MC7824BTG MC7805
MC7905CTG MC7905BTG MC7905ACD2TR4G MC7906CTG MC7912CTG MC7912ACTG MC7912BD2TR4G MC7915CTG MC7915ACD2TG MC7915ACD2TR4G MC7918CTG
L7805CV L7805ABV L7805ACV L7805CV-DG L7805CDT-TR L7805CD2T-TR L7805ABD2T-TR L7805CP L7806CV L7808CV L7885CV L7809CV
L7812CV L7812ABV L7815CV L7818CV L7824CV L7805C
LM7805CT/NOPB LM7805S/NOPB LM7805SX/NOPB LM7805MP/NOPB LM7805MPX/NOPB LM7812CT/NOPB LM7812S/NOPB LM7815CT/NOPB LM7815MP LM7805 LM7812 LM7815
LM340T-5.0/NOPB LM340AT-5.0/NOPB LM340S-12/NOPB LM340MP-5.0/NOPB LM340T-15/NOPB
L78L05ACZ L78L05ABZ L78L05CZ L78L05ACD13TR L78L05ACD-TR L78L05ABUTR L78L05ACZ-AP L78L12ACZ L78L12CZ L78L33ACZ L78L08ACZ L78L24ACZ
LM317TG LM317BTG LM317T LM317D2TG LM317D2TR4G LM317BD2TG LM317KCS LM317KTTR LM317DCYR LM317 LM337KCSE3 LM337KTTR LM337 LM337T LM338K LM350T LM317LZ
LM1117-3.3 LM1117-5.0 LM1117-1.8 LM1117-2.5 LM1117-ADJ LM1117MP-3.3/NOPB LM1117MPX-3.3/NOPB LM1117IMP-3.3/NOPB LM1117DT-3.3/NOPB LM1117T-5.0/NOPB
LM1117LD-1.8/NOPB LM1117IDT-ADJ/NOPB LM1117MP-1.2/NOPB AMS1117 AMS1117CD AMS1117-1.5 AMS1117-1.8 AMS1117-2.5 AMS1117-2.85 AMS1117-3.3
AMS1117-5.0 AMS1117CD-3.3 AMS1117CD-5.0 AMS1117-ADJ AMS1117-1.2
LD1117S33TR LD1117S50TR LD1117S12TR LD1117DT33TR LD1117D33TR LD1117V33 LD1117V33C LD1117V50-DG LD1117STR LD1117V LD1117S33CTR
LM2940CT-5.0/NOPB LM2940CT-12/NOPB LM2940IMP-5.0/NOPB LM2940S-5.0/NOPB LM2940T-5.0/NOPB LM2937ET-5.0/NOPB LM2937ET-3.3/NOPB LM2937IMP-5.0/NOPB
AP2112K-3.3TRG1 AP2112K-1.8TRG1 AP2112K-3.3 AP2112M-3.3TRG1 AP2112R5-3.3TRG1 AP2112R5A-3.3TRG1 AP2112K-2.5TRG1
LM2596T-5.0/NOPB LM2596T-3.3/NOPB LM2596T-12/NOPB LM2596T-ADJ/NOPB LM2596SX-5.0/NOPB LM2596S-5.0/NOPB
LM2576T-5.0/NOPB LM2576T-12/NOPB LM2576T-ADJ/NOPB LM2576HVT-5.0/NOPB LM2576HVSX-ADJ/NOPB
7805 7812 7905 7912 NCV7805BTG MC7805CK MC7805.2CT LM7809CT/NOPB LM7808 L7807CV L7905CV
MCP1700-3302E/TT MCP1700-5002E/TT MCP1702-3302E/CB TPS73233DBVR TPS73250DBVR TLV70033DBVR MP1584EN LM2596-5.0 LM2596S-6.0
LM358 NE555 BD139 BC547B IRF540N 1N4148 LM7805CT
""".split()
VREG_PAIRS = """
MC7805CTG MC7812CTG|MC7805CTG MC7905CTG|MC7812CTG MC7912CTG|MC7905CTG MC7912CTG|MC7905CTG MC7906CTG|MC7805CTG MC7805BTG
MC7805CTG MC7805CD2TG|MC7805CTG MC7805ACTG|MC7905CTG MC7905BTG|LM317TG LM317BTG|LM317TG MC7805CTG|LM317TG LM337KCSE3
LM7805CT/NOPB MC7805CTG|MC7805CTG L7805CV|L7805CV LM7805CT/NOPB|LM7805CT/NOPB LM340T-5.0/NOPB|MC7805CD2TG L7805CD2T-TR
MC7805BD2TG MC7805BD2TR4G|MC7915ACD2TG MC7915ACD2TR4G|LM317D2TG LM317D2TR4G|LM317TG LM317T|LM317KTTR LM317D2TR4G
LM1117MP-3.3/NOPB AMS1117-3.3|AMS1117-3.3 LD1117S33TR|LD1117DT33TR AMS1117CD-3.3|LM1117MP-3.3/NOPB LM1117MPX-3.3/NOPB
LM1117-ADJ LM1117-3.3|AMS1117-3.3 AMS1117CD|LM2940CT-5.0/NOPB LM1117T-5.0/NOPB|LM1117T-5.0/NOPB LM2940CT-5.0/NOPB
LM2596T-5.0/NOPB LM7805CT/NOPB|LM7805CT/NOPB LM2596T-5.0/NOPB|LM2596T-5.0/NOPB LM2576T-5.0/NOPB|LM2576T-5.0/NOPB LM2576HVT-5.0/NOPB
LM7805CT/NOPB L78L05ACZ|L78L05ACZ LM7805CT/NOPB|L78L05ACZ L78L05ACZ-AP|L78L05ACD13TR L78L05ACD-TR|AP2112K-3.3TRG1 AP2112K-3.3
AP2112R5-3.3TRG1 AP2112R5A-3.3TRG1|MC7805CTG 7805|7805 7812|7805 7905|MC7805CTG NCV7805BTG|MC7805CTG MC7805CK|LM317TG LM317LZ
LM7805 MC7805|LM7805 LM7805CT/NOPB|LM7805 LM7812|BD139 BD135|BD139 LM7805|LM7805CT/NOPB LM358|MC7805CTG IRF540N|1N4148 LM1117-3.3
""".replace("\n", "|").split("|")

def vreg_pairs():
    """Every part number of the table against the next one, then the named pairs, then equal-spec neighbours across vendors."""
    P = [(VREG_TYPES[i], VREG_TYPES[(i + 1) % len(VREG_TYPES)]) for i in range(len(VREG_TYPES))]
    P += [tuple(p.split()) for p in VREG_PAIRS if p.strip()]
    # the same voltage and package from three vendors, and every voltage of the MC7800 table against 5 V
    for v in ("MC7808CTG", "MC7809CTG", "MC7812CTG", "MC7815CTG", "MC7818CTG", "MC7824CTG", "L7806CV", "L7808CV", "L7885CV", "L7809CV",
              "L7812CV", "L7815CV", "L7818CV", "L7824CV", "LM7812CT/NOPB", "LM7815CT/NOPB"):
        P.append(("MC7805CTG", v))
        P.append((v, "L7805CV"))
    return P

n_before_vreg = len(pairs)
for a, b in vreg_pairs():
    add(a, b)
n_vreg = len(pairs) - n_before_vreg

# ---------------------------------------------------------------------------------------------------------------
# Op-amp coverage (S16): OpAmpPartNumberDecoder. Their part numbers are not merged into corpus-mpns.txt, so adding
# this section moved no other pair; they have pair rows only. Documents: see OpAmpPartNumberDecoder.
# ---------------------------------------------------------------------------------------------------------------
OPAMP_GROUPS = [
    # TI SLOS068AB lm358.pdf: dual 358 / 258 / 2904 families, tube and tape and reel, B versions, V and Q grades
    "LM358P LM358DR LM358PWR LM358AP LM358BIDR LM358BAIDR LM358BIPWR LM258P LM258DR LM2904P LM2904DR LM2904BIDR LM2904VQDR LM2904QDR",
    # TI SLOS066AE lm324.pdf: quad
    "LM324N LM324DR LM324ANSR LM324BIDR LM224N LM2902DR LM2902BIDR",
    # TI SLOS080W tl072.pdf and SLOS081O tl081.pdf: FET input, PS and NS packages 10 V to 30 V
    "TL071CP TL071CDR TL072CP TL072ACP TL072CPS TL072CPSR TL072IP TL072HIDR TL072MJG TL074CN TL074CNSR TL074IN TL082CP TL082CDR TL084CN",
    # TI SLOS075K ne5532.pdf, SLOS070D ne5534.pdf
    "NE5532P NE5532DR NE5532AP SA5532ADR NE5534P NE5534AP",
    # TI lmv321.pdf
    "LMV321IDBVR LMV358IDR LMV358IDGKR LMV324IDR",
    # TI op07.pdf, lm741.pdf, Microchip DS20001733L
    "OP07CP OP07DP OP07CDR LM741C LM741 MCP6001T-I/OT MCP6002-I/SN MCP6002-E/SN MCP6002T-I/SN MCP6004-I/SL MCP6004-I/ST",
    # onsemi lm358-d.pdf ordering table
    "LM358DG LM358DR2G LM358NG LM258DG LM2904DG LM2904VDG",
    # not decoded: other vendors' numbering, no document read, bare device names
    "MC1458P RC4558P MC3403P OP27GP OPA2134PA AD8065ARZ LM358N LM358 LM324 TL072 LM2902KDR MCP6001RT-I/OT",
]
OPAMP_NAMED = """
TL071CP TL071CPE4|LM2904P LM2904PE4|LM324ANSR LM324ANSRG4|NE5532DR NE5532DRG4|TL072ACP TL072ACPE4|LM358BIDR LM358BIDRG4
LM358DRG4 LM358DR|TL072CP TL072CPE4|LM358P LM317T|TL072CP 2N3904|LM358P LM741C|NE5532P NE5534P
""".replace("\n", "|").split("|")

def opamp_pairs():
    """Every pair inside each group, then the groups against each other (member i against member i of the next)."""
    groups = [g.split() for g in OPAMP_GROUPS]
    P = []
    for g in groups:
        for i in range(len(g)):
            for j in range(i + 1, len(g)):
                P.append((g[i], g[j]))
    for gi in range(len(groups)):
        a, b = groups[gi], groups[(gi + 1) % len(groups)]
        for i in range(max(len(a), len(b))):
            P.append((a[i % len(a)], b[i % len(b)]))
    P += [tuple(p.split()) for p in OPAMP_NAMED if p.strip()]
    return P

n_before_opamp = len(pairs)
for a, b in opamp_pairs():
    add(a, b)
n_opamp = len(pairs) - n_before_opamp
def tolerance_pairs():
    """Tolerance letters of ResistorValueExtractor.tolerancePercent / CapacitorPartNumberDecoder: every listed letter
    against every other of the same part, letters no cited document lists, bare value against part number, cross vendor.
    Part numbers are not in corpus-mpns.txt (pair rows only, like the transistor section)."""
    P = []
    def letters(template, ls):
        for i, a in enumerate(ls):
            for b in ls[i + 1:]:
                P.append((template % a, template % b))
    letters("CRCW0603562R%sKEA", ["F", "J", "Z"])
    letters("CRCW0805100K%sNEA", ["F", "J"])
    letters("RC0603%sR-0756RL", ["F", "J", "G"])
    letters("RC0805%sR-071KL", ["F", "J"])
    letters("ERJ-3EK%s1002V", ["F", "G"])
    letters("ERJ-3GEY%s103V", ["J", "G"])
    letters("ERJ-6EN%s1002V", ["F", "G"])
    P += [("ERJ-3RBD1002V", "ERJ-3EKF1002V"), ("ERJ-3RBD1002V", "ERJ-3GEYJ103V"), ("ERJ-3EKF1002V", "ERJ-3GEYJ103V"),
          ("ERJ-3RBD1002V", "ERJ-3RED1002V"),
          ("CRCW0603562RFKEA", "RC0603FR-07562RL"), ("CRCW0603562RJNEA", "RC0603FR-07562RL"),
          ("CRCW0603562RFKEA", "RC0603JR-07562RL"), ("RC0603FR-07562RL", "ERJ-3GEYJ562V"),
          ("562R", "CRCW0603562RFKEA"), ("562R", "RC0603FR-07562RL"), ("4K7", "ERJ-3EKF4701V"),
          ("562R", "562R"), ("562R", "5K62")]
    letters("C0805C104%s5RACTU", ["J", "K", "M", "D"])
    letters("C0603C106%s4RACTU", ["J", "K", "M"])
    letters("C1206C229%s5GACTU", ["C", "D", "J"])
    letters("GRM188B11H102%sA01D", ["F", "G", "J", "K", "M"])
    letters("GRM188R71H104%sA93D", ["J", "K", "M", "R"])
    letters("GRM1555C1H1R0%sA01D", ["B", "C", "D", "J", "W"])
    letters("GRM21BR61E106%sA73L", ["K", "M"])
    P += [("C0805C104K5RACTU", "GRM21BR71H104KA01D"), ("C0805C104K5RACTU", "C0805C104K5RAC7210"),
          ("GRM188B11H102KA01D", "GRM188B11H102KA01J")]
    return P

n_before_tolerance = len(pairs)
for a, b in tolerance_pairs():
    add(a, b)
n_tolerance = len(pairs) - n_before_tolerance

def passive_vendor_pairs():
    """Pairs for the passive vendor schemes (ResistorValueExtractor and CapacitorPartNumberDecoder, vendors added from fetched
    numbering documents): the hostile and packaging-only pairs of PassiveVendorDecodersTest, each decoded part against a
    vendor already read, and unreadable forms (TE CRGP, Yageo AC, Yageo CC, TDK CGA, AVX tantalum) against decoded parts."""
    P = [('RK73H1JTTD1002F', 'RK73H1JTTE1002F'), ('RK73H1JTTD1002F', 'RK73H1JTTD1003F'), ('RK73H1JTTD1002F', 'RK73H2BTTD1002F'), ('RK73H1JTTD1002D', 'RK73H1JTTD1002F'), ('RN73H1ETTP1002B25', 'RN73H1ETTP1002B50'), ('RN73H1ETTP1002B25', 'RN73H1ETTP1002D25'), ('MCR03EZPFX1002', 'MCR03EZPFX1003'), ('MCR03EZPFX1002', 'MCR10EZPF1002'), ('MCR03EZPFX1002', 'MCR03EZPJ100'), ('CR0603-FX-1002ELF', 'CR0603-FX-1002GLF'), ('CR0603-FX-1002ELF', 'CR0603-FX-1003ELF'), ('CR0603-FX-1002ELF', 'CR0805-FX-1002ELF'), ('CR0603-FX-1002ELF', 'CR0603-JX-103ELF'), ('CR0603-FX-1002ELF', 'CR0603-FW-1002ELF'), ('RMCF0603FT10K0', 'RMCF0603FG10K0'), ('RMCF0603FT10K0', 'RMCF0603FT4K70'), ('RMCF0603FT10K0', 'RMCF0805FT10K0'), ('RMCF0603FT10K0', 'RMCF0603JT10K0'), ('WR06X1002FTL', 'WR06X1002FQL'), ('WR06X1002FTL', 'WR06X1003FTL'), ('WR06X1002FTL', 'WR08X1002FTL'), ('WR06X1002FTL', 'WR06X103JTL'), ('RMC10-103FT', 'RMC10-103FB'), ('RMC10-103JT', 'RMC10-104JT'), ('RMC10-103JT', 'RMC16-103JT'), ('RMC10-103FT', 'RMC10-103JT'), ('TNPW060310K0BEEA', 'TNPW060310K0BEEC'), ('TNPW060310K0BEEA', 'TNPW06031K00BEEA'), ('TNPW060310K0BEEA', 'TNPW080510K0BEEA'), ('TNPW060310K0BEEA', 'TNPW060310K0FEEA'), ('TNPW060310K0BEEA', 'TNPW060310K0BHEA'), ('MRS25000C1002FCT00', 'MRS25000C1002FRP00'), ('MRS25000C1002FCT00', 'MRS25000C1003FCT00'), ('MRS25000C1002FCT00', 'MRS16000C1002FCT00'), ('PTN1206E1002BBT1', 'PTN1206E1002BBT3'), ('PTN1206E1002BBT1', 'PTN1206E1003BBT1'), ('PTN1206E1002BBT1', 'PTN0805E1002BBT1'), ('PTN1206E1002BBT1', 'PTN1206E1002JBT1'), ('PTN1206E1002BBT1', 'PTN1206K1002BBT1'), ('ERA-3AEB1002V', 'ERA3AEB1002V'), ('ERA-3AEB1002V', 'ERA-3AEB1003V'), ('ERA-3AEB1002V', 'ERA-6AEB1002V'), ('ERA-3AEB1002V', 'ERA-3AED1002V'), ('ERA-3AEB1002V', 'ERA-3AKB1002V'), ('RG1608P-103-B-T5', 'RG1608P-103-B-T10'), ('RG1608P-103-B-T5', 'RG1608P-104-B-T5'), ('RG1608P-103-B-T5', 'RG2012P-103-B-T5'), ('RG1608P-103-B-T5', 'RG1608P-103-D-T5'), ('RG1608P-103-B-T5', 'RG1608R-103-B-T5'), ('RT0603BRD0710KL', 'RT0603BKD0710KL'), ('RT0603BRD0710KL', 'RT0603BRD0711KL'), ('RT0603BRD0710KL', 'RT0805BRD0710KL'), ('RT0603BRD0710KL', 'RT0603FRD0710KL'), ('RT0603BRD0710KL', 'RT0603BRE0710KL'), ('C1608X7R1H104K080AA', 'C1608X7R1H104K080AB'), ('C1608X7R1H104K080AA', 'C1608X7R1H105K080AA'), ('C1608X7R1H104K080AA', 'C2012X7R1H104K125AA'), ('C1608X7R1H104K080AA', 'C1608X7R1E104K080AA'), ('C1608X7R1H104K080AA', 'C1608X5R1H104K080AA'), ('C1608X7R1H104K080AA', 'C1608X7R1H104M080AA'), ('CL10B104KB8NNNC', 'CL10B104KB8NNNL'), ('CL10B104KB8NNNC', 'CL10B105KB8NNNC'), ('CL10B104KB8NNNC', 'CL21B104KB8NNNC'), ('CL10B104KB8NNNC', 'CL10B104KO8NNNC'), ('CL10B104KB8NNNC', 'CL10A104KB8NNNC'), ('CL10B104KB8NNNC', 'CL10B104MB8NNNC'), ('08055C104KAT2A', '08055C104KAT4A'), ('08055C104KAT2A', '08055C105KAT2A'), ('08055C104KAT2A', '06035C104KAT2A'), ('08055C104KAT2A', '08053C104KAT2A'), ('08055C104KAT2A', '08055D104KAT2A'), ('08055C104KAT2A', '08055C104MAT2A'), ('293D106X9016B2TE3', '293D106X9016B2WE3'), ('293D106X9016B2TE3', '293D226X9016B2TE3'), ('293D106X9016B2TE3', '293D106X9016C2TE3'), ('293D106X9016B2TE3', '293D106X9010B2TE3'), ('293D106X9016B2TE3', '293D106X0016B2TE3'), ('293D106X9016B2TE3', 'GRM188R61C106KA73D'), ('592D106X0010B2T15H', '592D106X0010B2W15H'), ('592D106X0010B2T15H', '592D107X0010B2T15H'), ('592D106X0010B2T15H', '592D106X0010D2T15H'), ('T491A106K016AT', 'T491A106K016AT7280'), ('T491A106K016AT', 'T491A226K016AT'), ('T491A106K016AT', 'T491B106K016AT'), ('T491A106K016AT', 'T491A106K010AT'), ('T491A106K016AT', 'T491A106M016AT'), ('UWT1V101MNL1GS', 'UWT1V101MNL1GB'), ('UWT1V101MNL1GS', 'UWT1V221MNL1GS'), ('UWT1V101MNL1GS', 'UWT1E101MNL1GS'), ('UWT1V101MNL1GS', 'UWT1V101MCL1GS'), ('EMVE250ARA470MF55G', 'EMVE250ATR470MF55G'), ('EMVE250ARA470MF55G', 'EMVE250ARA471MF55G'), ('EMVE250ARA470MF55G', 'EMVE100ARA470MF55G'), ('EMVE250ARA470MF55G', 'EMVE250ARA470MH80G'), ('25ZLH100MEFC5X11', '25ZLH220MEFC5X11'), ('25ZLH100MEFC5X11', '16ZLH100MEFC5X11'), ('25ZLH100MEFC5X11', '25ZLH100MEFC6.3X11')]
    S = ['RK73H2BTTD1003F', 'RK73H1JTTD1002F', 'RK73B2BTTD102J', 'RK73G1JTTD1003F', 'RN73H1ETTP1002B25', 'MCR03EZPFX1002', 'MCR01MZPJ103', 'MCR10EZPJ103', 'CR0603-FX-1002ELF', 'CR0402-JW-103GLF', 'CRM2512-FX-R100ELF', 'CRA2512-FZ-R020ELF', 'RMCF0603FT10K0', 'RMCF0805JT10K0', 'RMCF0603JT4K70', 'WR06X1002FTL', 'WR04X103JTL', 'RMC10-103JT', 'TNPW12061K32DEEA', 'TNPW060310K0BEEA', 'MRS16000C5119FCT00', 'MRS25000C1002FCT00', 'PTN1206E1002BBT1', 'ERA3AEB102V', 'ERA3AEB1051V', 'ERA-2AEB103X', 'RG1608P-103-B-T5', 'RG2012P-1002-B-T5', 'RT0603BRD0710KL', 'C1608X7R1H104K080AA', 'C3216X7R1H105KT', 'C2012C0G1E103J', 'CL10A106MP8NNNC', 'CL05B104KO5NNNC', 'CL21B104KBCNNNC', '08055A101JAT2A', '06035C104KAT2A', '12063C106KAT2A', '0402YC104KAT2A', '293D107X9010D2WE3', '592D106X0010B2T15H', 'T491X157K020AT', 'T491A106K016AT', 'UCD1C101MCL1GS', 'UHE1A102MPD', 'EMVE250ARA470MF55G', 'EKMQ101ELL101MJ16S', '25ZLH100MEFC5X11']
    cross_r = ["CRCW060310K0FKEA", "RC0603FR-0710KL", "ERJ-3EKF1002V"]
    cross_c = ["GRM188R71H104KA93D", "C0603C104K5RACTU"]
    for s in S:
        for o in (cross_r if (s[:2] in ("RK", "RN", "MC", "CR", "RM", "WR", "TN", "MR", "PT", "ER", "RG", "RT")) else cross_c):
            P.append((s, o)); P.append((o, s))
    for u in ["CRGP0603F10K", "AC0603FR-0710KL", "CC0603KRX7R9BB104", "CGA3E2X7R1H104K080AA", "TAJB106K016RNJ", "RMC1/16K103JTP"]:
        for d in (cross_r if u[:2] in ("CR", "AC", "RM") else cross_c):
            P.append((u, d)); P.append((d, u))
    return P

n_before_passive = len(pairs)
for a, b in passive_vendor_pairs():
    add(a, b)
n_passive = len(pairs) - n_before_passive
def led_pairs():
    """LED pairs (LEDPartNumberDecoder, S17): every table part against the next one, colour and package
    mismatches, viewing angle, the intensity bins in both directions, the packaging codes of the cited documents,
    unknown against known, unknown against unknown. Part numbers are not in corpus-mpns.txt (pair rows only)."""
    P = []
    kb = ["APT1608CGCK", "APT1608QBC/D", "APT1608SECK", "APT1608SGC", "APT2012QBC/D", "APT2012SECK", "APT2012SGC",
          "APT2012SURCK", "APT2012SYCK", "APT2012YC", "APT3216SGC", "APTD3216CGCK", "APTD3216SURCK", "APTD3216ZGCK",
          "WP710A10ID", "WP710A10SGD", "WP7113EC", "WP7113ID", "WP7113QBC/D", "WP7113SEC/J3", "WP7113SRD/D", "WP7113YD"]
    hsm = ["HSMG-C110", "HSMG-C120", "HSMG-C150", "HSMG-C170", "HSMG-C177", "HSMG-C190", "HSMG-C191", "HSMG-C197",
           "HSMG-C265", "HSMS-C110", "HSMS-C150", "HSMS-C190", "HSMD-C110", "HSMD-C190", "HSMY-C110", "HSMY-C190",
           "HSMH-C110", "HSMH-C150", "HSMH-C190", "HSMH-C265"]
    vlm = ["VLMS1300-GS08", "VLMO1300-GS08", "VLMY1300-GS08", "VLMY1301-GS08", "VLMG1300-GS08", "VLMTG1300-GS08",
           "VLMB1300-GS08", "VLMB1310-GS08"]
    hl = ["HLMP-4700", "HLMP-4700-C0000", "HLMP-4700-C0001", "HLMP-4700-C0002", "HLMP-4700-C00A1", "HLMP-4700-D0000",
          "HLMP-4700-CD000", "HLMP-4700-CD0FH", "HLMP-4700-CB000", "HLMP-4700-A0000", "HLMP-4719", "HLMP-4719-A0000",
          "HLMP-4719-A0002", "HLMP-4719-B0000", "HLMP-4740", "HLMP-4740-A0001", "HLMP-4740-C0000", "HLMP-1700",
          "HLMP-1700-B0000", "HLMP-1700-B00BH", "HLMP-1700-B0001", "HLMP-1719-A0000", "HLMP-1790-A0000",
          "HLMP-1790-A0002", "HLMP-1790-AB0FH"]
    c5 = ["C503B-RAS-CY0B0AA1", "C503B-RAS-CY0B0AA2", "C503B-RAS-CY0Z0AA1", "C503B-RAN-CY0B0AA1", "C503B-RBS-CW0Z0AA1",
          "C503B-RCS-CX0Y0AA2", "C503B-AAS-CY0B0251", "C503B-AAS-CY0B0252", "C503B-ACN-CX0Y0341", "C503B-ACN-CX0Y0342",
          "C503B-ABS-CW0X0341", "C503B-RAS-CY0B0AA3", "C503B-RAS-CZ0Z0AA1"]
    rest = ["LG M676-N2Q1-24", "LP M676-L1M2-25", "LSY T676-P2R1-1-0+Q2S1-35", "TLCR5800", "TLCR5800-AS21",
            "TLCY5800", "SML-D12Y3W", "SML-D12Y3WT86", "SML-D12FW", "SML-D12FWT86", "SML-D12Y1WT86",
            "19-217/BHC-ZL1M2RY/3T", "19-217/G7C-AL1M2B/3T", "LTST-C190KRKT", "LTST-C190KGKT", "LTST-C150CKT",
            "LTST-C170KRKT", "TLHR5400", "TLHR5401", "WP7113MGC", "APTL3216SGC"]
    for grp in (kb, hsm, vlm, hl, c5):
        for i, x in enumerate(grp):
            P.append((x, grp[(i + 1) % len(grp)]))
            P.append((grp[(i + 1) % len(grp)], x))
            P.append((x, grp[(i + 3) % len(grp)]))
    for i, x in enumerate(rest):
        P.append((x, rest[(i + 1) % len(rest)]))
        P.append((x, rest[(i + 4) % len(rest)]))
    P += [("WP7113ID", "WP7113EC"), ("WP7113EC", "WP7113ID"), ("WP7113SRD/D", "WP7113SEC/J3"),
          ("VLMY1300-GS08", "VLMY1301-GS08"), ("VLMY1301-GS08", "VLMY1300-GS08"),
          ("HLMP-4700-C00", "HLMP-4700-D00"), ("HLMP-4700-D00", "HLMP-4700-C00"),
          ("HLMP-4700-C00", "HLMP-4700-CD0"), ("HLMP-4700-CD0", "HLMP-4700-C00"),
          ("C503B-RAS-CY0B0AA", "C503B-RAS-CY0Z0AA"), ("C503B-RAS-CY0Z0AA", "C503B-RAS-CY0B0AA"),
          ("VLMS1300-GS08", "HSMS-C190"), ("HSMS-C190", "VLMS1300-GS08"), ("APT2012SGC", "HSMG-C170"),
          ("HSMG-C170", "APT2012SGC"), ("VLMB1300-GS08", "APT1608QBC/D"), ("HLMP-4700-C0000", "WP7113ID"),
          ("WP7113ID", "HLMP-4700-C0000"), ("LG M676-N2Q1-24", "APT1608SGC"), ("1N4148", "WP7113ID"),
          ("WP7113ID", "RC0603FR-07562RL"), ("LTST-C190KRKT", "LM358")]
    return P

n_before_led = len(pairs)
for a, b in led_pairs():
    add(a, b)
n_led = len(pairs) - n_before_led

def sensor_pairs():
    """Sensor pairs (SensorPartNumberDecoder, S18): every table part against its neighbours, grades in both
    directions, packages, reel and lead-free codes, measured quantity and interface mismatches, unknown against known.
    Part numbers are not in corpus-mpns.txt (pair rows only)."""
    P = []
    lm35 = ["LM35H", "LM35AH", "LM35CH", "LM35CAH", "LM35DH", "LM35CAZ", "LM35CZ", "LM35DZ", "LM35DT", "LM35DMX",
            "LM35CAZ/NOPB", "LM35CZ/NOPB", "LM35DZ/NOPB", "LM35DZ/LFT1", "LM35DZ/LFT4", "LM35CH/NOPB", "LM35AH/NOPB",
            "LM35DMX/NOPB", "LM35DT/NOPB"]
    ds = ["DS18B20", "DS18B20+", "DS18B20/T&R", "DS18B20+T&R", "DS18B20-SL/T&R", "DS18B20-SL+T&R", "DS18B20U",
          "DS18B20U+", "DS18B20U/T&R", "DS18B20U+T&R", "DS18B20Z", "DS18B20Z+", "DS18B20Z/T&R", "DS18B20Z+T&R"]
    tmp = ["TMP117AIDRVR", "TMP117AIDRVRG4", "TMP117AIYBGR", "TMP117AIYBGT", "TMP117MAIDRVR", "TMP117MAIYBGR",
           "TMP117NAIDRVR", "TMP117NAIYBGR", "TMP117NAIYBGT", "TMP117MAIYBGT"]
    lm75 = ["LM75BIM-3/NOPB", "LM75BIM-5/NOPB", "LM75BIMM-3", "LM75BIMM-3/NOPB", "LM75BIMM-5/NOPB",
            "LM75BIMMX-3/NOPB", "LM75BIMMX-5/NOPB", "LM75BIMX-3", "LM75BIMX-3/NOPB", "LM75BIMX-5", "LM75BIMX-5/NOPB"]
    sht = ["SHT30-DIS-B", "SHT31-DIS-B", "SHT35-DIS-B", "SHT30-DIS-B2.5kS", "SHT30-DIS-B10kS", "SHT31-DIS-B2.5kS",
           "SHT31-DIS-B10kS", "SHT35-DIS-B2.5kS", "SHT35-DIS-B10kS"]
    tmp36 = ["TMP36FS", "TMP36FS-REEL", "TMP36FSZ", "TMP36FSZ-REEL", "TMP36GRT-REEL7", "TMP36GRTZ-REEL7", "TMP36GS",
             "TMP36GS-REEL", "TMP36GS-REEL7", "TMP36GSZ", "TMP36GSZ-REEL", "TMP36GSZ-REEL7", "TMP36GT9", "TMP36GT9Z",
             "TMP35GT9", "TMP37GT9", "TMP36FT9", "TMP36"]
    mpu = ["MPU-6050", "MPU-6000", "MPU6050", "MPU-6050C", "MPU-9250", "ICM-20600"]
    rest = ["BME280", "BMP280", "BMP180", "ADXL345BCCZ", "ADXL345BCCZ-RL", "ADXL345BCCZ-RL7", "LIS3DHTR", "LIS3DH",
            "ACS712ELCTR-05B-T", "ACS712ELCTR-20A-T", "ACS712ELCTR-30A-T", "TMP36GRTZ", "MPU6050", "TMP36GS", "MPU-6050", "ADXL335",
            "BME680", "SHT40-AD1B", "LM35DZ", "TMP117AIDRVR", "DS18B20", "SHT31-DIS-B", "LM75BIM-3/NOPB", "LM358"]
    for grp in (lm35, ds, tmp, lm75, sht, tmp36, mpu):
        for i, x in enumerate(grp):
            P.append((x, grp[(i + 1) % len(grp)]))
            P.append((grp[(i + 1) % len(grp)], x))
            P.append((x, grp[(i + 3) % len(grp)]))
    for i, x in enumerate(rest):
        P.append((x, rest[(i + 1) % len(rest)]))
        P.append((x, rest[(i + 5) % len(rest)]))
        P.append((x, rest[(i + 11) % len(rest)]))
    P += [("BME280", "BMP280"), ("BMP280", "BME280"), ("LM35DZ", "LM35CZ"), ("LM35CZ", "LM35DZ"),
          ("TMP117AIDRVR", "TMP117MAIDRVR"), ("TMP117MAIDRVR", "TMP117AIDRVR"), ("SHT30-DIS-B", "SHT35-DIS-B"),
          ("SHT35-DIS-B", "SHT30-DIS-B"), ("ACS712ELCTR-05B-T", "ACS712ELCTR-30A-T"),
          ("ACS712ELCTR-30A-T", "ACS712ELCTR-05B-T")]
    return P


n_before_sensor = len(pairs)
for a, b in sensor_pairs():
    add(a, b)
n_sensor = len(pairs) - n_before_sensor


def connector_pairs():
    """Connector pairs (ConnectorPartNumberDecoder, S19): TE Buchanan and AMP CT, Samtec TSW and SSW, JST XH, PH, SH, GH
    and ZH, Harwin M20-999, every table part against its neighbours, pin count, pitch, row, gender and form mismatches,
    unknown (Molex, Wuerth) against known. Part numbers are not in corpus-mpns.txt (pair rows only)."""
    P = []
    te = ["282836-2", "282836-3", "282836-4", "282836-8", "1-282836-0", "282837-2", "282837-4", "1-282837-0", "282838-2",
          "282838-4", "282842-2", "282842-4", "284392-2", "284392-3", "1-284392-0", "1-284392-2", "292161-2",
          "292161-4", "1-292161-0", "1-292161-4"]
    sam = ["TSW-102-07-L-S", "TSW-105-07-L-S", "TSW-105-07-L-D", "TSW-105-07-F-S", "TSW-105-07-T-S", "TSW-105-07-GF-S",
           "TSW-105-08-L-S", "TSW-105-07-L-S-RA", "TSW-105-07-L-Q", "TSW-205-07-L-S", "TSW-110-07-L-S",
           "TSW-110-07-L-D", "TSW-120-07-L-T", "SSW-105-01-L-S", "SSW-105-01-G-S", "SSW-105-01-L-D", "SSW-110-01-L-S",
           "SSW-105-01-L-S-RA", "SSW-105-02-L-S"]
    jst = ["B2B-XH-A", "B3B-XH-A", "B4B-XH-A", "B5B-XH-A", "B6B-XH-A", "S4B-XH-A", "S4B-XH-A-1", "XHP-2", "XHP-4",
           "XHP-6", "PHR-2", "PHR-4", "PHR-5", "B4B-PH-K-S", "B5B-PH-K-S", "S4B-PH-K-S", "B4B-PH-SM4-TB", "S4B-PH-SM4-TB",
           "SHR-04V-S", "SHR-04V-S-B", "SHR-05V-S-B", "BM04B-SRSS-TB", "SM04B-SRSS-TB", "GHR-04V-S", "BM04B-GHS-TBT",
           "SM04B-GHS-TB", "SM05B-GHS-TB", "ZHR-4", "B4B-ZR", "B4B-ZR-3.4", "S4B-ZR", "S4B-ZR-SM4A-TF"]
    hw = ["M20-9990245", "M20-9990345", "M20-9990346", "M20-9990445", "M20-9990845", "M20-9991046", "M20-9992545"]
    rest = ["43045-0400", "43045-0600", "22-01-2047", "61300411121", "61300421121", "1-292161-0", "1-284392-0",
            "TSW-105-07-L-S", "B4B-XH-A", "M20-9990345", "LM358", "PHR-4", "SM04B-SRSS-TB", "282836-2"]
    for grp in (te, sam, jst, hw):
        for i, x in enumerate(grp):
            P.append((x, grp[(i + 1) % len(grp)]))
            P.append((grp[(i + 1) % len(grp)], x))
            P.append((x, grp[(i + 3) % len(grp)]))
    for i, x in enumerate(rest):
        P.append((x, rest[(i + 1) % len(rest)]))
        P.append((x, rest[(i + 5) % len(rest)]))
    P += [("1-292161-0", "1-284392-0"), ("1-284392-0", "1-292161-0"), ("TSW-105-07-L-S", "SSW-105-01-L-S"),
          ("SSW-105-01-L-S", "TSW-105-07-L-S"), ("B4B-XH-A", "B4B-PH-K-S"), ("B4B-PH-K-S", "B4B-XH-A"),
          ("TSW-105-07-L-S", "TSW-105-07-F-S"), ("TSW-105-07-F-S", "TSW-105-07-L-S")]
    return P


n_before_connector = len(pairs)
for a, b in connector_pairs():
    add(a, b)
n_connector = len(pairs) - n_before_connector

# ---------------------------------------------------------------------------------------------------------------
# Regulator families added to VoltageRegulatorPartNumberDecoder from fetched ordering documents (TI TLV758P,
# TLV755P, TPS731, TLV733P, TLV700, TLV62569; Diodes AP2127; onsemi NCP115). Appended last; the part numbers are
# not merged into corpus-mpns.txt, so no earlier pair moves. Documents: see VoltageRegulatorPartNumberDecoder.
# ---------------------------------------------------------------------------------------------------------------
VREG2_GROUPS = [
    "TLV75801PDBVR TLV75801PDBVT TLV75801PDBVJ TLV75801PDRVR TLV75801PDRVRG4",
    "TLV75533PDBVR TLV75533PDBVT TLV75533PDQNR TLV75533PDQNRM3 TLV75533PDRVR TLV75533PDYDR TLV75518PDBVR TLV755185PDQNR TLV755075PDQNR TLV75510PDBVRG4",
    "TPS73101DBVR TPS73101DBVT TPS731125DBVR TPS73115DBVR TPS73118DBVR1G4 TPS73133DBVR TPS73133DBVRM3 TPS73150DBVR",
    "TLV73333PDBVR TLV73333PDBVT TLV73312PDQNR TLV73312PDQNR3 TLV733285PDBVR TLV73328PDBVR TLV73330PDBVR",
    "TLV70033DCKR TLV70033DCKT TLV70033DSER TLV70018DCKR TLV70036DSET",
    "TLV62569DBVR TLV62569DBVT TLV62569DRLR TLV62569PDRLR",
    "AP2127K-3.3TRG1 AP2127K-3.3 AP2127K-1.8TRG1 AP2127K-ADJTRG1 AP2127N-1.2TRG1 AP2127N3-1.2TRG1 AP2127R-3.3TRG1 AP2127K-4.75TRG1",
    "NCP115AMX330TCG NCP115AMX330TBG NCP115CMX330TCG NCP115ASN330T2G NCP115AMX120TCG NCP115CMX105TCG",
]
# names no table prints (unknown), and the families already decoded, for cross-family and unknown pairs
VREG2_OTHERS = "TLV75533PDCKR TPS73233DBVR TLV73312PQDRVRQ1 TLV70033DBVR TLV62569PDBVR AP2127N3-3.3TRG1 NCP115AMX330 AP2112K-3.3TRG1 LM1117MPX-3.3/NOPB AMS1117-3.3 LM2596S-ADJ/NOPB".split()

def vreg2_pairs():
    """Every part against the next two of its group, the first of each group against the first of the next (cross
    family, both directions), and the unknown and earlier-decoded parts against the first of every group."""
    P = []
    groups = [g.split() for g in VREG2_GROUPS]
    for g in groups:
        for i, x in enumerate(g):
            P.append((x, g[(i + 1) % len(g)]))
            P.append((x, g[(i + 2) % len(g)]))
    for i, g in enumerate(groups):
        h = groups[(i + 1) % len(groups)]
        P.append((g[0], h[0]))
        P.append((h[0], g[0]))
    for o in VREG2_OTHERS:
        for g in groups:
            P.append((g[0], o))
    return P


n_before_vreg2 = len(pairs)
for a, b in vreg2_pairs():
    add(a, b)
n_vreg2 = len(pairs) - n_before_vreg2

out = []
out.append("# corpus-pairs.txt: part number pairs for the golden master (tab separated: A<TAB>B).")
out.append("# Generated by make-pairs.py from corpus-mpns.txt (sorted, C locale), no randomness:")
out.append("#   %d hostile pairs (independent review probe PC.java and survey notes A-similarity-calculators.md)" % n_hostile)
out.append("#   %d decoder pairs (resistor and capacitor values from ResistorValueExtractor and CapacitorPartNumberDecoder: same value across vendors and notations, one decade apart, adjacent EIA values, other sizes, voltage in both directions, other dielectric, every table code, decoded vs undecoded, undecoded vs undecoded)" % n_decoder)
out.append("#   %d MOSFET pairs (MosfetPartNumberDecoder: every order code against its device, every device against every other, unknown against known, unknown against unknown, other component types)" % n_mosfet)
out.append("#   %d diode pairs (DiodePartNumberDecoder: neighbours inside every table, the same voltage across families, zener voltages across series, ordering suffixes, decoded vs undecoded, undecoded vs undecoded)" % n_diode)
out.append("#   %d memory decoder pairs (MemoryPartNumberDecoder: every device, package, voltage and option code of its tables; supply range in both directions, neighbouring capacities, address pins, page size, factory option, cross-vendor, decoded vs undecoded, undecoded vs undecoded)" % n_memory)
out.append("#   %d same-family neighbours (every 3rd adjacent sorted pair sharing the first 4 characters)" % fam)
out.append("#   %d skip-one neighbours (every 4th pair i, i+2 sharing the first 3 characters)" % skip)
out.append("#   %d cross-type pairs (stride (k*37)%%N and (k*7919+13)%%N, first characters differ)" % cross)
out.append("#   %d transistor pairs (TransistorPartNumberDecoder: every type of the table against the next one, NPN against PNP, lower and higher ratings, ordering suffixes, gain groups, undecoded types; appended last, part numbers not in corpus-mpns.txt)" % n_transistor)
out.append("#   %d voltage regulator pairs (VoltageRegulatorPartNumberDecoder: every table part against the next one, voltage, polarity, fixed against adjustable, package, grade, linear against switching, same spec across vendors, ordering suffixes, unknown against known, unknown against unknown; appended after the transistor pairs, part numbers not in corpus-mpns.txt)" % n_vreg)
out.append("#   %d op-amp pairs (OpAmpPartNumberDecoder: TI lm358, lm324, tl072, tl081, ne5532, ne5534, lmv321 and op07 orderables, onsemi LM358 ordering table, Microchip MCP6001/2/4; channel count, input stage, supply range, temperature grade, package, tube against reel, E4 and G4 variants, undecoded parts; appended after the transistor pairs, part numbers not in corpus-mpns.txt)" % n_opamp)
out.append("#   %d tolerance pairs (tolerance letters of the Vishay CRCW, Yageo RC, Panasonic ERJ, Murata GRM and KEMET C tables: every listed letter against every other, unlisted letters, bare value against part number, cross vendor; appended last, part numbers not in corpus-mpns.txt)" % n_tolerance)
out.append("#   %d passive vendor pairs (the vendors added to ResistorValueExtractor and CapacitorPartNumberDecoder from fetched numbering documents: value, tolerance, size, voltage, dielectric and TCR differences, packaging-only pairs, against vendors already read, unreadable forms; appended last, part numbers not in corpus-mpns.txt)" % n_passive)
out.append("#   %d LED pairs (LEDPartNumberDecoder: every table part against its neighbours in Kingbright, Broadcom HSM and HLMP, Vishay VLM and Cree C503B, colour and package mismatches, viewing angle, intensity bins in both directions, packaging codes of the cited documents, unknown against known, unknown against unknown; appended last, part numbers not in corpus-mpns.txt)" % n_led)
out.append("#   %d sensor pairs (SensorPartNumberDecoder: LM35, DS18B20, TMP117, LM75B, SHT3x-DIS tables against their neighbours, grades in both directions, packages, reel and lead-free codes, measured quantity and interface mismatches, undecoded parts; appended last, part numbers not in corpus-mpns.txt)" % n_sensor)
out.append("#   %d connector pairs (ConnectorPartNumberDecoder: TE Buchanan and AMP CT, Samtec TSW and SSW, JST XH PH SH GH ZH, Harwin M20-999 against their neighbours, pin count, pitch, row, gender and form mismatches, undecoded Molex and Wuerth parts; appended last, part numbers not in corpus-mpns.txt)" % n_connector)
out.append("#   %d regulator family pairs (TI TLV758P, TLV755P, TPS731, TLV733P, TLV700, TLV62569, Diodes AP2127, onsemi NCP115 added to VoltageRegulatorPartNumberDecoder: neighbours inside each table, quantity and named suffixes, voltage and package, family against family, names no table prints, against families decoded before; appended last, part numbers not in corpus-mpns.txt)" % n_vreg2)
out.append("# Lines starting with # are ignored. Do not edit by hand: change make-pairs.py and regenerate.")
for a, b in pairs:
    out.append(a + "\t" + b)
sys.stdout.write("\n".join(out) + "\n")
