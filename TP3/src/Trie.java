import java.text.Normalizer;

public class Trie {

    // Raiz da árvore. Representa a "string vazia" e nunca é nula
    private TrieNode raiz;

    // Quantidade de palavras distintas armazenadas
    private int totalPalavras;

    // Cria uma Trie vazia (apenas o nó raiz)
    public Trie() {
        this.raiz = new TrieNode();
        this.totalPalavras = 0;
    }

    //  NORMALIZAÇÃO
    public static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String decomposto = Normalizer.normalize(texto, Normalizer.Form.NFD);
        StringBuilder sb = new StringBuilder(decomposto.length());
        for (int i = 0; i < decomposto.length(); i++) {
            char c = Character.toLowerCase(decomposto.charAt(i));
            if (c >= 'a' && c <= 'z') {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    // Converte uma letra 'a'..'z' no índice do vetor de filhos (0..25)
    private static int indice(char c) {
        return c - 'a';
    }


    //  INSERÇÃO - O(L)
    public boolean inserir(String palavra) {
        String chave = normalizar(palavra);
        if (chave.isEmpty()) {
            return false;
        }

        TrieNode atual = raiz;
        for (int d = 0; d < chave.length(); d++) {
            int i = indice(chave.charAt(d));
            if (atual.getFilho(i) == null) {
                atual.setFilho(i, new TrieNode()); // cria o caminho
            }
            atual = atual.getFilho(i);
        }

        if (atual.isFimDePalavra()) {
            return false;
        }
        atual.setFimDePalavra(true);
        totalPalavras++;
        return true;
    }


    //  BUSCA - O(L)
    public boolean contem(String palavra) {
        String chave = normalizar(palavra);
        if (chave.isEmpty()) {
            return false;
        }
        TrieNode no = buscarNo(chave);
        return no != null && no.isFimDePalavra();
    }

    // Percorre a árvore seguindo a chave e retorna o nó onde o caminho termina, ou null se o caminho for interrompido.
    private TrieNode buscarNo(String chave) {
        TrieNode atual = raiz;
        for (int d = 0; d < chave.length(); d++) {
            atual = atual.getFilho(indice(chave.charAt(d)));
            if (atual == null) {
                return null; // link nulo: nenhuma palavra segue esse caminho
            }
        }
        return atual;
    }

    // Retorna quantos caracteres da palavra foram encontrados em sequência a partir da raiz antes de o caminho ser interrompido.
    public int profundidadeAlcancada(String palavra) {
        String chave = normalizar(palavra);
        TrieNode atual = raiz;
        int d = 0;
        while (d < chave.length()) {
            TrieNode proximo = atual.getFilho(indice(chave.charAt(d)));
            if (proximo == null) {
                break;
            }
            atual = proximo;
            d++;
        }
        return d;
    }


    //  REMOÇÃO - O(L)
    public boolean remover(String palavra) {
        String chave = normalizar(palavra);
        if (chave.isEmpty() || !contem(chave)) {
            return false;
        }
        raiz = remover(raiz, chave, 0);
        if (raiz == null) {
            raiz = new TrieNode(); // árvore ficou vazia: recria a raiz
        }
        totalPalavras--;
        return true;
    }

    private TrieNode remover(TrieNode no, String chave, int d) {
        if (no == null) {
            return null;
        }
        if (d == chave.length()) {
            no.setFimDePalavra(false);
        } else {
            int i = indice(chave.charAt(d));
            no.setFilho(i, remover(no.getFilho(i), chave, d + 1));
        }

        // Mantém o nó se ele ainda for útil (fim de palavra ou tiver filhos)
        if (no.isFimDePalavra() || no.temFilhos()) {
            return no;
        }
        return null; // nó inútil: poda
    }


    //  ESTATÍSTICAS
    // Retorna o número de palavras armazenadas. O(1).
    public int tamanho() {
        return totalPalavras;
    }

    // Retorna true se a Trie não possui palavras.
    public boolean estaVazia() {
        return totalPalavras == 0;
    }

    // Conta todos os nós da árvore (incluindo a raiz). Percorre a árvore toda.
    public int contarNos() {
        return contarNos(raiz);
    }

    private int contarNos(TrieNode no) {
        if (no == null) {
            return 0;
        }
        int total = 1; // o próprio nó
        for (int i = 0; i < TrieNode.R; i++) {
            total += contarNos(no.getFilho(i));
        }
        return total;
    }

    // Altura da árvore = tamanho da maior palavra armazenada.
    public int altura() {
        return altura(raiz);
    }

    private int altura(TrieNode no) {
        int maior = 0;
        for (int i = 0; i < TrieNode.R; i++) {
            TrieNode filho = no.getFilho(i);
            if (filho != null) {
                maior = Math.max(maior, 1 + altura(filho));
            }
        }
        return maior;
    }
}