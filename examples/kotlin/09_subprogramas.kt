package examples.p09
import py2kt.runtime.*

fun main() {
    val env = Frame()
    env.set("calcular_salario", PyFn("calcular_salario", listOf<Param>(Param("salario_base", "", Missing), Param("horas_extras", "", intLiteral("0")), Param("valor_hora", "", intLiteral("20"))), env, setOf<String>("adicional"), setOf<String>(), setOf<String>(), false) fn1@ { env2 ->
        env2.set("adicional", bin("*", env2.get("horas_extras"), env2.get("valor_hora")))
        return@fn1 bin("+", env2.get("salario_base"), env2.get("adicional"))
        null
    })
    env.set("calcular_bonus", PyFn("calcular_bonus", listOf<Param>(Param("valores", "*", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn3@ { env4 ->
        return@fn3 call(env4.get("sum"), listOf<Any?>(env4.get("valores")), linkedMapOf<String,Any?>())
        null
    })
    env.set("cadastrar_funcionario", PyFn("cadastrar_funcionario", listOf<Param>(Param("dados", "**", Missing)), env, setOf<String>("chave", "valor"), setOf<String>(), setOf<String>(), false) fn5@ { env6 ->
        call(env6.get("print"), listOf<Any?>("\n=== DADOS DO FUNCIONÁRIO ==="), linkedMapOf<String,Any?>())
        for (v7 in iterable(call(attr(env6.get("dados"), "items"), listOf<Any?>(), linkedMapOf<String,Any?>()))) {
            val v8 = unpack(v7, 2)
            env6.set("chave", v8[0])
            env6.set("valor", v8[1])
            call(env6.get("print"), listOf<Any?>(concat(listOf<Any?>(formatValue(env6.get("chave"), ""), ": ", formatValue(env6.get("valor"), "")))), linkedMapOf<String,Any?>())
        }
        null
    })
    env.set("calcular_pagamento", PyFn("calcular_pagamento", listOf<Param>(Param("salario_bruto", "", Missing)), env, setOf<String>("desconto", "salario_liquido"), setOf<String>(), setOf<String>(), false) fn9@ { env10 ->
        env10.set("desconto", bin("*", env10.get("salario_bruto"), floatLiteral("0.08")))
        env10.set("salario_liquido", bin("-", env10.get("salario_bruto"), env10.get("desconto")))
        return@fn9 pyTuple(listOf<Any?>(env10.get("desconto"), env10.get("salario_liquido")))
        null
    })
    env.set("adicionar_beneficio", PyFn("adicionar_beneficio", listOf<Param>(Param("beneficios", "", Missing), Param("novo_beneficio", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn11@ { env12 ->
        call(attr(env12.get("beneficios"), "append"), listOf<Any?>(env12.get("novo_beneficio")), linkedMapOf<String,Any?>())
        null
    })
    env.set("tentar_alterar_salario", PyFn("tentar_alterar_salario", listOf<Param>(Param("salario", "", Missing)), env, setOf<String>("salario"), setOf<String>(), setOf<String>(), false) fn13@ { env14 ->
        env14.set("salario", intLiteral("10000"))
        return@fn13 env14.get("salario")
        null
    })
    call(env.get("print"), listOf<Any?>("=== SISTEMA DE FOLHA DE PAGAMENTO ==="), linkedMapOf<String,Any?>())
    env.set("salario_ana", call(env.get("calcular_salario"), listOf<Any?>(intLiteral("2500"), intLiteral("10"), intLiteral("25")), linkedMapOf<String,Any?>()))
    env.set("salario_bruno", call(env.get("calcular_salario"), listOf<Any?>(), linkedMapOf<String,Any?>("salario_base" to intLiteral("3000"), "valor_hora" to intLiteral("30"), "horas_extras" to intLiteral("5"))))
    env.set("bonus", call(env.get("calcular_bonus"), listOf<Any?>(intLiteral("100"), intLiteral("150"), intLiteral("200")), linkedMapOf<String,Any?>()))
    env.set("salario_ana", bin("+", env.get("salario_ana"), env.get("bonus")))
    val v15 = unpack(call(env.get("calcular_pagamento"), listOf<Any?>(env.get("salario_ana")), linkedMapOf<String,Any?>()), 2)
    env.set("desconto", v15[0])
    env.set("salario_liquido", v15[1])
    call(env.get("cadastrar_funcionario"), listOf<Any?>(), linkedMapOf<String,Any?>("nome" to "Ana", "cargo" to "Analista", "salario" to env.get("salario_ana"), "setor" to "Tecnologia"))
    env.set("beneficios", pyList(listOf<Any?>("Vale-transporte")))
    call(env.get("adicionar_beneficio"), listOf<Any?>(env.get("beneficios"), "Vale-alimentação"), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>("\n=== RESULTADOS ==="), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>(concat(listOf<Any?>("Salário bruto de Ana: R\$ ", formatValue(env.get("salario_ana"), ".2f")))), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>(concat(listOf<Any?>("Salário de Bruno: R\$ ", formatValue(env.get("salario_bruno"), ".2f")))), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>(concat(listOf<Any?>("Desconto de Ana: R\$ ", formatValue(env.get("desconto"), ".2f")))), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>(concat(listOf<Any?>("Salário líquido de Ana: R\$ ", formatValue(env.get("salario_liquido"), ".2f")))), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>("\nBenefícios:", env.get("beneficios")), linkedMapOf<String,Any?>())
    env.set("novo_valor", call(env.get("tentar_alterar_salario"), listOf<Any?>(env.get("salario_ana")), linkedMapOf<String,Any?>()))
    call(env.get("print"), listOf<Any?>("Valor retornado pela função:", env.get("novo_valor")), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>("Salário original:", env.get("salario_ana")), linkedMapOf<String,Any?>())
}
