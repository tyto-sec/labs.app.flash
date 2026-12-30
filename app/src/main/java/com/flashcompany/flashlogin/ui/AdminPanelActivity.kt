package com.flashcompany.flashlogin.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import com.flashcompany.flashlogin.R
import com.flashcompany.flashlogin.data.AppRepository
import com.flashcompany.flashlogin.data.SessionManager
import com.flashcompany.flashlogin.data.User

class AdminPanelActivity : Activity() {
    private lateinit var session: SessionManager
    private lateinit var repository: AppRepository
    private lateinit var panelContent: View
    private lateinit var panelDenied: View
    private lateinit var flagValue: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_panel)
        bindToolbar(getString(R.string.panel_title))

        session = SessionManager(this)
        repository = AppRepository(this)
        panelContent = findViewById(R.id.panelContent)
        panelDenied = findViewById(R.id.panelDenied)
        flagValue = findViewById(R.id.panelFlagValue)

        val user = session.currentUser()
        if (user == null) {
            goToLogin()
            return
        }

        findViewById<Button>(R.id.panelLogoutButton).setOnClickListener { logout() }
        findViewById<Button>(R.id.panelDeniedBack).setOnClickListener { finish() }

        if (user.isAdmin) {
            showAdminPanel(user)
        } else {
            showDenied(user)
        }
    }

    private fun showAdminPanel(user: User) {
        panelContent.visibility = View.VISIBLE
        panelDenied.visibility = View.GONE

        findViewById<TextView>(R.id.panelSubtitle).text =
            getString(R.string.panel_subtitle, user.firstName, user.role)

        val stats = repository.panelStats()
        findViewById<TextView>(R.id.panelMetricExperiences).text = stats.productCount.toString()
        findViewById<TextView>(R.id.panelMetricAccounts).text = stats.accountCount.toString()

        flagValue.text = try {
            repository.readFlag() ?: getString(R.string.panel_vault_error)
        } catch (error: Exception) {
            getString(R.string.panel_vault_error)
        }
    }

    private fun showDenied(user: User) {
        panelContent.visibility = View.GONE
        panelDenied.visibility = View.VISIBLE
        findViewById<TextView>(R.id.panelDeniedSession).text =
            getString(R.string.panel_denied_current, user.email, user.role)
    }

    private fun logout() {
        session.clear()
        goToLogin()
    }

    private fun goToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }
}
