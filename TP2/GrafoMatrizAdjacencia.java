import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GrafoMatrizAdjacencia implements IGrafo {
    private final List<Vertice> vertices;
    private final List<Aresta> arestas;
    private final Aresta[][] matriz;
    private final TipoGrafo tipo;

    public GrafoMatrizAdjacencia(int numVertices, TipoGrafo tipo) {
        if (numVertices < 0) {
            throw new IllegalArgumentException("O número de vértices não pode ser negativo: " + numVertices);
        }
        this.tipo = tipo;
        this.vertices = new ArrayList<>(numVertices);
        this.arestas = new ArrayList<>();
        this.matriz = new Aresta[numVertices][numVertices];
        for (int i = 0; i < numVertices; i++) {
            vertices.add(new Vertice(i));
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
        Aresta nova = new Aresta(vertices.get(u), vertices.get(v), peso);
        Aresta antiga = matriz[u][v];
        if (antiga == null) {
            arestas.add(nova);
        } else {
            // A matriz guarda uma única aresta por par: a nova substitui a antiga.
            Aresta original = (tipo == TipoGrafo.NAO_DIRECIONADO && !arestas.contains(antiga))
                    ? matriz[v][u] : antiga;
            arestas.set(arestas.indexOf(original), nova);
        }
        matriz[u][v] = nova;
        if (tipo == TipoGrafo.NAO_DIRECIONADO && u != v) {
            matriz[v][u] = new Aresta(vertices.get(v), vertices.get(u), peso);
        }
    }

    @Override
    public Aresta getAresta(int u, int v) {
        validarVertice(u);
        validarVertice(v);
        return matriz[u][v];
    }

    /** Percorre a linha u inteira da matriz: custo Θ(V). */
    @Override
    public List<Aresta> adjacentes(int u) {
        validarVertice(u);
        List<Aresta> lista = new ArrayList<>();
        Aresta[] linha = matriz[u];
        for (int v = 0; v < linha.length; v++) {
            if (linha[v] != null) {
                lista.add(linha[v]);
            }
        }
        return lista;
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
