package examples.p14
import py2kt.runtime.*

fun main() {
    val env = Frame()
    val cls1 = Frame(env)
    cls1.set("__init__", PyFn("__init__", listOf<Param>(Param("self", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn2@ { env3 ->
        setAttr(env3.get("self"), "eventos", pyDict(listOf<Pair<Any?,Any?>>()))
        null
    })
    cls1.set("registrar", PyFn("registrar", listOf<Param>(Param("self", "", Missing), Param("evento", "", Missing), Param("funcao", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn4@ { env5 ->
        if (truth(compareChain(env5.get("evento"), listOf<Pair<String,()->Any?>>(("not in" to { attr(env5.get("self"), "eventos") }))))) {
            setIndex(attr(env5.get("self"), "eventos"), env5.get("evento"), pyList(listOf<Any?>()))
        }
        call(attr(index(attr(env5.get("self"), "eventos"), env5.get("evento")), "append"), listOf<Any?>(env5.get("funcao")), linkedMapOf<String,Any?>())
        null
    })
    cls1.set("disparar", PyFn("disparar", listOf<Param>(Param("self", "", Missing), Param("evento", "", Missing), Param("dados", "", Missing)), env, setOf<String>("funcao"), setOf<String>(), setOf<String>(), false) fn6@ { env7 ->
        if (truth(compareChain(env7.get("evento"), listOf<Pair<String,()->Any?>>(("in" to { attr(env7.get("self"), "eventos") }))))) {
            for (v8 in iterable(index(attr(env7.get("self"), "eventos"), env7.get("evento")))) {
                env7.set("funcao", v8)
                call(env7.get("funcao"), listOf<Any?>(env7.get("dados")), linkedMapOf<String,Any?>())
            }
        }
        null
    })
    env.set("GerenciadorEventos", makeClass("GerenciadorEventos", listOf<Any?>(), cls1.values, listOf<String>(), setOf<String>(), false))
    env.set("enviar_email", PyFn("enviar_email", listOf<Param>(Param("pedido", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn9@ { env10 ->
        call(env10.get("print"), listOf<Any?>(concat(listOf<Any?>("E-mail enviado para ", formatValue(index(env10.get("pedido"), "cliente"), ""), "."))), linkedMapOf<String,Any?>())
        null
    })
    env.set("atualizar_estoque", PyFn("atualizar_estoque", listOf<Param>(Param("pedido", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn11@ { env12 ->
        call(env12.get("print"), listOf<Any?>(concat(listOf<Any?>(concat(listOf<Any?>("Estoque atualizado: ")), concat(listOf<Any?>(formatValue(index(env12.get("pedido"), "quantidade"), ""), " unidade(s) vendida(s)."))))), linkedMapOf<String,Any?>())
        null
    })
    env.set("registrar_venda", PyFn("registrar_venda", listOf<Param>(Param("pedido", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn13@ { env14 ->
        call(env14.get("print"), listOf<Any?>(concat(listOf<Any?>(concat(listOf<Any?>("Venda registrada no valor de ")), concat(listOf<Any?>("R\$ ", formatValue(index(env14.get("pedido"), "valor"), ".2f")))))), linkedMapOf<String,Any?>())
        null
    })
    env.set("gerenciador", call(env.get("GerenciadorEventos"), listOf<Any?>(), linkedMapOf<String,Any?>()))
    call(attr(env.get("gerenciador"), "registrar"), listOf<Any?>("pedido_realizado", env.get("enviar_email")), linkedMapOf<String,Any?>())
    call(attr(env.get("gerenciador"), "registrar"), listOf<Any?>("pedido_realizado", env.get("atualizar_estoque")), linkedMapOf<String,Any?>())
    call(attr(env.get("gerenciador"), "registrar"), listOf<Any?>("pedido_realizado", env.get("registrar_venda")), linkedMapOf<String,Any?>())
    env.set("pedido", pyDict(listOf<Pair<Any?,Any?>>(("cliente" to "Ana"), ("produto" to "Notebook"), ("quantidade" to intLiteral("1")), ("valor" to intLiteral("3500")))))
    call(env.get("print"), listOf<Any?>("=== SISTEMA DE PEDIDOS ==="), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>("Novo pedido recebido!"), linkedMapOf<String,Any?>())
    call(attr(env.get("gerenciador"), "disparar"), listOf<Any?>("pedido_realizado", env.get("pedido")), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>("\nProcessamento concluído."), linkedMapOf<String,Any?>())
}
