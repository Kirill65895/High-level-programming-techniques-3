package lab1

import lab1.adapters.cli.CliController
import lab1.adapters.cli.HelpPrinter
import lab1.application.AccessResourceUseCase
import lab1.application.checks.ActionCheck
import lab1.application.checks.FormatCheck
import lab1.application.checks.LoginCheck
import lab1.application.checks.PasswordCheck
import lab1.application.checks.PermissionCheck
import lab1.application.checks.ResourceExistsCheck
import lab1.application.checks.VolumeLimitCheck
import lab1.domain.PermissionPolicy
import lab1.infrastructure.ConsoleOutput
import lab1.infrastructure.KotlinxCliArgumentsParser
import lab1.infrastructure.Sha256PasswordHasher
import lab1.infrastructure.inmemory.InMemoryPermissionRepository
import lab1.infrastructure.inmemory.InMemoryResourceRepository
import lab1.infrastructure.inmemory.InMemoryUserRepository
import lab1.infrastructure.inmemory.SeedData

/** Единственное место, где собираются все зависимости и задаётся порядок проверок. */
object CompositionRoot {

    fun createUseCase(): AccessResourceUseCase {
        val users = InMemoryUserRepository(SeedData.users)
        val resources = InMemoryResourceRepository(SeedData.resources)
        val permissions = InMemoryPermissionRepository(SeedData.grants)

        // Порядок важен: логин -> пароль -> действие -> формат -> ресурс -> доступ -> объём
        val checks = listOf(
            LoginCheck(users),
            PasswordCheck(Sha256PasswordHasher()),
            ActionCheck(),
            FormatCheck(),
            ResourceExistsCheck(resources),
            PermissionCheck(permissions, PermissionPolicy()),
            VolumeLimitCheck()
        )
        return AccessResourceUseCase(checks)
    }

    fun createController(): CliController =
        CliController(
            KotlinxCliArgumentsParser(),
            createUseCase(),
            HelpPrinter(ConsoleOutput())
        )
}
