package com.example.expensetrackerapplicaiton.ui.screens

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.expensetrackerapplicaiton.data.Expense
import com.example.expensetrackerapplicaiton.data.ExpenseCategory
import com.example.expensetrackerapplicaiton.ui.components.getCategoryEmoji
import com.example.expensetrackerapplicaiton.ui.theme.*
import com.example.expensetrackerapplicaiton.viewmodel.ExpenseViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditExpenseScreen(
    viewModel      : ExpenseViewModel,
    expense        : Expense?,
    onNavigateBack : () -> Unit
) {
    val isEditing = expense != null

    var title           by remember { mutableStateOf(expense?.title    ?: "") }
    var amount          by remember { mutableStateOf(if (expense != null) expense.amount.toString() else "") }
    var category        by remember { mutableStateOf(expense?.category ?: "Food") }
    var type            by remember { mutableStateOf(expense?.type     ?: "Expense") }
    var date            by remember { mutableStateOf(expense?.date     ?: "") }
    var note            by remember { mutableStateOf(expense?.note     ?: "") }
    var titleError      by remember { mutableStateOf(false) }
    var amountError     by remember { mutableStateOf(false) }
    var showDatePicker  by remember { mutableStateOf(false) }
    var showCategoryMenu by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )
    val dateInteraction = remember { MutableInteractionSource() }
    val datePressed     by dateInteraction.collectIsPressedAsState()

    LaunchedEffect(datePressed) {
        if (datePressed) showDatePicker = true
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton    = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        date = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                            .format(Date(it))
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) { DatePicker(state = datePickerState) }
    }

    Column(
        modifier            = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.Rounded.ArrowBackIosNew, "Back")
            }
            Spacer(Modifier.width(4.dp))
            Text(
                text       = if (isEditing) "Edit Entry" else "Add New Entry",
                style      = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }

        // Type Toggle
        Text(
            "Type",
            style      = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf("Income" to IncomeGreen, "Expense" to ExpenseRed).forEach { (t, color) ->
                FilterChip(
                    selected    = type == t,
                    onClick     = { type = t },
                    label       = { Text(t, fontWeight = FontWeight.Bold) },
                    leadingIcon = if (type == t) {
                        { Icon(Icons.Rounded.Check, null, modifier = Modifier.size(16.dp)) }
                    } else null,
                    colors      = FilterChipDefaults.filterChipColors(
                        selectedContainerColor   = color.copy(alpha = 0.15f),
                        selectedLabelColor       = color,
                        selectedLeadingIconColor = color
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Title
        OutlinedTextField(
            value           = title,
            onValueChange   = { title = it; titleError = false },
            label           = { Text("Title *") },
            placeholder     = { Text("e.g., Grocery Shopping") },
            leadingIcon     = {
                Icon(Icons.Rounded.Title, null, tint = MaterialTheme.colorScheme.primary)
            },
            isError         = titleError,
            supportingText  = if (titleError) { { Text("Title is required") } } else null,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            singleLine      = true,
            shape           = RoundedCornerShape(16.dp),
            modifier        = Modifier.fillMaxWidth(),
            colors          = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                focusedLabelColor  = MaterialTheme.colorScheme.primary
            )
        )

        // Amount
        OutlinedTextField(
            value           = amount,
            onValueChange   = { amount = it; amountError = false },
            label           = { Text("Amount *") },
            placeholder     = { Text("0.00") },
            leadingIcon     = {
                Icon(Icons.Rounded.CurrencyRupee, null, tint = MaterialTheme.colorScheme.primary)
            },
            isError         = amountError,
            supportingText  = if (amountError) { { Text("Enter a valid amount") } } else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine      = true,
            shape           = RoundedCornerShape(16.dp),
            modifier        = Modifier.fillMaxWidth(),
            colors          = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                focusedLabelColor  = MaterialTheme.colorScheme.primary
            )
        )

        // Category Dropdown
        ExposedDropdownMenuBox(
            expanded         = showCategoryMenu,
            onExpandedChange = { showCategoryMenu = it }
        ) {
            OutlinedTextField(
                value         = category,
                onValueChange = {},
                readOnly      = true,
                label         = { Text("Category") },
                leadingIcon   = { Text(getCategoryEmoji(category)) },
                trailingIcon  = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = showCategoryMenu)
                },
                shape    = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().menuAnchor(),
                colors   = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    focusedLabelColor  = MaterialTheme.colorScheme.primary
                )
            )
            ExposedDropdownMenu(
                expanded         = showCategoryMenu,
                onDismissRequest = { showCategoryMenu = false }
            ) {
                ExpenseCategory.values().forEach { cat ->
                    DropdownMenuItem(
                        text    = { Text("${cat.icon}  ${cat.label}") },
                        onClick = { category = cat.label; showCategoryMenu = false }
                    )
                }
            }
        }

        // Date
        OutlinedTextField(
            value             = date,
            onValueChange     = {},
            readOnly          = true,
            label             = { Text("Date") },
            placeholder       = { Text("Tap to select date") },
            leadingIcon       = {
                Icon(Icons.Rounded.CalendarMonth, null, tint = MaterialTheme.colorScheme.primary)
            },
            trailingIcon      = {
                if (date.isNotEmpty()) {
                    IconButton(onClick = { date = "" }) {
                        Icon(Icons.Rounded.Clear, null, tint = TextSecondary)
                    }
                }
            },
            interactionSource = dateInteraction,
            shape             = RoundedCornerShape(16.dp),
            modifier          = Modifier.fillMaxWidth(),
            colors            = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                focusedLabelColor  = MaterialTheme.colorScheme.primary
            )
        )

        // Note
        OutlinedTextField(
            value           = note,
            onValueChange   = { note = it },
            label           = { Text("Note (optional)") },
            placeholder     = { Text("Any additional details...") },
            leadingIcon     = {
                Icon(Icons.Rounded.Notes, null, tint = MaterialTheme.colorScheme.primary)
            },
            maxLines        = 3,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            shape           = RoundedCornerShape(16.dp),
            modifier        = Modifier.fillMaxWidth(),
            colors          = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                focusedLabelColor  = MaterialTheme.colorScheme.primary
            )
        )

        Spacer(Modifier.height(8.dp))

        // Save Button
        val btnColor = if (type == "Income") IncomeGreen else ExpenseRed
        Button(
            onClick = {
                if (title.isBlank()) { titleError = true; return@Button }
                val amt = amount.toDoubleOrNull()
                if (amt == null || amt <= 0) { amountError = true; return@Button }
                val entry = Expense(
                    id       = expense?.id ?: 0,
                    title    = title.trim(),
                    amount   = amt,
                    category = category,
                    type     = type,
                    date     = date,
                    note     = note.trim()
                )
                if (isEditing) viewModel.updateExpense(entry)
                else viewModel.insertExpense(entry)
                onNavigateBack()
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape    = RoundedCornerShape(16.dp),
            colors   = ButtonDefaults.buttonColors(containerColor = btnColor)
        ) {
            Icon(
                imageVector        = if (isEditing) Icons.Rounded.Update else Icons.Rounded.Save,
                contentDescription = null,
                modifier           = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text       = if (isEditing) "Update Entry" else "Save Entry",
                style      = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Spacer(Modifier.height(16.dp))
    }
}