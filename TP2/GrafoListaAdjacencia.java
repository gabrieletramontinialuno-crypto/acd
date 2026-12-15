import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GrafoListaAdjacencia implements IGrafo {
    private final List<Vertice> vertices;
    private final List<Aresta> arestas;
    private final List<List<Aresta>> adj;
    private final TipoGrafo tipo;

    public GrafoListaAdjacencia(int numVertices, TipoGrafo tipo) {
        if (numVertices < 0) {
            throw new IllegalArgumentException("O número de vértices não pode ser negativo: " + numVertices);
        }
        this.tipo = tipo;
        this.vertices = new ArrayList<>(numVertices);
        this.adj = new ArrayList<>(numVertices);
        this.arestas = new ArrayList<>();
        for (int i = 0; i < numVertices; i++) {
            vertices.add(new Vertice(i));
            adj.add(new ArrayList<>());
        }
    }

    @Override
    public TipoGrafo tipo() {
        return tipo;
    }

    @Override
    public List<Vertice> vertices() {
        return Collections.unmodifiableList(vertices);
    }

    @Override
    public List<Aresta> arestas() {
        return Collections.unmodifiableList(arestas);
    }

    @Override
    public void adicionarAresta(int u, int v) {
        adicionarAresta(u, v, 1.0);
    }

    @Override
    public void adicionarAresta(int u, int v, double peso) {
        validarVertice(u);
        validarVertice(v);
        Aresta a = new Aresta(vertices.get(u), vertices.get(v), peso);
        adj.get(u).add(a);
        arestas.add(a);
        if (tipo == TipoGrafo.NAO_DIRECIONADO && u != v) {
            // Simetria: (u, v) == (v, u). A cópia inversa fica só na lista de v
            // e não é contada novamente em numArestas().
            adj.get(v).add(new Aresta(vertices.get(v), vertices.get(u), peso));
        }
    }

    @Override
    public Aresta getAresta(int u, int v) {
        validarVertice(u);
        validarVertice(v);
        for (Aresta a : adj.get(u)) {
            if (a.getV().getId() == v) {
                return a;
            }
        }
        return null;
    }

    @Override
    public List<Aresta> adjacentes(int u) {
        validarVertice(u);
        return Collections.unmodifiableList(adj.get(u));
    }

    @Override
    public int numVertices() {
        return vertices.size();
    }

    @Override
    public int numArestas() {
        return arestas.size();
    }

    private void validarVertice(int u) {
        if (u < 0 || u >= numVertices()) {
            throw new IndexOutOfBoundsException("Vértice inválido: " + u + " (esperado 0.." + (numVertices() - 1) + ")");
        }
    }
}
