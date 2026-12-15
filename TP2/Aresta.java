public class Aresta {
    private final Vertice u;
    private final Vertice v;
    private final double peso;

    public Aresta(Vertice u, Vertice v) {
        this(u, v, 1.0);
    }

    public Aresta(Vertice u, Vertice v, double peso) {
        this.u = u;
        this.v = v;
        this.peso = peso;
    }

    public Vertice getU() {
        return u;
    }

    public Vertice getV() {
        return v;
    }

    public double getPeso() {
        return peso;
    }

    @Override
    public String toString() {
        return String.format("(%s -> %s, peso=%.2f)", u, v, peso);
    }
}
