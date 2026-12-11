package com.example.ui.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.BillReminderEntity
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.UdharContactEntity
import com.example.data.local.UdharEntryEntity
import com.example.data.model.AppLanguage
import com.example.data.model.UserPersona
import com.example.data.repository.HisabRepository
import com.example.ui.mascot.MunimBrain
import com.example.ui.mascot.MunimDialogue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HisabViewModel(
    private val repository: HisabRepository
) : ViewModel() {

    // Persona & Localization
    private val _selectedPersona = MutableStateFlow(UserPersona.STUDENT)
    val selectedPersona: StateFlow<UserPersona> = _selectedPersona.asStateFlow()

    private val _selectedLanguage = MutableStateFlow(AppLanguage.HINGLISH)
    val selectedLanguage: StateFlow<AppLanguage> = _selectedLanguage.asStateFlow()

    private val _currencySymbol = MutableStateFlow("Rs")
    val currencySymbol: StateFlow<String> = _currencySymbol.asStateFlow()

    private val _streakDays = MutableStateFlow(7)
    val streakDays: StateFlow<Int> = _streakDays.asStateFlow()

    // Navigation & View Toggles
    private val _currentTab = MutableStateFlow(0) // 0: Home, 1: Cashbook, 2: Udhar, 3: Reports, 4: Settings
    val currentTab: StateFlow<Int> = _currentTab.asStateFlow()

    private val _isExcelGridMode = MutableStateFlow(true)
    val isExcelGridMode: StateFlow<Boolean> = _isExcelGridMode.asStateFlow()

    // Omnibox Global Search
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Monthly Budget
    private val _monthlyBudget = MutableStateFlow(35000.0)
    val monthlyBudget: StateFlow<Double> = _monthlyBudget.asStateFlow()

    // Celebration modal trigger
    private val _celebrationEvent = MutableStateFlow<String?>(null)
    val celebrationEvent: StateFlow<String?> = _celebrationEvent.asStateFlow()

    // Raw Flows from Repository
    val allTransactions = repository.allTransactions.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allUdharContacts = repository.allUdharContacts.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allGoals = repository.allGoals.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allReminders = repository.allReminders.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    // Filtered Transactions (by Omnibox search & category)
    private val _selectedCategoryFilter = MutableStateFlow("All")
    val selectedCategoryFilter: StateFlow<String> = _selectedCategoryFilter.asStateFlow()

    val filteredTransactions = combine(
        allTransactions,
        _searchQuery,
        _selectedCategoryFilter
    ) { txs, query, catFilter ->
        txs.filter { tx ->
            val matchesQuery = query.isBlank() ||
                    tx.category.contains(query, ignoreCase = true) ||
                    tx.note.contains(query, ignoreCase = true) ||
                    tx.paymentMode.contains(query, ignoreCase = true) ||
                    tx.amount.toString().contains(query)
            val matchesCat = catFilter == "All" || tx.category.equals(catFilter, ignoreCase = true)
            matchesQuery && matchesCat
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Contacts (by Omnibox search)
    val filteredContacts = combine(
        allUdharContacts,
        _searchQuery
    ) { contacts, query ->
        contacts.filter { c ->
            query.isBlank() || c.name.contains(query, ignoreCase = true) || c.phone.contains(query) || c.notes.contains(query, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Metrics
    val totalIncome = allTransactions.combine(_monthlyBudget) { txs, _ ->
        txs.filter { it.type == "INCOME" }.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalExpense = allTransactions.combine(_monthlyBudget) { txs, _ ->
        txs.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalReceivable = allUdharContacts.combine(_monthlyBudget) { contacts, _ ->
        contacts.filter { it.type == "RECEIVABLE" }.sumOf { it.balance }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalPayable = allUdharContacts.combine(_monthlyBudget) { contacts, _ ->
        contacts.filter { it.type == "PAYABLE" }.sumOf { it.balance }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Munim Mascot Dialogue
    val munimDialogue: StateFlow<MunimDialogue> = combine(
        allTransactions,
        _selectedLanguage,
        _selectedPersona,
        _streakDays
    ) { txs, lang, persona, streak ->
        val lastTxTime = txs.firstOrNull()?.timestamp ?: 0L
        val daysSinceLastTx = if (lastTxTime == 0L) 0 else {
            val diffMs = System.currentTimeMillis() - lastTxTime
            (diffMs / (1000 * 60 * 60 * 24)).toInt()
        }
        val inc = txs.filter { it.type == "INCOME" }.sumOf { it.amount }
        val exp = txs.filter { it.type == "EXPENSE" }.sumOf { it.amount }
        MunimBrain.getMascotStatus(
            streakDays = streak,
            daysSinceLastTx = daysSinceLastTx,
            totalIncome = inc,
            totalExpense = exp,
            language = lang,
            persona = persona
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        MunimBrain.getMascotStatus(7, 0, 0.0, 0.0, AppLanguage.HINGLISH, UserPersona.STUDENT)
    )

    init {
        // Automatically seed rich demo data on first launch
        viewModelScope.launch {
            repository.seedPersonaData(UserPersona.STUDENT)
        }
    }

    // Setters
    fun setTab(index: Int) {
        _currentTab.value = index
    }

    fun setExcelMode(enabled: Boolean) {
        _isExcelGridMode.value = enabled
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategoryFilter(category: String) {
        _selectedCategoryFilter.value = category
    }

    fun setPersona(persona: UserPersona) {
        _selectedPersona.value = persona
        viewModelScope.launch {
            repository.seedPersonaData(persona)
            _celebrationEvent.value = "Switched mode to ${persona.title}! Dashboard customized."
        }
    }

    fun setLanguage(language: AppLanguage) {
        _selectedLanguage.value = language
    }

    fun setCurrency(symbol: String) {
        _currencySymbol.value = symbol
    }

    fun setMonthlyBudget(amount: Double) {
        _monthlyBudget.value = amount
    }

    fun clearCelebration() {
        _celebrationEvent.value = null
    }

    // Transactions CRUD
    fun addTransaction(
        type: String,
        amount: Double,
        category: String,
        note: String,
        paymentMode: String,
        isWants: Boolean = false,
        receiptNote: String? = null
    ) {
        viewModelScope.launch {
            repository.insertTransaction(
                TransactionEntity(
                    type = type,
                    amount = amount,
                    category = category,
                    note = note,
                    paymentMode = paymentMode,
                    isWants = isWants,
                    receiptNote = receiptNote
                )
            )
            // Increment streak
            _streakDays.value += 1
            if (_streakDays.value % 7 == 0) {
                _celebrationEvent.value = "Wah! ${_streakDays.value}-Day Streak Achieved! Munim is proud! 🔥"
            }
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
        }
    }

    // Udhar Contacts & Entries
    fun addContact(name: String, phone: String, type: String, initialAmount: Double, notes: String) {
        viewModelScope.launch {
            val contactId = repository.insertContact(
                UdharContactEntity(
                    name = name,
                    phone = phone,
                    type = type,
                    balance = initialAmount,
                    notes = notes
                )
            )
            if (initialAmount > 0) {
                repository.addUdharEntry(
                    contactId = contactId,
                    isGiveUdhar = true,
                    amount = initialAmount,
                    note = "Opening Balance"
                )
            }
        }
    }

    fun addUdharPayment(contact: UdharContactEntity, isGive: Boolean, amount: Double, note: String) {
        viewModelScope.launch {
            repository.addUdharEntry(contact.id, isGive, amount, note)
            val newBalance = if (isGive) {
                contact.balance + amount
            } else {
                (contact.balance - amount).coerceAtLeast(0.0)
            }
            repository.updateContact(contact.copy(balance = newBalance, updatedAt = System.currentTimeMillis()))
            // Also log into Cashbook!
            if (!isGive) {
                repository.insertTransaction(
                    TransactionEntity(
                        type = "INCOME",
                        amount = amount,
                        category = "Udhar Vasooli (${contact.name})",
                        note = "Payment collected: $note",
                        paymentMode = "Cash"
                    )
                )
            }
        }
    }

    fun deleteContact(id: Long) {
        viewModelScope.launch {
            repository.deleteContact(id)
        }
    }

    fun getEntriesForContact(contactId: Long) = repository.getEntriesForContact(contactId)

    // Goals & Reminders
    fun depositToGoal(goal: SavingsGoalEntity, amount: Double) {
        viewModelScope.launch {
            val updated = goal.copy(savedAmount = (goal.savedAmount + amount).coerceAtMost(goal.targetAmount))
            repository.updateGoal(updated)
            if (updated.savedAmount >= updated.targetAmount) {
                _celebrationEvent.value = "Mubarak! Goal '${goal.title}' Completed! 🎉"
            }
        }
    }

    fun addSavingsGoal(title: String, targetAmount: Double, categoryIcon: String) {
        viewModelScope.launch {
            repository.insertGoal(
                SavingsGoalEntity(title = title, targetAmount = targetAmount, savedAmount = 0.0, categoryIcon = categoryIcon)
            )
        }
    }

    fun toggleBillReminderPaid(reminder: BillReminderEntity) {
        viewModelScope.launch {
            val updated = reminder.copy(isPaid = !reminder.isPaid)
            repository.updateReminder(updated)
            if (updated.isPaid) {
                // Record to Cashbook
                repository.insertTransaction(
                    TransactionEntity(
                        type = "EXPENSE",
                        amount = reminder.amount,
                        category = reminder.category,
                        note = "Bill Paid: ${reminder.title}",
                        paymentMode = "Bank"
                    )
                )
            }
        }
    }

    fun addBillReminder(title: String, amount: Double, dueDate: Long, category: String) {
        viewModelScope.launch {
            repository.insertReminder(
                BillReminderEntity(title = title, amount = amount, dueDate = dueDate, category = category)
            )
        }
    }

    // WhatsApp Reminder Helper
    fun sendWhatsAppReminder(context: Context, contact: UdharContactEntity) {
        val currency = _currencySymbol.value
        val formattedAmount = String.format(Locale.US, "%,.0f", contact.balance)
        val message = when (_selectedLanguage.value) {
            AppLanguage.HINGLISH -> "Aslam-o-Alaikum ${contact.name} bhai, reminder hai ke aap ki taraf $currency $formattedAmount pending hain HisabBook pe. Shukriya!"
            AppLanguage.ENGLISH -> "Hello ${contact.name}, this is a gentle reminder regarding the pending amount of $currency $formattedAmount on HisabBook. Thank you!"
            AppLanguage.URDU -> "السلام علیکم ${contact.name} صاحب، یاد دہانی ہے کہ آپ کے ذمہ $currency $formattedAmount واجب الادا ہیں۔ شکریہ!"
        }

        try {
            val uri = Uri.parse("https://api.whatsapp.com/send?phone=${contact.phone.replace("+", "").replace("-", "").replace(" ", "")}&text=${Uri.encode(message)}")
            val intent = Intent(Intent.ACTION_VIEW, uri)
            context.startActivity(intent)
        } catch (e: Exception) {
            // Fallback generic share sheet
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Udhar Reminder"))
        }
    }

    // Export to Excel / CSV Helper
    fun exportToCSV(context: Context) {
        viewModelScope.launch {
            val txs = allTransactions.value
            val csvBuilder = StringBuilder()
            csvBuilder.append("ID,Date,Type,Category,Amount,Payment Method,Note\n")
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            txs.forEach { tx ->
                val dateStr = sdf.format(Date(tx.timestamp))
                csvBuilder.append("${tx.id},\"$dateStr\",${tx.type},\"${tx.category}\",${tx.amount},\"${tx.paymentMode}\",\"${tx.note}\"\n")
            }

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_SUBJECT, "HisabBook_Transactions.csv")
                putExtra(Intent.EXTRA_TEXT, csvBuilder.toString())
            }
            context.startActivity(Intent.createChooser(shareIntent, "Export HisabBook CSV / Excel"))
            Toast.makeText(context, "Exporting ${txs.size} transactions to CSV/Excel", Toast.LENGTH_SHORT).show()
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            repository.seedPersonaData(_selectedPersona.value)
            _celebrationEvent.value = "Demo Data reloaded for ${_selectedPersona.value.title}!"
        }
    }
}

class HisabViewModelFactory(private val repository: HisabRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return HisabViewModel(repository) as T
    }
}
