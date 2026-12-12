package examples.p10
import py2kt.runtime.*

fun main() {
    val env = Frame()
    env.set("diretorios", pyDict(listOf<Pair<Any?,Any?>>(("Documentos" to pyDict(listOf<Pair<Any?,Any?>>(("Faculdade" to pyDict(listOf<Pair<Any?,Any?>>(("trabalho.py" to intLiteral("15")), ("relatorio.pdf" to intLiteral("250")), ("anotacoes.txt" to intLiteral("30"))))), ("Projetos" to pyDict(listOf<Pair<Any?,Any?>>(("sistema.py" to intLiteral("120")), ("dados.csv" to intLiteral("80")))))))), ("Imagens" to pyDict(listOf<Pair<Any?,Any?>>(("foto.png" to intLiteral("500")), ("logo.jpg" to intLiteral("300"))))))))
    env.set("calcular_tamanho", PyFn("calcular_tamanho", listOf<Param>(Param("estrutura", "", Missing)), env, setOf<String>("conteudo", "nome", "total"), setOf<String>(), setOf<String>(), false) fn1@ { env2 ->
        env2.set("total", intLiteral("0"))
        for (v3 in iterable(call(attr(env2.get("estrutura"), "items"), listOf<Any?>(), linkedMapOf<String,Any?>()))) {
            val v4 = unpack(v3, 2)
            env2.set("nome", v4[0])
            env2.set("conteudo", v4[1])
            if (truth(call(env2.get("isinstance"), listOf<Any?>(env2.get("conteudo"), env2.get("dict")), linkedMapOf<String,Any?>()))) {
                env2.set("total", bin("+", env2.get("total"), call(env2.get("calcular_tamanho"), listOf<Any?>(env2.get("conteudo")), linkedMapOf<String,Any?>())))
            }
            else {
                env2.set("total", bin("+", env2.get("total"), env2.get("conteudo")))
            }
        }
        return@fn1 env2.get("total")
        null
    })
    env.set("buscar_arquivos", PyFn("buscar_arquivos", listOf<Param>(Param("estrutura", "", Missing), Param("criterio", "", Missing), Param("caminho", "", "")), env, setOf<String>("caminho_atual", "conteudo", "encontrados", "nome"), setOf<String>(), setOf<String>(), false) fn5@ { env6 ->
        env6.set("encontrados", pyList(listOf<Any?>()))
        for (v7 in iterable(call(attr(env6.get("estrutura"), "items"), listOf<Any?>(), linkedMapOf<String,Any?>()))) {
            val v8 = unpack(v7, 2)
            env6.set("nome", v8[0])
            env6.set("conteudo", v8[1])
            env6.set("caminho_atual", concat(listOf<Any?>(formatValue(env6.get("caminho"), ""), "/", formatValue(env6.get("nome"), ""))))
            if (truth(call(env6.get("isinstance"), listOf<Any?>(env6.get("conteudo"), env6.get("dict")), linkedMapOf<String,Any?>()))) {
                call(attr(env6.get("encontrados"), "extend"), listOf<Any?>(call(env6.get("buscar_arquivos"), listOf<Any?>(env6.get("conteudo"), env6.get("criterio"), env6.get("caminho_atual")), linkedMapOf<String,Any?>())), linkedMapOf<String,Any?>())
            }
            else if (truth(call(env6.get("criterio"), listOf<Any?>(env6.get("nome")), linkedMapOf<String,Any?>()))) {
                call(attr(env6.get("encontrados"), "append"), listOf<Any?>(env6.get("caminho_atual")), linkedMapOf<String,Any?>())
            }
        }
        return@fn5 env6.get("encontrados")
        null
    })
    call(env.get("print"), listOf<Any?>("=== GERENCIADOR DE ARQUIVOS ==="), linkedMapOf<String,Any?>())
    env.set("tamanho", call(env.get("calcular_tamanho"), listOf<Any?>(env.get("diretorios")), linkedMapOf<String,Any?>()))
    call(env.get("print"), listOf<Any?>(concat(listOf<Any?>("Tamanho total: ", formatValue(env.get("tamanho"), ""), " KB"))), linkedMapOf<String,Any?>())
    env.set("arquivos_python", call(env.get("buscar_arquivos"), listOf<Any?>(env.get("diretorios"), PyFn("<lambda>", listOf<Param>(Param("nome", "", Missing)), env, emptySet(), emptySet(), emptySet(), false) { env9 -> call(attr(env9.get("nome"), "endswith"), listOf<Any?>(".py"), linkedMapOf<String,Any?>()) }), linkedMapOf<String,Any?>()))
    call(env.get("print"), listOf<Any?>("\nArquivos Python encontrados:"), linkedMapOf<String,Any?>())
    for (v10 in iterable(env.get("arquivos_python"))) {
        env.set("arquivo", v10)
        call(env.get("print"), listOf<Any?>(env.get("arquivo")), linkedMapOf<String,Any?>())
    }
    env.set("arquivos_pdf", call(env.get("buscar_arquivos"), listOf<Any?>(env.get("diretorios"), PyFn("<lambda>", listOf<Param>(Param("nome", "", Missing)), env, emptySet(), emptySet(), emptySet(), false) { env11 -> call(attr(env11.get("nome"), "endswith"), listOf<Any?>(".pdf"), linkedMapOf<String,Any?>()) }), linkedMapOf<String,Any?>()))
    call(env.get("print"), listOf<Any?>("\nArquivos PDF encontrados:"), linkedMapOf<String,Any?>())
    for (v12 in iterable(env.get("arquivos_pdf"))) {
        env.set("arquivo", v12)
        call(env.get("print"), listOf<Any?>(env.get("arquivo")), linkedMapOf<String,Any?>())
    }
}
