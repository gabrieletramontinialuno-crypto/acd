import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.imageio.ImageIO;

/* Desenho dos gráficos (PNG) com Java2D.
    O eixo dos tempos é sempre logarítmico (base 10, em milissegundos) pois os algoritmos diferem por várias ordens de grandeza 
*/

public final class Graficos {

    private static final int LARGURA = 1000;
    private static final int ALTURA = 620;
    private static final double TEMPO_MINIMO_MS = 1e-6; // 1 ns: evita log(0)

    private static final Color[] CORES = {
        new Color(0xE6, 0x19, 0x4B), new Color(0xF5, 0x82, 0x31), new Color(0xB8, 0x9B, 0x00),
        new Color(0x3C, 0xB4, 0x4B), new Color(0x00, 0x82, 0x80), new Color(0x42, 0x63, 0xD8),
        new Color(0x91, 0x1E, 0xB4), new Color(0xF0, 0x32, 0xE6), new Color(0x80, 0x80, 0x80),
        new Color(0x80, 0x00, 0x00)
    };

    private Graficos() { }

    // Cor fixa por algoritmo, para o mesmo algoritmo ter a mesma cor em todos os gráficos.
    static Color cor(String algoritmo) {
        for (int i = 0; i < Experimento.ALGORITMOS.length; i++) {
            if (Experimento.ALGORITMOS[i].equals(algoritmo)) return CORES[i % CORES.length];
        }
        return Color.BLACK;
    }

    private static Color transparente(Color c, int alfa) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alfa);
    }

    private static double pos(double v) {
        return Math.max(v, TEMPO_MINIMO_MS);
    }

    // ------------------------------------------------------------------
    // Infraestrutura comum: moldura, grade logarítmica e títulos
    // ------------------------------------------------------------------

    // Área de plotagem com eixo Y logarítmico (limites em décadas).
    private static final class Plano {
        final Graphics2D g;
        final int x0, y0, larg, alt;
        final double yLo, yHi;   // log10 dos limites inferior e superior
        double xLo, xHi;         // log10 dos limites do eixo X (só nos gráficos de dispersão)

        Plano(Graphics2D g, int x0, int y0, int larg, int alt, double yLo, double yHi) {
            this.g = g; this.x0 = x0; this.y0 = y0; this.larg = larg; this.alt = alt;
            this.yLo = yLo; this.yHi = yHi;
        }

        int py(double ms) {
            double t = (Math.log10(pos(ms)) - yLo) / (yHi - yLo);
            t = Math.max(0, Math.min(1, t));
            return (int) Math.round(y0 + alt - t * alt);
        }

        int pxLog(double x) {
            double t = (Math.log10(x) - xLo) / (xHi - xLo);
            return (int) Math.round(x0 + t * larg);
        }
    }

    private static String plano(double v) {
        return BigDecimal.valueOf(v).stripTrailingZeros().toPlainString();
    }

    private static void centralizar(Graphics2D g, String s, int cx, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(s, cx - fm.stringWidth(s) / 2, y);
    }

    private static Plano iniciar(BufferedImage img, String titulo, String subtitulo, String rotuloX,
                                 double min, double max, int margemDireita) {
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, LARGURA, ALTURA);

        int x0 = 95;
        int y0 = 70;
        int larg = LARGURA - x0 - margemDireita;
        int alt = ALTURA - y0 - 75;
        double lo = Math.floor(Math.log10(pos(min * 0.9)));
        double hi = Math.ceil(Math.log10(pos(max * 1.1)));
        if (hi <= lo) hi = lo + 1;
        Plano p = new Plano(g, x0, y0, larg, alt, lo, hi);

        g.setColor(Color.BLACK);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        centralizar(g, titulo, x0 + larg / 2, 28);
        if (subtitulo != null) {
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
            g.setColor(new Color(80, 80, 80));
            centralizar(g, subtitulo, x0 + larg / 2, 50);
        }

        // Grade horizontal: linhas fortes nas décadas e fracas em 2..9 x 10^d
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        for (int d = (int) lo; d <= (int) hi; d++) {
            double valor = Math.pow(10, d);
            int y = p.py(valor);
            g.setColor(new Color(190, 190, 190));
            g.drawLine(x0, y, x0 + larg, y);
            g.setColor(Color.BLACK);
            String rotulo = plano(valor);
            g.drawString(rotulo, x0 - 10 - g.getFontMetrics().stringWidth(rotulo), y + 4);
            if (d < (int) hi) {
                g.setColor(new Color(235, 235, 235));
                for (int m = 2; m <= 9; m++) {
                    int ym = p.py(m * valor);
                    g.drawLine(x0, ym, x0 + larg, ym);
                }
            }
        }
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(1.2f));
        g.drawRect(x0, y0, larg, alt);

        // Rótulo do eixo Y (rotacionado)
        Graphics2D gr = (Graphics2D) g.create();
        gr.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        gr.rotate(-Math.PI / 2, 22, y0 + alt / 2);
        centralizar(gr, "Tempo de execução (ms, escala logarítmica)", 22, y0 + alt / 2);
        gr.dispose();

        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        centralizar(g, rotuloX, x0 + larg / 2, ALTURA - 12);
        return p;
    }

    private static void salvar(BufferedImage img, Graphics2D g, File arquivo) throws IOException {
        g.dispose();
        File pasta = arquivo.getParentFile();
        if (pasta != null) pasta.mkdirs();
        ImageIO.write(img, "png", arquivo);
    }

    private static void rotulosCategorias(Plano p, List<String> algoritmos) {
        Graphics2D g = p.g;
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        g.setColor(Color.BLACK);
        double celula = (double) p.larg / algoritmos.size();
        for (int i = 0; i < algoritmos.size(); i++) {
            centralizar(g, algoritmos.get(i), (int) Math.round(p.x0 + (i + 0.5) * celula), p.y0 + p.alt + 20);
        }
    }

    // ------------------------------------------------------------------
    // Gráfico de barras: média ± desvio-padrão
    // ------------------------------------------------------------------

    public static void barras(File arquivo, String titulo, List<String> algoritmos,
                              Map<String, AnaliseResultados.Estatistica> est) throws IOException {
        double min = Double.MAX_VALUE;
        double max = 0;
        for (String a : algoritmos) {
            AnaliseResultados.Estatistica e = est.get(a);
            min = Math.min(min, e.media);
            max = Math.max(max, e.media + e.desvio);
        }
        BufferedImage img = new BufferedImage(LARGURA, ALTURA, BufferedImage.TYPE_INT_RGB);
        Plano p = iniciar(img, titulo, "Barras: média; linhas de erro: ± 1 desvio-padrão (amostral)",
                "Algoritmo", min, max, 30);
        Graphics2D g = p.g;
        double celula = (double) p.larg / algoritmos.size();
        int base = p.y0 + p.alt;
        double limiteInf = Math.pow(10, p.yLo);
        double limiteSup = Math.pow(10, p.yHi);
        for (int i = 0; i < algoritmos.size(); i++) {
            AnaliseResultados.Estatistica e = est.get(algoritmos.get(i));
            int cx = (int) Math.round(p.x0 + (i + 0.5) * celula);
            int largBarra = (int) Math.min(64, celula * 0.6);
            int topo = p.py(e.media);
            g.setColor(cor(algoritmos.get(i)));
            g.fillRect(cx - largBarra / 2, topo, largBarra, base - topo);
            g.setColor(Color.BLACK);
            g.setStroke(new BasicStroke(1.5f));
            int yAcima = p.py(Math.min(e.media + e.desvio, limiteSup));
            int yAbaixo = p.py(Math.max(e.media - e.desvio, limiteInf));
            g.drawLine(cx, yAcima, cx, yAbaixo);
            g.drawLine(cx - 6, yAcima, cx + 6, yAcima);
            g.drawLine(cx - 6, yAbaixo, cx + 6, yAbaixo);
        }
        rotulosCategorias(p, algoritmos);
        salvar(img, g, arquivo);
    }

    // ------------------------------------------------------------------
    // Boxplot (diagrama de caixa), cercas de Tukey (1,5 x IQR)
    // ------------------------------------------------------------------

    public static void boxplot(File arquivo, String titulo, List<String> algoritmos,
                               Map<String, AnaliseResultados.Estatistica> est) throws IOException {
        double min = Double.MAX_VALUE;
        double max = 0;
        for (String a : algoritmos) {
            AnaliseResultados.Estatistica e = est.get(a);
            min = Math.min(min, e.min);
            max = Math.max(max, e.max);
        }
        BufferedImage img = new BufferedImage(LARGURA, ALTURA, BufferedImage.TYPE_INT_RGB);
        Plano p = iniciar(img, titulo,
                "Caixa: Q1–Q3; linha: mediana; losango: média; bigodes: até 1,5·IQR; círculos: valores atípicos",
                "Algoritmo", min, max, 30);
        Graphics2D g = p.g;
        double celula = (double) p.larg / algoritmos.size();
        for (int i = 0; i < algoritmos.size(); i++) {
            String alg = algoritmos.get(i);
            AnaliseResultados.Estatistica e = est.get(alg);
            Color c = cor(alg);
            int cx = (int) Math.round(p.x0 + (i + 0.5) * celula);
            int meia = (int) Math.min(30, celula * 0.3);

            double iqr = e.q3 - e.q1;
            double cercaInf = e.q1 - 1.5 * iqr;
            double cercaSup = e.q3 + 1.5 * iqr;
            double bigodeInf = e.q1;
            double bigodeSup = e.q3;
            for (double v : e.valores) { // maior/menor valor dentro das cercas
                if (v >= cercaInf && v < bigodeInf) bigodeInf = v;
                if (v <= cercaSup && v > bigodeSup) bigodeSup = v;
            }

            g.setStroke(new BasicStroke(1.5f));
            g.setColor(c.darker());
            g.drawLine(cx, p.py(bigodeSup), cx, p.py(e.q3));
            g.drawLine(cx, p.py(e.q1), cx, p.py(bigodeInf));
            g.drawLine(cx - meia / 2, p.py(bigodeSup), cx + meia / 2, p.py(bigodeSup));
            g.drawLine(cx - meia / 2, p.py(bigodeInf), cx + meia / 2, p.py(bigodeInf));

            int yQ3 = p.py(e.q3);
            int yQ1 = p.py(e.q1);
            int alturaCaixa = Math.max(2, yQ1 - yQ3); // caixa mínima visível quando Q1 ≈ Q3
            g.setColor(transparente(c, 120));
            g.fillRect(cx - meia, yQ3, 2 * meia, alturaCaixa);
            g.setColor(c.darker());
            g.drawRect(cx - meia, yQ3, 2 * meia, alturaCaixa);
            g.setStroke(new BasicStroke(3f));
            int yMed = p.py(e.mediana);
            g.drawLine(cx - meia, yMed, cx + meia, yMed);

            g.setStroke(new BasicStroke(1.2f));
            for (double v : e.valores) {
                if (v < cercaInf || v > cercaSup) {
                    int y = p.py(v);
                    g.draw(new Ellipse2D.Double(cx - 3, y - 3, 6, 6));
                }
            }
            int ym = p.py(e.media);
            Polygon losango = new Polygon(new int[] {cx, cx + 5, cx, cx - 5},
                    new int[] {ym - 5, ym, ym + 5, ym}, 4);
            g.setColor(Color.BLACK);
            g.fillPolygon(losango);
        }
        rotulosCategorias(p, algoritmos);
        salvar(img, g, arquivo);
    }

    // ------------------------------------------------------------------
    // Dispersão: tempo médio x tamanho (um ponto por tamanho), um caso por gráfico
    // ------------------------------------------------------------------

    public static void dispersao(File arquivo, String titulo, List<String> algoritmos, List<Integer> tamanhos,
                                 Map<String, Map<Integer, AnaliseResultados.Estatistica>> dados) throws IOException {
        double min = Double.MAX_VALUE;
        double max = 0;
        for (String a : algoritmos) {
            for (AnaliseResultados.Estatistica e : dados.get(a).values()) {
                min = Math.min(min, e.media);
                max = Math.max(max, e.media);
            }
        }
        BufferedImage img = new BufferedImage(LARGURA, ALTURA, BufferedImage.TYPE_INT_RGB);
        Plano p = iniciar(img, titulo,
                "Cada ponto é a média das repetições; linhas ligam os tamanhos de cada algoritmo",
                "Tamanho do vetor (n, escala logarítmica)", min, max, 150);
        Graphics2D g = p.g;
        p.xLo = Math.log10(tamanhos.get(0)) - 0.3;
        p.xHi = Math.log10(tamanhos.get(tamanhos.size() - 1)) + 0.3;

        // Grade vertical e rótulos nos tamanhos testados
        NumberFormat nf = NumberFormat.getIntegerInstance(new Locale("pt", "BR"));
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        for (int n : tamanhos) {
            int x = p.pxLog(n);
            g.setColor(new Color(215, 215, 215));
            g.drawLine(x, p.y0, x, p.y0 + p.alt);
            g.setColor(Color.BLACK);
            centralizar(g, nf.format(n), x, p.y0 + p.alt + 20);
        }

        for (String alg : algoritmos) {
            Color c = cor(alg);
            int xAnt = -1;
            int yAnt = -1;
            for (int n : tamanhos) {
                AnaliseResultados.Estatistica e = dados.get(alg).get(n);
                if (e == null) continue;
                int x = p.pxLog(n);
                int y = p.py(e.media);
                if (xAnt >= 0) {
                    g.setColor(transparente(c, 200));
                    g.setStroke(new BasicStroke(1.5f));
                    g.drawLine(xAnt, yAnt, x, y);
                }
                xAnt = x;
                yAnt = y;
            }
            // pontos por cima das linhas
            for (int n : tamanhos) {
                AnaliseResultados.Estatistica e = dados.get(alg).get(n);
                if (e == null) continue;
                g.setColor(c);
                g.fill(new Ellipse2D.Double(p.pxLog(n) - 4, p.py(e.media) - 4, 8, 8));
            }
        }

        // Legenda
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        int xl = p.x0 + p.larg + 20;
        int yl = p.y0 + 15;
        for (String alg : algoritmos) {
            g.setColor(cor(alg));
            g.fill(new Ellipse2D.Double(xl, yl - 8, 10, 10));
            g.setColor(Color.BLACK);
            g.drawString(alg, xl + 18, yl + 1);
            yl += 22;
        }
        salvar(img, g, arquivo);
    }
}