/*
 * =============================================================================
 *  GERADOR DE JAR  —  programa didático da disciplina de POO em Java
 * =============================================================================
 *
 *  OBJETIVO
 *  --------
 *  Ilustrar, na prática, o conteúdo da pasta poo_java/jar:
 *    - O que é um JAR: um arquivo ZIP com classes compiladas (.class)
 *      e um arquivo de metadados chamado META-INF/MANIFEST.MF.
 *    - Como criar um JAR ............ (jar cf / jar cfe / jar cfm)  -> aba 2
 *    - Como inspecionar um JAR ....... (jar tf / jar xf / unzip -p)  -> aba 3
 *    - Como executar um JAR .......... (java -jar / java -cp)        -> aba 4
 *    - Projeto de exemplo ............ (Main, Pessoa, Saudacao)      -> aba 5
 *    - Resumo de comandos e erros .... (guia rápido)                 -> aba 6
 *
 *  COMO O CÓDIGO ESTÁ ORGANIZADO
 *  -----------------------------
 *  O arquivo está dividido em 4 partes:
 *    PARTE 1 - NÚCLEO: métodos que fazem o trabalho "de verdade" com a
 *              biblioteca java.util.jar (não dependem da janela).
 *    PARTE 2 - EXEMPLO DA AULA: cria, compila e empacota um projeto pequeno.
 *    PARTE 3 - INTERFACE GRÁFICA (Swing): as 6 abas da janela.
 *    PARTE 4 - MODO TEXTO: permite usar o programa pelo terminal, sem janela.
 *
 *  Separar a LÓGICA (Parte 1) da INTERFACE (Parte 3) é uma boa prática de
 *  POO: a mesma lógica é reaproveitada pela janela e pelo modo texto.
 *
 *  COMO COMPILAR E EXECUTAR (precisa do JDK, não só do JRE)
 *  --------------------------------------------------------
 *    javac -encoding UTF-8 GeradorDeJar.java
 *    java GeradorDeJar
 *
 *  COMO TRANSFORMAR O PRÓPRIO GERADOR EM UM JAR EXECUTÁVEL
 *  -------------------------------------------------------
 *    javac -encoding UTF-8 -d classes GeradorDeJar.java
 *    jar cfe GeradorDeJar.jar GeradorDeJar -C classes .
 *    java -jar GeradorDeJar.jar
 *
 *  MODO LINHA DE COMANDO (sem janela)
 *  ----------------------------------
 *    java GeradorDeJar gerar  <pastaClasses> <saida.jar> [ClassePrincipal] [Class-Path]
 *    java GeradorDeJar listar <arquivo.jar>
 *    java GeradorDeJar manifesto <arquivo.jar>
 *    java GeradorDeJar exemplo <pastaDestino>
 */

// -----------------------------------------------------------------------------
//  IMPORTS
//  Um "import" diz ao compilador onde encontrar as classes que vamos usar.
//  O asterisco (*) importa todas as classes de um pacote.
// -----------------------------------------------------------------------------
import javax.swing.*;                       // componentes da janela: JFrame, JButton, JTextField...
import javax.swing.border.EmptyBorder;      // margem interna invisível
import javax.swing.border.TitledBorder;     // borda com título
import javax.tools.JavaCompiler;            // o compilador javac, acessado por código
import javax.tools.ToolProvider;            // fornece o JavaCompiler do JDK
import java.awt.*;                          // layouts, cores, fontes, desenho (Graphics)
import java.io.*;                           // entrada e saída: InputStream, PrintStream, File...
import java.nio.charset.StandardCharsets;   // UTF-8, para acentos funcionarem
import java.nio.file.*;                     // Path, Paths e Files: forma moderna de lidar com arquivos
import java.util.*;                         // List, Map, ArrayList, Enumeration...
import java.util.List;                      // java.awt também tem uma classe List; aqui dizemos
                                            // que "List" significa java.util.List (evita ambiguidade)
import java.util.jar.*;                     // JarFile, JarEntry, JarOutputStream, Manifest, Attributes
import java.util.stream.Collectors;         // para juntar o resultado de um Stream numa lista
import java.util.stream.Stream;             // processamento de coleções em "fluxo"

/**
 * Classe principal do programa.
 *
 * Em Java, o nome da classe pública precisa ser igual ao nome do arquivo:
 * a classe GeradorDeJar fica no arquivo GeradorDeJar.java.
 */
public class GeradorDeJar {

    // =========================================================================
    //  PARTE 1 — NÚCLEO
    //  Tudo o que o comando "jar" do terminal faz, feito com java.util.jar.
    //
    //  Os métodos são "static": pertencem à CLASSE e não a um objeto.
    //  Por isso podem ser chamados sem "new", por exemplo:
    //      GeradorDeJar.listarJar(caminho);
    // =========================================================================

    /**
     * Cria um arquivo JAR a partir de uma pasta de classes compiladas.
     *
     * Equivale ao comando do terminal:
     *     jar cfe saida.jar ClassePrincipal -C pastaClasses .
     * (ou "jar cf", quando não há classe principal)
     *
     * @param pastaClasses pasta com os arquivos .class (ex.: "classes")
     * @param saida        caminho do JAR que será criado (ex.: "app.jar")
     * @param mainClass    nome completo da classe com o método main
     *                     (ex.: "com.exemplo.app.Main"); pode ser vazio
     * @param classPath    bibliotecas externas separadas por espaço
     *                     (ex.: "lib/commons-math3-3.6.1.jar"); pode ser vazio
     * @param log          onde escrever as mensagens (System.out ou o console da janela)
     * @return a lista de nomes que foram colocados dentro do JAR
     * @throws IOException se a pasta não existir ou houver erro de leitura/escrita.
     *         "throws" avisa quem chama o método que ele pode lançar esse erro.
     */
    public static List<String> gerarJar(Path pastaClasses, Path saida, String mainClass,
                                        String classPath, PrintStream log) throws IOException {

        // Validação: se a pasta não existe, lançamos uma exceção com mensagem clara.
        if (!Files.isDirectory(pastaClasses))
            throw new IOException("Pasta de classes não encontrada: " + pastaClasses);

        // ---- 1) Montar o MANIFESTO (META-INF/MANIFEST.MF) ----
        // O manifesto é um arquivo de texto no formato "Nome: valor".
        // A classe Manifest monta esse arquivo para nós, já com a quebra de
        // linha final que o Java exige (um erro comum quando se escreve à mão).
        Manifest mf = new Manifest();
        Attributes a = mf.getMainAttributes();   // atributos principais do manifesto
        a.put(Attributes.Name.MANIFEST_VERSION, "1.0");   // obrigatório
        a.put(new Attributes.Name("Created-By"), "Gerador de Jar (Java " + System.getProperty("java.version") + ")");

        // Main-Class: diz ao "java -jar" qual classe tem o método main.
        // Sem ela, aparece o erro "no main manifest attribute".
        if (mainClass != null && !mainClass.isBlank())
            a.put(Attributes.Name.MAIN_CLASS, mainClass.trim());

        // Class-Path: lista de bibliotecas (outros JARs) de que o programa precisa.
        // Regras: separadas por ESPAÇO e sem curingas (*).
        if (classPath != null && !classPath.isBlank())
            a.put(Attributes.Name.CLASS_PATH, classPath.trim());

        // Lista onde guardamos o nome de cada item adicionado (para devolver no final).
        List<String> adicionados = new ArrayList<>();

        // Se o JAR vai ficar em outra pasta, criamos essa pasta antes.
        if (saida.getParent() != null) Files.createDirectories(saida.getParent());

        // Caminho absoluto do JAR, usado para não colocar o JAR dentro dele mesmo.
        Path saidaAbs = saida.toAbsolutePath().normalize();

        // ---- 2) Escrever o JAR ----
        // "try-with-resources": os objetos criados entre os parênteses do try
        // são FECHADOS automaticamente no final, mesmo se ocorrer um erro.
        // Isso evita arquivos corrompidos ou presos pelo sistema operacional.
        //   - JarOutputStream: escreve um arquivo JAR (já grava o manifesto primeiro)
        //   - Files.walk:      percorre a pasta e todas as subpastas
        try (JarOutputStream jos = new JarOutputStream(Files.newOutputStream(saida), mf);
             Stream<Path> arvore = Files.walk(pastaClasses)) {

            log.println("adicionado o manifesto");

            // Ordenamos os caminhos para que pastas venham antes dos arquivos delas.
            List<Path> itens = arvore.sorted().collect(Collectors.toList());

            // "for-each": percorre cada caminho da lista.
            for (Path p : itens) {
                if (p.equals(pastaClasses)) continue;   // pula a própria pasta raiz
                if (p.toAbsolutePath().normalize().equals(saidaAbs)) continue; // não incluir o próprio jar

                // Esta linha faz o papel de "-C pastaClasses ." do comando jar:
                // o caminho fica RELATIVO à pasta de classes, então as classes
                // ficam na RAIZ do JAR (ex.: com/exemplo/app/Main.class).
                // Dentro de um JAR o separador é sempre "/", mesmo no Windows.
                String nome = pastaClasses.relativize(p).toString().replace(File.separatorChar, '/');

                // Se a pasta já tiver um manifesto, ignoramos: o nosso já foi gravado.
                if (nome.equalsIgnoreCase("META-INF/MANIFEST.MF")) continue;

                if (Files.isDirectory(p)) {
                    // Pastas dentro de um JAR terminam com "/" e não têm conteúdo.
                    nome += "/";
                    JarEntry e = new JarEntry(nome);              // uma "entrada" do JAR
                    e.setTime(Files.getLastModifiedTime(p).toMillis()); // mantém a data original
                    jos.putNextEntry(e);                          // abre a entrada
                    jos.closeEntry();                             // fecha (sem conteúdo)
                    log.println("adicionando: " + nome + " (entrada = 0) (saída = 0)(armazenado 0%)");
                } else {
                    // Arquivo comum (.class, .properties, imagem...): copiamos os bytes.
                    JarEntry e = new JarEntry(nome);
                    e.setTime(Files.getLastModifiedTime(p).toMillis());
                    jos.putNextEntry(e);
                    Files.copy(p, jos);                           // copia o arquivo para dentro do JAR
                    jos.closeEntry();
                    log.println("adicionando: " + nome + " (entrada = " + Files.size(p) + ")");
                }
                adicionados.add(nome);
            }
        } // <- aqui o JAR é fechado automaticamente (try-with-resources)
        return adicionados;
    }

    /**
     * Lista o conteúdo de um JAR.
     * Equivale ao comando:  jar tf arquivo.jar
     *
     * @param jar caminho do arquivo JAR
     * @return uma linha por entrada, no formato "tamanho  nome"
     */
    public static List<String> listarJar(Path jar) throws IOException {
        List<String> lista = new ArrayList<>();
        // JarFile abre o JAR para leitura. Também usamos try-with-resources.
        try (JarFile jf = new JarFile(jar.toFile())) {
            // Enumeration é uma forma antiga (anterior às coleções modernas) de percorrer itens.
            Enumeration<JarEntry> en = jf.entries();
            while (en.hasMoreElements()) {
                JarEntry e = en.nextElement();
                // String.format monta um texto formatado: %8d = número com 8 posições, %s = texto.
                // Math.max evita mostrar -1 quando o tamanho é desconhecido.
                lista.add(String.format("%8d  %s", Math.max(e.getSize(), 0), e.getName()));
            }
        }
        return lista;
    }

    /**
     * Lê o texto do manifesto de um JAR sem extrair nada.
     * Equivale ao comando:  unzip -p arquivo.jar META-INF/MANIFEST.MF
     */
    public static String lerManifesto(Path jar) throws IOException {
        try (JarFile jf = new JarFile(jar.toFile())) {
            JarEntry e = jf.getJarEntry("META-INF/MANIFEST.MF");   // procura a entrada pelo nome
            if (e == null) return "(este JAR não tem META-INF/MANIFEST.MF)";
            // Lemos todos os bytes da entrada e transformamos em texto UTF-8.
            try (InputStream in = jf.getInputStream(e)) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
        }
    }

    /**
     * Extrai todo o conteúdo de um JAR para uma pasta.
     * Equivale ao comando:  jar xf arquivo.jar   (executado dentro da pasta destino)
     *
     * @return quantos arquivos foram extraídos
     */
    public static int extrairJar(Path jar, Path destino) throws IOException {
        int n = 0;   // contador de arquivos extraídos
        Path base = destino.toAbsolutePath().normalize();
        try (JarFile jf = new JarFile(jar.toFile())) {
            Enumeration<JarEntry> en = jf.entries();
            while (en.hasMoreElements()) {
                JarEntry e = en.nextElement();
                Path alvo = base.resolve(e.getName()).normalize();   // onde o arquivo vai ficar

                // SEGURANÇA: um JAR malicioso pode ter nomes como "../../arquivo"
                // para escrever FORA da pasta destino (ataque conhecido como "zip slip").
                // Por isso só aceitamos caminhos que continuem dentro de "base".
                if (!alvo.startsWith(base)) continue;

                if (e.isDirectory()) { Files.createDirectories(alvo); continue; }
                Files.createDirectories(alvo.getParent());   // garante que a pasta exista
                try (InputStream in = jf.getInputStream(e)) {
                    Files.copy(in, alvo, StandardCopyOption.REPLACE_EXISTING);   // sobrescreve se já existir
                }
                n++;
            }
        }
        return n;
    }

    /**
     * Procura todas as classes de uma pasta e devolve seus nomes completos
     * (com pacote), por exemplo:  classes/com/exemplo/app/Main.class
     *                       vira:  com.exemplo.app.Main
     *
     * Usado para preencher a lista de "Main-Class" da aba 2.
     */
    public static List<String> listarClasses(Path pastaClasses) {
        // List.of() cria uma lista vazia que não pode ser alterada.
        if (pastaClasses == null || !Files.isDirectory(pastaClasses)) return List.of();

        // Exemplo de STREAM com LAMBDAS. Cada linha é uma etapa do "fluxo":
        //   filter(...) -> mantém só o que satisfaz a condição
        //   map(...)    -> transforma cada item em outro
        //   sorted()    -> ordena
        //   collect(...)-> junta o resultado numa List
        // "p -> ..." é uma lambda: uma função curta sem nome.
        try (Stream<Path> s = Files.walk(pastaClasses)) {
            return s.filter(p -> p.toString().endsWith(".class"))                  // só arquivos .class
                    .map(p -> pastaClasses.relativize(p).toString()
                                          .replace(File.separatorChar, '.'))     // pastas viram pontos
                    .map(n -> n.substring(0, n.length() - ".class".length()))    // tira o ".class"
                    .filter(n -> !n.contains("$"))      // ignora classes internas/anônimas (ex.: Main$1)
                    .sorted()
                    .collect(Collectors.toList());
        } catch (IOException ex) {
            return List.of();   // em caso de erro, devolve lista vazia em vez de travar
        }
    }

    /**
     * Executa um comando do sistema (ex.: java -jar app.jar) e devolve tudo o
     * que ele imprimiu na tela.
     *
     * @param cmd o comando e seus argumentos, um por posição da lista
     * @param dir pasta onde o comando será executado
     */
    public static String executar(List<String> cmd, Path dir) {
        // StringBuilder monta textos grandes de forma eficiente (melhor que somar Strings em laço).
        StringBuilder sb = new StringBuilder("$ " + String.join(" ", cmd) + "\n");
        try {
            // ProcessBuilder cria um novo processo (outro programa rodando).
            // redirectErrorStream(true) junta as mensagens de erro com a saída normal.
            ProcessBuilder pb = new ProcessBuilder(cmd).redirectErrorStream(true);
            if (dir != null) pb.directory(dir.toFile());
            Process p = pb.start();
            sb.append(new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8));
            // waitFor() espera o programa terminar e devolve o código de saída
            // (0 = sucesso; outro número = houve erro).
            sb.append("\n[código de saída: ").append(p.waitFor()).append("]\n");
        } catch (Exception ex) {
            sb.append("Erro: ").append(ex.getMessage()).append('\n');
        }
        return sb.toString();
    }

    /**
     * Descobre o caminho do executável "java" que está rodando este programa.
     * Assim usamos a mesma versão do Java para executar os JARs gerados.
     */
    static String javaBin() {
        Path j = Paths.get(System.getProperty("java.home"), "bin", "java");
        // Operador ternário:  condição ? valorSeVerdadeiro : valorSeFalso
        return Files.exists(j) || Files.exists(Paths.get(j + ".exe")) ? j.toString() : "java";
    }

    /** Separador do classpath:  ";" no Windows  e  ":" no Linux/macOS. */
    static String sepCp() { return File.pathSeparator; }

    // =========================================================================
    //  PARTE 2 — EXEMPLO DA AULA
    //  O mesmo projeto do guia jar.md:
    //      Ola                          -> programa mais simples possível
    //      com.exemplo.modelo.Pessoa    -> classe de modelo (guarda um nome)
    //      com.exemplo.servico.Saudacao -> serviço que monta a mensagem
    //      com.exemplo.app.Main         -> classe com o método main
    // =========================================================================

    /*
     * Map que associa "caminho do arquivo" -> "código-fonte".
     * LinkedHashMap mantém a ordem em que os itens foram inseridos
     * (um HashMap comum não garante ordem).
     * "static final" = pertence à classe e não pode ser substituído por outro Map.
     */
    static final Map<String, String> FONTES_EXEMPLO = new LinkedHashMap<>();

    // Bloco "static": executado UMA vez, quando a classe é carregada.
    // Serve para preencher o Map acima.
    static {
        FONTES_EXEMPLO.put("src/Ola.java",
            "public class Ola {\n" +
            "    public static void main(String[] args) {\n" +
            "        System.out.println(\"Olá, eu estou rodando de dentro de um JAR!\");\n" +
            "    }\n" +
            "}\n");
        // Repare no "package": a classe Pessoa fica na pasta com/exemplo/modelo.
        // O pacote SEMPRE corresponde à estrutura de pastas.
        FONTES_EXEMPLO.put("src/com/exemplo/modelo/Pessoa.java",
            "package com.exemplo.modelo;\n\n" +
            "public class Pessoa {\n" +
            "    private final String nome;\n" +
            "    public Pessoa(String nome) { this.nome = nome; }\n" +
            "    public String getNome() { return nome; }\n" +
            "}\n");
        FONTES_EXEMPLO.put("src/com/exemplo/servico/Saudacao.java",
            "package com.exemplo.servico;\n\n" +
            "import com.exemplo.modelo.Pessoa;\n\n" +
            "public class Saudacao {\n" +
            "    public static String gerar(Pessoa p) {\n" +
            "        return \"Olá, \" + p.getNome() + \"! Bem-vindo(a) ao mundo dos JARs.\";\n" +
            "    }\n" +
            "}\n");
        FONTES_EXEMPLO.put("src/com/exemplo/app/Main.java",
            "package com.exemplo.app;\n\n" +
            "import com.exemplo.modelo.Pessoa;\n" +
            "import com.exemplo.servico.Saudacao;\n\n" +
            "public class Main {\n" +
            "    public static void main(String[] args) {\n" +
            "        String nome = args.length > 0 ? args[0] : \"Maria\";\n" +
            "        System.out.println(Saudacao.gerar(new Pessoa(nome)));\n" +
            "    }\n" +
            "}\n");
    }

    /**
     * Cria o projeto de exemplo inteiro, passo a passo:
     *   1) grava os arquivos .java na pasta src/
     *   2) compila para classes/ e classes-ola/   (javac -d ...)
     *   3) gera app.jar e ola.jar                 (jar cfe ...)
     *
     * @param destino pasta onde o projeto será criado
     * @return um texto com o registro de tudo o que foi feito
     */
    public static String criarExemplo(Path destino) throws IOException {
        StringBuilder log = new StringBuilder();

        // ---- 1) Gravar os arquivos-fonte ----
        // Map.Entry representa um par (chave, valor) do Map.
        for (Map.Entry<String, String> f : FONTES_EXEMPLO.entrySet()) {
            Path p = destino.resolve(f.getKey());          // ex.: destino/src/Ola.java
            Files.createDirectories(p.getParent());        // cria as pastas do pacote
            Files.writeString(p, f.getValue(), StandardCharsets.UTF_8);
            log.append("criado: ").append(f.getKey()).append('\n');
        }

        // ---- 2) Compilar ----
        // Pegamos o compilador javac pelo próprio Java. Se o programa estiver
        // rodando só com o JRE (sem JDK), o resultado é null.
        JavaCompiler javac = ToolProvider.getSystemJavaCompiler();
        if (javac == null)
            return log + "\nNão encontrei o compilador (javac). Rode com o JDK, não só com o JRE.\n";

        Path classesApp = destino.resolve("classes");      // saída da compilação do app
        Path classesOla = destino.resolve("classes-ola");  // saída da compilação do Ola
        Files.createDirectories(classesApp);
        Files.createDirectories(classesOla);

        // Seleciona só os fontes do pacote com.exemplo (tudo menos o Ola).
        List<String> fontesApp = FONTES_EXEMPLO.keySet().stream()
                .filter(k -> k.startsWith("src/com"))
                .map(k -> destino.resolve(k).toString()).collect(Collectors.toList());

        log.append("\n$ javac -d classes -sourcepath src src/com/exemplo/app/Main.java\n");
        // Montamos os argumentos do javac como faríamos no terminal: -d <pasta> <arquivos...>
        List<String> args = new ArrayList<>(List.of("-d", classesApp.toString()));
        args.addAll(fontesApp);
        ByteArrayOutputStream err = new ByteArrayOutputStream();   // guarda mensagens de erro do javac
        // javac.run devolve 0 quando compila sem erros.
        int r1 = javac.run(null, null, err, args.toArray(new String[0]));
        log.append(r1 == 0 ? "compilado com sucesso\n" : err.toString());

        log.append("$ javac -d classes-ola src/Ola.java\n");
        int r2 = javac.run(null, null, err, "-d", classesOla.toString(),
                destino.resolve("src/Ola.java").toString());
        log.append(r2 == 0 ? "compilado com sucesso\n" : err.toString());

        // ---- 3) Gerar os JARs (reaproveitando o método gerarJar da Parte 1) ----
        // OutputStream.nullOutputStream() descarta as mensagens: aqui não queremos o log detalhado.
        if (r1 == 0) {
            log.append("\n$ jar cfe app.jar com.exemplo.app.Main -C classes .\n");
            gerarJar(classesApp, destino.resolve("app.jar"), "com.exemplo.app.Main", null,
                     new PrintStream(OutputStream.nullOutputStream()));
            log.append("gerado: app.jar\n");
        }
        if (r2 == 0) {
            log.append("$ jar cfe ola.jar Ola -C classes-ola .\n");
            gerarJar(classesOla, destino.resolve("ola.jar"), "Ola", null,
                     new PrintStream(OutputStream.nullOutputStream()));
            log.append("gerado: ola.jar\n");
        }
        log.append("\nAgora rode:\n  java -jar ola.jar\n  java -jar app.jar George\n")
           .append("  java -cp app.jar com.exemplo.app.Main\n");
        return log.toString();
    }

    // =========================================================================
    //  PARTE 3 — INTERFACE GRÁFICA (Swing)
    //
    //  Os componentes abaixo são ATRIBUTOS do objeto (não são static):
    //  cada janela criada com "new GeradorDeJar()" tem os seus próprios campos.
    //  "private" = só esta classe pode acessar (ENCAPSULAMENTO).
    //  "final"   = a variável sempre aponta para o mesmo componente.
    // =========================================================================

    private final JFrame janela = new JFrame("Gerador de Jar — POO em Java");   // a janela principal
    private JTextArea console;   // área de mensagens na parte de baixo da janela

    // ---- componentes da aba 2 (Gerar) ----
    private final JTextField campoClasses = new JTextField();           // pasta das classes
    private final JTextField campoSaida = new JTextField("meuapp.jar"); // nome do JAR
    private final JComboBox<String> comboMain = new JComboBox<>();      // lista de classes (Main-Class)
    private final JTextField campoClassPath = new JTextField();         // bibliotecas externas
    private final JCheckBox chkExecutavel = new JCheckBox("JAR executável (define Main-Class → java -jar)", true);
    private final JTextArea previaManifesto = areaCodigo(8);            // mostra o manifesto antes de gerar
    private final JTextArea previaComando = areaCodigo(3);              // mostra o comando equivalente
    private final DefaultListModel<String> modeloArvore = new DefaultListModel<>(); // dados da lista de arquivos

    // ---- componentes da aba 3 (Inspecionar) ----
    private final JTextField campoJarInsp = new JTextField();
    private final DefaultListModel<String> modeloEntradas = new DefaultListModel<>();
    private final JTextArea areaManifestoInsp = areaCodigo(8);

    // ---- componentes da aba 4 (Executar) ----
    private final JTextField campoJarExec = new JTextField();
    private final JTextField campoArgs = new JTextField();      // argumentos passados ao main (args[])
    private final JTextField campoCpExtra = new JTextField();   // JARs extras no -cp
    private final JTextField campoClasseExec = new JTextField();// classe usada no "java -cp"
    private final JTextArea saidaExec = areaCodigo(14);         // o que o programa imprimiu

    /**
     * PONTO DE ENTRADA do programa. A JVM sempre começa pelo método:
     *     public static void main(String[] args)
     *
     * @param args argumentos digitados no terminal depois do nome da classe.
     *             Ex.: "java GeradorDeJar listar app.jar" -> args = {"listar", "app.jar"}
     */
    public static void main(String[] args) throws Exception {
        // Com argumentos: modo texto (Parte 4). Sem argumentos: abre a janela.
        if (args.length > 0) { System.exit(modoTexto(args)); }

        // Regra do Swing: a interface deve ser criada na "thread de eventos" (EDT).
        // invokeLater agenda o código para rodar nessa thread.
        // "() -> { ... }" é uma lambda que representa esse código.
        SwingUtilities.invokeLater(() -> {
            // Tenta usar a aparência nativa do sistema (Windows, macOS ou Linux).
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
            new GeradorDeJar().mostrar();   // cria o OBJETO e mostra a janela
        });
    }

    /** Monta a janela: as 6 abas em cima e o console embaixo. */
    private void mostrar() {
        // JTabbedPane = painel com abas. Cada aba é criada por um método próprio,
        // o que deixa o código organizado (cada método tem uma responsabilidade).
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("1. O que é um JAR", abaConceito());
        abas.addTab("2. Gerar JAR", abaGerar());
        abas.addTab("3. Inspecionar JAR", abaInspecionar());
        abas.addTab("4. Executar", abaExecutar());
        abas.addTab("5. Exemplo da aula", abaExemplo());
        abas.addTab("6. Guia e erros comuns", abaGuia());

        console = areaCodigo(6);
        console.setText("Bem-vindo ao Gerador de Jar! Comece pela aba 5 para criar um projeto de exemplo.\n");
        JScrollPane sc = new JScrollPane(console);   // JScrollPane adiciona barras de rolagem
        sc.setBorder(new TitledBorder("Console"));

        // JSplitPane divide a janela em duas partes com uma barra arrastável.
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, abas, sc);
        split.setResizeWeight(0.78);   // as abas ficam com 78% da altura
        janela.setContentPane(split);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);   // fechar a janela encerra o programa
        janela.setSize(980, 760);
        janela.setLocationRelativeTo(null);   // centraliza na tela
        janela.setVisible(true);
        atualizarPrevia();
    }

    // ---------- Aba 1: o conceito, com um desenho ----------
    private JComponent abaConceito() {
        // BorderLayout divide o painel em NORTH, SOUTH, EAST, WEST e CENTER.
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));
        JTextArea t = areaTexto(
            "JAR = Java ARchive. Tecnicamente é um arquivo ZIP que junta as classes compiladas (.class)\n" +
            "e recursos (imagens, .properties) num único arquivo, mais um arquivo de metadados:\n" +
            "META-INF/MANIFEST.MF.\n\n" +
            "Fluxo:  .java  --javac-->  .class  --jar-->  .jar  --java -jar-->  programa rodando\n\n" +
            "Um JAR guarda bytecode, não código-fonte: compile antes de empacotar.\n" +
            "Você precisa do JDK (javac e jar), não só do JRE.");
        p.add(t, BorderLayout.NORTH);
        p.add(new DiagramaJar(), BorderLayout.CENTER);   // nosso componente desenhado à mão
        return p;
    }

    /**
     * Componente que desenha o fluxo e a estrutura interna de um JAR.
     *
     * Exemplo de HERANÇA: DiagramaJar "é um" JPanel (extends JPanel) e herda
     * tudo dele. Só mudamos o jeito de se desenhar, SOBRESCREVENDO o método
     * paintComponent (POLIMORFISMO).
     *
     * É uma classe ANINHADA "static": fica dentro de GeradorDeJar, mas não
     * precisa de um objeto GeradorDeJar para existir.
     */
    static class DiagramaJar extends JPanel {

        /** Construtor: define o tamanho preferido e o fundo branco. */
        DiagramaJar() { setPreferredSize(new Dimension(900, 380)); setBackground(Color.WHITE); }

        /**
         * O Swing chama este método sempre que precisa redesenhar o componente.
         * @Override pede ao compilador para conferir se estamos mesmo
         * sobrescrevendo um método da classe-mãe (evita erros de digitação).
         */
        @Override protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);   // primeiro a classe-mãe pinta o fundo
            // Graphics2D tem mais recursos que Graphics; fazemos um "cast" (conversão de tipo).
            Graphics2D g = (Graphics2D) g0;
            // Antialiasing deixa linhas e letras sem serrilhado.
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));

            // Linha de cima: 4 caixas ligadas por setas (coordenadas x, y em pixels;
            // o ponto 0,0 é o canto superior esquerdo).
            int y = 30;
            caixa(g, 30, y, 150, 60, new Color(0xE3F2FD), "Main.java", "Pessoa.java");
            seta(g, 180, y + 30, 260, y + 30, "javac");
            caixa(g, 260, y, 150, 60, new Color(0xE8F5E9), "Main.class", "Pessoa.class");
            seta(g, 410, y + 30, 490, y + 30, "jar cfe");
            caixa(g, 490, y, 150, 60, new Color(0xFFF3E0), "app.jar", "(ZIP)");
            seta(g, 640, y + 30, 720, y + 30, "java -jar");
            caixa(g, 720, y, 150, 60, new Color(0xF3E5F5), "Programa", "rodando");

            // Parte de baixo: o que existe DENTRO do app.jar.
            int x0 = 60, y0 = 140;
            g.setColor(new Color(0xFFF3E0));
            g.fillRoundRect(x0, y0, 780, 210, 18, 18);   // retângulo de cantos arredondados (preenchido)
            g.setColor(new Color(0xE65100));
            g.drawRoundRect(x0, y0, 780, 210, 18, 18);   // contorno
            g.drawString("Dentro de app.jar", x0 + 14, y0 + 24);
            g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
            g.setColor(Color.DARK_GRAY);
            String[] arv = {   // vetor (array) de Strings com cada linha da "árvore"
                "META-INF/",
                "   MANIFEST.MF      <- Manifest-Version, Main-Class, Class-Path",
                "com/exemplo/app/Main.class",
                "com/exemplo/modelo/Pessoa.class",
                "com/exemplo/servico/Saudacao.class",
                "config/app.properties   <- recurso: leia com getResourceAsStream()"
            };
            // for tradicional: precisamos do índice i para calcular a altura de cada linha.
            for (int i = 0; i < arv.length; i++) g.drawString(arv[i], x0 + 24, y0 + 54 + i * 25);
        }

        /** Desenha uma caixa colorida com duas linhas de texto centralizadas. */
        private void caixa(Graphics2D g, int x, int y, int w, int h, Color c, String l1, String l2) {
            g.setColor(c); g.fillRoundRect(x, y, w, h, 14, 14);
            g.setColor(Color.GRAY); g.drawRoundRect(x, y, w, h, 14, 14);
            g.setColor(Color.BLACK);
            FontMetrics fm = g.getFontMetrics();   // mede a largura do texto, para centralizar
            g.drawString(l1, x + (w - fm.stringWidth(l1)) / 2, y + 25);
            g.drawString(l2, x + (w - fm.stringWidth(l2)) / 2, y + 45);
        }

        /** Desenha uma seta horizontal com um rótulo (o comando) em cima. */
        private void seta(Graphics2D g, int x1, int y1, int x2, int y2, String rot) {
            g.setColor(new Color(0x455A64));
            g.setStroke(new BasicStroke(2));   // espessura da linha
            g.drawLine(x1 + 4, y1, x2 - 6, y2);
            // A ponta da seta é um triângulo: 3 pontos (x[] e y[]).
            g.fillPolygon(new int[]{x2 - 4, x2 - 14, x2 - 14}, new int[]{y2, y2 - 6, y2 + 6}, 3);
            Font f = g.getFont();   // guarda a fonte atual para restaurar depois
            g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            g.drawString(rot, x1 + 8, y1 - 8);
            g.setFont(f);
        }
    }

    // ---------- Aba 2: gerar o JAR ----------
    private JComponent abaGerar() {
        // GridBagLayout organiza os componentes numa grade flexível (linhas x colunas).
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = gbc();
        int l = 0;   // número da linha atual; "l++" usa o valor e depois soma 1

        // "e -> escolherPasta(...)" é uma lambda executada quando o botão é clicado.
        linha(form, c, l++, "Pasta das classes (.class):", campoClasses, botao("Escolher…", e -> escolherPasta(campoClasses, true)));
        linha(form, c, l++, "Arquivo JAR de saída:", campoSaida, botao("Salvar como…", e -> escolherSaida()));
        linha(form, c, l++, "Main-Class:", comboMain, null);
        linha(form, c, l++, "Class-Path (libs, separadas por espaço):", campoClassPath,
              botao("+ lib .jar", e -> adicionarLib()));
        c.gridx = 1; c.gridy = l++; c.gridwidth = 2; form.add(chkExecutavel, c); c.gridwidth = 1;
        comboMain.setEditable(true);   // permite digitar um nome que não está na lista

        JButton gerar = new JButton("Gerar JAR");
        gerar.setFont(gerar.getFont().deriveFont(Font.BOLD, 14f));
        gerar.addActionListener(e -> acaoGerar());   // o que acontece ao clicar
        c.gridx = 1; c.gridy = l; form.add(gerar, c);

        // Queremos atualizar a prévia A CADA TECLA digitada.
        // DocumentListener é uma INTERFACE com 3 métodos; aqui criamos uma
        // CLASSE ANÔNIMA (sem nome) que implementa os três de uma vez.
        javax.swing.event.DocumentListener dl = new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { atualizarPrevia(); }  // texto inserido
            public void removeUpdate(javax.swing.event.DocumentEvent e) { atualizarPrevia(); }  // texto apagado
            public void changedUpdate(javax.swing.event.DocumentEvent e) { atualizarPrevia(); } // formatação mudou
        };
        // O mesmo "ouvinte" é registrado em vários campos (padrão de projeto OBSERVER).
        campoClasses.getDocument().addDocumentListener(dl);
        campoSaida.getDocument().addDocumentListener(dl);
        campoClassPath.getDocument().addDocumentListener(dl);
        comboMain.addActionListener(e -> atualizarPrevia());
        chkExecutavel.addActionListener(e -> atualizarPrevia());

        // GridLayout(1, 3): uma linha com três colunas de mesmo tamanho.
        JPanel previas = new JPanel(new GridLayout(1, 3, 8, 8));
        previas.add(comPainel(new JScrollPane(new JList<>(modeloArvore)), "Conteúdo que entrará no JAR"));
        previas.add(comPainel(new JScrollPane(previaManifesto), "Prévia do META-INF/MANIFEST.MF"));
        previas.add(comPainel(new JScrollPane(previaComando), "Comando equivalente no terminal"));

        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        p.add(form, BorderLayout.NORTH);
        p.add(previas, BorderLayout.CENTER);
        return p;
    }

    /**
     * Abre uma caixa de diálogo para escolher uma PASTA.
     * @param campo      campo de texto que receberá o caminho escolhido
     * @param recarregar se true, atualiza a lista de classes depois da escolha
     */
    private void escolherPasta(JTextField campo, boolean recarregar) {
        JFileChooser fc = new JFileChooser(campo.getText().isBlank() ? "." : campo.getText());
        fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);   // só pastas
        // showOpenDialog devolve APPROVE_OPTION quando o usuário clica em "Abrir".
        if (fc.showOpenDialog(janela) == JFileChooser.APPROVE_OPTION) {
            campo.setText(fc.getSelectedFile().getAbsolutePath());
            if (recarregar) recarregarClasses();
        }
    }

    /** Abre a caixa "Salvar como" para escolher o nome do JAR. */
    private void escolherSaida() {
        JFileChooser fc = new JFileChooser(".");
        fc.setSelectedFile(new File(campoSaida.getText()));
        if (fc.showSaveDialog(janela) == JFileChooser.APPROVE_OPTION) {
            String s = fc.getSelectedFile().getAbsolutePath();
            campoSaida.setText(s.endsWith(".jar") ? s : s + ".jar");   // garante a extensão .jar
        }
    }

    /**
     * Adiciona uma biblioteca externa (ex.: commons-math3-3.6.1.jar) ao Class-Path.
     * O caminho no manifesto é RELATIVO ao JAR; por convenção usamos a pasta lib/.
     */
    private void adicionarLib() {
        JFileChooser fc = new JFileChooser(".");
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Bibliotecas JAR", "jar"));
        if (fc.showOpenDialog(janela) == JFileChooser.APPROVE_OPTION) {
            String nome = fc.getSelectedFile().getName();   // ex.: commons-math3-3.6.1.jar
            String atual = campoClassPath.getText().trim();
            // Várias bibliotecas no Class-Path são separadas por ESPAÇO.
            campoClassPath.setText(atual.isEmpty() ? "lib/" + nome : atual + " lib/" + nome);
            log("Lembre: o Class-Path é relativo ao JAR. Copie " + nome + " para a pasta lib/ ao lado do JAR.");
        }
    }

    /** Lê de novo a pasta de classes e preenche a lista de Main-Class. */
    private void recarregarClasses() {
        Object sel = comboMain.getSelectedItem();   // lembra a escolha atual
        comboMain.removeAllItems();
        for (String n : listarClasses(Paths.get(campoClasses.getText().trim()))) comboMain.addItem(n);
        if (sel != null) comboMain.setSelectedItem(sel);
        atualizarPrevia();
    }

    /**
     * Atualiza as três prévias da aba 2 (arquivos, manifesto e comando)
     * com base no que está digitado nos campos. Nada é gravado em disco aqui.
     */
    private void atualizarPrevia() {
        String main = comboMain.getSelectedItem() == null ? "" : comboMain.getSelectedItem().toString().trim();
        boolean exec = chkExecutavel.isSelected() && !main.isEmpty();   // será executável?
        String cp = campoClassPath.getText().trim();

        // ---- Prévia do manifesto ----
        StringBuilder mf = new StringBuilder("Manifest-Version: 1.0\nCreated-By: Gerador de Jar\n");
        if (exec) mf.append("Main-Class: ").append(main).append('\n');
        if (!cp.isEmpty()) mf.append("Class-Path: ").append(cp).append('\n');
        mf.append("\n(a última linha precisa terminar com quebra de linha)");
        previaManifesto.setText(mf.toString());

        // ---- Prévia do comando equivalente no terminal ----
        String pasta = campoClasses.getText().isBlank() ? "classes" : campoClasses.getText().trim();
        String jar = campoSaida.getText().isBlank() ? "app.jar" : campoSaida.getText().trim();
        String cmd;
        if (!cp.isEmpty())
            // Com Class-Path, o comando jar precisa de um arquivo de manifesto próprio (opção m).
            cmd = "# com Class-Path, use um manifesto próprio:\njar cfm " + jar + " manifesto.txt -C \"" + pasta + "\" .";
        else if (exec)
            cmd = "jar cfe " + jar + " " + main + " -C \"" + pasta + "\" .";   // e = entry point (Main-Class)
        else
            cmd = "jar cf " + jar + " -C \"" + pasta + "\" .";                  // c = criar, f = arquivo
        cmd += exec ? "\n\njava -jar " + jar : "\n\njava -cp " + jar + " <ClassePrincipal>";
        previaComando.setText(cmd);

        // ---- Prévia dos arquivos que entrarão no JAR ----
        modeloArvore.clear();
        modeloArvore.addElement("META-INF/MANIFEST.MF");
        Path p = Paths.get(pasta);
        if (Files.isDirectory(p)) {
            try (Stream<Path> s = Files.walk(p)) {
                // Files::isRegularFile é uma "referência de método": forma curta de
                // escrever a lambda  f -> Files.isRegularFile(f)
                s.filter(Files::isRegularFile).sorted().limit(500)   // no máximo 500 itens na tela
                 .forEach(f -> modeloArvore.addElement(p.relativize(f).toString().replace(File.separatorChar, '/')));
            } catch (IOException ignored) {}
        }
    }

    /** Executado quando o botão "Gerar JAR" é clicado. */
    private void acaoGerar() {
        try {
            String main = comboMain.getSelectedItem() == null ? "" : comboMain.getSelectedItem().toString();
            if (!chkExecutavel.isSelected()) main = "";   // sem Main-Class = JAR de biblioteca

            // Em vez de imprimir no terminal, capturamos o log num "buffer" de bytes
            // para depois mostrá-lo no console da janela.
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            Path saida = Paths.get(campoSaida.getText().trim());
            List<String> itens = gerarJar(Paths.get(campoClasses.getText().trim()), saida, main,
                    campoClassPath.getText(), new PrintStream(bo, true, StandardCharsets.UTF_8));
            log(bo.toString(StandardCharsets.UTF_8));
            log("✔ JAR gerado: " + saida.toAbsolutePath() + " (" + itens.size() + " entradas + manifesto)");

            // Facilita a vida do aluno: já preenche as abas 3 e 4 com o JAR recém-criado.
            campoJarInsp.setText(saida.toAbsolutePath().toString());
            campoJarExec.setText(saida.toAbsolutePath().toString());
            inspecionar();
        } catch (Exception ex) {
            erro(ex);   // qualquer problema vira uma mensagem amigável
        }
    }

    // ---------- Aba 3: inspecionar um JAR ----------
    private JComponent abaInspecionar() {
        JPanel topo = new JPanel(new BorderLayout(6, 6));
        topo.add(new JLabel("Arquivo JAR: "), BorderLayout.WEST);
        topo.add(campoJarInsp, BorderLayout.CENTER);

        // FlowLayout coloca os componentes um ao lado do outro, como palavras numa linha.
        JPanel bts = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        // Uma lambda pode ter várias instruções, entre chaves.
        bts.add(botao("Abrir…", e -> { escolherJar(campoJarInsp); inspecionar(); }));
        bts.add(botao("Listar (jar tf)", e -> inspecionar()));
        bts.add(botao("Extrair (jar xf)…", e -> acaoExtrair()));
        topo.add(bts, BorderLayout.EAST);

        // JList mostra os itens de um "modelo" (DefaultListModel). Quando mudamos
        // o modelo, a lista na tela se atualiza sozinha (separação MODELO x VISÃO).
        JList<String> lista = new JList<>(modeloEntradas);
        lista.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JSplitPane sp = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                comPainel(new JScrollPane(lista), "Entradas (tamanho  nome)"),
                comPainel(new JScrollPane(areaManifestoInsp), "unzip -p arquivo.jar META-INF/MANIFEST.MF"));
        sp.setResizeWeight(0.55);

        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        p.add(topo, BorderLayout.NORTH);
        p.add(sp, BorderLayout.CENTER);
        return p;
    }

    /** Abre uma caixa de diálogo que mostra só arquivos .jar. */
    private void escolherJar(JTextField campo) {
        JFileChooser fc = new JFileChooser(".");
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Arquivos JAR", "jar"));
        if (fc.showOpenDialog(janela) == JFileChooser.APPROVE_OPTION)
            campo.setText(fc.getSelectedFile().getAbsolutePath());
    }

    /** Lista as entradas e mostra o manifesto do JAR escolhido (usa a Parte 1). */
    private void inspecionar() {
        if (campoJarInsp.getText().isBlank()) return;   // nada escolhido: não faz nada
        try {
            Path jar = Paths.get(campoJarInsp.getText().trim());
            modeloEntradas.clear();
            for (String s : listarJar(jar)) modeloEntradas.addElement(s);
            areaManifestoInsp.setText(lerManifesto(jar));
            log("$ jar tf " + jar.getFileName() + "  → " + modeloEntradas.size() + " entradas");
        } catch (Exception ex) {
            erro(ex);
        }
    }

    /** Pergunta a pasta de destino e extrai o JAR nela. */
    private void acaoExtrair() {
        try {
            Path jar = Paths.get(campoJarInsp.getText().trim());
            JFileChooser fc = new JFileChooser(".");
            fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            fc.setDialogTitle("Pasta onde extrair");
            if (fc.showSaveDialog(janela) != JFileChooser.APPROVE_OPTION) return;   // usuário cancelou
            int n = extrairJar(jar, fc.getSelectedFile().toPath());
            log("$ jar xf " + jar.getFileName() + "  → " + n + " arquivos extraídos em " + fc.getSelectedFile());
        } catch (Exception ex) {
            erro(ex);
        }
    }

    // ---------- Aba 4: executar um JAR ----------
    private JComponent abaExecutar() {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = gbc();
        linha(form, c, 0, "Arquivo JAR:", campoJarExec, botao("Abrir…", e -> escolherJar(campoJarExec)));
        linha(form, c, 1, "Argumentos do programa:", campoArgs, null);
        linha(form, c, 2, "Classe (só para java -cp):", campoClasseExec, null);
        linha(form, c, 3, "JARs extras no -cp (ex.: commons-math3-3.6.1.jar):", campoCpExtra,
              botao("+ lib", e -> {
                  // Campo temporário só para reaproveitar o método escolherJar.
                  JTextField tmp = new JTextField(); escolherJar(tmp);
                  if (!tmp.getText().isBlank())
                      // No -cp, os JARs são separados por ";" (Windows) ou ":" (Linux/macOS).
                      campoCpExtra.setText(campoCpExtra.getText().isBlank() ? tmp.getText()
                              : campoCpExtra.getText() + sepCp() + tmp.getText());
              }));
        JPanel bts = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bts.add(botao("▶ java -jar", e -> rodar(true)));    // usa a Main-Class do manifesto
        bts.add(botao("▶ java -cp", e -> rodar(false)));    // você informa a classe
        bts.add(new JLabel("   Separador do classpath neste sistema: \"" + sepCp() + "\""));
        c.gridx = 1; c.gridy = 4; form.add(bts, c);

        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        p.add(form, BorderLayout.NORTH);
        p.add(comPainel(new JScrollPane(saidaExec), "Saída do programa"), BorderLayout.CENTER);
        return p;
    }

    /**
     * Monta o comando e executa o JAR.
     * @param comJar true = "java -jar app.jar";  false = "java -cp app.jar Classe"
     */
    private void rodar(boolean comJar) {
        String jar = campoJarExec.getText().trim();
        if (jar.isEmpty()) { saidaExec.setText("Escolha um arquivo JAR."); return; }

        // Montamos o comando como uma lista: cada parte é um item.
        List<String> cmd = new ArrayList<>(List.of(javaBin()));
        if (comJar) {
            cmd.add("-jar"); cmd.add(jar);
        } else {
            String cls = campoClasseExec.getText().trim();
            if (cls.isEmpty()) { saidaExec.setText("Informe a classe com main (ex.: com.exemplo.app.Main)."); return; }
            String cp = jar + (campoCpExtra.getText().isBlank() ? "" : sepCp() + campoCpExtra.getText().trim());
            cmd.add("-cp"); cmd.add(cp); cmd.add(cls);
        }
        // Os argumentos digitados viram o args[] do main. "\\s+" = um ou mais espaços.
        if (!campoArgs.getText().isBlank()) cmd.addAll(Arrays.asList(campoArgs.getText().trim().split("\\s+")));
        saidaExec.setText("Executando…\n");
        Path dir = Paths.get(jar).toAbsolutePath().getParent();

        // SwingWorker roda uma tarefa demorada FORA da thread da interface.
        // Se rodássemos o programa direto aqui, a janela ficaria "congelada"
        // até ele terminar.
        //   doInBackground() -> roda em segundo plano
        //   done()           -> roda de volta na thread da interface, ao terminar
        new SwingWorker<String, Void>() {
            protected String doInBackground() { return executar(cmd, dir); }
            protected void done() {
                try {
                    String out = get();   // pega o resultado de doInBackground()
                    saidaExec.setText(out + dicaDeErro(out));
                } catch (Exception ex) { erro(ex); }
            }
        }.execute();
    }

    /**
     * Procura na saída do programa os erros mais comuns ao usar JARs e
     * devolve uma dica em português (seção "Erros comuns" do jar.md).
     * Se não achar nenhum, devolve uma String vazia.
     */
    static String dicaDeErro(String saida) {
        if (saida.contains("no main manifest attribute"))
            return "\n💡 Falta Main-Class no manifesto. Gere com 'JAR executável' marcado (jar cfe) ou use java -cp.";
        if (saida.contains("Could not find or load main class"))
            return "\n💡 Nome da classe errado ou sem o pacote completo (ex.: com.exemplo.app.Main), ou classe fora da raiz do JAR (use -C classes .).";
        if (saida.contains("NoClassDefFoundError") || saida.contains("ClassNotFoundException"))
            return "\n💡 Falta uma dependência no classpath: adicione a lib em -cp ou no Class-Path do manifesto.";
        if (saida.contains("UnsupportedClassVersionError"))
            return "\n💡 Compilado com Java mais novo que o que está rodando. Recompile com javac --release <versão>.";
        return "";
    }

    // ---------- Aba 5: projeto de exemplo ----------
    private JComponent abaExemplo() {
        // Pasta sugerida: <pasta do usuário>/exemplo-jar
        JTextField destino = new JTextField(Paths.get(System.getProperty("user.home"), "exemplo-jar").toString());

        // Mostra na tela o código que será criado.
        JTextArea codigo = areaCodigo(20);
        StringBuilder sb = new StringBuilder();
        // forEach com lambda de dois parâmetros (chave k, valor v) para percorrer o Map.
        FONTES_EXEMPLO.forEach((k, v) -> sb.append("// ===== ").append(k).append(" =====\n").append(v).append('\n'));
        codigo.setText(sb.toString());
        codigo.setCaretPosition(0);   // rola para o início do texto

        JButton criar = new JButton("Criar projeto, compilar e gerar ola.jar + app.jar");
        criar.setFont(criar.getFont().deriveFont(Font.BOLD));
        criar.addActionListener(e -> {
            try {
                Path d = Paths.get(destino.getText().trim());
                log(criarExemplo(d));   // faz todo o trabalho (Parte 2)

                // Preenche as outras abas para o aluno continuar explorando.
                campoClasses.setText(d.resolve("classes").toString());
                recarregarClasses();
                comboMain.setSelectedItem("com.exemplo.app.Main");
                campoSaida.setText(d.resolve("meuapp.jar").toString());
                campoJarInsp.setText(d.resolve("app.jar").toString());
                campoJarExec.setText(d.resolve("app.jar").toString());
                campoClasseExec.setText("com.exemplo.app.Main");
                inspecionar();
                JOptionPane.showMessageDialog(janela, "Projeto criado em\n" + d +
                        "\n\nVeja as abas 2, 3 e 4 — os campos já foram preenchidos.");
            } catch (Exception ex) { erro(ex); }
        });

        JPanel topo = new JPanel(new BorderLayout(6, 6));
        topo.add(new JLabel("Pasta do projeto: "), BorderLayout.WEST);
        topo.add(destino, BorderLayout.CENTER);
        topo.add(criar, BorderLayout.EAST);

        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        p.add(topo, BorderLayout.NORTH);
        p.add(comPainel(new JScrollPane(codigo), "Código que será criado (mesmas classes do jar.md)"), BorderLayout.CENTER);
        return p;
    }

    // ---------- Aba 6: guia rápido ----------
    private JComponent abaGuia() {
        // String.join junta várias Strings colocando "\n" (quebra de linha) entre elas.
        String s = String.join("\n",
            "RESUMO DE COMANDOS",
            "  javac -d classes src/Ola.java                       compila para a pasta classes/",
            "  javac -d classes -sourcepath src src/com/exemplo/app/Main.java",
            "  javac --release 11 ...                               gera bytecode para Java 11",
            "  jar cf  ola.jar -C classes .                         cria JAR (c=criar f=arquivo)",
            "  jar cfe ola.jar Ola -C classes .                     cria JAR executável (e=entry point)",
            "  jar cfm ola.jar manifesto.txt -C classes .           usa manifesto próprio (m)",
            "  jar cvf ...                                          v = mostra o que está sendo adicionado",
            "  jar tf ola.jar                                       lista o conteúdo",
            "  jar xf ola.jar                                       extrai",
            "  jar uf app.jar -C classes com/exemplo/app/Main.class atualiza um arquivo",
            "  unzip -p app.jar META-INF/MANIFEST.MF                lê o manifesto",
            "  java -jar ola.jar                                    roda JAR executável",
            "  java -cp ola.jar Ola                                 roda uma classe pelo nome",
            "",
            "BIBLIOTECAS EXTERNAS (ex.: commons-math3-3.6.1.jar)",
            "  javac -cp commons-math3-3.6.1.jar RaizesComplexas.java",
            "  java  -cp .:commons-math3-3.6.1.jar RaizesComplexas     (Linux/macOS)",
            "  java  -cp .;commons-math3-3.6.1.jar RaizesComplexas     (Windows)",
            "  Ou no manifesto:  Class-Path: lib/commons-math3-3.6.1.jar   (separe várias por espaço, sem *)",
            "",
            "MANIFESTO",
            "  Formato  Nome: valor   — uma linha por atributo",
            "  Main-Class usa o nome completo: com.exemplo.app.Main",
            "  A última linha precisa terminar com ENTER, senão o Java a ignora.",
            "",
            "ERROS COMUNS",
            "  no main manifest attribute          → falta Main-Class (use jar cfe ou java -cp)",
            "  Could not find or load main class   → nome/pacote errado ou classes fora da raiz (use -C classes .)",
            "  ClassNotFoundException / NoClassDefFoundError → dependência fora do classpath",
            "  UnsupportedClassVersionError        → compilado com Java mais novo; use --release",
            "",
            "RECURSOS",
            "  Dentro do JAR use getClass().getResourceAsStream(\"/config/app.properties\"),",
            "  não new File(...) — dentro de um JAR o recurso não é um arquivo no disco.",
            "",
            "VEJA TAMBÉM",
            "  jarsigner / keytool (assinatura), jdeps app.jar (dependências),",
            "  mvn package / gradlew jar, fat JAR com Maven Shade. WAR e EAR são outros formatos.");
        JTextArea t = areaCodigo(30);
        t.setText(s);
        t.setCaretPosition(0);
        return new JScrollPane(t);
    }

    // ---------- Métodos auxiliares da interface ----------
    // Pequenos métodos que evitam repetir o mesmo código em vários lugares
    // (princípio DRY: "Don't Repeat Yourself" — não se repita).

    /** Cria uma área de texto com fonte de largura fixa, só para leitura. */
    private static JTextArea areaCodigo(int linhas) {
        JTextArea a = new JTextArea(linhas, 40);
        a.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        a.setEditable(false);
        return a;
    }

    /** Cria um bloco de texto explicativo, sem fundo, só para leitura. */
    private static JTextArea areaTexto(String s) {
        JTextArea a = new JTextArea(s);
        a.setEditable(false);
        a.setOpaque(false);   // fundo transparente
        a.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        return a;
    }

    /** Coloca um componente dentro de um painel com borda e título. */
    private static JPanel comPainel(JComponent c, String titulo) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new TitledBorder(titulo));
        p.add(c);
        return p;
    }

    /**
     * Cria um botão já com a ação de clique.
     * ActionListener é uma interface funcional (tem um único método),
     * por isso podemos passar uma lambda no lugar dela.
     */
    private static JButton botao(String txt, java.awt.event.ActionListener al) {
        JButton b = new JButton(txt);
        b.addActionListener(al);
        return b;
    }

    /** Configuração padrão das "restrições" do GridBagLayout (margens e alinhamento). */
    private static GridBagConstraints gbc() {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);             // margem de 4 pixels em volta
        c.fill = GridBagConstraints.HORIZONTAL;        // estica na horizontal
        c.anchor = GridBagConstraints.WEST;            // alinha à esquerda
        return c;
    }

    /**
     * Adiciona uma linha de formulário: [rótulo] [campo] [botão opcional].
     * gridx = coluna, gridy = linha, weightx = quanto a coluna cresce ao aumentar a janela.
     */
    private static void linha(JPanel p, GridBagConstraints c, int y, String rot, JComponent campo, JComponent extra) {
        c.gridy = y; c.gridx = 0; c.weightx = 0; p.add(new JLabel(rot), c);   // coluna 0: rótulo
        c.gridx = 1; c.weightx = 1; p.add(campo, c);                          // coluna 1: campo (cresce)
        c.gridx = 2; c.weightx = 0;
        if (extra != null) p.add(extra, c);                                   // coluna 2: botão
    }

    /** Escreve uma mensagem no console da janela e rola até o final. */
    private void log(String s) {
        console.append(s.endsWith("\n") ? s : s + "\n");
        console.setCaretPosition(console.getDocument().getLength());
    }

    /** Mostra um erro no console e numa caixa de diálogo. */
    private void erro(Exception ex) {
        log("✖ Erro: " + ex.getMessage());
        JOptionPane.showMessageDialog(janela, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
    }

    // =========================================================================
    //  PARTE 4 — MODO TEXTO (sem janela)
    //  Útil em servidores sem interface gráfica e para testar rapidamente.
    //  Reaproveita os mesmos métodos da Parte 1 (é por isso que a lógica
    //  ficou separada da interface).
    // =========================================================================

    /**
     * Interpreta os argumentos do terminal e executa o comando pedido.
     * @param a os argumentos (a[0] é o nome do comando: gerar, listar...)
     * @return código de saída: 0 = sucesso, 1 = erro, 2 = uso incorreto
     */
    static int modoTexto(String[] a) {
        try {
            // switch escolhe um caminho de acordo com o valor de a[0].
            // "break" sai do switch; "return" sai do método inteiro.
            switch (a[0]) {
                case "gerar": {
                    if (a.length < 3) break;   // faltam argumentos -> mostra o "Uso"
                    List<String> it = gerarJar(Paths.get(a[1]), Paths.get(a[2]),
                            a.length > 3 ? a[3] : null,      // ClassePrincipal (opcional)
                            a.length > 4 ? a[4] : null,      // Class-Path (opcional)
                            System.out);
                    System.out.println("JAR gerado: " + a[2] + " (" + it.size() + " entradas + manifesto)");
                    return 0;
                }
                case "listar":
                    if (a.length < 2) break;
                    // Referência de método: imprime cada linha da lista.
                    listarJar(Paths.get(a[1])).forEach(System.out::println);
                    return 0;
                case "manifesto":
                    if (a.length < 2) break;
                    System.out.print(lerManifesto(Paths.get(a[1])));
                    return 0;
                case "exemplo":
                    System.out.print(criarExemplo(Paths.get(a.length > 1 ? a[1] : "exemplo-jar")));
                    return 0;
                default:
                    // comando desconhecido: segue para a mensagem de uso abaixo
            }
        } catch (IOException ex) {
            System.err.println("Erro: " + ex.getMessage());   // System.err = saída de erros
            return 1;
        }
        // Se chegou aqui, o comando estava incompleto ou não existe.
        System.out.println("Uso:\n" +
            "  java GeradorDeJar                                 (abre a janela)\n" +
            "  java GeradorDeJar gerar <pastaClasses> <saida.jar> [ClassePrincipal] [Class-Path]\n" +
            "  java GeradorDeJar listar <arquivo.jar>\n" +
            "  java GeradorDeJar manifesto <arquivo.jar>\n" +
            "  java GeradorDeJar exemplo [pastaDestino]");
        return 2;
    }
}
