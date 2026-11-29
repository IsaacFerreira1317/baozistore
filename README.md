# Baozi Store — API REST (Spring Boot + MySQL)

API acadêmica para controle de clientes, produtos e pedidos de uma loja de pãozinho chinês (Baozi).

## Tecnologias
Java 17 · Spring Boot 3.5 · Spring Web · Spring Data JPA (Hibernate) · MySQL 8 · Maven · Postman

## Situação fictícia do trabalho

A **Baozi Store** é uma pequena loja que vende **pão chinês**. Para melhorar a organização do negócio, foi criado
um sistema simples para controlar clientes, produtos e pedidos. Um cliente chamado **IsaacSantos5280711** (Isaac Santos,
RU 5280711) realizou seu cadastro no sistema. O produto vendido pela loja chama-se **Baozi Tradicional** e é vendido
por unidade. Em um determinado momento, o cliente realizou um pedido de **3** unidades do produto. O sistema registra o
cliente, o produto comprado e a quantidade solicitada, facilitando o controle da loja.

Para reproduzir isso: faça os testes 1, 2 e 3 do Postman (a coleção já usa esses dados), **ou** coloque
`baozi.dados-iniciais=true` no `application.properties` para o sistema cadastrar tudo ao iniciar (use um banco vazio;
nesse caso os testes 1 a 3 criariam registros adicionais).

## Como executar

1. Instale: JDK 17+, MySQL 8 e uma IDE (IntelliJ já traz o Maven embutido).
2. Edite `src/main/resources/application.properties` e troque `SUA_SENHA_AQUI` pela senha do seu MySQL
   (e o usuário, se não for `root`). O banco `baozi_store` é criado sozinho.
3. Abra a pasta na IDE, aguarde o Maven baixar as dependências e execute `BaozistoreApplication`.
   Ou, com Maven instalado: `mvn spring-boot:run`.
4. Sucesso quando aparecer no console: `Started BaozistoreApplication ... Tomcat started on port 8080`.
5. Importe `postman/BaoziStore.postman_collection.json` no Postman e execute na ordem.

## Estrutura

```
baozistore/
├── pom.xml
├── scripts/criar_banco.sql
├── postman/BaoziStore.postman_collection.json
└── src/main/
    ├── java/com/baozistore/baozistore/
    │   ├── BaozistoreApplication.java
    │   ├── config/      DadosIniciais (carga opcional da situação fictícia)
    │   ├── model/       Produto, Cliente, Pedido
    │   ├── repository/  ProdutoRepository, ClienteRepository, PedidoRepository
    │   ├── controller/  ProdutoController, ClienteController, PedidoController
    │   └── dto/         PedidoRequest
    └── resources/application.properties
```

## Endpoints

| Recurso | Método | URL | Sucesso | Erros |
|---|---|---|---|---|
| Clientes | POST | /clientes | 201 | 400 |
| | GET | /clientes | 200 | |
| | GET | /clientes/{id} | 200 | 404 |
| | PUT | /clientes/{id} | 200 | 400, 404 |
| | DELETE | /clientes/{id} | 204 | 404, 409 (tem pedidos) |
| Produtos | POST | /produtos | 201 | 400 |
| | GET | /produtos | 200 | |
| | GET | /produtos/{id} | 200 | 404 |
| | PUT | /produtos/{id} | 200 | 400, 404 |
| | DELETE | /produtos/{id} | 204 | 404, 409 (está em pedidos) |
| Pedidos | POST | /pedidos | 201 | 400 (quantidade), 404 (cliente/produto) |
| | GET | /pedidos | 200 | |
| | GET | /pedidos/{id} | 200 | 404 |
| | PUT | /pedidos/{id} | 200 | 400, 404 |
| | DELETE | /pedidos/{id} | 204 | 404 |

Erros retornam JSON: `{ "erro": "mensagem" }`.

## Roteiro de testes no Postman (base: `http://localhost:8080`)

Execute nesta ordem (os IDs 1 assumem banco vazio).

| # | Teste | Método e URL | Body | Resultado esperado | HTTP |
|---|---|---|---|---|---|
| 1 | Cadastrar cliente | POST /clientes | `{"nome":"IsaacSantos5280711","email":"isaac@email.com","telefone":"11999999999"}` | Cliente `IsaacSantos5280711` com `id: 1` | 201 |
| 2 | Cadastrar produto | POST /produtos | `{"nome":"Baozi Tradicional","preco":8.50,"estoque":true}` | Produto com `id: 1` | 201 |
| 3 | Cadastrar pedido | POST /pedidos | `{"clienteId":1,"produtoId":1,"quantidade":3}` | Pedido com cliente e produto completos | 201 |
| 4 | Listar clientes | GET /clientes | — | Lista com 1 cliente | 200 |
| 5 | Listar produtos | GET /produtos | — | Lista com 1 produto | 200 |
| 6 | Listar pedidos | GET /pedidos | — | Lista com 1 pedido | 200 |
| 7 | Cliente por ID | GET /clientes/1 | — | IsaacSantos5280711 | 200 |
| 8 | Produto por ID | GET /produtos/1 | — | Baozi Tradicional | 200 |
| 9 | Pedido por ID | GET /pedidos/1 | — | Pedido 1 | 200 |
| 10 | Registro inexistente | GET /clientes/999 | — | `{"erro":"Cliente não encontrado com id 999"}` | 404 |
| 11 | Quantidade inválida | POST /pedidos | `{"clienteId":1,"produtoId":1,"quantidade":0}` | `{"erro":"A quantidade deve ser maior que zero."}` | 400 |
| Extra | Cliente inexistente no pedido | POST /pedidos | `{"clienteId":999,"produtoId":1,"quantidade":2}` | erro de cliente não encontrado | 404 |
| Extra | Produto inexistente no pedido | POST /pedidos | `{"clienteId":1,"produtoId":999,"quantidade":2}` | erro de produto não encontrado | 404 |
| Extra | Excluir pedido | DELETE /pedidos/1 | — | sem corpo | 204 |

## Checklist de prints

Cada print deve mostrar: método + URL (barra superior), o JSON enviado (aba Body → raw → JSON, quando houver), o status (ex.: `201 Created`) e o JSON da resposta.

- [ ] 1. Cadastro de cliente (POST /clientes)
- [ ] 2. Cadastro de produto (POST /produtos)
- [ ] 3. Cadastro de pedido (POST /pedidos)
- [ ] 4. Listagem de clientes (GET /clientes)
- [ ] 5. Listagem de produtos (GET /produtos)
- [ ] 6. Listagem de pedidos (GET /pedidos)
- [ ] 7. Cliente por ID (GET /clientes/1)
- [ ] 8. Produto por ID (GET /produtos/1)
- [ ] 9. Pedido por ID (GET /pedidos/1)

Dicas para deixar o Postman organizado: importe a coleção (os nomes já vêm numerados), use a variável
`baseUrl` já configurada, deixe o painel de resposta no modo *Pretty* e feche abas desnecessárias antes de cada print.

## Resumo para apresentar ao professor

A Baozi Store é uma API REST em Java com Spring Boot, seguindo o padrão MVC: as classes **model** (Produto,
Cliente, Pedido) são entidades JPA mapeadas para tabelas MySQL; os **repositories** estendem `JpaRepository`,
então o Spring Data gera o CRUD sem SQL; os **controllers** expõem os endpoints REST, recebendo e devolvendo JSON.
O Pedido liga Cliente e Produto com `@ManyToOne` (chaves estrangeiras `cliente_id` e `produto_id`) e guarda a
quantidade como `Integer`. O preço usa `BigDecimal` para evitar erros de arredondamento. Ao registrar um pedido,
o cliente envia só `clienteId`, `produtoId` e `quantidade`; a API busca os registros no banco, valida
(quantidade > 0, cliente e produto existentes) e salva. Os códigos HTTP seguem o padrão REST
(200, 201, 204, 400, 404), e tudo foi testado com o Postman.
