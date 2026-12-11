"""Validação estrutural e classificação de nomes por escopo.
Tipos de valores são representados dinamicamente no backend; a análise não
pretende provar estaticamente a tipagem de um programa Python arbitrário.
"""
from .ast_nodes import Node
class SemanticError(ValueError): pass
MODULES={'functools':{'reduce'},'abc':{'ABC','abstractmethod'},'decimal':{'Decimal'},'dataclasses':{'dataclass'},'enum':{'Enum'},'threading':{'Thread','Lock'},'time':{'sleep','perf_counter'},'random':{'uniform'},'asyncio':{'sleep','gather','run'},'re':{'fullmatch'}}
def fail(n,msg): raise SemanticError(f'{n.line}:{n.column}: {msg}')
def target_names(n):
    if n.kind=='name': return {n.name}
    if n.kind=='tuple': return set().union(*(target_names(x) for x in n.items))
    if n.kind in ('index','attr'): return set()
    fail(n,'alvo de atribuição inválido')
def scope(body):
    local=set(); glob=set(); non=set()
    def scan(stmts):
        for n in stmts:
            k=n.kind
            if k=='global': glob.update(n.names)
            elif k=='nonlocal': non.update(n.names)
            elif k in ('def','class'): local.add(n.name)
            elif k in ('assign','annotate','for'): local.update(target_names(n.target)); scan(n.data.get('body',[]))
            elif k=='import': local.update(n.names or [n.module])
            elif k=='if':
                for _,b in n.branches: scan(b)
                scan(n.other)
            elif k=='match':
                for _,b in n.cases: scan(b)
            elif k=='try':
                scan(n.body); scan(n.other); scan(n.final)
                for _,name,b in n.handlers:
                    if name: local.add(name)
                    scan(b)
            elif k in ('while','with'): scan(n.body)
    scan(body); return sorted(local-glob-non),sorted(glob),sorted(non)
def validate(tree):
    def visit(x,fn=False,loop=False,async_=False):
        if isinstance(x,(list,tuple)):
            for y in x: visit(y,fn,loop,async_)
            return
        if not isinstance(x,Node): return
        k=x.kind
        if k in ('break','continue') and not loop: fail(x,k+' fora de laço')
        if k=='return' and not fn: fail(x,'return fora de função')
        if k=='nonlocal' and not fn: fail(x,'nonlocal fora de função')
        if k=='await' and not async_: fail(x,'await fora de função assíncrona')
        if k in ('assign','annotate','for','comp'): target_names(x.target)
        if k=='import':
            if x.module not in MODULES or not set(x.names)<=MODULES[x.module]: fail(x,'importação não suportada: '+x.module)
        if k=='def':
            names=[p[0] for p in x.params]
            if len(names)!=len(set(names)): fail(x,'parâmetros duplicados')
            local,glob,non=scope(x.body)
            if set(glob)&set(non) or set(names)&(set(glob)|set(non)): fail(x,'declaração de escopo conflitante')
            visit(x.body,True,False,x.async_); return
        if k=='class': visit(x.body,False,False,False); return
        if k in ('for','while'):
            visit(x.body,fn,True,async_)
            for a,v in x.data.items():
                if a!='body': visit(v,fn,loop,async_)
            return
        if k=='match':
            for pat,_ in x.cases:
                if pat.kind!='literal' and not (pat.kind=='name' and pat.name=='_'): fail(pat,'apenas padrões literais e _ são suportados')
        for v in x.data.values(): visit(v,fn,loop,async_)
    visit(tree); return scope(tree.body)
