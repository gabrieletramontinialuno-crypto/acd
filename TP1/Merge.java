import java.util.Arrays;

public class Merge {
    private Merge() {}

    // Recebe um array e o número total de elementos
    public static <T extends Comparable<T>> void sort(T[] a, int n) {
        // Se o array tem menos de 2 elementos, ele já está ordenado.
        if (n < 2) {
            return;
        }
        // Cria um array auxiliar do mesmo tamanho para ajudar na hora de juntar as partes.
        T[] aux = Arrays.copyOf(a, n);
        
        // Chama a função recursiva que fará o trabalho de divisão, passando do primeiro (0) ao último (n-1) índice.
        sort(a, aux, 0, n - 1);
    }

    // Função recursiva que divide o array e depois manda juntar.
    private static <T extends Comparable<T>> void sort(T[] a, T[] aux, int lo, int hi) {
        // Condição de parada: se o índice inicial for maior ou igual ao final, significa que reduzimos o pedaço a 1 ou 0 elementos.
        if (lo >= hi) {
            return;
        }
        
        // Encontra o meio exato do pedaço atual do array.
        int meio = lo + (hi - lo) / 2;
        
        // "Divide para conquistar": chama a si mesmo para ordenar a metade da esquerda.
        sort(a, aux, lo, meio);
        
        // Chama a si mesmo para ordenar a metade da direita.
        sort(a, aux, meio + 1, hi);
        
        // Agora que ambas as metades estão ordenadas, junta as duas de forma ordenada.
        intercalar(a, aux, lo, meio, hi);
    }

    // Intercala a[lo..meio] e a[meio+1..hi] (ambos ordenados)
    private static <T extends Comparable<T>> void intercalar(T[] a, T[] aux, int lo, int meio, int hi) {
        
        // Primeiro, copiamos os elementos do pedaço atual para o array auxiliar.
        // Faremos nossas comparações lendo do 'aux' e gravaremos o resultado ordenado de volta no 'a'
        for (int k = lo; k <= hi; k++) {
            aux[k] = a[k];
        }
        
        // 'i' é o ponteiro para o início da metade da esquerda
        int i = lo;
        // 'j' é o ponteiro para o início da metade da direita
        int j = meio + 1;
        
        // O laço percorre toda a extensão do pedaço atual para preencher o array original 'a'
        for (int k = lo; k <= hi; k++) {
            
            // Caso 1: Já usamos todos os elementos da metade da esquerda (i passou do meio)
            // Então, pegamos o que sobrou da direita.
            if (i > meio) {
                a[k] = aux[j++];
                
            // Caso 2: Já usamos todos os elementos da metade da direita (j passou do final)
            // Então, pegamos o que sobrou da esquerda
            } else if (j > hi) {
                a[k] = aux[i++];
                
            // Caso 3: Ambas as metades têm elementos. Comparamos qual é o menor
            // Se o elemento da direita (j) for menor que o da esquerda (i), pegamos o da direita
            } else if (Auxiliares.menor(aux[j], aux[i])) {
                a[k] = aux[j++]; 
                
            // Caso 4: Se o elemento da esquerda (i) for menor ou igual ao da direita, pegamos o da esquerda
            // Isso garante que a ordenação seja "estável" (elementos iguais mantêm a ordem original)
            } else {
                a[k] = aux[i++];
            }
        }
    }
}