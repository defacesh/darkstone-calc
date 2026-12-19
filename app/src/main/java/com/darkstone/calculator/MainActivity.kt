package com.darkstone.calculator

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Uygulama her zaman koyu; sistem çubuğu simgeleri de her zaman açık renk olmalı
        // (aksi halde sistem açık temadayken simgeler görünmez).
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            DarkstoneApp()
        }
    }
}

private enum class AppScreen { Calculator, Tools, Settings, About }

@Composable
fun DarkstoneApp() {
    val context = LocalContext.current
    val settingsRepository = remember { SettingsRepository(context) }
    val settings by settingsRepository.settings.collectAsState()
    val calculatorViewModel: CalculatorViewModel = viewModel()
    val (versionName, versionCode) = remember { packageVersion(context) }

    // Geçmiş, uygulama kapansa da korunur.
    val calculatorState by calculatorViewModel.uiState.collectAsState()
    val historyStore = remember { HistoryStore(context) }
    var historyLoaded by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (calculatorState.history.isEmpty()) {
            calculatorViewModel.restoreHistory(historyStore.load())
        }
        historyLoaded = true
    }
    LaunchedEffect(calculatorState.history, historyLoaded) {
        if (historyLoaded) historyStore.save(calculatorState.history)
    }

    var screenName by rememberSaveable { mutableStateOf(AppScreen.Calculator.name) }
    var previousName by rememberSaveable { mutableStateOf(AppScreen.Calculator.name) }
    val screen = AppScreen.valueOf(screenName)

    fun navigate(target: AppScreen) {
        previousName = screenName
        screenName = target.name
    }

    fun goBack() {
        screenName = previousName
        previousName = AppScreen.Calculator.name
    }

    LaunchedEffect(Unit) {
        calculatorViewModel.applyDefaults(
            angleMode = settings.defaultAngleMode,
            scientificExpanded = settings.scientificExpandedByDefault,
        )
    }

    BackHandler(enabled = screen != AppScreen.Calculator) { goBack() }

    DarkstoneTheme(theme = settings.theme, accentColor = settings.accentColor) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
        ) {
            AppBackground(theme = settings.theme) {
                AnimatedContent(
                    targetState = screen,
                    transitionSpec = {
                        fadeIn(tween(220)) togetherWith fadeOut(tween(160))
                    },
                    label = "screen",
                ) { current ->
                    when (current) {
                        AppScreen.Calculator -> CalculatorScreen(
                            viewModel = calculatorViewModel,
                            hapticsEnabled = settings.hapticsEnabled,
                            keyStyle = settings.keyStyle,
                            density = settings.density,
                            onOpenSettings = { navigate(AppScreen.Settings) },
                            onOpenTools = { navigate(AppScreen.Tools) },
                        )
                        AppScreen.Tools -> ToolsScreen(onBack = ::goBack)
                        AppScreen.Settings -> SettingsScreen(
                            settings = settings,
                            versionName = versionName,
                            onThemeChange = settingsRepository::setTheme,
                            onAccentColorChange = settingsRepository::setAccentColor,
                            onKeyStyleChange = settingsRepository::setKeyStyle,
                            onDensityChange = settingsRepository::setDensity,
                            onHapticsChange = settingsRepository::setHapticsEnabled,
                            onAngleModeChange = settingsRepository::setDefaultAngleMode,
                            onScientificDefaultChange = settingsRepository::setScientificExpandedByDefault,
                            onClearHistory = calculatorViewModel::onClearHistory,
                            onResetDefaults = settingsRepository::resetToDefaults,
                            onOpenAbout = { navigate(AppScreen.About) },
                            onBack = ::goBack,
                        )
                        AppScreen.About -> AboutScreen(
                            versionName = versionName,
                            versionCode = versionCode,
                            onBack = ::goBack,
                        )
                    }
                }
            }
        }
    }
}

@Suppress("DEPRECATION")
private fun packageVersion(context: Context): Pair<String, Long> {
    val info = context.packageManager.getPackageInfo(context.packageName, 0)
    return (info.versionName ?: "1.0") to info.versionCode.toLong()
}

private sealed interface KeyAction {
    data class Input(val token: String) : KeyAction
    data object Clear : KeyAction
    data object Backspace : KeyAction
    data object ToggleSign : KeyAction
    data object Equals : KeyAction
}

private enum class KeyKind { Digit, Function, Scientific, Operator, Equals }

private data class CalcKey(
    val label: String,
    val kind: KeyKind,
    val action: KeyAction,
    val contentDescription: String? = null,
)

private val BASIC_ROWS: List<List<CalcKey>> = listOf(
    listOf(
        CalcKey("AC", KeyKind.Function, KeyAction.Clear, "Temizle"),
        CalcKey("⌫", KeyKind.Function, KeyAction.Backspace, "Sil"),
        CalcKey("%", KeyKind.Function, KeyAction.Input("%"), "Yüzde"),
        CalcKey("÷", KeyKind.Operator, KeyAction.Input("/"), "Böl"),
    ),
    listOf(
        CalcKey("7", KeyKind.Digit, KeyAction.Input("7")),
        CalcKey("8", KeyKind.Digit, KeyAction.Input("8")),
        CalcKey("9", KeyKind.Digit, KeyAction.Input("9")),
        CalcKey("×", KeyKind.Operator, KeyAction.Input("*"), "Çarp"),
    ),
    listOf(
        CalcKey("4", KeyKind.Digit, KeyAction.Input("4")),
        CalcKey("5", KeyKind.Digit, KeyAction.Input("5")),
        CalcKey("6", KeyKind.Digit, KeyAction.Input("6")),
        CalcKey("−", KeyKind.Operator, KeyAction.Input("-"), "Çıkar"),
    ),
    listOf(
        CalcKey("1", KeyKind.Digit, KeyAction.Input("1")),
        CalcKey("2", KeyKind.Digit, KeyAction.Input("2")),
        CalcKey("3", KeyKind.Digit, KeyAction.Input("3")),
        CalcKey("+", KeyKind.Operator, KeyAction.Input("+"), "Topla"),
    ),
    listOf(
        CalcKey("±", KeyKind.Digit, KeyAction.ToggleSign, "İşaret değiştir"),
        CalcKey("0", KeyKind.Digit, KeyAction.Input("0")),
        CalcKey(".", KeyKind.Digit, KeyAction.Input("."), "Ondalık ayırıcı"),
        CalcKey("=", KeyKind.Equals, KeyAction.Equals, "Hesapla"),
    ),
)

private val SCIENTIFIC_ROWS: List<List<CalcKey>> = listOf(
    listOf(
        CalcKey("sin", KeyKind.Scientific, KeyAction.Input("sin(")),
        CalcKey("cos", KeyKind.Scientific, KeyAction.Input("cos(")),
        CalcKey("tan", KeyKind.Scientific, KeyAction.Input("tan(")),
        CalcKey("√", KeyKind.Scientific, KeyAction.Input("√("), "Karekök"),
    ),
    listOf(
        CalcKey("ln", KeyKind.Scientific, KeyAction.Input("ln(")),
        CalcKey("log", KeyKind.Scientific, KeyAction.Input("log(")),
        CalcKey("π", KeyKind.Scientific, KeyAction.Input("π"), "Pi"),
        CalcKey("e", KeyKind.Scientific, KeyAction.Input("e"), "Euler sayısı"),
    ),
    listOf(
        CalcKey("(", KeyKind.Scientific, KeyAction.Input("(")),
        CalcKey(")", KeyKind.Scientific, KeyAction.Input(")")),
        CalcKey("x²", KeyKind.Scientific, KeyAction.Input("^2"), "Kare"),
        CalcKey("xʸ", KeyKind.Scientific, KeyAction.Input("^"), "Üs"),
    ),
)

@Composable
private fun AppBackground(theme: AppTheme, content: @Composable () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                when (theme) {
                    AppTheme.Aurora -> {
                        drawRect(Brush.verticalGradient(listOf(AuroraTop, AuroraBottom)))
                        drawRect(
                            Brush.radialGradient(
                                colors = listOf(Color(0x668B5CF6), Color(0x1F6D3FE0), Color.Transparent),
                                center = Offset(size.width * 0.85f, size.height * 0.1f),
                                radius = size.maxDimension * 0.75f,
                            ),
                        )
                        drawRect(
                            Brush.radialGradient(
                                colors = listOf(Color(0x2667E8F9), Color.Transparent),
                                center = Offset(size.width * 0.1f, size.height * 0.9f),
                                radius = size.maxDimension * 0.5f,
                            ),
                        )
                    }
                    // OLED: pil tasarrufu için saf siyah, ışıma yok.
                    AppTheme.Oled -> drawRect(Color.Black)
                    // Dinamik: sistem paletinin arka planı + hafif bir birincil renk ışıması.
                    AppTheme.Dynamic -> {
                        drawRect(scheme.background)
                        drawRect(
                            Brush.radialGradient(
                                colors = listOf(
                                    scheme.primary.copy(alpha = 0.22f),
                                    scheme.tertiary.copy(alpha = 0.08f),
                                    Color.Transparent,
                                ),
                                center = Offset(size.width * 0.85f, size.height * 0.1f),
                                radius = size.maxDimension * 0.8f,
                            ),
                        )
                    }
                }
            },
    ) {
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel = viewModel(),
    hapticsEnabled: Boolean = true,
    keyStyle: KeyStyle = KeyStyle.Rounded,
    density: LayoutDensity = LayoutDensity.Comfortable,
    onOpenSettings: () -> Unit = {},
    onOpenTools: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsState()
    val clipboard = LocalClipboardManager.current
    val haptics = LocalHapticFeedback.current
    var showHistory by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    fun notify(message: String) {
        scope.launch {
            snackbarHostState.showSnackbar(message, duration = SnackbarDuration.Short)
        }
    }
    fun notifyUndo(message: String, onUndo: () -> Unit) {
        scope.launch {
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = "Geri al",
                duration = SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) onUndo()
        }
    }

    val onKey: (KeyAction) -> Unit = { action ->
        // Devam eden bir giriş varsa geri alma bildirimi kapanır.
        if (action !is KeyAction.Clear) {
            snackbarHostState.currentSnackbarData?.dismiss()
        }
        if (hapticsEnabled) {
            haptics.performHapticFeedback(
                if (action is KeyAction.Equals) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove,
            )
        }
        when (action) {
            is KeyAction.Input -> viewModel.onInput(action.token)
            KeyAction.Clear -> {
                val hadExpression = state.expression.isNotBlank()
                viewModel.onClear()
                if (hadExpression) notifyUndo("İfade temizlendi") { viewModel.undoClear() }
            }
            KeyAction.Backspace -> viewModel.onBackspace()
            KeyAction.ToggleSign -> viewModel.onToggleSign()
            KeyAction.Equals -> viewModel.onEquals()
        }
    }

    val onCopy: () -> Unit = {
        val text = state.preview ?: state.expression
        if (text.isBlank()) {
            notify("Kopyalanacak bir sonuç yok")
        } else {
            clipboard.setText(AnnotatedString(text))
            notify("Sonuç panoya kopyalandı")
        }
    }
    val onPaste: () -> Unit = {
        val text = clipboard.getText()?.text
        if (text.isNullOrBlank()) {
            notify("Panoda yapıştırılacak bir şey yok")
        } else {
            viewModel.onPaste(text)
            notify("Panodaki ifade eklendi")
        }
    }
    val onRestore: (HistoryEntry) -> Unit = {
        viewModel.onRestoreHistory(it)
        showHistory = false
    }
    val onClearHistory: () -> Unit = {
        val backup = state.history
        viewModel.onClearHistory()
        if (backup.isNotEmpty()) {
            notifyUndo("Geçmiş temizlendi") { viewModel.restoreHistory(backup) }
        }
    }
    val onDeleteHistory: (HistoryEntry) -> Unit = { entry ->
        val backup = state.history
        viewModel.onDeleteHistory(entry)
        notifyUndo("Kayıt silindi") { viewModel.restoreHistory(backup) }
    }

    // Donanım klavyesi: rakamlar, operatörler, Enter (=), Backspace, Esc (AC), Ctrl+C/V.
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    val onHardwareKey: (android.view.KeyEvent) -> Boolean = { native ->
        when {
            native.keyCode == android.view.KeyEvent.KEYCODE_ENTER ||
                native.keyCode == android.view.KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                onKey(KeyAction.Equals)
                true
            }
            native.keyCode == android.view.KeyEvent.KEYCODE_DEL -> {
                onKey(KeyAction.Backspace)
                true
            }
            native.keyCode == android.view.KeyEvent.KEYCODE_ESCAPE -> {
                onKey(KeyAction.Clear)
                true
            }
            native.isCtrlPressed -> when (native.keyCode) {
                android.view.KeyEvent.KEYCODE_C -> {
                    onCopy()
                    true
                }
                android.view.KeyEvent.KEYCODE_V -> {
                    onPaste()
                    true
                }
                else -> false
            }
            else -> when (val char = native.unicodeChar.toChar()) {
                in '0'..'9' -> {
                    onKey(KeyAction.Input(char.toString()))
                    true
                }
                '+', '-', '*', '/', '^', '%', '(', ')', '.' -> {
                    onKey(KeyAction.Input(char.toString()))
                    true
                }
                ',' -> {
                    onKey(KeyAction.Input("."))
                    true
                }
                '=' -> {
                    onKey(KeyAction.Equals)
                    true
                }
                'x', 'X' -> {
                    onKey(KeyAction.Input("*"))
                    true
                }
                else -> false
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                event.type == KeyEventType.KeyDown && onHardwareKey(event.nativeKeyEvent)
            },
    ) {
        val wide = maxWidth >= 600.dp
        val short = maxHeight < 520.dp

            if (wide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .systemBarsPadding()
                        .padding(horizontal = density.horizontalPadding, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Header(
                            onHistory = { showHistory = true },
                            onCopy = onCopy,
                            onPaste = onPaste,
                            onOpenSettings = onOpenSettings,
                            showHistoryButton = false,
                        )
                        DisplayArea(
                            state = state,
                            onCopyResult = onCopy,
                            modifier = Modifier.weight(if (short) 0.9f else 0.7f),
                        )
                        HistoryPanel(
                            history = state.history,
                            onRestore = onRestore,
                            onCopy = { entry ->
                                clipboard.setText(AnnotatedString(entry.result))
                                notify("Sonuç panoya kopyalandı")
                            },
                            onDelete = onDeleteHistory,
                            onClear = onClearHistory,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(max = 560.dp)
                            .fillMaxHeight(),
                    ) {
                        ModeRow(
                            state = state,
                            onAngleMode = viewModel::onAngleModeChange,
                            onToggleScientific = viewModel::onToggleScientific,
                            onOpenTools = onOpenTools,
                        )
                        Spacer(Modifier.height(8.dp))
                        Keypad(
                            state = state,
                            onKey = onKey,
                            modifier = Modifier.weight(1f),
                            keyStyle = keyStyle,
                            density = density,
                        )
                    }
                }
            } else {
                val rowCount = if (state.scientificExpanded) 8 else 5
                val targetRowHeight = if (density == LayoutDensity.Compact) 64.dp else 84.dp
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .systemBarsPadding()
                        .padding(
                            horizontal = density.horizontalPadding,
                            vertical = density.verticalPadding,
                        ),
                ) {
                    Header(
                        onHistory = { showHistory = true },
                        onCopy = onCopy,
                        onPaste = onPaste,
                        onOpenSettings = onOpenSettings,
                        showHistoryButton = true,
                    )
                    DisplayArea(
                        state = state,
                        onCopyResult = onCopy,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    // Tuşlar ekranı doldurup aşırı büyümesin: satır başına hedef yükseklik sınırı
                    // ve kalan alana tam oturma.
                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        val modeRowReserve = 50.dp
                        val availableForKeys = (maxHeight - modeRowReserve).coerceAtLeast(180.dp)
                        val fittedHeight = (targetRowHeight * rowCount)
                            .coerceAtMost(availableForKeys)
                        Column(modifier = Modifier.fillMaxWidth()) {
                            ModeRow(
                                state = state,
                                onAngleMode = viewModel::onAngleModeChange,
                                onToggleScientific = viewModel::onToggleScientific,
                                onOpenTools = onOpenTools,
                            )
                            Spacer(Modifier.height(6.dp))
                            Keypad(
                                state = state,
                                onKey = onKey,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(fittedHeight),
                                keyStyle = keyStyle,
                                density = density,
                            )
                        }
                    }
                }
            }

            if (showHistory && !wide) {
                ModalBottomSheet(
                    onDismissRequest = { showHistory = false },
                    sheetState = sheetState,
                    containerColor = MaterialTheme.colorScheme.surface,
                ) {
                    HistoryPanel(
                        history = state.history,
                        onRestore = onRestore,
                        onCopy = { entry ->
                            clipboard.setText(AnnotatedString(entry.result))
                            notify("Sonuç panoya kopyalandı")
                        },
                        onDelete = onDeleteHistory,
                        onClear = onClearHistory,
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .heightIn(max = 520.dp),
                    )
                }
            }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .systemBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun Header(
    onHistory: () -> Unit,
    onCopy: () -> Unit,
    onPaste: () -> Unit,
    onOpenSettings: () -> Unit,
    showHistoryButton: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Darkstone",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = " Calc",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.weight(1f))
        if (showHistoryButton) {
            IconButton(onClick = onHistory) {
                Icon(Icons.Outlined.History, contentDescription = "Geçmiş")
            }
        }
        HeaderMenu(onCopy = onCopy, onPaste = onPaste)
        IconButton(onClick = onOpenSettings) {
            Icon(Icons.Outlined.Settings, contentDescription = "Ayarlar")
        }
    }
}

/** Kopyala/yapıştır gibi ikincil eylemler, etiketli bir menüde toplanır. */
@Composable
private fun HeaderMenu(onCopy: () -> Unit, onPaste: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Outlined.MoreVert, contentDescription = "Diğer işlemler")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("Kopyala") },
                leadingIcon = { Icon(Icons.Outlined.ContentCopy, contentDescription = null) },
                onClick = {
                    expanded = false
                    onCopy()
                },
            )
            DropdownMenuItem(
                text = { Text("Yapıştır") },
                leadingIcon = { Icon(Icons.Outlined.ContentPaste, contentDescription = null) },
                onClick = {
                    expanded = false
                    onPaste()
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DisplayArea(
    state: CalculatorUiState,
    onCopyResult: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showFullResult by remember { mutableStateOf(false) }
    val fullResultSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrollState = rememberScrollState()
    LaunchedEffect(scrollState) {
        snapshotFlow { scrollState.maxValue }.collect { scrollState.scrollTo(it) }
    }

    val smallText = if (state.completedLine != null) {
        prettyExpression(state.completedLine)
    } else {
        prettyExpression(state.expression)
    }
    val bigText = when {
        state.isError -> state.errorMessage.ifEmpty { "Hata" }
        state.completedLine != null -> state.expression
        state.preview != null -> state.preview
        state.expression.isEmpty() -> "0"
        else -> ""
    }
    val bigColor = when {
        state.isError -> MaterialTheme.colorScheme.error
        state.completedLine != null -> MaterialTheme.colorScheme.onSurface
        state.preview != null -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurface
    }
    val animatedBigColor by animateColorAsState(bigColor, label = "bigColor")
    val displayBigText = groupThousands(bigText)

    // Uzun basıp seçme/kopyalama (metin seçimi) desteklenir.
    SelectionContainer(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Bottom,
        ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Text(
                text = smallText,
                fontSize = 26.sp,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.horizontalScroll(scrollState),
            )
        }
        Spacer(Modifier.height(8.dp))
        // Yazı boyutu sabittir; uzun sayılar küçülmek yerine yatay kaydırılır.
        val resultScroll = rememberScrollState()
        LaunchedEffect(resultScroll) {
            snapshotFlow { resultScroll.maxValue }.collect { resultScroll.scrollTo(it) }
        }
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isError = state.isError
            // Hata mesajları sayı değildir: daha küçük yazılır ve gerekirse alt satıra sarılır.
            val fontSize = if (isError) {
                (maxWidth.value * 0.085f).coerceIn(20f, 32f)
            } else {
                (maxWidth.value * 0.16f).coerceIn(32f, 64f)
            }
            // İçerik ekrana sığmıyorsa tamamını görme düğmesi gösterilir.
            val overflowing = !isError && resultScroll.maxValue > 0
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = displayBigText,
                    fontSize = fontSize.sp,
                    fontWeight = FontWeight.Light,
                    color = animatedBigColor,
                    maxLines = if (isError) 2 else 1,
                    softWrap = isError,
                    textAlign = TextAlign.End,
                    overflow = TextOverflow.Ellipsis,
                    modifier = (if (isError) {
                        Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxWidth()
                    } else {
                        Modifier
                            .align(Alignment.CenterEnd)
                            .padding(start = if (overflowing) 36.dp else 0.dp)
                            .horizontalScroll(resultScroll)
                    })
                        .clickable(onClick = onCopyResult)
                        .semantics {
                            contentDescription = "Sonuç: ${displayBigText.ifEmpty { "0" }}"
                        },
                )
                if (overflowing) {
                    IconButton(
                        onClick = { showFullResult = true },
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .size(32.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.OpenInFull,
                            contentDescription = "Tam sonucu göster",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }

    if (showFullResult) {
        ModalBottomSheet(
            onDismissRequest = { showFullResult = false },
            sheetState = fullResultSheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Sonuç", style = MaterialTheme.typography.titleMedium)
                SelectionContainer {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        Text(
                            text = displayBigText,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = FontFamily.Monospace,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                Button(
                    onClick = {
                        onCopyResult()
                        showFullResult = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        Icons.Outlined.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Kopyala")
                }
            }
        }
    }
}
}

@Composable
private fun ModeRow(
    state: CalculatorUiState,
    onAngleMode: (AngleMode) -> Unit,
    onToggleScientific: () -> Unit,
    onOpenTools: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Açı birimi yalnızca bilimsel tuşlar açıkken anlamlıdır.
        if (state.scientificExpanded) {
            ModeChip("Derece", state.angleMode == AngleMode.DEGREE) { onAngleMode(AngleMode.DEGREE) }
            ModeChip("Radyan", state.angleMode == AngleMode.RADIAN) { onAngleMode(AngleMode.RADIAN) }
        }
        Spacer(Modifier.weight(1f))
        ModeChip("Araçlar", selected = false) { onOpenTools() }
        ModeChip("Bilimsel", selected = state.scientificExpanded) { onToggleScientific() }
    }
}

@Composable
private fun ModeChip(
    label: String,
    selected: Boolean,
    leadingIcon: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    val container by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            Color.Transparent
        },
        label = "chipContainer",
    )
    val content by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "chipContent",
    )
    Surface(
        shape = CircleShape,
        color = container,
        contentColor = content,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (leadingIcon != null) leadingIcon()
            Text(text = label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun Keypad(
    state: CalculatorUiState,
    onKey: (KeyAction) -> Unit,
    modifier: Modifier = Modifier,
    keyStyle: KeyStyle = KeyStyle.Rounded,
    density: LayoutDensity = LayoutDensity.Comfortable,
) {
    // Yerleşim anında değişir; yalnızca saydamlık animasyonu (yeniden ölçüm yok).
    val expanded = state.scientificExpanded
    val scientificAlpha by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = tween(durationMillis = 150),
        label = "scientificAlpha",
    )
    val rows = buildList<Pair<List<CalcKey>, Boolean>> {
        if (expanded) SCIENTIFIC_ROWS.forEach { add(it to true) }
        BASIC_ROWS.forEach { add(it to false) }
    }
    Column(modifier = modifier.fillMaxWidth()) {
        rows.forEach { (row, isScientific) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .graphicsLayer { if (isScientific) alpha = scientificAlpha }
                    .padding(vertical = density.rowPadding),
                horizontalArrangement = Arrangement.spacedBy(density.keySpacing),
            ) {
                row.forEach { key ->
                    CalculatorKey(
                        key = key,
                        onKey = onKey,
                        keyStyle = keyStyle,
                        density = density,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun CalculatorKey(
    key: CalcKey,
    onKey: (KeyAction) -> Unit,
    modifier: Modifier = Modifier,
    keyStyle: KeyStyle = KeyStyle.Rounded,
    density: LayoutDensity = LayoutDensity.Comfortable,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 900f),
        label = "keyScale",
    )

    val shape = keyStyle.shape
    val container = when (key.kind) {
        KeyKind.Digit -> GlassFill
        KeyKind.Function -> Color.Transparent
        KeyKind.Scientific -> GlassFillSoft
        KeyKind.Operator -> MaterialTheme.colorScheme.primary
        KeyKind.Equals -> MaterialTheme.colorScheme.primary
    }
    val content = when (key.kind) {
        KeyKind.Digit -> MaterialTheme.colorScheme.onSurface
        KeyKind.Function -> MaterialTheme.colorScheme.onSurfaceVariant
        KeyKind.Scientific -> MaterialTheme.colorScheme.secondary
        KeyKind.Operator -> MaterialTheme.colorScheme.onPrimary
        KeyKind.Equals -> MaterialTheme.colorScheme.onPrimary
    }
    val border = when (key.kind) {
        KeyKind.Digit -> BorderStroke(1.dp, GlassBorder)
        KeyKind.Scientific -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        else -> null
    }
    val description = key.contentDescription

    Surface(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
            ) { onKey(key.action) }
            .semantics { if (description != null) contentDescription = description },
        shape = shape,
        color = container,
        contentColor = content,
        border = border,
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            val baseSize = (maxHeight.value * 0.36f * density.keyFontScale).coerceIn(14f, 30f)
            val labelScale = when {
                key.label.length <= 1 -> 1f
                key.label.length == 2 -> 0.9f
                key.label.length <= 4 -> 0.75f
                else -> 0.6f
            }
            Text(
                text = key.label,
                fontSize = (baseSize * labelScale).sp,
                fontWeight = when (key.kind) {
                    KeyKind.Operator, KeyKind.Equals -> FontWeight.Medium
                    else -> FontWeight.Normal
                },
                maxLines = 1,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun HistoryPanel(
    history: List<HistoryEntry>,
    onRestore: (HistoryEntry) -> Unit,
    onCopy: (HistoryEntry) -> Unit,
    onDelete: (HistoryEntry) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Geçmiş", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.weight(1f))
            if (history.isNotEmpty()) {
                TextButton(onClick = onClear) {
                    Icon(
                        Icons.Outlined.DeleteSweep,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Temizle")
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Henüz bir hesap yok. İlk sonucunuz burada görünecek.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(history, key = { it.id }) { entry ->
                    HistoryItem(
                        entry = entry,
                        onClick = { onRestore(entry) },
                        onCopy = { onCopy(entry) },
                        onDelete = { onDelete(entry) },
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryItem(
    entry: HistoryEntry,
    onClick: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = GlassFill,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = prettyExpression(entry.expression),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "= ${groupThousands(entry.result)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            IconButton(onClick = onCopy) {
                Icon(
                    Icons.Outlined.ContentCopy,
                    contentDescription = "Sonucu kopyala",
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Outlined.Delete,
                    contentDescription = "Kaydı sil",
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * Tam sayıları binlik ayırıcıyla gösterir: 10000 -> 10.000.
 * Ondalık veya bilimsel gösterimli değerler (1234.56, 1E+12) olduğu gibi bırakılır.
 */
internal fun groupThousands(text: String): String {
    val negative = text.startsWith('-')
    val digits = if (negative) text.substring(1) else text
    if (digits.length < 4 || !digits.all { it.isDigit() }) return text
    val grouped = digits.reversed().chunked(3).joinToString(".").reversed()
    return if (negative) "-$grouped" else grouped
}

/** İfadeyi kullanıcıya gösterirken operatörleri okunaklı sembollerle çizer. */
private fun prettyExpression(expression: String): String = expression
    .replace('*', '×')
    .replace('/', '÷')
    .replace('-', '−')
