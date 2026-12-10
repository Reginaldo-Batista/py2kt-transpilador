"""Scanner manual: uma passagem, pilha de indentação e delimitadores."""
from dataclasses import dataclass
import re

KEYWORDS = set('if elif else while for in break continue pass def return lambda global nonlocal class and or not is try except raise finally import from as with async await True False None'.split())
OPERATORS = sorted('** // += -= *= /= == != >= <= << >> -> + - * / % = > < & | ^ ~ ( ) [ ] { } : , . @'.split(), key=len, reverse=True)
NUMBER = re.compile(r'0[bB][01]+|(?:\d+(?:\.\d*)?|\.\d+)(?:[eE][+-]?\d+)?[jJ]?')
IDENT = re.compile(r'[^\W\d]\w*', re.UNICODE)
@dataclass(frozen=True)
class Token:
    kind: str
    value: str
    line: int
    column: int

class LexError(ValueError): pass

def lex(text):
    tokens=[]; indents=[0]; delimiters=[]; line=1
    def emit(k,v,c): tokens.append(Token(k,v,line,c))
    for line, raw in enumerate(text.splitlines(),1):
        i=0
        while i<len(raw) and raw[i] in ' \t': i+=1
        if not raw[i:] or raw[i]=='#': continue
        if not delimiters:
            if '\t' in raw[:i]: raise LexError(f'{line}:1: use espaços na indentação')
            if i>indents[-1]: indents.append(i); emit('INDENT','',1)
            else:
                while i<indents[-1]: indents.pop(); emit('DEDENT','',1)
                if i!=indents[-1]: raise LexError(f'{line}:1: indentação inconsistente')
        while i<len(raw):
            c=raw[i]; start=i
            if c.isspace(): i+=1; continue
            if c=='#': break
            prefix=''
            if c in 'fFrR' and i+1<len(raw) and raw[i+1] in "\"'": prefix=c.lower(); i+=1; c=raw[i]
            if c in "\"'":
                q=c; i+=1; body=i
                while i<len(raw) and raw[i]!=q:
                    if raw[i]=='\\': i+=2
                    else: i+=1
                if i>=len(raw): raise LexError(f'{line}:{start+1}: string não encerrada')
                emit({'f':'FSTRING','r':'RAW_STRING','':'STRING'}[prefix],raw[body:i],start+1); i+=1; continue
            m=NUMBER.match(raw,i)
            if m:
                v=m.group(); k='IMAGINARY' if v[-1].lower()=='j' else 'BINARY_INTEGER' if v.lower().startswith('0b') else 'FLOAT' if any(x in v.lower() for x in '.e') else 'INTEGER'
                emit(k,v,i+1); i=m.end(); continue
            m=IDENT.match(raw,i)
            if m:
                v=m.group(); emit(v if v in KEYWORDS else 'IDENTIFIER',v,i+1); i=m.end(); continue
            op=next((x for x in OPERATORS if raw.startswith(x,i)),None)
            if not op: raise LexError(f'{line}:{i+1}: caractere inválido {c!r}')
            if op in ('(','[','{'): delimiters.append(op)
            elif op in (')',']','}'):
                if not delimiters or delimiters.pop()!={')':'(',']':'[','}':'{'}[op]: raise LexError(f'{line}:{i+1}: delimitador incompatível')
            emit(op,op,i+1); i+=len(op)
        if not delimiters: emit('NEWLINE','',len(raw)+1)
    if delimiters: raise LexError(f'{line}:1: delimitador não encerrado')
    while len(indents)>1: indents.pop(); emit('DEDENT','',1)
    emit('EOF','',1); return tokens

def decode_string(s):
    """Escapes do subconjunto; não usa literal_eval nem parser nativo."""
    escapes={'n':'\n','r':'\r','t':'\t','\\':'\\','"':'"',"'":"'",'b':'\b','f':'\f'}
    return re.sub(r'\\(.)',lambda m: escapes.get(m[1],m[0]),s)
