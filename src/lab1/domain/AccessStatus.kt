package lab1.domain

/** Результат запроса доступа. Не знает о числовых кодах процесса. */
enum class AccessStatus {
    SUCCESS,
    WRONG_PASSWORD,
    WRONG_LOGIN,
    UNKNOWN_ACTION,
    NO_ACCESS,
    NO_RESOURCE,
    BAD_FORMAT,
    VOLUME_EXCEEDED
}
