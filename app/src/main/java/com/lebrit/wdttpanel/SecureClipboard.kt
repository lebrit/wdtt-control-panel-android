package com.lebrit.wdttpanel

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.PersistableBundle

/** Explicit clipboard action; Android 13+ suppresses the preview of secrets. */
internal fun copySensitiveText(context: Context, text: String) {
    val clip = ClipData.newPlainText("WDTT", text)
    clip.description.extras = PersistableBundle().apply {
        putBoolean("android.content.extra.IS_SENSITIVE", true)
    }
    context.getSystemService(ClipboardManager::class.java).setPrimaryClip(clip)
}
