package com.indianbrains.seermaithamizh.voice

sealed interface VoiceState {
    data object Idle : VoiceState
    data object Listening : VoiceState
    data class Partial(val text: String) : VoiceState
    data class Result(val text: String) : VoiceState
    data class Error(val code: Int, val message: String) : VoiceState
    data object PermissionDenied : VoiceState
}