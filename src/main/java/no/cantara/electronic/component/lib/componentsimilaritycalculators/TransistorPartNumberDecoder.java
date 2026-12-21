package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Reads what a bipolar transistor part number says, from the manufacturer documents cited next to each table.
 *
 * <p>Two things are read, and nothing else:</p>
 * <ul>
 *   <li>{@link #decode(String)}: the type and its absolute maximum ratings, for the types whose datasheet is in the
 *       table below. A part number decodes only when it is a type of the table followed by a gain group and an
 *       ordering suffix that the same datasheet lists. Anything else (an unknown suffix, another package variant,
 *       a type without a datasheet here) is empty.</li>
 *   <li>{@link #polarity(String)}: NPN or PNP. For the types of the table it is the datasheet value. For JIS
 *       numbers (2SA, 2SB, 2SC, 2SD) the letter gives it. No other numbering scheme encodes polarity: a JEDEC
 *       number (2N...) is a registration number, and the Pro Electron letters (BC, BD) give material and
 *       application only, so for those the polarity is known only through a datasheet.</li>
 * </ul>
 *
 * <p>Ratings are VCEO in volts and continuous collector current in milliamperes, as magnitudes (the PNP datasheets
 * print them negative). The package is the name the cited datasheet uses.</p>
 */
final class TransistorPartNumberDecoder {

    enum Polarity { NPN, PNP }

    /**
     * What a decoded part number says.
     *
     * @param type         the type as the datasheet names it, without gain group and ordering suffix
     * @param vceoVolts    collector-emitter voltage rating, magnitude
     * @param icMilliamps  continuous collector current rating, magnitude
     * @param packageName  empty when the cited datasheets do not agree on one package for the bare type
     * @param gainClass    identifies the documented hFE range: the type itself when the datasheet has one range,
     *                     else the datasheet's group scheme and the group (or "any" when no group is ordered)
     */
    record Decoded(String type, Polarity polarity, int vceoVolts, int icMilliamps, Optional<String> packageName,
                   String gainClass, Optional<String> pinout, boolean lowNoise) {
    }

    /**
     * Lead order (pin 1, 2, 3) per type, from the cited datasheets; E emitter, B base, C collector. A type missing
     * here has no pinout in its cited documents (PN2222A, PN2907: the figure does not label the pins in text) and
     * decodes with an empty pinout.
     * <ul>
     *   <li>EBC: onsemi 2N3903/2N3904 (https://www.onsemi.com/pdf/datasheet/2n3903-d.pdf, STYLE 1: PIN 1 EMITTER,
     *       2 BASE, 3 COLLECTOR), 2N3906 (2n3906-d.pdf), 2N4401 (2n4401-d.pdf), 2N4403 (2n4403-d.pdf), MPS2222 and
     *       MPS2222A (mps2222-d.pdf), MPSA05/06/55/56 (mpsa05-d.pdf), MPSA42/43 (mpsa42-d.pdf), all STYLE 1; 2N5550
     *       (2n5550-d.pdf) and 2N5401 (2n5401-d.pdf): "1. Emitter 2. Base 3. Collector".</li>
     *   <li>ECB: onsemi MPSA92/93 (https://www.onsemi.com/pdf/datasheet/mpsa92-d.pdf, STYLE 14: PIN 1 EMITTER,
     *       2 COLLECTOR, 3 BASE).</li>
     *   <li>CBE: onsemi BC546..BC550 (https://www.onsemi.com/pdf/datasheet/bc550-d.pdf, "1. Collector 2. Base
     *       3. Emitter"), BC556..BC558 (bc556b-d.pdf, STYLE 17: PIN 1 COLLECTOR, 2 BASE, 3 EMITTER), BC327/BC328
     *       (https://www.onsemi.com/pdf/datasheet/bc327-d.pdf, "1. Collector 2. Base 3. Emitter"); Diotec BC337/BC338
     *       and BC327/BC328 (https://diotec.com/request/datasheet/bc337.pdf, figure: B (2), C (1), E (3)).</li>
     * </ul>
     */
    private static final Map<String, String> PINOUTS = new LinkedHashMap<>();

    /**
     * Types with the low noise figure: onsemi BC549 and BC550 ("Low-Noise: BC549, BC550",
     * https://www.onsemi.com/pdf/datasheet/bc550-d.pdf), BC849 and BC850 (NF max 4.0 dB against 10 dB for the others,
     * https://www.onsemi.com/pdf/datasheet/bc846alt1-d.pdf) and the BC859 series (NF max 4.0 dB against 10 dB,
     * https://www.onsemi.com/pdf/datasheet/bc856alt1-d.pdf).
     */
    private static final Set<String> LOW_NOISE = Set.of("BC549", "BC550", "BC849", "BC850", "BC859");

    private record Type(String name, Polarity polarity, int vceoVolts, int icMilliamps, String packageName,
                        String gainScheme, List<String> gainGroups, Set<String> orderingSuffixes) {
    }

    private static final Map<String, Type> TYPES = new LinkedHashMap<>();
    private static final List<Type> LONGEST_FIRST = new ArrayList<>();

    private static final List<String> NO_GROUPS = List.of();
    /** hFE classification A, B, C of the BC546...BC550 / BC556...BC558 / BC846...BC850 / BC856...BC859 datasheets. */
    private static final List<String> ABC = List.of("A", "B", "C");
    /** hFE groups -16, -25, -40 (onsemi writes them without the dash in the ordering codes of BC327). */
    private static final List<String> G16_25_40 = List.of("16", "25", "40");
    /** hFE groups -10 and -16 of BD135...BD140. */
    private static final List<String> G10_16 = List.of("10", "16");

    private static void add(String name, Polarity polarity, int vceo, int icMilliamps, String packageName,
                            String gainScheme, List<String> gainGroups, String... orderingSuffixes) {
        TYPES.put(name, new Type(name, polarity, vceo, icMilliamps, packageName, gainScheme, gainGroups,
                Set.of(orderingSuffixes)));
    }

    static {
        // --- JEDEC 2N numbers, TO-92 ---------------------------------------------------------------------------
        // onsemi 2N3903, 2N3904: NPN, VCEO 40 V, IC 200 mA, TO-92; ordering table (G, RL1G, RLRA, RLRM, RLRP, ZL1)
        //   https://www.onsemi.com/pdf/datasheet/2n3903-d.pdf
        // onsemi 2N3904 / MMBT3904 / PZT3904 ordering table: 2N3904BU, TA, TAR, TF, TFR (TO-92 3L)
        //   https://www.onsemi.com/pdf/datasheet/pzt3904-d.pdf
        // MCC 2N3904 (TO-92) ordering information: "Part Number-AP" ammo, "Part Number-BP" bulk
        //   https://www.mccsemi.com/pdf/Products/2N3904(TO-92).pdf
        add("2N3903", Polarity.NPN, 40, 200, "TO-92", null, NO_GROUPS, "", "RLRM");
        add("2N3904", Polarity.NPN, 40, 200, "TO-92", null, NO_GROUPS,
                "", "G", "RL1G", "RLRA", "RLRAG", "RLRM", "RLRMG", "RLRP", "RLRPG", "ZL1", "ZL1G",
                "BU", "TA", "TAR", "TF", "TFR", "-AP", "-BP");
        // onsemi 2N3906: PNP, VCEO 40 V, IC 200 mA, TO-92
        //   https://www.onsemi.com/pdf/datasheet/2n3906-d.pdf
        //   https://www.onsemi.com/pdf/datasheet/pzt3906-d.pdf (2N3906BU, TA, TAR, TF, TFR)
        add("2N3906", Polarity.PNP, 40, 200, "TO-92", null, NO_GROUPS,
                "", "G", "RL1", "RL1G", "RLRA", "RLRAG", "RLRM", "RLRMG", "RLRP", "RLRPG",
                "BU", "TA", "TAR", "TF", "TFR");
        // onsemi 2N4401: NPN, VCEO 40 V, IC 600 mA, TO-92
        //   https://www.onsemi.com/pdf/datasheet/2n4401-d.pdf
        add("2N4401", Polarity.NPN, 40, 600, "TO-92", null, NO_GROUPS,
                "", "G", "RLRA", "RLRAG", "RLRMG", "RLRP", "RLRPG");
        // onsemi 2N4403: PNP, VCEO 40 V, IC 600 mA, TO-92
        //   https://www.onsemi.com/pdf/datasheet/2n4403-d.pdf
        add("2N4403", Polarity.PNP, 40, 600, "TO-92", null, NO_GROUPS,
                "", "G", "RLRA", "RLRAG", "RLRM", "RLRMG", "RLRPG");
        // onsemi 2N5550: NPN, VCEO 140 V, IC 600 mA, TO-92
        //   https://www.onsemi.com/pdf/datasheet/2n5550-d.pdf
        add("2N5550", Polarity.NPN, 140, 600, "TO-92", null, NO_GROUPS, "", "BU", "TA", "TAR", "TF", "TFR");
        // onsemi 2N5401: PNP, VCEO 150 V, IC 600 mA, TO-92; ordering codes 2N5401YBU, 2N5401YTA
        //   https://www.onsemi.com/pdf/datasheet/2n5401-d.pdf
        add("2N5401", Polarity.PNP, 150, 600, "TO-92", null, NO_GROUPS, "", "YBU", "YTA");
        // 2N2222A: NPN, VCEO 40 V, IC 600 mA. ST ships it in TO-18 (metal can), Diotec in TO-92 (plastic): the
        // bare type number does not say which package, so the package is not decoded.
        //   https://www.st.com/resource/en/datasheet/2n2222a.pdf
        //   https://diotec.com/request/datasheet/2n2222a.pdf
        add("2N2222A", Polarity.NPN, 40, 600, null, null, NO_GROUPS, "");
        // ST 2N2907A: PNP, VCEO 60 V, IC 600 mA, TO-18 (the only cited datasheet for this type)
        //   https://www.st.com/resource/en/datasheet/2n2907a.pdf
        add("2N2907A", Polarity.PNP, 60, 600, "TO-18", null, NO_GROUPS, "");
        // PN2222A (onsemi): NPN, VCEO 40 V, IC 1.0 A, TO-92; PN2222ABU, TA, TF, TFR
        //   https://www.onsemi.com/pdf/datasheet/pn2222a-d.pdf
        add("PN2222A", Polarity.NPN, 40, 1000, "TO-92", null, NO_GROUPS, "", "BU", "TA", "TF", "TFR");
        // PN2907 (onsemi): PNP, VCEO 40 V, IC 800 mA, TO-92; PN2907BU
        //   https://www.onsemi.com/pdf/datasheet/pn2907-d.pdf
        add("PN2907", Polarity.PNP, 40, 800, "TO-92", null, NO_GROUPS, "", "BU");
        // MPS2222 (VCEO 30 V) and MPS2222A (VCEO 40 V), onsemi: NPN, IC 600 mA, TO-92
        //   https://www.onsemi.com/pdf/datasheet/mps2222-d.pdf
        add("MPS2222", Polarity.NPN, 30, 600, "TO-92", null, NO_GROUPS, "", "G", "RLRP", "RLRPG");
        add("MPS2222A", Polarity.NPN, 40, 600, "TO-92", null, NO_GROUPS,
                "", "G", "RLG", "RLRA", "RLRAG", "RLRMG", "RLRPG");

        // --- MPSA types, TO-92 ---------------------------------------------------------------------------------
        // The two types of a pair share one hFE table in their datasheet (MPSA05/06: 100 min at 10 and 100 mA;
        // MPSA42/43: 25, 40, 40 min; MPSA92/93 "All Types": 25, 40 min), so a pair is one gain scheme.
        // onsemi MPSA05 (60 V), MPSA06 (80 V) NPN and MPSA55 (60 V), MPSA56 (80 V) PNP: IC 500 mA, TO-92
        //   https://www.onsemi.com/pdf/datasheet/mpsa05-d.pdf
        String[] mpsa05 = {"", "G", "RL1G", "RLG", "RLRA", "RLRAG", "RLRM", "RLRMG", "RLRP", "RLRPG", "ZL1", "ZL1G"};
        add("MPSA05", Polarity.NPN, 60, 500, "TO-92", "MPSA05-06", NO_GROUPS, mpsa05);
        add("MPSA06", Polarity.NPN, 80, 500, "TO-92", "MPSA05-06", NO_GROUPS, mpsa05);
        add("MPSA55", Polarity.PNP, 60, 500, "TO-92", "MPSA55-56", NO_GROUPS, mpsa05);
        add("MPSA56", Polarity.PNP, 80, 500, "TO-92", "MPSA55-56", NO_GROUPS, mpsa05);
        // onsemi MPSA42 (300 V), MPSA43 (200 V): NPN, IC 500 mA, TO-92
        //   https://www.onsemi.com/pdf/datasheet/mpsa42-d.pdf
        String[] mpsa42 = {"", "G", "RL1G", "RLRAG", "RLRMG", "RLRPG", "ZL1G"};
        add("MPSA42", Polarity.NPN, 300, 500, "TO-92", "MPSA42-43", NO_GROUPS, mpsa42);
        add("MPSA43", Polarity.NPN, 200, 500, "TO-92", "MPSA42-43", NO_GROUPS, mpsa42);
        // onsemi MPSA92 (300 V), MPSA93 (200 V): PNP, IC 500 mA, TO-92
        //   https://www.onsemi.com/pdf/datasheet/mpsa92-d.pdf
        String[] mpsa92 = {"", "G", "RL1G", "RLRA", "RLRAG", "RLRMG", "RLRPG", "ZL1G"};
        add("MPSA92", Polarity.PNP, 300, 500, "TO-92", "MPSA92-93", NO_GROUPS, mpsa92);
        add("MPSA93", Polarity.PNP, 200, 500, "TO-92", "MPSA92-93", NO_GROUPS, mpsa92);

        // --- Pro Electron BC types, TO-92 ----------------------------------------------------------------------
        // onsemi BC546 (65 V), BC547 (45 V), BC548 (30 V): NPN, IC 100 mA, TO-92, hFE groups A, B, C
        //   https://www.onsemi.com/pdf/datasheet/bc546-d.pdf  (G, RL, RLG, RL1, RL1G, ZL1G)
        // onsemi BC546 / BC547 / BC548 / BC549 (30 V) / BC550 (45 V): the same ratings and groups
        //   https://www.onsemi.com/pdf/datasheet/bc550-d.pdf  (BU, TA, TF, TFR)
        String[] bc546 = {"", "G", "RL", "RLG", "RL1", "RL1G", "ZL1G", "BU", "TA", "TF", "TFR"};
        add("BC546", Polarity.NPN, 65, 100, "TO-92", "BC546-550", ABC, bc546);
        add("BC547", Polarity.NPN, 45, 100, "TO-92", "BC546-550", ABC, bc546);
        add("BC548", Polarity.NPN, 30, 100, "TO-92", "BC546-550", ABC, bc546);
        add("BC549", Polarity.NPN, 30, 100, "TO-92", "BC546-550", ABC, "", "BU", "TA", "TF", "TFR");
        add("BC550", Polarity.NPN, 45, 100, "TO-92", "BC546-550", ABC, "", "BU", "TA", "TF", "TFR");
        // onsemi BC556 (65 V), BC557 (45 V), BC558 (30 V): PNP, IC 100 mA, TO-92, hFE groups A, B, C
        //   https://www.onsemi.com/pdf/datasheet/bc556b-d.pdf
        String[] bc556 = {"", "G", "RLG", "RL1", "RL1G", "ZL1G"};
        add("BC556", Polarity.PNP, 65, 100, "TO-92", "BC556-558", ABC, bc556);
        add("BC557", Polarity.PNP, 45, 100, "TO-92", "BC556-558", ABC, bc556);
        add("BC558", Polarity.PNP, 30, 100, "TO-92", "BC556-558", ABC, bc556);
        // Diotec BC337 (45 V), BC338 (25 V): NPN, IC 800 mA, TO-92, hFE groups -16, -25, -40
        //   https://diotec.com/request/datasheet/bc337.pdf
        add("BC337", Polarity.NPN, 45, 800, "TO-92", "BC337-338", G16_25_40, "");
        add("BC338", Polarity.NPN, 25, 800, "TO-92", "BC337-338", G16_25_40, "");
        // Diotec BC327 (45 V), BC328 (25 V): PNP, IC 800 mA, TO-92, hFE groups -16, -25, -40
        //   https://diotec.com/request/datasheet/bc327.pdf
        // onsemi BC327: the same ratings and hFE classification; BC327BU, BC32725BU, BC32740BU, BC32725TA, BC32740TA
        //   https://www.onsemi.com/pdf/datasheet/bc327-d.pdf
        add("BC327", Polarity.PNP, 45, 800, "TO-92", "BC327-328", G16_25_40, "", "BU", "TA");
        add("BC328", Polarity.PNP, 25, 800, "TO-92", "BC327-328", G16_25_40, "");

        // --- Pro Electron BC types, SOT-23 ---------------------------------------------------------------------
        // onsemi BC846 (65 V), BC847 and BC850 (45 V), BC848 and BC849 (30 V): NPN, IC 100 mA, SOT-23, groups A, B, C
        //   https://www.onsemi.com/pdf/datasheet/bc846alt1-d.pdf  (LT1G, LT3G)
        for (Map.Entry<String, Integer> e : Map.of("BC846", 65, "BC847", 45, "BC848", 30, "BC849", 30, "BC850", 45)
                .entrySet()) {
            add(e.getKey(), Polarity.NPN, e.getValue(), 100, "SOT-23", "BC846-850", ABC, "", "LT1G", "LT3G");
        }
        // onsemi BC856 (65 V), BC857 (45 V), BC858 and BC859 (30 V): PNP, IC 100 mA, SOT-23, groups A, B, C
        //   https://www.onsemi.com/pdf/datasheet/bc856alt1-d.pdf
        for (Map.Entry<String, Integer> e : Map.of("BC856", 65, "BC857", 45, "BC858", 30, "BC859", 30).entrySet()) {
            add(e.getKey(), Polarity.PNP, e.getValue(), 100, "SOT-23", "BC856-859", ABC, "", "LT1G", "LT3G");
        }
        // onsemi BC817-16, -25, -40: NPN, VCEO 45 V, IC 500 mA, SOT-23
        //   https://www.onsemi.com/pdf/datasheet/bc817-16lt1-d.pdf
        add("BC817", Polarity.NPN, 45, 500, "SOT-23", "BC817", G16_25_40, "", "LT1G", "LT3G");
        // onsemi BC807-16, -25, -40: PNP, VCEO 45 V, IC 500 mA, SOT-23
        //   https://www.onsemi.com/pdf/datasheet/bc807-16lt1-d.pdf
        add("BC807", Polarity.PNP, 45, 500, "SOT-23", "BC807", G16_25_40, "", "LT1G", "LT3G");

        // --- Pro Electron BD types -----------------------------------------------------------------------------
        // onsemi BD135 (45 V), BD137 (60 V), BD139 (80 V): NPN, IC 1.5 A, "TO-225"; BD135G, BD135TG
        //   https://www.onsemi.com/pdf/datasheet/bd135-d.pdf
        // ST BD135, BD136, BD139, BD140 with groups -10 and -16 (ST calls the package SOT-32)
        //   https://www.st.com/resource/en/datasheet/bd135.pdf
        // onsemi BD136 (45 V), BD138 (60 V), BD140 (80 V): PNP, IC 1.5 A, "TO-126"; BD13616S, BD14016STU
        //   https://www.onsemi.com/pdf/datasheet/bd136-d.pdf
        // The NPN and the PNP datasheet name the package differently. The names are kept as printed: the two
        // are never compared with each other on package, because the polarity already differs.
        for (Map.Entry<String, Integer> e : Map.of("BD135", 45, "BD137", 60, "BD139", 80).entrySet()) {
            add(e.getKey(), Polarity.NPN, e.getValue(), 1500, "TO-225", "BD135-139", G10_16, "", "G", "TG");
        }
        for (Map.Entry<String, Integer> e : Map.of("BD136", 45, "BD138", 60, "BD140", 80).entrySet()) {
            add(e.getKey(), Polarity.PNP, e.getValue(), 1500, "TO-126", "BD136-140", G10_16, "", "S", "STU");
        }

        // --- TIP power transistors, TO-220 ---------------------------------------------------------------------
        // The letter after the number is the voltage class: none 40 V, A 60 V, B 80 V, C 100 V. Ordering suffix G.
        // onsemi TIP29 (NPN), TIP30 (PNP): IC 1 A    https://www.onsemi.com/pdf/datasheet/tip29b-d.pdf
        // onsemi TIP31 (NPN), TIP32 (PNP): IC 3 A    https://www.onsemi.com/pdf/datasheet/tip31a-d.pdf
        // onsemi TIP41 (NPN), TIP42 (PNP): IC 6 A    https://www.onsemi.com/pdf/datasheet/tip41a-d.pdf
        // One hFE table per datasheet covers the four voltage classes (TIP29B: 40 min at 0.2 A, 15-75 at 1 A; TIP31A:
        // 25 min at 1 A, 10-50 at 3 A; TIP41A: 30 min at 0.3 A, 15-75 at 3 A), so a datasheet is one gain scheme.
        Object[][] tip = {{"TIP29", Polarity.NPN, 1000, "TIP29-30"}, {"TIP30", Polarity.PNP, 1000, "TIP29-30"},
                {"TIP31", Polarity.NPN, 3000, "TIP31-32"}, {"TIP32", Polarity.PNP, 3000, "TIP31-32"},
                {"TIP41", Polarity.NPN, 6000, "TIP41-42"}, {"TIP42", Polarity.PNP, 6000, "TIP41-42"}};
        String[] voltageClass = {"", "A", "B", "C"};
        int[] classVolts = {40, 60, 80, 100};
        for (Object[] t : tip) {
            for (int i = 0; i < voltageClass.length; i++) {
                add(t[0] + voltageClass[i], (Polarity) t[1], classVolts[i], (Integer) t[2], "TO-220", (String) t[3],
                        NO_GROUPS, "", "G");
            }
        }

        for (String t : new String[] {"2N3903", "2N3904", "2N3906", "2N4401", "2N4403", "2N5550", "2N5401", "MPS2222",
                "MPS2222A", "MPSA05", "MPSA06", "MPSA55", "MPSA56", "MPSA42", "MPSA43"}) {
            PINOUTS.put(t, "EBC");
        }
        for (String t : new String[] {"MPSA92", "MPSA93"}) {
            PINOUTS.put(t, "ECB");
        }
        for (String t : new String[] {"BC546", "BC547", "BC548", "BC549", "BC550", "BC556", "BC557", "BC558",
                "BC327", "BC328", "BC337", "BC338"}) {
            PINOUTS.put(t, "CBE");
        }

        LONGEST_FIRST.addAll(TYPES.values());
        LONGEST_FIRST.sort(Comparator.comparingInt((Type t) -> t.name().length()).reversed()
                .thenComparing(Type::name));
    }

    /**
     * JIS C 7012 type designation: 2SA and 2SB are PNP, 2SC and 2SD are NPN (A and C high frequency, B and D low
     * frequency). The number that follows is a registration number and says nothing about ratings.
     * Renesas, "Small signal transistor type designation", section 1:
     *   https://www.renesas.com/eu/en/document/oth/small-signal-transistor-type-designation
     */
    private static final Pattern JIS = Pattern.compile("^2S([ABCD])[0-9]{2,4}[A-Z0-9-]*$");

    private TransistorPartNumberDecoder() {
    }

    /** The type and ratings, when the part number is a type of the table with a documented group and suffix. */
    static Optional<Decoded> decode(String mpn) {
        if (mpn == null) {
            return Optional.empty();
        }
        String s = mpn.trim().toUpperCase(Locale.ROOT);
        for (Type type : LONGEST_FIRST) {
            if (!s.startsWith(type.name())) {
                continue;
            }
            String rest = s.substring(type.name().length());
            for (String group : type.gainGroups()) {
                String after = stripGroup(rest, group);
                if (after != null && type.orderingSuffixes().contains(after)) {
                    return Optional.of(decoded(type, type.gainScheme() + ":" + group));
                }
            }
            if (type.orderingSuffixes().contains(rest)) {
                return Optional.of(decoded(type,
                        type.gainScheme() == null ? type.name() : type.gainScheme() + ":any"));
            }
        }
        return Optional.empty();
    }

    /** The rest after the gain group, written "B", "-25" or "25"; null when the rest does not start with it. */
    private static String stripGroup(String rest, String group) {
        if (rest.startsWith(group)) {
            return rest.substring(group.length());
        }
        if (Character.isDigit(group.charAt(0)) && rest.startsWith("-" + group)) {
            return rest.substring(group.length() + 1);
        }
        return null;
    }

    private static Decoded decoded(Type type, String gainClass) {
        return new Decoded(type.name(), type.polarity(), type.vceoVolts(), type.icMilliamps(),
                Optional.ofNullable(type.packageName()), gainClass, Optional.ofNullable(PINOUTS.get(type.name())),
                LOW_NOISE.contains(type.name()));
    }

    /** NPN or PNP: from the datasheet table, else from the JIS letter, else empty. */
    static Optional<Polarity> polarity(String mpn) {
        Optional<Decoded> decoded = decode(mpn);
        if (decoded.isPresent()) {
            return Optional.of(decoded.get().polarity());
        }
        if (mpn == null) {
            return Optional.empty();
        }
        java.util.regex.Matcher m = JIS.matcher(mpn.trim().toUpperCase(Locale.ROOT));
        if (!m.matches()) {
            return Optional.empty();
        }
        char letter = m.group(1).charAt(0);
        return Optional.of(letter == 'A' || letter == 'B' ? Polarity.PNP : Polarity.NPN);
    }

    /** The type names of the table, for tests. */
    static Set<String> types() {
        return java.util.Collections.unmodifiableSet(TYPES.keySet());
    }
}
