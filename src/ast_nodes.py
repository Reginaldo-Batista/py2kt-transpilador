"""Nós próprios da árvore sintática abstrata, independentes do backend."""
from dataclasses import dataclass, field
@dataclass
class Node:
    kind: str
    line: int
    column: int
    data: dict = field(default_factory=dict)
    def __getattr__(self, key):
        try: return self.data[key]
        except KeyError: raise AttributeError(key) from None
