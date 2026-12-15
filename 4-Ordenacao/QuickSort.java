/* Alunas: Gabriele Tramontini e Júlia Ribeiro */

public class QuickSort {
    public static int particiona(int[] A, int p, int u) {
        // Mediana de 3
        int meio = p + (u - p)/ 2;
        if (A[p] > A[meio]) {
            int temp = A[p];
            A[p] = A[meio];
            A[meio] = temp;
        }
        if (A[p] > A[u]) {
            int temp = A[p];
            A[p] = A[u];
            A[u] = temp;
        }
        if (A[meio] > A[u]) {
            int temp = A[meio];
            A[meio] = A[u];
            A[u] = temp;
        }
        // Mediana na ultima posicao
        int temp = A[meio];
        A[meio] = A[u];
        A[u] = temp;


        // Ordena pivo
        int x = A[u];
        int i = p - 1;

        for (int j = p; j < u; j++) {
            if (A[j] <= x) {
                i++;
                int temp2 = A[i];
                A[i] = A[j];
                A[j] = temp2;
            }
        }

        int temp3 = A[i+1];
        A[i+1] = A[u];
        A[u] = temp3;

        return i + 1;
    }

    public static void sort(int[] A, int p, int u) {
        if (p < u) {
            int q = particiona(A, p, u);
            sort(A, p, q - 1);
            sort(A, q + 1, u);
        }
    }
}