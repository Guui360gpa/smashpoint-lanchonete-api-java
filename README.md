# 🍔 SmashPoint - API REST para Gerenciamento de Lanchonete

## 📖 Sobre o Projeto

O SmashPoint é uma API REST desenvolvida em Java com Spring Boot para gerenciamento de uma lanchonete. O sistema permite o cadastro e gerenciamento de clientes, produtos e pedidos, utilizando persistência de dados com PostgreSQL e JPA/Hibernate.

> **Nota de migração:** este projeto era originalmente uma aplicação de terminal (`CommandLineRunner` com menu via `Scanner`). Foi refatorado para expor uma API REST completa, testável via Postman, mantendo a mesma regra de negócio original e adicionando novas regras de domínio (soft delete, janela de reativação, limites de quantidade, etc). As seções abaixo já refletem o estado atual do projeto.

---

## 🚀 Tecnologias Utilizadas

* Java 17
* Spring Boot 3.5
* Spring Web (REST)
* Spring Data JPA
* Spring Validation (Bean Validation)
* Lombok
* Hibernate
* PostgreSQL
* Maven
* Git e GitHub

---

## 🏗️ Arquitetura

O projeto segue uma separação em camadas, com os **services organizados por caso de uso** (uma classe por ação, em vez de uma única classe de serviço por entidade):

```text
controller/     → Endpoints REST (@RestController), um por entidade principal
service/
  ├── cliente/     → CadastrarCliente, BuscarClientePorCpf, ListarClientes
  ├── produto/     → CadastrarProduto, BuscarProdutoPorId, BuscarProdutoPorNome,
  │                  AtivarProduto, DesativarProduto,
  │                  ListarProdutosAtivos, ListarProdutosInativos
  ├── pedido/      → NovoPedido, AtivarPedido, DesativarPedido,
  │                  ListarPedidosAtivos, ListarPedidosInativos
  └── itempedido/  → NovoItemPedido, RemoverItemPedido, ListarItensPedidos
repository/      → Interfaces Spring Data JPA
model/           → Entidades JPA
dto/
  ├── requests/    → DTOs de entrada (o que a API recebe), com Bean Validation
  └── responses/   → DTOs de saída (o que a API devolve), com fromEntity(...)
exception/       → Exceções customizadas + GlobalExceptionHandler (@RestControllerAdvice)
util/            → Utilitários (CpfUtils: normalização de CPF)
```

Cada classe de service representa um único caso de uso (ex: `CadastrarCliente`, `AtivarPedido`), o que mantém cada uma pequena, fácil de testar isoladamente e com mapeamento quase 1:1 para um endpoint do controller. Todos os services são `@Transactional` (os de leitura com `readOnly = true`).

---

## 📂 Entidades

### Cliente

| Campo | Tipo | Observações |
|---|---|---|
| id | Long | gerado automaticamente |
| nome | String | **opcional** |
| cpf | String | obrigatório, único, armazenado **somente com dígitos** |
| dataCadastro | LocalDate | preenchido automaticamente na criação |

### Produto

| Campo | Tipo | Observações |
|---|---|---|
| id | Long | gerado automaticamente |
| nome | String | obrigatório, único |
| descricao | String | obrigatório |
| categoria | Categoria (enum) | LANCHES, SALGADOS, BEBIDAS, SOBREMESAS |
| preco | BigDecimal | obrigatório, maior que zero, até 8 dígitos inteiros e 2 casas decimais |
| status | Status (enum) | ATIVADO / DESATIVADO — nasce como `ATIVADO` |

### Pedido

| Campo | Tipo | Observações |
|---|---|---|
| id | Long | gerado automaticamente |
| numeroMesa | int | obrigatório, positivo |
| cliente | Cliente | referência ao cliente do pedido |
| status | Status (enum) | ATIVADO / DESATIVADO — nasce como `ATIVADO` |
| dataPedido | LocalDateTime | preenchido automaticamente na criação |
| dataDesativacao | LocalDateTime | gravado **a cada desativação** e limpo ao reativar (ver regra de reativação abaixo) |
| itens | List\<ItemPedido> | itens do pedido (`orphanRemoval`: item removido da lista é apagado do banco) |
| total | BigDecimal | **calculado** pelo método `getTotal()`, não persistido — soma do total de cada item |

### ItemPedido

| Campo | Tipo | Observações |
|---|---|---|
| id | Long | gerado automaticamente |
| pedido | Pedido | pedido ao qual pertence |
| produto | Produto | produto referenciado |
| quantidade | Integer | entre 1 e 99 |
| precoUnitario | BigDecimal | **snapshot** do preço do produto no momento da criação do item (não muda se o preço do produto mudar depois) |
| total | BigDecimal | calculado: `precoUnitario * quantidade` |

---

## 🔗 Relacionamentos

```text
Cliente 1 ──── N Pedido
Pedido  1 ──── N ItemPedido
Produto 1 ──── N ItemPedido
```

---

## 📏 Regras de Negócio

* **Cliente:**
    * CPF é único no sistema; nome é opcional (permite cadastro rápido só com CPF).
    * O CPF é aceito com ou sem formatação (`123.456.789-09` ou `12345678909`) e sempre armazenado e buscado somente com dígitos.
* **Produto:** nome é único; produto nasce ativo; preço deve ser maior que zero.
* **Pedido:**
    * Um cliente não pode ter mais de um pedido **ativo** simultaneamente — vale tanto para criar um pedido novo quanto para reativar um antigo.
    * Número da mesa deve ser positivo.
    * Pedido nasce sem itens e sem valor calculado (`total = 0`, derivado da lista de itens vazia).
    * **Soft delete** via `status` (ATIVADO/DESATIVADO) — pedidos não são apagados fisicamente.
    * **Janela de reativação de 24 horas:** um pedido só pode ser reativado até 24h após a sua **última** desativação. O campo `dataDesativacao` é gravado a cada desativação e limpo quando o pedido é reativado.
* **ItemPedido:**
    * Só pode ser adicionado a um pedido **ativo** e com um produto **ativo**.
    * Só pode ser removido de um pedido **ativo**.
    * Quantidade deve estar entre 1 e 99.
    * O preço do item é fixado no momento da criação (não reflete alterações futuras no preço do produto).

---

## 🌐 Endpoints da API

### Clientes — `/clientes`

| Verbo | Rota | Descrição |
|---|---|---|
| POST | `/clientes` | Cadastra um novo cliente |
| GET | `/clientes` | Lista todos os clientes |
| GET | `/clientes/{cpf}` | Busca cliente pelo CPF (com ou sem formatação) |

```json
POST /clientes
{ "nome": "Maria", "cpf": "123.456.789-09" }
```

### Produtos — `/produtos`

| Verbo | Rota | Descrição |
|---|---|---|
| POST | `/produtos` | Cadastra um novo produto |
| GET | `/produtos/{id}` | Busca produto pelo id |
| GET | `/produtos?nome={nome}` | Busca produto pelo nome exato |
| GET | `/produtos/ativos` | Lista produtos ativos |
| GET | `/produtos/inativos` | Lista produtos inativos |
| PATCH | `/produtos/{id}/ativar` | Ativa um produto |
| PATCH | `/produtos/{id}/desativar` | Desativa um produto |

```json
POST /produtos
{ "nome": "Smash Duplo", "descricao": "Dois burgers smash com cheddar", "categoria": "Lanches", "preco": 32.90 }
```

> A categoria é aceita sem diferenciar maiúsculas e minúsculas (`Lanches`, `lanches`, `LANCHES`) e é devolvida na resposta como o nome do enum (`LANCHES`).

### Pedidos — `/pedidos`

| Verbo | Rota | Descrição |
|---|---|---|
| POST | `/pedidos` | Cria um novo pedido para um cliente |
| GET | `/pedidos/ativos` | Lista pedidos ativos |
| GET | `/pedidos/inativos` | Lista pedidos desativados **no dia atual** |
| PATCH | `/pedidos/{id}/ativar` | Reativa um pedido (dentro da janela de 24h) |
| PATCH | `/pedidos/{id}/desativar` | Desativa um pedido |

```json
POST /pedidos
{ "numeroMesa": 5, "cpfCliente": "12345678909" }
```

### Itens de Pedido — `/itens`

| Verbo | Rota | Descrição |
|---|---|---|
| POST | `/itens` | Adiciona um item a um pedido |
| GET | `/itens/pedido/{idPedido}` | Lista os itens de um pedido |
| DELETE | `/itens/{id}` | Remove um item do pedido |

```json
POST /itens
{ "idPedido": 1, "idProduto": 1, "quantidade": 2 }
```

> As listagens retornam `200 OK` com uma lista vazia (`[]`) quando não há registros.

---

## ⚠️ Tratamento de Erros

Os erros são capturados por um `@RestControllerAdvice` central (`GlobalExceptionHandler`), que devolve uma resposta JSON padronizada em vez de uma stack trace:

```json
{
  "status": 404,
  "error": "Não encontrado",
  "message": "Cliente não encontrado",
  "timestamp": "2026-09-26T12:00:00"
}
```

Erros de validação dos DTOs (`@Valid`) têm um formato próprio, com uma mensagem por campo:

```json
{
  "status": 400,
  "error": "Erro de validação",
  "campos": {
    "cpf": "CPF inválido",
    "preco": "Preço deve ser maior que zero"
  }
}
```

| Status HTTP | Quando ocorre |
|---|---|
| 400 Bad Request | Falha de validação de campo (CPF inválido, campo obrigatório ausente, quantidade fora de 1–99, preço ou mesa inválidos), categoria inexistente, JSON malformado, parâmetro com tipo errado (ex: `/itens/pedido/abc`) ou parâmetro obrigatório ausente (ex: `GET /produtos` sem `?nome=`) |
| 404 Not Found | Cliente/Produto/Pedido/Item não encontrado, ou rota inexistente |
| 405 Method Not Allowed | Verbo HTTP não suportado na rota |
| 409 Conflict | CPF/nome já existente, entidade já está no status solicitado (já ativo/já inativo), cliente já com pedido ativo, pedido/produto inativo bloqueando uma ação, prazo de reativação expirado, violação de restrição do banco |
| 415 Unsupported Media Type | Requisição sem `Content-Type: application/json` |
| 500 Internal Server Error | Qualquer erro não mapeado (rede de segurança) — a stack trace é registrada no log da aplicação |

---

## 🛠️ Configuração do Banco de Dados

Criar um banco PostgreSQL:

```sql
CREATE DATABASE lanchonete;
```

O `application.properties` lê a conexão de **variáveis de ambiente**, para que nenhuma credencial fique no código:

```properties
spring.application.name=smashpoint
spring.datasource.url=jdbc:postgresql://${DB_HOST}/lanchonete
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=update
```

Defina as variáveis antes de executar (`DB_HOST` inclui a porta):

```bash
# Linux / macOS / Git Bash
export DB_HOST=localhost:5432
export DB_USER=seu_usuario
export DB_PASSWORD=sua_senha
```

```powershell
# Windows PowerShell
$env:DB_HOST = "localhost:5432"
$env:DB_USER = "seu_usuario"
$env:DB_PASSWORD = "sua_senha"
```

> Também é possível configurá-las na IDE (ex.: *Run Configuration → Environment variables* no IntelliJ).

---

## ▶️ Executando o Projeto

Clone o repositório:

```bash
git clone https://github.com/Guui360gpa/smashpoint-lanchonete-api-java.git
```

Entre na pasta do projeto Maven:

```bash
cd smashpoint-lanchonete-api-java/smashpoint
```

Execute com o Maven Wrapper (não é preciso ter o Maven instalado):

```bash
# Linux / macOS / Git Bash
./mvnw spring-boot:run
```

```powershell
# Windows PowerShell
.\mvnw.cmd spring-boot:run
```

A aplicação sobe por padrão em `http://localhost:8080`. Importe as rotas listadas acima numa collection do Postman para testar cada fluxo (cadastrar cliente → cadastrar produto → criar pedido → adicionar item → listar → desativar/ativar).

---

## 🧭 Próximos Passos

Pontos levantados a partir do mapeamento dos controllers e services, ainda não implementados.

### Funcionalidades que ainda não existem

- [ ] **Editar produto** (preço, descrição, categoria) e **editar cliente** — hoje só é possível cadastrar.
- [ ] **Alterar a quantidade de um item** do pedido — hoje é preciso remover o item e adicioná-lo de novo.
- [ ] **Buscar um pedido por `id`** e **listar os pedidos de um cliente**.
- [ ] **Listar pedidos inativos de outros dias** — `GET /pedidos/inativos` mostra apenas os desativados no dia atual.

### Comportamentos a revisar

- [ ] **Desativar um produto não afeta pedidos em andamento:** itens desse produto que já estão em pedidos ativos continuam lá, com o preço da época em que foram adicionados.
- [ ] **Nome do produto diferencia maiúsculas e minúsculas:** é possível cadastrar "Coca" e "coca" como produtos diferentes, e `GET /produtos?nome=coca` não encontra "Coca".
- [ ] **Pedido vazio:** é possível criar e desativar um pedido sem nenhum item.
- [ ] **Ordem das validações na reativação:** em `PATCH /pedidos/{id}/ativar`, o prazo de 24h é verificado antes do conflito de cliente com outro pedido ativo; quando as duas condições falham, a mensagem devolvida é a de prazo expirado.
- [ ] **Respostas com poucos dados:**
    - a resposta de pedido não traz `status`, `dataPedido`, `cpfCliente` nem a lista de itens, e `nomeCliente` vem `null` quando o cliente foi cadastrado só com CPF;
    - a resposta de cliente não traz `dataCadastro`.

---

## 🗺️ Planejamento da Próxima Versão (v2.0.0)

Depois dos próximos passos acima, o estado atual será marcado como `v1.0.0`. A próxima versão será a `v2.0.0`, porque a exigência de login quebra a compatibilidade com quem já usa a API.

### Infraestrutura e banco de dados

- [ ] **Migrations com Flyway:** substituir o `ddl-auto=update` por scripts SQL versionados (`V1__cria_tabelas.sql`, `V2__normaliza_cpf.sql`, ...), para que toda mudança de estrutura do banco fique registrada e seja reproduzível.
- [ ] **Docker Compose:** subir a API e o PostgreSQL com um único comando (`docker compose up`).
- [ ] **Profiles por ambiente:** `application-dev`, `application-test` e `application-prod`, com as variáveis do Docker Compose em um arquivo `.env` fora do Git.
- [ ] **Spring Boot Actuator:** expor `/actuator/health` para servir de *healthcheck* no Docker Compose.

### Testes e qualidade

- [ ] **Testes unitários dos services** com JUnit 5 e Mockito, cobrindo cada regra de negócio e cada exceção.
- [ ] **Testes de banco com Testcontainers:** rodar os testes de repositório contra um PostgreSQL real em container, em vez de um banco em memória com comportamento diferente.
- [ ] **Testes de integração dos controllers** com `MockMvc`: validação, status HTTP, `GlobalExceptionHandler` e, depois, segurança.
- [ ] **CI com GitHub Actions:** rodar `./mvnw verify` a cada push e pull request, para que nada quebrado chegue à `main`.

### Segurança

- [ ] **Autenticação com Spring Security e JWT:** API *stateless*, em que cada requisição envia um token.
- [ ] **Autorização por perfil**, por exemplo:
    - **GERENTE:** cadastra, ativa e desativa produtos;
    - **ATENDENTE:** cadastra clientes, cria pedidos e adiciona ou remove itens.
- [ ] **Auditoria:** registrar qual usuário criou ou desativou cada pedido.

### API

- [ ] **Documentação com Swagger/OpenAPI (springdoc):** página com todos os endpoints, os modelos e a opção de testar com o token JWT.
- [ ] **Paginação nas listagens** com `Pageable`.
- [ ] **Prefixo de versão nas rotas** (`/api/v1/...`), para evoluir a API sem quebrar quem já a usa.

### Versionamento

- [ ] **Versionamento semântico** com tags no Git (`v1.0.0`, `v2.0.0`, ...).
- [ ] **`CHANGELOG.md`** com o que mudou em cada versão.

### Ordem sugerida de implementação

1. Flyway
2. Docker Compose (com profiles e Actuator)
3. Testes unitários e de banco com Testcontainers
4. CI com GitHub Actions
5. Spring Security (autenticação, perfis e auditoria)
6. Swagger, paginação e prefixo `/api/v1`

Cada etapa prepara a seguinte. A segurança vem depois dos testes e do CI porque assim fica fácil ver se algum endpoint quebrou ao passar a exigir login.

---

## 👨‍💻 Autor

Desenvolvido por Guilherme Paiva como projeto de estudo para aprofundamento em Java, Spring Boot, JPA/Hibernate, PostgreSQL e design de APIs REST.
