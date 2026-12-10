# Documento de Planejamento - TáMarcado!

**Versão:** 1.0<br>
**Base:** implementação atual do projeto e materiais da disciplina

## 1. Objetivo deste documento

Este documento apresenta o que o TáMarcado! faz, como as pessoas usam suas funções e como organizamos o código.

Para prepará-lo, consultamos o código atual e retomamos os materiais de aula sobre planejamento, casos de uso, interfaces, polimorfismo, padrões de projeto, testes e JDBC.

Se algum material antigo não combinar com o que o sistema faz hoje, consideramos o código atual como referência.

## 2. O que o sistema faz

Com o TáMarcado!, o usuário pode:

- crie uma conta;
- entre no sistema;
- saia do sistema;
- crie compromissos;
- consulte compromissos;
- edite compromissos;
- cancele compromissos;
- marque compromissos como concluídos;
- exclua compromissos;
- receba lembretes;
- consulte feriados nacionais.

Cada pessoa acessa apenas os compromissos ligados à própria sessão.

## 3. Funcionalidades (requisitos funcionais)

Os requisitos funcionais (RF) são as ações que o usuário consegue realizar no sistema.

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

Já os requisitos não funcionais (RNF) descrevem como o sistema deve ser construído ou se comportar, além das tarefas que oferece.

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

As histórias de usuário contam, de forma curta, o que a pessoa quer fazer e por que isso é útil para ela.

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

Na maior parte do tempo, quem interage com o sistema é o **usuário autenticado**.

Também há dois serviços externos: o **Google**, que pode autenticar o usuário, e a **BrasilAPI**, que fornece informações sobre feriados.

### 6.2 Visão geral dos casos de uso

![Diagrama de casos de uso do TáMarcado](./images/casos-de-uso.svg)

### 6.3 Caso de uso: criar compromisso

**Ator:** usuário autenticado<br>
**Objetivo:** cadastrar um compromisso na agenda<br>
**Pré-condição:** o usuário iniciou uma sessão válida

**Fluxo principal:**

Este é o caminho esperado quando tudo ocorre normalmente:

1. O usuário abre a tela de novo compromisso.
2. O sistema carrega as categorias.
3. O usuário informa título, descrição, categoria, início, fim e lembrete.
4. A tela verifica os dados básicos.
5. O front-end envia os dados para `POST /api/compromissos`.
6. O controller identifica o usuário pela sessão.
7. O service valida os dados.
8. O repository chama o DAO.
9. O JDBC salva o compromisso no MySQL.
10. O sistema confirma o cadastro e atualiza a agenda.

**O que pode dar errado ou mudar no fluxo:**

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

Quando a sessão está válida, o fluxo acontece assim:

1. O usuário abre a central de notificações.
2. O front-end solicita `GET /api/notificacoes`.
3. O controller identifica o usuário da sessão.
4. O service solicita as notificações ao repository.
5. O JDBC consulta os registros no MySQL.
6. O sistema apresenta a lista ao usuário.
7. O usuário pode marcar o lembrete como aberto ou removê-lo.

## 7. Diagrama de classes

![Diagrama de classes do TáMarcado](./images/classes.svg)

## 8. Diagramas de sequência e de estados

### Cadastro de compromisso

![Diagrama de sequência para cadastro de compromisso](./images/sequencia-criar-compromisso.svg)

### Estados do compromisso

![Diagrama de estados do compromisso](./images/estados-compromisso.svg)

O compromisso começa como **AGENDADO**. Quando é alterado com dados válidos, passa para **ALTERADO** e pode ser alterado novamente. Um compromisso agendado ou alterado também pode ser cancelado ou concluído.

Pelos métodos do modelo, um compromisso cancelado ou concluído não pode ser alterado, cancelado ou concluído novamente. A exclusão é uma operação separada, disponível em qualquer status; não é um status.

O [código Mermaid do diagrama](./diagramas/estados-compromisso.mmd) está disponível junto aos demais.

## 9. Como o sistema foi organizado

![Diagrama da arquitetura do TáMarcado](./images/arquitetura.svg)

### O que cada parte faz

Cada parte tem uma responsabilidade própria:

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

No encapsulamento, os atributos ficam protegidos dentro da classe. O restante do sistema conversa com eles por meio dos métodos que a classe oferece.

Um exemplo é `Compromisso`: seus métodos `alterar`, `cancelar` e `concluir` controlam as mudanças de estado.

### 10.2 Interfaces

Uma interface funciona como um contrato. Ela informa quais operações precisam existir, mas deixa cada classe decidir como implementá-las.

O projeto possui:

- `UsuarioDAO`;
- `CompromissoDAO`;
- `CategoriaDAO`;
- `NotificacaoLembreteDAO`.

Esses contratos têm implementações JDBC. Por exemplo:

```java
public class JDBCCompromissoDAO implements CompromissoDAO
```

### 10.3 Herança

Um exemplo de herança no código atual está nesta declaração:

```java
public class ApplicationException extends RuntimeException
```

Assim, a aplicação tem um tipo de erro próprio baseado em `RuntimeException`. No domínio atual, não há uma hierarquia de classes para usuários ou compromissos.

### 10.4 Polimorfismo

O polimorfismo aparece, por exemplo, quando uma implementação JDBC é guardada em uma variável do tipo da interface:

```java
CompromissoDAO compromissoDAO =
        new JDBCCompromissoDAO(conexaoBanco);
```

Ao chamar um método por essa variável, o programa executa a operação da implementação JDBC. Como as outras classes dependem do contrato da interface, os detalhes de acesso ao banco ficam separados.

### 10.5 Padrões de projeto

| Padrão ou organização | Uso no projeto |
|---|---|
| DAO | Separa contrato e código SQL |
| Repository | Organiza a comunicação com os DAOs |
| Service Layer | Concentrar regras e validações |
| Gateway | Isolar serviços externos |
| Controller-Service-Repository | Separar entrada HTTP, regras e persistência |
| Composition Root | Criar e ligar as dependências no `App` |

Esses padrões não são receitas prontas. São maneiras de organizar o código para que seja mais fácil entendê-lo, testá-lo e fazer mudanças.

## 11. Como os dados circulam: JSON, JDBC e MySQL

Quando a API recebe ou envia informações, o Javalin faz a conversão entre objetos Java e JSON. JSON é um formato comum para a troca de dados entre sistemas.

O JDBC é o recurso usado pelo Java para conversar com o banco. No projeto, `PreparedStatement` prepara os comandos SQL, `Connection` representa a conexão e `ResultSet` permite ler os resultados de uma consulta.

As configurações de acesso são lidas pela classe `ConexaoBanco`:

- `DB_URL`;
- `DB_USER`;
- `DB_PASSWORD`.

Esses valores podem ser definidos como variáveis de ambiente ou propriedades do sistema.

## 12. Como os requisitos se ligam ao código

Esta tabela liga cada grupo de funções à história de usuário correspondente e aos principais arquivos que o implementam.

| Recurso | Estória | Implementação |
|---|---|---|
| Cadastro e login | HU01, HU02 e HU03 | `UsuarioController`, `UsuarioService`, `UsuarioDAO` |
| Gestão da agenda | HU04 a HU08 | `CompromissoController`, `CompromissoService`, `JDBCCompromissoDAO` |
| Lembretes | HU09, HU11, HU12 e HU13 | `NotificacaoController`, `NotificacaoService`, `JDBCNotificacaoLembreteDAO` |
| Feriados | HU10 | `FeriadoController`, `FeriadoService`, `FeriadoGateway` |
