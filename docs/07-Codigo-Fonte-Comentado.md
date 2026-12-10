# Código-Fonte Comentado - TáMarcado!

**Versão:** 1.0<br>
**Base:** código Java atual do projeto

## 1. Como usar este material

A ideia deste guia é apresentar algumas partes importantes do TáMarcado! sem exigir que você entenda todo o código de uma vez. Os trechos escolhidos mostram como o sistema foi organizado e explicam decisões que talvez não fiquem claras à primeira vista.

Não comentei cada linha, porque nomes como `listarCompromissos` já dizem o que o método faz. Os comentários aparecem onde ajudam a entender uma regra ou o motivo de uma escolha.

## 2. Montagem das dependências

O ponto de partida é [`App.java`](../tamarcado-backend/src/main/java/com/tamarcado/App.java). É nele que os principais objetos são criados e ligados: as classes JDBC, que acessam o banco de dados, são associadas às interfaces DAO, que definem as operações de acesso aos dados. Depois, essa estrutura é passada aos repositórios e serviços que a utilizam.

```java
// Liga as implementações JDBC aos contratos usados pelos repositórios e serviços.
UsuarioDAO usuarioDAO = new JDBCUsuarioDAO(conexaoBanco);
CompromissoDAO compromissoDAO = new JDBCCompromissoDAO(conexaoBanco);
NotificacaoLembreteDAO notificacaoDAO =
        new JDBCNotificacaoLembreteDAO(conexaoBanco);
CategoriaDAO categoriaDAO = new JDBCCategoriaDAO(conexaoBanco);
```

Aqui aparecem alguns conceitos de POO na prática. [`CompromissoDAO.java`](../tamarcado-backend/src/main/java/com/tamarcado/daos/CompromissoDAO.java) define o que o acesso aos compromissos precisa oferecer; [`JDBCCompromissoDAO.java`](../tamarcado-backend/src/main/java/com/tamarcado/daos/JDBCCompromissoDAO.java) implementa essas operações usando MySQL. Como o repositório trabalha com a interface, ele não precisa conhecer os detalhes de cada consulta ao banco.

A declaração `JDBCCompromissoDAO implements CompromissoDAO` mostra essa relação. Mesmo que o objeto criado seja da classe JDBC, outras partes do sistema podem usá-lo pelo tipo mais geral, `CompromissoDAO`. Essa é uma forma de aplicar polimorfismo no projeto.

## 3. Herança e erros da aplicação

O projeto também tem uma exceção própria: [`ApplicationException.java`](../tamarcado-backend/src/main/java/com/tamarcado/errors/ApplicationException.java). Ela estende `RuntimeException` e guarda o tipo de erro que a API usa para escolher a resposta HTTP adequada.

Na declaração `ApplicationException extends RuntimeException`, `extends` indica herança. A classe continua sendo uma exceção Java, mas também carrega o tipo de erro que o projeto precisa para preparar a resposta adequada.

## 4. Vínculo entre compromisso e usuário autenticado

Em [`CompromissoService.java`](../tamarcado-backend/src/main/java/com/tamarcado/service/CompromissoService.java), o serviço confere se o usuário da sessão existe antes de salvar o compromisso. O ID associado ao compromisso vem dessa sessão validada, não de um valor enviado no corpo da requisição.

```java
if (usuarioRepository.buscarPorId(usuarioId) == null) {
    throw ApplicationException.unauthorized("Sessão inválida. Entre novamente.");
}

// O dono do compromisso vem da sessão validada, não do usuarioId enviado na requisição.
novo.setUsuarioId(usuarioId);
return compromissoRepository.salvar(novo);
```

Assim, quem faz a requisição não consegue escolher outra conta para ser dona do compromisso.

## 5. Antecedência do lembrete

O serviço também verifica se ainda haverá tempo para enviar o lembrete. Por exemplo, se o compromisso começa em quatro minutos, não faz sentido aceitar um lembrete configurado para cinco minutos antes: esse horário já passou.

```java
private void validarTempoAntecedencia(
        LocalDateTime inicio,
        int antecedenciaMinutos
) {
    // Não permite salvar o compromisso se o horário do lembrete já passou.
    if (antecedenciaMinutos > 0
            && !inicio.isAfter(LocalDateTime.now().plusMinutes(antecedenciaMinutos))) {
        throw ApplicationException.badRequest(
                "O início precisa estar depois do horário do lembrete. "
                + "Escolha uma antecedência menor ou um horário mais distante."
        );
    }
}
```

## 6. Criação das notificações

O trecho de [`JDBCNotificacaoLembreteDAO.java`](../tamarcado-backend/src/main/java/com/tamarcado/daos/JDBCNotificacaoLembreteDAO.java) mostra como o sistema encontra compromissos que já estão no período do lembrete e ainda não têm uma notificação:

```java
// Evita duplicar lembretes e não cria notificações para compromissos encerrados.
String sql = "INSERT INTO tamarcado_notificacoes_lembrete "
           + "(usuario_id, compromisso_id, titulo, mensagem, criada_em, lida, removida) "
           + "SELECT c.usuario_id, c.id, c.titulo, "
           + "CONCAT('Seu compromisso começa em ', DATE_FORMAT(c.data_hora_inicio, '%d/%m/%Y às %H:%i'), '.') , "
           + "?, FALSE, FALSE "
           + "FROM tamarcado_compromissos c "
           + "LEFT JOIN tamarcado_notificacoes_lembrete n ON n.compromisso_id = c.id "
           + "WHERE n.id IS NULL "
           + "AND c.status NOT IN ('CANCELADO', 'CONCLUIDO') "
           + "AND c.lembrete_antecedencia_minutos > 0 "
           + "AND c.data_hora_inicio > ? "
           + "AND c.data_hora_inicio <= DATE_ADD(?, INTERVAL c.lembrete_antecedencia_minutos MINUTE)";
```

O `LEFT JOIN` permite localizar compromissos sem notificação. A consulta também ignora os que foram cancelados ou concluídos. Por fim, uma restrição única na coluna `compromisso_id` reforça a regra de que cada compromisso pode ter, no máximo, uma notificação.

## 7. Renovação da sessão

Em [`SessaoUsuario.java`](../tamarcado-backend/src/main/java/com/tamarcado/security/SessaoUsuario.java), o sistema procura uma sessão anterior e a encerra, se existir. Depois, guarda na sessão o ID do usuário que acabou de ser autenticado.

```java
HttpSession sessaoAnterior = contexto.req().getSession(false);
if (sessaoAnterior != null) {
    // Descarta a sessão anterior antes de associar o novo usuário autenticado.
    sessaoAnterior.invalidate();
}
contexto.sessionAttribute(ATRIBUTO_USUARIO_ID, usuarioId);
```

## 8. Outros arquivos importantes

Se quiser acompanhar outros pontos do fluxo, estes arquivos também ajudam:

| Arquivo | O que você encontra |
|---|---|
| [`Compromisso.java`](../tamarcado-backend/src/main/java/com/tamarcado/model/Compromisso.java) | Guarda os dados do compromisso e controla mudanças de estado |
| [`CompromissoDAO.java`](../tamarcado-backend/src/main/java/com/tamarcado/daos/CompromissoDAO.java) | Define as operações de persistência |
| [`JDBCCompromissoDAO.java`](../tamarcado-backend/src/main/java/com/tamarcado/daos/JDBCCompromissoDAO.java) | Executa as operações com JDBC |
| [`CompromissoRepository.java`](../tamarcado-backend/src/main/java/com/tamarcado/repositories/CompromissoRepository.java) | Encaminha as operações entre o serviço e o DAO |
| [`CompromissoController.java`](../tamarcado-backend/src/main/java/com/tamarcado/controller/CompromissoController.java) | Recebe os pedidos HTTP sobre compromissos |
| [`ApplicationException.java`](../tamarcado-backend/src/main/java/com/tamarcado/errors/ApplicationException.java) | Mostra a herança a partir de `RuntimeException` |

## 9. Para anexar ao relatório em PDF

Este guia ajuda a explicar alguns trechos, mas não substitui o código-fonte comentado solicitado no trabalho. Na montagem do PDF, você pode usá-lo como introdução e colocar os arquivos Java comentados em um apêndice. Antes de anexar qualquer código, confira se não há arquivos `.env`, senhas, tokens ou dados pessoais.
