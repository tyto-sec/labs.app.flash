package com.flashcompany.flashlogin.ui

import android.app.Activity
import android.os.Bundle
import com.flashcompany.flashlogin.R

class AboutActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)
        bindToolbar(getString(R.string.about_title))
    }
}
