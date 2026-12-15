import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        int[] original = {38, 27, 43, 3, 9, 82, 10};
        System.out.println("Vetor Original: " + Arrays.toString(original));

        // Teste ShakeSort
        int[] v1 = original.clone();
        ShakeSort.sort(v1);
        System.out.println("ShakeSort: " + Arrays.toString(v1));

        // Teste HeapSort
        int[] v2 = original.clone();
        HeapSort.sort(v2);
        System.out.println("HeapSort (Iterativo): " + Arrays.toString(v2));

        // Teste QuickSort
        int[] v3 = original.clone();
        QuickSort.sort(v3, 0, v3.length - 1);
        System.out.println("QuickSort (Mediana de 3): " + Arrays.toString(v3));

        // Teste BucketSort
        int[] v4 = original.clone();
        BucketSort.sort(v4);
        System.out.println("BucketSort: " + Arrays.toString(v4));
    }
}