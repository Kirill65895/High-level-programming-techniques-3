package lab1.application

import lab1.domain.Action
import lab1.domain.Resource
import lab1.domain.ResourcePath
import lab1.domain.User
import lab1.domain.Volume

/** Состояние обработки запроса: проверки по очереди заполняют разобранные значения. */
class AccessContext(val request: AccessRequest) {
    var user: User? = null
    var action: Action? = null
    var path: ResourcePath? = null
    var volume: Volume? = null
    var resource: Resource? = null
}
