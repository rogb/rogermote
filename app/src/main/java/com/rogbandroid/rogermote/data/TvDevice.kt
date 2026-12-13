package com.rogbandroid.rogermote.data

data class TvDevice(
    val ipAddress: String,
    val friendlyName: String,
    val modelName: String? = null,
    val uniqueId: String? = null,
    val alias: String = "",
    val macAddress: String = "",
)

internal fun String.isValidMacAddress(): Boolean =
    replace(":", "", ignoreCase = true)
        .replace("-", "", ignoreCase = true)
        .matches(Regex("[0-9A-Fa-f]{12}"))
