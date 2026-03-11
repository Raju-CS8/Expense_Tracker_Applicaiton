package com.example.expensetrackerapplicaiton.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expensetrackerapplicaiton.data.Expense
import com.example.expensetrackerapplicaiton.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseCard(
    expense  : Expense,
    onEdit   : (Expense) -> Unit,
    onDelete : (Expense) -> Unit,
    modifier : Modifier = Modifier
) {
    var showMenu by remember { mutableStateOf(false) }

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete(expense); true
            } else false
        },
        positionalThreshold = { it * 0.4f }
    )

    val isIncome      = expense.type == "Income"
    val amountColor   = if (isIncome) IncomeGreen else ExpenseRed
    val categoryColor = getCategoryColor(expense.category)

    SwipeToDismissBox(
        state                       = dismissState,
        enableDismissFromStartToEnd = false,
        modifier                    = modifier,
        backgroundContent           = {
            val bg by animateColorAsState(
                targetValue   = if (dismissState.dismissDirection == SwipeToDismissBoxValue.EndToStart)
                    ExpenseRed else Color.Transparent,
                animationSpec = tween(250),
                label         = "swipe_bg"
            )
            val scale by animateFloatAsState(
                targetValue   = if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) 1f else 0.6f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label         = "icon_scale"
            )
            Box(
                modifier         = Modifier
                    .fillMaxSize()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(bg),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    Icons.Rounded.Delete, null,
                    tint     = Color.White,
                    modifier = Modifier.padding(end = 24.dp).size(28.dp * scale)
                )
            }
        }
    ) {
        Card(
            modifier  = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            shape     = RoundedCornerShape(16.dp),
            colors    = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier          = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category Emoji Circle
                Box(
                    modifier         = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(categoryColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text     = getCategoryEmoji(expense.category),
                        fontSize = 22.sp
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text       = expense.title,
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines   = 1,
                        overflow   = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = categoryColor.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text       = expense.category,
                                style      = MaterialTheme.typography.labelSmall,
                                color      = categoryColor,
                                fontWeight = FontWeight.Medium,
                                modifier   = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text  = expense.date,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    if (expense.note.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text     = expense.note,
                            style    = MaterialTheme.typography.bodySmall,
                            color    = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text       = "${if (isIncome) "+" else "-"}₹${"%.2f".format(expense.amount)}",
                        color      = amountColor,
                        fontWeight = FontWeight.ExtraBold,
                        style      = MaterialTheme.typography.titleSmall
                    )
                    Box {
                        IconButton(
                            onClick  = { showMenu = true },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                Icons.Rounded.MoreVert, null,
                                tint     = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        DropdownMenu(
                            expanded         = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text        = { Text("Edit") },
                                leadingIcon = { Icon(Icons.Rounded.Edit, null) },
                                onClick     = { showMenu = false; onEdit(expense) }
                            )
                            DropdownMenuItem(
                                text        = { Text("Delete", color = ExpenseRed) },
                                leadingIcon = { Icon(Icons.Rounded.Delete, null, tint = ExpenseRed) },
                                onClick     = { showMenu = false; onDelete(expense) }
                            )
                        }
                    }
                }
            }
        }
    }
}

fun getCategoryColor(category: String): Color = when (category) {
    "Food"          -> CatFood
    "Transport"     -> CatTransport
    "Shopping"      -> CatShopping
    "Entertainment" -> CatEntertainment
    "Health"        -> CatHealth
    "Education"     -> CatEducation
    "Bills"         -> CatBills
    "Salary"        -> CatSalary
    "Freelance"     -> CatSalary
    "Investment"    -> CatEducation
    else            -> CatOther
}

fun getCategoryEmoji(category: String): String = when (category) {
    "Food"          -> "🍔"
    "Transport"     -> "🚗"
    "Shopping"      -> "🛍️"
    "Entertainment" -> "🎬"
    "Health"        -> "💊"
    "Education"     -> "📚"
    "Bills"         -> "💡"
    "Salary"        -> "💼"
    "Freelance"     -> "💻"
    "Investment"    -> "📈"
    else            -> "📦"
}

