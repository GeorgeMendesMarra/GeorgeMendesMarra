# 🐘 Tutorial — Back-End com PHP e MySQL

Uma API REST em camadas, feita com **PHP puro**, do computador do aluno até a hospedagem com cPanel.

**Curso:** Análise e Desenvolvimento de Sistemas — ADS · **Instituição:** UniAlfa · **Disciplina:** Programação Web II · **Professor:** George Mendes Marra

---

## 📌 Índice

1. [O que vamos construir](#1-o-que-vamos-construir)
2. [Estrutura do projeto](#2-estrutura-do-projeto)
3. [Banco de dados](#3-banco-de-dados)
4. [Configuração e conexão](#4-configuração-e-conexão)
5. [Ponto de entrada e rotas](#5-ponto-de-entrada-e-rotas)
6. [Camada Repository](#6-camada-repository)
7. [Camada Service](#7-camada-service)
8. [Camada Controller](#8-camada-controller)
9. [Rodando no computador](#9-rodando-no-computador)
10. [Testando a API](#10-testando-a-api)
11. [Consumindo no front-end](#11-consumindo-no-front-end)
12. [Publicando no cPanel](#12-publicando-no-cpanel)
13. [E o SOAP?](#13-e-o-soap)
14. [Problemas comuns](#14-problemas-comuns)
15. [Exercícios](#15-exercícios)
16. [Próximos passos](#16-próximos-passos)

---

## 1. O que vamos construir

| Verbo | URI | O que faz | Status |
|---|---|---|---|
| GET | `/api/v1/livros` | Lista | 200 |
| GET | `/api/v1/livros/{id}` | Detalha | 200, 404 |
| POST | `/api/v1/livros` 🔒 | Cria | 201, 400, 401, 409, 422 |
| PUT | `/api/v1/livros/{id}` 🔒 | Substitui por inteiro | 200, 400, 401, 404, 409, 422 |
| PATCH | `/api/v1/livros/{id}` 🔒 | Altera só o que foi enviado | 200, 400, 401, 404, 409, 422 |
| DELETE | `/api/v1/livros/{id}` 🔒 | Remove | 204, 401, 404 |
| GET | `/api/v1/ceps/{cep}` | Consulta o ViaCEP | 200, 404, 502 |

🔒 exige o cabeçalho `Authorization: Bearer SEU_TOKEN`.

**Requisitos:** PHP 8.3 com `pdo_mysql`, `mbstring` e `curl`; MySQL 8.0.

> 💡 **Por que PHP puro antes do Laravel?** Para enxergar o que o framework faz por você: rotas, injeção de dependência, validação e acesso ao banco.

---

## 2. Estrutura do projeto

```
api-livros/
├── public/               ← única pasta acessível pela internet
│   ├── .htaccess
│   └── index.php         ← toda requisição entra por aqui
├── src/
│   ├── Controller/       ← HTTP
│   ├── Service/          ← regras e validação
│   ├── Repository/       ← SQL
│   ├── Database.php
│   └── HttpException.php
├── sql/banco.sql
├── exemplo-front/index.html
├── config.exemplo.php    ← vai para o GitHub
├── config.php            ← NÃO vai para o GitHub
├── Dockerfile
└── docker-compose.yml
```

```
Requisição → index.php → Controller → Service → Repository → MySQL
                          (HTTP)      (regras)    (SQL)
```

Comparando com o Spring Boot:

| Spring Boot | Neste projeto |
|---|---|
| `@RestController` e `@GetMapping` | `LivroController` e a lista `$rotas` |
| `@Service` | `LivroService` |
| `JpaRepository` | `LivroRepository` com PDO |
| `@Valid` | método `validar()` |
| `@RestControllerAdvice` | `try/catch` do `index.php` |
| `application.properties` | `config.php` |

---

## 3. Banco de dados

`sql/banco.sql`

```sql
-- Importe pelo phpMyAdmin com o banco da disciplina já selecionado.

SET NAMES utf8mb4;

CREATE TABLE autores (
    id   INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(120) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE livros (
    id        INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    titulo    VARCHAR(200) NOT NULL,
    ano       SMALLINT NOT NULL,
    autor_id  INT UNSIGNED NOT NULL,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_livros_autor FOREIGN KEY (autor_id) REFERENCES autores (id),
    CONSTRAINT uk_livros_titulo_autor UNIQUE (titulo, autor_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO autores (id, nome) VALUES
    (1, 'Machado de Assis'),
    (2, 'Clarice Lispector'),
    (3, 'Cora Coralina');

INSERT INTO livros (titulo, ano, autor_id) VALUES
    ('Dom Casmurro', 1899, 1),
    ('Memórias Póstumas de Brás Cubas', 1881, 1),
    ('A Hora da Estrela', 1977, 2);
```

A chave estrangeira impede um livro com autor inexistente. A chave única impede cadastrar o mesmo título duas vezes para o mesmo autor.

---

## 4. Configuração e conexão

`config.exemplo.php`

```php
<?php
// Copie este arquivo para config.php e preencha os valores.
// O config.php está no .gitignore: ele NUNCA vai para o GitHub.
// No Docker não é preciso copiar: os valores vêm das variáveis de ambiente.

return [
    'db_host'  => getenv('DB_HOST') ?: 'localhost',
    'db_nome'  => getenv('DB_NOME') ?: '',
    'db_user'  => getenv('DB_USER') ?: '',
    'db_senha' => getenv('DB_SENHA') ?: '',

    // Exigido em POST, PUT, PATCH e DELETE. Vazio = escrita bloqueada.
    // Gere um com: php -r "echo bin2hex(random_bytes(32));"
    'api_token' => getenv('API_TOKEN') ?: '',

    // Sites que podem chamar a API pelo navegador (CORS).
    'origens_permitidas' => [
        'https://georgemendesmarra.eti.br',
        'http://localhost:5500',
        'http://127.0.0.1:5500',
    ],
];
```

`src/Database.php`

```php
<?php
declare(strict_types=1);

namespace App;

use PDO;

class Database
{
    public static function conectar(array $config): PDO
    {
        $dsn = "mysql:host={$config['db_host']};dbname={$config['db_nome']};charset=utf8mb4";

        return new PDO($dsn, $config['db_user'], $config['db_senha'], [
            PDO::ATTR_ERRMODE            => PDO::ERRMODE_EXCEPTION,
            PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
            PDO::ATTR_EMULATE_PREPARES   => false,
        ]);
    }
}
```

- `ERRMODE_EXCEPTION`: erro de SQL vira exceção, em vez de passar despercebido.
- `EMULATE_PREPARES => false`: o próprio MySQL prepara a consulta, e números voltam como números no JSON.

---

## 5. Ponto de entrada e rotas

`public/.htaccess`

```apache
Require all granted
Options -Indexes

RewriteEngine On

# Em hospedagem compartilhada, o Apache pode não repassar este cabeçalho ao PHP.
RewriteRule .* - [E=HTTP_AUTHORIZATION:%{HTTP:Authorization}]

# Tudo que não for um arquivo real vai para o index.php
RewriteCond %{REQUEST_FILENAME} !-f
RewriteRule ^ index.php [L]
```

`src/HttpException.php`

```php
<?php
declare(strict_types=1);

namespace App;

use RuntimeException;

/** Erro que vira uma resposta HTTP com status e mensagem para o cliente. */
class HttpException extends RuntimeException
{
    public function __construct(
        public readonly int $status,
        string $mensagem,
        public readonly array $detalhes = [],
    ) {
        parent::__construct($mensagem);
    }
}
```

`public/index.php`

```php
<?php
declare(strict_types=1);

use App\Controller\CepController;
use App\Controller\LivroController;
use App\Database;
use App\HttpException;
use App\Repository\LivroRepository;
use App\Service\LivroService;

// Em produção, o erro vai para o log, nunca para a tela do usuário.
ini_set('display_errors', '0');
ini_set('log_errors', '1');

$raiz = dirname(__DIR__);

// App\Service\LivroService  ->  src/Service/LivroService.php
spl_autoload_register(function (string $classe) use ($raiz): void {
    $arquivo = $raiz . '/src/' . str_replace(['App\\', '\\'], ['', '/'], $classe) . '.php';
    if (is_file($arquivo)) {
        require $arquivo;
    }
});

function responder(int $status, mixed $dados = null): void
{
    http_response_code($status);
    if ($dados !== null) {
        header('Content-Type: application/json; charset=utf-8');
        echo json_encode($dados, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR);
    }
}

function lerJson(): array
{
    $dados = json_decode(file_get_contents('php://input'), true);
    if (!is_array($dados)) {
        throw new HttpException(400, 'O corpo da requisição deve ser um objeto JSON válido.');
    }
    return $dados;
}

function exigirToken(string $esperado): void
{
    $cabecalho = $_SERVER['HTTP_AUTHORIZATION'] ?? $_SERVER['REDIRECT_HTTP_AUTHORIZATION'] ?? '';
    if ($esperado === '' || !hash_equals('Bearer ' . $esperado, $cabecalho)) {
        header('WWW-Authenticate: Bearer');
        throw new HttpException(401, 'Token ausente ou inválido.');
    }
}

try {
    $config = require is_file("$raiz/config.php") ? "$raiz/config.php" : "$raiz/config.exemplo.php";

    // --- CORS ---
    $origem = $_SERVER['HTTP_ORIGIN'] ?? '';
    header('Vary: Origin');
    if (in_array($origem, $config['origens_permitidas'], true)) {
        header("Access-Control-Allow-Origin: $origem");
        header('Access-Control-Allow-Methods: GET, POST, PUT, PATCH, DELETE');
        header('Access-Control-Allow-Headers: Content-Type, Authorization');
    }

    $metodo = $_SERVER['REQUEST_METHOD'];
    if ($metodo === 'OPTIONS') {
        responder(204);
        exit;
    }
    if (in_array($metodo, ['POST', 'PUT', 'PATCH', 'DELETE'], true)) {
        exigirToken($config['api_token']);
    }

    // --- Montagem das camadas: Controller -> Service -> Repository ---
    // As funções só criam os objetos quando a rota realmente é usada.
    $livros = fn () => new LivroController(
        new LivroService(new LivroRepository(Database::conectar($config)))
    );
    $ceps = fn () => new CepController();

    // --- Rotas: [final do caminho, [verbo => ação]] ---
    // Sem ^ no início, a API funciona na raiz ou em uma pasta (/ana_silva/public/api/v1/livros).
    $rotas = [
        ['#/api/v1/livros$#', [
            'GET'  => fn () => $livros()->listar(),
            'POST' => fn () => $livros()->criar(lerJson()),
        ]],
        ['#/api/v1/livros/(\d{1,9})$#', [
            'GET'    => fn ($id) => $livros()->buscar((int) $id),
            'PUT'    => fn ($id) => $livros()->substituir((int) $id, lerJson()),
            'PATCH'  => fn ($id) => $livros()->alterar((int) $id, lerJson()),
            'DELETE' => fn ($id) => $livros()->excluir((int) $id),
        ]],
        ['#/api/v1/ceps/(\d{8})$#', [
            'GET' => fn ($cep) => $ceps()->buscar($cep),
        ]],
    ];

    $caminho = rtrim(parse_url($_SERVER['REQUEST_URI'], PHP_URL_PATH) ?: '/', '/');

    foreach ($rotas as [$padrao, $acoes]) {
        if (!preg_match($padrao, $caminho, $partes)) {
            continue;
        }
        if (!isset($acoes[$metodo])) {
            header('Allow: ' . implode(', ', array_keys($acoes)));
            throw new HttpException(405, 'Método não permitido para este recurso.');
        }
        [$status, $dados] = $acoes[$metodo](...array_slice($partes, 1));
        responder($status, $dados);
        exit;
    }

    throw new HttpException(404, 'Rota não encontrada.');
} catch (HttpException $e) {
    $corpo = ['status' => $e->status, 'erro' => $e->getMessage()];
    if ($e->detalhes !== []) {
        $corpo['detalhes'] = $e->detalhes;
    }
    responder($e->status, $corpo);
} catch (Throwable $e) {
    error_log((string) $e);
    responder(500, ['status' => 500, 'erro' => 'Erro interno do servidor.']);
}
```

Repare em três decisões:

1. **O erro 500 não mostra detalhes.** A mensagem real vai para o log. Exibi-la revelaria nomes de tabelas e caminhos do servidor.
2. **`hash_equals`** compara o token em tempo constante, o que dificulta descobri-lo por tentativa.
3. **CORS não é autenticação.** Ele só orienta o navegador; Postman e `curl` o ignoram. Quem protege a escrita é o token.

---

## 6. Camada Repository

`src/Repository/LivroRepository.php`

```php
<?php
declare(strict_types=1);

namespace App\Repository;

use PDO;

/** Única camada que conhece SQL. */
class LivroRepository
{
    private const SELECT = 'SELECT l.id, l.titulo, l.ano, l.autor_id, a.nome AS autor
                            FROM livros l JOIN autores a ON a.id = l.autor_id';

    public function __construct(private PDO $pdo)
    {
    }

    public function listar(): array
    {
        return $this->pdo->query(self::SELECT . ' ORDER BY l.titulo LIMIT 100')->fetchAll();
    }

    public function buscar(int $id): ?array
    {
        $stmt = $this->pdo->prepare(self::SELECT . ' WHERE l.id = :id');
        $stmt->execute(['id' => $id]);
        return $stmt->fetch() ?: null;
    }

    public function autorExiste(int $autorId): bool
    {
        $stmt = $this->pdo->prepare('SELECT 1 FROM autores WHERE id = :id');
        $stmt->execute(['id' => $autorId]);
        return (bool) $stmt->fetchColumn();
    }

    public function inserir(array $livro): int
    {
        $stmt = $this->pdo->prepare(
            'INSERT INTO livros (titulo, ano, autor_id) VALUES (:titulo, :ano, :autor_id)'
        );
        $stmt->execute($livro);
        return (int) $this->pdo->lastInsertId();
    }

    public function atualizar(int $id, array $livro): void
    {
        $stmt = $this->pdo->prepare(
            'UPDATE livros SET titulo = :titulo, ano = :ano, autor_id = :autor_id WHERE id = :id'
        );
        $stmt->execute($livro + ['id' => $id]);
    }

    public function excluir(int $id): void
    {
        $stmt = $this->pdo->prepare('DELETE FROM livros WHERE id = :id');
        $stmt->execute(['id' => $id]);
    }
}
```

> ⚠️ **Nunca monte SQL juntando texto do usuário**, como em `"WHERE id = $id"`. Isso abre a porta para SQL Injection. Use sempre `prepare()` com parâmetros.

---

## 7. Camada Service

`src/Service/LivroService.php`

```php
<?php
declare(strict_types=1);

namespace App\Service;

use App\HttpException;
use App\Repository\LivroRepository;
use PDOException;

/** Regras de negócio e validação. Não conhece SQL nem HTTP de entrada. */
class LivroService
{
    private const CAMPOS = ['titulo', 'ano', 'autor_id'];

    public function __construct(private LivroRepository $repositorio)
    {
    }

    public function listar(): array
    {
        return $this->repositorio->listar();
    }

    public function buscar(int $id): array
    {
        return $this->repositorio->buscar($id)
            ?? throw new HttpException(404, "Livro $id não encontrado.");
    }

    public function criar(array $dados): array
    {
        $livro = $this->validar($dados);
        $id = $this->gravar(fn () => $this->repositorio->inserir($livro));
        return $this->buscar($id);
    }

    public function substituir(int $id, array $dados): array
    {
        $this->buscar($id);
        $livro = $this->validar($dados);
        $this->gravar(fn () => $this->repositorio->atualizar($id, $livro));
        return $this->buscar($id);
    }

    /** PATCH: o que não foi enviado continua com o valor atual. */
    public function alterar(int $id, array $dados): array
    {
        return $this->substituir($id, array_merge($this->buscar($id), $dados));
    }

    public function excluir(int $id): void
    {
        $this->buscar($id);
        $this->repositorio->excluir($id);
    }

    private function validar(array $dados): array
    {
        $erros = [];
        $titulo = is_string($dados['titulo'] ?? null) ? trim($dados['titulo']) : '';
        $ano = $dados['ano'] ?? null;
        $autorId = $dados['autor_id'] ?? null;

        if ($titulo === '' || mb_strlen($titulo) > 200) {
            $erros['titulo'] = 'Obrigatório, com até 200 caracteres.';
        }
        if (!is_int($ano) || $ano < 1000 || $ano > (int) date('Y') + 1) {
            $erros['ano'] = 'Deve ser um número inteiro entre 1000 e o próximo ano.';
        }
        if (!is_int($autorId) || !$this->repositorio->autorExiste($autorId)) {
            $erros['autor_id'] = 'Deve ser o id de um autor cadastrado.';
        }
        if ($erros !== []) {
            throw new HttpException(422, 'Dados inválidos.', $erros);
        }

        return array_combine(self::CAMPOS, [$titulo, $ano, $autorId]);
    }

    /** Traduz a violação de chave única do MySQL (erro 1062) em 409 Conflict. */
    private function gravar(callable $acao): mixed
    {
        try {
            return $acao();
        } catch (PDOException $e) {
            if (($e->errorInfo[1] ?? null) === 1062) {
                throw new HttpException(409, 'Este autor já tem um livro com esse título.');
            }
            throw $e;
        }
    }
}
```

**PUT ou PATCH?** O PUT recebe o livro completo, e a falta de um campo gera 422. O PATCH completa o que faltou com os valores atuais.

---

## 8. Camada Controller

`src/Controller/LivroController.php`

```php
<?php
declare(strict_types=1);

namespace App\Controller;

use App\Service\LivroService;

/** Recebe a requisição, chama o service e devolve [status, dados]. */
class LivroController
{
    public function __construct(private LivroService $service)
    {
    }

    public function listar(): array
    {
        return [200, $this->service->listar()];
    }

    public function buscar(int $id): array
    {
        return [200, $this->service->buscar($id)];
    }

    public function criar(array $dados): array
    {
        $livro = $this->service->criar($dados);
        $caminho = rtrim((string) parse_url($_SERVER['REQUEST_URI'], PHP_URL_PATH), '/');
        header("Location: $caminho/{$livro['id']}");
        return [201, $livro];
    }

    public function substituir(int $id, array $dados): array
    {
        return [200, $this->service->substituir($id, $dados)];
    }

    public function alterar(int $id, array $dados): array
    {
        return [200, $this->service->alterar($id, $dados)];
    }

    public function excluir(int $id): array
    {
        $this->service->excluir($id);
        return [204, null];
    }
}
```

`src/Controller/CepController.php` — consumo de um serviço externo:

```php
<?php
declare(strict_types=1);

namespace App\Controller;

use App\HttpException;

/** Consome um WebService externo (ViaCEP) a partir do back-end. */
class CepController
{
    public function buscar(string $cep): array
    {
        $curl = curl_init("https://viacep.com.br/ws/$cep/json/");
        curl_setopt_array($curl, [
            CURLOPT_RETURNTRANSFER => true,
            CURLOPT_CONNECTTIMEOUT => 3,
            CURLOPT_TIMEOUT        => 5,
        ]);
        $resposta = curl_exec($curl);
        $status = curl_getinfo($curl, CURLINFO_RESPONSE_CODE);

        $dados = is_string($resposta) ? json_decode($resposta, true) : null;
        if ($status !== 200 || !is_array($dados)) {
            throw new HttpException(502, 'O serviço de CEP não respondeu corretamente.');
        }
        if (isset($dados['erro'])) {
            throw new HttpException(404, "CEP $cep não encontrado.");
        }

        return [200, [
            'cep'    => $dados['cep'] ?? $cep,
            'rua'    => $dados['logradouro'] ?? '',
            'bairro' => $dados['bairro'] ?? '',
            'cidade' => $dados['localidade'] ?? '',
            'uf'     => $dados['uf'] ?? '',
        ]];
    }
}
```

Os **tempos limite** importam: sem eles, se o ViaCEP travar, a sua API trava junto.

---

## 9. Rodando no computador

### Opção A — Docker (recomendada)

```bash
docker compose up -d --build
```

A API fica em `http://localhost:8080/api/v1/livros`, e o token local é `token-local`. Se alterar o código PHP, rode o comando de novo.

Para apagar tudo, **inclusive os dados do banco**, e recomeçar:

```bash
docker compose down -v
```

`Dockerfile`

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

`docker-compose.yml`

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

### Opção B — PHP e MySQL instalados

1. Crie um banco e importe `sql/banco.sql`.
2. Copie `config.exemplo.php` para `config.php` e preencha.
3. Rode:

```bash
php -S localhost:8080 -t public public/index.php
```

Esse servidor é só para desenvolvimento.

---

## 10. Testando a API

No Postman ou no terminal (no Windows, prefira o Postman ou o Git Bash):

```bash
# Listar
curl http://localhost:8080/api/v1/livros

# Criar
curl -i -X POST http://localhost:8080/api/v1/livros \
  -H "Authorization: Bearer token-local" \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Laços de Família","ano":1960,"autor_id":2}'

# Alterar só o ano
curl -X PATCH http://localhost:8080/api/v1/livros/4 \
  -H "Authorization: Bearer token-local" \
  -H "Content-Type: application/json" \
  -d '{"ano":1961}'

# Excluir
curl -i -X DELETE http://localhost:8080/api/v1/livros/4 \
  -H "Authorization: Bearer token-local"
```

Exemplo de erro de validação (422):

```json
{
  "status": 422,
  "erro": "Dados inválidos.",
  "detalhes": {
    "titulo": "Obrigatório, com até 200 caracteres.",
    "autor_id": "Deve ser o id de um autor cadastrado."
  }
}
```

Teste também o que deve **falhar**: sem token (401), id inexistente (404), livro repetido (409) e JSON quebrado (400).

---

## 11. Consumindo no front-end

`exemplo-front/index.html`

```html
<!DOCTYPE html>
<html lang="pt-BR">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Livros</title>
</head>
<body>
  <h1>Livros</h1>
  <ul id="lista"></ul>
  <p id="aviso" role="status"></p>

  <script>
    // Ao publicar, troque pelo endereço do seu subdomínio.
    const API = 'http://localhost:8080/api/v1';

    async function carregar() {
      const aviso = document.getElementById('aviso');
      try {
        const resposta = await fetch(`${API}/livros`);
        if (!resposta.ok) throw new Error(`HTTP ${resposta.status}`);
        const livros = await resposta.json();

        for (const livro of livros) {
          const item = document.createElement('li');
          // textContent (e não innerHTML) evita ataque XSS.
          item.textContent = `${livro.titulo} (${livro.ano}), de ${livro.autor}`;
          document.getElementById('lista').append(item);
        }
      } catch (erro) {
        aviso.textContent = 'Não foi possível carregar os livros.';
        console.error(erro);
      }
    }
    carregar();
  </script>
</body>
</html>
```

Abra com o **Live Server** do VS Code, na porta 5500, que já está liberada em `origens_permitidas`. Abrir o arquivo com dois cliques não funciona, porque a origem `file://` não está na lista.

> ⚠️ **Nunca coloque o token no JavaScript do site.** Qualquer visitante consegue lê-lo. Por isso este exemplo só lista. Para cadastrar pela tela, é preciso login com JWT, tema da aula de segurança.

---

## 12. Publicando no cPanel

**Quem publica é o professor, depois de revisar o código.** Em hospedagem compartilhada, todo PHP da conta costuma rodar com o mesmo usuário e poderia ler arquivos de outros sites.

1. **PHP:** confirme que o domínio usa PHP 8.3 com `pdo_mysql`, `mbstring` e `curl`.
2. **Banco:** em *Database Wizard*, crie o banco e um usuário com senha forte. Marque só `SELECT`, `INSERT`, `UPDATE` e `DELETE`. Anote os nomes completos, com o prefixo da conta.
3. **Tabelas:** no *phpMyAdmin*, selecione o banco e importe `sql/banco.sql`.
4. **Código:** em *Controle de Versão do Git*, clone o repositório para uma pasta **fora** de `public_html`, como `api-livros`. Sem Git, envie a pasta pelo Gerenciador de Arquivos.
5. **Subdomínio:** crie um, como `web2.seudominio.com.br`, com a raiz em **`api-livros/public`**. Se o painel só aceitar pastas dentro de `public_html`, coloque o projeto lá: o `.htaccess` da raiz bloqueia o acesso direto aos outros arquivos.
6. **Configuração:** no servidor, copie `config.exemplo.php` para `config.php` e preencha banco, usuário, senha e um token longo. Use `localhost` como host.
7. **Teste:** abra `https://web2.seudominio.com.br/api/v1/livros`.

Para atualizar depois, use *Update from Remote* no painel do Git. O `config.php` não é afetado, porque está no `.gitignore`.

### Um projeto e um banco por aluno

Com a turma toda, use **um só subdomínio** e uma pasta por aluno, cada uma com o próprio `config.php`:

```
web2/                        ← raiz do subdomínio
├── ana_silva/               ← projeto completo, config.php com o banco da ana_silva
│   ├── config.php
│   └── public/
└── beto/                    ← projeto completo, config.php com o banco do beto
    ├── config.php
    └── public/
```

O endereço de cada API fica assim: `https://web2.seudominio.com.br/ana_silva/public/api/v1/livros`.

Não apague o `.htaccess` da raiz de cada projeto: é ele que impede o acesso direto aos arquivos fora de `public/`.

### Checklist antes de publicar

```
☐ A raiz do subdomínio é a pasta public/ (ou há uma pasta por aluno, com o .htaccess da raiz)
☐ config.php existe só no servidor
☐ O token é longo e diferente do usado em aula
☐ O site responde em https://
☐ O endereço .../config.php NÃO mostra o arquivo
☐ Nenhum dado pessoal real no banco
☐ Backup feito
```

---

## 13. E o SOAP?

Algumas hospedagens não trazem a extensão `soap` ativa. Há três caminhos:

1. Ativar em *Select PHP Version → Extensions*, se o painel oferecer.
2. Fazer a aula no Docker: o `Dockerfile` deste projeto já instala a extensão.
3. Consumir o serviço **sem** a extensão, montando o envelope XML e enviando com `curl`. É trabalhoso, mas mostra o que o SOAP realmente é.

---

## 14. Problemas comuns

| Sintoma | Causa provável |
|---|---|
| 500 em toda consulta | Dados errados no `config.php`; veja o log de erros do PHP |
| 404 do Apache (página HTML) | `.htaccess` não enviado (arquivo oculto) ou raiz do subdomínio errada |
| 403 em tudo | O subdomínio aponta para `api-livros`, e não para `api-livros/public` |
| 401 com o token certo | O cabeçalho não chegou ao PHP; confira o `public/.htaccess` |
| PUT, PATCH ou DELETE com 403 em HTML | Firewall da hospedagem (ModSecurity); fale com o suporte |
| "blocked by CORS policy" | A origem do front não está em `origens_permitidas` |
| Acentos quebrados | O banco ou a conexão não usa `utf8mb4` |

---

## 15. Exercícios

1. Crie o recurso `/api/v1/autores` com CRUD completo. Qual status devolver ao excluir um autor que tem livros?
2. Acrescente a busca `GET /api/v1/livros?titulo=casmurro` com consulta preparada.
3. Implemente paginação com `?pagina=2&tamanho=10` e um limite máximo de itens.
4. Crie uma terceira tabela, `categorias`, e relacione com livros.
5. Mostre a seus colegas um ataque de SQL Injection em uma cópia **local** e explique por que o `prepare()` o impede.

---

## 16. Próximos passos

| Tema da ementa | Em PHP |
|---|---|
| Framework | Refazer esta API em Laravel ou Slim e comparar |
| Autenticação | `password_hash` e JWT com `firebase/php-jwt` |
| Testes | PHPUnit, começando pelo `LivroService` |
| Documentação | OpenAPI/Swagger |
| GraphQL | `webonyx/graphql-php` |

---

*Centro Universitário Alves Faria — UniAlfa · Curso de ADS · Disciplina de Programação Web II · Professor: George Mendes Marra*
