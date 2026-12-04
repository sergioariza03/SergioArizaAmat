package es.ua.eps.training

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel

class SessionViewModel(private val state: SavedStateHandle): ViewModel() {

    var sets : Int
        get() = state[KEY_SETS] ?: 0
        private set (value){
            state[KEY_SETS] = value
        }
    var lastExercise: String?
        get() = state[KEY_EXERCISE]
        private set(value) {state[KEY_EXERCISE] = value}
    var lastReps: Int
        get() = state[KEY_REPS] ?: 0
        private set(value){ state[KEY_REPS] = value}
    var lastWeight: Double?
        get() = state[KEY_WEIGHT]
        private set(value){ state[KEY_WEIGHT] = value}

    fun addSet(exercise: String, reps: Int, weightKg: Double?){
        sets++
        lastExercise = exercise
        lastReps = reps
        lastWeight = weightKg
    }

    fun reset() {
        sets = 0
        lastExercise = null
        lastReps = 0
        lastWeight = null
    }

    companion object{
        private const val KEY_SETS = "sets"
        private const val KEY_EXERCISE = "last_exercise"
        private const val KEY_REPS = "last_reps"
        private const val KEY_WEIGHT = "last_weight"
    }
}