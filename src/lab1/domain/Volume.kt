package lab1.domain

/** Объём ресурса: целое неотрицательное число. */
class Volume private constructor(val value: Int) {

    fun exceeds(limit: Volume): Boolean = value > limit.value

    override fun equals(other: Any?): Boolean = other is Volume && other.value == value

    override fun hashCode(): Int = value

    override fun toString(): String = value.toString()

    companion object {
        fun of(value: Int): Volume {
            require(value >= 0) { "Volume must be non-negative: $value" }
            return Volume(value)
        }

        /** Возвращает объём или null, если строка не является неотрицательным целым числом. */
        fun parse(raw: String): Volume? {
            val number = raw.toIntOrNull() ?: return null
            return if (number >= 0) Volume(number) else null
        }
    }
}
