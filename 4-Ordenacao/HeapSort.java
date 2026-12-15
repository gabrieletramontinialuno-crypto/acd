/* Alunas: Gabriele Tramontini e Júlia Ribeiro */
public class HeapSort{
    public static void maxHeap(int[] A, int n, int i){
        // Iterativo
        while(true){
            int pai = i;
            int esq = 2 * i + 1;
            int dir = 2 * i + 2;
            
            if(esq < n && A[esq] > A[pai]) pai = esq;
            if(dir < n && A[dir] > A[pai]) pai = dir;
            
            if(pai == i) break;
            int temp = A[i];
            A[i] = A[pai];
            A[pai] = temp;
            i = pai;
        }    
    }

    public static void constroiMaxHeap(int[] A, int n) {
        for (int i = (n / 2) - 1; i >= 0; i--) {
            maxHeap(A, n, i);
        }

    }

    public static void sort(int[] A) {
        int n = A.length;
        constroiMaxHeap(A, n);

        for (int i = n - 1; i >= 1; i--) {
            int temp = A[0];
            A[0] = A[i];
            A[i] = temp;
            maxHeap(A, i, 0);
        }
    }
}