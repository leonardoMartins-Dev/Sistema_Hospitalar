# 🏥 MedVita — Sistema Hospitalar 👨‍💻

> [!NOTE]
> Sistema web de gestão hospitalar que reúne **consultas, emergências, cirurgias, internações e quartos** num só lugar, com as regras de negócio do hospital aplicadas automaticamente: ninguém marca dois atendimentos no mesmo horário, nenhum quarto recebe mais pacientes do que cabe e cada profissional só atende o que a sua área permite.

<table>
  <tr>
    <td width="800px">
      <div align="justify">
        O <b>MedVita</b> é o trabalho prático da disciplina de <b>Programação Modular</b> do curso de <b>Engenharia de Software da PUC Minas</b>. Ele foi desenvolvido em três sprints e simula o dia a dia de um hospital: o <i>paciente</i> agenda e acompanha as próprias consultas e internações, o <i>médico</i> conduz atendimentos, emergências, cirurgias e internações, e o <i>administrador</i> cadastra o corpo clínico e acompanha os indicadores do hospital. O projeto põe em prática os conceitos da disciplina: <b>herança e classes abstratas</b>, <b>polimorfismo</b>, <b>enums com comportamento</b>, <b>exceções personalizadas</b>, <b>interfaces funcionais</b> (<code>Predicate</code>, <code>Comparator</code>, <code>Function</code>) e <b>testes unitários</b> com JUnit, numa aplicação completa com front-end, API REST e banco de dados PostgreSQL.
      </div>
    </td>
    <td>
      <div>
        <img src="MedVita/src/main/resources/static/images/Logo.png" alt="Logo do MedVita" width="120px"/>
      </div>
    </td>
  </tr>
</table>

---

## 🚧 Status do Projeto

![Status](https://img.shields.io/badge/Status-Concluído_(Sprint_3)-2ea44f?style=for-the-badge)
![Versão](https://img.shields.io/badge/Versão-v3.0.0-blue?style=for-the-badge)
![Testes](https://img.shields.io/badge/Testes-64_passando-2ea44f?style=for-the-badge&logo=junit5&logoColor=white)

![Java](https://img.shields.io/badge/Java-17-007ec6?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3.5-007ec6?style=for-the-badge&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-6-007ec6?style=for-the-badge&logo=springsecurity&logoColor=white)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-3.1-007ec6?style=for-the-badge&logo=thymeleaf&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.9-007ec6?style=for-the-badge&logo=apachemaven&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-007ec6?style=for-the-badge&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker_Compose-007ec6?style=for-the-badge&logo=docker&logoColor=white)
![JUnit 5](https://img.shields.io/badge/JUnit-5-007ec6?style=for-the-badge&logo=junit5&logoColor=white)

![GitHub repo size](https://img.shields.io/github/repo-size/leonardoMartins-Dev/Sistema_Hospitalar?style=for-the-badge&logo=files)
![GitHub last commit](https://img.shields.io/github/last-commit/leonardoMartins-Dev/Sistema_Hospitalar?style=for-the-badge&logo=clockify)
![GitHub license](https://img.shields.io/github/license/leonardoMartins-Dev/Sistema_Hospitalar?style=for-the-badge&color=007ec6&logo=opensourceinitiative)

| Sprint | Entrega | Situação |
| :---: | :--- | :---: |
| 1 | Login com reCAPTCHA, cadastro de paciente, recuperação de senha, perfis de acesso e telas iniciais | ✅ |
| 2 | Modelo do hospital: categorias de profissional, quatro modalidades de atendimento, situações, quartos, internações, histórico e API REST | ✅ |
| 3 | Disponibilidade por horário (profissional, paciente e sala), exceções personalizadas, filtros e indicadores com interfaces funcionais e testes JUnit | ✅ |

---

## 📚 Índice
- [Links Úteis](#-links-úteis)
- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura](#-arquitetura)
  - [Camadas e fluxo de dados](#camadas-e-fluxo-de-dados)
  - [Padrões e decisões de projeto](#padrões-e-decisões-de-projeto)
  - [Regras de negócio e exceções](#regras-de-negócio-e-exceções)
  - [Interfaces funcionais](#interfaces-funcionais)
  - [API REST](#api-rest)
  - [Diagramas UML](#diagramas-uml)
- [Instalação e Execução](#-instalação-e-execução)
  - [Pré-requisitos](#pré-requisitos)
  - [Variáveis de Ambiente](#-variáveis-de-ambiente)
  - [Instalação de Dependências](#-instalação-de-dependências)
  - [Inicialização do Banco de Dados (PostgreSQL)](#-inicialização-do-banco-de-dados-postgresql)
  - [Como Executar a Aplicação](#-como-executar-a-aplicação)
    - [Execução Local Completa com Docker Compose (recomendado)](#-execução-local-completa-com-docker-compose-recomendado)
    - [Execução sem Docker](#execução-sem-docker)
  - [Contas de teste](#-contas-de-teste)
  - [Problemas comuns](#-problemas-comuns)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Demonstração](#-demonstração)
  - [Aplicação Web](#-aplicação-web)
  - [Exemplo de saída da API e do terminal](#-exemplo-de-saída-da-api-e-do-terminal)
- [Testes](#-testes)
- [Documentações utilizadas](#-documentações-utilizadas)
- [Autores](#-autores)
- [Contribuição](#-contribuição)
- [Licença](#-licença)

---

## 🔗 Links Úteis
* 📦 **Repositório:** [github.com/leonardoMartins-Dev/Sistema_Hospitalar](https://github.com/leonardoMartins-Dev/Sistema_Hospitalar)
  > 💻 **Execução:** o sistema roda localmente com um único comando (`docker compose up --build`), sem precisar instalar Java nem criar banco. Veja [Como Executar a Aplicação](#-como-executar-a-aplicação).
* 📐 **Diagramas UML:** [`DOCUMENTOS/DiagramaUML/`](DOCUMENTOS/DiagramaUML/)
  > 📚 Domínio, camadas (controllers, services e repositories), login e segurança, e exceções.
* 🗂️ **Cartões CRC:** [`DOCUMENTOS/CartoesCRC/`](DOCUMENTOS/CartoesCRC/)
* 🗄️ **Escolha do banco de dados:** [`DOCUMENTOS/BancoDeDados/JustificativaBancoRelacional.txt`](DOCUMENTOS/BancoDeDados/JustificativaBancoRelacional.txt)
* 📝 **Divisão de tarefas da Sprint 2:** [`DOCUMENTOS/Sprint2/DivisaoTarefas.md`](DOCUMENTOS/Sprint2/DivisaoTarefas.md)

---

## 📝 Sobre o Projeto

**Por que ele existe.** O trabalho pede um sistema para um hospital que precisava organizar o atendimento: quem atende quem, quando, em que sala e em que quarto. A cada sprint o "hospital" trouxe novas necessidades, e o sistema cresceu junto, sem ser reescrito.

**Qual problema ele resolve.** Num hospital, os erros mais comuns são de agenda e de ocupação: um médico com duas consultas no mesmo horário, um paciente marcado em dois lugares, uma sala cirúrgica reservada duas vezes, um quarto recebendo mais pacientes do que cabe, um especialista atendendo fora da sua área. O MedVita impede todas essas situações no próprio código e explica ao usuário o motivo da recusa.

**Qual o contexto.** É um projeto **acadêmico**, feito em grupo de quatro integrantes. O foco é a **modelagem orientada a objetos**: os comportamentos que mudam conforme o tipo (de profissional, de atendimento, de quarto) ficam nas próprias classes, e não em `if`/`switch` espalhados pelo sistema.

**Onde ele pode ser utilizado.** Em cenários simulados de clínicas e hospitais, com três perfis:

| Perfil | O que faz no sistema |
| :--- | :--- |
| 🧑 **Paciente** | Cadastra-se, agenda consultas de rotina ou especializadas, confirma, cancela e reagenda, acompanha internações e consulta o histórico médico. |
| 🩺 **Médico** (clínico geral, especialista ou cirurgião) | Conduz consultas, encaminha para especialistas, atende emergências pela fila de prioridade, agenda e realiza cirurgias, interna pacientes, dá alta e gerencia quartos. |
| 🛡️ **Administrador** | Cadastra e remove médicos e acompanha os indicadores do hospital. |

---

## ✨ Funcionalidades Principais

- 🔐 **Autenticação segura:** login com Google reCAPTCHA v2, senhas com BCrypt, cadastro de paciente e recuperação de senha por e-mail (link válido por 15 minutos).
- 👥 **Três perfis de acesso:** paciente, médico e administrador. Cada perfil só abre as próprias páginas e, depois do login, vai direto para a sua área.
- 🩺 **Três categorias de profissional:** clínico geral (rotina e emergência, pode encaminhar), especialista (consultas da própria especialidade e emergência) e cirurgião (procedimentos cirúrgicos).
- 📅 **Quatro modalidades de atendimento:** consulta de rotina, consulta especializada, atendimento de emergência e procedimento cirúrgico, cada uma com as próprias regras e situações (agendada, confirmada, em atendimento, concluída, cancelada, não compareceu...).
- ⏱️ **Controle de disponibilidade:** um profissional não tem dois atendimentos no mesmo período, um paciente não tem dois atendimentos simultâneos e uma sala cirúrgica não é reservada duas vezes. A verificação é por **sobreposição de horários**: a consulta dura 30 minutos e a cirurgia dura o tempo informado.
- 🚑 **Fila de emergência:** ordenada por prioridade (crítica, alta, moderada, baixa) e, no empate, por ordem de chegada; também dá para ordenar só pela chegada.
- 🛏️ **Internações e quartos:** enfermaria, apartamento e UTI com limite de leitos por tipo. Quarto lotado não recebe paciente, um paciente não fica internado duas vezes ao mesmo tempo e a alta libera o leito. O histórico guarda a entrada, a saída e o quarto.
- 🔎 **Pesquisa de atendimentos:** filtros combináveis por paciente, profissional, modalidade, situação e período, com a ordenação escolhida pelo usuário.
- 📊 **Indicadores gerenciais:** consultas realizadas no período, atendimentos por modalidade, atendimentos por profissional e quartos disponíveis e ocupados.
- 📋 **Histórico médico:** atendimentos concluídos das quatro modalidades e todas as internações do paciente.
- ⚠️ **Mensagens de erro claras:** cada regra quebrada vira uma exceção do sistema, e a tela mostra a explicação (ex.: *"A Sala 1 já está reservada neste período"*).

---

## 🛠 Tecnologias Utilizadas

Recomenda-se usar as versões listadas (ou superiores).

### 💻 Front-end

* **Templates:** Thymeleaf 3.1 (páginas renderizadas pelo Spring Boot)
* **Linguagem:** HTML5, CSS3 e JavaScript (ES6+), sem framework
* **Comunicação com a API:** `fetch` centralizado em [`static/js/api.js`](MedVita/src/main/resources/static/js/api.js), com envio automático do token CSRF
* **Estilização:** CSS próprio (`dashboard.css`, `login.css`...) e fonte Montserrat

### 🖥️ Back-end

* **Linguagem/Runtime:** Java 17 (JDK)
* **Framework:** Spring Boot 3.3.5 (Web, Data JPA, Security, Thymeleaf, Mail)
* **Banco de Dados:** PostgreSQL 16 (local com Docker ou no [Supabase](https://supabase.com))
* **ORM:** Hibernate / JPA, com herança `SINGLE_TABLE` para profissionais e atendimentos
* **Autenticação:** Spring Security (sessão + CSRF), BCrypt, `@PreAuthorize` por papel e Google reCAPTCHA v2
* **Build:** Maven 3.9

### 🧪 Testes

* **JUnit 5**, **Mockito** e **AssertJ** (via `spring-boot-starter-test`)

### ⚙️ Infraestrutura & DevOps

* **Containerização:** Docker (build em duas etapas: Maven → JRE 17) e Docker Compose (app + PostgreSQL)
* **Versionamento:** Git e GitHub, com uma branch por integrante e Pull Requests para a `main`
* **Diagramas:** Graphviz (`.dot` → `.svg`/`.png`)

---

## 🏗 Arquitetura

O MedVita é um **monólito em camadas (MVC)**. O mesmo aplicativo Spring Boot entrega as páginas (Thymeleaf) e a **API REST** em JSON que essas páginas consomem. Escolhemos esse formato porque é simples de rodar (um único processo e um banco), deixa cada responsabilidade numa camada bem definida e permite que os quatro integrantes trabalhem em partes diferentes sem conflito.

### Camadas e fluxo de dados

```mermaid
flowchart LR
    U["🌐 Navegador<br/>Thymeleaf + api.js"] -- "HTTP / JSON (CSRF)" --> SEC["🛡️ Spring Security<br/>login, papéis, reCAPTCHA"]
    SEC --> C["🎮 Controllers<br/>@RestController"]
    C -- "DTOs (records)" --> S["⚙️ Services<br/>regras de negócio"]
    S -- "Predicate / Comparator" --> K["🔎 criterio<br/>filtros e ordenações"]
    S --> R["🗄️ Repositories<br/>Spring Data JPA"]
    R --> M["🧬 Models<br/>entidades JPA"]
    R --> DB[("🐘 PostgreSQL")]
    S -. "exceções" .-> H["💥 GlobalExceptionHandler<br/>400 · 404 · 409 · 422"]
    H -. "{ message }" .-> U
```

| Camada | Pacote | Papel |
| :--- | :--- | :--- |
| **Páginas** | `controller/SecureLoginController`, `templates/` | Devolve as telas de cada perfil; os dados chegam depois, pela API. |
| **Controllers** | `controller/` | Recebem as requisições, conferem o papel com `@PreAuthorize` e chamam o service certo. |
| **DTOs** | `dto/` | `record`s com os dados de entrada e saída da API (ex.: `ConsultaRequest`, `CirurgiaRequest`, `IndicadoresResponse`). |
| **Services** | `service/` | Regras de negócio e transações (`@Transactional`). O `AgendaService` concentra as regras de disponibilidade. |
| **Critérios** | `criterio/` | Filtros (`Predicate`) e ordenações (`Comparator`) reutilizáveis. |
| **Repositories** | `repository/` | Acesso ao banco com Spring Data JPA (consultas derivadas, `@Query` e trava pessimista nos quartos). |
| **Models** | `models/`, `models/enums/` | Entidades e enums. As regras de cada tipo ficam nas próprias classes. |
| **Exceções** | `exception/` | Exceções do sistema e o `GlobalExceptionHandler`, que transforma cada uma na resposta HTTP certa. |
| **Configuração** | `config/` | Spring Security, filtro do reCAPTCHA e usuário administrador. |

### Padrões e decisões de projeto

- **Herança com classes abstratas:** `ProfissionalSaude` → `MedicoClinicoGeral`, `MedicoEspecialista`, `Cirurgiao`; `Atendimento` → `Consulta` (→ `ConsultaRotina`, `ConsultaEspecializada`), `AtendimentoEmergencia`, `ProcedimentoCirurgico`. No banco, cada hierarquia é **uma tabela só** (`SINGLE_TABLE`, com a coluna `tipo` como discriminador).
- **Polimorfismo no lugar de `if`/`switch`:** cada profissional diz o que pode realizar (`podeRealizar`), e cada atendimento diz como inicia, conclui, cancela, se ocupa a agenda e quanto tempo dura (`getDuracaoMinutos`). As rotas genéricas `/consultas/{id}/iniciar|concluir|cancelar` funcionam para as quatro modalidades sem saber qual é.
- **Template Method:** `Atendimento.validar()` é `final`, confere as regras comuns e chama `validarRegrasDaModalidade()`, que cada subclasse implementa.
- **Enums com comportamento:** `StatusConsulta.podeMudarPara()` decide as mudanças de situação permitidas; `TipoQuarto.aceitaCapacidade()` guarda o limite de leitos de cada tipo; `OrdemAtendimento` e `OrdemEmergencia` guardam um `Comparator` em cada opção (**Strategy**).
- **Service Layer + Repository + DTO:** controllers finos, regras nos services e nos models, e acesso a dados só pelos repositories.
- **Tratamento centralizado de erros:** um `@ControllerAdvice` responde sempre no formato `{"timestamp": ..., "message": ...}`.
- **Integridade também no banco:** além das regras no Java, o [`schema.sql`](MedVita/supabase/schema.sql) tem `check`s, chaves estrangeiras e índices únicos parciais. O quarto é lido com trava (`SELECT ... FOR UPDATE`) na internação, para dois médicos não ocuparem o mesmo leito ao mesmo tempo.
- **Trade-off:** o `schema.sql` apaga e recria as tabelas (não há migrações versionadas), o que é suficiente para um projeto acadêmico, mas não para produção.

### Regras de negócio e exceções

Todas as exceções do sistema são filhas de `RegraNegocioException`. O `GlobalExceptionHandler` devolve um código HTTP diferente para cada caso:

| Situação | Exceção | HTTP |
| :--- | :--- | :---: |
| Profissional já tem atendimento no período | `AtendimentoIndisponivelException` | 409 |
| Paciente já tem atendimento simultâneo | `AtendimentoIndisponivelException` | 409 |
| Sala cirúrgica já reservada no período | `AtendimentoIndisponivelException` | 409 |
| Especialista de outra área numa consulta especializada | `ProfissionalIncompativelException` | 422 |
| Procedimento cirúrgico com quem não é cirurgião (ou cirurgião assumindo emergência) | `ProfissionalIncompativelException` | 422 |
| Internação em quarto sem vaga | `QuartoSemVagasException` | 409 |
| Mudança de situação proibida, paciente já internado, campos obrigatórios, datas inválidas | `RegraNegocioException` | 400 |
| Paciente, profissional, quarto ou atendimento inexistente | `RecursoNaoEncontradoException` | 404 |
| Registro repetido ou em uso (garantia do banco) | `DataIntegrityViolationException` | 409 |
| Perfil sem permissão para a ação | `AccessDeniedException` | 403 |

**Como funciona a disponibilidade.** Cada modalidade informa a própria duração: consulta = 30 min, cirurgia = a duração informada (de 15 a 720 min), e a emergência não ocupa agenda. Dois atendimentos conflitam quando os intervalos `[início, fim)` se sobrepõem: 14:00 e 14:15 conflitam, 14:00 e 14:30 não. O `AgendaService` faz essa conferência para o profissional, para o paciente e para a sala, considerando também cirurgias que atravessam a meia-noite. Atendimentos cancelados liberam o horário.

### Interfaces funcionais

As consultas, filtros e indicadores recebem **comportamento como parâmetro**, em vez de existir um método para cada critério:

```java
// Um único método de pesquisa para todas as combinações (ConsultaService)
public List<Atendimento> pesquisar(Predicate<Atendimento> criterio, Comparator<Atendimento> ordem)

// O controller monta o critério juntando os filtros que vieram na URL
consultaService.pesquisar(
        CriteriosAtendimento.doPaciente(pacienteId)
                .and(CriteriosAtendimento.doProfissional(profissionalId))
                .and(CriteriosAtendimento.daModalidade(tipo))
                .and(CriteriosAtendimento.naSituacao(status))
                .and(CriteriosAtendimento.noPeriodo(dataInicio, dataFim)),
        ordem.comparador());

// Indicadores: as mesmas funções genéricas servem para qualquer contagem (IndicadorService)
private <T> long contar(Collection<T> itens, Predicate<T> criterio)
private <T, K> Map<K, Long> agrupar(Collection<T> itens, Predicate<T> criterio, Function<T, K> chave)
private <T> long somar(Collection<T> itens, ToLongFunction<T> valor)
```

| Classe | Interface funcional | Uso |
| :--- | :--- | :--- |
| `CriteriosAtendimento` | `Predicate<Atendimento>` | por paciente, profissional, modalidade, situação, período, só consultas, só concluídos |
| `CriteriosQuarto` | `Predicate<Quarto>` | disponíveis, ocupados, por tipo |
| `OrdemAtendimento` | `Comparator<Atendimento>` | data (crescente ou decrescente), nome do paciente, nome do profissional |
| `OrdemEmergencia` | `Comparator<AtendimentoEmergencia>` | prioridade (com desempate por chegada) ou só chegada |
| `IndicadorService` | `Predicate`, `Function`, `ToLongFunction` | contar, agrupar e somar qualquer coleção |
| `AgendaService` | `Predicate<T>` | um único método `exigirLivre` para profissional, paciente e sala |

### API REST

Todas as rotas exigem login. Os erros seguem a tabela de [Regras de negócio e exceções](#regras-de-negócio-e-exceções).

<details>
<summary><b>Ver todos os endpoints</b></summary>

| Método | Rota | Quem acessa | Descrição |
| :--- | :--- | :--- | :--- |
| `POST` | `/consultas` | paciente, admin | Agenda consulta de rotina ou especializada |
| `GET` | `/consultas?pacienteId=&profissionalId=&tipo=&status=&dataInicio=&dataFim=&ordem=` | médico, admin | Pesquisa atendimentos com filtros combináveis |
| `GET` | `/consultas/minhas` | paciente | Atendimentos do paciente logado |
| `GET` | `/consultas/agenda?data=` | médico | Agenda do médico logado no dia |
| `GET` | `/consultas/profissionais-disponiveis?especialidade=&data=&horario=` | logado | Médicos livres para o horário |
| `GET` | `/consultas/{id}` | logado | Detalhe de um atendimento |
| `PUT` | `/consultas/{id}/iniciar` · `/concluir` | médico | Inicia ou conclui qualquer modalidade |
| `PUT` | `/consultas/{id}/cancelar` | paciente, médico, admin | Cancela (emergência não pode ser cancelada) |
| `PUT` | `/consultas/{id}/confirmar` | paciente, admin | Confirma a consulta |
| `PUT` | `/consultas/{id}/nao-compareceu` | médico, admin | Registra a falta |
| `PUT` | `/consultas/{id}/encaminhar?especialidade=` | médico | Clínico encaminha para especialista |
| `POST` | `/consultas/{id}/reagendar` | paciente, admin | Cria um novo agendamento a partir de uma consulta cancelada ou com falta |
| `POST` | `/consultas/emergencias` | médico, admin | Registra a chegada de uma emergência |
| `GET` | `/consultas/emergencias?status=&ordem=PRIORIDADE\|CHEGADA` | médico, admin | Fila de emergência |
| `PUT` | `/consultas/emergencias/{id}/assumir?profissionalId=` | médico | Médico assume a emergência |
| `POST` | `/consultas/cirurgias` | médico, admin | Agenda cirurgia (sala e duração obrigatórias) |
| `GET` | `/consultas/cirurgias/salas` | médico, admin | Salas cirúrgicas disponíveis no cadastro |
| `GET` | `/consultas/procedimentos?cirurgiaoId=` | logado | Procedimentos de um cirurgião |
| `GET` · `POST` · `DELETE` | `/profissionais` · `/profissionais/{id}` | logado (cadastrar e remover: admin) | Lista, cadastra e remove profissionais |
| `GET` | `/profissionais/especialidades` | logado | Especialidades disponíveis |
| `GET` | `/pacientes?busca=` · `/pacientes/{id}` | médico, admin | Busca pacientes por nome, CPF ou e-mail |
| `GET` | `/pacientes/perfil` | paciente | Dados do paciente logado |
| `POST` | `/internacoes` | médico | Interna um paciente |
| `GET` | `/internacoes?status=` | médico, admin | Lista internações (ativas ou todas) |
| `GET` | `/internacoes/minhas` | paciente | Internações do paciente logado |
| `PUT` | `/internacoes/{id}/alta` | médico | Dá alta e libera o leito |
| `GET` · `POST` | `/quartos?tipo=&disponivel=` · `/quartos/tipos` · `/quartos/{id}` | médico, admin | Lista (com filtros) e cadastra quartos |
| `GET` | `/historico` · `/historico/{pacienteId}` | paciente · médico, admin | Histórico médico |
| `GET` | `/indicadores?dataInicio=&dataFim=` | admin | Indicadores gerenciais do período |

</details>

### Diagramas UML

Os diagramas ficam em [`DOCUMENTOS/DiagramaUML/`](DOCUMENTOS/DiagramaUML/), em `.dot` (fonte), `.svg` e `.png`. Clique para ampliar.

| Domínio (Models) | Camadas (Controllers, Services, Repositories) |
| :---: | :---: |
| <a href="DOCUMENTOS/DiagramaUML/01-diagrama-classes-dominio.png"><img src="DOCUMENTOS/DiagramaUML/01-diagrama-classes-dominio.png" alt="Diagrama de classes do domínio" width="380px"></a> | <a href="DOCUMENTOS/DiagramaUML/02-diagrama-classes-camadas.png"><img src="DOCUMENTOS/DiagramaUML/02-diagrama-classes-camadas.png" alt="Diagrama de classes das camadas" width="380px"></a> |
| **Login e Segurança** | **Exceções e Tratamento de Erros** |
| <a href="DOCUMENTOS/DiagramaUML/03-diagrama-classes-login-seguranca.png"><img src="DOCUMENTOS/DiagramaUML/03-diagrama-classes-login-seguranca.png" alt="Diagrama de login e segurança" width="380px"></a> | <a href="DOCUMENTOS/DiagramaUML/04-diagrama-classes-excecoes.png"><img src="DOCUMENTOS/DiagramaUML/04-diagrama-classes-excecoes.png" alt="Diagrama de exceções" width="380px"></a> |

Para regerar as imagens depois de mudar um `.dot` (precisa do [Graphviz](https://graphviz.org/download/)):

```bash
cd DOCUMENTOS/DiagramaUML
dot -Tsvg 01-diagrama-classes-dominio.dot -o 01-diagrama-classes-dominio.svg
dot -Tpng -Gdpi=144 01-diagrama-classes-dominio.dot -o 01-diagrama-classes-dominio.png
```

---

## 🔧 Instalação e Execução

### Pré-requisitos

* **Docker Desktop** (Mac/Windows) ou **Docker Engine + Compose** (Linux): é o caminho **recomendado**. Não precisa instalar Java, Maven nem PostgreSQL.
* Para rodar **sem Docker**:
  * **Java JDK 17** ou superior
  * **Maven 3.9** ou superior
  * Um banco **PostgreSQL** (por exemplo, um projeto gratuito no [Supabase](https://supabase.com))
* **Git**, para clonar o repositório.

---

### 🔑 Variáveis de Ambiente

O Spring Boot lê as variáveis do sistema ou do arquivo **`MedVita/.env`**, que não vai para o Git. O modelo, sem valores, está em [`MedVita/.env.example`](MedVita/.env.example).

| Variável | Descrição | Valor padrão no Docker |
| :--- | :--- | :--- |
| `SUPABASE_DB_URL` | URL JDBC do PostgreSQL | `jdbc:postgresql://db:5432/medvita` (banco do Compose) |
| `SUPABASE_DB_USER` | Usuário do banco | `medvita` |
| `SUPABASE_DB_PASSWORD` | Senha do banco | `medvita` |
| `RECAPTCHA_SITE_KEY` | Chave pública do reCAPTCHA v2 | chave de teste do Google |
| `RECAPTCHA_SECRET_KEY` | Chave secreta do reCAPTCHA v2 | chave de teste do Google |
| `MAIL_USERNAME` | Gmail que envia o e-mail de recuperação de senha | vazio (não envia e-mail) |
| `MAIL_PASSWORD` | *Senha de app* do Gmail (não é a senha da conta) | vazio |

> [!NOTE]
> **No Docker, nenhuma variável é obrigatória.** Deixe as três `SUPABASE_DB_*` vazias para usar o PostgreSQL local do Compose. Só preencha o `.env` se quiser usar suas próprias chaves do reCAPTCHA ou enviar e-mails de verdade.

- **Chaves do reCAPTCHA:** crie em <https://www.google.com/recaptcha/admin>, tipo **v2 "Não sou um robô"**, com `localhost` como domínio.
- **Senha de app do Gmail:** ative a verificação em duas etapas e gere em <https://myaccount.google.com/apppasswords>.

O usuário **administrador** é fixo no [`application.properties`](MedVita/src/main/resources/application.properties) (`app.admin.username` e `app.admin.password`) e não fica no banco.

---

### 📦 Instalação de Dependências

1. **Clone o repositório:**

```bash
git clone https://github.com/leonardoMartins-Dev/Sistema_Hospitalar.git
cd Sistema_Hospitalar
```

2. **Dependências do back-end (Maven):**
   * **Com Docker:** nada a fazer; o `Dockerfile` baixa tudo e compila na primeira execução.
   * **Sem Docker:**

```bash
cd MedVita
mvn clean install -DskipTests
```

> [!IMPORTANT]
> Use o `mvn` instalado na máquina. O `./mvnw` do projeto não funciona, porque a pasta `.mvn` não está no repositório.

O front-end não tem dependências para instalar: as páginas são servidas pelo próprio Spring Boot.

---

### 💾 Inicialização do Banco de Dados (PostgreSQL)

O banco é criado pelo script [`MedVita/supabase/schema.sql`](MedVita/supabase/schema.sql). O Hibernate **não** cria tabelas (`ddl-auto=none`).

* **Com Docker Compose:** automático. Na primeira vez, o container `db` roda o `schema.sql` (tabelas) e depois o [`dados-teste.sql`](MedVita/supabase/dados-teste.sql) (contas de teste e quartos).
* **No Supabase:** abra **SQL Editor > New query**, cole todo o `schema.sql` e clique em **Run**. Para conectar, use **Connect > Session pooler**. A "Direct connection" só funciona em redes IPv6 e costuma dar timeout. A string tem este formato:

```text
postgresql://postgres.abcdefghijklmnop:[YOUR-PASSWORD]@aws-0-sa-east-1.pooler.supabase.com:5432/postgres
             └─────── usuário ───────┘ └─── senha ───┘ └────────────── endereço do banco ──────────────┘
```

  Então: `SUPABASE_DB_URL` = `jdbc:postgresql://` + o que vem depois do `@`; `SUPABASE_DB_USER` = o que vem entre `postgresql://` e o `:`; `SUPABASE_DB_PASSWORD` = a senha do banco.

> [!WARNING]
> O `schema.sql` **apaga e recria** todas as tabelas. Rodá-lo num banco com dados apaga tudo.

---

### ⚡ Como Executar a Aplicação

#### 🐳 Execução Local Completa com Docker Compose (recomendado)

O [`docker-compose.yml`](MedVita/docker-compose.yml) sobe dois containers:

- **db:** um PostgreSQL 16 só seu, na porta `5433` da sua máquina. Cada integrante tem o próprio banco, então ninguém apaga os dados de ninguém.
- **app:** o MedVita, compilado pelo [`Dockerfile`](MedVita/Dockerfile), na porta `8080`.

Antes de tudo, abra o **Docker Desktop** (Mac/Windows) ou inicie o serviço no Linux com `sudo systemctl start docker`.

1. Entre na pasta onde está o `docker-compose.yml`:

```bash
cd MedVita
```

2. Suba o banco e o app:

```bash
docker compose up --build
```

> [!NOTE]
> 💡 Na primeira vez demora alguns minutos, porque o Docker baixa o Java, o Maven, o PostgreSQL e as dependências. O sistema está pronto quando aparecer `Started TelaLoginApplication` no terminal. Deixe esse terminal aberto enquanto usa o site.

3. Abra <http://localhost:8080> e entre com uma das [contas de teste](#-contas-de-teste). No login, marque o "Não sou um robô". O aviso vermelho de "somente para testes" no captcha é normal com as chaves de teste.

4. Para parar, aperte `Ctrl + C` ou rode `docker compose down`. O que você cadastrou continua salvo.

| Comando (na pasta `MedVita/`) | O que faz |
| :--- | :--- |
| `docker compose up --build` | Sobe tudo. Rode de novo depois de mudar o código. |
| `docker compose down` | Para tudo; o banco continua salvo. |
| `docker compose down -v` | Para e **apaga** o banco local. No próximo `up`, ele é recriado com o schema atual e as contas de teste. |
| `docker compose logs -f app` | Mostra o log do Spring Boot. |
| `docker ps` | Lista os containers rodando. |

Para abrir o banco local no DBeaver ou no pgAdmin: host `localhost`, porta `5433`, e banco, usuário e senha `medvita`.

#### Execução sem Docker

Com o banco criado (veja [Inicialização do Banco de Dados](#-inicialização-do-banco-de-dados-postgresql)) e o `MedVita/.env` preenchido:

```bash
cd MedVita
mvn spring-boot:run
```

🚀 *O sistema estará disponível em **http://localhost:8080**.*

---

### 👤 Contas de teste

O banco do Docker já vem com estas contas. **A senha de todas é `1234`.**

| Perfil | Login | Nome |
| :--- | :--- | :--- |
| Administrador | `admin` | Administrador |
| Paciente | `paciente@medvita.com` | Ana Souza |
| Paciente | `paciente2@medvita.com` | Bruno Lima |
| Médico clínico geral | `clinico@medvita.com` | Dr. Carlos Mendes |
| Médico especialista | `especialista@medvita.com` | Dra. Helena Rocha (cardiologia) |
| Cirurgião | `cirurgiao@medvita.com` | Dr. Paulo Teixeira (cirurgia geral) |

Também vêm três quartos: 101 (enfermaria), 201 (apartamento) e 301 (UTI). Consultas, emergências, cirurgias e internações não vêm prontas: crie pelas telas. Para criar outras contas, use `/register` (pacientes) ou `/admin/medicos` (médicos, pelo admin).

---

### 🩹 Problemas comuns

| Problema | O que fazer |
| :--- | :--- |
| `Cannot connect to the Docker daemon` | Abra o Docker Desktop e espere ele terminar de iniciar. |
| `port is already allocated` / porta 8080 em uso | Outro programa ou container usa a porta 8080. Feche o programa, ou veja o container com `docker ps` e pare com `docker stop <nome>`. |
| O app não sobe depois de atualizar o projeto, ou as contas de teste não funcionam | O banco local foi criado com um schema antigo. Rode `docker compose down -v` e depois `docker compose up --build` (isso apaga o que você tinha cadastrado). |
| Erro `tenant/user ... not found` ou de conexão com o banco | O `MedVita/.env` está com o Supabase preenchido. Deixe `SUPABASE_DB_URL`, `SUPABASE_DB_USER` e `SUPABASE_DB_PASSWORD` vazias para usar o banco local. |
| Mudei o código e nada mudou no site | Pare e suba de novo com `docker compose up --build`. |
| Os testes falham com `Mockito cannot mock this class` | O `pom.xml` já liga a flag `-Dnet.bytebuddy.experimental=true` para JDKs mais novos. Rode os testes pelo Maven (`mvn test`), não direto pela IDE, ou use o JDK 17/21. |

---

## 📂 Estrutura de Pastas

```
Sistema_Hospitalar/
├── README.md                       # 📘 Este documento.
├── LICENSE                         # ⚖️ Licença MIT.
├── IMAGENS/                        # 🖼️ Capturas de tela usadas neste README.
├── DOCUMENTOS/                     # 📚 Documentos do trabalho.
│   ├── DiagramaUML/                # 📐 Diagramas de classes (.dot, .svg, .png).
│   ├── CartoesCRC/                 # 🗂️ Cartões CRC.
│   ├── BancoDeDados/               # 🗄️ Justificativa da escolha do banco relacional.
│   └── Sprint2/                    # 📝 Divisão de tarefas e endpoints da Sprint 2.
│
└── MedVita/                        # ☕ Aplicação Spring Boot
    ├── Dockerfile                  # 🐳 Imagem do app (Maven → JRE 17, sem root).
    ├── docker-compose.yml          # 🐳 App + PostgreSQL local.
    ├── .env.example                # 🧩 Modelo das variáveis de ambiente (sem valores).
    ├── pom.xml                     # 🛠️ Dependências e build (Maven).
    ├── supabase/
    │   ├── schema.sql              # 💾 Cria todas as tabelas (Supabase e Docker).
    │   └── dados-teste.sql         # 👤 Contas de teste e quartos do banco local.
    │
    └── src/
        ├── main/java/com/example/MedVita/
        │   ├── application/        # 🚀 Classe principal (TelaLoginApplication).
        │   ├── config/             # 🛡️ Spring Security, filtro do reCAPTCHA e usuário admin.
        │   ├── controller/         # 🎮 Páginas (SecureLoginController) e API REST.
        │   ├── criterio/           # 🔎 Filtros (Predicate) e ordenações (Comparator).
        │   ├── dto/                # ✉️ Records de entrada e saída da API.
        │   ├── exception/          # 💥 Exceções do sistema e GlobalExceptionHandler.
        │   ├── models/             # 🧬 Entidades: Paciente, ProfissionalSaude (+3), Atendimento (+4),
        │   │   │                   #    Internacao, Quarto e HistoricoMedico.
        │   │   └── enums/          # 🏷️ Especialidade, StatusConsulta, Prioridade, SalaCirurgica...
        │   ├── repository/         # 🗄️ Repositórios Spring Data JPA.
        │   └── service/            # ⚙️ Regras de negócio (AgendaService, IndicadorService...).
        │
        ├── main/resources/
        │   ├── application.properties  # ⚙️ Configuração (lê as variáveis do .env).
        │   ├── static/             # 🌐 CSS, imagens e js/api.js.
        │   └── templates/          # 🖼️ Páginas Thymeleaf: login/, paciente/, medico/, admin/.
        │
        └── test/java/com/example/MedVita/
            ├── controller/         # 🧪 Testes da composição de filtros da API.
            ├── criterio/           # 🧪 Testes dos Predicates e Comparators.
            ├── exception/          # 🧪 Testes dos códigos HTTP de cada exceção.
            ├── models/             # 🧪 Testes das regras dos models.
            └── service/            # 🧪 Testes das regras de negócio dos services.
```

Cada classe Java começa com um comentário que explica o que ela faz, quais regras do enunciado cobre, quais telas a usam e quem é o responsável (linhas `STATUS` e `RESPONSÁVEL`).

---

## 🎥 Demonstração

### 🌐 Aplicação Web

As telas principais, com dados de demonstração. Clique para ampliar.

| Tela | Captura de Tela |
| :---: | :---: |
| **Login** | **Portal do Paciente** |
| <a href="IMAGENS/login.png"><img src="IMAGENS/login.png" alt="Tela de login" width="380px"></a> | <a href="IMAGENS/paciente.png"><img src="IMAGENS/paciente.png" alt="Portal do paciente" width="380px"></a> |
| **Paciente: Minhas Consultas** | **Paciente: Agendar Consulta** |
| <a href="IMAGENS/paciente-consultas.png"><img src="IMAGENS/paciente-consultas.png" alt="Consultas do paciente" width="380px"></a> | <a href="IMAGENS/paciente-agendar.png"><img src="IMAGENS/paciente-agendar.png" alt="Agendamento de consulta" width="380px"></a> |
| **Paciente: Histórico Médico** | **Área Médica: Painel** |
| <a href="IMAGENS/paciente-historico.png"><img src="IMAGENS/paciente-historico.png" alt="Histórico médico" width="380px"></a> | <a href="IMAGENS/medico.png"><img src="IMAGENS/medico.png" alt="Painel do médico" width="380px"></a> |
| **Médico: Pesquisa de Atendimentos** | **Médico: Fila de Emergência** |
| <a href="IMAGENS/medico-pesquisa.png"><img src="IMAGENS/medico-pesquisa.png" alt="Pesquisa de atendimentos com filtros" width="380px"></a> | <a href="IMAGENS/medico-emergencias.png"><img src="IMAGENS/medico-emergencias.png" alt="Fila de emergência por prioridade" width="380px"></a> |
| **Médico: Cirurgias (sala e duração)** | **Médico: Quartos** |
| <a href="IMAGENS/medico-cirurgias.png"><img src="IMAGENS/medico-cirurgias.png" alt="Agendamento de cirurgias" width="380px"></a> | <a href="IMAGENS/medico-quartos.png"><img src="IMAGENS/medico-quartos.png" alt="Quartos e ocupação" width="380px"></a> |
| **Médico: Internações** | **Administração: Painel** |
| <a href="IMAGENS/medico-internacoes.png"><img src="IMAGENS/medico-internacoes.png" alt="Internações" width="380px"></a> | <a href="IMAGENS/admin.png"><img src="IMAGENS/admin.png" alt="Painel do administrador" width="380px"></a> |
| **Administração: Médicos** | **Administração: Indicadores** |
| <a href="IMAGENS/admin-medicos.png"><img src="IMAGENS/admin-medicos.png" alt="Cadastro de médicos" width="380px"></a> | <a href="IMAGENS/admin-indicadores.png"><img src="IMAGENS/admin-indicadores.png" alt="Indicadores gerenciais" width="380px"></a> |

### 💻 Exemplo de saída da API e do terminal

#### 1. Agendar uma consulta num horário ocupado

O Dr. Carlos já tem consulta às 14:00 (30 min). Um pedido para 14:15 é recusado pelo `AgendaService`:

```http
POST /consultas
Content-Type: application/json

{ "tipo": "ROTINA", "pacienteId": 2, "profissionalId": 1,
  "data": "2026-12-10", "horario": "14:15", "motivo": "Dor de cabeça" }
```

**Resposta (409 Conflict):**
```json
{
  "timestamp": "2026-12-01T14:32:10.512",
  "message": "O profissional já tem atendimento neste horário"
}
```

Com uma especialista de cardiologia numa consulta de dermatologia, a resposta é **422** com `"Dra. Helena Rocha (Cardiologia) não pode realizar Consulta especializada"`.

#### 2. Indicadores do período

```http
GET /indicadores?dataInicio=2026-11-01&dataFim=2026-12-11
```

**Resposta (200 OK, resumida):**
```json
{
  "dataInicio": "2026-11-01",
  "dataFim": "2026-12-11",
  "consultasRealizadas": 4,
  "atendimentosPorModalidade": {
    "Consulta de rotina": 6,
    "Consulta especializada": 4,
    "Atendimento de emergência": 5,
    "Procedimento cirúrgico": 4
  },
  "atendimentosPorProfissional": [
    { "profissionalId": 1, "nome": "Dr. Carlos Mendes", "areaAtuacao": "Clínica geral", "quantidade": 5 },
    { "profissionalId": 2, "nome": "Dra. Helena Rocha", "areaAtuacao": "Cardiologia", "quantidade": 3 }
  ],
  "quartos": { "totalQuartos": 5, "quartosDisponiveis": 4, "quartosOcupados": 1,
               "leitosOcupados": 3, "leitosTotais": 15 }
}
```

#### 3. Testes no terminal

```bash
cd MedVita
mvn test -Dtest='*Test' -Dsurefire.failIfNoSpecifiedTests=false
```

**Saída esperada (resumida):**
```text
[INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0 -- in com.example.MedVita.models.AtendimentoTest
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0 -- in com.example.MedVita.service.AgendaServiceTest
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0 -- in com.example.MedVita.service.ConsultaServiceTest
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0 -- in com.example.MedVita.service.EmergenciaCirurgiaServiceTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0 -- in com.example.MedVita.service.InternacaoServiceTest
...
[INFO] Tests run: 64, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

---

## 🧪 Testes

### Testes Unitários

Os testes usam **JUnit 5**, **Mockito** e **AssertJ**. Os repositórios são substituídos por *mocks*, então os testes **não precisam de banco** e rodam em poucos segundos. Cada regra é testada no caso de sucesso e no caso que deve ser impedido, conferindo a exceção exata.

```bash
cd MedVita
mvn test -Dtest='*Test' -Dsurefire.failIfNoSpecifiedTests=false
```

> [!NOTE]
> O padrão `*Test` deixa de fora o `TelaLoginApplicationTests`, que sobe o sistema inteiro e precisa de um banco configurado. Para rodar também esse, use `mvn test` com o banco do Docker ligado e o `.env` apontando para ele.

| Classe de teste | Testes | O que cobre |
| :--- | :---: | :--- |
| `models/AtendimentoTest` | 12 | Sobreposição de intervalos, consulta cancelada liberando a agenda, cirurgia atravessando a meia-noite, especialidade incompatível, clínico em cirurgia, sala e duração obrigatórias, emergência e cirurgião, quarto lotado sem aumentar a ocupação |
| `service/AgendaServiceTest` | 7 | Profissional ocupado, consulta adjacente permitida, cancelada não bloqueia, paciente simultâneo, sala reservada × outra sala, duração da cirurgia, cirurgia da véspera |
| `service/ConsultaServiceTest` | 7 | Criação, sobreposição, reagendamento (inclusive paciente simultâneo), situação final, pesquisa com `Predicate`/`Comparator`, médicos disponíveis em 30 min |
| `service/EmergenciaCirurgiaServiceTest` | 7 | Cirurgia com sala e duração, profissional/paciente/sala ocupados, clínico recusado, ordenação da fila |
| `service/InternacaoServiceTest` | 5 | Internação com vaga, quarto cheio (`QuartoSemVagasException`), internação simultânea do paciente, alta liberando o leito |
| `service/QuartoServiceTest` | 4 | Cadastro, número repetido, capacidade fora do tipo, filtro de disponíveis e ocupados |
| `service/ProfissionalSaudeServiceTest` | 4 | Matriz de compatibilidade profissional × modalidade, cadastro, e-mail repetido, remoção com histórico |
| `service/IndicadorServiceTest` | 4 | Consultas realizadas no período, modalidades com zero, ordenação por profissional, período padrão |
| `service/HistoricoMedicoServiceTest` | 3 | Só atendimentos concluídos e todas as internações, paciente inexistente |
| `criterio/CriteriosAtendimentoTest` | 6 | Composição de filtros, argumentos nulos, consultas concluídas, ordenações, prioridade da emergência, critérios de quarto |
| `exception/GlobalExceptionHandlerTest` | 3 | 409, 422 e 409 para as três exceções personalizadas |
| `controller/PesquisaControllerTest` | 2 | Parâmetros da URL combinados num único `Predicate`, catálogo de salas |
| **Total** | **64** | |

### Testes manuais (ponta a ponta)

Com o sistema rodando no Docker, um roteiro rápido para ver as regras funcionando pelas telas:

1. Entre como `paciente@medvita.com` e marque uma consulta de rotina e uma de cardiologia **no mesmo horário**: a segunda é recusada (o paciente já tem atendimento naquele horário).
2. Entre como `cirurgiao@medvita.com`, agende uma cirurgia e tente outra que se sobreponha a ela: é recusada (o cirurgião está ocupado). Para ver a regra da **sala**, cadastre um segundo cirurgião em `/admin/medicos` e agende para ele, no mesmo horário, a mesma sala (recusada) e depois outra sala (aceita).
3. Cadastre um terceiro paciente em `/register`. Entre como `clinico@medvita.com` e interne os três no quarto **201** (2 leitos): o terceiro é recusado. Dê alta a um e interne de novo.
4. Entre como `admin` e abra **Indicadores**.

---

## 🔗 Documentações utilizadas

* 📖 **Back-end:** [Documentação do **Spring Boot**](https://docs.spring.io/spring-boot/index.html)
* 📖 **Banco de dados:** [**Spring Data JPA**](https://docs.spring.io/spring-data/jpa/reference/) · [Herança no **Hibernate**](https://docs.jboss.org/hibernate/orm/6.5/userguide/html_single/Hibernate_User_Guide.html#entity-inheritance) · [**PostgreSQL**](https://www.postgresql.org/docs/16/index.html) · [**Supabase**](https://supabase.com/docs)
* 📖 **Segurança:** [**Spring Security**](https://docs.spring.io/spring-security/reference/index.html) · [Google **reCAPTCHA** v2](https://developers.google.com/recaptcha/docs/display)
* 📖 **Front-end:** [**Thymeleaf**](https://www.thymeleaf.org/documentation.html) · [MDN — **Fetch API**](https://developer.mozilla.org/pt-BR/docs/Web/API/Fetch_API)
* 📖 **Interfaces funcionais:** [Pacote **java.util.function**](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/function/package-summary.html) · [**Comparator**](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Comparator.html)
* 📖 **Testes:** [**JUnit 5**](https://junit.org/junit5/docs/current/user-guide/) · [**Mockito**](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html) · [**AssertJ**](https://assertj.github.io/doc/)
* 📖 **Containerização:** [**Docker**](https://docs.docker.com/) · [**Docker Compose**](https://docs.docker.com/compose/)
* 📖 **Diagramas:** [**Graphviz**](https://graphviz.org/documentation/)
* 📖 **README:** [Template do Prof. Dr. João Paulo Aramuni](https://github.com/joaopauloaramuni/desenvolvimento-e-integracao-de-aplicacoes-web/blob/607bf944d96ab97b7e32db1d15e85b5b4ea83b05/TEMPLATES/template_README.md)

---

## 👥 Autores

| 👤 Nome | 🖼️ Foto | :octocat: GitHub | 🧩 Parte na Sprint 2 |
|---------|----------|-----------------|----------------------|
| Leonardo Martins Macedo | <div align="center"><img src="https://github.com/leonardoMartins-Dev.png?size=140" width="70px" height="70px"></div> | <div align="center"><a href="https://github.com/leonardoMartins-Dev"><img src="https://joaopauloaramuni.github.io/image/github6.png" width="50px" height="50px"></a></div> | Profissionais, pacientes, login, exceções e infraestrutura (banco, `api.js`, Docker); coordenação |
| João Pedro Oliveira Monteiro Moura | <div align="center"><img src="https://github.com/jpommoura.png?size=140" width="70px" height="70px"></div> | <div align="center"><a href="https://github.com/jpommoura"><img src="https://joaopauloaramuni.github.io/image/github6.png" width="50px" height="50px"></a></div> | Consultas (rotina e especializada) |
| Henrique Ignacio Ferreira Souza | <div align="center"><img src="https://github.com/Henrique-Ignacio.png?size=140" width="70px" height="70px"></div> | <div align="center"><a href="https://github.com/Henrique-Ignacio"><img src="https://joaopauloaramuni.github.io/image/github6.png" width="50px" height="50px"></a></div> | Quartos, internações e histórico médico |
| Leonardo Gonzaga | <div align="center"><img src="https://github.com/norialeo.png?size=140" width="70px" height="70px"></div> | <div align="center"><a href="https://github.com/norialeo"><img src="https://joaopauloaramuni.github.io/image/github6.png" width="50px" height="50px"></a></div> | Emergências e procedimentos cirúrgicos |

A Sprint 3 foi desenvolvida pelo grupo em conjunto (`RESPONSÁVEL: Grupo (Sprint 3)` nos arquivos).

---

## 🤝 Contribuição

Fluxo usado pelo grupo durante o desenvolvimento:

1. Cada integrante trabalha na **própria branch** (ex.: `Leonardo`, `Joao-Pedro`).
2. Antes de começar, atualize a branch com a `main` (`git pull origin main`).
3. Faça commits pequenos e com mensagem clara (ex.: `git commit -m "Sprint 3: filtros de quartos com Predicate"`).
4. Rode os testes (`mvn test -Dtest='*Test' -Dsurefire.failIfNoSpecifiedTests=false`) e confira as telas no Docker.
5. Faça o `push` da branch e abra um **Pull Request** para a `main`.

> [!IMPORTANT]
> 📝 **Regras do projeto:**
> - Nunca suba o `MedVita/.env` (ele já está no `.gitignore`).
> - Ao criar ou mudar uma classe, atualize o comentário do topo (`STATUS`, `RESPONSÁVEL` e o que ela faz).
> - Mudanças no `schema.sql` exigem `docker compose down -v` em quem já tinha o banco local.

---

## 📄 Licença

Este projeto é distribuído sob a **[Licença MIT](LICENSE)**.

---
