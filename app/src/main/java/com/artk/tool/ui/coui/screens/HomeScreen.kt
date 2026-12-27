package com.artk.tool.ui.coui.screens

import com.artk.tool.ui.coui.rememberAppIcons
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.MutableIntState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.res.painterResource
import com.artk.tool.BuildConfig
import com.artk.tool.R
import com.artk.tool.update.UpdateChecker
import com.artk.tool.core.ModulePrefs
import com.artk.tool.ui.coui.ArtkIcons
import com.artk.tool.ui.coui.CouiDivider
import com.artk.tool.ui.coui.CouiGroup
import com.artk.tool.ui.coui.CouiPage
import com.artk.tool.ui.coui.NavState
import com.artk.tool.ui.coui.NavRow
import com.artk.tool.ui.coui.SwitchRow
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Item
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text

@Composable
fun HomeScreen(padding: PaddingValues, nav: NavState, tick: MutableIntState, rootGranted: Boolean) {
    val context = LocalContext.current
    @Suppress("UNUSED_VARIABLE") val revision = tick.intValue
    // 模块激活状态由 libxposed 服务连接驱动（LuckyTool 同款），连接可能在组合后才完成
    var serviceReady by remember { mutableStateOf(ModulePrefs.isRemoteReady) }
    DisposableEffect(Unit) {
        val cb: (Boolean) -> Unit = { serviceReady = it }
        ModulePrefs.addOnReadyCallback(cb)
        onDispose { ModulePrefs.removeOnReadyCallback(cb) }
    }
    val masterOn = ModulePrefs.isMasterEnabled(context)
    val colors = CouiPageDefaults.themeColors()
    // 亮屏充电功率：读投票器生效上限换算瓦数。su 只能跑在 IO 线程，5 秒刷新一次。
    var chargeLimit by remember { mutableStateOf<com.artk.tool.core.ChargeLimitController.Snapshot?>(null) }
    LaunchedEffect(Unit) {
        while (isActive) {
            chargeLimit = withContext(Dispatchers.IO) {
                com.artk.tool.core.ChargeLimitController.readSnapshot(context)
            }
            delay(2000L)
        }
    }

    // 本软件真实图标：走进程级缓存 + 后台解码，组合阶段不阻塞动画首帧
    val appPkgs = remember { listOf(context.packageName) }
    val appIcon = rememberAppIcons(appPkgs)[context.packageName]?.icon

    CouiPage(padding, scrollKey = "home") {
        // 本软件信息头（紧凑卡片，带真实图标）
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .background(colors.card, RoundedCornerShape(18.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val icon = appIcon
            if (icon != null) {
                Image(icon, contentDescription = "Artk Tool 图标", modifier = Modifier.size(48.dp))
            } else {
                Icon(ArtkIcons.Apps, contentDescription = null, modifier = Modifier.size(48.dp), tint = colors.accent)
            }
            Spacer(Modifier.width(14.dp))
            androidx.compose.foundation.layout.Column {
                Text(text = com.artk.tool.ui.coui.L10n.of(LocalContext.current, "Artk Tool"), kind = CouiTextKind.ItemTitle, color = colors.title)
                Spacer(Modifier.size(4.dp))
                Text(text = com.artk.tool.ui.coui.L10n.of(LocalContext.current, "v${BuildConfig.VERSION_NAME} · ${if (masterOn) "模块已生效" else "模块已关闭"}"),
                    kind = CouiTextKind.ItemSummary, color = colors.summary)
            }
        }

        CouiGroup(title = "模块状态") {
            SwitchRow(
                title = "模块总开关",
                summary = if (masterOn) "已启用 · 功能开关生效中" else "已关闭 · 所有功能暂停",
                checked = masterOn,
                icon = ArtkIcons.Apps
            ) { ModulePrefs.setMasterEnabled(context, it); tick.intValue++ }
            CouiDivider()
            Item(
                icon = { Icon(ArtkIcons.Shield, null, Modifier.size(22.dp), tint = colors.accent) },
                // trailing 必须是短值：COUI Item 会把剩余宽度让给 trailing，长文案会把标题挤成竖排
                summary = if (rootGranted) null else { {
                    Text(text = com.artk.tool.ui.coui.L10n.of(LocalContext.current, "请在 KernelSU / Magisk 中授权"),
                        kind = CouiTextKind.ItemSummary, color = colors.summary)
                } },
                trailing = {
                    Text(text = com.artk.tool.ui.coui.L10n.of(LocalContext.current,
                        if (rootGranted) "已授权" else "未授权"),
                        kind = CouiTextKind.ItemValue, color = colors.summary)
                }
            ) {
                Text(text = com.artk.tool.ui.coui.L10n.of(LocalContext.current, "Root 授权"), kind = CouiTextKind.ItemTitle, color = colors.title)
            }
            CouiDivider()
            Item(
                icon = { Icon(ArtkIcons.Module, null, Modifier.size(22.dp), tint = colors.accent) },
                trailing = {
                    Text(text = com.artk.tool.ui.coui.L10n.of(LocalContext.current, if (serviceReady) "已激活 · 服务已连接" else "未激活 · 请检查 LSPosed 作用域"),
                        kind = CouiTextKind.ItemValue, color = colors.summary)
                }
            ) {
                Text(text = com.artk.tool.ui.coui.L10n.of(LocalContext.current, "LSPosed 状态"), kind = CouiTextKind.ItemTitle, color = colors.title)
            }
            CouiDivider()
            // trailing 必须是短值，否则 COUI Item 会把标题挤成竖排；细节放 summary
            Item(
                icon = { Icon(ArtkIcons.Tune, null, Modifier.size(22.dp), tint = colors.accent) },
                summary = chargeLimit?.let { s ->
                    {
                        // 与通知栏同口径：充电器电压 + batterycurrent；电池端电压只作补充
                        Text(text = "电流 ${s.chargerCurrentMa} mA · 充电器 ${String.format(java.util.Locale.US, "%.2f", s.chargerV)} V · " +
                            (if (s.forceActive) "解限中" else "系统默认"),
                            kind = CouiTextKind.ItemSummary, color = colors.summary)
                    }
                },
                trailing = {
                    Text(text = chargeLimit?.let {
                        if (it.charging) String.format(java.util.Locale.US, "%.1f W", it.notifyWatt) else "—"
                    } ?: "—", kind = CouiTextKind.ItemValue, color = colors.summary)
                }
            ) {
                Text(text = com.artk.tool.ui.coui.L10n.of(LocalContext.current, "亮屏充电功率"),
                    kind = CouiTextKind.ItemTitle, color = colors.title)
            }
        }

        // 关于与支持从设置页移到主页：权限不满足时用户至少能看到项目入口
        CouiGroup(title = "关于与支持") {
            // summary 用仓库短名而不是完整 URL：后者必然折行，且末尾的 › 已经表明可跳转
            NavRow("GitHub 仓库", "Artk017/Artk-tool-ColorOS17",
                painter = painterResource(R.drawable.ic_github)) {
                openUrl(context, UpdateChecker.GITHUB_REPO)
            }
            CouiDivider()
            NavRow("Gitee 仓库", "artk01337/artk-tool-color-os17",
                painter = painterResource(R.drawable.ic_gitee)) {
                openUrl(context, UpdateChecker.GITEE_REPO)
            }
        }
    }
}

private fun openUrl(context: android.content.Context, url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}
