package com.example.data.repository

import com.example.data.local.BillReminderDao
import com.example.data.local.BillReminderEntity
import com.example.data.local.SavingsGoalDao
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.TransactionDao
import com.example.data.local.TransactionEntity
import com.example.data.local.UdharContactEntity
import com.example.data.local.UdharDao
import com.example.data.local.UdharEntryEntity
import com.example.data.model.UserPersona
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class HisabRepository(
    private val transactionDao: TransactionDao,
    private val udharDao: UdharDao,
    private val savingsGoalDao: SavingsGoalDao,
    private val billReminderDao: BillReminderDao
) {
    // Transactions
    val allTransactions: Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()

    suspend fun insertTransaction(transaction: TransactionEntity): Long {
        return transactionDao.insertTransaction(transaction)
    }

    suspend fun updateTransaction(transaction: TransactionEntity) {
        transactionDao.updateTransaction(transaction)
    }

    suspend fun deleteTransaction(id: Long) {
        transactionDao.deleteTransaction(id)
    }

    // Udhar Contacts & Entries
    val allUdharContacts: Flow<List<UdharContactEntity>> = udharDao.getAllContacts()

    fun getContactById(id: Long): Flow<UdharContactEntity?> {
        return udharDao.getContactById(id)
    }

    fun getEntriesForContact(contactId: Long): Flow<List<UdharEntryEntity>> {
        return udharDao.getEntriesForContact(contactId)
    }

    suspend fun insertContact(contact: UdharContactEntity): Long {
        return udharDao.insertContact(contact)
    }

    suspend fun updateContact(contact: UdharContactEntity) {
        udharDao.updateContact(contact)
    }

    suspend fun deleteContact(id: Long) {
        udharDao.deleteContact(id)
        udharDao.deleteEntriesForContact(id)
    }

    suspend fun addUdharEntry(contactId: Long, isGiveUdhar: Boolean, amount: Double, note: String) {
        val entry = UdharEntryEntity(
            contactId = contactId,
            type = if (isGiveUdhar) "GAVE" else "RECEIVED",
            amount = amount,
            note = note,
            timestamp = System.currentTimeMillis()
        )
        udharDao.insertEntry(entry)
    }

    // Goals & Reminders
    val allGoals: Flow<List<SavingsGoalEntity>> = savingsGoalDao.getAllGoals()
    suspend fun insertGoal(goal: SavingsGoalEntity) = savingsGoalDao.insertGoal(goal)
    suspend fun updateGoal(goal: SavingsGoalEntity) = savingsGoalDao.updateGoal(goal)
    suspend fun deleteGoal(id: Long) = savingsGoalDao.deleteGoal(id)

    val allReminders: Flow<List<BillReminderEntity>> = billReminderDao.getAllReminders()
    suspend fun insertReminder(reminder: BillReminderEntity) = billReminderDao.insertReminder(reminder)
    suspend fun updateReminder(reminder: BillReminderEntity) = billReminderDao.updateReminder(reminder)
    suspend fun deleteReminder(id: Long) = billReminderDao.deleteReminder(id)

    suspend fun seedPersonaData(persona: UserPersona) {
        transactionDao.clearTransactions()
        udharDao.clearContacts()
        savingsGoalDao.clearGoals()
        billReminderDao.clearReminders()

        val now = System.currentTimeMillis()
        val day = 86400000L

        when (persona) {
            UserPersona.STUDENT -> {
                transactionDao.insertTransaction(TransactionEntity(type = "INCOME", amount = 15000.0, category = "Pocket Money", note = "Abbu gave monthly expense", paymentMode = "JazzCash", timestamp = now - 5 * day))
                transactionDao.insertTransaction(TransactionEntity(type = "EXPENSE", amount = 180.0, category = "Chai & Sutta", note = "Chai paratha with Hamza", paymentMode = "Cash", timestamp = now - 4 * day, isWants = true))
                transactionDao.insertTransaction(TransactionEntity(type = "EXPENSE", amount = 3500.0, category = "Hostel / Canteen", note = "Hostel mess weekly fee", paymentMode = "Easypaisa", timestamp = now - 3 * day))
                transactionDao.insertTransaction(TransactionEntity(type = "EXPENSE", amount = 650.0, category = "Books & Xerox", note = "Semester 4 past papers", paymentMode = "Cash", timestamp = now - 2 * day))
                transactionDao.insertTransaction(TransactionEntity(type = "EXPENSE", amount = 1200.0, category = "Mobile Package", note = "Monthly jazz super data", paymentMode = "JazzCash", timestamp = now - 1 * day))
                transactionDao.insertTransaction(TransactionEntity(type = "INCOME", amount = 4000.0, category = "Pocket Money", note = "Tuition fee received from student", paymentMode = "Cash", timestamp = now - 12 * 3600000L))

                val c1 = udharDao.insertContact(UdharContactEntity(name = "Hamza Hostel", phone = "+923001234567", type = "RECEIVABLE", balance = 800.0, avatarColorHex = "#10B981", notes = "Hostel room rent share"))
                udharDao.insertEntry(UdharEntryEntity(contactId = c1, type = "GAVE", amount = 800.0, note = "Biryani bill payment done by me", timestamp = now - 3 * day))

                val c2 = udharDao.insertContact(UdharContactEntity(name = "Canteen Chacha", phone = "+923219876543", type = "PAYABLE", balance = 450.0, avatarColorHex = "#F59E0B", notes = "Evening tea & fries"))
                udharDao.insertEntry(UdharEntryEntity(contactId = c2, type = "GAVE", amount = 450.0, note = "Chai & rolls on credit", timestamp = now - 2 * day))

                savingsGoalDao.insertGoal(SavingsGoalEntity(title = "New Coding Laptop", targetAmount = 85000.0, savedAmount = 24000.0, categoryIcon = "💻"))
                savingsGoalDao.insertGoal(SavingsGoalEntity(title = "Northern Trip 2026", targetAmount = 25000.0, savedAmount = 11000.0, categoryIcon = "🏔️"))

                billReminderDao.insertReminder(BillReminderEntity(title = "Hostel Monthly Rent", amount = 8000.0, dueDate = now + 4 * day, category = "Hostel"))
                billReminderDao.insertReminder(BillReminderEntity(title = "Semester Examination Fee", amount = 3500.0, dueDate = now + 10 * day, category = "University"))
            }

            UserPersona.FREELANCER -> {
                transactionDao.insertTransaction(TransactionEntity(type = "INCOME", amount = 85000.0, category = "Client Project", note = "US Client Web App milestone", paymentMode = "Bank", timestamp = now - 6 * day))
                transactionDao.insertTransaction(TransactionEntity(type = "EXPENSE", amount = 6200.0, category = "Software Subscriptions", note = "GitHub + Cursor AI + Figma", paymentMode = "Card", timestamp = now - 4 * day, isWants = false))
                transactionDao.insertTransaction(TransactionEntity(type = "EXPENSE", amount = 4500.0, category = "Internet Bill", note = "StormFiber 100Mbps optical line", paymentMode = "Easypaisa", timestamp = now - 3 * day))
                transactionDao.insertTransaction(TransactionEntity(type = "EXPENSE", amount = 8000.0, category = "Co-working Space", note = "Monthly hot desk seat", paymentMode = "Bank", timestamp = now - 2 * day))
                transactionDao.insertTransaction(TransactionEntity(type = "INCOME", amount = 35000.0, category = "Upwork / Fiverr", note = "Logo & UI Design gig", paymentMode = "Bank", timestamp = now - 1 * day))

                val c1 = udharDao.insertContact(UdharContactEntity(name = "Zubair (Local Client)", phone = "+923334445555", type = "RECEIVABLE", balance = 25000.0, avatarColorHex = "#3B82F6", notes = "E-commerce dashboard milestone 2"))
                udharDao.insertEntry(UdharEntryEntity(contactId = c1, type = "GAVE", amount = 25000.0, note = "Milestone delivered, invoice #104 pending", timestamp = now - 4 * day))

                val c2 = udharDao.insertContact(UdharContactEntity(name = "Ali (Subcontractor)", phone = "+923125556677", type = "PAYABLE", balance = 12000.0, avatarColorHex = "#EF4444", notes = "Backend API endpoints"))
                udharDao.insertEntry(UdharEntryEntity(contactId = c2, type = "GAVE", amount = 12000.0, note = "Database migration task completed", timestamp = now - 2 * day))

                savingsGoalDao.insertGoal(SavingsGoalEntity(title = "MacBook Pro M4", targetAmount = 450000.0, savedAmount = 210000.0, categoryIcon = "💻"))
                savingsGoalDao.insertGoal(SavingsGoalEntity(title = "6-Month Runway Fund", targetAmount = 600000.0, savedAmount = 380000.0, categoryIcon = "🛡️"))

                billReminderDao.insertReminder(BillReminderEntity(title = "Figma Pro Yearly", amount = 14400.0, dueDate = now + 5 * day, category = "Tools"))
                billReminderDao.insertReminder(BillReminderEntity(title = "Electricity UPS Backup", amount = 11000.0, dueDate = now + 8 * day, category = "Utility"))
            }

            UserPersona.OFFICE_WORKER -> {
                transactionDao.insertTransaction(TransactionEntity(type = "INCOME", amount = 135000.0, category = "Monthly Salary", note = "Company payroll direct transfer", paymentMode = "Bank", timestamp = now - 5 * day))
                transactionDao.insertTransaction(TransactionEntity(type = "EXPENSE", amount = 42000.0, category = "House Rent", note = "Flat rent payment to Malik sb", paymentMode = "Bank", timestamp = now - 4 * day))
                transactionDao.insertTransaction(TransactionEntity(type = "EXPENSE", amount = 18500.0, category = "Groceries & Rashan", note = "Imtiaz supermarket monthly ration", paymentMode = "Card", timestamp = now - 3 * day))
                transactionDao.insertTransaction(TransactionEntity(type = "EXPENSE", amount = 7200.0, category = "Petrol & Commute", note = "Bike & car fuel refill", paymentMode = "Cash", timestamp = now - 2 * day))
                transactionDao.insertTransaction(TransactionEntity(type = "EXPENSE", amount = 3400.0, category = "Family & Kids", note = "Sunday dinner outside", paymentMode = "Card", timestamp = now - 1 * day, isWants = true))

                val c1 = udharDao.insertContact(UdharContactEntity(name = "Tariq Bhai (Colleague)", phone = "+923018889999", type = "RECEIVABLE", balance = 5000.0, avatarColorHex = "#10B981", notes = "Borrowed for office party"))
                udharDao.insertEntry(UdharEntryEntity(contactId = c1, type = "GAVE", amount = 5000.0, note = "Cash given in cafeteria", timestamp = now - 4 * day))

                val c2 = udharDao.insertContact(UdharContactEntity(name = "Kiryana Store", phone = "+923451122334", type = "PAYABLE", balance = 3200.0, avatarColorHex = "#F59E0B", notes = "Milk & yogurt daily account"))
                udharDao.insertEntry(UdharEntryEntity(contactId = c2, type = "GAVE", amount = 3200.0, note = "Weekly dairy total", timestamp = now - 1 * day))

                savingsGoalDao.insertGoal(SavingsGoalEntity(title = "Emergency Fund (3 Months)", targetAmount = 250000.0, savedAmount = 145000.0, categoryIcon = "🏦"))
                savingsGoalDao.insertGoal(SavingsGoalEntity(title = "Honda 125 Bike", targetAmount = 180000.0, savedAmount = 90000.0, categoryIcon = "🏍️"))

                billReminderDao.insertReminder(BillReminderEntity(title = "Electricity (K-Electric/LESCO)", amount = 12500.0, dueDate = now + 3 * day, category = "Utility"))
                billReminderDao.insertReminder(BillReminderEntity(title = "Internet / Wi-Fi Bill", amount = 3200.0, dueDate = now + 7 * day, category = "Internet"))
            }

            UserPersona.ENTREPRENEUR -> {
                transactionDao.insertTransaction(TransactionEntity(type = "INCOME", amount = 280000.0, category = "Product Sales", note = "Corporate bulk order dispatched", paymentMode = "Bank", timestamp = now - 5 * day))
                transactionDao.insertTransaction(TransactionEntity(type = "EXPENSE", amount = 85000.0, category = "Team Payroll", note = "Staff salary advance", paymentMode = "Bank", timestamp = now - 4 * day))
                transactionDao.insertTransaction(TransactionEntity(type = "EXPENSE", amount = 32000.0, category = "Marketing & Ads", note = "Meta Ads & Google campaigns", paymentMode = "Card", timestamp = now - 3 * day, isWants = false))
                transactionDao.insertTransaction(TransactionEntity(type = "EXPENSE", amount = 45000.0, category = "Vendor Dues", note = "Packaging supplier invoice", paymentMode = "Raast", timestamp = now - 2 * day))
                transactionDao.insertTransaction(TransactionEntity(type = "INCOME", amount = 95000.0, category = "Client Advance", note = "Q4 retainer contract signed", paymentMode = "Bank", timestamp = now - 1 * day))

                val c1 = udharDao.insertContact(UdharContactEntity(name = "Apex Retailers Ltd", phone = "+923005551122", type = "RECEIVABLE", balance = 68000.0, avatarColorHex = "#047857", notes = "Consignment consignment batch #4"))
                udharDao.insertEntry(UdharEntryEntity(contactId = c1, type = "GAVE", amount = 68000.0, note = "Goods delivered against PO #77", timestamp = now - 3 * day))

                val c2 = udharDao.insertContact(UdharContactEntity(name = "PrintPack Vendors", phone = "+923139994422", type = "PAYABLE", balance = 24000.0, avatarColorHex = "#EF4444", notes = "Corrugated boxes & tapes"))
                udharDao.insertEntry(UdharEntryEntity(contactId = c2, type = "GAVE", amount = 24000.0, note = "Delivery received, payment on 15th", timestamp = now - 2 * day))

                savingsGoalDao.insertGoal(SavingsGoalEntity(title = "Warehouse Expansion", targetAmount = 1500000.0, savedAmount = 650000.0, categoryIcon = "🏭"))
                savingsGoalDao.insertGoal(SavingsGoalEntity(title = "Tax Reserve Fund", targetAmount = 400000.0, savedAmount = 250000.0, categoryIcon = "📊"))

                billReminderDao.insertReminder(BillReminderEntity(title = "Commercial Office Rent", amount = 60000.0, dueDate = now + 4 * day, category = "Rent"))
                billReminderDao.insertReminder(BillReminderEntity(title = "Sales Tax Return Filing", amount = 18000.0, dueDate = now + 9 * day, category = "Taxes"))
            }

            UserPersona.SHOPKEEPER -> {
                transactionDao.insertTransaction(TransactionEntity(type = "INCOME", amount = 38500.0, category = "Daily Galla (Sales)", note = "Cash galla morning to evening", paymentMode = "Cash", timestamp = now - 3 * day))
                transactionDao.insertTransaction(TransactionEntity(type = "EXPENSE", amount = 22000.0, category = "Wholesale Purchase", note = "Ghee, flour & sugar stock", paymentMode = "Cash", timestamp = now - 3 * day))
                transactionDao.insertTransaction(TransactionEntity(type = "INCOME", amount = 42100.0, category = "Daily Galla (Sales)", note = "Heavy customer footfall weekend", paymentMode = "Cash", timestamp = now - 2 * day))
                transactionDao.insertTransaction(TransactionEntity(type = "EXPENSE", amount = 1500.0, category = "Labour / Chotu Kharcha", note = "Helper tea & daily wage", paymentMode = "Cash", timestamp = now - 2 * day))
                transactionDao.insertTransaction(TransactionEntity(type = "INCOME", amount = 5000.0, category = "Customer Udhar Vasooli", note = "Master sb cleared old bahi khata", paymentMode = "JazzCash", timestamp = now - 1 * day))

                val c1 = udharDao.insertContact(UdharContactEntity(name = "Master Aslam (Tailor)", phone = "+923027778899", type = "RECEIVABLE", balance = 4800.0, avatarColorHex = "#10B981", notes = "Monthly rashan on credit"))
                udharDao.insertEntry(UdharEntryEntity(contactId = c1, type = "GAVE", amount = 4800.0, note = "Oil, Daal, Masalay le gaye", timestamp = now - 2 * day))

                val c2 = udharDao.insertContact(UdharContactEntity(name = "Dr. Waqas", phone = "+923336661122", type = "RECEIVABLE", balance = 7200.0, avatarColorHex = "#3B82F6", notes = "Clinic snacks & drinks"))
                udharDao.insertEntry(UdharEntryEntity(contactId = c2, type = "GAVE", amount = 7200.0, note = "Juices & biscuits carton", timestamp = now - 3 * day))

                val c3 = udharDao.insertContact(UdharContactEntity(name = "National Foods Distributor", phone = "+923121113355", type = "PAYABLE", balance = 18500.0, avatarColorHex = "#F59E0B", notes = "Spices & sauces supply"))
                udharDao.insertEntry(UdharEntryEntity(contactId = c3, type = "GAVE", amount = 18500.0, note = "Delivery invoice #884", timestamp = now - 1 * day))

                savingsGoalDao.insertGoal(SavingsGoalEntity(title = "Deep Freezer for Dairy", targetAmount = 120000.0, savedAmount = 75000.0, categoryIcon = "❄️"))
                savingsGoalDao.insertGoal(SavingsGoalEntity(title = "Eid Stock Capital", targetAmount = 300000.0, savedAmount = 160000.0, categoryIcon = "🛍️"))

                billReminderDao.insertReminder(BillReminderEntity(title = "Dukan Bijli Bill", amount = 14200.0, dueDate = now + 3 * day, category = "Bijli"))
                billReminderDao.insertReminder(BillReminderEntity(title = "Shop Rent to Malik Riaz", amount = 25000.0, dueDate = now + 6 * day, category = "Rent"))
            }
        }
    }
}
