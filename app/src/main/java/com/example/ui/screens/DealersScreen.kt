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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ContactActionsHelper
import com.example.data.DealerEntity
import com.example.data.PaymentCollectionEntity
import com.example.data.PaymentMode
import com.example.data.SalesRepEntity
import com.example.data.SyncStatus
import com.example.ui.DmsUiState
import com.example.ui.components.Formatters
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.BrandGold
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OfflineSlate
import com.example.ui.theme.OfflineSlateContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer

@Composable
fun DealersScreen(
    state: DmsUiState,
    collectSheetDealer: DealerEntity?,
    onOpenCollectForDealer: (DealerEntity?) -> Unit,
    onCollectPayment: (DealerEntity, Double, String, String, String) -> Unit,
    onAddDealer: (String, String, String, String, String, String, Double, String) -> Unit,
    onSendDueReminder: (DealerEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedSection by remember { mutableIntStateOf(0) }
    var showAddDealerSheet by remember { mutableStateOf(false) }
    var reminderDealer by remember { mutableStateOf<DealerEntity?>(null) }
    val s = LocalAppStrings.current
    val isBangla = state.preferences.languageCode == AppLanguage.BANGLA
    val currency = state.preferences.currencySymbol
    val tabs = listOf(s.tabShopsDues, s.tabCollections, s.tabSrTeam)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Harvest Banner Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(114.dp)
                    .clip(MaterialTheme.shapes.large),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_cat_harvest),
                    contentDescription = stringResource(R.string.content_desc_harvest),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xE0063B25), Color(0x880B5D3B)),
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
                            text = s.dealersLedgerTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${s.totalDueLabel}: ${Formatters.currency(state.totalPendingDues, currency)}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = BrandGold,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${state.dealers.size} ${s.dealersCountLabel} • ${state.salesReps.size} ${s.activeSrsLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f),
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.small)
                            .clickable { showAddDealerSheet = true }
                            .testTag("add_dealer_button"),
                        color = Color.White.copy(alpha = 0.22f),
                        contentColor = Color.White,
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(s.addShopButton, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                tabs.forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = selectedSection == idx,
                        onClick = { selectedSection = idx },
                        shape = SegmentedButtonDefaults.itemShape(idx, tabs.size),
                    ) {
                        Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        when (selectedSection) {
            0 -> {
                items(state.dealers, key = { it.id }) { dealer ->
                    DealerAccountCard(
                        dealer = dealer,
                        currencySymbol = currency,
                        isBangla = isBangla,
                        onCollectClick = { onOpenCollectForDealer(dealer) },
                        onRemindClick = { reminderDealer = dealer },
                    )
                }
            }
            1 -> {
                items(state.collections, key = { it.id }) { receipt ->
                    CollectionReceiptCard(receipt = receipt, currencySymbol = currency)
                }
            }
            else -> {
                items(state.salesReps, key = { it.id }) { rep ->
                    SalesRepCard(rep = rep, currencySymbol = currency)
                }
            }
        }
    }

    if (reminderDealer != null) {
        DueReminderBottomSheet(
            dealer = reminderDealer!!,
            currencySymbol = currency,
            isBangla = isBangla,
            onDismiss = { reminderDealer = null },
            onSendPushReminder = {
                onSendDueReminder(reminderDealer!!)
                reminderDealer = null
            },
        )
    }

    if (collectSheetDealer != null) {
        CollectPaymentBottomSheet(
            dealer = collectSheetDealer,
            currencySymbol = currency,
            isOnline = state.isEffectivelyOnline,
            onDismiss = { onOpenCollectForDealer(null) },
            onConfirm = { amount, mode, ref, notes ->
                onCollectPayment(collectSheetDealer, amount, mode, ref, notes)
                onOpenCollectForDealer(null)
            },
        )
    }

    if (showAddDealerSheet) {
        AddDealerBottomSheet(
            srNames = state.salesReps.map { it.name }.ifEmpty { listOf("Tanvir Ahmed") },
            onDismiss = { showAddDealerSheet = false },
            onAdd = { shop, owner, territory, phone, addr, tier, limit, sr ->
                onAddDealer(shop, owner, territory, phone, addr, tier, limit, sr)
                showAddDealerSheet = false
            },
        )
    }
}

@Composable
private fun DealerAccountCard(
    dealer: DealerEntity,
    currencySymbol: String,
    isBangla: Boolean,
    onCollectClick: () -> Unit,
    onRemindClick: () -> Unit,
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val reminderMsg = remember(dealer, currencySymbol, isBangla) {
        ContactActionsHelper.buildDueReminderMessage(
            dealerName = dealer.shopName,
            ownerName = dealer.ownerName,
            dueAmount = dealer.dueBalance,
            currencySymbol = currencySymbol,
            isBangla = isBangla,
        )
    }
    val utilColor = when {
        dealer.creditUtilization >= 0.8f -> MaterialTheme.colorScheme.error
        dealer.creditUtilization >= 0.45f -> WarningAmber
        else -> SuccessGreen
    }
    val tierBg = when (dealer.tier) {
        "Platinum" -> MaterialTheme.colorScheme.primaryContainer
        "Gold" -> WarningAmberContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val tierFg = when (dealer.tier) {
        "Platinum" -> MaterialTheme.colorScheme.primary
        "Gold" -> WarningAmber
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dealer_card_${dealer.code}"),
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Storefront,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    Column {
                        Text(
                            text = dealer.shopName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${dealer.ownerName} • ${dealer.territory}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                StatusPill(text = dealer.tier, containerColor = tierBg, contentColor = tierFg)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = s.dueBalanceLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = Formatters.currency(dealer.dueBalance, currencySymbol),
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = if (dealer.dueBalance > 0) MaterialTheme.colorScheme.error else SuccessGreen,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Button(
                    onClick = onCollectClick,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("collect_btn_${dealer.code}"),
                ) {
                    Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(s.collectButton)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { dealer.creditUtilization.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(99.dp)),
                color = utilColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            Spacer(modifier = Modifier.height(5.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${s.creditLimitLabel} ${Formatters.compactCurrency(dealer.creditLimit, currencySymbol)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "SR: ${dealer.srName} • ${dealer.phone}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick Contact & Due Reminder Action Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ContactMiniButton(
                    label = s.callAction,
                    icon = Icons.Rounded.Call,
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = { ContactActionsHelper.dialPhone(context, dealer.phone) },
                    modifier = Modifier.weight(1f),
                )
                ContactMiniButton(
                    label = s.smsAction,
                    icon = Icons.Rounded.Sms,
                    tint = MaterialTheme.colorScheme.tertiary,
                    onClick = { ContactActionsHelper.sendSms(context, dealer.phone, reminderMsg) },
                    modifier = Modifier.weight(1f),
                )
                ContactMiniButton(
                    label = s.whatsappAction,
                    icon = Icons.Rounded.Chat,
                    tint = SuccessGreen,
                    onClick = { ContactActionsHelper.openWhatsApp(context, dealer.phone, reminderMsg) },
                    modifier = Modifier.weight(1f),
                )
                if (dealer.dueBalance > 0.0) {
                    ContactMiniButton(
                        label = s.dueReminderAction.substringBefore(" "),
                        icon = Icons.Rounded.NotificationsActive,
                        tint = WarningAmber,
                        onClick = onRemindClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("remind_btn_${dealer.code}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun ContactMiniButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick),
        color = tint.copy(alpha = 0.10f),
        contentColor = tint,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.25f)),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(imageVector = icon, contentDescription = label, modifier = Modifier.size(16.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DueReminderBottomSheet(
    dealer: DealerEntity,
    currencySymbol: String,
    isBangla: Boolean,
    onDismiss: () -> Unit,
    onSendPushReminder: () -> Unit,
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var message by remember(dealer, isBangla, currencySymbol) {
        mutableStateOf(
            ContactActionsHelper.buildDueReminderMessage(
                dealerName = dealer.shopName,
                ownerName = dealer.ownerName,
                dueAmount = dealer.dueBalance,
                currencySymbol = currencySymbol,
                isBangla = isBangla,
            ),
        )
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = s.sendDueReminderTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "${dealer.shopName} • ${s.dueBalanceLabel}: ${Formatters.currency(dealer.dueBalance, currencySymbol)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.SemiBold,
            )
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5,
                label = { Text("Reminder Message") },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        ContactActionsHelper.openWhatsApp(context, dealer.phone, message)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(s.whatsappAction)
                }
                OutlinedButton(
                    onClick = {
                        ContactActionsHelper.sendSms(context, dealer.phone, message)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Sms, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(s.smsAction)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        ContactActionsHelper.dialPhone(context, dealer.phone)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(s.callAction)
                }
                Button(
                    onClick = onSendPushReminder,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("send_push_reminder_button"),
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(s.sendPushReminder)
                }
            }
        }
    }
}

@Composable
private fun CollectionReceiptCard(
    receipt: PaymentCollectionEntity,
    currencySymbol: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                        text = receipt.receiptNo,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    StatusPill(
                        text = receipt.paymentMode,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary,
                    )
                    if (receipt.syncStatus == SyncStatus.PENDING_SYNC) {
                        StatusPill(
                            text = "Offline",
                            containerColor = OfflineSlateContainer,
                            contentColor = OfflineSlate,
                            icon = Icons.Rounded.CloudOff,
                        )
                    }
                }
                Text(
                    text = Formatters.currency(receipt.amount, currencySymbol),
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = SuccessGreen,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = receipt.dealerName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Balance: ${Formatters.currency(receipt.balanceBefore, currencySymbol)} → ${Formatters.currency(receipt.balanceAfter, currencySymbol)}",
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Ref ${receipt.referenceNo} • ${receipt.collectedBy} • ${Formatters.dateTime(receipt.collectedAt)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SalesRepCard(
    rep: SalesRepEntity,
    currencySymbol: String,
) {
    val pct = (rep.targetProgress * 100).toInt()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Badge,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column {
                        Text(
                            text = rep.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${rep.code} • ${rep.territory}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                StatusPill(
                    text = "$pct% Target",
                    containerColor = if (pct >= 80) SuccessGreenContainer else WarningAmberContainer,
                    contentColor = if (pct >= 80) SuccessGreen else WarningAmber,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { rep.targetProgress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(99.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Sales ${Formatters.compactCurrency(rep.achievedSales, currencySymbol)} / ${Formatters.compactCurrency(rep.monthlyTarget, currencySymbol)}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Visits ${rep.visitsCompleted}/${rep.visitsPlanned} • ${rep.ordersToday} orders",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = "${rep.phone} • ${rep.activeDealers} active shops",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CollectPaymentBottomSheet(
    dealer: DealerEntity,
    currencySymbol: String,
    isOnline: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Double, String, String, String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by remember { mutableStateOf(if (dealer.dueBalance > 0) dealer.dueBalance.toInt().toString() else "") }
    var selectedMode by remember { mutableStateOf(PaymentMode.CASH) }
    var referenceNo by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val amount = amountText.toDoubleOrNull() ?: 0.0
    val afterBalance = (dealer.dueBalance - amount).coerceAtLeast(0.0)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Collect Payment",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "${dealer.shopName} (${dealer.ownerName})",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = MaterialTheme.shapes.medium,
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text("Before", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            Formatters.currency(dealer.dueBalance, currencySymbol),
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("After Collection", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            Formatters.currency(afterBalance, currencySymbol),
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = SuccessGreen,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Collection Amount ($currencySymbol)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
            )

            Text("Payment Mode", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PaymentMode.ALL.forEach { mode ->
                    FilterChip(
                        selected = selectedMode == mode,
                        onClick = { selectedMode = mode },
                        label = { Text(mode.substringBefore(" ")) },
                    )
                }
            }

            OutlinedTextField(
                value = referenceNo,
                onValueChange = { referenceNo = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Reference / Transaction ID (Optional)") },
                singleLine = true,
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Remarks") },
                singleLine = true,
            )

            Button(
                onClick = { if (amount > 0.0) onConfirm(amount, selectedMode, referenceNo, notes) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("confirm_payment_button"),
                enabled = amount > 0.0,
            ) {
                Text(if (isOnline) "Record Receipt" else "Save Receipt Offline")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddDealerBottomSheet(
    srNames: List<String>,
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String, String, String, Double, String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var shopName by remember { mutableStateOf("") }
    var ownerName by remember { mutableStateOf("") }
    var territory by remember { mutableStateOf("Bogura North") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var creditLimit by remember { mutableStateOf("100000") }
    var tier by remember { mutableStateOf("Silver") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Add New Agro Dealer", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = shopName, onValueChange = { shopName = it }, label = { Text("Shop Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = ownerName, onValueChange = { ownerName = it }, label = { Text("Proprietor Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = territory, onValueChange = { territory = it }, label = { Text("Territory") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, modifier = Modifier.weight(1f), singleLine = true)
            }
            OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Market / Road Address") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(
                value = creditLimit,
                onValueChange = { creditLimit = it.filter(Char::isDigit) },
                label = { Text("Credit Limit") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Silver", "Gold", "Platinum").forEach { t ->
                    FilterChip(selected = tier == t, onClick = { tier = t }, label = { Text(t) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
                Button(
                    onClick = {
                        onAdd(
                            shopName,
                            ownerName,
                            territory,
                            phone,
                            address,
                            tier,
                            creditLimit.toDoubleOrNull() ?: 100_000.0,
                            srNames.first(),
                        )
                    },
                    enabled = shopName.isNotBlank() && ownerName.isNotBlank(),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Save Shop")
                }
            }
        }
    }
}
