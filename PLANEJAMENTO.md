# PLANEJAMENTO — MovieFlix Analytics

## 1. Objetivo do projeto

Desenvolver o MovieFlix Analytics, projeto final do curso
Arquitetura de Serviços e Dados (ADA), Turma 1751.

A MovieFlix é uma startup fictícia de streaming que deseja
cadastrar filmes, registrar avaliações dos usuários e analisar
os dados gerados para apoiar decisões de negócio.

O projeto possui dois componentes principais:

1. Aplicação web conteinerizada, com banco de dados,
   proxy reverso e pipeline CI/CD.
2. Arquitetura analítica com Data Lake, ETL,
   Data Warehouse e Data Mart.

O objetivo é atender integralmente aos critérios do professor,
priorizando simplicidade, funcionamento e documentação.

---

## 2. Ambiente de desenvolvimento

Diretório do projeto:

C:\Users\Public\Desenvolvimento\ADA\projeto-final-movieflix

Ferramentas:
- Visual Studio Code.
- GitHub Copilot integrado ao VS Code.
- Java 17 instalado localmente.
- Maven.
- Docker Desktop.
- Git.
- GitHub.
- Docker Hub.

Tecnologias escolhidas:
- Java 17.
- Spring Boot 3.x compatível com Java 17.
- Maven.
- Spring Web.
- Spring Data JPA.
- Spring Boot Actuator.
- PostgreSQL Driver.
- Spring Validation.
- JUnit.
- PostgreSQL 16.
- Docker.
- Docker Compose.
- Nginx.
- GitHub Actions.
- SQL.
- CSV.

Observação:

O professor utiliza Java 21 nos exemplos, mas permite
outras tecnologias. Neste projeto utilizaremos Java 17,
compatível com Spring Boot 3.x.

O Java local será utilizado no desenvolvimento.
A aplicação também deverá funcionar em contêineres.

---

## 3. Requisitos obrigatórios do professor

### 3.1 Aplicação web

Implementar uma aplicação que permita:

- Cadastrar filmes.
- Consultar filmes cadastrados.
- Registrar avaliações de filmes com notas.
- Persistir os dados.

A aplicação deverá:
- Executar em Docker.
- Ser acessível através do Nginx.
- Possuir endpoints REST funcionais.

### 3.2 Infraestrutura

- Criar Dockerfile.
- Executar a aplicação em contêiner.
- Configurar Nginx como proxy reverso.
- Garantir comunicação entre aplicação e banco.
- Demonstrar o acesso à aplicação através do Nginx.

### 3.3 CI/CD

Implementar GitHub Actions contendo:

1. Build da aplicação e imagem Docker.
2. Execução de testes.
3. Smoke test para verificar a inicialização.
4. Publicação da imagem no Docker Hub.

O pipeline deverá funcionar no GitHub.

### 3.4 Data Lake

Armazenar dados brutos em arquivos CSV.

Arquivos previstos:

- movies.csv
- users.csv
- ratings.csv

Os dados devem possuir relacionamentos consistentes.

### 3.5 Data Warehouse

- Criar tabelas no PostgreSQL.
- Implementar carga dos CSVs.
- Organizar os dados tratados.
- Preservar relacionamentos.

### 3.6 Data Mart

Criar views SQL que permitam analisar:

- Filmes mais bem avaliados por gênero.
- Nota média por faixa etária.
- Quantidade de avaliações por país.
- Filmes mais populares.
- Gêneros com melhores avaliações.

### 3.7 Consultas analíticas

Responder perguntas como:

- Quais são os cinco filmes mais populares?
- Qual gênero possui a melhor avaliação média?
- Qual país possui mais avaliações?

Popularidade será medida pela quantidade de avaliações,
pois não implementaremos rastreamento de visualizações.

### 3.8 Entregáveis

Repositório GitHub contendo:

- Código-fonte.
- Dockerfile.
- Docker Compose.
- Configuração Nginx.
- Workflow GitHub Actions.
- Scripts ETL.
- Arquivos CSV.
- Scripts SQL.
- README com explicação da arquitetura.

Demonstração:

- Aplicação funcionando.
- Pipeline executado com sucesso.
- Imagem publicada no Docker Hub.
- Acesso via Nginx.
- Consultas analíticas retornando resultados.

---

## 4. Funcionalidades da aplicação

### 4.1 Filmes

Campos:

- id
- titulo
- genero
- ano

Endpoints:

POST /filmes

GET /filmes

GET /filmes/{id}

### 4.2 Usuários

Campos:

- id
- nome
- idade
- pais

Endpoints:

POST /usuarios

GET /usuarios

### 4.3 Avaliações

Campos:

- id
- filme
- usuario
- nota
- dataAvaliacao

Endpoints:

POST /avaliacoes

GET /avaliacoes

GET /filmes/{id}/avaliacoes

Regras:

- Cada avaliação pertence a um filme.
- Cada avaliação pertence a um usuário.
- Um filme pode possuir várias avaliações.
- Um usuário pode registrar várias avaliações.
- A nota deverá estar entre 1 e 5.
- Referências a filmes e usuários inexistentes devem ser rejeitadas.

---

## 5. Arquitetura da aplicação

### 5.1 Componentes

Nginx:
- Recebe requisições HTTP.
- Encaminha as requisições para o Spring Boot.

Spring Boot:
- Disponibiliza endpoints REST.
- Executa regras de negócio.
- Persiste filmes, usuários e avaliações.

PostgreSQL:
- Armazena dados operacionais.
- Armazena dados tratados do Data Warehouse.
- Disponibiliza views analíticas do Data Mart.

Docker Compose:
- Gerencia os contêineres.
- Configura a comunicação entre os serviços.
- Gerencia o volume persistente do PostgreSQL.

### 5.2 Fluxo operacional

Cliente HTTP
    |
    v
Nginx
    |
    v
Spring Boot
    |
    v
PostgreSQL

### 5.3 Fluxo analítico

Arquivos CSV
    |
    v
Data Lake
    |
    v
ETL Java
    |
    v
Data Warehouse PostgreSQL
    |
    v
Data Mart SQL
    |
    v
Consultas analíticas

### 5.4 Organização do banco

Utilizar um único PostgreSQL com separação lógica:

- public: tabelas operacionais.
- dw: tabelas analíticas tratadas.
- mart: views de negócio.

Não será necessário instalar PostgreSQL no Windows.

O banco será executado através do Docker.

---

## 6. Organização do código

Utilizar um único projeto Maven.

GroupId:
com.ada

ArtifactId:
movieflix

Package:
com.ada.movieflix

Estrutura planejada:

projeto-final-movieflix/
|
|-- src/
|   |-- main/
|   |   |-- java/com/ada/movieflix/
|   |   |   |-- MovieflixApplication.java
|   |   |   |-- controller/
|   |   |   |-- service/
|   |   |   |-- repository/
|   |   |   |-- entity/
|   |   |   |-- dto/
|   |   |   |-- exception/
|   |   |   |-- etl/
|   |   |
|   |   |-- resources/
|   |       |-- application.properties
|   |
|   |-- test/
|
|-- data-lake/
|   |-- movies.csv
|   |-- users.csv
|   |-- ratings.csv
|
|-- sql/
|   |-- warehouse.sql
|   |-- mart.sql
|   |-- consultas.sql
|
|-- .github/
|   |-- workflows/
|       |-- ci-cd.yml
|
|-- Dockerfile
|-- .dockerignore
|-- compose.yaml
|-- nginx.conf
|-- pom.xml
|-- README.md
|-- PLANEJAMENTO.md
|-- HISTORICO_IMPLEMENTACAO.md

A estrutura poderá receber pequenos ajustes técnicos,
desde que sejam justificados e documentados.

Não criar microsserviços ou módulos Maven adicionais
sem necessidade comprovada.

---

# 7. Etapas de implementação

## ETAPA 1 — Estrutura inicial Spring Boot

Objetivo:

Criar a estrutura básica do projeto Java.

Implementar:

- pom.xml.
- Spring Boot 3.x.
- Java 17.
- Classe principal.
- application.properties.
- Estrutura de pacotes.
- Estrutura de testes.
- .gitignore.

Não implementar:
- Endpoints.
- Banco de dados.
- Docker.
- ETL.

Validação:

- Conferir estrutura criada.
- Conferir dependências.
- Verificar compatibilidade com Java 17.
- Executar Maven somente após autorização.

Critério de conclusão:

Projeto Spring Boot criado corretamente.

---

## ETAPA 2 — API REST

Objetivo:

Implementar cadastro e avaliação de filmes.

Implementar:

- Entidade Filme.
- Entidade Usuario.
- Entidade Avaliacao.
- DTOs.
- Controllers.
- Services.
- Repositories.
- Relacionamentos JPA.
- Validações.
- Tratamento de erros.
- Testes automatizados.

Endpoints:

POST /filmes
GET /filmes
GET /filmes/{id}

POST /usuarios
GET /usuarios

POST /avaliacoes
GET /avaliacoes
GET /filmes/{id}/avaliacoes

Critério de conclusão:

Código da API implementado e validado.

A validação completa de persistência será realizada
na Etapa 3.

---

## ETAPA 3 — PostgreSQL

Objetivo:

Integrar a aplicação ao banco PostgreSQL.

Implementar:

- Configuração Spring Data JPA.
- PostgreSQL Driver.
- Variáveis DB_URL, DB_USER e DB_PASSWORD.
- Configuração de persistência.
- Relacionamentos e constraints necessários.

Utilizar:

Banco: movieflix
Usuário: movieflix

As credenciais de desenvolvimento serão configuradas
localmente, sem armazenar segredos reais no Git.

O PostgreSQL será executado em contêiner.

Caso seja necessário criar uma configuração Docker
mínima para validar a conexão nesta etapa, documentar
a decisão e reutilizá-la na Etapa 4.

Validação:

- Aplicação conecta ao banco.
- Cadastro de filme funciona.
- Cadastro de usuário funciona.
- Avaliação funciona.
- Dados persistem corretamente.

Critério de conclusão:

API integrada ao PostgreSQL.

---

## ETAPA 4 — Docker e Docker Compose

Objetivo:

Executar a aplicação e o banco em contêineres.

Implementar:

- Dockerfile multi-stage.
- Build Maven.
- Imagem Java 17 JRE.
- .dockerignore.
- compose.yaml.
- Serviço PostgreSQL.
- Serviço Spring Boot.
- Volume persistente.
- Healthcheck do banco.

Validação:

- Build da imagem.
- Inicialização dos serviços.
- Comunicação aplicação/banco.
- Persistência após reinicialização.

Critério de conclusão:

Aplicação e PostgreSQL funcionando no Docker.

---

## ETAPA 5 — Nginx

Objetivo:

Disponibilizar a aplicação através de proxy reverso.

Implementar:

- nginx.conf.
- Serviço proxy no Docker Compose.
- Encaminhamento para app:8080.
- Exposição externa na porta 8080.

Validação:

- Acessar /filmes pelo Nginx.
- Cadastrar um filme pelo Nginx.
- Consultar /actuator/health.

Critério de conclusão:

Aplicação acessível através do Nginx.

---

## ETAPA 6 — GitHub Actions e Docker Hub

Objetivo:

Automatizar testes, build e publicação.

Criar:

.github/workflows/ci-cd.yml

Etapas do workflow:

1. Checkout.
2. Configuração Java 17.
3. Maven verify.
4. Docker build.
5. Inicialização da aplicação com PostgreSQL.
6. Smoke test em /actuator/health.
7. Login no Docker Hub.
8. Push da imagem.

Configurar secrets no GitHub:

DOCKERHUB_USER
DOCKERHUB_TOKEN

Regras:

- Pull requests executam validações.
- Publicação somente na branch main.
- Não publicar credenciais.
- O smoke test deve considerar a dependência do banco.

Validação:

- Pipeline executado com sucesso.
- Testes aprovados.
- Imagem publicada no Docker Hub.

Critério de conclusão:

Pipeline verde e imagem disponível no Docker Hub.

---

## ETAPA 7 — Data Lake

Objetivo:

Criar a camada de dados brutos.

Criar:

data-lake/movies.csv
data-lake/users.csv
data-lake/ratings.csv

Dados:

movies.csv:
- id
- titulo
- genero
- ano

users.csv:
- id
- nome
- idade
- pais

ratings.csv:
- id
- movie_id
- user_id
- nota
- data_avaliacao

Requisitos:

- Utilizar dados fictícios.
- Manter integridade entre os arquivos.
- Criar volume suficiente para demonstrar análises.
- Documentar origem e estrutura dos dados.
- Não utilizar dados pessoais reais.

Validação:

- CSVs legíveis.
- Campos consistentes.
- Relacionamentos válidos.

Critério de conclusão:

Data Lake pronto para processamento.

---

## ETAPA 8 — ETL e Data Warehouse

Objetivo:

Carregar os dados brutos no PostgreSQL.

Implementar ETL em Java.

Responsabilidades:

- Ler CSVs.
- Validar campos.
- Converter tipos.
- Tratar registros inválidos.
- Evitar duplicações.
- Preservar relacionamentos.
- Carregar dados no PostgreSQL.

Criar:

sql/warehouse.sql

Schema:

dw

Tabelas previstas:

- dw.filmes
- dw.usuarios
- dw.avaliacoes

Implementar chaves primárias e estrangeiras.

O ETL deverá utilizar JDBC ou outra abordagem
simples e justificada.

Definir execução reproduzível do ETL, preferencialmente
em contêiner, sem exigir instalação adicional no Windows.

Validação:

- Executar ETL.
- Conferir quantidade de registros.
- Conferir relacionamentos.
- Reexecutar ETL sem duplicações indevidas.

Critério de conclusão:

Data Warehouse populado corretamente.

---

## ETAPA 9 — Data Mart e consultas analíticas

Objetivo:

Transformar dados tratados em informações de negócio.

Criar:

sql/mart.sql
sql/consultas.sql

Schema:

mart

Implementar views para:

1. Top 10 filmes mais bem avaliados por gênero.
2. Nota média por faixa etária.
3. Quantidade de avaliações por país.
4. Cinco filmes mais populares.
5. Gêneros com melhores avaliações médias.

Regras:

- Utilizar dados do DW.
- Utilizar JOIN, GROUP BY, COUNT e AVG.
- Ordenar resultados corretamente.
- Tratar situações sem avaliações.
- Não confundir avaliações com visualizações.

Validação:

Executar consultas e verificar resultados.

Critério de conclusão:

Data Mart funcionando com resultados coerentes.

---

## ETAPA 10 — Documentação e validação final

Objetivo:

Preparar a entrega completa.

Criar ou finalizar README.md contendo:

- Apresentação do MovieFlix.
- Objetivos.
- Tecnologias.
- Arquitetura.
- Estrutura de pastas.
- Instruções de execução.
- Endpoints disponíveis.
- Exemplos JSON.
- Docker Compose.
- Nginx.
- GitHub Actions.
- Docker Hub.
- Data Lake.
- ETL.
- Data Warehouse.
- Data Mart.
- Consultas SQL.
- Evidências de funcionamento.

Validar:

- Aplicação inicia corretamente.
- PostgreSQL funciona.
- Endpoints funcionam.
- Nginx encaminha requisições.
- Pipeline está verde.
- Imagem existe no Docker Hub.
- ETL funciona.
- DW contém dados.
- Views retornam resultados.
- README está completo.

Critério de conclusão:

Todos os entregáveis obrigatórios demonstráveis.

---

# 8. Regras de implementação com GitHub Copilot

O desenvolvimento será incremental.

Antes de cada etapa, o Copilot deverá:

1. Ler PLANEJAMENTO.md.
2. Ler HISTORICO_IMPLEMENTACAO.md.
3. Identificar a etapa solicitada.
4. Verificar arquivos existentes.
5. Respeitar o escopo definido.

Durante a implementação:

- Implementar somente a etapa solicitada.
- Não antecipar funcionalidades de outras etapas.
- Não remover código funcional sem justificativa.
- Não criar arquivos desnecessários.
- Não adicionar dependências sem necessidade.
- Não executar comandos automaticamente.
- Não executar Maven sem autorização.
- Não executar Docker sem autorização.
- Não realizar commits ou push sem autorização.
- Não modificar arquivos fora do escopo sem autorização.

Após implementar:

1. Atualizar HISTORICO_IMPLEMENTACAO.md.
2. Registrar arquivos criados ou modificados.
3. Registrar funcionalidades implementadas.
4. Registrar testes efetivamente executados.
5. Registrar problemas e pendências.
6. Informar o que falta validar.
7. Não afirmar que algo funciona sem evidência.

Uma etapa só será considerada concluída após
implementação e validação.

O Copilot não deverá marcar etapas futuras como concluídas.

---

# 9. Regras de arquitetura

- Priorizar simplicidade.
- Utilizar um único projeto Maven.
- Separar responsabilidades em pacotes.
- Utilizar DTOs para entrada e saída da API.
- Utilizar validações de dados.
- Centralizar tratamento de erros.
- Utilizar variáveis de ambiente.
- Evitar credenciais reais no repositório.
- Utilizar Docker Compose para infraestrutura local.
- Utilizar PostgreSQL como banco operacional e analítico.
- Separar dados operacionais e analíticos por schemas.
- Manter os scripts SQL versionados.
- Garantir que o ETL seja reproduzível.
- Não implementar autenticação sem necessidade.
- Não implementar frontend complexo.
- Não criar microsserviços desnecessários.

---

# 10. Critérios finais de aceitação

O projeto será considerado pronto quando:

[ ] API de filmes funcionando.
[ ] API de usuários funcionando.
[ ] API de avaliações funcionando.
[ ] PostgreSQL persistindo dados.
[ ] Dockerfile funcionando.
[ ] Docker Compose funcionando.
[ ] Nginx funcionando.
[ ] GitHub Actions executando testes.
[ ] Build Docker automatizado.
[ ] Smoke test funcionando.
[ ] Imagem publicada no Docker Hub.
[ ] Data Lake com CSVs.
[ ] ETL funcionando.
[ ] Data Warehouse populado.
[ ] Data Mart com views.
[ ] Consultas analíticas funcionando.
[ ] README completo.
[ ] Histórico de implementação atualizado.
[ ] Repositório GitHub disponível.
[ ] Demonstração prática preparada.

---

# 11. Entrega

Destinatário:

raoni@srelabs.cloud

Vinicius Morais Murta + Projeto final

A entrega deverá apresentar o repositório GitHub
e as evidências necessárias para demonstrar
o atendimento aos critérios do professor.