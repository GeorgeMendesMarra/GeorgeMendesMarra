# 🌐 Tutorial de Programação Web - Lado Servidor (Back-End)

Um guia completo para quem já domina o front-end e quer dominar o desenvolvimento web do lado do servidor!

**Curso:** Análise e Desenvolvimento de Sistemas — ADS · **Instituição:** UniAlfa · **Disciplina:** Programação Web II · **Carga horária:** 60 horas · **Professor:** George Mendes Marra

---

## 📌 Índice

1. [O que é Programação Web do Lado Servidor?](#-o-que-é-programação-web-do-lado-servidor)
2. [Como Funciona o Back-End?](#-como-funciona-o-back-end)
3. [Ferramentas de Desenvolvimento](#-ferramentas-de-desenvolvimento)
4. [Linguagem PHP](#-linguagem-php)
5. [Banco de Dados com MySQL e PDO](#-banco-de-dados-com-mysql-e-pdo)
6. [WebServices: SOAP e WSDL](#-webservices-soap-e-wsdl)
7. [Computação em Nuvem: IaaS, PaaS e SaaS](#-computação-em-nuvem-iaas-paas-e-saas)
8. [Arquitetura REST](#-arquitetura-rest)
9. [Back-End em Camadas](#-back-end-em-camadas)
10. [Integração: APIs Externas, CORS e Front-End](#-integração-apis-externas-cors-e-front-end)
11. [Segurança e Autenticação](#-segurança-e-autenticação)
12. [Testes e Documentação](#-testes-e-documentação)
13. [GraphQL](#-graphql)
14. [Docker](#-docker)
15. [Frameworks Back-End](#-frameworks-back-end)
16. [Boas Práticas](#-boas-práticas)
17. [Plano de Aulas](#-plano-de-aulas)
18. [Avaliação](#-avaliação)
19. [Roteiro de Aprendizado](#-roteiro-de-aprendizado)
20. [Conclusão](#-conclusão)
21. [Bibliografia](#-bibliografia)
22. [Links Úteis](#-links-úteis)

---

## 📖 O que é Programação Web do Lado Servidor?

A programação web do lado servidor (também chamada de **Back-End**) é tudo que acontece longe dos olhos do usuário: regras de negócio, segurança, banco de dados e comunicação entre sistemas.

> 💡 **Pense assim:** Em Programação Web I você montou o salão do restaurante: decoração, cardápio e mesas. Agora você vai construir a **cozinha**. A **API** é o garçom, que leva os pedidos e traz os pratos, e o **banco de dados** é a despensa.

### O que o Back-End faz?
- 🧠 **Regras de negócio** - O que pode e o que não pode acontecer no sistema
- 💾 **Persistência** - Grava e consulta informações no banco de dados
- 🔐 **Segurança** - Confere quem é o usuário e o que ele pode fazer
- 🔌 **APIs** - Entrega dados para sites, aplicativos e outros sistemas
- 🔗 **Integração** - Consome serviços externos, como CEP e pagamentos

### Ementa da disciplina
> Frameworks especiais de Desenvolvimento para Web. WebServices (SOAP, WSDL, SaaS, IaaS e PaaS). Arquitetura REST e sistemas RESTful. Desenvolvimento de backend. GraphQL. Tecnologia Docker.

### Pré-requisitos
- HTML5, CSS3, JavaScript, jQuery e Bootstrap ([Programação Web I](../programacao_web_i/programacao_web_i.md))
- Lógica de programação e orientação a objetos
- Noções de banco de dados relacional e SQL
- Uso básico de terminal e Git

---

## 🔄 Como Funciona o Back-End?

### O Fluxo Básico:
```
1. Front-end envia requisição → 2. Servidor recebe → 3. Back-end valida os dados
4. Back-end consulta o banco → 5. Monta a resposta em JSON → 6. Front-end exibe
```

### Visão geral:
```
┌─────────────┐   HTTP/JSON   ┌─────────────┐      SQL      ┌─────────────┐
│  Front-End  │ ────────────► │     API     │ ────────────► │    Banco    │
│ (navegador) │ ◄──────────── │    (PHP)    │ ◄──────────── │   (MySQL)   │
└─────────────┘               └─────────────┘               └─────────────┘
```

### Anatomia de uma requisição HTTP:
```http
POST /api/v1/livros HTTP/1.1
Host: localhost:8080
Content-Type: application/json
Authorization: Bearer token-local

{"titulo": "Laços de Família", "ano": 1960, "autor_id": 2}
```

### Códigos de status mais usados:
| Código | Significado | Quando usar |
|--------|-------------|-------------|
| **200** | OK | Consulta ou alteração com sucesso |
| **201** | Created | Registro criado |
| **204** | No Content | Registro excluído |
| **400** | Bad Request | JSON malformado |
| **401** | Unauthorized | Usuário não autenticado |
| **403** | Forbidden | Autenticado, mas sem permissão |
| **404** | Not Found | Registro não existe |
| **409** | Conflict | Registro duplicado |
| **422** | Unprocessable Content | Dados inválidos |
| **500** | Internal Server Error | Erro no servidor |

---

## 🧰 Ferramentas de Desenvolvimento

| Finalidade | Ferramenta |
|------------|------------|
| **Editor** | VS Code, com a extensão PHP Intelephense |
| **Linguagem** | PHP 8.3 |
| **Banco de dados** | MySQL 8.0 e phpMyAdmin |
| **Pacotes** | Composer |
| **Teste de APIs** | Postman ou Insomnia |
| **Contêineres** | Docker e Docker Compose |
| **Versionamento** | Git e GitHub |

### Primeiro teste:
```bash
# Conferir a versão
php -v

# Subir o servidor de desenvolvimento na pasta atual
php -S localhost:8000
```

> ⚠️ O `php -S` serve só para desenvolvimento. Na internet, quem atende é o Apache ou o Nginx.

---

## 🐘 Linguagem PHP

PHP é uma linguagem criada para a web: cada requisição executa o script no servidor, e o navegador recebe apenas o resultado.

### 1. Fundamentos:
```php
<?php
declare(strict_types=1);

// Variáveis começam com $
$nome = 'Ana';
$idade = 20;
$ativo = true;

// Aspas duplas interpretam variáveis
echo "Olá, $nome!\n";

// Array com chaves
$livro = ['titulo' => 'Dom Casmurro', 'ano' => 1899];
echo $livro['titulo'] . "\n";

// Valor padrão quando a chave não existe
$editora = $livro['editora'] ?? 'não informada';

// Repetição
foreach ($livro as $campo => $valor) {
    echo "$campo: $valor\n";
}

// Função com tipos
function calcularDesconto(float $total, float $percentual): float
{
    return $total * (1 - $percentual / 100);
}
echo calcularDesconto(200, 10) . "\n"; // 180

// match: um switch mais seguro, que devolve valor
$mensagem = match (true) {
    $idade < 18 => 'Menor de idade',
    default     => 'Maior de idade',
};
echo $mensagem . "\n";
```

### 2. Orientação a Objetos:
```php
<?php
declare(strict_types=1);

class Livro
{
    // O construtor já cria e preenche os atributos
    public function __construct(
        public readonly string $titulo,
        private int $estoque = 0,
    ) {
    }

    public function emprestar(): void
    {
        if ($this->estoque === 0) {
            throw new DomainException('Livro sem estoque.');
        }
        $this->estoque--;
    }

    public function estoque(): int
    {
        return $this->estoque;
    }
}

$livro = new Livro('Dom Casmurro', 1);
$livro->emprestar();

try {
    $livro->emprestar();
} catch (DomainException $erro) {
    echo $erro->getMessage(); // Livro sem estoque.
}
```

### PHP para quem vem do Java:
| Java | PHP |
|------|-----|
| `String nome = "Ana";` | `$nome = 'Ana';` |
| `objeto.metodo()` | `$objeto->metodo()` |
| `Classe.metodo()` | `Classe::metodo()` |
| `"a" + "b"` | `'a' . 'b'` |
| `List` e `Map` | `array` |
| `package` e `import` | `namespace` e `use` |
| Maven (`pom.xml`) | Composer (`composer.json`) |

---

## 💾 Banco de Dados com MySQL e PDO

### 1. Criando as tabelas:
```sql
CREATE TABLE autores (
    id   INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(120) NOT NULL
);

CREATE TABLE livros (
    id       INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    titulo   VARCHAR(200) NOT NULL,
    ano      SMALLINT NOT NULL,
    autor_id INT UNSIGNED NOT NULL,
    FOREIGN KEY (autor_id) REFERENCES autores (id)
);
```

### 2. Acessando pelo PHP:
```php
<?php
$pdo = new PDO(
    'mysql:host=localhost;dbname=web2;charset=utf8mb4',
    'web2',
    'senha-local',
    [
        PDO::ATTR_ERRMODE            => PDO::ERRMODE_EXCEPTION,
        PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
        PDO::ATTR_EMULATE_PREPARES   => false,
    ]
);

// ✅ Consulta preparada: o valor nunca é lido como SQL
$stmt = $pdo->prepare('SELECT titulo, ano FROM livros WHERE ano < :ano ORDER BY ano');
$stmt->execute(['ano' => 1900]);
$livros = $stmt->fetchAll();

// Transação: ou tudo é gravado, ou nada é
$pdo->beginTransaction();
try {
    $pdo->prepare('INSERT INTO autores (nome) VALUES (:nome)')
        ->execute(['nome' => 'Lygia Fagundes Telles']);
    $autorId = (int) $pdo->lastInsertId();

    $pdo->prepare('INSERT INTO livros (titulo, ano, autor_id) VALUES (:titulo, :ano, :autor)')
        ->execute(['titulo' => 'Ciranda de Pedra', 'ano' => 1954, 'autor' => $autorId]);

    $pdo->commit();
} catch (Throwable $erro) {
    $pdo->rollBack();
    throw $erro;
}
```

### 3. SQL Injection:
```php
// ❌ NUNCA: o usuário pode enviar   1 OR 1=1   e ver todos os registros
$pdo->query("SELECT * FROM livros WHERE id = " . $_GET['id']);

// ✅ SEMPRE: consulta preparada
$stmt = $pdo->prepare('SELECT * FROM livros WHERE id = :id');
$stmt->execute(['id' => $_GET['id']]);
```

---

## 📡 WebServices: SOAP e WSDL

Um **WebService** é uma funcionalidade oferecida pela rede para outros sistemas.

- **SOAP** - Protocolo baseado em XML, com envelope, cabeçalho e corpo
- **WSDL** - O contrato em XML: operações, tipos e endereço do serviço

### 1. Servidor SOAP:
```php
<?php
// servidor.php
class Calculadora
{
    public function somar(float $a, float $b): float
    {
        return $a + $b;
    }

    public function dividir(float $a, float $b): float
    {
        if ($b == 0) {
            throw new SoapFault('Client', 'Divisão por zero.');
        }
        return $a / $b;
    }
}

$servidor = new SoapServer(null, ['uri' => 'urn:calculadora']);
$servidor->setClass(Calculadora::class);
$servidor->handle();
```

### 2. Cliente SOAP:
```php
<?php
// cliente.php
$cliente = new SoapClient(null, [
    'location' => 'http://localhost:8000/servidor.php',
    'uri'      => 'urn:calculadora',
    'trace'    => true, // permite ver o XML trocado
]);

echo $cliente->somar(2, 3) . "\n"; // 5

try {
    $cliente->dividir(1, 0);
} catch (SoapFault $erro) {
    echo $erro->getMessage() . "\n"; // Divisão por zero.
}

echo $cliente->__getLastRequest(); // o envelope XML enviado
```

> 💡 O exemplo usa o modo sem WSDL, mais simples para começar. Com um serviço real, informe o contrato: `new SoapClient('https://endereco/servico?wsdl')`. É preciso ter a extensão `soap` ativa no PHP.

### SOAP ou REST?
| Característica | SOAP | REST |
|----------------|------|------|
| **Formato** | XML | Geralmente JSON |
| **Contrato** | WSDL, formal | OpenAPI, opcional |
| **Mensagens** | Mais pesadas | Mais leves |
| **Onde aparece** | Governo, bancos, sistemas legados | Web, mobile, APIs públicas |

➡️ Aprofunde em [`tutorial_webservices.md`](tutorial_webservices.md)

---

## ⛅ Computação em Nuvem: IaaS, PaaS e SaaS

| Modelo | Você cuida de | O provedor cuida de | Exemplos |
|--------|---------------|---------------------|----------|
| **IaaS** | Sistema operacional, ambiente e aplicação | Servidores, rede e discos | Amazon EC2, Azure VM |
| **PaaS** | Código e dados | Todo o ambiente de execução | Render, Heroku |
| **SaaS** | Só do uso | Tudo | Gmail, Trello |

> 🍕 **Analogia da pizza:** no **IaaS** você aluga a cozinha; no **PaaS** recebe a massa pronta e escolhe o recheio; no **SaaS** a pizza chega pronta na mesa.

---

## 🔌 Arquitetura REST

REST é um estilo de arquitetura em que cada informação é um **recurso**, identificado por uma URI e manipulado com os verbos HTTP.

### 1. CRUD com verbos HTTP:
```
GET    /api/v1/livros        → lista          (200)
GET    /api/v1/livros/42     → detalha        (200 ou 404)
POST   /api/v1/livros        → cria           (201)
PUT    /api/v1/livros/42     → substitui      (200)
PATCH  /api/v1/livros/42     → altera parte   (200)
DELETE /api/v1/livros/42     → exclui         (204)
```

### 2. Nomes de recursos:
```
✅ GET  /api/v1/livros/42
✅ GET  /api/v1/autores/1/livros
✅ GET  /api/v1/livros?ano=1899&pagina=2

❌ GET  /buscarLivro?id=42        (verbo na URI)
❌ POST /api/v1/livros/excluir    (use DELETE)
❌ GET  /api/v1/livro             (prefira o plural)
```

### 3. Os 6 princípios:
- 🖥️ **Cliente-servidor** - Front-end e back-end separados
- 🔁 **Sem estado** - Cada requisição leva tudo de que precisa
- ⚡ **Cache** - A resposta informa se pode ser guardada
- 📐 **Interface uniforme** - Mesmas regras para todos os recursos
- 🧅 **Camadas** - O cliente não sabe o que existe atrás da API
- 📜 **Código sob demanda** - Opcional

➡️ Aprofunde em [`tutorial_REST_RESTful.md`](tutorial_REST_RESTful.md)

---

## 🧱 Back-End em Camadas

Cada camada tem **uma** responsabilidade:

```
Requisição → Controller → Service → Repository → MySQL
              (HTTP)      (regras)    (SQL)
```

### Organização das pastas:
```
api-livros/
├── public/index.php      ← ponto de entrada e rotas
├── src/Controller/       ← recebe a requisição e devolve a resposta
├── src/Service/          ← valida e aplica as regras
├── src/Repository/       ← conversa com o banco
├── sql/banco.sql
├── config.exemplo.php    ← vai para o GitHub
└── config.php            ← NÃO vai para o GitHub
```

### Uma resposta de erro padronizada:
```json
{
  "status": 422,
  "erro": "Dados inválidos.",
  "detalhes": {
    "titulo": "Obrigatório, com até 200 caracteres."
  }
}
```

➡️ A API completa, passo a passo, está em [`tutorial_backend_php.md`](tutorial_backend_php.md)

---

## 🔗 Integração: APIs Externas, CORS e Front-End

### 1. Consumindo uma API externa (ViaCEP):
```php
<?php
$curl = curl_init('https://viacep.com.br/ws/01001000/json/');
curl_setopt_array($curl, [
    CURLOPT_RETURNTRANSFER => true,
    CURLOPT_CONNECTTIMEOUT => 3,
    CURLOPT_TIMEOUT        => 5,
]);
$resposta = curl_exec($curl);
$status = curl_getinfo($curl, CURLINFO_RESPONSE_CODE);

if ($resposta === false || $status !== 200) {
    echo 'O serviço externo não respondeu.'; // na API: status 502
} else {
    $endereco = json_decode($resposta, true);
    echo $endereco['localidade'] ?? 'CEP não encontrado';
}
```

> 💡 Sempre defina **tempo limite**. Sem ele, se o serviço externo travar, a sua API trava junto.

### 2. Liberando o front-end (CORS):
```php
$permitidas = ['http://localhost:5500'];
$origem = $_SERVER['HTTP_ORIGIN'] ?? '';

if (in_array($origem, $permitidas, true)) {
    header("Access-Control-Allow-Origin: $origem");
    header('Access-Control-Allow-Methods: GET, POST, PUT, PATCH, DELETE');
    header('Access-Control-Allow-Headers: Content-Type, Authorization');
}
```

### 3. Chamando a API no navegador:
```javascript
async function listarLivros() {
    const resposta = await fetch('http://localhost:8080/api/v1/livros');
    if (!resposta.ok) throw new Error(`HTTP ${resposta.status}`);

    for (const livro of await resposta.json()) {
        const item = document.createElement('li');
        item.textContent = livro.titulo; // ✅ textContent evita XSS
        document.querySelector('#lista').append(item);
    }
}
```

---

## 🔐 Segurança e Autenticação

### 1. Senhas:
```php
<?php
// Cadastro: grave só o hash, nunca a senha
$hash = password_hash('senha-do-usuario', PASSWORD_DEFAULT);

// Login: compara a senha digitada com o hash do banco
if (password_verify('senha-do-usuario', $hash)) {
    echo 'Login correto';
}
```

### 2. JWT (JSON Web Token):
```bash
composer require firebase/php-jwt
```

```php
<?php
require 'vendor/autoload.php';

use Firebase\JWT\JWT;
use Firebase\JWT\Key;

// Em variável de ambiente, com 32 bytes ou mais. Nunca no código.
$chave = getenv('JWT_CHAVE');

// Depois do login correto: cria o token
$token = JWT::encode([
    'sub' => '42',            // id do usuário
    'iat' => time(),
    'exp' => time() + 3600,   // vale por 1 hora
], $chave, 'HS256');

// Em cada rota protegida: confere assinatura e validade
try {
    $dados = JWT::decode($token, new Key($chave, 'HS256'));
    echo "Usuário {$dados->sub} autenticado";
} catch (Exception $erro) {
    http_response_code(401);
    echo 'Token inválido ou vencido';
}
```

### 3. O que nunca fazer:
```
❌ Gravar senha em texto puro, MD5 ou SHA1
❌ Enviar config.php, .env ou chaves para o GitHub
❌ Mostrar a mensagem de erro do banco ao usuário
❌ Montar SQL juntando texto do usuário
❌ Confiar só na validação feita no JavaScript
❌ Guardar dados sigilosos no JWT: qualquer um consegue lê-lo
```

---

## 🧪 Testes e Documentação

### 1. PHPUnit (Testes Unitários):
```bash
composer require --dev phpunit/phpunit
```

```php
<?php
// src/Desconto.php
class Desconto
{
    public function aplicar(float $total, float $percentual): float
    {
        if ($percentual < 0 || $percentual > 100) {
            throw new InvalidArgumentException('Percentual inválido.');
        }
        return $total * (1 - $percentual / 100);
    }
}
```

```php
<?php
// tests/DescontoTest.php
use PHPUnit\Framework\TestCase;

require_once __DIR__ . '/../src/Desconto.php';

class DescontoTest extends TestCase
{
    public function testAplicaDesconto(): void
    {
        $this->assertEquals(180, (new Desconto())->aplicar(200, 10));
    }

    public function testRecusaPercentualInvalido(): void
    {
        $this->expectException(InvalidArgumentException::class);
        (new Desconto())->aplicar(200, 150);
    }
}
```

```bash
vendor/bin/phpunit tests
```

### 2. Postman (Testes de API):
```
☐ Salve todas as rotas em uma coleção
☐ Teste o caminho certo e também os erros (400, 401, 404, 422)
☐ Use variáveis para o endereço e para o token
☐ Exporte a coleção para a pasta docs/, sem tokens reais
```

### 3. OpenAPI/Swagger (Documentação):
```yaml
openapi: 3.0.3
info:
  title: API de Livros
  version: 1.0.0
paths:
  /api/v1/livros/{id}:
    get:
      summary: Busca um livro
      parameters:
        - name: id
          in: path
          required: true
          schema:
            type: integer
      responses:
        '200':
          description: Livro encontrado
        '404':
          description: Livro não encontrado
```

---

## 🌀 GraphQL

No GraphQL existe **um único endpoint**, e o cliente **escolhe os campos** que quer receber.

### 1. Consultas e alterações:
```graphql
# Consulta
query {
  livros { titulo }
  livro(id: 2) { titulo ano }
}

# Alteração
mutation {
  criarLivro(titulo: "Laços de Família", ano: 1960) { id titulo }
}
```

### 2. Endpoint em PHP:
```bash
composer require webonyx/graphql-php
```

```php
<?php
// graphql.php
require 'vendor/autoload.php';

use GraphQL\Error\UserError;
use GraphQL\GraphQL;
use GraphQL\Utils\BuildSchema;

$schema = BuildSchema::build('
    type Livro {
        id: ID!
        titulo: String!
        ano: Int!
    }

    type Query {
        livros: [Livro!]!
        livro(id: ID!): Livro
    }

    type Mutation {
        criarLivro(titulo: String!, ano: Int!): Livro!
    }
');

// No projeto, estes dados vêm do Service e do MySQL
$livros = [
    ['id' => '1', 'titulo' => 'Dom Casmurro', 'ano' => 1899],
    ['id' => '2', 'titulo' => 'A Hora da Estrela', 'ano' => 1977],
];

$resolvers = [
    'livros' => fn () => $livros,
    'livro'  => fn ($raiz, $args) => array_column($livros, null, 'id')[$args['id']] ?? null,
    'criarLivro' => function ($raiz, $args) {
        if (trim($args['titulo']) === '') {
            throw new UserError('O título é obrigatório.');
        }
        return ['id' => '3'] + $args;
    },
];

$entrada = json_decode(file_get_contents('php://input'), true) ?? [];
$resultado = GraphQL::executeQuery(
    $schema,
    $entrada['query'] ?? '',
    $resolvers,
    null,
    $entrada['variables'] ?? null
);

header('Content-Type: application/json; charset=utf-8');
echo json_encode($resultado->toArray(), JSON_UNESCAPED_UNICODE);
```

### 3. REST ou GraphQL?
| Característica | REST | GraphQL |
|----------------|------|---------|
| **Endpoints** | Um por recurso | Um só |
| **Campos** | O servidor define | O cliente escolhe |
| **Cache** | Simples, pelo HTTP | Exige mais trabalho |
| **Erros** | Código de status | Lista `errors` na resposta |
| **Melhor para** | APIs públicas e CRUD | Telas com muitos dados relacionados |

➡️ Aprofunde em [`tutorial_GraphQL.md`](tutorial_GraphQL.md)

---

## 🐳 Docker

O Docker empacota a aplicação com tudo de que ela precisa. Se funciona no seu contêiner, funciona no do colega e no do professor.

### Conceitos:
| Conceito | O que é |
|----------|---------|
| **Imagem** | O molde, somente leitura |
| **Contêiner** | A imagem em execução |
| **Dockerfile** | A receita da imagem |
| **Volume** | Onde os dados sobrevivem ao contêiner |
| **Compose** | Sobe vários contêineres juntos |

### 1. Dockerfile:
```dockerfile
FROM php:8.3-apache

RUN apt-get update \
    && apt-get install -y --no-install-recommends libxml2-dev \
    && docker-php-ext-install pdo_mysql soap \
    && a2enmod rewrite \
    && rm -rf /var/lib/apt/lists/*

# O Apache passa a servir só a pasta public/
RUN sed -ri 's!/var/www/html!/var/www/html/public!g' /etc/apache2/sites-available/000-default.conf

COPY . /var/www/html
```

### 2. docker-compose.yml:
```yaml
# Senhas apenas para desenvolvimento no computador do aluno.
services:
  api:
    build: .
    ports:
      - "8080:80"
    environment:
      DB_HOST: banco
      DB_NOME: web2
      DB_USER: web2
      DB_SENHA: senha-local
      API_TOKEN: token-local
    depends_on:
      banco:
        condition: service_healthy

  banco:
    image: mysql:8.0
    command: --character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci
    environment:
      MYSQL_DATABASE: web2
      MYSQL_USER: web2
      MYSQL_PASSWORD: senha-local
      MYSQL_ROOT_PASSWORD: root-local
    volumes:
      - dados:/var/lib/mysql
      - ./sql/banco.sql:/docker-entrypoint-initdb.d/banco.sql:ro
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "127.0.0.1", "-uweb2", "-psenha-local"]
      interval: 5s
      timeout: 3s
      retries: 20

volumes:
  dados:
```

### 3. Comandos Básicos:
```bash
# Construir e subir API + banco
docker compose up -d --build

# Ver o que está rodando
docker compose ps

# Acompanhar os logs
docker compose logs -f api

# Parar, mantendo os dados
docker compose down

# Parar e APAGAR os dados do banco
docker compose down -v
```

➡️ Aprofunde em [`tutorial_Docker.md`](tutorial_Docker.md)

---

## 🚀 Frameworks Back-End

Um framework já traz prontos: rotas, validação, acesso ao banco, autenticação e testes. A mesma rota em cinco deles:

### 1. Laravel (PHP, Completo)
```php
// routes/api.php
Route::get('/livros/{id}', fn (int $id) => Livro::findOrFail($id));
```

### 2. Slim (PHP, Minimalista)
```php
<?php
require 'vendor/autoload.php';

$app = Slim\Factory\AppFactory::create();

$app->get('/livros/{id}', function ($request, $response, array $args) {
    $response->getBody()->write(json_encode(['id' => (int) $args['id']]));
    return $response->withHeader('Content-Type', 'application/json');
});

$app->run();
```

### 3. Flask (Python)
```python
from flask import Flask

app = Flask(__name__)


@app.get("/livros/<int:id>")
def buscar(id):
    return {"id": id}
```

### 4. Express (JavaScript)
```javascript
const express = require('express');
const app = express();

app.get('/livros/:id', (req, res) => {
  res.json({ id: Number(req.params.id) });
});

app.listen(3000);
```

### 5. Spring Boot (Java)
```java
@RestController
public class LivroController {

    private final LivroService service;

    public LivroController(LivroService service) {
        this.service = service;
    }

    @GetMapping("/livros/{id}")
    public Livro buscar(@PathVariable Long id) {
        return service.buscar(id);
    }
}
```

➡️ Aprofunde em [`tutorial_java_spring_boot.md`](tutorial_java_spring_boot.md)

### Comparação entre Frameworks:
| Framework | Linguagem | Curva de aprendizado | Ideal para |
|-----------|-----------|----------------------|------------|
| **Laravel** | PHP | Média | Sistemas completos |
| **Slim** | PHP | Baixa | APIs pequenas |
| **Flask** | Python | Baixa | APIs simples, dados e IA |
| **Express** | JavaScript | Baixa | Mesma linguagem no front e no back |
| **Spring Boot** | Java | Alta | Sistemas corporativos |

> 📌 Na disciplina usamos **PHP puro** primeiro, para entender o que o framework faz por você. Outra tecnologia no projeto depende de aprovação do professor.

---

## ✨ Boas Práticas

### 1. Código Limpo
```php
// ✅ Nomes descritivos e funções pequenas
function calcularMulta(int $diasDeAtraso): float
{
    return $diasDeAtraso * MULTA_POR_DIA;
}

// ❌ Nomes ruins e número mágico
function calc($d)
{
    return $d * 1.5;
}
```

### 2. Git
```bash
# ✅ Commits pequenos e descritivos
git commit -m "feat: adiciona cadastro de livros"
git commit -m "fix: corrige status ao excluir livro"

# ❌ Commits que não dizem nada
git commit -m "mudanças"
```

### 3. API
```
✅ Versione: /api/v1/...
✅ Limite a quantidade de itens das listagens
✅ Use sempre o mesmo formato de erro
✅ Registre os erros no log do servidor
✅ Use HTTPS em produção
```

---

## 📅 Plano de Aulas

Referência de **15 encontros de 4 horas**, a ajustar ao calendário real.

| Encontro | Tema | Material |
|----------|------|----------|
| 1 | Apresentação, HTTP e fundamentos do PHP | Este guia |
| 2 | WebServices, XML e SOAP | [`tutorial_webservices.md`](tutorial_webservices.md) |
| 3 | WSDL e computação em nuvem | [`tutorial_webservices.md`](tutorial_webservices.md) |
| 4 | REST: recursos, verbos e status | [`tutorial_REST_RESTful.md`](tutorial_REST_RESTful.md) |
| 5 | Projeto de APIs, Postman e frameworks | [`tutorial_REST_RESTful.md`](tutorial_REST_RESTful.md) |
| 6 | Back-end I: rotas, camadas e Controller | [`tutorial_backend_php.md`](tutorial_backend_php.md) |
| 7 | Back-end II: MySQL, PDO e Repository | [`tutorial_backend_php.md`](tutorial_backend_php.md) |
| 8 | Back-end III: validação e erros; **entrega N1** | [`tutorial_backend_php.md`](tutorial_backend_php.md) |
| 9 | API externa, CORS e front-end | [`tutorial_backend_php.md`](tutorial_backend_php.md) |
| 10 | Segurança: senhas e JWT | Este guia |
| 11 | Testes e documentação | Este guia |
| 12 | GraphQL I: schema, queries e mutations | [`tutorial_GraphQL.md`](tutorial_GraphQL.md) |
| 13 | GraphQL II: PHP e front-end | Este guia |
| 14 | Docker: imagens, contêineres e volumes | [`tutorial_Docker.md`](tutorial_Docker.md) |
| 15 | Docker Compose e **entrega N2** | [`tutorial_Docker.md`](tutorial_Docker.md) |

---

## 📝 Avaliação

O projeto é **individual** e evolui em duas entregas:

| Nota | Entrega | Valor |
|------|---------|-------|
| **N1** | API REST com banco de dados | 10,0 pontos |
| **N2** | Aplicação completa de back-end | 10,0 pontos |

➡️ Requisitos e critérios em [`projeto_programacao_web_II_N1_N2.md`](projeto_programacao_web_II_N1_N2.md)

---

## 🧭 Roteiro de Aprendizado

### Fase 1: Fundamentos
```
🌐 HTTP
- Requisição e resposta
- Verbos e status
- JSON e XML

🐘 PHP
- Sintaxe e funções
- Orientação a objetos
- Composer

💾 MySQL
- Modelagem
- Chaves estrangeiras
- PDO e consultas preparadas
```

### Fase 2: APIs (Entrega N1)
```
📡 WebServices
- SOAP e WSDL
- IaaS, PaaS e SaaS

🔌 REST
- Recursos e URIs
- CRUD completo
- Postman

🧱 Camadas
- Controller, Service e Repository
- Validação
- Tratamento de erros
```

### Fase 3: Aplicação Completa (Entrega N2)
```
🔐 Segurança
- password_hash
- JWT
- CORS

🧪 Qualidade
- PHPUnit
- OpenAPI/Swagger

🌀 GraphQL
- Schema
- Queries e mutations

🐳 Docker
- Dockerfile
- Compose e volumes
```

### Fase 4: Depois da Disciplina (Contínuo)
```
🚀 Próximos passos
- Laravel
- CI/CD com GitHub Actions
- Cache com Redis
- Filas e mensageria
- Microsserviços
- Kubernetes
```

---

## 🎉 Conclusão

O back-end é onde as ideias viram sistemas de verdade! Comece pelo HTTP, construa uma API pequena e evolua aos poucos: é assim que a N1 se transforma na N2.

### Checklist do Desenvolvedor Back-End:
```
☐ HTTP (verbos, status, cabeçalhos)
☐ JSON e XML
☐ PHP (funções, classes, Composer)
☐ MySQL e PDO
☐ SOAP/WSDL (reconhecer e consumir)
☐ REST (recursos, URIs, CRUD)
☐ Arquitetura em camadas
☐ Validação e tratamento de erros
☐ Autenticação (password_hash, JWT)
☐ CORS e integração com o front-end
☐ Testes (PHPUnit, Postman)
☐ OpenAPI/Swagger
☐ GraphQL
☐ Docker e Docker Compose
☐ Git
☐ Framework (bônus)
```

---

## 📚 Bibliografia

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

## 📎 Links Úteis

- **PHP**: [php.net/manual/pt_BR](https://www.php.net/manual/pt_BR/)
- **PHP: Do Jeito Certo**: [phptherightway.com](https://phptherightway.com)
- **MySQL**: [dev.mysql.com/doc](https://dev.mysql.com/doc/)
- **MDN HTTP**: [developer.mozilla.org](https://developer.mozilla.org/pt-BR/docs/Web/HTTP)
- **OpenAPI**: [swagger.io/specification](https://swagger.io/specification/)
- **GraphQL**: [graphql.org/learn](https://graphql.org/learn/)
- **Docker Docs**: [docs.docker.com](https://docs.docker.com)
- **Postman**: [postman.com](https://www.postman.com)
- **OWASP API Security**: [owasp.org/API-Security](https://owasp.org/API-Security/)
- **ViaCEP** (API pública para prática): [viacep.com.br](https://viacep.com.br)

---

*Centro Universitário Alves Faria — UniAlfa · Curso de ADS · Disciplina de Programação Web II · Professor: George Mendes Marra*
