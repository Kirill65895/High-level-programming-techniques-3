package lab1.adapters.cli

import lab1.domain.AccessStatus

/** Единственное место, где статусы превращаются в числовые коды процесса. */
object ExitCodeMapper {
    const val HELP_REQUESTED = 1

    fun toExitCode(status: AccessStatus): Int = when (status) {
        AccessStatus.SUCCESS -> 0
        AccessStatus.WRONG_PASSWORD -> 2
        AccessStatus.WRONG_LOGIN -> 3
        AccessStatus.UNKNOWN_ACTION -> 4
        AccessStatus.NO_ACCESS -> 5
        AccessStatus.NO_RESOURCE -> 6
        AccessStatus.BAD_FORMAT -> 7
        AccessStatus.VOLUME_EXCEEDED -> 8
    }
}
