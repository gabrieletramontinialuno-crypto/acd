public class Counting {
    // Define um limite de segurança para não estourar a memória caso a diferença 
    // entre o menor e o maior número do array seja absurda.
    public static final long MAX_AMPLITUDE_COUNTING = 100_000_000L;
    
    private Counting() {}

    public static void sort(int[] a) {
        int n = a.length;
        // Se o array tem 0 ou 1 elemento, já está ordenado.
        if (n < 2) {
            return;
        }
        
        // PASSO 1: Descobrir o menor e o maior valor do array.
        int min = a[0];
        int max = a[0];
        for (int i = 1; i < n; i++) {
            if (a[i] < min) min = a[i];
            if (a[i] > max) max = a[i];
        }
        
        // Calcula o tamanho do intervalo de valores (a amplitude).
        // Usar 'long' evita erros (overflow) caso os números sejam extremos.
        long amplitude = (long) max - min + 1; 
        
        // Se a amplitude for muito grande, o array de contagem não caberá na memória.
        if (amplitude > MAX_AMPLITUDE_COUNTING) {
            throw new IllegalArgumentException(
                    "Amplitude " + amplitude + " excede o limite do Counting Sort");
        }
        
        int k = (int) amplitude;
        
        // Cria o array que vai funcionar como nossos contadores.
        int[] cont = new int[k];
        
        // PASSO 2: Contar quantas vezes cada número aparece.
        // O truque "a[i] - min" permite que o array de contagem sempre comece no índice 0, mesmo que o menor número seja negativo ou um valor alto (ex: 50 a 60).
        for (int i = 0; i < n; i++) {
            cont[a[i] - min]++; 
        }
        
        // PASSO 3: Calcular as posições finais (Soma Prefixa).
        // Ao somar o contador atual com o anterior, transformamos a contagem simples na posição exata (índice) onde o número deverá ficar no array final.
        for (int v = 1; v < k; v++) {
            cont[v] += cont[v - 1]; 
        }
        
        // Array temporário que receberá os números já em ordem.
        int[] saida = new int[n];
        
        // PASSO 4: Posicionar os elementos no array de saída.
        // Varremos o array original de trás para frente (isso garante a estabilidade, mantendo a ordem original de números iguais).
        for (int i = n - 1; i >= 0; i--) {
            // Olha o contador para descobrir a vaga, diminui 1 da contagem (para a próxima vez que vir o mesmo número, ele ir para a vaga anterior) e guarda na saída.
            saida[--cont[a[i] - min]] = a[i];
        }
        
        // PASSO 5: Copiar o resultado ordenado de volta para o array original 'a'.
        System.arraycopy(saida, 0, a, 0, n);
    }
}