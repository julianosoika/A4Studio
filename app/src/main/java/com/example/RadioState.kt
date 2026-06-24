package com.example

import androidx.compose.ui.graphics.Color

sealed interface PlayerState {
    object Stopped : PlayerState
    object Buffering : PlayerState
    object Playing : PlayerState
    object Paused : PlayerState
    data class Error(val message: String) : PlayerState
}

enum class ThemeSkin(
    val themeName: String,
    val primaryColor: Color,
    val accentColor: Color,
    val backgroundColor: Color,
    val cardColor: Color,
    val textColor: Color
) {
    NeonWave(
        themeName = "Neon Lime",
        primaryColor = Color(0xFFA3E635), // Vibrant Lime Green
        accentColor = Color(0xFF39FF14),  // Neon Lime Accent
        backgroundColor = Color(0xFF000000), // Pitch Black
        cardColor = Color(0xFF141712),       // Extremely Dark Matte Black with a hint of lime depth
        textColor = Color(0xFFF8FAFC)
    ),
    Cyberpunk(
        themeName = "Cyberpunk Red",
        primaryColor = Color(0xFFFF2E93), // Hot Pink
        accentColor = Color(0xFFFFD700),  // Yellow Gold
        backgroundColor = Color(0xFF1A0B2E), // Deep Violet
        cardColor = Color(0xFF2E1B4E),       // Medium Violet
        textColor = Color(0xFFFFF0FA)
    ),
    EmeraldTech(
        themeName = "Emerald Gold",
        primaryColor = Color(0xFF10B981), // Emerald
        accentColor = Color(0xFFF59E0B),  // Amber
        backgroundColor = Color(0xFF064E3B), // Deep Forest Green
        cardColor = Color(0xFF065F46),       // Medium Green
        textColor = Color(0xFFECFDF5)
    ),
    CosmicSlate(
        themeName = "Cosmic Slate",
        primaryColor = Color(0xFF6366F1), // Indigo
        accentColor = Color(0xFFEC4899),  // Pink
        backgroundColor = Color(0xFF020617), // Deep Obsidian
        cardColor = Color(0xFF0F172A),       // Slate
        textColor = Color(0xFFF8FAFC)
    )
}

data class ChatMessage(
    val id: String,
    val senderName: String,
    val text: String,
    val timestamp: String,
    val isUser: Boolean = false,
    val isDJ: Boolean = false
)

data class ScheduledProgram(
    val time: String,
    val title: String,
    val description: String,
    val isCurrent: Boolean = false
)

enum class SoundFXType(val displayName: String) {
    Laser("Laser FX"),
    Coin("Duplo Beep"),
    Airhorn("Buzina DJ"),
    Alarm("Sirene")
}
