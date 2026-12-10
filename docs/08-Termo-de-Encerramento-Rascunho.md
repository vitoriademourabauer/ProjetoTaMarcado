# Termo de Encerramento do Projeto - TáMarcado!

**Situação:** rascunho; não representa aceite final<br>
**Data deste registro:** 09/12/2026

## 1. Identificação

| Item | Informação |
|---|---|
| Projeto | TáMarcado! - Sistema Web de Organização de Compromissos |
| Disciplina | Projeto Orientado a Objetos |
| Equipe acadêmica | VitalTech Labs |
| Cliente acadêmico | InnovateCorp / Gestão de Pessoas |

## 2. Objetivo deste rascunho

Este rascunho registra o que já fizemos e o que ainda precisamos concluir antes de encerrar o projeto.

**O projeto ainda não está encerrado.** Os principais fluxos locais foram testados e os materiais da apresentação foram preparados, mas ainda faltam verificações, revisão da entrega e aceite final.

## 3. Resumo do produto

O TáMarcado! é uma aplicação web: as telas usam React e Vite, e o servidor usa Java e Javalin. Com ele, é possível criar uma conta, organizar compromissos, consultar categorias e notificações e verificar feriados.

## 4. Entregas e situação atual

| Entrega | Situação |
|---|---|
| Termo de Abertura (TAP) | Preparado em `docs/01-TAP.md` |
| Planejamento e diagramas | Preparado em `docs/02-Planejamento.md`; imagens e fontes Mermaid estão separadas |
| Planejamento e relatório de testes | Preparado em `docs/03-Testes.md` |
| Dicionário de dados | Preparado em `docs/04-Dicionario-de-Dados.md`; descreve as tabelas e cascatas das migrações para bancos novos |
| Manual de instalação e integração | Preparado em `docs/05-Manual-de-Instalacao.md`; explica como preparar um banco novo |
| Manual de operação | Preparado em `docs/06-Manual-de-Operacao.md` |
| Código-fonte comentado | Comentários relevantes adicionados ao código e explicados em `docs/07-Codigo-Fonte-Comentado.md` |
| Vídeo demonstrativo | Preparado e incluído na apresentação; falta conferir imagem e áudio antes da entrega |
| Apresentação de slides | Preparada; falta revisar e ensaiar |
| Encerramento definitivo e aceite | Pendente |

## 5. O que já foi validado

- Testes automatizados do back-end: 14 aprovados, sem falhas nem erros.
- Testes automatizados do front-end: 2 aprovados, sem falhas.
- Build e lint do front-end: aprovados.
- Validação isolada do front-end: instalação, lint, build, testes e resposta HTTP 200 da página inicial aprovados (4 verificações).
- Migrações 000 e 001: aprovadas em um banco MySQL 8.4 temporário, incluindo a verificação das cascatas.
- Fluxos locais com MySQL: cadastro, login, sessão, criação, edição, cancelamento, conclusão, exclusão e logout aprovados.
- Isolamento entre contas: compromissos e notificações de cada conta não foram exibidos para outra conta; tentativa de acesso a compromisso alheio retornou HTTP 404.
- Notificações: criação pelo agendador, consulta, marcação como lida e remoção aprovadas pela API.
- Feriados: BrasilAPI retornou o feriado esperado para 01/01/2026; data inválida retornou HTTP 400. A falha do serviço foi simulada no back-end, mas a exibição visual do aviso na interface não foi verificada.
- Interface: cadastro, login, criação de compromisso, conclusão e logout aprovados.
- Indisponibilidade da BrasilAPI: simulada por teste automatizado; a rota retornou HTTP 500 com mensagem clara.
- Login Google: os Client IDs locais estão preenchidos e são iguais, o Vite recebeu o ID, o back-end reconheceu a configuração e a usuária confirmou que conseguiu entrar pelo Google em 09/12/2026. Nenhuma senha ou token foi solicitado ou registrado.
- Inicialização pelo VS Code: a usuária iniciou o perfil padrão; com o MySQL Docker local configurado, a sessão permaneceu ativa, Swagger e OpenAPI responderam HTTP 200 e a API retornou as cinco categorias. O banco remoto recusou a autenticação e não foi corrigido.
- Auditoria de dependências do front-end: `npm audit fix` aplicou atualizações compatíveis; a auditoria final indicou zero vulnerabilidades.

Os comandos e os resultados estão explicados em [`03-Testes.md`](./03-Testes.md).

## 6. O que falta fazer antes de encerrar

Para chegar ao encerramento, ainda precisamos:

1. Verificar visualmente o aviso de indisponibilidade da BrasilAPI na interface.
2. Reunir e revisar os documentos e diagramas no PDF final.
3. Conferir a reprodução do vídeo, incluindo imagem e áudio.
4. Revisar e ensaiar a apresentação de slides.
5. Registrar o aceite do professor e das partes interessadas.

## 7. Riscos e observações finais

- As migrações para bancos novos e os principais fluxos da aplicação foram testados em um MySQL temporário.
- Uma tentativa anterior de depuração não incluiu as dependências Maven no classpath. O perfil padrão foi posteriormente iniciado pela usuária e confirmado com o banco Docker local.
- O banco remoto recusou a autenticação. A execução validada usa o banco Docker local, com dados próprios; não altera nem valida o banco remoto.
- A consulta de feriados depende de um serviço externo disponível; o tratamento de falha foi exercitado por teste automatizado.
- O login Google foi confirmado pela usuária; para repetir a validação, usar a configuração local sem compartilhar credenciais.
- Os testes cobrem os principais fluxos locais, mas não substituem a validação visual do aviso de indisponibilidade na interface nem o aceite do professor.

## 8. Declaração de encerramento

Por enquanto, este documento não declara o projeto concluído nem registra o aceite final. Depois de resolver as pendências — ou documentar o que foi aprovado — poderemos preencher esta seção.

### Aprovações

**Representante da equipe:** ______________________________<br>
**Data:** ____ / ____ / ______

**Cliente / representante:** ______________________________<br>
**Data:** ____ / ____ / ______

**Professor:** ___________________________________________<br>
**Data:** ____ / ____ / ______
