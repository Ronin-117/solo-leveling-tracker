package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ExerciseConfig
import com.example.data.model.WorkoutPlanEntity
import com.example.data.model.getExercisesList
import com.example.data.model.toExercisesRaw
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditWorkoutRoutineScreen(
    plans: List<WorkoutPlanEntity>,
    initialPlanId: String? = null,
    onSavePlan: (WorkoutPlanEntity) -> Unit,
    onResetPlan: (String) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current

    BackHandler {
        onClose()
    }

    var selectedPlanId by remember(plans, initialPlanId) {
        mutableStateOf(initialPlanId ?: plans.firstOrNull()?.id ?: "morning_cardio")
    }

    val currentPlan = plans.find { it.id == selectedPlanId } ?: plans.firstOrNull()

    // Local mutable state for editing current routine
    var batchRounds by remember(currentPlan) {
        mutableIntStateOf(currentPlan?.baseRounds ?: 3)
    }

    var editableExercises by remember(currentPlan) {
        mutableStateOf(currentPlan?.getExercisesList() ?: emptyList())
    }

    // Number edit dialog state
    var editingExerciseIndex by remember { mutableStateOf<Int?>(null) }
    var editDialogValue by remember { mutableStateOf("") }
    var editDialogType by remember { mutableStateOf("reps") } // "reps" or "sets"

    // Full add/edit exercise dialog state
    var showAddExerciseDialog by remember { mutableStateOf(false) }
    var editingFullExerciseIndex by remember { mutableStateOf<Int?>(null) }

    if (currentPlan == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PitchBlack),
            contentAlignment = Alignment.Center
        ) {
            Text("No workout plan loaded", color = TextWhite, fontFamily = FontFamily.Monospace)
        }
        return
    }

    Scaffold(
        containerColor = PitchBlack,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PitchBlack)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                // Top header bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = onClose,
                        border = BorderStroke(1.dp, NeonCyan),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.Transparent,
                            contentColor = NeonCyan
                        ),
                        shape = RoundedCornerShape(2.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("button_back_dashboard")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "BACK",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .border(BorderStroke(1.dp, NeonCyan), shape = RoundedCornerShape(2.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "EDIT PROTOCOL",
                            color = NeonCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "SELECT ROUTINE BATCH:",
                    color = TextGray,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Horizontal selector for plans
                val planOrder = listOf(
                    "morning_cardio" to "Morning Cardio",
                    "morning_core" to "Morning Core",
                    "evening_push" to "Push Day",
                    "evening_legs" to "Legs Day",
                    "evening_pull" to "Pull / Core",
                    "sunday_walk" to "Sunday Walk"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    planOrder.forEach { (planId, label) ->
                        val isSelected = selectedPlanId == planId
                        Box(
                            modifier = Modifier
                                .border(
                                    BorderStroke(
                                        1.dp,
                                        if (isSelected) NeonCyan else BorderGray
                                    ),
                                    shape = RoundedCornerShape(2.dp)
                                )
                                .background(if (isSelected) NeonCyan.copy(alpha = 0.15f) else PitchBlack)
                                .clickable {
                                    selectedPlanId = planId
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("select_plan_$planId")
                        ) {
                            Text(
                                text = label.uppercase(),
                                color = if (isSelected) NeonCyan else TextGray,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = BorderGray, thickness = 1.dp)
            }
        },
        bottomBar = {
            // Save and Reset controls
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(BorderStroke(1.dp, NeonCyan))
                    .navigationBarsPadding(),
                color = PitchBlack
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onResetPlan(currentPlan.id)
                            val defaultPlan = com.example.data.repository.WorkoutRepository(
                                com.example.data.local.WorkoutDatabase.getDatabase(context).workoutDao()
                            ).getDefaultWorkoutPlans().find { it.id == currentPlan.id }
                            if (defaultPlan != null) {
                                editableExercises = defaultPlan.getExercisesList()
                                batchRounds = defaultPlan.baseRounds
                            }
                            Toast.makeText(context, "ROUTINE RESET TO DEFAULT", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("button_reset_plan"),
                        border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.8f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.Transparent,
                            contentColor = Color.Red
                        ),
                        shape = RoundedCornerShape(2.dp)
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Reset",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "RESET DEFAULT",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = {
                            val updatedPlan = currentPlan.copy(
                                baseRounds = batchRounds,
                                exercisesRaw = editableExercises.toExercisesRaw()
                            )
                            onSavePlan(updatedPlan)
                            Toast.makeText(context, "CHANGES SAVED TO DATABASE", Toast.LENGTH_SHORT).show()
                            onClose()
                        },
                        modifier = Modifier
                            .weight(1.2f)
                            .height(44.dp)
                            .testTag("button_save_plan"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCyan,
                            contentColor = PitchBlack
                        ),
                        shape = RoundedCornerShape(2.dp)
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = "Save",
                            modifier = Modifier.size(16.dp),
                            tint = PitchBlack
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "SAVE PROTOCOL",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp)
        ) {
            // Plan Title card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderGray)
                        .background(DarkGrey.copy(alpha = 0.5f))
                        .padding(12.dp)
                ) {
                    Text(
                        text = currentPlan.name.uppercase(),
                        color = NeonCyan,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = currentPlan.description,
                        color = TextGray,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            // 1. Batch Set Count Control ("change the set count of that batch")
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, NeonCyan)
                        .background(DarkGrey.copy(alpha = 0.3f))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "BATCH CIRCUIT SETS (ROUNDS)",
                                color = NeonCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "Total circuit cycles executed during this workout",
                                color = TextGray,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        // Stepper for batch rounds
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (batchRounds > 1) batchRounds -= 1
                                },
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("button_decrement_batch_sets"),
                                border = BorderStroke(1.dp, if (batchRounds > 1) NeonCyan else BorderGray),
                                contentPadding = PaddingValues(0.dp),
                                shape = RoundedCornerShape(2.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.Transparent,
                                    contentColor = if (batchRounds > 1) NeonCyan else BorderGray
                                ),
                                enabled = batchRounds > 1
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease Sets", modifier = Modifier.size(16.dp))
                            }

                            Box(
                                modifier = Modifier
                                    .border(1.dp, BorderGray)
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$batchRounds SETS",
                                    color = NeonCyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    if (batchRounds < 10) batchRounds += 1
                                },
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("button_increment_batch_sets"),
                                border = BorderStroke(1.dp, if (batchRounds < 10) NeonCyan else BorderGray),
                                contentPadding = PaddingValues(0.dp),
                                shape = RoundedCornerShape(2.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.Transparent,
                                    contentColor = if (batchRounds < 10) NeonCyan else BorderGray
                                ),
                                enabled = batchRounds < 10
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Increase Sets", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // Section Header: Exercises in this batch
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "EXERCISES (${editableExercises.size} MOVEMENTS):",
                        color = NeonCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "TAP NAME OR PENCIL TO EDIT",
                        color = TextGray,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // 2. Full Exercise Controls (reorder, edit, unit toggle, count, sets, delete)
            itemsIndexed(editableExercises) { index, exercise ->
                val isSec = exercise.repUnit == "sec"
                val stepSize = if (isSec) 5 else 1
                val role = exercise.detectRole()
                val isEachSideEx = exercise.isBilateral()

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("exercise_card_$index"),
                    shape = RoundedCornerShape(2.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkGrey.copy(alpha = 0.4f)),
                    border = BorderStroke(1.dp, BorderGray)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        // Title & Action Icons Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { editingFullExerciseIndex = index }
                                    .testTag("exercise_title_$index")
                            ) {
                                Text(
                                    text = "${index + 1}. ${exercise.name.uppercase()}",
                                    color = TextWhite,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val tagColor = when (role) {
                                        ExerciseRole.FINISHER -> Color.Red
                                        ExerciseRole.WARMUP, ExerciseRole.COOLDOWN -> LightCyan
                                        ExerciseRole.CIRCUIT -> NeonCyan
                                    }

                                    Box(
                                        modifier = Modifier
                                            .border(1.dp, tagColor.copy(alpha = 0.5f), shape = RoundedCornerShape(2.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = role.label,
                                            color = tagColor,
                                            fontSize = 8.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    if (isEachSideEx) {
                                        Box(
                                            modifier = Modifier
                                                .border(1.dp, MutedCyan, shape = RoundedCornerShape(2.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "EACH SIDE",
                                                color = NeonCyan,
                                                fontSize = 8.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        if (index > 0) {
                                            editableExercises = editableExercises.toMutableList().also {
                                                val moved = it.removeAt(index)
                                                it.add(index - 1, moved)
                                            }
                                        }
                                    },
                                    enabled = index > 0,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(32.dp)
                                        .testTag("button_move_up_$index")
                                ) {
                                    Icon(
                                        Icons.Default.ArrowUpward,
                                        contentDescription = "Move exercise up",
                                        tint = if (index > 0) TextGray else BorderGray,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        if (index < editableExercises.lastIndex) {
                                            editableExercises = editableExercises.toMutableList().also {
                                                val moved = it.removeAt(index)
                                                it.add(index + 1, moved)
                                            }
                                        }
                                    },
                                    enabled = index < editableExercises.lastIndex,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(32.dp)
                                        .testTag("button_move_down_$index")
                                ) {
                                    Icon(
                                        Icons.Default.ArrowDownward,
                                        contentDescription = "Move exercise down",
                                        tint = if (index < editableExercises.lastIndex) TextGray else BorderGray,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                IconButton(
                                    onClick = { editingFullExerciseIndex = index },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(32.dp)
                                        .testTag("button_edit_exercise_$index")
                                ) {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = "Edit Exercise",
                                        tint = NeonCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        editableExercises = editableExercises.filterIndexed { i, _ -> i != index }
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(32.dp)
                                        .testTag("button_delete_exercise_$index")
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete Exercise",
                                        tint = Color.Red.copy(alpha = 0.8f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Rep Count / Timer Stepper + inline unit toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        val nextUnit = if (isSec) "reps" else "sec"
                                        editableExercises = editableExercises.toMutableList().also {
                                            it[index] = exercise.copy(repUnit = nextUnit)
                                        }
                                    }
                                    .testTag("button_toggle_unit_$index")
                            ) {
                                Icon(
                                    imageVector = if (isSec) Icons.Default.Timer else Icons.Default.FitnessCenter,
                                    contentDescription = "Toggle reps or seconds",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = if (isSec) "DURATION" else "REPETITIONS",
                                        color = TextWhite,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = if (isSec) "Tap to switch to reps" else "Tap to switch to sec",
                                        color = TextGray,
                                        fontSize = 8.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }

                            // Stepper Row
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                // -5 for reps if high or -15 for seconds
                                if (isSec || exercise.baseReps > 10) {
                                    OutlinedButton(
                                        onClick = {
                                            val decrement = if (isSec) 15 else 5
                                            val newReps = (exercise.baseReps - decrement).coerceAtLeast(1)
                                            editableExercises = editableExercises.toMutableList().also {
                                                it[index] = exercise.copy(baseReps = newReps)
                                            }
                                        },
                                        modifier = Modifier
                                            .height(30.dp)
                                            .width(36.dp),
                                        border = BorderStroke(1.dp, BorderGray),
                                        contentPadding = PaddingValues(0.dp),
                                        shape = RoundedCornerShape(2.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = Color.Transparent,
                                            contentColor = TextGray
                                        )
                                    ) {
                                        Text(if (isSec) "-15" else "-5", fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                                    }
                                }

                                // Decrement button (-)
                                OutlinedButton(
                                    onClick = {
                                        val minVal = if (isSec) 5 else 1
                                        if (exercise.baseReps > minVal) {
                                            editableExercises = editableExercises.toMutableList().also {
                                                it[index] = exercise.copy(baseReps = (exercise.baseReps - stepSize).coerceAtLeast(minVal))
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .size(30.dp)
                                        .testTag("button_dec_rep_$index"),
                                    border = BorderStroke(1.dp, NeonCyan),
                                    contentPadding = PaddingValues(0.dp),
                                    shape = RoundedCornerShape(2.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = Color.Transparent,
                                        contentColor = NeonCyan
                                    )
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Minus", modifier = Modifier.size(14.dp))
                                }

                                // Interactive display box (can be tapped to type value)
                                Box(
                                    modifier = Modifier
                                        .border(1.dp, NeonCyan)
                                        .background(PitchBlack)
                                        .clickable {
                                            editingExerciseIndex = index
                                            editDialogType = "reps"
                                            editDialogValue = exercise.baseReps.toString()
                                        }
                                        .padding(horizontal = 8.dp, vertical = 5.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${exercise.baseReps} ${if (isSec) "SEC" else "REPS"}",
                                        color = NeonCyan,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }

                                // Increment button (+)
                                OutlinedButton(
                                    onClick = {
                                        editableExercises = editableExercises.toMutableList().also {
                                            it[index] = exercise.copy(baseReps = exercise.baseReps + stepSize)
                                        }
                                    },
                                    modifier = Modifier
                                        .size(30.dp)
                                        .testTag("button_inc_rep_$index"),
                                    border = BorderStroke(1.dp, NeonCyan),
                                    contentPadding = PaddingValues(0.dp),
                                    shape = RoundedCornerShape(2.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = Color.Transparent,
                                        contentColor = NeonCyan
                                    )
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Plus", modifier = Modifier.size(14.dp))
                                }

                                // +5 for reps or +15 for seconds
                                if (isSec || exercise.baseReps >= 5) {
                                    OutlinedButton(
                                        onClick = {
                                            val increment = if (isSec) 15 else 5
                                            editableExercises = editableExercises.toMutableList().also {
                                                it[index] = exercise.copy(baseReps = exercise.baseReps + increment)
                                            }
                                        },
                                        modifier = Modifier
                                            .height(30.dp)
                                            .width(36.dp),
                                        border = BorderStroke(1.dp, BorderGray),
                                        contentPadding = PaddingValues(0.dp),
                                        shape = RoundedCornerShape(2.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = Color.Transparent,
                                            contentColor = TextGray
                                        )
                                    ) {
                                        Text(if (isSec) "+15" else "+5", fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                                    }
                                }
                            }
                        }

                        // Exercise Sets Stepper (available for every exercise)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when (role) {
                                    ExerciseRole.FINISHER -> "FINISHER SETS:"
                                    ExerciseRole.COOLDOWN -> "COOLDOWN SETS:"
                                    else -> "EXERCISE SETS:"
                                },
                                color = TextGray,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        if (exercise.baseSets > 1) {
                                            editableExercises = editableExercises.toMutableList().also {
                                                it[index] = exercise.copy(baseSets = exercise.baseSets - 1)
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .size(28.dp)
                                        .testTag("button_dec_set_$index"),
                                    border = BorderStroke(1.dp, if (exercise.baseSets > 1) BorderCyan else BorderGray),
                                    contentPadding = PaddingValues(0.dp),
                                    shape = RoundedCornerShape(2.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = Color.Transparent,
                                        contentColor = BorderCyan
                                    ),
                                    enabled = exercise.baseSets > 1
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Dec Set", modifier = Modifier.size(12.dp))
                                }

                                Text(
                                    text = "${exercise.baseSets} ${if (exercise.baseSets == 1) "SET" else "SETS"}",
                                    color = TextWhite,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )

                                OutlinedButton(
                                    onClick = {
                                        if (exercise.baseSets < 10) {
                                            editableExercises = editableExercises.toMutableList().also {
                                                it[index] = exercise.copy(baseSets = exercise.baseSets + 1)
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .size(28.dp)
                                        .testTag("button_inc_set_$index"),
                                    border = BorderStroke(1.dp, if (exercise.baseSets < 10) BorderCyan else BorderGray),
                                    contentPadding = PaddingValues(0.dp),
                                    shape = RoundedCornerShape(2.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = Color.Transparent,
                                        contentColor = BorderCyan
                                    ),
                                    enabled = exercise.baseSets < 10
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Inc Set", modifier = Modifier.size(12.dp))
                                }
                            }
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = {
                        showAddExerciseDialog = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("button_add_exercise"),
                    border = BorderStroke(1.dp, NeonCyan),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = NeonCyan.copy(alpha = 0.05f),
                        contentColor = NeonCyan
                    ),
                    shape = RoundedCornerShape(2.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "+ ADD EXERCISE TO ROUTINE",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    // Direct input dialog if user taps value
    editingExerciseIndex?.let { idx ->
        val ex = editableExercises.getOrNull(idx)
        if (ex != null) {
            AlertDialog(
                onDismissRequest = { editingExerciseIndex = null },
                containerColor = PitchBlack,
                tonalElevation = 6.dp,
                modifier = Modifier.border(1.dp, NeonCyan),
                title = {
                    Text(
                        text = "SET EXACT ${if (ex.repUnit == "sec") "SECONDS" else "REPS"}",
                        color = NeonCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                },
                text = {
                    Column {
                        Text(
                            text = "Enter target count for ${ex.name}:",
                            color = TextWhite,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = editDialogValue,
                            onValueChange = { editDialogValue = it.filter { ch -> ch.isDigit() } },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = BorderGray,
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite,
                                cursorColor = NeonCyan
                            ),
                            textStyle = LocalTextStyle.current.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val intVal = editDialogValue.toIntOrNull()
                            if (intVal != null && intVal > 0) {
                                editableExercises = editableExercises.toMutableList().also {
                                    it[idx] = ex.copy(baseReps = intVal)
                                }
                            }
                            editingExerciseIndex = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCyan,
                            contentColor = PitchBlack
                        ),
                        shape = RoundedCornerShape(2.dp)
                    ) {
                        Text("APPLY", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { editingExerciseIndex = null }) {
                        Text("CANCEL", color = TextGray, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                    }
                }
            )
        }
    }

    editingFullExerciseIndex?.let { idx ->
        val ex = editableExercises.getOrNull(idx)
        if (ex != null) {
            ExerciseEditorDialog(
                title = "EDIT EXERCISE",
                confirmLabel = "UPDATE",
                initialExercise = ex,
                defaultCircuitSets = batchRounds.coerceAtLeast(2),
                onConfirm = { updated ->
                    editableExercises = editableExercises.toMutableList().also {
                        it[idx] = updated
                    }
                    editingFullExerciseIndex = null
                },
                onDismiss = { editingFullExerciseIndex = null }
            )
        }
    }

    if (showAddExerciseDialog) {
        ExerciseEditorDialog(
            title = "ADD NEW EXERCISE",
            confirmLabel = "ADD EXERCISE",
            initialExercise = null,
            defaultCircuitSets = batchRounds.coerceAtLeast(2),
            onConfirm = { newExercise ->
                editableExercises = editableExercises + newExercise
                showAddExerciseDialog = false
            },
            onDismiss = { showAddExerciseDialog = false }
        )
    }
}
