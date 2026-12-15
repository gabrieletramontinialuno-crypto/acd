public class Selection {
    private Selection() {}

    // Recebe um array e o número total de elementos
    public static <T extends Comparable<T>> void sort(T[] a, int n) {
        // Laço até o penultimo elemento
        for (int i = 0; i < n - 1; i++) {
            int min = i; // Assume o valor de i como indice do minimo

            // Laço até o último elemento
            for (int j = i + 1; j < n; j++) {
                if (Auxiliares.menor(a[j], a[min])) {
                    // Se encontrar um elemento menor do que o atual armazenado em 'min'
                    min = j; // Atualiza o índice de onde está esse novo menor valor.
                }
            }
            
            if (min != i) {
                // Se o menor elemento encontrado está em uma posição diferente da inicial não ordenada (i).
                Auxiliares.trocar(a, i, min); // Coloca o menor elemento na posição 'i'
            }
        }
    }
}