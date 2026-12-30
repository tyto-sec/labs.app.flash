package com.flashcompany.flashlogin.ui

import android.app.Activity
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import com.flashcompany.flashlogin.R

fun Activity.bindToolbar(
    title: CharSequence,
    showBack: Boolean = true,
    brandLogo: Boolean = false,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val back = findViewById<ImageButton>(R.id.toolbarBack)
    val titleView = findViewById<TextView>(R.id.toolbarTitle)
    val actionView = findViewById<TextView>(R.id.toolbarAction)

    titleView.text = title
    if (brandLogo) {
        titleView.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_flash_logo, 0, 0, 0)
        titleView.compoundDrawablePadding = (9 * resources.displayMetrics.density).toInt()
    }

    if (showBack) {
        back.visibility = View.VISIBLE
        back.setOnClickListener { finish() }
    } else {
        back.visibility = View.GONE
    }

    if (actionLabel != null && onAction != null) {
        actionView.visibility = View.VISIBLE
        actionView.text = actionLabel
        actionView.setOnClickListener { onAction() }
    } else {
        actionView.visibility = View.GONE
    }
}
