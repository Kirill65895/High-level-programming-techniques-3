package lab1.application.checks

import lab1.application.AccessContext
import lab1.application.ports.UserRepository
import lab1.domain.AccessStatus

class LoginCheck(private val users: UserRepository) : AccessCheck {
    override fun check(context: AccessContext): AccessStatus? {
        context.user = users.findByLogin(context.request.login) ?: return AccessStatus.WRONG_LOGIN
        return null
    }
}
