package com.example.s70315_lab2_task4

import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.widget.ArrayAdapter
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.s70315_lab2_task4.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var originalEmailHint: CharSequence = ""

    // --- State variables for validation ---
    private var isEmailOk = false
    private var isPassOk = false

    // We just need to know if the text is empty or not
    private var isInterestOk = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        originalEmailHint = binding.tilEmail.hint ?: ""

        // Task 4: Start with button disabled
        binding.btnCreate.isEnabled = false

        // --- Setup Listeners ---
        setupInterestDropdown()
        setupEmailWatcher()
        setupPasswordWatcher()
        setupSeekBar()
        setupNewsletterSwitch()
        setupCreateButton() // The main logic is here
    }

    private fun setupInterestDropdown() {
        val interests = resources.getStringArray(R.array.interests)
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, interests)
        binding.actInterest.setAdapter(adapter)

        // This listener just updates the state
        binding.actInterest.setOnItemClickListener { parent, view, position, id ->
            isInterestOk = true
            binding.tilInterest.error = null // Clear error if one was shown
        }

        // If the user *somehow* clears the field, update the state
        binding.actInterest.addTextChangedListener(object: TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                isInterestOk = s.toString().isNotEmpty()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupEmailWatcher() {
        binding.edtEmail.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val email = s?.toString()?.trim().orEmpty()
                isEmailOk = email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()

                if (isEmailOk || email.isEmpty()) {
                    binding.tilEmail.error = null
                } else {
                    binding.tilEmail.error = "Invalid email format"
                }
                validateForm() // Check if button should be enabled
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupPasswordWatcher() {
        binding.edtPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val pass = s?.toString().orEmpty()
                isPassOk = pass.length >= 6

                when {
                    pass.isEmpty() -> {
                        binding.tvPasswordStrength.text = ""
                        binding.tilPassword.error = null
                    }
                    pass.length < 6 -> {
                        binding.tilPassword.error = "Password too short"
                        binding.tvPasswordStrength.text = "Strength: Weak"
                        binding.tvPasswordStrength.setTextColor(Color.RED)
                    }
                    pass.length < 10 -> {
                        binding.tilPassword.error = null
                        binding.tvPasswordStrength.text = "Strength: OK"
                        binding.tvPasswordStrength.setTextColor(Color.BLUE)
                    }
                    else -> {
                        binding.tilPassword.error = null
                        binding.tvPasswordStrength.text = "Strength: Strong"
                        binding.tvPasswordStrength.setTextColor(Color.GREEN)
                    }
                }
                validateForm() // Check if button should be enabled
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    /**
     * THIS IS THE NEW LOGIC
     * This function only checks Email and Password,
     * which satisfies the "Disable button until form valid" rule.
     * The Interest field is validated on-click.
     */
    private fun validateForm() {
        binding.btnCreate.isEnabled = isEmailOk && isPassOk
    }

    private fun setupSeekBar() {
        binding.seekTextSize.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, value: Int, fromUser: Boolean) {
                val size = (if (value < 10) 10 else value).toFloat()
                binding.tvPreview.textSize = size
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })
    }

    private fun setupNewsletterSwitch() {
        binding.switchNewsletter.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.tilEmail.hint = "Email for newsletter"
            } else {
                binding.tilEmail.hint = originalEmailHint
            }
        }
    }

    /**
     * THIS IS THE NEW LOGIC
     * The button click now handles the final validation for the Interest field.
     */
    private fun setupCreateButton() {
        binding.btnCreate.setOnClickListener {
            // Re-check interest field state just in case
            isInterestOk = binding.actInterest.text.toString().isNotEmpty()

            // Set errors for any fields that are somehow invalid
            if (!isEmailOk) binding.tilEmail.error = "Invalid email format"
            if (!isPassOk) binding.tilPassword.error = "Password too short"

            // This is the requirement you wanted to test!
            if (!isInterestOk) {
                binding.tilInterest.error = "Please select an interest"
            }

            // Only proceed if ALL fields are OK
            if (isEmailOk && isPassOk && isInterestOk) {
                val email = binding.edtEmail.text?.toString()?.trim().orEmpty()
                val interest = binding.actInterest.text?.toString().orEmpty()
                val newsletter = if (binding.switchNewsletter.isChecked) "Yes" else "No"

                binding.tvResult.text = """
                    Account Created
                    Email: $email
                    Interest: $interest
                    Newsletter: $newsletter
                """.trimIndent()
                Toast.makeText(this, "Welcome!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}