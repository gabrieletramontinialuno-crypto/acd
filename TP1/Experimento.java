import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/* Experimento de desempenho (TP1)
    Executa, para cada tamanho × caso × algoritmo, 30 repetições (configurável),
    cada configuração em um processo JVM filho, e registra todos os tempos individuais em CSV.

    Regras implementadas:
    - Tamanhos: 100, 1.000, 10.000, 100.000, 1.000.000.
    - Casos: ordenado (crescente), decrescente e aleatorio.
    - Mesmos dados para todos os algoritmos e uma cópia nova do vetor a cada execução;
    só a chamada de ordenação é cronometrada (System.nanoTime), dentro do filho.
    - Limite de 10 min por execução: 
    estourado o limite, o processo é morto, o resultado é DESCARTADO 
    (vai para descartes.csv, não para resultados.csv).
    - Para 1.000.000 de elementos, Bubble, Insertion e Selection são omitidos.
    - Aquecimento da JVM antes das medições (não registrado).
    - Retomável: se resultados.csv/descartes.csv já existirem, repetições já registradas (inclusive as descartadas) não são refeitas.
*/

public class Experimento {

    static final String[] ALGORITMOS = {"Bubble", "Insertion", "Selection", "Shell", "Heap",
            "Merge", "Quick", "Counting", "Radix", "Bucket"};
    static final int[] TAMANHOS = {100, 1_000, 10_000, 100_000, 1_000_000};
    static final String[] CASOS = {"ordenado", "decrescente", "aleatorio"};
    // Algoritmos quadráticos não executados em 1.000.000 de elementos.
    static final Set<String> SEM_UM_MILHAO = new HashSet<>(Arrays.asList("Bubble", "Insertion", "Selection"));
    static final int TAMANHO_MAXIMO_QUADRATICOS = 100_000;

    private static final String FIM = new String("<fim>"); // sentinela comparada por identidade
    private static final String CAB_RESULTADOS = "algoritmo,tipo_dado,tamanho,caso,repeticao,tempo_ns";
    private static final String CAB_DESCARTES = "algoritmo,tipo_dado,tamanho,caso,repeticao,motivo";

    // Configuração
    private int[] tamanhos = TAMANHOS;
    private String[] algoritmos = ALGORITMOS;
    private String[] casos = CASOS;
    private int repeticoes = 30;
    private long timeoutSeg = 600;
    private int aquecimentos = 10;
    private Path pastaSaida = Paths.get("resultados");
    private List<String> jvmArgs = new ArrayList<>();

    private Path arqResultados;
    private Path arqDescartes;
    private Map<String, Set<Integer>> feitos = new HashMap<>();

    public static void main(String[] args) throws Exception {
        Experimento e = new Experimento();
        e.lerArgumentos(args);
        e.executar();
    }

    // ------------------------------------------------------------------
    private void lerArgumentos(String[] args) {
        if (args.length % 2 != 0) {
            throw new IllegalArgumentException("Opções devem ser pares '--nome valor'");
        }
        for (int i = 0; i < args.length; i += 2) {
            String valor = args[i + 1];
            switch (args[i]) {
                case "--tamanhos":
                    String[] ts = valor.split(",");
                    tamanhos = new int[ts.length];
                    for (int k = 0; k < ts.length; k++) tamanhos[k] = Integer.parseInt(ts[k].trim());
                    break;
                case "--algoritmos": algoritmos = valor.split(","); break;
                case "--casos": casos = valor.split(","); break;
                case "--reps": repeticoes = Integer.parseInt(valor); break;
                case "--timeout-seg": timeoutSeg = Long.parseLong(valor); break;
                case "--warmups": aquecimentos = Integer.parseInt(valor); break;
                case "--saida": pastaSaida = Paths.get(valor); break;
                case "--jvm": jvmArgs.addAll(Arrays.asList(valor.trim().split("\\s+"))); break;
                default: throw new IllegalArgumentException("Opção desconhecida: " + args[i]);
            }
        }
        for (String a : algoritmos) {
            if (!Arrays.asList(ALGORITMOS).contains(a)) {
                throw new IllegalArgumentException("Algoritmo desconhecido: " + a);
            }
        }
        for (String c : casos) {
            if (!Arrays.asList(CASOS).contains(c)) {
                throw new IllegalArgumentException("Caso desconhecido: " + c);
            }
        }
    }

    // ------------------------------------------------------------------
    private void executar() throws Exception {
        Files.createDirectories(pastaSaida);
        arqResultados = pastaSaida.resolve("resultados.csv");
        arqDescartes = pastaSaida.resolve("descartes.csv");
        garantirCabecalho(arqResultados, CAB_RESULTADOS);
        garantirCabecalho(arqDescartes, CAB_DESCARTES);
        carregarFeitos(arqResultados);
        carregarFeitos(arqDescartes);
        registrarAmbiente();

        int total = 0;
        for (int n : tamanhos) for (String a : algoritmos) if (aplicavel(a, n)) total += casos.length;
        int atual = 0;
        long t0 = System.nanoTime();

        for (int n : tamanhos) {
            for (String caso : casos) {
                for (String alg : algoritmos) {
                    if (!aplicavel(alg, n)) continue;
                    atual++;
                    System.out.printf("[%d/%d] %s | n=%d | %s%n", atual, total, alg, n, caso);
                    executarConfiguracao(alg, n, caso);
                }
            }
        }
        System.out.printf("Concluído em %.1f min. Resultados em %s%n",
                (System.nanoTime() - t0) / 6e10, pastaSaida.toAbsolutePath());
    }

    // Falso para Bubble/Insertion/Selection quando n = 1.000.000 (ou mais).
    private static boolean aplicavel(String alg, int n) {
        return !(SEM_UM_MILHAO.contains(alg) && n > TAMANHO_MAXIMO_QUADRATICOS);
    }

    private static String chave(String alg, int n, String caso) {
        return alg + "|" + n + "|" + caso;
    }

    private static String tipoDado(String alg) {
        return ExecucaoFilho.ehLinear(alg) ? "int[]" : "Integer[]";
    }

    // ------------------------------------------------------------------
    // Executa as repetições faltantes de uma configuração, em blocos contíguos.
    private void executarConfiguracao(String alg, int n, String caso) throws Exception {
        Set<Integer> ja = feitos.computeIfAbsent(chave(alg, n, caso), k -> new HashSet<>());
        int rep = 1;
        while (rep <= repeticoes) {
            if (ja.contains(rep)) {
                rep++;
                continue;
            }
            int fim = rep;
            while (fim + 1 <= repeticoes && !ja.contains(fim + 1)) fim++;
            rep = executarBloco(alg, n, caso, rep, fim, ja);
        }
    }

    // Lança um processo filho para as repetições [ini, fim].
    // Retorna a próxima repetição a tratar (fim+1 se tudo correu, ou a seguinte à que estourou o limite).
    private int executarBloco(String alg, int n, String caso, int ini, int fim, Set<Integer> ja)
            throws Exception {
        List<String> cmd = new ArrayList<>();
        cmd.add(Paths.get(System.getProperty("java.home"), "bin", "java").toString());
        cmd.addAll(jvmArgs);
        cmd.addAll(Arrays.asList("-cp", System.getProperty("java.class.path"), "ExecucaoFilho",
                alg, String.valueOf(n), caso, String.valueOf(ini), String.valueOf(fim),
                String.valueOf(aquecimentos)));
        ProcessBuilder pb = new ProcessBuilder(cmd).redirectErrorStream(true);
        Process p = pb.start();

        BlockingQueue<String> fila = new LinkedBlockingQueue<>();
        Thread leitor = new Thread(() -> {
            try (BufferedReader r = new BufferedReader(
                    new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                String linha;
                while ((linha = r.readLine()) != null) fila.add(linha);
            } catch (IOException ignorado) {
                // processo encerrado
            }
            fila.add(FIM);
        });
        leitor.setDaemon(true);
        leitor.start();

        long limiteNs = TimeUnit.SECONDS.toNanos(timeoutSeg);
        long prazo = System.nanoTime() + limiteNs; // inclui partida da JVM, geração e aquecimento
        int proxima = ini;
        while (proxima <= fim) {
            long restante = prazo - System.nanoTime();
            String linha = restante > 0 ? fila.poll(restante, TimeUnit.NANOSECONDS) : null;
            if (linha == null) { // estourou o tempo: mata o processo e descarta esta repetição
                p.destroyForcibly();
                p.waitFor();
                System.out.printf("   rep %d: TIMEOUT (> %d s), descartada%n", proxima, timeoutSeg);
                descartar(alg, n, caso, proxima, "TIMEOUT>" + timeoutSeg + "s", ja);
                return proxima + 1;
            }
            if (linha == FIM) { // processo terminou sem entregar tudo (ex.: OutOfMemoryError)
                p.waitFor();
                for (int r = proxima; r <= fim; r++) {
                    descartar(alg, n, caso, r, "FALHA_PROCESSO", ja);
                }
                System.out.printf("   reps %d-%d: processo filho falhou, descartadas%n", proxima, fim);
                return fim + 1;
            }
            if (linha.startsWith("REP;")) {
                String[] c = linha.split(";");
                int repRecebida = Integer.parseInt(c[1]);
                if (c[3].equals("OK")) {
                    escrever(arqResultados, alg + "," + tipoDado(alg) + "," + n + "," + caso + ","
                            + repRecebida + "," + c[2]);
                    ja.add(repRecebida);
                    System.out.printf("   rep %d: %.3f ms%n", repRecebida, Long.parseLong(c[2]) / 1e6);
                } else {
                    System.out.printf("   rep %d: RESULTADO INCORRETO, descartada%n", repRecebida);
                    descartar(alg, n, caso, repRecebida, "RESULTADO_INCORRETO", ja);
                }
                proxima = repRecebida + 1;
                prazo = System.nanoTime() + limiteNs; // novo prazo para a próxima execução
            } else {
                System.err.println("   [filho] " + linha); // mensagens inesperadas (ex.: exceções)
            }
        }
        if (!p.waitFor(30, TimeUnit.SECONDS)) {
            p.destroyForcibly();
        }
        return fim + 1;
    }

    // ------------------------------------------------------------------
    private void descartar(String alg, int n, String caso, int rep, String motivo, Set<Integer> ja)
            throws IOException {
        escrever(arqDescartes, alg + "," + tipoDado(alg) + "," + n + "," + caso + "," + rep + "," + motivo);
        ja.add(rep);
    }

    private static void garantirCabecalho(Path arq, String cabecalho) throws IOException {
        if (!Files.exists(arq) || Files.size(arq) == 0) {
            Files.write(arq, (cabecalho + System.lineSeparator()).getBytes(StandardCharsets.UTF_8));
        }
    }

    // Anexa uma linha e fecha o arquivo: cada tempo fica salvo mesmo se o programa for interrompido.
    private static void escrever(Path arq, String linha) throws IOException {
        try (Writer w = Files.newBufferedWriter(arq, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            w.write(linha);
            w.write(System.lineSeparator());
        }
    }

    private void carregarFeitos(Path arq) throws IOException {
        List<String> linhas = Files.readAllLines(arq, StandardCharsets.UTF_8);
        for (int i = 1; i < linhas.size(); i++) {
            String[] c = linhas.get(i).split(",");
            if (c.length < 6) continue;
            feitos.computeIfAbsent(chave(c[0], Integer.parseInt(c[2]), c[3]), k -> new HashSet<>())
                    .add(Integer.parseInt(c[4]));
        }
    }

    // Registra hardware/software e parâmetros (necessário para a metodologia do relatório).
    private void registrarAmbiente() throws IOException {
        Runtime rt = Runtime.getRuntime();
        StringBuilder sb = new StringBuilder();
        sb.append("=== Execução iniciada em ").append(LocalDateTime.now()).append(" ===\n");
        sb.append("Java: ").append(System.getProperty("java.version")).append(" (")
                .append(System.getProperty("java.vm.name")).append(", ")
                .append(System.getProperty("java.vendor")).append(")\n");
        sb.append("SO: ").append(System.getProperty("os.name")).append(" ")
                .append(System.getProperty("os.version")).append(" ")
                .append(System.getProperty("os.arch")).append("\n");
        sb.append("Processadores lógicos: ").append(rt.availableProcessors()).append("\n");
        sb.append("Memória máxima da JVM do orquestrador (MB): ").append(rt.maxMemory() / (1024 * 1024)).append("\n");
        sb.append("Argumentos extras da JVM filha: ").append(jvmArgs).append("\n");
        sb.append("Tamanhos: ").append(Arrays.toString(tamanhos)).append("\n");
        sb.append("Casos: ").append(Arrays.toString(casos)).append("\n");
        sb.append("Algoritmos: ").append(Arrays.toString(algoritmos)).append("\n");
        sb.append("Repetições: ").append(repeticoes).append(" | Aquecimentos: ").append(aquecimentos)
                .append(" | Timeout (s): ").append(timeoutSeg).append("\n\n");
        Files.write(pastaSaida.resolve("ambiente.txt"), sb.toString().getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}