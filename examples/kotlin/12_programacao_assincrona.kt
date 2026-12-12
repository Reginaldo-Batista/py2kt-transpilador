package examples.p12
import py2kt.runtime.*

fun main() {
    val env = Frame()
    env.set("asyncio", Module("asyncio"))
    env.set("time", Module("time"))
    env.set("consultar_fornecedor", PyFn("consultar_fornecedor", listOf<Param>(Param("nome", "", Missing), Param("tempo", "", Missing), Param("quantidade", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), true) fn1@ { env2 ->
        call(env2.get("print"), listOf<Any?>(concat(listOf<Any?>("Iniciando consulta: ", formatValue(env2.get("nome"), "")))), linkedMapOf<String,Any?>())
        awaitValue(call(attr(env2.get("asyncio"), "sleep"), listOf<Any?>(env2.get("tempo")), linkedMapOf<String,Any?>()))
        call(env2.get("print"), listOf<Any?>(concat(listOf<Any?>("Consulta finalizada: ", formatValue(env2.get("nome"), "")))), linkedMapOf<String,Any?>())
        return@fn1 pyDict(listOf<Pair<Any?,Any?>>(("fornecedor" to env2.get("nome")), ("quantidade" to env2.get("quantidade"))))
        null
    })
    env.set("main", PyFn("main", listOf<Param>(), env, setOf<String>("fim", "inicio", "resultado", "resultados", "total_produtos"), setOf<String>(), setOf<String>(), true) fn3@ { env4 ->
        call(env4.get("print"), listOf<Any?>("=== CONSULTA DE ESTOQUES ==="), linkedMapOf<String,Any?>())
        env4.set("inicio", call(attr(env4.get("time"), "perf_counter"), listOf<Any?>(), linkedMapOf<String,Any?>()))
        env4.set("resultados", awaitValue(call(attr(env4.get("asyncio"), "gather"), listOf<Any?>(call(env4.get("consultar_fornecedor"), listOf<Any?>("Fornecedor A", intLiteral("3"), intLiteral("50")), linkedMapOf<String,Any?>()), call(env4.get("consultar_fornecedor"), listOf<Any?>("Fornecedor B", intLiteral("2"), intLiteral("30")), linkedMapOf<String,Any?>()), call(env4.get("consultar_fornecedor"), listOf<Any?>("Fornecedor C", intLiteral("1"), intLiteral("80")), linkedMapOf<String,Any?>())), linkedMapOf<String,Any?>())))
        env4.set("fim", call(attr(env4.get("time"), "perf_counter"), listOf<Any?>(), linkedMapOf<String,Any?>()))
        env4.set("total_produtos", call(env4.get("sum"), listOf<Any?>(run { val env5 = Frame(env4, setOf<String>("resultado")); val result7 = mutableListOf<Any?>(); for (item6 in iterable(env4.get("resultados"))) { env5.set("resultado", item6); result7.add(index(env5.get("resultado"), "quantidade")) }; result7 }), linkedMapOf<String,Any?>()))
        call(env4.get("print"), listOf<Any?>("\n=== RESULTADOS ==="), linkedMapOf<String,Any?>())
        for (v8 in iterable(env4.get("resultados"))) {
            env4.set("resultado", v8)
            call(env4.get("print"), listOf<Any?>(concat(listOf<Any?>(concat(listOf<Any?>(formatValue(index(env4.get("resultado"), "fornecedor"), ""), ": ")), concat(listOf<Any?>(formatValue(index(env4.get("resultado"), "quantidade"), ""), " unidades"))))), linkedMapOf<String,Any?>())
        }
        call(env4.get("print"), listOf<Any?>(concat(listOf<Any?>("\nEstoque total: ", formatValue(env4.get("total_produtos"), "")))), linkedMapOf<String,Any?>())
        call(env4.get("print"), listOf<Any?>(concat(listOf<Any?>("Tempo de execução: ", formatValue(bin("-", env4.get("fim"), env4.get("inicio")), ".2f"), " segundos"))), linkedMapOf<String,Any?>())
        null
    })
    call(attr(env.get("asyncio"), "run"), listOf<Any?>(call(env.get("main"), listOf<Any?>(), linkedMapOf<String,Any?>())), linkedMapOf<String,Any?>())
}
