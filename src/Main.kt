package lab1

import kotlin.system.exitProcess

fun main(args: Array<String>) {
    exitProcess(CompositionRoot.createController().run(args))
}
