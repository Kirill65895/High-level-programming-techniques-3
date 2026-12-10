package lab1.application.checks

import lab1.application.AccessContext
import lab1.domain.AccessStatus

/** Один шаг проверки запроса. */
interface AccessCheck {
    /** Возвращает статус отказа или null, если проверка пройдена. */
    fun check(context: AccessContext): AccessStatus?
}
