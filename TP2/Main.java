import java.io.File;
import java.io.IOException;
import java.util.Scanner;

public class Main {

    private static final File DIR_EXPERIMENTO = new File("grafos_experimento");

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int opcao = -1;

        while (opcao != 0) {
            exibirMenu();
            System.out.print("Escolha uma opção: ");
            String entrada = sc.nextLine().trim();
            try {
                opcao = Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Opção inválida. Digite um número.");
                continue;
            }

            System.out.println();
            switch (opcao) {
                case 1 -> demonstrarBFS();
                case 2 -> demonstrarDFS();
                case 3 -> demonstrarOrdenacaoTopologica();
                case 4 -> demonstrarKruskal();
                case 5 -> demonstrarPrim();
                case 6 -> demonstrarBellmanFord();
                case 7 -> demonstrarDijkstra();
                case 8 -> demonstrarFloydWarshall();
                case 9 -> demonstrarFordFulkerson();
                case 10 -> executarExperimento(sc);
                case 11 -> gerarGraficos(sc);
                case 0 -> System.out.println("Encerrando programa.");
                default -> System.out.println("Opção inexistente.");
            }
            System.out.println();
        }
        sc.close();
    }

    private static void exibirMenu() {
        System.out.println("==============================================================");
        System.out.println(" TP2 - GRAFOS");
        System.out.println("==============================================================");
        System.out.println(" 1. Busca em Largura (BFS)");
        System.out.println(" 2. Busca em Profundidade (DFS)");
        System.out.println(" 3. Ordenação Topológica");
        System.out.println(" 4. Árvore Geradora Mínima - Kruskal");
        System.out.println(" 5. Árvore Geradora Mínima - Prim");
        System.out.println(" 6. Caminho Mínimo (Fonte Única) - Bellman-Ford (LA e MA)");
        System.out.println(" 7. Caminho Mínimo (Fonte Única) - Dijkstra (LA e MA)");
        System.out.println(" 8. Caminho Mínimo (Todos os Pares) - Floyd-Warshall");
        System.out.println(" 9. Fluxo Máximo em Redes - Ford-Fulkerson");
        System.out.println("10. Executar Experimento Bellman-Ford & Dijkstra: LA vs MA");
        System.out.println("11. Gerar gráficos do experimento");
        System.out.println(" 0. Sair");
        System.out.println("==============================================================");
    }

    private static void demonstrarBFS() {
        System.out.println(">>> ALGORITMO EM EXECUÇÃO: Busca em Largura (BFS) <<<");
        IGrafo g = new GrafoListaAdjacencia(6, TipoGrafo.NAO_DIRECIONADO);
        g.adicionarAresta(0, 1);
        g.adicionarAresta(0, 2);
        g.adicionarAresta(1, 3);
        g.adicionarAresta(2, 3);
        g.adicionarAresta(2, 4);
        g.adicionarAresta(3, 5);
        g.adicionarAresta(4, 5);

        imprimirGrafo(g);
        long inicio = System.nanoTime();
        BuscaEmLargura.Resultado res = BuscaEmLargura.executar(g, 0);
        long fim = System.nanoTime();

        res.imprimir();
        imprimirTempo("Busca em Largura (BFS)", fim - inicio);
    }

    private static void demonstrarDFS() {
        System.out.println(">>> ALGORITMO EM EXECUÇÃO: Busca em Profundidade (DFS) <<<");
        IGrafo g = new GrafoListaAdjacencia(6, TipoGrafo.DIRECIONADO);
        g.adicionarAresta(0, 1);
        g.adicionarAresta(0, 3);
        g.adicionarAresta(1, 4);
        g.adicionarAresta(2, 4);
        g.adicionarAresta(2, 5);
        g.adicionarAresta(3, 1);
        g.adicionarAresta(4, 3);
        g.adicionarAresta(5, 5);

        imprimirGrafo(g);
        BuscaEmProfundidade dfs = new BuscaEmProfundidade();
        long inicio = System.nanoTime();
        BuscaEmProfundidade.Resultado res = dfs.executar(g);
        long fim = System.nanoTime();

        res.imprimir();
        imprimirTempo("Busca em Profundidade (DFS)", fim - inicio);
    }

    private static void demonstrarOrdenacaoTopologica() {
        System.out.println(">>> ALGORITMO EM EXECUÇÃO: Ordenação Topológica <<<");
        // Exemplo clássico de DAG (pré-requisitos)
        IGrafo g = new GrafoListaAdjacencia(6, TipoGrafo.DIRECIONADO);
        g.adicionarAresta(5, 2);
        g.adicionarAresta(5, 0);
        g.adicionarAresta(4, 0);
        g.adicionarAresta(4, 1);
        g.adicionarAresta(2, 3);
        g.adicionarAresta(3, 1);

        imprimirGrafo(g);
        OrdenacaoTopologica topo = new OrdenacaoTopologica();
        long inicio = System.nanoTime();
        OrdenacaoTopologica.Resultado res = topo.executar(g);
        long fim = System.nanoTime();

        res.imprimir();
        imprimirTempo("Ordenação Topológica", fim - inicio);
    }

    private static IGrafo criarGrafoExemploAGM() {
        IGrafo g = new GrafoListaAdjacencia(6, TipoGrafo.NAO_DIRECIONADO);
        g.adicionarAresta(0, 1, 4);
        g.adicionarAresta(0, 2, 2);
        g.adicionarAresta(1, 2, 1);
        g.adicionarAresta(1, 3, 5);
        g.adicionarAresta(2, 3, 8);
        g.adicionarAresta(2, 4, 10);
        g.adicionarAresta(3, 4, 2);
        g.adicionarAresta(3, 5, 6);
        g.adicionarAresta(4, 5, 3);
        return g;
    }

    private static void demonstrarKruskal() {
        System.out.println(">>> ALGORITMO EM EXECUÇÃO: Árvore Geradora Mínima - Kruskal <<<");
        IGrafo g = criarGrafoExemploAGM();

        imprimirGrafo(g);
        long inicio = System.nanoTime();
        Kruskal.Resultado res = Kruskal.executar(g);
        long fim = System.nanoTime();

        res.imprimir();
        imprimirTempo("Kruskal", fim - inicio);
    }

    private static void demonstrarPrim() {
        System.out.println(">>> ALGORITMO EM EXECUÇÃO: Árvore Geradora Mínima - Prim <<<");
        IGrafo g = criarGrafoExemploAGM();

        imprimirGrafo(g);
        long inicio = System.nanoTime();
        Prim.Resultado res = Prim.executar(g, 0);
        long fim = System.nanoTime();

        res.imprimir();
        imprimirTempo("Prim", fim - inicio);
    }

    private static void popularExemploBellmanFord(IGrafo g) {
        // Exemplo do Cormen (inclui pesos negativos, sem ciclo negativo)
        g.adicionarAresta(0, 1, 6);
        g.adicionarAresta(0, 3, 7);
        g.adicionarAresta(1, 2, 5);
        g.adicionarAresta(1, 3, 8);
        g.adicionarAresta(1, 4, -4);
        g.adicionarAresta(2, 1, -2);
        g.adicionarAresta(3, 2, -3);
        g.adicionarAresta(3, 4, 9);
        g.adicionarAresta(4, 0, 2);
        g.adicionarAresta(4, 2, 7);
    }

    private static void demonstrarBellmanFord() {
        System.out.println(">>> ALGORITMO EM EXECUÇÃO: Caminho Mínimo - Bellman-Ford (LA e MA) <<<");
        IGrafo gLA = new GrafoListaAdjacencia(5, TipoGrafo.DIRECIONADO);
        IGrafo gMA = new GrafoMatrizAdjacencia(5, TipoGrafo.DIRECIONADO);
        popularExemploBellmanFord(gLA);
        popularExemploBellmanFord(gMA);

        imprimirGrafo(gLA);
        long iniLA = System.nanoTime();
        BellmanFord.Resultado resLA = BellmanFord.executar(gLA, 0);
        long fimLA = System.nanoTime();
        resLA.imprimir();
        imprimirTempo("Bellman-Ford (LA)", fimLA - iniLA);

        System.out.println();
        imprimirGrafo(gMA);
        long iniMA = System.nanoTime();
        BellmanFord.Resultado resMA = BellmanFord.executar(gMA, 0);
        long fimMA = System.nanoTime();
        resMA.imprimir();
        imprimirTempo("Bellman-Ford (MA)", fimMA - iniMA);
    }

    private static void popularExemploDijkstra(IGrafo g) {
        // Exemplo clássico do Cormen (pesos não-negativos)
        g.adicionarAresta(0, 1, 10);
        g.adicionarAresta(0, 3, 5);
        g.adicionarAresta(1, 2, 1);
        g.adicionarAresta(1, 3, 2);
        g.adicionarAresta(2, 4, 4);
        g.adicionarAresta(3, 1, 3);
        g.adicionarAresta(3, 2, 9);
        g.adicionarAresta(3, 4, 2);
        g.adicionarAresta(4, 0, 7);
        g.adicionarAresta(4, 2, 6);
    }

    private static void demonstrarDijkstra() {
        System.out.println(">>> ALGORITMO EM EXECUÇÃO: Caminho Mínimo - Dijkstra (LA e MA) <<<");
        IGrafo gLA = new GrafoListaAdjacencia(5, TipoGrafo.DIRECIONADO);
        IGrafo gMA = new GrafoMatrizAdjacencia(5, TipoGrafo.DIRECIONADO);
        popularExemploDijkstra(gLA);
        popularExemploDijkstra(gMA);

        imprimirGrafo(gLA);
        long iniLA = System.nanoTime();
        Dijkstra.Resultado resLA = Dijkstra.executar(gLA, 0);
        long fimLA = System.nanoTime();
        resLA.imprimir();
        imprimirTempo("Dijkstra (LA)", fimLA - iniLA);

        System.out.println();
        imprimirGrafo(gMA);
        long iniMA = System.nanoTime();
        Dijkstra.Resultado resMA = Dijkstra.executar(gMA, 0);
        long fimMA = System.nanoTime();
        resMA.imprimir();
        imprimirTempo("Dijkstra (MA)", fimMA - iniMA);
    }

    private static void demonstrarFloydWarshall() {
        System.out.println(">>> ALGORITMO EM EXECUÇÃO: Caminho Mínimo (Todos os Pares) - Floyd-Warshall <<<");
        IGrafo g = new GrafoMatrizAdjacencia(5, TipoGrafo.DIRECIONADO);
        g.adicionarAresta(0, 1, 3);
        g.adicionarAresta(0, 2, 8);
        g.adicionarAresta(0, 4, -4);
        g.adicionarAresta(1, 3, 1);
        g.adicionarAresta(1, 4, 7);
        g.adicionarAresta(2, 1, 4);
        g.adicionarAresta(3, 0, 2);
        g.adicionarAresta(3, 2, -5);
        g.adicionarAresta(4, 3, 6);

        imprimirGrafo(g);
        long inicio = System.nanoTime();
        FloydWarshall.Resultado res = FloydWarshall.executar(g);
        long fim = System.nanoTime();

        res.imprimir();
        imprimirTempo("Floyd-Warshall", fim - inicio);
    }

    private static void demonstrarFordFulkerson() {
        System.out.println(">>> ALGORITMO EM EXECUÇÃO: Fluxo Máximo - Ford-Fulkerson <<<");
        // Rede de fluxo clássica do Cormen (fluxo máximo = 23)
        IGrafo g = new GrafoListaAdjacencia(6, TipoGrafo.DIRECIONADO);
        g.adicionarAresta(0, 1, 16);
        g.adicionarAresta(0, 2, 13);
        g.adicionarAresta(1, 2, 10);
        g.adicionarAresta(1, 3, 12);
        g.adicionarAresta(2, 1, 4);
        g.adicionarAresta(2, 4, 14);
        g.adicionarAresta(3, 2, 9);
        g.adicionarAresta(3, 5, 20);
        g.adicionarAresta(4, 3, 7);
        g.adicionarAresta(4, 5, 4);

        imprimirGrafo(g);
        long inicio = System.nanoTime();
        FordFulkerson.Resultado res = FordFulkerson.executar(g, 0, 5);
        long fim = System.nanoTime();

        res.imprimir();
        imprimirTempo("Ford-Fulkerson", fim - inicio);
    }

    private static void executarExperimento(Scanner sc) {
        System.out.println("--------------------------------------------------------------");
        System.out.println(" SUB-MENU: MODO DE LEITURA DOS GRAFOS (.gr)");
        System.out.println("--------------------------------------------------------------");
        System.out.println(" 1. Normalizado (unifica arestas repetidas pelo menor peso)");
        System.out.println(" 2. Bruto / Não normalizado (mantém todas as arestas)");
        System.out.println(" 0. Voltar ao menu principal");
        System.out.println("--------------------------------------------------------------");
        System.out.print("Escolha o modo [1 ou 2]: ");

        String op = sc.nextLine().trim();
        if (op.equals("0")) {
            System.out.println("Retornando ao menu principal.");
            return;
        }
        if (!op.equals("1") && !op.equals("2")) {
            System.out.println("Opção inválida.");
            return;
        }

        boolean normalizar = op.equals("1");
        String sufixo = normalizar ? "_normalizado" : "_bruto";

        File csvDetalhado = new File("resultados_experimento" + sufixo + ".csv");
        File csvResumo    = new File("resumo_experimento" + sufixo + ".csv");

        try {
            Experimento.executarExperimentoCompleto(DIR_EXPERIMENTO, csvDetalhado, csvResumo, normalizar);
        } catch (IOException e) {
            System.out.println("Erro ao executar experimento: " + e.getMessage());
        }
    }

    private static void gerarGraficos(Scanner sc) {
        System.out.println("--------------------------------------------------------------");
        System.out.println(" GERAR GRÁFICOS A PARTIR DOS DADOS SALVOS");
        System.out.println("--------------------------------------------------------------");
        System.out.println(" 1. Dados Normalizados (resultados_experimento_normalizado.csv)");
        System.out.println(" 2. Dados Brutos       (resultados_experimento_bruto.csv)");
        System.out.println(" 0. Voltar ao menu principal");
        System.out.println("--------------------------------------------------------------");
        System.out.print("Escolha o conjunto de dados [1 ou 2]: ");

        String op = sc.nextLine().trim();
        if (op.equals("0")) return;
        if (!op.equals("1") && !op.equals("2")) {
            System.out.println("Opção inválida.");
            return;
        }

        String sufixo = op.equals("1") ? "_normalizado" : "_bruto";
        File csvDetalhado = new File("resultados_experimento" + sufixo + ".csv");

        try {
            GeradorBoxplot.gerarTudo(csvDetalhado, sufixo);
        } catch (IOException e) {
            System.out.println("Erro ao gerar boxplots: " + e.getMessage());
        }
    }

    private static void imprimirTempo(String nomeAlgoritmo, long nanos) {
        System.out.printf("Tempo de execução [%s]: %.4f ms (%d ns)%n",
                nomeAlgoritmo, nanos / 1_000_000.0, nanos);
    }

    /** Exibe o grafo usando apenas os métodos da interface IGrafo. */
    private static void imprimirGrafo(IGrafo g) {
        String rep = (g instanceof GrafoMatrizAdjacencia) ? "Matriz de Adjacência" : "Lista de Adjacência";
        System.out.printf("Grafo %s (%s) - |V| = %d, |E| = %d%n",
                g.tipo() == TipoGrafo.DIRECIONADO ? "direcionado" : "não-direcionado",
                rep, g.numVertices(), g.numArestas());
        for (Vertice v : g.vertices()) {
            StringBuilder sb = new StringBuilder();
            for (Aresta a : g.adjacentes(v.getId())) {
                sb.append(" -> ").append(a.getV()).append(String.format("(%.1f)", a.getPeso()));
            }
            System.out.println("  " + v + ":" + sb);
        }
    }
}