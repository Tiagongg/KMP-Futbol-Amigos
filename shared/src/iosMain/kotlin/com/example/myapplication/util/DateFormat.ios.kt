package com.example.myapplication.util

import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.timeIntervalSince1970

actual fun formatMatchDate(millis: Long): String {
    val formatter = NSDateFormatter().apply {
        dateFormat = "d MMM yyyy, HH:mm"
        locale = NSLocale(localeIdentifier = "es_ES")
    }
    val date = NSDate(timeIntervalSince1970 = millis / 1000.0)
    return formatter.stringFromDate(date) ?: ""
}
