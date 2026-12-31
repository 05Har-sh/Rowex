package com.example.rowex.domain.model

import java.util.Locale

fun usernameFromName(name: String): String =
    name.trim().lowercase(Locale.ROOT).filter(Char::isLetterOrDigit)
