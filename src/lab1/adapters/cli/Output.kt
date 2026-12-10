package lab1.adapters.cli

/** Абстракция вывода текста (в тестах подменяется). */
interface Output {
    fun print(text: String)
}
