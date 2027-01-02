# CENTRO UNIVERSITÁRIO ALVES FARIA — UNIALFA

**Curso:** Análise e Desenvolvimento de Sistemas — ADS
**Disciplina:** Programação Web II
**Carga Horária:** 60 horas
**Professor:** George Mendes Marra

---

# PROJETO DE DESENVOLVIMENTO WEB — BACK-END, APIs E CONTÊINERES

## 1. Apresentação

Este documento define o **Projeto Integrador** da disciplina de Programação Web II. Ele dá continuidade ao projeto de Programação Web I: o front-end construído anteriormente passa a consumir uma **API própria**, desenvolvida pelo aluno.

O projeto é **individual** e tem **duas entregas**, sobre o **mesmo sistema**:

| Entrega | O que é | Valor |
|---|---|---|
| **N1** | API REST com banco de dados | **10,0 pontos** |
| **N2** | Aplicação completa de back-end: a API da N1, corrigida e ampliada | **10,0 pontos** |

## 2. Objetivo Geral

Desenvolver um back-end documentado e containerizado, com API RESTful, endpoint GraphQL, autenticação e persistência em banco de dados, consumido por um front-end web.

## 3. Tema do Projeto

Cada aluno escolhe **um tema** e permanece com ele nas duas entregas:

- Sistema de gestão de tarefas/projetos;
- Catálogo de produtos com carrinho de compras (sem pagamento real);
- Sistema de agendamento (clínica, salão, quadra);
- Biblioteca/acervo com empréstimos;
- Blog com autores, posts e comentários;
- Controle financeiro pessoal (receitas e despesas).

Outros temas precisam de aprovação do professor. Recomenda-se reaproveitar o tema de Programação Web I.

> ⚠️ A **API de livros** usada em aula é o exemplo da disciplina e **não pode ser entregue como projeto**. Quem escolher Biblioteca deve incluir os empréstimos e suas regras, com modelagem própria.

## 4. Tecnologias

| Finalidade | Tecnologia |
|---|---|
| Linguagem | **PHP 8.3** |
| Banco de dados | **MySQL 8.0**, com acesso por **PDO** |
| Teste da API | Postman ou Insomnia |
| Contêineres | Docker e Docker Compose |
| Versionamento | Git e GitHub |

- Na **N1**, a API é feita em **PHP puro**, sem framework.
- Na **N2**, podem ser usadas bibliotecas instaladas pelo Composer, como `firebase/php-jwt`, `webonyx/graphql-php` e PHPUnit.
- Outra linguagem ou framework (Laravel, Slim, Python/Flask, Node.js/Express, Java/Spring Boot) só com **aprovação prévia do professor**.

Material de apoio: [`tutorial_backend_php.md`](tutorial_backend_php.md).

## 5. Estrutura do Projeto (sugestão)

```
projeto-api/
├── public/
│   ├── .htaccess
│   └── index.php
├── src/
│   ├── Controller/
│   ├── Service/
│   └── Repository/
├── sql/
│   └── banco.sql
├── docs/                  (coleção Postman, diagrama, prints)
├── tests/                 (N2)
├── config.exemplo.php
├── .gitignore
├── Dockerfile
├── docker-compose.yml
└── README.md
```

---

## 6. Primeira Entrega (N1) — API com Banco de Dados — 10,0 pontos

**Data:** a definir pelo professor

### 6.1 Requisitos obrigatórios

1. **Banco de dados** com pelo menos **3 tabelas relacionadas**, com chaves primárias e estrangeiras;
2. Arquivo **`sql/banco.sql`** que cria as tabelas e insere dados de exemplo;
3. **API RESTful** com **CRUD completo** (GET, POST, PUT ou PATCH, DELETE) em pelo menos **2 recursos** e listagem no terceiro;
4. URIs orientadas a recursos, **verbos HTTP** e **códigos de status** corretos (200, 201, 204, 400, 404 e 422, quando se aplicarem);
5. **Arquitetura em camadas**: Controller, Service e Repository;
6. **Validação** dos dados de entrada e **erros em JSON** com formato padronizado;
7. **Consultas preparadas** em todo SQL que receba dados do usuário;
8. **Senhas fora do GitHub**: `config.php` no `.gitignore` e `config.exemplo.php` no repositório;
9. **Coleção do Postman/Insomnia** com todas as rotas, incluindo casos de erro;
10. **README.md** com nome do aluno, tema, diagrama do banco, tabela de endpoints e instruções para executar.

O `Dockerfile` e o `docker-compose.yml` fornecidos em aula podem ser usados para executar o projeto. Eles **não são avaliados** nesta entrega.

### 6.2 Critérios de avaliação da N1

| Critério | Pontos |
|---|---|
| Banco de dados: modelagem, relacionamentos e `banco.sql` | 1,5 |
| API REST: recursos, CRUD, verbos e códigos de status | 2,5 |
| Arquitetura em camadas | 1,5 |
| Validação e tratamento padronizado de erros | 1,5 |
| Segurança: consultas preparadas e senhas fora do GitHub | 1,0 |
| README e coleção do Postman/Insomnia | 1,0 |
| Demonstração e explicação do código | 1,0 |
| **Total** | **10,0** |

---

## 7. Segunda Entrega (N2) — Aplicação Completa de Back-End — 10,0 pontos

**Data:** a definir pelo professor

A N2 **parte da API da N1**, com os erros apontados na correção já resolvidos.

### 7.1 Requisitos obrigatórios

1. **Autenticação**: cadastro e login de usuários, senhas com `password_hash` e **JWT** protegendo as rotas de escrita;
2. **GraphQL**: endpoint com schema próprio, pelo menos **2 queries e 1 mutation**;
3. **Docker**: `Dockerfile` e `docker-compose.yml` **escritos pelo aluno**, que sobem API e banco com um único comando, com volume persistente;
4. **Variáveis de ambiente** para senhas e chaves, sem valores reais no repositório;
5. **Consumo de uma API externa** pelo back-end (ViaCEP, cotação de moedas, clima), com tempo limite e tratamento de falha;
6. **Front-end** consumindo a API com `fetch` ou jQuery AJAX, com CORS configurado, login, listagem e pelo menos um cadastro;
7. **Testes automatizados**: pelo menos **5 testes**, incluindo casos de erro;
8. **Documentação OpenAPI/Swagger** da API REST;
9. **README.md** atualizado com `docker compose up`, exemplos de GraphQL, como rodar os testes e prints das telas.

### 7.2 Critérios de avaliação da N2

| Critério | Pontos |
|---|---|
| Autenticação com `password_hash` e JWT | 1,5 |
| GraphQL: schema, queries e mutation | 1,5 |
| Docker: `Dockerfile`, Compose, volume e variáveis de ambiente | 2,0 |
| Front-end integrado à API e CORS | 1,5 |
| Consumo de API externa com tratamento de falha | 1,0 |
| Testes automatizados | 1,0 |
| OpenAPI/Swagger e README | 0,5 |
| Demonstração e explicação do código | 1,0 |
| **Total** | **10,0** |

---

## 8. Forma de Entrega

- Link do **repositório individual no GitHub**, com commits frequentes e descritivos ao longo do desenvolvimento;
- Marcar a versão entregue com uma tag: **`n1`** na primeira entrega e **`n2`** na segunda;

```bash
git tag n1
git push origin n1
```

- O projeto deve executar seguindo **apenas as instruções do README**;
- Use somente **dados fictícios**, sem dados pessoais reais.

### Demonstração

Cada aluno apresenta o projeto funcionando, explica um trecho escolhido pelo professor e faz **uma pequena alteração no código na hora**.

### Publicação

Os projetos são corrigidos a partir do GitHub. Os selecionados na N2 poderão ser publicados pelo professor na hospedagem da disciplina, cada um com o próprio banco de dados. A publicação **não vale nota**.

## 9. Cronograma Resumo

| Etapa | Conteúdo | Encontros | Data de Entrega |
|---|---|---|---|
| **N1** | REST, back-end em camadas e banco de dados | 1 a 8 | a definir |
| **N2** | API externa, autenticação, testes, GraphQL, Docker e front-end | 9 a 15 | a definir |

## 10. Checklist do Aluno

**N1**

```
☐ banco.sql cria as tabelas e os dados sem erro
☐ CRUD completo em 2 recursos e listagem no terceiro
☐ Id inexistente devolve 404, e dado inválido devolve 422
☐ Nenhum SQL montado com texto vindo do usuário
☐ config.php NÃO está no GitHub
☐ Coleção do Postman e README completos
☐ Tag n1 enviada
```

**N2**

```
☐ Erros apontados na N1 corrigidos
☐ docker compose up funciona em uma pasta recém-clonada
☐ Os dados continuam após parar e subir os contêineres
☐ Rota de escrita sem JWT devolve 401
☐ GraphQL com 2 queries e 1 mutation
☐ Front-end com login, listagem e cadastro
☐ 5 testes passando
☐ Swagger e README atualizados
☐ Tag n2 enviada
```

## 11. Observações Finais

- O uso de conteúdo copiado de terceiros sem autoria/adaptação própria não será aceito;
- Ferramentas de IA podem ser usadas como apoio, mas o aluno deve **compreender e saber explicar** todo o código entregue;
- **Nunca** versionar senhas, tokens ou chaves de API. Se acontecer, troque a senha: apagar o arquivo não a remove do histórico do Git;
- Dúvidas técnicas devem ser encaminhadas ao professor durante os encontros ou horário de atendimento;
- Alterações neste documento poderão ser comunicadas em sala pelo professor responsável.

## 12. Bibliografia

### Bibliografia Básica

1. SILVA, Maurício Samy. **Construindo sites com CSS e (X)HTML: sites controlados por folhas de estilo em cascata**. São Paulo, SP: Novatec, 2008. 446 p.
2. GONÇALVES, Edson. **Desenvolvendo aplicações web com JSP, Servlets, JavaServer Faces, Hibernate, EJB 3 Persistence e Ajax**. Rio de Janeiro (RJ): Ciência Moderna, 2007. 736 p.
3. SILVA, Maurício Samy. **HTML5 e CSS3**. São Paulo, SP: Novatec, 2015. 304 p.

### Bibliografia Complementar

1. JANDL JÚNIOR, Peter. **Desenvolvendo aplicações web com JSP e JSTL**. São Paulo, SP: Novatec, 2009. 316 p.
2. DEITEL, P. J.; DEITEL, H. M. **Java: como programar**. 8. ed. São Paulo (SP): Pearson Prentice Hall, 2010. 1386 p.
3. SANTOS, Rafael. **Introdução à programação orientada a objetos usando Java**. Rio de Janeiro (RJ): Campus, 2003. 319 p.
4. MEYER, Jeanine. **O guia essencial do HTML5: usando jogos para aprender HTML5 e JavaScript**. Rio de Janeiro: Ciência Moderna, 2011. xxi, 385 p.
5. MENDES, Douglas Rocha. **Programação Java: com ênfase em orientação a objetos**. São Paulo, SP: Novatec, c2009. 463 p.

---

*Centro Universitário Alves Faria — UniAlfa*
*Curso de Análise e Desenvolvimento de Sistemas — Disciplina de Programação Web II*
*Professor: George Mendes Marra*
