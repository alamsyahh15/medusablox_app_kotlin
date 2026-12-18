package com.example.medusablox.util

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

/** Public contact info, same as constants/landing-pages.ts on the website. */
object StoreContact {
    const val TITLE = "MedusaBlox"
    const val SUPPORT_WA = "6285157606767"
    const val SUPPORT_WA_FORMATTED = "+62 851-5760-6767"
    const val SUPPORT_EMAIL = "medusianblox@gmail.com"
    const val DISCORD_URL = "https://discord.com/invite/Afs5b76ejR"
    const val ROBLOX_COMMUNITIES_URL = "https://www.roblox.com/communities"
    const val ROBLOX_CREATOR_HUB_URL = "https://create.roblox.com/dashboard/creations"

    fun whatsAppUrl(message: String? = null): String =
        if (message.isNullOrBlank()) "https://wa.me/$SUPPORT_WA"
        else "https://wa.me/$SUPPORT_WA?text=${Uri.encode(message)}"
}

fun Context.openUrl(url: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, "Tidak ada aplikasi untuk membuka link", Toast.LENGTH_SHORT).show()
    }
}

fun Context.sendEmail(to: String) {
    try {
        startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$to")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, "Tidak ada aplikasi email", Toast.LENGTH_SHORT).show()
    }
}

fun Context.copyToClipboard(label: String, text: String) {
    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(this, "$label disalin", Toast.LENGTH_SHORT).show()
}

fun Context.toast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
