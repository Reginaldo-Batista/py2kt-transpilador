# Py2Kt — transpilador Python → Kotlin/JVM

Use Python 3.10+, Kotlin/JVM 1.9+ e JDK 17+, com `python`, `kotlinc` e `java` no `PATH`.

## Transpilar

O Py2Kt aceita arquivos `.py` e `.txt` com código Python salvo em UTF-8 sem BOM. Na raiz do projeto, escolha o comando conforme a extensão do arquivo. A opção `-o` define o caminho do arquivo Kotlin gerado.

Use o exemplo Python do repositório para testar.

```sh
python -m src.main examples/python/07_expressoes_operadores.py -o build/programa.kt
```

Para usar um arquivo de texto, substitua `meu_programa.txt` pelo caminho do seu arquivo.

```sh
python -m src.main meu_programa.txt -o build/programa.kt
```

## Compilar e executar

Depois de gerar `build/programa.kt`, compile e execute o programa na raiz do projeto.

```sh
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
