package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // INCOME or EXPENSE
    val amount: Double,
    val category: String,
    val note: String,
    val paymentMode: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isWants: Boolean = false, // Wants vs Needs classification
    val receiptNote: String? = null
)

@Entity(tableName = "udhar_contacts")
data class UdharContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val type: String, // RECEIVABLE ("Udhar Dena Hai") or PAYABLE ("Udhar Lena Hai")
    val balance: Double = 0.0,
    val avatarColorHex: String = "#047857",
    val notes: String = "",
    val dueDate: Long? = null,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "udhar_entries")
data class UdharEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contactId: Long,
    val type: String, // GAVE (You gave credit) or RECEIVED (Payment collected)
    val amount: Double,
    val note: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val targetAmount: Double,
    val savedAmount: Double,
    val categoryIcon: String = "🎯"
)

@Entity(tableName = "bill_reminders")
data class BillReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val dueDate: Long,
    val isPaid: Boolean = false,
    val category: String = "Bill"
)
