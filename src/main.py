"""Interface de linha de comando do Py2Kt."""
import argparse, json, sys
from dataclasses import asdict
from pathlib import Path
from .lexer import lex
from .parser import parse
from .semantic import validate
from .code_generator import Generator

def transpile(source, package=None):
    tree=parse(lex(source)); validate(tree); return Generator().generate(tree,package)

def main():
    p=argparse.ArgumentParser(description='Py2Kt: transpilador Python → Kotlin/JVM')
    p.add_argument('source',type=Path); p.add_argument('-o','--output',type=Path)
    p.add_argument('--tokens',action='store_true'); p.add_argument('--ast',action='store_true'); p.add_argument('--symbols',action='store_true'); p.add_argument('--package')
    args=p.parse_args()
    try:
        source=args.source.read_text(encoding='utf-8'); tokens=lex(source)
        if args.tokens:
            for t in tokens: print(f'{t.line:4}:{t.column:<3} {t.kind:16} {t.value!r}')
            return 0
        tree=parse(tokens)
        if args.ast: print(json.dumps(asdict(tree),ensure_ascii=False,indent=2)); return 0
        symbols=validate(tree)
        if args.symbols: print(json.dumps(dict(zip(('locals','globals','nonlocals'),symbols)),indent=2,ensure_ascii=False)); return 0
        out=Generator().generate(tree,args.package)
        if args.output: args.output.parent.mkdir(parents=True,exist_ok=True); args.output.write_text(out,encoding='utf-8')
        else: print(out,end='')
        return 0
    except (ValueError,OSError) as exc: print(f'{args.source}: {exc}',file=sys.stderr); return 1
if __name__=='__main__': raise SystemExit(main())
