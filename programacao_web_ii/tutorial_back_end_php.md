# 🐘 Tutorial de Back-End com PHP - Do Zero à API

Um guia passo a passo para quem **nunca viu PHP**! Você começa com um "Olá, mundo" e termina com uma API REST conectada ao banco de dados.

**Curso:** Análise e Desenvolvimento de Sistemas — ADS · **Instituição:** UniAlfa · **Disciplina:** Programação Web II · **Professor:** George Mendes Marra

---

## 📌 Índice

1. [Como Usar Este Tutorial](#-como-usar-este-tutorial)
2. [Lição 1: O que é PHP?](#-lição-1-o-que-é-php)
3. [Lição 2: Preparando o Ambiente](#-lição-2-preparando-o-ambiente)
4. [Lição 3: Variáveis](#-lição-3-variáveis)
5. [Lição 4: Condições](#-lição-4-condições)
6. [Lição 5: Arrays e Repetição](#-lição-5-arrays-e-repetição)
7. [Lição 6: Funções](#-lição-6-funções)
8. [Lição 7: Formulários](#-lição-7-formulários)
9. [Lição 8: Classes](#-lição-8-classes)
10. [Lição 9: Criando o Banco de Dados](#-lição-9-criando-o-banco-de-dados)
11. [Lição 10: Conectando o PHP ao Banco](#-lição-10-conectando-o-php-ao-banco)
12. [Lição 11: Sua Primeira API](#-lição-11-sua-primeira-api)
13. [Lição 12: Organizando em Camadas](#-lição-12-organizando-em-camadas)
14. [Lição 13: Testando a API no Postman](#-lição-13-testando-a-api-no-postman)
15. [Lição 14: Front-End e Serviços Externos](#-lição-14-front-end-e-serviços-externos)
16. [Agora é a Sua Vez: o Projeto N1](#-agora-é-a-sua-vez-o-projeto-n1)
17. [Erros Comuns](#-erros-comuns)
18. [Alternativa: Rodando com Docker](#-alternativa-rodando-com-docker)
19. [Conclusão](#-conclusão)
20. [Links Úteis](#-links-úteis)

---

## 🎯 Como Usar Este Tutorial

Você já sabe HTML, CSS, JavaScript e um pouco de Java. Isso ajuda muito: a lógica é a mesma, só muda a forma de escrever.

- ⌨️ **Digite os exemplos** em vez de copiar e colar. É digitando que se aprende a sintaxe.
- ▶️ **Execute cada um** e confira o resultado antes de seguir.
- ✏️ **Faça os exercícios** no fim de cada lição.
- 🔁 **Siga a ordem**: cada lição usa a anterior.

| Etapa | Lições | Você será capaz de |
|-------|--------|--------------------|
| 🌱 **Linguagem** | 1 a 8 | Escrever páginas em PHP |
| 💾 **Banco de dados** | 9 e 10 | Listar e gravar registros |
| 🔌 **API** | 11 a 14 | Criar a API da sua entrega N1 |

---

## 📖 Lição 1: O que é PHP?

PHP é uma linguagem que roda **no servidor**. O JavaScript que você conhece roda no navegador.

```
1. Navegador pede ola.php → 2. Servidor EXECUTA o PHP → 3. Navegador recebe só o resultado
```

> 💡 **Pense assim:** O JavaScript é o garçom fazendo algo na sua mesa. O PHP é o cozinheiro: você recebe o prato pronto e nunca vê a receita.

| | JavaScript (Web I) | PHP (Web II) |
|---|---|---|
| **Onde roda** | No navegador | No servidor |
| **O usuário vê o código?** | Sim | Não |
| **Acessa o banco de dados?** | Não diretamente | Sim |

Por isso, senhas e regras importantes ficam no PHP, nunca no JavaScript.

---

## 🧰 Lição 2: Preparando o Ambiente

O **XAMPP** instala de uma vez o PHP, o servidor web (Apache), o banco de dados e o phpMyAdmin.

1. Baixe em [apachefriends.org](https://www.apachefriends.org) uma versão com **PHP 8.2 ou mais recente** e instale.
2. Abra o **XAMPP Control Panel** e clique em **Start** no **Apache** e no **MySQL**.
3. Abra `http://localhost` no navegador. Se aparecer a página do XAMPP, está pronto.
4. Dentro da pasta `htdocs`, crie uma pasta chamada `web2`:

| Sistema | Pasta |
|---------|-------|
| **Windows** | `C:\xampp\htdocs\web2` |
| **macOS** | `/Applications/XAMPP/htdocs/web2` |
| **Linux** | `/opt/lampp/htdocs/web2` |

5. Abra a pasta `web2` no VS Code.

### Seu primeiro programa

Crie o arquivo `ola.php` na pasta `web2`:

```php
<?php
echo 'Olá, mundo!';
```

Abra **`http://localhost/web2/ola.php`**. Apareceu "Olá, mundo!"? Parabéns, você programou no back-end! 🎉

- `<?php` avisa que dali em diante é código PHP.
- `echo` escreve na resposta que vai para o navegador.
- Todo comando termina com **ponto e vírgula**.

> ⚠️ **Não abra o arquivo com dois cliques.** O endereço precisa começar com `http://localhost`. Se começar com `file://`, o PHP não é executado.

### PHP dentro do HTML

Crie `pagina.php`:

```php
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <title>Minha primeira página PHP</title>
</head>
<body>
    <h1>Bem-vindo!</h1>
    <p>Hoje é <?php echo date('d/m/Y'); ?></p>
    <p>2 + 3 = <?= 2 + 3 ?></p>
</body>
</html>
```

`<?= ... ?>` é um atalho para `<?php echo ... ?>`. Agora use **Exibir código-fonte** no navegador: o PHP sumiu, ficou só o resultado.

### ✏️ Pratique
1. Mostre o seu nome em um `<h2>`.
2. Mostre a hora atual com `date('H:i')`.

---

## 📦 Lição 3: Variáveis

Toda variável começa com **`$`**, e não é preciso declarar o tipo.

```php
<?php
$nome = 'Ana';      // texto (string)
$idade = 20;        // número inteiro (int)
$altura = 1.65;     // número decimal (float)
$matriculada = true; // verdadeiro ou falso (bool)
$telefone = null;   // sem valor

// O ponto junta textos
echo 'Nome: ' . $nome . '<br>';

// Entre aspas DUPLAS, a variável é substituída pelo valor
echo "Idade: $idade anos<br>";

// Entre aspas SIMPLES, não é
echo 'Idade: $idade anos<br>';

// var_dump mostra o tipo e o valor: ótimo para descobrir erros
var_dump($altura);
```

**Resultado:**
```
Nome: Ana
Idade: 20 anos
Idade: $idade anos
float(1.65)
```

| | Java | JavaScript | PHP |
|---|---|---|---|
| **Criar** | `String nome = "Ana";` | `const nome = 'Ana';` | `$nome = 'Ana';` |
| **Juntar textos** | `a + b` | `a + b` | `$a . $b` |
| **Mostrar** | `System.out.println(a)` | `console.log(a)` | `echo $a;` |

```php
// ✅ Ponto junta textos
echo 'Olá, ' . $nome;

// ❌ Mais é só para somar números: aqui dá erro
echo 'Olá, ' + $nome;
```

### ✏️ Pratique
1. Crie variáveis com nome, preço e quantidade de um produto e mostre: `Caneta: 3 unidades, total R$ 7.50`.
2. Troque o texto do preço por `number_format($total, 2, ',', '.')` e veja a diferença.

---

## 🔀 Lição 4: Condições

```php
<?php
$nota = 7.5;

if ($nota >= 6) {
    echo 'Aprovado';
} elseif ($nota >= 4) {
    echo 'Recuperação';
} else {
    echo 'Reprovado';
}

echo '<br>';

// == compara só o valor; === compara o valor E o tipo
var_dump(5 == '5');  // bool(true)
var_dump(5 === '5'); // bool(false)

// ?? usa o segundo valor quando o primeiro não existe ou é null
$apelido = null;
echo $apelido ?? 'Sem apelido';
```

| Operador | Significado |
|----------|-------------|
| `===` / `!==` | Igual / diferente, em valor **e** tipo |
| `>` `<` `>=` `<=` | Comparações |
| `&&` | E |
| `\|\|` | OU |
| `!` | NÃO |
| `??` | Valor padrão, se não existir |

> 💡 Como no JavaScript, prefira sempre **`===`**.

### ✏️ Pratique
1. Dada uma idade, mostre "Entrada gratuita" para menores de 12 anos ou maiores de 60. Para os demais, mostre "R$ 20,00".

---

## 🔁 Lição 5: Arrays e Repetição

O array do PHP faz o papel da lista **e** do objeto do JavaScript. É a estrutura mais usada da linguagem.

```php
<?php
// Lista simples: as posições começam em 0
$frutas = ['maçã', 'banana', 'uva'];
echo $frutas[0] . '<br>'; // maçã

$frutas[] = 'manga';      // adiciona no final
echo count($frutas) . ' frutas<br>';

// Array associativo: cada valor tem um nome (chave)
$livro = [
    'titulo' => 'Dom Casmurro',
    'ano'    => 1899,
];
echo $livro['titulo'] . '<br>';

// Lista de livros: é assim que os dados vêm do banco
$livros = [
    ['titulo' => 'Dom Casmurro', 'ano' => 1899],
    ['titulo' => 'A Hora da Estrela', 'ano' => 1977],
];

foreach ($livros as $livro) {
    echo "{$livro['titulo']} foi lançado em {$livro['ano']}<br>";
}
```

Leia `foreach ($livros as $livro)` como: **"para cada livro da lista de livros"**.

> ⚠️ Entre aspas duplas, um item de array precisa de **chaves**: `"{$livro['titulo']}"`.

### ✏️ Pratique
1. Crie uma lista com 3 produtos (nome e preço) e mostre todos em uma `<ul>`.
2. Use uma variável `$total` para somar os preços dentro do `foreach`.

---

## 🧩 Lição 6: Funções

Uma função guarda um trecho de código com nome, para usar quantas vezes quiser.

```php
<?php
function calcularMedia(float $nota1, float $nota2): float
{
    return ($nota1 + $nota2) / 2;
}

function situacao(float $media): string
{
    if ($media >= 6) {
        return 'Aprovado';
    }
    return 'Reprovado';
}

$media = calcularMedia(8, 5);
echo "Média: $media - " . situacao($media); // Média: 6.5 - Aprovado
```

- `float $nota1` - O tipo de cada entrada
- `: float` depois dos parênteses - O tipo do que a função devolve
- `return` - Devolve o resultado e encerra a função

> ⚠️ **Diferente do JavaScript:** dentro da função, você não enxerga as variáveis de fora. Tudo de que ela precisa deve ser recebido nos parênteses.

### Funções prontas que você vai usar muito
| Função | O que faz |
|--------|-----------|
| `trim($texto)` | Tira os espaços do começo e do fim |
| `mb_strlen($texto)` | Conta os caracteres, inclusive acentos |
| `count($lista)` | Conta os itens do array |
| `is_int($valor)` | Verifica se é um número inteiro |
| `json_encode($dados)` | Transforma array em JSON |
| `json_decode($json, true)` | Transforma JSON em array |

### ✏️ Pratique
1. Crie `calcularDesconto(float $preco, float $percentual): float`.
2. Crie uma função que receba uma lista de notas e devolva a média.

---

## 📝 Lição 7: Formulários

É aqui que o front-end de Web I encontra o back-end. Crie `formulario.php`:

```php
<?php
$nome = '';
$erro = '';

// Só entra aqui depois que o usuário clica em Enviar
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $nome = trim($_POST['nome'] ?? '');

    if ($nome === '') {
        $erro = 'Digite o seu nome.';
    }
}
?>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <title>Formulário</title>
</head>
<body>
    <form method="post">
        <label>Nome: <input type="text" name="nome"></label>
        <button type="submit">Enviar</button>
    </form>

    <?php if ($erro !== ''): ?>
        <p style="color: red"><?= $erro ?></p>
    <?php elseif ($nome !== ''): ?>
        <p>Olá, <?= htmlspecialchars($nome) ?>!</p>
    <?php endif; ?>
</body>
</html>
```

### O que acontece:
```
1. Você abre a página          → método GET  → mostra o formulário vazio
2. Você digita e clica Enviar  → método POST → o PHP lê $_POST['nome']
```

- **`$_POST`** é um array com os campos enviados. A chave é o **`name`** do `<input>`.
- **`$_GET`** é igual, mas lê o endereço: em `pagina.php?cidade=Goiânia`, use `$_GET['cidade']`.
- **`$_SERVER['REQUEST_METHOD']`** diz se a requisição é GET ou POST.

### 🔐 Duas regras de segurança
```php
// ✅ SEMPRE valide no PHP, mesmo que o HTML tenha "required"
if (trim($_POST['nome'] ?? '') === '') { ... }

// ✅ SEMPRE use htmlspecialchars ao mostrar algo que o usuário digitou
echo htmlspecialchars($nome);

// ❌ NUNCA mostre direto: alguém pode digitar um <script> (ataque XSS)
echo $nome;
```

> 🧪 **Experimente:** envie `<b>teste</b>`. Depois retire o `htmlspecialchars`, envie de novo e compare.

### ✏️ Pratique
1. Acrescente o campo idade e mostre se a pessoa é maior de idade.
2. Faça uma calculadora com dois números e a operação. O que acontece na divisão por zero?

---

## 🧱 Lição 8: Classes

Você já conhece orientação a objetos do Java. Em PHP é quase igual:

```php
<?php
class Livro
{
    private string $titulo;
    private int $estoque;

    public function __construct(string $titulo, int $estoque)
    {
        $this->titulo = $titulo;
        $this->estoque = $estoque;
    }

    public function emprestar(): void
    {
        if ($this->estoque === 0) {
            throw new Exception('Não há exemplares disponíveis.');
        }
        $this->estoque--;
    }

    public function getEstoque(): int
    {
        return $this->estoque;
    }
}

$livro = new Livro('Dom Casmurro', 1);
$livro->emprestar();
echo 'Estoque: ' . $livro->getEstoque() . '<br>'; // Estoque: 0

try {
    $livro->emprestar(); // não há mais exemplares
} catch (Exception $erro) {
    echo 'Erro: ' . $erro->getMessage();
}
```

| Java | PHP |
|------|-----|
| `this.titulo` | `$this->titulo` |
| `livro.emprestar()` | `$livro->emprestar()` |
| `public Livro(...)` | `public function __construct(...)` |
| `public int getEstoque()` | `public function getEstoque(): int` |

> 💡 O ponto do Java vira a **seta `->`**, porque em PHP o ponto já serve para juntar textos.

- `throw` avisa que algo deu errado e interrompe o método.
- `try/catch` captura esse aviso e decide o que fazer.

### ✏️ Pratique
1. Crie o método `devolver()`, que aumenta o estoque.
2. Crie a classe `Conta`, com `depositar` e `sacar`. O saque sem saldo deve lançar uma exceção.

---

## 💾 Lição 9: Criando o Banco de Dados

1. Abra **`http://localhost/phpmyadmin`**.
2. Clique em **Novo**, digite `web2`, escolha `utf8mb4_unicode_ci` e clique em **Criar**.
3. Com o banco `web2` selecionado, abra a aba **SQL**, cole o código abaixo e clique em **Executar**:

```sql
SET NAMES utf8mb4;

CREATE TABLE autores (
    id   INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(120) NOT NULL
) DEFAULT CHARSET=utf8mb4;

CREATE TABLE livros (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    titulo   VARCHAR(200) NOT NULL,
    ano      INT NOT NULL,
    autor_id INT NOT NULL,
    FOREIGN KEY (autor_id) REFERENCES autores (id)
) DEFAULT CHARSET=utf8mb4;

INSERT INTO autores (nome) VALUES
    ('Machado de Assis'),
    ('Clarice Lispector'),
    ('Cora Coralina');

INSERT INTO livros (titulo, ano, autor_id) VALUES
    ('Dom Casmurro', 1899, 1),
    ('Memórias Póstumas de Brás Cubas', 1881, 1),
    ('A Hora da Estrela', 1977, 2);
```

Clique na tabela `livros`: os três livros devem aparecer.

### Entendendo as tabelas:
```
autores                      livros
┌────┬──────────────────┐    ┌────┬───────────────┬──────┬──────────┐
│ id │ nome             │    │ id │ titulo        │ ano  │ autor_id │
├────┼──────────────────┤    ├────┼───────────────┼──────┼──────────┤
│ 1  │ Machado de Assis │◄───│ 1  │ Dom Casmurro  │ 1899 │ 1        │
└────┴──────────────────┘    └────┴───────────────┴──────┴──────────┘
```

- `PRIMARY KEY` identifica cada linha, e `AUTO_INCREMENT` gera o número sozinho.
- `FOREIGN KEY` liga o livro ao autor e impede usar um autor que não existe.

### ✏️ Pratique
1. Na aba SQL, liste só os livros lançados depois de 1890.
2. Tente cadastrar um livro com `autor_id` 99 e leia a mensagem de erro.

---

## 🔗 Lição 10: Conectando o PHP ao Banco

O **PDO** é a ferramenta do PHP para conversar com bancos de dados.

### 1. O arquivo de conexão

Crie `conexao.php` na pasta `web2`. Ele será aproveitado pelas outras páginas:

```php
<?php
$pdo = new PDO('mysql:host=localhost;dbname=web2;charset=utf8mb4', 'root', '');

// Se um comando SQL falhar, o PHP avisa com uma exceção
$pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);

// Cada linha do banco vira um array associativo
$pdo->setAttribute(PDO::ATTR_DEFAULT_FETCH_MODE, PDO::FETCH_ASSOC);

// Números do banco chegam como números, e o MySQL prepara as consultas
$pdo->setAttribute(PDO::ATTR_EMULATE_PREPARES, false);
```

No XAMPP, o usuário é `root` e a senha é vazia. Isso só serve para estudar no seu computador.

### 2. Listar e cadastrar

Crie `livros.php`:

```php
<?php
require 'conexao.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $titulo = trim($_POST['titulo'] ?? '');
    $ano = (int) ($_POST['ano'] ?? 0);

    if ($titulo !== '' && $ano > 0) {
        $comando = $pdo->prepare(
            'INSERT INTO livros (titulo, ano, autor_id) VALUES (:titulo, :ano, 1)'
        );
        $comando->execute(['titulo' => $titulo, 'ano' => $ano]);

        // Volta para a lista, para o F5 não cadastrar de novo
        header('Location: livros.php');
        exit;
    }
}

$livros = $pdo->query('SELECT titulo, ano FROM livros ORDER BY titulo')->fetchAll();
?>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <title>Livros</title>
</head>
<body>
    <h1>Livros</h1>
    <ul>
        <?php foreach ($livros as $livro): ?>
            <li><?= htmlspecialchars($livro['titulo']) ?> (<?= $livro['ano'] ?>)</li>
        <?php endforeach; ?>
    </ul>

    <form method="post">
        <input type="text" name="titulo" placeholder="Título" required>
        <input type="number" name="ano" placeholder="Ano" required>
        <button type="submit">Cadastrar</button>
    </form>
</body>
</html>
```

Abra `http://localhost/web2/livros.php` e cadastre um livro. Depois confira no phpMyAdmin: ele está lá!

### O que há de novo:
| Código | O que faz |
|--------|-----------|
| `require 'conexao.php'` | Inclui o outro arquivo, como se estivesse escrito ali |
| `query(...)` | Executa um SQL fixo, sem dados do usuário |
| `fetchAll()` | Devolve todas as linhas em um array |
| `prepare(...)` | Prepara o SQL, com `:titulo` no lugar do valor |
| `execute([...])` | Envia os valores e executa |
| `header('Location: ...')` | Manda o navegador para outra página |

### 🔐 Por que usar prepare?
```php
// ❌ NUNCA: o usuário consegue alterar o seu comando SQL
$pdo->query("SELECT * FROM livros WHERE titulo = '$titulo'");

// ✅ SEMPRE: o valor vai separado do comando
$comando = $pdo->prepare('SELECT * FROM livros WHERE titulo = :titulo');
$comando->execute(['titulo' => $titulo]);
```

O primeiro caso permite o **SQL Injection**, um dos ataques mais conhecidos da web.

### ✏️ Pratique
1. Mostre também o nome do autor, usando `JOIN`.
2. Troque o autor fixo por um `<select>` preenchido com os autores do banco.

---

## 🔌 Lição 11: Sua Primeira API

Até aqui, o PHP devolveu **HTML**, que só serve para o navegador. Uma **API** devolve **JSON**, que serve para qualquer sistema: site, aplicativo ou outro servidor.

Crie `api.php` na pasta `web2`:

```php
<?php
require 'conexao.php';

header('Content-Type: application/json; charset=utf-8');

$metodo = $_SERVER['REQUEST_METHOD'];

if ($metodo === 'GET') {
    $livros = $pdo->query('SELECT id, titulo, ano FROM livros ORDER BY titulo')->fetchAll();
    echo json_encode($livros, JSON_UNESCAPED_UNICODE);

} elseif ($metodo === 'POST') {
    // O JSON enviado pelo cliente vira um array do PHP
    $dados = json_decode(file_get_contents('php://input'), true);
    $titulo = trim($dados['titulo'] ?? '');
    $ano = (int) ($dados['ano'] ?? 0);

    if ($titulo === '' || $ano <= 0) {
        http_response_code(422);
        echo json_encode(['erro' => 'Informe o título e o ano.'], JSON_UNESCAPED_UNICODE);
        exit;
    }

    $comando = $pdo->prepare(
        'INSERT INTO livros (titulo, ano, autor_id) VALUES (:titulo, :ano, 1)'
    );
    $comando->execute(['titulo' => $titulo, 'ano' => $ano]);

    http_response_code(201);
    echo json_encode(['id' => (int) $pdo->lastInsertId()]);

} else {
    http_response_code(405);
    echo json_encode(['erro' => 'Método não permitido.'], JSON_UNESCAPED_UNICODE);
}
```

Abra `http://localhost/web2/api.php`: os mesmos livros, agora em JSON.

### Testando o cadastro no Postman

O navegador só faz GET pelo endereço. Para o POST, use o [Postman](https://www.postman.com):

1. Escolha o método **POST** e o endereço `http://localhost/web2/api.php`.
2. Em **Body**, marque **raw** e escolha **JSON**.
3. Digite e clique em **Send**:

```json
{"titulo": "Quincas Borba", "ano": 1891}
```

A resposta deve ter o status **201**. Envie agora um título vazio: o status deve ser **422**.

### O que há de novo:
| Código | O que faz |
|--------|-----------|
| `header('Content-Type: application/json...')` | Avisa que a resposta é JSON |
| `file_get_contents('php://input')` | Lê o corpo da requisição. O `$_POST` não funciona com JSON |
| `http_response_code(201)` | Define o código de status |
| `exit` | Encerra o programa ali mesmo |

### ✏️ Pratique
1. Faça `api.php?id=1` devolver só aquele livro, ou o status 404.
2. Aceite o método DELETE com `api.php?id=1`.

---

## 🏢 Lição 12: Organizando em Camadas

O `api.php` funciona, mas mistura tudo: requisição, regras e SQL. Com mais tabelas, ele ficaria enorme. A solução é **dividir as responsabilidades**:

```
Requisição → Controller → Service → Repository → MySQL
```

| Camada | Pergunta que responde | No restaurante |
|--------|-----------------------|----------------|
| **Controller** | O que o cliente pediu? | Garçom |
| **Service** | Isso é permitido? Os dados estão certos? | Chef |
| **Repository** | Como buscar ou gravar no banco? | Responsável pela despensa |

### Instalando o projeto pronto

1. Copie a pasta **`api-livros`** para dentro de `htdocs`, ao lado de `web2`.
2. Copie `config.exemplo.php` com o nome **`config.php`**.
3. No `config.php`, troque a última parte da linha do token, para ficar assim:

```php
'api_token' => getenv('API_TOKEN') ?: 'aula123',
```

4. Abra `http://localhost/api-livros/public/api/v1/livros`.

Ele usa o mesmo banco `web2` da lição 9.

### As pastas:
```
api-livros/
├── public/               ← a única pasta que a internet pode acessar
│   ├── .htaccess         ← manda todos os endereços para o index.php
│   ├── index.php         ← a porta de entrada
│   └── livros.html       ← página de exemplo
├── src/
│   ├── funcoes.php           ← funções de apoio
│   ├── ApiException.php      ← erro com código HTTP
│   ├── LivroController.php
│   ├── LivroService.php
│   ├── LivroRepository.php
│   └── CepService.php
├── sql/banco.sql
├── config.exemplo.php    ← vai para o GitHub
└── config.php            ← NÃO vai para o GitHub
```

Agora vamos ler o código **de baixo para cima**, do banco até a requisição.

### 1. Repository: só SQL

É o mesmo `prepare` e `execute` da lição 10, agora dentro de uma classe.

```php
<?php
// REPOSITORY: a única classe que conhece SQL.
class LivroRepository
{
    private PDO $pdo;

    public function __construct(PDO $pdo)
    {
        $this->pdo = $pdo;
    }

    public function listar(): array
    {
        $sql = 'SELECT livros.id, livros.titulo, livros.ano, livros.autor_id, autores.nome AS autor
                FROM livros
                JOIN autores ON autores.id = livros.autor_id
                ORDER BY livros.titulo
                LIMIT 100';
        return $this->pdo->query($sql)->fetchAll();
    }

    public function buscar(int $id): ?array
    {
        $comando = $this->pdo->prepare(
            'SELECT livros.id, livros.titulo, livros.ano, livros.autor_id, autores.nome AS autor
             FROM livros
             JOIN autores ON autores.id = livros.autor_id
             WHERE livros.id = :id'
        );
        $comando->execute(['id' => $id]);

        // fetch() devolve false quando não encontra nada
        $livro = $comando->fetch();
        return $livro === false ? null : $livro;
    }

    public function inserir(string $titulo, int $ano, int $autorId): int
    {
        $comando = $this->pdo->prepare(
            'INSERT INTO livros (titulo, ano, autor_id) VALUES (:titulo, :ano, :autor_id)'
        );
        $comando->execute(['titulo' => $titulo, 'ano' => $ano, 'autor_id' => $autorId]);
        return (int) $this->pdo->lastInsertId();
    }

    public function atualizar(int $id, string $titulo, int $ano, int $autorId): void
    {
        $comando = $this->pdo->prepare(
            'UPDATE livros SET titulo = :titulo, ano = :ano, autor_id = :autor_id WHERE id = :id'
        );
        $comando->execute(['titulo' => $titulo, 'ano' => $ano, 'autor_id' => $autorId, 'id' => $id]);
    }

    public function excluir(int $id): void
    {
        $comando = $this->pdo->prepare('DELETE FROM livros WHERE id = :id');
        $comando->execute(['id' => $id]);
    }

    public function autorExiste(int $autorId): bool
    {
        $comando = $this->pdo->prepare('SELECT id FROM autores WHERE id = :id');
        $comando->execute(['id' => $autorId]);
        return $comando->fetch() !== false;
    }
}
```

> 💡 O `?` em `?array` significa "um array **ou** null".

### 2. Service: validação e regras

Repare que não existe SQL aqui. Quando algo está errado, ele lança uma `ApiException` com o código HTTP.

```php
<?php
// SERVICE: valida os dados e aplica as regras. Não conhece SQL.
class LivroService
{
    private LivroRepository $repository;

    public function __construct(LivroRepository $repository)
    {
        $this->repository = $repository;
    }

    public function listar(): array
    {
        return $this->repository->listar();
    }

    public function buscar(int $id): array
    {
        $livro = $this->repository->buscar($id);

        if ($livro === null) {
            throw new ApiException(404, 'Livro não encontrado.');
        }
        return $livro;
    }

    public function criar(array $dados): array
    {
        $this->validar($dados);
        $id = $this->repository->inserir(trim($dados['titulo']), $dados['ano'], $dados['autor_id']);
        return $this->buscar($id);
    }

    public function atualizar(int $id, array $dados): array
    {
        $this->buscar($id); // se não existir, para aqui com 404
        $this->validar($dados);
        $this->repository->atualizar($id, trim($dados['titulo']), $dados['ano'], $dados['autor_id']);
        return $this->buscar($id);
    }

    public function excluir(int $id): void
    {
        $this->buscar($id);
        $this->repository->excluir($id);
    }

    private function validar(array $dados): void
    {
        $titulo = $dados['titulo'] ?? null;
        $ano = $dados['ano'] ?? null;
        $autorId = $dados['autor_id'] ?? null;
        $erros = [];

        if (!is_string($titulo) || trim($titulo) === '' || mb_strlen(trim($titulo)) > 200) {
            $erros['titulo'] = 'Obrigatório, com até 200 caracteres.';
        }
        if (!is_int($ano) || $ano < 1000 || $ano > (int) date('Y')) {
            $erros['ano'] = 'Deve ser um número entre 1000 e o ano atual.';
        }
        if (!is_int($autorId) || !$this->repository->autorExiste($autorId)) {
            $erros['autor_id'] = 'Deve ser o id de um autor cadastrado.';
        }

        if (count($erros) > 0) {
            throw new ApiException(422, 'Dados inválidos.', $erros);
        }
    }
}
```

`src/ApiException.php`, a nossa exceção. O `extends` funciona como no Java:

```php
<?php
// Um erro que sabe qual código HTTP deve ser devolvido ao cliente.
class ApiException extends Exception
{
    public int $status;
    public array $detalhes;

    public function __construct(int $status, string $mensagem, array $detalhes = [])
    {
        parent::__construct($mensagem);
        $this->status = $status;
        $this->detalhes = $detalhes;
    }
}
```

### 3. Controller: a requisição

Ele só olha o método e o id e chama o Service:

```php
<?php
// CONTROLLER: entende a requisição HTTP e escolhe o que fazer.
class LivroController
{
    private LivroService $service;

    public function __construct(LivroService $service)
    {
        $this->service = $service;
    }

    // $id é null em /livros e um número em /livros/42
    public function atender(string $metodo, ?int $id): void
    {
        if ($metodo === 'GET' && $id === null) {
            responder(200, $this->service->listar());

        } elseif ($metodo === 'GET') {
            responder(200, $this->service->buscar($id));

        } elseif ($metodo === 'POST' && $id === null) {
            responder(201, $this->service->criar(lerJson()));

        } elseif ($metodo === 'PUT' && $id !== null) {
            responder(200, $this->service->atualizar($id, lerJson()));

        } elseif ($metodo === 'DELETE' && $id !== null) {
            $this->service->excluir($id);
            responder(204);

        } else {
            throw new ApiException(405, 'Método não permitido.');
        }
    }
}
```

### 4. Funções de apoio

```php
<?php
function conectar(array $config): PDO
{
    $endereco = "mysql:host={$config['db_host']};dbname={$config['db_nome']};charset=utf8mb4";

    $pdo = new PDO($endereco, $config['db_user'], $config['db_senha']);
    $pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
    $pdo->setAttribute(PDO::ATTR_DEFAULT_FETCH_MODE, PDO::FETCH_ASSOC);
    $pdo->setAttribute(PDO::ATTR_EMULATE_PREPARES, false);
    return $pdo;
}

// Envia a resposta em JSON com o código de status
function responder(int $status, ?array $dados = null): void
{
    http_response_code($status);

    if ($dados !== null) {
        header('Content-Type: application/json; charset=utf-8');
        echo json_encode($dados, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
    }
}

// Lê o JSON enviado pelo cliente
function lerJson(): array
{
    $dados = json_decode(file_get_contents('php://input'), true);

    if (!is_array($dados)) {
        throw new ApiException(400, 'Envie os dados em formato JSON.');
    }
    return $dados;
}

// Confere o cabeçalho  Authorization: Bearer SEU_TOKEN
function exigirToken(string $tokenCorreto): void
{
    $recebido = $_SERVER['HTTP_AUTHORIZATION'] ?? $_SERVER['REDIRECT_HTTP_AUTHORIZATION'] ?? '';

    if ($tokenCorreto === '' || !hash_equals("Bearer $tokenCorreto", $recebido)) {
        throw new ApiException(401, 'Token ausente ou inválido.');
    }
}
```

### 5. index.php: a porta de entrada

Toda requisição passa por este arquivo. Siga os comentários numerados:

```php
<?php
// Toda requisição da API começa aqui.

// O erro detalhado vai para o log, nunca para a tela do usuário
ini_set('display_errors', '0');
ini_set('log_errors', '1');

// __DIR__ é a pasta deste arquivo (public)
require __DIR__ . '/../src/ApiException.php';
require __DIR__ . '/../src/funcoes.php';
require __DIR__ . '/../src/LivroRepository.php';
require __DIR__ . '/../src/LivroService.php';
require __DIR__ . '/../src/LivroController.php';
require __DIR__ . '/../src/CepService.php';

try {
    // 1. Carrega as configurações
    $arquivo = __DIR__ . '/../config.php';
    if (!file_exists($arquivo)) {
        $arquivo = __DIR__ . '/../config.exemplo.php';
    }
    $config = require $arquivo;

    // 2. CORS: libera os sites autorizados a usar a API pelo navegador
    $origem = $_SERVER['HTTP_ORIGIN'] ?? '';
    if (in_array($origem, $config['origens_permitidas'], true)) {
        header("Access-Control-Allow-Origin: $origem");
        header('Access-Control-Allow-Methods: GET, POST, PUT, DELETE');
        header('Access-Control-Allow-Headers: Content-Type, Authorization');
    }

    $metodo = $_SERVER['REQUEST_METHOD'];
    if ($metodo === 'OPTIONS') { // pergunta que o navegador faz antes do POST
        responder(204);
        exit;
    }

    // 3. Descobre o que foi pedido: /api/v1/livros/42 -> recurso "livros", id "42"
    $caminho = parse_url($_SERVER['REQUEST_URI'], PHP_URL_PATH);
    $pedacos = explode('/api/v1/', $caminho);
    $partes = explode('/', trim($pedacos[1] ?? '', '/'));
    $recurso = $partes[0];
    $id = $partes[1] ?? null;

    if (count($partes) > 2 || ($id !== null && !ctype_digit($id))) {
        throw new ApiException(404, 'Endereço não encontrado.');
    }

    // 4. Só quem tem o token pode cadastrar, alterar ou excluir
    if ($metodo !== 'GET') {
        exigirToken($config['api_token']);
    }

    // 5. Chama quem sabe resolver o pedido
    if ($recurso === 'livros') {
        $repository = new LivroRepository(conectar($config));
        $service = new LivroService($repository);
        $controller = new LivroController($service);
        $controller->atender($metodo, $id === null ? null : (int) $id);

    } elseif ($recurso === 'ceps' && $metodo === 'GET' && $id !== null && strlen($id) === 8) {
        $cepService = new CepService();
        responder(200, $cepService->buscar($id));

    } else {
        throw new ApiException(404, 'Endereço não encontrado.');
    }

} catch (ApiException $erro) {
    // Erros previstos: o cliente recebe a explicação
    $resposta = ['status' => $erro->status, 'erro' => $erro->getMessage()];
    if (count($erro->detalhes) > 0) {
        $resposta['detalhes'] = $erro->detalhes;
    }
    responder($erro->status, $resposta);

} catch (Throwable $erro) {
    // Erros inesperados: o detalhe vai só para o log
    error_log((string) $erro);
    responder(500, ['status' => 500, 'erro' => 'Erro interno do servidor.']);
}
```

O `.htaccess` é o que permite usar `/api/v1/livros` sem existir uma pasta com esse nome:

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

### Acompanhe uma requisição: `GET /api/v1/livros/1`
```
1. .htaccess        manda para o index.php
2. index.php        recurso = "livros", id = 1
3. LivroController  é GET com id → chama buscar(1)
4. LivroService     pede o livro 1 e, se não existir, lança o erro 404
5. LivroRepository  SELECT ... WHERE livros.id = :id
6. responder()      devolve o JSON com status 200
```

### ✏️ Pratique
1. Escreva, no mesmo formato, o caminho de `DELETE /api/v1/livros/99`.
2. Em qual arquivo você mexeria para: (a) limitar o título a 100 caracteres, (b) ordenar por ano, (c) aceitar o método PATCH?

---

## 🧪 Lição 13: Testando a API no Postman

Endereço base: `http://localhost/api-livros/public/api/v1`

| Método | Endereço | O que faz | Status |
|--------|----------|-----------|--------|
| GET | `/livros` | Lista | 200 |
| GET | `/livros/1` | Busca um | 200 ou 404 |
| POST | `/livros` 🔒 | Cadastra | 201 ou 422 |
| PUT | `/livros/1` 🔒 | Altera | 200, 404 ou 422 |
| DELETE | `/livros/1` 🔒 | Exclui | 204 ou 404 |

🔒 Precisa do **token**: na aba **Authorization**, escolha **Bearer Token** e digite `aula123`.

Corpo para o POST e o PUT:
```json
{"titulo": "Laços de Família", "ano": 1960, "autor_id": 2}
```

### Teste também os erros:
```
☐ GET /livros/999                          → 404
☐ POST sem token                           → 401
☐ POST com {"titulo": ""}                  → 422, com a lista de problemas
☐ POST com um texto que não é JSON         → 400
☐ DELETE /livros, sem id                   → 405
```

> 💡 Uma boa API não é a que nunca dá erro. É a que **explica** o erro.

---

## 🌍 Lição 14: Front-End e Serviços Externos

*(Conteúdo do encontro 9, para a entrega N2.)*

### 1. O front-end consumindo a API

Abra `http://localhost/api-livros/public/livros.html`:

```html
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <title>Livros</title>
</head>
<body>
    <h1>Livros</h1>
    <ul id="lista"></ul>

    <script>
        async function carregar() {
            const resposta = await fetch('api/v1/livros');
            const livros = await resposta.json();

            for (const livro of livros) {
                const item = document.createElement('li');
                item.textContent = `${livro.titulo} (${livro.ano}), de ${livro.autor}`;
                document.getElementById('lista').append(item);
            }
        }
        carregar();
    </script>
</body>
</html>
```

Você já conhece o `fetch` de Web I. A novidade é que agora **a API é sua**.

> ⚠️ **Nunca escreva o token no JavaScript**: qualquer visitante consegue lê-lo. Por isso a página só lista os livros. Para cadastrar, o usuário precisa fazer login, assunto da aula de segurança.

### 2. O que é CORS?

Se o front-end estiver em **outro endereço**, como o Live Server em `http://localhost:5500`, o navegador bloqueia o acesso até a API autorizar. É isso que faz o passo 2 do `index.php`, com a lista `origens_permitidas` do `config.php`.

### 3. Seu back-end consumindo outra API

Abra `http://localhost/api-livros/public/api/v1/ceps/01001000`:

```php
<?php
// Consulta um serviço externo: o ViaCEP.
class CepService
{
    public function buscar(string $cep): array
    {
        $curl = curl_init("https://viacep.com.br/ws/$cep/json/");
        curl_setopt($curl, CURLOPT_RETURNTRANSFER, true); // devolve o texto em vez de imprimir
        curl_setopt($curl, CURLOPT_TIMEOUT, 5);           // espera no máximo 5 segundos
        $resposta = curl_exec($curl);
        $status = curl_getinfo($curl, CURLINFO_RESPONSE_CODE);

        if ($resposta === false || $status !== 200) {
            throw new ApiException(502, 'O serviço de CEP não respondeu.');
        }

        $endereco = json_decode($resposta, true);

        if (!is_array($endereco) || isset($endereco['erro'])) {
            throw new ApiException(404, 'CEP não encontrado.');
        }
        return [
            'cep'    => $endereco['cep'],
            'rua'    => $endereco['logradouro'],
            'cidade' => $endereco['localidade'],
            'uf'     => $endereco['uf'],
        ];
    }
}
```

O **cURL** funciona como o `fetch`, só que no servidor.

---

## 🎓 Agora é a Sua Vez: o Projeto N1

Para criar a API do **seu tema**, siga esta ordem. Termine e teste cada passo antes do próximo:

```
☐ 1. Desenhe as 3 tabelas no papel, com as ligações entre elas
☐ 2. Escreva o seu banco.sql e teste no phpMyAdmin
☐ 3. Copie a pasta api-livros e renomeie para o seu tema
☐ 4. Crie o Repository da primeira tabela
☐ 5. Crie o Service, com as suas validações
☐ 6. Crie o Controller
☐ 7. Inclua os arquivos e a nova rota no index.php
☐ 8. Teste tudo no Postman
☐ 9. Repita para as outras tabelas
☐ 10. Apague o que sobrou de livros e escreva o README
```

A API de livros é o exemplo da aula e não pode ser entregue como projeto. Os requisitos estão em [`projeto_programacao_web_II_N1_N2.md`](projeto_programacao_web_II_N1_N2.md).

### Desafios extras
- 🥉 Busca por título: `/livros?titulo=casmurro`
- 🥈 Método PATCH, que altera só os campos enviados
- 🥇 Impedir livro repetido do mesmo autor, com status 409

---

## 🚑 Erros Comuns

| O que aparece | O que fazer |
|---------------|-------------|
| O código PHP aparece na tela | Abra por `http://localhost/...`, e não com dois cliques |
| `syntax error, unexpected...` | Veja a linha indicada **e a anterior**: costuma faltar `;`, `)` ou aspas |
| `Undefined variable $nome` | Variável não criada, ou digitada diferente. `$Nome` e `$nome` são diferentes |
| `Undefined array key "nome"` | O campo não veio. Use `?? ''` e confira o `name` do input |
| `Unsupported operand types` ou `A non-numeric value` | Você usou `+` para juntar textos. Use o ponto |
| `Cannot modify header information` | Algo foi impresso antes do `header()`, até mesmo um espaço antes de `<?php` |
| `Connection refused` ou `No such file or directory` ao conectar | O MySQL está parado. Clique em Start no XAMPP |
| `Access denied for user` | Usuário ou senha do banco errados |
| `Unknown database 'web2'` | O banco não foi criado, ou tem outro nome |
| `Table ... doesn't exist` | O `banco.sql` não foi executado no banco certo |
| Erro 404 do Apache na API | Falta o arquivo `public/.htaccess`, que pode estar oculto |
| Erro 500 na API | Veja o log: botão **Logs** do Apache, no XAMPP |
| Hora errada com `date()` | Use `date_default_timezone_set('America/Sao_Paulo');` |

### Como encontrar um erro:
```php
// Mostra o conteúdo da variável e para o programa
var_dump($dados);
exit;
```

> 💡 Leia a mensagem com calma. Ela quase sempre diz **o arquivo e a linha**.

---

## 🐳 Alternativa: Rodando com Docker

Não quer instalar o XAMPP? Com o Docker instalado, abra o terminal na pasta `api-livros`:

```bash
docker compose up -d --build
```

A API fica em `http://localhost:8080/api/v1/livros`, com o token `token-local`, e o banco já vem preenchido. Se alterar o código, rode o comando de novo. Você vai aprender a criar esses arquivos no encontro 14.

---

## 🎉 Conclusão

Você saiu do "Olá, mundo" e chegou a uma API em camadas, com banco de dados, validação e segurança básica!

### Checklist:
```
☐ Sei criar e executar um arquivo PHP
☐ Uso variáveis, condições, arrays e foreach
☐ Crio funções com tipos
☐ Recebo e valido dados de formulário
☐ Crio classes e trato exceções
☐ Conecto ao banco com PDO
☐ Uso prepare em todo SQL com dados do usuário
☐ Devolvo JSON com o status correto
☐ Sei explicar o papel de Controller, Service e Repository
☐ Testo a API no Postman, inclusive os erros
```

---

## 📎 Links Úteis

- **Manual do PHP em português**: [php.net/manual/pt_BR](https://www.php.net/manual/pt_BR/)
- **PHP: Do Jeito Certo**: [phptherightway.com](https://phptherightway.com)
- **Guia da disciplina**: [`programacao_web_ii.md`](programacao_web_ii.md)
- **Tutorial de REST**: [`tutorial_REST_RESTful.md`](tutorial_REST_RESTful.md)

---

*Centro Universitário Alves Faria — UniAlfa · Curso de ADS · Disciplina de Programação Web II · Professor: George Mendes Marra*
