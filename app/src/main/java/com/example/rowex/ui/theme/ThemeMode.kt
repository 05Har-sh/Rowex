package com.example.rowex.ui.theme

fun shouldUseDarkTheme(themeMode: String, systemIsDark: Boolean): Boolean =
    when (themeMode.lowercase()) {
        "light" -> false
        "system" -> systemIsDark
        else -> true
    }
