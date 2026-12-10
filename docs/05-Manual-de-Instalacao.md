# Manual de Instalação e Integração - TáMarcado!

**Versão:** 1.0<br>
**Ambiente descrito:** execução local para desenvolvimento e demonstração

## 1. O que você precisa ter instalado

Antes de iniciar, veja se estas ferramentas já estão instaladas:

- Java 17;
- Maven;
- Node.js e npm em versões compatíveis com o Vite do projeto;
- MySQL;
- Visual Studio Code com suporte a Java, se for usar a configuração de inicialização incluída;
- navegador atualizado.

## 2. Primeiro, prepare o banco de dados

O primeiro passo é preparar o banco. O repositório já traz as migrações para criar as tabelas principais e inserir algumas categorias iniciais. A aplicação espera, por padrão, um banco chamado `tamarcado`; crie esse banco ou selecione-o antes de executar os scripts.

Os arquivos ficam em `tamarcado-backend/database/migrations`.

Se ainda não criou o banco, abra o MySQL Workbench e execute:

```sql
CREATE DATABASE IF NOT EXISTS tamarcado
    CHARACTER SET utf8mb4;
USE tamarcado;
```

Para preparar um banco novo e vazio, execute cada arquivo SQL uma única vez e nesta ordem:

1. `000_create_core_tables.sql` cria usuários, categorias e compromissos, configura as chaves estrangeiras e insere as categorias iniciais: Estudos, Pessoal, Saúde, Trabalho e Outros.
2. `001_create_tamarcado_notificacoes_lembrete.sql` cria a tabela de notificações e sua chave em cascata para compromissos.

Conecte-se ao servidor no MySQL Workbench, rode primeiro o comando para criar o banco e depois abra os dois arquivos por **File > Open SQL Script**. Antes de executar cada um, confira se o schema selecionado é `tamarcado` e siga a ordem da lista. O Java não executa as migrações sozinho.

Este roteiro foi feito somente para um banco novo e vazio. Não use esses scripts para atualizar um banco que já tenha tabelas ou dados: `CREATE TABLE IF NOT EXISTS` não altera a estrutura de tabelas existentes. As migrações criam as tabelas, mas não criam o próprio banco `tamarcado`; esse é o motivo do comando inicial.

## 3. Configurar o back-end

O back-end precisa das informações do seu ambiente para se conectar ao MySQL. Na pasta principal do projeto, crie o arquivo local de configuração a partir do exemplo:

```powershell
if (-not (Test-Path tamarcado-backend\.env)) {
    Copy-Item tamarcado-backend\.env.example tamarcado-backend\.env
}
```

Depois, abra `tamarcado-backend/.env` e troque os valores de exemplo pelos seus:

```dotenv
DB_URL=jdbc:mysql://localhost:3306/tamarcado
DB_USER=seu_usuario_do_mysql
DB_PASSWORD=sua_senha_do_mysql
GOOGLE_CLIENT_ID=
SERVER_PORT=8080
```

Use os dados corretos da sua máquina. Não compartilhe nem envie o `.env` ao GitHub: ele guarda configurações locais e já é ignorado pelo Git.

Nos testes locais, usamos um contêiner MySQL acessível apenas na própria máquina, com um banco de teste separado do banco remoto. A conta sem senha usada nesse ambiente de teste não é adequada para produção ou para um banco acessível pela rede.

Para cadastrar ou entrar com Google, preencha `GOOGLE_CLIENT_ID`. Se for usar apenas o login local, pode deixá-lo vazio.

## 4. Configurar o front-end

Se também quiser testar o login com Google pela interface, crie `tamarcado-frontend/.env` e informe o ID de cliente:

```dotenv
VITE_GOOGLE_CLIENT_ID=seu_client_id_google
```

O ID precisa ser o mesmo no front-end e no back-end. Esse arquivo local do front-end também é ignorado pelo Git.

O front-end usa `http://localhost:8080/api` como endereço padrão da API. Se o back-end estiver em outro endereço, configure `VITE_API_URL` no ambiente do Vite.

## 5. Instalar as dependências

Abra o PowerShell na pasta principal do projeto e instale as dependências do front-end:

Instale as dependências do front-end:

```powershell
npm --prefix tamarcado-frontend install
```

O Maven baixa as dependências do back-end quando você compila ou roda os testes. Para conferir os dois, execute:

```powershell
mvn -f tamarcado-backend\pom.xml test
```

## 6. Iniciar o sistema

### Opção recomendada: iniciar o back-end pelo VS Code

1. Abra a pasta raiz do projeto no VS Code.
2. Abra a área **Executar e Depurar**.
3. Escolha **TáMarcado - Backend**.
4. Inicie a configuração.

Essa configuração inicia `com.tamarcado.App` e lê `tamarcado-backend/.env`. Se você não definiu outra porta, o back-end ficará disponível na 8080.

### Iniciar o back-end pelo terminal

No momento, o repositório não inclui uma configuração Maven de execução (`exec`) nem um JAR com a classe principal configurada. Para evitar passar um comando de terminal que talvez não funcione, recomendamos iniciar o back-end pela configuração do VS Code acima. Se preferir o terminal, peça à equipe um comando que já tenha sido testado no seu ambiente.

### Iniciar o front-end

Abra outro terminal na raiz do projeto e execute:

```powershell
npm --prefix tamarcado-frontend run dev
```

O Vite mostrará o endereço local no terminal. Com a configuração padrão, ele será `http://localhost:5173`.

O back-end permite conexões vindas de `http://localhost:5173`. Se o Vite usar outra porta, ajuste também a origem permitida no back-end.

## 7. Verificar a integração

Com os dois servidores em execução, faça uma verificação rápida:

1. Confira se o back-end está ativo.
2. Abra `http://localhost:8080/swagger`.
3. Confirme que a documentação da API aparece.
4. Abra a aplicação pelo endereço do Vite.
5. Teste o cadastro e o login local.
6. Confirme que as categorias aparecem no formulário de compromisso.

O documento OpenAPI também fica disponível em `http://localhost:8080/openapi`.

## 8. Comandos para consultar depois

Se precisar, estes são os comandos para rodar os testes do back-end:

```powershell
mvn -f tamarcado-backend\pom.xml test
```

Gerar o build do front-end:

```powershell
npm --prefix tamarcado-frontend run build
```

Executar o lint do front-end:

```powershell
npm --prefix tamarcado-frontend run lint
```

## 9. Problemas comuns

| Problema | O que conferir |
|---|---|
| O back-end não inicia | Java 17, configurações de `.env`, porta 8080 e conexão com MySQL |
| Erro de conexão com MySQL | `DB_URL`, `DB_USER`, `DB_PASSWORD` e se o serviço MySQL está ligado |
| Erro indicando tabela inexistente | Confira se executou os arquivos SQL na ordem indicada e no banco correto |
| Formulário sem categorias | Confira se `tamarcado_categorias` existe e contém registros |
| Front-end não chama a API | Confira se o back-end está ativo na porta configurada e se a origem do Vite é permitida |
| Login Google não funciona | Confira o ID de cliente nos arquivos locais do front-end e do back-end |
| Swagger não abre | Confirme que o servidor está ativo e que a porta usada é 8080 |

## 10. Cuidados com credenciais e dados

- Nunca coloque senhas, tokens ou credenciais reais em arquivos versionados.
- Use arquivos `.env` locais, que já estão ignorados pelo Git.
- Não use credenciais de produção em uma demonstração ou ambiente de desenvolvimento.
- Não aplique migrações que removem dados sem backup e revisão.
