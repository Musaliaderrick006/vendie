package com.musalia.vendie.core.navigation

import com.musalia.vendie.core.common.tr
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.musalia.vendie.domain.model.OpportunityRecord
import com.musalia.vendie.domain.model.WorkItemKind
import com.musalia.vendie.domain.model.WorkItemStatus
import com.musalia.vendie.feature.business.DirectoryScreen
import com.musalia.vendie.feature.business.DirectoryTab
import com.musalia.vendie.feature.business.DirectoryUiState
import com.musalia.vendie.feature.business.WorkItemsScreen
import com.musalia.vendie.feature.business.WorkItemsUiState
import com.musalia.vendie.feature.connect.OpportunitiesScreen
import com.musalia.vendie.feature.insights.CoachScreen
import com.musalia.vendie.feature.insights.CoachUiState
import com.musalia.vendie.feature.insights.ReportingPeriod
import com.musalia.vendie.feature.passport.PassportScreen
import com.musalia.vendie.feature.passport.PassportUiState
import com.musalia.vendie.feature.settings.MoreSettingsScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendieSubHub(
    hubState: VendieSubHubState,
    businessName: String,
    businessCategory: String,
    pendingSyncCount: Int,
    directoryState: DirectoryUiState,
    workItemsState: WorkItemsUiState,
    coachState: CoachUiState,
    passportState: PassportUiState,
    opportunities: List<OpportunityRecord>,
    onNavigate: (VendieSubRoute) -> Unit,
    onBack: () -> Unit,
    onExportCsv: () -> Unit,
    onSelectDirectoryTab: (DirectoryTab) -> Unit,
    onAddCustomer: (String, String?, String?, () -> Unit) -> Unit,
    onAddSupplier: (String, String?, String?, String?, () -> Unit) -> Unit,
    onDismissDirectoryMessages: () -> Unit,
    onSelectWorkKind: (WorkItemKind?) -> Unit,
    onCreateWorkItem: (WorkItemKind, String, String?, Long?, Long?, () -> Unit) -> Unit,
    onAdvanceWorkStatus: (String, WorkItemStatus) -> Unit,
    onDismissWorkMessages: () -> Unit,
    onSelectCoachPeriod: (ReportingPeriod) -> Unit,
    onTogglePassportLocation: (Boolean) -> Unit,
    onTogglePassportHistory: (Boolean) -> Unit,
    onTogglePassportPerformance: (Boolean) -> Unit,
    onTogglePassportContact: (Boolean) -> Unit,
    currencyCode: String,
    debtByName: Map<String, Long>,
    onUpdateCustomer: (String, String, String?, String?, () -> Unit) -> Unit,
    onUpdateSupplier: (String, String, String?, String?, String?, () -> Unit) -> Unit,
    onRemoveContact: (String, Boolean, () -> Unit) -> Unit,
    onCancelWorkItem: (String) -> Unit,
    accountContent: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = hubState.canGoBack, onBack = onBack)
    Scaffold(
        modifier = modifier,
        topBar = {
            if (hubState.canGoBack) {
                TopAppBar(
                    title = { Text(tr(hubState.currentRoute.title)) },
                    navigationIcon = {
                        TextButton(onClick = onBack) {
                            Text(tr("Back"))
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        val contentMod = Modifier.padding(innerPadding)
        when (hubState.currentRoute) {
            VendieSubRoute.MORE_HUB -> MoreSettingsScreen(
                businessName = businessName,
                pendingSyncCount = pendingSyncCount,
                onOpenDirectory = { onNavigate(VendieSubRoute.DIRECTORY) },
                onOpenWorkItems = { onNavigate(VendieSubRoute.WORK_ITEMS) },
                onOpenCoach = { onNavigate(VendieSubRoute.COACH) },
                onOpenPassport = { onNavigate(VendieSubRoute.PASSPORT) },
                onExportCsv = onExportCsv,
                onOpenAccount = { onNavigate(VendieSubRoute.ACCOUNT) },
                modifier = contentMod
            )
            VendieSubRoute.ACCOUNT -> accountContent(contentMod)
            VendieSubRoute.DIRECTORY -> DirectoryScreen(
                businessName = businessName,
                uiState = directoryState,
                onSelectTab = onSelectDirectoryTab,
                onAddCustomer = onAddCustomer,
                onAddSupplier = onAddSupplier,
                onDismissMessages = onDismissDirectoryMessages,
                currencyCode = currencyCode,
                debtByName = debtByName,
                onUpdateCustomer = onUpdateCustomer,
                onUpdateSupplier = onUpdateSupplier,
                onRemoveContact = onRemoveContact,
                modifier = contentMod
            )
            VendieSubRoute.WORK_ITEMS -> WorkItemsScreen(
                businessName = businessName,
                uiState = workItemsState,
                onSelectKind = onSelectWorkKind,
                onCreate = onCreateWorkItem,
                onAdvanceStatus = onAdvanceWorkStatus,
                onDismissMessages = onDismissWorkMessages,
                currencyCode = currencyCode,
                onCancelItem = onCancelWorkItem,
                modifier = contentMod
            )
            VendieSubRoute.COACH -> CoachScreen(
                businessName = businessName,
                uiState = coachState,
                onSelectPeriod = onSelectCoachPeriod,
                modifier = contentMod
            )
            VendieSubRoute.PASSPORT -> PassportScreen(
                uiState = passportState,
                onToggleLocation = onTogglePassportLocation,
                onToggleHistory = onTogglePassportHistory,
                onTogglePerformance = onTogglePassportPerformance,
                onToggleContact = onTogglePassportContact,
                modifier = contentMod
            )
            VendieSubRoute.OPPORTUNITIES -> OpportunitiesScreen(
                businessCategory = businessCategory,
                opportunities = opportunities,
                modifier = contentMod
            )
        }
    }
}
