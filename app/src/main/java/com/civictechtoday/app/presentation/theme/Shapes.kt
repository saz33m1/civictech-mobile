package com.civictechtoday.app.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// USWDS visual style is more structural, authoritative, and square than standard Material 3
// We override the default M3 "pill" shapes for buttons and cards with tighter corners (4dp-8dp).

val UswdsShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(4.dp),      // Standard Buttons, Chips
    medium = RoundedCornerShape(4.dp),      // Cards, Dialogs
    large = RoundedCornerShape(8.dp),      // Large sheets, hero images
    extraLarge = RoundedCornerShape(8.dp)
)
