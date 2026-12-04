package es.ua.eps.training

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import es.ua.eps.training.databinding.ActivityProfileBinding
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ProfileActivity : AppCompatActivity() {

    private lateinit var bindings: ActivityProfileBinding

    private val prefs by lazy {
        getSharedPreferences(TrainingPrefs.FILE, Context.MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bindings = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(bindings.root)
        ViewCompat.setOnApplyWindowInsetsListener(bindings.root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        setSupportActionBar(bindings.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = getString(R.string.profile_title)

        if (savedInstanceState == null) {
            loadProfile()
        }

        bindings.saveButton.setOnClickListener { saveProfile() }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun loadProfile() {
        bindings.nameEdit.setText(prefs.getString(TrainingPrefs.KEY_NAME, ""))
        bindings.goalEdit.setText(
            prefs.getInt(TrainingPrefs.KEY_GOAL_SETS, TrainingPrefs.DEFAULT_GOAL).toString()
        )

        val encrypted = prefs.getString(TrainingPrefs.KEY_BODY_WEIGHT, null)
        if (encrypted != null) {
            val bodyWeight = runCatching { SecretCipher.decrypt(encrypted) }.getOrNull()
            bindings.bodyWeightEdit.setText(bodyWeight)
        }
    }

    private fun saveProfile() {
        bindings.goalLayout.error = null
        bindings.bodyWeightLayout.error = null

        val name = bindings.nameEdit.text.toString().trim()
        val goal = bindings.goalEdit.text.toString().toIntOrNull()
        val weightText = bindings.bodyWeightEdit.text.toString().trim().replace(',', '.')
        val bodyWeight = weightText.toDoubleOrNull()

        var valid = true
        if (goal == null || goal !in 1..50) {
            bindings.goalLayout.error = getString(R.string.error_goal)
            valid = false
        }
        if (weightText.isNotEmpty() && bodyWeight == null) {
            bindings.bodyWeightLayout.error = getString(R.string.error_body_weight)
            valid = false
        }
        if (!valid) return

        prefs.edit {
            if (name.isEmpty()) {
                remove(TrainingPrefs.KEY_NAME)
            } else {
                putString(TrainingPrefs.KEY_NAME, name)
            }
            putInt(TrainingPrefs.KEY_GOAL_SETS, goal!!)
            if (bodyWeight == null) {
                remove(TrainingPrefs.KEY_BODY_WEIGHT)
            } else {
                putString(
                    TrainingPrefs.KEY_BODY_WEIGHT,
                    SecretCipher.encrypt(bodyWeight.toString())
                )
            }
        }
        finish()
    }
}