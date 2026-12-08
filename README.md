# 💰 Sistema de Controle Financeiro Pessoal (PFM)

Projeto Final desenvolvido para o curso **Desenvolvedor Java (SENAI)** sob a modalidade **Tema C — Tema Livre (Proposta Sob Demanda)**. A aplicação consiste em uma API RESTful em Spring Boot integrada a uma interface web para gestão financeira pessoal multiusuário, com controle de receitas, despesas, parcelamentos, categorias, meios de pagamento, etiquetas (tags), análise gráfica, importação/exportação em Excel (`.xlsx`) e autenticação segura.

---

## 📋 1. Documento de Escopo (Tema C)

### 1.1 Descrição do Problema
O acompanhamento manual de finanças pessoais por meio de planilhas dispersas dificulta a visualização consolidada do fluxo de caixa mensal, o controle de compras parceladas no cartão de crédito e a categorização recorrente de gastos. O sistema resolve esse problema centralizando os lançamentos financeiros em uma plataforma web segura, permitindo que cada usuário registre movimentações manualmente ou via importação em lote de planilhas Excel, organize gastos por etiquetas personalizadas, exporte relatórios filtrados e acompanhe indicadores financeiros em tempo real.

### 1.2 Entidades Principais e Modelo de Dados
O banco de dados relacional (`financas_db`) foi modelado com **6 tabelas**, contemplando relacionamentos **1:N** e **N:N**:

| Tabela | Descrição | Principais Atributos |
| :--- | :--- | :--- |
| **`usuario`** | Armazena os usuários autenticados e seus níveis de permissão. | `id` (PK), `nome`, `email`, `perfil` (`ADMIN` / `CLIENTE`) |
| **`categoria`** | Classifica as movimentações entre entradas e saídas. | `id` (PK), `nome`, `tipo` (`ENTRADA` / `SAIDA`) |
| **`meio_pagamento`** | Define a forma utilizada na movimentação (PIX, Cartão, Dinheiro, etc.). | `id` (PK), `nome` |
| **`tag`** | Etiquetas personalizadas criadas por cada usuário para agrupar lançamentos (`1:N` com `usuario`). | `id` (PK), `nome`, `fk_Usuario_id` (FK) |
| **`transacao`** | Registra cada entrada ou saída, incluindo dados de parcelamento e mês de referência (`1:N` com `usuario`, `categoria` e `meio_pagamento`). | `id` (PK), `data_transacao`, `descricao`, `valor`, `tipo`, `mes_referencia`, `bandeira`, `parcela_atual`, `total_parcelas`, `fk_Usuario_id` (FK), `fk_Categoria_id` (FK), `fk_Meio_pagamento_id` (FK) |
| **`transacao_tag`** | Tabela associativa que resolve o relacionamento **N:N** entre transações e etiquetas. | `fk_Tag_id` (PK/FK), `fk_Transacao_id` (PK/FK) |

### 1.3 Regras de Negócio e Validações
* **Isolamento de Dados e Perfis de Acesso (RBAC):**
  * **`CLIENTE`:** Acessa, cria, edita, importa, exporta e exclui exclusivamente suas próprias transações e tags, além de consultar categorias e meios de pagamento disponíveis.
  * **`ADMIN`:** Possui acesso administrativo para gerenciar cadastros globais do sistema (categorias, meios de pagamento e perfis de usuários).
* **Consistência entre Transação e Categoria:** O tipo da transação (`ENTRADA` ou `SAIDA`) deve ser compatível com o tipo da categoria selecionada.
* **Controle de Parcelamento:** Em lançamentos parcelados, `parcela_atual` e `total_parcelas` devem ser valores positivos válidos, não sendo permitido informar uma parcela atual superior ao total de parcelas.
* **Importação e Exportação via Planilhas Excel (`.xlsx`):**
  * Validação linha a linha na importação em lote, verificando formatos de data, valores positivos, compatibilidade entre categoria e tipo, meios de pagamento cadastrados e coerência de parcelas.
  * Criação automática de novas tags pessoais informadas na planilha do usuário, mantendo o isolamento por conta.
  * Exportação de relatórios `.xlsx` respeitando os filtros aplicados na interface, com totalização automática de Entradas, Saídas e Saldo Líquido.
* **Integridade Referencial e Unicidade:** Não é permitido cadastrar registros duplicados (como e-mails de usuários ou categorias repetidas) nem excluir categorias, meios de pagamento ou tags que possuam transações vinculadas.
* **Padronização de Erros HTTP:** Todas as exceções de validação, regras de negócio, acesso negado e conflitos de banco são interceptadas globalmente via `@RestControllerAdvice` (`GlobalExceptionHandler`), retornando respostas JSON padronizadas (`ErroResposta`).

---

## 🏗️ 2. Arquitetura e Tecnologias Utilizadas

* **Linguagem e Framework:** Java 17+ e Spring Boot 3 (`spring-boot-starter-web`, `data-jpa`, `security`, `oauth2-client`, `validation`)
* **Arquitetura em Camadas:** `Controller` → `Service` → `Repository` → `Model` / `DTO` / `Exception` / `Config`
* **Processamento de Planilhas:** Apache POI (`poi-ooxml` 5.3.0) para leitura, validação e geração de arquivos Excel (`.xlsx`)
* **Banco de Dados:** MySQL (`financas_db`) com validação de schema via Hibernate (`ddl-auto=validate`)
* **Segurança:** Autenticação via **Google OAuth2** + verificação anti-bot com **Cloudflare Turnstile** + controle de acesso por perfis (`ADMIN` e `CLIENTE`)
* **Documentação da API:** Swagger / OpenAPI (`springdoc-openapi`)
* **Front-end:** Interface web integrada (HTML5, CSS3, JavaScript e **Chart.js**) para operações CRUD, filtros dinâmicos, visão mensal/geral consolidada, gráficos analíticos por categoria ou tag e fluxo de importação/exportação Excel

### 2.1 Endpoints de Integração com Planilhas (`.xlsx`)

| Método | Endpoint | Descrição |
| :--- | :--- | :--- |
| `GET` | `/api/transacoes/planilha/modelo` | Gera e baixa a planilha modelo `.xlsx` com exemplos e aba auxiliar contendo os catálogos cadastrados |
| `GET` | `/api/transacoes/planilha/exportar` | Exporta as transações do usuário autenticado (com filtros opcionais por mês, tipo, categoria e tag) em `.xlsx` |
| `POST` | `/api/transacoes/planilha/importar` | Recebe um arquivo `.xlsx` (`multipart/form-data`), valida cada linha e importa os lançamentos válidos em lote |

---

## 🗂️ 3. Modelagem de Dados (Diagramas)

Os arquivos editáveis do brModelo (`.brM3`) e as imagens exportadas estão disponíveis na pasta [`Diagramas/`](./Diagramas):

### Modelo Conceitual (DER)
![Diagrama Conceitual](./Diagramas/Conceitual_1.png)

### Modelo Lógico
![Diagrama Lógico](./Diagramas/Lógico_1.png)

---

## 📁 4. Estrutura do Repositório

```text
Projeto Final/
├── Banco de dados/
│   └── financas_db.sql          # Script SQL completo (estrutura e dados iniciais)
├── Diagramas/
│   ├── Conceitual_1.brM3        # Arquivo editável do Modelo Conceitual (brModelo)
│   ├── Conceitual_1.png         # Imagem do Modelo Conceitual
│   ├── Lógico_1.brM3            # Arquivo editável do Modelo Lógico (brModelo)
│   └── Lógico_1.png             # Imagem do Modelo Lógico
├── Financa Pessoal/             # Projeto Maven (Back-end Spring Boot + Front-end)
│   ├── src/main/java/com/financa/financapessoal/
│   │   ├── config/              # Configurações de Segurança, OAuth2 e OpenAPI/Swagger
│   │   ├── controller/          # Controladores REST da API (incluindo endpoints Excel)
│   │   ├── dto/                 # Objetos de transferência de dados (Request/Response e ImportacaoPlanilhaResponseDTO)
│   │   ├── exception/           # GlobalExceptionHandler (@RestControllerAdvice) e ErroResposta
│   │   ├── model/               # Entidades JPA e Enums
│   │   ├── repository/          # Interfaces Spring Data JPA
│   │   └── service/             # Regras de negócio, planilhas Excel (TransacaoPlanilhaService) e Turnstile
│   └── src/main/resources/
│       ├── static/              # Arquivos do Front-end (HTML, CSS, JS)
│       └── application.properties
└── README.md                    # Documentação e escopo do projeto