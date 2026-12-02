package com.chaidukan.stock.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class Tab(val icon: ImageVector)

private val tabs = listOf(
    Tab(Icons.Default.Home),
    Tab(Icons.AutoMirrored.Filled.List),
    Tab(Icons.Default.DateRange),
    Tab(Icons.Default.Settings),
)

@Composable
fun BottomBar(selected: Int, onSelect: (Int) -> Unit) {
    val s = LocalStrings.current
    val labels = listOf(s.home, s.allItems, s.history, s.setting)
    Surface(
        color = Color.White,
        shadowElevation = 8.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Row(Modifier.navigationBarsPadding().height(72.dp)) {
            tabs.forEachIndexed { index, tab ->
                val active = index == selected
                val tint = if (active) Blue else Ink
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onSelect(index) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        Modifier
                            .width(56.dp)
                            .height(3.dp)
                            .background(
                                if (active) Blue else Color.Transparent,
                                RoundedCornerShape(bottomStart = 3.dp, bottomEnd = 3.dp),
                            )
                    )
                    Spacer(Modifier.height(10.dp))
                    Icon(tab.icon, contentDescription = labels[index], tint = tint)
                    Spacer(Modifier.height(4.dp))
                    Text(labels[index], color = tint, fontSize = 13.sp)
                }
            }
        }
    }
}
