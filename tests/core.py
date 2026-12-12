# Teste complementar: reúne as categorias obrigatórias e cobre OR explicitamente.
def soma(a, b=2):
    return a + b

x = int(input("Número: "))
y = soma(x, b=3)
print(y, y - 1, y * 2, y / 2)
if (x > 0 and not False) or x == -1:
    print("válido")
else:
    print("inválido")
while x > 0:
    x -= 1
print(x)
for i in range(3):
    print(i)
