"""Parser descendente recursivo; níveis de precedência separados."""
from .lexer import lex, decode_string
from .ast_nodes import Node
import re
class ParseError(ValueError): pass
class Parser:
    def __init__(self,tokens): self.tokens=tokens; self.i=0
    @property
    def t(self): return self.tokens[self.i]
    def at(self,*ks): return self.t.kind in ks or (self.t.kind=='IDENTIFIER' and self.t.value in ks)
    def take(self): t=self.t; self.i+=1; return t
    def match(self,*ks): return self.take() if self.at(*ks) else None
    def expect(self,k):
        if not self.at(k): self.fail(f'esperado {k}, encontrado {self.t.kind} ({self.t.value!r})')
        return self.take()
    def fail(self,msg): raise ParseError(f'{self.t.line}:{self.t.column}: {msg}')
    def node(self,k,t,**data): return Node(k,t.line,t.column,data)
    def program(self):
        t=self.t; body=[]
        while not self.at('EOF'): body.append(self.statement())
        self.expect('EOF'); return self.node('program',t,body=body)
    def block(self):
        self.expect(':'); self.expect('NEWLINE'); self.expect('INDENT'); body=[]
        while not self.at('DEDENT','EOF'): body.append(self.statement())
        self.expect('DEDENT')
        if not body: self.fail('bloco vazio')
        return body
    def name(self): return self.expect('IDENTIFIER').value
    def statement(self):
        t=self.t; k=t.value; n=lambda kind,**d:self.node(kind,t,**d)
        if self.match('@'):
            dec=[self.expression()]; self.expect('NEWLINE')
            while self.match('@'): dec.append(self.expression()); self.expect('NEWLINE')
            x=self.statement()
            if x.kind not in ('def','class'): self.fail('decorador requer função ou classe')
            x.data['decorators']=dec; return x
        if self.match('if'):
            branches=[(self.expression(),self.block())]
            while self.match('elif'): branches.append((self.expression(),self.block()))
            other=self.block() if self.match('else') else []
            return n('if',branches=branches,other=other)
        if self.match('while'): return n('while',cond=self.expression(),body=self.block())
        if self.match('for'):
            target=self.targets(); self.expect('in'); return n('for',target=target,iterable=self.expression(),body=self.block())
        if self.at('match') and self.tokens[self.i+1].kind not in ('=','('):
            self.take(); value=self.expression(); self.expect(':'); self.expect('NEWLINE'); self.expect('INDENT'); cases=[]
            while self.match('case'):
                pat=self.expression(); cases.append((pat,self.block()))
            self.expect('DEDENT'); return n('match',value=value,cases=cases)
        if self.at('def','async'):
            async_=bool(self.match('async')); self.expect('def'); name=self.name(); self.expect('('); params=self.params(')'); self.expect(')')
            annotation=self.expression() if self.match('->') else None
            return n('def',name=name,params=params,annotation=annotation,body=self.block(),decorators=[],async_=async_)
        if self.match('class'):
            name=self.name(); bases=[]
            if self.match('('):
                if not self.at(')'): bases=self.expr_list(')')
                self.expect(')')
            return n('class',name=name,bases=bases,body=self.block(),decorators=[])
        if self.match('try'):
            body=self.block(); handlers=[]; other=[]; final=[]
            while self.match('except'):
                typ=None if self.at(':') else self.expression(); name=self.name() if self.match('as') else None
                handlers.append((typ,name,self.block()))
            if self.match('else'): other=self.block()
            if self.match('finally'): final=self.block()
            if not handlers and not final: self.fail('try requer except ou finally')
            return n('try',body=body,handlers=handlers,other=other,final=final)
        if self.match('with'): return n('with',value=self.expression(),body=self.block())
        if self.match('import'):
            name=self.name(); self.expect('NEWLINE'); return n('import',module=name,names=[])
        if self.match('from'):
            module=self.name(); self.expect('import'); names=[self.name()]
            while self.match(','): names.append(self.name())
            self.expect('NEWLINE'); return n('import',module=module,names=names)
        if self.at('global','nonlocal'):
            self.take(); names=[self.name()]
            while self.match(','): names.append(self.name())
            self.expect('NEWLINE'); return n(k,names=names)
        if self.at('break','continue','pass'):
            self.take(); self.expect('NEWLINE'); return n(k)
        if self.at('return','raise'):
            self.take(); value=None if self.at('NEWLINE') else self.tuple_expr('NEWLINE'); self.expect('NEWLINE'); return n(k,value=value)
        left=self.tuple_expr('NEWLINE','=','=','+=','-=','*=','/=')
        if self.match(':'):
            annotation=self.expression(); value=self.expression() if self.match('=') else None
            self.expect('NEWLINE'); return n('annotate',target=left,annotation=annotation,value=value)
        if self.at('=','+=','-=','*=','/='):
            op=self.take().value; value=self.tuple_expr('NEWLINE'); self.expect('NEWLINE'); return n('assign',target=left,op=op,value=value)
        self.expect('NEWLINE'); return n('expr',value=left)
    def params(self,end):
        ps=[]
        while not self.at(end):
            mode=self.take().value if self.at('*','**') else ''; name=self.name()
            ann=self.expression() if end==')' and self.match(':') else None
            default=self.expression() if self.match('=') else None
            ps.append((name,mode,ann,default))
            if not self.match(','): break
        return ps
    def targets(self):
        t=self.t; xs=[self.postfix()]
        while self.match(','): xs.append(self.postfix())
        return xs[0] if len(xs)==1 else self.node('tuple',t,items=xs)
    def tuple_expr(self,*end):
        t=self.t; xs=[self.expression()]
        if not self.match(','): return xs[0]
        while not self.at(*end):
            xs.append(self.expression())
            if not self.match(','): break
        return self.node('tuple',t,items=xs)
    def expr_list(self,end):
        xs=[self.expression()]
        while self.match(',') and not self.at(end): xs.append(self.expression())
        return xs
    def expression(self):
        t=self.t
        if self.match('lambda'):
            params=self.params(':'); self.expect(':'); return self.node('lambda',t,params=params,value=self.expression())
        x=self.or_expr()
        if self.match('if'):
            cond=self.or_expr(); self.expect('else'); return self.node('conditional',t,yes=x,cond=cond,no=self.expression())
        return x
    def chain(self,sub,ops):
        x=sub()
        while self.at(*ops):
            t=self.take(); x=self.node('binary',t,op=t.value,left=x,right=sub())
        return x
    def or_expr(self): return self.chain(self.and_expr,('or',))
    def and_expr(self): return self.chain(self.not_expr,('and',))
    def not_expr(self):
        if (t:=self.match('not')): return self.node('unary',t,op='not',value=self.not_expr())
        return self.compare()
    def compare(self):
        x=self.bit_or(); parts=[]; t=self.t
        while self.at('==','!=','<','>','<=','>=','in','is','not'):
            op=self.take().value
            if op=='not': self.expect('in'); op='not in'
            elif op=='is' and self.match('not'): op='is not'
            parts.append((op,self.bit_or()))
        return self.node('compare',t,left=x,parts=parts) if parts else x
    def bit_or(self): return self.chain(self.bit_xor,('|',))
    def bit_xor(self): return self.chain(self.bit_and,('^',))
    def bit_and(self): return self.chain(self.shift,('&',))
    def shift(self): return self.chain(self.add,('<<','>>'))
    def add(self): return self.chain(self.mul,('+','-'))
    def mul(self): return self.chain(self.unary,('*','/','//','%'))
    def unary(self):
        if (t:=self.match('+','-','~')): return self.node('unary',t,op=t.value,value=self.unary())
        return self.power()
    def power(self):
        x=self.postfix()
        if (t:=self.match('**')): return self.node('binary',t,op='**',left=x,right=self.unary())
        return x
    def postfix(self):
        if (t:=self.match('await')): return self.node('await',t,value=self.postfix())
        x=self.primary()
        while True:
            t=self.t
            if self.match('.'):
                x=self.node('attr',t,obj=x,name=self.name())
            elif self.match('['):
                ix=self.expression(); self.expect(']'); x=self.node('index',t,obj=x,index=ix)
            elif self.match('('):
                args=[]; kwargs=[]
                while not self.at(')'):
                    if self.at('IDENTIFIER') and self.tokens[self.i+1].kind=='=':
                        name=self.name(); self.expect('='); kwargs.append((name,self.expression()))
                    else:
                        value=self.expression()
                        if self.at('for'): value=self.comprehension(t,'list',value,None)
                        args.append(value)
                    if not self.match(','): break
                self.expect(')'); x=self.node('call',t,func=x,args=args,kwargs=kwargs)
            else: return x
    def comprehension(self,t,kind,value,key):
        self.expect('for'); target=self.targets(); self.expect('in'); iterable=self.or_expr(); cond=self.or_expr() if self.match('if') else None
        return self.node('comp',t,collection=kind,value=value,key=key,target=target,iterable=iterable,cond=cond)
    def primary(self):
        t=self.take(); k=t.kind; n=lambda kind,**d:self.node(kind,t,**d)
        if k=='IDENTIFIER': return n('name',name=t.value)
        if k in ('INTEGER','FLOAT','BINARY_INTEGER','IMAGINARY','True','False','None'): return n('literal',type=k,value=t.value)
        if k in ('STRING','RAW_STRING','FSTRING'):
            xs=[self.string(t)]
            while self.at('STRING','RAW_STRING','FSTRING'): xs.append(self.string(self.take()))
            return xs[0] if len(xs)==1 else n('strings',items=xs)
        if k=='(':
            if self.match(')'): return n('tuple',items=[])
            x=self.tuple_expr(')'); self.expect(')'); return x
        if k=='[':
            if self.match(']'): return n('list',items=[])
            x=self.expression()
            if self.at('for'): result=self.comprehension(t,'list',x,None)
            else:
                xs=[x]
                while self.match(',') and not self.at(']'): xs.append(self.expression())
                result=n('list',items=xs)
            self.expect(']'); return result
        if k=='{':
            if self.match('}'): return n('dict',items=[])
            x=self.expression()
            if self.match(':'):
                val=self.expression()
                if self.at('for'): result=self.comprehension(t,'dict',val,x)
                else:
                    pairs=[(x,val)]
                    while self.match(',') and not self.at('}'):
                        key=self.expression(); self.expect(':'); pairs.append((key,self.expression()))
                    result=n('dict',items=pairs)
            elif self.at('for'): result=self.comprehension(t,'set',x,None)
            else:
                xs=[x]
                while self.match(',') and not self.at('}'): xs.append(self.expression())
                result=n('set',items=xs)
            self.expect('}'); return result
        raise ParseError(f'{t.line}:{t.column}: expressão inesperada: {t.kind}')
    def string(self,t):
        if t.kind!='FSTRING': return self.node('literal',t,type='STRING',value=t.value if t.kind=='RAW_STRING' else decode_string(t.value))
        parts=[]; s=t.value; i=0; buf=''
        while i<len(s):
            if s[i:i+2] in ('{{','}}'): buf+=s[i]; i+=2; continue
            if s[i]=='{':
                if buf: parts.append(decode_string(buf)); buf=''
                end=s.find('}',i+1)
                if end<0: self.fail('f-string não encerrada')
                field=s[i+1:end]; expression,sep,fmt=field.partition(':'); p=Parser(lex(expression)); expr=p.expression(); p.expect('NEWLINE'); p.expect('EOF'); parts.append((expr,fmt)); i=end+1
            elif s[i]=='}': self.fail('chave isolada em f-string')
            else: buf+=s[i]; i+=1
        if buf: parts.append(decode_string(buf))
        return self.node('fstring',t,parts=parts)

def parse(tokens): return Parser(tokens).program()
