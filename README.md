# MedHub

MedHub é um sistema Web desenvolvido para apoiar a gestão integrada de clínicas médicas, contemplando processos assistenciais, administrativos e operacionais. O sistema centraliza informações relacionadas a pacientes, médicos, consultas, salas de atendimento, convênios e usuários, permitindo maior organização do fluxo clínico e melhor controle das atividades da clínica.

Trabalho desenvolvido no contexto da disciplina Desenvolvimento Web e Web Semântica (DWWS), no semestre 2026/1, do Programa de Pós-Graduação em Informática (PPGI) da Universidade Federal do Espírito Santo (UFES).

**Professor:** Profº Vítor E. Silva Souza.

**Autores:**

- Fábio Cipriano Soave
- Felipe Martins Hulle

**Repositório original:** [2026-MedHub](https://github.com/dwws-ufes/2026-MedHub)


---

## Funcionalidades

O sistema contempla funcionalidades relacionadas à gestão de uma clínica médica, incluindo:

- Autenticação de usuários.
- Cadastro e gerenciamento de pacientes.
- Agendamento de consultas médicas.
- Envio de confirmações de agendamento por e-mail.
- Publicação de dados interligados (Linked Data).
- Disponibilização de recursos em JSON-LD e Turtle.
- Integração com dados externos por meio de SPARQL.

---

## Tecnologias utilizadas

- Java 21
- Jakarta EE
- JSF e PrimeFaces
- JPA e Hibernate
- CDI e Jakarta Security
- JButler 2.1.2
- AdminFaces
- MySQL 8
- WildFly
- Apache Maven
- RDF, JSON-LD, Turtle e SPARQL
- Schema.org e Wikidata

---

## Arquitetura

O MedHub segue uma arquitetura em camadas, organizada em:

### Presentation Tier

Camada responsável pela interação com o usuário, composta pelas páginas JSF, componentes PrimeFaces e controladores responsáveis por receber as ações da interface.

### Business Tier

Camada responsável pela lógica de negócio da aplicação. Nela estão os serviços responsáveis por coordenar os casos de uso do sistema, como autenticação, manutenção de pacientes, busca de médicos e agendamento de consultas.

### Data Access Tier

Camada responsável pelo acesso aos dados persistentes. Utiliza DAOs e JPA para realizar o mapeamento objeto-relacional entre as entidades Java e o banco de dados MySQL.

---

## Pré-requisitos

Antes de executar o projeto, é necessário ter instalado:

* JDK 21;
* Apache Maven;
* MySQL Server;
* WildFly Preview;
* Git.

---

## Modelagem FrameWeb

O projeto foi modelado com apoio da abordagem FrameWeb, contemplando:

* Modelo de Entidades;
* Modelo de Aplicação;
* Modelo de Persistência;
* Modelo de Navegação.

A modelagem representa a estrutura da aplicação, seus principais conceitos de domínio, os serviços responsáveis pelos casos de uso, os DAOs utilizados na persistência e os fluxos de navegação das páginas Web.

---

## Principais entidades do domínio

Entre as principais entidades do sistema, destacam-se:

* `Patient`: representa os pacientes atendidos pela clínica;
* `Doctor`: representa os profissionais de saúde;
* `Specialty`: representa as especialidades médicas;
* `Appointment`: representa os agendamentos de consultas;
* `Room`: representa as salas de atendimento;
* `HealthInsurance`: representa os convênios;
* `User`: representa os usuários do sistema.

---

## Como executar

### 1. Configurar o banco de dados

Crie o banco de dados MySQL:

```sql
CREATE DATABASE medhub;
```

Configure um datasource no WildFly com o seguinte nome JNDI:

```text
java:/datasources/medhub
```

Utilize as credenciais do seu banco de dados local.

### 2. Compilar e implantar

Com o MySQL e o WildFly em execução, execute na raiz do projeto:

```bash
mvn clean package wildfly:deploy
```

### 3. Acessar a aplicação

A aplicação estará disponível em:

http://localhost:8080/medhub

## Linked Data

Os recursos semânticos são disponibilizados nos seguintes endpoints:

| Recurso | JSON-LD | Turtle |
|---|---|---|
| Consultas | `/api/appointments` | `/rdf/appointments` |
| Pacientes | `/api/patients` | `/rdf/patients` |
| Especialidades | `/api/specialties` | `/rdf/specialties` |

Os endpoints são relativos ao endereço da aplicação.

## Estrutura do projeto

- `src/`: código-fonte da aplicação.
- `docs/`: documentação e modelos arquiteturais.
- `docs/Gerador de Código/`: códigos gerados pelo Visual Paradigm.
- `pom.xml`: configuração do Maven.

---

## Licença

Distribuído sob a licença GNU General Public License v3.0, conforme o arquivo [LICENSE.txt](LICENSE.txt).

Este projeto foi desenvolvido para fins acadêmicos, no contexto da disciplina Desenvolvimento Web e Web Semântica da UFES.