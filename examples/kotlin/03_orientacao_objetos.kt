package examples.p03
import py2kt.runtime.*

fun main() {
    val env = Frame()
    env.set("ABC", importName("abc", "ABC"))
    env.set("abstractmethod", importName("abc", "abstractmethod"))
    val cls1 = Frame(env)
    cls1.set("__init__", PyFn("__init__", listOf<Param>(Param("self", "", Missing), Param("titular", "", Missing), Param("saldo", "", intLiteral("0"))), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn2@ { env3 ->
        setAttr(env3.get("self"), "titular", env3.get("titular"))
        setAttr(env3.get("self"), "__saldo", env3.get("saldo"))
        null
    })
    cls1.set("saldo", PyFn("saldo", listOf<Param>(Param("self", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn4@ { env5 ->
        return@fn4 attr(env5.get("self"), "__saldo")
        null
    })
    cls1.set("depositar", PyFn("depositar", listOf<Param>(Param("self", "", Missing), Param("valor", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn6@ { env7 ->
        if (truth(compareChain(env7.get("valor"), listOf<Pair<String,()->Any?>>(("<=" to { intLiteral("0") }))))) {
            throw asError(call(env7.get("ValueError"), listOf<Any?>("O depósito deve ser positivo."), linkedMapOf<String,Any?>()))
        }
        val v8 = env7.get("self")
        setAttr(v8, "__saldo", bin("+", attr(v8, "__saldo"), env7.get("valor")))
        null
    })
    cls1.set("sacar", PyFn("sacar", listOf<Param>(Param("self", "", Missing), Param("valor", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn9@ { env10 ->
        // pass
        null
    })
    cls1.set("_retirar", PyFn("_retirar", listOf<Param>(Param("self", "", Missing), Param("valor", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn11@ { env12 ->
        val v13 = env12.get("self")
        setAttr(v13, "__saldo", bin("-", attr(v13, "__saldo"), env12.get("valor")))
        null
    })
    cls1.set("exibir_saldo", PyFn("exibir_saldo", listOf<Param>(Param("self", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn14@ { env15 ->
        call(env15.get("print"), listOf<Any?>(concat(listOf<Any?>(formatValue(attr(env15.get("self"), "titular"), ""), ": R\$ ", formatValue(attr(env15.get("self"), "saldo"), ".2f")))), linkedMapOf<String,Any?>())
        null
    })
    env.set("ContaBancaria", makeClass("ContaBancaria", listOf<Any?>(env.get("ABC")), cls1.values, listOf<String>(), setOf<String>("saldo"), false))
    val cls16 = Frame(env)
    cls16.set("sacar", PyFn("sacar", listOf<Param>(Param("self", "", Missing), Param("valor", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn17@ { env18 ->
        if (truth(compareChain(env18.get("valor"), listOf<Pair<String,()->Any?>>(("<=" to { intLiteral("0") }))))) {
            return@fn17 false
        }
        if (truth(compareChain(env18.get("valor"), listOf<Pair<String,()->Any?>>(("<=" to { bin("+", attr(env18.get("self"), "saldo"), intLiteral("500")) }))))) {
            call(attr(env18.get("self"), "_retirar"), listOf<Any?>(env18.get("valor")), linkedMapOf<String,Any?>())
            return@fn17 true
        }
        return@fn17 false
        null
    })
    env.set("ContaCorrente", makeClass("ContaCorrente", listOf<Any?>(env.get("ContaBancaria")), cls16.values, listOf<String>(), setOf<String>(), false))
    val cls19 = Frame(env)
    cls19.set("sacar", PyFn("sacar", listOf<Param>(Param("self", "", Missing), Param("valor", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn20@ { env21 ->
        if (truth(compareChain(env21.get("valor"), listOf<Pair<String,()->Any?>>(("<=" to { intLiteral("0") }))))) {
            return@fn20 false
        }
        if (truth(compareChain(env21.get("valor"), listOf<Pair<String,()->Any?>>(("<=" to { attr(env21.get("self"), "saldo") }))))) {
            call(attr(env21.get("self"), "_retirar"), listOf<Any?>(env21.get("valor")), linkedMapOf<String,Any?>())
            return@fn20 true
        }
        return@fn20 false
        null
    })
    env.set("ContaPoupanca", makeClass("ContaPoupanca", listOf<Any?>(env.get("ContaBancaria")), cls19.values, listOf<String>(), setOf<String>(), false))
    env.set("realizar_saque", PyFn("realizar_saque", listOf<Param>(Param("conta", "", Missing), Param("valor", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn22@ { env23 ->
        if (truth(call(attr(env23.get("conta"), "sacar"), listOf<Any?>(env23.get("valor")), linkedMapOf<String,Any?>()))) {
            call(env23.get("print"), listOf<Any?>("Saque realizado com sucesso!"), linkedMapOf<String,Any?>())
        }
        else {
            call(env23.get("print"), listOf<Any?>("Saque não autorizado."), linkedMapOf<String,Any?>())
        }
        null
    })
    env.set("conta1", call(env.get("ContaCorrente"), listOf<Any?>("Ana", intLiteral("1000")), linkedMapOf<String,Any?>()))
    env.set("conta2", call(env.get("ContaPoupanca"), listOf<Any?>("Bruno", intLiteral("1000")), linkedMapOf<String,Any?>()))
    call(env.get("print"), listOf<Any?>("=== SISTEMA BANCÁRIO ==="), linkedMapOf<String,Any?>())
    call(env.get("realizar_saque"), listOf<Any?>(env.get("conta1"), intLiteral("1200")), linkedMapOf<String,Any?>())
    call(env.get("realizar_saque"), listOf<Any?>(env.get("conta2"), intLiteral("1200")), linkedMapOf<String,Any?>())
    call(attr(env.get("conta1"), "exibir_saldo"), listOf<Any?>(), linkedMapOf<String,Any?>())
    call(attr(env.get("conta2"), "exibir_saldo"), listOf<Any?>(), linkedMapOf<String,Any?>())
}
