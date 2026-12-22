package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ExerciseConfig
import com.example.ui.theme.*

enum class ExerciseRole(val label: String) {
    WARMUP("WARMUP"),
    CIRCUIT("CIRCUIT"),
    FINISHER("FINISHER"),
    COOLDOWN("COOLDOWN")
}

fun ExerciseConfig.detectRole(): ExerciseRole = when {
    isFinisher -> ExerciseRole.FINISHER
    name.contains("cooldown", ignoreCase = true) || name.contains("stretch", ignoreCase = true) -> ExerciseRole.COOLDOWN
    baseSets <= 1 -> ExerciseRole.WARMUP
    else -> ExerciseRole.CIRCUIT
}

fun ExerciseConfig.isBilateral(): Boolean =
    name.contains("each side", ignoreCase = true)

fun stripEachSideTag(rawName: String): String {
    return rawName
        .replace(Regex("""\s*\([^)]*each\s+side[^)]*\)""", RegexOption.IGNORE_CASE), "")
        .replace(Regex("""\s*\beach\s+side\b""", RegexOption.IGNORE_CASE), "")
        .trim()
}

fun formatExerciseName(baseName: String, eachSide: Boolean, role: ExerciseRole): String {
    var cleaned = stripEachSideTag(baseName).replace("|", " ").trim()
    if (cleaned.isEmpty()) {
        cleaned = if (role == ExerciseRole.COOLDOWN) "Cooldown Stretch" else "Custom Exercise"
    }
    if (role == ExerciseRole.COOLDOWN &&
        !cleaned.contains("cooldown", ignoreCase = true) &&
        !cleaned.contains("stretch", ignoreCase = true)
    ) {
        cleaned = "Cooldown $cleaned"
    }
    return if (eachSide && !cleaned.contains("each side", ignoreCase = true)) {
        "$cleaned (each side)"
    } else {
        cleaned
    }
}

@Composable
fun ExerciseEditorDialog(
    title: String,
    confirmLabel: String,
    initialExercise: ExerciseConfig? = null,
    defaultCircuitSets: Int = 3,
    onConfirm: (ExerciseConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val initialRole = initialExercise?.detectRole() ?: ExerciseRole.CIRCUIT
    val initialBaseName = remember(initialExercise) {
        initialExercise?.let { stripEachSideTag(it.name) } ?: ""
    }

    var exerciseName by remember(initialExercise) { mutableStateOf(initialBaseName) }
    var targetValue by remember(initialExercise) {
        mutableStateOf((initialExercise?.baseReps ?: 12).toString())
    }
    var unit by remember(initialExercise) { mutableStateOf(initialExercise?.repUnit ?: "reps") }
    var eachSide by remember(initialExercise) {
        mutableStateOf(initialExercise?.isBilateral() ?: false)
    }
    var role by remember(initialExercise) { mutableStateOf(initialRole) }
    var sets by remember(initialExercise) {
        mutableIntStateOf((initialExercise?.baseSets ?: defaultCircuitSets).coerceIn(1, 10))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PitchBlack,
        tonalElevation = 6.dp,
        modifier = Modifier
            .border(1.dp, NeonCyan)
            .testTag("dialog_exercise_editor"),
        title = {
            Text(
                text = title,
                color = NeonCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Exercise Name
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "EXERCISE NAME",
                        color = TextGray,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = exerciseName,
                        onValueChange = { exerciseName = it.replace("|", "") },
                        singleLine = true,
                        placeholder = {
                            Text(
                                "e.g. Side Plank Hip Dips",
                                color = TextGray.copy(alpha = 0.6f),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = BorderGray,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            cursorColor = NeonCyan
                        ),
                        textStyle = LocalTextStyle.current.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_exercise_name")
                    )
                }

                // Target count + Unit toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            if (unit == "sec") "DURATION (SEC)" else "TARGET REPS",
                            color = TextGray,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = targetValue,
                            onValueChange = { targetValue = it.filter { ch -> ch.isDigit() } },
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
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_exercise_count")
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "UNIT",
                            color = TextGray,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            SelectablePill(
                                label = "REPS",
                                selected = unit == "reps",
                                onClick = { unit = "reps" },
                                modifier = Modifier.testTag("toggle_unit_reps")
                            )
                            SelectablePill(
                                label = "SEC",
                                selected = unit == "sec",
                                onClick = { unit = "sec" },
                                modifier = Modifier.testTag("toggle_unit_sec")
                            )
                        }
                    }
                }

                // Bilateral (Each Side) toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (eachSide) NeonCyan else BorderGray,
                            RoundedCornerShape(2.dp)
                        )
                        .background(if (eachSide) NeonCyan.copy(alpha = 0.1f) else Color.Transparent)
                        .minimumInteractiveComponentSize()
                        .clickable { eachSide = !eachSide }
                        .padding(horizontal = 10.dp, vertical = 10.dp)
                        .testTag("toggle_each_side"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "EACH SIDE (BILATERAL)",
                            color = if (eachSide) NeonCyan else TextWhite,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Marks exercise as left & right sides",
                            color = TextGray,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Text(
                        text = if (eachSide) "ON" else "OFF",
                        color = if (eachSide) NeonCyan else TextGray,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Role Selector
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "PHASE / TYPE",
                        color = TextGray,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ExerciseRole.entries.forEach { option ->
                            SelectablePill(
                                label = option.label,
                                selected = role == option,
                                onClick = {
                                    role = option
                                    sets = when (option) {
                                        ExerciseRole.WARMUP, ExerciseRole.COOLDOWN -> 1
                                        ExerciseRole.CIRCUIT -> if (sets < 2) defaultCircuitSets.coerceAtLeast(2) else sets
                                        ExerciseRole.FINISHER -> if (sets < 2) 2 else sets
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("toggle_role_${option.name.lowercase()}"),
                                accentColor = when (option) {
                                    ExerciseRole.FINISHER -> Color.Red
                                    ExerciseRole.WARMUP, ExerciseRole.COOLDOWN -> LightCyan
                                    ExerciseRole.CIRCUIT -> NeonCyan
                                }
                            )
                        }
                    }
                }

                // Sets Stepper
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "SETS",
                            color = TextGray,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (role == ExerciseRole.CIRCUIT) "Uses batch rounds in player" else "Sets for this movement",
                            color = TextGray,
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = { if (sets > 1) sets-- },
                            enabled = sets > 1,
                            border = BorderStroke(1.dp, if (sets > 1) NeonCyan else BorderGray),
                            shape = RoundedCornerShape(2.dp),
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(36.dp)
                                .testTag("dialog_button_dec_sets")
                        ) {
                            Text("-", color = if (sets > 1) NeonCyan else TextGray, fontSize = 16.sp, fontFamily = FontFamily.Monospace)
                        }

                        Box(
                            modifier = Modifier
                                .border(1.dp, BorderGray, RoundedCornerShape(2.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$sets",
                                color = NeonCyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        OutlinedButton(
                            onClick = { if (sets < 10) sets++ },
                            enabled = sets < 10,
                            border = BorderStroke(1.dp, if (sets < 10) NeonCyan else BorderGray),
                            shape = RoundedCornerShape(2.dp),
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(36.dp)
                                .testTag("dialog_button_inc_sets")
                        ) {
                            Text("+", color = if (sets < 10) NeonCyan else TextGray, fontSize = 16.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val count = (targetValue.toIntOrNull() ?: if (unit == "sec") 30 else 12).coerceAtLeast(1)
                    val formattedName = formatExerciseName(exerciseName, eachSide, role)
                    val finalSets = when (role) {
                        ExerciseRole.WARMUP, ExerciseRole.COOLDOWN -> 1
                        ExerciseRole.CIRCUIT -> sets.coerceAtLeast(2)
                        ExerciseRole.FINISHER -> sets.coerceAtLeast(1)
                    }
                    onConfirm(
                        ExerciseConfig(
                            name = formattedName,
                            baseReps = count,
                            repUnit = unit,
                            baseSets = finalSets,
                            isFinisher = role == ExerciseRole.FINISHER
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = PitchBlack),
                shape = RoundedCornerShape(2.dp),
                modifier = Modifier.testTag("dialog_button_confirm_exercise")
            ) {
                Text(
                    confirmLabel,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    "CANCEL",
                    color = TextGray,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp
                )
            }
        }
    )
}

@Composable
private fun SelectablePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = NeonCyan
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .border(
                BorderStroke(1.dp, if (selected) accentColor else BorderGray),
                RoundedCornerShape(2.dp)
            )
            .background(if (selected) accentColor.copy(alpha = 0.2f) else DarkGrey)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) accentColor else TextGray,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            maxLines = 1
        )
    }
}
