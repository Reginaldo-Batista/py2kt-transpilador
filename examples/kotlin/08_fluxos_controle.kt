package examples.p08
import py2kt.runtime.*

fun main() {
    val env = Frame()
    env.set("cardapio", pyDict(listOf<Pair<Any?,Any?>>((intLiteral("1") to pyTuple(listOf<Any?>("Hambúrguer", floatLiteral("18.00")))), (intLiteral("2") to pyTuple(listOf<Any?>("Pizza", floatLiteral("35.00")))), (intLiteral("3") to pyTuple(listOf<Any?>("Refrigerante", floatLiteral("7.00")))), (intLiteral("4") to pyTuple(listOf<Any?>("Batata frita", floatLiteral("12.00")))))))
    env.set("carrinho", pyList(listOf<Any?>()))
    call(env.get("print"), listOf<Any?>("=== LANCHONETE PYTHON ==="), linkedMapOf<String,Any?>())
    while (truth(true)) {
        call(env.get("print"), listOf<Any?>("\n1 - Ver cardápio"), linkedMapOf<String,Any?>())
        call(env.get("print"), listOf<Any?>("2 - Adicionar produto"), linkedMapOf<String,Any?>())
        call(env.get("print"), listOf<Any?>("3 - Consultar carrinho"), linkedMapOf<String,Any?>())
        call(env.get("print"), listOf<Any?>("4 - Finalizar pedido"), linkedMapOf<String,Any?>())
        env.set("opcao", call(env.get("input"), listOf<Any?>("Escolha uma opção: "), linkedMapOf<String,Any?>()))
        val v1 = env.get("opcao")
        when {
            equal(v1, "1") -> {
                call(env.get("print"), listOf<Any?>("\n=== CARDÁPIO ==="), linkedMapOf<String,Any?>())
                for (v2 in iterable(call(attr(env.get("cardapio"), "items"), listOf<Any?>(), linkedMapOf<String,Any?>()))) {
                    val v3 = unpack(v2, 2)
                    env.set("codigo", v3[0])
                    env.set("produto", v3[1])
                    val v4 = unpack(env.get("produto"), 2)
                    env.set("nome", v4[0])
                    env.set("preco", v4[1])
                    call(env.get("print"), listOf<Any?>(concat(listOf<Any?>(formatValue(env.get("codigo"), ""), " - ", formatValue(env.get("nome"), ""), ": R\$ ", formatValue(env.get("preco"), ".2f")))), linkedMapOf<String,Any?>())
                }
            }
            equal(v1, "2") -> {
                try {
                    env.set("codigo", call(env.get("int"), listOf<Any?>(call(env.get("input"), listOf<Any?>("Código do produto: "), linkedMapOf<String,Any?>())), linkedMapOf<String,Any?>()))
                }
                catch (err6: PyError) {
                    if (matchesError(err6, env.get("ValueError"))) {
                        call(env.get("print"), listOf<Any?>("Digite um código numérico."), linkedMapOf<String,Any?>())
                        continue
                    }
                    else throw err6
                }
                if (truth(compareChain(env.get("codigo"), listOf<Pair<String,()->Any?>>(("not in" to { env.get("cardapio") }))))) {
                    call(env.get("print"), listOf<Any?>("Produto não encontrado."), linkedMapOf<String,Any?>())
                    continue
                }
                call(attr(env.get("carrinho"), "append"), listOf<Any?>(index(env.get("cardapio"), env.get("codigo"))), linkedMapOf<String,Any?>())
                call(env.get("print"), listOf<Any?>("Produto adicionado!"), linkedMapOf<String,Any?>())
            }
            equal(v1, "3") -> {
                if (truth(unary("not", env.get("carrinho")))) {
                    call(env.get("print"), listOf<Any?>("Carrinho vazio."), linkedMapOf<String,Any?>())
                    continue
                }
                env.set("total", intLiteral("0"))
                for (v7 in iterable(env.get("carrinho"))) {
                    val v8 = unpack(v7, 2)
                    env.set("nome", v8[0])
                    env.set("preco", v8[1])
                    call(env.get("print"), listOf<Any?>(concat(listOf<Any?>(formatValue(env.get("nome"), ""), ": R\$ ", formatValue(env.get("preco"), ".2f")))), linkedMapOf<String,Any?>())
                    env.set("total", bin("+", env.get("total"), env.get("preco")))
                }
                call(env.get("print"), listOf<Any?>(concat(listOf<Any?>("Total: R\$ ", formatValue(env.get("total"), ".2f")))), linkedMapOf<String,Any?>())
            }
            equal(v1, "4") -> {
                if (truth(unary("not", env.get("carrinho")))) {
                    call(env.get("print"), listOf<Any?>("Adicione produtos antes de finalizar."), linkedMapOf<String,Any?>())
                    continue
                }
                env.set("total", call(env.get("sum"), listOf<Any?>(run { val env9 = Frame(env, setOf<String>("nome", "preco")); val result12 = mutableListOf<Any?>(); for (item10 in iterable(env.get("carrinho"))) { val v11 = unpack(item10, 2); env9.set("nome", v11[0]); env9.set("preco", v11[1]); result12.add(env9.get("preco")) }; result12 }), linkedMapOf<String,Any?>()))
                if (truth(compareChain(env.get("total"), listOf<Pair<String,()->Any?>>((">=" to { intLiteral("100") }))))) {
                    env.set("desconto", bin("*", env.get("total"), floatLiteral("0.10")))
                }
                else if (truth(compareChain(env.get("total"), listOf<Pair<String,()->Any?>>((">=" to { intLiteral("50") }))))) {
                    env.set("desconto", bin("*", env.get("total"), floatLiteral("0.05")))
                }
                else {
                    env.set("desconto", intLiteral("0"))
                }
                env.set("total_final", bin("-", env.get("total"), env.get("desconto")))
                call(env.get("print"), listOf<Any?>(concat(listOf<Any?>("\nTotal final: R\$ ", formatValue(env.get("total_final"), ".2f")))), linkedMapOf<String,Any?>())
                call(env.get("print"), listOf<Any?>("Pedido finalizado!"), linkedMapOf<String,Any?>())
                break
            }
            else -> {
                call(env.get("print"), listOf<Any?>("Opção inválida."), linkedMapOf<String,Any?>())
            }
        }
    }
}
