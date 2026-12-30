package com.flashcompany.flashlogin.data

data class User(
    val id: Long,
    val name: String,
    val email: String,
    val role: String,
    val plan: String
) {
    val isAdmin: Boolean
        get() = role == ROLE_ADMIN

    val firstName: String
        get() = name.trim().substringBefore(' ').ifBlank { name }

    val initial: String
        get() = firstName.firstOrNull()?.uppercaseChar()?.toString() ?: "?"

    companion object {
        const val ROLE_ADMIN = "admin"
        const val ROLE_DEMO = "demo"
    }
}

data class Product(
    val id: Long,
    val name: String,
    val category: String,
    val tagline: String,
    val description: String,
    val includes: List<String>,
    val duration: String,
    val priceCents: Long,
    val badge: String?,
    val featured: Boolean
)

data class PanelStats(
    val productCount: Int,
    val accountCount: Int
)
