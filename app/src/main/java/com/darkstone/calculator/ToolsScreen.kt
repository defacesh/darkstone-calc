package com.darkstone.calculator

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Percent
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class ToolCategory(val title: String) {
    Everyday("Günlük"),
    Convert("Dönüştürme"),
    Finance("Finans"),
}

private enum class Tool(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val category: ToolCategory,
) {
    Percentage("Yüzde", "Yüzdesini, artışını ve azalışını hesapla", Icons.Outlined.Percent, ToolCategory.Everyday),
    Average("Ortalama", "Sayıların toplamı, ortalaması, aralığı", Icons.Outlined.Functions, ToolCategory.Everyday),
    Discount("İndirim & Bahşiş", "İndirimli fiyat ve bahşiş", Icons.Outlined.LocalOffer, ToolCategory.Everyday),
    UnitPrice("Birim Fiyat", "Gramaj, ml veya adet başına maliyet", Icons.Outlined.ShoppingCart, ToolCategory.Everyday),
    DateDiff("Tarih / Yaş", "İki tarih arası gün farkı ve yaş", Icons.Outlined.Event, ToolCategory.Everyday),
    Ratio("Oran / Kural-ı Üç", "Doğru orantı ve ölçekleme", Icons.Outlined.CompareArrows, ToolCategory.Everyday),
    Converter("Birim Dönüştürücü", "Uzunluk, alan, hacim, hız, zaman, enerji, veri…", Icons.Outlined.SwapHoriz, ToolCategory.Convert),
    BaseConverter("Sayı Tabanları", "İkilik, sekizlik, onluk, onaltılık", Icons.Outlined.Code, ToolCategory.Convert),
    Vat("KDV", "KDV dahil ve hariç tutarlar", Icons.Outlined.ReceiptLong, ToolCategory.Finance),
    Loan("Kredi / Taksit", "Taksit tutarı, toplam geri ödeme, faiz", Icons.Outlined.AccountBalance, ToolCategory.Finance),
}

@Composable
fun ToolsScreen(onBack: () -> Unit) {
    var selectedName by rememberSaveable { mutableStateOf<String?>(null) }
    var filterName by rememberSaveable { mutableStateOf<String?>(null) }
    val selected = selectedName?.let { Tool.valueOf(it) }
    val filter = filterName?.let { ToolCategory.valueOf(it) }
    val gridState = rememberLazyGridState()
    var resetKey by rememberSaveable { mutableIntStateOf(0) }

    BackHandler(enabled = selected != null) { selectedName = null }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            ScreenTopBar(
                title = selected?.title ?: "",
                onBack = {
                    if (selected != null) {
                        selectedName = null
                    } else {
                        onBack()
                    }
                },
                actions = {
                    if (selected != null) {
                        IconButton(onClick = { resetKey++ }) {
                            Icon(
                                Icons.Outlined.RestartAlt,
                                contentDescription = "Girişleri sıfırla",
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        Crossfade(targetState = selected, label = "toolScreen") { current ->
            if (current == null) {
                ToolHub(
                    padding = padding,
                    filter = filter,
                    onFilter = { filterName = it?.name },
                    onOpen = { selectedName = it.name },
                    gridState = gridState,
                )
            } else {
                ToolDetail(tool = current, padding = padding, resetKey = resetKey)
            }
        }
    }
}

@Composable
private fun ToolHub(
    padding: PaddingValues,
    filter: ToolCategory?,
    onFilter: (ToolCategory?) -> Unit,
    onOpen: (Tool) -> Unit,
    gridState: LazyGridState,
) {
    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Adaptive(minSize = 168.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)) {
                Text("Araçlar", style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Hesap, dönüştürme ve finans araçları tek yerde",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ToolChip("Tümü", selected = filter == null) { onFilter(null) }
                ToolCategory.entries.forEach { category ->
                    ToolChip(category.title, selected = filter == category) { onFilter(category) }
                }
            }
        }
        ToolCategory.entries.forEach { category ->
            val tools = Tool.entries.filter {
                it.category == category && (filter == null || filter == category)
            }
            if (tools.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp, start = 4.dp),
                    )
                }
                items(tools, key = { it.name }) { tool ->
                    ToolCard(tool = tool, onClick = { onOpen(tool) })
                }
            }
        }
    }
}

@Composable
private fun ToolDetail(tool: Tool, padding: PaddingValues, resetKey: Int) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ToolIcon(icon = tool.icon, size = 48.dp)
            Spacer(Modifier.width(12.dp))
            Text(
                text = tool.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        // Sıfırla düğmesi, araç girişlerini yeniden oluşturarak temizler.
        key(resetKey) {
            when (tool) {
                Tool.Percentage -> PercentageTool()
                Tool.Vat -> VatTool()
                Tool.Discount -> DiscountTool()
                Tool.Converter -> ConverterTool()
                Tool.Average -> AverageTool()
                Tool.UnitPrice -> UnitPriceTool()
                Tool.DateDiff -> DateDiffTool()
                Tool.BaseConverter -> BaseConverterTool()
                Tool.Loan -> LoanTool()
                Tool.Ratio -> RatioTool()
            }
        }
    }
}

@Composable
private fun ToolIcon(icon: ImageVector, size: Dp = 42.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.32f))
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.tertiaryContainer,
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(size * 0.5f),
        )
    }
}

@Composable
private fun ToolCard(tool: Tool, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = GlassFill,
        border = BorderStroke(1.dp, GlassBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 152.dp)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ToolIcon(tool.icon)
            Text(tool.title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = tool.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PercentageTool() {
    var amount by rememberSaveable { mutableStateOf("") }
    var percent by rememberSaveable { mutableStateOf("") }
    val value = ToolMath.parseNumber(amount)
    val ratio = ToolMath.parseNumber(percent)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NumberField(amount, { amount = it }, "Tutar")
        NumberField(percent, { percent = it }, "Yüzde (%)")
        if (value != null && ratio != null) {
            ResultsCard {
                ResultRow("${fmt(value)} × %${fmt(ratio)}", fmt(ToolMath.percentOf(value, ratio)))
                ResultRow("Artış (+%${fmt(ratio)})", fmt(value * (1 + ratio / 100)))
                ResultRow("Azalış (−%${fmt(ratio)})", fmt(value * (1 - ratio / 100)))
            }
        } else {
            EmptyHint()
        }
    }
}

@Composable
private fun VatTool() {
    var amount by rememberSaveable { mutableStateOf("") }
    var rate by rememberSaveable { mutableStateOf("20") }
    val value = ToolMath.parseNumber(amount)
    val rateValue = ToolMath.parseNumber(rate)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NumberField(amount, { amount = it }, "Tutar")
        NumberField(rate, { rate = it }, "KDV oranı (%)")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("1", "10", "20").forEach { quick ->
                ToolChip(quick + "%", selected = rate == quick) { rate = quick }
            }
        }
        if (value != null && rateValue != null) {
            val fromNet = ToolMath.vat(value, rateValue, amountIsGross = false)
            val fromGross = ToolMath.vat(value, rateValue, amountIsGross = true)
            ResultsCard {
                SubTitle("Tutar KDV hariç ise")
                ResultRow("KDV", fmt(fromNet.vat))
                ResultRow("KDV dahil toplam", fmt(fromNet.gross))
                Spacer(Modifier.height(8.dp))
                SubTitle("Tutar KDV dahil ise")
                ResultRow("KDV hariç", fmt(fromGross.net))
                ResultRow("KDV", fmt(fromGross.vat))
            }
        } else {
            EmptyHint()
        }
    }
}

@Composable
private fun DiscountTool() {
    var price by rememberSaveable { mutableStateOf("") }
    var discount by rememberSaveable { mutableStateOf("") }
    var tip by rememberSaveable { mutableStateOf("") }
    val priceValue = ToolMath.parseNumber(price)
    val discountValue = ToolMath.parseNumber(discount) ?: 0.0
    val tipValue = ToolMath.parseNumber(tip) ?: 0.0

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NumberField(price, { price = it }, "Fiyat")
        NumberField(discount, { discount = it }, "İndirim (%)")
        NumberField(tip, { tip = it }, "Bahşiş (%)")
        if (priceValue != null) {
            val breakdown = ToolMath.discount(priceValue, discountValue, tipValue)
            ResultsCard {
                ResultRow("İndirimli fiyat", fmt(breakdown.discounted))
                ResultRow("Bahşiş", fmt(breakdown.tip))
                ResultRow("Ödenecek toplam", fmt(breakdown.total))
            }
        } else {
            EmptyHint()
        }
    }
}

@Composable
private fun ConverterTool() {
    var categoryIndex by rememberSaveable { mutableIntStateOf(0) }
    var unitIndex by rememberSaveable { mutableIntStateOf(0) }
    var value by rememberSaveable { mutableStateOf("1") }

    val categories = ToolMath.categories
    val category = categories[categoryIndex.coerceIn(categories.indices)]
    val fromUnit = category.units.getOrElse(unitIndex) { category.units.first() }
    val input = ToolMath.parseNumber(value)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ChipRow(
            labels = categories.map { it.name },
            selectedIndex = categoryIndex,
            onSelect = {
                categoryIndex = it
                unitIndex = 0
            },
        )
        ChipRow(
            labels = category.units.map { "${it.name} (${it.symbol})" },
            selectedIndex = unitIndex,
            onSelect = { unitIndex = it },
        )
        NumberField(value, { value = it }, "Değer")
        if (input != null) {
            ResultsCard {
                category.units.filter { it != fromUnit }.forEach { unit ->
                    ResultRow(
                        label = "${unit.name} (${unit.symbol})",
                        value = fmt(ToolMath.convert(input, fromUnit, unit)),
                    )
                }
            }
        } else {
            EmptyHint()
        }
    }
}

@Composable
private fun AverageTool() {
    var text by rememberSaveable { mutableStateOf("") }
    val values = ToolMath.parseNumbers(text)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NumberField(text, { text = it }, "Sayılar (boşluk veya ; ile ayırın)")
        if (values.isNotEmpty()) {
            ResultsCard {
                ResultRow("Adet", values.size.toString())
                ResultRow("Toplam", fmt(values.sum()))
                ResultRow("Ortalama", fmt(ToolMath.average(values) ?: 0.0))
                ResultRow("En küçük", fmt(values.min()))
                ResultRow("En büyük", fmt(values.max()))
            }
        } else {
            EmptyHint()
        }
    }
}

@Composable
private fun UnitPriceTool() {
    var unitIndex by rememberSaveable { mutableIntStateOf(0) }
    var priceA by rememberSaveable { mutableStateOf("") }
    var quantityA by rememberSaveable { mutableStateOf("") }
    var priceB by rememberSaveable { mutableStateOf("") }
    var quantityB by rememberSaveable { mutableStateOf("") }

    val unitLabels = listOf("Gram (g)", "Mililitre (ml)", "Adet")
    val unitShort = listOf("g", "ml", "adet")[unitIndex]

    val priceAValue = ToolMath.parseNumber(priceA)
    val quantityAValue = ToolMath.parseNumber(quantityA)
    val priceBValue = ToolMath.parseNumber(priceB)
    val quantityBValue = ToolMath.parseNumber(quantityB)
    val unitA = if (priceAValue != null && quantityAValue != null) {
        ToolMath.unitPrice(priceAValue, quantityAValue)
    } else {
        null
    }
    val unitB = if (priceBValue != null && quantityBValue != null) {
        ToolMath.unitPrice(priceBValue, quantityBValue)
    } else {
        null
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ChipRow(unitLabels, unitIndex) { unitIndex = it }
        SubTitle("Ürün A")
        NumberField(priceA, { priceA = it }, "Fiyat")
        NumberField(quantityA, { quantityA = it }, "Miktar ($unitShort)")
        SubTitle("Ürün B")
        NumberField(priceB, { priceB = it }, "Fiyat")
        NumberField(quantityB, { quantityB = it }, "Miktar ($unitShort)")
        if (unitA != null || unitB != null) {
            ResultsCard {
                if (unitA != null) ResultRow("A birim fiyatı", "${fmt(unitA)} / $unitShort")
                if (unitB != null) ResultRow("B birim fiyatı", "${fmt(unitB)} / $unitShort")
                if (unitA != null && unitB != null && unitA > 0 && unitB > 0) {
                    val cheaper = if (unitA < unitB) "A" else "B"
                    val difference = abs(unitA - unitB) / maxOf(unitA, unitB) * 100
                    ResultRow("Daha ucuz", "$cheaper (%${fmt(difference)})")
                }
            }
        } else {
            EmptyHint()
        }
    }
}

@Composable
private fun DateField(label: String, date: SimpleDate, onPick: (SimpleDate) -> Unit) {
    var showCalendar by remember { mutableStateOf(false) }
    OutlinedButton(
        onClick = { showCalendar = true },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
    ) {
        Text(label, modifier = Modifier.weight(1f), textAlign = TextAlign.Start)
        Text(date.format(), fontWeight = FontWeight.Medium)
    }
    if (showCalendar) {
        CalendarDialog(
            initial = date,
            onDismiss = { showCalendar = false },
            onConfirm = {
                onPick(it)
                showCalendar = false
            },
        )
    }
}

@Composable
private fun DateDiffTool() {
    var startText by rememberSaveable { mutableStateOf(SimpleDate.today().format()) }
    var endText by rememberSaveable { mutableStateOf(SimpleDate.today().format()) }
    val start = SimpleDate.parse(startText) ?: SimpleDate.today()
    val end = SimpleDate.parse(endText) ?: SimpleDate.today()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DateField("Başlangıç", start) { startText = it.format() }
        DateField("Bitiş", end) { endText = it.format() }
        val difference = ToolMath.daysBetween(start, end)
        ResultsCard {
            ResultRow("Gün farkı", fmt(abs(difference).toDouble()))
            ResultRow("Hafta", "${abs(difference) / 7} hafta ${abs(difference) % 7} gün")
            if (end >= start) {
                val age = ToolMath.ageBetween(start, end)
                ResultRow("Yaş", "${age.years} yıl ${age.months} ay ${age.days} gün")
            }
        }
    }
}

@Composable
private fun BaseConverterTool() {
    var input by rememberSaveable { mutableStateOf("") }
    var radixIndex by rememberSaveable { mutableIntStateOf(2) }
    val radices = listOf(2, 8, 10, 16)
    val radix = radices[radixIndex]
    val value = ToolMath.parseBase(input, radix)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ChipRow(
            labels = radices.map { baseName(it) },
            selectedIndex = radixIndex,
            onSelect = { radixIndex = it },
        )
        NumberField(
            value = input,
            onValueChange = { input = it },
            label = "Girdi (${baseName(radix)}, taban $radix)",
            keyboardType = KeyboardType.Text,
        )
        if (value != null) {
            ResultsCard {
                radices.forEach { base ->
                    ResultRow("${baseName(base)} ($base)", ToolMath.formatBase(value, base))
                }
            }
        } else {
            EmptyHint()
        }
    }
}

private fun baseName(radix: Int): String = when (radix) {
    2 -> "İkilik"
    8 -> "Sekizlik"
    10 -> "Onluk"
    16 -> "Onaltılık"
    else -> "Taban $radix"
}

@Composable
private fun LoanTool() {
    var amount by rememberSaveable { mutableStateOf("") }
    var rate by rememberSaveable { mutableStateOf("") }
    var count by rememberSaveable { mutableStateOf("") }

    val principal = ToolMath.parseNumber(amount)
    val rateValue = ToolMath.parseNumber(rate)
    val installments = ToolMath.parseNumber(count)?.roundToInt()
    val breakdown = if (principal != null && rateValue != null && installments != null) {
        ToolMath.loan(principal, rateValue, installments)
    } else {
        null
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NumberField(amount, { amount = it }, "Kredi tutarı")
        NumberField(rate, { rate = it }, "Aylık faiz (%)")
        NumberField(count, { count = it }, "Taksit sayısı")
        if (breakdown != null) {
            ResultsCard {
                ResultRow("Aylık taksit", fmt(breakdown.installment))
                ResultRow("Toplam geri ödeme", fmt(breakdown.total))
                ResultRow("Faiz/komisyon", fmt(breakdown.interest))
            }
        } else {
            EmptyHint()
        }
    }
}

@Composable
private fun RatioTool() {
    var a by rememberSaveable { mutableStateOf("") }
    var b by rememberSaveable { mutableStateOf("") }
    var c by rememberSaveable { mutableStateOf("") }

    val aValue = ToolMath.parseNumber(a)
    val bValue = ToolMath.parseNumber(b)
    val cValue = ToolMath.parseNumber(c)
    val x = if (aValue != null && bValue != null && cValue != null) {
        ToolMath.ruleOfThree(aValue, bValue, cValue)
    } else {
        null
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "A : B = C : X",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        NumberField(a, { a = it }, "A")
        NumberField(b, { b = it }, "B")
        NumberField(c, { c = it }, "C")
        if (x != null && aValue != null && bValue != null) {
            ResultsCard {
                ResultRow("X", fmt(x))
                if (aValue != 0.0) ResultRow("Ölçek (B / A)", fmt(bValue / aValue))
            }
        } else {
            EmptyHint()
        }
    }
}

@Composable
private fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Decimal,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        trailingIcon = if (value.isNotEmpty()) {
            {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(Icons.Outlined.Close, contentDescription = "Temizle")
                }
            }
        } else {
            null
        },
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ResultsCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
    ) {
        Box(
            modifier = Modifier.background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        GlassFillSoft,
                    ),
                ),
            ),
        ) {
            // Sonuç değerleri uzun basıp kopyalanabilir.
            SelectionContainer {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    content = content,
                )
            }
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun SubTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
    )
}

@Composable
private fun EmptyHint() {
    Text(
        text = "Sonucu görmek için değerleri girin",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(4.dp),
    )
}

@Composable
private fun ChipRow(labels: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        labels.forEachIndexed { index, label ->
            ToolChip(
                label = label,
                selected = index == selectedIndex,
                onClick = { onSelect(index) },
            )
        }
    }
}

@Composable
private fun ToolChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = CircleShape,
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            Color.Transparent
        },
        contentColor = if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 7.dp),
        )
    }
}

private fun fmt(value: Double): String = ToolMath.format(value)
