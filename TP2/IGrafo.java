import java.util.List;

public interface IGrafo {
    TipoGrafo tipo();

    List<Vertice> vertices();

    List<Aresta> arestas();

    // Grafo não-ponderado: peso padrão = 1.0. 
    void adicionarAresta(int u, int v);

    // Grafo ponderado. 
    void adicionarAresta(int u, int v, double peso);

    // Retorna a aresta (u, v) ou null se ela não existir. 
    Aresta getAresta(int u, int v);

    // Arestas que saem de u (em grafo não-direcionado, todas as incidentes, com getU() == u). 
    List<Aresta> adjacentes(int u);

    int numVertices();

    int numArestas();
}
