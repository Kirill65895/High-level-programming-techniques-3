package lab1.application

import lab1.application.checks.AccessCheck
import lab1.domain.AccessStatus

/**
 * Сценарий «запросить доступ к ресурсу».
 * Применяет проверки в заданном порядке и возвращает первый отказ либо SUCCESS.
 * Порядок проверок задаётся в composition root.
 */
class AccessResourceUseCase(private val checks: List<AccessCheck>) {

    fun execute(request: AccessRequest): AccessStatus {
        val context = AccessContext(request)
        for (check in checks) {
            val failure = check.check(context)
            if (failure != null) return failure
        }
        return AccessStatus.SUCCESS
    }
}
