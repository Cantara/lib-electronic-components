package no.cantara.electronic.component.lib.componentsimilaritycalculators;

/**
 * The orderable part numbers that Texas Instruments lists in the "Package Option Addendum" of the op-amp data
 * sheets below, one block per document. A line is {@code orderable;package;package code;pins;carrier;Tmin;Tmax}:
 * the columns "Orderable part number", "Package | Pins", "Package qty | Carrier" (TUBE, TR = tape and reel, NONE =
 * no quantity listed, i.e. not orderable any more) and "Op temp (C)" of that table, copied as printed.
 *
 * <p>Left out on purpose: lines with a lead-finish suffix (E3, E4, G3, G4) because {@link PackagingSuffix} drops
 * them only where it checked the table, lines for military drawings (5962-..., JM38510), wafers and a part number
 * the table lists with a "/" (those need a decision of their own). The set is the document's set, not a pattern:
 * an orderable that is not in the table is not decoded.</p>
 *
 * <ul>
 *   <li>{@link #LM358}: LM158/LM258/LM358/LM2904 dual, SLOS068AB, https://www.ti.com/lit/ds/symlink/lm358.pdf</li>
 *   <li>{@link #LM324}: LM124/LM224/LM324/LM2902 quad, SLOS066AE, https://www.ti.com/lit/ds/symlink/lm324.pdf</li>
 *   <li>{@link #TL07}: TL071/TL072/TL074, SLOS080W, https://www.ti.com/lit/ds/symlink/tl072.pdf</li>
 *   <li>{@link #TL08}: TL081/TL082/TL084, SLOS081O, https://www.ti.com/lit/ds/symlink/tl081.pdf</li>
 *   <li>{@link #NE5532}: NE5532/SA5532 dual, SLOS075K, https://www.ti.com/lit/ds/symlink/ne5532.pdf</li>
 *   <li>{@link #NE5534}: NE5534/SA5534 single, SLOS070D, https://www.ti.com/lit/ds/symlink/ne5534.pdf</li>
 *   <li>{@link #LMV}: LMV321/LMV358/LMV324, SLOS263Y, https://www.ti.com/lit/ds/symlink/lmv321.pdf</li>
 *   <li>{@link #OP07}: OP07C/OP07D, SLOS099H, https://www.ti.com/lit/ds/symlink/op07.pdf</li>
 * </ul>
 */
final class OpAmpOrderables {

    private OpAmpOrderables() {
    }

    static final String LM358 = """
            LM158AFKB;LCCC;FK;20;TUBE;-55;125
            LM158AJG;CDIP;JG;8;TUBE;-55;125
            LM158AJGB;CDIP;JG;8;TUBE;-55;125
            LM158FKB;LCCC;FK;20;TUBE;-55;125
            LM158JG;CDIP;JG;8;TUBE;-55;125
            LM158JGB;CDIP;JG;8;TUBE;-55;125
            LM258ADGKR;VSSOP;DGK;8;TR;-25;85
            LM258ADR;SOIC;D;8;TR;-25;85
            LM258AP;PDIP;P;8;TUBE;-25;85
            LM258DGKR;VSSOP;DGK;8;TR;-25;85
            LM258DR;SOIC;D;8;TR;-25;85
            LM258P;PDIP;P;8;TUBE;-25;85
            LM2904AVQDR;SOIC;D;8;TR;-40;125
            LM2904AVQPWR;TSSOP;PW;8;TR;-40;125
            LM2904BAIDDFR;SOT-23-THIN;DDF;8;TR;-40;125
            LM2904BAIDGKR;VSSOP;DGK;8;TR;-40;125
            LM2904BAIDR;SOIC;D;8;TR;-40;125
            LM2904BAIPWR;TSSOP;PW;8;TR;-40;125
            LM2904BIDDFR;SOT-23-THIN;DDF;8;TR;-40;125
            LM2904BIDGKR;VSSOP;DGK;8;TR;-40;125
            LM2904BIDR;SOIC;D;8;TR;-40;125
            LM2904BIPWR;TSSOP;PW;8;TR;-40;125
            LM2904DGKR;VSSOP;DGK;8;TR;-40;125
            LM2904DR;SOIC;D;8;TR;-40;125
            LM2904P;PDIP;P;8;TUBE;-40;125
            LM2904PSR;SO;PS;8;TR;-40;125
            LM2904PW;TSSOP;PW;8;NONE;-40;125
            LM2904PWR;TSSOP;PW;8;TR;-40;125
            LM2904QDR;SOIC;D;8;TR;-40;125
            LM2904VQDR;SOIC;D;8;TR;-40;125
            LM2904VQPWR;TSSOP;PW;8;TR;-40;125
            LM358ADGKR;VSSOP;DGK;8;TR;0;70
            LM358ADR;SOIC;D;8;TR;0;70
            LM358AP;PDIP;P;8;TUBE;0;70
            LM358APW;TSSOP;PW;8;NONE;0;70
            LM358APWR;TSSOP;PW;8;TR;0;70
            LM358BAIDDFR;SOT-23-THIN;DDF;8;TR;-40;85
            LM358BAIDGKR;VSSOP;DGK;8;TR;-40;85
            LM358BAIDR;SOIC;D;8;TR;-40;85
            LM358BAIPWR;TSSOP;PW;8;TR;-40;85
            LM358BIDDFR;SOT-23-THIN;DDF;8;TR;-40;85
            LM358BIDGKR;VSSOP;DGK;8;TR;-40;85
            LM358BIDR;SOIC;D;8;TR;-40;85
            LM358BIPWR;TSSOP;PW;8;TR;-40;85
            LM358D;SOIC;D;8;NONE;0;70
            LM358DGKR;VSSOP;DGK;8;TR;0;70
            LM358DR;SOIC;D;8;TR;0;70
            LM358P;PDIP;P;8;TUBE;0;70
            LM358PSR;SO;PS;8;TR;0;70
            LM358PW;TSSOP;PW;8;NONE;0;70
            LM358PWR;TSSOP;PW;8;TR;0;70
            """;

    static final String LM324 = """
            LM124AFKB;LCCC;FK;20;TUBE;-55;125
            LM124AJ;CDIP;J;14;TUBE;-55;125
            LM124AJB;CDIP;J;14;TUBE;-55;125
            LM124AWB;CFP;W;14;TUBE;-55;125
            LM124D;SOIC;D;14;NONE;-55;125
            LM124DR;SOIC;D;14;TR;-55;125
            LM124FKB;LCCC;FK;20;TUBE;-55;125
            LM124J;CDIP;J;14;TUBE;-55;125
            LM124JB;CDIP;J;14;TUBE;-55;125
            LM124W;CFP;W;14;TUBE;-55;125
            LM124WB;CFP;W;14;TUBE;-55;125
            LM224AD;SOIC;D;14;NONE;-25;85
            LM224ADR;SOIC;D;14;TR;-25;85
            LM224AN;PDIP;N;14;TUBE;-25;85
            LM224D;SOIC;D;14;NONE;-25;85
            LM224DR;SOIC;D;14;TR;-25;85
            LM224KAD;SOIC;D;14;NONE;-25;85
            LM224KADR;SOIC;D;14;TR;-25;85
            LM224KAN;PDIP;N;14;TUBE;-25;85
            LM224KDR;SOIC;D;14;TR;-25;85
            LM224KN;PDIP;N;14;TUBE;-25;85
            LM224N;PDIP;N;14;TUBE;-25;85
            LM2902BAIDR;SOIC;D;14;TR;-40;125
            LM2902BAIPWR;TSSOP;PW;14;TR;-40;125
            LM2902BIDR;SOIC;D;14;TR;-40;125
            LM2902BIPWR;TSSOP;PW;14;TR;-40;125
            LM2902BIRTER;WQFN;RTE;16;TR;-40;125
            LM2902D;SOIC;D;14;NONE;-40;125
            LM2902DR;SOIC;D;14;TR;-40;125
            LM2902KAVQDR;SOIC;D;14;TR;-40;125
            LM2902KAVQPWR;TSSOP;PW;14;TR;-40;125
            LM2902KD;SOIC;D;14;NONE;-40;125
            LM2902KDB;SSOP;DB;14;TUBE;-40;125
            LM2902KDR;SOIC;D;14;TR;-40;125
            LM2902KN;PDIP;N;14;TUBE;-40;125
            LM2902KNSR;SOP;NS;14;TR;-40;125
            LM2902KPW;TSSOP;PW;14;NONE;-40;125
            LM2902KPWR;TSSOP;PW;14;TR;-40;125
            LM2902KVQDR;SOIC;D;14;TR;-40;125
            LM2902KVQPWR;TSSOP;PW;14;TR;-40;125
            LM2902N;PDIP;N;14;TUBE;-40;125
            LM2902NSR;SOP;NS;14;TR;-40;125
            LM2902PW;TSSOP;PW;14;NONE;-40;125
            LM2902PWR;TSSOP;PW;14;TR;-40;125
            LM324AD;SOIC;D;14;NONE;0;70
            LM324ADBR;SSOP;DB;14;TR;0;70
            LM324ADR;SOIC;D;14;TR;0;70
            LM324AN;PDIP;N;14;TUBE;0;70
            LM324ANSR;SOP;NS;14;TR;0;70
            LM324APWR;TSSOP;PW;14;TR;0;70
            LM324BAIDR;SOIC;D;14;TR;-40;85
            LM324BAIPWR;TSSOP;PW;14;TR;-40;85
            LM324BIDR;SOIC;D;14;TR;-40;85
            LM324BIPWR;TSSOP;PW;14;TR;-40;85
            LM324BIRTER;WQFN;RTE;16;TR;-40;85
            LM324D;SOIC;D;14;NONE;0;70
            LM324DR;SOIC;D;14;TR;0;70
            LM324KAD;SOIC;D;14;NONE;0;70
            LM324KADR;SOIC;D;14;TR;0;70
            LM324KAN;PDIP;N;14;TUBE;0;70
            LM324KANSR;SOP;NS;14;TR;0;70
            LM324KAPW;TSSOP;PW;14;NONE;0;70
            LM324KAPWR;TSSOP;PW;14;TR;0;70
            LM324KDR;SOIC;D;14;TR;0;70
            LM324KN;PDIP;N;14;TUBE;0;70
            LM324KNSR;SOP;NS;14;TR;0;70
            LM324KPW;TSSOP;PW;14;NONE;0;70
            LM324KPWR;TSSOP;PW;14;TR;0;70
            LM324N;PDIP;N;14;TUBE;0;70
            LM324NSR;SOP;NS;14;TR;0;70
            LM324PW;TSSOP;PW;14;NONE;0;70
            LM324PWR;TSSOP;PW;14;TR;0;70
            """;

    static final String TL07 = """
            TL071ACDR;SOIC;D;8;TR;0;70
            TL071ACP;PDIP;P;8;TUBE;0;70
            TL071BCDR;SOIC;D;8;TR;0;70
            TL071BCP;PDIP;P;8;TUBE;0;70
            TL071CDR;SOIC;D;8;TR;0;70
            TL071CP;PDIP;P;8;TUBE;0;70
            TL071CPSR;SO;PS;8;TR;0;70
            TL071HIDBVR;SOT-23;DBV;5;TR;-40;125
            TL071HIDCKR;SC70;DCK;5;TR;-40;125
            TL071HIDR;SOIC;D;8;TR;-40;125
            TL071IDR;SOIC;D;8;TR;-40;85
            TL071IP;PDIP;P;8;TUBE;-40;85
            TL072ACDR;SOIC;D;8;TR;0;70
            TL072ACP;PDIP;P;8;TUBE;0;70
            TL072ACPS;SO;PS;8;TUBE;0;70
            TL072BCD;SOIC;D;8;NONE;0;70
            TL072BCDR;SOIC;D;8;TR;0;70
            TL072BCP;PDIP;P;8;TUBE;0;70
            TL072CDR;SOIC;D;8;TR;0;70
            TL072CP;PDIP;P;8;TUBE;0;70
            TL072CPS;SO;PS;8;TUBE;0;70
            TL072CPSR;SO;PS;8;TR;0;70
            TL072CPWR;TSSOP;PW;8;TR;0;70
            TL072HIDDFR;SOT-23-THIN;DDF;8;TR;-40;125
            TL072HIDR;SOIC;D;8;TR;-40;125
            TL072HIPWR;TSSOP;PW;8;TR;-40;125
            TL072IDR;SOIC;D;8;TR;-40;85
            TL072IP;PDIP;P;8;TUBE;-40;85
            TL072MFKB;LCCC;FK;20;TUBE;-55;125
            TL072MJG;CDIP;JG;8;TUBE;-55;125
            TL072MJGB;CDIP;JG;8;TUBE;-55;125
            TL072MUB;CFP;U;10;TUBE;-55;125
            TL074ACD;SOIC;D;14;NONE;0;70
            TL074ACDR;SOIC;D;14;TR;0;70
            TL074ACN;PDIP;N;14;TUBE;0;70
            TL074ACNSR;SOP;NS;14;TR;0;70
            TL074BCD;SOIC;D;14;NONE;0;70
            TL074BCDR;SOIC;D;14;TR;0;70
            TL074BCN;PDIP;N;14;TUBE;0;70
            TL074CD;SOIC;D;14;NONE;0;70
            TL074CDBR;SSOP;DB;14;TR;0;70
            TL074CDR;SOIC;D;14;TR;0;70
            TL074CN;PDIP;N;14;TUBE;0;70
            TL074CNSR;SOP;NS;14;TR;0;70
            TL074CPW;TSSOP;PW;14;NONE;0;70
            TL074CPWR;TSSOP;PW;14;TR;0;70
            TL074HIDR;SOIC;D;14;TR;-40;125
            TL074HIPWR;TSSOP;PW;14;TR;-40;125
            TL074ID;SOIC;D;14;NONE;-40;85
            TL074IDR;SOIC;D;14;TR;-40;85
            TL074IN;PDIP;N;14;TUBE;-40;85
            TL074MFK;LCCC;FK;20;TUBE;-55;125
            TL074MFKB;LCCC;FK;20;TUBE;-55;125
            TL074MJ;CDIP;J;14;TUBE;-55;125
            TL074MJB;CDIP;J;14;TUBE;-55;125
            TL074MWB;CFP;W;14;TUBE;-55;125
            """;

    static final String TL08 = """
            TL081ACD;SOIC;D;8;NONE;0;70
            TL081ACDR;SOIC;D;8;TR;0;70
            TL081ACP;PDIP;P;8;TUBE;0;70
            TL081BCD;SOIC;D;8;NONE;0;70
            TL081BCDR;SOIC;D;8;TR;0;70
            TL081BCP;PDIP;P;8;TUBE;0;70
            TL081CD;SOIC;D;8;NONE;0;70
            TL081CDR;SOIC;D;8;TR;0;70
            TL081CP;PDIP;P;8;TUBE;0;70
            TL081CPSR;SO;PS;8;TR;0;70
            TL081HIDBVR;SOT-23;DBV;5;TR;-40;125
            TL081HIDCKR;SC70;DCK;5;TR;-40;125
            TL081HIDR;SOIC;D;8;TR;-40;125
            TL081IDR;SOIC;D;8;TR;-40;85
            TL081IP;PDIP;P;8;TUBE;-40;85
            TL082ACD;SOIC;D;8;NONE;0;70
            TL082ACDR;SOIC;D;8;TR;0;70
            TL082ACP;PDIP;P;8;TUBE;0;70
            TL082ACPSR;SO;PS;8;TR;0;70
            TL082BCD;SOIC;D;8;NONE;0;70
            TL082BCDR;SOIC;D;8;TR;0;70
            TL082BCP;PDIP;P;8;TUBE;0;70
            TL082CDR;SOIC;D;8;TR;0;70
            TL082CP;PDIP;P;8;TUBE;0;70
            TL082CPSR;SO;PS;8;TR;0;70
            TL082CPWR;TSSOP;PW;8;TR;0;70
            TL082HIDDFR;SOT-23-THIN;DDF;8;TR;-40;125
            TL082HIDR;SOIC;D;8;TR;-40;125
            TL082HIPWR;TSSOP;PW;8;TR;-40;125
            TL082IDR;SOIC;D;8;TR;-40;85
            TL082IP;PDIP;P;8;TUBE;-40;85
            TL082IPWR;TSSOP;PW;8;TR;-40;85
            TL082MFKB;LCCC;FK;20;TUBE;-55;125
            TL082MJG;CDIP;JG;8;TUBE;-55;125
            TL082MJGB;CDIP;JG;8;TUBE;-55;125
            TL084ACD;SOIC;D;14;NONE;0;70
            TL084ACDR;SOIC;D;14;TR;0;70
            TL084ACN;PDIP;N;14;TUBE;0;70
            TL084ACNSR;SOP;NS;14;TR;0;70
            TL084BCDR;SOIC;D;14;TR;0;70
            TL084BCN;PDIP;N;14;TUBE;0;70
            TL084CDR;SOIC;D;14;TR;0;70
            TL084CN;PDIP;N;14;TUBE;0;70
            TL084CNSR;SOP;NS;14;TR;0;70
            TL084CPW;TSSOP;PW;14;NONE;0;70
            TL084CPWR;TSSOP;PW;14;TR;0;70
            TL084HIDR;SOIC;D;14;TR;-40;125
            TL084HIPWR;TSSOP;PW;14;TR;-40;125
            TL084IDR;SOIC;D;14;TR;-40;85
            TL084IN;PDIP;N;14;TUBE;-40;85
            TL084MFK;LCCC;FK;20;TUBE;-55;125
            TL084MFKB;LCCC;FK;20;TUBE;-55;125
            TL084MJ;CDIP;J;14;TUBE;-55;125
            TL084MJB;CDIP;J;14;TUBE;-55;125
            TL084QD;SOIC;D;14;NONE;-40;125
            TL084QDR;SOIC;D;14;TR;-40;125
            """;

    static final String NE5532 = """
            NE5532ADR;SOIC;D;8;TR;0;70
            NE5532AP;PDIP;P;8;TUBE;0;70
            NE5532APSR;SO;PS;8;TR;0;70
            NE5532D;SOIC;D;8;NONE;0;70
            NE5532DR;SOIC;D;8;TR;0;70
            NE5532P;PDIP;P;8;TUBE;0;70
            NE5532PSR;SO;PS;8;TR;0;70
            SA5532AD;SOIC;D;8;NONE;-40;85
            SA5532ADR;SOIC;D;8;TR;-40;85
            SA5532AP;PDIP;P;8;TUBE;-40;85
            SA5532D;SOIC;D;8;NONE;-40;85
            SA5532DR;SOIC;D;8;TR;-40;85
            SA5532P;PDIP;P;8;TUBE;-40;85
            """;

    static final String NE5534 = """
            NE5534AD;SOIC;D;8;NONE;0;70
            NE5534ADR;SOIC;D;8;TR;0;70
            NE5534AP;PDIP;P;8;TUBE;0;70
            NE5534D;SOIC;D;8;NONE;0;70
            NE5534DR;SOIC;D;8;TR;0;70
            NE5534P;PDIP;P;8;TUBE;0;70
            SA5534AD;SOIC;D;8;NONE;-40;85
            SA5534ADR;SOIC;D;8;TR;-40;85
            SA5534AP;PDIP;P;8;TUBE;-40;85
            SA5534D;SOIC;D;8;NONE;-40;85
            SA5534DR;SOIC;D;8;TR;-40;85
            SA5534P;PDIP;P;8;TUBE;-40;85
            SA5534PSR;SO;PS;8;TR;-40;85
            """;

    static final String LMV = """
            LMV321IDBVR;SOT-23;DBV;5;TR;-40;125
            LMV321IDBVT;SOT-23;DBV;5;TR;-40;125
            LMV321IDCKR;SC70;DCK;5;TR;-40;125
            LMV321IDCKT;SC70;DCK;5;TR;-40;125
            LMV324ID;SOIC;D;14;NONE;-40;125
            LMV324IDR;SOIC;D;14;TR;-40;125
            LMV324IPWR;TSSOP;PW;14;TR;-40;125
            LMV324QD;SOIC;D;14;NONE;-40;125
            LMV324QDR;SOIC;D;14;TR;-40;125
            LMV324QPW;TSSOP;PW;14;NONE;-40;125
            LMV324QPWR;TSSOP;PW;14;TR;-40;125
            LMV358ID;SOIC;D;8;NONE;-40;125
            LMV358IDDUR;VSSOP;DDU;8;NONE;-40;125
            LMV358IDGKR;VSSOP;DGK;8;TR;-40;125
            LMV358IDR;SOIC;D;8;TR;-40;125
            LMV358IPW;TSSOP;PW;8;NONE;-40;125
            LMV358IPWR;TSSOP;PW;8;TR;-40;125
            LMV358QD;SOIC;D;8;NONE;-40;125
            LMV358QDDUR;VSSOP;DDU;8;NONE;-40;125
            LMV358QDGKR;VSSOP;DGK;8;TR;-40;125
            LMV358QDR;SOIC;D;8;TR;-40;125
            LMV358QPWR;TSSOP;PW;8;TR;-40;125
            """;

    static final String OP07 = """
            OP07CD;SOIC;D;8;NONE;0;70
            OP07CDR;SOIC;D;8;TR;0;70
            OP07CP;PDIP;P;8;TUBE;0;70
            OP07DD;SOIC;D;8;TUBE;0;70
            OP07DDR;SOIC;D;8;TR;0;70
            OP07DP;PDIP;P;8;TUBE;0;70
            """;
}
