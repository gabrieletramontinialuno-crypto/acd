import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class Experimento {

    private static final int NUM_WARMUP = 10;
    private static final int NUM_EXECUCOES = 30; // TP2 exige no mínimo 10
    private static final int VERTICE_ORIGEM = 0;
    // Cada amostra deve durar ao menos este tempo; se não, repete k vezes e divide por k
    private static final double TEMPO_MIN_AMOSTRA_MS = 5.0;
    private static final java.util.Random RANDOM = new java.util.Random(42);

    private static class InfoArquivo {
        final File arquivo;
        final int numV;
        final int numE;
        final double densidade;

        InfoArquivo(File arquivo, int numV, int numE) {
            this.arquivo = arquivo;
            this.numV = numV;
            this.numE = numE;
            this.densidade = (double) numE / ((double) numV * (numV - 1));
        }

        String getCategoriaDensidade() {
            // Critério: Esparso D <= 0.4 ; Denso D >= 0.6
            return (densidade < 0.5) ? "Esparso" : "Denso";
        }
    }

    // Sobrecarga padrão (mantém compatibilidade com chamadas antigas, normalizando por padrão)
    public static void executarExperimentoCompleto(File diretorioGrafos,
                                                   File arquivoCSVDetalhado,
                                                   File arquivoCSVResumo) throws IOException {
        executarExperimentoCompleto(diretorioGrafos, arquivoCSVDetalhado, arquivoCSVResumo, true);
    }

    // Método principal que recebe a escolha do usuário (normalizar = true ou false)
    public static void executarExperimentoCompleto(File diretorioGrafos,
                                                   File arquivoCSVDetalhado,
                                                   File arquivoCSVResumo,
                                                   boolean normalizar) throws IOException {
        File[] arquivos = diretorioGrafos.listFiles((dir, name) -> name.toLowerCase().endsWith(".gr"));
        if (arquivos == null || arquivos.length == 0) {
            System.out.println("Nenhum arquivo .gr encontrado em: " + diretorioGrafos.getAbsolutePath());
            System.out.println("Coloque os 15 arquivos .gr nessa pasta ou use a opção 11 do menu para gerar arquivos sintéticos.");
            return;
        }

        List<InfoArquivo> lista = new ArrayList<>();
        for (File f : arquivos) {
            LeitorGrafoGR.MetadadosGR meta = LeitorGrafoGR.lerMetadados(f);
            lista.add(new InfoArquivo(f, meta.numVertices, meta.numArestas));
        }
        lista.sort(Comparator.comparingInt((InfoArquivo a) -> a.numV).thenComparingInt(a -> a.numE));

        System.out.printf("Iniciando experimento [%s] com %d arquivos .gr (%d execuções cronometradas + %d warm-up por configuração)...%n",
                normalizar ? "NORMALIZADO" : "BRUTO", lista.size(), NUM_EXECUCOES, NUM_WARMUP);

        aquecimentoGlobal(lista, normalizar);

        try (BufferedWriter bwDet = new BufferedWriter(new FileWriter(arquivoCSVDetalhado));
             BufferedWriter bwRes = new BufferedWriter(new FileWriter(arquivoCSVResumo))) {

            bwDet.write("arquivo,algoritmo,representacao,V,E,densidade,categoria_densidade,execucao,tempo_ms,memoria_estimada_bytes,memoria_heap_bytes\n");
            bwRes.write("arquivo,algoritmo,representacao,V,E,densidade,categoria_densidade,media_ms,desvio_padrao_ms,min_ms,max_ms,memoria_estimada_bytes,memoria_heap_bytes\n");

            for (InfoArquivo info : lista) {
                System.out.printf("%nProcessando %s (|V|=%d, |E|=%d, D=%.2f - %s)...%n",
                        info.arquivo.getName(), info.numV, info.numE, info.densidade, info.getCategoriaDensidade());

                // Carregamento e medição de memória: LA
                long memAntesLA = medirHeapUsada();
                IGrafo grafoLA = LeitorGrafoGR.carregar(info.arquivo, false, normalizar);
                long memHeapLA = Math.max(0, medirHeapUsada() - memAntesLA);
                long memEstLA = estimarMemoriaBytes(grafoLA);

                // Carregamento e medição de memória: MA
                long memAntesMA = medirHeapUsada();
                IGrafo grafoMA = LeitorGrafoGR.carregar(info.arquivo, true, normalizar);
                long memHeapMA = Math.max(0, medirHeapUsada() - memAntesMA);
                long memEstMA = estimarMemoriaBytes(grafoMA);

                for (String alg : new String[]{"Bellman-Ford", "Dijkstra"}) {
                    // Ordem LA/MA aleatória (seed fixa) para evitar viés de ordem
                    if (RANDOM.nextBoolean()) {
                        executarBateria(alg, grafoLA, info, memEstLA, memHeapLA, bwDet, bwRes);
                        executarBateria(alg, grafoMA, info, memEstMA, memHeapMA, bwDet, bwRes);
                    } else {
                        executarBateria(alg, grafoMA, info, memEstMA, memHeapMA, bwDet, bwRes);
                        executarBateria(alg, grafoLA, info, memEstLA, memHeapLA, bwDet, bwRes);
                    }
                }
            }
        }

        System.out.println("\nExperimento concluído com sucesso!");
        System.out.println("Dados individuais (para Boxplots): " + arquivoCSVDetalhado.getAbsolutePath());
        System.out.println("Resumo estatístico:                " + arquivoCSVResumo.getAbsolutePath());
    }

    private static void executarBateria(String algoritmo, IGrafo grafo, InfoArquivo info,
                                        long memEst, long memHeap,
                                        BufferedWriter bwDet, BufferedWriter bwRes) throws IOException {
        // Warm-up para compilação JIT
        long iniWarm = System.nanoTime();
        for (int w = 0; w < NUM_WARMUP; w++) {
            rodarAlgoritmo(algoritmo, grafo);
        }
        double msPorExec = (System.nanoTime() - iniWarm) / 1_000_000.0 / NUM_WARMUP;
        // Repetições internas para tempos muito curtos (reduz ruído do timer/SO)
        int k = Math.max(1, (int) Math.ceil(TEMPO_MIN_AMOSTRA_MS / Math.max(msPorExec, 1e-6)));

        double[] temposMs = new double[NUM_EXECUCOES];
        for (int exec = 0; exec < NUM_EXECUCOES; exec++) {
            long inicio = System.nanoTime();
            for (int r = 0; r < k; r++) {
                rodarAlgoritmo(algoritmo, grafo);
            }
            long fim = System.nanoTime();
            temposMs[exec] = (fim - inicio) / 1_000_000.0 / k;

            bwDet.write(String.format(Locale.US, "%s,%s,%s,%d,%d,%.4f,%s,%d,%.6f,%d,%d%n",
                    info.arquivo.getName(), algoritmo, tipoRepresentacao(grafo),
                    info.numV, info.numE, info.densidade, info.getCategoriaDensidade(),
                    exec + 1, temposMs[exec], memEst, memHeap));
        }

        double soma = 0.0, min = Double.POSITIVE_INFINITY, max = Double.NEGATIVE_INFINITY;
        for (double t : temposMs) {
            soma += t;
            if (t < min) min = t;
            if (t > max) max = t;
        }
        double media = soma / NUM_EXECUCOES;
        double somaQuad = 0.0;
        for (double t : temposMs) {
            double diff = t - media;
            somaQuad += diff * diff;
        }
        double desvio = Math.sqrt(somaQuad / (NUM_EXECUCOES - 1));

        bwRes.write(String.format(Locale.US, "%s,%s,%s,%d,%d,%.4f,%s,%.6f,%.6f,%.6f,%.6f,%d,%d%n",
                info.arquivo.getName(), algoritmo, tipoRepresentacao(grafo),
                info.numV, info.numE, info.densidade, info.getCategoriaDensidade(),
                media, desvio, min, max, memEst, memHeap));

        System.out.printf(Locale.US, "  %-13s [%s] -> média: %8.3f ms (dp: %6.3f ms) | mem. est.: %,.1f KB%n",
                algoritmo, tipoRepresentacao(grafo), media, desvio, memEst / 1024.0);
    }

    private static void aquecimentoGlobal(List<InfoArquivo> lista, boolean normalizar) throws IOException {
        System.out.println("Aquecimento global da JVM...");
        List<IGrafo> grafos = new ArrayList<>();
        for (InfoArquivo info : lista) {
            if (info.numV <= 200) {
                grafos.add(LeitorGrafoGR.carregar(info.arquivo, false, normalizar));
                grafos.add(LeitorGrafoGR.carregar(info.arquivo, true, normalizar));
            }
        }
        long fim = System.nanoTime() + 2_000_000_000L;
        while (System.nanoTime() < fim) {
            for (IGrafo g : grafos) {
                rodarAlgoritmo("Bellman-Ford", g);
                rodarAlgoritmo("Dijkstra", g);
            }
        }
    }

    private static void rodarAlgoritmo(String algoritmo, IGrafo grafo) {
        if ("Bellman-Ford".equals(algoritmo)) {
            BellmanFord.executar(grafo, VERTICE_ORIGEM);
        } else if ("Dijkstra".equals(algoritmo)) {
            Dijkstra.executar(grafo, VERTICE_ORIGEM);
        }
    }

    private static long medirHeapUsada() {
        Runtime rt = Runtime.getRuntime();
        System.gc();
        try {
            Thread.sleep(30);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
        return rt.totalMemory() - rt.freeMemory();
    }

    // "LA" ou "MA", conforme a classe do grafo. 
    private static String tipoRepresentacao(IGrafo grafo) {
        return (grafo instanceof GrafoMatrizAdjacencia) ? "MA" : "LA";
    }

    // Densidade de um grafo dirigido: D = |E| / (|V| (|V| - 1)). 
    static double calcularDensidade(IGrafo grafo) {
        long n = grafo.numVertices();
        return n < 2 ? 0.0 : grafo.numArestas() / (double) (n * (n - 1));
    }


    private static long estimarMemoriaBytes(IGrafo grafo) {
        long n = grafo.numVertices();
        long e = grafo.numArestas();
        long base = n * (24 + 48) + e * (32 + 4);
        if (grafo instanceof GrafoMatrizAdjacencia) {
            return base + 16 + 4 * n + n * (16 + 4 * n);
        }
        long refsAdj = 0;
        for (int u = 0; u < n; u++) {
            refsAdj += grafo.adjacentes(u).size();
        }
        return base + n * (24 + 16) + 4 * refsAdj;
    }
}