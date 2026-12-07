# RUFood

Trabalho Prático de Orientação a Objetos (DCC/UFJF) — sistema de venda de comidas em Java 11 + Maven + Swing.

**Autores:** Rodrigo Mendonça Rizzo (202665078A), Ian Dolabela Mendonça (202665237A), Kaique Silveira da Silva (202665043A),
Gabriel Paixão Troccoli (202565143AB), Arthur Von-Held (202565006AB), Guilherme Chicarelli Rodrigues (202565037AB).

## Compilar e executar
```
mvn clean package               # compila, roda os testes JUnit e gera target/rufood.jar
java -jar target/rufood.jar     # executa o sistema
mvn compile exec:java           # compila e executa direto pelo Maven
java -jar target/rufood.jar --resetar  # apaga e recria a base de demonstração
```
## Usuários de demonstração (Senha padrão: `1234`)

* **Clientes:** `ana@rufood.com`, `bruno@rufood.com`
* **Restaurantes:** `pizzaria@rufood.com`, `sushi@rufood.com`, `lanches@rufood.com`
* **Motoboys:** `carlos@rufood.com`, `dani@rufood.com`
