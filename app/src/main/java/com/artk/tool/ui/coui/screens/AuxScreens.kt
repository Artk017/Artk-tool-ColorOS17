package com.artk.tool.ui.coui.screens

import androidx.compose.foundation.combinedClickable
import com.artk.tool.ui.coui.ModeSelectRow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Alignment
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.animation.AnimatedContent
import com.artk.tool.ui.coui.CouiMotion
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itos.coui.layout.Divider
import com.itos.coui.switch.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.artk.tool.core.ThemePrefs
import com.artk.tool.ui.coui.ArtkIcons
import com.artk.tool.ui.coui.CouiDivider
import com.artk.tool.ui.coui.CouiGroup
import com.artk.tool.ui.coui.CouiPage
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Group
import com.itos.coui.layout.Item
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text

@Composable
fun UiSettingsScreen(padding: PaddingValues, tick: MutableIntState) {
    val context = LocalContext.current
    var revision by remember { mutableIntStateOf(0) }
    @Suppress("UNUSED_VARIABLE") val revisionRead = revision + tick.intValue

    val colorMode = ThemePrefs.colorMode(context)
    val style = ThemePrefs.style(context)
    val lang = ThemePrefs.language(context)
    val animMs = com.artk.tool.core.UiPrefs.animMs(context)
    val animOptions = listOf("关闭", "快速", "标准", "舒缓")
    val animValues = listOf(0, 160, 250, 300)
    val animIndex = animValues.indexOf(animMs).takeIf { it >= 0 } ?: 2
    val dark = ThemePrefs.isDark(context)

    CouiPage(padding, scrollKey = "ui_settings") {
        CouiGroup(title = "实时预览") {
            UiPreviewFrame(
                styleName = ThemePrefs.STYLES[style],
                dark = dark,
                animMs = animMs
            )
        }

        CouiGroup(title = "外观") {
            ModeSelectRow("颜色模式", ThemePrefs.COLOR_MODES[colorMode], ThemePrefs.COLOR_MODES.toList(), colorMode, ArtkIcons.Contrast) {
                ThemePrefs.setColorMode(context, it)
                revision++
                tick.intValue++
            }
            CouiDivider()
            ModeSelectRow("主题风格", ThemePrefs.STYLES[style], ThemePrefs.STYLES.toList(), style, ArtkIcons.Palette) {
                ThemePrefs.setStyle(context, it)
                revision++
                tick.intValue++
            }
            CouiDivider()
            val languageChoice = (lang - ThemePrefs.LANG_SIMPLIFIED).coerceIn(0, ThemePrefs.LANGUAGES.lastIndex)
            ModeSelectRow("界面语言", ThemePrefs.LANGUAGES[languageChoice], ThemePrefs.LANGUAGES.toList(), languageChoice, ArtkIcons.Language) {
                ThemePrefs.setLanguage(context, it + ThemePrefs.LANG_SIMPLIFIED)
                revision++
                tick.intValue++
                com.artk.tool.ui.ThemeActivity.applyLanguage(context)
            }
        }

        CouiGroup(title = "页面切换") {
            ModeSelectRow(
                title = "切换动画",
                value = animOptions[animIndex],
                options = animOptions,
                currentIndex = animIndex,
                icon = ArtkIcons.Tune
            ) {
                com.artk.tool.core.UiPrefs.setAnimMs(context, animValues[it])
                revision++
                tick.intValue++
            }
        }
    }
}

/** 当前首页的缩略预览：信息头、真实模块状态行与 COUI 底栏保持同一结构。 */
@Composable
private fun UiPreviewFrame(
    styleName: String,
    dark: Boolean,
    animMs: Int
) {
    val context = LocalContext.current
    val colors = CouiPageDefaults.themeColors()
    val masterOn = com.artk.tool.core.ModulePrefs.isMasterEnabled(context)
    val serviceReady = com.artk.tool.core.ModulePrefs.isRemoteReady
    val rootGranted = com.artk.tool.core.RunGate.isRootGranted(context)
    val stateKey = "$styleName-$dark-$animMs-$masterOn-$serviceReady-$rootGranted"

    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(colors.background)
            .border(1.dp, colors.divider, RoundedCornerShape(24.dp))
            .padding(12.dp)
    ) {
        AnimatedContent(
            targetState = stateKey,
            transitionSpec = { CouiMotion.pageTransform(CouiMotion.Direction.Tab, animMs) },
            label = "currentHomePreview"
        ) {
            Column(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = com.artk.tool.ui.coui.L10n.of(LocalContext.current, "Artk Tool"), kind = CouiTextKind.TopBar, color = colors.title)
                    Spacer(Modifier.weight(1f))
                    Text(text = com.artk.tool.ui.coui.L10n.of(LocalContext.current, "$styleName · ${if (dark) "深色" else "浅色"}"), kind = CouiTextKind.ItemSummary, color = colors.summary)
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth()
                        .background(colors.card, RoundedCornerShape(18.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(ArtkIcons.Apps, null, Modifier.size(40.dp), tint = colors.accent)
                    Spacer(Modifier.size(12.dp))
                    Column {
                        Text(text = com.artk.tool.ui.coui.L10n.of(LocalContext.current, "Artk Tool"), kind = CouiTextKind.ItemTitle, color = colors.title)
                        Text(text = com.artk.tool.ui.coui.L10n.of(LocalContext.current, "v${com.artk.tool.BuildConfig.VERSION_NAME} · ${if (masterOn) "模块已生效" else "模块已关闭"}"), kind = CouiTextKind.ItemSummary, color = colors.summary)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Group(title = "模块状态", colors = colors) {
                    Item(
                        icon = { Icon(ArtkIcons.Apps, null, Modifier.size(20.dp), tint = colors.accent) },
                        summary = { Text(text = com.artk.tool.ui.coui.L10n.of(LocalContext.current, if (masterOn) "已启用 · 功能开关生效中" else "已关闭 · 所有功能暂停"), kind = CouiTextKind.ItemSummary, color = colors.summary) },
                        trailing = { Switch(checked = masterOn, onCheckedChange = null, enabled = false) }
                    ) { Text(text = com.artk.tool.ui.coui.L10n.of(LocalContext.current, "模块总开关"), kind = CouiTextKind.ItemTitle, color = colors.title) }
                    Divider()
                    Item(
                        icon = { Icon(ArtkIcons.Shield, null, Modifier.size(20.dp), tint = colors.accent) },
                        trailing = { Text(text = com.artk.tool.ui.coui.L10n.of(LocalContext.current, if (serviceReady || rootGranted) "已授权" else "未授权"), kind = CouiTextKind.ItemValue, color = colors.summary) }
                    ) { Text(text = com.artk.tool.ui.coui.L10n.of(LocalContext.current, "Root 授权"), kind = CouiTextKind.ItemTitle, color = colors.title) }
                    Divider()
                    Item(
                        icon = { Icon(ArtkIcons.Module, null, Modifier.size(20.dp), tint = colors.accent) },
                        trailing = { Text(text = com.artk.tool.ui.coui.L10n.of(LocalContext.current, if (serviceReady) "已激活" else "未激活"), kind = CouiTextKind.ItemValue, color = colors.summary) }
                    ) { Text(text = com.artk.tool.ui.coui.L10n.of(LocalContext.current, "LSPosed 状态"), kind = CouiTextKind.ItemTitle, color = colors.title) }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(colors.card)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        "功能" to ArtkIcons.Apps,
                        "主页" to ArtkIcons.Home,
                        "搜索" to ArtkIcons.Search,
                        "设置" to ArtkIcons.Settings
                    ).forEachIndexed { index, (label, icon) ->
                        val selected = index == 1
                        Column(
                            Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (selected) colors.accent.copy(alpha = 0.12f) else androidx.compose.ui.graphics.Color.Transparent)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(icon, null, Modifier.size(18.dp), tint = if (selected) colors.accent else colors.summary)
                            Text(text = com.artk.tool.ui.coui.L10n.of(LocalContext.current, label), kind = CouiTextKind.ItemSummary, color = if (selected) colors.accent else colors.summary)
                        }
                    }
                }
            }
        }
    }
}

/** 并排工具卡：图标 + 文字，整卡可点。 */
@Composable
private fun ToolCard(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = CouiPageDefaults.themeColors()
    Column(
        modifier
            .height(62.dp)
            .background(colors.card, RoundedCornerShape(12.dp))
            .combinedClickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(19.dp), tint = colors.accent)
        Spacer(Modifier.size(3.dp))
        Text(text = com.artk.tool.ui.coui.L10n.of(LocalContext.current, label), kind = CouiTextKind.ItemSummary, color = colors.title)
    }
}





