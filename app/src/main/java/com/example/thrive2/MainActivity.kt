package com.example.thrive2

import android.os.Bundle
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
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
import com.example.thrive2.ui.theme.ThriveTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Calendar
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
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    val requestNotificationPermission = {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    LaunchedEffect(Unit) {
        TaskReminderScheduler.restoreAll(context)
        TaskReminderReceiver.createNotificationChannel(context)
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

    var reminderTaskIds by remember {
        mutableStateOf(storage.getReminderTaskIds())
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

                        goals =
                            goals.map {

                                if (it.id == updated.id)
                                    updated
                                else
                                    it
                            }
                    }
                )

                2 -> PlannerScreen(
                    tasks = tasks,
                    goals = goals,
                    reminderTaskIds = reminderTaskIds,
                    onAddTask = { task ->
                        tasks = tasks + task
                    },
                    onToggleTask = { id ->
                        val current = tasks.firstOrNull { it.id == id }
                        if (current != null) {
                            val updated = current.copy(completed = !current.completed)
                            tasks = tasks.map { if (it.id == id) updated else it }
                            if (updated.completed) {
                                TaskReminderScheduler.cancel(context, id)
                            } else if (id in reminderTaskIds) {
                                TaskReminderScheduler.schedule(context, updated)
                            }
                        }
                    },
                    onUpdateTask = { updated ->
                        tasks = tasks.map { if (it.id == updated.id) updated else it }
                        if (updated.id in reminderTaskIds) {
                            TaskReminderScheduler.schedule(context, updated)
                        }
                    },
                    onDeleteTask = { id ->
                        tasks = tasks.filterNot { it.id == id }
                        TaskReminderScheduler.cancel(context, id)
                        reminderTaskIds = reminderTaskIds - id
                        storage.saveReminderTaskIds(reminderTaskIds)
                    },
                    onReminderChanged = { task, enabled ->
                        reminderTaskIds = if (enabled) {
                            reminderTaskIds + task.id
                        } else {
                            reminderTaskIds - task.id
                        }
                        storage.saveReminderTaskIds(reminderTaskIds)
                        if (enabled) {
                            requestNotificationPermission()
                            TaskReminderScheduler.schedule(context, task)
                        } else {
                            TaskReminderScheduler.cancel(context, task.id)
                        }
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
    onAddFinancialGoal: (FinancialGoal) -> Unit,
    onUpdateFinancialGoal: (FinancialGoal) -> Unit
) {

    var showTransactionDialog by remember {
        mutableStateOf(false)
    }

    var showGoalDialog by remember {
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
                title = "Recent Activity"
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
                    transaction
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
// ADD TRANSACTION
// ============================================================

@Composable
fun AddTransactionDialog(
    onDismiss: () -> Unit,
    onAdd: (Transaction) -> Unit
) {

    var description by remember {
        mutableStateOf("")
    }

    var amount by remember {
        mutableStateOf("")
    }

    var type by remember {
        mutableStateOf("Expense")
    }

    var category by remember {
        mutableStateOf("Food")
    }

    var isCash by remember {
        mutableStateOf(false)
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
            Text("Add Transaction")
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
                                    System.currentTimeMillis()
                                        .toInt(),

                                description =
                                    description,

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
                                    today(),

                                isCash =
                                    isCash,

                                isTransfer =
                                    finalCategory ==
                                            "Transfer"
                            )
                        )
                    }
                }

            ) {

                Text("Add")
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
// TRANSACTION CARD
// ============================================================



// ============================================================
// FINANCIAL GOAL CARD
// ============================================================



// ============================================================
// ADD FINANCIAL GOAL
// ============================================================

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
    onUpdateGoal: (Goal) -> Unit
) {

    var showCreate by remember {
        mutableStateOf(false)
    }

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
                    onUpdate = onUpdateGoal
                )
            }
        }
    }

    if (showCreate) {

        CreateGoalDialog(

            onDismiss = {
                showCreate = false
            },

            onCreate = { goal ->

                onCreateGoal(goal)
                showCreate = false
            }
        )
    }
}

// ============================================================
// CREATE GOAL
// ============================================================

@Composable
fun CreateGoalDialog(
    onDismiss: () -> Unit,
    onCreate: (Goal) -> Unit
) {

    var step by remember {
        mutableStateOf(0)
    }

    var category by remember {
        mutableStateOf("")
    }

    var title by remember {
        mutableStateOf("")
    }

    var description by remember {
        mutableStateOf("")
    }

    var trackingType by remember {
        mutableStateOf("")
    }

    var target by remember {
        mutableStateOf("")
    }

    var milestonesText by remember {
        mutableStateOf("")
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
                when (step) {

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

                        onCreate(

                            Goal(
                                id =
                                    System.currentTimeMillis()
                                        .toInt(),

                                title = title,

                                description =
                                    description,

                                category =
                                    category,

                                trackingType =
                                    trackingType,

                                target =
                                    target.toDoubleOrNull()
                                        ?: 0.0,

                                current = 0.0,

                                milestones =
                                    milestones,

                                completedMilestones =
                                    milestones.map {
                                        false
                                    }
                            )
                        )
                    }
                ) {

                    Text("Create Goal")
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
    reminderTaskIds: Set<Int>,
    onAddTask: (Task) -> Unit,
    onToggleTask: (Int) -> Unit,
    onUpdateTask: (Task) -> Unit,
    onDeleteTask: (Int) -> Unit,
    onReminderChanged: (Task, Boolean) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var taskBeingEdited by remember { mutableStateOf<Task?>(null) }
    var taskPendingDeletion by remember { mutableStateOf<Task?>(null) }

    val todayTasks = tasks.filter { it.date == today() }
    val completedToday = todayTasks.count { it.completed }
    val overdueTasks = tasks.filter { isTaskOverdue(it) }
        .sortedBy { taskSortTimestamp(it) }
    val todayIncompleteTasks = todayTasks
        .filter { !it.completed && !isTaskOverdue(it) }
        .sortedBy { taskSortTimestamp(it) }
    val upcomingTasks = tasks
        .filter { !it.completed && !isTaskOverdue(it) && it.date != today() }
        .sortedBy { taskSortTimestamp(it) }
    val completedTasks = tasks
        .filter { it.completed }
        .sortedByDescending { taskSortTimestamp(it) }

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
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "$completedToday / ${todayTasks.size} tasks completed",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = ThriveGreen
                    )

                    Text(
                        "${overdueTasks.size} overdue • ${upcomingTasks.size} upcoming",
                        color = GreyText,
                        fontSize = 12.sp
                    )
                }
            }
        }

        item {

            Button(
                onClick = {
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

        if (tasks.isEmpty()) {
            item {
                EmptyCard("Add tasks that move your goals forward.")
            }
        } else {
            item { SectionTitle(title = "Overdue") }
            if (overdueTasks.isEmpty()) {
                item { EmptyCard("You're all caught up. No overdue tasks.") }
            } else {
                items(overdueTasks, key = { it.id }) { task ->
                    TaskCard(
                        task = task,
                        onToggle = { onToggleTask(task.id) },
                        onEdit = { taskBeingEdited = task },
                        onDelete = { taskPendingDeletion = task },
                        isOverdue = true,
                        hasReminder = task.id in reminderTaskIds
                    )
                }
            }

            item { SectionTitle(title = "Today's Tasks") }
            if (todayIncompleteTasks.isEmpty()) {
                item {
                    EmptyCard(
                        if (todayTasks.any { it.completed }) "You've completed today's tasks." 
                        else "Nothing scheduled for today."
                    )
                }
            } else {
                items(todayIncompleteTasks, key = { it.id }) { task ->
                    TaskCard(
                        task = task,
                        onToggle = { onToggleTask(task.id) },
                        onEdit = { taskBeingEdited = task },
                        onDelete = { taskPendingDeletion = task },
                        hasReminder = task.id in reminderTaskIds
                    )
                }
            }

            item { SectionTitle(title = "Upcoming") }
            if (upcomingTasks.isEmpty()) {
                item { EmptyCard("No upcoming tasks. Add one whenever you're ready.") }
            } else {
                items(upcomingTasks, key = { it.id }) { task ->
                    TaskCard(
                        task = task,
                        onToggle = { onToggleTask(task.id) },
                        onEdit = { taskBeingEdited = task },
                        onDelete = { taskPendingDeletion = task },
                        hasReminder = task.id in reminderTaskIds
                    )
                }
            }

            item { SectionTitle(title = "Completed") }
            if (completedTasks.isEmpty()) {
                item { EmptyCard("Completed tasks will appear here.") }
            } else {
                items(completedTasks, key = { it.id }) { task ->
                    TaskCard(
                        task = task,
                        onToggle = { onToggleTask(task.id) },
                        onEdit = { taskBeingEdited = task },
                        onDelete = { taskPendingDeletion = task },
                        hasReminder = task.id in reminderTaskIds
                    )
                }
            }
        }
    }

    if (showDialog || taskBeingEdited != null) {
        AddTaskDialog(
            goals = goals,
            existingTask = taskBeingEdited,
            existingReminderEnabled = taskBeingEdited?.id?.let { it in reminderTaskIds } == true,
            onDismiss = {
                showDialog = false
                taskBeingEdited = null
            },
            onSave = { task, reminderEnabled ->
                if (taskBeingEdited == null) onAddTask(task)
                else onUpdateTask(task)
                onReminderChanged(task, reminderEnabled)
                showDialog = false
                taskBeingEdited = null
            }
        )
    }

    taskPendingDeletion?.let { pendingTask ->
        AlertDialog(
            onDismissRequest = { taskPendingDeletion = null },
            title = { Text("Delete task?") },
            text = {
                Text("“${pendingTask.title}” will be removed from your planner. This cannot be undone.")
            },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteTask(pendingTask.id)
                    taskPendingDeletion = null
                }) {
                    Text("Delete", color = Color(0xFFD64545))
                }
            },
            dismissButton = {
                TextButton(onClick = { taskPendingDeletion = null }) {
                    Text("Cancel")
                }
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
    existingReminderEnabled: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (Task, Boolean) -> Unit
) {
    var title by remember { mutableStateOf(existingTask?.title ?: "") }
    var description by remember { mutableStateOf(existingTask?.description ?: "") }
    var date by remember { mutableStateOf(existingTask?.date ?: today()) }
    var time by remember { mutableStateOf(existingTask?.time ?: "18:00") }
    var priority by remember { mutableStateOf(existingTask?.priority ?: "Medium") }
    var relatedGoal by remember { mutableStateOf(existingTask?.relatedGoal ?: "") }
    var reminderEnabled by remember { mutableStateOf(existingReminderEnabled) }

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

                val context = androidx.compose.ui.platform.LocalContext.current

                OutlinedButton(
                    onClick = {
                        val calendar = Calendar.getInstance()
                        val parsedDate = runCatching {
                            SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).parse(date)
                        }.getOrNull()
                        if (parsedDate != null) calendar.time = parsedDate

                        DatePickerDialog(
                            context,
                            { _, year, month, dayOfMonth ->
                                val selected = Calendar.getInstance().apply {
                                    set(year, month, dayOfMonth)
                                }
                                date = SimpleDateFormat(
                                    "dd MMM yyyy",
                                    Locale.getDefault()
                                ).format(selected.time)
                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Date: $date")
                }

                OutlinedButton(
                    onClick = {
                        val parts = time.split(":")
                        val hour = parts.getOrNull(0)?.toIntOrNull() ?: 18
                        val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0

                        TimePickerDialog(
                            context,
                            { _, selectedHour, selectedMinute ->
                                time = String.format(
                                    Locale.getDefault(),
                                    "%02d:%02d",
                                    selectedHour,
                                    selectedMinute
                                )
                            },
                            hour,
                            minute,
                            true
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Time: $time")
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = reminderEnabled,
                        onCheckedChange = { reminderEnabled = it }
                    )
                    Column {
                        Text("Remind me at this time", fontWeight = FontWeight.Medium)
                        Text(
                            "Thrive will notify you when this task is due.",
                            color = GreyText,
                            fontSize = 12.sp
                        )
                    }
                }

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

                        onSave(
                            Task(
                                id = existingTask?.id ?: System.currentTimeMillis().toInt(),
                                title = title.trim(),
                                description = description.trim(),
                                date = date.trim(),
                                time = time.trim(),
                                priority = priority,
                                relatedGoal = relatedGoal
                            ),
                            reminderEnabled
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

private fun parseTaskDateTime(task: Task): Date? {
    val format = SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).apply {
        isLenient = false
    }
    return runCatching { format.parse("${task.date} ${task.time}") }.getOrNull()
}

private fun taskSortTimestamp(task: Task): Long =
    parseTaskDateTime(task)?.time ?: Long.MAX_VALUE

fun isTaskOverdue(task: Task): Boolean {
    if (task.completed) return false

    val dateTimeFormat = SimpleDateFormat(
        "dd MMM yyyy HH:mm",
        Locale.getDefault()
    ).apply {
        isLenient = false
    }

    val dueDate = runCatching {
        dateTimeFormat.parse("${task.date} ${task.time}")
    }.getOrNull() ?: return false

    return dueDate.before(Date())
}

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