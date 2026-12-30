package com.flashcompany.flashlogin.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import com.flashcompany.flashlogin.R
import com.flashcompany.flashlogin.data.AppRepository
import com.flashcompany.flashlogin.data.SessionManager

class LoginActivity : Activity() {
    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var loginButton: Button
    private lateinit var loginError: TextView
    private lateinit var repository: AppRepository
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        repository = AppRepository(this)
        session = SessionManager(this)

        emailInput = findViewById(R.id.emailInput)
        passwordInput = findViewById(R.id.passwordInput)
        loginButton = findViewById(R.id.loginButton)
        loginError = findViewById(R.id.loginError)

        loginButton.setOnClickListener { attemptLogin() }
        passwordInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin()
                true
            } else {
                false
            }
        }

        findViewById<View>(R.id.loginAboutCard).setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }
    }

    private fun attemptLogin() {
        val email = emailInput.text?.toString()?.trim().orEmpty()
        val password = passwordInput.text?.toString()?.trim().orEmpty()

        if (email.isEmpty() || password.isEmpty()) {
            showError(getString(R.string.login_error_empty))
            return
        }

        loginError.visibility = View.GONE
        loginButton.isEnabled = false

        try {
            val user = repository.authenticate(email, password)
            if (user == null) {
                loginButton.isEnabled = true
                showError(getString(R.string.login_error_invalid))
                return
            }
            session.save(user)
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        } catch (error: Exception) {
            loginButton.isEnabled = true
            showError(getString(R.string.login_error_invalid))
        }
    }

    private fun showError(message: String) {
        loginError.text = message
        loginError.visibility = View.VISIBLE
    }
}
