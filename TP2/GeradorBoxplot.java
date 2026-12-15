import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import javax.imageio.ImageIO;

public class GeradorBoxplot {

    private static final Color COR_LA = new Color(76, 114, 176);   // Azul
    private static final Color COR_MA = new Color(221, 132, 82);   // Laranja
    private static final Color COR_GRADE = new Color(220, 220, 220);
    private static final Color COR_TEXTO = new Color(35, 35, 35);

    static {
        // Permite gerar PNGs sem servidor gráfico (X11)
        System.setProperty("java.awt.headless", "true");
    }

    private static class Registro {
        final String algoritmo;
        final String representacao;
        final int v;
        final int e;
        final double densidade;
        final String categoria;
        final double tempoMs;

        Registro(String algoritmo, String representacao, int v, int e,
                 double densidade, String categoria, double tempoMs) {
            this.algoritmo = algoritmo;
            this.representacao = representacao;
            this.v = v;
            this.e = e;
            this.densidade = densidade;
            this.categoria = categoria;
            this.tempoMs = tempoMs;
        }
    }

    private static class EstatisticasBox {
        final double q1;
        final double mediana;
        final double q3;
        final double limiteInf;
        final double limiteSup;
        final List<Double> outliers;

        EstatisticasBox(List<Double> valores) {
            double[] ord = new double[valores.size()];
            for (int i = 0; i < valores.size(); i++) ord[i] = valores.get(i);
            Arrays.sort(ord);

            this.q1 = percentil(ord, 0.25);
            this.mediana = percentil(ord, 0.50);
            this.q3 = percentil(ord, 0.75);

            double iqr = q3 - q1;
            double cercaInf = q1 - 1.5 * iqr;
            double cercaSup = q3 + 1.5 * iqr;

            double minOk = ord[ord.length - 1];
            double maxOk = ord[0];
            this.outliers = new ArrayList<>();

            for (double val : ord) {
                if (val < cercaInf || val > cercaSup) {
                    outliers.add(val);
                } else {
                    if (val < minOk) minOk = val;
                    if (val > maxOk) maxOk = val;
                }
            }
            this.limiteInf = Math.min(minOk, q1);
            this.limiteSup = Math.max(maxOk, q3);
        }

        private static double percentil(double[] ord, double p) {
            if (ord.length == 1) return ord[0];
            double pos = p * (ord.length - 1);
            int lo = (int) Math.floor(pos);
            int hi = (int) Math.ceil(pos);
            return ord[lo] + (pos - lo) * (ord[hi] - ord[lo]);
        }
    }

    public static void main(String[] args) {
        File csv = new File(args.length > 0 ? args[0] : "resultados_experimento.csv");
        String sufixo = args.length > 1 ? args[1] : "";
        try {
            gerarTudo(csv, sufixo);
        } catch (IOException e) {
            System.out.println("Erro ao gerar boxplots: " + e.getMessage());
        }
    }

    // Sobrecarga de compatibilidade
    public static void gerarTudo(File arquivoCSV) throws IOException {
        gerarTudo(arquivoCSV, "");
    }

    public static void gerarTudo(File arquivoCSV, String sufixo) throws IOException {
        if (!arquivoCSV.exists()) {
            throw new IOException("Arquivo não encontrado: " + arquivoCSV.getAbsolutePath()
                    + "\nExecute primeiro a opção 10 no Main para gerar os dados do experimento.");
        }

        List<Registro> registros = lerCSV(arquivoCSV);
        if (registros.isEmpty()) {
            throw new IOException("O arquivo CSV está vazio.");
        }

        for (String algoritmo : new String[]{"Bellman-Ford", "Dijkstra"}) {
            String nomeArquivo = "boxplot_" + algoritmo.toLowerCase(Locale.US).replace("-", "_") + sufixo + ".png";
            gerarImagemAlgoritmo(registros, algoritmo, sufixo, new File(nomeArquivo));
            System.out.println("Gráfico salvo: " + nomeArquivo);
        }

        imprimirComparacaoMedias(registros, sufixo);
    }

    private static List<Registro> lerCSV(File arquivoCSV) throws IOException {
        List<Registro> lista = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(arquivoCSV))) {
            String linha = br.readLine(); // cabeçalho
            while ((linha = br.readLine()) != null) {
                linha = linha.trim();
                if (linha.isEmpty()) continue;
                String[] c = linha.split(",");
                if (c.length < 9) continue;
                lista.add(new Registro(
                        c[1].trim(),
                        c[2].trim(),
                        Integer.parseInt(c[3].trim()),
                        Integer.parseInt(c[4].trim()),
                        Double.parseDouble(c[5].trim()),
                        c[6].trim(),
                        Double.parseDouble(c[8].trim())
                ));
            }
        }
        return lista;
    }

    private static void gerarImagemAlgoritmo(List<Registro> todos, String algoritmo, String sufixo, File saida)
            throws IOException {
        List<Registro> filtrados = new ArrayList<>();
        Set<Integer> conjuntoV = new TreeSet<>();
        for (Registro r : todos) {
            if (r.algoritmo.equalsIgnoreCase(algoritmo)) {
                filtrados.add(r);
                conjuntoV.add(r.v);
            }
        }
        if (filtrados.isEmpty()) return;

        List<Integer> listaV = new ArrayList<>(conjuntoV);
        int numPaineis = listaV.size();

        int largura = Math.max(900, numPaineis * 640);
        int altura = 680;
        BufferedImage img = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Fundo branco
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, largura, altura);

        // Título principal indicando o modo (se houver sufixo)
        String tagModo = "";
        if ("_normalizado".equalsIgnoreCase(sufixo)) {
            tagModo = " [Normalizado]";
        } else if ("_bruto".equalsIgnoreCase(sufixo)) {
            tagModo = " [Bruto]";
        }

        g.setColor(COR_TEXTO);
        g.setFont(new Font("SansSerif", Font.BOLD, 22));
        String titulo = "Tempos de Execução - " + algoritmo + tagModo + " (LA vs MA)";
        FontMetrics fmTitulo = g.getFontMetrics();
        g.drawString(titulo, (largura - fmTitulo.stringWidth(titulo)) / 2, 38);

        // Legenda centralizada abaixo do título
        desenharLegenda(g, largura, 62);

        int topoArea = 95;
        int alturaPainel = altura - topoArea - 20;
        int larguraPainel = largura / numPaineis;

        for (int i = 0; i < numPaineis; i++) {
            int v = listaV.get(i);
            int xInicio = i * larguraPainel;
            desenharPainel(g, filtrados, v, xInicio, topoArea, larguraPainel, alturaPainel);
        }

        g.dispose();
        ImageIO.write(img, "png", saida);
    }

    private static void desenharLegenda(Graphics2D g, int larguraTotal, int y) {
        g.setFont(new Font("SansSerif", Font.PLAIN, 14));
        String txtLA = "LA (Lista de Adjacência)";
        String txtMA = "MA (Matriz de Adjacência)";
        FontMetrics fm = g.getFontMetrics();

        int larguraLegenda = 20 + fm.stringWidth(txtLA) + 35 + 20 + fm.stringWidth(txtMA);
        int x = (larguraTotal - larguraLegenda) / 2;

        g.setColor(COR_LA);
        g.fillRect(x, y - 12, 14, 14);
        g.setColor(Color.DARK_GRAY);
        g.drawRect(x, y - 12, 14, 14);
        g.setColor(COR_TEXTO);
        g.drawString(txtLA, x + 20, y);

        int x2 = x + 20 + fm.stringWidth(txtLA) + 35;
        g.setColor(COR_MA);
        g.fillRect(x2, y - 12, 14, 14);
        g.setColor(Color.DARK_GRAY);
        g.drawRect(x2, y - 12, 14, 14);
        g.setColor(COR_TEXTO);
        g.drawString(txtMA, x2 + 20, y);
    }

    private static void desenharPainel(Graphics2D g, List<Registro> dadosAlg, int v,
                                       int xPainel, int yPainel, int wPainel, int hPainel) {
        Map<String, List<Double>> dadosLA = new TreeMap<>();
        Map<String, List<Double>> dadosMA = new TreeMap<>();
        Map<String, Integer> mapaArestas = new TreeMap<>();

        double minVal = Double.POSITIVE_INFINITY;
        double maxVal = Double.NEGATIVE_INFINITY;

        for (Registro r : dadosAlg) {
            if (r.v != v) continue;
            String chaveD = String.format(Locale.US, "%.1f", r.densidade);
            mapaArestas.put(chaveD, r.e);

            if ("LA".equalsIgnoreCase(r.representacao)) {
                dadosLA.computeIfAbsent(chaveD, k -> new ArrayList<>()).add(r.tempoMs);
            } else if ("MA".equalsIgnoreCase(r.representacao)) {
                dadosMA.computeIfAbsent(chaveD, k -> new ArrayList<>()).add(r.tempoMs);
            }

            if (r.tempoMs < minVal) minVal = r.tempoMs;
            if (r.tempoMs > maxVal) maxVal = r.tempoMs;
        }

        List<String> densidades = new ArrayList<>(mapaArestas.keySet());
        if (densidades.isEmpty()) return;

        int mEsq = 82;
        int mDir = 25;
        int mTopo = 35;
        int mBase = 75;

        int plotX = xPainel + mEsq;
        int plotY = yPainel + mTopo;
        int plotW = wPainel - mEsq - mDir;
        int plotH = hPainel - mTopo - mBase;

        double yMin = Math.max(0.0, minVal - (maxVal - minVal) * 0.08);
        double yMax = maxVal + (maxVal - minVal) * 0.08;
        if (yMax <= yMin) {
            yMin = 0.0;
            yMax = (maxVal > 0 ? maxVal * 1.2 : 1.0);
        }

        g.setColor(COR_TEXTO);
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        String subTitulo = "|V| = " + v;
        FontMetrics fmSub = g.getFontMetrics();
        g.drawString(subTitulo, plotX + (plotW - fmSub.stringWidth(subTitulo)) / 2, plotY - 12);

        int numTicksY = 6;
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        FontMetrics fmTick = g.getFontMetrics();
        for (int t = 0; t <= numTicksY; t++) {
            double frac = (double) t / numTicksY;
            double valor = yMin + frac * (yMax - yMin);
            int yPos = plotY + plotH - (int) Math.round(frac * plotH);

            g.setColor(COR_GRADE);
            g.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                    10.0f, new float[]{4.0f, 4.0f}, 0.0f));
            g.drawLine(plotX, yPos, plotX + plotW, yPos);

            g.setColor(COR_TEXTO);
            String labelY = formatarNumeroEixo(valor);
            g.drawString(labelY, plotX - fmTick.stringWidth(labelY) - 8, yPos + 4);
        }

        g.setStroke(new BasicStroke(1.2f));
        g.setColor(Color.DARK_GRAY);
        g.drawRect(plotX, plotY, plotW, plotH);

        AffineTransform original = g.getTransform();
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        String labelEixoY = "Tempo de execução (ms)";
        FontMetrics fmY = g.getFontMetrics();
        g.rotate(-Math.PI / 2.0, xPainel + 22, plotY + plotH / 2.0);
        g.drawString(labelEixoY, xPainel + 22 - fmY.stringWidth(labelEixoY) / 2, plotY + plotH / 2);
        g.setTransform(original);

        String labelEixoX = "Densidade (D) e Número de Arestas (|E|)";
        FontMetrics fmX = g.getFontMetrics();
        g.drawString(labelEixoX, plotX + (plotW - fmX.stringWidth(labelEixoX)) / 2, plotY + plotH + 58);

        double larguraGrupo = (double) plotW / densidades.size();
        int larguraBox = Math.max(12, Math.min(28, (int) (larguraGrupo * 0.28)));
        int deslocamento = larguraBox / 2 + 4;

        for (int i = 0; i < densidades.size(); i++) {
            String d = densidades.get(i);
            int centroX = plotX + (int) Math.round((i + 0.5) * larguraGrupo);

            List<Double> valsLA = dadosLA.getOrDefault(d, Collections.emptyList());
            List<Double> valsMA = dadosMA.getOrDefault(d, Collections.emptyList());

            if (!valsLA.isEmpty()) {
                desenharCaixa(g, new EstatisticasBox(valsLA), centroX - deslocamento, larguraBox,
                        plotY, plotH, yMin, yMax, COR_LA);
            }
            if (!valsMA.isEmpty()) {
                desenharCaixa(g, new EstatisticasBox(valsMA), centroX + deslocamento, larguraBox,
                        plotY, plotH, yMin, yMax, COR_MA);
            }

            g.setColor(COR_TEXTO);
            g.setFont(new Font("SansSerif", Font.BOLD, 12));
            FontMetrics fmD = g.getFontMetrics();
            g.drawString("D=" + d, centroX - fmD.stringWidth("D=" + d) / 2, plotY + plotH + 18);

            g.setFont(new Font("SansSerif", Font.PLAIN, 11));
            FontMetrics fmE = g.getFontMetrics();
            String txtE = "|E|=" + mapaArestas.get(d);
            g.drawString(txtE, centroX - fmE.stringWidth(txtE) / 2, plotY + plotH + 34);
        }
    }

    private static void desenharCaixa(Graphics2D g, EstatisticasBox est, int centroX, int larguraBox,
                                      int plotY, int plotH, double yMin, double yMax, Color cor) {
        int yQ1 = mapearY(est.q1, yMin, yMax, plotY, plotH);
        int yMed = mapearY(est.mediana, yMin, yMax, plotY, plotH);
        int yQ3 = mapearY(est.q3, yMin, yMax, plotY, plotH);
        int yInf = mapearY(est.limiteInf, yMin, yMax, plotY, plotH);
        int ySup = mapearY(est.limiteSup, yMin, yMax, plotY, plotH);

        int xEsq = centroX - larguraBox / 2;
        int capMeio = Math.max(4, larguraBox / 3);

        g.setColor(Color.DARK_GRAY);
        g.setStroke(new BasicStroke(1.3f));
        g.drawLine(centroX, yQ3, centroX, ySup);
        g.drawLine(centroX, yQ1, centroX, yInf);
        g.drawLine(centroX - capMeio, ySup, centroX + capMeio, ySup);
        g.drawLine(centroX - capMeio, yInf, centroX + capMeio, yInf);

        int alturaCaixa = Math.max(2, yQ1 - yQ3);
        g.setColor(new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 210));
        g.fillRect(xEsq, yQ3, larguraBox, alturaCaixa);
        g.setColor(Color.DARK_GRAY);
        g.drawRect(xEsq, yQ3, larguraBox, alturaCaixa);

        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(2.2f));
        g.drawLine(xEsq, yMed, xEsq + larguraBox, yMed);

        g.setStroke(new BasicStroke(1.2f));
        for (double out : est.outliers) {
            int yOut = mapearY(out, yMin, yMax, plotY, plotH);
            g.setColor(Color.WHITE);
            g.fillOval(centroX - 3, yOut - 3, 6, 6);
            g.setColor(Color.DARK_GRAY);
            g.drawOval(centroX - 3, yOut - 3, 6, 6);
        }
    }

    private static int mapearY(double valor, double yMin, double yMax, int plotY, int plotH) {
        double frac = (valor - yMin) / (yMax - yMin);
        return plotY + plotH - (int) Math.round(frac * plotH);
    }

    private static String formatarNumeroEixo(double v) {
        if (v >= 100.0) return String.format(Locale.US, "%.0f", v);
        if (v >= 10.0) return String.format(Locale.US, "%.1f", v);
        if (v >= 1.0) return String.format(Locale.US, "%.2f", v);
        return String.format(Locale.US, "%.3f", v);
    }

    // =========================================================================
    // Comparação descritiva das médias (H0' e H0'') - sem testes estatísticos
    // =========================================================================

    private static final int[] TAMANHOS_V = {100, 200, 500};
    /** Médias com diferença relativa abaixo deste limite são consideradas semelhantes. */
    private static final double LIMITE_SEMELHANCA = 0.10;

    private static void imprimirComparacaoMedias(List<Registro> registros, String sufixo) throws IOException {
        String arqComparacao = "comparacao_medias" + sufixo + ".csv";
        List<String> linhasCSV = new ArrayList<>();
        linhasCSV.add("fator,algoritmo,estrato,V,grupo1,grupo2,n1,n2,media1_ms,dp1_ms,media2_ms,dp2_ms,razao_g1_g2,diferenca_relativa,conclusao");

        System.out.printf(Locale.US, "%nCritério: médias semelhantes se a diferença relativa for menor que %.0f%%.%n",
                LIMITE_SEMELHANCA * 100);

        System.out.println("\n=== FATOR A (H0'): LA vs MA, por |V| ===");
        for (String alg : new String[]{"Bellman-Ford", "Dijkstra"}) {
            for (String cat : new String[]{"Esparso", "Denso"}) {
                for (int v : TAMANHOS_V) {
                    List<Double> la = filtrarTempos(registros, alg, "LA", cat, v, -1);
                    List<Double> ma = filtrarTempos(registros, alg, "MA", cat, v, -1);
                    imprimirComparacao(linhasCSV, "A", alg, cat, v, "LA", la, "MA", ma);
                }
            }
        }

        System.out.println("\n=== FATOR B (H0''): Esparso vs Denso, por |V| ===");
        for (String alg : new String[]{"Bellman-Ford", "Dijkstra"}) {
            for (String rep : new String[]{"LA", "MA"}) {
                for (int v : TAMANHOS_V) {
                    List<Double> esp = filtrarTempos(registros, alg, rep, "Esparso", v, -1);
                    List<Double> den = filtrarTempos(registros, alg, rep, "Denso", v, -1);
                    imprimirComparacao(linhasCSV, "B", alg, rep, v, "Esparso", esp, "Denso", den);
                }
            }
        }

        System.out.println("\n=== LA vs MA por configuração (|V|, |E|) ===");
        TreeSet<String> configs = new TreeSet<>();
        for (Registro r : registros) configs.add(String.format("%06d-%09d", r.v, r.e));
        for (String alg : new String[]{"Bellman-Ford", "Dijkstra"}) {
            for (String cfg : configs) {
                int v = Integer.parseInt(cfg.substring(0, 6));
                int e = Integer.parseInt(cfg.substring(7));
                List<Double> la = filtrarTempos(registros, alg, "LA", null, v, e);
                List<Double> ma = filtrarTempos(registros, alg, "MA", null, v, e);
                double d = (double) e / ((double) v * (v - 1));
                imprimirComparacao(linhasCSV, "Config", alg, String.format(Locale.US, "E=%d(D=%.1f)", e, d),
                        v, "LA", la, "MA", ma);
            }
        }

        try (java.io.PrintWriter pw = new java.io.PrintWriter(new java.io.FileWriter(arqComparacao))) {
            for (String l : linhasCSV) pw.println(l);
        }
        System.out.println("\nComparação das médias salva em: " + arqComparacao);
    }

    private static List<Double> filtrarTempos(List<Registro> regs, String alg, String rep, String cat,
                                              int v, int e) {
        List<Double> res = new ArrayList<>();
        for (Registro r : regs) {
            if (r.algoritmo.equalsIgnoreCase(alg)
                    && r.representacao.equalsIgnoreCase(rep)
                    && (cat == null || r.categoria.equalsIgnoreCase(cat))
                    && (v < 0 || r.v == v)
                    && (e < 0 || r.e == e)) {
                res.add(r.tempoMs);
            }
        }
        return res;
    }

    private static void imprimirComparacao(List<String> csv, String fator, String alg, String estrato, int v,
                                           String nome1, List<Double> a, String nome2, List<Double> b) {
        String titulo = alg + " | " + estrato + " | V=" + v;
        if (a.size() < 2 || b.size() < 2) {
            System.out.printf("  %-34s -> dados insuficientes.%n", titulo);
            return;
        }
        double m1 = media(a), m2 = media(b);
        double dp1 = Math.sqrt(varianciaAmostral(a, m1));
        double dp2 = Math.sqrt(varianciaAmostral(b, m2));
        double razao = m1 / m2;
        double difRel = Math.abs(m1 - m2) / Math.max(m1, m2);
        String conclusao = (difRel < LIMITE_SEMELHANCA) ? "Semelhantes"
                : (m1 < m2 ? nome1 + " mais rapida" : nome2 + " mais rapida");

        System.out.printf(Locale.US,
                "  %-34s | %s=%9.3f (dp %7.3f) | %s=%9.3f (dp %7.3f) | razão=%5.2f | dif=%5.1f%% -> %s%n",
                titulo, nome1, m1, dp1, nome2, m2, dp2, razao, difRel * 100, conclusao);
        csv.add(String.format(Locale.US, "%s,%s,%s,%d,%s,%s,%d,%d,%.6f,%.6f,%.6f,%.6f,%.4f,%.4f,%s",
                fator, alg, estrato, v, nome1, nome2, a.size(), b.size(), m1, dp1, m2, dp2,
                razao, difRel, conclusao));
    }

    private static double media(List<Double> vals) {
        double s = 0.0;
        for (double v : vals) s += v;
        return s / vals.size();
    }

    private static double varianciaAmostral(List<Double> vals, double med) {
        double sq = 0.0;
        for (double v : vals) {
            double d = v - med;
            sq += d * d;
        }
        return sq / (vals.size() - 1);
    }
}