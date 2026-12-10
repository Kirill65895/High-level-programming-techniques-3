package lab1.application.checks

import lab1.application.AccessContext
import lab1.domain.AccessStatus
import lab1.domain.ResourcePath
import lab1.domain.Volume

/** Проверяет формат пути ресурса и объёма. */
class FormatCheck : AccessCheck {
    override fun check(context: AccessContext): AccessStatus? {
        val path = ResourcePath.parse(context.request.resource) ?: return AccessStatus.BAD_FORMAT
        val volume = Volume.parse(context.request.volume) ?: return AccessStatus.BAD_FORMAT
        context.path = path
        context.volume = volume
        return null
    }
}
