# Manual de Operação - TáMarcado!

**Versão:** 1.0<br>
**Público:** pessoas que usam o TáMarcado! pelo navegador

## 1. Abrir o sistema

Antes de abrir a tela, confira se o back-end e o front-end estão em execução. Depois:

1. Abra no navegador o endereço local informado pelo Vite. Na configuração padrão, é `http://localhost:5173`.
2. A tela de acesso aparece. Se já existir uma sessão válida, o sistema abre a agenda.

## 2. Criar uma conta

### Com e-mail e senha

1. Na tela de acesso, selecione **Criar conta**.
2. Informe nome, e-mail e senha.
3. Selecione **Criar minha conta**.
4. Após a confirmação, use o e-mail e a senha para entrar.

### Com Google

1. Selecione **Criar conta**.
2. Escolha **Google**.
3. Conecte a conta Google.
4. Conclua o cadastro.

Para usar o Google, quem instalou o sistema precisa configurar o ID de cliente no front-end e no back-end.

## 3. Entrar e sair

Se você usa e-mail e senha:

1. Informe o e-mail e a senha cadastrados.
2. Selecione **Entrar na minha conta**.

Se preferir o Google:

1. Escolha **Google**.
2. Selecione a conta cadastrada.

Para encerrar a sessão, selecione **Sair** na barra superior. Você voltará à tela de acesso.

## 4. Criar um compromisso

1. Na página inicial, selecione **Novo compromisso**.
2. Informe o título.
3. Se desejar, preencha a descrição.
4. Escolha uma categoria.
5. Escolha a data e o horário de início e fim.
6. Escolha quando deseja receber o lembrete ou selecione **Sem lembrete**.
7. Selecione **Criar compromisso**.

No campo de lembrete, escolha **Sem lembrete** ou selecione um aviso para 5, 10, 15, 30 ou 60 minutos antes. O início precisa estar no futuro, e o horário de fim deve ser posterior ao início.

Se a data escolhida tiver um feriado nacional e a BrasilAPI estiver disponível, você verá um aviso.

## 5. Consultar e alterar compromissos

### Consultar a agenda

1. Na página inicial, selecione **Ver compromissos**.
2. Confira a lista, que aparece em ordem de data e horário.
3. Selecione um compromisso para abrir seus detalhes.

### Editar

1. Abra os detalhes do compromisso.
2. Selecione **Editar**.
3. Altere os campos desejados.
4. Selecione **Salvar alterações**.

O sistema não permite editar compromissos que já foram cancelados ou concluídos.

### Cancelar ou concluir

1. Abra os detalhes.
2. Selecione **Cancelar** ou **Concluir**.
3. Confira o novo estado na tela ou na lista.

Depois de concluir um compromisso, você não poderá cancelá-lo. Da mesma forma, um compromisso cancelado não pode ser concluído.

### Excluir

1. Abra os detalhes do compromisso.
2. Selecione **Excluir**.
3. Confirme a ação na janela exibida.

A exclusão é permanente. No banco preparado pelas migrações do projeto, as notificações ligadas ao compromisso também são removidas automaticamente.

## 6. Consultar notificações

1. Selecione **Notificações** na barra superior.
2. A central lista os lembretes disponíveis.
3. Selecione um item para abrir o compromisso relacionado.
4. Use **Marcar como aberta** para atualizar o estado.
5. Use **Remover** para retirar a notificação da central.

O servidor procura novos lembretes a cada 15 segundos, aproximadamente, e a tela atualiza a lista nesse mesmo intervalo.

Se quiser receber avisos do navegador, permita as notificações quando aparecer o pedido de autorização. Se preferir bloqueá-las, você ainda poderá consultar os lembretes pela central.

## 7. Informações sobre feriados

Quando você escolhe a data de início, o sistema consulta a BrasilAPI e mostra os feriados nacionais encontrados para aquele dia.

Essa consulta depende de um serviço externo. Se ele estiver indisponível, o feriado pode não aparecer, mas você ainda poderá continuar o cadastro.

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

Use apenas a sua conta ou uma conta que você tenha autorização para acessar. Não compartilhe senhas nem outros dados de acesso. Os compromissos ficam associados à conta conectada.
