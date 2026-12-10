# Manual de Operação - TáMarcado!

**Versão:** 1.0<br>
**Público:** pessoas que usam o TáMarcado! pelo navegador

## 1. Abrir o sistema

Com o back-end e o front-end ativos:

1. Abra no navegador o endereço local informado pelo Vite. Na configuração padrão, é `http://localhost:5173`.
2. A tela de acesso aparece. Se já existir uma sessão válida, o sistema abre a agenda.

## 2. Criar uma conta

### Com e-mail e senha

Selecione **Criar conta**, informe nome, e-mail e senha e confirme. Depois, entre com esses dados.

### Com Google

Selecione **Criar conta**, escolha **Google** e conclua o cadastro. O ID de cliente precisa estar configurado no front-end e no back-end.

## 3. Entrar e sair

Entre com e-mail e senha ou selecione **Google** e escolha a conta cadastrada.

Para encerrar a sessão, selecione **Sair** na barra superior. Você voltará à tela de acesso.

## 4. Criar um compromisso

Selecione **Novo compromisso**, informe o título e, se quiser, a descrição. Escolha a categoria, a data e os horários; defina o lembrete ou selecione **Sem lembrete** e confirme em **Criar compromisso**.

No campo de lembrete, escolha **Sem lembrete** ou selecione um aviso para 5, 10, 15, 30 ou 60 minutos antes. O início precisa estar no futuro, e o horário de fim deve ser posterior ao início.

Se houver feriado nacional na data e a BrasilAPI estiver disponível, o sistema exibirá um aviso.

## 5. Consultar e alterar compromissos

### Consultar a agenda

Selecione **Ver compromissos**. A lista aparece por data e horário; escolha um item para ver os detalhes.

### Editar

Nos detalhes, selecione **Editar**, altere os campos e escolha **Salvar alterações**.

O sistema não permite editar compromissos que já foram cancelados ou concluídos.

### Cancelar ou concluir

Nos detalhes, selecione **Cancelar** ou **Concluir** e confira o estado atualizado.

Depois de concluir um compromisso, você não poderá cancelá-lo. Da mesma forma, um compromisso cancelado não pode ser concluído.

### Excluir

Nos detalhes, selecione **Excluir** e confirme. A exclusão é permanente; as notificações associadas também são removidas pelo banco.

## 6. Consultar notificações

Na barra superior, selecione **Notificações**. Abra um lembrete para ver o compromisso relacionado; use **Marcar como aberta** ou **Remover** para gerenciá-lo.

O servidor procura novos lembretes a cada 15 segundos, aproximadamente, e a tela atualiza a lista nesse mesmo intervalo.

Se quiser receber avisos do navegador, permita as notificações quando aparecer o pedido de autorização. Se preferir bloqueá-las, você ainda poderá consultar os lembretes pela central.

## 7. Informações sobre feriados

Ao escolher a data de início, o sistema consulta a BrasilAPI. Se o serviço estiver indisponível, o feriado pode não aparecer, mas o cadastro continua.

## 8. Estados dos compromissos

| Estado | Significado |
|---|---|
| `AGENDADO` | O compromisso foi criado e está ativo |
| `ALTERADO` | As informações do compromisso foram modificadas |
| `CANCELADO` | O compromisso foi cancelado |
| `CONCLUIDO` | O compromisso foi marcado como concluído |

## 9. Mensagens e problemas comuns

| O que acontece | O que fazer |
|---|---|
| A tela fica verificando a sessão | Confirme que o back-end está ativo e tente recarregar a página |
| Não aparecem categorias | Peça ao responsável pela instalação para conferir os dados da tabela de categorias |
| O compromisso não é salvo | Confira os campos obrigatórios, as datas e a categoria selecionada |
| O lembrete não aparece | Confirme que há uma sessão válida, que o compromisso não foi cancelado ou concluído e que o servidor está ativo |
| O alerta do navegador não aparece | Confira a permissão de notificações do site; use a central como alternativa |
| Um feriado não é mostrado | A consulta depende da BrasilAPI e pode estar temporariamente indisponível |
| A sessão expirou | Entre novamente com a conta cadastrada |

## 10. Uso responsável dos dados

Use apenas contas autorizadas e não compartilhe credenciais. Os compromissos ficam associados à conta conectada.
