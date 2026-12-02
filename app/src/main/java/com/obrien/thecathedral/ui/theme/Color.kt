package com.obrien.thecathedral.ui.theme

import androidx.compose.ui.graphics.Color

// ── Canonical palette ─────────────────────────────────────────
val MonasteryBlack = Color(0xFF09090B)
val CathedralGold = Color(0xFFD4AF37)
val MonasticGold = Color(0xFFD4AF37)
val ChampagneGold = Color(0xFFF7E7CE)
val AntiqueGold = Color(0xFF7A5C12)
val ObsidianCard = Color(0xFF121215)
val Bronze = Color(0xFF8B7355)
val Parchment = Color(0xFFF5F0E8)
val MutedStone = Color(0xFFA89880)
val RitualSuccess = Color(0xFF2E7D32)
val RitualMiss = Color(0xFF7D2E2E)

// NOTE: these names predate the token system (see CathedralColors.kt).
// They resolve to the DARK palette values and remain for compatibility
// with screens not yet migrated to LocalCathedralColors. New code should
// use LocalCathedralColors.current instead.
