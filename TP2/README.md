# TP2 — Algoritmos em Grafos e Análise de Desempenho

Este trabalho prático consiste na implementação de uma biblioteca completa para manipulação e processamento de grafos em Java, acompanhada de leitura de instâncias padronizadas, validação de corretude e análise estatística via gráficos Boxplot.

---

## 🕸️ Estruturas e Algoritmos Implementados

### Representação de Grafos
* `IGrafo.java`: Interface comum que define o contrato das operações sobre grafos.
* `GrafoListaAdjacencia.java`: Implementação otimizada para grafos esparsos.
* `GrafoMatrizAdjacencia.java`: Implementação otimizada para grafos densos.
* `Vertice.java`, `Aresta.java`, `TipoGrafo.java`: Classes de domínio e enumeradores (direcionado/não-direcionado, ponderado/não-ponderado).
* `LeitorGrafoGR.java`: Parser para leitura de arquivos de grafos no formato `.gr`.

### Algoritmos Implementados
* **Percursos:** `BuscaEmLargura.java` (BFS) e `BuscaEmProfundidade.java` (DFS)
* **Ordenação:** `OrdenacaoTopologica.java`
* **Caminhos Mínimos:** `Dijkstra.java`, `BellmanFord.java` e `FloydWarshall.java`
* **Árvore Geradora Mínima (MST):** `Kruskal.java` e `Prim.java`
* **Fluxo Máximo:** `FordFulkerson.java`

---

## 📂 Arquitetura de Testes e Experimentos

* `Main.java`: Ponto de entrada interativo / demonstração principal das funcionalidades da biblioteca.
* `TesteCorretude.java`: Bateria de testes para verificar a exatidão das saídas de cada algoritmo em grafos conhecidos.
* `Experimento.java`: Executa benchmarks de tempo de processamento comparando estruturas de representação e algoritmos.
* `GeradorBoxplot.java`: Gera visualizações estatísticas (Boxplots) para análise de dispersão e mediana dos tempos de execução.

---

## ⚙️ Como Executar

1. **Compilar o projeto:**
   ```bash
   javac *.java

2. **Executar a aplicação principal:**
   ```bash
   java Main
   
3. **Executar testes de corretude ou experimentos:**
   ```bash
   java TesteCorretude
   java Experimento
   java GeradorBoxplot
