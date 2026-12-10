# Dicionário de Dados - TáMarcado!

**Versão:** 1.0<br>
**Base:** modelos Java, comandos JDBC e migrações SQL do repositório

## 1. Como ler este documento

Este dicionário relaciona as tabelas do banco aos modelos e às regras do sistema. As migrações `000` e `001` definem o esquema para bancos novos; `CREATE TABLE IF NOT EXISTS` não altera tabelas existentes, portanto confira o esquema antes de aplicá-las.

## 2. Tabela `tamarcado_usuarios`

Armazena contas, autenticação e preferências de lembrete.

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

- A senha é transformada em hash e removida do objeto; a senha original não é armazenada.
- `senhaHash` e `googleSub` não são incluídos nas respostas JSON. Contas Google podem não ter senha local.

**Referências:** [Usuario.java](../tamarcado-backend/src/main/java/com/tamarcado/model/Usuario.java), [UsuarioService.java](../tamarcado-backend/src/main/java/com/tamarcado/service/UsuarioService.java), [JDBCUsuarioDAO.java](../tamarcado-backend/src/main/java/com/tamarcado/daos/JDBCUsuarioDAO.java), [migração 000](../tamarcado-backend/database/migrations/000_create_core_tables.sql).

## 3. Tabela `tamarcado_categorias`

Armazena as categorias usadas ao criar ou editar compromissos. A migração inicial inclui cinco opções.

| Coluna no banco | Campo relacionado | Tipo MySQL | Regra observada | Observação |
|---|---|---|---|---|
| `id` | `Categoria.id` | `BIGINT AUTO_INCREMENT` | Usado para buscar a categoria | Identificador gerado pelo banco. |
| `nome` | `Categoria.nome` | `VARCHAR(100)` | Obrigatório e único | A lista é ordenada pelo nome. Valores iniciais: Estudos, Pessoal, Saúde, Trabalho e Outros. |

O serviço valida a categoria, e a chave estrangeira impede vínculos com categorias inexistentes.

**Referências:** [Categoria.java](../tamarcado-backend/src/main/java/com/tamarcado/model/Categoria.java), [JDBCCategoriaDAO.java](../tamarcado-backend/src/main/java/com/tamarcado/daos/JDBCCategoriaDAO.java), [CompromissoService.java](../tamarcado-backend/src/main/java/com/tamarcado/service/CompromissoService.java), [migração 000](../tamarcado-backend/database/migrations/000_create_core_tables.sql).

## 4. Tabela `tamarcado_compromissos`

Armazena compromissos associados a um usuário.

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

Armazena lembretes vinculados aos compromissos; tipos e regras foram conferidos na migração SQL.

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

- `id` é a chave primária; `compromisso_id` é único e referencia `tamarcado_compromissos(id)`, permitindo um lembrete por compromisso.
- O índice `(usuario_id, removida, criada_em)` otimiza a consulta da central.
- Excluir um compromisso remove seu lembrete. As consultas filtram por `usuario_id`, sem chave estrangeira para esse campo.
- A tabela usa InnoDB e `utf8mb4`.

O campo `usuario_id` e o campo `removida` são usados no banco, mas não aparecem como propriedades do modelo Java `NotificacaoLembrete`.

**Referências:** [NotificacaoLembrete.java](../tamarcado-backend/src/main/java/com/tamarcado/model/NotificacaoLembrete.java), [JDBCNotificacaoLembreteDAO.java](../tamarcado-backend/src/main/java/com/tamarcado/daos/JDBCNotificacaoLembreteDAO.java), [migração 001](../tamarcado-backend/database/migrations/001_create_tamarcado_notificacoes_lembrete.sql).

## 6. Como as tabelas se conectam

```text
tamarcado_usuarios 1 ─── N tamarcado_compromissos
tamarcado_categorias 1 ─ N tamarcado_compromissos
tamarcado_compromissos 1 ─ 0..1 tamarcado_notificacoes_lembrete
```

- Um usuário pode ter vários compromissos; uma categoria pode ser usada por vários compromissos.
- Cada compromisso pode ter no máximo uma notificação.
- As chaves estrangeiras impedem categorias inexistentes e removem compromissos e notificações em cascata ao excluir o usuário ou compromisso.

## 7. Conferência final

As migrações 000 e 001 foram testadas em MySQL 8.4 temporário; tabelas, categorias, chaves estrangeiras e exclusões em cascata foram conferidas.
