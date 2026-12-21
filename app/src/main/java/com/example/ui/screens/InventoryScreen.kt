package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ProductCategory
import com.example.data.ProductEntity
import com.example.data.StockMovementEntity
import com.example.ui.DmsUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.Formatters
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    state: DmsUiState,
    openStockSheetProduct: ProductEntity?,
    onSelectProductForStock: (ProductEntity?) -> Unit,
    onAdjustStock: (ProductEntity, String, Int, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    var showMovements by remember { mutableStateOf(false) }
    val s = LocalAppStrings.current

    val filters = listOf("All", "Low Stock") + ProductCategory.ALL
    val currency = state.preferences.currencySymbol

    val filteredProducts = remember(state.products, searchQuery, selectedFilter) {
        state.products.filter { product ->
            val matchesFilter = when (selectedFilter) {
                "All" -> true
                "Low Stock" -> product.stockQty <= product.lowStockThreshold
                else -> product.category == selectedFilter
            }
            val matchesSearch = searchQuery.isBlank() ||
                product.name.contains(searchQuery, ignoreCase = true) ||
                product.formulation.contains(searchQuery, ignoreCase = true) ||
                product.sku.contains(searchQuery, ignoreCase = true) ||
                product.targetCrops.contains(searchQuery, ignoreCase = true)
            matchesFilter && matchesSearch
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Editorial Crop Protection Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .clip(MaterialTheme.shapes.large),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_cat_crop_care),
                    contentDescription = stringResource(R.string.content_desc_crop_care),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xDD073E27), Color(0x700B5D3B)),
                            ),
                        ),
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = s.warehouseStockTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${state.products.size} ${s.skusCountLabel} • ${Formatters.compactCurrency(state.stockValuation, currency)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        StatusPill(
                            text = "${state.lowStockProducts.size} ${s.lowStockAlertsPill}",
                            containerColor = WarningAmber,
                            contentColor = Color.White,
                            icon = Icons.Rounded.WarningAmber,
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.small)
                            .clickable { showMovements = !showMovements },
                        color = Color.White.copy(alpha = 0.2f),
                        contentColor = Color.White,
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Rounded.SwapVert, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(
                                text = if (showMovements) s.catalogToggle else s.ledgerToggle,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        }

        if (!showMovements) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("inventory_search_input"),
                    placeholder = { Text(s.searchStockHint) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filters) { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter) },
                            modifier = Modifier.testTag("inventory_filter_${filter.lowercase().replace(" ", "_")}"),
                        )
                    }
                }
            }

            if (filteredProducts.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Inventory2,
                        title = "No matching products",
                        subtitle = "Try clearing your search or selecting a different agro category.",
                    )
                }
            } else {
                items(filteredProducts, key = { it.id }) { product ->
                    ProductStockCard(
                        product = product,
                        currencySymbol = currency,
                        onAdjustClick = { onSelectProductForStock(product) },
                    )
                }
            }
        } else {
            item {
                Text(
                    text = "Recent Stock Movements Ledger",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                )
            }
            items(state.stockMovements, key = { it.id }) { movement ->
                StockMovementRow(movement)
            }
        }
    }

    if (openStockSheetProduct != null) {
        StockAdjustBottomSheet(
            product = openStockSheetProduct,
            onDismiss = { onSelectProductForStock(null) },
            onConfirm = { type, qty, reason ->
                onAdjustStock(openStockSheetProduct, type, qty, reason)
                onSelectProductForStock(null)
            },
        )
    }
}

@Composable
private fun ProductStockCard(
    product: ProductEntity,
    currencySymbol: String,
    onAdjustClick: () -> Unit,
) {
    val maxBar = (product.reorderQty * 1.5f).coerceAtLeast(product.stockQty.toFloat()).coerceAtLeast(50f)
    val stockRatio = (product.stockQty / maxBar).coerceIn(0f, 1f)
    val statusColor = when {
        product.isOutOfStock -> MaterialTheme.colorScheme.error
        product.isLowStock -> WarningAmber
        else -> SuccessGreen
    }
    val statusBg = when {
        product.isOutOfStock -> MaterialTheme.colorScheme.errorContainer
        product.isLowStock -> WarningAmberContainer
        else -> SuccessGreenContainer
    }
    val statusLabel = when {
        product.isOutOfStock -> "Out of Stock"
        product.isLowStock -> "Low Stock"
        else -> "Healthy"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onAdjustClick)
            .testTag("product_card_${product.sku}"),
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = product.sku,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                        StatusPill(
                            text = product.category,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${product.formulation} • ${product.packSize}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                StatusPill(
                    text = statusLabel,
                    containerColor = statusBg,
                    contentColor = statusColor,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Dealer Rate: ${Formatters.currency(product.dealerRate, currencySymbol)}",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "MRP ${Formatters.currency(product.mrp, currencySymbol)} • Batch ${product.batchNo} (Exp ${product.expiryDate})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onAdjustClick),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text(
                        text = "Adjust",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LinearProgressIndicator(
                    progress = { stockRatio },
                    modifier = Modifier
                        .weight(1f)
                        .height(7.dp)
                        .clip(RoundedCornerShape(99.dp)),
                    color = statusColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
                Text(
                    text = "${product.stockQty} ${product.unitLabel}",
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = statusColor,
                )
            }

            if (product.targetCrops.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Crops: ${product.targetCrops}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun StockMovementRow(movement: StockMovementEntity) {
    val isIncoming = movement.qtyDelta >= 0
    val badgeBg = if (isIncoming) SuccessGreenContainer else MaterialTheme.colorScheme.errorContainer
    val badgeFg = if (isIncoming) SuccessGreen else MaterialTheme.colorScheme.error

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusPill(
                        text = movement.type,
                        containerColor = badgeBg,
                        contentColor = badgeFg,
                    )
                    Text(
                        text = movement.referenceNo,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = movement.productName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${movement.reason} • ${Formatters.relativeTime(movement.timestamp)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (isIncoming) "+${movement.qtyDelta}" else "${movement.qtyDelta}",
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = badgeFg,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Bal ${movement.stockAfter}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StockAdjustBottomSheet(
    product: ProductEntity,
    onDismiss: () -> Unit,
    onConfirm: (type: String, qty: Int, reason: String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val types = listOf("IN", "RETURN", "DAMAGE")
    var selectedType by remember { mutableStateOf("IN") }
    var qtyText by remember { mutableStateOf("20") }
    var reason by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Adjust Stock • ${product.name}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Current Balance: ${product.stockQty} ${product.unitLabel} • Batch ${product.batchNo}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                types.forEachIndexed { index, type ->
                    SegmentedButton(
                        selected = selectedType == type,
                        onClick = { selectedType = type },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = types.size),
                    ) {
                        Text(
                            when (type) {
                                "IN" -> "Stock In"
                                "RETURN" -> "Return"
                                else -> "Damage"
                            },
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(
                    onClick = {
                        val cur = qtyText.toIntOrNull() ?: 0
                        if (cur > 1) qtyText = (cur - 5).coerceAtLeast(1).toString()
                    },
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity")
                }
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it.filter(Char::isDigit) },
                    modifier = Modifier.weight(1f),
                    label = { Text("Quantity (${product.unitLabel})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
                IconButton(
                    onClick = {
                        val cur = qtyText.toIntOrNull() ?: 0
                        qtyText = (cur + 5).toString()
                    },
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Increase quantity")
                }
            }

            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Reason / GRN or Return Note") },
                placeholder = {
                    Text(
                        when (selectedType) {
                            "IN" -> "e.g. Depot dispatch GRN-504"
                            "RETURN" -> "e.g. Unsold seasonal return"
                            else -> "e.g. Leaked container during transit"
                        },
                    )
                },
                singleLine = true,
            )

            Button(
                onClick = {
                    val qty = qtyText.toIntOrNull() ?: 0
                    if (qty > 0) onConfirm(selectedType, qty, reason)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("confirm_stock_adjust_button"),
                enabled = (qtyText.toIntOrNull() ?: 0) > 0,
            ) {
                Text(
                    text = when (selectedType) {
                        "IN" -> "Add Stock to Warehouse"
                        "RETURN" -> "Log Product Return"
                        else -> "Record Damaged Goods"
                    },
                    style = MaterialTheme.typography.titleSmall,
                )
            }
        }
    }
}
