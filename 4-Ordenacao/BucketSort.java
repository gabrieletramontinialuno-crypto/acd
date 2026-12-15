/* Alunas: Gabriele Tramontini e Júlia Ribeiro */

import java.util.LinkedList;

public class BucketSort {
@SuppressWarnings("unchecked")
    public static void sort(int[] A) {
        if (A == null || A.length <= 1) return;

        int min = A[0];
        int max = A[0];
        for (int i = 1; i < A.length; i++) {
            if (A[i] < min) min = A[i];
            if (A[i] > max) max = A[i];
        }

        int numBaldes = A.length-1;
        LinkedList<Integer>[] baldes = new LinkedList[numBaldes];
        for (int i = 0; i < numBaldes; i++) {
            baldes[i] = new LinkedList<>();
        }

        // Distribui os elementos nos baldes
        for (int i = 0; i < A.length; i++) {
            int indiceBalde;
            if (max == min) {
                indiceBalde = 0;
            } else {
                indiceBalde = (int) (((long) (A[i] - min) * (numBaldes - 1)) / (max - min));
            }
            baldes[indiceBalde].add(A[i]);
        }

        // Ordena cada balde com Insertion Sort e concatena no vetor original
        int idx = 0;
        for (int i = 0; i < numBaldes; i++) {
            insertionSortLista(baldes[i]);
            for (int val : baldes[i]) {
                A[idx++] = val;
            }
        }
    }

    private static void insertionSortLista(LinkedList<Integer> lista) {
        for (int i = 1; i < lista.size(); i++) {
            int chave = lista.get(i);
            int j = i - 1;
            while (j >= 0 && lista.get(j) > chave) {
                j--;
            }
            lista.remove(i);
            lista.add(j + 1, chave);
        }
    }
}