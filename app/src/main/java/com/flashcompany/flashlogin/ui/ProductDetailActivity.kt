package com.flashcompany.flashlogin.ui

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.flashcompany.flashlogin.R
import com.flashcompany.flashlogin.data.AppRepository
import com.flashcompany.flashlogin.util.formatPrice
import java.util.Locale

class ProductDetailActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)
        bindToolbar(getString(R.string.detail_title))

        val repository = AppRepository(this)
        val productId = intent.getLongExtra(EXTRA_PRODUCT_ID, -1L)
        val product = repository.productById(productId)
        if (product == null) {
            Toast.makeText(this, R.string.detail_not_found, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        findViewById<TextView>(R.id.detailCategoryChip).text = product.category.uppercase(Locale.ROOT)

        val badge = findViewById<TextView>(R.id.detailBadge)
        if (product.badge.isNullOrBlank()) {
            badge.visibility = View.GONE
        } else {
            badge.visibility = View.VISIBLE
            badge.text = product.badge
        }

        findViewById<TextView>(R.id.detailName).text = product.name
        findViewById<TextView>(R.id.detailTagline).text = product.tagline
        findViewById<TextView>(R.id.detailPrice).text = formatPrice(product.priceCents)
        findViewById<TextView>(R.id.detailDurationChip).text = product.duration
        findViewById<TextView>(R.id.detailDuration).text = product.duration
        findViewById<TextView>(R.id.detailDescription).text = product.description

        val includesContainer = findViewById<LinearLayout>(R.id.detailIncludesContainer)
        product.includes.forEach { item ->
            val row = layoutInflater.inflate(R.layout.item_include, includesContainer, false)
            row.findViewById<TextView>(R.id.includeText).text = item
            includesContainer.addView(row)
        }

        findViewById<Button>(R.id.detailBookButton).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(R.string.detail_booked_title)
                .setMessage(R.string.detail_booked_message)
                .setPositiveButton(R.string.detail_booked_ok, null)
                .show()
        }
    }

    companion object {
        private const val EXTRA_PRODUCT_ID = "product_id"

        fun newIntent(context: Context, productId: Long): Intent {
            return Intent(context, ProductDetailActivity::class.java)
                .putExtra(EXTRA_PRODUCT_ID, productId)
        }
    }
}
