package com.afrouzi.mycard.data.bank

import com.afrouzi.mycard.R
import com.afrouzi.mycard.util.CardFormat

data class BankInfo(
    val id: String,
    val nameFa: String,
    val colorHex: Long,
    val initials: String,
    val bins: List<String> = emptyList(),
    val logoRes: Int = 0,
    val parentId: String? = null,
)

object IranianBanks {
    val all: List<BankInfo> = listOf(
        BankInfo(
            "unknown",
            "بانک نامشخص",
            0xFF64748BL,
            "بانک",
            logoRes = R.drawable.bank_logo_unknown,
        ),

        BankInfo("melli", "بانک ملی ایران", 0xFF1E3A8AL, "ملی", listOf("603799", "170019"), R.drawable.bank_logo_melli),
        BankInfo("sepah", "بانک سپه", 0xFF1D4ED8L, "سپه", listOf("589210"), R.drawable.bank_logo_sepah),
        BankInfo("post", "پست بانک", 0xFF047857L, "پست", listOf("627760"), R.drawable.bank_logo_post),
        BankInfo("tosee_saderat", "بانک توسعه صادرات ایران", 0xFF0F766EL, "ت‌ص", listOf("627648", "207177"), R.drawable.bank_logo_tosee_saderat),
        BankInfo("sanat", "بانک صنعت و معدن", 0xFF334155L, "ص‌م", listOf("627961"), R.drawable.bank_logo_sanat),
        BankInfo("keshavarzi", "بانک کشاورزی", 0xFF15803DL, "کش", listOf("603770", "639217"), R.drawable.bank_logo_keshavarzi),
        BankInfo("maskan", "بانک مسکن", 0xFFB45309L, "مس", listOf("628023"), R.drawable.bank_logo_maskan),
        BankInfo("tosee_taavon", "بانک توسعه تعاون", 0xFF0369A1L, "ت‌ت", listOf("502908"), R.drawable.bank_logo_tosee_taavon),
        BankInfo("eghtesad", "بانک اقتصاد نوین", 0xFF7C3AEDL, "ا‌ن", listOf("627412"), R.drawable.bank_logo_eghtesad),
        BankInfo("parsian", "بانک پارسیان", 0xFFB45309L, "پار", listOf("622106", "627884", "639194"), R.drawable.bank_logo_parsian),

        BankInfo("karafarin", "بانک کارآفرین", 0xFF0EA5E9L, "کار", listOf("627488", "502910"), R.drawable.bank_logo_karafarin),
        neo("hibank", "های‌بانک", "های", "karafarin", 0xFF0EA5E9L, R.drawable.bank_logo_hibank),

        BankInfo("saman", "بانک سامان", 0xFF0284C7L, "سام", listOf("621986"), R.drawable.bank_logo_saman),
        neo(
            id = "blu",
            nameFa = "بلوبانک",
            initials = "بلو",
            parentId = "saman",
            colorHex = 0xFF0EA5E9L,
            logoRes = R.drawable.bank_logo_blu,
            bins = listOf("62198618", "62198619"),
        ),

        BankInfo("pasargad", "بانک پاسارگاد", 0xFFCA8A04L, "پاس", listOf("502229", "639347"), R.drawable.bank_logo_pasargad),
        neo(
            id = "wepad",
            nameFa = "ویپاد",
            initials = "ویپ",
            parentId = "pasargad",
            colorHex = 0xFFEAB308L,
            logoRes = R.drawable.bank_logo_wepad,
            bins = listOf("50222915"),
        ),

        BankInfo("sarmayeh", "بانک سرمایه", 0xFF4F46E5L, "سر", listOf("639607"), R.drawable.bank_logo_sarmayeh),
        BankInfo("sina", "بانک سینا", 0xFF2563EBL, "سینا", listOf("639346"), R.drawable.bank_logo_sina),
        BankInfo("refah", "بانک رفاه کارگران", 0xFF1D4ED8L, "رف", listOf("589463"), R.drawable.bank_logo_refah),
        BankInfo("saderat", "بانک صادرات ایران", 0xFF1E40AFL, "صاد", listOf("603769", "903769"), R.drawable.bank_logo_saderat),
        BankInfo("mellat", "بانک ملت", 0xFFB91C1CL, "ملت", listOf("610433", "991975"), R.drawable.bank_logo_mellat),

        BankInfo("tejarat", "بانک تجارت", 0xFF1E3A8AL, "تج", listOf("627353", "585983"), R.drawable.bank_logo_tejarat),
        neo("digipay", "دیجی‌پی", "دیجی", "tejarat", 0xFFEF4056L, R.drawable.bank_logo_digipay),

        BankInfo("shahr", "بانک شهر", 0xFFBE123CL, "شهر", listOf("502806", "504706"), R.drawable.bank_logo_shahr),
        BankInfo("dey", "بانک دی", 0xFF0F766EL, "دی", listOf("502938"), R.drawable.bank_logo_dey),
        BankInfo("ayandeh", "بانک آینده", 0xFF7C2D12L, "آی", listOf("636214"), R.drawable.bank_logo_ayandeh),
        BankInfo("iran_zamin", "بانک ایران زمین", 0xFF0369A1L, "ا‌ز", listOf("505785"), R.drawable.bank_logo_iran_zamin),
        BankInfo("gardeshgari", "بانک گردشگری", 0xFFC2410CL, "گرد", listOf("505416", "505426"), R.drawable.bank_logo_gardeshgari),

        BankInfo("khavarmiane", "بانک خاورمیانه", 0xFF0F172AL, "خا", listOf("585947", "505809"), R.drawable.bank_logo_khavarmiane),
        neo("bankino", "بانکینو", "کینو", "khavarmiane", 0xFF0D9488L, R.drawable.bank_logo_bankino),

        BankInfo("mehr_iran", "بانک قرض‌الحسنه مهر ایران", 0xFF15803DL, "مهر", listOf("606373"), R.drawable.bank_logo_mehr_iran),
        neo("banket", "بانکت", "کت", "mehr_iran", 0xFF16A34AL, R.drawable.bank_logo_banket),

        BankInfo("resalat", "بانک قرض‌الحسنه رسالت", 0xFF0369A1L, "رس", listOf("504172"), R.drawable.bank_logo_resalat),

        BankInfo("melal", "موسسه اعتباری ملل", 0xFF7C3AEDL, "ملل", listOf("606256"), R.drawable.bank_logo_melal),
        neo("metabank", "متابانک", "متا", "melal", 0xFF7C3AEDL, R.drawable.bank_logo_metabank),

        BankInfo("hekmat", "بانک حکمت ایرانیان", 0xFF1E40AFL, "حک", listOf("636949"), R.drawable.bank_logo_hekmat, "sepah"),
        BankInfo("ghavamin", "بانک قوامین", 0xFF166534L, "قو", listOf("639599"), R.drawable.bank_logo_ghavamin, "sepah"),
        BankInfo("ansar", "بانک انصار", 0xFFB45309L, "انص", listOf("627381"), R.drawable.bank_logo_ansar, "sepah"),
        BankInfo("mehr_eghtesad", "بانک مهر اقتصاد", 0xFF15803DL, "م‌ا", listOf("639370"), R.drawable.bank_logo_mehr_eghtesad, "sepah"),
        BankInfo("kosar", "موسسه اعتباری کوثر", 0xFFB91C1CL, "کوثر", listOf("505801"), R.drawable.bank_logo_kosar, "sepah"),
        BankInfo("noor", "موسسه اعتباری نور", 0xFF0369A1L, "نور", listOf("507677"), R.drawable.bank_logo_noor, "melli"),
        BankInfo("tosee", "موسسه اعتباری توسعه", 0xFF0F766EL, "توس", listOf("628157"), R.drawable.bank_logo_tosee, "melal"),
        BankInfo("markazi", "بانک مرکزی", 0xFF1E3A8AL, "مرک", listOf("636795", "636797"), R.drawable.bank_logo_markazi),
        BankInfo("venezuela", "بانک مشترک ایران و ونزوئلا", 0xFFB91C1CL, "وِن", listOf("581874"), R.drawable.bank_logo_venezuela),

        BankInfo("wallgold", "وال‌گلد", 0xFFC9A227L, "وال", logoRes = R.drawable.bank_logo_wallgold),
    )

    private val byId = all.associateBy { it.id }

    fun findById(id: String): BankInfo = byId[id] ?: all.first()

    fun detectFromCardNumber(digits: String): BankInfo {
        val clean = CardFormat.onlyDigits(digits)
        if (clean.length < 6) return all.first()
        return all
            .asSequence()
            .flatMap { bank -> bank.bins.asSequence().map { bin -> bin to bank } }
            .filter { (bin, _) -> clean.startsWith(bin) }
            .maxByOrNull { (bin, _) -> bin.length }
            ?.second
            ?: all.first()
    }

    /**
     * Banks without a BIN of their own can never be detected from a number, so a stored id like
     * that is always the user's own choice and must win over the BIN.
     */
    fun isManualOnly(id: String): Boolean = findById(id).let { it.id != "unknown" && it.bins.isEmpty() }

    /** The bank to show for a saved card: a manual-only choice, then the BIN, then the stored id. */
    fun resolve(cardNumber: String, storedId: String): BankInfo {
        if (isManualOnly(storedId)) return findById(storedId)
        return detectFromCardNumber(cardNumber).takeIf { it.id != "unknown" } ?: findById(storedId)
    }

    private fun neo(
        id: String,
        nameFa: String,
        initials: String,
        parentId: String,
        colorHex: Long,
        logoRes: Int = 0,
        bins: List<String> = emptyList(),
    ) = BankInfo(
        id = id,
        nameFa = nameFa,
        colorHex = colorHex,
        initials = initials,
        bins = bins,
        logoRes = logoRes,
        parentId = parentId,
    )
}
