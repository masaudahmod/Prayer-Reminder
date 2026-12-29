package com.example.data.quran

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class QuranRepository(context: Context) {

    private val cacheDir = File(context.filesDir, "quran_cache").apply {
        if (!exists()) mkdirs()
    }
    private val surahListCacheFile = File(cacheDir, "surah_list.json")

    fun getCachedSurahNumbers(): Set<Int> {
        return cacheDir.listFiles()
            ?.mapNotNull { file ->
                val match = Regex("^surah_(\\d+)\\.json$").matchEntire(file.name)
                match?.groupValues?.get(1)?.toIntOrNull()
            }
            ?.toSet()
            ?: emptySet()
    }

    suspend fun fetchSurahList(forceRefresh: Boolean = false): Result<Pair<List<SurahSummary>, Boolean>> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (!forceRefresh && surahListCacheFile.exists() && surahListCacheFile.length() > 100) {
                    val cachedJson = surahListCacheFile.readText(Charsets.UTF_8)
                    val parsed = parseSurahList(cachedJson)
                    if (parsed.isNotEmpty()) {
                        return@runCatching parsed to true
                    }
                }

                val jsonText = httpGet("https://api.alquran.cloud/v1/surah")
                val parsed = parseSurahList(jsonText)
                if (parsed.isEmpty()) {
                    throw IllegalStateException("সূরার তালিকা পাওয়া যায়নি")
                }
                surahListCacheFile.writeText(jsonText, Charsets.UTF_8)
                parsed to false
            }.recoverCatching { error ->
                // Fall back to cache if network failed during forced refresh
                if (surahListCacheFile.exists() && surahListCacheFile.length() > 100) {
                    val parsed = parseSurahList(surahListCacheFile.readText(Charsets.UTF_8))
                    if (parsed.isNotEmpty()) {
                        return@recoverCatching parsed to true
                    }
                }
                throw error
            }
        }

    suspend fun fetchSurahDetail(
        summary: SurahSummary,
        forceRefresh: Boolean = false,
    ): Result<SurahDetail> = withContext(Dispatchers.IO) {
        val file = File(cacheDir, "surah_${summary.number}.json")
        runCatching {
            if (!forceRefresh && file.exists() && file.length() > 100) {
                val parsed = parseSurahDetail(file.readText(Charsets.UTF_8), summary, fromCache = true)
                if (parsed.ayahs.isNotEmpty()) {
                    return@runCatching parsed
                }
            }

            val url = "https://api.alquran.cloud/v1/surah/${summary.number}/editions/quran-uthmani,bn.bengali"
            val jsonText = httpGet(url)
            val parsed = parseSurahDetail(jsonText, summary, fromCache = false)
            if (parsed.ayahs.isEmpty()) {
                throw IllegalStateException("আয়াতসমূহ লোড করা যায়নি")
            }
            file.writeText(jsonText, Charsets.UTF_8)
            parsed
        }.recoverCatching { error ->
            if (file.exists() && file.length() > 100) {
                val parsed = parseSurahDetail(file.readText(Charsets.UTF_8), summary, fromCache = true)
                if (parsed.ayahs.isNotEmpty()) {
                    return@recoverCatching parsed
                }
            }
            throw error
        }
    }

    private fun httpGet(urlString: String): String {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 12_000
            readTimeout = 15_000
            setRequestProperty("Accept", "application/json")
        }
        return try {
            val code = connection.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("সার্ভার থেকে ত্রুটি পাওয়া গেছে (HTTP $code)")
            }
            connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun parseSurahList(jsonText: String): List<SurahSummary> {
        val root = JSONObject(jsonText)
        val dataArray = root.getJSONArray("data")
        val list = ArrayList<SurahSummary>(dataArray.length())
        for (i in 0 until dataArray.length()) {
            val obj = dataArray.getJSONObject(i)
            val number = obj.getInt("number")
            val englishName = obj.getString("englishName")
            val englishTranslation = obj.optString("englishNameTranslation", "")
            val banglaInfo = QuranBanglaMetadata.get(number, englishName, englishTranslation)
            list.add(
                SurahSummary(
                    number = number,
                    arabicName = obj.getString("name"),
                    englishName = englishName,
                    englishTranslation = englishTranslation,
                    banglaName = banglaInfo.nameBn,
                    banglaMeaning = banglaInfo.meaningBn,
                    revelationType = obj.optString("revelationType", "Meccan"),
                    numberOfAyahs = obj.getInt("numberOfAyahs"),
                ),
            )
        }
        return list
    }

    private fun parseSurahDetail(
        jsonText: String,
        summary: SurahSummary,
        fromCache: Boolean,
    ): SurahDetail {
        val root = JSONObject(jsonText)
        val editions = root.getJSONArray("data")
        val arabicEdition = editions.getJSONObject(0)
        val banglaEdition = if (editions.length() > 1) editions.getJSONObject(1) else null

        val arabicAyahs = arabicEdition.getJSONArray("ayahs")
        val banglaAyahs = banglaEdition?.getJSONArray("ayahs")

        val ayahs = ArrayList<AyahItem>(arabicAyahs.length())
        for (i in 0 until arabicAyahs.length()) {
            val arObj = arabicAyahs.getJSONObject(i)
            val bnObj = banglaAyahs?.optJSONObject(i)
            val numberInSurah = arObj.getInt("numberInSurah")
            val globalNumber = arObj.getInt("number")
            var arText = arObj.getString("text").trim()

            // For Surahs 2..114 (except Surah 9), AlQuran Cloud prepends Bismillah inside Ayah 1.
            // Strip it cleanly so our dedicated Bismillah header doesn't duplicate it.
            if (summary.number != 1 && summary.number != 9 && numberInSurah == 1) {
                arText = stripLeadingBismillah(arText)
            }

            val bnText = bnObj?.optString("text", "")?.trim().orEmpty()
            ayahs.add(
                AyahItem(
                    numberInSurah = numberInSurah,
                    globalAyahNumber = globalNumber,
                    arabicText = arText,
                    banglaText = bnText,
                ),
            )
        }

        return SurahDetail(summary = summary, ayahs = ayahs, fromCache = fromCache)
    }

    private fun stripLeadingBismillah(text: String): String {
        val candidates = listOf(
            "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
            "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            "بِسْمِ اللهِ الرَّحْمٰنِ الرَّحِيْمِ",
        )
        for (prefix in candidates) {
            if (text.startsWith(prefix)) {
                return text.removePrefix(prefix).trim()
            }
        }
        return text
    }
}
