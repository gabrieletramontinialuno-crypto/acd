import java.util.Arrays;
import java.util.List;

public class BellmanFord {

    public static class Resultado {
        public final int origem;
        public final double[] distancias;
        public final int[] predecessores;
        public final boolean temCicloNegativo;

        public Resultado(int origem, double[] distancias, int[] predecessores, boolean temCicloNegativo) {
            this.origem = origem;
            this.distancias = distancias;
            this.predecessores = predecessores;
            this.temCicloNegativo = temCicloNegativo;
        }

        public void imprimir() {
            System.out.println("--- Resultado de Bellman-Ford (origem = " + origem + ") ---");
            if (temCicloNegativo) {
                System.out.println("ATENÇÃO: Ciclo de peso negativo alcançável detectado!");
                return;
            }
            System.out.printf("%-10s %-14s %-12s%n", "Vértice", "Distância", "Predecessor");
            for (int v = 0; v < distancias.length; v++) {
                String d = Double.isInfinite(distancias[v]) ? "INF" : String.format("%.2f", distancias[v]);
                String p = (predecessores[v] == -1) ? "NIL" : String.valueOf(predecessores[v]);
                System.out.printf("%-10d %-14s %-12s%n", v, d, p);
            }
        }
    }

    public static Resultado executar(IGrafo grafo, int origem) {
        if (grafo.tipo() != TipoGrafo.DIRECIONADO) {
            throw new IllegalArgumentException("Bellman-Ford requer um dígrafo ponderado.");
        }
        int n = grafo.numVertices();
        double[] dist = new double[n];
        int[] pred = new int[n];
        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Arrays.fill(pred, -1);
        dist[origem] = 0.0;

        // |V| - 1 rodadas relaxando as arestas que saem de cada vértice.
        // LA: adjacentes(u) custa O(grau(u)) -> O(V * E).
        // MA: adjacentes(u) percorre a linha u inteira, Θ(V) -> O(V^3).
        for (int i = 0; i < n - 1; i++) {
            for (int u = 0; u < n; u++) {
                double du = dist[u];
                List<Aresta> adj = grafo.adjacentes(u);
                int tam = adj.size();
                for (int j = 0; j < tam; j++) {
                    Aresta a = adj.get(j);
                    int v = a.getV().getId();
                    double novaDist = du + a.getPeso();
                    if (du != Double.POSITIVE_INFINITY && novaDist < dist[v]) {
                        dist[v] = novaDist;
                        pred[v] = u;
                    }
                }
            }
        }

        // Verificação de ciclo de peso negativo
        for (int u = 0; u < n; u++) {
            double du = dist[u];
            if (du == Double.POSITIVE_INFINITY) continue;
            for (Aresta a : grafo.adjacentes(u)) {
                if (du + a.getPeso() < dist[a.getV().getId()]) {
                    return new Resultado(origem, dist, pred, true);
                }
            }
        }
        return new Resultado(origem, dist, pred, false);
    }
}
