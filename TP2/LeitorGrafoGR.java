import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;

public class LeitorGrafoGR {

    public static class MetadadosGR {
        public final int numVertices;
        public final int numArestas;

        public MetadadosGR(int numVertices, int numArestas) {
            this.numVertices = numVertices;
            this.numArestas = numArestas;
        }
    }

    public static MetadadosGR lerMetadados(File arquivo) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(arquivo))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                linha = linha.trim();
                if (linha.startsWith("p")) {
                    String[] p = linha.split("\\s+");
                    if (p.length >= 4) {
                        return new MetadadosGR(Integer.parseInt(p[2]), Integer.parseInt(p[3]));
                    }
                }
            }
        }
        throw new IOException("Cabeçalho 'p sp V E' não encontrado no arquivo: " + arquivo.getName());
    }

    // Versão com 2 parâmetros (mantém compatibilidade com o restante do projeto)
    public static IGrafo carregar(File arquivo, boolean usarMatrizAdjacencia) throws IOException {
        return carregar(arquivo, usarMatrizAdjacencia, true);
    }

    // Nova versão com 3 parâmetros (escolhe se normaliza ou não)
    public static IGrafo carregar(File arquivo, boolean usarMatrizAdjacencia, boolean normalizar) throws IOException {
        IGrafo grafo = null;
        double[][] menorPeso = null;
        int numVertices = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(arquivo))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                linha = linha.trim();
                if (linha.isEmpty() || linha.startsWith("c")) {
                    continue;
                }
                String[] partes = linha.split("\\s+");
                if (partes[0].equals("p") && partes.length >= 4) {
                    numVertices = Integer.parseInt(partes[2]);
                    grafo = usarMatrizAdjacencia
                            ? new GrafoMatrizAdjacencia(numVertices, TipoGrafo.DIRECIONADO)
                            : new GrafoListaAdjacencia(numVertices, TipoGrafo.DIRECIONADO);

                    if (normalizar) {
                        menorPeso = new double[numVertices][numVertices];
                        for (double[] row : menorPeso) {
                            Arrays.fill(row, Double.POSITIVE_INFINITY);
                        }
                    }
                } else if (partes[0].equals("a") && partes.length >= 4 && grafo != null) {
                    // Converte de 1-indexado (GTgraph) para 0-indexado (Java)
                    int u = Integer.parseInt(partes[1]) - 1;
                    int v = Integer.parseInt(partes[2]) - 1;
                    double w = Double.parseDouble(partes[3]);

                    if (normalizar) {
                        if (w < menorPeso[u][v]) {
                            menorPeso[u][v] = w;
                        }
                    } else {
                        grafo.adicionarAresta(u, v, w);
                    }
                }
            }
        }

        if (grafo == null) {
            throw new IOException("Arquivo .gr inválido ou vazio: " + arquivo.getName());
        }

        if (normalizar) {
            for (int u = 0; u < numVertices; u++) {
                for (int v = 0; v < numVertices; v++) {
                    if (!Double.isInfinite(menorPeso[u][v])) {
                        grafo.adicionarAresta(u, v, menorPeso[u][v]);
                    }
                }
            }
        }

        return grafo;
    }
}