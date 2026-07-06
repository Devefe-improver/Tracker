package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.Habit
import com.example.data.HabitDatabase
import com.example.data.HabitRepository
import com.example.ui.HabitViewModel
import com.example.ui.HabitViewModelFactory
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val context = LocalContext.current
                val database = HabitDatabase.getDatabase(context)
                val repository = HabitRepository(database.habitDao())
                val viewModel: HabitViewModel = viewModel(
                    factory = HabitViewModelFactory(repository)
                )

                HabitTrackerApp(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitTrackerApp(viewModel: HabitViewModel) {
    val habits by viewModel.habitsState.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }
    var filterType by remember { mutableStateOf("ALL") } // ALL, BUILD, BREAK

    // Today's Date formatted in Turkish
    val todayFormatted = remember {
        val sdf = SimpleDateFormat("dd MMMM EEEE", Locale("tr", "TR"))
        sdf.format(Date())
    }

    // Dynamic metrics calculation
    val buildHabits = habits.filter { it.type == "BUILD" }
    val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    val completedBuildHabitsCount = buildHabits.count { it.lastCompletedDate == todayStr }
    val totalBuildHabitsCount = buildHabits.size

    val progressPercentage = if (totalBuildHabitsCount > 0) {
        completedBuildHabitsCount.toFloat() / totalBuildHabitsCount.toFloat()
    } else {
        0f
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = ElegantPurple,
                        spotColor = ElegantPink
                    )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Ekle"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Yeni Hedef",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header item (Elegant Dark gradient greeting)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp, bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            val titleGradient = Brush.linearGradient(
                                colors = listOf(ElegantPurpleLight, ElegantPinkLight, ElegantBlueLight)
                            )
                            Text(
                                text = "Merhaba, Selin",
                                style = androidx.compose.ui.text.TextStyle(
                                    brush = titleGradient,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-0.5).sp
                                )
                            )
                            Text(
                                text = todayFormatted.uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondaryDark,
                                letterSpacing = 1.5.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        // Custom profile/avatar box
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(SurfaceDark)
                                .border(1.dp, ElegantBorder, RoundedCornerShape(16.dp))
                                .clickable { showAddDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Hedefler",
                                tint = ElegantPurpleLight,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // Dynamic Hero Dashboard Widget
                item {
                    DashboardHeroWidget(
                        progress = progressPercentage,
                        completedCount = completedBuildHabitsCount,
                        totalCount = totalBuildHabitsCount,
                        breakHabitsCount = habits.count { it.type == "BREAK" }
                    )
                }

                // Filter Buttons Section
                item {
                    FilterTabsSection(
                        selectedFilter = filterType,
                        onFilterSelected = { filterType = it }
                    )
                }

                // Filter habits based on selected tab
                val filteredHabits = when (filterType) {
                    "BUILD" -> habits.filter { it.type == "BUILD" }
                    "BREAK" -> habits.filter { it.type == "BREAK" }
                    else -> habits
                }

                if (filteredHabits.isEmpty()) {
                    item {
                        EmptyStateWidget(filterType)
                    }
                } else {
                    items(filteredHabits, key = { it.id }) { habit ->
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            HabitItemRow(
                                habit = habit,
                                todayStr = todayStr,
                                onToggleComplete = { viewModel.toggleHabitCompletion(habit) },
                                onResetBreak = { viewModel.resetBreakHabit(habit) },
                                onDelete = { viewModel.deleteHabit(habit) }
                            )
                        }
                    }
                }

                // Extra spacing at bottom for FAB safety
                item {
                    Spacer(modifier = Modifier.height(100.dp))
                }
            }

            // Dialog for Adding a New Habit
            if (showAddDialog) {
                AddHabitDialog(
                    onDismiss = { showAddDialog = false },
                    onSave = { name, type, freq ->
                        viewModel.addHabit(name, type, freq)
                        showAddDialog = false
                    }
                )
            }
        }
    }
}

@Composable
fun DashboardHeroWidget(
    progress: Float,
    completedCount: Int,
    totalCount: Int,
    breakHabitsCount: Int
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "progressAnimation"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .border(1.dp, ElegantBorder, RoundedCornerShape(24.dp))
            .shadow(12.dp, shape = RoundedCornerShape(24.dp), clip = false),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceDark
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "BUGÜNKÜ İLERLEME",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondaryDark,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "%${(progress * 100).toInt()}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = ElegantPurpleLight
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            // Gradient progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(SurfaceVariantDark)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(ElegantPurple, ElegantPink, ElegantPurpleLight)
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sub stats indicators
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Habit Count Badge
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(SurfaceVariantDark, RoundedCornerShape(12.dp))
                        .border(1.dp, ElegantBorder.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = ElegantPurpleLight,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$totalCount Kazanma",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                    }
                }

                // Break Count Badge
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(SurfaceVariantDark, RoundedCornerShape(12.dp))
                        .border(1.dp, ElegantBorder.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = ElegantPinkLight,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$breakHabitsCount Bırakma",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FilterTabsSection(
    selectedFilter: String,
    onFilterSelected: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceDark)
            .border(1.dp, ElegantBorder, RoundedCornerShape(16.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        val filters = listOf(
            Triple("ALL", "Tümü", Icons.Default.List),
            Triple("BUILD", "Kazanma", Icons.Default.Star),
            Triple("BREAK", "Bırakma", Icons.Default.Shield)
        )

        filters.forEach { (type, label, icon) ->
            val isSelected = selectedFilter == type
            val backgroundColor by animateColorAsState(
                targetValue = if (isSelected) ElegantPurple else Color.Transparent,
                label = "bgColorAnimation"
            )
            val contentColor by animateColorAsState(
                targetValue = if (isSelected) Color.White else TextSecondaryDark,
                label = "textColorAnimation"
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(backgroundColor)
                    .clickable { onFilterSelected(type) }
                    .padding(vertical = 10.dp, horizontal = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    color = contentColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun HabitItemRow(
    habit: Habit,
    todayStr: String,
    onToggleComplete: () -> Unit,
    onResetBreak: () -> Unit,
    onDelete: () -> Unit
) {
    val isBuild = habit.type == "BUILD"
    val isCompletedToday = isBuild && habit.lastCompletedDate == todayStr

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ElegantBorder.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
            .shadow(4.dp, shape = RoundedCornerShape(20.dp), clip = false),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompletedToday) SurfaceDark.copy(alpha = 0.4f) else SurfaceDark
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isBuild) {
                    // Checkbox Circle styled elegantly
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(
                                if (isCompletedToday) SuccessGreen else SurfaceVariantDark
                            )
                            .clickable { onToggleComplete() }
                            .border(
                                width = 1.5.dp,
                                color = if (isCompletedToday) SuccessGreen else ElegantPurpleLight,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompletedToday) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Tamamlandı",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = habit.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isCompletedToday) TextSecondaryDark else TextPrimaryDark,
                            textDecoration = if (isCompletedToday) TextDecoration.LineThrough else TextDecoration.None
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = ElegantPurpleLight,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Kazanma Hedefi",
                                fontSize = 11.sp,
                                color = TextSecondaryDark
                            )
                        }
                    }
                } else {
                    // Break Habit
                    val diffMs = System.currentTimeMillis() - habit.startDate
                    val daysPassed = (diffMs / (1000 * 60 * 60 * 24)).toInt() + 1

                    // Mini badge icon
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ElegantPink.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "Bırakma",
                            tint = ElegantPink,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = habit.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = ElegantPinkLight,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Bırakma Hedefi",
                                fontSize = 11.sp,
                                color = TextSecondaryDark
                            )
                        }
                    }
                }
            }

            // Right column: Status indicator/streaks & Quick actions
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (isBuild) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.padding(end = 4.dp)
                    ) {
                        Text(
                            text = "${habit.streak} GÜN",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isCompletedToday) TextSecondaryDark else ElegantPurpleLight,
                            letterSpacing = (-0.5).sp
                        )
                        Text(
                            text = "STREAK",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondaryDark,
                            letterSpacing = 1.sp
                        )
                    }
                } else {
                    // Days clean display block
                    val diffMs = System.currentTimeMillis() - habit.startDate
                    val daysPassed = (diffMs / (1000 * 60 * 60 * 24)).toInt() + 1
                    val daysFormatted = if (daysPassed < 10) "0$daysPassed" else "$daysPassed"

                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.padding(end = 4.dp)
                    ) {
                        Text(
                            text = daysFormatted,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = ElegantBlueLight,
                            letterSpacing = (-0.5).sp
                        )
                        Text(
                            text = "TEMİZ GÜN",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondaryDark,
                            letterSpacing = 1.sp
                        )
                    }
                }

                // Inline Actions
                if (!isBuild) {
                    // Reset action for break habits
                    IconButton(
                        onClick = onResetBreak,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Sıfırla",
                            tint = ElegantBlueLight,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Sil",
                        tint = ErrorRed.copy(alpha = 0.8f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddHabitDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, type: String, frequency: String) -> Unit
) {
    var habitName by remember { mutableStateOf("") }
    var isBuildType by remember { mutableStateOf(true) } // true = BUILD, false = BREAK
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    if (habitName.isBlank()) {
                        showError = true
                    } else {
                        onSave(
                            habitName,
                            if (isBuildType) "BUILD" else "BREAK",
                            "EVERYDAY"
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElegantPurple),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Hedef Ekle", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal", color = TextSecondaryDark)
            }
        },
        title = {
            Text(
                text = "Yeni Hedef Oluştur",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = TextPrimaryDark
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = habitName,
                    onValueChange = {
                        habitName = it
                        showError = false
                    },
                    label = { Text("Hedef Adı (Örn: Kitap okumak)") },
                    isError = showError,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimaryDark,
                        unfocusedTextColor = TextPrimaryDark,
                        focusedBorderColor = ElegantPurple,
                        unfocusedBorderColor = ElegantBorder,
                        focusedLabelColor = ElegantPurple,
                        unfocusedLabelColor = TextSecondaryDark
                    ),
                    singleLine = true
                )

                if (showError) {
                    Text(
                        text = "Lütfen geçerli bir hedef adı girin",
                        color = ErrorRed,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }

                // Type Selection Card Selector
                Column {
                    Text(
                        text = "Hedef Türü",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondaryDark,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // BUILD (Kazanma) Option
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { isBuildType = true }
                                .border(
                                    width = 1.5.dp,
                                    color = if (isBuildType) ElegantPurple else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isBuildType) {
                                    ElegantPurple.copy(alpha = 0.15f)
                                } else {
                                    SurfaceVariantDark
                                }
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = ElegantPurple,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Yeni Kazanım",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryDark
                                )
                            }
                        }

                        // BREAK (Bırakma) Option
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { isBuildType = false }
                                .border(
                                    width = 1.5.dp,
                                    color = if (!isBuildType) ElegantPink else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (!isBuildType) {
                                    ElegantPink.copy(alpha = 0.15f)
                                } else {
                                    SurfaceVariantDark
                                }
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = ElegantPink,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Kötü Alışkanlık",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryDark
                                )
                            }
                        }
                    }
                }

                // Sıklık: Everyday Text indicator
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ElegantBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = TextSecondaryDark,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Sıklık: Her Gün (Varsayılan)",
                            fontSize = 12.sp,
                            color = TextSecondaryDark
                        )
                    }
                }
            }
        },
        containerColor = SurfaceDark
    )
}

@Composable
fun EmptyStateWidget(filterType: String) {
    val message = when (filterType) {
        "BUILD" -> "Henüz yeni alışkanlık edinme hedefi eklemedin."
        "BREAK" -> "Henüz bırakmak istediğin kötü bir alışkanlık eklemedin."
        else -> "Henüz hiçbir hedef eklemedin. Hayatını değiştirmeye hemen başla! ✨"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.EmojiEvents,
            contentDescription = null,
            tint = TextSecondaryDark.copy(alpha = 0.4f),
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = message,
            color = TextSecondaryDark,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
