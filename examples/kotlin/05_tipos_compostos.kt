package examples.p05
import py2kt.runtime.*

fun main() {
    val env = Frame()
    env.set("dataclass", importName("dataclasses", "dataclass"))
    env.set("Enum", importName("enum", "Enum"))
    val cls1 = Frame(env)
    cls1.set("APROVADO", "Aprovado")
    cls1.set("REPROVADO", "Reprovado")
    env.set("Situacao", makeClass("Situacao", listOf<Any?>(env.get("Enum")), cls1.values, listOf<String>(), setOf<String>(), false))
    val cls2 = Frame(env)
    env.set("Aluno", makeClass("Aluno", listOf<Any?>(), cls2.values, listOf<String>("nome", "matricula", "notas"), setOf<String>(), true))
    env.set("alunos", pyList(listOf<Any?>(call(env.get("Aluno"), listOf<Any?>("Ana", intLiteral("101"), pyList(listOf<Any?>(floatLiteral("8.5"), floatLiteral("9.0"), floatLiteral("7.5")))), linkedMapOf<String,Any?>()), call(env.get("Aluno"), listOf<Any?>("Bruno", intLiteral("102"), pyList(listOf<Any?>(floatLiteral("5.0"), floatLiteral("6.0"), floatLiteral("4.5")))), linkedMapOf<String,Any?>()), call(env.get("Aluno"), listOf<Any?>("Carlos", intLiteral("103"), pyList(listOf<Any?>(floatLiteral("7.0"), floatLiteral("8.0"), floatLiteral("9.0")))), linkedMapOf<String,Any?>()))))
    env.set("disciplina", pyTuple(listOf<Any?>("Programação", "2026.2")))
    env.set("matriculas", run { val env3 = Frame(env, setOf<String>("aluno")); val result5 = linkedSetOf<Any?>(); for (item4 in iterable(env.get("alunos"))) { env3.set("aluno", item4); result5.add(attr(env3.get("aluno"), "matricula")) }; result5 })
    env.set("cadastro", run { val env6 = Frame(env, setOf<String>("aluno")); val result8 = linkedMapOf<Any?,Any?>(); for (item7 in iterable(env.get("alunos"))) { env6.set("aluno", item7); result8[attr(env6.get("aluno"), "matricula")] = env6.get("aluno") }; result8 })
    env.set("calcular_media", PyFn("calcular_media", listOf<Param>(Param("notas", "", Missing)), env, setOf<String>(), setOf<String>(), setOf<String>(), false) fn9@ { env10 ->
        return@fn9 bin("/", call(env10.get("sum"), listOf<Any?>(env10.get("notas")), linkedMapOf<String,Any?>()), call(env10.get("len"), listOf<Any?>(env10.get("notas")), linkedMapOf<String,Any?>()))
        null
    })
    call(env.get("print"), listOf<Any?>("=== SISTEMA ACADÊMICO ==="), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>("Disciplina:", index(env.get("disciplina"), intLiteral("0"))), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>("Período:", index(env.get("disciplina"), intLiteral("1"))), linkedMapOf<String,Any?>())
    for (v11 in iterable(env.get("alunos"))) {
        env.set("aluno", v11)
        env.set("media", call(env.get("calcular_media"), listOf<Any?>(attr(env.get("aluno"), "notas")), linkedMapOf<String,Any?>()))
        env.set("situacao", (if (truth(compareChain(env.get("media"), listOf<Pair<String,()->Any?>>((">=" to { intLiteral("7") }))))) attr(env.get("Situacao"), "APROVADO") else attr(env.get("Situacao"), "REPROVADO")))
        call(env.get("print"), listOf<Any?>(concat(listOf<Any?>("\nAluno: ", formatValue(attr(env.get("aluno"), "nome"), "")))), linkedMapOf<String,Any?>())
        call(env.get("print"), listOf<Any?>(concat(listOf<Any?>("Matrícula: ", formatValue(attr(env.get("aluno"), "matricula"), "")))), linkedMapOf<String,Any?>())
        call(env.get("print"), listOf<Any?>(concat(listOf<Any?>("Notas: ", formatValue(attr(env.get("aluno"), "notas"), "")))), linkedMapOf<String,Any?>())
        call(env.get("print"), listOf<Any?>(concat(listOf<Any?>("Média: ", formatValue(env.get("media"), ".2f")))), linkedMapOf<String,Any?>())
        call(env.get("print"), listOf<Any?>(concat(listOf<Any?>("Situação: ", formatValue(attr(env.get("situacao"), "value"), "")))), linkedMapOf<String,Any?>())
    }
    call(env.get("print"), listOf<Any?>("\nMatrículas cadastradas:", env.get("matriculas")), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>("Consulta da matrícula 102:"), linkedMapOf<String,Any?>())
    call(env.get("print"), listOf<Any?>(attr(index(env.get("cadastro"), intLiteral("102")), "nome")), linkedMapOf<String,Any?>())
}
