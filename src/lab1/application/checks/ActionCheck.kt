package lab1.application.checks

import lab1.application.AccessContext
import lab1.domain.AccessStatus
import lab1.domain.Action

class ActionCheck : AccessCheck {
    override fun check(context: AccessContext): AccessStatus? {
        context.action = Action.fromFlag(context.request.action) ?: return AccessStatus.UNKNOWN_ACTION
        return null
    }
}
