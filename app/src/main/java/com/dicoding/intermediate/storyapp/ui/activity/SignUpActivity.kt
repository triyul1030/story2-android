package com.dicoding.intermediate.storyapp.ui.activity

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.WindowInsets
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import com.dicoding.intermediate.storyapp.databinding.ActivitySignUpBinding
import com.dicoding.intermediate.storyapp.ui.common.MessageState
import com.dicoding.intermediate.storyapp.ui.customview.ButtonSubmit
import com.dicoding.intermediate.storyapp.ui.customview.EditTextEmail
import com.dicoding.intermediate.storyapp.ui.customview.EditTextPassword
import com.dicoding.intermediate.storyapp.ui.provider.ViewModelFactory
import com.dicoding.intermediate.storyapp.ui.viewmodel.MainViewModel

class SignUpActivity : AppCompatActivity() {
    private val viewModel: MainViewModel by viewModels { ViewModelFactory.getInstance(this) }
    private lateinit var binding: ActivitySignUpBinding
    private lateinit var editTextEmail: EditTextEmail
    private lateinit var editTextPassword: EditTextPassword
    private lateinit var buttonSubmit: ButtonSubmit

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        editTextEmail = binding.eteEmail
        editTextPassword = binding.etpPassword
        buttonSubmit = binding.bsSignUp

        editTextEmail.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                setButtonSubmit()
            }
            override fun afterTextChanged(s: Editable) {}
        })

        editTextPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                setButtonSubmit()
            }
            override fun afterTextChanged(s: Editable) {}
        })

        binding.imageViewBack.setOnClickListener {
            finish()
        }

        setupView()
        playAnimation()
    }

    private fun setupView() {
        @Suppress("DEPRECATION")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.hide(WindowInsets.Type.statusBars())
        } else {
            window.setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
            )
        }
        supportActionBar?.hide()
    }

    private fun setupAction() {
        AlertDialog.Builder(this).apply {
            setTitle("Sign Up Successfully!")
            setPositiveButton("Sign In") { _, _ ->
                val intent = Intent(context, SignInActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
                finish()
            }
            create()
            show()
        }
    }

    private fun playAnimation() {
        ObjectAnimator.ofFloat(binding.ivStoryApp, View.TRANSLATION_X, -30f, 30f).apply {
            duration = 6000
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
        }.start()

        val title =
            ObjectAnimator.ofFloat(binding.tvSignUpTitle, View.ALPHA, 1f).setDuration(100)
        val nameTextView =
            ObjectAnimator.ofFloat(binding.tvNameUser, View.ALPHA, 1f).setDuration(100)
        val nameEditTextLayout =
            ObjectAnimator.ofFloat(binding.tilName, View.ALPHA, 1f).setDuration(100)
        val emailTextView =
            ObjectAnimator.ofFloat(binding.tvEmail, View.ALPHA, 1f).setDuration(100)
        val emailEditTextLayout =
            ObjectAnimator.ofFloat(binding.tilEmail, View.ALPHA, 1f).setDuration(100)
        val passwordTextView =
            ObjectAnimator.ofFloat(binding.tvPassword, View.ALPHA, 1f).setDuration(100)
        val passwordEditTextLayout =
            ObjectAnimator.ofFloat(binding.tilPassword, View.ALPHA, 1f).setDuration(100)
        val signup =
            ObjectAnimator.ofFloat(binding.bsSignUp, View.ALPHA, 1f).setDuration(100)

        AnimatorSet().apply {
            playSequentially(
                title,
                nameTextView,
                nameEditTextLayout,
                emailTextView,
                emailEditTextLayout,
                passwordTextView,
                passwordEditTextLayout,
                signup
            )
            startDelay = 100
        }.start()
    }

    private fun signUp() {
        val name = binding.tietName.text.toString()
        val email = binding.eteEmail.text.toString()
        val password = binding.etpPassword.text.toString()

        viewModel.signUp(name, email, password).observe(this) { result ->
            if (result != null) {
                when (result) {
                    is MessageState.Loading -> {
                        showLoading(true)
                    }

                    is MessageState.Success -> {
                        showToast(result.data.toString())
                        showLoading(false)
                        setupAction()
                    }

                    is MessageState.Error -> {
                        showToast(result.error)
                        showLoading(false)
                    }
                }
            }
        }
    }

    private fun setButtonSubmit() {
        val emailResult = editTextEmail.text.toString().isNotEmpty() && editTextEmail.error == null
        val passwordResult = editTextPassword.text.toString().isNotEmpty() && editTextPassword.error == null

        if (emailResult && passwordResult) {
            buttonSubmit.isEnabled = true
            buttonSubmit.setOnClickListener { signUp() }
        } else {
            buttonSubmit.isEnabled = false
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.pbSignUp.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}