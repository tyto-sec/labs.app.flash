package com.flashcompany.flashlogin.data

import android.content.Context
import android.database.Cursor

class AppRepository(context: Context) {
    private val helper = FlashDbHelper.getInstance(context)

    fun authenticate(email: String, password: String): User? {
        val sql = buildLoginQuery(email, password)
        helper.readableDatabase.rawQuery(sql, null).use { cursor ->
            if (!cursor.moveToFirst()) {
                return null
            }
            return cursor.toUser()
        }
    }

    private fun buildLoginQuery(email: String, password: String): String {
        return "SELECT id, name, email, role, plan FROM ${FlashDbHelper.TABLE_USERS} " +
            "WHERE ${FlashDbHelper.COL_EMAIL} = '$email' COLLATE NOCASE " +
            "AND ${FlashDbHelper.COL_PASSWORD} = '$password' " +
            "INTERSECT " +
            "SELECT id, name, email, role, plan FROM ${FlashDbHelper.TABLE_USERS} " +
            "WHERE ${FlashDbHelper.COL_ACTIVE} IS 1 AND ${FlashDbHelper.COL_ROLE} GLOB '*'"
    }

    fun featuredProducts(): List<Product> {
        return queryProducts("WHERE ${FlashDbHelper.COL_FEATURED} = 1 ORDER BY ${FlashDbHelper.COL_ID}")
    }

    fun allProducts(): List<Product> {
        return queryProducts("ORDER BY ${FlashDbHelper.COL_ID}")
    }

    fun productById(id: Long): Product? {
        val sql = "SELECT id, name, category, tagline, description, includes, duration, price_cents, badge, featured " +
            "FROM ${FlashDbHelper.TABLE_PRODUCTS} WHERE ${FlashDbHelper.COL_ID} = ? LIMIT 1"
        helper.readableDatabase.rawQuery(sql, arrayOf(id.toString())).use { cursor ->
            if (!cursor.moveToFirst()) {
                return null
            }
            return cursor.toProduct()
        }
    }

    fun readFlag(): String? {
        val sql = "SELECT value FROM ${FlashDbHelper.TABLE_VAULT} WHERE key = 'flag' LIMIT 1"
        helper.readableDatabase.rawQuery(sql, null).use { cursor ->
            if (!cursor.moveToFirst()) {
                return null
            }
            return cursor.getString(0)
        }
    }

    fun panelStats(): PanelStats {
        val products = scalarCount("SELECT COUNT(*) FROM ${FlashDbHelper.TABLE_PRODUCTS}")
        val accounts = scalarCount(
            "SELECT COUNT(*) FROM ${FlashDbHelper.TABLE_USERS} WHERE ${FlashDbHelper.COL_ACTIVE} IS 1"
        )
        return PanelStats(products, accounts)
    }

    private fun queryProducts(tail: String): List<Product> {
        val sql = "SELECT id, name, category, tagline, description, includes, duration, price_cents, badge, featured " +
            "FROM ${FlashDbHelper.TABLE_PRODUCTS} $tail"
        val products = ArrayList<Product>()
        helper.readableDatabase.rawQuery(sql, null).use { cursor ->
            while (cursor.moveToNext()) {
                products.add(cursor.toProduct())
            }
        }
        return products
    }

    private fun scalarCount(sql: String): Int {
        helper.readableDatabase.rawQuery(sql, null).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    private fun Cursor.toUser(): User {
        return User(
            id = getLong(getColumnIndexOrThrow(FlashDbHelper.COL_ID)),
            name = getString(getColumnIndexOrThrow(FlashDbHelper.COL_NAME)),
            email = getString(getColumnIndexOrThrow(FlashDbHelper.COL_EMAIL)),
            role = getString(getColumnIndexOrThrow(FlashDbHelper.COL_ROLE)),
            plan = getString(getColumnIndexOrThrow(FlashDbHelper.COL_PLAN))
        )
    }

    private fun Cursor.toProduct(): Product {
        val badgeIndex = getColumnIndexOrThrow(FlashDbHelper.COL_BADGE)
        val badge = if (isNull(badgeIndex)) null else getString(badgeIndex)
        val includesRaw = getString(getColumnIndexOrThrow(FlashDbHelper.COL_INCLUDES))
        val includes = includesRaw.split('\n').map { it.trim() }.filter { it.isNotEmpty() }
        return Product(
            id = getLong(getColumnIndexOrThrow(FlashDbHelper.COL_ID)),
            name = getString(getColumnIndexOrThrow(FlashDbHelper.COL_NAME)),
            category = getString(getColumnIndexOrThrow(FlashDbHelper.COL_CATEGORY)),
            tagline = getString(getColumnIndexOrThrow(FlashDbHelper.COL_TAGLINE)),
            description = getString(getColumnIndexOrThrow(FlashDbHelper.COL_DESCRIPTION)),
            includes = includes,
            duration = getString(getColumnIndexOrThrow(FlashDbHelper.COL_DURATION)),
            priceCents = getLong(getColumnIndexOrThrow(FlashDbHelper.COL_PRICE_CENTS)),
            badge = badge,
            featured = getInt(getColumnIndexOrThrow(FlashDbHelper.COL_FEATURED)) == 1
        )
    }
}
