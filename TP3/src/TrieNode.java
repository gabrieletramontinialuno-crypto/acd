public class TrieNode {
    public static final int R = 26; // tamanho do alfabeto

    // Vetor de links para os filhos. Cada posição representa uma letra.
    private final TrieNode[] filhos = new TrieNode[R];

    // Indica se o caminho até este nó forma uma palavra válida.
    private boolean fimDePalavra;


    // Métodos de acesso (getters/setters)

    // Retorna o filho na posição indicada (0 = 'a', ..., 25 = 'z').
    public TrieNode getFilho(int indice) {
        return filhos[indice];
    }

    // Define (ou remove, se null) o filho na posição indicada.
    public void setFilho(int indice, TrieNode no) {
        filhos[indice] = no;
    }

    // Retorna true se este nó marca o fim de uma palavra válida.
    public boolean isFimDePalavra() {
        return fimDePalavra;
    }

    // Marca/desmarca este nó como fim de palavra.
    public void setFimDePalavra(boolean fimDePalavra) {
        this.fimDePalavra = fimDePalavra;
    }

    // Verifica se o nó possui pelo menos um filho não nulo.
    public boolean temFilhos() {
        for (TrieNode filho : filhos) {
            if (filho != null) {
                return true;
            }
        }
        return false;
    }
}