package lab1.application.ports

import lab1.domain.User

interface UserRepository {
    fun findByLogin(login: String): User?
}
