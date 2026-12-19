package com.darkstone.calculator

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    versionName: String,
    onThemeChange: (AppTheme) -> Unit,
    onAccentColorChange: (AccentColor) -> Unit,
    onKeyStyleChange: (KeyStyle) -> Unit,
    onDensityChange: (LayoutDensity) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onAngleModeChange: (AngleMode) -> Unit,
    onScientificDefaultChange: (Boolean) -> Unit,
    onClearHistory: () -> Unit,
    onResetDefaults: () -> Unit,
    onOpenAbout: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = { ScreenTopBar("Ayarlar", onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            SectionTitle("Görünüm")
            AppTheme.entries.forEach { theme ->
                ThemeOptionRow(
                    theme = theme,
                    selected = settings.theme == theme,
                    enabled = theme != AppTheme.Dynamic || isDynamicColorSupported(),
                    onSelect = { onThemeChange(theme) },
                )
            }
            if (settings.theme == AppTheme.Oled) {
                AccentColorSetting(
                    selected = settings.accentColor,
                    onSelect = onAccentColorChange,
                )
            }
            KeyStyleSetting(
                selected = settings.keyStyle,
                onSelect = onKeyStyleChange,
            )
            DensitySetting(
                selected = settings.density,
                onSelect = onDensityChange,
            )

            SectionTitle("Girdi")
            SettingSwitch(
                title = "Dokunsal geri bildirim",
                summary = "Tuşlara dokunduğunuzda hafifçe titresin",
                checked = settings.hapticsEnabled,
                onCheckedChange = onHapticsChange,
            )

            SectionTitle("Varsayılanlar")
            AngleModeSetting(
                mode = settings.defaultAngleMode,
                onChange = onAngleModeChange,
            )
            SettingSwitch(
                title = "Bilimsel tuşlar açık",
                summary = "Açılışta bilimsel tuşlar görünsün",
                checked = settings.scientificExpandedByDefault,
                onCheckedChange = onScientificDefaultChange,
            )

            SectionTitle("Veri")
            ActionRow(
                icon = { Icon(Icons.Outlined.DeleteSweep, contentDescription = null) },
                title = "Geçmişi temizle",
                summary = "Hesap geçmişini tamamen siler",
                onClick = onClearHistory,
            )

            SectionTitle("Uygulama")
            ActionRow(
                icon = { Icon(Icons.Outlined.RestartAlt, contentDescription = null) },
                title = "Varsayılanlara sıfırla",
                summary = "Tüm tercihleri fabrika değerlerine döndürür",
                onClick = onResetDefaults,
            )
            ActionRow(
                icon = { Icon(Icons.Outlined.Info, contentDescription = null) },
                title = "Hakkında",
                summary = "Sürüm $versionName",
                onClick = onOpenAbout,
                trailing = { Icon(Icons.Outlined.KeyboardArrowRight, contentDescription = null) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ScreenTopBar(
    title: String,
    onBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
) {
    TopAppBar(
        title = { Text(title, fontWeight = FontWeight.Medium) },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Geri")
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
    )
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp),
    )
}

@Composable
private fun ThemeOptionRow(
    theme: AppTheme,
    selected: Boolean,
    enabled: Boolean,
    onSelect: () -> Unit,
) {
    ListItem(
        headlineContent = { Text(theme.label) },
        supportingContent = {
            Text(
                text = if (enabled) theme.description else "${theme.description} - bu cihazda desteklenmiyor",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        leadingContent = {
            RadioButton(selected = selected, onClick = null, enabled = enabled)
        },
        modifier = Modifier.clickable(enabled = enabled, onClick = onSelect),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
}

@Composable
private fun AccentColorSetting(selected: AccentColor, onSelect: (AccentColor) -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text("Vurgu rengi", style = MaterialTheme.typography.bodyLarge)
        Text(
            text = "OLED temasında vurgu rengi",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AccentColor.entries.forEach { accent ->
                FilterChip(
                    selected = accent == selected,
                    onClick = { onSelect(accent) },
                    label = { Text(accent.label) },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(accent.color),
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun DensitySetting(selected: LayoutDensity, onSelect: (LayoutDensity) -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text("Yerleşim", style = MaterialTheme.typography.bodyLarge)
        Text(
            text = "Tuşlar arası boşluk ve kenar payı",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LayoutDensity.entries.forEach { density ->
                FilterChip(
                    selected = density == selected,
                    onClick = { onSelect(density) },
                    label = { Text(density.label) },
                )
            }
        }
    }
}

@Composable
private fun KeyStyleSetting(selected: KeyStyle, onSelect: (KeyStyle) -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text("Tuş görünümü", style = MaterialTheme.typography.bodyLarge)
        Text(
            text = "Tuşların köşe biçimi",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            KeyStyle.entries.forEach { style ->
                FilterChip(
                    selected = style == selected,
                    onClick = { onSelect(style) },
                    label = { Text(style.label) },
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KeyPreview(
                label = "7",
                style = selected,
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, GlassBorder),
            )
            KeyPreview("÷", selected, MaterialTheme.colorScheme.primaryContainer)
            KeyPreview("=", selected, MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun KeyPreview(
    label: String,
    style: KeyStyle,
    color: Color,
    border: BorderStroke? = null,
) {
    Surface(
        shape = style.shape,
        color = color,
        border = border,
        modifier = Modifier.size(width = 84.dp, height = 54.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun SettingSwitch(
    title: String,
    summary: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = {
            Text(summary, color = MaterialTheme.colorScheme.onSurfaceVariant)
        },
        trailingContent = {
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        },
        modifier = Modifier.clickable { onCheckedChange(!checked) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AngleModeSetting(mode: AngleMode, onChange: (AngleMode) -> Unit) {
    ListItem(
        headlineContent = { Text("Açı birimi") },
        supportingContent = {
            Text(
                "Trigonometri için varsayılan mod",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        trailingContent = {
            SingleChoiceSegmentedButtonRow {
                AngleMode.entries.forEachIndexed { index, item ->
                    SegmentedButton(
                        selected = mode == item,
                        onClick = { onChange(item) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = AngleMode.entries.size,
                        ),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            inactiveContainerColor = Color.Transparent,
                            inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    ) {
                        Text(if (item == AngleMode.DEGREE) "DEG" else "RAD")
                    }
                }
            }
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
}

@Composable
private fun ActionRow(
    icon: @Composable () -> Unit,
    title: String,
    summary: String,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = {
            Text(summary, color = MaterialTheme.colorScheme.onSurfaceVariant)
        },
        leadingContent = icon,
        trailingContent = trailing,
        modifier = Modifier.clickable(onClick = onClick),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
}
