# Planejamento e Relatório de Testes - TáMarcado!

**Versão:** 1.0<br>
**Data da execução registrada:** 09/12/2026

## 1. Objetivo

Este documento registra os testes, seus resultados e as pendências. Foram verificados regras do back-end, cliente HTTP, fluxos principais com MySQL temporário e login Google, confirmado pela usuária em 09/12/2026.

## 2. Ambiente de teste

| Item | Configuração |
|---|---|
| Back-end | Java 17 e Maven |
| Testes do back-end | JUnit 5 e Javalin Test Tools |
| Front-end | React e Vite |
| Testes do front-end | Vitest |
| Lint do front-end | ESLint |
| Banco de dados da aplicação | MySQL |
| Serviços externos | Google Identity e BrasilAPI |

Os testes HTTP usam um servidor Javalin temporário e não substituem a validação integrada com MySQL.

## 3. Tipos de teste

- **Teste unitário:** verifica uma classe ou regra sem depender do sistema inteiro.
- **Teste de serviço:** confere as regras de negócio usando repositórios de teste.
- **Teste HTTP:** verifica as respostas das rotas da API.
- **Teste de interface:** percorre as telas e as ações como uma pessoa usuária faria.
- **Build:** prepara o front-end para publicação e ajuda a encontrar erros de compilação.
- **Lint:** procura problemas e verifica padrões de qualidade no código do front-end.

## 4. Casos de teste automatizados

### 4.1 Modelo `Compromisso`

| ID | O que verificar | Resultado esperado | Resultado |
|---|---|---|---|
| MOD-01 | Validar um compromisso com dados e horário válidos | A validação termina sem erro | Aprovado |
| MOD-02 | Informar título vazio, fim igual ao início ou início nulo | A validação lança erro | Aprovado |
| MOD-03 | Alterar compromisso válido | Título é atualizado e status muda para ALTERADO | Aprovado |
| MOD-04 | Cancelar compromisso | Status muda para CANCELADO; não pode ser alterado ou cancelado novamente | Aprovado |
| MOD-05 | Concluir compromisso | Status muda para CONCLUIDO; não pode ser alterado, cancelado ou concluído novamente | Aprovado |
| MOD-06 | Tentar concluir um compromisso cancelado | A operação é recusada | Aprovado |

**Arquivo:** `tamarcado-backend/src/test/java/com/tamarcado/model/CompromissoTest.java`

### 4.2 Serviço de compromissos

| ID | O que verificar | Resultado esperado | Resultado |
|---|---|---|---|
| SRV-01 | Criar compromisso com outro usuário informado no pedido | O sistema usa o usuário autenticado | Aprovado |
| SRV-02 | Enviar antecedência negativa | O sistema recusa o pedido antes de acessar os repositórios | Aprovado |
| SRV-03 | Escolher lembrete que ocorreria antes do cadastro | O sistema recusa o pedido e não salva | Aprovado |
| SRV-04 | Tentar alterar compromisso de outro usuário | O sistema informa que o compromisso não foi encontrado para aquele usuário | Aprovado |

**Arquivo:** `tamarcado-backend/src/test/java/com/tamarcado/service/CompromissoServiceTest.java`

### 4.3 Rotas HTTP

| ID | O que verificar | Resultado esperado | Resultado |
|---|---|---|---|
| HTTP-01 | Consultar compromissos sem sessão | Resposta HTTP 401 com mensagem em JSON | Aprovado |
| HTTP-02 | Enviar e receber datas no formato usado pelo front-end | Resposta HTTP 200 com as datas no formato esperado | Aprovado |

**Arquivo:** `tamarcado-backend/src/test/java/com/tamarcado/controller/CompromissoHttpTest.java`

### 4.4 OpenAPI e Swagger

| ID | O que verificar | Resultado esperado | Resultado |
|---|---|---|---|
| API-01 | Consultar `/openapi` e `/swagger` | OpenAPI retorna 200 com informações da API e Swagger retorna 200 com HTML | Aprovado |

**Arquivo:** `tamarcado-backend/src/test/java/com/tamarcado/AppOpenApiTest.java`

### 4.5 Cliente HTTP do front-end

| ID | O que verificar | Resultado esperado | Resultado |
|---|---|---|---|
| FE-01 | Entrar com uma conta local | O cliente envia a requisição com credenciais de sessão e devolve o usuário | Aprovado |
| FE-02 | Consultar sessão sem estar autenticado | O erro preserva o status HTTP e a mensagem retornados pela API | Aprovado |

**Arquivo:** `tamarcado-frontend/src/services/api.test.js`

### 4.6 Indisponibilidade da BrasilAPI

| ID | O que verificar | Resultado esperado | Resultado |
|---|---|---|---|
| FER-01 | Simular uma conexão recusada ao serviço externo e consultar a rota de feriados | A API responde HTTP 500 com mensagem clara, sem tratar a falha como ausência de feriados | Aprovado |

**Arquivo:** `tamarcado-backend/src/test/java/com/tamarcado/gateway/FeriadoGatewayTest.java`

## 5. Como executar os testes automatizados

### Testes do back-end

No PowerShell, na pasta do projeto:

```powershell
mvn -f tamarcado-backend\pom.xml test
```

### Build do front-end

```powershell
npm --prefix tamarcado-frontend run build
```

### Testes do front-end

```powershell
npm --prefix tamarcado-frontend test
```

### Lint do front-end

```powershell
npm --prefix tamarcado-frontend run lint
```

## 6. Relatório dos resultados

### Back-end

**Comando executado:** `mvn -f tamarcado-backend\pom.xml test`<br>
**Resultado:** aprovado<br>
**Resumo:** 14 testes executados, 0 falhas, 0 erros e 0 testes ignorados.

| Grupo | Testes | Resultado |
|---|---:|---|
| `CompromissoTest` | 6 | Aprovado |
| `CompromissoServiceTest` | 4 | Aprovado |
| `CompromissoHttpTest` | 2 | Aprovado |
| `FeriadoGatewayTest` | 1 | Aprovado |
| `AppOpenApiTest` | 1 | Aprovado |

### Front-end

Build e lint aprovados; os dois testes passaram. Na validação isolada, `npm ci`, lint, build e testes passaram, e a página inicial do Vite respondeu HTTP 200. **Resultado: 4 verificações aprovadas, nenhuma falha.**

### Migrações em MySQL

As migrações `000` e `001` foram executadas em um banco MySQL 8.4 novo. As quatro tabelas, cinco categorias, chaves estrangeiras e exclusões em cascata foram conferidas: excluir compromisso remove sua notificação; excluir usuário remove seus compromissos e notificações. **Resultado: aprovado.**

### Integração da aplicação com MySQL

Com as migrações aplicadas em um MySQL 8.4 temporário, verificamos Swagger, categorias, cadastro, login, sessão, operações de compromissos e logout; os principais fluxos também passaram pela interface. Uma primeira execução sem dependências Maven no classpath falhou com `NoClassDefFoundError: io/javalin/json/JsonMapper`; com o classpath correto, o servidor iniciou. **Resultado: fluxos locais aprovados.** Os dados e servidores temporários foram removidos ao final.

### Casos adicionais da API

- **Isolamento entre contas:** cada conta viu apenas seus compromissos e notificações; acessar o compromisso alheio retornou HTTP 404.
- **Entrada inválida:** um título inválido foi rejeitado com HTTP 400; uma data inválida na consulta de feriados também retornou HTTP 400.
- **Lembretes e notificações:** o agendador criou um lembrete; consultar, marcar como lido e remover a notificação funcionaram.
- **BrasilAPI:** a consulta de 01/01/2026 retornou o feriado esperado com HTTP 200.
- **Google:** os Client IDs locais do front-end e back-end coincidem; uma chamada sem token retornou HTTP 400, indicando que a configuração foi reconhecida. A usuária confirmou o login em 09/12/2026. Nenhuma senha ou token foi registrado.
- **Inicialização pelo VS Code:** em 09/12/2026, a usuária iniciou o perfil `TáMarcado - Backend`. O servidor iniciou, mas o banco remoto recusou a autenticação. Com autorização da usuária, a configuração local foi apontada para o MySQL Docker usado nos testes e o perfil foi iniciado novamente. A sessão de depuração permaneceu ativa, `/swagger` e `/openapi` responderam HTTP 200 e a rota de categorias retornou cinco registros do banco.

## 7. Ações corretivas e pendências

| ID | Ação | Situação |
|---|---|---|
| COR-01 | Inicializar os campos do formulário a partir do compromisso selecionado, sem copiar os dados em um efeito | Concluída |
| COR-02 | Mostrar os feriados da data selecionada e informar quando a consulta externa falhar | Concluída |
| COR-03 | Remover atualização síncrona de estado no efeito de consulta de feriados e executar lint, build e testes novamente | Concluída |
| COR-04 | Executar as migrações 000 e 001 em um banco MySQL vazio de teste e conferir as tabelas, categorias e cascatas | Concluída |
| COR-05 | Testar login Google com credencial configurada | Concluída: configuração conferida e login real confirmado pela usuária em 09/12/2026 |
| COR-06 | Testar lembretes, notificações, isolamento entre contas, feriados e falha do serviço externo | Concluída; indisponibilidade da BrasilAPI simulada em teste automatizado |
| COR-07 | Conferir o lançamento padrão pelo VS Code | Concluída com MySQL Docker local: perfil iniciado pela usuária, sessão ativa, Swagger e OpenAPI acessíveis e categorias consultadas. O banco remoto recusou a autenticação e não foi corrigido |
| COR-08 | Avaliar os avisos de dependências exibidos pelo npm ao instalar o Vitest | Concluída: `npm audit fix` aplicou atualizações compatíveis e `npm audit` passou a indicar zero vulnerabilidades |

As correções no formulário evitaram atualizações síncronas de estado em efeitos do React. Depois delas, lint, build, testes do front-end e verificação HTTP passaram.

## 8. Roteiro de testes manuais

O roteiro distingue verificações aprovadas das que ainda dependem de ambiente e configuração válidos.

| ID | Passo | Resultado esperado | Situação |
|---|---|---|---|
| MAN-00 | Criar um banco MySQL vazio de teste e executar as migrações 000 e 001 na ordem indicada | As tabelas e categorias padrão são criadas, com as chaves em cascata configuradas | Aprovado |
| MAN-01 | Criar uma conta local com dados válidos | O sistema confirma o cadastro | Aprovado na interface |
| MAN-02 | Entrar com a conta criada e depois sair | A agenda aparece; ao sair, volta-se à tela de login | Aprovado na interface |
| MAN-03 | Criar compromisso com categoria, datas futuras e lembrete válido | O compromisso aparece na lista | Aprovado na interface |
| MAN-04 | Tentar criar compromisso com dados inválidos | O pedido é recusado e a API informa o erro | Aprovado pela API: entrada inválida retornou HTTP 400 |
| MAN-05 | Editar, cancelar e concluir compromissos | Cada ação atualiza o status ou os dados como esperado | Aprovado pela API; conclusão também aprovada na interface |
| MAN-06 | Excluir compromisso e confirmar a ação | O compromisso deixa de aparecer na agenda | Aprovado pela API |
| MAN-07 | Consultar a central de notificações | São exibidas notificações da sessão atual | Aprovado pela API; isolamento entre contas também conferido |
| MAN-08 | Marcar e remover uma notificação | O estado ou a lista é atualizado | Aprovado pela API |
| MAN-09 | Escolher uma data com feriado nacional | O sistema mostra o nome do feriado quando a API responde | Aprovado pela consulta à BrasilAPI em 01/01/2026; falhas de conexão da interface não foram simuladas |
| MAN-10 | Repetir os principais fluxos com outra conta | Cada usuário vê somente seus próprios dados | Aprovado pela API: compromissos e notificações ficaram isolados |
| MAN-11 | Entrar com Google | O fluxo funciona com a credencial configurada | Aprovado: a usuária confirmou o login em 09/12/2026 |
| MAN-12 | Iniciar o back-end com o banco de teste e consultar `/swagger` e `/openapi` | As duas rotas respondem com HTTP 200 | Aprovado: `/swagger` respondeu HTTP 200 e `/openapi` passou no teste automatizado |
| MAN-13 | Simular indisponibilidade da BrasilAPI ao consultar feriados | A API informa erro HTTP 500, sem retornar lista vazia como se a consulta tivesse sido bem-sucedida | Aprovado por teste automatizado |

## 9. Conclusão

Os 14 testes do back-end e os 2 do front-end passaram. Também foram validados build, lint, migrações e principais fluxos locais, incluindo login Google. A execução integrada usou MySQL Docker; a autenticação no banco remoto permanece sem validação. O encerramento depende das pendências deste relatório.
