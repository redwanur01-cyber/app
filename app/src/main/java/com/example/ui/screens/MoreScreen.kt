package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.NotificationCategory
import com.example.data.SyncStatus
import com.example.ui.DmsUiState
import com.example.ui.components.CompanyLogoMark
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
fun MoreScreen(
    state: DmsUiState,
    onSyncNow: () -> Unit,
    onClearSyncedQueue: () -> Unit,
    onToggleForceOffline: (Boolean) -> Unit,
    onToggleAutoSync: (Boolean) -> Unit,
    onTogglePushEnabled: (Boolean) -> Unit,
    onToggleNotificationCategory: (String, Boolean) -> Unit,
    onSelectCurrency: (String) -> Unit,
    onSelectTheme: (String) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onLogout: () -> Unit,
    onUpdateCompanyProfile: (String, String, String, String) -> Unit,
    onUploadCompanyLogo: (Uri) -> Unit,
    onResetCompanyLogo: () -> Unit,
    onSendTestPush: () -> Unit,
    onOpenAlerts: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val currency = state.preferences.currencySymbol
    val estProfit = state.totalSalesValue * 0.18
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showEditProfileSheet by remember { mutableStateOf(false) }

    val logoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) onUploadCompanyLogo(uri)
    }

    val roleIcon = when (state.preferences.userRole) {
        UserRole.DEALER -> Icons.Rounded.Storefront
        UserRole.OFFICER -> Icons.Rounded.Badge
        else -> Icons.Rounded.Business
    }
    val roleLabel = when (state.preferences.userRole) {
        UserRole.DEALER -> s.roleDealer
        UserRole.OFFICER -> s.roleOfficer
        else -> s.roleCompany
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Account & Role Card with Logout
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp,
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = roleIcon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        StatusPill(
                            text = roleLabel,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = state.preferences.userDisplayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = state.preferences.userIdentifier,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    OutlinedButton(
                        onClick = { showLogoutDialog = true },
                        modifier = Modifier.testTag("more_logout_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.switchRoleLogout)
                    }
                }
            }
        }

        // Company Logo & Address Branding Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("company_branding_card"),
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        CompanyLogoMark(
                            logoPath = state.preferences.companyLogoPath,
                            size = 64.dp,
                            cornerRadius = 16.dp,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.companyProfileTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = state.preferences.companyName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            if (state.preferences.companyAddress.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        modifier = Modifier.size(13.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = state.preferences.companyAddress,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            if (state.preferences.companyPhone.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        Icons.Rounded.Phone,
                                        contentDescription = null,
                                        modifier = Modifier.size(13.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = state.preferences.companyPhone,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                logoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("upload_company_logo_button"),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        ) {
                            Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(s.uploadLogoButton, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showEditProfileSheet = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("edit_company_address_button"),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(s.editProfileButton, maxLines = 1)
                        }
                        if (state.preferences.companyLogoPath.isNotBlank()) {
                            TextButton(onClick = onResetCompanyLogo) {
                                Text(s.removeLogoButton)
                            }
                        }
                    }
                }
            }
        }

        // Offline Sync Center Hero Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp,
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_sync_badge),
                            contentDescription = stringResource(R.string.content_desc_sync_art),
                            modifier = Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            StatusPill(
                                text = if (state.isEffectivelyOnline) s.statusLive else s.statusOffline,
                                containerColor = if (state.isEffectivelyOnline) SuccessGreenContainer else OfflineSlateContainer,
                                contentColor = if (state.isEffectivelyOnline) SuccessGreen else OfflineSlate,
                                icon = if (state.isEffectivelyOnline) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = s.syncCenterTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${s.lastSyncPrefix} ${Formatters.relativeTime(state.preferences.lastSyncTimestamp)} • ${state.pendingSyncCount} ${s.statusPending}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onSyncNow,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sync_center_sync_now"),
                            enabled = !state.isSyncing,
                        ) {
                            if (state.isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            } else {
                                Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (state.isSyncing) s.statusSyncing else s.syncNow)
                        }
                        OutlinedButton(
                            onClick = onOpenAlerts,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("${s.alertsCenterTitle.substringBefore(" ")} (${state.unreadCount})")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingSwitchRow(
                        title = s.simulateOfflineTitle,
                        subtitle = s.simulateOfflineSubtitle,
                        checked = state.preferences.forceOfflineMode,
                        onCheckedChange = onToggleForceOffline,
                        testTag = "toggle_offline_mode",
                    )
                    SettingSwitchRow(
                        title = s.autoSyncTitle,
                        subtitle = s.autoSyncSubtitle,
                        checked = state.preferences.autoSyncOnReconnect,
                        onCheckedChange = onToggleAutoSync,
                    )
                }
            }
        }

        // Language, Display & Currency
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(s.displayLanguageTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(s.languageLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = state.preferences.languageCode == AppLanguage.ENGLISH,
                            onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
                            label = { Text("English") },
                            modifier = Modifier.testTag("settings_lang_en"),
                        )
                        FilterChip(
                            selected = state.preferences.languageCode == AppLanguage.BANGLA,
                            onClick = { onSelectLanguage(AppLanguage.BANGLA) },
                            label = { Text("বাংলা") },
                            modifier = Modifier.testTag("settings_lang_bn"),
                        )
                    }
                    Text(s.currencyLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("৳" to "৳ BDT", "₹" to "₹ INR", "$" to "$ USD").forEach { (sym, label) ->
                            FilterChip(
                                selected = currency == sym,
                                onClick = { onSelectCurrency(sym) },
                                label = { Text(label) },
                            )
                        }
                    }
                    Text(s.themeLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("SYSTEM" to s.themeSystem, "LIGHT" to s.themeLight, "DARK" to s.themeDark).forEach { (mode, label) ->
                            FilterChip(
                                selected = state.preferences.themeMode == mode,
                                onClick = { onSelectTheme(mode) },
                                label = { Text(label) },
                            )
                        }
                    }
                }
            }
        }

        // Pending Sync Queue Items
        if (state.syncQueue.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${s.statusPending} (${state.syncQueue.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    if (state.syncQueue.any { it.status == SyncStatus.SYNCED }) {
                        TextButton(onClick = onClearSyncedQueue) { Text(s.clearSynced) }
                    }
                }
            }
            items(state.syncQueue.take(5), key = { it.id }) { q ->
                val isPending = q.status == SyncStatus.PENDING_SYNC
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(q.summary, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${q.entityType} • ${Formatters.relativeTime(q.createdAt)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        StatusPill(
                            text = if (isPending) s.statusPending else s.statusSynced,
                            containerColor = if (isPending) WarningAmberContainer else SuccessGreenContainer,
                            contentColor = if (isPending) WarningAmber else SuccessGreen,
                        )
                    }
                }
            }
        }

        // Reports & P&L Summary Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.Assessment, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(s.businessReportsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    ReportLine(s.grossSales, Formatters.currency(state.totalSalesValue, currency))
                    ReportLine(s.totalCollections, Formatters.currency(state.totalCollectionsValue, currency))
                    ReportLine(s.marketDues, Formatters.currency(state.totalPendingDues, currency))
                    ReportLine(s.stockValuation, Formatters.currency(state.stockValuation, currency))
                    HorizontalDivider()
                    ReportLine(s.estMargin, Formatters.currency(estProfit, currency), highlight = true)

                    OutlinedButton(
                        onClick = {
                            val report = buildString {
                                appendLine("FORTUNE CROP SCIENCE - DMS REPORT")
                                appendLine("Role: $roleLabel (${state.preferences.userDisplayName})")
                                appendLine("Generated: ${Formatters.dateTime(System.currentTimeMillis())}")
                                appendLine("--------------------------------")
                                appendLine("${s.grossSales}: ${Formatters.currency(state.totalSalesValue, currency)}")
                                appendLine("${s.totalCollections}: ${Formatters.currency(state.totalCollectionsValue, currency)}")
                                appendLine("${s.marketDues}: ${Formatters.currency(state.totalPendingDues, currency)}")
                                appendLine("${s.stockValuation}: ${Formatters.currency(state.stockValuation, currency)}")
                                appendLine("${s.estMargin}: ${Formatters.currency(estProfit, currency)}")
                            }
                            Formatters.shareText(context, "Fortune Crop Science Report", report)
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.exportShareSummary)
                    }
                }
            }
        }

        // Push Notification Preferences
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(s.pushControlsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    SettingSwitchRow(
                        title = s.masterPushTitle,
                        subtitle = s.masterPushSubtitle,
                        checked = state.preferences.pushEnabled,
                        onCheckedChange = onTogglePushEnabled,
                    )
                    SettingSwitchRow(
                        title = s.notifyOrdersTitle,
                        subtitle = s.notifyOrdersSubtitle,
                        checked = state.preferences.notifyOrders,
                        onCheckedChange = { onToggleNotificationCategory(NotificationCategory.ORDER, it) },
                    )
                    SettingSwitchRow(
                        title = s.notifyStockTitle,
                        subtitle = s.notifyStockSubtitle,
                        checked = state.preferences.notifyLowStock,
                        onCheckedChange = { onToggleNotificationCategory(NotificationCategory.STOCK, it) },
                    )
                    SettingSwitchRow(
                        title = s.notifyPaymentsTitle,
                        subtitle = s.notifyPaymentsSubtitle,
                        checked = state.preferences.notifyPayments,
                        onCheckedChange = { onToggleNotificationCategory(NotificationCategory.PAYMENT, it) },
                    )
                    SettingSwitchRow(
                        title = s.notifyAdvisoryTitle,
                        subtitle = s.notifyAdvisorySubtitle,
                        checked = state.preferences.notifyAdvisory,
                        onCheckedChange = { onToggleNotificationCategory(NotificationCategory.ADVISORY, it) },
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = onSendTestPush,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.triggerTestNotification)
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(s.logoutConfirmTitle) },
            text = { Text(s.logoutConfirmBody) },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                ) { Text(s.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text(s.cancel) }
            },
        )
    }

    if (showEditProfileSheet) {
        EditCompanyProfileSheet(
            initialName = state.preferences.companyName,
            initialAddress = state.preferences.companyAddress,
            initialPhone = state.preferences.companyPhone,
            initialEmail = state.preferences.companyEmail,
            onDismiss = { showEditProfileSheet = false },
            onSave = { name, address, phone, email ->
                onUpdateCompanyProfile(name, address, phone, email)
                showEditProfileSheet = false
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditCompanyProfileSheet(
    initialName: String,
    initialAddress: String,
    initialPhone: String,
    initialEmail: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit,
) {
    val s = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(initialName) }
    var address by remember { mutableStateOf(initialAddress) }
    var phone by remember { mutableStateOf(initialPhone) }
    var email by remember { mutableStateOf(initialEmail) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = s.companyProfileTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("company_name_input"),
                label = { Text(s.companyNameLabel) },
                singleLine = true,
            )
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("company_address_input"),
                label = { Text(s.companyAddressLabel) },
                minLines = 2,
                maxLines = 3,
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(s.companyPhoneLabel) },
                singleLine = true,
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(s.companyEmailLabel) },
                singleLine = true,
            )
            Button(
                onClick = { onSave(name, address, phone, email) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_company_profile_button"),
                enabled = name.isNotBlank(),
            ) {
                Text(s.saveProfileButton)
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier,
        )
    }
}

@Composable
private fun ReportLine(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = if (highlight) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal,
        )
        Text(
            text = value,
            style = (if (highlight) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium)
                .copy(fontFamily = JetBrainsMonoFontFamily),
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
        )
    }
}
