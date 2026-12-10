package lab1.application.checks

import lab1.application.AccessContext
import lab1.application.ports.PasswordHasher
import lab1.domain.AccessStatus

class PasswordCheck(private val hasher: PasswordHasher) : AccessCheck {
    override fun check(context: AccessContext): AccessStatus? {
        val user = context.user ?: return AccessStatus.WRONG_LOGIN
        return if (hasher.matches(context.request.password, user)) null else AccessStatus.WRONG_PASSWORD
    }
}
