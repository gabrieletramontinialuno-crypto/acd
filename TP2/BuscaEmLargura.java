import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class BuscaEmLargura {

    public static class Resultado {
        public final int origem;
        public final int[] distancia;
        public final int[] predecessor;
        public final List<Integer> ordemVisita;

        public Resultado(int origem, int[] distancia, int[] predecessor, List<Integer> ordemVisita) {
            this.origem = origem;
            this.distancia = distancia;
            this.predecessor = predecessor;
            this.ordemVisita = ordemVisita;
        }

        public void imprimir() {
            System.out.println("--- Resultado da Busca em Largura (BFS) a partir do vértice " + origem + " ---");
            System.out.println("Ordem de visita: " + ordemVisita);
            System.out.printf("%-10s %-12s %-12s%n", "Vértice", "Distância", "Predecessor");
            for (int v = 0; v < distancia.length; v++) {
                String d = (distancia[v] == Integer.MAX_VALUE) ? "INF" : String.valueOf(distancia[v]);
                String p = (predecessor[v] == -1) ? "NIL" : String.valueOf(predecessor[v]);
                System.out.printf("%-10d %-12s %-12s%n", v, d, p);
            }
        }
    }

    public static Resultado executar(IGrafo grafo, int origem) {
        int n = grafo.numVertices();
        int[] cor = new int[n]; // 0 = BRANCO, 1 = CINZA, 2 = PRETO
        int[] dist = new int[n];
        int[] pred = new int[n];
        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(pred, -1);

        List<Integer> ordem = new ArrayList<>();
        Queue<Integer> fila = new LinkedList<>();

        cor[origem] = 1;
        dist[origem] = 0;
        fila.offer(origem);

        while (!fila.isEmpty()) {
            int u = fila.poll();
            ordem.add(u);
            for (Aresta a : grafo.adjacentes(u)) {
                int v = a.getV().getId();
                if (cor[v] == 0) {
                    cor[v] = 1;
                    dist[v] = dist[u] + 1;
                    pred[v] = u;
                    fila.offer(v);
                }
            }
            cor[u] = 2;
        }
        return new Resultado(origem, dist, pred, ordem);
    }
}