import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

public class OrdenacaoTopologica {

    public static class Resultado {
        public final boolean ehDAG;
        public final List<Integer> ordemTopologica;

        public Resultado(boolean ehDAG, List<Integer> ordemTopologica) {
            this.ehDAG = ehDAG;
            this.ordemTopologica = ordemTopologica;
        }

        public void imprimir() {
            System.out.println("--- Resultado da Ordenação Topológica ---");
            if (!ehDAG) {
                System.out.println("O dígrafo contém ciclo! Ordenação topológica não é possível.");
            } else {
                System.out.println("Ordem Topológica: " + ordemTopologica);
            }
        }
    }

    private boolean encontrouCiclo;

    public Resultado executar(IGrafo grafo) {
        if (grafo.tipo() != TipoGrafo.DIRECIONADO) {
            throw new IllegalArgumentException("Ordenação Topológica requer um dígrafo (grafo dirigido).");
        }
        int n = grafo.numVertices();
        int[] cor = new int[n]; // 0 = BRANCO, 1 = CINZA, 2 = PRETO
        LinkedList<Integer> lista = new LinkedList<>();
        encontrouCiclo = false;

        for (int u = 0; u < n; u++) {
            if (cor[u] == 0) {
                dfsTopologica(grafo, u, cor, lista);
                if (encontrouCiclo) {
                    return new Resultado(false, Collections.emptyList());
                }
            }
        }
        return new Resultado(true, lista);
    }

    private void dfsTopologica(IGrafo grafo, int u, int[] cor, LinkedList<Integer> lista) {
        cor[u] = 1;
        for (Aresta a : grafo.adjacentes(u)) {
            int v = a.getV().getId();
            if (cor[v] == 1) {
                encontrouCiclo = true;
                return;
            }
            if (cor[v] == 0) {
                dfsTopologica(grafo, v, cor, lista);
                if (encontrouCiclo) return;
            }
        }
        cor[u] = 2;
        lista.addFirst(u);
    }
}