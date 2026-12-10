# ProjetoTaMarcado

## Backend

O backend usa **Javalin** para receber requisições HTTP e **JDBC** para acessar o MySQL.

As responsabilidades estão organizadas assim:

```text
Controller -> Service -> Repository -> interface DAO -> DAO JDBC -> ConexaoBanco -> MySQL
```

- `controller`: rotas HTTP, leitura dos dados da requisição e montagem das respostas.
- `service`: casos de uso e regras da aplicação.
- `repositories`: coordenação do acesso aos dados através de contratos DAO.
- `daos`: interfaces de persistência e implementações JDBC.
- `database`: criação das conexões JDBC com o MySQL.
- `gateway`: comunicação com serviços externos, como Google e BrasilAPI.
- `model`: objetos e regras próprias das entidades.
- `App`: composição das dependências e inicialização do servidor.

Para executar os testes, abra um terminal em `tamarcado-backend` e rode:

```powershell
mvn test
```

Para iniciar a aplicação no VS Code, use a configuração **TáMarcado - Backend** em `.vscode/launch.json`. Ela carrega as variáveis do arquivo `tamarcado-backend/.env`.

### Documentação da API

Com o backend em execução, a interface Swagger fica disponível em `http://localhost:8080/swagger` e o documento OpenAPI em `http://localhost:8080/openapi`.

## Documentação acadêmica

O relatório consolidado do projeto, formatado para impressão em A4, está em [`docs/Projeto-TáMarcado-Documentacao-ABNT.pdf`](docs/Projeto-TáMarcado-Documentacao-ABNT.pdf). Ele reúne os documentos de `docs/`, os diagramas UML e o código-fonte Java, SQL, JavaScript, JSX e CSS do projeto e dos testes. Para regenerar o PDF em Windows, com o Microsoft Edge instalado, execute na raiz do repositório:

```powershell
node docs\gerar-pdf.mjs
```

O termo de encerramento registra o projeto como concluído e aceito para entrega acadêmica.
