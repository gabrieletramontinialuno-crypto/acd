import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BuscaEmProfundidade {

    public static class Resultado {
        public final int[] descoberta;
        public final int[] finalizacao;
        public final int[] predecessor;
        public final List<Integer> ordemDescoberta;

        public Resultado(int[] descoberta, int[] finalizacao, int[] predecessor, List<Integer> ordemDescoberta) {
            this.descoberta = descoberta;
            this.finalizacao = finalizacao;
            this.predecessor = predecessor;
            this.ordemDescoberta = ordemDescoberta;
        }

        public void imprimir() {
            System.out.println("--- Resultado da Busca em Profundidade (DFS) ---");
            System.out.println("Ordem de descoberta: " + ordemDescoberta);
            System.out.printf("%-10s %-12s %-12s %-12s%n", "Vértice", "d[v]", "f[v]", "Predecessor");
            for (int v = 0; v < descoberta.length; v++) {
                String p = (predecessor[v] == -1) ? "NIL" : String.valueOf(predecessor[v]);
                System.out.printf("%-10d %-12d %-12d %-12s%n", v, descoberta[v], finalizacao[v], p);
            }
        }
    }

    private int tempo;

    public Resultado executar(IGrafo grafo) {
        int n = grafo.numVertices();
        int[] cor = new int[n]; // 0 = BRANCO, 1 = CINZA, 2 = PRETO
        int[] d = new int[n];
        int[] f = new int[n];
        int[] pred = new int[n];
        Arrays.fill(pred, -1);
        List<Integer> ordem = new ArrayList<>();
        tempo = 0;

        for (int u = 0; u < n; u++) {
            if (cor[u] == 0) {
                dfsVisit(grafo, u, cor, d, f, pred, ordem);
            }
        }
        return new Resultado(d, f, pred, ordem);
    }

    private void dfsVisit(IGrafo grafo, int u, int[] cor, int[] d, int[] f, int[] pred, List<Integer> ordem) {
        tempo++;
        d[u] = tempo;
        cor[u] = 1;
        ordem.add(u);

        for (Aresta a : grafo.adjacentes(u)) {
            int v = a.getV().getId();
            if (cor[v] == 0) {
                pred[v] = u;
                dfsVisit(grafo, v, cor, d, f, pred, ordem);
            }
        }
        cor[u] = 2;
        tempo++;
        f[u] = tempo;
    }
}