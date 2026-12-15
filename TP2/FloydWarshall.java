public class FloydWarshall {

    public static class Resultado {
        public final double[][] distancias;
        public final int[][] predecessores;
        public final boolean temCicloNegativo;

        public Resultado(double[][] distancias, int[][] predecessores, boolean temCicloNegativo) {
            this.distancias = distancias;
            this.predecessores = predecessores;
            this.temCicloNegativo = temCicloNegativo;
        }

        public void imprimir() {
            System.out.println("--- Resultado de Floyd-Warshall (Todos os Pares) ---");
            if (temCicloNegativo) {
                System.out.println("ATENÇÃO: Ciclo de peso negativo detectado!");
            }
            int n = distancias.length;
            System.out.println("Matriz de Distâncias Mínimas:");
            System.out.print("     ");
            for (int j = 0; j < n; j++) System.out.printf("%8d", j);
            System.out.println();
            for (int i = 0; i < n; i++) {
                System.out.printf("%4d:", i);
                for (int j = 0; j < n; j++) {
                    if (Double.isInfinite(distancias[i][j])) {
                        System.out.printf("%8s", "INF");
                    } else {
                        System.out.printf("%8.1f", distancias[i][j]);
                    }
                }
                System.out.println();
            }
        }
    }

    public static Resultado executar(IGrafo grafo) {
        if (grafo.tipo() != TipoGrafo.DIRECIONADO) {
            throw new IllegalArgumentException("Floyd-Warshall requer um dígrafo ponderado.");
        }
        int n = grafo.numVertices();
        double[][] dist = new double[n][n];
        int[][] pred = new int[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i == j) {
                    dist[i][j] = 0.0;
                    pred[i][j] = -1;
                } else if ((grafo.getAresta(i, j) != null)) {
                    dist[i][j] = grafo.getAresta(i, j).getPeso();
                    pred[i][j] = i;
                } else {
                    dist[i][j] = Double.POSITIVE_INFINITY;
                    pred[i][j] = -1;
                }
            }
        }

        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                if (Double.isInfinite(dist[i][k])) continue;
                for (int j = 0; j < n; j++) {
                    if (Double.isInfinite(dist[k][j])) continue;
                    double viaK = dist[i][k] + dist[k][j];
                    if (viaK < dist[i][j]) {
                        dist[i][j] = viaK;
                        pred[i][j] = pred[k][j];
                    }
                }
            }
        }

        boolean cicloNegativo = false;
        for (int i = 0; i < n; i++) {
            if (dist[i][i] < 0) {
                cicloNegativo = true;
                break;
            }
        }
        return new Resultado(dist, pred, cicloNegativo);
    }
}