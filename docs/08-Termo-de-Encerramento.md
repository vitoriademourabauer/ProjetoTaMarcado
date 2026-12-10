# Termo de Encerramento do Projeto - TáMarcado!

**Situação:** encerrado e aceito para entrega acadêmica<br>
**Data deste registro:** 10/12/2026

## 1. Identificação

| Item | Informação |
|---|---|
| Projeto | TáMarcado! - Sistema Web de Organização de Compromissos |
| Disciplina | Projeto Orientado a Objetos |
| Equipe acadêmica | VitalTech Labs |
| Cliente acadêmico | InnovateCorp / Gestão de Pessoas |

## 2. Objetivo do termo

Este termo registra o encerramento e o aceite do TáMarcado!, além das entregas e validações realizadas.

## 3. Resumo do produto

O TáMarcado! é uma aplicação web: as telas usam React e Vite, e o servidor usa Java e Javalin. Com ele, é possível criar uma conta, organizar compromissos, consultar categorias e notificações e verificar feriados.

## 4. Entregas

| Entrega |
|---|
| Termo de Abertura (TAP) |
| Planejamento e diagramas |
| Planejamento e relatório de testes |
| Dicionário de dados |
| Manual de instalação e integração |
| Manual de operação |
| Código-fonte comentado |
| PDF consolidado |
| Vídeo demonstrativo |
| Apresentação de slides |
| Encerramento definitivo e aceite |

## 5. Validações e ressalvas

- Testes automatizados: 14 do back-end e 2 do front-end aprovados; lint e build também passaram.
- MySQL 8.4: migrações, tabelas, categorias e exclusões em cascata validadas em banco temporário.
- Fluxos locais: cadastro, login, sessão, operações de compromissos, notificações, isolamento entre contas e logout aprovados. Swagger e OpenAPI responderam HTTP 200.
- Feriados: consulta de 01/01/2026 aprovada; data inválida retornou HTTP 400 e falha da BrasilAPI retornou HTTP 500. A exibição visual do erro não foi verificada.
- Google: configuração reconhecida e login confirmado pela usuária em 09/12/2026; nenhuma senha ou token foi registrado.
- VS Code: perfil iniciado com o MySQL Docker local. O banco remoto recusou autenticação e não foi validado.
- Auditoria do front-end: após `npm audit fix`, a verificação indicou zero vulnerabilidades.

Os comandos e os resultados estão explicados em [`03-Testes.md`](./03-Testes.md).

## 6. Declaração de encerramento e aceite

O projeto é considerado encerrado e aceito para entrega acadêmica. As ressalvas técnicas registradas neste termo não alteram o aceite.

## 7. Observações finais

- A validação usou MySQL Docker local; o banco remoto segue sem autenticação válida.
- A consulta de feriados depende da BrasilAPI; a falha foi testada na API, mas o aviso visual não foi verificado.
- O login Google foi confirmado pela usuária em 09/12/2026.
