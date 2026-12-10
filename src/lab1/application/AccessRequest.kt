package lab1.application

/** Запрос доступа в «сыром» виде: ровно то, что передал пользователь. Проверки разбирают поля сами. */
data class AccessRequest(
    val login: String,
    val password: String,
    val action: String,
    val resource: String,
    val volume: String
)
