public class Bucket {
    private Bucket() {}

    public static void sort(double[] a) {
        int n = a.length;
        if (n < 2) {
            return; // Já está ordenado
        }
        
        // PASSO 1: Encontrar o menor e o maior valor para saber o intervalo total.
        double min = a[0];
        double max = a[0];
        for (int i = 0; i < n; i++) {
            double x = a[i];
            // Validações de segurança, pois o algoritmo usa matemática básica que não lida bem com "infinito" ou "não-números" (NaN).
            if (Double.isNaN(x) || Double.isInfinite(x)) {
                throw new IllegalArgumentException("Bucket Sort não aceita NaN/infinito");
            }
            if (x < min) min = x;
            if (x > max) max = x;
        }
        
        // Calcula a diferença entre o maior e o menor (amplitude).
        double amplitude = max - min;
        if (Double.isInfinite(amplitude)) {
            throw new IllegalArgumentException("Amplitude de valores grande demais");
        }
        if (amplitude == 0.0) {
            return; // Se a diferença é zero, todos os números são iguais.
        }
        
        // PASSO 2: Preparar os baldes.
        // Teremos 'n' baldes. Os arrays abaixo controlam onde cada balde começa.
        int[] inicio = new int[n + 1];
        int[] balde = new int[n]; // Guarda a qual balde cada elemento pertence.
        
        for (int i = 0; i < n; i++) {
            // Calcula matematicamente o índice do balde apropriado para o valor atual.
            // Valores menores vão para os primeiros baldes, maiores para os últimos.
            int b = (int) ((a[i] - min) / amplitude * n);
            
            // Proteção caso o valor seja exatamente igual ao 'max' (evita estourar o índice).
            if (b >= n) b = n - 1; 
            
            balde[i] = b; // Registra o balde do elemento.
            inicio[b + 1]++; // Conta quantos elementos cairão neste balde.
        }
        
        // Transformamos as contagens em posições (índices) exatas usando soma prefixa.
        for (int b = 0; b < n; b++) {
            inicio[b + 1] += inicio[b];
        }
        
        // PASSO 3: Distribuir os elementos nos baldes.
        double[] tmp = new double[n]; // Array temporário que receberá os grupos.
        int[] prox = new int[n]; // Controla a próxima vaga livre dentro de cada balde.
        System.arraycopy(inicio, 0, prox, 0, n);
        
        for (int i = 0; i < n; i++) {
            // Coloca o elemento na vaga certa do seu balde no array temporário.
            tmp[prox[balde[i]]++] = a[i]; 
        }
        
        // PASSO 4: Ordenar cada balde individualmente.
        for (int b = 0; b < n; b++) {
            // Usa o Insertion Sort (bom para listas pequenas) para ordenar apenas 
            // o pedaço do array que corresponde ao balde atual.
            insertionSort(tmp, inicio[b], inicio[b + 1] - 1);
        }
        
        // PASSO 5: Copiar os dados já completamente ordenados de volta ao array original.
        System.arraycopy(tmp, 0, a, 0, n);
    }

    /**
     * Versão do algoritmo para números inteiros. 
     * A lógica é exatamente a mesma da versão acima, mas adaptada para 
     * evitar estouro de limite de memória (overflow) usando o tipo 'long' nas contas.
     */
    public static void sort(int[] a) {
        int n = a.length;
        if (n < 2) {
            return;
        }
        int min = a[0];
        int max = a[0];
        for (int i = 1; i < n; i++) {
            if (a[i] < min) min = a[i];
            if (a[i] > max) max = a[i];
        }
        if (min == max) {
            return;
        }
        long amplitude = (long) max - min + 1; 
        int[] inicio = new int[n + 1];
        int[] balde = new int[n];
        for (int i = 0; i < n; i++) {
            // A fórmula muda ligeiramente para lidar com inteiros sem perder precisão.
            int b = (int) ((((long) a[i] - min) * n) / amplitude);
            balde[i] = b;
            inicio[b + 1]++;
        }
        for (int b = 0; b < n; b++) {
            inicio[b + 1] += inicio[b];
        }
        int[] tmp = new int[n];
        int[] prox = new int[n];
        System.arraycopy(inicio, 0, prox, 0, n);
        for (int i = 0; i < n; i++) {
            tmp[prox[balde[i]]++] = a[i];
        }
        for (int b = 0; b < n; b++) {
            insertionSort(tmp, inicio[b], inicio[b + 1] - 1);
        }
        System.arraycopy(tmp, 0, a, 0, n);
    }

    /** 
     * Algoritmo de apoio: Insertion Sort.
     * Como os baldes geralmente contêm poucos elementos e já estão quase no lugar certo 
     * (separados por faixa de valor), o Insertion Sort é extremamente rápido aqui.
     */
    private static void insertionSort(double[] v, int lo, int hi) {
        for (int i = lo + 1; i <= hi; i++) {
            double chave = v[i];
            int j = i - 1;
            while (j >= lo && v[j] > chave) {
                v[j + 1] = v[j];
                j--;
            }
            v[j + 1] = chave;
        }
    }

    // A mesma função de apoio, mas para baldes de números inteiros.
    private static void insertionSort(int[] v, int lo, int hi) {
        for (int i = lo + 1; i <= hi; i++) {
            int chave = v[i];
            int j = i - 1;
            while (j >= lo && v[j] > chave) {
                v[j + 1] = v[j];
                j--;
            }
            v[j + 1] = chave;
        }
    }
}