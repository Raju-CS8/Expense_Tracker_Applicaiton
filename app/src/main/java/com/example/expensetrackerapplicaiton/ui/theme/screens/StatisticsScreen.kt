package com.example.expensetrackerapplicaiton.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.expensetrackerapplicaiton.ui.components.getCategoryColor
import com.example.expensetrackerapplicaiton.ui.theme.*
import com.example.expensetrackerapplicaiton.viewmodel.ExpenseViewModel

@Composable
fun StatisticsScreen(viewModel: ExpenseViewModel) {
    val allExpenses  by viewModel.allExpenses.collectAsState()
    val totalIncome  by viewModel.totalIncome.collectAsState()
    val totalExpense by viewModel.totalExpense.collectAsState()
    val balance      by viewModel.balance.collectAsState()
    val breakdown    = viewModel.getCategoryBreakdown(allExpenses)
    val totalCat     = breakdown.values.sum().takeIf { it > 0 } ?: 1.0

    val animProgress by animateFloatAsState(
        targetValue   = 1f,
        animationSpec = tween(1200, easing = FastOutSlowInEasing),
        label         = "donut"
    )

    val savingsRate = if (totalIncome > 0)
        ((totalIncome - totalExpense) / totalIncome * 100).coerceIn(0.0, 100.0) else 0.0

    val animSavings by animateFloatAsState(
        targetValue   = savingsRate.toFloat() / 100f,
        animationSpec = tween(900, easing = FastOutSlowInEasing),
        label         = "savings"
    )

    LazyColumn(
        modifier            = Modifier.fillMaxSize(),
        contentPadding      = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Statistics",
                style      = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }

        // Overview Card
        item {
            Card(
                modifier  = Modifier.fillMaxWidth(),
                shape     = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(
                    Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Overview",
                        style      = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    StatRow("Total Income",  "₹${"%.2f".format(totalIncome)}",  IncomeGreen,   Icons.Rounded.TrendingUp)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    StatRow("Total Expense", "₹${"%.2f".format(totalExpense)}", ExpenseRed,    Icons.Rounded.TrendingDown)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    StatRow("Net Balance",   "₹${"%.2f".format(balance)}",      IndigoPrimary, Icons.Rounded.AccountBalanceWallet)
                }
            }
        }

        // Savings Rate Card
        item {
            Card(
                modifier  = Modifier.fillMaxWidth(),
                shape     = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(
                    Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Text(
                            "Savings Rate",
                            style      = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${"%.1f".format(savingsRate)}%",
                            style      = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color      = IncomeGreen
                        )
                    }
                    LinearProgressIndicator(
                        progress   = { animSavings },
                        modifier   = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color      = IncomeGreen,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Text(
                        text  = when {
                            savingsRate >= 20 -> "🎉 Great savings!"
                            savingsRate > 0   -> "💡 Try to save more"
                            else              -> "⚠️ No savings this period"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // Donut Chart Card
        if (breakdown.isNotEmpty()) {
            item {
                Card(
                    modifier  = Modifier.fillMaxWidth(),
                    shape     = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier            = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            "Spending by Category",
                            style      = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        // Donut Chart
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier         = Modifier.size(200.dp)
                        ) {
                            Canvas(modifier = Modifier.size(200.dp)) {
                                var startAngle = -90f
                                breakdown.entries.forEach { (cat, value) ->
                                    val sweep = (value / totalCat * 360f * animProgress).toFloat()
                                    drawArc(
                                        color      = getCategoryColor(cat),
                                        startAngle = startAngle,
                                        sweepAngle = sweep - 2f,
                                        useCenter  = false,
                                        style      = Stroke(width = 40f, cap = StrokeCap.Round),
                                        topLeft    = Offset(40f, 40f),
                                        size       = Size(size.width - 80f, size.height - 80f)
                                    )
                                    startAngle += sweep
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "Total",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                                Text(
                                    "₹${"%.0f".format(totalExpense)}",
                                    style      = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        // Legend
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            breakdown.entries.forEach { (cat, value) ->
                                Row(
                                    modifier          = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(getCategoryColor(cat))
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        cat,
                                        style    = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        "${"%.1f".format(value / totalCat * 100)}%",
                                        style      = MaterialTheme.typography.labelSmall,
                                        color      = TextSecondary,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "₹${"%.2f".format(value)}",
                                        style      = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color      = getCategoryColor(cat)
                                    )
                                }
                                LinearProgressIndicator(
                                    progress   = { (value / totalCat * animProgress).toFloat() },
                                    modifier   = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp)),
                                    color      = getCategoryColor(cat),
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatRow(
    label : String,
    value : String,
    color : Color,
    icon  : ImageVector
) {
    Row(
        modifier          = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Text(
            value,
            fontWeight = FontWeight.ExtraBold,
            color      = color,
            style      = MaterialTheme.typography.titleSmall
        )
    }
}
