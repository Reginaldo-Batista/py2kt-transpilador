import unittest
from pathlib import Path
from src.lexer import lex, LexError
from src.parser import parse, ParseError
from src.semantic import validate, SemanticError
from src.main import transpile

class LexerTests(unittest.TestCase):
    def test_tokens(self):
        self.assertEqual([t.kind for t in lex('x = 20\n')],['IDENTIFIER','=','INTEGER','NEWLINE','EOF'])
    def test_indentation(self):
        ts=lex('if True:\n    if True:\n        x=1\n    x=2\nx=3')
        self.assertEqual([t.kind for t in ts].count('INDENT'),2)
        self.assertEqual([t.kind for t in ts].count('DEDENT'),2)
    def test_multiline(self):
        ts=lex('x = [\n    1, # comment\n    2\n]\n')
        self.assertEqual([t.kind for t in ts].count('NEWLINE'),1)
        self.assertNotIn('INDENT',[t.kind for t in ts])
    def test_literals(self):
        self.assertEqual([t.kind for t in lex('0b101 4j 1.5 r"a\\b" f"{x}" True None')][:-2],['BINARY_INTEGER','IMAGINARY','FLOAT','RAW_STRING','FSTRING','True','None'])
    def test_errors(self):
        for s in ['x=$','x="abc','x=[1','x=[1)','if True:\n    x=1\n  x=2']:
            with self.subTest(s=s),self.assertRaises(LexError): lex(s)
class ParserTests(unittest.TestCase):
    def test_precedence(self):
        x=parse(lex('x=2+3*4')).body[0].value
        self.assertEqual((x.op,x.right.op),('+','*'))
    def test_power(self):
        x=parse(lex('x=-2**3**2')).body[0].value
        self.assertEqual(x.kind,'unary');self.assertEqual(x.value.right.op,'**')
    def test_bool(self):
        x=parse(lex('x=not a and b or c')).body[0].value
        self.assertEqual(x.op,'or');self.assertEqual(x.left.op,'and');self.assertEqual(x.left.left.op,'not')
    def test_missing_colon(self):
        with self.assertRaises(ParseError): parse(lex('if True\n    x=1'))
    def test_missing_operand(self):
        with self.assertRaises(ParseError): parse(lex('x=1+'))
    def test_originals(self):
        for p in Path('examples/python').glob('*.py'):
            with self.subTest(p=p): validate(parse(lex(p.read_text())))
class SemanticTests(unittest.TestCase):
    def test_invalid_context(self):
        for s in ['break','return 1','nonlocal x','await f()','1=3','import os']:
            with self.subTest(s=s),self.assertRaises(SemanticError): validate(parse(lex(s)))
    def test_codegen(self):
        k=transpile('x=1\nwhile x < 3:\n    x += 1\nprint(x)')
        self.assertIn('while (truth(',k);self.assertIn('bin("+"',k);self.assertIn('fun main()',k)
if __name__=='__main__': unittest.main()
