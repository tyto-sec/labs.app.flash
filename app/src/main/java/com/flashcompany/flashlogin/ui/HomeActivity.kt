package com.flashcompany.flashlogin.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.flashcompany.flashlogin.R
import com.flashcompany.flashlogin.data.AppRepository
import com.flashcompany.flashlogin.data.SessionManager

class HomeActivity : Activity() {
    private lateinit var session: SessionManager
    private lateinit var repository: AppRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        session = SessionManager(this)
        repository = AppRepository(this)

        val user = session.currentUser()
        if (user == null) {
            goToLogin()
            return
        }

        bindToolbar(
            title = getString(R.string.home_title),
            showBack = false,
            brandLogo = true,
            actionLabel = getString(R.string.home_logout),
            onAction = { logout() }
        )

        findViewById<TextView>(R.id.homeGreeting).text = getString(R.string.home_greeting, user.firstName)
        findViewById<TextView>(R.id.homeAvatar).text = user.initial

        val openCatalog = View.OnClickListener { startActivity(Intent(this, CatalogActivity::class.java)) }
        findViewById<View>(R.id.homeHeroCard).setOnClickListener(openCatalog)
        findViewById<View>(R.id.homeCatalogShortcut).setOnClickListener(openCatalog)
        findViewById<View>(R.id.homeSeeAll).setOnClickListener(openCatalog)
        findViewById<View>(R.id.homeAboutShortcut).setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }

        val featuredContainer = findViewById<LinearLayout>(R.id.featuredContainer)
        repository.featuredProducts().forEach { product ->
            ProductCards.bind(this, featuredContainer, product) { selected ->
                startActivity(ProductDetailActivity.newIntent(this, selected.id))
            }
        }

        val adminSubtitle = findViewById<TextView>(R.id.homeAdminSubtitle)
        val adminStatus = findViewById<TextView>(R.id.homeAdminStatus)
        if (user.isAdmin) {
            adminSubtitle.text = getString(R.string.home_admin_unlocked, user.firstName)
            adminStatus.text = getString(R.string.home_admin_status_admin)
        } else {
            adminSubtitle.text = getString(R.string.home_admin_locked)
            adminStatus.text = getString(R.string.home_admin_status_demo)
        }

        findViewById<View>(R.id.homeAdminCard).setOnClickListener {
            startActivity(Intent(this, AdminPanelActivity::class.java))
        }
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
