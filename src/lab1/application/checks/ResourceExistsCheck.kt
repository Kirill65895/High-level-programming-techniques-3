package lab1.application.checks

import lab1.application.AccessContext
import lab1.application.ports.ResourceRepository
import lab1.domain.AccessStatus

class ResourceExistsCheck(private val resources: ResourceRepository) : AccessCheck {
    override fun check(context: AccessContext): AccessStatus? {
        val path = context.path ?: return AccessStatus.BAD_FORMAT
        context.resource = resources.find(path) ?: return AccessStatus.NO_RESOURCE
        return null
    }
}
