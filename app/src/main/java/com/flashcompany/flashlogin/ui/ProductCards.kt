package com.flashcompany.flashlogin.ui

import android.app.Activity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.flashcompany.flashlogin.R
import com.flashcompany.flashlogin.data.Product
import com.flashcompany.flashlogin.util.formatPrice
import java.util.Locale

object ProductCards {
    private val coverBackgrounds = intArrayOf(
        R.drawable.bg_cover_1,
        R.drawable.bg_cover_2,
        R.drawable.bg_cover_3,
        R.drawable.bg_cover_4
    )

    fun bind(
        activity: Activity,
        container: LinearLayout,
        product: Product,
        onClick: (Product) -> Unit
    ) {
        val view = activity.layoutInflater.inflate(R.layout.item_product, container, false)
        val cover = view.findViewById<FrameLayout>(R.id.productCover)
        val coverLetter = view.findViewById<TextView>(R.id.productCoverLetter)
        val category = view.findViewById<TextView>(R.id.productCategory)
        val badge = view.findViewById<TextView>(R.id.productBadge)
        val name = view.findViewById<TextView>(R.id.productName)
        val tagline = view.findViewById<TextView>(R.id.productTagline)
        val price = view.findViewById<TextView>(R.id.productPrice)

        val coverIndex = ((product.id - 1) % coverBackgrounds.size).toInt()
        cover.setBackgroundResource(coverBackgrounds[coverIndex])
        coverLetter.text = product.category.take(2).uppercase(Locale.ROOT)
        category.text = product.category.uppercase(Locale.ROOT)
        name.text = product.name
        tagline.text = product.tagline
        price.text = formatPrice(product.priceCents)

        if (product.badge.isNullOrBlank()) {
            badge.visibility = View.GONE
        } else {
            badge.visibility = View.VISIBLE
            badge.text = product.badge
        }

        view.setOnClickListener { onClick(product) }
        container.addView(view)
    }
}
