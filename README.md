# Sistema de Gestão e Análise de Compras Públicas

Projeto individual desenvolvido para a avaliação P3 da disciplina de
Programação Avançada Orientada a Objetos da FATEC Zona Leste.

Aluna: Thainá Santos do Nascimento

Professora: Sirley Ambrosia Vitorio Addão

Semestre: 2026/2

## Descrição do sistema

O sistema permite importar, armazenar, consultar, cadastrar,
atualizar, excluir e analisar dados reais de compras públicas.

Os dados são armazenados em um banco PostgreSQL hospedado no Neon.

A aplicação possui filtros por órgão público, período, modalidade,
faixa de valores e fornecedor, além de três gráficos para análise
das informações.

Também permite importar arquivos CSV originais, realizando
validações e tratamentos de dados durante a importação.

## Tecnologias utilizadas

- Java 17
- Spring Boot 4.1.2
- Spring Data JPA
- PostgreSQL
- Neon
- Maven
- Apache Commons CSV
- HTML, CSS e JavaScript
- Chart.js

## Fonte dos dados

Dados públicos de compras governamentais relacionados ao Portal
Nacional de Contratações Públicas (PNCP), referentes aos meses
de agosto, setembro e outubro de 2026.

## Instruções para execução

### 1. Pré-requisitos

- Java JDK 17.
- Banco de dados PostgreSQL no Neon.
- Conexão com a internet.

### 2. Configuração do banco de dados

Crie um banco de dados PostgreSQL no Neon:

https://neon.com/

Configure as seguintes variáveis de ambiente no PowerShell:

```powershell
$env:DB_URL = "jdbc:postgresql://SEU_HOST/SEU_BANCO?sslmode=require"
$env:DB_USER = "SEU_USUARIO"
$env:DB_PASSWORD = "SUA_SENHA"
```

Substitua os valores de exemplo pelas informações de conexão
do seu banco de dados.

O arquivo .env.example contém um modelo de configuração.
As credenciais reais não estão incluídas no repositório.

### 3. Compilação

Abra o terminal na pasta do projeto e execute:

```powershell
.\mvnw.cmd clean package -DskipTests
```

### 4. Execução

```powershell
java -jar .\target\compraspublicas-0.0.1-SNAPSHOT.jar
```

As tabelas necessárias serão criadas ou atualizadas pelo Hibernate.

### 5. Acesso ao sistema

Abra o navegador e acesse:

http://localhost:8080

## Importação dos dados

Na interface do sistema, acesse a seção de importação e selecione
os arquivos CSV originais.

Importe primeiro os arquivos de compras e, posteriormente,
os arquivos de resultados de itens correspondentes.

Após a importação, o sistema apresenta a quantidade de registros
lidos, importados, rejeitados e duplicados.

Os dados importados podem ser consultados na listagem de compras
e visualizados nos gráficos.
