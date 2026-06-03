# MedHub

MedHub é um sistema Web desenvolvido para apoiar a gestão integrada de clínicas médicas, contemplando processos assistenciais, administrativos e operacionais. O sistema centraliza informações relacionadas a pacientes, médicos, consultas, salas de atendimento, convênios e usuários, permitindo maior organização do fluxo clínico e melhor controle das atividades da clínica.

O projeto foi desenvolvido no contexto da disciplina **Desenvolvimento Web e Web Semântica**, da Universidade Federal do Espírito Santo (UFES), utilizando tecnologias baseadas em Java e Jakarta EE.

---

## Funcionalidades

O sistema contempla funcionalidades relacionadas à gestão de uma clínica médica, incluindo:

- Cadastro, consulta, edição e remoção de pacientes;
- Cadastro e consulta de médicos;
- Associação de médicos a especialidades;
- Agendamento de consultas;
- Consulta de disponibilidade de médicos, salas e horários;
- Controle de consultas por paciente, médico, sala e convênio;
- Autenticação de usuários;
- Organização do sistema em camadas de apresentação, negócio e persistência.

---

## Tecnologias utilizadas

- Java 21
- Jakarta EE Web Profile 11
- Jakarta Persistence API (JPA) 3.2
- Jakarta Server Faces (JSF) 4.1
- PrimeFaces 15.0
- Jakarta CDI
- Jakarta Security
- JButler 1.4
- Hibernate
- MySQL Server 8.0
- WildFly Preview
- Apache Maven 3.9.14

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

Também é necessário configurar o banco de dados e o datasource utilizado pela aplicação no WildFly.

---

## Configuração do banco de dados

Crie o banco de dados no MySQL:

```sql
CREATE DATABASE medhub;
```

Crie um usuário para a aplicação, caso ainda não exista:

```sql
CREATE USER 'medhub'@'localhost' IDENTIFIED BY 'medhub';
GRANT ALL PRIVILEGES ON medhub.* TO 'medhub'@'localhost';
FLUSH PRIVILEGES;
```

---

## Como executar

Clone o repositório:

```bash
git clone https://github.com/dwws-ufes/2026-MedHub.git
```

Acesse a pasta do projeto:

```bash
cd 2026-MedHub
```

Compile o projeto:

```bash
mvn clean package
```

Faça o deploy no WildFly:

```bash
mvn wildfly:deploy
```

Ou execute o build e o deploy em um único comando:

```bash
mvn clean package wildfly:deploy
```

Após o deploy, acesse a aplicação pelo navegador:

```text
http://localhost:8080/medhub
```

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

## Build

Para gerar o arquivo `.war` da aplicação, execute:

```bash
mvn clean package
```

O artefato será gerado em:

```text
target/medhub.war
```

---

## Licença

Este projeto foi desenvolvido para fins acadêmicos, no contexto da disciplina Desenvolvimento Web e Web Semântica da UFES.

---

## Autores

* Fábio Cipriano Soave
* Felipe Martins Hulle

```
```
