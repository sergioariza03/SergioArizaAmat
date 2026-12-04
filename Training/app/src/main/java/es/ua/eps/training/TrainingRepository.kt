
package es.ua.eps.training

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.IOException

private val Context.trainingDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "training",
    produceMigrations = { context ->
        listOf(
            SharedPreferencesMigration(context, "training_prefs")
        )
    }
)

data class UserData(
    val name: String?,
    val goal: Int,
    val bodyWeight: Double?,
    val lastSessionDate: Long?,
    val lastSessionSets: Int?
)

class TrainingRepository(private val dataStore: DataStore<Preferences>) {

    val userData: Flow<UserData> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val encrypted = prefs[KEY_BODY_WEIGHT]

            val bodyWeight = encrypted?.let {
                withContext(Dispatchers.IO) {
                    runCatching {
                        SecretCipher.decrypt(it).toDouble()
                    }.getOrNull()
                }
            }

            UserData(
                name = prefs[KEY_NAME],
                goal = prefs[KEY_GOAL_SETS] ?: DEFAULT_GOAL,
                bodyWeight = bodyWeight,
                lastSessionDate = prefs[KEY_LAST_SESSION_DATE],
                lastSessionSets = prefs[KEY_LAST_SESSION_SETS]
            )
        }

    suspend fun saveProfile(
        name: String,
        goal: Int,
        bodyWeight: Double?
    ) {
        val encrypted = bodyWeight?.let {
            withContext(Dispatchers.IO) {
                SecretCipher.encrypt(it.toString())
            }
        }

        dataStore.edit { prefs ->
            if (name.isBlank()) {
                prefs.remove(KEY_NAME)
            } else {
                prefs[KEY_NAME] = name
            }

            prefs[KEY_GOAL_SETS] = goal

            if (encrypted == null) {
                prefs.remove(KEY_BODY_WEIGHT)
            } else {
                prefs[KEY_BODY_WEIGHT] = encrypted
            }
        }
    }

    suspend fun saveSession(sets: Int) {
        dataStore.edit { prefs ->
            prefs[KEY_LAST_SESSION_DATE] = System.currentTimeMillis()
            prefs[KEY_LAST_SESSION_SETS] = sets
        }
    }

    companion object {
        private val KEY_NAME = stringPreferencesKey("name")
        private val KEY_GOAL_SETS = intPreferencesKey("goal_sets")
        private val KEY_BODY_WEIGHT = stringPreferencesKey("body_weight")
        private val KEY_LAST_SESSION_DATE = longPreferencesKey("last_session_date")
        private val KEY_LAST_SESSION_SETS = intPreferencesKey("last_session_sets")

        const val DEFAULT_GOAL = 4
    }
}

fun Context.trainingRepository(): TrainingRepository {
    return TrainingRepository(trainingDataStore)
}
