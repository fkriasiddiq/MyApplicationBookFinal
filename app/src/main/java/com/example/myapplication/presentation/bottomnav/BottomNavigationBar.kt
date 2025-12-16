package com.example.myapplication.presentation.bottomnav

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector // Import penting untuk Vector
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.PrimaryBlue

enum class BottomNavItem {
    HOME,
    ALERT,
    ADD,
    SEARCH,
    PROFILE,
    REPORT
}

@Composable
fun BottomNavigationBar(
    currentRoute: BottomNavItem = BottomNavItem.HOME,
    onItemClick: (BottomNavItem) -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Ukuran komponen
    val barHeight = 70.dp
    val fabSize = 56.dp
    val cutoutRadius = 40.dp 

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight + (fabSize / 2)) 
    ) {
        // 1. BACKGROUND PUTIH (Curve Shape)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .align(Alignment.BottomCenter)
                .shadow(
                    elevation = 8.dp,
                    shape = CustomBottomBarShape(cutoutRadius.value, fabSize.value),
                    clip = false
                )
                .background(
                    color = Color.White,
                    shape = CustomBottomBarShape(cutoutRadius.value, fabSize.value)
                )
        ) {
            // 2. ROW ICON
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                // KIRI
                NavIcon(
                    // Menggunakan Icons.Rounded agar lebih modern daripada Icons.Default
                    icon = Icons.Rounded.Home, 
                    isSelected = currentRoute == BottomNavItem.HOME,
                    onClick = { onItemClick(BottomNavItem.HOME) }
                )
                NavIcon(
                    icon = Icons.Rounded.Warning, // Atau Icons.Rounded.Notifications
                    isSelected = currentRoute == BottomNavItem.ALERT,
                    onClick = { onItemClick(BottomNavItem.ALERT) }
                )

                // SPACER TENGAH (non-clickable)
                Box(
                    modifier = Modifier
                        .size(fabSize)
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) { /* Do nothing - prevent accidental clicks */ }
                ) 

                // KANAN
                NavIcon(
                    icon = Icons.Rounded.Search,
                    isSelected = currentRoute == BottomNavItem.SEARCH,
                    onClick = { onItemClick(BottomNavItem.SEARCH) }
                )
                NavIcon(
                    icon = Icons.Rounded.Person,
                    isSelected = currentRoute == BottomNavItem.PROFILE,
                    onClick = { onItemClick(BottomNavItem.PROFILE) }
                )
            }
        }

        // 3. FLOATING ACTION BUTTON (ADD)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 10.dp)
                .size(fabSize)
                .clip(RoundedCornerShape(18.dp))
                .background(PrimaryBlue)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { onItemClick(BottomNavItem.ADD) },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add",
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
fun NavIcon(
    icon: ImageVector, // Mengubah parameter dari Int (Res) ke ImageVector
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Icon(
        imageVector = icon, // Menggunakan imageVector
        contentDescription = null,
        tint = if (isSelected) PrimaryBlue else Color(0xFFBDBDBD), // Warna abu-abu lebih soft untuk yang tidak aktif
        modifier = modifier
            .size(30.dp) // Ukuran sedikit diperbesar agar jelas
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() }
    )
}

// --- SHAPE LOGIC (TETAP SAMA) ---
class CustomBottomBarShape(
    private val cutoutRadius: Float,
    private val fabSize: Float
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path().apply {
            val center = size.width / 2f
            val curveStart = center - (fabSize * 1.2f) 
            val curveEnd = center + (fabSize * 1.2f)
            
            moveTo(0f, 0f)
            lineTo(curveStart, 0f)
            cubicTo(
                x1 = center - (fabSize * 0.5f), y1 = 0f, 
                x2 = center - (fabSize * 0.5f), y2 = fabSize * 0.6f, 
                x3 = center, y3 = fabSize * 0.6f 
            )
            cubicTo(
                x1 = center + (fabSize * 0.5f), y1 = fabSize * 0.6f, 
                x2 = center + (fabSize * 0.5f), y2 = 0f, 
                x3 = curveEnd, y3 = 0f
            )
            lineTo(size.width, 0f)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        return Outline.Generic(path)
    }
}