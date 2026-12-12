package examples.p06
import py2kt.runtime.*

fun main() {
    val env = Frame()
    env.set("total_acessos", intLiteral("0"))
    env.set("registrar_acesso", PyFn("registrar_acesso", listOf<Param>(Param("usuario", "", Missing)), env, setOf<String>("mensagem"), setOf<String>("total_acessos"), setOf<String>(), false) fn1@ { env2 ->
        // global
        env2.set("mensagem", concat(listOf<Any?>("Usuário ", formatValue(env2.get("usuario"), ""), " acessou o sistema.")))
        env2.set("total_acessos", bin("+", env2.get("total_acessos"), intLiteral("1")))
        call(env2.get("print"), listOf<Any?>(env2.get("mensagem")), linkedMapOf<String,Any?>())
        null
    })
    env.set("criar_contador_sessao", PyFn("criar_contador_sessao", listOf<Param>(), env, setOf<String>("acessos_sessao", "contar"), setOf<String>(), setOf<String>(), false) fn3@ { env4 ->
        env4.set("acessos_sessao", intLiteral("0"))
        env4.set("contar", PyFn("contar", listOf<Param>(), env4, setOf<String>(), setOf<String>(), setOf<String>("acessos_sessao"), false) fn5@ { env6 ->
            // nonlocal
            env6.set("acessos_sessao", bin("+", env6.get("acessos_sessao"), intLiteral("1")))
            return@fn5 env6.get("acessos_sessao")
            null
        })
        return@fn3 env4.get("contar")
        null
    })
    env.set("sessao_ana", call(env.get("criar_contador_sessao"), listOf<Any?>(), linkedMapOf<String,Any?>()))
    env.set("sessao_bruno", call(env.get("criar_contador_sessao"), listOf<Any?>(), linkedMapOf<String,Any?>()))
    call(env.get("print"), listOf<Any?>("=== CONTROLE DE ACESSOS ==="), linkedMapOf<String,Any?>())
    call(env.get("registrar_acesso"), listOf<Any?>("Ana"), linkedMapOf<String,Any?>())
    call(env.get("registrar_acesso"), listOf<Any?>("Bruno"), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>("\nAcessos da sessão de Ana:"), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>(call(env.get("sessao_ana"), listOf<Any?>(), linkedMapOf<String,Any?>())), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>(call(env.get("sessao_ana"), listOf<Any?>(), linkedMapOf<String,Any?>())), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>(call(env.get("sessao_ana"), listOf<Any?>(), linkedMapOf<String,Any?>())), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>("\nAcessos da sessão de Bruno:"), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>(call(env.get("sessao_bruno"), listOf<Any?>(), linkedMapOf<String,Any?>())), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>("\nTotal global de acessos:", env.get("total_acessos")), linkedMapOf<String,Any?>())
}
