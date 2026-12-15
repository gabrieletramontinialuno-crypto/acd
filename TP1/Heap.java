public class Heap {
    private Heap() {}

    // Recebe o array 'a' e a quantidade 'n' de elementos
    public static <T extends Comparable<T>> void sort(T[] a, int n) {
        
        // FASE 1: Construir a "árvore" onde os maiores valores ficam no topo
        // O laço começa no meio do array (n / 2 - 1) e vai até o início (0)
        for (int i = n / 2 - 1; i >= 0; i--) {
            peneirar(a, i, n); // Empurra os valores menores para baixo, subindo os maiores
        }
        
        // FASE 2: Extrair os maiores elementos um por um.
        // O laço varre de trás para frente, encolhendo a área desordenada a cada rodada
        for (int fim = n - 1; fim > 0; fim--) {
            Auxiliares.trocar(a, 0, fim); // Troca o inicio com o fim
            peneirar(a, 0, fim); // Empurra os valores menores para baixo, subindo os maiores
        }
    }

    private static <T extends Comparable<T>> void peneirar(T[] a, int i, int tamanho) {
        T chave = a[i]; // Guarda o valor a ser avaliado
        
        while (true) {
            // Na representação em array, a posição do "filho" à esquerda de um elemento 'i' é (2 * i + 1)
            int filho = 2 * i + 1;
            
            // Verifica se o filho à esquerda existe
            if (filho >= tamanho) { break; }
            // Verifica se o "filho" à direita (filho + 1) existe e se é maior que o "filho" à esquerda
            if (filho + 1 < tamanho && Auxiliares.menor(a[filho], a[filho + 1])) { filho++; }
            // Se 'chave' já for maior ou igual ao seu maior filho, nao havera troca
            if (!Auxiliares.menor(chave, a[filho])) { break; }
            
            a[i] = a[filho]; // O 'filho' sobe para a posicao do pai('chave') 
            i = filho; // O indice eh atualizado para continuar descendo na arvore a partir da nova posição.
        }
        a[i] = chave; // Apos as descidas, 'chave' é fixada no espaco certo
    }
}