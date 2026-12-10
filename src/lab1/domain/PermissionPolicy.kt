package lab1.domain

/**
 * Правило наследования прав: право, выданное на ресурс, действует и на всех его потомков.
 * Если права не выданы ни на сам ресурс, ни на его предков, доступа нет.
 */
class PermissionPolicy {

    fun isAllowed(grants: Map<ResourcePath, Set<Action>>, resource: ResourcePath, action: Action): Boolean =
        resource.withAncestors().any { grants[it]?.contains(action) == true }
}
