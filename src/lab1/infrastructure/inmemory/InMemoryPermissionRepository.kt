package lab1.infrastructure.inmemory

import lab1.application.ports.PermissionRepository
import lab1.domain.Action
import lab1.domain.ResourcePath

class InMemoryPermissionRepository(
    private val grants: Map<String, Map<ResourcePath, Set<Action>>>
) : PermissionRepository {

    override fun findGrants(login: String): Map<ResourcePath, Set<Action>> = grants[login] ?: emptyMap()
}
