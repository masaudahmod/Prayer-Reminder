package com.example.data.quran

enum class ReadingMode(val labelBn: String) {
    BOTH("আরবি + বাংলা"),
    ARABIC_ONLY("শুধু আরবি"),
    BANGLA_ONLY("শুধু বাংলা");

    companion object {
        fun fromName(name: String?): ReadingMode =
            entries.firstOrNull { it.name == name } ?: BOTH
    }
}

data class SurahSummary(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val englishTranslation: String,
    val banglaName: String,
    val banglaMeaning: String,
    val revelationType: String, // "Meccan" or "Medinan"
    val numberOfAyahs: Int,
) {
    val isMeccan: Boolean get() = revelationType.equals("Meccan", ignoreCase = true)
    val revelationLabelBn: String get() = if (isMeccan) "মক্কি" else "মাদানি"
}

data class AyahItem(
    val numberInSurah: Int,
    val globalAyahNumber: Int,
    val arabicText: String,
    val banglaText: String,
) {
    val audioUrl: String
        get() = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/$globalAyahNumber.mp3"
}

data class SurahDetail(
    val summary: SurahSummary,
    val ayahs: List<AyahItem>,
    val fromCache: Boolean,
)

data class LastReadBookmark(
    val surahNumber: Int,
    val surahNameBn: String,
    val surahNameEn: String,
    val surahNameAr: String,
    val ayahNumber: Int,
    val totalAyahs: Int,
)

data class QuranReaderSettings(
    val readingMode: ReadingMode = ReadingMode.BOTH,
    val arabicFontSizeSp: Float = 26f,
    val banglaFontSizeSp: Float = 16f,
    val lastRead: LastReadBookmark? = null,
)
