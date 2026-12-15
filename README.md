# MovieFlix Analytics

## Apresentacao
MovieFlix Analytics e o projeto final do curso Arquitetura de Servicos e Dados (ADA), Turma 1751.
A proposta combina uma API de filmes e avaliacoes com uma camada analitica baseada em Data Lake, ETL, Data Warehouse e Data Mart.

## Objetivos
- Disponibilizar API REST para cadastro e consulta de filmes, usuarios e avaliacoes.
- Persistir dados relacionais em PostgreSQL.
- Disponibilizar execucao conteinerizada com Docker Compose.
- Expor a aplicacao por proxy reverso Nginx.
- Automatizar validacao, build e publicacao de imagem com GitHub Actions.
- Disponibilizar camada analitica com Data Lake (CSV), ETL Java, DW e Data Mart.

## Tecnologias
- Java 17
- Spring Boot 3.3.6
- Maven
- PostgreSQL 16
- Docker e Docker Compose
- Nginx
- GitHub Actions
- SQL

## Arquitetura
Fluxo operacional:
1. Cliente HTTP acessa Nginx.
2. Nginx encaminha para a API Spring Boot.
3. API persiste e consulta dados no PostgreSQL.

Fluxo analitico:
1. CSVs no Data Lake.
2. ETL Java le, valida e transforma os dados.
3. Carga no Data Warehouse (schema dw).
4. Views do Data Mart (schema mart) para analises.

## Estrutura de pastas
```text
projeto-final-movieflix/
|- src/
|  |- main/java/com/ada/movieflix/
|  |  |- controller/
|  |  |- service/
|  |  |- repository/
|  |  |- entity/
|  |  |- dto/
|  |  |- exception/
|  |  |- etl/
|  |- main/resources/
|- data-lake/
|  |- movies.csv
|  |- users.csv
|  |- ratings.csv
|- sql/
|  |- warehouse.sql
|  |- mart.sql
|  |- consultas.sql
|- .github/workflows/
|  |- ci-cd.yml
|- Dockerfile
|- compose.yaml
|- nginx.conf
|- pom.xml
|- PLANEJAMENTO.md
|- HISTORICO_IMPLEMENTACAO.md
|- README.md
```

## Instrucoes de execucao
### Requisitos
- Java 17
- Maven
- Docker com suporte a Compose

### API local (sem Docker)
1. Definir variaveis de ambiente opcionais:
- DB_URL
- DB_USER
- DB_PASSWORD
2. Executar a aplicacao Spring Boot.

### Stack completa com Docker Compose
1. Subir os servicos definidos em compose.yaml (db, app, nginx).
2. Acessar a API via Nginx na porta 8080.

## Endpoints disponiveis
- POST /filmes
- GET /filmes
- GET /filmes/{id}
- POST /usuarios
- GET /usuarios
- POST /avaliacoes
- GET /avaliacoes
- GET /filmes/{id}/avaliacoes
- GET /actuator/health

## Exemplos JSON
### POST /filmes
Request:
```json
{
  "titulo": "Neon Horizon",
  "genero": "Sci-Fi",
  "ano": 2021
}
```

### POST /usuarios
Request:
```json
{
  "nome": "Alex Turner",
  "idade": 22,
  "pais": "Brazil"
}
```

### POST /avaliacoes
Request:
```json
{
  "filmeId": 1,
  "usuarioId": 1,
  "nota": 5,
  "dataAvaliacao": "2026-03-10"
}
```

## Docker Compose
- Servico db: PostgreSQL 16 com volume persistente postgres_data.
- Servico app: build da API e conexao com db via DB_URL/DB_USER/DB_PASSWORD.
- Servico nginx: proxy reverso com exposicao externa em 8080.

## Nginx
Arquivo de configuracao: nginx.conf
- Encaminha todo o trafego HTTP para app:8080.
- Mantem cabecalhos de proxy para rastreabilidade.

## GitHub Actions
Workflow: .github/workflows/ci-cd.yml
- Checkout
- Setup Java 17
- Maven verify
- Docker build
- docker compose up -d --build
- Smoke test em /actuator/health
- Login no Docker Hub (somente main)
- Push de imagem (somente main)

## Docker Hub
Publicacao prevista no pipeline para:
- <DOCKERHUB_USER>/movieflix:<sha>
- <DOCKERHUB_USER>/movieflix:latest

Observacao: exige configuracao dos secrets DOCKERHUB_USER e DOCKERHUB_TOKEN no repositorio remoto.

## Data Lake
Arquivos CSV em data-lake:
- movies.csv
- users.csv
- ratings.csv

Dados sao ficticios e mantem integridade referencial entre filmes, usuarios e avaliacoes.

## ETL
Implementacao Java em src/main/java/com/ada/movieflix/etl:
- MovieflixEtlRunner
- MovieflixEtlService
- EtlReport

Responsabilidades:
- Leitura dos CSVs.
- Validacao e conversao de tipos.
- Descarte de registros invalidos com avisos.
- Preservacao de relacionamentos.
- Carga idempotente no DW com UPSERT.

## Data Warehouse
Script: sql/warehouse.sql
- Schema dw
- Tabelas dw.filmes, dw.usuarios, dw.avaliacoes
- Chaves primarias, estrangeiras e indices

## Data Mart
Script: sql/mart.sql
- Schema mart
- Views:
  - mart.top10_filmes_por_genero
  - mart.nota_media_por_faixa_etaria
  - mart.quantidade_avaliacoes_por_pais
  - mart.cinco_filmes_mais_populares
  - mart.generos_com_melhores_avaliacoes

## Consultas SQL
Script: sql/consultas.sql
- Consultas de leitura para todas as views do Data Mart.

## Evidencias de funcionamento
Pendentes de validacao pratica:
- Inicializacao da aplicacao.
- Integracao com PostgreSQL.
- Acesso por Nginx.
- Pipeline GitHub Actions em execucao remota.
- Publicacao de imagem no Docker Hub.
- Execucao ETL e populacao do DW.
- Retorno coerente das views do Data Mart.

## Status atual
- Implementacao das Etapas 1 a 9 registrada em HISTORICO_IMPLEMENTACAO.md.
- Etapa 10 (documentacao) iniciada com este README.
- Validacoes finais permanecem pendentes ate execucoes autorizadas.
