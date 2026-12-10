package lab1.domain

/**
 * Путь до ресурса: имена из [A-Za-z0-9_] длиной 1..20, разделённые точками (например, A.A8B.C.f_d).
 * Экземпляр можно получить только через [parse], поэтому он всегда корректен.
 */
class ResourcePath private constructor(val value: String) {

    /** Сам путь и все его предки: для A.B.C это [A, A.B, A.B.C]. */
    fun withAncestors(): List<ResourcePath> {
        val parts = value.split(SEPARATOR)
        return (1..parts.size).map { ResourcePath(parts.take(it).joinToString(SEPARATOR)) }
    }

    override fun equals(other: Any?): Boolean = other is ResourcePath && other.value == value

    override fun hashCode(): Int = value.hashCode()

    override fun toString(): String = value

    companion object {
        private const val SEPARATOR = "."
        private val FORMAT = Regex("^[A-Za-z0-9_]{1,20}(\\.[A-Za-z0-9_]{1,20})*$")

        /** Возвращает путь или null, если формат некорректен. */
        fun parse(raw: String): ResourcePath? = if (FORMAT.matches(raw)) ResourcePath(raw) else null
    }
}
