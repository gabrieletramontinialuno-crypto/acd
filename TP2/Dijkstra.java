import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;

public class Dijkstra {

    public static class Resultado {
        public final int origem;
        public final double[] distancias;
        public final int[] predecessores;

        public Resultado(int origem, double[] distancias, int[] predecessores) {
            this.origem = origem;
            this.distancias = distancias;
            this.predecessores = predecessores;
        }

        public void imprimir() {
            System.out.println("--- Resultado de Dijkstra (origem = " + origem + ") ---");
            System.out.printf("%-10s %-14s %-12s%n", "Vértice", "Distância", "Predecessor");
            for (int v = 0; v < distancias.length; v++) {
                String d = Double.isInfinite(distancias[v]) ? "INF" : String.format("%.2f", distancias[v]);
                String p = (predecessores[v] == -1) ? "NIL" : String.valueOf(predecessores[v]);
                System.out.printf("%-10d %-14s %-12s%n", v, d, p);
            }
        }
    }

    private static class NoDistancia implements Comparable<NoDistancia> {
        final int vertice;
        final double distancia;

        NoDistancia(int vertice, double distancia) {
            this.vertice = vertice;
            this.distancia = distancia;
        }

        @Override
        public int compareTo(NoDistancia o) {
            return Double.compare(this.distancia, o.distancia);
        }
    }

    public static Resultado executar(IGrafo grafo, int origem) {
        if (grafo.tipo() != TipoGrafo.DIRECIONADO) {
            throw new IllegalArgumentException("Dijkstra requer um dígrafo ponderado com pesos não-negativos.");
        }
        int n = grafo.numVertices();
        double[] dist = new double[n];
        int[] pred = new int[n];
        boolean[] visitado = new boolean[n];
        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Arrays.fill(pred, -1);

        dist[origem] = 0.0;
        PriorityQueue<NoDistancia> pq = new PriorityQueue<>();
        pq.offer(new NoDistancia(origem, 0.0));

        while (!pq.isEmpty()) {
            NoDistancia atual = pq.poll();
            int u = atual.vertice;
            if (visitado[u]) continue;
            visitado[u] = true;

            // LA: O(grau(u)); MA: percorre a linha u inteira, Θ(V).
            List<Aresta> adj = grafo.adjacentes(u);
            int tam = adj.size();
            for (int i = 0; i < tam; i++) {
                Aresta a = adj.get(i);
                int v = a.getV().getId();
                if (!visitado[v]) {
                    double novaDist = dist[u] + a.getPeso();
                    if (novaDist < dist[v]) {
                        dist[v] = novaDist;
                        pred[v] = u;
                        pq.offer(new NoDistancia(v, novaDist));
                    }
                }
            }
        }
        return new Resultado(origem, dist, pred);
    }
}
