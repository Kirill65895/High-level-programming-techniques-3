package lab1.domain

/** Пользователь. Пароль хранится только в виде хэша с солью. */
data class User(val login: String, val salt: String, val passwordHash: String)
