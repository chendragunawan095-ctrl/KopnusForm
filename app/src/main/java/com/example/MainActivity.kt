package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.room.Room
import com.example.data.LoanRepository
import com.example.data.PrinterCalibrationStore
import com.example.data.local.KopnusDatabase
import com.example.model.FormKeys
import com.example.pdf.PdfPrintHelper
import com.example.ui.KopnusViewModel
import com.example.ui.PdfGenState
import com.example.ui.home.HomeScreen
import com.example.ui.preview.PdfPreviewScreen
import com.example.ui.settings.AboutAppScreen
import com.example.ui.settings.SettingsScreen
import com.example.ui.theme.KopnusFormTheme
import com.example.ui.theme.KopnusNavy
import com.example.ui.theme.PosOrange
import com.example.ui.theme.PosOrangeContainer
import com.example.ui.theme.PosOrangeDark
import com.example.ui.wizard.ApplicationWizardScreen
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.MaterialTheme

private enum class AppScreen {
    HOME,
    SETTINGS,
    ABOUT,
    WIZARD,
    PREVIEW
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KopnusFormTheme {
                KopnusOfflineApp()
            }
        }
    }
}

@Composable
private fun KopnusOfflineApp() {
    val context = LocalContext.current
    val vm: KopnusViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val appCtx = context.applicationContext
                val db = Room.databaseBuilder(
                    appCtx,
                    KopnusDatabase::class.java,
                    "kopnusform_offline.db"
                )
                    .addMigrations(
                        KopnusDatabase.MIGRATION_1_2,
                        KopnusDatabase.MIGRATION_2_3,
                        KopnusDatabase.MIGRATION_3_4
                    )
                    .build()
                KopnusViewModel(
                    repository = LoanRepository(db.loanDao()),
                    calibrationStore = PrinterCalibrationStore(appCtx)
                )
            }
        }
    )

    val appsState by vm.appsState.collectAsStateWithLifecycle()
    val branchDefaults by vm.branchDefaults.collectAsStateWithLifecycle()
    val editor by vm.editor.collectAsStateWithLifecycle()
    val pdfState by vm.pdfState.collectAsStateWithLifecycle()
    val selectedFont by vm.selectedFont.collectAsStateWithLifecycle()
    val selectedInk by vm.selectedInk.collectAsStateWithLifecycle()
    val stampAoSignature by vm.stampAoSignature.collectAsStateWithLifecycle()
    val stampAdminSignature by vm.stampAdminSignature.collectAsStateWithLifecycle()
    val stampKacabSignature by vm.stampKacabSignature.collectAsStateWithLifecycle()
    val layoutBackupSummary by vm.layoutBackupSummary.collectAsStateWithLifecycle()
    val snackbarMsg by vm.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMsg) {
        snackbarMsg?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearSnackbar()
        }
    }

    var currentScreen by remember { mutableStateOf(AppScreen.HOME) }
    var previousTab by remember { mutableStateOf(AppScreen.HOME) }
    var pendingDirectPrint by remember { mutableStateOf(false) }

    LaunchedEffect(pdfState, pendingDirectPrint) {
        if (pendingDirectPrint && pdfState is PdfGenState.Ready) {
            pendingDirectPrint = false
            val bundle = (pdfState as PdfGenState.Ready).bundle
            val name = editor.payload[FormKeys.NAMA_LENGKAP].orEmpty().ifBlank { "Nasabah" }
            vm.markCurrentAsPrinted(editor.editingId)
            PdfPrintHelper.printA4Pdf(context, bundle.file, "Kopnuspos_$name")
        }
    }

    val containerWidthDp = with(LocalDensity.current) {
        LocalWindowInfo.current.containerSize.width.toDp()
    }
    val useRail = containerWidthDp >= 720.dp
    val showTopLevelNav = currentScreen == AppScreen.HOME || currentScreen == AppScreen.SETTINGS

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showTopLevelNav && !useRail) {
                val navColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PosOrangeDark,
                    selectedTextColor = KopnusNavy,
                    indicatorColor = PosOrangeContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp
                ) {
                    NavigationBarItem(
                        selected = currentScreen == AppScreen.HOME,
                        onClick = { currentScreen = AppScreen.HOME; previousTab = AppScreen.HOME },
                        colors = navColors,
                        icon = {
                            Icon(
                                imageVector = if (currentScreen == AppScreen.HOME) Icons.Rounded.Home else Icons.Outlined.Home,
                                contentDescription = "Beranda"
                            )
                        },
                        label = { Text("Beranda") }
                    )
                    NavigationBarItem(
                        selected = currentScreen == AppScreen.SETTINGS,
                        onClick = { currentScreen = AppScreen.SETTINGS; previousTab = AppScreen.SETTINGS },
                        colors = navColors,
                        icon = {
                            Icon(
                                imageVector = if (currentScreen == AppScreen.SETTINGS) Icons.Rounded.Settings else Icons.Outlined.Settings,
                                contentDescription = "Pengaturan"
                            )
                        },
                        label = { Text("Pengaturan") }
                    )
                }
            }
        }
    ) { scaffoldPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (showTopLevelNav && !useRail) scaffoldPadding.calculateBottomPadding() else 0.dp)
        ) {
            if (showTopLevelNav && useRail) {
                val railColors = NavigationRailItemDefaults.colors(
                    selectedIconColor = PosOrangeDark,
                    selectedTextColor = KopnusNavy,
                    indicatorColor = PosOrangeContainer
                )
                NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                    NavigationRailItem(
                        selected = currentScreen == AppScreen.HOME,
                        onClick = { currentScreen = AppScreen.HOME; previousTab = AppScreen.HOME },
                        colors = railColors,
                        icon = {
                            Icon(
                                if (currentScreen == AppScreen.HOME) Icons.Rounded.Home else Icons.Outlined.Home,
                                contentDescription = "Beranda"
                            )
                        },
                        label = { Text("Beranda") }
                    )
                    NavigationRailItem(
                        selected = currentScreen == AppScreen.SETTINGS,
                        onClick = { currentScreen = AppScreen.SETTINGS; previousTab = AppScreen.SETTINGS },
                        colors = railColors,
                        icon = {
                            Icon(
                                if (currentScreen == AppScreen.SETTINGS) Icons.Rounded.Settings else Icons.Outlined.Settings,
                                contentDescription = "Pengaturan"
                            )
                        },
                        label = { Text("Pengaturan") }
                    )
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                when (currentScreen) {
                    AppScreen.HOME -> HomeScreen(
                        appsState = appsState,
                        branchDefaults = branchDefaults,
                        onCreateNew = {
                            vm.startNewApplication()
                            currentScreen = AppScreen.WIZARD
                        },
                        onOpenEdit = { doc ->
                            vm.openApplication(doc)
                            currentScreen = AppScreen.WIZARD
                        },
                        onPreviewPrint = { doc ->
                            vm.openApplication(doc)
                            vm.generatePdf(context, overrideDoc = doc)
                            previousTab = AppScreen.HOME
                            currentScreen = AppScreen.PREVIEW
                        },
                        onDuplicate = vm::duplicateApplication,
                        onDelete = vm::deleteApplication
                    )

                    AppScreen.SETTINGS -> SettingsScreen(
                        defaults = branchDefaults,
                        selectedFont = selectedFont,
                        selectedInk = selectedInk,
                        layoutBackupSummary = layoutBackupSummary,
                        onSelectFont = vm::selectPdfFont,
                        onSelectInk = vm::selectPdfInk,
                        onExportLayoutBackup = { uri -> vm.exportLayoutBackupToUri(context, uri) },
                        onShareLayoutBackup = { vm.shareLayoutBackupFile(context) },
                        onImportLayoutBackup = { uri -> vm.importLayoutBackupFromUri(context, uri, regeneratePdf = false) },
                        onOpenAbout = { currentScreen = AppScreen.ABOUT },
                        onSaveDefaults = vm::saveBranchDefaults,
                        stampAoSignature = stampAoSignature,
                        stampAdminSignature = stampAdminSignature,
                        stampKacabSignature = stampKacabSignature,
                        onToggleStampAo = vm::setStampAoSignature,
                        onToggleStampAdmin = vm::setStampAdminSignature,
                        onToggleStampKacab = vm::setStampKacabSignature
                    )

                    AppScreen.ABOUT -> AboutAppScreen(
                        onNavigateBack = { currentScreen = AppScreen.SETTINGS }
                    )

                    AppScreen.WIZARD -> ApplicationWizardScreen(
                        editor = editor,
                        selectedFont = selectedFont,
                        onSelectFont = vm::selectPdfFont,
                        onUpdateField = vm::updateField,
                        onToggleForm = vm::toggleForm,
                        onSelectAllForms = vm::selectAllForms,
                        onStepChange = vm::setStep,
                        onApplyBranchOfficers = vm::applyBranchOfficersToCurrent,
                        onSaveDraft = { vm.saveDraft(markReady = false) },
                        onPreviewPdf = {
                            vm.saveDraft(markReady = true)
                            vm.generatePdf(context)
                            previousTab = AppScreen.WIZARD
                            currentScreen = AppScreen.PREVIEW
                        },
                        onDirectPrint = {
                            vm.saveDraft(markReady = true)
                            pendingDirectPrint = true
                            vm.generatePdf(context)
                        },
                        onNavigateBack = {
                            currentScreen = AppScreen.HOME
                        }
                    )

                    AppScreen.PREVIEW -> PdfPreviewScreen(
                        pdfState = pdfState,
                        customerName = editor.payload[FormKeys.NAMA_LENGKAP].orEmpty().ifBlank { "Nasabah" },
                        calibrationStore = vm.calibrationStore,
                        selectedFont = selectedFont,
                        onSelectFont = { font -> vm.applyFontAndRegenerate(context, font) },
                        onApplyCalibration = { formCode, xMm, yMm ->
                            vm.applyCalibrationAndRegenerate(context, formCode, xMm, yMm)
                        },
                        onSavePageAdjustments = { pageKey, adj ->
                            vm.savePageAdjustmentsAndRegenerate(context, pageKey, adj)
                        },
                        onExportLayoutBackup = { uri -> vm.exportLayoutBackupToUri(context, uri) },
                        onImportLayoutBackup = { uri -> vm.importLayoutBackupFromUri(context, uri, regeneratePdf = true) },
                        onRetryGenerate = { vm.generatePdf(context) },
                        onMarkPrinted = { vm.markCurrentAsPrinted(editor.editingId) },
                        onNavigateBack = {
                            currentScreen = if (previousTab == AppScreen.WIZARD) AppScreen.WIZARD else AppScreen.HOME
                        }
                    )
                }
            }
        }
    }
}
