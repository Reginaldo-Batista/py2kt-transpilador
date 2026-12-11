"""Emissão de Kotlin: fluxo de controle nativo, operações dinâmicas no runtime."""
import json
from .semantic import scope, target_names, fail

def q(s): return json.dumps(s,ensure_ascii=False).replace('$',r'\$')
def arr(xs): return 'listOf<Any?>('+', '.join(xs)+')'
def names(xs): return 'setOf<String>('+', '.join(map(q,xs))+')'
class Generator:
    def __init__(self): self.lines=[]; self.indent=0; self.uid=0
    def fresh(self,p='v'): self.uid+=1; return f'{p}{self.uid}'
    def emit(self,s): self.lines.append('    '*self.indent+s)
    def open(self,s): self.emit(s); self.indent+=1
    def close(self,s='}'): self.indent-=1; self.emit(s)
    def generate(self,tree,package=None):
        if package: self.emit('package '+package)
        self.emit('import py2kt.runtime.*'); self.emit('')
        self.open('fun main() {'); self.emit('val env = Frame()'); self.body(tree.body,'env',None); self.close(); return '\n'.join(self.lines)+'\n'
    def body(self,body,f,label):
        for n in body: self.stmt(n,f,label)
    def args(self,ps,f):
        return 'listOf<Param>('+', '.join('Param('+q(name)+', '+q(mode)+', '+(self.expr(default,f) if default else 'Missing')+')' for name,mode,ann,default in ps)+')'
    def function(self,n,f,closure=None):
        label=self.fresh('fn'); env=self.fresh('env'); local,glob,non=scope(n.body)
        self.open(f'{f}.set({q(n.name)}, PyFn({q(n.name)}, {self.args(n.params,f)}, {closure or f}, {names(local)}, {names(glob)}, {names(non)}, {str(n.async_).lower()}) {label}@ {{ {env} ->')
        self.body(n.body,env,label); self.emit('null'); self.close('})')
    def assignment(self,target,value,f):
        if target.kind=='name': self.emit(f'{f}.set({q(target.name)}, {value})')
        elif target.kind=='attr': self.emit(f'setAttr({self.expr(target.obj,f)}, {q(target.name)}, {value})')
        elif target.kind=='index': self.emit(f'setIndex({self.expr(target.obj,f)}, {self.expr(target.index,f)}, {value})')
        elif target.kind=='tuple':
            tmp=self.fresh(); self.emit(f'val {tmp} = unpack({value}, {len(target.items)})')
            for i,x in enumerate(target.items): self.assignment(x,f'{tmp}[{i}]',f)
        else: fail(target,'alvo inválido')
    def stmt(self,n,f,label):
        k=n.kind; e=lambda x:self.expr(x,f); b=lambda x:self.body(x,f,label)
        if k=='assign':
            val=e(n.value)
            if n.op!='=':
                op=q(n.op[:-1]); t=n.target
                if t.kind=='attr':
                    o=self.fresh(); self.emit(f'val {o} = {e(t.obj)}'); self.emit(f'setAttr({o}, {q(t.name)}, bin({op}, attr({o}, {q(t.name)}), {val}))'); return
                if t.kind=='index':
                    o=self.fresh(); ix=self.fresh(); self.emit(f'val {o} = {e(t.obj)}'); self.emit(f'val {ix} = {e(t.index)}'); self.emit(f'setIndex({o}, {ix}, bin({op}, index({o}, {ix}), {val}))'); return
                val=f'bin({op}, {e(t)}, {val})'
            self.assignment(n.target,val,f)
        elif k=='annotate':
            if n.value: self.assignment(n.target,e(n.value),f)
        elif k=='expr': self.emit(e(n.value))
        elif k=='return': self.emit(f'return@{label} '+(e(n.value) if n.value else 'null'))
        elif k=='raise':
            if not n.value: fail(n,'raise sem argumento não suportado')
            self.emit('throw asError('+e(n.value)+')')
        elif k in ('break','continue'): self.emit(k)
        elif k in ('pass','global','nonlocal'): self.emit('// '+k)
        elif k=='if':
            for i,(c,body) in enumerate(n.branches):
                self.open(('if' if i==0 else 'else if')+' (truth('+e(c)+')) {'); b(body); self.close()
            if n.other: self.open('else {'); b(n.other); self.close()
        elif k=='while': self.open('while (truth('+e(n.cond)+')) {'); b(n.body); self.close()
        elif k=='for':
            v=self.fresh(); self.open(f'for ({v} in iterable({e(n.iterable)})) {{'); self.assignment(n.target,v,f); b(n.body); self.close()
        elif k=='match':
            v=self.fresh(); self.emit(f'val {v} = {e(n.value)}'); self.open('when {')
            for p,body in n.cases:
                self.open(('else' if p.kind=='name' else f'equal({v}, {e(p)})')+' -> {'); b(body); self.close()
            self.close()
        elif k=='def': self.function(n,f)
        elif k=='class':
            c=self.fresh('cls'); self.emit(f'val {c} = Frame({f})'); fields=[]; props=[]
            for st in n.body:
                if st.kind=='def':
                    self.function(st,c,closure=f)
                    if any(d.kind=='name' and d.name=='property' for d in st.decorators): props.append(st.name)
                elif st.kind=='annotate': fields.append(st.target.name); self.stmt(st,c,label)
                else: self.stmt(st,c,label)
            dc=any(d.kind=='name' and d.name=='dataclass' for d in n.decorators)
            self.emit(f'{f}.set({q(n.name)}, makeClass({q(n.name)}, {arr([e(x) for x in n.bases])}, {c}.values, listOf<String>({", ".join(map(q,fields))}), {names(props)}, {str(dc).lower()}))')
        elif k=='import':
            if n.names:
                for name in n.names: self.emit(f'{f}.set({q(name)}, importName({q(n.module)}, {q(name)}))')
            else: self.emit(f'{f}.set({q(n.module)}, Module({q(n.module)}))')
        elif k=='try':
            ok=self.fresh('ok'); err=self.fresh('err')
            if n.final: self.open('try {')
            if n.other: self.emit(f'var {ok} = false')
            if n.handlers:
                self.open('try {'); b(n.body)
                if n.other: self.emit(f'{ok} = true')
                self.close(); self.open(f'catch ({err}: PyError) {{')
                for i,(typ,name,body) in enumerate(n.handlers):
                    cond=f'matchesError({err}, {e(typ)})' if typ else 'true'
                    self.open(('if' if i==0 else 'else if')+f' ({cond}) {{')
                    if name: self.emit(f'{f}.set({q(name)}, {err})')
                    b(body); self.close()
                self.emit(f'else throw {err}'); self.close()
            else: b(n.body)
            if n.other: self.open(f'if ({ok}) {{'); b(n.other); self.close()
            if n.final: self.close(); self.open('finally {'); b(n.final); self.close()
        elif k=='with':
            lock=self.fresh('lock'); self.emit(f'val {lock} = asLock({e(n.value)})'); self.emit(f'{lock}.lock()'); self.open('try {'); b(n.body); self.close(); self.open('finally {'); self.emit(f'{lock}.unlock()'); self.close()
        else: fail(n,'comando sem tradução: '+k)
    def expr(self,n,f):
        k=n.kind; e=lambda x:self.expr(x,f)
        if k=='name': return f'{f}.get({q(n.name)})'
        if k=='literal':
            if n.type=='STRING': return q(n.value)
            if n.type=='True': return 'true'
            if n.type=='False': return 'false'
            if n.type=='None': return 'null'
            if n.type=='FLOAT': return f'floatLiteral({q(n.value)})'
            if n.type=='IMAGINARY': return f'Complex(0.0, {float(n.value[:-1])})'
            return f'intLiteral({q(str(int(n.value,2) if n.type=="BINARY_INTEGER" else int(n.value)))})'
        if k in ('list','tuple','set'): return {'list':'pyList','tuple':'pyTuple','set':'pySet'}[k]+'('+arr([e(x) for x in n.items])+')'
        if k=='dict': return 'pyDict(listOf<Pair<Any?,Any?>>('+', '.join(f'({e(a)} to {e(b)})' for a,b in n.items)+'))'
        if k=='attr': return f'attr({e(n.obj)}, {q(n.name)})'
        if k=='index': return f'index({e(n.obj)}, {e(n.index)})'
        if k=='call': return f'call({e(n.func)}, {arr([e(x) for x in n.args])}, linkedMapOf<String,Any?>('+', '.join(f'{q(a)} to {e(b)}' for a,b in n.kwargs)+'))'
        if k=='binary':
            if n.op in ('and','or'): return f'py{n.op.title()}({e(n.left)}) {{ {e(n.right)} }}'
            return f'bin({q(n.op)}, {e(n.left)}, {e(n.right)})'
        if k=='unary': return f'unary({q(n.op)}, {e(n.value)})'
        if k=='compare': return 'compareChain('+e(n.left)+', listOf<Pair<String,()->Any?>>('+', '.join(f'({q(op)} to {{ {e(v)} }})' for op,v in n.parts)+'))'
        if k=='conditional': return f'(if (truth({e(n.cond)})) {e(n.yes)} else {e(n.no)})'
        if k=='strings': return 'concat('+arr([e(x) for x in n.items])+')'
        if k=='fstring': return 'concat('+arr([q(p) if isinstance(p,str) else f'formatValue({e(p[0])}, {q(p[1])})' for p in n.parts])+')'
        if k=='lambda':
            env=self.fresh('env'); return f'PyFn("<lambda>", {self.args(n.params,f)}, {f}, emptySet(), emptySet(), emptySet(), false) {{ {env} -> {self.expr(n.value,env)} }}'
        if k=='await': return f'awaitValue({e(n.value)})'
        if k=='comp':
            env=self.fresh('env'); tmp=self.fresh('item'); local=names(sorted(target_names(n.target)))
            # Generate real Kotlin loop within run expression; target bindings isolated.
            oldlines,oldindent=self.lines,self.indent; self.lines=[]; self.indent=0
            self.assignment(n.target,tmp,env); assignments='; '.join(s.strip() for s in self.lines); self.lines,self.indent=oldlines,oldindent
            result=self.fresh('result'); init={'list':'mutableListOf<Any?>()','set':'linkedSetOf<Any?>()','dict':'linkedMapOf<Any?,Any?>()'}[n.collection]
            act=f'{result}[{self.expr(n.key,env)}] = {self.expr(n.value,env)}' if n.collection=='dict' else f'{result}.add({self.expr(n.value,env)})'
            cond=f'if (truth({self.expr(n.cond,env)})) ' if n.cond else ''
            return f'run {{ val {env} = Frame({f}, {local}); val {result} = {init}; for ({tmp} in iterable({e(n.iterable)})) {{ {assignments}; {cond}{{ {act} }}'+('()' if not n.cond else '')+f' }}; {result} }}'
        fail(n,'expressão sem tradução: '+k)
