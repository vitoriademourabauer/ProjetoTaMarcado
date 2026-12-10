# Termo de Abertura do Projeto - TáMarcado!

**Versão:** 1.0<br>
**Disciplina:** Projeto Orientado a Objetos<br>
**Curso:** Tecnologia em Análise e Desenvolvimento de Sistemas<br>
**Professor:** Carlos Magno Nunes<br>
**Município:** Paranaguá - PR<br>
**Data:** 09/12/2026

## 1. Informações gerais

| Item | Informação |
|---|---|
| Nome do projeto | TáMarcado! - Sistema Web de Organização de Compromissos |
| Solicitante | InnovateCorp / Gestão de Pessoas |
| Equipe acadêmica | VitalTech Labs |
| Desenvolvedora | Emilly Crisanto |
| Testadora / QA | Emylly Januzzi |
| Arquiteta de software | Melissa Dias |
| Analista de requisitos | Vitória Bauer |
| Forma de desenvolvimento | Desenvolvimento ágil com entregas em etapas |
| Tecnologias principais | Java 17, Javalin, JDBC, MySQL, React 19 e Vite |

## 2. Problema

Compromissos espalhados entre papel, mensagens e aplicativos são difíceis de acompanhar. O TáMarcado! reúne a agenda em uma aplicação web com cadastro, consulta, atualização e lembretes.

## 3. O que queremos alcançar

O objetivo é oferecer uma aplicação web simples, com acesso individual para cada pessoa:

- criar uma conta;
- entrar e sair do sistema;
- cadastrar compromissos;
- consultar sua agenda;
- editar compromissos;
- cancelar ou concluir compromissos;
- excluir compromissos;
- receber lembretes;
- consultar feriados nacionais.

## 4. O que faz parte do projeto

Esta versão inclui:

- cadastro e entrada com e-mail e senha ou com uma conta Google;
- uma sessão própria para cada usuário;
- cadastro de compromissos com título, descrição, categoria, data, horário e lembrete;
- consulta dos compromissos por data e horário;
- edição, cancelamento, conclusão e exclusão de compromissos;
- uma central de notificações;
- consulta de feriados nacionais pela BrasilAPI;
- documentação da API com OpenAPI e Swagger;
- testes automatizados do back-end;
- diagramas UML e documentos acadêmicos do projeto.

## 5. O que não será feito nesta versão

Ficam fora do escopo atual:

- aplicativo para celular;
- sincronização com Google Calendar ou Outlook;
- versão em outros idiomas;
- recuperação de senha;
- controle financeiro;
- painel administrativo;
- suporte técnico presencial;
- publicação em nuvem obrigatória para a disciplina.

O escopo prioriza a organização de compromissos pessoais dentro do prazo da disciplina.

## 6. Partes interessadas

| Parte interessada | Interesse no projeto |
|---|---|
| Professor da disciplina | Avaliar como aplicamos POO, UML, testes e documentação |
| Equipe VitalTech Labs | Desenvolver o sistema e preparar a apresentação |
| Cliente / InnovateCorp | Acompanhar os requisitos e avaliar o resultado |
| Usuário final | Organizar e consultar os próprios compromissos |
| BrasilAPI | Informar os feriados nacionais consultados pelo sistema |
| Google | Permitir a autenticação com uma conta Google |

## 7. O que consideramos para planejar

O planejamento considera que:

- o usuário possui acesso à internet;
- o usuário utiliza um navegador compatível;
- Java 17, Maven, Node.js, npm e MySQL estão disponíveis;
- o usuário informa corretamente os dados de login;
- o serviço da BrasilAPI poderá estar disponível ou indisponível;
- as credenciais do banco e do Google serão configuradas no ambiente local.

## 8. Limites do projeto

O desenvolvimento também está sujeito a:

- prazo da disciplina;
- uso das tecnologias já escolhidas;
- necessidade de o usuário estar autenticado;
- uso do banco MySQL e do JDBC;
- proteção de senhas e dados pessoais;
- documentação compatível com o código implementado;
- apresentação limitada a até 10 minutos, com até 5 minutos de perguntas.

## 9. O que o sistema precisa fazer

### Funcionalidades

O sistema deve permitir que o usuário:

1. cadastrar-se com e-mail e senha;
2. cadastrar-se e entrar com uma conta Google;
3. iniciar e encerrar uma sessão;
4. criar um compromisso;
5. consultar a lista de compromissos;
6. editar um compromisso;
7. cancelar um compromisso;
8. concluir um compromisso;
9. excluir um compromisso;
10. consultar categorias;
11. consultar feriados;
12. consultar, abrir ou remover notificações.

### Requisitos de qualidade e segurança

Também deve:

- separar no código a interface, a API, as regras de negócio e o acesso ao banco;
- usar dados pessoais somente quando forem necessários;
- proteger a senha local com hashing, que armazena um resumo da senha em vez da senha original;
- associar cada compromisso ao usuário que está conectado;
- validar título, categoria, datas e lembrete antes de salvar;
- explicar os erros de um jeito que ajude o usuário a saber o que aconteceu.

## 10. Como funcionam as principais tarefas

### Cadastrar um compromisso

O usuário informa título, descrição opcional, categoria, data, horários de início e fim e, se desejar, a antecedência do lembrete.

Antes de salvar, o sistema verifica se:

- o título foi informado;
- a categoria existe;
- o início está no futuro;
- o fim acontece depois do início;
- o lembrete é compatível com a data de início.

### Receber e consultar lembretes

No horário programado, o sistema cria uma notificação que o usuário pode consultar, marcar como aberta ou remover.

### Consultar feriados nacionais

Ao escolher uma data, o sistema consulta os feriados nacionais na BrasilAPI. Se o serviço estiver indisponível, o cadastro do compromisso continua disponível.

## 11. Como vamos avaliar o resultado

O objetivo será considerado alcançado quando:

- usuários conseguirem entrar e gerenciar compromissos, respeitando validações e estados;
- cada pessoa acessar e gerenciar apenas suas notificações;
- API, diagramas, testes e documentação corresponderem ao sistema implementado;
- o vídeo demonstrar os principais fluxos e a instalação funcionar conforme o manual.

## 12. Riscos que já identificamos

Os principais riscos e respostas são:

| Risco | Como o projeto vai lidar |
|---|---|
| A BrasilAPI ficar fora do ar | Avisar que a consulta depende do serviço externo; isso não deve impedir o cadastro do compromisso |
| O MySQL ficar indisponível | Testar a conexão antes da apresentação e anotar como recuperar o serviço |
| Não termos a credencial do Google | Demonstrar o login local e explicar como o Google pode ser configurado |
| O código e os documentos ficarem diferentes | Usar o código atual como referência e atualizar os diagramas quando o sistema mudar |
| O ambiente de demonstração não estar pronto | Conferir as configurações e os manuais antes da apresentação |
| O prazo ficar curto | Priorizar o que já está implementado e manter o trabalho dentro do escopo |

## 13. Principais entregas

1. TAP.
2. Documento de planejamento.
3. Diagramas de casos de uso, classes e sequência.
4. Estórias de usuário.
5. Arquitetura do sistema.
6. Planejamento e relatório de testes.
7. Código-fonte comentado.
8. Dicionário de dados.
9. Manual de instalação e integração.
10. Manual de operação.
11. Termo de encerramento.
12. Vídeo demonstrativo.
13. Apresentação de slides.

## 14. Aprovação do TAP

A equipe acompanha as entregas e os prazos, verifica se os documentos representam o sistema e apresenta o resultado ao professor para avaliação acadêmica.

**Assinaturas:**

- Cliente: ______________________________
- Representante técnico: _________________
- Professor: ______________________________

## 15. Materiais consultados

Este TAP considera:

- a documentação do TáMarcado!, elaborada para as disciplinas de Gestão de Projetos e Projeto Orientado a Objetos;
- os materiais de Projeto Orientado a Objetos fornecidos pelo professor;
- o código atual do repositório TáMarcado;
- a documentação do MySQL, Javalin, React, Vite e das APIs utilizadas.
