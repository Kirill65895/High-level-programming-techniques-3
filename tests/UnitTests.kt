package lab1.tests

import kotlin.system.exitProcess
import lab1.CompositionRoot
import lab1.adapters.cli.ArgumentsParser
import lab1.adapters.cli.CliController
import lab1.adapters.cli.ExitCodeMapper
import lab1.adapters.cli.HelpPrinter
import lab1.adapters.cli.Output
import lab1.adapters.cli.ParseResult
import lab1.application.AccessRequest
import lab1.application.AccessResourceUseCase
import lab1.domain.AccessStatus
import lab1.domain.Action
import lab1.domain.PermissionPolicy
import lab1.domain.ResourcePath
import lab1.domain.Volume
import lab1.infrastructure.Sha256PasswordHasher
import lab1.infrastructure.inmemory.SeedData

private var total = 0
private var failed = 0

private fun check(name: String, condition: Boolean) {
    total++
    if (condition) {
        println("OK   $name")
    } else {
        failed++
        println("FAIL $name")
    }
}

private fun path(raw: String): ResourcePath = requireNotNull(ResourcePath.parse(raw))

private class FakeParser(private val result: ParseResult) : ArgumentsParser {
    override fun parse(args: Array<String>): ParseResult = result
}

private class CapturingOutput : Output {
    val lines = mutableListOf<String>()
    override fun print(text: String) {
        lines.add(text)
    }
}

private fun status(
    useCase: AccessResourceUseCase,
    login: String,
    password: String,
    action: String,
    resource: String,
    volume: String
): AccessStatus = useCase.execute(AccessRequest(login, password, action, resource, volume))

fun main() {
    // ---------- ResourcePath ----------
    check("ResourcePath: корректный путь A.A8B.C.f_d", ResourcePath.parse("A.A8B.C.f_d") != null)
    check("ResourcePath: имя из 20 символов допустимо", ResourcePath.parse("a".repeat(20)) != null)
    check("ResourcePath: имя из 21 символа недопустимо", ResourcePath.parse("a".repeat(21)) == null)
    check("ResourcePath: пустая строка недопустима", ResourcePath.parse("") == null)
    check("ResourcePath: пустой сегмент A..B недопустим", ResourcePath.parse("A..B") == null)
    check("ResourcePath: символ '-' недопустим", ResourcePath.parse("A.B-C") == null)
    check("ResourcePath: точка в конце недопустима", ResourcePath.parse("A.B.") == null)
    check(
        "ResourcePath: предки A.B.C",
        path("A.B.C").withAncestors().map { it.toString() } == listOf("A", "A.B", "A.B.C")
    )
    check("ResourcePath: равенство по значению", path("A.B") == path("A.B"))

    // ---------- Volume ----------
    check("Volume: 10 разбирается", Volume.parse("10") != null)
    check("Volume: 0 допустим", Volume.parse("0") != null)
    check("Volume: -1 недопустим", Volume.parse("-1") == null)
    check("Volume: abc недопустим", Volume.parse("abc") == null)
    check("Volume: 21 превышает 20", Volume.of(21).exceeds(Volume.of(20)))
    check("Volume: 20 не превышает 20", !Volume.of(20).exceeds(Volume.of(20)))

    // ---------- PermissionPolicy ----------
    val policy = PermissionPolicy()
    val grants = mapOf(path("A") to setOf(Action.READ))
    check("PermissionPolicy: право родителя наследуется", policy.isAllowed(grants, path("A.B.C"), Action.READ))
    check("PermissionPolicy: право на сам ресурс", policy.isAllowed(grants, path("A"), Action.READ))
    check("PermissionPolicy: другое действие запрещено", !policy.isAllowed(grants, path("A.B"), Action.WRITE))
    check("PermissionPolicy: другая ветка запрещена", !policy.isAllowed(grants, path("X"), Action.READ))
    check("PermissionPolicy: право потомка не действует на родителя", !policy.isAllowed(
        mapOf(path("A.B.C") to setOf(Action.EXECUTE)), path("A.B"), Action.EXECUTE
    ))
    check("PermissionPolicy: без прав доступа нет", !policy.isAllowed(emptyMap(), path("A"), Action.READ))

    // ---------- Sha256PasswordHasher ----------
    val hasher = Sha256PasswordHasher()
    val alice = SeedData.users.first { it.login == "alice" }
    check("Hasher: верный пароль", hasher.matches("qwerty", alice))
    check("Hasher: неверный пароль", !hasher.matches("wrong", alice))
    check("Hasher: хэш содержит 64 hex-символа", hasher.hash("qwerty", "s4lt_alice").length == 64)
    check("Hasher: соль влияет на хэш", hasher.hash("qwerty", "a") != hasher.hash("qwerty", "b"))

    // ---------- AccessResourceUseCase (все статусы) ----------
    val useCase = CompositionRoot.createUseCase()
    check("UseCase: успех", status(useCase, "alice", "qwerty", "read", "A.B.C", "10") == AccessStatus.SUCCESS)
    check("UseCase: неверный пароль", status(useCase, "alice", "bad", "read", "A.B.C", "10") == AccessStatus.WRONG_PASSWORD)
    check("UseCase: неверный логин", status(useCase, "nobody", "qwerty", "read", "A.B.C", "10") == AccessStatus.WRONG_LOGIN)
    check("UseCase: неизвестное действие", status(useCase, "alice", "qwerty", "delete", "A.B.C", "10") == AccessStatus.UNKNOWN_ACTION)
    check("UseCase: нет доступа", status(useCase, "bob", "12345", "read", "A.B", "10") == AccessStatus.NO_ACCESS)
    check("UseCase: несуществующий ресурс", status(useCase, "alice", "qwerty", "read", "A.Z", "10") == AccessStatus.NO_RESOURCE)
    check("UseCase: некорректный объём", status(useCase, "alice", "qwerty", "read", "A.B.C", "abc") == AccessStatus.BAD_FORMAT)
    check("UseCase: превышение объёма", status(useCase, "alice", "qwerty", "read", "A.B.C", "21") == AccessStatus.VOLUME_EXCEEDED)

    // ---------- Граничные случаи и порядок проверок ----------
    check("UseCase: объём 0 допустим", status(useCase, "alice", "qwerty", "read", "A.B.C", "0") == AccessStatus.SUCCESS)
    check("UseCase: объём равен максимуму", status(useCase, "alice", "qwerty", "read", "A.B.C", "20") == AccessStatus.SUCCESS)
    check("UseCase: отрицательный объём", status(useCase, "alice", "qwerty", "read", "A.B.C", "-5") == AccessStatus.BAD_FORMAT)
    check("UseCase: имя из 21 символа", status(useCase, "alice", "qwerty", "read", "a".repeat(21), "1") == AccessStatus.BAD_FORMAT)
    check("UseCase: пустой сегмент пути", status(useCase, "alice", "qwerty", "read", "A..B", "1") == AccessStatus.BAD_FORMAT)
    check("UseCase: право от предка (write на A.B.C)", status(useCase, "alice", "qwerty", "write", "A.B.C", "5") == AccessStatus.SUCCESS)
    check("UseCase: execute выдан только на A.B.C", status(useCase, "alice", "qwerty", "execute", "A.B", "5") == AccessStatus.NO_ACCESS)
    check("UseCase: execute на A.B.C разрешён", status(useCase, "alice", "qwerty", "execute", "A.B.C", "5") == AccessStatus.SUCCESS)
    check("Порядок: логин раньше пароля", status(useCase, "nobody", "bad", "read", "A", "1") == AccessStatus.WRONG_LOGIN)
    check("Порядок: пароль раньше действия", status(useCase, "alice", "bad", "dance", "A", "1") == AccessStatus.WRONG_PASSWORD)
    check("Порядок: действие раньше формата", status(useCase, "alice", "qwerty", "dance", "A-B", "1") == AccessStatus.UNKNOWN_ACTION)
    check("Порядок: формат раньше существования", status(useCase, "alice", "qwerty", "read", "A.Z-", "1") == AccessStatus.BAD_FORMAT)
    check("Порядок: существование раньше доступа", status(useCase, "bob", "12345", "read", "A.Z", "1") == AccessStatus.NO_RESOURCE)
    check("Порядок: доступ раньше объёма", status(useCase, "bob", "12345", "read", "A.B", "1000") == AccessStatus.NO_ACCESS)
    check("Порядок: объём проверяется последним", status(useCase, "bob", "12345", "read", "A.D", "1000") == AccessStatus.VOLUME_EXCEEDED)

    // ---------- ExitCodeMapper ----------
    val expectedCodes = mapOf(
        AccessStatus.SUCCESS to 0,
        AccessStatus.WRONG_PASSWORD to 2,
        AccessStatus.WRONG_LOGIN to 3,
        AccessStatus.UNKNOWN_ACTION to 4,
        AccessStatus.NO_ACCESS to 5,
        AccessStatus.NO_RESOURCE to 6,
        AccessStatus.BAD_FORMAT to 7,
        AccessStatus.VOLUME_EXCEEDED to 8
    )
    check("ExitCodeMapper: коды 0, 2..8", AccessStatus.values().all { ExitCodeMapper.toExitCode(it) == expectedCodes[it] })
    check("ExitCodeMapper: код справки 1", ExitCodeMapper.HELP_REQUESTED == 1)

    // ---------- CliController с подменёнными зависимостями ----------
    val helpOut = CapturingOutput()
    val helpController = CliController(FakeParser(ParseResult.HelpRequested), useCase, HelpPrinter(helpOut))
    check("CliController: справка -> код 1", helpController.run(emptyArray()) == 1)
    check("CliController: справка напечатана", helpOut.lines.size == 1 && helpOut.lines[0] == HelpPrinter.HELP_TEXT)

    val invalidOut = CapturingOutput()
    val invalidController = CliController(FakeParser(ParseResult.Invalid), useCase, HelpPrinter(invalidOut))
    check("CliController: неверный запуск -> код 1 и справка", invalidController.run(emptyArray()) == 1 && invalidOut.lines.size == 1)

    val okOut = CapturingOutput()
    val okRequest = AccessRequest("alice", "qwerty", "read", "A.B.C", "10")
    val okController = CliController(FakeParser(ParseResult.Parsed(okRequest)), useCase, HelpPrinter(okOut))
    check("CliController: успех -> код 0 и тишина", okController.run(emptyArray()) == 0 && okOut.lines.isEmpty())

    val deniedRequest = AccessRequest("alice", "qwerty", "read", "A.B.C", "21")
    val deniedController = CliController(FakeParser(ParseResult.Parsed(deniedRequest)), useCase, HelpPrinter(okOut))
    check("CliController: превышение -> код 8", deniedController.run(emptyArray()) == 8)

    println("Итого: ${total - failed}/$total")
    if (failed > 0) exitProcess(1)
}
