/*
Alunas:
Gabriele Ionara Oliveria Tramontini - 2510101138
Julia Soares Ribeiro - 2510101124
*/
package EAD5Hibrido;

public class OrdenacaoHibrida {

    private static final int LIMITE = 15;

    public static void quickSortHibrido(int[] vetor, int inicio, int fim) {
        if (fim - inicio + 1 <= LIMITE) {
            insertionSort(vetor, inicio, fim);
        } else {
            int pivo = particionar(vetor, inicio, fim);

            quickSortHibrido(vetor, inicio, pivo - 1);
            quickSortHibrido(vetor, pivo + 1, fim);
        }
    }

    private static int particionar(int[] vetor, int inicio, int fim) {
        int pivo = vetor[fim];
        int i = inicio - 1;

        for (int j = inicio; j < fim; j++) {
            if (vetor[j] <= pivo) {
                i++;

                int temp = vetor[i];
                vetor[i] = vetor[j];
                vetor[j] = temp;
            }
        }

        int temp = vetor[i + 1];
        vetor[i + 1] = vetor[fim];
        vetor[fim] = temp;

        return i + 1;
    }

    private static void insertionSort(int[] vetor, int inicio, int fim) {
        for (int i = inicio + 1; i <= fim; i++) {
            int chave = vetor[i];
            int j = i - 1;

            while (j >= inicio && vetor[j] > chave) {
                vetor[j + 1] = vetor[j];
                j--;
            }

            vetor[j + 1] = chave;
        }
    }

    public static void main(String[] args) {
        int[] vetor = {34, 12, 5, 67, 23, 1, 89, 45, 10, 3,
                       56, 78, 2, 19, 8, 42, 15, 6, 31, 11};

        quickSortHibrido(vetor, 0, vetor.length - 1);

        System.out.println("Vetor ordenado:");

        for (int numero : vetor) {
            System.out.print(numero + " ");
        }
    }
}