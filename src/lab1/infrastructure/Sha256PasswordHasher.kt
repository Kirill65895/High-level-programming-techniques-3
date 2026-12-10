package lab1.infrastructure

import java.security.MessageDigest
import lab1.application.ports.PasswordHasher
import lab1.domain.User

/** Хэш пароля: SHA-256(соль + пароль), результат в hex. */
class Sha256PasswordHasher : PasswordHasher {

    override fun hash(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(salt.toByteArray(Charsets.UTF_8))
        digest.update(password.toByteArray(Charsets.UTF_8))
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    override fun matches(password: String, user: User): Boolean {
        val actual = hash(password, user.salt).toByteArray(Charsets.UTF_8)
        val expected = user.passwordHash.toByteArray(Charsets.UTF_8)
        return MessageDigest.isEqual(actual, expected)
    }
}
