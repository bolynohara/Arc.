package com.example.features.finance

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class SavingsCategory(
    val index: Int,
    val label: String,
    val defaultGoalName: String,
    val suggestedTarget: Long,
    val icon: ImageVector,
    val accent: Color
)

object SavingsCategories {
    val all: List<SavingsCategory> = listOf(
        SavingsCategory(0, "Lainnya", "", 0L, Icons.Rounded.Savings, Color(0xFF0D9488)),
        SavingsCategory(1, "Beli Motor", "Beli Motor", 25_000_000L, Icons.Rounded.TwoWheeler, Color(0xFF0284C7)),
        SavingsCategory(2, "Beli Rumah", "Beli Rumah / DP", 150_000_000L, Icons.Rounded.Home, Color(0xFF059669)),
        SavingsCategory(3, "Menikah", "Dana Menikah", 50_000_000L, Icons.Rounded.Favorite, Color(0xFFEC4899)),
        SavingsCategory(4, "Beli Mobil", "Beli Mobil / DP", 100_000_000L, Icons.Rounded.DirectionsCar, Color(0xFF6366F1)),
        SavingsCategory(5, "Umroh / Haji", "Tabungan Umroh", 35_000_000L, Icons.Rounded.Mosque, Color(0xFF0F766E)),
        SavingsCategory(6, "Pendidikan", "Dana Pendidikan", 20_000_000L, Icons.Rounded.School, Color(0xFF2563EB)),
        SavingsCategory(7, "Liburan", "Dana Liburan", 10_000_000L, Icons.Rounded.Flight, Color(0xFFF59E0B)),
        SavingsCategory(8, "Gadget", "Beli Gadget", 8_000_000L, Icons.Rounded.Smartphone, Color(0xFF8B5CF6)),
        SavingsCategory(9, "Dana Darurat", "Dana Darurat", 15_000_000L, Icons.Rounded.Shield, Color(0xFFEF4444)),
        SavingsCategory(10, "Kurban", "Dana Kurban", 3_500_000L, Icons.Rounded.VolunteerActivism, Color(0xFF10B981))
    )

    val quickTemplates: List<SavingsCategory> = listOf(
        all[1], // Beli Motor
        all[2], // Beli Rumah
        all[3], // Menikah
        all[4], // Beli Mobil
        all[5], // Umroh / Haji
        all[9], // Dana Darurat
        all[10] // Kurban
    )

    fun fromIndex(index: Int): SavingsCategory = all.firstOrNull { it.index == index } ?: all.first()
}
