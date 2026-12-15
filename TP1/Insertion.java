public class Insertion {
    private Insertion() {}

    // Recebe um array e o número total de elementos
    public static <T extends Comparable<T>> void sort(T[] a, int n) {
        
        // O laço começa no índice 1 (segundo elemento).
        for (int i = 1; i < n; i++) {
            T chave = a[i]; // Guarda o valor do elemento atual que sera reposicionado na parte já ordenada
            int j = i - 1; // Índice do elemento imediatamente à esquerda da 'chave'

            // Laço de trás para frente na porção ordenada
            while (j >= 0 && Auxiliares.menor(chave, a[j])) {
                // Quando a[j] é maior que a chave
                a[j + 1] = a[j]; // a[j] vai uma posição para a direita para abrir espaço
                j--; // Move-se para o próximo elemento à esquerda para continuar a verificação.
            }
            // Quando o laço termina, significa que foi encontrado um elemento menor que a 'chave' ou chegou-se ao início do array
            a[j + 1] = chave; // A 'chave' é colocada no espaço que foi aberto.
        }
    }
}