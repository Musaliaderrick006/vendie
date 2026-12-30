package com.musalia.vendie.core.ui

import android.app.Activity
import android.content.Context
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.musalia.vendie.core.common.Tr
import java.util.Locale

private const val PREFS = "vendie_settings"
private const val KEY_LANGUAGE = "language"

/** The saved choice, or the phone's own language the first time. */
fun loadLanguage(context: Context) {
    val phone = if (Locale.getDefault().language == "sw") "sw" else "en"
    Tr.language = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .getString(KEY_LANGUAGE, phone) ?: phone
}

@Composable
fun LanguageSwitch(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    OutlinedButton(
        modifier = modifier,
        onClick = {
            val next = if (Tr.language == "sw") "en" else "sw"
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_LANGUAGE, next).apply()
            Tr.language = next
            (context as? Activity)?.recreate()
        }
    ) {
        // Written in the other language so it can always be found.
        Text(if (Tr.language == "sw") "Change to English" else "Badili kwa Kiswahili")
    }
}
