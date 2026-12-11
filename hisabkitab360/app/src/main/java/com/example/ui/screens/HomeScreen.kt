package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BillReminderEntity
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.UserPersona
import com.example.ui.components.BudgetProgressWidget
import com.example.ui.components.MunimMascotCard
import com.example.ui.components.SavingsGoalCard
import com.example.ui.components.TopStatCardsGrid
import com.example.ui.components.formatAmount
import com.example.ui.mascot.MunimDialogue
import com.example.ui.theme.Emerald700
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.UdharOrange
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    persona: UserPersona,
    currency: String,
    streakDays: Int,
    munimDialogue: MunimDialogue,
    cashBalance: Double,
    receivableUdhar: Double,
    payableUdhar: Double,
    totalExpense: Double,
    spentBudget: Double,
    monthlyBudget: Double,
    goals: List<SavingsGoalEntity>,
    reminders: List<BillReminderEntity>,
    recentTransactions: List<TransactionEntity>,
    onOpenQuickAdd: (isIncome: Boolean) -> Unit,
    onOpenVoiceDialog: () -> Unit,
    onNavigateTab: (Int) -> Unit,
    onDepositGoal: (SavingsGoalEntity) -> Unit,
    onToggleReminder: (BillReminderEntity) -> Unit,
    onAddGoalClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen_content"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Munim Duolingo Mascot Card
        item {
            MunimMascotCard(
                dialogue = munimDialogue,
                streakDays = streakDays,
                onActionClick = { onOpenQuickAdd(false) },
                onVoiceClick = onOpenVoiceDialog
            )
        }

        // 2. Canva-style 4 Top Stat Cards Grid
        item {
            TopStatCardsGrid(
                cashBalance = cashBalance,
                receivableUdhar = receivableUdhar,
                payableUdhar = payableUdhar,
                totalExpense = totalExpense,
                currency = currency,
                onNavigateTab = onNavigateTab
            )
        }

        // 3. Quick Action Buttons Row (+ Cash In, - Cash Out, + Udhar)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onOpenQuickAdd(true) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("home_add_cash_in"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IncomeGreen)
                ) {
                    Text(
                        text = "+ Cash In",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.White
                    )
                }

                Button(
                    onClick = { onOpenQuickAdd(false) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("home_add_cash_out"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ExpenseRed)
                ) {
                    Text(
                        text = "- Cash Out",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.White
                    )
                }

                Button(
                    onClick = { onNavigateTab(2) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("home_udhar_shortcut"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = UdharOrange)
                ) {
                    Text(
                        text = "Udhar Book",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.White
                    )
                }
            }
        }

        // 4. Budget Progress Bar
        item {
            BudgetProgressWidget(
                spentAmount = spentBudget,
                budgetAmount = monthlyBudget,
                currency = currency,
                onAdjustBudget = { onNavigateTab(3) }
            )
        }

        // 5. Savings Goals Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Savings Goals (Bachat)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                TextButton(onClick = onAddGoalClick) {
                    Text("+ New Goal", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Emerald700)
                }
            }
        }

        items(goals.take(2)) { goal ->
            SavingsGoalCard(
                goal = goal,
                currency = currency,
                onDepositClick = { onDepositGoal(goal) }
            )
        }

        // 6. Smart Reminders & Upcoming Bills
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = UdharOrange,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Smart Bill Reminders",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        items(reminders.take(2)) { reminder ->
            val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = reminder.title,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Due: ${sdf.format(Date(reminder.dueDate))} • $currency ${formatAmount(reminder.amount)}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (reminder.isPaid) IncomeGreen.copy(alpha = 0.15f) else UdharOrange.copy(alpha = 0.15f))
                            .clickable { onToggleReminder(reminder) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (reminder.isPaid) "Paid ✓" else "Mark Paid",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (reminder.isPaid) IncomeGreen else UdharOrange
                        )
                    }
                }
            }
        }

        // 7. Recent Transactions Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Transactions",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                TextButton(onClick = { onNavigateTab(1) }) {
                    Text("View Full Sheet →", fontSize = 12.sp, color = Emerald700)
                }
            }
        }

        // Recent items preview
        items(recentTransactions.take(4)) { tx ->
            val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (tx.type == "INCOME") IncomeGreen.copy(alpha = 0.12f) else ExpenseRed.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (tx.type == "INCOME") "↓" else "↑",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (tx.type == "INCOME") IncomeGreen else ExpenseRed
                            )
                        }

                        Column {
                            Text(
                                text = tx.category,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${tx.paymentMode} • ${sdf.format(Date(tx.timestamp))}",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (tx.type == "INCOME") "+$currency ${formatAmount(tx.amount)}" else "-$currency ${formatAmount(tx.amount)}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (tx.type == "INCOME") IncomeGreen else ExpenseRed
                        )
                        if (tx.note.isNotBlank()) {
                            Text(
                                text = tx.note,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}
