package com.afrouzi.mycard.data.bank

import com.afrouzi.mycard.util.CardFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IranianBanksTest {

    private val expectedBins = mapOf(
        "melli" to listOf("603799", "170019"),
        "sepah" to listOf("589210"),
        "post" to listOf("627760"),
        "tosee_saderat" to listOf("627648", "207177"),
        "sanat" to listOf("627961"),
        "keshavarzi" to listOf("603770", "639217"),
        "maskan" to listOf("628023"),
        "tosee_taavon" to listOf("502908"),
        "eghtesad" to listOf("627412"),
        "parsian" to listOf("622106", "627884", "639194"),
        "karafarin" to listOf("627488", "502910"),
        "saman" to listOf("621986"),
        "blu" to listOf("62198618", "62198619"),
        "pasargad" to listOf("502229", "639347"),
        "wepad" to listOf("50222915"),
        "sarmayeh" to listOf("639607"),
        "sina" to listOf("639346"),
        "refah" to listOf("589463"),
        "saderat" to listOf("603769", "903769"),
        "mellat" to listOf("610433", "991975"),
        "tejarat" to listOf("627353", "585983"),
        "shahr" to listOf("502806", "504706"),
        "dey" to listOf("502938"),
        "ayandeh" to listOf("636214"),
        "iran_zamin" to listOf("505785"),
        "gardeshgari" to listOf("505416", "505426"),
        "khavarmiane" to listOf("585947", "505809"),
        "mehr_iran" to listOf("606373"),
        "resalat" to listOf("504172"),
        "melal" to listOf("606256"),
        "hekmat" to listOf("636949"),
        "ghavamin" to listOf("639599"),
        "ansar" to listOf("627381"),
        "mehr_eghtesad" to listOf("639370"),
        "kosar" to listOf("505801"),
        "noor" to listOf("507677"),
        "tosee" to listOf("628157"),
        "markazi" to listOf("636795", "636797"),
        "venezuela" to listOf("581874"),
    )

    @Test
    fun binsAreUniqueAcrossBanks() {
        val seen = mutableMapOf<String, String>()
        IranianBanks.all.forEach { bank ->
            bank.bins.forEach { bin ->
                val previous = seen.put(bin, bank.id)
                assertTrue("BIN $bin is used by both ${previous} and ${bank.id}", previous == null)
            }
        }
    }

    @Test
    fun everyPublishedBinDetectsItsBank() {
        expectedBins.forEach { (bankId, bins) ->
            assertEquals(bins, IranianBanks.findById(bankId).bins)
            bins.forEach { bin ->
                val pan = bin.padEnd(16, '0')
                assertEquals(bankId, IranianBanks.detectFromCardNumber(pan).id)
            }
        }
    }

    @Test
    fun mellatIsNotGhavamin() {
        assertEquals("mellat", IranianBanks.detectFromCardNumber("6104332211445566").id)
        assertEquals("mellat", IranianBanks.detectFromCardNumber("9919750011223344").id)
        assertEquals("ghavamin", IranianBanks.detectFromCardNumber("6395990011223344").id)
        assertEquals("mellat", IranianBanks.detectFromCardNumber("6104-3322-1144-5566").id)
    }

    @Test
    fun persianAndArabicDigitsMatchAsciiBins() {
        assertEquals("mellat", IranianBanks.detectFromCardNumber("۶۱۰۴۳۳۲۲۱۱۴۴۵۵۶۶").id)
        assertEquals("ghavamin", IranianBanks.detectFromCardNumber("٦٣٩٥٩٩٠٠١١٢٢٣٣٤٤").id)
        assertEquals("6104332211445566", CardFormat.onlyDigits("۶۱۰۴۳۳۲۲۱۱۴۴۵۵۶۶"))
    }

    @Test
    fun longerNeoPrefixesBeatParentBank() {
        assertEquals("blu", IranianBanks.detectFromCardNumber("6219861812345678").id)
        assertEquals("blu", IranianBanks.detectFromCardNumber("6219861912345678").id)
        assertEquals("saman", IranianBanks.detectFromCardNumber("6219860012345678").id)
        assertEquals("wepad", IranianBanks.detectFromCardNumber("5022291512345678").id)
        assertEquals("pasargad", IranianBanks.detectFromCardNumber("5022290012345678").id)
    }

    @Test
    fun mergedBanksKeepHistoricalIdentity() {
        assertEquals("sepah", IranianBanks.findById("ghavamin").parentId)
        assertEquals("sepah", IranianBanks.findById("ansar").parentId)
        assertEquals("sepah", IranianBanks.findById("hekmat").parentId)
        assertEquals("sepah", IranianBanks.findById("mehr_eghtesad").parentId)
        assertEquals("sepah", IranianBanks.findById("kosar").parentId)
        assertEquals("melli", IranianBanks.findById("noor").parentId)
        assertEquals("melal", IranianBanks.findById("tosee").parentId)
        assertEquals("ghavamin", IranianBanks.detectFromCardNumber("6395991234567890").id)
        assertEquals("ansar", IranianBanks.detectFromCardNumber("6273811234567890").id)
        assertEquals("sepah", IranianBanks.detectFromCardNumber("5892101234567890").id)
    }

    @Test
    fun unknownPrefixAndUnverifiedSepahBin() {
        assertEquals("unknown", IranianBanks.detectFromCardNumber("1234567890123456").id)
        assertEquals("unknown", IranianBanks.detectFromCardNumber("6049321234567890").id)
        assertEquals("unknown", IranianBanks.detectFromCardNumber("61043").id)
    }

    @Test
    fun keshavarziAndSaderatAreNotSwapped() {
        assertEquals("keshavarzi", IranianBanks.detectFromCardNumber("6037701234567890").id)
        assertEquals("saderat", IranianBanks.detectFromCardNumber("6037691234567890").id)
    }
}
