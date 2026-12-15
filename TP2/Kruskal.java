import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Kruskal {

    public static class Resultado {
        public final List<Aresta> arestasAGM;
        public final double pesoTotal;

        public Resultado(List<Aresta> arestasAGM, double pesoTotal) {
            this.arestasAGM = arestasAGM;
            this.pesoTotal = pesoTotal;
        }

        public void imprimir() {
            System.out.println("--- Resultado da Árvore Geradora Mínima (Kruskal) ---");
            for (Aresta a : arestasAGM) {
                System.out.printf("  (%d -- %d) peso = %.2f%n", a.getU().getId(), a.getV().getId(), a.getPeso());
            }
            System.out.printf("Peso total da AGM: %.2f%n", pesoTotal);
        }
    }

    private static class UnionFind {
        private final int[] pai;
        private final int[] rank;

        UnionFind(int n) {
            pai = new int[n];
            rank = new int[n];
            for (int i = 0; i < n; i++) pai[i] = i;
        }

        int find(int x) {
            if (pai[x] != x) {
                pai[x] = find(pai[x]);
            }
            return pai[x];
        }

        boolean union(int x, int y) {
            int rx = find(x);
            int ry = find(y);
            if (rx == ry) return false;
            if (rank[rx] < rank[ry]) {
                pai[rx] = ry;
            } else if (rank[rx] > rank[ry]) {
                pai[ry] = rx;
            } else {
                pai[ry] = rx;
                rank[rx]++;
            }
            return true;
        }
    }

    public static Resultado executar(IGrafo grafo) {
        if (grafo.tipo() != TipoGrafo.NAO_DIRECIONADO) {
            throw new IllegalArgumentException("Kruskal requer um grafo não-dirigido e ponderado.");
        }
        List<Aresta> arestas = new ArrayList<>(grafo.arestas());
        arestas.sort(Comparator.comparingDouble(Aresta::getPeso));

        UnionFind uf = new UnionFind(grafo.numVertices());
        List<Aresta> agm = new ArrayList<>();
        double pesoTotal = 0.0;

        for (Aresta a : arestas) {
            if (uf.union(a.getU().getId(), a.getV().getId())) {
                agm.add(a);
                pesoTotal += a.getPeso();
                if (agm.size() == grafo.numVertices() - 1) {
                    break;
                }
            }
        }
        return new Resultado(agm, pesoTotal);
    }
}