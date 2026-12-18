package com.example.medusablox.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ID_LOCALE: Locale = Locale.forLanguageTag("id-ID")

fun Long.grouped(): String = NumberFormat.getIntegerInstance(ID_LOCALE).format(this)

/** 735000 -> "Rp 735.000" */
fun Long.rupiah(): String = "Rp ${grouped()}"

/** 1470000 -> "1.470K" (price list style on the website) */
fun Long.rupiahShort(): String = if (this >= 1000) "${(this / 1000).grouped()}K" else grouped()

/** 5000 -> "5K", 1500 -> "1.500" */
fun Long.robuxShort(): String = if (this >= 1000 && this % 1000 == 0L) "${(this / 1000).grouped()}K" else grouped()

fun Long.formatDateTime(): String = SimpleDateFormat("dd MMM yyyy · HH:mm", ID_LOCALE).format(Date(this))

fun Long.formatShortDate(): String = SimpleDateFormat("dd MMM", ID_LOCALE).format(Date(this))

fun String.initials(): String {
    val clean = trim()
    if (clean.isEmpty()) return "?"
    return clean.take(2).uppercase()
}
