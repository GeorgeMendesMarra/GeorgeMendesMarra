# 📦 Guia de JAR em Java para Iniciantes

> **Para quem é este guia?** Para quem já sabe escrever e executar um programa Java simples, mas **nunca trabalhou com arquivos `.jar`**.
> Você vai sair daqui sabendo criar, abrir, executar e usar um JAR (de **um** ou de **vários** arquivos Java), em **Windows, Linux e macOS**, e entendendo o que fazer quando algo dá errado.

---

## 📑 Índice

1. [O que é um arquivo JAR?](#1--o-que-é-um-arquivo-jar)
2. [Antes de começar: o que você precisa](#2--antes-de-começar-o-que-você-precisa)
3. [Seu primeiro JAR, passo a passo](#3--seu-primeiro-jar-passo-a-passo)
   - [3.1 O programa que vamos empacotar](#31-o-programa-que-vamos-empacotar)
   - [3.2 Windows](#32-windows)
   - [3.3 Linux](#33-linux)
   - [3.4 macOS](#34-macos)
   - [3.5 JAR com vários arquivos Java](#35-jar-com-vários-arquivos-java)
4. [Entendendo o comando `jar`](#4--entendendo-o-comando-jar)
5. [O arquivo MANIFEST.MF](#5--o-arquivo-manifestmf)
6. [Projetos com pacotes](#6--projetos-com-pacotes)
7. [Abrindo e inspecionando um JAR](#7--abrindo-e-inspecionando-um-jar)
8. [Usando um JAR como biblioteca](#8--usando-um-jar-como-biblioteca)
9. [Colocando arquivos (recursos) dentro do JAR](#9--colocando-arquivos-recursos-dentro-do-jar)
10. [Gerando JAR com Maven e Gradle](#10--gerando-jar-com-maven-e-gradle)
11. [Erros comuns e como resolver](#11--erros-comuns-e-como-resolver)
12. [Tópicos avançados (opcional)](#12--tópicos-avançados-opcional)
13. [Cola rápida de comandos](#13--cola-rápida-de-comandos)
14. [Boas práticas](#14--boas-práticas)
15. [Exercícios](#15--exercícios)
16. [Glossário](#16--glossário)

---

## 1. 🎯 O que é um arquivo JAR?

**JAR** significa **J**ava **AR**chive (arquivo Java). É um arquivo `.jar` que guarda **vários arquivos dentro de um só**.

### Uma analogia

Imagine que você precisa enviar por e-mail 200 fotos. Em vez de anexar uma por uma, você coloca todas numa pasta e compacta em um `.zip`. Um arquivo só, mais fácil de enviar e guardar.

**O JAR é a mesma ideia, só que para programas Java.**

Um programa Java real tem dezenas ou centenas de arquivos `.class` (o código já compilado), além de imagens, textos de configuração e outros recursos. O JAR reúne tudo isso em **um único arquivo**.

### Um fato que ajuda muito

> **Um JAR é, tecnicamente, um arquivo ZIP.** Se você renomear `programa.jar` para `programa.zip`, consegue abrir com qualquer programa de descompactação e ver o que há dentro.

A diferença é que o JAR tem uma pasta especial chamada `META-INF`, com um arquivo de informações sobre o conteúdo (o **manifesto**, que veremos na seção 5).

### Para que serve?

| Uso | Exemplo |
|:----|:--------|
| **Distribuir um programa** | Você entrega `calculadora.jar` e a pessoa executa com um comando ou duplo clique |
| **Distribuir uma biblioteca** | Bibliotecas como JUnit e Gson chegam até você como `.jar` |
| **Organizar o projeto** | Um arquivo no lugar de centenas de `.class` soltos |
| **Garantir autoria** | O JAR pode ser assinado digitalmente (seção 12) |

### O que tem dentro de um JAR?

```
meu-app.jar
├── META-INF/
│   └── MANIFEST.MF          ← informações sobre o JAR
├── com/
│   └── exemplo/
│       └── Main.class       ← código compilado
├── imagens/
│   └── logo.png             ← recursos (imagens, textos...)
└── config/
    └── app.properties
```

> 💡 **Importante:** o JAR guarda código **compilado** (`.class`), não o código-fonte (`.java`). Para criar um JAR, primeiro é preciso compilar.

---

## 2. 🧰 Antes de começar: o que você precisa

Você precisa do **JDK** (Java Development Kit), e não apenas do JRE. O JDK traz as ferramentas `javac` (compilador) e `jar` (criador de JAR).

### Verifique se já está instalado

Abra o terminal:
- **Windows:** tecle `Win + R`, digite `cmd` e Enter (ou use o PowerShell)
- **Linux:** abra o aplicativo "Terminal" (em muitas distribuições, `Ctrl + Alt + T`)
- **macOS:** abra o aplicativo "Terminal" (Spotlight: `Cmd + Espaço` e digite "Terminal")

Execute:

```bash
java -version
javac -version
jar --version
```

Se os três comandos mostrarem uma versão (por exemplo, `javac 17.0.9`), **está tudo pronto**.

### Se aparecer "comando não encontrado" ou "não é reconhecido"

Instale um JDK (versão 17 ou mais recente é uma boa escolha):

| Sistema | Como instalar |
|:--------|:--------------|
| **Windows** | Baixe o instalador do [Adoptium Temurin](https://adoptium.net) e marque a opção para adicionar ao `PATH` |
| **Ubuntu/Debian** | `sudo apt update && sudo apt install openjdk-17-jdk` |
| **Fedora** | `sudo dnf install java-17-openjdk-devel` |
| **macOS** | Com Homebrew: `brew install openjdk@17` (ou use o instalador do Adoptium) |

Depois de instalar, **feche e abra o terminal** e repita os comandos de verificação.

> ⚠️ **Se `java -version` funciona mas `javac -version` não:** você instalou só o JRE. Instale o JDK.

---

## 3. 🚀 Seu primeiro JAR, passo a passo

Vamos criar um programa mínimo, compilar, empacotar em JAR e executar. Escolha a seção do **seu sistema operacional**:

| Seu sistema | Vá para |
|:------------|:--------|
| Windows | [3.2 Windows](#32-windows) |
| Linux | [3.3 Linux](#33-linux) |
| macOS | [3.4 macOS](#34-macos) |

Essas três seções criam um JAR a partir de **um único arquivo `.java`**. Quando seu projeto tiver **vários arquivos**, siga para a [seção 3.5](#35-jar-com-vários-arquivos-java).

### 3.1 O programa que vamos empacotar

O mesmo programa é usado nos três sistemas. Ele está no arquivo `Ola.java`:

```java
public class Ola {
    public static void main(String[] args) {
        System.out.println("Olá, eu estou rodando de dentro de um JAR!");
    }
}
```

A estrutura de pastas que vamos montar:

```
meu-primeiro-jar/
├── src/         ← aqui fica o código-fonte (.java)
└── classes/     ← aqui vai o código compilado (.class)
```

E o caminho que o código percorre até virar um programa em execução:

```
Ola.java  ──(javac)──►  Ola.class  ──(jar)──►  ola.jar  ──(java -jar)──►  programa rodando
 código-fonte             compilado           empacotado                    execução
```

---

### 3.2 Windows

Use o **Prompt de Comando (CMD)** ou o **PowerShell**. Os comandos abaixo funcionam nos dois.

#### Passo 1: abra o terminal e crie a pasta do projeto

Tecle `Win + R`, digite `cmd` e Enter. Depois:

```bat
mkdir meu-primeiro-jar
cd meu-primeiro-jar
mkdir src
mkdir classes
```

> 💡 **Dica:** evite acentos e espaços nos nomes de pastas (prefira `meu-primeiro-jar` a `Meu Primeiro JAR`). Eles causam erros difíceis de entender.

#### Passo 2: escreva o programa

Crie o arquivo `src\Ola.java`. Você pode usar o Bloco de Notas:

```bat
notepad src\Ola.java
```

O Bloco de Notas vai perguntar se deseja criar o arquivo: clique em **Sim**, cole o código da [seção 3.1](#31-o-programa-que-vamos-empacotar) e salve.

> ⚠️ **Cuidado com o Bloco de Notas:** ao salvar, se aparecer "Salvar como tipo", escolha **Todos os arquivos**. Caso contrário, o Windows pode salvar como `Ola.java.txt`, e o compilador não vai encontrar o arquivo. Se você usa o VS Code, `code src\Ola.java` também funciona.

#### Passo 3: compile

```bat
javac -d classes src\Ola.java
```

O que isso faz: o `javac` compila o `Ola.java` e coloca o resultado (`Ola.class`) na pasta `classes` (a opção `-d` significa "destino").

Confira que o arquivo foi gerado:

```bat
dir classes
```

Você deve ver `Ola.class`.

#### Passo 4: crie o JAR

```bat
jar cf ola.jar -C classes .
```

Pronto, o arquivo `ola.jar` apareceu na pasta. Não se preocupe em decorar o comando agora: a seção 4 explica cada letra.

#### Passo 5: veja o que há dentro

```bat
jar tf ola.jar
```

Saída esperada:

```
META-INF/
META-INF/MANIFEST.MF
Ola.class
```

Repare que o `jar` criou sozinho a pasta `META-INF` e o `MANIFEST.MF`.

#### Passo 6: execute o JAR

Primeiro, a forma "manual", dizendo qual classe deve ser executada:

```bat
java -cp ola.jar Ola
```

Saída:

```
Olá, eu estou rodando de dentro de um JAR!
```

> 💡 **Os acentos saíram estranhos (`OlÃ¡`)?** O CMD do Windows nem sempre usa UTF-8. Rode `chcp 65001` antes e execute de novo. Isso afeta só a exibição, não o JAR.

🎉 **Você acabou de executar código de dentro de um JAR.**

#### Passo 7: torne o JAR "executável"

Seria bom executar apenas com `java -jar ola.jar`, sem precisar informar a classe. Para isso, o JAR precisa saber qual é a classe principal. Recrie o JAR com a opção `e` (*entry point*):

```bat
jar cfe ola.jar Ola -C classes .
```

Agora execute:

```bat
java -jar ola.jar
```

Funcionou? Então seu JAR é **executável**.

> 🔎 **O que mudou?** O comando escreveu `Main-Class: Ola` dentro do `MANIFEST.MF`. É assim que o Java descobre por onde começar. Veja na seção 5.

#### Passo 8 (opcional): duplo clique

No Windows, o duplo clique em um `.jar` costuma funcionar para programas com **janela** (Swing, JavaFX). Para programas de console, como o `Ola`, a janela abre e fecha em um instante. Para ver a saída, use sempre o terminal com `java -jar`.

---

### 3.3 Linux

Os comandos abaixo valem para Ubuntu, Debian, Fedora, Arch, Mint e derivados, em qualquer terminal.

#### Passo 1: abra o terminal e crie a pasta do projeto

Abra o aplicativo "Terminal" (em muitas distribuições, `Ctrl + Alt + T`). Depois:

```bash
mkdir -p meu-primeiro-jar/src meu-primeiro-jar/classes
cd meu-primeiro-jar
```

O `-p` cria as pastas de uma vez só, inclusive a pasta pai.

#### Passo 2: escreva o programa

Existem duas formas. Escolha uma.

**Opção A: editor de texto do terminal (nano)**

```bash
nano src/Ola.java
```

Cole o código da [seção 3.1](#31-o-programa-que-vamos-empacotar). Para salvar: `Ctrl + O`, depois `Enter`. Para sair: `Ctrl + X`.

**Opção B: criar o arquivo direto pelo terminal**

```bash
cat > src/Ola.java << 'EOF'
public class Ola {
    public static void main(String[] args) {
        System.out.println("Olá, eu estou rodando de dentro de um JAR!");
    }
}
EOF
```

Se preferir um editor gráfico, `gedit src/Ola.java`, `kate src/Ola.java` ou `code src/Ola.java` (VS Code) também servem.

#### Passo 3: compile

```bash
javac -d classes src/Ola.java
```

O que isso faz: o `javac` compila o `Ola.java` e coloca o resultado (`Ola.class`) na pasta `classes`.

Confira:

```bash
ls classes
```

Você deve ver `Ola.class`.

> ⚠️ **Atenção às maiúsculas e minúsculas:** no Linux, `Ola.java` e `ola.java` são arquivos **diferentes**. O nome do arquivo precisa ser exatamente igual ao nome da classe pública (`Ola`).

#### Passo 4: crie o JAR

```bash
jar cf ola.jar -C classes .
```

#### Passo 5: veja o que há dentro

```bash
jar tf ola.jar
```

Saída esperada:

```
META-INF/
META-INF/MANIFEST.MF
Ola.class
```

Outra forma, usando o `unzip` (lembre-se: um JAR é um ZIP):

```bash
unzip -l ola.jar
```

#### Passo 6: execute o JAR

```bash
java -cp ola.jar Ola
```

Saída:

```
Olá, eu estou rodando de dentro de um JAR!
```

🎉 **Você acabou de executar código de dentro de um JAR.**

#### Passo 7: torne o JAR "executável"

```bash
jar cfe ola.jar Ola -C classes .
java -jar ola.jar
```

A opção `e` escreveu `Main-Class: Ola` no manifesto (seção 5).

#### Passo 8 (opcional): atalho para executar

Se quiser rodar o JAR como se fosse um programa, marque-o como executável:

```bash
chmod +x ola.jar
```

Em alguns ambientes gráficos isso, somado a "Abrir com OpenJDK Runtime" no gerenciador de arquivos, permite o duplo clique. O caminho mais confiável continua sendo `java -jar ola.jar` no terminal.

> 💡 **Instalou mais de uma versão do Java?** Veja qual está em uso com `java -version` e troque com `sudo update-alternatives --config java` (Debian/Ubuntu).

---

### 3.4 macOS

Os comandos abaixo valem para Macs com chip Intel e com chip Apple (M1, M2, M3...). Se for baixar o JDK pelo site, escolha a versão correta (**x64** para Intel, **aarch64** para chip Apple).

#### Passo 1: abra o Terminal e crie a pasta do projeto

Tecle `Cmd + Espaço`, digite **Terminal** e Enter. Depois:

```bash
mkdir -p meu-primeiro-jar/src meu-primeiro-jar/classes
cd meu-primeiro-jar
```

#### Passo 2: escreva o programa

**Opção A: editor de texto do terminal (nano)**

```bash
nano src/Ola.java
```

Cole o código da [seção 3.1](#31-o-programa-que-vamos-empacotar). Para salvar: `Ctrl + O`, depois `Enter`. Para sair: `Ctrl + X`.

**Opção B: criar o arquivo direto pelo terminal**

```bash
cat > src/Ola.java << 'EOF'
public class Ola {
    public static void main(String[] args) {
        System.out.println("Olá, eu estou rodando de dentro de um JAR!");
    }
}
EOF
```

> ⚠️ **Não use o TextEdit no modo padrão.** Ele salva em formato "Rich Text" e o `javac` não consegue ler. Se quiser usá-lo, vá em **Formatar → Criar texto simples** antes de salvar. O mais seguro é usar `nano` ou o VS Code (`code src/Ola.java`).

#### Passo 3: compile

```bash
javac -d classes src/Ola.java
ls classes
```

Você deve ver `Ola.class`.

> ❌ **Apareceu "Unable to locate a Java Runtime"?** O JDK não está instalado, ou foi instalado pelo Homebrew e o macOS ainda não o encontrou. Para listar os JDKs que o macOS enxerga, use:
> ```bash
> /usr/libexec/java_home -V
> ```
> Se o JDK instalado pelo Homebrew não aparecer, crie o vínculo:
> ```bash
> sudo ln -sfn $(brew --prefix openjdk@17)/libexec/openjdk.jdk /Library/Java/JavaVirtualMachines/openjdk-17.jdk
> ```
> Depois feche e abra o Terminal.

#### Passo 4: crie o JAR

```bash
jar cf ola.jar -C classes .
```

#### Passo 5: veja o que há dentro

```bash
jar tf ola.jar
```

Saída esperada:

```
META-INF/
META-INF/MANIFEST.MF
Ola.class
```

#### Passo 6: execute o JAR

```bash
java -cp ola.jar Ola
```

Saída:

```
Olá, eu estou rodando de dentro de um JAR!
```

🎉 **Você acabou de executar código de dentro de um JAR.**

#### Passo 7: torne o JAR "executável"

```bash
jar cfe ola.jar Ola -C classes .
java -jar ola.jar
```

#### Passo 8 (opcional): duplo clique

No macOS, o duplo clique em um `.jar` pode ser bloqueado pelo Gatekeeper (proteção do sistema) ou não abrir nada, principalmente em programas de console. Para quem está começando, use sempre o terminal com `java -jar`, que não sofre esse bloqueio.

> 💡 **Mais de um JDK instalado?** Para escolher qual usar na sessão atual do Terminal:
> ```bash
> export JAVA_HOME=$(/usr/libexec/java_home -v 17)
> ```

---

### 3.5 JAR com vários arquivos Java

Programas reais quase nunca têm uma classe só. Aqui você aprende a empacotar um projeto com **várias classes (vários `.java`)**.

A ideia é a mesma do JAR simples, com um acréscimo: antes de gerar o JAR, é preciso **compilar todos os arquivos** e colocar **todos os `.class`** na pasta `classes`. O `jar cf ... -C classes .` já pega tudo o que estiver lá.

> 📝 Os comandos `javac` e `jar` são **iguais nos três sistemas**. O que muda é a forma de criar pastas, listar arquivos e escrever caminhos (`\` no Windows e `/` no Linux e macOS). Onde houver diferença, os comandos aparecem separados.

#### Caso A: vários arquivos na mesma pasta (sem pacotes)

Esse é o caso mais simples. Estrutura:

```
projeto-simples/
├── src/
│   ├── Principal.java      ← tem o método main
│   ├── Calculadora.java
│   └── Pessoa.java
└── classes/
```

**Passo 1: entre na pasta do projeto**

```bash
cd projeto-simples
```

**Passo 2: compile todos os `.java` de uma vez**

- **Linux e macOS:**
  ```bash
  javac -d classes src/*.java
  ```
- **Windows (CMD ou PowerShell):**
  ```bat
  javac -d classes src\*.java
  ```

O `*.java` significa "todos os arquivos que terminam em `.java`".

**Passo 3: confira os `.class` gerados**

- **Linux e macOS:** `ls classes`
- **Windows:** `dir classes`

Você deve ver um `.class` para cada classe: `Principal.class`, `Calculadora.class`, `Pessoa.class`.

**Passo 4: crie o JAR executável**

```bash
jar cfe projeto.jar Principal -C classes .
```

Aqui, `Principal` é a classe que contém o método `main`.

**Passo 5: execute**

```bash
java -jar projeto.jar
```

---

#### Caso B: vários arquivos organizados em pacotes (o mais comum)

Projetos de verdade organizam as classes em pacotes (pastas). Vamos montar um exemplo completo para você testar.

**Estrutura:**

```
projeto-pacotes/
├── src/
│   └── com/
│       └── exemplo/
│           ├── app/
│           │   └── Main.java          ← tem o método main
│           ├── modelo/
│           │   └── Pessoa.java
│           └── servico/
│               └── Saudacao.java
└── classes/
```

**Passo 1: crie as pastas**

- **Linux e macOS:**
  ```bash
  mkdir -p projeto-pacotes/src/com/exemplo/app projeto-pacotes/src/com/exemplo/modelo projeto-pacotes/src/com/exemplo/servico projeto-pacotes/classes
  cd projeto-pacotes
  ```
- **Windows (use o CMD):**
  ```bat
  mkdir projeto-pacotes\src\com\exemplo\app projeto-pacotes\src\com\exemplo\modelo projeto-pacotes\src\com\exemplo\servico projeto-pacotes\classes
  cd projeto-pacotes
  ```

**Passo 2: crie os três arquivos**

`src/com/exemplo/modelo/Pessoa.java`:

```java
package com.exemplo.modelo;

public class Pessoa {
    private final String nome;

    public Pessoa(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }
}
```

`src/com/exemplo/servico/Saudacao.java`:

```java
package com.exemplo.servico;

import com.exemplo.modelo.Pessoa;

public class Saudacao {
    public static String gerar(Pessoa pessoa) {
        return "Olá, " + pessoa.getNome() + "!";
    }
}
```

`src/com/exemplo/app/Main.java`:

```java
package com.exemplo.app;

import com.exemplo.modelo.Pessoa;
import com.exemplo.servico.Saudacao;

public class Main {
    public static void main(String[] args) {
        Pessoa pessoa = new Pessoa("Maria");
        System.out.println(Saudacao.gerar(pessoa));
    }
}
```

> 🔑 **Regra do Java:** o `package` declarado no arquivo precisa ser **igual ao caminho das pastas**. O arquivo com `package com.exemplo.modelo;` precisa estar em `src/com/exemplo/modelo/`.

**Passo 3: compile**

Existem três formas. Todas geram o mesmo resultado. Escolha a que preferir.

**Forma 1: deixar o compilador achar as outras classes sozinho (a mais simples)**

Você compila só a classe principal e diz onde está o código-fonte com `-sourcepath`. O `javac` compila automaticamente tudo o que a `Main` usar.

- **Linux e macOS:**
  ```bash
  javac -d classes -sourcepath src src/com/exemplo/app/Main.java
  ```
- **Windows:**
  ```bat
  javac -d classes -sourcepath src src\com\exemplo\app\Main.java
  ```

> ⚠️ Se alguma classe **não for usada** pela `Main`, ela não será compilada nem entrará no JAR. Para garantir que tudo seja compilado, use a Forma 2 ou a Forma 3.

**Forma 2: listar os arquivos de cada pacote**

- **Linux e macOS:**
  ```bash
  javac -d classes src/com/exemplo/app/*.java src/com/exemplo/modelo/*.java src/com/exemplo/servico/*.java
  ```
- **Windows:**
  ```bat
  javac -d classes src\com\exemplo\app\*.java src\com\exemplo\modelo\*.java src\com\exemplo\servico\*.java
  ```

**Forma 3: gerar uma lista com todos os `.java` (melhor para muitos arquivos)**

- **Linux e macOS:**
  ```bash
  find src -name "*.java" > fontes.txt
  javac -d classes @fontes.txt
  ```
- **Windows (use o CMD):**
  ```bat
  dir /s /b src\*.java > fontes.txt
  javac -d classes @fontes.txt
  ```

O arquivo `fontes.txt` é só uma lista com o caminho de todos os `.java`. O `@fontes.txt` manda o `javac` compilar cada um deles.

> ⚠️ **Windows:** se o caminho da sua pasta tiver espaços (por exemplo, `C:\Meus Projetos\`), a Forma 3 falha. Use pastas sem espaços. Também prefira o **CMD** a o PowerShell nesta forma: o `>` do Windows PowerShell antigo grava o arquivo em outra codificação e o `javac` não consegue lê-lo.

**Passo 4: confira os `.class` gerados**

- **Linux e macOS:** `find classes -name "*.class"`
- **Windows:** `dir /s /b classes\*.class`

Esperado:

```
classes/com/exemplo/app/Main.class
classes/com/exemplo/modelo/Pessoa.class
classes/com/exemplo/servico/Saudacao.class
```

**Passo 5: crie o JAR executável**

```bash
jar cfe app.jar com.exemplo.app.Main -C classes .
```

> 🔑 Na opção `e`, use o **nome completo da classe com o pacote**, separado por **pontos**: `com.exemplo.app.Main`. Nada de `Main` sozinho, nem `com/exemplo/app/Main`, nem `Main.class`.

**Passo 6: confira o conteúdo do JAR**

```bash
jar tf app.jar
```

```
META-INF/
META-INF/MANIFEST.MF
com/
com/exemplo/
com/exemplo/app/
com/exemplo/app/Main.class
com/exemplo/modelo/
com/exemplo/modelo/Pessoa.class
com/exemplo/servico/
com/exemplo/servico/Saudacao.class
```

Repare que **todas as classes** estão dentro do JAR, e que as pastas do JAR espelham os pacotes.

**Passo 7: execute**

```bash
java -jar app.jar
```

Saída:

```
Olá, Maria!
```

🎉 **Seu JAR com vários arquivos funcionou.**

---

#### Caso C: incluir imagens e arquivos de configuração

Copie os recursos para dentro da pasta `classes` **antes** de criar o JAR. Eles entram no pacote junto com as classes.

- **Linux e macOS:**
  ```bash
  cp -r src/recursos classes/recursos
  ```
- **Windows:**
  ```bat
  xcopy src\recursos classes\recursos /E /I
  ```

Depois rode o `jar cfe ...` normalmente. Para ler esses recursos no código, veja a seção 9.

---

#### Caso D: automatizar com um script

Digitar todos os comandos a cada alteração cansa. Crie um script que faz tudo (limpa, compila e empacota).

**Linux e macOS: `build.sh`**

```bash
#!/bin/bash
set -e                                   # para no primeiro erro
rm -rf classes                           # apaga a compilação antiga
mkdir classes
find src -name "*.java" > fontes.txt
javac -d classes @fontes.txt
jar cfe app.jar com.exemplo.app.Main -C classes .
echo "JAR criado: app.jar"
```

Dê permissão e execute:

```bash
chmod +x build.sh
./build.sh
```

**Windows: `build.bat`**

```bat
@echo off
if exist classes rmdir /s /q classes
mkdir classes
dir /s /b src\*.java > fontes.txt
javac -d classes @fontes.txt || exit /b 1
jar cfe app.jar com.exemplo.app.Main -C classes . || exit /b 1
echo JAR criado: app.jar
```

Execute com um duplo clique ou, no terminal:

```bat
build.bat
```

> 💡 **Por que apagar a pasta `classes` antes?** Se você apagar ou renomear um `.java`, o `.class` antigo continuaria lá e entraria no JAR sem você perceber. Começar do zero evita esse tipo de surpresa.

---

#### Caso E: meu projeto usa bibliotecas de terceiros (outros JARs)

Se o seu projeto usa bibliotecas externas (por exemplo, o Gson), é preciso informar onde elas estão **na compilação** e também **na execução**:

- Na compilação, use `-cp` (veja a seção 8).
- Na execução, use o `Class-Path` no manifesto (seção 5) ou gere um **fat JAR** (seção 12).

Em projetos com bibliotecas, o ideal é usar **Maven ou Gradle** (seção 10).

---

#### Erros comuns ao empacotar vários arquivos

| Mensagem ou sintoma | Causa provável | Solução |
|:--------------------|:---------------|:--------|
| `package com.exemplo.modelo does not exist` | O arquivo da classe importada não foi compilado, ou está na pasta errada | Compile todos os arquivos (Forma 2 ou 3) e confira se o `package` bate com a pasta |
| `class Pessoa is public, should be declared in a file named Pessoa.java` | O nome do arquivo é diferente do nome da classe pública | Renomeie o arquivo ou a classe (inclusive maiúsculas) |
| `NoClassDefFoundError` ao rodar o JAR | Uma classe ficou de fora do JAR | Rode `jar tf app.jar` e confira se todas as classes estão lá; recompile tudo |
| `Could not find or load main class` | `Main-Class` sem o pacote, ou JAR com as classes dentro de uma subpasta `classes/` | Use `pacote.Classe` e crie o JAR com `-C classes .` |
| Alterei o código, mas o JAR continua com o comportamento antigo | O JAR não foi recriado, ou sobraram `.class` antigos | Apague `classes`, recompile e recrie o JAR (use o script do Caso D) |

---

## 4. 🔤 Entendendo o comando `jar`

Formato geral:

```bash
jar <opções> <nome-do-jar> [arquivos]
```

As letras das opções vêm juntas, sem espaços e sem hífen:

| Letra | Significado | Como lembrar |
|:-----:|:------------|:-------------|
| `c` | **C**riar um JAR novo | **C**reate |
| `t` | Listar o conteúdo (**t**abela) | **T**able of contents |
| `x` | **E**xtrair o conteúdo | e**X**tract |
| `u` | **A**tualizar um JAR existente | **U**pdate |
| `f` | O próximo argumento é o nome do **f**ile (arquivo) JAR | **F**ile |
| `v` | Mostrar detalhes durante a operação | **V**erbose |
| `e` | Definir a classe principal (*entry point*) | **E**ntry point |
| `m` | Usar um arquivo de manifesto seu | **M**anifest |

### Desmontando o comando do Passo 4 da seção 3

```bash
jar cf ola.jar -C classes .
```

| Parte | O que significa |
|:------|:----------------|
| `jar` | A ferramenta |
| `c` | Criar |
| `f` | O nome do arquivo vem a seguir |
| `ola.jar` | O nome do JAR a criar |
| `-C classes` | "Entre na pasta `classes` antes de pegar os arquivos" |
| `.` | "Pegue tudo que estiver nessa pasta" |

> 💡 **Por que usar `-C classes .`?** Sem o `-C`, o JAR guardaria os arquivos com o caminho `classes/Ola.class`, e o Java não os encontraria. Com `-C classes`, o `Ola.class` fica **na raiz** do JAR, que é onde precisa estar. Esse mesmo comando serve para **um** ou para **cem** arquivos: ele empacota tudo o que estiver em `classes`.

### Exemplos de combinações

```bash
jar cvf ola.jar -C classes .      # cria e mostra cada arquivo adicionado (v = verbose)
jar cfe ola.jar Ola -C classes .  # cria já definindo a classe principal
jar tf ola.jar                    # lista o conteúdo
jar xf ola.jar                    # extrai tudo na pasta atual
```

---

## 5. 📋 O arquivo MANIFEST.MF

O **manifesto** é um arquivo de texto dentro de `META-INF/`. Ele guarda informações **sobre** o JAR, como a "etiqueta" de uma embalagem.

### Como é

```
Manifest-Version: 1.0
Created-By: 17.0.9 (Eclipse Adoptium)
Main-Class: Ola
```

Cada linha segue o formato `Nome: valor`.

### Os atributos mais importantes

| Atributo | Para que serve | Exemplo |
|:---------|:---------------|:--------|
| `Manifest-Version` | Versão do formato do manifesto (sempre `1.0`) | `1.0` |
| `Main-Class` | **Classe que tem o método `main`.** Necessário para `java -jar` | `com.exemplo.app.Main` |
| `Class-Path` | Outros JARs de que este JAR depende, separados por **espaço** | `lib/a.jar lib/b.jar` |

Há outros atributos informativos (`Implementation-Title`, `Implementation-Version`, etc.), mas os três acima resolvem a maioria dos casos.

### Criando seu próprio manifesto

Crie um arquivo `manifesto.txt`:

```
Main-Class: Ola
```

> ⚠️ **Detalhe que pega muita gente:** a **última linha precisa terminar com uma quebra de linha** (tecle Enter depois do texto). Caso contrário, o Java ignora essa linha e o JAR não fica executável.

Depois use a opção `m`:

```bash
jar cfm ola.jar manifesto.txt -C classes .
```

> ⚠️ **Ordem importa:** em `cfm`, os argumentos vêm na ordem das letras: primeiro o nome do JAR (`f`) e depois o manifesto (`m`).

### Sobre o `Class-Path`

- Os caminhos são **relativos à localização do JAR**.
- Vários JARs são separados por **espaço**, não por vírgula nem ponto e vírgula.
- **Não aceita curinga** (`lib/*` não funciona dentro do manifesto).
- Se estiver em Windows, use `/` mesmo assim: `lib/a.jar`.

---

## 6. 🗂️ Projetos com pacotes

Programas reais organizam o código em **pacotes** (`package`). Isso muda um pouco a estrutura, e é aqui que muitos iniciantes se perdem. Vamos a um exemplo com **uma classe** em um pacote. (Para **várias classes** em vários pacotes, veja a [seção 3.5](#35-jar-com-vários-arquivos-java).)

### Estrutura do projeto

```
projeto-pacotes/
├── src/
│   └── com/
│       └── exemplo/
│           └── app/
│               └── Main.java
└── classes/
```

O arquivo `src/com/exemplo/app/Main.java`:

```java
package com.exemplo.app;

public class Main {
    public static void main(String[] args) {
        System.out.println("Programa com pacote rodando!");
    }
}
```

### Compile, empacote e execute

- **Linux e macOS:**
  ```bash
  javac -d classes src/com/exemplo/app/Main.java
  ```
- **Windows:**
  ```bat
  javac -d classes src\com\exemplo\app\Main.java
  ```

Depois, em qualquer sistema:

```bash
jar cfe app.jar com.exemplo.app.Main -C classes .
java -jar app.jar
```

> 🔑 **Regra de ouro:** na opção `e` (ou no `Main-Class`), use o **nome completo da classe**, incluindo o pacote, com pontos: `com.exemplo.app.Main`. Nada de `Main` sozinho, nem `com/exemplo/app/Main`, nem `Main.class`.

Veja como o JAR guardou os arquivos:

```bash
jar tf app.jar
```

```
META-INF/
META-INF/MANIFEST.MF
com/
com/exemplo/
com/exemplo/app/
com/exemplo/app/Main.class
```

A pasta do JAR espelha o nome do pacote.

---

## 7. 🔍 Abrindo e inspecionando um JAR

Receber um JAR de alguém e querer saber o que há nele é bem comum.

### Listar o conteúdo

```bash
jar tf app.jar
```

### Extrair tudo

```bash
jar xf app.jar
```

Os arquivos serão extraídos **na pasta atual**. Para não bagunçar, crie uma pasta antes:

```bash
mkdir extraido
cd extraido
jar xf ../app.jar
```

### Extrair só um arquivo

```bash
jar xf app.jar META-INF/MANIFEST.MF
```

### Ler o manifesto sem extrair

- **Linux/macOS:** `unzip -p app.jar META-INF/MANIFEST.MF`
- **Windows (PowerShell):** extraia com `jar xf` e abra o arquivo no Bloco de Notas

### Truque: abrir como ZIP

Como o JAR é um ZIP, você pode abri-lo com 7-Zip, WinRAR, o gerenciador de arquivos do Linux ou o macOS (com um descompactador). É a forma mais rápida de "espiar" o conteúdo.

### Ver o código-fonte de um `.class`

Arquivos `.class` são binários. Para ler o conteúdo, use um **decompilador**, como o [JD-GUI](https://github.com/java-decompiler/jd-gui) ou a opção de decompilar das IDEs (IntelliJ IDEA, por exemplo). O resultado é uma reconstrução aproximada do código original.

---

## 8. 📚 Usando um JAR como biblioteca

Boa parte dos JARs que você encontrará **não são programas**, e sim **bibliotecas**: código pronto que você usa nos seus programas. Vamos criar uma e usá-la.

### Parte A: criar a biblioteca

Estrutura:

```
biblioteca/
├── src/com/exemplo/lib/Calculadora.java
└── classes/
```

`Calculadora.java`:

```java
package com.exemplo.lib;

public class Calculadora {
    public static int somar(int a, int b) {
        return a + b;
    }
}
```

Compile e empacote (repare que **não há `Main-Class`**, pois uma biblioteca não executa sozinha):

```bash
cd biblioteca
javac -d classes src/com/exemplo/lib/Calculadora.java
jar cf calculadora.jar -C classes .
```

> No Windows, escreva o caminho do `javac` com barras invertidas: `src\com\exemplo\lib\Calculadora.java`.

### Parte B: usar a biblioteca em outro programa

Em outra pasta, crie `Programa.java` e copie o `calculadora.jar` para lá:

```java
import com.exemplo.lib.Calculadora;

public class Programa {
    public static void main(String[] args) {
        System.out.println("2 + 3 = " + Calculadora.somar(2, 3));
    }
}
```

### Compilar informando onde está a biblioteca

A opção `-cp` (*classpath*) diz ao Java **onde procurar classes**:

```bash
javac -cp calculadora.jar -d out Programa.java
```

### Executar

O ponto delicado: o **separador** de classpath muda conforme o sistema.

| Sistema | Separador | Comando |
|:--------|:---------:|:--------|
| **Windows** | `;` | `java -cp "out;calculadora.jar" Programa` |
| **Linux / macOS** | `:` | `java -cp "out:calculadora.jar" Programa` |

Saída:

```
2 + 3 = 5
```

### O que é o classpath?

É a **lista de lugares** (pastas e JARs) onde o Java procura as classes de que o programa precisa. Se uma classe não estiver em nenhum lugar da lista, aparece o erro `ClassNotFoundException` ou `NoClassDefFoundError` (seção 11).

> 💡 **Dica:** para incluir todos os JARs de uma pasta `lib`, use o curinga **na linha de comando** (não no manifesto):
> - Windows: `java -cp "out;lib/*" Programa`
> - Linux/macOS: `java -cp "out:lib/*" Programa`

---

## 9. 🖼️ Colocando arquivos (recursos) dentro do JAR

Um JAR pode guardar mais do que `.class`: imagens, textos, arquivos de configuração. Eles são chamados de **recursos**.

### Exemplo

1. Crie `classes/config/app.properties` com o conteúdo:
   ```
   nome=Meu Aplicativo
   ```
2. Empacote normalmente (`jar cf ... -C classes .`). O arquivo entra no JAR junto com o resto.

### Como ler dentro do código

```java
import java.io.InputStream;
import java.util.Properties;

public class LerConfig {
    public static void main(String[] args) throws Exception {
        Properties props = new Properties();

        try (InputStream in = LerConfig.class.getResourceAsStream("/config/app.properties")) {
            if (in == null) {
                System.out.println("Recurso não encontrado!");
                return;
            }
            props.load(in);
        }

        System.out.println("Nome: " + props.getProperty("nome"));
    }
}
```

### ⚠️ Por que não usar `new File(...)`?

Dentro de um JAR, o arquivo **não existe como arquivo comum no disco**; ele está "dentro" do ZIP. `new File("config/app.properties")` funciona na sua IDE (onde os arquivos estão soltos) e **falha** quando você roda pelo JAR. Já o `getResourceAsStream` funciona nos dois casos.

> 📌 O `/` no início do caminho significa "a partir da raiz do JAR".

---

## 10. 🏭 Gerando JAR com Maven e Gradle

Na prática, quase ninguém cria JAR na mão em projetos grandes. Ferramentas de build fazem isso. Veja o essencial.

### Maven

Com um projeto Maven (arquivo `pom.xml`), basta:

```bash
mvn package
```

O JAR aparece na pasta `target/`. Para torná-lo **executável**, configure a classe principal no `pom.xml`:

```xml
<build>
  <plugins>
    <plugin>
      <groupId>org.apache.maven.plugins</groupId>
      <artifactId>maven-jar-plugin</artifactId>
      <version>3.3.0</version>
      <configuration>
        <archive>
          <manifest>
            <mainClass>com.exemplo.app.Main</mainClass>
          </manifest>
        </archive>
      </configuration>
    </plugin>
  </plugins>
</build>
```

Execute:

```bash
java -jar target/meu-projeto-1.0.jar
```

### Gradle

No `build.gradle`:

```groovy
plugins {
    id 'java'
}

jar {
    manifest {
        attributes 'Main-Class': 'com.exemplo.app.Main'
    }
}
```

Gere com `./gradlew jar` (Linux/macOS) ou `gradlew.bat jar` (Windows). O resultado fica em `build/libs/`.

### ⚠️ Atenção: dependências não vêm junto

O JAR gerado por `mvn package` ou `gradle jar` contém **só o seu código**. Se o projeto usa bibliotecas (Gson, por exemplo), `java -jar` vai falhar com `NoClassDefFoundError`. As soluções são:

1. **Fat JAR** (ou *uber JAR*): um JAR único com seu código **e** todas as dependências dentro (veja a seção 12).
2. Distribuir as bibliotecas numa pasta `lib/` e referenciá-las no `Class-Path` do manifesto.

---

## 11. 🐛 Erros comuns e como resolver

### ❌ `no main manifest attribute, in app.jar`

**Significa:** o JAR não sabe qual é a classe principal.
**Solução:** recrie o JAR com a classe principal:

```bash
jar cfe app.jar com.exemplo.app.Main -C classes .
```

Confira com `unzip -p app.jar META-INF/MANIFEST.MF` (Linux/macOS) se existe a linha `Main-Class`.

---

### ❌ `Error: Could not find or load main class ...`

**Causas mais comuns:**
- Nome da classe errado em `Main-Class`. Use o nome **completo com pacote**.
- Os `.class` ficaram dentro de uma subpasta no JAR (esqueceu o `-C classes .`). Confira com `jar tf`: o caminho deve começar pelo pacote (`com/exemplo/...`), e não por `classes/`.

---

### ❌ `ClassNotFoundException` / `NoClassDefFoundError`

**Significa:** o Java não achou uma classe de que precisava.
**Solução:**
- Verifique se o JAR da biblioteca está no classpath (`-cp`).
- Verifique o separador: `;` no Windows e `:` no Linux/macOS.
- Para saber se a classe existe no JAR: `jar tf biblioteca.jar` e procure o nome.
- Se usa `java -jar`, lembre que a opção `-cp` é **ignorada**. Use `Class-Path` no manifesto ou um fat JAR.
- Em projetos com vários arquivos, confira se **todas as classes** foram compiladas e entraram no JAR (seção 3.5).

---

### ❌ `'jar' não é reconhecido como um comando interno` (ou `command not found`)

**Significa:** o JDK não está instalado ou não está no `PATH`.
**Solução:** volte à seção 2.

---

### ❌ `Unable to locate a Java Runtime` (macOS)

**Significa:** o macOS não achou nenhum Java instalado, ou o JDK instalado pelo Homebrew não foi vinculado.
**Solução:** veja o Passo 3 da [seção 3.4](#34-macos).

---

### ❌ `Unsupported class file major version XX` ou `UnsupportedClassVersionError`

**Significa:** o JAR foi compilado com uma versão do Java **mais nova** do que a que você está usando para executá-lo.
**Solução:** atualize o Java para executar, ou compile com uma versão menor usando `javac --release 11 ...`.

---

### ❌ `package X does not exist` ou `class X is public, should be declared in a file named X.java`

**Significa:** em projetos com vários arquivos, o `package` não bate com a pasta, o arquivo não foi incluído na compilação, ou o nome do arquivo é diferente do nome da classe pública.
**Solução:** veja a tabela de erros da [seção 3.5](#35-jar-com-vários-arquivos-java).

---

### ❌ O arquivo de recurso "não é encontrado" quando roda pelo JAR

**Solução:** use `getResourceAsStream` em vez de `File` (seção 9) e confira o caminho com `jar tf`.

---

### ❌ Dei duplo clique no JAR e nada acontece

**Causas:** o JAR não tem `Main-Class`, ou o programa é de console (não gráfico), então a janela fecha na hora. No macOS, o Gatekeeper também pode bloquear. Teste sempre pelo terminal com `java -jar nome.jar` para ver as mensagens de erro.

---

## 12. 🎓 Tópicos avançados (opcional)

Esta seção é para quando você já estiver confortável com o básico.

### 12.1 Fat JAR (uber JAR)

JAR com o seu código **e** todas as dependências dentro, o que facilita a distribuição: um arquivo só, `java -jar` e pronto.

Com Maven, use o **Shade Plugin**:

```xml
<plugin>
  <groupId>org.apache.maven.plugins</groupId>
  <artifactId>maven-shade-plugin</artifactId>
  <version>3.5.0</version>
  <executions>
    <execution>
      <phase>package</phase>
      <goals><goal>shade</goal></goals>
      <configuration>
        <transformers>
          <transformer implementation="org.apache.maven.plugins.shade.resource.ManifestResourceTransformer">
            <mainClass>com.exemplo.app.Main</mainClass>
          </transformer>
        </transformers>
      </configuration>
    </execution>
  </executions>
</plugin>
```

Aplicações Spring Boot já geram um JAR executável com dependências embutidas.

### 12.2 Lendo um JAR por código Java

O pacote `java.util.jar` permite abrir JARs dentro de um programa:

```java
import java.util.Enumeration;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class ListarJar {
    public static void main(String[] args) throws Exception {
        try (JarFile jar = new JarFile("app.jar")) {
            Enumeration<JarEntry> entradas = jar.entries();
            while (entradas.hasMoreElements()) {
                JarEntry e = entradas.nextElement();
                System.out.println(e.getName() + (e.isDirectory() ? "  (pasta)" : ""));
            }
        }
    }
}
```

### 12.3 Assinatura digital

Assinar um JAR garante que ele **não foi alterado** e identifica quem o publicou.

```bash
# 1. Criar um par de chaves (guardado num keystore)
keytool -genkeypair -alias minha-chave -keyalg RSA -keysize 2048 -validity 365 -keystore meu-keystore.jks

# 2. Assinar o JAR (a senha será solicitada)
jarsigner -keystore meu-keystore.jks app.jar minha-chave

# 3. Verificar
jarsigner -verify -verbose app.jar
```

> ⚠️ Nunca publique o `keystore` nem escreva a senha em scripts versionados no Git.

### 12.4 Atualizar um arquivo dentro de um JAR

```bash
jar uf app.jar -C classes com/exemplo/app/Main.class
```

### 12.5 Analisar dependências

```bash
jdeps app.jar
```

Mostra de quais pacotes e módulos o JAR depende.

### 12.6 JAR, WAR e EAR

Todos são arquivos ZIP com estrutura própria:

| Formato | Significado | Uso |
|:-------:|:------------|:----|
| **JAR** | Java ARchive | Bibliotecas e aplicações Java em geral |
| **WAR** | Web ARchive | Aplicações web (servlets, JSP) em servidores como Tomcat |
| **EAR** | Enterprise ARchive | Aplicações corporativas Jakarta EE (reúne WARs e JARs) |

```
meu-app.war
├── index.html
└── WEB-INF/
    ├── web.xml
    ├── classes/     ← suas classes
    └── lib/         ← JARs de dependências
```

---

## 13. 📊 Cola rápida de comandos

| O que fazer | Comando |
|:------------|:--------|
| Compilar 1 arquivo para a pasta `classes` | `javac -d classes src/Arquivo.java` |
| Compilar todos os `.java` de uma pasta (Linux/macOS) | `javac -d classes src/*.java` |
| Compilar todos os `.java` de uma pasta (Windows) | `javac -d classes src\*.java` |
| Compilar projeto com pacotes a partir da classe principal | `javac -d classes -sourcepath src src/pacote/Main.java` |
| Compilar tudo usando uma lista (Linux/macOS) | `find src -name "*.java" > fontes.txt` e depois `javac -d classes @fontes.txt` |
| Compilar tudo usando uma lista (Windows CMD) | `dir /s /b src\*.java > fontes.txt` e depois `javac -d classes @fontes.txt` |
| Criar JAR | `jar cf app.jar -C classes .` |
| Criar JAR executável | `jar cfe app.jar pacote.Main -C classes .` |
| Criar JAR com manifesto próprio | `jar cfm app.jar manifesto.txt -C classes .` |
| Listar conteúdo | `jar tf app.jar` |
| Extrair tudo | `jar xf app.jar` |
| Atualizar arquivo | `jar uf app.jar -C classes arquivo.class` |
| Executar JAR executável | `java -jar app.jar` |
| Executar informando a classe | `java -cp app.jar pacote.Main` |
| Executar com biblioteca (Windows) | `java -cp "app.jar;lib/*" pacote.Main` |
| Executar com biblioteca (Linux/macOS) | `java -cp "app.jar:lib/*" pacote.Main` |
| Gerar JAR com Maven | `mvn package` |
| Ver dependências | `jdeps app.jar` |
| Assinar | `jarsigner -keystore ks.jks app.jar alias` |
| Verificar assinatura | `jarsigner -verify app.jar` |

---

## 14. ✅ Boas práticas

1. **Defina a `Main-Class`** em todo JAR que for executável.
2. **Use `-C pasta .`** ao criar o JAR, para que as classes fiquem na raiz.
3. **Coloque a versão no nome:** `meu-app-1.2.0.jar`.
4. **Leia recursos com `getResourceAsStream`**, nunca com `File`.
5. **Teste pelo terminal**, com `java -jar`, antes de entregar, e de preferência em outra máquina ou pasta.
6. **Use Maven ou Gradle** em projetos com dependências.
7. **Use fat JAR** para ferramentas de linha de comando e serviços; **JAR simples** para bibliotecas.
8. **Assine** JARs destinados à distribuição pública.
9. **Não versione `.jar` gerados** no Git (adicione `target/`, `build/` e `*.jar` ao `.gitignore`), a menos que seja uma biblioteca que precise estar no repositório.
10. **Automatize o build** com um script (`build.sh` ou `build.bat`) ou com Maven/Gradle, e **apague a pasta `classes` antes de recompilar**, para não empacotar `.class` antigos.
11. **Evite acentos e espaços** nos nomes das pastas do projeto.

---

## 15. 📝 Exercícios

Tente resolver sem olhar as seções anteriores. Depois confira.

**Exercício 1: JAR básico**
Crie um programa `Saudacao.java` que imprime seu nome. Compile, gere `saudacao.jar` e execute com `java -cp`.

**Exercício 2: JAR executável**
Recrie o JAR do exercício 1 para que funcione com `java -jar saudacao.jar`.

**Exercício 3: investigação**
Liste o conteúdo do seu JAR. Depois extraia o `MANIFEST.MF` e identifique a linha `Main-Class`.

**Exercício 4: provocando o erro**
Crie um JAR **sem** `Main-Class` e tente executar com `java -jar`. Que mensagem apareceu? Como corrigir?

**Exercício 5: biblioteca**
Crie uma biblioteca `ferramentas.jar` com uma classe `Texto` que tenha o método `static String inverter(String s)`. Crie outro programa que use essa biblioteca, e execute-o com `-cp`.

**Exercício 6 (desafio): recurso**
Coloque um arquivo `mensagem.txt` dentro de um JAR e faça o programa ler e exibir o conteúdo usando `getResourceAsStream`.

**Exercício 7: vários arquivos**
Crie um projeto com três classes na mesma pasta (`Principal`, `Aluno` e `Turma`), onde a `Principal` cria alunos e os coloca em uma turma. Compile tudo com um único comando `javac` e gere `escola.jar` executável.

**Exercício 8 (desafio): pacotes e script**
Reorganize o projeto do exercício 7 em pacotes (`br.com.escola.app`, `br.com.escola.modelo`). Escreva um `build.sh` (Linux/macOS) ou `build.bat` (Windows) que apague `classes`, compile, gere o JAR e o execute no final.

---

## 16. 📖 Glossário

| Termo | Significado simples |
|:------|:--------------------|
| **JAR** | Arquivo ZIP com extensão `.jar` que agrupa classes Java e recursos |
| **JDK** | Kit de desenvolvimento Java; traz `javac`, `jar` e outras ferramentas |
| **JRE** | Ambiente que apenas executa Java; não traz o compilador |
| **JVM** | A "máquina" que executa programas Java |
| **`.class`** | Arquivo com código Java já compilado (bytecode) |
| **Manifesto** | O arquivo `META-INF/MANIFEST.MF`, com informações sobre o JAR |
| **`Main-Class`** | Atributo do manifesto que aponta a classe com o método `main` |
| **Classpath** | Lista de pastas e JARs onde o Java procura classes |
| **Sourcepath** | Lista de pastas onde o compilador procura o código-fonte (`.java`) das classes usadas |
| **Pacote (package)** | Forma de organizar classes em "pastas lógicas" (`com.exemplo.app`) |
| **Biblioteca** | JAR com código pronto para ser usado em outros programas |
| **Recurso** | Arquivo não-código dentro do JAR (imagem, texto, configuração) |
| **Fat JAR / Uber JAR** | JAR com o código do projeto e todas as dependências dentro |
| **Dependência** | Biblioteca de que o seu programa precisa para funcionar |
| **Maven / Gradle** | Ferramentas que automatizam compilação, dependências e geração de JAR |
| **Script de build** | Arquivo (`build.sh` ou `build.bat`) que executa os comandos de compilar e empacotar de uma vez |

---

> 🎓 **Próximo passo:** com os JARs dominados, vale estudar **Maven** e **Gradle**, que gerenciam dependências e empacotamento automaticamente, e depois **WAR** e **Spring Boot**.
