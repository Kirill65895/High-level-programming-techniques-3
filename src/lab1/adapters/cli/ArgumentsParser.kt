package lab1.adapters.cli

import lab1.application.AccessRequest

/** Результат разбора аргументов командной строки. */
sealed class ParseResult {
    data class Parsed(val request: AccessRequest) : ParseResult()
    object HelpRequested : ParseResult()
    object Invalid : ParseResult()
}

interface ArgumentsParser {
    fun parse(args: Array<String>): ParseResult
}
