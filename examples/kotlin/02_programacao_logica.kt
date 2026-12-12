package examples.p02
import py2kt.runtime.*

fun main() {
    val env = Frame()
    env.set("historico", pyDict(listOf<Pair<Any?,Any?>>(("Ana" to pySet(listOf<Any?>("Algoritmos", "Matematica"))), ("Bruno" to pySet(listOf<Any?>("Algoritmos"))), ("Carlos" to pySet(listOf<Any?>("Algoritmos", "Matematica", "Banco de Dados"))))))
    env.set("pre_requisitos", pyDict(listOf<Pair<Any?,Any?>>(("Estrutura de Dados" to pySet(listOf<Any?>("Algoritmos"))), ("Banco de Dados" to pySet(listOf<Any?>("Algoritmos"))), ("Inteligencia Artificial" to pySet(listOf<Any?>("Estrutura de Dados", "Matematica"))), ("Projeto de Software" to pySet(listOf<Any?>("Banco de Dados"))))))
    env.set("pode_cursar", PyFn("pode_cursar", listOf<Param>(Param("aluno", "", Missing), Param("disciplina", "", Missing)), env, setOf<String>("concluidas", "requisitos"), setOf<String>(), setOf<String>(), false) fn1@ { env2 ->
        env2.set("concluidas", call(attr(env2.get("historico"), "get"), listOf<Any?>(env2.get("aluno"), call(env2.get("set"), listOf<Any?>(), linkedMapOf<String,Any?>())), linkedMapOf<String,Any?>()))
        env2.set("requisitos", call(attr(env2.get("pre_requisitos"), "get"), listOf<Any?>(env2.get("disciplina")), linkedMapOf<String,Any?>()))
        if (truth(compareChain(env2.get("requisitos"), listOf<Pair<String,()->Any?>>(("is" to { null }))))) {
            return@fn1 false
        }
        return@fn1 call(attr(env2.get("requisitos"), "issubset"), listOf<Any?>(env2.get("concluidas")), linkedMapOf<String,Any?>())
        null
    })
    env.set("disciplinas_disponiveis", PyFn("disciplinas_disponiveis", listOf<Param>(Param("aluno", "", Missing)), env, setOf<String>("concluidas"), setOf<String>(), setOf<String>(), false) fn3@ { env4 ->
        env4.set("concluidas", call(attr(env4.get("historico"), "get"), listOf<Any?>(env4.get("aluno"), call(env4.get("set"), listOf<Any?>(), linkedMapOf<String,Any?>())), linkedMapOf<String,Any?>()))
        return@fn3 run { val env5 = Frame(env4, setOf<String>("disciplina")); val result7 = mutableListOf<Any?>(); for (item6 in iterable(env4.get("pre_requisitos"))) { env5.set("disciplina", item6); if (truth(pyAnd(compareChain(env5.get("disciplina"), listOf<Pair<String,()->Any?>>(("not in" to { env5.get("concluidas") })))) { call(env5.get("pode_cursar"), listOf<Any?>(env5.get("aluno"), env5.get("disciplina")), linkedMapOf<String,Any?>()) })) { result7.add(env5.get("disciplina")) } }; result7 }
        null
    })
    call(env.get("print"), listOf<Any?>("=== SISTEMA ACADÊMICO ==="), linkedMapOf<String,Any?>())
    for (v8 in iterable(env.get("historico"))) {
        env.set("aluno", v8)
        call(env.get("print"), listOf<Any?>(concat(listOf<Any?>("\nEstudante: ", formatValue(env.get("aluno"), "")))), linkedMapOf<String,Any?>())
        env.set("disponiveis", call(env.get("disciplinas_disponiveis"), listOf<Any?>(env.get("aluno")), linkedMapOf<String,Any?>()))
        if (truth(env.get("disponiveis"))) {
            for (v9 in iterable(env.get("disponiveis"))) {
                env.set("disciplina", v9)
                call(env.get("print"), listOf<Any?>(concat(listOf<Any?>("Pode cursar: ", formatValue(env.get("disciplina"), "")))), linkedMapOf<String,Any?>())
            }
        }
        else {
            call(env.get("print"), listOf<Any?>("Nenhuma disciplina disponível."), linkedMapOf<String,Any?>())
        }
    }
    call(env.get("print"), listOf<Any?>("\n=== CONSULTA ESPECÍFICA ==="), linkedMapOf<String,Any?>())
    env.set("resultado", call(env.get("pode_cursar"), listOf<Any?>("Ana", "Banco de Dados"), linkedMapOf<String,Any?>()))
    call(env.get("print"), listOf<Any?>(concat(listOf<Any?>("Ana pode cursar Banco de Dados? ", formatValue(env.get("resultado"), "")))), linkedMapOf<String,Any?>())
}
