import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;

public class Prim {

    public static class Resultado {
        public final List<Aresta> arestasAGM;
        public final double pesoTotal;

        public Resultado(List<Aresta> arestasAGM, double pesoTotal) {
            this.arestasAGM = arestasAGM;
            this.pesoTotal = pesoTotal;
        }

        public void imprimir() {
            System.out.println("--- Resultado da Árvore Geradora Mínima (Prim) ---");
            for (Aresta a : arestasAGM) {
                System.out.printf("  (%d -- %d) peso = %.2f%n", a.getU().getId(), a.getV().getId(), a.getPeso());
            }
            System.out.printf("Peso total da AGM: %.2f%n", pesoTotal);
        }
    }

    private static class NoChave implements Comparable<NoChave> {
        final int vertice;
        final double chave;

        NoChave(int vertice, double chave) {
            this.vertice = vertice;
            this.chave = chave;
        }

        @Override
        public int compareTo(NoChave o) {
            return Double.compare(this.chave, o.chave);
        }
    }

    public static Resultado executar(IGrafo grafo, int raiz) {
        if (grafo.tipo() != TipoGrafo.NAO_DIRECIONADO) {
            throw new IllegalArgumentException("Prim requer um grafo não-dirigido e ponderado.");
        }
        int n = grafo.numVertices();
        double[] chave = new double[n];
        int[] pai = new int[n];
        boolean[] naAGM = new boolean[n];

        Arrays.fill(chave, Double.POSITIVE_INFINITY);
        Arrays.fill(pai, -1);

        chave[raiz] = 0.0;
        PriorityQueue<NoChave> pq = new PriorityQueue<>();
        pq.offer(new NoChave(raiz, 0.0));

        while (!pq.isEmpty()) {
            NoChave atual = pq.poll();
            int u = atual.vertice;
            if (naAGM[u]) continue;
            naAGM[u] = true;

            for (Aresta a : grafo.adjacentes(u)) {
                int v = a.getV().getId();
                double peso = a.getPeso();
                if (!naAGM[v] && peso < chave[v]) {
                    chave[v] = peso;
                    pai[v] = u;
                    pq.offer(new NoChave(v, chave[v]));
                }
            }
        }

        List<Aresta> agm = new ArrayList<>();
        double pesoTotal = 0.0;
        for (int v = 0; v < n; v++) {
            if (pai[v] != -1) {
                agm.add(new Aresta(grafo.vertices().get(pai[v]), grafo.vertices().get(v), chave[v]));
                pesoTotal += chave[v];
            }
        }
        return new Resultado(agm, pesoTotal);
    }
}