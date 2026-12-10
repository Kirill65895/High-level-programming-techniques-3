package lab1.adapters.cli

import lab1.application.AccessResourceUseCase

/** Связывает разбор аргументов, сценарий и код возврата. Возвращает код, но не завершает процесс. */
class CliController(
    private val parser: ArgumentsParser,
    private val useCase: AccessResourceUseCase,
    private val helpPrinter: HelpPrinter
) {

    fun run(args: Array<String>): Int =
        when (val result = parser.parse(args)) {
            is ParseResult.Parsed -> ExitCodeMapper.toExitCode(useCase.execute(result.request))
            ParseResult.HelpRequested, ParseResult.Invalid -> {
                helpPrinter.print()
                ExitCodeMapper.HELP_REQUESTED
            }
        }
}
