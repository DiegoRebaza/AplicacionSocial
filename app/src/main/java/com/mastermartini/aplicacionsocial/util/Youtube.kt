package com.mastermartini.aplicacionsocial.util

private val YOUTUBE_REGEX =
    Regex("(?:youtube\\.com/(?:watch\\?v=|embed/|shorts/)|youtu\\.be/)([a-zA-Z0-9_-]{11})")

fun extraerIdYouTube(url: String): String? =
    YOUTUBE_REGEX.find(url)?.groupValues?.get(1)