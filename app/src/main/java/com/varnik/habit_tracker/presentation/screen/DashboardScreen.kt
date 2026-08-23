package com.varnik.habit_tracker.presentation.screen

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.navigation.NavController
import com.varnik.habit_tracker.data.local.Habit
import com.varnik.habit_tracker.notification.AlarmHelper
import com.varnik.habit_tracker.presentation.components.EditHabitDialog
import com.varnik.habit_tracker.presentation.components.HabitCard
import com.varnik.habit_tracker.presentation.viewmodel.HabitViewModel
import androidx.compose.ui.platform.LocalContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// Dashboard palette — dark navy + purple/blue accent
private val DashboardBackground = Color(0xFF070B14)
private val DashboardSurface = Color(0xFF101827)
private val DashboardSurface2 = Color(0xFF151D2C)
private val DashboardBorder = Color(0xFF293449)
private val DashboardPrimary = Color(0xFF7C4DFF)
private val DashboardPrimaryBlue = Color(0xFF536DFE)
private val DashboardText = Color(0xFFF4F5FF)
private val DashboardMuted = Color(0xFFB8BED0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: HabitViewModel
) {

    val context = LocalContext.current

    val habits by viewModel.habits.collectAsState()
    val history by viewModel.history.collectAsState()

    // =========================
    // SEARCH
    // =========================

    var search by remember {
        mutableStateOf("")
    }

    // =========================
    // FILTER
    // =========================

    var selectedFilter by remember {
        mutableStateOf("All")
    }

    var selectedPriority by remember {
        mutableStateOf("All")
    }

    var showFilterSheet by remember {
        mutableStateOf(false)
    }

    // =========================
    // SORT
    // =========================

    var selectedSort by remember {
        mutableStateOf("Priority")
    }

    var showSortMenu by remember {
        mutableStateOf(false)
    }

    // =========================
    // EDIT
    // =========================

    var showDialog by remember {
        mutableStateOf(false)
    }

    var selectedHabit by remember {
        mutableStateOf<Habit?>(null)
    }

    // Keep the scroll state stable across recompositions.
    val dashboardScrollState = rememberScrollState()

    // =========================
    // CURRENT GREETING
    // =========================

    val currentHour =
        Calendar.getInstance()
            .get(Calendar.HOUR_OF_DAY)

    val greeting =
        when (currentHour) {

            in 5..11 ->
                "Good Morning ☀️"

            in 12..16 ->
                "Good Afternoon 🌤️"

            in 17..20 ->
                "Good Evening 👋"

            else ->
                "Good Night 🌙"
        }

    // =========================
    // OVERDUE CHECK
    // =========================

    fun isHabitOverdue(
        habit: Habit
    ): Boolean {

        if (
            habit.isCompleted ||
            habit.dueDate.isBlank()
        ) {
            return false
        }

        return try {

            val formatter =
                SimpleDateFormat(
                    "dd/MM/yyyy",
                    Locale.getDefault()
                )

            formatter.isLenient = false

            val selectedDate =
                formatter.parse(
                    habit.dueDate
                )

            if (selectedDate == null) {

                false

            } else {

                val calendar =
                    Calendar.getInstance()

                calendar.time =
                    selectedDate

                if (
                    habit.reminderTime.isNotBlank()
                ) {

                    val timeParts =
                        habit.reminderTime.split(":")

                    if (
                        timeParts.size == 2
                    ) {

                        calendar.set(
                            Calendar.HOUR_OF_DAY,
                            timeParts[0].toInt()
                        )

                        calendar.set(
                            Calendar.MINUTE,
                            timeParts[1].toInt()
                        )

                        calendar.set(
                            Calendar.SECOND,
                            0
                        )

                        calendar.set(
                            Calendar.MILLISECOND,
                            0
                        )
                    }

                } else {

                    calendar.set(
                        Calendar.HOUR_OF_DAY,
                        23
                    )

                    calendar.set(
                        Calendar.MINUTE,
                        59
                    )

                    calendar.set(
                        Calendar.SECOND,
                        59
                    )

                    calendar.set(
                        Calendar.MILLISECOND,
                        999
                    )
                }

                calendar.timeInMillis <
                        System.currentTimeMillis()
            }

        } catch (_: Exception) {

            false
        }
    }

    // =========================
    // FILTER + SEARCH
    // =========================

    // Cache overdue checks so date parsing is not repeated during recomposition.
    val overdueById = remember(habits) {
        habits.associate { habit ->
            habit.id to isHabitOverdue(habit)
        }
    }

    val filteredHabits =
        habits
            .filter { habit ->

                val matchesSearch =
                    habit.title.contains(
                        search,
                        ignoreCase = true
                    ) ||
                            habit.description.contains(
                                search,
                                ignoreCase = true
                            )

                val matchesFilter =
                    when (selectedFilter) {

                        "All" ->
                            true

                        "Completed" ->
                            habit.isCompleted

                        "Pending" ->
                            !habit.isCompleted &&
                                    overdueById[habit.id] != true

                        "Overdue" ->
                            overdueById[habit.id] == true

                        else ->
                            true
                    }

                val matchesPriority =
                    selectedPriority == "All" ||
                            habit.priority.equals(
                                selectedPriority,
                                ignoreCase = true
                            )

                matchesSearch &&
                        matchesFilter &&
                        matchesPriority
            }
            .let { list ->

                when (selectedSort) {

                    "Priority" -> {

                        list.sortedWith(
                            compareBy<Habit> {

                                when (
                                    it.priority
                                ) {

                                    "High" -> 1

                                    "Medium" -> 2

                                    "Low" -> 3

                                    else -> 4
                                }
                            }.thenBy {
                                it.title.lowercase()
                            }
                        )
                    }

                    "A-Z" -> {

                        list.sortedBy {
                            it.title.lowercase()
                        }
                    }

                    "Due Date" -> {

                        val formatter =
                            SimpleDateFormat(
                                "dd/MM/yyyy",
                                Locale.getDefault()
                            )

                        list.sortedBy {

                            try {

                                formatter.parse(
                                    it.dueDate
                                )?.time
                                    ?: Long.MAX_VALUE

                            } catch (_: Exception) {

                                Long.MAX_VALUE
                            }
                        }
                    }

                    else ->
                        list
                }
            }

    // =========================
    // MAIN SCAFFOLD
    // =========================

    Scaffold(
        containerColor = DashboardBackground,

        bottomBar = {

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                color = DashboardSurface,
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 12.dp
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    DashboardNavItem(
                        modifier = Modifier.weight(1f),
                        icon = "⌂",
                        title = "Dashboard",
                        selected = true,
                        onClick = { }
                    )

                    DashboardNavItem(
                        modifier = Modifier.weight(1f),
                        icon = "▣",
                        title = "History",
                        selected = false,
                        onClick = {
                            navController.navigate("history")
                        }
                    )

                    // CENTER ADD BUTTON
                    Surface(
                        onClick = {
                            navController.navigate("addHabit")
                        },
                        modifier = Modifier
                            .size(50.dp),
                        shape = CircleShape,
                        color = DashboardPrimary,
                        shadowElevation = 8.dp
                    ) {

                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {

                            Text(
                                text = "+",
                                fontSize = 26.sp,
                                color = Color.White
                            )
                        }
                    }

                    DashboardNavItem(
                        modifier = Modifier.weight(1f),
                        icon = "▥",
                        title = "Analytics",
                        selected = false,
                        onClick = {
                            navController.navigate("statistics")
                        }
                    )

                    DashboardNavItem(
                        modifier = Modifier.weight(1f),
                        icon = "⚙",
                        title = "Settings",
                        selected = false,
                        onClick = {
                            navController.navigate("settings")
                        }
                    )
                }
            }
        }
    ) { paddingValues ->


        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(dashboardScrollState)
        ) {

            // =========================
            // MODERN HEADER
            // =========================

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(2.dp))

                    Text(
                        text = AnnotatedString.Builder()
                            .apply {
                                append("Let's Build Better ")
                                addStyle(
                                    SpanStyle(
                                        color = DashboardPrimary
                                    ),
                                    start = length,
                                    end = length + "Habits".length
                                )
                                append("Habits")
                            }
                            .toAnnotatedString(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = DashboardText
                    )

                    Spacer(Modifier.height(2.dp))

                    Text(
                        text = "Small steps today, big results tomorrow. 🚀",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }

                Box(
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text = "♧",
                        fontSize = 32.sp
                    )
                    Surface(
                        modifier = Modifier
                            .size(8.dp)
                            .align(Alignment.TopEnd),
                        shape = MaterialTheme.shapes.small,
                        color = Color(0xFFFF5C70)
                    ) {}
                }
            }

            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )

            // =========================
            // SEARCH + FILTER + SORT
            // =========================

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = DashboardText,
                        unfocusedTextColor = DashboardText,
                        focusedContainerColor = DashboardSurface,
                        unfocusedContainerColor = DashboardSurface,
                        focusedBorderColor = DashboardPrimary,
                        unfocusedBorderColor = DashboardBorder,
                        cursorColor = DashboardPrimary,
                        focusedPlaceholderColor = DashboardMuted,
                        unfocusedPlaceholderColor = DashboardMuted
                    ),
                    placeholder = {
                        Text(
                            "Search habits...",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Text(
                            text = "⌕",
                            fontSize = 20.sp
                        )
                    },
                    trailingIcon = {
                        if (search.isNotEmpty()) {
                            IconButton(
                                onClick = { search = "" }
                            ) {
                                Text(
                                    text = "✕",
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                )

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                OutlinedButton(
                    onClick = {
                        showFilterSheet = true
                    },
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = DashboardSurface,
                        contentColor = DashboardText
                    ),
                    border = BorderStroke(1.dp, DashboardBorder),
                    contentPadding = PaddingValues(horizontal = 13.dp, vertical = 0.dp)
                ) {
                    Text(
                        text =
                            if (selectedPriority == "All")
                                "☷"
                            else
                                "☷ ${selectedPriority}"
                    )
                }

                Spacer(
                    modifier = Modifier.width(6.dp)
                )

                Box {

                    OutlinedButton(
                        onClick = {
                            showSortMenu = true
                        },
                        modifier = Modifier.height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = DashboardSurface,
                            contentColor = DashboardText
                        ),
                        border = BorderStroke(1.dp, DashboardBorder),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Text("↕")
                    }

                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = {
                            showSortMenu = false
                        }
                    ) {

                        Text(
                            text = "Sort by",
                            modifier = Modifier.padding(
                                horizontal = 16.dp,
                                vertical = 8.dp
                            ),
                            style =
                                MaterialTheme.typography.labelLarge
                        )

                        DropdownMenuItem(
                            text = { Text("Priority") },
                            onClick = {
                                selectedSort = "Priority"
                                showSortMenu = false
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Due Date") },
                            onClick = {
                                selectedSort = "Due Date"
                                showSortMenu = false
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("A–Z") },
                            onClick = {
                                selectedSort = "A-Z"
                                showSortMenu = false
                            }
                        )
                    }
                }
            }

            Spacer(
                modifier =
                    Modifier.height(10.dp)
            )

            // =========================
            // STATUS FILTERS
            // =========================

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                listOf(
                    "All" to "All",
                    "Pending" to "Pending",
                    "Completed" to "Done",
                    "Overdue" to "Overdue"
                ).forEach { (value, label) ->

                    FilterChip(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp),
                        selected = selectedFilter == value,
                        onClick = {
                            selectedFilter = value
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = DashboardSurface,
                            labelColor = DashboardMuted,
                            selectedContainerColor = DashboardPrimary,
                            selectedLabelColor = Color.White
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedFilter == value,
                            borderColor = DashboardBorder,
                            selectedBorderColor = DashboardPrimary
                        ),
                        label = {
                            Text(
                                text = label,
                                maxLines = 1,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    )
                }
            }

            Spacer(
                modifier =
                    Modifier.height(6.dp)
            )

            val totalToday = habits.size
            val completedToday = habits.count { it.isCompleted }
            val progress =
                if (totalToday == 0) 0f
                else completedToday.toFloat() / totalToday.toFloat()
            val progressPercent = (progress * 100).toInt()

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(
                    containerColor = DashboardSurface
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(92.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            progress = { 1f },
                            modifier = Modifier.fillMaxSize(),
                            strokeWidth = 9.dp,
                            color = DashboardBorder
                        )

                        CircularProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxSize(),
                            strokeWidth = 9.dp,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = "$progressPercent%",
                            style = MaterialTheme.typography.titleLarge,
                            color = DashboardText
                        )
                    }

                    Spacer(Modifier.width(16.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Today's Progress",
                                style = MaterialTheme.typography.titleLarge,
                                color = DashboardText,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "✦",
                                fontSize = 22.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(Modifier.height(2.dp))

                        Text(
                            text = "$completedToday of $totalToday habits completed",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(Modifier.height(8.dp))

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = DashboardBorder
                        )

                        Spacer(Modifier.height(7.dp))

                        Text(
                            text = if (progress >= 1f)
                                "All done! Keep the streak alive. 🔥"
                            else
                                "Keep going! Small steps add up.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(
                modifier =
                    Modifier.height(6.dp)
            )

            // =========================
            // PRIORITY OVERVIEW
            // =========================

            val totalHabits = habits.size
            val highCount = habits.count { it.priority == "High" }
            val mediumCount = habits.count { it.priority == "Medium" }
            val lowCount = habits.count { it.priority == "Low" }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.surfaceContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(
                        horizontal = 12.dp,
                        vertical = 10.dp
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Priority Overview",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text =
                                    "$totalHabits total " +
                                            if (totalHabits == 1) "habit"
                                            else "habits",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        OutlinedButton(
                            onClick = { selectedPriority = "All" },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = DashboardSurface2,
                                contentColor = DashboardPrimary
                            ),
                            border = BorderStroke(1.dp, DashboardPrimary),
                            contentPadding = PaddingValues(
                                horizontal = 12.dp,
                                vertical = 0.dp
                            )
                        ) {
                            Text(
                                text = "◉ Focus",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(7.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        PriorityOverviewCard(
                            modifier = Modifier.weight(1f),
                            title = "High",
                            count = highCount,
                            total = totalHabits,
                            accent = Color(0xFFFF5252),
                            icon = "↑"
                        )

                        PriorityOverviewCard(
                            modifier = Modifier.weight(1f),
                            title = "Medium",
                            count = mediumCount,
                            total = totalHabits,
                            accent = Color(0xFFFFA000),
                            icon = "—"
                        )

                        PriorityOverviewCard(
                            modifier = Modifier.weight(1f),
                            title = "Low",
                            count = lowCount,
                            total = totalHabits,
                            accent = Color(0xFF7BC043),
                            icon = "↓"
                        )
                    }
                }
            }

            Spacer(
                modifier =
                    Modifier.height(10.dp)
            )

            // =========================
            // HABITS
            // =========================

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Your Habits",
                    style = MaterialTheme.typography.titleLarge,
                    color = DashboardText,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${filteredHabits.size} ${if (filteredHabits.size == 1) "habit" else "habits"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.width(8.dp))

                    OutlinedButton(
                        onClick = {
                            navController.navigate("addHabit")
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = DashboardSurface,
                            contentColor = DashboardPrimary
                        ),
                        border = BorderStroke(1.dp, DashboardPrimary),
                        contentPadding = PaddingValues(
                            horizontal = 10.dp,
                            vertical = 0.dp
                        )
                    ) {
                        Text(
                            text = "+ Add Habit",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            if (
                filteredHabits.isEmpty()
            ) {

                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally,

                    verticalArrangement =
                        Arrangement.Center
                ) {

                    Text(
                        text = "📝",

                        fontSize = 44.sp
                    )

                    Spacer(
                        modifier =
                            Modifier.height(8.dp)
                    )

                    Text(
                        text =
                            if (
                                habits.isEmpty()
                            ) {
                                "No habits yet"
                            } else {
                                "No habits found"
                            },

                        style =
                            MaterialTheme.typography
                                .titleMedium
                    )

                    Text(
                        text =
                            if (
                                habits.isEmpty()
                            ) {
                                "Create your first habit"
                            } else {
                                "Try another search or filter"
                            },

                        style =
                            MaterialTheme.typography
                                .bodySmall,

                        color =
                            MaterialTheme.colorScheme
                                .onSurfaceVariant
                    )
                }

            } else {

                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    filteredHabits.forEach { habit ->

                        HabitCard(

                            habit = habit,
                            history = history,

                            onClick = {

                                navController.navigate(
                                    "habitDetail/${habit.id}"
                                )
                            },

                            onCheckedChange = {

                                viewModel.toggleHabit(
                                    habit
                                )
                            },

                            onEdit = {

                                selectedHabit =
                                    habit

                                showDialog =
                                    true
                            },

                            onDelete = {

                                AlarmHelper
                                    .cancelReminder(
                                        context,
                                        habit.id.toLong()
                                    )

                                viewModel.deleteHabit(
                                    context = context,
                                    habit = habit
                                )
                            }
                        )
                    }
                }
            }

            // Keep the last habit fully above the fixed bottom navigation.
            Spacer(
                modifier = Modifier.height(110.dp)
            )
        }

        // =========================
        // FILTER SHEET
        // =========================

        if (showFilterSheet) {

            ModalBottomSheet(
                onDismissRequest = {
                    showFilterSheet = false
                }
            ) {

                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                start = 20.dp,
                                end = 20.dp,
                                bottom = 28.dp
                            )
                ) {

                    Text(
                        text = "Filter Habits",
                        style =
                            MaterialTheme.typography
                                .headlineSmall,
                        maxLines = 1
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        text = "Choose a priority to narrow your list.",
                        style =
                            MaterialTheme.typography.bodyMedium,
                        color =
                            MaterialTheme.colorScheme
                                .onSurfaceVariant
                    )

                    Spacer(
                        modifier = Modifier.height(18.dp)
                    )

                    listOf(
                        "All",
                        "High",
                        "Medium",
                        "Low"
                    ).forEach { priority ->

                        FilterChip(
                            modifier =
                                Modifier.fillMaxWidth(),
                            selected =
                                selectedPriority == priority,
                            onClick = {
                                selectedPriority = priority
                                showFilterSheet = false
                            },
                            label = {
                                Text(
                                    if (priority == "All")
                                        "All priorities"
                                    else
                                        "$priority priority"
                                )
                            }
                        )

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )
                    }
                }
            }
        }

        // =========================
        // EDIT DIALOG
        // =========================

        selectedHabit?.let { habit ->

            if (showDialog) {

                EditHabitDialog(

                    habit = habit,

                    onDismiss = {

                        showDialog =
                            false

                        selectedHabit =
                            null
                    },

                    onSave = {
                            updatedHabit ->

                        // Cancel old reminder

                        AlarmHelper
                            .cancelReminder(
                                context,
                                updatedHabit.id
                                    .toLong()
                            )

                        // Update database

                        viewModel.updateHabit(
                            updatedHabit
                        )

                        // Schedule new reminder

                        if (
                            updatedHabit.reminderEnabled &&
                            updatedHabit.dueDate
                                .isNotBlank() &&
                            updatedHabit.reminderTime
                                .isNotBlank()
                        ) {

                            try {

                                val dateFormatter =
                                    SimpleDateFormat(
                                        "dd/MM/yyyy",
                                        Locale.getDefault()
                                    )

                                dateFormatter
                                    .isLenient = false

                                val selectedDate =
                                    dateFormatter.parse(
                                        updatedHabit
                                            .dueDate
                                    )

                                val timeParts =
                                    updatedHabit
                                        .reminderTime
                                        .split(":")

                                if (
                                    selectedDate !=
                                    null &&
                                    timeParts.size == 2
                                ) {

                                    val hour =
                                        timeParts[0]
                                            .toInt()

                                    val minute =
                                        timeParts[1]
                                            .toInt()

                                    val calendar =
                                        Calendar
                                            .getInstance()

                                    calendar.time =
                                        selectedDate

                                    calendar.set(
                                        Calendar.HOUR_OF_DAY,
                                        hour
                                    )

                                    calendar.set(
                                        Calendar.MINUTE,
                                        minute
                                    )

                                    calendar.set(
                                        Calendar.SECOND,
                                        0
                                    )

                                    calendar.set(
                                        Calendar.MILLISECOND,
                                        0
                                    )

                                    if (
                                        calendar
                                            .timeInMillis >
                                        System
                                            .currentTimeMillis()
                                    ) {

                                        AlarmHelper.scheduleDailyReminder(
                                            context = context,
                                            habitId = updatedHabit.id.toLong(),
                                            habitTitle = updatedHabit.title,
                                            firstTriggerAt = calendar.timeInMillis
                                        )
                                    }
                                }

                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }

                        showDialog =
                            false

                        selectedHabit =
                            null
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// =====================================================
// PRIORITY OVERVIEW CARD
// =====================================================

@Composable
private fun PriorityOverviewCard(
    modifier: Modifier,
    title: String,
    count: Int,
    total: Int,
    accent: Color,
    icon: String
) {

    val percentage =
        if (total == 0) 0 else (count * 100 / total)

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = accent.copy(alpha = 0.10f)
        ),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 8.dp,
                vertical = 9.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(34.dp),
                shape = MaterialTheme.shapes.medium,
                color = accent.copy(alpha = 0.20f)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = icon,
                        color = accent,
                        fontSize = 17.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(5.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = accent,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            LinearProgressIndicator(
                progress = { percentage / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = accent,
                trackColor = DashboardBorder
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = "$percentage%",
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DashboardNavItem(
    modifier: Modifier = Modifier,
    icon: String,
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(58.dp),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) {
            DashboardPrimary.copy(alpha = 0.10f)
        } else {
            Color.Transparent
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = 2.dp,
                    vertical = 4.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = icon,
                fontSize = 20.sp,
                color = if (selected) {
                    DashboardPrimary
                } else {
                    DashboardMuted
                },
                maxLines = 1
            )

            Spacer(
                modifier = Modifier.height(1.dp)
            )

            Text(
                text = title,
                fontSize = 10.sp,
                lineHeight = 11.sp,
                color = if (selected) {
                    DashboardPrimary
                } else {
                    DashboardMuted
                },
                maxLines = 1
            )
        }
    }
}