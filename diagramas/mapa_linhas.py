#!/usr/bin/env python3
"""
Mapa de linhas do projeto RUFood (para preencher a coluna "Linhas" do relatorio).

Uso:
    python mapa_linhas.py <pasta-do-projeto>            # imprime tudo
    python mapa_linhas.py <pasta-do-projeto> Pedido     # so arquivos cujo nome contem "Pedido"
    python mapa_linhas.py <pasta-do-projeto> > mapa.md  # salva em arquivo

Para cada .java mostra: faixa de linhas da classe/interface/enum e a linha
de cada metodo e construtor. Rode DEPOIS do congelamento do codigo, porque
qualquer alteracao muda os numeros.
"""
import re
import sys
from pathlib import Path

TIPO = re.compile(r'^\s*(?:public\s+|protected\s+|private\s+)?(?:abstract\s+|final\s+|static\s+)*'
                  r'(class|interface|enum)\s+(\w+)')
METODO = re.compile(
    r'^\s*(?:@\w+\s+)*(?:public|protected|private)\s+'
    r'(?:(?:static|final|abstract|default|synchronized)\s+)*'
    r'(?:<[^>]+>\s+)?(?:[\w<>\[\],.? ]+\s+)?(\w+)\s*\('
    r'(?:[^)]*\)\s*(?:throws[\w,\s.]+)?\s*(?:\{.*|;)?|[^)]*)$')


def analisar(arq: Path, raiz: Path):
    linhas = arq.read_text(encoding="utf-8", errors="replace").splitlines()
    total = len(linhas)
    tipos, metodos = [], []
    for i, txt in enumerate(linhas, start=1):
        m = TIPO.match(txt)
        if m and not txt.lstrip().startswith(("*", "//")):
            tipos.append((i, m.group(1), m.group(2)))
            continue
        s = txt.strip()
        if s.startswith(("*", "//", "/*", "return ", "throw ", "new ")):
            continue
        m = METODO.match(txt)
        if m and "=" not in txt.split("(")[0]:
            nome = m.group(1)
            if nome and nome not in ("if", "for", "while", "switch", "catch"):
                metodos.append((i, nome))
    return total, tipos, metodos


def main():
    if len(sys.argv) < 2:
        print(__doc__)
        sys.exit(1)
    raiz = Path(sys.argv[1])
    filtro = sys.argv[2].lower() if len(sys.argv) > 2 else ""
    src = raiz / "src" / "main" / "java"
    if not src.exists():
        print(f"Nao achei {src}")
        sys.exit(1)
    print("# Mapa de linhas (gerado por mapa_linhas.py)\n")
    for arq in sorted(src.rglob("*.java")):
        if filtro and filtro not in arq.name.lower():
            continue
        total, tipos, metodos = analisar(arq, raiz)
        rel = arq.relative_to(src).as_posix()
        if tipos:
            ini, kind, nome = tipos[0]
            print(f"## {rel}  ({kind} {nome}: linhas {ini}-{total})")
        else:
            print(f"## {rel}  (linhas 1-{total})")
        for i, nome in metodos:
            print(f"- {nome}: linha {i}")
        print()


if __name__ == "__main__":
    main()
