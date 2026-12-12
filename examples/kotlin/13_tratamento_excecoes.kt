package examples.p13
import py2kt.runtime.*

fun main() {
    val env = Frame()
    val cls1 = Frame(env)
    // pass
    env.set("SaldoInsuficienteError", makeClass("SaldoInsuficienteError", listOf<Any?>(env.get("Exception")), cls1.values, listOf<String>(), setOf<String>(), false))
    val cls2 = Frame(env)
    // pass
    env.set("ContaInexistenteError", makeClass("ContaInexistenteError", listOf<Any?>(env.get("Exception")), cls2.values, listOf<String>(), setOf<String>(), false))
    val cls3 = Frame(env)
    // pass
    env.set("ValorInvalidoError", makeClass("ValorInvalidoError", listOf<Any?>(env.get("Exception")), cls3.values, listOf<String>(), setOf<String>(), false))
    env.set("contas", pyDict(listOf<Pair<Any?,Any?>>((intLiteral("101") to pyDict(listOf<Pair<Any?,Any?>>(("titular" to "Ana"), ("saldo" to intLiteral("1500"))))), (intLiteral("102") to pyDict(listOf<Pair<Any?,Any?>>(("titular" to "Bruno"), ("saldo" to intLiteral("800"))))), (intLiteral("103") to pyDict(listOf<Pair<Any?,Any?>>(("titular" to "Carlos"), ("saldo" to intLiteral("200"))))))))
    env.set("transferir", PyFn("transferir", listOf<Param>(Param("origem", "", Missing), Param("destino", "", Missing), Param("valor", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn4@ { env5 ->
        if (truth(compareChain(env5.get("origem"), listOf<Pair<String,()->Any?>>(("not in" to { env5.get("contas") }))))) {
            throw asError(call(env5.get("ContaInexistenteError"), listOf<Any?>("Conta de origem inexistente."), linkedMapOf<String,Any?>()))
        }
        if (truth(compareChain(env5.get("destino"), listOf<Pair<String,()->Any?>>(("not in" to { env5.get("contas") }))))) {
            throw asError(call(env5.get("ContaInexistenteError"), listOf<Any?>("Conta de destino inexistente."), linkedMapOf<String,Any?>()))
        }
        if (truth(compareChain(env5.get("valor"), listOf<Pair<String,()->Any?>>(("<=" to { intLiteral("0") }))))) {
            throw asError(call(env5.get("ValorInvalidoError"), listOf<Any?>("O valor deve ser maior que zero."), linkedMapOf<String,Any?>()))
        }
        if (truth(compareChain(index(index(env5.get("contas"), env5.get("origem")), "saldo"), listOf<Pair<String,()->Any?>>(("<" to { env5.get("valor") }))))) {
            throw asError(call(env5.get("SaldoInsuficienteError"), listOf<Any?>("Saldo insuficiente para transferência."), linkedMapOf<String,Any?>()))
        }
        val v6 = index(env5.get("contas"), env5.get("origem"))
        val v7 = "saldo"
        setIndex(v6, v7, bin("-", index(v6, v7), env5.get("valor")))
        val v8 = index(env5.get("contas"), env5.get("destino"))
        val v9 = "saldo"
        setIndex(v8, v9, bin("+", index(v8, v9), env5.get("valor")))
        return@fn4 true
        null
    })
    env.set("realizar_operacao", PyFn("realizar_operacao", listOf<Param>(Param("origem", "", Missing), Param("destino", "", Missing), Param("valor", "", Missing)), env, setOf<String>("erro"), setOf<String>(), setOf<String>(), false) fn10@ { env11 ->
        try {
            var ok12 = false
            try {
                call(env11.get("print"), listOf<Any?>(concat(listOf<Any?>("\nTransferindo R\$ ", formatValue(env11.get("valor"), ".2f")))), linkedMapOf<String,Any?>())
                call(env11.get("transferir"), listOf<Any?>(env11.get("origem"), env11.get("destino"), env11.get("valor")), linkedMapOf<String,Any?>())
                ok12 = true
            }
            catch (err13: PyError) {
                if (matchesError(err13, env11.get("SaldoInsuficienteError"))) {
                    env11.set("erro", err13)
                    call(env11.get("print"), listOf<Any?>("Erro financeiro:", env11.get("erro")), linkedMapOf<String,Any?>())
                }
                else if (matchesError(err13, env11.get("ContaInexistenteError"))) {
                    env11.set("erro", err13)
                    call(env11.get("print"), listOf<Any?>("Erro cadastral:", env11.get("erro")), linkedMapOf<String,Any?>())
                }
                else if (matchesError(err13, env11.get("ValorInvalidoError"))) {
                    env11.set("erro", err13)
                    call(env11.get("print"), listOf<Any?>("Erro de validação:", env11.get("erro")), linkedMapOf<String,Any?>())
                }
                else throw err13
            }
            if (ok12) {
                call(env11.get("print"), listOf<Any?>("Transferência realizada com sucesso!"), linkedMapOf<String,Any?>())
            }
        }
        finally {
            call(env11.get("print"), listOf<Any?>("Operação encerrada."), linkedMapOf<String,Any?>())
        }
        null
    })
    call(env.get("print"), listOf<Any?>("=== SISTEMA DE TRANSFERÊNCIAS ==="), linkedMapOf<String,Any?>())
    call(env.get("realizar_operacao"), listOf<Any?>(intLiteral("101"), intLiteral("102"), intLiteral("300")), linkedMapOf<String,Any?>())
    call(env.get("realizar_operacao"), listOf<Any?>(intLiteral("103"), intLiteral("102"), intLiteral("1000")), linkedMapOf<String,Any?>())
    call(env.get("realizar_operacao"), listOf<Any?>(intLiteral("999"), intLiteral("101"), intLiteral("100")), linkedMapOf<String,Any?>())
    call(env.get("realizar_operacao"), listOf<Any?>(intLiteral("101"), intLiteral("102"), unary("-", intLiteral("50"))), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>("\n=== SALDOS FINAIS ==="), linkedMapOf<String,Any?>())
    for (v14 in iterable(call(attr(env.get("contas"), "items"), listOf<Any?>(), linkedMapOf<String,Any?>()))) {
        val v15 = unpack(v14, 2)
        env.set("numero", v15[0])
        env.set("conta", v15[1])
        call(env.get("print"), listOf<Any?>(concat(listOf<Any?>(concat(listOf<Any?>("Conta ", formatValue(env.get("numero"), ""), " - ", formatValue(index(env.get("conta"), "titular"), ""), ": ")), concat(listOf<Any?>("R\$ ", formatValue(index(env.get("conta"), "saldo"), ".2f")))))), linkedMapOf<String,Any?>())
    }
}
