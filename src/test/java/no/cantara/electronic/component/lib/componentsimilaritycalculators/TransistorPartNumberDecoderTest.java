package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.componentsimilaritycalculators.TransistorPartNumberDecoder.Decoded;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.TransistorPartNumberDecoder.Polarity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Every type of the decoder's table with its absolute values, as the cited datasheets print them (VCEO in volts,
 * collector current in milliamperes, magnitudes), and the part numbers that must stay undecoded.
 */
class TransistorPartNumberDecoderTest {

    @ParameterizedTest(name = "{0}: {1} {2} V {3} mA {4}")
    @DisplayName("Every type of the table: polarity, VCEO, IC and package")
    @CsvSource({
            "2N3903,   NPN, 40,  200,  TO-92",
            "2N3904,   NPN, 40,  200,  TO-92",
            "2N3906,   PNP, 40,  200,  TO-92",
            "2N4401,   NPN, 40,  600,  TO-92",
            "2N4403,   PNP, 40,  600,  TO-92",
            "2N5550,   NPN, 140, 600,  TO-92",
            "2N5401,   PNP, 150, 600,  TO-92",
            "2N2222A,  NPN, 40,  600,  ''",
            "2N2907A,  PNP, 60,  600,  TO-18",
            "PN2222A,  NPN, 40,  1000, TO-92",
            "PN2907,   PNP, 40,  800,  TO-92",
            "MPS2222,  NPN, 30,  600,  TO-92",
            "MPS2222A, NPN, 40,  600,  TO-92",
            "MPSA05,   NPN, 60,  500,  TO-92",
            "MPSA06,   NPN, 80,  500,  TO-92",
            "MPSA55,   PNP, 60,  500,  TO-92",
            "MPSA56,   PNP, 80,  500,  TO-92",
            "MPSA42,   NPN, 300, 500,  TO-92",
            "MPSA43,   NPN, 200, 500,  TO-92",
            "MPSA92,   PNP, 300, 500,  TO-92",
            "MPSA93,   PNP, 200, 500,  TO-92",
            "BC546,    NPN, 65,  100,  TO-92",
            "BC547,    NPN, 45,  100,  TO-92",
            "BC548,    NPN, 30,  100,  TO-92",
            "BC549,    NPN, 30,  100,  TO-92",
            "BC550,    NPN, 45,  100,  TO-92",
            "BC556,    PNP, 65,  100,  TO-92",
            "BC557,    PNP, 45,  100,  TO-92",
            "BC558,    PNP, 30,  100,  TO-92",
            "BC337,    NPN, 45,  800,  TO-92",
            "BC338,    NPN, 25,  800,  TO-92",
            "BC327,    PNP, 45,  800,  TO-92",
            "BC328,    PNP, 25,  800,  TO-92",
            "BC846,    NPN, 65,  100,  SOT-23",
            "BC847,    NPN, 45,  100,  SOT-23",
            "BC848,    NPN, 30,  100,  SOT-23",
            "BC849,    NPN, 30,  100,  SOT-23",
            "BC850,    NPN, 45,  100,  SOT-23",
            "BC856,    PNP, 65,  100,  SOT-23",
            "BC857,    PNP, 45,  100,  SOT-23",
            "BC858,    PNP, 30,  100,  SOT-23",
            "BC859,    PNP, 30,  100,  SOT-23",
            "BC817,    NPN, 45,  500,  SOT-23",
            "BC807,    PNP, 45,  500,  SOT-23",
            "BD135,    NPN, 45,  1500, TO-225",
            "BD137,    NPN, 60,  1500, TO-225",
            "BD139,    NPN, 80,  1500, TO-225",
            "BD136,    PNP, 45,  1500, TO-126",
            "BD138,    PNP, 60,  1500, TO-126",
            "BD140,    PNP, 80,  1500, TO-126",
            "TIP29,    NPN, 40,  1000, TO-220",
            "TIP29A,   NPN, 60,  1000, TO-220",
            "TIP29B,   NPN, 80,  1000, TO-220",
            "TIP29C,   NPN, 100, 1000, TO-220",
            "TIP30,    PNP, 40,  1000, TO-220",
            "TIP30A,   PNP, 60,  1000, TO-220",
            "TIP30B,   PNP, 80,  1000, TO-220",
            "TIP30C,   PNP, 100, 1000, TO-220",
            "TIP31,    NPN, 40,  3000, TO-220",
            "TIP31A,   NPN, 60,  3000, TO-220",
            "TIP31B,   NPN, 80,  3000, TO-220",
            "TIP31C,   NPN, 100, 3000, TO-220",
            "TIP32,    PNP, 40,  3000, TO-220",
            "TIP32A,   PNP, 60,  3000, TO-220",
            "TIP32B,   PNP, 80,  3000, TO-220",
            "TIP32C,   PNP, 100, 3000, TO-220",
            "TIP41,    NPN, 40,  6000, TO-220",
            "TIP41A,   NPN, 60,  6000, TO-220",
            "TIP41B,   NPN, 80,  6000, TO-220",
            "TIP41C,   NPN, 100, 6000, TO-220",
            "TIP42,    PNP, 40,  6000, TO-220",
            "TIP42A,   PNP, 60,  6000, TO-220",
            "TIP42B,   PNP, 80,  6000, TO-220",
            "TIP42C,   PNP, 100, 6000, TO-220",
    })
    void everyType(String type, Polarity polarity, int vceo, int ic, String packageName) {
        Decoded d = TransistorPartNumberDecoder.decode(type).orElseThrow();
        assertEquals(type, d.type());
        assertEquals(polarity, d.polarity());
        assertEquals(vceo, d.vceoVolts());
        assertEquals(ic, d.icMilliamps());
        assertEquals(packageName.isEmpty() ? Optional.empty() : Optional.of(packageName), d.packageName());
        assertEquals(Optional.of(polarity), TransistorPartNumberDecoder.polarity(type));
    }

    @Test
    @DisplayName("The list above is the whole table")
    void tableHasNoOtherTypes() {
        assertEquals(74, TransistorPartNumberDecoder.types().size());
        for (String type : TransistorPartNumberDecoder.types()) {
            assertTrue(TransistorPartNumberDecoder.decode(type).isPresent(), type);
        }
    }

    @ParameterizedTest(name = "{0} is {1} with gain class {2}")
    @DisplayName("Gain groups and ordering suffixes from the ordering tables")
    @CsvSource({
            "2N3904BU,      2N3904,   2N3904",
            "2N3904TFR,     2N3904,   2N3904",
            "2N3904RLRAG,   2N3904,   2N3904",
            "2N3904ZL1G,    2N3904,   2N3904",
            "2N3904-AP,     2N3904,   2N3904",
            "2N3904-BP,     2N3904,   2N3904",
            "2n3904bu,      2N3904,   2N3904",
            "2N3906RL1,     2N3906,   2N3906",
            "2N5401YTA,     2N5401,   2N5401",
            "PN2222ATFR,    PN2222A,  PN2222A",
            "PN2907BU,      PN2907,   PN2907",
            "MPS2222RLRPG,  MPS2222,  MPS2222",
            "MPS2222ARLG,   MPS2222A, MPS2222A",
            "MPSA06RL1G,    MPSA06,   MPSA05-06:any",
            "MPSA42ZL1G,    MPSA42,   MPSA42-43:any",
            "MPSA92RLRA,    MPSA92,   MPSA92-93:any",
            "BC547,         BC547,    BC546-550:any",
            "BC547A,        BC547,    BC546-550:A",
            "BC547B,        BC547,    BC546-550:B",
            "BC547C,        BC547,    BC546-550:C",
            "BC547BU,       BC547,    BC546-550:any",
            "BC547BBU,      BC547,    BC546-550:B",
            "BC548BU,       BC548,    BC546-550:any",
            "BC546BRL1G,    BC546,    BC546-550:B",
            "BC547CZL1G,    BC547,    BC546-550:C",
            "BC550CTA,      BC550,    BC546-550:C",
            "BC557BZL1G,    BC557,    BC556-558:B",
            "BC558BRLG,     BC558,    BC556-558:B",
            "BC337-16,      BC337,    BC337-338:16",
            "BC337-25,      BC337,    BC337-338:25",
            "BC338-40,      BC338,    BC337-338:40",
            "BC327-25,      BC327,    BC327-328:25",
            "BC32725BU,     BC327,    BC327-328:25",
            "BC32740TA,     BC327,    BC327-328:40",
            "BC327BU,       BC327,    BC327-328:any",
            "BC847BLT1G,    BC847,    BC846-850:B",
            "BC846ALT3G,    BC846,    BC846-850:A",
            "BC857CLT1G,    BC857,    BC856-859:C",
            "BC817-25,      BC817,    BC817:25",
            "BC817-40LT1G,  BC817,    BC817:40",
            "BC807-16LT3G,  BC807,    BC807:16",
            "BD139-16,      BD139,    BD135-139:16",
            "BD139-10,      BD139,    BD135-139:10",
            "BD139G,        BD139,    BD135-139:any",
            "BD135TG,       BD135,    BD135-139:any",
            "BD14016STU,    BD140,    BD136-140:16",
            "BD13610S,      BD136,    BD136-140:10",
            "TIP31CG,       TIP31C,   TIP31-32:any",
            "TIP42G,        TIP42,    TIP41-42:any",
    })
    void groupsAndSuffixes(String mpn, String type, String gainClass) {
        Decoded d = TransistorPartNumberDecoder.decode(mpn).orElseThrow();
        assertEquals(type, d.type());
        assertEquals(gainClass, d.gainClass());
    }

    @ParameterizedTest
    @DisplayName("Not in a cited ordering table: nothing is decoded")
    @ValueSource(strings = {
            "2N2222", "2N2907", "PN3904", "PN2222", "2N3904X", "2N3904A", "2N3904-TP", "2N39040",
            "BC547D", "BC547BW", "BC847BW", "BC847BPN", "BC547B-X", "BC817-99", "BC817-25-7-F", "BC337-250",
            "BD9215AFV", "BD139X", "BD241", "TIP31D", "TIP120", "TIP3055", "MPSA13", "MPSH10",
            "2N7000", "2N7002", "2SC945", "2SA733", "KSC945", "MMBT3904", "P2N2222A", "", " ", "BC", "2N",
    })
    void notDecoded(String mpn) {
        assertEquals(Optional.empty(), TransistorPartNumberDecoder.decode(mpn));
    }

    @Test
    void nullIsNotDecoded() {
        assertEquals(Optional.empty(), TransistorPartNumberDecoder.decode(null));
        assertEquals(Optional.empty(), TransistorPartNumberDecoder.polarity(null));
    }

    @ParameterizedTest(name = "{0} is {1}")
    @DisplayName("JIS C 7012: 2SA and 2SB are PNP, 2SC and 2SD are NPN")
    @CsvSource({
            "2SA733, PNP", "2SA1015, PNP", "2SA1943, PNP", "2SB772, PNP", "2SB1132-R, PNP",
            "2SC945, NPN", "2SC1815, NPN", "2SC5200, NPN", "2SD882, NPN", "2SC1815GR, NPN", "2sc945, NPN",
    })
    void jisPolarity(String mpn, Polarity polarity) {
        assertEquals(Optional.of(polarity), TransistorPartNumberDecoder.polarity(mpn));
        assertEquals(Optional.empty(), TransistorPartNumberDecoder.decode(mpn));
    }

    @ParameterizedTest
    @DisplayName("No polarity from a JEDEC or Pro Electron number without a datasheet, nor from FET numbers")
    @ValueSource(strings = {"2N2222", "2N7000", "PN3904", "BC109", "BD241", "TIP120", "2SK30", "2SJ103", "2S",
            "2SC", "2SC9", "2SE123", "X2SC945", "BD9215AFV"})
    void noPolarity(String mpn) {
        assertEquals(Optional.empty(), TransistorPartNumberDecoder.polarity(mpn));
    }
}
