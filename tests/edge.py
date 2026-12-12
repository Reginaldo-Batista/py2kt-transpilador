# Testes de fronteira da tradução das expressões.
print(2 + 3 * 4, (2 + 3) * 4, -2 ** 2, 2 ** 3 ** 2)
print(5 / 2, -5 // 2, -5 % 2, 5 % -2)
print(False or "ok", "x" and 7, not [])
def chamado():
    print("NÃO DEVE APARECER")
    return True
print(False and chamado(), True or chamado())
print(1 < 2 < 3, 3 < 2 < 1)
x = 1
x = 2.5
print(x, 12345678901234567890 + 1)
