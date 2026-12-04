
package es.ua.eps.training

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SessionViewModel(
    application: Application,
    private val state: SavedStateHandle
) : AndroidViewModel(application) {

    private val repository = application.trainingRepository()

    val userData: StateFlow<UserData?> = repository.userData.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    var sets: Int
        get() = state[KEY_SETS] ?: 0
        private set(value) {
            state[KEY_SETS] = value
        }

    var lastExercise: String?
        get() = state[KEY_EXERCISE]
        private set(value) {
            state[KEY_EXERCISE] = value
        }

    var lastReps: Int
        get() = state[KEY_REPS] ?: 0
        private set(value) {
            state[KEY_REPS] = value
        }

    var lastWeight: Double?
        get() = state[KEY_WEIGHT]
        private set(value) {
            state[KEY_WEIGHT] = value
        }

    fun addSet(exercise: String, reps: Int, weightKg: Double?) {
        sets++
        lastExercise = exercise
        lastReps = reps
        lastWeight = weightKg
    }

    fun finishSession() {
        val currentSets = sets

        if (currentSets > 0) {
            viewModelScope.launch {
                repository.saveSession(currentSets)
            }
        }

        reset()
    }

    fun reset() {
        sets = 0
        lastExercise = null
        lastReps = 0
        lastWeight = null
    }

    companion object {
        private const val KEY_SETS = "sets"
        private const val KEY_EXERCISE = "last_exercise"
        private const val KEY_REPS = "last_reps"
        private const val KEY_WEIGHT = "last_weight"
    }
}
