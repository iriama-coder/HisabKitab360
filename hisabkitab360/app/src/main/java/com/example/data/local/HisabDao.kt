package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransaction(id: Long)

    @Query("DELETE FROM transactions")
    suspend fun clearTransactions()
}

@Dao
interface UdharDao {
    @Query("SELECT * FROM udhar_contacts ORDER BY updatedAt DESC")
    fun getAllContacts(): Flow<List<UdharContactEntity>>

    @Query("SELECT * FROM udhar_contacts WHERE id = :id")
    fun getContactById(id: Long): Flow<UdharContactEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: UdharContactEntity): Long

    @Update
    suspend fun updateContact(contact: UdharContactEntity)

    @Query("DELETE FROM udhar_contacts WHERE id = :id")
    suspend fun deleteContact(id: Long)

    @Query("SELECT * FROM udhar_entries WHERE contactId = :contactId ORDER BY timestamp DESC")
    fun getEntriesForContact(contactId: Long): Flow<List<UdharEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: UdharEntryEntity): Long

    @Query("DELETE FROM udhar_entries WHERE id = :id")
    suspend fun deleteEntry(id: Long)

    @Query("DELETE FROM udhar_entries WHERE contactId = :contactId")
    suspend fun deleteEntriesForContact(contactId: Long)

    @Query("DELETE FROM udhar_contacts")
    suspend fun clearContacts()
}

@Dao
interface SavingsGoalDao {
    @Query("SELECT * FROM savings_goals ORDER BY id ASC")
    fun getAllGoals(): Flow<List<SavingsGoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: SavingsGoalEntity): Long

    @Update
    suspend fun updateGoal(goal: SavingsGoalEntity)

    @Query("DELETE FROM savings_goals WHERE id = :id")
    suspend fun deleteGoal(id: Long)

    @Query("DELETE FROM savings_goals")
    suspend fun clearGoals()
}

@Dao
interface BillReminderDao {
    @Query("SELECT * FROM bill_reminders ORDER BY dueDate ASC")
    fun getAllReminders(): Flow<List<BillReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: BillReminderEntity): Long

    @Update
    suspend fun updateReminder(reminder: BillReminderEntity)

    @Query("DELETE FROM bill_reminders WHERE id = :id")
    suspend fun deleteReminder(id: Long)

    @Query("DELETE FROM bill_reminders")
    suspend fun clearReminders()
}
