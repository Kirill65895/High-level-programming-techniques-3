#!/usr/bin/env bash
# Юнит-тесты и проверка правила зависимостей (без систем сборки).
# Запуск: ./unit-test.sh
cd "$(dirname "$0")"

CLI_JAR="lib/kotlinx-cli-jvm-0.3.6.jar"
if [ ! -f "$CLI_JAR" ]; then
    ./build.sh || exit 1
fi

mkdir -p build
# Main.kt не нужен: тесты вызывают сценарий напрямую
mapfile -t SOURCES < <(find src -name '*.kt' ! -name 'Main.kt' | sort)
kotlinc "${SOURCES[@]}" tests/UnitTests.kt -cp "$CLI_JAR" -include-runtime -d build/unit-tests.jar || exit 1

java -cp build/unit-tests.jar lab1.tests.UnitTestsKt
code=$?

# Правило зависимостей: домен и приложение не знают о CLI, java.security и консоли
if grep -rEn "import kotlinx\.cli|import java\.security|exitProcess|println" src/lab1/domain src/lab1/application; then
    echo "FAIL [архитектура] внутренние слои зависят от внешних"
    code=1
else
    echo "OK   [архитектура] domain и application не зависят от внешних слоёв"
fi

rm -rf build
exit $code
