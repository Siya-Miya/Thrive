package com.example.thrive2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.thrive2.ui.theme.ThriveTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ============================================================
// THRIVE
// Student-focused finance, goals, planning and reflection app
// Prototype version - functionality first
// ============================================================

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ThriveTheme {
                ThriveApp()
            }
        }
    }
}

// ============================================================
// COLORS
// ============================================================

val ThriveBlue = Color(0xFF2979FF)
val ThriveOrange = Color(0xFFFF8A3D)
val ThriveGreen = Color(0xFF22A06B)
val ThrivePurple = Color(0xFF8E5CF6)

val Background = Color(0xFFF7F8FC)
val DarkText = Color(0xFF20232A)
val GreyText = Color(0xFF737780)
val CardWhite = Color.White
val LightBlue = Color(0xFFEAF2FF)
val LightOrange = Color(0xFFFFF0E7)
val LightGreen = Color(0xFFE8F8F1)
val LightPurple = Color(0xFFF0EAFF)

// ============================================================
// Data models are defined in Models.kt.

// MAIN APP
// ============================================================

@Composable
fun ThriveApp() {

    val context = androidx.compose.ui.platform.LocalContext.current
    val storage = remember {
        ThriveStorage(context)
    }

    var notificationTitle by remember {
        mutableStateOf(
            storage.getNotificationTitle()
        )
    }

    var notificationText by remember {
        mutableStateOf(
            storage.getNotificationText()
        )
    }

    val savedState = remember {
        storage.load()
    }

    var selectedTab by remember {
        mutableStateOf(0)
    }

    // --------------------------------------------------------
// FINANCIAL DATA
// --------------------------------------------------------

    var bankBalance by remember {
        mutableStateOf(
            savedState?.bankBalance ?: 5000.0
        )
    }

    var cashBalance by remember {
        mutableStateOf(
            savedState?.cashBalance ?: 500.0
        )
    }

    var transactions by remember {
        mutableStateOf(
            savedState?.transactions
                ?: listOf(
                    Transaction(
                        1,
                        "Initial Balance",
                        5000.0,
                        "Income",
                        "Starting Balance",
                        "Main Account",
                        today()
                    )
                )
        )
    }

    var financialGoals by remember {
        mutableStateOf(
            savedState?.financialGoals
                ?: emptyList()
        )
    }

// --------------------------------------------------------
// GOALS
// --------------------------------------------------------

    var goals by remember {
        mutableStateOf(
            savedState?.goals
                ?: emptyList()
        )
    }

// --------------------------------------------------------
// PLANNER
// --------------------------------------------------------

    var tasks by remember {
        mutableStateOf(
            savedState?.tasks
                ?: emptyList()
        )
    }

// --------------------------------------------------------
// REFLECTIONS
// --------------------------------------------------------

    var reflections by remember {
        mutableStateOf(
            savedState?.reflections
                ?: emptyList()
        )
    }

    LaunchedEffect(
        bankBalance,
        cashBalance,
        transactions,
        financialGoals,
        goals,
        tasks,
        reflections
    ) {

        storage.save(
            ThriveState(
                bankBalance = bankBalance,
                cashBalance = cashBalance,
                transactions = transactions,
                financialGoals = financialGoals,
                goals = goals,
                tasks = tasks,
                reflections = reflections
            )
        )
    }

    Scaffold(
        containerColor = Background,
        bottomBar = {

            NavigationBar(
                containerColor = Color.White
            ) {

                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = {
                        Text("💰", fontSize = 21.sp)
                    },
                    label = {
                        Text("Money")
                    }
                )

                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = {
                        Text("🎯", fontSize = 21.sp)
                    },
                    label = {
                        Text("Goals")
                    }
                )

                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = {
                        Text("📅", fontSize = 21.sp)
                    },
                    label = {
                        Text("Planner")
                    }
                )

                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = {
                        Text("💜", fontSize = 21.sp)
                    },
                    label = {
                        Text("Reflect")
                    }
                )
            }
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            when (selectedTab) {

                0 -> MoneyScreen(
                    bankBalance = bankBalance,
                    cashBalance = cashBalance,
                    notificationTitle = notificationTitle,
                    notificationText = notificationText,
                    transactions = transactions,
                    financialGoals = financialGoals,
                    goals = goals,
                    tasks = tasks,
                    reflections = reflections,
                    onAddTransaction = { transaction ->

                        transactions =
                            transactions + transaction

                        val updatedBalances = applyTransactionToBalances(
                            bankBalance = bankBalance,
                            cashBalance = cashBalance,
                            transaction = transaction
                        )
                        bankBalance = updatedBalances.first
                        cashBalance = updatedBalances.second
                    },

                    onDeleteTransaction = { transaction ->

                        val correctedBalances = reverseTransactionFromBalances(
                            bankBalance = bankBalance,
                            cashBalance = cashBalance,
                            transaction = transaction
                        )

                        bankBalance = correctedBalances.first
                        cashBalance = correctedBalances.second
                        transactions = transactions.filterNot {
                            it.id == transaction.id
                        }
                    },

                    onUpdateTransaction = { updatedTransaction ->

                        val existingTransaction = transactions.firstOrNull {
                            it.id == updatedTransaction.id
                        }

                        if (existingTransaction != null) {
                            val correctedBalances = replaceTransactionBalances(
                                bankBalance = bankBalance,
                                cashBalance = cashBalance,
                                oldTransaction = existingTransaction,
                                newTransaction = updatedTransaction
                            )

                            bankBalance = correctedBalances.first
                            cashBalance = correctedBalances.second
                            transactions = transactions.map {
                                if (it.id == updatedTransaction.id) {
                                    updatedTransaction
                                } else {
                                    it
                                }
                            }
                        }
                    },

                    onAddFinancialGoal = { goal ->
                        financialGoals =
                            financialGoals + goal
                    },

                    onUpdateFinancialGoal = { updated ->

                        financialGoals =
                            financialGoals.map {

                                if (it.id == updated.id)
                                    updated
                                else
                                    it
                            }
                    }
                )

                1 -> GoalsScreen(
                    goals = goals,

                    onCreateGoal = { goal ->
                        goals = goals + goal
                    },

                    onUpdateGoal = { updated ->
                        goals = goals.map {
                            if (it.id == updated.id) updated else it
                        }
                    },

                    onDeleteGoal = { goalId ->
                        goals = goals.filterNot { it.id == goalId }
                    }
                )

                2 -> PlannerScreen(
                    tasks = tasks,
                    goals = goals,

                    onAddTask = { task ->
                        tasks = tasks + task
                    },

                    onToggleTask = { id ->

                        tasks =
                            tasks.map {

                                if (it.id == id)
                                    it.copy(completed = !it.completed)
                                else
                                    it
                            }
                    },

                    onUpdateTask = { updatedTask ->
                        tasks = tasks.map {
                            if (it.id == updatedTask.id) updatedTask else it
                        }
                    },

                    onDeleteTask = { taskId ->
                        tasks = tasks.filterNot { it.id == taskId }
                    }
                )

                3 -> ReflectScreen(
                    reflections = reflections,

                    onSaveReflection = { reflection ->
                        reflections =
                            listOf(reflection) + reflections
                    }
                )
            }
        }
    }
}

// ============================================================
// MONEY SCREEN
// ============================================================

@Composable
fun MoneyScreen(
    bankBalance: Double,
    cashBalance: Double,
    notificationTitle: String,
    notificationText: String,
    transactions: List<Transaction>,
    financialGoals: List<FinancialGoal>,
    goals: List<Goal>,
    tasks: List<Task>,
    reflections: List<Reflection>,
    onAddTransaction: (Transaction) -> Unit,
    onDeleteTransaction: (Transaction) -> Unit,
    onUpdateTransaction: (Transaction) -> Unit,
    onAddFinancialGoal: (FinancialGoal) -> Unit,
    onUpdateFinancialGoal: (FinancialGoal) -> Unit
) {

    var showTransactionDialog by remember {
        mutableStateOf(false)
    }

    var showGoalDialog by remember {
        mutableStateOf(false)
    }

    var transactionToEdit by remember {
        mutableStateOf<Transaction?>(null)
    }

    var showTransactionHistory by remember {
        mutableStateOf(false)
    }

    val totalBalance =
        bankBalance + cashBalance

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),

        contentPadding = PaddingValues(20.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        // -----------------------------
        // ASSISTANT
        // -----------------------------

        item {

            ThriveAssistantCard(
                bankBalance = bankBalance,
                cashBalance = cashBalance,
                transactions = transactions,
                financialGoals = financialGoals,
                goals = goals,
                tasks = tasks,
                reflections = reflections
            )
        }

        // -----------------------------
        // MONEY HEADER
        // -----------------------------

        item {

            Column {

                Text(
                    text = "Money",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = ThriveBlue
                )

                Text(
                    text = "Understand where your money goes.",
                    color = GreyText
                )
            }
        }

        // -----------------------------
        // BALANCE CARD
        // -----------------------------

        item {

            Card(
                shape = RoundedCornerShape(24.dp),

                colors = CardDefaults.cardColors(
                    containerColor = ThriveBlue
                ),

                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(24.dp)
                ) {

                    Text(
                        "Available Balance",
                        color = Color.White.copy(
                            alpha = 0.8f
                        )
                    )

                    Text(
                        "R ${"%.2f".format(totalBalance)}",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(
                        Modifier.height(16.dp)
                    )

                    Row(
                        modifier =
                            Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.SpaceBetween
                    ) {

                        Column {

                            Text(
                                "Bank",
                                color =
                                    Color.White.copy(
                                        alpha = 0.75f
                                    )
                            )

                            Text(
                                "R ${"%.2f".format(bankBalance)}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column {

                            Text(
                                "Cash",
                                color =
                                    Color.White.copy(
                                        alpha = 0.75f
                                    )
                            )

                            Text(
                                "R ${"%.2f".format(cashBalance)}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // -----------------------------
        // INCOME / EXPENSE
        // -----------------------------

        item {

            Row(
                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                MoneyActionButton(
                    text = "Income",
                    color = ThriveGreen,
                    modifier =
                        Modifier.weight(1f)
                ) {

                    showTransactionDialog = true
                }

                MoneyActionButton(
                    text = "Expense",
                    color = ThriveOrange,
                    modifier =
                        Modifier.weight(1f)
                ) {

                    showTransactionDialog = true
                }
            }
        }

        // -----------------------------
        // FINANCIAL GOALS
        // -----------------------------

        item {

            SectionTitle(
                title = "Financial Goals",
                action = "+ Add"
            ) {

                showGoalDialog = true
            }
        }

        if (financialGoals.isEmpty()) {

            item {

                EmptyCard(
                    "Create a financial goal such as saving for a laptop, emergency fund or trip."
                )
            }

        } else {

            items(financialGoals) { goal ->

                FinancialGoalCard(
                    goal = goal,
                    onUpdate = onUpdateFinancialGoal
                )
            }
        }

        // -----------------------------
        // RECENT ACTIVITY
        // -----------------------------

        item {

            SectionTitle(
                title = "Recent Activity",
                action = "View all",
                onAction = {
                    showTransactionHistory = true
                }
            )
        }

        if (transactions.isEmpty()) {

            item {

                EmptyCard(
                    "No transactions recorded yet."
                )
            }

        } else {

            items(
                transactions
                    .takeLast(10)
                    .reversed()
            ) { transaction ->

                TransactionCard(
                    transaction = transaction,
                    onEdit = {
                        transactionToEdit = transaction
                    },
                    onDelete = {
                        onDeleteTransaction(transaction)
                    }
                )
            }
        }
    }

    // -----------------------------
    // TRANSACTION DIALOG
    // -----------------------------

    if (showTransactionDialog) {

        AddTransactionDialog(

            onDismiss = {

                showTransactionDialog = false
            },

            onAdd = { transaction ->

                onAddTransaction(transaction)

                showTransactionDialog = false
            }
        )
    }

    // -----------------------------
    // FULL TRANSACTION HISTORY
    // -----------------------------

    if (showTransactionHistory) {
        TransactionHistoryDialog(
            transactions = transactions,
            onDismiss = {
                showTransactionHistory = false
            },
            onEdit = { transaction ->
                transactionToEdit = transaction
                showTransactionHistory = false
            },
            onDelete = onDeleteTransaction
        )
    }

    // -----------------------------
    // EDIT TRANSACTION DIALOG
    // -----------------------------

    val editingTransaction = transactionToEdit

    if (editingTransaction != null) {
        AddTransactionDialog(
            existingTransaction = editingTransaction,
            onDismiss = {
                transactionToEdit = null
            },
            onAdd = { updatedTransaction ->
                onUpdateTransaction(updatedTransaction)
                transactionToEdit = null
            }
        )
    }

    // -----------------------------
    // FINANCIAL GOAL DIALOG
    // -----------------------------

    if (showGoalDialog) {

        AddFinancialGoalDialog(

            onDismiss = {

                showGoalDialog = false
            },

            onAdd = { goal ->

                onAddFinancialGoal(goal)

                showGoalDialog = false
            }
        )
    }
}


// ============================================================
// TRANSACTION HISTORY
// ============================================================

@Composable
fun TransactionHistoryDialog(
    transactions: List<Transaction>,
    onDismiss: () -> Unit,
    onEdit: (Transaction) -> Unit,
    onDelete: (Transaction) -> Unit
) {
    var searchQuery by remember {
        mutableStateOf("")
    }

    var selectedFilter by remember {
        mutableStateOf("All")
    }

    val filters = listOf("All", "Income", "Expenses", "Transfers")

    val filteredTransactions = transactions
        .asReversed()
        .filter { transaction ->
            val matchesFilter = when (selectedFilter) {
                "Income" -> transaction.type == "Income" && !transaction.isTransfer
                "Expenses" -> transaction.type == "Expense" && !transaction.isTransfer
                "Transfers" -> transaction.isTransfer
                else -> true
            }

            val query = searchQuery.trim()
            val matchesSearch = query.isBlank() ||
                transaction.description.contains(query, ignoreCase = true) ||
                transaction.category.contains(query, ignoreCase = true) ||
                transaction.date.contains(query, ignoreCase = true) ||
                transaction.account.contains(query, ignoreCase = true)

            matchesFilter && matchesSearch
        }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .fillMaxHeight(0.9f),
            shape = RoundedCornerShape(24.dp),
            color = CardWhite,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            "Transaction history",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText
                        )
                        Text(
                            "${filteredTransactions.size} transaction(s)",
                            color = GreyText,
                            fontSize = 13.sp
                        )
                    }

                    TextButton(onClick = onDismiss) {
                        Text("Close")
                    }
                }

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Search description, category or date") }
                )

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filters.forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter) }
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                if (filteredTransactions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (transactions.isEmpty()) {
                                "No transactions have been recorded yet."
                            } else {
                                "No transactions match your search."
                            },
                            color = GreyText,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = filteredTransactions,
                            key = { it.id }
                        ) { transaction ->
                            TransactionCard(
                                transaction = transaction,
                                onEdit = { onEdit(transaction) },
                                onDelete = { onDelete(transaction) }
                            )
                        }
                    }
                }
            }
        }
    }
}


// ============================================================
// ADD TRANSACTION
// ============================================================

@Composable
fun AddTransactionDialog(
    existingTransaction: Transaction? = null,
    onDismiss: () -> Unit,
    onAdd: (Transaction) -> Unit
) {

    var description by remember(existingTransaction?.id) {
        mutableStateOf(existingTransaction?.description ?: "")
    }

    var amount by remember(existingTransaction?.id) {
        mutableStateOf(existingTransaction?.amount?.toString() ?: "")
    }

    var type by remember(existingTransaction?.id) {
        mutableStateOf(existingTransaction?.type ?: "Expense")
    }

    var category by remember(existingTransaction?.id) {
        mutableStateOf(existingTransaction?.category ?: "Food")
    }

    var isCash by remember(existingTransaction?.id) {
        mutableStateOf(existingTransaction?.isCash ?: false)
    }

    val categories =
        listOf(
            "Food",
            "Snacks",
            "Transport",
            "Entertainment",
            "Clothing",
            "Education",
            "Bills",
            "Personal",
            "Health",
            "Subscriptions",
            "Other",
            "Micro-spending",
            "Transfer"
        )

    AlertDialog(

        onDismissRequest = onDismiss,

        title = {
            Text(if (existingTransaction == null) "Add Transaction" else "Edit Transaction")
        },

        text = {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                OutlinedTextField(
                    value = description,

                    onValueChange = {
                        description = it
                    },

                    label = {
                        Text("Description")
                    }
                )

                OutlinedTextField(
                    value = amount,

                    onValueChange = {
                        amount = it
                    },

                    label = {
                        Text("Amount")
                    }
                )

                Row {

                    FilterChip(
                        selected =
                            type == "Expense",

                        onClick = {
                            type = "Expense"
                        },

                        label = {
                            Text("Expense")
                        }
                    )

                    Spacer(
                        Modifier.width(8.dp)
                    )

                    FilterChip(
                        selected =
                            type == "Income",

                        onClick = {
                            type = "Income"
                        },

                        label = {
                            Text("Income")
                        }
                    )
                }

                Text(
                    "Category",
                    fontWeight =
                        FontWeight.Bold
                )

                Row(
                    modifier =
                        Modifier.horizontalScroll(
                            rememberScrollState()
                        ),

                    horizontalArrangement =
                        Arrangement.spacedBy(6.dp)
                ) {

                    categories.forEach { categoryItem ->

                        FilterChip(

                            selected =
                                category == categoryItem,

                            onClick = {
                                category =
                                    categoryItem
                            },

                            label = {
                                Text(categoryItem)
                            }
                        )
                    }
                }

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Checkbox(
                        checked = isCash,

                        onCheckedChange = {
                            isCash = it
                        }
                    )

                    Text(
                        "Cash transaction"
                    )
                }
            }
        },

        confirmButton = {

            Button(

                onClick = {

                    val value =
                        amount.toDoubleOrNull()

                    if (
                        description.isNotBlank() &&
                        value != null &&
                        value > 0
                    ) {

                        val finalCategory =
                            if (
                                existingTransaction == null &&
                                value <= 70 &&
                                type == "Expense"
                            ) {
                                "Micro-spending"
                            } else {
                                category
                            }

                        onAdd(

                            Transaction(

                                id =
                                    existingTransaction?.id
                                        ?: System.currentTimeMillis().toInt(),

                                description =
                                    description.trim(),

                                amount =
                                    value,

                                type =
                                    type,

                                category =
                                    finalCategory,

                                account =
                                    if (isCash)
                                        "Cash"
                                    else
                                        "Main Account",

                                date =
                                    existingTransaction?.date ?: today(),

                                isCash =
                                    isCash,

                                isTransfer =
                                    finalCategory == "Transfer",

                                isCategorized =
                                    existingTransaction?.isCategorized ?: true
                            )
                        )
                    }
                }

            ) {

                Text(if (existingTransaction == null) "Add" else "Save Changes")
            }
        },

        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {

                Text("Cancel")
            }
        }
    )
}


@Composable
fun AddFinancialGoalDialog(
    onDismiss: () -> Unit,
    onAdd: (FinancialGoal) -> Unit
) {

    var title by remember {
        mutableStateOf("")
    }

    var target by remember {
        mutableStateOf("")
    }

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text("Financial Goal")
        },

        text = {

            Column {

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                    },
                    label = {
                        Text("What are you saving for?")
                    }
                )

                Spacer(
                    Modifier.height(10.dp)
                )

                OutlinedTextField(
                    value = target,
                    onValueChange = {
                        target = it
                    },
                    label = {
                        Text("Target amount")
                    }
                )
            }
        },

        confirmButton = {

            Button(
                onClick = {

                    val amount =
                        target.toDoubleOrNull()

                    if (
                        title.isNotBlank() &&
                        amount != null
                    ) {

                        onAdd(
                            FinancialGoal(
                                id =
                                    System.currentTimeMillis()
                                        .toInt(),

                                title = title,

                                target = amount,

                                current = 0.0
                            )
                        )
                    }
                }
            ) {

                Text("Create")
            }
        },

        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {

                Text("Cancel")
            }
        }
    )
}

// ============================================================
// GOALS SCREEN
// ============================================================

@Composable
fun GoalsScreen(
    goals: List<Goal>,
    onCreateGoal: (Goal) -> Unit,
    onUpdateGoal: (Goal) -> Unit,
    onDeleteGoal: (Int) -> Unit
) {

    var showCreate by remember { mutableStateOf(false) }
    var goalToEdit by remember { mutableStateOf<Goal?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),

        contentPadding =
            PaddingValues(20.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        item {

            Text(
                "Goals",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = ThriveOrange
            )

            Text(
                "Decide where you want to go.",
                color = GreyText
            )
        }

        item {

            Button(
                onClick = {
                    showCreate = true
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),

                colors =
                    ButtonDefaults.buttonColors(
                        containerColor =
                            ThriveOrange
                    ),

                shape =
                    RoundedCornerShape(16.dp)
            ) {

                Text(
                    "+ Create Goal",
                    fontWeight =
                        FontWeight.Bold
                )
            }
        }

        if (goals.isEmpty()) {

            item {

                EmptyCard(
                    "Your goals will appear here. Choose a suggested goal or create your own."
                )
            }

        } else {

            items(goals) { goal ->

                GoalCard(
                    goal = goal,
                    onUpdate = onUpdateGoal,
                    onEdit = { goalToEdit = goal },
                    onDelete = { onDeleteGoal(goal.id) }
                )
            }
        }
    }

    if (showCreate) {
        CreateGoalDialog(
            onDismiss = { showCreate = false },
            onCreate = { goal ->
                onCreateGoal(goal)
                showCreate = false
            }
        )
    }

    goalToEdit?.let { goal ->
        CreateGoalDialog(
            existingGoal = goal,
            onDismiss = { goalToEdit = null },
            onCreate = { updated ->
                onUpdateGoal(updated)
                goalToEdit = null
            }
        )
    }
}

// ============================================================
// CREATE GOAL
// ============================================================

@Composable
fun CreateGoalDialog(
    existingGoal: Goal? = null,
    onDismiss: () -> Unit,
    onCreate: (Goal) -> Unit
) {

    var step by remember(existingGoal?.id) {
        mutableStateOf(if (existingGoal == null) 0 else 1)
    }

    var category by remember(existingGoal?.id) {
        mutableStateOf(existingGoal?.category ?: "")
    }

    var title by remember(existingGoal?.id) {
        mutableStateOf(existingGoal?.title ?: "")
    }

    var description by remember(existingGoal?.id) {
        mutableStateOf(existingGoal?.description ?: "")
    }

    var trackingType by remember(existingGoal?.id) {
        mutableStateOf(existingGoal?.trackingType ?: "")
    }

    var target by remember(existingGoal?.id) {
        mutableStateOf(
            existingGoal?.target?.takeIf { it > 0 }?.toString() ?: ""
        )
    }

    var milestonesText by remember(existingGoal?.id) {
        mutableStateOf(existingGoal?.milestones?.joinToString(", ") ?: "")
    }

    val suggestedTitles =
        when (category) {

            "Academic" ->
                listOf(
                    "Pass a module",
                    "Improve my marks",
                    "Prepare for an exam",
                    "Complete a project",
                    "Learn a skill"
                )

            "Financial" ->
                listOf(
                    "Save money",
                    "Build emergency savings",
                    "Reduce spending",
                    "Buy something important"
                )

            "Fitness" ->
                listOf(
                    "Exercise regularly",
                    "Lose weight",
                    "Gain fitness",
                    "Run a specific distance"
                )

            "Career" ->
                listOf(
                    "Build a portfolio",
                    "Learn a career skill",
                    "Find an internship",
                    "Complete a certification"
                )

            "Personal" ->
                listOf(
                    "Build a habit",
                    "Improve relationships",
                    "Read more",
                    "Personal development"
                )

            else ->
                emptyList()
        }

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {

            Text(
                if (existingGoal != null) "Edit Goal" else when (step) {
                    0 -> "What do you want to achieve?"
                    1 -> "Choose a goal"
                    else -> "How should we track it?"
                }
            )
        },

        text = {

            when (step) {

                0 -> {

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        listOf(
                            "Academic",
                            "Financial",
                            "Fitness",
                            "Career",
                            "Personal",
                            "Custom"
                        ).forEach { item ->

                            Button(
                                onClick = {

                                    category = item
                                    step = 1

                                    if (item == "Custom") {
                                        title = ""
                                    }
                                },

                                modifier =
                                    Modifier.fillMaxWidth(),

                                colors =
                                    ButtonDefaults.buttonColors(
                                        containerColor =
                                            when (item) {

                                                "Academic" ->
                                                    ThriveBlue

                                                "Financial" ->
                                                    ThriveGreen

                                                "Fitness" ->
                                                    Color(0xFF26A69A)

                                                "Career" ->
                                                    ThriveOrange

                                                "Personal" ->
                                                    ThrivePurple

                                                else ->
                                                    DarkText
                                            }
                                    )
                            ) {

                                Text(item)
                            }
                        }
                    }
                }

                1 -> {

                    Column {

                        suggestedTitles.forEach {

                            Text(
                                text = it,
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable {

                                            title = it
                                        }
                                        .padding(12.dp),

                                fontWeight =
                                    if (title == it)
                                        FontWeight.Bold
                                    else
                                        FontWeight.Normal
                            )
                        }

                        OutlinedTextField(
                            value = title,
                            onValueChange = {
                                title = it
                            },

                            label = {
                                Text(
                                    if (
                                        category ==
                                        "Custom"
                                    )
                                        "Goal title"
                                    else
                                        "Or enter your own"
                                )
                            }
                        )

                        Spacer(
                            Modifier.height(8.dp)
                        )

                        OutlinedTextField(
                            value = description,
                            onValueChange = {
                                description = it
                            },
                            label = {
                                Text("Description")
                            }
                        )
                    }
                }

                2 -> {

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        listOf(
                            "Measurable",
                            "Milestones",
                            "Open-ended"
                        ).forEach {

                            FilterChip(
                                selected =
                                    trackingType == it,

                                onClick = {
                                    trackingType = it
                                },

                                label = {
                                    Text(it)
                                }
                            )
                        }

                        if (
                            trackingType ==
                            "Measurable"
                        ) {

                            OutlinedTextField(
                                value = target,
                                onValueChange = {
                                    target = it
                                },
                                label = {
                                    Text("Target value")
                                }
                            )
                        }

                        if (
                            trackingType ==
                            "Milestones"
                        ) {

                            OutlinedTextField(
                                value =
                                    milestonesText,

                                onValueChange = {
                                    milestonesText =
                                        it
                                },

                                label = {
                                    Text(
                                        "Milestones separated by commas"
                                    )
                                }
                            )
                        }
                    }
                }
            }
        },

        confirmButton = {

            if (step < 2) {

                Button(
                    onClick = {

                        if (step == 1 &&
                            title.isBlank()
                        ) {
                            return@Button
                        }

                        step++
                    }
                ) {

                    Text("Next")
                }

            } else {

                Button(
                    onClick = {

                        val milestones =
                            milestonesText
                                .split(",")
                                .map {
                                    it.trim()
                                }
                                .filter {
                                    it.isNotBlank()
                                }

                        val parsedTarget = target.toDoubleOrNull()
                        if (trackingType.isBlank()) return@Button
                        if (trackingType == "Measurable" &&
                            (parsedTarget == null || parsedTarget <= 0.0)
                        ) return@Button
                        if (trackingType == "Milestones" && milestones.isEmpty()) {
                            return@Button
                        }

                        val completedByMilestone = milestones.map { milestone ->
                            val oldIndex = existingGoal?.milestones?.indexOf(milestone) ?: -1
                            oldIndex >= 0 &&
                                existingGoal?.completedMilestones?.getOrNull(oldIndex) == true
                        }

                        onCreate(
                            Goal(
                                id = existingGoal?.id
                                    ?: System.currentTimeMillis().toInt(),
                                title = title.trim(),
                                description = description.trim(),
                                category = category,
                                trackingType = trackingType,
                                target = if (trackingType == "Measurable") parsedTarget ?: 0.0 else 0.0,
                                current = existingGoal?.current ?: 0.0,
                                milestones = milestones,
                                completedMilestones = completedByMilestone,
                                status = existingGoal?.status ?: "In Progress"
                            )
                        )
                    }
                ) {

                    Text(if (existingGoal == null) "Create Goal" else "Save Changes")
                }
            }
        },

        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {

                Text("Cancel")
            }
        }
    )
}

// ============================================================
// GOAL CARD
// ============================================================



// ============================================================
// PLANNER
// ============================================================

@Composable
fun PlannerScreen(
    tasks: List<Task>,
    goals: List<Goal>,
    onAddTask: (Task) -> Unit,
    onToggleTask: (Int) -> Unit,
    onUpdateTask: (Task) -> Unit,
    onDeleteTask: (Int) -> Unit
) {

    var showDialog by remember {
        mutableStateOf(false)
    }

    var taskToEdit by remember {
        mutableStateOf<Task?>(null)
    }

    var selectedFilter by remember {
        mutableStateOf("All")
    }

    val visibleTasks = when (selectedFilter) {
        "Active" -> tasks.filterNot { it.completed }
        "Completed" -> tasks.filter { it.completed }
        else -> tasks
    }

    val completed =
        tasks.count { it.completed }

    LazyColumn(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Background),

        contentPadding =
            PaddingValues(20.dp),

        verticalArrangement =
            Arrangement.spacedBy(14.dp)
    ) {

        item {

            Text(
                "Planner",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = ThriveGreen
            )

            Text(
                "Turn your goals into action.",
                color = GreyText
            )
        }

        item {

            Card(
                modifier =
                    Modifier.fillMaxWidth(),

                colors =
                    CardDefaults.cardColors(
                        containerColor =
                            LightGreen
                    ),

                shape =
                    RoundedCornerShape(20.dp)
            ) {

                Column(
                    modifier =
                        Modifier.padding(18.dp)
                ) {

                    Text(
                        "Today's Progress",
                        fontWeight =
                            FontWeight.Bold
                    )

                    Text(
                        "$completed / ${tasks.size} tasks completed",
                        fontSize = 22.sp,
                        fontWeight =
                            FontWeight.Bold,
                        color = ThriveGreen
                    )
                }
            }
        }

        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Active", "Completed").forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) }
                    )
                }
            }
        }

        item {

            Button(
                onClick = {
                    taskToEdit = null
                    showDialog = true
                },

                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(54.dp),

                colors =
                    ButtonDefaults.buttonColors(
                        containerColor =
                            ThriveGreen
                    ),

                shape =
                    RoundedCornerShape(16.dp)
            ) {

                Text("+ Add Task")
            }
        }

        if (visibleTasks.isEmpty()) {

            item {
                EmptyCard(
                    when {
                        tasks.isEmpty() -> "Add tasks that move your goals forward."
                        selectedFilter == "Active" -> "You're all caught up. No active tasks."
                        else -> "No completed tasks yet."
                    }
                )
            }

        } else {

            items(
                items = visibleTasks,
                key = { it.id }
            ) { task ->

                TaskCard(
                    task = task,
                    onToggle = {
                        onToggleTask(task.id)
                    },
                    onEdit = {
                        taskToEdit = task
                        showDialog = true
                    },
                    onDelete = {
                        onDeleteTask(task.id)
                    }
                )
            }
        }
    }

    if (showDialog) {

        AddTaskDialog(
            goals = goals,
            existingTask = taskToEdit,
            onDismiss = {
                showDialog = false
                taskToEdit = null
            },
            onAdd = { task ->
                if (taskToEdit == null) {
                    onAddTask(task)
                } else {
                    onUpdateTask(task)
                }
                showDialog = false
                taskToEdit = null
            }
        )
    }
}

// ============================================================
// TASK CARD
// ============================================================



// ============================================================
// ADD TASK
// ============================================================

@Composable
fun AddTaskDialog(
    goals: List<Goal>,
    existingTask: Task? = null,
    onDismiss: () -> Unit,
    onAdd: (Task) -> Unit
) {

    var title by remember(existingTask?.id) {
        mutableStateOf(existingTask?.title ?: "")
    }

    var description by remember(existingTask?.id) {
        mutableStateOf(existingTask?.description ?: "")
    }

    var date by remember(existingTask?.id) {
        mutableStateOf(existingTask?.date ?: today())
    }

    var time by remember(existingTask?.id) {
        mutableStateOf(existingTask?.time ?: "18:00")
    }

    var priority by remember(existingTask?.id) {
        mutableStateOf(existingTask?.priority ?: "Medium")
    }

    var relatedGoal by remember(existingTask?.id) {
        mutableStateOf(existingTask?.relatedGoal ?: "")
    }

    AlertDialog(

        onDismissRequest = onDismiss,

        title = {
            Text(if (existingTask == null) "Add Task" else "Edit Task")
        },

        text = {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                    },
                    label = {
                        Text("Task")
                    }
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it
                    },
                    label = {
                        Text("Description")
                    }
                )

                OutlinedTextField(
                    value = date,
                    onValueChange = {
                        date = it
                    },
                    label = {
                        Text("Date")
                    }
                )

                OutlinedTextField(
                    value = time,
                    onValueChange = {
                        time = it
                    },
                    label = {
                        Text("Time")
                    }
                )

                Text("Priority")

                Row {

                    listOf(
                        "Low",
                        "Medium",
                        "High"
                    ).forEach {

                        FilterChip(
                            selected =
                                priority == it,

                            onClick = {
                                priority = it
                            },

                            label = {
                                Text(it)
                            }
                        )

                        Spacer(
                            Modifier.width(4.dp)
                        )
                    }
                }

                Text("Related Goal")

                Row(
                    modifier =
                        Modifier.horizontalScroll(
                            rememberScrollState()
                        )
                ) {

                    goals.forEach { goal ->

                        FilterChip(
                            selected =
                                relatedGoal ==
                                        goal.title,

                            onClick = {
                                relatedGoal =
                                    goal.title
                            },

                            label = {
                                Text(goal.title)
                            }
                        )

                        Spacer(
                            Modifier.width(5.dp)
                        )
                    }
                }
            }
        },

        confirmButton = {

            Button(
                onClick = {

                    if (title.isNotBlank()) {

                        onAdd(

                            Task(
                                id =
                                    existingTask?.id
                                        ?: System.currentTimeMillis().toInt(),

                                title = title,

                                description =
                                    description,

                                date = date,

                                time = time,

                                priority =
                                    priority,

                                relatedGoal =
                                    relatedGoal
                            )
                        )
                    }
                }
            ) {

                Text(if (existingTask == null) "Add Task" else "Save Changes")
            }
        },

        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {

                Text("Cancel")
            }
        }
    )
}

// ============================================================
// REFLECT
// ============================================================

@Composable
fun ReflectScreen(
    reflections: List<Reflection>,
    onSaveReflection: (Reflection) -> Unit
) {

    var mood by remember {
        mutableStateOf("🙂")
    }

    var text by remember {
        mutableStateOf("")
    }

    LazyColumn(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Background),

        contentPadding =
            PaddingValues(20.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        item {

            Text(
                "Reflect",
                fontSize = 30.sp,
                fontWeight =
                    FontWeight.Bold,
                color = ThrivePurple
            )

            Text(
                "Slow down. Check in with yourself.",
                color = GreyText
            )
        }

        item {

            Card(
                modifier =
                    Modifier.fillMaxWidth(),

                colors =
                    CardDefaults.cardColors(
                        containerColor =
                            LightPurple
                    ),

                shape =
                    RoundedCornerShape(22.dp)
            ) {

                Column(
                    modifier =
                        Modifier.padding(20.dp)
                ) {

                    Text(
                        "How are you feeling?",
                        fontWeight =
                            FontWeight.Bold,
                        fontSize = 18.sp
                    )

                    Spacer(
                        Modifier.height(12.dp)
                    )

                    Row(
                        modifier =
                            Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.SpaceEvenly
                    ) {

                        listOf(
                            "😄",
                            "🙂",
                            "😐",
                            "😔",
                            "😡",
                            "😴"
                        ).forEach {

                            Text(
                                text = it,
                                fontSize = 30.sp,

                                modifier =
                                    Modifier
                                        .clickable {
                                            mood = it
                                        }
                                        .padding(6.dp)
                            )
                        }
                    }
                }
            }
        }

        item {

            OutlinedTextField(
                value = text,
                onValueChange = {
                    text = it
                },

                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(180.dp),

                label = {
                    Text(
                        "What's on your mind?"
                    )
                }
            )
        }

        item {

            Button(
                onClick = {

                    if (text.isNotBlank()) {

                        onSaveReflection(

                            Reflection(
                                id =
                                    System.currentTimeMillis()
                                        .toInt(),

                                date = today(),

                                mood = mood,

                                text = text
                            )
                        )

                        text = ""
                    }
                },

                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(54.dp),

                colors =
                    ButtonDefaults.buttonColors(
                        containerColor =
                            ThrivePurple
                    ),

                shape =
                    RoundedCornerShape(16.dp)
            ) {

                Text(
                    "Save Reflection",
                    fontWeight =
                        FontWeight.Bold
                )
            }
        }

        item {

            Text(
                "Previous Reflections",
                fontWeight =
                    FontWeight.Bold,
                fontSize = 20.sp
            )
        }

        if (reflections.isEmpty()) {

            item {

                EmptyCard(
                    "Your reflections will appear here."
                )
            }

        } else {

            items(reflections) { reflection ->

                ReflectionCard(reflection)
            }
        }
    }
}

// ============================================================
// REFLECTION CARD
// ============================================================



// ============================================================
// GENERIC COMPONENTS
// ============================================================





// ============================================================
// DATE
// ============================================================

fun today(): String {

    return SimpleDateFormat(
        "dd MMM yyyy",
        Locale.getDefault()
    ).format(Date())
}
@Composable
fun ThriveAssistantCard(
    bankBalance: Double,
    cashBalance: Double,
    transactions: List<Transaction>,
    financialGoals: List<FinancialGoal>,
    goals: List<Goal>,
    tasks: List<Task>,
    reflections: List<Reflection>
) {

    var insightType by remember {
        mutableStateOf(0)
    }

    val totalBalance =
        bankBalance + cashBalance

    val expenses =
        transactions
            .filter { it.type == "Expense" }

    val totalSpent =
        expenses.sumOf { it.amount }

    val incompleteTasks =
        tasks.count { !it.completed }

    val completedTasks =
        tasks.count { it.completed }

    val completedGoals =
        goals.count {
            it.status == "Completed"
        }

    val activeGoals =
        goals.count {
            it.status != "Completed"
        }

    val insight = when (insightType) {

        0 -> {

            if (transactions.isEmpty()) {

                "You haven't recorded any transactions yet. Adding your spending will help me understand your money."

            } else {

                "You currently have R ${
                    "%.2f".format(totalBalance)
                } available and have recorded ${
                    transactions.size
                } transaction(s)."
            }
        }

        1 -> {

            when {

                goals.isEmpty() ->
                    "You don't have any goals yet. Creating one gives you something specific to work toward."

                completedGoals > 0 ->
                    "You've completed $completedGoals goal(s). You also have $activeGoals active goal(s) to keep working on."

                else ->
                    "You currently have ${goals.size} active goal(s). Keep making small steps toward them."
            }
        }

        2 -> {

            when {

                tasks.isEmpty() ->
                    "Your planner is empty. Add a task that moves one of your goals forward."

                incompleteTasks == 0 ->
                    "Nice work. You've completed all $completedTasks planner task(s)."

                else ->
                    "You have $incompleteTasks unfinished task(s). Pick one and get it done before worrying about everything else."
            }
        }

        else -> {

            when {

                reflections.isEmpty() ->
                    "You haven't written a reflection yet. A quick check-in can help you understand how your week is going."

                else ->
                    "You've recorded ${reflections.size} reflection(s). Taking time to look back can help you notice patterns in how you're doing."
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),

        shape =
            RoundedCornerShape(20.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    LightPurple
            )
    ) {

        Column(
            modifier =
                Modifier.padding(20.dp)
        ) {

            Text(
                text = "🤖 Thrive Assistant",

                fontSize = 20.sp,

                fontWeight =
                    FontWeight.Bold,

                color = ThrivePurple
            )

            Spacer(
                Modifier.height(10.dp)
            )

            Text(
                text = insight,

                color = DarkText,

                fontSize = 16.sp
            )

            Spacer(
                Modifier.height(16.dp)
            )

            Row(
                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                Button(
                    onClick = {

                        insightType =
                            (insightType + 1) % 4
                    },

                    modifier =
                        Modifier.weight(1f)
                ) {

                    Text("Next insight")
                }
            }

            Spacer(
                Modifier.height(8.dp)
            )

            Text(
                text =
                    "Spending recorded: R ${
                        "%.2f".format(totalSpent)
                    }",

                color = GreyText,

                fontSize = 12.sp
            )
        }
    }
}

fun openNotificationSettings(
    context: android.content.Context
) {

    val intent =
        android.content.Intent(
            "android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"
        )

    context.startActivity(intent)
}