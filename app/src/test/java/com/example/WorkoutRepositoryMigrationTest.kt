package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.WorkoutDatabase
import com.example.data.model.ProgressionStateEntity
import com.example.data.model.UserEntity
import com.example.data.model.WorkoutLogEntity
import com.example.data.model.WorkoutPlanEntity
import com.example.data.model.getExercisesList
import com.example.data.repository.WorkoutRepository
import com.example.ui.screens.ExerciseRole
import com.example.ui.screens.formatExerciseName
import com.example.ui.screens.isBilateral
import com.example.ui.screens.stripEachSideTag
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WorkoutRepositoryMigrationTest {

    private lateinit var context: Context
    private lateinit var database: WorkoutDatabase
    private lateinit var repository: WorkoutRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("workout_plan_migrations", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        database = Room.inMemoryDatabaseBuilder(context, WorkoutDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = WorkoutRepository(database.workoutDao(), context)
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun defaultEveningCoreMatchesSpecificationAndKeepsCooldown() {
        val pull = repository.getDefaultWorkoutPlans().first { it.id == "evening_pull" }
        val exercises = pull.getExercisesList()

        assertEquals(3, pull.baseRounds)
        assertEquals(7, exercises.size)

        assertEquals("Reverse Crunch", exercises[0].name)
        assertEquals(3, exercises[0].baseSets)
        assertEquals(12, exercises[0].baseReps)
        assertEquals("reps", exercises[0].repUnit)

        assertEquals("Bicycle Crunches (each side)", exercises[1].name)
        assertEquals(3, exercises[1].baseSets)
        assertEquals(12, exercises[1].baseReps)
        assertEquals("reps", exercises[1].repUnit)
        assertTrue(exercises[1].isBilateral())

        assertEquals("Leg Raises", exercises[2].name)
        assertEquals(3, exercises[2].baseSets)
        assertEquals(10, exercises[2].baseReps)
        assertEquals("reps", exercises[2].repUnit)

        assertEquals("Side Plank Hip Dips (each side)", exercises[3].name)
        assertEquals(3, exercises[3].baseSets)
        assertEquals(10, exercises[3].baseReps)
        assertEquals("reps", exercises[3].repUnit)
        assertTrue(exercises[3].isBilateral())

        assertEquals("Hollow Body Hold", exercises[4].name)
        assertEquals(3, exercises[4].baseSets)
        assertEquals(30, exercises[4].baseReps)
        assertEquals("sec", exercises[4].repUnit)

        assertEquals("Mountain Climbers", exercises[5].name)
        assertEquals(3, exercises[5].baseSets)
        assertEquals(30, exercises[5].baseReps)
        assertEquals("sec", exercises[5].repUnit)

        assertEquals("Cooldown stretch (Cobra/Child's pose)", exercises[6].name)
        assertEquals(1, exercises[6].baseSets)
        assertEquals(120, exercises[6].baseReps)
        assertEquals("sec", exercises[6].repUnit)
    }

    @Test
    fun migrationUpdatesEveningPullOnceWithoutLosingProgressOrOverwritingCustomEdits() = runTest {
        val dao = database.workoutDao()

        // Seed existing user progress (user, progression, workout log) + old evening_pull plan
        dao.insertUser(UserEntity(username = "athlete", passwordHash = "secret", isLoggedIn = true))
        dao.insertProgressionState(ProgressionStateEntity(id = 1, currentWorkoutWeek = 4, repsModifier = 2, setsModifier = 1))
        dao.insertWorkoutLog(WorkoutLogEntity(routineType = "Evening Pull", completedExercisesCount = 15, totalExercisesCount = 15, week = 4))
        dao.insertWorkoutPlan(
            WorkoutPlanEntity(
                id = "evening_pull",
                name = "Evening Pull",
                category = "evening",
                description = "Old protocol",
                baseRounds = 3,
                exercisesRaw = """
                    Reverse crunch|12|reps|3|false
                    Dead bug (10 each side)|10|reps|3|false
                    Plank|45|sec|3|false
                    Side plank (30 sec each side)|30|sec|3|false
                    Mountain climbers (30 total)|30|reps|3|false
                    Cooldown stretch (Cobra/Child's pose)|120|sec|1|false
                """.trimIndent()
            )
        )

        // First launch after upgrade
        repository.initializeStateIfNeeded()

        // User progress is completely intact
        assertEquals("athlete", dao.getActiveUser()?.username)
        assertEquals(4, dao.getProgressionState()?.currentWorkoutWeek)
        assertEquals(2, dao.getProgressionState()?.repsModifier)
        assertEquals(1, dao.getAllWorkoutLogsFlow().first().size)

        // Evening core updated to new default
        val migrated = dao.getWorkoutPlanById("evening_pull")!!
        assertTrue(migrated.exercisesRaw.contains("Hollow Body Hold|30|sec|3|false"))
        assertTrue(migrated.exercisesRaw.contains("Side Plank Hip Dips (each side)|10|reps|3|false"))
        assertFalse(migrated.exercisesRaw.contains("Dead bug"))

        // User makes a custom edit via editor
        val customPlan = migrated.copy(
            baseRounds = 4,
            exercisesRaw = "Hanging Leg Raises|15|reps|4|false"
        )
        repository.updateWorkoutPlan(customPlan)

        // Second app launch must preserve the custom edit
        repository.initializeStateIfNeeded()
        val afterSecondLaunch = dao.getWorkoutPlanById("evening_pull")!!
        assertEquals(4, afterSecondLaunch.baseRounds)
        assertEquals("Hanging Leg Raises|15|reps|4|false", afterSecondLaunch.exercisesRaw)
    }

    @Test
    fun formatAndStripEachSideTagWorksCleanly() {
        assertEquals("Bicycle Crunches", stripEachSideTag("Bicycle Crunches (each side)"))
        assertEquals("Side Plank", stripEachSideTag("Side Plank (30 sec each side)"))
        assertEquals("Bicycle Crunches (each side)", formatExerciseName("Bicycle Crunches", true, ExerciseRole.CIRCUIT))
        assertEquals("Hollow Body Hold", formatExerciseName("Hollow Body Hold (each side)", false, ExerciseRole.CIRCUIT))
        assertEquals("Cooldown Child's Pose", formatExerciseName("Child's Pose", false, ExerciseRole.COOLDOWN))
    }
}
