package com.movtery.zalithlauncher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.TextToolbar
import androidx.compose.ui.platform.TextToolbarStatus
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.theme.MinecraftFontFamily

private val MenuBg = Color(0xFF2C2C2E)
private val MenuBorder = Color(0xFF3F3F42)
private val MenuHighlight = Color(0xFF1473E6)
private val MenuShape = RoundedCornerShape(6.dp)

/** 菜单容器：圆角深色面板（风格参考 FTB App / Windows 11 右键菜单） */
@Composable
fun McMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 0.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = modifier.widthIn(min = 210.dp),
        offset = offset,
        shape = MenuShape,
        containerColor = MenuBg,
        tonalElevation = 0.dp,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, MenuBorder),
        content = content
    )
}

/** 菜单分组标题，例如 "Tools" / "Danger" */
@Composable
fun McMenuHeader(text: String) {
    Text(
        text = text,
        color = Color(0xFF9A9AA0),
        fontFamily = MinecraftFontFamily,
        fontSize = 10.sp,
        modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 2.dp)
    )
}

/** 菜单项：图标 + 文字，按下时高亮为蓝色 */
@Composable
fun McMenuItem(
    text: String,
    iconRes: Int,
    modifier: Modifier = Modifier,
    danger: Boolean = false,
    trailingChevron: Boolean = false,
    chevronRotation: Float = 0f,
    indent: Boolean = false,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 1.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (pressed) MenuHighlight else Color.Transparent)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(start = if (indent) 26.dp else 10.dp, end = 10.dp)
            .height(34.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = if (danger && !pressed) Color(0xFFFF6B6B) else Color.White,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = text,
            color = if (danger && !pressed) Color(0xFFFF6B6B) else Color.White,
            fontFamily = MinecraftFontFamily,
            fontSize = 12.sp,
            modifier = Modifier.weight(1f),
            maxLines = 1
        )
        if (trailingChevron) {
            Icon(
                painter = painterResource(R.drawable.ic_keyboard_arrow_right),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp).rotate(chevronRotation)
            )
        }
    }
}

/** 子菜单（如 "Open..."）：点击后在下方展开子项 */
@Composable
fun McMenuSubmenu(
    text: String,
    iconRes: Int,
    content: @Composable ColumnScope.() -> Unit
) {
    var open by remember { mutableStateOf(false) }
    McMenuItem(
        text = text,
        iconRes = iconRes,
        trailingChevron = true,
        chevronRotation = if (open) 90f else 0f,
        onClick = { open = !open }
    )
    if (open) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

/**
 * 文本选择工具栏：使用与上述菜单相同的样式（类似 Windows 记事本的右键菜单：
 * 剪切 / 复制 / 粘贴 / 全选）
 */
private class McTextToolbar : TextToolbar {
    var rect by mutableStateOf<Rect?>(null)
    var onCopy: (() -> Unit)? = null
    var onPaste: (() -> Unit)? = null
    var onCut: (() -> Unit)? = null
    var onSelectAll: (() -> Unit)? = null

    override val status: TextToolbarStatus
        get() = if (rect != null) TextToolbarStatus.Shown else TextToolbarStatus.Hidden

    override fun showMenu(
        rect: Rect,
        onCopyRequested: (() -> Unit)?,
        onPasteRequested: (() -> Unit)?,
        onCutRequested: (() -> Unit)?,
        onSelectAllRequested: (() -> Unit)?
    ) {
        onCopy = onCopyRequested
        onPaste = onPasteRequested
        onCut = onCutRequested
        onSelectAll = onSelectAllRequested
        this.rect = rect
    }

    override fun hide() {
        rect = null
    }
}

@Composable
private fun McTextToolbarPopup(toolbar: McTextToolbar) {
    val rect = toolbar.rect ?: return
    val provider = remember(rect) {
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize
            ): IntOffset {
                val x = (anchorBounds.left + rect.left.toInt())
                    .coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0))
                val above = anchorBounds.top + rect.top.toInt() - popupContentSize.height - 12
                val y = if (above >= 0) above else anchorBounds.top + rect.bottom.toInt() + 12
                return IntOffset(x, y)
            }
        }
    }
    Popup(
        popupPositionProvider = provider,
        properties = PopupProperties(focusable = false, clippingEnabled = false)
    ) {
        Surface(
            shape = MenuShape,
            color = MenuBg,
            border = BorderStroke(1.dp, MenuBorder),
            shadowElevation = 8.dp
        ) {
            Column(modifier = Modifier.widthIn(min = 170.dp).padding(vertical = 4.dp)) {
                toolbar.onCut?.let { act ->
                    McMenuItem("Cut", R.drawable.ic_cut) { act(); toolbar.hide() }
                }
                toolbar.onCopy?.let { act ->
                    McMenuItem("Copy", R.drawable.ic_content_copy_filled) { act(); toolbar.hide() }
                }
                toolbar.onPaste?.let { act ->
                    McMenuItem("Paste", R.drawable.ic_paste) { act(); toolbar.hide() }
                }
                toolbar.onSelectAll?.let { act ->
                    McMenuItem("Select all", R.drawable.ic_select_all) { act(); toolbar.hide() }
                }
            }
        }
    }
}

/** 在根部提供自定义的文本选择工具栏 */
@Composable
fun ProvideMcTextToolbar(content: @Composable () -> Unit) {
    val toolbar = remember { McTextToolbar() }
    CompositionLocalProvider(LocalTextToolbar provides toolbar) {
        content()
        McTextToolbarPopup(toolbar)
    }
}
