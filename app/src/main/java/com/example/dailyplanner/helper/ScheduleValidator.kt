package com.example.dailyplanner.helper

private val TIME_HH_MM_REGEX = Regex("^([01]\\d|2[0-3]):([0-5]\\d)$")

fun validateDailySchedule(
    wakeTime: String,
    sleepTime: String,
    productiveStart: String,
    productiveEnd: String
): String? {
    val times = listOf(wakeTime, sleepTime, productiveStart, productiveEnd)
    if (times.any { !TIME_HH_MM_REGEX.matches(it) }) {
        return "Format jam harus HH:mm (contoh: 06:00, 22:00)."
    }

    return when {
        sleepTime <= wakeTime ->
            "Jam tidur harus lebih besar dari jam bangun."
        productiveEnd <= productiveStart ->
            "Jam selesai produktif harus lebih besar dari jam mulai produktif."
        productiveStart < wakeTime ->
            "Jam mulai produktif tidak boleh lebih awal dari jam bangun."
        productiveEnd > sleepTime ->
            "Jam selesai produktif tidak boleh melewati jam tidur."
        else -> null
    }
}
