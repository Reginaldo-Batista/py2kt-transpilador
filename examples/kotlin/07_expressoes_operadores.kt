package examples.p07
import py2kt.runtime.*

fun main() {
    val env = Frame()
    env.set("preco_unitario", intLiteral("120"))
    env.set("quantidade", intLiteral("3"))
    env.set("cliente_vip", true)
    env.set("cupom_valido", false)
    env.set("subtotal", bin("*", env.get("preco_unitario"), env.get("quantidade")))
    env.set("compra_alta", compareChain(env.get("subtotal"), listOf<Pair<String,()->Any?>>((">=" to { intLiteral("300") }))))
    env.set("recebe_desconto", pyAnd(env.get("cliente_vip")) { env.get("compra_alta") })
    env.set("percentual", (if (truth(env.get("recebe_desconto"))) floatLiteral("0.15") else floatLiteral("0.05")))
    env.set("desconto", bin("*", env.get("subtotal"), env.get("percentual")))
    env.set("total", env.get("subtotal"))
    env.set("total", bin("-", env.get("total"), env.get("desconto")))
    env.set("resultado_sem_parenteses", bin("+", intLiteral("10"), bin("*", intLiteral("5"), intLiteral("2"))))
    env.set("resultado_com_parenteses", bin("*", bin("+", intLiteral("10"), intLiteral("5")), intLiteral("2")))
    env.set("verificar_cupom", PyFn("verificar_cupom", listOf<Param>(), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn1@ { env2 ->
        call(env2.get("print"), listOf<Any?>("Consultando cupom..."), linkedMapOf<String,Any?>())
        return@fn1 env2.get("cupom_valido")
        null
    })
    env.set("cupom_aplicavel", pyAnd(false) { call(env.get("verificar_cupom"), listOf<Any?>(), linkedMapOf<String,Any?>()) })
    env.set("permissoes", intLiteral("10"))
    env.set("permissao_consulta", intLiteral("2"))
    env.set("tem_permissao", call(env.get("bool"), listOf<Any?>(bin("&", env.get("permissoes"), env.get("permissao_consulta"))), linkedMapOf<String,Any?>()))
    call(env.get("print"), listOf<Any?>("=== RESUMO DA COMPRA ==="), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>(concat(listOf<Any?>("Subtotal: R\$ ", formatValue(env.get("subtotal"), ".2f")))), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>(concat(listOf<Any?>("Desconto: R\$ ", formatValue(env.get("desconto"), ".2f")))), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>(concat(listOf<Any?>("Total: R\$ ", formatValue(env.get("total"), ".2f")))), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>("\n=== EXPRESSÕES ==="), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>("Sem parênteses:", env.get("resultado_sem_parenteses")), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>("Com parênteses:", env.get("resultado_com_parenteses")), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>("Cupom aplicável:", env.get("cupom_aplicavel")), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>("Permissão de consulta:", env.get("tem_permissao")), linkedMapOf<String,Any?>())
}
