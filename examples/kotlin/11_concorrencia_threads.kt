package examples.p11
import py2kt.runtime.*

fun main() {
    val env = Frame()
    env.set("threading", Module("threading"))
    env.set("time", Module("time"))
    env.set("random", Module("random"))
    val cls1 = Frame(env)
    cls1.set("__init__", PyFn("__init__", listOf<Param>(Param("self", "", Missing), Param("quantidade", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn2@ { env3 ->
        setAttr(env3.get("self"), "ingressos", env3.get("quantidade"))
        setAttr(env3.get("self"), "lock", call(attr(env3.get("threading"), "Lock"), listOf<Any?>(), linkedMapOf<String,Any?>()))
        null
    })
    cls1.set("comprar", PyFn("comprar", listOf<Param>(Param("self", "", Missing), Param("cliente", "", Missing), Param("quantidade", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn4@ { env5 ->
        call(attr(env5.get("time"), "sleep"), listOf<Any?>(call(attr(env5.get("random"), "uniform"), listOf<Any?>(floatLiteral("0.1"), floatLiteral("0.5")), linkedMapOf<String,Any?>())), linkedMapOf<String,Any?>())
        val lock6 = asLock(attr(env5.get("self"), "lock"))
        lock6.lock()
        try {
            if (truth(compareChain(attr(env5.get("self"), "ingressos"), listOf<Pair<String,()->Any?>>((">=" to { env5.get("quantidade") }))))) {
                val v7 = env5.get("self")
                setAttr(v7, "ingressos", bin("-", attr(v7, "ingressos"), env5.get("quantidade")))
                call(env5.get("print"), listOf<Any?>(concat(listOf<Any?>(formatValue(env5.get("cliente"), ""), " comprou ", formatValue(env5.get("quantidade"), ""), " ingresso(s)."))), linkedMapOf<String,Any?>())
                call(env5.get("print"), listOf<Any?>(concat(listOf<Any?>("Restantes: ", formatValue(attr(env5.get("self"), "ingressos"), "")))), linkedMapOf<String,Any?>())
            }
            else {
                call(env5.get("print"), listOf<Any?>(concat(listOf<Any?>(formatValue(env5.get("cliente"), ""), ": ingressos insuficientes."))), linkedMapOf<String,Any?>())
            }
        }
        finally {
            lock6.unlock()
        }
        null
    })
    env.set("SistemaIngressos", makeClass("SistemaIngressos", listOf<Any?>(), cls1.values, listOf<String>(), setOf<String>(), false))
    env.set("sistema", call(env.get("SistemaIngressos"), listOf<Any?>(intLiteral("10")), linkedMapOf<String,Any?>()))
    env.set("clientes", pyList(listOf<Any?>(pyTuple(listOf<Any?>("Ana", intLiteral("3"))), pyTuple(listOf<Any?>("Bruno", intLiteral("4"))), pyTuple(listOf<Any?>("Carlos", intLiteral("2"))), pyTuple(listOf<Any?>("Daniela", intLiteral("5"))), pyTuple(listOf<Any?>("Eduardo", intLiteral("2"))))))
    env.set("threads", pyList(listOf<Any?>()))
    call(env.get("print"), listOf<Any?>("=== VENDA DE INGRESSOS ==="), linkedMapOf<String,Any?>())
    for (v8 in iterable(env.get("clientes"))) {
        val v9 = unpack(v8, 2)
        env.set("nome", v9[0])
        env.set("quantidade", v9[1])
        env.set("thread", call(attr(env.get("threading"), "Thread"), listOf<Any?>(), linkedMapOf<String,Any?>("target" to attr(env.get("sistema"), "comprar"), "args" to pyTuple(listOf<Any?>(env.get("nome"), env.get("quantidade"))))))
        call(attr(env.get("threads"), "append"), listOf<Any?>(env.get("thread")), linkedMapOf<String,Any?>())
        call(attr(env.get("thread"), "start"), listOf<Any?>(), linkedMapOf<String,Any?>())
    }
    for (v10 in iterable(env.get("threads"))) {
        env.set("thread", v10)
        call(attr(env.get("thread"), "join"), listOf<Any?>(), linkedMapOf<String,Any?>())
    }
    call(env.get("print"), listOf<Any?>("\n=== RESULTADO FINAL ==="), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>("Ingressos restantes:", attr(env.get("sistema"), "ingressos")), linkedMapOf<String,Any?>())
}
