package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ContactActionsHelper
import com.example.data.DealerEntity
import com.example.data.DraftOrderLine
import com.example.data.OrderEntity
import com.example.data.OrderItemEntity
import com.example.data.OrderStatus
import com.example.data.PaymentStatus
import com.example.data.SyncStatus
import com.example.ui.DmsUiState
import com.example.ui.components.CompanyLogoMark
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.Formatters
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.UserRole
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OfflineSlate
import com.example.ui.theme.OfflineSlateContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer

@Composable
fun OrdersScreen(
    state: DmsUiState,
    showNewOrderSheet: Boolean,
    selectedOrder: OrderEntity?,
    selectedOrderItems: List<OrderItemEntity>,
    onToggleNewOrderSheet: (Boolean) -> Unit,
    onSelectOrder: (OrderEntity?) -> Unit,
    onCreateOrder: (DealerEntity, List<DraftOrderLine>, Double, Double, String) -> Unit,
    onApproveOrder: (Long) -> Unit,
    onRejectOrder: (Long) -> Unit,
    onUpdateOrderStatus: (Long, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalAppStrings.current
    val isCompany = state.preferences.userRole == UserRole.COMPANY
    var selectedStatus by remember { mutableStateOf("All") }
    val statusFilters = listOf(
        "All",
        OrderStatus.PENDING_APPROVAL,
        OrderStatus.APPROVED,
        OrderStatus.DELIVERED,
        OrderStatus.CANCELLED,
    )
    val currency = state.preferences.currencySymbol

    val filteredOrders = remember(state.orders, selectedStatus) {
        if (selectedStatus == "All") state.orders
        else state.orders.filter { it.status == selectedStatus }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.ordersTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${state.pendingApprovalOrders.size} ${OrderStatus.PENDING_APPROVAL} • ${state.orders.count { it.syncStatus == SyncStatus.PENDING_SYNC }} ${s.queuedOffline}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Button(
                    onClick = { onToggleNewOrderSheet(true) },
                    modifier = Modifier.testTag("orders_new_button"),
                ) {
                    Icon(Icons.Rounded.AddShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(s.newButton)
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(statusFilters) { status ->
                    val count = if (status == OrderStatus.PENDING_APPROVAL) state.pendingApprovalOrders.size else 0
                    FilterChip(
                        selected = selectedStatus == status,
                        onClick = { selectedStatus = status },
                        label = {
                            Text(if (count > 0) "$status ($count)" else status)
                        },
                    )
                }
            }
        }

        if (filteredOrders.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.ReceiptLong,
                    title = "No $selectedStatus orders",
                    subtitle = "Book a new dealer order — it works seamlessly even offline.",
                )
            }
        } else {
            items(filteredOrders, key = { it.id }) { order ->
                OrderInvoiceCard(
                    order = order,
                    currencySymbol = currency,
                    isCompany = isCompany,
                    onClick = { onSelectOrder(order) },
                    onQuickApprove = { onApproveOrder(order.id) },
                )
            }
        }
    }

    if (showNewOrderSheet) {
        NewOrderBottomSheet(
            state = state,
            onDismiss = { onToggleNewOrderSheet(false) },
            onSubmit = { dealer, lines, discount, paid, notes ->
                onCreateOrder(dealer, lines, discount, paid, notes)
                onToggleNewOrderSheet(false)
            },
        )
    }

    if (selectedOrder != null) {
        val dealerPhone = state.dealers.firstOrNull { it.id == selectedOrder.dealerId }?.phone.orEmpty()
        OrderDetailBottomSheet(
            order = selectedOrder,
            dealerPhone = dealerPhone,
            items = selectedOrderItems,
            currencySymbol = currency,
            companyName = state.preferences.companyName,
            companyAddress = state.preferences.companyAddress,
            companyPhone = state.preferences.companyPhone,
            companyLogoPath = state.preferences.companyLogoPath,
            isCompany = isCompany,
            isBangla = state.preferences.languageCode == AppLanguage.BANGLA,
            onDismiss = { onSelectOrder(null) },
            onApprove = {
                onApproveOrder(selectedOrder.id)
                onSelectOrder(null)
            },
            onReject = {
                onRejectOrder(selectedOrder.id)
                onSelectOrder(null)
            },
            onUpdateStatus = { newStatus ->
                onUpdateOrderStatus(selectedOrder.id, newStatus)
                onSelectOrder(null)
            },
        )
    }
}

@Composable
private fun OrderInvoiceCard(
    order: OrderEntity,
    currencySymbol: String,
    isCompany: Boolean,
    onClick: () -> Unit,
    onQuickApprove: () -> Unit,
) {
    val s = LocalAppStrings.current
    val (statusBg, statusFg) = when (order.status) {
        OrderStatus.DELIVERED, OrderStatus.APPROVED -> SuccessGreenContainer to SuccessGreen
        OrderStatus.PENDING_APPROVAL, OrderStatus.PENDING -> WarningAmberContainer to WarningAmber
        OrderStatus.DRAFT -> OfflineSlateContainer to OfflineSlate
        else -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
    }
    val (payBg, payFg) = when (order.paymentStatus) {
        PaymentStatus.PAID -> SuccessGreenContainer to SuccessGreen
        PaymentStatus.PARTIAL -> WarningAmberContainer to WarningAmber
        else -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .testTag("order_card_${order.invoiceNo}"),
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(
            if (order.status == OrderStatus.PENDING_APPROVAL) 1.5.dp else 1.dp,
            if (order.status == OrderStatus.PENDING_APPROVAL) WarningAmber.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.outlineVariant,
        ),
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = order.invoiceNo,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    StatusPill(
                        text = "${s.placedByLabel}: ${order.placedByRole}",
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (order.syncStatus == SyncStatus.PENDING_SYNC) {
                        StatusPill(
                            text = s.statusOffline,
                            containerColor = OfflineSlateContainer,
                            contentColor = OfflineSlate,
                            icon = Icons.Rounded.CloudOff,
                        )
                    }
                }
                StatusPill(
                    text = order.status,
                    containerColor = statusBg,
                    contentColor = statusFg,
                    icon = if (order.status == OrderStatus.PENDING_APPROVAL) Icons.Rounded.HourglassTop else null,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = order.dealerName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${order.territory} • SR: ${order.srName} • ${Formatters.dateTime(order.createdAt)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = Formatters.currency(order.totalAmount, currencySymbol),
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                        fontWeight = FontWeight.Bold,
                    )
                    if (order.dueAmount > 0.0) {
                        Text(
                            text = "${s.dueBalanceLabel}: ${Formatters.currency(order.dueAmount, currencySymbol)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
                if (isCompany && order.status == OrderStatus.PENDING_APPROVAL) {
                    Button(
                        onClick = onQuickApprove,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("approve_btn_${order.invoiceNo}"),
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(s.approveAndSell, style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    StatusPill(text = order.paymentStatus, containerColor = payBg, contentColor = payFg)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewOrderBottomSheet(
    state: DmsUiState,
    onDismiss: () -> Unit,
    onSubmit: (DealerEntity, List<DraftOrderLine>, Double, Double, String) -> Unit,
) {
    val s = LocalAppStrings.current
    val requiresApproval = state.preferences.userRole != UserRole.COMPANY
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val currency = state.preferences.currencySymbol

    var expandedDealerMenu by remember { mutableStateOf(false) }
    var selectedDealer by remember { mutableStateOf(state.dealers.firstOrNull()) }
    val cart = remember { mutableStateMapOf<Long, Int>() }
    var discountText by remember { mutableStateOf("0") }
    var paidText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val selectedLines = remember(cart.toMap(), state.products) {
        cart.entries.mapNotNull { (productId, qty) ->
            if (qty <= 0) null
            else state.products.firstOrNull { it.id == productId }?.let { DraftOrderLine(it, qty) }
        }
    }
    val subtotal = selectedLines.sumOf { it.product.dealerRate * it.qty }
    val discount = (discountText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, subtotal)
    val tax = (subtotal - discount) * 0.05
    val total = subtotal - discount + tax

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    text = s.quickNewOrder,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                if (requiresApproval) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = WarningAmberContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = s.approvalRequiredHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF5A3B00),
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
            }

            item {
                ExposedDropdownMenuBox(
                    expanded = expandedDealerMenu,
                    onExpandedChange = { expandedDealerMenu = !expandedDealerMenu },
                ) {
                    OutlinedTextField(
                        value = selectedDealer?.let { "${it.shopName} (${it.territory})" } ?: "Select dealer",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(s.roleDealer) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDealerMenu) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                    )
                    ExposedDropdownMenu(
                        expanded = expandedDealerMenu,
                        onDismissRequest = { expandedDealerMenu = false },
                    ) {
                        state.dealers.forEach { dealer ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(dealer.shopName, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            "${dealer.territory} • ${Formatters.currency(dealer.dueBalance, currency)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                },
                                onClick = {
                                    selectedDealer = dealer
                                    expandedDealerMenu = false
                                },
                            )
                        }
                    }
                }
            }

            items(state.products.take(8), key = { it.id }) { product ->
                val qty = cart[product.id] ?: 0
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = if (qty > 0) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(
                        1.dp,
                        if (qty > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = product.name,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${product.packSize} • ${Formatters.currency(product.dealerRate, currency)} • Stock ${product.stockQty}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (qty > 0) cart[product.id] = qty - 1 },
                                enabled = qty > 0,
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease ${product.name}")
                            }
                            Text(
                                text = "$qty",
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                modifier = Modifier.padding(horizontal = 4.dp),
                            )
                            IconButton(
                                onClick = {
                                    if (qty < product.stockQty) cart[product.id] = qty + 1
                                },
                                enabled = qty < product.stockQty,
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Increase ${product.name}")
                            }
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = discountText,
                        onValueChange = { discountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        modifier = Modifier.weight(1f),
                        label = { Text("Discount ($currency)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = paidText,
                        onValueChange = { paidText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        modifier = Modifier.weight(1f),
                        label = { Text("Paid ($currency)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Notes") },
                    singleLine = true,
                )
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        SummaryRow("Subtotal", Formatters.currency(subtotal, currency))
                        SummaryRow("Discount", "-${Formatters.currency(discount, currency)}")
                        SummaryRow("VAT / Tax (5%)", Formatters.currency(tax, currency))
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        SummaryRow("Grand Total", Formatters.currency(total, currency), bold = true)
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        val dealer = selectedDealer ?: return@Button
                        onSubmit(dealer, selectedLines, discount, paidText.toDoubleOrNull() ?: 0.0, notes)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("submit_new_order_button"),
                    enabled = selectedDealer != null && selectedLines.isNotEmpty(),
                ) {
                    Text(
                        text = when {
                            requiresApproval -> s.submitForApproval
                            state.isEffectivelyOnline -> s.bookOrder
                            else -> s.saveOrderOffline
                        },
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OrderDetailBottomSheet(
    order: OrderEntity,
    dealerPhone: String,
    items: List<OrderItemEntity>,
    currencySymbol: String,
    companyName: String,
    companyAddress: String,
    companyPhone: String,
    companyLogoPath: String,
    isCompany: Boolean,
    isBangla: Boolean,
    onDismiss: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onUpdateStatus: (String) -> Unit,
) {
    val s = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current

    val noticeMessage = remember(order, isBangla, currencySymbol, companyName, companyAddress, companyPhone) {
        ContactActionsHelper.buildOrderNoticeMessage(
            invoiceNo = order.invoiceNo,
            dealerName = order.dealerName,
            status = order.status,
            totalAmount = order.totalAmount,
            dueAmount = order.dueAmount,
            currencySymbol = currencySymbol,
            isBangla = isBangla,
        ) + "\n$companyName" +
            (if (companyAddress.isNotBlank()) "\n$companyAddress" else "") +
            (if (companyPhone.isNotBlank()) "\nTel: $companyPhone" else "")
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(16.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CompanyLogoMark(
                        logoPath = companyLogoPath,
                        size = 48.dp,
                        cornerRadius = 12.dp,
                        containerColor = Color.White.copy(alpha = 0.2f),
                        iconTint = Color.White,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = companyName.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                        if (companyAddress.isNotBlank()) {
                            Text(
                                text = companyAddress,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = "${order.invoiceNo} • ${order.status}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${order.dealerName} • ${s.placedByLabel}: ${order.placedByRole}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                        )
                    }
                }
            }

            // Call / SMS / WhatsApp Quick Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { ContactActionsHelper.dialPhone(context, dealerPhone) },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(s.callAction, maxLines = 1)
                }
                OutlinedButton(
                    onClick = { ContactActionsHelper.sendSms(context, dealerPhone, noticeMessage) },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Rounded.Sms, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(s.smsAction, maxLines = 1)
                }
                OutlinedButton(
                    onClick = { ContactActionsHelper.openWhatsApp(context, dealerPhone, noticeMessage) },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp), tint = SuccessGreen)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(s.whatsappAction, maxLines = 1)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items.forEach { line ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(line.productName, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${line.qty} × ${Formatters.currency(line.unitRate, currencySymbol)} (${line.packSize})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            Formatters.currency(line.lineTotal, currencySymbol),
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        )
                    }
                }
            }

            HorizontalDivider()
            SummaryRow("Grand Total", Formatters.currency(order.totalAmount, currencySymbol), bold = true)
            SummaryRow("Paid", Formatters.currency(order.paidAmount, currencySymbol))
            SummaryRow("Due", Formatters.currency(order.dueAmount, currencySymbol), bold = order.dueAmount > 0)

            // Company Approval Buttons
            if (isCompany && order.status == OrderStatus.PENDING_APPROVAL) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onReject,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    ) {
                        Icon(Icons.Rounded.Cancel, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.rejectOrder)
                    }
                    Button(
                        onClick = onApprove,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sheet_approve_order_button"),
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.approveAndSell)
                    }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { Formatters.shareText(context, "Invoice ${order.invoiceNo}", noticeMessage) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.share)
                    }
                    if (isCompany && order.status == OrderStatus.APPROVED) {
                        Button(
                            onClick = { onUpdateStatus(OrderStatus.DELIVERED) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(s.markDelivered)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, bold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        )
        Text(
            text = value,
            style = (if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium)
                .copy(fontFamily = JetBrainsMonoFontFamily),
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
        )
    }
}
