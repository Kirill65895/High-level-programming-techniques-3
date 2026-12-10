package lab1.application.ports

import lab1.domain.User

interface PasswordHasher {
    fun hash(password: String, salt: String): String

    fun matches(password: String, user: User): Boolean
}
