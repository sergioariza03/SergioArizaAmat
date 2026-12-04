
package es.ua.eps.training

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import es.ua.eps.training.databinding.ActivityWorkoutBinding
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Date

class WorkoutActivity : AppCompatActivity() {

    private lateinit var bindings: ActivityWorkoutBinding
    private val viewModel: SessionViewModel by viewModels()

    private var goal = TrainingRepository.DEFAULT_GOAL

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        bindings = ActivityWorkoutBinding.inflate(layoutInflater)
        setContentView(bindings.root)

        ViewCompat.setOnApplyWindowInsetsListener(bindings.root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        setSupportActionBar(bindings.toolbar)

        bindings.addSetButton.setOnClickListener { onAddSet() }
        bindings.finishButton.setOnClickListener { onFinishSession() }

        render()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.userData.collect { userData ->
                    if (userData != null) {
                        showUserData(userData)
                        render()
                    }
                }
            }
        }
    }

    private fun onAddSet() {
        bindings.exerciseLayout.error = null
        bindings.repsLayout.error = null
        bindings.weightLayout.error = null

        val exercise = bindings.exerciseEdit.text.toString().trim()
        val reps = bindings.repsEdit.text.toString().toIntOrNull() ?: 0
        val weightText = bindings.weightEdit.text.toString()
            .trim().replace(',', '.')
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
        if (viewModel.sets == 0) {
            Snackbar.make(
                bindings.root,
                R.string.no_sets_to_save,
                Snackbar.LENGTH_SHORT
            ).show()
            return
        }

        viewModel.finishSession()
        render()

        Snackbar.make(
            bindings.root,
            R.string.session_saved,
            Snackbar.LENGTH_SHORT
        ).show()
    }

    private fun showUserData(userData: UserData) {
        bindings.greetingText.text =
            if (userData.name.isNullOrBlank()) {
                getString(R.string.hello)
            } else {
                getString(R.string.hello_name, userData.name)
            }

        goal = userData.goal

        if (userData.lastSessionDate != null) {
            val dateText = DateFormat.getDateTimeInstance(
                DateFormat.MEDIUM,
                DateFormat.SHORT
            ).format(Date(userData.lastSessionDate))

            val sets = userData.lastSessionSets ?: 0
            val setsText = resources.getQuantityString(
                R.plurals.sets_count,
                sets,
                sets
            )

            bindings.lastSessionText.text =
                getString(R.string.last_session, dateText, setsText)
        } else {
            bindings.lastSessionText.text =
                getString(R.string.no_last_session)
        }
    }

    private fun render() {
        bindings.setsText.text =
            getString(R.string.sets_progress, viewModel.sets, goal)

        bindings.goalProgress.max = goal
        bindings.goalProgress.setProgressCompat(
            minOf(viewModel.sets, goal),
            false
        )

        val exercise = viewModel.lastExercise

        if (exercise == null) {
            bindings.lastSetText.text = getString(R.string.no_sets_yet)
        } else {
            val reps = viewModel.lastReps
            val repsText = resources.getQuantityString(
                R.plurals.reps_count,
                reps,
                reps
            )

            val weight = viewModel.lastWeight

            bindings.lastSetText.text =
                if (weight == null) {
                    getString(R.string.last_set, exercise, repsText)
                } else {
                    getString(
                        R.string.last_set_weight,
                        exercise,
                        repsText,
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
