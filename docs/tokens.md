# Tokens reconhecidos

O scanner `src/lexer.py` retorna objetos `Token(kind, value, line, column)`; linha e coluna começam em 1. Os operadores e palavras-chave usam o próprio lexema como `kind`.

| Token | Padrão ou lexema | Exemplo |
|---|---|---|
| IDENTIFIER | `[^\W\d]\w*` (Unicode) | `preco_unitario` |
| INTEGER | dígitos decimais | `120` |
| FLOAT | ponto decimal e/ou expoente | `8.5`, `.5`, `1e3` |
| BINARY_INTEGER | `0[bB][01]+` | `0b1010` |
| IMAGINARY | sufixo `j` ou `J` após número decimal | `4j` |
| STRING | aspas simples ou duplas, escapes | `"Ana"` |
| RAW_STRING | prefixo `r` ou `R` | `r"PROD-\d{3}"` |
| FSTRING | prefixo `f` ou `F` | `f"{valor:.2f}"` |
| True / False | literais booleanos | `True` |
| None | literal nulo | `None` |
| NEWLINE | fim de linha lógica | quebra fora de delimitadores |
| INDENT | aumento da indentação | início do bloco |
| DEDENT | retorno a nível anterior | fim do bloco |
| EOF | fim do arquivo | sintético |

## Palavras reservadas

`if elif else while for in break continue pass def return lambda global nonlocal class and or not is try except raise finally import from as with async await True False None`

`match` e `case` são identificadores no Lexer e palavras contextuais no Parser. O curinga `_` também é identificador. `print`, `input`, `int`, `float`, `str`, `bool`, `len`, `sum`, `range`, `map`, `filter`, `list`, `set`, `type` e `isinstance` são identificadores; seus comportamentos são definidos pelo runtime.

## Operadores e delimitadores

| Categoria | Lexemas |
|---|---|
| Aritméticos | `+ - * / // % **` |
| Atribuição | `= += -= *= /=` |
| Relacionais | `== != < > <= >=` |
| Bit a bit | `& \| ^ ~ << >>` |
| Tipo de retorno | `->` |
| Delimitadores | `( ) [ ] { } : , . @` |

## Algoritmo do scanner

1. Leia cada linha e ignore comentários/linhas vazias sem emitir quebra lógica.
2. Fora de parênteses, colchetes e chaves, compare a indentação com o topo da pilha (inicialmente 0). Empilhe e emita INDENT, ou desempilhe emitindo DEDENT até alcançar o nível anterior.
3. Percorra caracteres: espaços, comentários, strings, números, identificadores/palavras reservadas e operadores, nessa ordem. Para operadores, selecione o maior lexema primeiro.
4. Registre os delimitadores em uma pilha; valide o pareamento. Emita NEWLINE somente ao final de uma linha lógica.
5. Ao final, emita todos os DEDENT pendentes e EOF. Erros incluem caractere não reconhecido, string ou delimitador não encerrado, indentação inconsistente e tabulação inicial.

Strings são limitadas a uma linha física, com escapes simples. F-strings são divididas pelo Parser, e cada expressão interna volta a passar pelo scanner e pelo parser manual. O lexer não utiliza `tokenize`, `ast` ou geradores automáticos.
