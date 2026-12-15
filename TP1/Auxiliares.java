public class Auxiliares {
    // Troca a[i] e a[j]
    public static <T> void trocar(T[] a, int i, int j) {
        T tmp = a[i];
        a[i] = a[j];
        a[j] = tmp;
    }

    // Retorna true se x < y segundo a ordem natural
    public static <T extends Comparable<T>> boolean menor(T x, T y) {
        return x.compareTo(y) < 0;
    }
}