package lab1.infrastructure

import lab1.adapters.cli.Output

class ConsoleOutput : Output {
    override fun print(text: String) {
        println(text)
    }
}
