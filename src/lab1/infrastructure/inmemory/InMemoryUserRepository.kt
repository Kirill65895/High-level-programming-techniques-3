package lab1.infrastructure.inmemory

import lab1.application.ports.UserRepository
import lab1.domain.User

class InMemoryUserRepository(users: Collection<User>) : UserRepository {
    private val byLogin: Map<String, User> = users.associateBy { it.login }

    override fun findByLogin(login: String): User? = byLogin[login]
}
