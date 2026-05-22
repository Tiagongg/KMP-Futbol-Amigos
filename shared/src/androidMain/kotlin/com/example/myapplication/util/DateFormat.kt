package com.example.myapplication.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val matchDateFormat = SimpleDateFormat("d MMM yyyy, HH:mm", Locale("es", "ES"))

actual fun formatMatchDate(millis: Long): String = matchDateFormat.format(Date(millis))
