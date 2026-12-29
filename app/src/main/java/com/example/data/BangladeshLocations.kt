package com.example.data

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class DistrictLocation(
    val nameBn: String,
    val nameEn: String,
    val divisionBn: String,
    val latitude: Double,
    val longitude: Double,
)

object BangladeshLocations {
    val SYLHET = DistrictLocation("সিলেট", "Sylhet", "সিলেট বিভাগ", 24.8949, 91.8687)
    val DHAKA = DistrictLocation("ঢাকা", "Dhaka", "ঢাকা বিভাগ", 23.8103, 90.4125)

    // Default to Sylhet as specified
    val DEFAULT: DistrictLocation = SYLHET

    val allDistricts: List<DistrictLocation> = listOf(
        // সিলেট বিভাগ
        SYLHET,
        DistrictLocation("মৌলভীবাজার", "Moulvibazar", "সিলেট বিভাগ", 24.4829, 91.7774),
        DistrictLocation("হবিগঞ্জ", "Habiganj", "সিলেট বিভাগ", 24.3749, 91.4155),
        DistrictLocation("সুনামগঞ্জ", "Sunamganj", "সিলেট বিভাগ", 25.0658, 91.3950),
        // ঢাকা বিভাগ
        DHAKA,
        DistrictLocation("গাজীপুর", "Gazipur", "ঢাকা বিভাগ", 23.9999, 90.4203),
        DistrictLocation("নারায়ণগঞ্জ", "Narayanganj", "ঢাকা বিভাগ", 23.6238, 90.5000),
        DistrictLocation("টাঙ্গাইল", "Tangail", "ঢাকা বিভাগ", 24.2513, 89.9167),
        DistrictLocation("ফরিদপুর", "Faridpur", "ঢাকা বিভাগ", 23.6071, 89.8429),
        DistrictLocation("কিশোরগঞ্জ", "Kishoreganj", "ঢাকা বিভাগ", 24.4449, 90.7766),
        DistrictLocation("মানিকগঞ্জ", "Manikganj", "ঢাকা বিভাগ", 23.8644, 90.0047),
        DistrictLocation("মুন্সীগঞ্জ", "Munshiganj", "ঢাকা বিভাগ", 23.5422, 90.5305),
        DistrictLocation("নরসিংদী", "Narsingdi", "ঢাকা বিভাগ", 23.9322, 90.7151),
        DistrictLocation("মাদারীপুর", "Madaripur", "ঢাকা বিভাগ", 23.1641, 90.1897),
        DistrictLocation("গোপালগঞ্জ", "Gopalganj", "ঢাকা বিভাগ", 23.0051, 89.8266),
        DistrictLocation("রাজবাড়ী", "Rajbari", "ঢাকা বিভাগ", 23.7574, 89.6445),
        DistrictLocation("শরীয়তপুর", "Shariatpur", "ঢাকা বিভাগ", 23.2423, 90.4348),
        // চট্টগ্রাম বিভাগ
        DistrictLocation("চট্টগ্রাম", "Chattogram", "চট্টগ্রাম বিভাগ", 22.3569, 91.7832),
        DistrictLocation("কুমিল্লা", "Cumilla", "চট্টগ্রাম বিভাগ", 23.4607, 91.1809),
        DistrictLocation("কক্সবাজার", "Cox's Bazar", "চট্টগ্রাম বিভাগ", 21.4272, 92.0058),
        DistrictLocation("ব্রাহ্মণবাড়িয়া", "Brahmanbaria", "চট্টগ্রাম বিভাগ", 23.9571, 91.1119),
        DistrictLocation("নোয়াখালী", "Noakhali", "চট্টগ্রাম বিভাগ", 22.8696, 91.0994),
        DistrictLocation("ফেনী", "Feni", "চট্টগ্রাম বিভাগ", 23.0159, 91.3976),
        DistrictLocation("চাঁদপুর", "Chandpur", "চট্টগ্রাম বিভাগ", 23.2333, 90.6713),
        DistrictLocation("লক্ষ্মীপুর", "Lakshmipur", "চট্টগ্রাম বিভাগ", 22.9425, 90.8411),
        DistrictLocation("রাঙ্গামাটি", "Rangamati", "চট্টগ্রাম বিভাগ", 22.6533, 92.1789),
        DistrictLocation("বান্দরবান", "Bandarban", "চট্টগ্রাম বিভাগ", 22.1953, 92.2184),
        DistrictLocation("খাগড়াছড়ি", "Khagrachhari", "চট্টগ্রাম বিভাগ", 23.1193, 91.9847),
        // রাজশাহী বিভাগ
        DistrictLocation("রাজশাহী", "Rajshahi", "রাজশাহী বিভাগ", 24.3745, 88.6042),
        DistrictLocation("বগুড়া", "Bogura", "রাজশাহী বিভাগ", 24.8465, 89.3776),
        DistrictLocation("পাবনা", "Pabna", "রাজশাহী বিভাগ", 24.0064, 89.2372),
        DistrictLocation("সিরাজগঞ্জ", "Sirajganj", "রাজশাহী বিভাগ", 24.4534, 89.7007),
        DistrictLocation("নাটোর", "Natore", "রাজশাহী বিভাগ", 24.4206, 89.0006),
        DistrictLocation("নওগাঁ", "Naogaon", "রাজশাহী বিভাগ", 24.7936, 88.9318),
        DistrictLocation("চাঁপাইনবাবগঞ্জ", "Chapainawabganj", "রাজশাহী বিভাগ", 24.5965, 88.2775),
        DistrictLocation("জয়পুরহাট", "Joypurhat", "রাজশাহী বিভাগ", 25.0968, 89.0227),
        // খুলনা বিভাগ
        DistrictLocation("খুলনা", "Khulna", "খুলনা বিভাগ", 22.8456, 89.5403),
        DistrictLocation("যশোর", "Jashore", "খুলনা বিভাগ", 23.1664, 89.2081),
        DistrictLocation("কুষ্টিয়া", "Kushtia", "খুলনা বিভাগ", 23.9013, 89.1205),
        DistrictLocation("সাতক্ষীরা", "Satkhira", "খুলনা বিভাগ", 22.7185, 89.0705),
        DistrictLocation("বাগেরহাট", "Bagerhat", "খুলনা বিভাগ", 22.6516, 89.7859),
        DistrictLocation("ঝিনাইদহ", "Jhenaidah", "খুলনা বিভাগ", 23.5448, 89.1539),
        DistrictLocation("চুয়াডাঙ্গা", "Chuadanga", "খুলনা বিভাগ", 23.6402, 88.8418),
        DistrictLocation("মাগুরা", "Magura", "খুলনা বিভাগ", 23.4873, 89.4199),
        DistrictLocation("মেহেরপুর", "Meherpur", "খুলনা বিভাগ", 23.7622, 88.6318),
        DistrictLocation("নড়াইল", "Narail", "খুলনা বিভাগ", 23.1725, 89.5127),
        // বরিশাল বিভাগ
        DistrictLocation("বরিশাল", "Barishal", "বরিশাল বিভাগ", 22.7010, 90.3535),
        DistrictLocation("পটুয়াখালী", "Patuakhali", "বরিশাল বিভাগ", 22.3596, 90.3299),
        DistrictLocation("ভোলা", "Bhola", "বরিশাল বিভাগ", 22.6859, 90.6482),
        DistrictLocation("পিরোজপুর", "Pirojpur", "বরিশাল বিভাগ", 22.5841, 89.9720),
        DistrictLocation("বরগুনা", "Barguna", "বরিশাল বিভাগ", 22.0953, 90.1121),
        DistrictLocation("ঝালকাঠি", "Jhalokati", "বরিশাল বিভাগ", 22.6406, 90.1987),
        // রংপুর বিভাগ
        DistrictLocation("রংপুর", "Rangpur", "রংপুর বিভাগ", 25.7439, 89.2752),
        DistrictLocation("দিনাজপুর", "Dinajpur", "রংপুর বিভাগ", 25.6217, 88.6354),
        DistrictLocation("গাইবান্ধা", "Gaibandha", "রংপুর বিভাগ", 25.3288, 89.5281),
        DistrictLocation("কুড়িগ্রাম", "Kurigram", "রংপুর বিভাগ", 25.8054, 89.6362),
        DistrictLocation("লালমনিরহাট", "Lalmonirhat", "রংপুর বিভাগ", 25.9165, 89.4532),
        DistrictLocation("নীলফামারী", "Nilphamari", "রংপুর বিভাগ", 25.9318, 88.8560),
        DistrictLocation("পঞ্চগড়", "Panchagarh", "রংপুর বিভাগ", 26.3411, 88.5542),
        DistrictLocation("ঠাকুরগাঁও", "Thakurgaon", "রংপুর বিভাগ", 26.0337, 88.4617),
        // ময়মনসিংহ বিভাগ
        DistrictLocation("ময়মনসিংহ", "Mymensingh", "ময়মনসিংহ বিভাগ", 24.7471, 90.4203),
        DistrictLocation("জামালপুর", "Jamalpur", "ময়মনসিংহ বিভাগ", 24.9375, 89.9378),
        DistrictLocation("নেত্রকোণা", "Netrokona", "ময়মনসিংহ বিভাগ", 24.8709, 90.7279),
        DistrictLocation("শেরপুর", "Sherpur", "ময়মনসিংহ বিভাগ", 25.0205, 90.0153),
    )

    fun isInsideBangladesh(latitude: Double, longitude: Double): Boolean =
        latitude in 20.5..26.7 && longitude in 87.9..92.8

    fun findNearest(latitude: Double, longitude: Double): DistrictLocation? {
        if (!isInsideBangladesh(latitude, longitude)) return null
        return allDistricts.minByOrNull { haversineKm(latitude, longitude, it.latitude, it.longitude) }
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        return r * 2 * atan2(sqrt(a), sqrt(1 - a))
    }
}
