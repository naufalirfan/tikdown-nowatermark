package com.mas.tikdown.util

import android.content.ClipboardManager
import android.content.Context

fun Context.getTikTokLinkFromClipboard(): String? {
    val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
    val text = cm.primaryClip?.getItemAt(0)?.text?.toString()?.trim() ?: return null
    return if (text.contains("tiktok.com", ignoreCase = true) || text.contains("vt.tiktok", ignoreCase = true)) text else null
}
fun isValidTikTokUrl(s: String): Boolean =
    s.contains("tiktok.com", true) || s.contains("vt.tiktok", true) || s.contains("vm.tiktok", true)
