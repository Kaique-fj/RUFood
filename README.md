# RUFood

Trabalho Prático de Orientação a Objetos (DCC/UFJF) — sistema de venda de comidas em Java 11 + Maven + Swing.

**Autores:** Rodrigo Mendonça Rizzo (202665078A), Ian Dolabela Mendonça (202665237A), Kaique Silveira da Silva (202665043A),
Gabriel Paixão Troccoli (202565143AB), Arthur Von-Held (202565006AB), Guilherme Chicarelli Rodrigues (202565037AB).

## Compilar e executar
```
mvn clean package          # compila, roda os testes JUnit e gera target/rufood.jar
java -jar target/rufood.jar
```

Opções: `--resetar` (recria a base de exemplo e abre o sistema) e `--gerar` (recria sem abrir janela).

## Logins de demonstração (senha de todos: 1234)
ana@rufood.com, bruno@rufood.com (clientes) · pizzaria@rufood.com, sushi@rufood.com, lanches@rufood.com (restaurantes) ·
carlos@rufood.com, dani@rufood.com (motoboys)

## Documentação
- `docs/Documentacao_RUFood.pdf` — documentação entregue (regerar com `python3 docs/gerar_documentacao.py`; preencher `URL_GITHUB` no topo do script).
- `docs/Roteiro_Teste_Manual_GUI.md` — roteiro para conferir a interface gráfica antes da entrega.
- `docs/Guia_Commits_GitHub.md` — como o grupo organiza os commits de todos os integrantes.
