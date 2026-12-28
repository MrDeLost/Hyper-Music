package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.QueueMusic
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.MainTab
import com.example.data.model.UiThemeStyle
import com.example.i18n.LocalHyperStrings
import com.example.ui.theme.AuroraBlue
import com.example.ui.theme.AuroraPink
import com.example.ui.theme.AuroraViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun FloatingNavBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalHyperStrings.current
    val isMorphism = LocalUiThemeStyle.current == UiThemeStyle.MORPHISM
    val tabs = listOf(
        Triple(MainTab.LIBRARY, strings.tabLibrary, "tab_library"),
        Triple(MainTab.PLAYLISTS, strings.tabPlaylists, "tab_playlists")
    )

    val activePillBrush = remember(isMorphism) {
        if (isMorphism) {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.28f),
                    AuroraViolet.copy(alpha = 0.36f),
                    AuroraPink.copy(alpha = 0.26f)
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    AuroraBlue.copy(alpha = 0.38f),
                    AuroraViolet.copy(alpha = 0.48f),
                    AuroraPink.copy(alpha = 0.34f)
                )
            )
        }
    }

    FloatingGlassPill(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .testTag("floating_nav_bar"),
        shape = RoundedCornerShape(32.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp)
        ) {
            val pillWidth = maxWidth / tabs.size
            val selectedIndex = tabs.indexOfFirst { it.first == selectedTab }.coerceAtLeast(0)
            val indicatorOffset by animateDpAsState(
                targetValue = pillWidth * selectedIndex,
                animationSpec = spring(
                    dampingRatio = 0.80f,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "nav_pill_offset"
            )

            // Active sliding pill with crisp liquid glass rim in Morphism mode
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(pillWidth)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(27.dp))
                    .background(activePillBrush)
                    .then(
                        if (isMorphism) {
                            Modifier.border(
                                width = 1.dp,
                                brush = LiquidGlassBorderBrush,
                                shape = RoundedCornerShape(27.dp)
                            )
                        } else {
                            Modifier
                        }
                    )
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { (tab, label, tag) ->
                    val isSelected = tab == selectedTab
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) TextPrimary else TextSecondary,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "nav_tint_$tag"
                    )
                    val icon = when (tab) {
                        MainTab.LIBRARY -> if (isSelected) Icons.Rounded.LibraryMusic else Icons.Outlined.LibraryMusic
                        MainTab.PLAYLISTS -> if (isSelected) Icons.Rounded.QueueMusic else Icons.Outlined.QueueMusic
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(27.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = androidx.compose.material3.ripple(color = Color.White.copy(alpha = 0.18f)),
                                onClick = { onSelectTab(tab) }
                            )
                            .testTag(tag),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = contentColor,
                            modifier = Modifier.size(21.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
