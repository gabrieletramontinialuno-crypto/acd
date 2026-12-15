public class Shell {
    private Shell() {}

    // Recebe o array 'a' e a quantidade 'n' de elementos
    public static <T extends Comparable<T>> void sort(T[] a, int n) { 
        // A Sequência de Knuth calcula o melhor tamanho inicial para o salto, baseado no tamanho total do array (n)
        int h = 1;
        while (h < n / 3) {
            h = 3 * h + 1;
        }
        
        // O laço principal continua enquanto o salto for maior ou igual a 1.
        while (h >= 1) {
            // Olha 'h' posições para trás (j-h).
            for (int i = h; i < n; i++) {
                T chave = a[i]; // Guarda o valor do elemento atual que sera reposicionado
                int j = i;
                
                // Verifica os elementos anteriores (saltando de 'h' em 'h') e empurra para a direita aqueles que forem maiores que a 'chave'.
                while (j >= h && Auxiliares.menor(chave, a[j - h])) {
                    a[j] = a[j - h];
                    j -= h;
                }
                
                // Insere a 'chave' na posição correta encontrada para o salto atual.
                a[j] = chave;
            }
            h /= 3; // Reduz o tamanho do salto para a próxima rodada
        }
    }
}