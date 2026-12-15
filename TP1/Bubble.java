public class Bubble {
    private Bubble() {}

    // Recebe um array e o número total de elementos
    public static <T extends Comparable<T>> void sort(T[] a, int n) {
        int limite = n - 1; // Define até qual posição do array será feita a verificação (Começa no penúltimo elemento)
        
        while (limite > 0) {
            int ultimaTroca = 0; // Verifica em qual posição ocorreu a última inversão de valores nesta varredura do array
            
            // Percorre o array desde o início até o 'limite' atual
            for (int j = 0; j < limite; j++) {
                if (Auxiliares.menor(a[j + 1], a[j])) {
                    Auxiliares.trocar(a, j, j + 1);
                    ultimaTroca = j; // Registra o índice onde esta troca ocorreu
                }
            }
            limite = ultimaTroca; // O novo limite passa a ser a posição da última troca
        }
    }
}