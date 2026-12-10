package lab1.infrastructure

import kotlinx.cli.ArgParser
import kotlinx.cli.ArgType
import lab1.adapters.cli.ArgumentsParser
import lab1.adapters.cli.ParseResult
import lab1.application.AccessRequest

/** Разбор аргументов на основе kotlinx-cli. */
class KotlinxCliArgumentsParser : ArgumentsParser {

    override fun parse(args: Array<String>): ParseResult {
        if (args.any { it == "-h" || it == "--help" }) return ParseResult.HelpRequested

        val parser = ArgParser("app")
        val login by parser.option(ArgType.String, "login", "l", "Логин")
        val password by parser.option(ArgType.String, "password", "p", "Пароль")
        val action by parser.option(ArgType.String, "action", "a", "Действие")
        val resource by parser.option(ArgType.String, "resource", "r", "Путь до ресурса")
        val volume by parser.option(ArgType.String, "volume", "v", "Объем")

        try {
            parser.parse(args)
        } catch (e: RuntimeException) {
            return ParseResult.Invalid
        }

        val loginValue = login ?: return ParseResult.Invalid
        val passwordValue = password ?: return ParseResult.Invalid
        val actionValue = action ?: return ParseResult.Invalid
        val resourceValue = resource ?: return ParseResult.Invalid
        val volumeValue = volume ?: return ParseResult.Invalid

        return ParseResult.Parsed(
            AccessRequest(loginValue, passwordValue, actionValue, resourceValue, volumeValue)
        )
    }
}
