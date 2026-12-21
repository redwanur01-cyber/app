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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.OrderEntity
import com.example.data.OrderStatus
import com.example.data.SyncStatus
import com.example.ui.DmsUiState
import com.example.ui.components.Formatters
import com.example.ui.components.MetricCard
import com.example.ui.components.SalesCollectionChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.UserRole
import com.example.ui.theme.BrandGold
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OfflineSlate
import com.example.ui.theme.OfflineSlateContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer

@Composable
fun DashboardScreen(
    state: DmsUiState,
    onNavigateTab: (String) -> Unit,
    onOpenNewOrder: () -> Unit,
    onOpenCollectPayment: () -> Unit,
    onOpenStockIn: () -> Unit,
    onSyncNow: () -> Unit,
    onOpenOrderDetail: (OrderEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalAppStrings.current
    val currency = state.preferences.currencySymbol
    val role = state.preferences.userRole
    val primaryDealer = state.dealers.firstOrNull {
        it.shopName.equals(state.preferences.userDisplayName, ignoreCase = true)
    } ?: state.dealers.firstOrNull()
    val primaryOfficer = state.salesReps.firstOrNull {
        it.name.equals(state.preferences.userDisplayName, ignoreCase = true)
    } ?: state.salesReps.firstOrNull()

    val portalLabel = when (role) {
        UserRole.DEALER -> s.dealerPortalWelcome
        UserRole.OFFICER -> s.officerPortalWelcome
        else -> s.companyPortalWelcome
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Hero Banner Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(178.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .testTag("dashboard_hero_banner"),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_dashboard),
                    contentDescription = stringResource(R.string.content_desc_hero_banner),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xE8063A24),
                                    Color(0xBB084D31),
                                    Color(0x400B5D3B),
                                ),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusPill(
                            text = if (state.isEffectivelyOnline) s.statusLive else s.statusOffline,
                            containerColor = Color.White.copy(alpha = 0.2f),
                            contentColor = Color.White,
                            icon = if (state.isEffectivelyOnline) Icons.AutoMirrored.Rounded.TrendingUp else Icons.Rounded.CloudOff,
                        )
                        Text(
                            text = "${s.lastSyncPrefix} ${Formatters.relativeTime(state.preferences.lastSyncTimestamp)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.88f),
                        )
                    }
                    Column {
                        Text(
                            text = portalLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = BrandGold,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = state.preferences.userDisplayName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${s.totalBookedSales} • ${Formatters.currency(state.totalSalesValue, currency)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${state.dealers.size} ${s.dealersCountLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = BrandGold,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${state.products.size} ${s.skusCountLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.9f),
                            )
                            Text(
                                text = "${state.activeSrCount} ${s.activeSrsLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.9f),
                            )
                        }
                    }
                }
            }
        }

        // Company Pending Approval Queue Banner
        if (role == UserRole.COMPANY && state.pendingApprovalOrders.isNotEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onNavigateTab("orders") }
                        .testTag("company_pending_approvals_banner"),
                    color = WarningAmberContainer,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.5.dp, WarningAmber.copy(alpha = 0.55f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(WarningAmber),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ReceiptLong,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.pendingApprovalBannerTitle(state.pendingApprovalOrders.size),
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF6B4200),
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = s.pendingApprovalBannerBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF5A3B00),
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onNavigateTab("orders") },
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = s.reviewNow,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }
        }

        // Offline / Pending Sync Banner
        if (!state.isEffectivelyOnline || state.pendingSyncCount > 0) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable(onClick = { onNavigateTab("more") })
                        .testTag("offline_sync_banner"),
                    color = if (!state.isEffectivelyOnline) OfflineSlateContainer else WarningAmberContainer,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(
                        1.dp,
                        if (!state.isEffectivelyOnline) OfflineSlate.copy(alpha = 0.25f) else WarningAmber.copy(alpha = 0.3f),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = if (!state.isEffectivelyOnline) Icons.Rounded.CloudOff else Icons.Rounded.Sync,
                            contentDescription = null,
                            tint = if (!state.isEffectivelyOnline) OfflineSlate else WarningAmber,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (!state.isEffectivelyOnline) s.offlineBannerTitle
                                else s.pendingBannerTitle(state.pendingSyncCount),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (!state.isEffectivelyOnline) OfflineSlate else WarningAmber,
                            )
                            Text(
                                text = if (!state.isEffectivelyOnline) s.offlineBannerBody else s.pendingBannerBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (state.isEffectivelyOnline) {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onSyncNow),
                                color = WarningAmber,
                                contentColor = Color.White,
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Text(
                                    text = s.quickSync,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Actions Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickActionTile(
                    label = s.quickNewOrder,
                    icon = Icons.Rounded.AddShoppingCart,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    onClick = onOpenNewOrder,
                    modifier = Modifier.weight(1f).testTag("quick_new_order"),
                )
                QuickActionTile(
                    label = s.quickCollectPay,
                    icon = Icons.Rounded.Payments,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = onOpenCollectPayment,
                    modifier = Modifier.weight(1f).testTag("quick_collect_payment"),
                )
                QuickActionTile(
                    label = s.quickStockIn,
                    icon = Icons.Rounded.Inventory2,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    onClick = onOpenStockIn,
                    modifier = Modifier.weight(1f).testTag("quick_stock_in"),
                )
                QuickActionTile(
                    label = s.quickSync,
                    icon = Icons.Rounded.Sync,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,
                    outlined = true,
                    onClick = onSyncNow,
                    modifier = Modifier.weight(1f).testTag("quick_sync_now"),
                )
            }
        }

        // Role-Aware KPI Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when (role) {
                    UserRole.DEALER -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            MetricCard(
                                title = s.kpiMyDue,
                                value = Formatters.compactCurrency(primaryDealer?.dueBalance ?: 0.0, currency),
                                subtitle = primaryDealer?.tier ?: "Gold",
                                icon = Icons.Rounded.AccountBalanceWallet,
                                accentColor = WarningAmber,
                                accentContainer = WarningAmberContainer,
                                onClick = { onNavigateTab("dealers") },
                                modifier = Modifier.weight(1f),
                            )
                            MetricCard(
                                title = s.kpiCreditLimit,
                                value = Formatters.compactCurrency(primaryDealer?.creditLimit ?: 0.0, currency),
                                subtitle = primaryDealer?.territory ?: "",
                                icon = Icons.Rounded.Storefront,
                                accentColor = MaterialTheme.colorScheme.primary,
                                accentContainer = MaterialTheme.colorScheme.primaryContainer,
                                onClick = { onNavigateTab("dealers") },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    UserRole.OFFICER -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            MetricCard(
                                title = s.kpiMyTarget,
                                value = "${((primaryOfficer?.targetProgress ?: 0f) * 100).toInt()}%",
                                subtitle = "${Formatters.compactCurrency(primaryOfficer?.achievedSales ?: 0.0, currency)} / ${Formatters.compactCurrency(primaryOfficer?.monthlyTarget ?: 0.0, currency)}",
                                icon = Icons.Rounded.Badge,
                                accentColor = MaterialTheme.colorScheme.primary,
                                accentContainer = MaterialTheme.colorScheme.primaryContainer,
                                onClick = { onNavigateTab("dealers") },
                                modifier = Modifier.weight(1f),
                            )
                            MetricCard(
                                title = s.kpiVisitsDone,
                                value = "${primaryOfficer?.visitsCompleted ?: 0}/${primaryOfficer?.visitsPlanned ?: 0}",
                                subtitle = "${primaryOfficer?.activeDealers ?: 0} ${s.dealersCountLabel}",
                                icon = Icons.Rounded.Storefront,
                                accentColor = SuccessGreen,
                                accentContainer = SuccessGreenContainer,
                                onClick = { onNavigateTab("dealers") },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    else -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            MetricCard(
                                title = s.kpiTodaySales,
                                value = Formatters.compactCurrency(state.todaySales, currency),
                                subtitle = "${state.totalTodayOrders} invoices",
                                icon = Icons.Rounded.ReceiptLong,
                                accentColor = MaterialTheme.colorScheme.primary,
                                accentContainer = MaterialTheme.colorScheme.primaryContainer,
                                onClick = { onNavigateTab("orders") },
                                modifier = Modifier.weight(1f),
                            )
                            MetricCard(
                                title = s.kpiCollections,
                                value = Formatters.compactCurrency(state.todayCollections, currency),
                                subtitle = "${state.collections.size} receipts",
                                icon = Icons.Rounded.Payments,
                                accentColor = SuccessGreen,
                                accentContainer = SuccessGreenContainer,
                                onClick = { onNavigateTab("dealers") },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MetricCard(
                        title = if (role == UserRole.COMPANY) s.kpiPendingDues else s.kpiTodaySales,
                        value = Formatters.compactCurrency(
                            if (role == UserRole.COMPANY) state.totalPendingDues else state.todaySales,
                            currency,
                        ),
                        subtitle = if (role == UserRole.COMPANY) "${state.dealers.count { it.dueBalance > 0 }} ${s.dealersCountLabel}"
                        else "${state.totalTodayOrders} orders",
                        icon = Icons.Rounded.AccountBalanceWallet,
                        accentColor = WarningAmber,
                        accentContainer = WarningAmberContainer,
                        onClick = { onNavigateTab(if (role == UserRole.COMPANY) "dealers" else "orders") },
                        modifier = Modifier.weight(1f),
                    )
                    MetricCard(
                        title = s.kpiLowStock,
                        value = "${state.lowStockProducts.size} ${s.skusCountLabel}",
                        subtitle = Formatters.compactCurrency(state.stockValuation, currency),
                        icon = Icons.Rounded.WarningAmber,
                        accentColor = MaterialTheme.colorScheme.error,
                        accentContainer = MaterialTheme.colorScheme.errorContainer,
                        onClick = { onNavigateTab("inventory") },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Sales & Collection Trend Chart
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp,
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(
                        title = s.chartTitle,
                        actionLabel = s.reportsLabel,
                        onAction = { onNavigateTab("more") },
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SalesCollectionChart(metrics = state.sixDayTrend)
                }
            }
        }

        // Recent Orders & Invoices
        item {
            SectionHeader(
                title = s.recentInvoices,
                actionLabel = s.viewAll,
                onAction = { onNavigateTab("orders") },
            )
        }
        items(state.orders.take(4), key = { it.id }) { order ->
            DashboardOrderRow(
                order = order,
                currencySymbol = currency,
                onClick = { onOpenOrderDetail(order) },
            )
        }

        // Top Field Sales Reps
        item {
            Spacer(modifier = Modifier.height(4.dp))
            SectionHeader(
                title = s.srPerformance,
                actionLabel = s.allSrs,
                onAction = { onNavigateTab("dealers") },
            )
        }
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    state.salesReps.take(3).forEach { rep ->
                        val pct = (rep.targetProgress * 100).toInt()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Badge,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = rep.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "$pct%",
                                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { rep.targetProgress.coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(99.dp)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "${rep.territory} • ${Formatters.compactCurrency(rep.achievedSales, currency)} / ${Formatters.compactCurrency(rep.monthlyTarget, currency)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    outlined: Boolean = false,
) {
    Surface(
        modifier = modifier
            .height(74.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        color = containerColor,
        contentColor = contentColor,
        shape = MaterialTheme.shapes.medium,
        border = if (outlined) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
        tonalElevation = if (outlined) 0.dp else 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(imageVector = icon, contentDescription = label, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DashboardOrderRow(
    order: OrderEntity,
    currencySymbol: String,
    onClick: () -> Unit,
) {
    val s = LocalAppStrings.current
    val (statusBg, statusFg) = when (order.status) {
        OrderStatus.DELIVERED, OrderStatus.APPROVED -> SuccessGreenContainer to SuccessGreen
        OrderStatus.PENDING_APPROVAL, OrderStatus.PENDING -> WarningAmberContainer to WarningAmber
        OrderStatus.DRAFT -> OfflineSlateContainer to OfflineSlate
        else -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = order.invoiceNo,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    if (order.syncStatus == SyncStatus.PENDING_SYNC) {
                        StatusPill(
                            text = s.statusPending,
                            containerColor = OfflineSlateContainer,
                            contentColor = OfflineSlate,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = order.dealerName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${order.itemCount} items • ${Formatters.relativeTime(order.createdAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = Formatters.currency(order.totalAmount, currencySymbol),
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(4.dp))
                StatusPill(
                    text = order.status,
                    containerColor = statusBg,
                    contentColor = statusFg,
                )
            }
        }
    }
}
