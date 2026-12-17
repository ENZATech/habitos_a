package com.enzatech.habitos.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object HabitOSShapeTokens {
    val Chip = RoundedCornerShape(8.dp)
    val Button = RoundedCornerShape(14.dp)
    val Card = RoundedCornerShape(16.dp)
    val BottomSheet = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
}

object HabitOSSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
}

val HabitOSShapes = Shapes(
    extraSmall = HabitOSShapeTokens.Chip,
    small = HabitOSShapeTokens.Chip,
    medium = HabitOSShapeTokens.Button,
    large = HabitOSShapeTokens.Card,
    extraLarge = HabitOSShapeTokens.BottomSheet,
)
