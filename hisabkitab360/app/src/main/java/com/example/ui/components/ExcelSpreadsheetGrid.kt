package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TransactionEntity
import com.example.ui.theme.Emerald700
import com.example.ui.theme.ExcelBorder
import com.example.ui.theme.ExcelHeaderBg
import com.example.ui.theme.ExcelRowAlt
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ExcelSpreadsheetGrid(
    transactions: List<TransactionEntity>,
    currency: String,
    onDeleteTransaction: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val horizontalScrollState = rememberScrollState()
    var selectedTxForDetails by remember { mutableStateOf<TransactionEntity?>(null) }

    val totalIn = transactions.filter { it.type == "INCOME" }.sumOf { it.amount }
    val totalOut = transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    val netBalance = totalIn - totalOut

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("excel_spreadsheet_grid")
    ) {
        // Excel Formula Bar Banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(containerColor = ExcelHeaderBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "fx",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Text(
                        text = "=SUM(IN): $currency ${formatAmount(totalIn)}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }

                Text(
                    text = "=SUM(OUT): $currency ${formatAmount(totalOut)}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFFFCDD2)
                )

                Text(
                    text = "=NET: $currency ${formatAmount(netBalance)}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (netBalance >= 0) Color(0xFFC8E6C9) else Color(0xFFFFCDD2)
                )
            }
        }

        // Horizontal Scrollable Grid Table
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, ExcelBorder, RoundedCornerShape(8.dp))
                .horizontalScroll(horizontalScrollState)
        ) {
            Column {
                // Table Header Row
                Row(
                    modifier = Modifier
                        .background(Color(0xFFE2E8F0))
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeaderCell(text = "#", width = 36.dp)
                    HeaderCell(text = "Date", width = 80.dp)
                    HeaderCell(text = "Category", width = 120.dp)
                    HeaderCell(text = "Account", width = 90.dp)
                    HeaderCell(text = "Cash In (+)", width = 100.dp, color = IncomeGreen)
                    HeaderCell(text = "Cash Out (-)", width = 100.dp, color = ExpenseRed)
                    HeaderCell(text = "Note / Bill", width = 140.dp)
                }

                // Table Data Rows
                if (transactions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .width(666.dp)
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Sheet is empty. Add a row to record your first transaction!",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
                    transactions.forEachIndexed { index, tx ->
                        val isAlt = index % 2 == 1
                        val rowBg = if (isAlt) ExcelRowAlt else Color.White

                        Row(
                            modifier = Modifier
                                .background(rowBg)
                                .clickable { selectedTxForDetails = tx }
                                .padding(vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DataCell(text = "${index + 1}", width = 36.dp, isMono = true)
                            DataCell(text = sdf.format(Date(tx.timestamp)), width = 80.dp, fontSize = 10.sp)
                            DataCell(text = tx.category, width = 120.dp, isBold = true)
                            DataCell(text = tx.paymentMode, width = 90.dp)
                            DataCell(
                                text = if (tx.type == "INCOME") "+${formatAmount(tx.amount)}" else "-",
                                width = 100.dp,
                                color = if (tx.type == "INCOME") IncomeGreen else Color.Gray,
                                isBold = tx.type == "INCOME",
                                isMono = true
                            )
                            DataCell(
                                text = if (tx.type == "EXPENSE") "-${formatAmount(tx.amount)}" else "-",
                                width = 100.dp,
                                color = if (tx.type == "EXPENSE") ExpenseRed else Color.Gray,
                                isBold = tx.type == "EXPENSE",
                                isMono = true
                            )
                            DataCell(text = tx.note.ifBlank { "-" }, width = 140.dp, fontSize = 11.sp)
                        }
                        Box(
                            modifier = Modifier
                                .width(666.dp)
                                .height(1.dp)
                                .background(ExcelBorder)
                        )
                    }
                }
            }
        }
    }

    // Row Detail / Delete Action Dialog
    selectedTxForDetails?.let { tx ->
        AlertDialog(
            onDismissRequest = { selectedTxForDetails = null },
            title = {
                Text(text = "Transaction #${tx.id}")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${tx.type}: $currency ${formatAmount(tx.amount)}",
                        fontWeight = FontWeight.Bold,
                        color = if (tx.type == "INCOME") IncomeGreen else ExpenseRed
                    )
                    Text(text = "Category: ${tx.category}")
                    Text(text = "Payment Mode: ${tx.paymentMode}")
                    Text(text = "Note: ${tx.note.ifBlank { "No notes" }}")
                    if (tx.isWants) {
                        Text(text = "Classification: Wants (Shoq) 🛍️", color = MaterialTheme.colorScheme.tertiary)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedTxForDetails = null }) {
                    Text("Close")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onDeleteTransaction(tx.id)
                        selectedTxForDetails = null
                    }
                ) {
                    Text("Delete Row", color = ExpenseRed)
                }
            }
        )
    }
}

@Composable
fun HeaderCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    color: Color = Color(0xFF334155)
) {
    Box(
        modifier = Modifier
            .width(width)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun DataCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    color: Color = Color(0xFF1E293B),
    isBold: Boolean = false,
    isMono: Boolean = false,
    fontSize: androidx.compose.ui.unit.TextUnit = 11.sp
) {
    Box(
        modifier = Modifier
            .width(width)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            fontFamily = if (isMono) FontFamily.Monospace else FontFamily.Default,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
