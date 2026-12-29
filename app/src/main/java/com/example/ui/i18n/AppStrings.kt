package com.example.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.LayoutDirection

enum class AppLanguage(val code: String, val label: String, val direction: LayoutDirection) {
    AR("ar", "العربية", LayoutDirection.Rtl),
    EN("en", "English", LayoutDirection.Ltr)
}

val LocalAppLanguage = compositionLocalOf { AppLanguage.AR }

@Composable
fun tr(ar: String, en: String): String =
    if (LocalAppLanguage.current == AppLanguage.AR) ar else en
