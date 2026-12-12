"""Regenera, compila e compara os 15 exemplos + testes complementares.
Execute a partir da raiz: python -m tests.validate_examples
"""
import re, sys, subprocess, shutil, time, difflib
from pathlib import Path
from src.main import transpile
ROOT=Path(__file__).resolve().parents[1]
BUILD=ROOT/'build'; GEN=ROOT/'examples/kotlin'
# Visita erros, carrinho vazio, menu, produtos válidos e desconto de 5%.
SCENARIOS={8:[('normal','3\n4\n0\n1\n2\nabc\n2\n99\n2\n1\n2\n2\n3\n4\n'),('dez_porcento','2\n2\n2\n2\n2\n2\n4\n'),('sem_desconto','2\n3\n4\n')]}
def run(cmd,stdin='',timeout=20):
    return subprocess.run(cmd,input=stdin,text=True,encoding='utf-8',capture_output=True,timeout=timeout,cwd=ROOT)
def tickets(out):
    demand={'Ana':3,'Bruno':4,'Carlos':2,'Daniela':5,'Eduardo':2}; seen=set(); stock=10; pending=False; final=None
    for line in out.splitlines():
        m=re.fullmatch(r'(\w+) comprou (\d+) ingresso\(s\)\.',line)
        if m:
            name,qty=m[1],int(m[2]);assert not pending and name not in seen and demand[name]==qty and stock>=qty
            stock-=qty;seen.add(name);pending=True;continue
        m=re.fullmatch(r'Restantes: (\d+)',line)
        if m: assert pending and int(m[1])==stock;pending=False;continue
        m=re.fullmatch(r'(\w+): ingressos insuficientes\.',line)
        if m: assert not pending and m[1] not in seen and demand[m[1]]>stock;seen.add(m[1]);continue
        m=re.fullmatch(r'Ingressos restantes: (\d+)',line)
        if m: final=int(m[1]);assert seen==set(demand)
    assert not pending and seen==set(demand) and final==stock>=0

def async_ok(out):
    lines=out.splitlines(); suppliers=['Fornecedor A','Fornecedor B','Fornecedor C']
    for n in suppliers:
        assert lines.count('Iniciando consulta: '+n)==lines.count('Consulta finalizada: '+n)==1
        assert lines.index('Iniciando consulta: '+n)<lines.index('Consulta finalizada: '+n)
    assert max(lines.index('Iniciando consulta: '+n) for n in suppliers)<min(lines.index('Consulta finalizada: '+n) for n in suppliers)
    assert [x for x in lines if re.fullmatch(r'Fornecedor [ABC]: \d+ unidades',x)]==['Fornecedor A: 50 unidades','Fornecedor B: 30 unidades','Fornecedor C: 80 unidades']
    assert 'Estoque total: 160' in lines
    m=re.search(r'Tempo de execução: ([\d.]+) segundos',out);assert m and 2.8<=float(m[1])<5.8

def main():
    for cmd in ('kotlinc','java'):
        if not shutil.which(cmd): raise SystemExit(f'{cmd} não encontrado no PATH')
    BUILD.mkdir(exist_ok=True);GEN.mkdir(exist_ok=True)
    paths=sorted((ROOT/'examples/python').glob('*.py'))+[ROOT/'tests/core.py',ROOT/'tests/edge.py']; jobs=[]
    for p in paths:
        n=int(p.name[:2]) if p.name[:2].isdigit() else 16 if p.stem=='core' else 17
        out=(GEN if n<=15 else BUILD)/(p.stem+'.kt');out.write_text(transpile(p.read_text(encoding='utf-8'),f'examples.p{n:02}'),encoding='utf-8');jobs.append((p,n,out))
    jar=BUILD/'validation.jar';c=run(['kotlinc',str(ROOT/'runtime/PythonRuntime.kt'),*[str(j[2]) for j in jobs],'-include-runtime','-d',str(jar)],timeout=240)
    (BUILD/'compiler.log').write_text(c.stdout+c.stderr,encoding='utf-8')
    if c.returncode: print(c.stderr);return 1
    logs=[];fail=0
    for p,n,out in jobs:
        cls=f'examples.p{n:02}.'+p.stem[0].upper()+p.stem[1:]+'Kt'
        # Kotlin normaliza nomes de arquivo que começam por um dígito com underscore.
        if n<=15: cls=f'examples.p{n:02}._{p.stem}Kt'
        scenarios=SCENARIOS.get(n,[('default','4\n' if n==16 else '')])
        if n==11: scenarios=[(f'run{i}','') for i in range(5)]
        if n==16: scenarios=[('positivo','4\n'),('negativo','-1\n'),('zero','0\n')]
        for label,stdin in scenarios:
            a=run([sys.executable,str(p)],stdin);b=run(['java','-cp',str(jar),cls],stdin)
            try:
                assert a.returncode==0 and b.returncode==0, a.stderr+'\n'+b.stderr
                if n==11: tickets(a.stdout);tickets(b.stdout)
                elif n==12: async_ok(a.stdout);async_ok(b.stdout)
                else: assert a.stdout==b.stdout, ''.join(difflib.unified_diff(a.stdout.splitlines(True),b.stdout.splitlines(True),fromfile='Python',tofile='Kotlin'))
                msg=f'PASS {p.name} [{label}]'
            except AssertionError as e: fail+=1;msg=f'FAIL {p.name} [{label}] {e}'
            print(msg,flush=True);logs.append(msg)
            (BUILD/f'{n:02}_{label}.python.txt').write_text(a.stdout+a.stderr,encoding='utf-8');(BUILD/f'{n:02}_{label}.kotlin.txt').write_text(b.stdout+b.stderr,encoding='utf-8')
    msg=f'{len(logs)-fail}/{len(logs)} cenários aprovados';print(msg);logs.append(msg);(BUILD/'validation.txt').write_text('\n'.join(logs)+'\n',encoding='utf-8');return bool(fail)
if __name__=='__main__':raise SystemExit(main())
