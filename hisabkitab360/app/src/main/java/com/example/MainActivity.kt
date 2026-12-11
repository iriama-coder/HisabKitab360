package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.example.data.local.AppDatabase
import com.example.data.repository.HisabRepository
import com.example.ui.components.OmniboxHeader
import com.example.ui.components.PersonaSelectionDialog
import com.example.ui.components.QuickAddTransactionSheet
import com.example.ui.components.ReceiptScannerDialog
import com.example.ui.components.VoiceQuickAddDialog
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.CashbookScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.UdharScreen
import com.example.ui.theme.Emerald700
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.HisabViewModel
import com.example.ui.viewmodel.HisabViewModelFactory

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: HisabViewModel

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getDatabase(this)
        val repository = HisabRepository(
            transactionDao = database.transactionDao(),
            udharDao = database.udharDao(),
            savingsGoalDao = database.savingsGoalDao(),
            billReminderDao = database.billReminderDao()
        )
        val factory = HisabViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[HisabViewModel::class.java]

        setContent {
            MyApplicationTheme {
                MainContent(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContent(viewModel: HisabViewModel) {
    val currentTab by viewModel.currentTab.collectAsState()
    val persona by viewModel.selectedPersona.collectAsState()
    val language by viewModel.selectedLanguage.collectAsState()
    val currency by viewModel.currencySymbol.collectAsState()
    val streakDays by viewModel.streakDays.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val munimDialogue by viewModel.munimDialogue.collectAsState()

    val transactions by viewModel.filteredTransactions.collectAsState()
    val rawTransactions by viewModel.allTransactions.collectAsState()
    val goals by viewModel.allGoals.collectAsState()
    val reminders by viewModel.allReminders.collectAsState()

    val cashBalance by viewModel.totalIncome.collectAsState()
    val totalExpense by viewModel.totalExpense.collectAsState()
    val receivableUdhar by viewModel.totalReceivable.collectAsState()
    val payableUdhar by viewModel.totalPayable.collectAsState()
    val monthlyBudget by viewModel.monthlyBudget.collectAsState()
    val isExcelMode by viewModel.isExcelGridMode.collectAsState()
    val categoryFilter by viewModel.selectedCategoryFilter.collectAsState()
    val celebrationEvent by viewModel.celebrationEvent.collectAsState()

    // Modals & Bottom Sheets
    var showQuickAddSheet by remember { mutableStateOf(false) }
    var quickAddInitialType by remember { mutableStateOf("EXPENSE") }
    var showVoiceDialog by remember { mutableStateOf(false) }
    var showReceiptScanner by remember { mutableStateOf(false) }
    var showPersonaDialog by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Android Back Handler: return to Dashboard if on another tab
    BackHandler(enabled = currentTab != 0) {
        viewModel.setTab(0)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            OmniboxHeader(
                searchQuery = searchQuery,
                onSearchChange = { viewModel.setSearchQuery(it) },
                persona = persona,
                streakDays = streakDays,
                onPersonaClick = { showPersonaDialog = true },
                onVoiceClick = { showVoiceDialog = true }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                // Tab 0: Home / Canva Dashboard
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { viewModel.setTab(0) },
                    icon = { Icon(imageVector = Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("Home", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Emerald700,
                        selectedTextColor = Emerald700,
                        indicatorColor = Emerald700.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.testTag("nav_tab_home")
                )

                // Tab 1: Cashbook / Excel Grid
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { viewModel.setTab(1) },
                    icon = { Icon(imageVector = Icons.Default.Book, contentDescription = "Cashbook") },
                    label = { Text("Cashbook", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Emerald700,
                        selectedTextColor = Emerald700,
                        indicatorColor = Emerald700.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.testTag("nav_tab_cashbook")
                )

                // Tab 2: Udhar Khata
                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { viewModel.setTab(2) },
                    icon = { Icon(imageVector = Icons.Default.People, contentDescription = "Udhar") },
                    label = { Text("Udhar Book", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Emerald700,
                        selectedTextColor = Emerald700,
                        indicatorColor = Emerald700.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.testTag("nav_tab_udhar")
                )

                // Tab 3: Reports & Personal Finance
                NavigationBarItem(
                    selected = currentTab == 3,
                    onClick = { viewModel.setTab(3) },
                    icon = { Icon(imageVector = Icons.Default.BarChart, contentDescription = "Reports") },
                    label = { Text("Reports", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Emerald700,
                        selectedTextColor = Emerald700,
                        indicatorColor = Emerald700.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.testTag("nav_tab_reports")
                )

                // Tab 4: Settings & Persona
                NavigationBarItem(
                    selected = currentTab == 4,
                    onClick = { viewModel.setTab(4) },
                    icon = { Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Emerald700,
                        selectedTextColor = Emerald700,
                        indicatorColor = Emerald700.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.testTag("nav_tab_settings")
                )
            }
        },
        floatingActionButton = {
            if (currentTab == 0 || currentTab == 1) {
                FloatingActionButton(
                    onClick = {
                        quickAddInitialType = "EXPENSE"
                        showQuickAddSheet = true
                    },
                    containerColor = Emerald700,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.testTag("main_fab_add")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Quick Add Transaction")
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                0 -> HomeScreen(
                    persona = persona,
                    currency = currency,
                    streakDays = streakDays,
                    munimDialogue = munimDialogue,
                    cashBalance = cashBalance - totalExpense,
                    receivableUdhar = receivableUdhar,
                    payableUdhar = payableUdhar,
                    totalExpense = totalExpense,
                    spentBudget = totalExpense,
                    monthlyBudget = monthlyBudget,
                    goals = goals,
                    reminders = reminders,
                    recentTransactions = rawTransactions,
                    onOpenQuickAdd = { isIncome ->
                        quickAddInitialType = if (isIncome) "INCOME" else "EXPENSE"
                        showQuickAddSheet = true
                    },
                    onOpenVoiceDialog = { showVoiceDialog = true },
                    onNavigateTab = { viewModel.setTab(it) },
                    onDepositGoal = { goal -> viewModel.depositToGoal(goal, 1000.0) },
                    onToggleReminder = { reminder -> viewModel.toggleBillReminderPaid(reminder) },
                    onAddGoalClick = { viewModel.setTab(3) }
                )

                1 -> CashbookScreen(
                    transactions = transactions,
                    persona = persona,
                    currency = currency,
                    isExcelMode = isExcelMode,
                    onToggleExcelMode = { viewModel.setExcelMode(it) },
                    selectedCategoryFilter = categoryFilter,
                    onSelectCategoryFilter = { viewModel.setCategoryFilter(it) },
                    onOpenQuickAdd = { isIncome ->
                        quickAddInitialType = if (isIncome) "INCOME" else "EXPENSE"
                        showQuickAddSheet = true
                    },
                    onOpenVoiceDialog = { showVoiceDialog = true },
                    onOpenReceiptScanner = { showReceiptScanner = true },
                    onDeleteTransaction = { viewModel.deleteTransaction(it) }
                )

                2 -> UdharScreen(
                    viewModel = viewModel,
                    currency = currency
                )

                3 -> AnalyticsScreen(
                    viewModel = viewModel,
                    transactions = rawTransactions,
                    goals = goals,
                    monthlyBudget = monthlyBudget,
                    currency = currency
                )

                4 -> SettingsScreen(
                    viewModel = viewModel,
                    currentPersona = persona,
                    currentLanguage = language,
                    currentCurrency = currency,
                    onOpenPersonaDialog = { showPersonaDialog = true }
                )
            }
        }
    }

    // Quick Add Bottom Sheet
    if (showQuickAddSheet) {
        QuickAddTransactionSheet(
            sheetState = sheetState,
            persona = persona,
            currency = currency,
            initialType = quickAddInitialType,
            onDismiss = { showQuickAddSheet = false },
            onSaveTransaction = { type, amount, category, note, paymentMode, isWants, receiptNote ->
                viewModel.addTransaction(type, amount, category, note, paymentMode, isWants, receiptNote)
            },
            onOpenVoiceDialog = {
                showQuickAddSheet = false
                showVoiceDialog = true
            },
            onOpenReceiptScanner = {
                showQuickAddSheet = false
                showReceiptScanner = true
            }
        )
    }

    // Voice Quick Add Dialog ("50 rupees chai")
    if (showVoiceDialog) {
        VoiceQuickAddDialog(
            currency = currency,
            onDismiss = { showVoiceDialog = false },
            onConfirmParsedEntry = { isIncome, amount, category, note ->
                viewModel.addTransaction(
                    type = if (isIncome) "INCOME" else "EXPENSE",
                    amount = amount,
                    category = category,
                    note = note,
                    paymentMode = "Cash"
                )
            }
        )
    }

    // Smart Receipt OCR Scanner Dialog
    if (showReceiptScanner) {
        ReceiptScannerDialog(
            currency = currency,
            onDismiss = { showReceiptScanner = false },
            onApplyReceipt = { amount, category, note ->
                viewModel.addTransaction(
                    type = "EXPENSE",
                    amount = amount,
                    category = category,
                    note = note,
                    paymentMode = "Cash",
                    receiptNote = note
                )
            }
        )
    }

    // Switch Persona Dialog
    if (showPersonaDialog) {
        PersonaSelectionDialog(
            currentPersona = persona,
            onDismiss = { showPersonaDialog = false },
            onSelectPersona = { newPersona ->
                viewModel.setPersona(newPersona)
            }
        )
    }

    // Duolingo Style Celebration / Milestone Modal
    celebrationEvent?.let { message ->
        AlertDialog(
            onDismissRequest = { viewModel.clearCelebration() },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("🎉 Munim Ki Taraf Se Mubarak!", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "🏆",
                        fontSize = 44.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = message,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.clearCelebration() },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald700)
                ) {
                    Text("Wah Munim Ji! Shukriya")
                }
            }
        )
    }
}
