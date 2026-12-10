package com.kingzcheung.xime.ui.settings

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.twotone.MenuBook
import androidx.compose.material.icons.twotone.Draw
import androidx.compose.material.icons.twotone.Swipe
import androidx.compose.material.icons.twotone.Language
import androidx.compose.material.icons.twotone.AppSettingsAlt
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.Speed
import androidx.compose.material.icons.twotone.AutoAwesome
import androidx.compose.material.icons.twotone.Backup

import androidx.compose.material.icons.twotone.Build
import androidx.compose.material.icons.twotone.CloudDownload
import androidx.compose.material.icons.twotone.Description
import androidx.compose.material.icons.twotone.Extension
import androidx.compose.material.icons.twotone.GraphicEq
import androidx.compose.material.icons.twotone.Info
import androidx.compose.material.icons.twotone.Keyboard
import androidx.compose.material.icons.twotone.MoreHoriz
import androidx.compose.material.icons.twotone.KeyboardAlt
import androidx.compose.material.icons.twotone.Palette
import androidx.compose.material.icons.twotone.QueryStats
import androidx.compose.material.icons.twotone.Storefront
import androidx.compose.material.icons.twotone.Straighten
import androidx.compose.material.icons.twotone.ContentPaste
import androidx.compose.material.icons.twotone.TableChart
import androidx.compose.material.icons.twotone.ToggleOn
import androidx.compose.material.icons.twotone.Tune
import androidx.compose.material.icons.twotone.TypeSpecimen
import androidx.compose.material.icons.twotone.Vibration
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import com.kingzcheung.xime.ui.i18n.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.kingzcheung.xime.R
import com.kingzcheung.xime.settings.SettingsPreferences
import com.kingzcheung.xime.ui.theme.VisualStyles
import com.kingzcheung.xime.ui.theme.visualMaterial
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun SettingsMainContent(
    onNavigateToSchema: () -> Unit,
    onNavigateToMarket: () -> Unit = {},
    onNavigateToTheme: () -> Unit,
    onNavigateToKeyEffect: () -> Unit,
    onNavigateToLayoutDisplay: () -> Unit,
    onNavigateToDictionary: () -> Unit,
    onNavigateToPlugins: () -> Unit,
    onNavigateToModelLocal: () -> Unit = {},
    onNavigateToHandwritingTraining: () -> Unit = {},
    onNavigateToSmartPrediction: () -> Unit,
    onNavigateToSpeechToText: () -> Unit,
    onNavigateToInputMode: () -> Unit = {},
    onNavigateToAbout: () -> Unit,
    onNavigateToClipboard: () -> Unit = {},
    onNavigateToBackup: () -> Unit = {},
    onNavigateToHardwareKeyboard: () -> Unit = {},
    onNavigateToLanguages: () -> Unit = {},
    onNavigateToRoute: (String) -> Unit = {},
) {
    val context = LocalContext.current
    var searchQuery by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
    var entryStatus by remember { mutableStateOf(readMainEntryStatus(context)) }
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) {
        // 系统输入法选择框关闭、插拔键盘都不一定触发 resume，停留在本页时定时刷新。
        lifecycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.RESUMED) {
            while (true) { entryStatus = readMainEntryStatus(context); kotlinx.coroutines.delay(500) }
        }
    }
    val waitingModelBytes by com.kingzcheung.xime.model.DefaultModelInstaller.waitingForWifiBytes.collectAsState()
    val updateState by com.kingzcheung.xime.update.AppUpdater.state.collectAsState()
    LaunchedEffect(Unit) { com.kingzcheung.xime.update.AppUpdater.checkIfDue(context) }
    val skippedUpdate by com.kingzcheung.xime.update.AppUpdater.skipped.collectAsState()
    val updatePrompt = rememberAppUpdatePrompt()
    AppUpdatePromptDialogs(updatePrompt)
    SentenceModelPromptDialog()
    var showReleaseNotesNotice by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        showReleaseNotesNotice = withContext(Dispatchers.IO) { com.kingzcheung.xime.update.ReleaseNotes.shouldPromptNow(context) }
    }
    val density = LocalDensity.current
    val imeBottomPx = WindowInsets.ime.getBottom(density)
    val imeBottomDp = with(density) { imeBottomPx.toDp() }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            MediumTopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                actions = { TypingStatsTitleEntry { onNavigateToRoute(SettingsRoutes.TypingStats) } },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface,
                    navigationIconContentColor = Color.Unspecified,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = Color.Unspecified
                ),
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        val listState = rememberLazyListState()
        LazyColumn(
            state = listState,
            modifier = Modifier.settingsGutterScroll(listState, scrollBehavior.nestedScrollConnection)
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .consumeWindowInsets(innerPadding)
                .padding(horizontal = 16.dp),
            // Keep drawing behind the transparent IME gutters. IME space belongs to
            // scroll content, not a clipped full-width viewport below the toolbar.
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding(),
                bottom = maxOf(innerPadding.calculateBottomPadding(), imeBottomDp),
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { SettingsSearchField(searchQuery, { searchQuery = it }) }
            if (waitingModelBytes > 0) item {
                SettingsSection(title = stringResource(R.string.section_model_download), searchKey = "模型下载", content = {
                    SettingsItem(
                        icon = Icons.TwoTone.CloudDownload,
                        title = stringResource(R.string.item_wait_wifi_title), searchKey = "等连上 Wi-Fi 再下载模型",
                        subtitle = stringResource(R.string.item_wait_wifi_summary, formatModelMegabytes(waitingModelBytes)),
                        status = stringResource(R.string.status_wait_wifi),
                        statusTone = SettingsStatusTone.WARNING,
                        onClick = { com.kingzcheung.xime.model.DefaultModelInstaller.allowMeteredDownload(context) }
                    )
                })
            }
            pendingUpdate(updateState)
                // 跳过的版本不在首页提示；已经开始下载的照常显示进度。
                ?.takeIf { updateState !is com.kingzcheung.xime.update.AppUpdateState.Available ||
                    !com.kingzcheung.xime.update.AppUpdater.isSkipped(it, skippedUpdate) }
                ?.let { release ->
                    item {
                        AppUpdateHomeNotice(updateState, release,
                            onShowNotes = { updatePrompt.notesFor = release },
                            onOpenAbout = onNavigateToAbout)
                    }
                }
            if (showReleaseNotesNotice) item {
                ReleaseNotesHomeNotice(
                    onOpen = {
                        showReleaseNotesNotice = false
                        onNavigateToRoute(SettingsRoutes.ReleaseNotes)
                    },
                    onDismiss = {
                        showReleaseNotesNotice = false
                        com.kingzcheung.xime.update.ReleaseNotes.markSeen(context)
                    },
                )
            }
            if (searchQuery.isNotBlank()) item {
                SettingsSearchResults(searchQuery) { entry ->
                    if (entry.target == SEARCH_TARGET_CUSTOM_LAYOUT) {
                        context.startActivity(Intent(context, com.kingzcheung.xime.CustomLayoutActivity::class.java))
                    } else if (entry.target == SEARCH_TARGET_KEY_EDITOR) openKeyEditor(context)
                    else onNavigateToRoute(entry.target)
                }
            }
            // 豆包式 7 入口（2026-12-10 精简改版）：一张卡片，不分组名；其余的都折进“更多设置”。
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shadowElevation = 0.dp
                ) {
                    Column(
                        Modifier.visualMaterial(VisualStyles.current, 12.dp, level = com.kingzcheung.xime.ui.theme.MaterialLevel.RAISED)
                    ) {
                        SettingsItem(
                            icon = Icons.TwoTone.AppSettingsAlt,
                            title = stringResource(R.string.item_input_mode_title), searchKey = "输入模式",
                            subtitle = stringResource(R.string.item_input_mode_summary),
                            onClick = onNavigateToInputMode,
                            showArrow = true
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 56.dp),
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        // 语音设置：行右边就是语音开关，点开关直接开关语音，点行进语音页（用户 10-20 要求恢复）。
                        var sttEnabled by remember(entryStatus.sttEnabled) { mutableStateOf(entryStatus.sttEnabled) }
                        SettingsToggleItem(
                            icon = Icons.TwoTone.GraphicEq,
                            title = stringResource(R.string.item_voice_settings_title), searchKey = "语音设置",
                            subtitle = stringResource(R.string.item_speech_summary),
                            checked = sttEnabled,
                            showArrow = true,
                            onClick = onNavigateToSpeechToText,
                            onCheckedChange = { enabled ->
                                sttEnabled = enabled
                                SettingsPreferences.setSttEnabled(context, enabled)
                            }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 56.dp),
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        SettingsItem(
                            icon = Icons.TwoTone.CloudDownload,
                            title = stringResource(R.string.item_offline_voice_title), searchKey = "离线语音",
                            subtitle = stringResource(R.string.item_offline_voice_summary),
                            onClick = onNavigateToModelLocal,
                            showArrow = true
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 56.dp),
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        SettingsItem(
                            icon = Icons.TwoTone.Vibration,
                            title = stringResource(R.string.item_key_feedback_title), searchKey = "按键反馈",
                            subtitle = stringResource(R.string.item_key_effect_summary),
                            onClick = onNavigateToKeyEffect,
                            showArrow = true
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 56.dp),
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        SettingsItem(
                            icon = Icons.TwoTone.Keyboard,
                            title = stringResource(R.string.item_layouts_title), searchKey = "键盘布局",
                            subtitle = stringResource(R.string.item_layouts_summary),
                            onClick = onNavigateToLayoutDisplay,
                            showArrow = true
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 56.dp),
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        SettingsItem(
                            icon = Icons.TwoTone.ContentPaste,
                            title = stringResource(R.string.item_clipboard_settings_title), searchKey = "剪贴板设置",
                            subtitle = stringResource(R.string.item_clipboard_summary),
                            onClick = onNavigateToClipboard,
                            showArrow = true
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 56.dp),
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        SettingsItem(
                            icon = Icons.TwoTone.AutoAwesome,
                            title = stringResource(R.string.item_smart_prediction_title), searchKey = "联想推荐",
                            subtitle = stringResource(R.string.item_prediction_summary),
                            onClick = onNavigateToSmartPrediction,
                            showArrow = true
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 56.dp),
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        SettingsItem(
                            icon = Icons.TwoTone.MoreHoriz,
                            title = stringResource(R.string.item_more_settings_title), searchKey = "更多设置",
                            subtitle = stringResource(R.string.item_more_settings_summary),
                            onClick = { onNavigateToRoute(SettingsRoutes.MoreSettings) },
                            showArrow = true
                        )
                    }
                }
            }

            // 启用输入法（boss 2026-12-10 19:43 定：放设置首页，官方网站上面一行）：
            // 就是在系统设置里把这个输入法打开，不打开系统不让用；只是位置挪动，功能没变。
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shadowElevation = 0.dp
                ) {
                    Column(
                        Modifier.visualMaterial(VisualStyles.current, 12.dp, level = com.kingzcheung.xime.ui.theme.MaterialLevel.RAISED)
                    ) {
                        SettingsItem(
                            icon = Icons.TwoTone.AppSettingsAlt,
                            title = stringResource(R.string.item_enable_ime_title), searchKey = "启用输入法",
                            subtitle = stringResource(R.string.item_enable_ime_summary),
                            status = if (entryStatus.imeEnabled) stringResource(R.string.status_set) else stringResource(R.string.status_not_set),
                            statusTone = if (entryStatus.imeEnabled) SettingsStatusTone.OK else SettingsStatusTone.WARNING,
                            onClick = {
                                val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)
                                context.startActivity(intent)
                            }
                        )
                    }
                }
            }

            // 设置页底部单独一行“官方网站”：只写名字，不写网址；点开直接跳咱们的站。
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shadowElevation = 0.dp
                ) {
                    Column(
                        Modifier.visualMaterial(VisualStyles.current, 12.dp, level = com.kingzcheung.xime.ui.theme.MaterialLevel.RAISED)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse("https://dustan.lovable.app"))
                                    )
                                }
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.TwoTone.Language,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = stringResource(R.string.item_official_website_title),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

        }
    }
}

/** 首页入口右侧的状态：输入法启用/选中、实体键盘连接、当前主题。 */
internal data class MainEntryStatus(
    val imeEnabled: Boolean = false,
    val imeSelected: Boolean = false,
    val keyboardConnected: Boolean = false,
    val themeName: String = "",
    val sttEnabled: Boolean = false,
)

internal fun readMainEntryStatus(context: android.content.Context): MainEntryStatus {
    val input = context.getSystemService(android.content.Context.INPUT_SERVICE) as? android.hardware.input.InputManager
    val devices: List<android.view.InputDevice> =
        input?.let { manager -> manager.inputDeviceIds.map { id -> manager.getInputDevice(id) }.filterNotNull() }.orEmpty()
    val theme = com.kingzcheung.xime.ui.theme.KeyboardThemes.getThemeById(SettingsPreferences.getKeyboardTheme(context)).name
    val glass = com.kingzcheung.xime.settings.FrostedGlassPreferences.read(context).enabled
    return MainEntryStatus(
        imeEnabled = isCyimeEnabled(context),
        imeSelected = isCyimeSelected(context),
        keyboardConnected = com.kingzcheung.xime.service.hasPhysicalTextKeyboard(devices,
            com.kingzcheung.xime.settings.HardwareKeyboardPreferences.typedKeyboards(context)),
        themeName = if (glass) context.getString(R.string.status_glass_suffix, theme) else theme,
        sttEnabled = SettingsPreferences.isSttEnabled(context),
    )
}

/** 下载提示里的大小：和模型管理里写的 MB 一样按 1024 × 1024 字节算，取整。 */
internal fun formatModelMegabytes(bytes: Long): String = "${(bytes + 524_288) / 1_048_576} MB"

/** 首页上直接开关统计时让标题栏的小字跟着出现、消失（它平时只在回到前台时重读）。 */
internal val typingStatsSwitched = androidx.compose.runtime.mutableIntStateOf(0)

/** 标题栏右边一行小字：今天打了多少字，点进打字统计（11-02「标题栏右侧一个小字显示…不占空间」）。关掉统计后不显示。 */
@androidx.compose.runtime.Composable
private fun TypingStatsTitleEntry(onClick: () -> Unit) {
    val context = LocalContext.current
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    var summary by remember { mutableStateOf<com.kingzcheung.xime.stats.TypingStatsData?>(null) }
    LaunchedEffect(lifecycle, typingStatsSwitched.intValue) {
        // 从统计页关掉后回到首页要跟着变，所以每次回到前台都重读一次。
        lifecycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.RESUMED) {
            summary = if (!com.kingzcheung.xime.stats.TypingStats.isEnabled(context)) null
                else withContext(Dispatchers.IO) { com.kingzcheung.xime.stats.TypingStats.snapshot(context) }
        }
    }
    val stats = summary ?: return
    val today = com.kingzcheung.xime.stats.TypingStats.today()
    TextButton(onClick = onClick) {
        Text("今天 ${com.kingzcheung.xime.stats.TypingStatsText.count(stats.chars(today))} 字",
            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, maxLines = 1)
    }
}
