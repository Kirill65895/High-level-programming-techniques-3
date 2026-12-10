package lab1.infrastructure.inmemory

import lab1.domain.Action
import lab1.domain.Resource
import lab1.domain.ResourcePath
import lab1.domain.User
import lab1.domain.Volume

/** Данные, хранящиеся в коде (СУБД использовать нельзя). */
object SeedData {

    private fun path(raw: String): ResourcePath =
        requireNotNull(ResourcePath.parse(raw)) { "Некорректный путь в данных: $raw" }

    /** Пароли: alice - qwerty, bob - 12345. Хранится только SHA-256(соль + пароль). */
    val users: List<User> = listOf(
        User("alice", "s4lt_alice", "e723c99012295153f1d2fc5f95e22a674900f0ce4c9f288253e4bcbcb7fe9c9a"),
        User("bob", "b0b_s4lt", "7ec1d3b142fdc59c5821a0215bf24d75242e8f5b7820776802d9c3ff0566eca9")
    )

    val resources: List<Resource> = listOf(
        Resource(path("A"), Volume.of(100)),
        Resource(path("A.B"), Volume.of(50)),
        Resource(path("A.B.C"), Volume.of(20)),
        Resource(path("A.D"), Volume.of(80)),
        Resource(path("X"), Volume.of(10)),
        Resource(path("X.Y"), Volume.of(5))
    )

    /** Права: логин -> путь ресурса -> действия. Наследуются потомками. */
    val grants: Map<String, Map<ResourcePath, Set<Action>>> = mapOf(
        "alice" to mapOf(
            path("A") to setOf(Action.READ, Action.WRITE),
            path("A.B.C") to setOf(Action.EXECUTE),
            path("X") to setOf(Action.READ)
        ),
        "bob" to mapOf(
            path("A.D") to setOf(Action.READ),
            path("X.Y") to setOf(Action.READ, Action.WRITE, Action.EXECUTE)
        )
    )
}
