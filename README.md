# PDV Copiadora

API REST de ponto de venda (PDV) para uma copiadora. Os funcionários registram as vendas no caixa e o dono consulta o relatório do dia.

> 🚧 Projeto em desenvolvimento. O front end será construído em uma etapa posterior.

## Sobre o projeto

A copiadora vende produtos físicos (mouse, teclado, fone de ouvido, carregador) e serviços (xerox, impressão). O sistema permite:

- Cadastrar e manter o catálogo de produtos e serviços
- Registrar vendas com vários itens e diferentes formas de pagamento
- Controlar o estoque apenas dos produtos físicos
- Cancelar vendas devolvendo o estoque
- Gerar o relatório diário de vendas

## Tecnologias

- Java 21
- Spring Boot 3 (Web, Data JPA, Validation)
- PostgreSQL
- Flyway (versionamento do banco)
- springdoc-openapi (Swagger)
- JUnit 5 e Testcontainers
- Docker Compose

## Arquitetura

Monolito modular, organizado por funcionalidade em vez de por camada:

```
br.com.seunome.pdvcopiadora
├── produto/
├── venda/
├── relatorio/
├── usuario/          (planejado)
└── compartilhado/    (exceções, configurações, handler de erros)
```

Em cada módulo o fluxo é `Controller → Service → Repository`.

### Modelo de domínio

```
Produto 1 ───< N ItemVenda N >─── 1 Venda
```

- **Produto**: item do catálogo. O campo `controlaEstoque` diferencia produtos físicos de serviços.
- **Venda**: registro da compra, com forma de pagamento, total e status (`CONCLUIDA` ou `CANCELADA`).
- **ItemVenda**: linha da venda. Guarda o preço unitário no momento da venda, para que o histórico não mude se o preço do produto for alterado.

### Decisões de design

- Valores monetários com `BigDecimal` (`NUMERIC(12,2)`)
- O servidor calcula preços e total; o cliente nunca os envia
- Vendas e produtos não são excluídos: vendas são canceladas e produtos são desativados
- Registro de venda em uma única transação
- DTOs na entrada e na saída da API, sem expor entidades JPA

## Endpoints (MVP)

| Método | Rota | Descrição |
|---|---|---|
| POST | `/produtos` | Cadastrar produto |
| GET | `/produtos` | Listar produtos (filtro por nome/categoria) |
| PUT | `/produtos/{id}` | Atualizar produto |
| PATCH | `/produtos/{id}/desativar` | Desativar produto |
| POST | `/vendas` | Registrar venda |
| GET | `/vendas/{id}` | Consultar venda |
| PATCH | `/vendas/{id}/cancelar` | Cancelar venda |
| GET | `/relatorios/diario?data=AAAA-MM-DD` | Relatório do dia |

Exemplo de `POST /vendas`:

```json
{
  "formaPagamento": "PIX",
  "itens": [
    { "produtoId": 1, "quantidade": 2 },
    { "produtoId": 5, "quantidade": 30 }
  ]
}
```

## Como executar

### Pré-requisitos

- Java 21
- Maven
- Docker e Docker Compose

### Passo a passo

```bash
# 1. Clonar o repositório
git clone https://github.com/Peterson-Araujo/pdv-copiadora.git
cd pdv-copiadora

# 2. Subir o PostgreSQL
docker compose up -d

# 3. Executar a aplicação
./mvnw spring-boot:run
```

A API ficará disponível em `http://localhost:8080` e a documentação Swagger em `http://localhost:8080/swagger-ui.html`.

### Testes

```bash
./mvnw test
```

Os testes de integração usam Testcontainers, então o Docker precisa estar em execução.

## Autor

Feito por [Peterson-Araujo](https://github.com/Peterson-Araujo).
