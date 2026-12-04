
package es.ua.eps.training

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import es.ua.eps.training.databinding.ActivityProfileBinding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {

    private lateinit var bindings: ActivityProfileBinding

    private val repository by lazy {
        trainingRepository()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        bindings = ActivityProfileBinding.inflate(layoutInflater)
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
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = getString(R.string.profile_title)

        if (savedInstanceState == null) {
            loadProfile()
        }

        bindings.saveButton.setOnClickListener {
            saveProfile()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun loadProfile() {
        lifecycleScope.launch {
            val userData = repository.userData.first()

            bindings.nameEdit.setText(userData.name ?: "")
            bindings.goalEdit.setText(userData.goal.toString())

            if (userData.bodyWeight != null) {
                bindings.bodyWeightEdit.setText(
                    userData.bodyWeight.toString()
                )
            }
        }
    }

    private fun saveProfile() {
        bindings.goalLayout.error = null
        bindings.bodyWeightLayout.error = null

        val name = bindings.nameEdit.text.toString().trim()
        val goal = bindings.goalEdit.text.toString().toIntOrNull()

        val weightText = bindings.bodyWeightEdit.text.toString()
            .trim().replace(',', '.')

        val bodyWeight = weightText.toDoubleOrNull()

        var valid = true

        if (goal == null || goal !in 1..50) {
            bindings.goalLayout.error = getString(R.string.error_goal)
            valid = false
        }

        if (weightText.isNotEmpty() && bodyWeight == null) {
            bindings.bodyWeightLayout.error =
                getString(R.string.error_body_weight)
            valid = false
        }

        if (!valid) return

        lifecycleScope.launch {
            repository.saveProfile(name, goal!!, bodyWeight)
            finish()
        }
    }
}
