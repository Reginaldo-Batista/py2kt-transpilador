package examples.p15
import py2kt.runtime.*

fun main() {
    val env = Frame()
    env.set("re", Module("re"))
    env.set("dataclass", importName("dataclasses", "dataclass"))
    env.set("reduce", importName("functools", "reduce"))
    val cls1 = Frame(env)
    env.set("Produto", makeClass("Produto", listOf<Any?>(), cls1.values, listOf<String>("nome", "preco", "estoque"), setOf<String>(), true))
    val cls2 = Frame(env)
    cls2.set("__init__", PyFn("__init__", listOf<Param>(Param("self", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn3@ { env4 ->
        setAttr(env4.get("self"), "__produtos", pyDict(listOf<Pair<Any?,Any?>>()))
        setAttr(env4.get("self"), "__eventos", pyList(listOf<Any?>()))
        null
    })
    cls2.set("cadastrar_produto", PyFn("cadastrar_produto", listOf<Param>(Param("self", "", Missing), Param("codigo", "", Missing), Param("produto", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn5@ { env6 ->
        setIndex(attr(env6.get("self"), "__produtos"), env6.get("codigo"), env6.get("produto"))
        null
    })
    cls2.set("registrar_evento", PyFn("registrar_evento", listOf<Param>(Param("self", "", Missing), Param("funcao", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn7@ { env8 ->
        call(attr(attr(env8.get("self"), "__eventos"), "append"), listOf<Any?>(env8.get("funcao")), linkedMapOf<String,Any?>())
        null
    })
    cls2.set("emitir_evento", PyFn("emitir_evento", listOf<Param>(Param("self", "", Missing), Param("mensagem", "", Missing)), env, setOf<String>("funcao"), setOf<String>(), setOf<String>(), false) fn9@ { env10 ->
        for (v11 in iterable(attr(env10.get("self"), "__eventos"))) {
            env10.set("funcao", v11)
            call(env10.get("funcao"), listOf<Any?>(env10.get("mensagem")), linkedMapOf<String,Any?>())
        }
        null
    })
    cls2.set("consultar_produto", PyFn("consultar_produto", listOf<Param>(Param("self", "", Missing), Param("codigo", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn12@ { env13 ->
        return@fn12 call(attr(attr(env13.get("self"), "__produtos"), "get"), listOf<Any?>(env13.get("codigo")), linkedMapOf<String,Any?>())
        null
    })
    cls2.set("realizar_compra", PyFn("realizar_compra", listOf<Param>(Param("self", "", Missing), Param("codigo", "", Missing), Param("quantidade", "", Missing)), env, setOf<String>("desconto", "produto", "subtotal", "total"), setOf<String>(), setOf<String>(), false) fn14@ { env15 ->
        env15.set("produto", call(attr(env15.get("self"), "consultar_produto"), listOf<Any?>(env15.get("codigo")), linkedMapOf<String,Any?>()))
        if (truth(compareChain(env15.get("produto"), listOf<Pair<String,()->Any?>>(("is" to { null }))))) {
            throw asError(call(env15.get("ValueError"), listOf<Any?>("Produto inexistente."), linkedMapOf<String,Any?>()))
        }
        if (truth(compareChain(env15.get("quantidade"), listOf<Pair<String,()->Any?>>(("<=" to { intLiteral("0") }))))) {
            throw asError(call(env15.get("ValueError"), listOf<Any?>("Quantidade inválida."), linkedMapOf<String,Any?>()))
        }
        if (truth(compareChain(env15.get("quantidade"), listOf<Pair<String,()->Any?>>((">" to { attr(env15.get("produto"), "estoque") }))))) {
            throw asError(call(env15.get("ValueError"), listOf<Any?>("Estoque insuficiente."), linkedMapOf<String,Any?>()))
        }
        env15.set("subtotal", bin("*", attr(env15.get("produto"), "preco"), env15.get("quantidade")))
        env15.set("desconto", call(env15.get("calcular_desconto"), listOf<Any?>(env15.get("subtotal")), linkedMapOf<String,Any?>()))
        env15.set("total", bin("-", env15.get("subtotal"), env15.get("desconto")))
        val v16 = env15.get("produto")
        setAttr(v16, "estoque", bin("-", attr(v16, "estoque"), env15.get("quantidade")))
        call(attr(env15.get("self"), "emitir_evento"), listOf<Any?>(concat(listOf<Any?>("Venda realizada: ", formatValue(attr(env15.get("produto"), "nome"), "")))), linkedMapOf<String,Any?>())
        return@fn14 env15.get("total")
        null
    })
    env.set("Loja", makeClass("Loja", listOf<Any?>(), cls2.values, listOf<String>(), setOf<String>(), false))
    env.set("calcular_desconto", PyFn("calcular_desconto", listOf<Param>(Param("valor", "", Missing)), env, setOf<String>("percentual"), setOf<String>(), setOf<String>(), false) fn17@ { env18 ->
        env18.set("percentual", (if (truth(compareChain(env18.get("valor"), listOf<Pair<String,()->Any?>>((">=" to { intLiteral("500") }))))) floatLiteral("0.10") else floatLiteral("0.05")))
        return@fn17 bin("*", env18.get("valor"), env18.get("percentual"))
        null
    })
    env.set("validar_codigo", PyFn("validar_codigo", listOf<Param>(Param("codigo", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn19@ { env20 ->
        return@fn19 call(env20.get("bool"), listOf<Any?>(call(attr(env20.get("re"), "fullmatch"), listOf<Any?>("PROD-\\d{3}", env20.get("codigo")), linkedMapOf<String,Any?>())), linkedMapOf<String,Any?>())
        null
    })
    env.set("notificar_venda", PyFn("notificar_venda", listOf<Param>(Param("mensagem", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn21@ { env22 ->
        call(env22.get("print"), listOf<Any?>("NOTIFICAÇÃO:", env22.get("mensagem")), linkedMapOf<String,Any?>())
        null
    })
    env.set("loja", call(env.get("Loja"), listOf<Any?>(), linkedMapOf<String,Any?>()))
    call(attr(env.get("loja"), "registrar_evento"), listOf<Any?>(env.get("notificar_venda")), linkedMapOf<String,Any?>())
    call(attr(env.get("loja"), "cadastrar_produto"), listOf<Any?>("PROD-001", call(env.get("Produto"), listOf<Any?>("Teclado", intLiteral("150"), intLiteral("10")), linkedMapOf<String,Any?>())), linkedMapOf<String,Any?>())
    call(attr(env.get("loja"), "cadastrar_produto"), listOf<Any?>("PROD-002", call(env.get("Produto"), listOf<Any?>("Monitor", intLiteral("900"), intLiteral("5")), linkedMapOf<String,Any?>())), linkedMapOf<String,Any?>())
    call(attr(env.get("loja"), "cadastrar_produto"), listOf<Any?>("PROD-003", call(env.get("Produto"), listOf<Any?>("Mouse", intLiteral("80"), intLiteral("20")), linkedMapOf<String,Any?>())), linkedMapOf<String,Any?>())
    env.set("pedidos", pyList(listOf<Any?>(pyTuple(listOf<Any?>("PROD-001", intLiteral("2"))), pyTuple(listOf<Any?>("PROD-002", intLiteral("1"))), pyTuple(listOf<Any?>("PROD-003", intLiteral("3"))))))
    env.set("valores_vendas", pyList(listOf<Any?>()))
    call(env.get("print"), listOf<Any?>("=== SISTEMA INTEGRADOR ==="), linkedMapOf<String,Any?>())
    for (v23 in iterable(env.get("pedidos"))) {
        val v24 = unpack(v23, 2)
        env.set("codigo", v24[0])
        env.set("quantidade", v24[1])
        try {
            if (truth(unary("not", call(env.get("validar_codigo"), listOf<Any?>(env.get("codigo")), linkedMapOf<String,Any?>())))) {
                throw asError(call(env.get("ValueError"), listOf<Any?>("Código inválido."), linkedMapOf<String,Any?>()))
            }
            env.set("total", call(attr(env.get("loja"), "realizar_compra"), listOf<Any?>(env.get("codigo"), env.get("quantidade")), linkedMapOf<String,Any?>()))
            call(attr(env.get("valores_vendas"), "append"), listOf<Any?>(env.get("total")), linkedMapOf<String,Any?>())
            call(env.get("print"), listOf<Any?>(concat(listOf<Any?>("Pedido ", formatValue(env.get("codigo"), ""), ": R\$ ", formatValue(env.get("total"), ".2f")))), linkedMapOf<String,Any?>())
        }
        catch (err26: PyError) {
            if (matchesError(err26, env.get("ValueError"))) {
                env.set("erro", err26)
                call(env.get("print"), listOf<Any?>("Erro:", env.get("erro")), linkedMapOf<String,Any?>())
            }
            else throw err26
        }
    }
    env.set("faturamento", call(env.get("reduce"), listOf<Any?>(PyFn("<lambda>", listOf<Param>(Param("acumulado", "", Missing), Param("valor", "", Missing)), env, emptySet(), emptySet(), emptySet(), false) { env27 -> bin("+", env27.get("acumulado"), env27.get("valor")) }, env.get("valores_vendas"), intLiteral("0")), linkedMapOf<String,Any?>()))
    call(env.get("print"), listOf<Any?>("\n=== RELATÓRIO FINAL ==="), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>(concat(listOf<Any?>("Faturamento: R\$ ", formatValue(env.get("faturamento"), ".2f")))), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>("Pedidos processados:", call(env.get("len"), listOf<Any?>(env.get("valores_vendas")), linkedMapOf<String,Any?>())), linkedMapOf<String,Any?>())
}
