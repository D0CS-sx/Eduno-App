package com.eduno.utils

object Extensions {
    // Example extension
    fun String.capitalizeFirst(): String {
        return this.replaceFirstChar { it.uppercaseChar() }
    }
}