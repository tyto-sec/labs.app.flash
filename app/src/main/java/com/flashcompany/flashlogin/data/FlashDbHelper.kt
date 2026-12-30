package com.flashcompany.flashlogin.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.io.File
import java.io.FileOutputStream

class FlashDbHelper private constructor(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    DB_NAME,
    null,
    DB_VERSION
) {
    private val appContext = context.applicationContext
    private val databaseFile: File = appContext.getDatabasePath(DB_NAME)

    @Synchronized
    private fun ensureSeeded() {
        if (databaseFile.exists() && databaseFile.length() > 0L) {
            return
        }

        val parent = databaseFile.parentFile
        if (parent != null && !parent.exists()) {
            parent.mkdirs()
        }

        val tempFile = File(parent, "$DB_NAME.seed")
        appContext.assets.open(DB_NAME).use { input ->
            FileOutputStream(tempFile).use { output ->
                input.copyTo(output)
                output.fd.sync()
            }
        }

        if (databaseFile.exists()) {
            databaseFile.delete()
        }
        if (!tempFile.renameTo(databaseFile)) {
            tempFile.copyTo(databaseFile, overwrite = true)
            tempFile.delete()
        }
    }

    override fun getReadableDatabase(): SQLiteDatabase {
        ensureSeeded()
        return super.getReadableDatabase()
    }

    override fun getWritableDatabase(): SQLiteDatabase {
        ensureSeeded()
        return super.getWritableDatabase()
    }

    override fun onCreate(db: SQLiteDatabase) {
        throw IllegalStateException("Banco base ausente em assets/$DB_NAME")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        throw IllegalStateException("Atualizacao de banco nao suportada: $oldVersion -> $newVersion")
    }

    companion object {
        const val DB_NAME = "flashlogin.db"
        const val DB_VERSION = 1

        const val TABLE_USERS = "users"
        const val TABLE_PRODUCTS = "products"
        const val TABLE_VAULT = "vault"

        const val COL_ID = "id"
        const val COL_NAME = "name"
        const val COL_EMAIL = "email"
        const val COL_PASSWORD = "password"
        const val COL_ROLE = "role"
        const val COL_PLAN = "plan"
        const val COL_ACTIVE = "active"

        const val COL_CATEGORY = "category"
        const val COL_TAGLINE = "tagline"
        const val COL_DESCRIPTION = "description"
        const val COL_INCLUDES = "includes"
        const val COL_DURATION = "duration"
        const val COL_PRICE_CENTS = "price_cents"
        const val COL_BADGE = "badge"
        const val COL_FEATURED = "featured"

        @Volatile
        private var instance: FlashDbHelper? = null

        fun getInstance(context: Context): FlashDbHelper {
            return instance ?: synchronized(this) {
                instance ?: FlashDbHelper(context).also { instance = it }
            }
        }
    }
}
