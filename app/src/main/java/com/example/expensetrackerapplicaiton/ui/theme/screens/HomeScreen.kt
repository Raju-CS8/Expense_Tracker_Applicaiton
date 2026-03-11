package com.example.expensetrackerapplicaiton.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.expensetrackerapplicaiton.data.Expense
import com.example.expensetrackerapplicaiton.ui.components.ExpenseCard
import com.example.expensetrackerapplicaiton.ui.components.SummaryCard
import com.example.expensetrackerapplicaiton.ui.theme.*
import com.example.expensetrackerapplicaiton.viewmodel.ExpenseViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    viewModel : ExpenseViewModel,
    onEdit    : (Int) -> Unit
) {
    val expenses     by viewModel.filteredExpenses.collectAsState()
    val totalIncome  by viewModel.totalIncome.collectAsState()
    val totalExpense by viewModel.totalExpense.collectAsState()
    val balance      by viewModel.balance.collectAsState()
    val filter       by viewModel.filter.collectAsState()

    var expenseToDelete by remember { mutableStateOf<Expense?>(null) }

    // Delete Dialog
    expenseToDelete?.let { exp ->
        AlertDialog(
            onDismissRequest = { expenseToDelete = null },
            icon             = { Icon(Icons.Rounded.Delete, null, tint = ExpenseRed) },
            title            = { Text("Delete Entry?") },
            text             = { Text("\"${exp.title}\" will be permanently deleted.") },
            confirmButton    = {
                TextButton(onClick = {
                    viewModel.deleteExpense(exp)
                    expenseToDelete = null
                }) {
                    Text("Delete", color = ExpenseRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton    = {
                TextButton(onClick = { expenseToDelete = null }) { Text("Cancel") }
            }
        )
    }

    LazyColumn(
        modifier            = Modifier.fillMaxSize(),
        contentPadding      = PaddingValues(
            start  = 16.dp,
            end    = 16.dp,
            top    = 16.dp,
            bottom = 100.dp
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Summary Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryCard(
                    title    = "Total Balance",
                    amount   = balance,
                    icon     = Icons.Rounded.AccountBalanceWallet,
                    gradient = listOf(IndigoPrimary, IndigoVariant),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryCard(
                        title    = "Income",
                        amount   = totalIncome,
                        icon     = Icons.Rounded.TrendingUp,
                        gradient = listOf(IncomeGreen, Color(0xFF43A047)),
                        modifier = Modifier.weight(1f)
                    )
                    SummaryCard(
                        title    = "Expenses",
                        amount   = totalExpense,
                        icon     = Icons.Rounded.TrendingDown,
                        gradient = listOf(ExpenseRed, Color(0xFFEF5350)),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Filter Chips
        item {
            Spacer(Modifier.height(4.dp))
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Income", "Expense").forEach { f ->
                    FilterChip(
                        selected    = filter == f,
                        onClick     = { viewModel.setFilter(f) },
                        label       = { Text(f, fontWeight = FontWeight.SemiBold) },
                        leadingIcon = if (filter == f) {
                            { Icon(Icons.Rounded.Check, null, modifier = Modifier.size(14.dp)) }
                        } else null,
                        colors      = FilterChipDefaults.filterChipColors(
                            selectedContainerColor   = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor       = MaterialTheme.colorScheme.primary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }

        // Transactions Header
        item {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text       = "Transactions",
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text  = "${expenses.size} entries",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }

        // Empty State
        if (expenses.isEmpty()) {
            item {
                Box(
                    modifier         = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val pulse = rememberInfiniteTransition(label = "pulse")
                        val scale by pulse.animateFloat(
                            initialValue  = 0.9f,
                            targetValue   = 1.1f,
                            animationSpec = infiniteRepeatable(
                                animation  = tween(1400, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "scale"
                        )
                        Text(
                            text     = "💰",
                            style    = MaterialTheme.typography.displayMedium,
                            modifier = Modifier.size(80.dp * scale)
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text       = "No transactions yet!",
                            style      = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color      = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text      = "Tap + Add to record your first entry",
                            style     = MaterialTheme.typography.bodySmall,
                            color     = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Transaction List
        items(expenses, key = { it.id }) { expense ->
            ExpenseCard(
                expense  = expense,
                onEdit   = { onEdit(expense.id) },
                onDelete = { expenseToDelete = expense },
                modifier = Modifier.animateItem()
            )
        }
    }
}