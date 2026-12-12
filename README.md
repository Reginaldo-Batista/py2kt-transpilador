# Py2Kt — transpilador Python → Kotlin/JVM

Use Python 3.10+, Kotlin/JVM 1.9+ e JDK 17+, com `python`, `kotlinc` e `java` no `PATH`.

## Executar

Na raiz do projeto, execute os comandos em ordem.

```sh
python -m src.main examples/python/07_expressoes_operadores.py -o build/programa.kt
kotlinc runtime/PythonRuntime.kt build/programa.kt -include-runtime -d build/programa.jar
java -jar build/programa.jar
```

## Testar

```sh
python -m unittest tests.test_frontend -v
python -m tests.validate_examples
```

O segundo comando regenera as traduções em `examples/kotlin/` e compara as execuções em Python e Kotlin.

Para rodar a validação automatizada no Windows, o Python precisa localizar `kotlinc.exe` e a JVM deve emitir a saída em UTF-8.
