package com.anhnn.android_netspot.utils

fun Long.toReadableSpeed(): String{
    val kb = this/1024.0
    val mb = this/1024.0

    return when {
        mb >= 1.0 -> String.format("%.2f MB/s", mb)
        kb >= 1.0 -> String.format("%.1f KB/s", kb)
        else -> "$this B/s"
    }
}