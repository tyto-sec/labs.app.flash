package com.flashcompany.flashlogin.ui

import android.app.Activity
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import com.flashcompany.flashlogin.R
import com.flashcompany.flashlogin.data.AppRepository

class CatalogActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_catalog)
        bindToolbar(getString(R.string.catalog_title))

        val repository = AppRepository(this)
        val products = repository.allProducts()

        findViewById<TextView>(R.id.catalogCount).text =
            getString(R.string.catalog_count, products.size)

        val container = findViewById<LinearLayout>(R.id.catalogContainer)
        products.forEach { product ->
            ProductCards.bind(this, container, product) { selected ->
                startActivity(ProductDetailActivity.newIntent(this, selected.id))
            }
        }
    }
}
