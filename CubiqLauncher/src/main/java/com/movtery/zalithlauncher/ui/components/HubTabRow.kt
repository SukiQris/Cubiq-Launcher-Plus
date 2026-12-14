package com.movtery.zalithlauncher.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.ui.sound.MinecraftSoundHelper
import com.movtery.zalithlauncher.ui.theme.CubiqCustomizationManager
import com.movtery.zalithlauncher.ui.theme.MinecraftFontFamily

private const val SLOTS = 8

/**
 * Compact tab header shared by every screen (same look as the Download Hub tabs).
 * In landscape every button takes 1/[SLOTS] of the row width, so tabs are the same size on
 * every screen; the row scrolls when there are more than [SLOTS] tabs.
 */
@Composable
fun HubTabRow(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (labels.isEmpty()) return
    //横屏下每个按钮固定占 1/8 行宽，与下载中心一致，所有页面标签大小相同
    val fillRow = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    val customState = CubiqCustomizationManager.state
    val accent = remember(customState.themePackId, customState.accentId, customState.customAccentHex) {
        customState.resolveColors().accent
    }
    val accentDark = lerp(accent, Color.Black, 0.55f)
    val accentLight = lerp(accent, Color.White, 0.25f)
    val accentMid = lerp(accent, Color.Black, 0.28f)
    val accentDeep = lerp(accent, Color.Black, 0.42f)
    val shape = RoundedCornerShape(4.dp)

    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF18181A))
            .padding(horizontal = if (fillRow) 5.dp else 8.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(if (fillRow) 0.dp else 6.dp)
    ) {
        itemsIndexed(labels) { index, label ->
            val isSelected = index == selectedIndex
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()

            val outerBorder = if (isSelected) accentDark else Color(0xFF38383C)
            val topHighlight = if (isSelected) {
                if (isPressed) accentDark else accentLight
            } else {
                if (isPressed) Color(0xFF1E1E22) else Color(0xFF3E3E44)
            }
            val bottomShadow = if (isSelected) {
                if (isPressed) accentLight else accentDark
            } else {
                if (isPressed) Color(0xFF3E3E44) else Color(0xFF141416)
            }
            val bgGradient = if (isSelected) {
                if (isPressed) listOf(accentDeep, accentDark) else listOf(accentMid, accentDeep)
            } else {
                if (isPressed) listOf(Color(0xFF1A1A1E), Color(0xFF161618))
                else listOf(Color(0xFF2A2A2E), Color(0xFF202024))
            }

            Box(
                modifier = if (fillRow) {
                    Modifier.fillParentMaxWidth(1f / SLOTS).padding(horizontal = 3.dp)
                } else Modifier
            ) {
                Box(
                    modifier = Modifier
                        .then(if (fillRow) Modifier.fillMaxWidth() else Modifier)
                        .offset { IntOffset(0, if (isPressed) 2 else 0) }
                        .clip(shape)
                        .border(BorderStroke(1.dp, outerBorder), shape)
                        .background(Brush.verticalGradient(bgGradient))
                        .drawWithContent {
                            drawContent()
                            val highlightThick = 2.dp.toPx()
                            val shadowThick = 2.5.dp.toPx()
                            drawRect(
                                color = topHighlight,
                                topLeft = Offset(0.5f, 0.5f),
                                size = Size(size.width - 1f, highlightThick)
                            )
                            drawRect(
                                color = bottomShadow,
                                topLeft = Offset(0.5f, size.height - shadowThick),
                                size = Size(size.width - 1f, shadowThick)
                            )
                        }
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = {
                                MinecraftSoundHelper.playClickSound()
                                onSelect(index)
                            }
                        )
                        .padding(horizontal = if (fillRow) 4.dp else 12.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Color.White else Color(0xFFCCCCCC),
                        fontFamily = MinecraftFontFamily,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            shadow = Shadow(
                                color = if (isSelected) accentDark else Color.Black,
                                offset = Offset(1.5f, 1.5f),
                                blurRadius = 0f
                            )
                        )
                    )
                }
            }
        }
    }
}
