package es.ua.eps.training

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.snackbar.Snackbar
import es.ua.eps.training.databinding.ActivityWorkoutBinding
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Date

class WorkoutActivity : AppCompatActivity() {
    private lateinit var bindings: ActivityWorkoutBinding
    private lateinit var prefs: SharedPreferences
    private val viewModel: SessionViewModel by viewModels()
    private var goal = TrainingPrefs.DEFAULT_GOAL

    private val prefsListener =
        SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            // Cambie lo que cambie (o key == null por clear()), se repinta todo
            showProfileAndLastSession()
            render()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bindings = ActivityWorkoutBinding.inflate(layoutInflater)
        setContentView(bindings.root)

        ViewCompat.setOnApplyWindowInsetsListener(bindings.root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        setSupportActionBar(bindings.toolbar)

        prefs = getSharedPreferences(TrainingPrefs.FILE, Context.MODE_PRIVATE)
        prefs.registerOnSharedPreferenceChangeListener(prefsListener)

        bindings.addSetButton.setOnClickListener { onAddset() }
        bindings.finishButton.setOnClickListener { onFinishSession() }

        showProfileAndLastSession()
        render()
    }

    override fun onDestroy() {
        super.onDestroy()
        prefs.unregisterOnSharedPreferenceChangeListener(prefsListener)
    }

    private fun onAddset() {
        bindings.exerciseLayout.error = null
        bindings.repsLayout.error = null
        bindings.weightLayout.error = null

        val exercise = bindings.exerciseEdit.text.toString().trim()
        val reps = bindings.repsEdit.text.toString().toIntOrNull() ?: 0
        val weightText = bindings.weightEdit.text.toString().trim().replace(',', '.')
        val weight = weightText.toDoubleOrNull()

        var valid = true
        if (exercise.isEmpty()) {
            bindings.exerciseLayout.error = getString(R.string.error_exercise)
            valid = false
        }
        if (reps <= 0) {
            bindings.repsLayout.error = getString(R.string.error_reps)
            valid = false
        }
        if (weightText.isNotEmpty() && weight == null) {
            bindings.weightLayout.error = getString(R.string.error_weight)
            valid = false
        }
        if (!valid) return

        viewModel.addSet(exercise, reps, weight)
        render()
    }

    private fun onFinishSession() {
        val sets = viewModel.sets
        if (sets == 0) {
            Snackbar.make(bindings.root, R.string.no_sets_to_save, Snackbar.LENGTH_SHORT).show()
            return
        }

        prefs.edit {
            putLong(TrainingPrefs.KEY_LAST_SESSION_DATE, System.currentTimeMillis())
            putInt(TrainingPrefs.KEY_LAST_SESSION_SETS, sets)
        }
        viewModel.reset()
        render()
        Snackbar.make(bindings.root, R.string.session_saved, Snackbar.LENGTH_SHORT).show()
    }

    private fun showProfileAndLastSession() {
        val name = prefs.getString(TrainingPrefs.KEY_NAME, null)
        bindings.greetingText.text = if (name.isNullOrBlank()) {
            getString(R.string.hello)
        } else {
            getString(R.string.hello_name, name)
        }

        goal = prefs.getInt(TrainingPrefs.KEY_GOAL_SETS, TrainingPrefs.DEFAULT_GOAL)

        if (prefs.contains(TrainingPrefs.KEY_LAST_SESSION_DATE)) {
            val millis = prefs.getLong(TrainingPrefs.KEY_LAST_SESSION_DATE, 0L)
            val sets = prefs.getInt(TrainingPrefs.KEY_LAST_SESSION_SETS, 0)
            val dateText = DateFormat
                .getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                .format(Date(millis))
            val setsText = resources.getQuantityString(R.plurals.sets_count, sets, sets)
            bindings.lastSessionText.text = getString(R.string.last_session, dateText, setsText)
        } else {
            bindings.lastSessionText.text = getString(R.string.no_last_session)
        }
    }

    private fun render() {
        bindings.setsText.text = getString(R.string.sets_progress, viewModel.sets, goal)
        bindings.goalProgress.max = goal
        bindings.goalProgress.setProgressCompat(minOf(viewModel.sets, goal), false)

        val exercise = viewModel.lastExercise
        if (exercise == null) {
            bindings.lastSetText.text = getString(R.string.no_sets_yet)
        } else {
            val reps = viewModel.lastReps
            val repsText = resources.getQuantityString(R.plurals.reps_count, reps, reps)
            val weight = viewModel.lastWeight
            bindings.lastSetText.text = if (weight == null) {
                getString(R.string.last_set, exercise, repsText)
            } else {
                getString(
                    R.string.last_set_weight, exercise, repsText,
                    NumberFormat.getInstance().format(weight)
                )
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_workout, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return if (item.itemId == R.id.action_profile) {
            startActivity(Intent(this, ProfileActivity::class.java))
            true
        } else {
            super.onOptionsItemSelected(item)
        }
    }

}