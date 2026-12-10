package lab1.domain

/** Действие над ресурсом. */
enum class Action(val flag: String) {
    READ("read"),
    WRITE("write"),
    EXECUTE("execute");

    companion object {
        /** Возвращает действие по флагу из командной строки или null, если действие неизвестно. */
        fun fromFlag(flag: String): Action? = values().firstOrNull { it.flag == flag }
    }
}
