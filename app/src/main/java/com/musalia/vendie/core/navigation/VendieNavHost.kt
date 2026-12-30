package com.musalia.vendie.core.navigation

import com.musalia.vendie.core.common.tr
import com.musalia.vendie.data.local.entity.AuditEventEntity
import com.musalia.vendie.domain.model.WorkItemStatus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.navigationBarsPadding
import com.musalia.vendie.core.backup.BackupControls
import com.musalia.vendie.core.ui.LanguageSwitch
import com.musalia.vendie.feature.auth.AuthMode
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.musalia.vendie.core.ui.VendiePalette
import com.musalia.vendie.core.ui.VendieOfflineBanner
import com.musalia.vendie.core.ui.VendieSecondaryButton
import com.musalia.vendie.core.ui.SplitPaymentDialog
import com.musalia.vendie.core.ui.DataDeletionDialog
import com.musalia.vendie.core.ui.VendieRadius
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.musalia.vendie.core.database.VendieDatabase
import com.musalia.vendie.core.session.PassportConsentStore
import com.musalia.vendie.core.session.SessionStore
import com.musalia.vendie.domain.model.IndustryPackType
import com.musalia.vendie.domain.model.PassportVisibilityConsent
import com.musalia.vendie.data.repository.LocalAuthRepository
import com.musalia.vendie.data.repository.LocalBusinessRepository
import com.musalia.vendie.data.repository.LocalCatalogRepository
import com.musalia.vendie.data.repository.LocalDirectoryRepository
import com.musalia.vendie.data.repository.LocalLedgerRepository
import com.musalia.vendie.data.repository.LocalTeamRepository
import com.musalia.vendie.data.repository.LocalWorkItemRepository
import com.musalia.vendie.domain.model.BusinessAnalytics
import com.musalia.vendie.domain.model.BusinessPassportRecord
import com.musalia.vendie.domain.model.ReportBuilder
import com.musalia.vendie.domain.model.ReportRange
import com.musalia.vendie.core.export.BackupExportStore
import kotlinx.coroutines.launch
import com.musalia.vendie.domain.model.OfflineBackupPackager
import com.musalia.vendie.feature.activity.ActivityScreen
import com.musalia.vendie.feature.activity.LedgerViewModel
import com.musalia.vendie.feature.auth.AuthGateScreen
import com.musalia.vendie.feature.auth.AuthViewModel
import com.musalia.vendie.feature.business.BusinessScreen
import com.musalia.vendie.feature.business.CatalogViewModel
import com.musalia.vendie.feature.business.DirectoryViewModel
import com.musalia.vendie.feature.business.WorkItemsViewModel
import com.musalia.vendie.feature.home.HomeScreen
import com.musalia.vendie.feature.insights.CoachStateBuilder
import com.musalia.vendie.feature.insights.InsightsScreen
import com.musalia.vendie.feature.more.MoreScreen
import com.musalia.vendie.feature.more.TeamViewModel
import com.musalia.vendie.feature.onboarding.BusinessOnboardingViewModel
import com.musalia.vendie.feature.onboarding.CreateBusinessScreen
import com.musalia.vendie.feature.passport.PassportUiState

enum class VendieTab(val route: String, val label: String, val icon: ImageVector) {
    HOME("home", "Home", Icons.Outlined.Home),
    BUSINESS("business", "Business", Icons.Outlined.Storefront),
    ACTIVITY("activity", "Activity", Icons.AutoMirrored.Outlined.ReceiptLong),
    INSIGHTS("insights", "Insights", Icons.Outlined.Analytics),
    MORE("more", "More", Icons.Outlined.MoreHoriz)
}

@Composable
fun VendieNavHost() {
    val context = LocalContext.current
    val db = remember { VendieDatabase.getInstance(context) }
    val sessionStore = remember { SessionStore(context) }
    val authRepository = remember { LocalAuthRepository(db.userDao(), sessionStore) }
    val businessRepository = remember { LocalBusinessRepository(db.businessDao(), db.businessMemberDao(), sessionStore) }
    val catalogRepository = remember { LocalCatalogRepository(db.catalogDao()) }
    val ledgerRepository = remember { LocalLedgerRepository(db.ledgerDao(), db.catalogDao()) }
    val teamRepository = remember { LocalTeamRepository(db.businessMemberDao(), db.userDao()) }
    val directoryRepository = remember { LocalDirectoryRepository(db.runDao()) }
    val workItemRepository = remember { LocalWorkItemRepository(db.workItemDao()) }

    val authViewModel = remember { AuthViewModel(authRepository) }
    val onboardingViewModel = remember { BusinessOnboardingViewModel(businessRepository) }
    val catalogViewModel = remember { CatalogViewModel(catalogRepository) }
    val ledgerViewModel = remember { LedgerViewModel(ledgerRepository) }
    val teamViewModel = remember { TeamViewModel(teamRepository) }
    val directoryViewModel = remember { DirectoryViewModel(directoryRepository) }
    val workItemsViewModel = remember { WorkItemsViewModel(workItemRepository) }

    val session by sessionStore.state.collectAsState()
    val authUiState by authViewModel.uiState.collectAsState()
    val onboardingUiState by onboardingViewModel.uiState.collectAsState()
    val catalogUiState by catalogViewModel.uiState.collectAsState()
    val ledgerUiState by ledgerViewModel.uiState.collectAsState()
    val teamUiState by teamViewModel.uiState.collectAsState()
    val directoryUiState by directoryViewModel.uiState.collectAsState()
    val workItemsUiState by workItemsViewModel.uiState.collectAsState()

    val userId = session.activeUserId
    if (userId == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f)) {
                AuthGateScreen(authUiState, authViewModel::setMode, authViewModel::login, authViewModel::register, authViewModel::resetPassword)
            }
            if (authUiState.mode == AuthMode.WELCOME) {
                BackupControls(db, showBackup = false, modifier = Modifier.navigationBarsPadding().padding(16.dp))
            }
        }
        return
    }

    val currentUser by remember(userId) { authRepository.observeUser(userId) }.collectAsState(initial = null)
    val businesses by remember(userId) { businessRepository.observeAccessibleBusinesses(userId) }.collectAsState(initial = emptyList())
    var showCreateBusinessSheet by remember { mutableStateOf(false) }
    var showSplitPaymentDialog by remember { mutableStateOf(false) }
    var showDataDeletionDialog by remember { mutableStateOf(false) }
    var part2StatusMessage by remember { mutableStateOf<String?>(null) }
    val activeBusiness = businesses.firstOrNull { it.id == session.activeBusinessId } ?: businesses.firstOrNull()

    LaunchedEffect(activeBusiness?.id) {
        val id = activeBusiness?.id
        catalogViewModel.bindBusiness(id)
        ledgerViewModel.bindBusiness(id)
        teamViewModel.bindBusiness(id)
        if (id != null) {
            directoryViewModel.bindBusiness(id)
            workItemsViewModel.bindBusiness(id)
        }
    }

    if (businesses.isEmpty() || showCreateBusinessSheet) {
        CreateBusinessScreen(
            uiState = onboardingUiState,
            onCreate = { name, category, description, country, currencyCode, locationLabel ->
                onboardingViewModel.createBusiness(userId, name, category, description, country, currencyCode, locationLabel) {
                    showCreateBusinessSheet = false
                }
            },
            onCancel = if (businesses.isNotEmpty()) ({ showCreateBusinessSheet = false }) else null
        )
        return
    }

    val summary = remember(catalogUiState.items, ledgerUiState.entries, ledgerUiState.creditAccounts) {
        BusinessAnalytics.compute(catalogUiState.items, ledgerUiState.entries, ledgerUiState.creditAccounts)
    }

    val exportScope = rememberCoroutineScope()
    val pendingSyncCount by remember(activeBusiness?.id) {
        val id = activeBusiness?.id
        if (id == null) kotlinx.coroutines.flow.flowOf(0) else db.syncDao().observePendingCount(id)
    }.collectAsState(initial = 0)

    val consentStore = remember { PassportConsentStore(context) }
    var hubBundle by remember(activeBusiness?.id) {
        mutableStateOf(
            VendieHubBundleState(
                passportState = PassportUiState(
                    passport = BusinessPassportRecord(
                        businessId = activeBusiness?.id ?: "local",
                        displayName = activeBusiness?.name ?: "Vendie",
                        category = activeBusiness?.category ?: "Retail",
                        consent = activeBusiness?.id?.let { consentStore.load(it) } ?: PassportVisibilityConsent(),
                        updatedAtEpochMs = System.currentTimeMillis()
                    )
                )
            )
        )
    }

    val applyConsent: (VendieHubBundleState) -> Unit = { updated ->
        hubBundle = updated
        activeBusiness?.id?.let { consentStore.save(it, updated.passportState.passport.consent) }
    }

    val coachState = remember(
        ledgerUiState.entries,
        hubBundle.selectedPeriod,
        summary.openCreditCents,
        summary.lowStockCount,
        summary.activeItemCount,
        activeBusiness?.currencyCode
    ) {
        CoachStateBuilder.build(
            entries = ledgerUiState.entries,
            selectedPeriod = hubBundle.selectedPeriod,
            openCreditCents = summary.openCreditCents,
            lowStockCount = summary.lowStockCount,
            activeItemCount = summary.activeItemCount,
            currencyCode = activeBusiness?.currencyCode ?: "KES",
            pendingSyncCount = pendingSyncCount
        )
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val navigateToTab: (VendieTab) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                VendieTab.entries.forEach { tab ->
                    val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = { navigateToTab(tab) },
                        icon = { Icon(tab.icon, tr(tab.label)) },
                        label = { Text(tr(tab.label)) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(navController, startDestination = VendieTab.HOME.route, modifier = Modifier.padding(innerPadding)) {
            composable(VendieTab.HOME.route) {
                HomeScreen(
                    businessName = activeBusiness?.name ?: "Vendie",
                    currencyCode = activeBusiness?.currencyCode ?: "KES",
                    summary = summary,
                    today = System.currentTimeMillis().let { now ->
                        ReportBuilder.build(ledgerUiState.entries, catalogUiState.items, ReportRange.TODAY.startEpochMs(now), now)
                    },
                    onOpenActivity = { navigateToTab(VendieTab.ACTIVITY) },
                    onOpenBusiness = { navigateToTab(VendieTab.BUSINESS) },
                    onOpenInsights = { navigateToTab(VendieTab.INSIGHTS) }
                )
            }
            composable(VendieTab.BUSINESS.route) {
                BusinessScreen(
                    businessName = activeBusiness?.name ?: "Business",
                    currencyCode = activeBusiness?.currencyCode ?: "KES",
                    uiState = catalogUiState,
                    pack = IndustryPackType.fromCategory(activeBusiness?.category ?: ""),
                    onCreateItem = { name, sku, unit, cost, sell, qty, low, onDone ->
                        catalogViewModel.createItem(name, sku, unit, cost, sell, qty, low, onDone)
                    },
                    onAdjustStock = catalogViewModel::adjustStock,
                    supplierNames = directoryUiState.suppliers.map { it.name },
                    onRecordPurchase = { itemId, qty, supplier, cost, note ->
                        catalogViewModel.recordPurchase(itemId, qty, supplier, cost, activeBusiness?.currencyCode ?: "KES", note)
                    },
                    onUpdateItem = catalogViewModel::updateItem,
                    onArchiveItem = catalogViewModel::archiveItem,
                    onDismissMessages = catalogViewModel::clearMessages
                )
            }
            composable(VendieTab.ACTIVITY.route) {
                Column(modifier = Modifier.fillMaxSize()) {
                    VendieOfflineBanner(
                        pendingSyncCount = pendingSyncCount,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                ActivityScreen(
                    businessName = activeBusiness?.name ?: "Business",
                    currencyCode = activeBusiness?.currencyCode ?: "KES",
                    catalogItems = catalogUiState.items,
                    uiState = ledgerUiState,
                    onRecordSale = ledgerViewModel::recordCheckout,
                    onRecordExpense = ledgerViewModel::recordExpense,
                    onRecordCreditPayment = ledgerViewModel::recordCreditPayment,
                    onDismissMessages = ledgerViewModel::clearMessages,
                    onCancelEntry = ledgerViewModel::reverseEntry
                )
                }
            }
            composable(VendieTab.INSIGHTS.route) {
                InsightsScreen(
                    businessName = activeBusiness?.name ?: "Business",
                    currencyCode = activeBusiness?.currencyCode ?: "KES",
                    summary = summary,
                    entries = ledgerUiState.entries,
                    items = catalogUiState.items
                )
            }
            composable(VendieTab.MORE.route) {
                Column(modifier = Modifier.fillMaxSize()) {
                    hubBundle.lastExportSummary?.let { summaryText ->
                        Surface(
                            color = VendiePalette.EmeraldSoft,
                            shape = RoundedCornerShape(VendieRadius.Button),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = summaryText,
                                    color = VendiePalette.EmeraldDark,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = {
                                    hubBundle = VendieHubStateCoordinator.clearExportSummary(hubBundle)
                                }) {
                                    Text(tr("OK"))
                                }
                            }
                        }
                    }
                    VendieSubHub(
                        hubState = hubBundle.hubState,
                        businessName = activeBusiness?.name ?: "Vendie",
                        businessCategory = activeBusiness?.category ?: "Retail",
                        pendingSyncCount = pendingSyncCount,
                        directoryState = directoryUiState,
                        workItemsState = workItemsUiState,
                        coachState = coachState,
                        passportState = hubBundle.passportState,
                        opportunities = emptyList(),
                        onNavigate = { route -> hubBundle = VendieHubStateCoordinator.openRoute(hubBundle, route) },
                        onBack = { hubBundle = VendieHubStateCoordinator.goBack(hubBundle) },
                        onExportCsv = {
                            val activeId = activeBusiness?.id ?: "local"
                            val bundle = OfflineBackupPackager.build(
                                businessId = activeId,
                                businessName = activeBusiness?.name ?: "Vendie",
                                currencyCode = activeBusiness?.currencyCode ?: "KES",
                                entries = ledgerUiState.entries,
                                customerCount = directoryUiState.customers.size,
                                supplierCount = directoryUiState.suppliers.size,
                                pendingSyncCount = pendingSyncCount
                            )
                            val persisted = BackupExportStore.saveBundle(context, bundle, activeBusiness?.name ?: "Vendie")
                            hubBundle = VendieHubStateCoordinator.recordExportSummary(
                                hubBundle,
                                tr("Saved {0} ({1} rows)", persisted.csvFile.name, persisted.rowCount)
                            )
                            activeBusiness?.id?.let { businessId ->
                                exportScope.launch {
                                    runCatching {
                                        BackupExportStore.recordExportAudit(
                                            syncDao = db.syncDao(),
                                            businessId = businessId,
                                            userId = userId,
                                            result = persisted
                                        )
                                    }
                                }
                            }
                        },
                        onSelectDirectoryTab = directoryViewModel::selectTab,
                        onAddCustomer = directoryViewModel::addCustomer,
                        onAddSupplier = directoryViewModel::addSupplier,
                        onDismissDirectoryMessages = directoryViewModel::dismissMessages,
                        onSelectWorkKind = workItemsViewModel::selectKind,
                        onCreateWorkItem = workItemsViewModel::createWorkItem,
                        onAdvanceWorkStatus = { itemId, currentStatus ->
                            workItemsViewModel.advanceStatus(itemId, currentStatus)
                            if (currentStatus == WorkItemStatus.IN_PROGRESS) {
                                activeBusiness?.id?.let { bizId ->
                                    exportScope.launch {
                                        runCatching {
                                            db.syncDao().insertAuditEvent(
                                                AuditEventEntity(
                                                    id = com.musalia.vendie.core.common.IdGenerator.newId(),
                                                    businessId = bizId,
                                                    userId = userId,
                                                    action = "WORK_ITEM_COMPLETED",
                                                    recordRef = itemId,
                                                    details = "Advanced from IN_PROGRESS to COMPLETED",
                                                    createdAtEpochMs = System.currentTimeMillis()
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        },
                        onDismissWorkMessages = workItemsViewModel::dismissMessages,
                        currencyCode = activeBusiness?.currencyCode ?: "KES",
                        debtByName = ledgerUiState.creditAccounts
                            .groupBy { it.customerName.lowercase() }
                            .mapValues { (_, accounts) -> accounts.sumOf { it.balanceRemainingCents } },
                        onUpdateCustomer = directoryViewModel::updateCustomer,
                        onUpdateSupplier = directoryViewModel::updateSupplier,
                        onRemoveContact = directoryViewModel::removeContact,
                        onCancelWorkItem = workItemsViewModel::cancelWorkItem,
                        accountContent = { accountModifier ->
                            Column(modifier = accountModifier.fillMaxSize()) {
                                BackupControls(db, showBackup = true, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                                LanguageSwitch(modifier = Modifier.padding(horizontal = 16.dp))
                                MoreScreen(
                                    user = currentUser,
                                    activeBusiness = activeBusiness,
                                    businesses = businesses,
                                    teamUiState = teamUiState,
                                    onSelectBusiness = sessionStore::setActiveBusiness,
                                    onAddBusiness = { showCreateBusinessSheet = true },
                                    onAddMember = teamViewModel::addMember,
                                    onUpdateMemberRole = teamViewModel::updateRole,
                                    onRemoveMember = teamViewModel::removeMember,
                                    onDismissTeamMessages = teamViewModel::clearMessages,
                                    onLogout = authViewModel::logout
                                )
                            }
                        },
                        onSelectCoachPeriod = { period -> hubBundle = VendieHubStateCoordinator.selectPeriod(hubBundle, period) },
                        onTogglePassportLocation = { v -> applyConsent(VendieHubStateCoordinator.updatePassportConsent(hubBundle, shareLocation = v)) },
                        onTogglePassportHistory = { v -> applyConsent(VendieHubStateCoordinator.updatePassportConsent(hubBundle, shareOperatingHistory = v)) },
                        onTogglePassportPerformance = { v -> applyConsent(VendieHubStateCoordinator.updatePassportConsent(hubBundle, sharePerformanceIndicators = v)) },
                        onTogglePassportContact = { v -> applyConsent(VendieHubStateCoordinator.updatePassportConsent(hubBundle, shareContactDetails = v)) }
                    )
                }
            }
        }
    }
    if (showSplitPaymentDialog) {
        SplitPaymentDialog(
            totalDueCents = 100_000L,
            currencyCode = activeBusiness?.currencyCode ?: "KES",
            onDismiss = { showSplitPaymentDialog = false },
            onConfirm = { _, summary ->
                part2StatusMessage = "Split payment validated: ${summary.totalPaidCents / 100.0}"
                showSplitPaymentDialog = false
            }
        )
    }
    if (showDataDeletionDialog) {
        DataDeletionDialog(
            businessId = activeBusiness?.id ?: "",
            hasExportedBackup = hubBundle.lastExportSummary != null,
            onDismiss = { showDataDeletionDialog = false },
            onConfirmed = { plan ->
                part2StatusMessage = "Deletion queued ()"
                showDataDeletionDialog = false
            }
        )
    }
}
