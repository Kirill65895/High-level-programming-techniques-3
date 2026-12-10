package lab1.application.ports

import lab1.domain.Action
import lab1.domain.ResourcePath

interface PermissionRepository {
    /** Права пользователя: путь ресурса -> набор действий. Для неизвестного пользователя пусто. */
    fun findGrants(login: String): Map<ResourcePath, Set<Action>>
}
