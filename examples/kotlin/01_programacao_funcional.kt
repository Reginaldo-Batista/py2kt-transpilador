package examples.p01
import py2kt.runtime.*

fun main() {
    val env = Frame()
    env.set("reduce", importName("functools", "reduce"))
    env.set("produtos", pyList(listOf<Any?>(pyDict(listOf<Pair<Any?,Any?>>(("nome" to "Teclado"), ("preco" to floatLiteral("150.00")))), pyDict(listOf<Pair<Any?,Any?>>(("nome" to "Mouse"), ("preco" to floatLiteral("80.00")))), pyDict(listOf<Pair<Any?,Any?>>(("nome" to "Monitor"), ("preco" to floatLiteral("900.00")))), pyDict(listOf<Pair<Any?,Any?>>(("nome" to "Mousepad"), ("preco" to floatLiteral("40.00")))), pyDict(listOf<Pair<Any?,Any?>>(("nome" to "Headset"), ("preco" to floatLiteral("250.00")))))))
    env.set("aplicar_desconto", PyFn("aplicar_desconto", listOf<Param>(Param("preco", "", Missing), Param("percentual", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn1@ { env2 ->
        return@fn1 bin("*", env2.get("preco"), bin("-", intLiteral("1"), bin("/", env2.get("percentual"), intLiteral("100"))))
        null
    })
    env.set("processar_produtos", PyFn("processar_produtos", listOf<Param>(Param("lista", "", Missing), Param("operacao", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn3@ { env4 ->
        return@fn3 call(env4.get("list"), listOf<Any?>(call(env4.get("map"), listOf<Any?>(env4.get("operacao"), env4.get("lista")), linkedMapOf<String,Any?>())), linkedMapOf<String,Any?>())
        null
    })
    env.set("produtos_desconto", call(env.get("processar_produtos"), listOf<Any?>(env.get("produtos"), PyFn("<lambda>", listOf<Param>(Param("produto", "", Missing)), env, emptySet(), emptySet(), emptySet(), false) { env5 -> pyDict(listOf<Pair<Any?,Any?>>(("nome" to index(env5.get("produto"), "nome")), ("preco" to call(env5.get("aplicar_desconto"), listOf<Any?>(index(env5.get("produto"), "preco"), intLiteral("10")), linkedMapOf<String,Any?>())))) }), linkedMapOf<String,Any?>()))
    env.set("produtos_caros", call(env.get("list"), listOf<Any?>(call(env.get("filter"), listOf<Any?>(PyFn("<lambda>", listOf<Param>(Param("produto", "", Missing)), env, emptySet(), emptySet(), emptySet(), false) { env6 -> compareChain(index(env6.get("produto"), "preco"), listOf<Pair<String,()->Any?>>((">" to { intLiteral("100") }))) }, env.get("produtos_desconto")), linkedMapOf<String,Any?>())), linkedMapOf<String,Any?>()))
    env.set("faturamento", call(env.get("reduce"), listOf<Any?>(PyFn("<lambda>", listOf<Param>(Param("total", "", Missing), Param("produto", "", Missing)), env, emptySet(), emptySet(), emptySet(), false) { env7 -> bin("+", env7.get("total"), index(env7.get("produto"), "preco")) }, env.get("produtos_desconto"), intLiteral("0")), linkedMapOf<String,Any?>()))
    call(env.get("print"), listOf<Any?>("=== RELATÓRIO DE VENDAS ==="), linkedMapOf<String,Any?>())
    for (v8 in iterable(env.get("produtos_desconto"))) {
        env.set("produto", v8)
        call(env.get("print"), listOf<Any?>(concat(listOf<Any?>(formatValue(index(env.get("produto"), "nome"), ""), ": R\$ ", formatValue(index(env.get("produto"), "preco"), ".2f")))), linkedMapOf<String,Any?>())
    }
    call(env.get("print"), listOf<Any?>("\nProdutos acima de R\$ 100:"), linkedMapOf<String,Any?>())
    for (v9 in iterable(env.get("produtos_caros"))) {
        env.set("produto", v9)
        call(env.get("print"), listOf<Any?>(index(env.get("produto"), "nome")), linkedMapOf<String,Any?>())
    }
    call(env.get("print"), listOf<Any?>(concat(listOf<Any?>("\nFaturamento total: R\$ ", formatValue(env.get("faturamento"), ".2f")))), linkedMapOf<String,Any?>())
}
