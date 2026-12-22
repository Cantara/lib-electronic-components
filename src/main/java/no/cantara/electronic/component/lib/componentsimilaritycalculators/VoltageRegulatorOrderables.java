package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The device names the manufacturers' ordering tables list for the voltage regulator families whose part numbers
 * are a grade, package and voltage code. A name is decoded only when it is in the table of its document: the
 * decoder's grammar crosses every voltage with every grade and package letter, and most of those combinations are
 * printed in no document (LM2940CMP-5.0, LM2937IT-5.0, LM1117IS-3.3, LM7815S, MC7809CDT, ...). Each block lists the
 * names as the table prints them with the packaging and finish codes that {@link PackagingSuffix} or the decoder
 * grammar remove already taken off (the code removed is named per block).
 *
 * <p>The names were read from the text of each document (the ordering table, order-code table or "Package Option
 * Addendum" of the revision named by the URL). A bare device name without a package (MC7805, LM7805) is not
 * listed here: the decoder accepts it for the voltages its document has an electrical characteristics table for.</p>
 */
final class VoltageRegulatorOrderables {

    private VoltageRegulatorOrderables() {
    }

    private static Set<String> set(String block) {
        return Arrays.stream(block.split("\\s+")).filter(s -> !s.isEmpty()).collect(Collectors.toUnmodifiableSet());
    }

    /** onsemi MC7800 ordering table: https://www.onsemi.com/pdf/datasheet/mc7800-d.pdf (packaging code (G, R4G, RKG) removed). */
    static final Set<String> MC7800 = set("""
            MC7805ABD2T MC7805ABT MC7805ACD2T MC7805ACT MC7805BD2T MC7805BDT MC7805BT MC7805CD2T MC7805CDT
            MC7805CT MC7808AEBT MC7808CDT MC7808CT MC7809ABT MC7809CT MC7812ABD2T MC7812ACD2T MC7812ACT
            MC7812BD2T MC7812BDT MC7812BT MC7812CD2T MC7812CDT MC7812CT MC7815ABD2T MC7815ABT MC7815ACT
            MC7815BD2T MC7815BDT MC7815BT MC7815CD2T MC7815CDT MC7815CT MC7818BT MC7818CD2T MC7818CT
            MC7824ACT MC7824BT MC7824CD2T MC7824CT
            """);

    /** onsemi MC7900 ordering table: https://www.onsemi.com/pdf/datasheet/mc7900-d.pdf (packaging code (G, R4G) removed). */
    static final Set<String> MC7900 = set("""
            MC7905ACD2T MC7905BT MC7905CT MC7906CT MC7912ACT MC7912BD2T MC7912BT MC7912CT MC7915ACD2T
            MC7915ACT MC7915BD2T MC7915BT MC7915CD2T MC7915CT MC7918CT
            """);

    /** STMicroelectronics L78 order codes (Table 27): https://www.st.com/resource/en/datasheet/l78.pdf (-TR removed). */
    static final Set<String> L78 = set("""
            L7805AB L7805AC L7805C L7806AB L7806AC L7806C L7808AB L7808AC L7808C L7809AB L7809AC L7809C L7812AB L7812AC L7812C L7815AB L7815AC L7815C L7818C L7824AB L7824AC L7824C L7885C
            L7805ABD2T L7805ABP L7805ABV L7805ABV-DG L7805ACD2T L7805ACP L7805ACV L7805ACV-DG L7805CD2T
            L7805CDT L7805CP L7805CV L7805CV-DG L7806ABD2T L7806ABV L7806ABV-DG L7806ACV L7806ACV-DG
            L7806CD2T L7806CV L7806CV-DG L7808ABD2T L7808ABV L7808ABV-DG L7808ACV L7808ACV-DG L7808CD2T
            L7808CV L7808CV-DG L7809ABD2T L7809ABV L7809ABV-DG L7809ACV L7809CD2T L7809CP L7809CV L7809CV-DG
            L7812ABD2T L7812ABV L7812ABV-DG L7812ACD2T L7812ACV L7812ACV-DG L7812CD2T L7812CP L7812CV
            L7812CV-DG L7815ABD2T L7815ABV L7815ABV-DG L7815ACD2T L7815ACV L7815ACV-DG L7815CD2T L7815CP
            L7815CV L7815CV-DG L7818CV L7818CV-DG L7824ABV L7824ABV-DG L7824ACV L7824ACV-DG L7824CD2T
            L7824CP L7824CV L7824CV-DG L7885CV
            """);

    /** STMicroelectronics L78L order codes (Table 29): https://www.st.com/resource/en/datasheet/l78l.pdf (-TR, TR, -AP removed). */
    static final Set<String> L78L = set("""
            L78L05ABD13 L78L05ABU L78L05ABZ L78L05ACD13 L78L05ACU L78L05ACZ L78L05CD13 L78L05CZ L78L06ABU
            L78L06ABZ L78L06ACD13 L78L06ACU L78L08ABD13 L78L08ABZ L78L08ACD13 L78L08ACU L78L08ACZ L78L08CD13
            L78L09ABD13 L78L09ABU L78L09ABZ L78L09ACD13 L78L09ACU L78L09ACZ L78L10ACU L78L12ABD L78L12ABU
            L78L12ABZ L78L12ACD13 L78L12ACU L78L12ACZ L78L12CD13 L78L15ABU L78L15ABZ L78L15ACD13 L78L15ACU
            L78L15ACZ L78L15CD L78L18ACU L78L18CD13 L78L24ABZ L78L24ACU L78L24ACZ L78L24CD L78L33ABD
            L78L33ABU L78L33ABZ L78L33ACD13 L78L33ACU L78L33ACZ L78L33CD
            """);

    /** Texas Instruments LM7805/LM7812/LM7815 orderable addendum: https://www.ti.com/lit/ds/symlink/lm340.pdf (/NOPB removed). */
    static final Set<String> LM78 = set("""
            LM7805CT LM7805S LM7805SX LM7805MP LM7805MPX LM7812CT LM7812S LM7812SX LM7815CT
            """);

    /** Texas Instruments LM340 orderable addendum: https://www.ti.com/lit/ds/symlink/lm340.pdf (/NOPB removed). */
    static final Set<String> LM340 = set("""
            LM340AT-5.0 LM340MP-5.0 LM340MPX-5.0 LM340S-12 LM340S-5.0 LM340SX-12 LM340SX-5.0 LM340T-12
            LM340T-15 LM340T-5.0
            """);

    /** Texas Instruments LM1117 orderable addendum: https://www.ti.com/lit/ds/symlink/lm1117.pdf (/NOPB removed). */
    static final Set<String> LM1117 = set("""
            LM1117-1.8 LM1117-2.5 LM1117-3.3 LM1117-5.0 LM1117-ADJ LM1117DT-1.8 LM1117DT-2.5 LM1117DT-3.3
            LM1117DT-5.0 LM1117DT-ADJ LM1117DTX-1.8 LM1117DTX-2.5 LM1117DTX-3.3 LM1117DTX-5.0 LM1117DTX-ADJ
            LM1117IDT-3.3 LM1117IDT-5.0 LM1117IDT-ADJ LM1117IDTX-3.3 LM1117IDTX-5.0 LM1117IDTX-ADJ
            LM1117ILD-ADJ LM1117IMP-3.3 LM1117IMP-5.0 LM1117IMP-ADJ LM1117IMPX-3.3 LM1117IMPX-5.0
            LM1117IMPX-ADJ LM1117LD-1.8 LM1117LD-2.5 LM1117LD-3.3 LM1117LD-ADJ LM1117LDX-1.8 LM1117LDX-ADJ
            LM1117MP-1.8 LM1117MP-2.5 LM1117MP-3.3 LM1117MP-5.0 LM1117MP-ADJ LM1117MPX-1.8 LM1117MPX-2.5
            LM1117MPX-3.3 LM1117MPX-5.0 LM1117MPX-ADJ LM1117S-ADJ LM1117SX-3.3 LM1117SX-5.0 LM1117SX-ADJ
            LM1117T-2.5 LM1117T-3.3 LM1117T-5.0 LM1117T-ADJ
            """);

    /** STMicroelectronics LD1117 order codes (Table 26): https://www.st.com/resource/en/datasheet/ld1117.pdf (TR, -R and -DG removed). */
    static final Set<String> LD1117 = set("""
            LD1117D33 LD1117D33C LD1117DT LD1117DT12 LD1117DT12C LD1117DT18 LD1117DT18C LD1117DT25
            LD1117DT25C LD1117DT33 LD1117DT33C LD1117DT50 LD1117DT50C LD1117S LD1117S12 LD1117S12C LD1117S18
            LD1117S18C LD1117S25 LD1117S25C LD1117S33 LD1117S33C LD1117S50 LD1117S50C LD1117SC LD1117V
            LD1117V18 LD1117V33 LD1117V33C LD1117V50 LD1117V50C
            """);

    /** Texas Instruments LM2940 orderable addendum: https://www.ti.com/lit/ds/symlink/lm2940-n.pdf (/NOPB removed). */
    static final Set<String> LM2940 = set("""
            LM2940CS-12 LM2940CS-15 LM2940CS-5.0 LM2940CS-9.0 LM2940CSX-12 LM2940CSX-15 LM2940CSX-5.0
            LM2940CSX-9.0 LM2940CT-12 LM2940CT-15 LM2940CT-5.0 LM2940CT-9.0 LM2940IMP-10 LM2940IMP-12
            LM2940IMP-15 LM2940IMP-5.0 LM2940IMP-9.0 LM2940IMPX-10 LM2940IMPX-12 LM2940IMPX-5.0
            LM2940IMPX-8.0 LM2940LD-12 LM2940LD-5.0 LM2940S-10 LM2940S-12 LM2940S-5.0 LM2940S-8.0
            LM2940S-9.0 LM2940SX-10 LM2940SX-12 LM2940SX-5.0 LM2940SX-8.0 LM2940SX-9.0 LM2940T-10.0
            LM2940T-12.0 LM2940T-5.0 LM2940T-8.0 LM2940T-9.0
            """);

    /** Texas Instruments LM2937 orderable addendum: https://www.ti.com/lit/ds/symlink/lm2937.pdf (/NOPB removed). */
    static final Set<String> LM2937 = set("""
            LM2937ES-10 LM2937ES-12 LM2937ES-15 LM2937ES-2.5 LM2937ES-3.3 LM2937ES-5.0 LM2937ES-8.0
            LM2937ESX-12 LM2937ESX-15 LM2937ESX-3.3 LM2937ESX-5.0 LM2937ESX-8.0 LM2937ET-10 LM2937ET-12
            LM2937ET-15 LM2937ET-2.5 LM2937ET-3.3 LM2937ET-5.0 LM2937ET-8.0 LM2937IMP-10 LM2937IMP-12
            LM2937IMP-2.5 LM2937IMP-3.3 LM2937IMP-5.0 LM2937IMP-8.0 LM2937IMPX-10 LM2937IMPX-12
            LM2937IMPX-15 LM2937IMPX-2.5 LM2937IMPX-3.3 LM2937IMPX-5.0 LM2937IMPX-8.0
            """);

    /** Texas Instruments LM2576 orderable addendum: https://www.ti.com/lit/ds/symlink/lm2576.pdf (/NOPB removed). */
    static final Set<String> LM2576 = set("""
            LM2576HVS-12 LM2576HVS-3.3 LM2576HVS-5.0 LM2576HVS-ADJ LM2576HVSX-12 LM2576HVSX-3.3
            LM2576HVSX-5.0 LM2576HVSX-ADJ LM2576HVT-12 LM2576HVT-15 LM2576HVT-5.0 LM2576HVT-ADJ LM2576S-12
            LM2576S-3.3 LM2576S-5.0 LM2576S-ADJ LM2576SX-3.3 LM2576SX-5.0 LM2576SX-ADJ LM2576T-12 LM2576T-15
            LM2576T-3.3 LM2576T-5.0 LM2576T-ADJ
            """);

    /**
     * Texas Instruments TLV758P package option addendum: https://www.ti.com/lit/ds/symlink/tlv758p.pdf. Names as printed (the ".A" rows, the same orderable from another site, are left out); the decoder removes
     * the quantity letter and the suffixes its nomenclature table names before it looks a name up.
     */
    static final Set<String> TLV758P = set("""
            TLV75801PDBVJ TLV75801PDBVR TLV75801PDBVT TLV75801PDRVR TLV75801PDRVRG4 TLV75801PDRVT
            """);

    /**
     * Texas Instruments TLV755P package option addendum: https://www.ti.com/lit/ds/symlink/tlv755p.pdf. Names as printed (the ".A" rows, the same orderable from another site, are left out); the decoder removes
     * the quantity letter and the suffixes its nomenclature table names before it looks a name up.
     */
    static final Set<String> TLV755P = set("""
            TLV755075PDQNR TLV75507PDQNR TLV75507PDQNT TLV75509PDBVR TLV75509PDQNR TLV75509PDQNT TLV75509PDRVR
            TLV75509PDYDR TLV75510PDBVR TLV75510PDBVRG4 TLV75510PDQNR TLV75510PDQNRM3 TLV75510PDQNT TLV75510PDRVR
            TLV75510PDRVRG4 TLV75511PDQNR TLV75512PDBVR TLV75512PDBVRG4 TLV75512PDQNR TLV75512PDQNRM3 TLV75512PDQNT
            TLV75512PDRVR TLV75512PDYDR TLV75515PDBVR TLV75515PDQNR TLV75515PDQNT TLV75515PDRVR TLV755185PDQNR
            TLV75518PDBVR TLV75518PDQNR TLV75518PDQNRG4 TLV75518PDQNT TLV75518PDRVR TLV75518PDYDR TLV75519PDBVR
            TLV75519PDQNR TLV75519PDQNRG4 TLV75519PDQNT TLV75519PDRVR TLV75525PDBVR TLV75525PDQNR TLV75525PDQNT
            TLV75525PDRVR TLV75525PDRVRG4 TLV75525PDYDR TLV75528PDBVR TLV75528PDQNR TLV75528PDQNT TLV75528PDRVR
            TLV75528PDYDR TLV75529PDBVR TLV75529PDRVR TLV75530PDBVR TLV75530PDQNR TLV75530PDQNT TLV75530PDQNTG4
            TLV75530PDRVR TLV75532PDQNR TLV75533PDBVR TLV75533PDQNR TLV75533PDQNRG4 TLV75533PDQNRM3 TLV75533PDQNT
            TLV75533PDRVR TLV75533PDRVRG4 TLV75533PDYDR TLV755345PDQNR
            """);

    /**
     * Texas Instruments TPS731 package option addendum: https://www.ti.com/lit/ds/symlink/tps731.pdf. Names as printed (the ".A" rows, the same orderable from another site, are left out); the decoder removes
     * the quantity letter and the suffixes its nomenclature table names before it looks a name up.
     */
    static final Set<String> TPS731 = set("""
            TPS73101DBVR TPS73101DBVRG4 TPS73101DBVRM3 TPS73101DBVT TPS73101DBVTG4 TPS731125DBVR TPS731125DBVT
            TPS73115DBVR TPS73115DBVRG4 TPS73115DBVRM3 TPS73118DBVR TPS73118DBVR1G4 TPS73118DBVRM3 TPS73118DBVT
            TPS73118DBVTG4 TPS73125DBVR TPS73125DBVRM3 TPS73125DBVT TPS73125DBVTG4 TPS73130DBVR TPS73130DBVRM3
            TPS73130DBVT TPS73131DBVR TPS73131DBVT TPS73132DBVR TPS73132DBVT TPS73133DBVR TPS73133DBVRG4 TPS73133DBVRM3
            TPS73133DBVT TPS73133DBVTG4 TPS73150DBVR TPS73150DBVRG4 TPS73150DBVRM3 TPS73150DBVT
            """);

    /**
     * Texas Instruments TLV733P package option addendum: https://www.ti.com/lit/ds/symlink/tlv733p.pdf. Names as printed (the ".A" rows, the same orderable from another site, are left out); the decoder removes
     * the quantity letter and the suffixes its nomenclature table names before it looks a name up.
     */
    static final Set<String> TLV733P = set("""
            TLV73310PDBVR TLV73310PDBVRG4 TLV73310PDBVT TLV73310PDQNR TLV73310PDQNT TLV73310PDQNTG4 TLV73311PDBVR
            TLV73311PDBVT TLV73311PDQNR TLV73311PDQNT TLV73312PDBVR TLV73312PDBVT TLV73312PDBVTG4 TLV73312PDQNR
            TLV73312PDQNR3 TLV73312PDQNRG4 TLV73312PDQNT TLV73315PDBVR TLV73315PDBVT TLV73315PDBVTG4 TLV73315PDQNR
            TLV73315PDQNR3 TLV73315PDQNT TLV73318PDBVR TLV73318PDBVT TLV73318PDQNR TLV73318PDQNR3 TLV73318PDQNT
            TLV73318PDQNTG4 TLV73325PDBVR TLV73325PDBVT TLV73325PDBVTG4 TLV73325PDQNR TLV73325PDQNRG4 TLV73325PDQNT
            TLV733285PDBVR TLV733285PDBVT TLV733285PDQNR TLV733285PDQNT TLV73328PDBVR TLV73328PDBVT TLV73328PDQNR
            TLV73328PDQNR3 TLV73328PDQNT TLV73328PDQNTG4 TLV73330PDBVR TLV73330PDBVRG4 TLV73330PDBVT TLV73330PDQNR
            TLV73330PDQNRG4 TLV73330PDQNT TLV73333PDBVR TLV73333PDBVRG4 TLV73333PDBVT TLV73333PDQNR TLV73333PDQNRG4
            TLV73333PDQNT
            """);

    /**
     * Texas Instruments TLV700 package option addendum: https://www.ti.com/lit/ds/symlink/tlv700.pdf. Names as printed (the ".A" rows, the same orderable from another site, are left out); the decoder removes
     * the quantity letter and the suffixes its nomenclature table names before it looks a name up.
     */
    static final Set<String> TLV700 = set("""
            TLV70012DCKR TLV70012DCKT TLV70012DSER TLV70012DSET TLV70015DCKR TLV70015DCKT TLV70015DSER TLV70015DSET
            TLV70018DCKR TLV70018DCKRG4 TLV70018DCKT TLV70018DSER TLV70018DSET TLV70025DCKR TLV70025DCKRG4 TLV70025DCKT
            TLV70025DSER TLV70025DSET TLV70028DCKR TLV70028DCKRG4 TLV70028DCKT TLV70028DSER TLV70028DSET TLV70029DSER
            TLV70029DSET TLV70030DCKR TLV70030DCKRG4 TLV70030DCKT TLV70030DSER TLV70030DSET TLV70031DSER TLV70031DSET
            TLV70033DCKR TLV70033DCKRG4 TLV70033DCKT TLV70033DSER TLV70033DSET TLV70036DSER TLV70036DSET
            """);

    /**
     * Texas Instruments TLV62569 package option addendum: https://www.ti.com/lit/ds/symlink/tlv62569.pdf. Names as printed (the ".A" rows, the same orderable from another site, are left out); the decoder removes
     * the quantity letter and the suffixes its nomenclature table names before it looks a name up.
     */
    static final Set<String> TLV62569 = set("""
            TLV62569DBVR TLV62569DBVRG4 TLV62569DBVT TLV62569DRLR TLV62569DRLT TLV62569PDRLR TLV62569PDRLT
            """);

    /**
     * Diodes Incorporated AP2127 ordering information: https://www.diodes.com/assets/Datasheets/AP2127.pdf. Names as printed with TRG1 (TR = tape and reel, G1 = green)
     * taken off, as PackagingSuffix removes it before decoding.
     */
    static final Set<String> AP2127 = set("""
            AP2127K-1.0 AP2127K-1.2 AP2127K-1.5 AP2127K-1.8 AP2127K-2.5 AP2127K-2.8
            AP2127K-3.0 AP2127K-3.3 AP2127K-4.2 AP2127K-4.75 AP2127K-ADJ AP2127N-1.0
            AP2127N-1.2 AP2127N-1.5 AP2127N-1.8 AP2127N-2.5 AP2127N-2.8 AP2127N-3.0
            AP2127N-3.3 AP2127N3-1.2 AP2127N3-1.5 AP2127R-3.3
            """);

    /**
     * onsemi NCP115 ordering information (XDFN4 and TSOP-5 tables, discontinued rows included): https://www.onsemi.com/pdf/datasheet/ncp115-d.pdf. Names as printed; the T1G / T2G / TBG / TCG endings are
     * shipping codes the table does not explain, so they stay part of the name.
     */
    static final Set<String> NCP115 = set("""
            NCP115AMX100TCG NCP115AMX105TCG NCP115AMX110TBG NCP115AMX110TCG NCP115AMX120TBG NCP115AMX120TCG
            NCP115AMX150TCG NCP115AMX180TBG NCP115AMX180TCG NCP115AMX250TCG NCP115AMX280TBG NCP115AMX280TCG
            NCP115AMX300TCG NCP115AMX330TBG NCP115AMX330TCG NCP115ASN120T1G NCP115ASN120T2G NCP115ASN150T1G
            NCP115ASN150T2G NCP115ASN180T1G NCP115ASN180T2G NCP115ASN250T1G NCP115ASN250T2G NCP115ASN280T2G
            NCP115ASN330T2G NCP115CMX100TCG NCP115CMX105TCG NCP115CMX110TBG NCP115CMX110TCG NCP115CMX120TBG
            NCP115CMX120TCG NCP115CMX150TBG NCP115CMX150TCG NCP115CMX180TBG NCP115CMX180TCG NCP115CMX250TCG
            NCP115CMX280TBG NCP115CMX280TCG NCP115CMX300TBG NCP115CMX300TCG NCP115CMX330TBG NCP115CMX330TCG
            """);
}
