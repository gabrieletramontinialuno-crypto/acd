import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

/* Análise estatística e gráficos dos resultados do experimento TP1
    Lê o resultados.csv gerado por pelo experimento e produz:
    - estatisticas.csv : por algoritmo × tamanho × caso: 
        nº de repetições, nº de repetições descartadas, 
        média, mediana, mínimo, máximo, desvio-padrão (amostral, divisor n-1), Q1 e Q3 - tudo em milissegundos;
    - barras: um PNG por (tamanho, caso), com a média ± desvio-padrão;
    - boxplot: um PNG por (tamanho, caso), com a distribuição das repetições;
    - dispersao: um PNG por caso, com a média de cada algoritmo em cada tamanho (tempo × tamanho).
    As repetições descartadas (descartes.csv, na mesma pasta de entrada, se existir) NÃO entram nas estatísticas; só são contadas para informação.
*/

public class AnaliseResultados {

    // Estatísticas de uma configuração (todos os valores em ms). 
    static final class Estatistica {
        final double[] valores; // ordenados crescentemente
        final int descartadas;
        final double media, mediana, min, max, desvio, q1, q3;

        Estatistica(List<Double> lista, int descartadas) {
            valores = new double[lista.size()];
            for (int i = 0; i < valores.length; i++) valores[i] = lista.get(i);
            Arrays.sort(valores);
            this.descartadas = descartadas;
            int n = valores.length;
            double soma = 0;
            for (double v : valores) soma += v;
            media = soma / n;
            double ss = 0;
            for (double v : valores) ss += (v - media) * (v - media);
            desvio = n > 1 ? Math.sqrt(ss / (n - 1)) : 0.0;
            min = valores[0];
            max = valores[n - 1];
            mediana = quantil(valores, 0.5);
            q1 = quantil(valores, 0.25);
            q3 = quantil(valores, 0.75);
        }

        // Quantil por interpolação linear (método 7, o padrão de R/NumPy). 
        private static double quantil(double[] v, double p) {
            double pos = (v.length - 1) * p;
            int i = (int) Math.floor(pos);
            int j = Math.min(i + 1, v.length - 1);
            return v[i] + (pos - i) * (v[j] - v[i]);
        }
    }

    private static String chave(String alg, int n, String caso) {
        return alg + "|" + n + "|" + caso;
    }

    private static String nomeCaso(String caso) {
        switch (caso) {
            case "ordenado": return "ordenado (crescente)";
            case "decrescente": return "decrescente";
            case "aleatorio": return "aleatório";
            default: return caso;
        }
    }

    public static void main(String[] args) throws IOException {
        System.setProperty("java.awt.headless", "true");
        Path entrada = Paths.get("resultados", "resultados.csv");
        Path saida = null;
        if (args.length % 2 != 0) throw new IllegalArgumentException("Opções devem ser pares '--nome valor'");
        for (int i = 0; i < args.length; i += 2) {
            switch (args[i]) {
                case "--entrada": entrada = Paths.get(args[i + 1]); break;
                case "--saida": saida = Paths.get(args[i + 1]); break;
                default: throw new IllegalArgumentException("Opção desconhecida: " + args[i]);
            }
        }
        if (saida == null) {
            Path pai = entrada.toAbsolutePath().getParent();
            saida = pai.resolve("analise");
        }
        if (!Files.exists(entrada)) {
            throw new IOException("Arquivo não encontrado: " + entrada + " (rode o Experimento antes)");
        }

        // ---- Leitura ----
        Map<String, List<Double>> tempos = new HashMap<>();
        Map<String, Integer> descartes = new HashMap<>();
        Map<String, String> tipoDado = new HashMap<>();
        TreeSet<Integer> tamanhosSet = new TreeSet<>();
        List<String> linhas = Files.readAllLines(entrada, StandardCharsets.UTF_8);
        for (int i = 1; i < linhas.size(); i++) {
            String[] c = linhas.get(i).split(",");
            if (c.length < 6) continue;
            int n = Integer.parseInt(c[2]);
            tamanhosSet.add(n);
            tipoDado.put(c[0], c[1]);
            tempos.computeIfAbsent(chave(c[0], n, c[3]), k -> new ArrayList<>())
                    .add(Long.parseLong(c[5]) / 1e6); // ns -> ms
        }
        Path arqDescartes = entrada.resolveSibling("descartes.csv");
        if (Files.exists(arqDescartes)) {
            List<String> ld = Files.readAllLines(arqDescartes, StandardCharsets.UTF_8);
            for (int i = 1; i < ld.size(); i++) {
                String[] c = ld.get(i).split(",");
                if (c.length < 6) continue;
                descartes.merge(chave(c[0], Integer.parseInt(c[2]), c[3]), 1, Integer::sum);
            }
        }
        if (tempos.isEmpty()) {
            throw new IOException("Nenhum resultado em " + entrada);
        }

        // ---- Estatísticas ----
        Map<String, Estatistica> est = new LinkedHashMap<>();
        for (Map.Entry<String, List<Double>> e : tempos.entrySet()) {
            est.put(e.getKey(), new Estatistica(e.getValue(), descartes.getOrDefault(e.getKey(), 0)));
        }
        List<Integer> tamanhos = new ArrayList<>(tamanhosSet);
        List<String> casos = new ArrayList<>();
        for (String c : Experimento.CASOS) {
            for (int n : tamanhos) {
                if (algoritmosPresentes(est, n, c).size() > 0) { casos.add(c); break; }
            }
        }

        Files.createDirectories(saida);
        escreverCsv(saida.resolve("estatisticas.csv"), est, tipoDado, tamanhos, casos);

        // ---- Gráficos ----
        NumberFormat nf = NumberFormat.getIntegerInstance(new Locale("pt", "BR"));
        int gerados = 0;
        for (int n : tamanhos) {
            for (String caso : casos) {
                List<String> algs = algoritmosPresentes(est, n, caso);
                if (algs.isEmpty()) continue;
                Map<String, Estatistica> porAlg = new HashMap<>();
                for (String a : algs) porAlg.put(a, est.get(chave(a, n, caso)));
                String sufixo = "n = " + nf.format(n) + ", caso " + nomeCaso(caso);
                String nomeArq = "n" + n + "_" + caso + ".png";
                Graficos.barras(saida.resolve("barras").resolve("barras_" + nomeArq).toFile(),
                        "Tempo médio de execução — " + sufixo, algs, porAlg);
                Graficos.boxplot(saida.resolve("boxplot").resolve("boxplot_" + nomeArq).toFile(),
                        "Distribuição dos tempos de execução — " + sufixo, algs, porAlg);
                gerados += 2;
            }
        }
        for (String caso : casos) {
            List<String> algs = new ArrayList<>();
            Map<String, Map<Integer, Estatistica>> dados = new HashMap<>();
            for (String a : Experimento.ALGORITMOS) {
                Map<Integer, Estatistica> porTamanho = new HashMap<>();
                for (int n : tamanhos) {
                    Estatistica e = est.get(chave(a, n, caso));
                    if (e != null) porTamanho.put(n, e);
                }
                if (!porTamanho.isEmpty()) {
                    algs.add(a);
                    dados.put(a, porTamanho);
                }
            }
            if (algs.isEmpty()) continue;
            Graficos.dispersao(new File(saida.toFile(), "dispersao/dispersao_" + caso + ".png"),
                    "Tempo de execução × tamanho do vetor — caso " + nomeCaso(caso), algs, tamanhos, dados);
            gerados++;
        }

        System.out.println("Configurações analisadas: " + est.size());
        System.out.println("Gráficos gerados: " + gerados);
        System.out.println("Saída: " + saida.toAbsolutePath());
    }

    private static List<String> algoritmosPresentes(Map<String, Estatistica> est, int n, String caso) {
        List<String> r = new ArrayList<>();
        for (String a : Experimento.ALGORITMOS) {
            if (est.containsKey(chave(a, n, caso))) r.add(a);
        }
        return r;
    }

    private static void escreverCsv(Path arq, Map<String, Estatistica> est, Map<String, String> tipoDado,
                                    List<Integer> tamanhos, List<String> casos) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("algoritmo,tipo_dado,tamanho,caso,repeticoes,descartadas,media_ms,mediana_ms,")
                .append("minimo_ms,maximo_ms,desvio_padrao_ms,q1_ms,q3_ms").append(System.lineSeparator());
        for (int n : tamanhos) {
            for (String caso : casos) {
                for (String a : Experimento.ALGORITMOS) {
                    Estatistica e = est.get(chave(a, n, caso));
                    if (e == null) continue;
                    sb.append(String.format(Locale.ROOT, "%s,%s,%d,%s,%d,%d,%.6f,%.6f,%.6f,%.6f,%.6f,%.6f,%.6f%s",
                            a, tipoDado.get(a), n, caso, e.valores.length, e.descartadas, e.media, e.mediana,
                            e.min, e.max, e.desvio, e.q1, e.q3, System.lineSeparator()));
                }
            }
        }
        Files.write(arq, sb.toString().getBytes(StandardCharsets.UTF_8));
    }
}
