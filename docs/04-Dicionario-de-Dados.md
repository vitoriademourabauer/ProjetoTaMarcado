# Dicionário de Dados - TáMarcado!

**Versão:** 1.0<br>
**Base:** modelos Java, comandos JDBC e migrações SQL do repositório

## 1. Como ler este documento

Este documento funciona como um mapa dos dados do TáMarcado!: mostra o que fica guardado no banco, como os campos se relacionam com o código e para que cada informação é usada.

As migrações do repositório mostram como o banco foi definido. A `000_create_core_tables.sql` cria usuários, categorias e compromissos e define seus relacionamentos; a migração `001` cria as notificações e sua relação com os compromissos.

Um cuidado importante: `CREATE TABLE IF NOT EXISTS` não modifica uma tabela que já existe. Se você estiver usando um banco existente, compare a estrutura dele com as migrações antes de executá-las.

## 2. Tabela `tamarcado_usuarios`

Aqui ficam os dados usados para criar a conta, fazer login e guardar as preferências de lembrete.

| Coluna no banco | Campo relacionado | Tipo MySQL | Obrigatório ou regra | Observação |
|---|---|---|---|---|
| `id` | `Usuario.id` | `BIGINT AUTO_INCREMENT` | Gerado pelo banco no cadastro | Usado para identificar o usuário. |
| `nome` | `Usuario.nome` | `VARCHAR(255)` | Pode ficar nulo no banco | Usado para identificar a pessoa na interface. |
| `email` | `Usuario.email` | `VARCHAR(254)` | Obrigatório e único; a aplicação normaliza para minúsculas | A restrição única também evita e-mails repetidos no banco. |
| `senha_hash` | `Usuario.senhaHash` | `VARCHAR(255)` | Pode ficar nulo para conta Google | Guarda o hash, não a senha original. Não é incluído nas respostas JSON. |
| `telefone_whatsapp` | Sem campo ativo no modelo atual | `VARCHAR(32)` | Pode ficar nulo; o cadastro insere `NULL` | Campo legado, sem uso nos fluxos atuais da interface. |
| `opt_in_whatsapp` | Sem campo ativo no modelo atual | `BOOLEAN` | Não nulo; começa como `FALSE` | Campo legado; o sistema atual não envia mensagens por WhatsApp. |
| `antecedencia_minutos` | `Usuario.antecedenciaMinutos` | `INT` | Não nulo; padrão 30 | Preferência geral de antecedência. O DAO também usa 30 quando recebe valor zero ou menor. |
| `provedor_login` | `Usuario.provedorLogin` | `VARCHAR(20)` | Não nulo; padrão `LOCAL` | O serviço aceita `LOCAL` e `GOOGLE`. |
| `google_sub` | `Usuario.googleSub` | `VARCHAR(255)` | Pode ficar nulo; valor único quando preenchido | Identificador da conta Google. Não é enviado na resposta JSON. |

### Como protegemos alguns dados

- A senha recebida no cadastro é transformada em um hash e depois removida do objeto. Esse campo nunca guarda a senha original.
- A senha é aceita como dado de entrada no JSON. `senhaHash` e `googleSub` não são incluídos nas respostas JSON.
- Uma conta que usa Google pode não ter senha local.

**Referências:** [Usuario.java](../tamarcado-backend/src/main/java/com/tamarcado/model/Usuario.java), [UsuarioService.java](../tamarcado-backend/src/main/java/com/tamarcado/service/UsuarioService.java), [JDBCUsuarioDAO.java](../tamarcado-backend/src/main/java/com/tamarcado/daos/JDBCUsuarioDAO.java), [migração 000](../tamarcado-backend/database/migrations/000_create_core_tables.sql).

## 3. Tabela `tamarcado_categorias`

Esta tabela reúne as categorias que aparecem na hora de criar ou editar um compromisso. A migração inicial cria cinco opções para começar.

| Coluna no banco | Campo relacionado | Tipo MySQL | Regra observada | Observação |
|---|---|---|---|---|
| `id` | `Categoria.id` | `BIGINT AUTO_INCREMENT` | Usado para buscar a categoria | Identificador gerado pelo banco. |
| `nome` | `Categoria.nome` | `VARCHAR(100)` | Obrigatório e único | A lista é ordenada pelo nome. Valores iniciais: Estudos, Pessoal, Saúde, Trabalho e Outros. |

Ao criar ou editar um compromisso, o serviço confere se a categoria escolhida existe. A migração também cria uma chave estrangeira, para que o banco não aceite um compromisso ligado a uma categoria inexistente.

**Referências:** [Categoria.java](../tamarcado-backend/src/main/java/com/tamarcado/model/Categoria.java), [JDBCCategoriaDAO.java](../tamarcado-backend/src/main/java/com/tamarcado/daos/JDBCCategoriaDAO.java), [CompromissoService.java](../tamarcado-backend/src/main/java/com/tamarcado/service/CompromissoService.java), [migração 000](../tamarcado-backend/database/migrations/000_create_core_tables.sql).

## 4. Tabela `tamarcado_compromissos`

Aqui ficam os compromissos, sempre associados a um usuário.

| Coluna no banco | Campo relacionado | Tipo MySQL | Obrigatório ou regra | Observação |
|---|---|---|---|---|
| `id` | `Compromisso.id` | `BIGINT AUTO_INCREMENT` | Gerado no cadastro | Identificador do compromisso. |
| `usuario_id` | `Compromisso.usuarioId` | `BIGINT` | Obrigatório; definido pelo usuário autenticado | A migração 000 cria uma chave estrangeira com exclusão em cascata. |
| `categoria_id` | `Compromisso.categoriaId` | `BIGINT` | Obrigatório; deve corresponder a uma categoria | A migração 000 cria uma chave estrangeira sem permitir excluir uma categoria que esteja em uso. |
| `titulo` | `Compromisso.titulo` | `VARCHAR(255)` | Obrigatório; máximo de 255 caracteres | A validação remove espaços das pontas ao alterar o título. |
| `descricao` | `Compromisso.descricao` | `TEXT` | Pode ficar nula | A interface limita o texto a 2000 caracteres. |
| `data_hora_inicio` | `Compromisso.dataHoraInicio` | `DATETIME` | Obrigatória e no futuro | No JDBC, é convertida para `Timestamp`. |
| `data_hora_fim` | `Compromisso.dataHoraFim` | `DATETIME` | Obrigatória e posterior ao início | No JDBC, é convertida para `Timestamp`. |
| `status` | `Compromisso.status` | `VARCHAR(20)` | Não nulo; padrão `AGENDADO` | Valores usados no código: `AGENDADO`, `ALTERADO`, `CANCELADO` e `CONCLUIDO`. |
| `lembrete_antecedencia_minutos` | `Compromisso.lembreteAntecedenciaMinutos` | `INT` | Não nulo; padrão 0; a aplicação aceita de 0 a 10080 | Zero significa sem lembrete; 10080 minutos equivalem a sete dias. |

**Referências:** [Compromisso.java](../tamarcado-backend/src/main/java/com/tamarcado/model/Compromisso.java), [StatusCompromisso.java](../tamarcado-backend/src/main/java/com/tamarcado/model/StatusCompromisso.java), [JDBCCompromissoDAO.java](../tamarcado-backend/src/main/java/com/tamarcado/daos/JDBCCompromissoDAO.java), [CompromissoService.java](../tamarcado-backend/src/main/java/com/tamarcado/service/CompromissoService.java), [migração 000](../tamarcado-backend/database/migrations/000_create_core_tables.sql).

## 5. Tabela `tamarcado_notificacoes_lembrete`

Esta tabela guarda as notificações criadas para os compromissos. Os tipos apresentados abaixo foram conferidos na migração SQL do repositório.

| Coluna | Tipo MySQL confirmado | Nulo? | Regra ou uso |
|---|---|---|---|
| `id` | `BIGINT AUTO_INCREMENT` | Não | Chave primária. |
| `usuario_id` | `BIGINT` | Não | Define a quem pertence a notificação. As consultas filtram por esse valor. |
| `compromisso_id` | `BIGINT` | Não | Compromisso associado. Tem índice único: um lembrete por compromisso. |
| `titulo` | `VARCHAR(255)` | Não | Título exibido na central. |
| `mensagem` | `VARCHAR(512)` | Não | Texto do lembrete. |
| `criada_em` | `DATETIME` | Não | Data e hora em que a notificação foi criada. |
| `lida` | `BOOLEAN` | Não | Começa como `FALSE`; passa para `TRUE` quando o usuário abre a notificação. |
| `removida` | `BOOLEAN` | Não | Começa como `FALSE`; passa para `TRUE` ao remover a notificação. A remoção é lógica. |

### Como a tabela se relaciona com as outras

- `id` é a chave primária da tabela.
- `compromisso_id` tem uma restrição única, então cada compromisso pode ter no máximo uma notificação.
- O índice `(usuario_id, removida, criada_em)` ajuda nas consultas da central de notificações.
- `compromisso_id` aponta para `tamarcado_compromissos(id)`.
- Ao excluir um compromisso, a chave estrangeira também remove as notificações ligadas a ele.
- As consultas filtram as notificações pelo `usuario_id`, mas a migração não cria uma chave estrangeira para esse campo.
- A tabela usa InnoDB e o conjunto de caracteres `utf8mb4`.

O campo `usuario_id` e o campo `removida` são usados no banco, mas não aparecem como propriedades do modelo Java `NotificacaoLembrete`.

**Referências:** [NotificacaoLembrete.java](../tamarcado-backend/src/main/java/com/tamarcado/model/NotificacaoLembrete.java), [JDBCNotificacaoLembreteDAO.java](../tamarcado-backend/src/main/java/com/tamarcado/daos/JDBCNotificacaoLembreteDAO.java), [migração 001](../tamarcado-backend/database/migrations/001_create_tamarcado_notificacoes_lembrete.sql).

## 6. Como as tabelas se conectam

```text
tamarcado_usuarios 1 ─── N tamarcado_compromissos
tamarcado_categorias 1 ─ N tamarcado_compromissos
tamarcado_compromissos 1 ─ 0..1 tamarcado_notificacoes_lembrete
```

- Um usuário pode ter vários compromissos.
- Uma categoria pode aparecer em vários compromissos.
- Cada compromisso pode ter no máximo uma notificação de lembrete, graças à restrição única de `compromisso_id`.
- A migração 000 impede que um compromisso use uma categoria inexistente e também impede excluir uma categoria que ainda esteja em uso.
- A migração 000 configura a exclusão em cascata: quando um usuário é excluído, seus compromissos também são removidos.
- A migração 001 cria a regra para remover as notificações junto com o compromisso.

## 7. Conferência final

As migrações 000 e 001 descrevem as tabelas e os relacionamentos esperados para um banco novo. Antes da entrega final, ainda precisamos executá-las em um banco MySQL vazio de teste e conferir se o resultado corresponde ao que está registrado aqui.
