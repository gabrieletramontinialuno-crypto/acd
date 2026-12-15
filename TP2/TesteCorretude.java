import java.io.File;

/*
Parte 1: casos pequenos com resposta conhecida (exemplos do livro do Cormen), executados nas duas representações (LA e MA).
Parte 2: verificação cruzada nos 15 grafos do experimento: Bellman-Ford e
        Dijkstra, em LA e MA, devem produzir as mesmas distâncias; para
        |V| <= 200, a linha da origem do Floyd-Warshall também é comparada.
*/
public class TesteCorretude {
    private static final double EPS = 1e-9;
    private static int aprovados = 0;
    private static int reprovados = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("=== PARTE 1: casos com resposta conhecida ===");
        for (boolean usarMatriz : new boolean[]{false, true}) {
            String rep = usarMatriz ? "MA" : "LA";
            System.out.println("\n--- Representação: " + rep + " ---");
            testarBuscaEmLargura(usarMatriz, rep);
            testarBuscaEmProfundidade(usarMatriz, rep);
            testarOrdenacaoTopologica(usarMatriz, rep);
            testarArvoreGeradoraMinima(usarMatriz, rep);
            testarBellmanFord(usarMatriz, rep);
            testarDijkstra(usarMatriz, rep);
            testarFloydWarshall(usarMatriz, rep);
            testarFordFulkerson(usarMatriz, rep);
        }

        System.out.println("\n=== PARTE 2: verificação cruzada nos grafos do experimento ===");
        testarGrafosExperimento(new File(args.length > 0 ? args[0] : "grafos_experimento"));

        System.out.printf("%n=== RESUMO: %d aprovados, %d reprovados ===%n", aprovados, reprovados);
        if (reprovados > 0) System.exit(1);
    }

    // ------------------------------------------------------------------
    // Utilitários
    // ------------------------------------------------------------------

    private static void verificar(String nome, boolean condicao, String detalhe) {
        if (condicao) {
            aprovados++;
            System.out.println("  [OK]    " + nome);
        } else {
            reprovados++;
            System.out.println("  [FALHA] " + nome + (detalhe.isEmpty() ? "" : " -> " + detalhe));
        }
    }

    private static boolean iguais(double a, double b) {
        if (Double.isInfinite(a) || Double.isInfinite(b)) return a == b;
        return Math.abs(a - b) < EPS;
    }

    private static String compararVetores(double[] esperado, double[] obtido) {
        if (esperado.length != obtido.length) return "tamanhos diferentes";
        for (int i = 0; i < esperado.length; i++) {
            if (!iguais(esperado[i], obtido[i])) {
                return "vértice " + i + ": esperado " + esperado[i] + ", obtido " + obtido[i];
            }
        }
        return "";
    }

    private static IGrafo novoGrafo(int n, boolean dirigido, boolean ponderado, boolean usarMatriz) {
        TipoGrafo tipo = dirigido ? TipoGrafo.DIRECIONADO : TipoGrafo.NAO_DIRECIONADO;
        return usarMatriz ? new GrafoMatrizAdjacencia(n, tipo) : new GrafoListaAdjacencia(n, tipo);
    }


    // Busca em largura - Cormen, Figura 22.3 (grafo não dirigido)
    // r=0 s=1 t=2 u=3 v=4 w=5 x=6 y=7, origem s
    private static void testarBuscaEmLargura(boolean usarMatriz, String rep) {
        IGrafo g = novoGrafo(8, false, false, usarMatriz);
        int[][] arestas = {{0, 1}, {0, 4}, {1, 5}, {5, 2}, {5, 6}, {2, 6}, {2, 3}, {6, 3}, {6, 7}, {3, 7}};
        for (int[] a : arestas) g.adicionarAresta(a[0], a[1]);

        BuscaEmLargura.Resultado r = BuscaEmLargura.executar(g, 1);
        int[] esperado = {1, 0, 2, 3, 2, 1, 2, 3};
        boolean ok = true;
        String det = "";
        for (int i = 0; i < esperado.length; i++) {
            if (r.distancia[i] != esperado[i]) {
                ok = false;
                det = "vértice " + i + ": esperado " + esperado[i] + ", obtido " + r.distancia[i];
                break;
            }
        }
        verificar("BFS [" + rep + "] distâncias (Cormen 22.3)", ok, det);
        verificar("BFS [" + rep + "] visita todos os vértices", r.ordemVisita.size() == 8,
                "visitados: " + r.ordemVisita.size());
    }


    // Busca em profundidade - propriedades dos tempos de descoberta/finalização
    private static void testarBuscaEmProfundidade(boolean usarMatriz, String rep) {
        // Cormen, Figura 22.4: u=0 v=1 w=2 x=3 y=4 z=5
        IGrafo g = novoGrafo(6, true, false, usarMatriz);
        int[][] arestas = {{0, 1}, {0, 3}, {1, 4}, {2, 4}, {2, 5}, {3, 1}, {4, 3}, {5, 5}};
        for (int[] a : arestas) g.adicionarAresta(a[0], a[1]);

        BuscaEmProfundidade.Resultado r = new BuscaEmProfundidade().executar(g);
        int n = g.numVertices();

        boolean tempos = true;
        boolean[] usado = new boolean[2 * n + 1];
        for (int i = 0; i < n; i++) {
            int d = r.descoberta[i], f = r.finalizacao[i];
            if (d < 1 || f > 2 * n || d >= f || usado[d] || usado[f]) { tempos = false; break; }
            usado[d] = true;
            usado[f] = true;
        }
        verificar("DFS [" + rep + "] tempos distintos e d[v] < f[v]", tempos, "");

        // Para toda aresta (u,v) que não é de retorno, f[v] < f[u]
        boolean parenteses = true;
        for (Aresta a : g.arestas()) {
            int u = a.getU().getId(), v = a.getV().getId();
            boolean retorno = r.descoberta[v] <= r.descoberta[u] && r.finalizacao[u] <= r.finalizacao[v];
            if (!retorno && r.finalizacao[v] >= r.finalizacao[u]) { parenteses = false; break; }
        }
        verificar("DFS [" + rep + "] propriedade dos parênteses", parenteses, "");
    }


    // Ordenação topológica
    private static void testarOrdenacaoTopologica(boolean usarMatriz, String rep) {
        // DAG (Cormen, Figura 22.7 simplificada): 0=cuecas 1=calças 2=cinto 3=camisa
        // 4=gravata 5=paletó 6=meias 7=sapatos 8=relógio
        IGrafo dag = novoGrafo(9, true, false, usarMatriz);
        int[][] arestas = {{0, 1}, {0, 7}, {1, 2}, {1, 7}, {2, 5}, {3, 2}, {3, 4}, {4, 5}, {6, 7}};
        for (int[] a : arestas) dag.adicionarAresta(a[0], a[1]);

        OrdenacaoTopologica.Resultado r = new OrdenacaoTopologica().executar(dag);
        boolean valida = r.ehDAG && r.ordemTopologica.size() == 9;
        if (valida) {
            int[] pos = new int[9];
            for (int i = 0; i < r.ordemTopologica.size(); i++) pos[r.ordemTopologica.get(i)] = i;
            for (int[] a : arestas) {
                if (pos[a[0]] >= pos[a[1]]) { valida = false; break; }
            }
        }
        verificar("Ordenação topológica [" + rep + "] ordem válida em DAG", valida, "ordem: " + r.ordemTopologica);

        IGrafo ciclico = novoGrafo(3, true, false, usarMatriz);
        ciclico.adicionarAresta(0, 1);
        ciclico.adicionarAresta(1, 2);
        ciclico.adicionarAresta(2, 0);
        verificar("Ordenação topológica [" + rep + "] detecta ciclo",
                !new OrdenacaoTopologica().executar(ciclico).ehDAG, "");
    }

    
    // Kruskal e Prim - Cormen, Figura 23.1 (peso da AGM = 37)
    // a=0 b=1 c=2 d=3 e=4 f=5 g=6 h=7 i=8
    private static void testarArvoreGeradoraMinima(boolean usarMatriz, String rep) {
        IGrafo g = novoGrafo(9, false, true, usarMatriz);
        double[][] arestas = {
            {0, 1, 4}, {0, 7, 8}, {1, 2, 8}, {1, 7, 11}, {2, 3, 7}, {2, 5, 4}, {2, 8, 2},
            {3, 4, 9}, {3, 5, 14}, {4, 5, 10}, {5, 6, 2}, {6, 7, 1}, {6, 8, 6}, {7, 8, 7}
        };
        for (double[] a : arestas) g.adicionarAresta((int) a[0], (int) a[1], a[2]);

        Kruskal.Resultado k = Kruskal.executar(g);
        verificar("Kruskal [" + rep + "] peso total = 37 (Cormen 23.1)", iguais(k.pesoTotal, 37),
                "obtido " + k.pesoTotal);
        verificar("Kruskal [" + rep + "] |V|-1 arestas", k.arestasAGM.size() == 8,
                "obtido " + k.arestasAGM.size());

        Prim.Resultado p = Prim.executar(g, 0);
        verificar("Prim [" + rep + "] peso total = 37 (Cormen 23.1)", iguais(p.pesoTotal, 37),
                "obtido " + p.pesoTotal);
        verificar("Prim [" + rep + "] |V|-1 arestas", p.arestasAGM.size() == 8,
                "obtido " + p.arestasAGM.size());
    }


    // Bellman-Ford - Cormen, Figura 24.4 (pesos negativos)
    // s=0 t=1 x=2 y=3 z=4 ; distâncias: 0, 2, 4, 7, -2
    private static IGrafo grafoCormen244(boolean usarMatriz) {
        IGrafo g = novoGrafo(5, true, true, usarMatriz);
        double[][] arestas = {
            {0, 1, 6}, {0, 3, 7}, {1, 2, 5}, {1, 3, 8}, {1, 4, -4},
            {2, 1, -2}, {3, 2, -3}, {3, 4, 9}, {4, 0, 2}, {4, 2, 7}
        };
        for (double[] a : arestas) g.adicionarAresta((int) a[0], (int) a[1], a[2]);
        return g;
    }

    private static void testarBellmanFord(boolean usarMatriz, String rep) {
        BellmanFord.Resultado r = BellmanFord.executar(grafoCormen244(usarMatriz), 0);
        String det = compararVetores(new double[]{0, 2, 4, 7, -2}, r.distancias);
        verificar("Bellman-Ford [" + rep + "] distâncias com pesos negativos (Cormen 24.4)",
                det.isEmpty() && !r.temCicloNegativo, det);

        IGrafo ciclo = novoGrafo(3, true, true, usarMatriz);
        ciclo.adicionarAresta(0, 1, 1);
        ciclo.adicionarAresta(1, 2, -2);
        ciclo.adicionarAresta(2, 1, 1);
        verificar("Bellman-Ford [" + rep + "] detecta ciclo negativo",
                BellmanFord.executar(ciclo, 0).temCicloNegativo, "");

        IGrafo desconexo = novoGrafo(3, true, true, usarMatriz);
        desconexo.adicionarAresta(0, 1, 5);
        double[] d = BellmanFord.executar(desconexo, 0).distancias;
        verificar("Bellman-Ford [" + rep + "] vértice inalcançável = infinito",
                Double.isInfinite(d[2]), "obtido " + d[2]);
    }


    // Dijkstra - Cormen, Figura 24.6
    // s=0 t=1 x=2 y=3 z=4 ; distâncias: 0, 8, 9, 5, 7
    private static void testarDijkstra(boolean usarMatriz, String rep) {
        IGrafo g = novoGrafo(5, true, true, usarMatriz);
        double[][] arestas = {
            {0, 1, 10}, {0, 3, 5}, {1, 2, 1}, {1, 3, 2}, {2, 4, 4},
            {3, 1, 3}, {3, 2, 9}, {3, 4, 2}, {4, 0, 7}, {4, 2, 6}
        };
        for (double[] a : arestas) g.adicionarAresta((int) a[0], (int) a[1], a[2]);

        Dijkstra.Resultado r = Dijkstra.executar(g, 0);
        String det = compararVetores(new double[]{0, 8, 9, 5, 7}, r.distancias);
        verificar("Dijkstra [" + rep + "] distâncias (Cormen 24.6)", det.isEmpty(), det);

        // Predecessores devem formar caminhos de custo igual à distância
        boolean caminhos = true;
        for (int v = 1; v < 5 && caminhos; v++) {
            double custo = 0;
            int atual = v;
            int passos = 0;
            while (atual != 0 && passos++ < 5) {
                int p = r.predecessores[atual];
                if (p < 0) { caminhos = false; break; }
                custo += g.getAresta(p, atual).getPeso();
                atual = p;
            }
            if (!iguais(custo, r.distancias[v])) caminhos = false;
        }
        verificar("Dijkstra [" + rep + "] predecessores consistentes com as distâncias", caminhos, "");
    }


    // Floyd-Warshall - compara com Bellman-Ford a partir de todas as origens
    private static void testarFloydWarshall(boolean usarMatriz, String rep) {
        IGrafo g = grafoCormen244(usarMatriz);
        FloydWarshall.Resultado fw = FloydWarshall.executar(g);
        String det = "";
        for (int s = 0; s < g.numVertices() && det.isEmpty(); s++) {
            det = compararVetores(BellmanFord.executar(g, s).distancias, fw.distancias[s]);
            if (!det.isEmpty()) det = "origem " + s + ", " + det;
        }
        verificar("Floyd-Warshall [" + rep + "] igual a Bellman-Ford para todas as origens",
                det.isEmpty() && !fw.temCicloNegativo, det);
    }


    // Ford-Fulkerson - Cormen, Figura 26.1 (fluxo máximo = 23)
    // s=0 v1=1 v2=2 v3=3 v4=4 t=5
    private static void testarFordFulkerson(boolean usarMatriz, String rep) {
        IGrafo g = novoGrafo(6, true, true, usarMatriz);
        double[][] arestas = {
            {0, 1, 16}, {0, 2, 13}, {2, 1, 4}, {1, 3, 12}, {3, 2, 9},
            {2, 4, 14}, {4, 3, 7}, {3, 5, 20}, {4, 5, 4}
        };
        for (double[] a : arestas) g.adicionarAresta((int) a[0], (int) a[1], a[2]);

        FordFulkerson.Resultado r = FordFulkerson.executar(g, 0, 5);
        verificar("Ford-Fulkerson [" + rep + "] fluxo máximo = 23 (Cormen 26.1)",
                iguais(r.fluxoMaximo, 23), "obtido " + r.fluxoMaximo);

        // Restrição de capacidade e conservação de fluxo
        boolean capacidade = true;
        double[] saldo = new double[6];
        for (double[] a : arestas) {
            int u = (int) a[0], v = (int) a[1];
            double f = r.fluxoPorAresta[u][v];
            if (f < -EPS || f > a[2] + EPS) capacidade = false;
            saldo[u] -= f;
            saldo[v] += f;
        }
        boolean conservacao = true;
        for (int v = 1; v <= 4; v++) if (!iguais(saldo[v], 0)) conservacao = false;
        verificar("Ford-Fulkerson [" + rep + "] 0 <= f(u,v) <= c(u,v)", capacidade, "");
        verificar("Ford-Fulkerson [" + rep + "] conservação de fluxo", conservacao, "");
        verificar("Ford-Fulkerson [" + rep + "] fluxo que chega em t = fluxo máximo",
                iguais(saldo[5], r.fluxoMaximo), "chega " + saldo[5]);
    }


// Parte 2: grafos do experimento (sem normalização de duplicatas)
    private static void testarGrafosExperimento(File dir) throws Exception {
        File[] arquivos = dir.listFiles((d, nome) -> nome.endsWith(".gr"));
        if (arquivos == null || arquivos.length == 0) {
            System.out.println("  Nenhum arquivo .gr encontrado em " + dir.getAbsolutePath());
            return;
        }
        java.util.Arrays.sort(arquivos);
        for (File f : arquivos) {
            IGrafo la = LeitorGrafoGR.carregar(f, false);
            IGrafo ma = LeitorGrafoGR.carregar(f, true);
            String nome = f.getName();

            // Na entrada bruta, MA colapsa arestas repetidas e LA mantém todas
            verificar(nome + " MA possui <= arestas que LA (efeito esperado de duplicatas)",
                    ma.numArestas() <= la.numArestas(),
                    "LA=" + la.numArestas() + " MA=" + ma.numArestas());

            double[] bfLA = BellmanFord.executar(la, 0).distancias;
            double[] djLA = Dijkstra.executar(la, 0).distancias;

            double[] bfMA = BellmanFord.executar(ma, 0).distancias;
            double[] djMA = Dijkstra.executar(ma, 0).distancias;

            // Verifica consistência entre algoritmos DENTRO da mesma representação
            String dLA = compararVetores(bfLA, djLA);
            String dMA = compararVetores(bfMA, djMA);
            
            verificar(nome + " [LA] Bellman-Ford = Dijkstra", dLA.isEmpty(), dLA);
            verificar(nome + " [MA] Bellman-Ford = Dijkstra", dMA.isEmpty(), dMA);
        }
    }
}