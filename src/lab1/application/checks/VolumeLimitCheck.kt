package lab1.application.checks

import lab1.application.AccessContext
import lab1.domain.AccessStatus

class VolumeLimitCheck : AccessCheck {
    override fun check(context: AccessContext): AccessStatus? {
        val volume = context.volume ?: return AccessStatus.BAD_FORMAT
        val resource = context.resource ?: return AccessStatus.NO_RESOURCE
        return if (volume.exceeds(resource.maxVolume)) AccessStatus.VOLUME_EXCEEDED else null
    }
}
