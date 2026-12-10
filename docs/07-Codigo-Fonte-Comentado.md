# Código-Fonte Comentado - TáMarcado!

**Versão:** 1.0<br>
**Base:** código Java atual do projeto

## 1. Como usar este material

Este guia destaca trechos que explicam a organização do TáMarcado! e decisões importantes. Os comentários focam regras e escolhas que não ficam claras apenas pelos nomes.

## 2. Montagem das dependências

Em [`App.java`](../tamarcado-backend/src/main/java/com/tamarcado/App.java), as implementações JDBC são associadas às interfaces DAO e ligadas aos repositórios e serviços.

```java
// Liga as implementações JDBC aos contratos usados pelos repositórios e serviços.
UsuarioDAO usuarioDAO = new JDBCUsuarioDAO(conexaoBanco);
CompromissoDAO compromissoDAO = new JDBCCompromissoDAO(conexaoBanco);
NotificacaoLembreteDAO notificacaoDAO =
        new JDBCNotificacaoLembreteDAO(conexaoBanco);
CategoriaDAO categoriaDAO = new JDBCCategoriaDAO(conexaoBanco);
```

[`CompromissoDAO.java`](../tamarcado-backend/src/main/java/com/tamarcado/daos/CompromissoDAO.java) define o contrato, e [`JDBCCompromissoDAO.java`](../tamarcado-backend/src/main/java/com/tamarcado/daos/JDBCCompromissoDAO.java) o implementa. Como os consumidores dependem da interface, não precisam conhecer as consultas SQL; isso também demonstra polimorfismo.

## 3. Herança e erros da aplicação

[`ApplicationException.java`](../tamarcado-backend/src/main/java/com/tamarcado/errors/ApplicationException.java) estende `RuntimeException` e associa erros aos códigos HTTP da API, demonstrando herança.

## 4. Vínculo entre compromisso e usuário autenticado

[`CompromissoService.java`](../tamarcado-backend/src/main/java/com/tamarcado/service/CompromissoService.java) valida o usuário da sessão e usa seu ID como proprietário do compromisso.

```java
if (usuarioRepository.buscarPorId(usuarioId) == null) {
    throw ApplicationException.unauthorized("Sessão inválida. Entre novamente.");
}

// O dono do compromisso vem da sessão validada, não do usuarioId enviado na requisição.
novo.setUsuarioId(usuarioId);
return compromissoRepository.salvar(novo);
```

## 5. Antecedência do lembrete

O serviço rejeita lembretes cujo horário já passou; por exemplo, um aviso para cinco minutos antes não é válido se o compromisso começa em quatro minutos.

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

[`JDBCNotificacaoLembreteDAO.java`](../tamarcado-backend/src/main/java/com/tamarcado/daos/JDBCNotificacaoLembreteDAO.java) localiza compromissos no período do lembrete que ainda não têm notificação:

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

O `LEFT JOIN` encontra compromissos sem notificação; a consulta ignora estados encerrados, e a restrição única em `compromisso_id` evita duplicatas.

## 7. Renovação da sessão

[`SessaoUsuario.java`](../tamarcado-backend/src/main/java/com/tamarcado/security/SessaoUsuario.java) invalida a sessão anterior antes de guardar o ID do usuário autenticado.

```java
HttpSession sessaoAnterior = contexto.req().getSession(false);
if (sessaoAnterior != null) {
    // Descarta a sessão anterior antes de associar o novo usuário autenticado.
    sessaoAnterior.invalidate();
}
contexto.sessionAttribute(ATRIBUTO_USUARIO_ID, usuarioId);
```

## 8. Outros arquivos importantes

Outros arquivos relevantes:

| Arquivo | O que você encontra |
|---|---|
| [`Compromisso.java`](../tamarcado-backend/src/main/java/com/tamarcado/model/Compromisso.java) | Guarda os dados do compromisso e controla mudanças de estado |
| [`CompromissoDAO.java`](../tamarcado-backend/src/main/java/com/tamarcado/daos/CompromissoDAO.java) | Define as operações de persistência |
| [`JDBCCompromissoDAO.java`](../tamarcado-backend/src/main/java/com/tamarcado/daos/JDBCCompromissoDAO.java) | Executa as operações com JDBC |
| [`CompromissoRepository.java`](../tamarcado-backend/src/main/java/com/tamarcado/repositories/CompromissoRepository.java) | Encaminha as operações entre o serviço e o DAO |
| [`CompromissoController.java`](../tamarcado-backend/src/main/java/com/tamarcado/controller/CompromissoController.java) | Recebe os pedidos HTTP sobre compromissos |
| [`ApplicationException.java`](../tamarcado-backend/src/main/java/com/tamarcado/errors/ApplicationException.java) | Mostra a herança a partir de `RuntimeException` |

## 9. Código-fonte no relatório consolidado

O PDF consolidado inclui, em apêndice, os arquivos Java do back-end e dos testes, os scripts SQL de migração e os arquivos JavaScript, JSX e CSS do front-end. Entre eles, [`App.java`](../tamarcado-backend/src/main/java/com/tamarcado/App.java), [`CompromissoDAO.java`](../tamarcado-backend/src/main/java/com/tamarcado/daos/CompromissoDAO.java), [`Compromisso.java`](../tamarcado-backend/src/main/java/com/tamarcado/model/Compromisso.java), [`CompromissoService.java`](../tamarcado-backend/src/main/java/com/tamarcado/service/CompromissoService.java), [`ApplicationException.java`](../tamarcado-backend/src/main/java/com/tamarcado/errors/ApplicationException.java) e [`CompromissoTest.java`](../tamarcado-backend/src/test/java/com/tamarcado/model/CompromissoTest.java) ilustram composição de dependências, interfaces, regras do domínio, herança e testes. Antes de compartilhar a entrega, confira que arquivos `.env`, senhas, tokens ou dados pessoais não foram incluídos.
