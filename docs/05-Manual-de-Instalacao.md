# Manual de Instalação e Integração - TáMarcado!

**Versão:** 1.0<br>
**Ambiente descrito:** execução local para desenvolvimento e demonstração

## 1. O que você precisa ter instalado

Instale ou tenha disponíveis:

- Java 17;
- Maven;
- Node.js e npm em versões compatíveis com o Vite do projeto;
- MySQL;
- Visual Studio Code com suporte a Java, se for usar a configuração de inicialização incluída;
- navegador atualizado.

## 2. Primeiro, prepare o banco de dados

Prepare um banco vazio chamado `tamarcado` (nome padrão da aplicação) antes de executar as migrações.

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

No MySQL Workbench, crie o banco e execute os dois arquivos por **File > Open SQL Script**, na ordem indicada e com o schema `tamarcado` selecionado. A aplicação Java não executa as migrações.

Use as migrações apenas em banco novo e vazio. `CREATE TABLE IF NOT EXISTS` não atualiza tabelas existentes. As migrações criam tabelas, mas não o banco.

## 3. Configurar o back-end

Na raiz do projeto, crie a configuração local do back-end:

```powershell
if (-not (Test-Path tamarcado-backend\.env)) {
    Copy-Item tamarcado-backend\.env.example tamarcado-backend\.env
}
```

Edite `tamarcado-backend/.env` com os dados do seu ambiente:

```dotenv
DB_URL=jdbc:mysql://localhost:3306/tamarcado
DB_USER=seu_usuario_do_mysql
DB_PASSWORD=sua_senha_do_mysql
GOOGLE_CLIENT_ID=
SERVER_PORT=8080
```

Não compartilhe nem envie `.env` ao GitHub; o arquivo já é ignorado pelo Git.

Os testes usaram um MySQL local separado. A conta de teste sem senha não deve ser usada em produção nem em bancos acessíveis pela rede.

Para cadastrar ou entrar com Google, preencha `GOOGLE_CLIENT_ID`. Se for usar apenas o login local, pode deixá-lo vazio.

## 4. Configurar o front-end

Para usar o login Google pela interface, crie `tamarcado-frontend/.env`:

```dotenv
VITE_GOOGLE_CLIENT_ID=seu_client_id_google
```

Use o mesmo ID no front-end e no back-end. O arquivo também é ignorado pelo Git.

O front-end usa `http://localhost:8080/api` como endereço padrão da API. Se o back-end estiver em outro endereço, configure `VITE_API_URL` no ambiente do Vite.

## 5. Instalar as dependências

Na raiz do projeto, instale as dependências do front-end:

```powershell
npm --prefix tamarcado-frontend install
```

O Maven baixa as dependências do back-end ao compilar ou testar. Confira a instalação com:

```powershell
mvn -f tamarcado-backend\pom.xml test
```

## 6. Iniciar o sistema

### Opção recomendada: iniciar o back-end pelo VS Code

No VS Code, abra a pasta do projeto, acesse **Executar e Depurar**, selecione **TáMarcado - Backend** e inicie.

Essa configuração inicia `com.tamarcado.App` e lê `tamarcado-backend/.env`. Se você não definiu outra porta, o back-end ficará disponível na 8080.

### Iniciar o back-end pelo terminal

O repositório não inclui uma configuração Maven `exec` nem um JAR com classe principal. Use o perfil do VS Code; para executar pelo terminal, solicite à equipe um comando validado no seu ambiente.

### Iniciar o front-end

Em outro terminal, na raiz do projeto, execute:

```powershell
npm --prefix tamarcado-frontend run dev
```

O endereço padrão do Vite é `http://localhost:5173`.

O back-end permite conexões vindas de `http://localhost:5173`. Se o Vite usar outra porta, ajuste também a origem permitida no back-end.

## 7. Verificar a integração

Com os dois servidores ativos:

1. Confirme que `http://localhost:8080/swagger` e `/openapi` abrem.
2. Acesse o endereço do Vite, teste o login e confira as categorias no formulário.

## 8. Comandos para consultar depois

Os comandos de build, lint e testes estão em [Planejamento e Relatório de Testes](./03-Testes.md).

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
