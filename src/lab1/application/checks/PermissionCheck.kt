package lab1.application.checks

import lab1.application.AccessContext
import lab1.application.ports.PermissionRepository
import lab1.domain.AccessStatus
import lab1.domain.PermissionPolicy

class PermissionCheck(
    private val permissions: PermissionRepository,
    private val policy: PermissionPolicy
) : AccessCheck {
    override fun check(context: AccessContext): AccessStatus? {
        val user = context.user ?: return AccessStatus.WRONG_LOGIN
        val action = context.action ?: return AccessStatus.UNKNOWN_ACTION
        val path = context.path ?: return AccessStatus.BAD_FORMAT
        val grants = permissions.findGrants(user.login)
        return if (policy.isAllowed(grants, path, action)) null else AccessStatus.NO_ACCESS
    }
}
