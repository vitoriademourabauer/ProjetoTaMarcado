# Documento de Planejamento - TáMarcado!

**Versão:** 1.0<br>
**Base:** implementação atual do projeto e materiais da disciplina

## 1. Objetivo deste documento

Este documento descreve os requisitos, os fluxos e a arquitetura do TáMarcado!, com base na implementação atual e nos materiais da disciplina.

## 2. O que o sistema faz

O usuário pode criar uma conta, entrar e sair, gerenciar compromissos, consultar lembretes e feriados. Cada pessoa acessa apenas os dados da própria sessão.

## 3. Funcionalidades (requisitos funcionais)

| Código | Recurso |
|---|---|
| RF01 | Cadastro de usuário com e-mail e senha |
| RF02 | Login com e-mail e senha |
| RF03 | Cadastro e login com conta Google |
| RF04 | Consulta da sessão atual |
| RF05 | Encerramento da sessão |
| RF06 | Cadastro de compromisso |
| RF07 | Consulta da agenda |
| RF08 | Alteração de compromisso |
| RF09 | Cancelamento de compromisso |
| RF10 | Conclusão de compromisso |
| RF11 | Exclusão de compromisso |
| RF12 | Consulta de categorias |
| RF13 | Consulta de feriados |
| RF14 | Consulta de notificações |
| RF15 | Marcação de notificação como aberta |
| RF16 | Exclusão de notificação |

## 4. Requisitos de qualidade e tecnologia (requisitos não funcionais)

| Código | Requisito |
|---|---|
| RNF01 | Utilizar Java 17 no back-end |
| RNF02 | Utilizar React 19 e Vite no front-end |
| RNF03 | Separar o back-end em controllers, services, repositories e DAOs |
| RNF04 | Usar JDBC para acessar o MySQL |
| RNF05 | Permitir acesso somente a dados do usuário autenticado |
| RNF06 | Validar dados antes de salvar no banco |
| RNF07 | Proteger senhas locais por hashing |
| RNF08 | Exibir a API no Swagger |
| RNF09 | Permitir configuração por variáveis de ambiente |
| RNF10 | Permitir alteração da porta do servidor |

## 5. Histórias de usuário

| Código | História | Resultado esperado |
|---|---|---|
| HU01 | Como usuário, quero criar uma conta. | Meu cadastro é salvo e posso entrar no sistema. |
| HU02 | Como usuário, quero entrar no sistema. | Minha sessão é iniciada por login local ou Google. |
| HU03 | Como usuário, quero sair do sistema. | Minha sessão atual é encerrada. |
| HU04 | Como usuário, quero criar um compromisso. | O compromisso aparece na minha agenda. |
| HU05 | Como usuário, quero editar um compromisso. | As novas informações são atualizadas. |
| HU06 | Como usuário, quero cancelar um compromisso. | O compromisso passa para o estado CANCELADO. |
| HU07 | Como usuário, quero concluir um compromisso. | O compromisso passa para o estado CONCLUIDO. |
| HU08 | Como usuário, quero excluir um compromisso. | O compromisso é removido da minha agenda. |
| HU09 | Como usuário, quero escolher um horário para o lembrete. | O lembrete é criado na antecedência escolhida. |
| HU10 | Como usuário, quero consultar feriados. | O sistema informa feriados na data escolhida. |
| HU11 | Como usuário, quero consultar minhas notificações. | Vejo somente minhas notificações. |
| HU12 | Como usuário, quero marcar uma notificação como aberta. | Ela deixa de aparecer como não aberta. |
| HU13 | Como usuário, quero remover uma notificação. | Ela deixa de aparecer na central. |

## 6. Casos de uso

### 6.1 Quem interage com o sistema?

O ator principal é o **usuário autenticado**. O **Google** fornece autenticação opcional, e a **BrasilAPI** informa feriados.

### 6.2 Visão geral dos casos de uso

![Diagrama de casos de uso do TáMarcado](./images/casos-de-uso.svg)

### 6.3 Caso de uso: criar compromisso

**Ator:** usuário autenticado<br>
**Objetivo:** cadastrar um compromisso na agenda<br>
**Pré-condição:** o usuário iniciou uma sessão válida

**Fluxo principal:**

1. O usuário abre o formulário; o sistema carrega as categorias.
2. O usuário informa os dados, e o front-end valida e envia `POST /api/compromissos`.
3. O controller identifica o usuário; o service valida os dados e aciona repository/DAO para salvar via JDBC.
4. O sistema confirma o cadastro e atualiza a agenda.

**Exceções possíveis:**

- a sessão não é válida;
- o título está vazio;
- a categoria não existe;
- a data de início já passou;
- o fim não é posterior ao início;
- o lembrete não é compatível com o início;
- o banco de dados está indisponível.

### 6.4 Caso de uso: consultar lembrete

**Ator:** usuário autenticado<br>
**Objetivo:** consultar, abrir ou remover um lembrete<br>
**Pré-condição:** existe uma sessão válida

**Fluxo principal:**

1. O usuário abre a central, e o front-end solicita `GET /api/notificacoes`.
2. O controller identifica o usuário; service e repository consultam os dados via DAO/JDBC.
3. O sistema apresenta a lista; o usuário pode abrir ou remover uma notificação.

## 7. Diagrama de classes

![Diagrama de classes do TáMarcado](./images/classes.svg)

## 8. Diagramas de sequência e de estados

### Cadastro de compromisso

![Diagrama de sequência para cadastro de compromisso](./images/sequencia-criar-compromisso.svg)

### Estados do compromisso

![Diagrama de estados do compromisso](./images/estados-compromisso.svg)

O compromisso começa **AGENDADO**. Pode ser alterado, cancelado ou concluído; estados **CANCELADO** e **CONCLUIDO** são finais. Excluir é uma operação separada, não um estado.

O [código Mermaid do diagrama](./diagramas/estados-compromisso.mmd) está disponível junto aos demais.

## 9. Arquitetura do sistema

![Diagrama da arquitetura do TáMarcado](./images/arquitetura.svg)

- **App:** inicia o servidor e liga os principais componentes.
- **Controller:** recebe as requisições da interface e prepara as respostas.
- **Service:** aplica as regras do sistema e valida os dados.
- **Repository:** organiza o acesso aos dados por meio do DAO.
- **DAO:** define as operações para ler e gravar dados.
- **Implementação JDBC:** executa as consultas no MySQL.
- **Model:** representa os dados e seus estados, como a situação de um compromisso.
- **Gateway:** faz a comunicação com serviços externos, como a consulta de feriados.
- **React:** mostra as telas e permite que a pessoa use o sistema.

## 10. Conceitos de programação orientada a objetos usados

### 10.1 Encapsulamento

O encapsulamento protege os atributos e controla seu uso por métodos. Em `Compromisso`, `alterar`, `cancelar` e `concluir` controlam as mudanças de estado.

### 10.2 Interfaces

As interfaces definem contratos de persistência implementados pelas classes JDBC:

- `UsuarioDAO`;
- `CompromissoDAO`;
- `CategoriaDAO`;
- `NotificacaoLembreteDAO`.

Por exemplo:

```java
public class JDBCCompromissoDAO implements CompromissoDAO
```

### 10.3 Herança

No código atual, `ApplicationException` herda de `RuntimeException`:

```java
public class ApplicationException extends RuntimeException
```

No domínio atual, usuários e compromissos não formam hierarquias de herança.

### 10.4 Polimorfismo

O polimorfismo aparece, por exemplo, quando uma implementação JDBC é guardada em uma variável do tipo da interface:

```java
CompromissoDAO compromissoDAO =
        new JDBCCompromissoDAO(conexaoBanco);
```

A chamada pela interface executa a implementação JDBC sem expor seus detalhes aos consumidores.

### 10.5 Padrões de projeto

| Padrão ou organização | Uso no projeto |
|---|---|
| DAO | Separa contrato e código SQL |
| Repository | Organiza a comunicação com os DAOs |
| Service Layer | Concentra regras e validações |
| Gateway | Isolar serviços externos |
| Controller-Service-Repository | Separar entrada HTTP, regras e persistência |
| Composition Root | Criar e ligar as dependências no `App` |

Esses padrões separam responsabilidades e facilitam manutenção e testes.

## 11. Como os dados circulam: JSON, JDBC e MySQL

O Javalin converte objetos Java e JSON nas requisições e respostas. O JDBC acessa o MySQL: `PreparedStatement` prepara SQL, `Connection` representa a conexão e `ResultSet` lê os resultados. `ConexaoBanco` obtém:

- `DB_URL`;
- `DB_USER`;
- `DB_PASSWORD`.

Esses valores podem ser definidos como variáveis de ambiente ou propriedades do sistema.

## 12. Como os requisitos se ligam ao código

A tabela relaciona funcionalidades, histórias de usuário e arquivos principais.

| Recurso | Estória | Implementação |
|---|---|---|
| Cadastro e login | HU01, HU02 e HU03 | `UsuarioController`, `UsuarioService`, `UsuarioDAO` |
| Gestão da agenda | HU04 a HU08 | `CompromissoController`, `CompromissoService`, `JDBCCompromissoDAO` |
| Lembretes | HU09, HU11, HU12 e HU13 | `NotificacaoController`, `NotificacaoService`, `JDBCNotificacaoLembreteDAO` |
| Feriados | HU10 | `FeriadoController`, `FeriadoService`, `FeriadoGateway` |
