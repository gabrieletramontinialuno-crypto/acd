import java.util.Arrays;
import java.util.LinkedList;
import java.util.Queue;

public class FordFulkerson {

    public static class Resultado {
        public final int fonte;
        public final int sumidouro;
        public final double fluxoMaximo;
        public final double[][] fluxoPorAresta;

        public Resultado(int fonte, int sumidouro, double fluxoMaximo, double[][] fluxoPorAresta) {
            this.fonte = fonte;
            this.sumidouro = sumidouro;
            this.fluxoMaximo = fluxoMaximo;
            this.fluxoPorAresta = fluxoPorAresta;
        }

        public void imprimir() {
            System.out.printf("--- Resultado de Ford-Fulkerson (Edmonds-Karp) | Fonte=%d, Sumidouro=%d ---%n",
                    fonte, sumidouro);
            System.out.printf("Fluxo Máximo: %.2f%n", fluxoMaximo);
            System.out.println("Fluxo nas arestas ativas:");
            int n = fluxoPorAresta.length;
            for (int u = 0; u < n; u++) {
                for (int v = 0; v < n; v++) {
                    if (fluxoPorAresta[u][v] > 0) {
                        System.out.printf("  (%d -> %d): fluxo = %.2f%n", u, v, fluxoPorAresta[u][v]);
                    }
                }
            }
        }
    }

    public static Resultado executar(IGrafo grafo, int fonte, int sumidouro) {
        if (grafo.tipo() != TipoGrafo.DIRECIONADO) {
            throw new IllegalArgumentException("Ford-Fulkerson requer um dígrafo ponderado (capacidades).");
        }
        int n = grafo.numVertices();
        double[][] residual = new double[n][n];
        double[][] fluxo = new double[n][n];

        for (int u = 0; u < n; u++) {
            for (Aresta a : grafo.adjacentes(u)) {
                residual[u][a.getV().getId()] += a.getPeso();
            }
        }

        int[] pai = new int[n];
        double fluxoMaximo = 0.0;

        while (bfsCaminhoAumentante(residual, fonte, sumidouro, pai)) {
            double gargalo = Double.POSITIVE_INFINITY;
            for (int v = sumidouro; v != fonte; v = pai[v]) {
                int u = pai[v];
                gargalo = Math.min(gargalo, residual[u][v]);
            }

            for (int v = sumidouro; v != fonte; v = pai[v]) {
                int u = pai[v];
                residual[u][v] -= gargalo;
                residual[v][u] += gargalo;
                if ((grafo.getAresta(u, v) != null)) {
                    fluxo[u][v] += gargalo;
                } else {
                    fluxo[v][u] -= gargalo;
                }
            }
            fluxoMaximo += gargalo;
        }
        return new Resultado(fonte, sumidouro, fluxoMaximo, fluxo);
    }

    private static boolean bfsCaminhoAumentante(double[][] residual, int fonte, int sumidouro, int[] pai) {
        int n = residual.length;
        boolean[] visitado = new boolean[n];
        Arrays.fill(pai, -1);

        Queue<Integer> fila = new LinkedList<>();
        fila.offer(fonte);
        visitado[fonte] = true;

        while (!fila.isEmpty()) {
            int u = fila.poll();
            for (int v = 0; v < n; v++) {
                if (!visitado[v] && residual[u][v] > 0) {
                    visitado[v] = true;
                    pai[v] = u;
                    if (v == sumidouro) return true;
                    fila.offer(v);
                }
            }
        }
        return false;
    }
}