import java.util.Random;
import java.util.function.Consumer;

/* Executa UMA configuração (algoritmo × tamanho × caso) para um intervalo de repetições e imprime um resultado por linha:
    REP;<repeticao>;<tempo_ns>;<OK|ERRO>
 
    Dados (idênticos para todos os algoritmos, pois dependem só de tamanho e caso):
    - ordenado   : 0, 1, ..., n-1
    - decrescente: n-1, ..., 1, 0
    - aleatorio  : n valores uniformes em [0, 1.000.000), semente fixa por tamanho
 
    Algoritmos de comparação recebem Integer[] e os lineares recebem int[], ambos com exatamente os mesmos valores.
    A cópia do vetor original e a verificação do resultado ficam fora da região cronometrada.
*/
public class ExecucaoFilho {

    public static final String[] ALGORITMOS_COMPARACAO =
            {"Bubble", "Insertion", "Selection", "Shell", "Heap", "Merge", "Quick"};
    public static final String[] ALGORITMOS_LINEARES = {"Counting", "Radix", "Bucket"};

    // Valores aleatórios em [0, LIMITE_ALEATORIO): amplitude fixa e adequada ao Counting Sort. 
    public static final int LIMITE_ALEATORIO = 1_000_000;
    private static final long SEMENTE_BASE = 20240601L;
    // Tamanho máximo do vetor usado no aquecimento da JVM. 
    private static final int TAMANHO_AQUECIMENTO = 5000;

    public static boolean ehLinear(String alg) {
        for (String a : ALGORITMOS_LINEARES) {
            if (a.equals(alg)) return true;
        }
        return false;
    }

    // Gera o vetor original (determinístico em função de n e caso). 
    public static int[] gerar(int n, String caso) {
        int[] v = new int[n];
        switch (caso) {
            case "ordenado":
                for (int i = 0; i < n; i++) v[i] = i;
                break;
            case "decrescente":
                for (int i = 0; i < n; i++) v[i] = n - 1 - i;
                break;
            case "aleatorio":
                Random rnd = new Random(SEMENTE_BASE + n);
                for (int i = 0; i < n; i++) v[i] = rnd.nextInt(LIMITE_ALEATORIO);
                break;
            default:
                throw new IllegalArgumentException("Caso desconhecido: " + caso);
        }
        return v;
    }

    private static Consumer<Integer[]> algoritmoComparacao(String alg) {
        switch (alg) {
            case "Bubble":    return a -> Bubble.sort(a, a.length);
            case "Insertion": return a -> Insertion.sort(a, a.length);
            case "Selection": return a -> Selection.sort(a, a.length);
            case "Shell":     return a -> Shell.sort(a, a.length);
            case "Heap":      return a -> Heap.sort(a, a.length);
            case "Merge":     return a -> Merge.sort(a, a.length);
            case "Quick":     return a -> Quick.sort(a, 0, a.length - 1);
            default: throw new IllegalArgumentException("Algoritmo desconhecido: " + alg);
        }
    }

    private static Consumer<int[]> algoritmoLinear(String alg) {
        switch (alg) {
            case "Counting": return Counting::sort;
            case "Radix":    return Radix::sort;
            case "Bucket":   return Bucket::sort; // sobrecarga int[]
            default: throw new IllegalArgumentException("Algoritmo desconhecido: " + alg);
        }
    }

    private static Integer[] boxear(int[] a) {
        Integer[] r = new Integer[a.length];
        for (int i = 0; i < a.length; i++) r[i] = a[i];
        return r;
    }

    private static long soma(int[] a) {
        long s = 0;
        for (int x : a) s += x;
        return s;
    }

    private static long soma(Integer[] a) {
        long s = 0;
        for (Integer x : a) s += x;
        return s;
    }

    private static boolean ordenado(int[] a) {
        for (int i = 1; i < a.length; i++) if (a[i - 1] > a[i]) return false;
        return true;
    }

    private static boolean ordenado(Integer[] a) {
        for (int i = 1; i < a.length; i++) if (a[i - 1] > a[i]) return false;
        return true;
    }

    public static void main(String[] args) {
        String alg = args[0];
        int n = Integer.parseInt(args[1]);
        String caso = args[2];
        int repIni = Integer.parseInt(args[3]);
        int repFim = Integer.parseInt(args[4]);
        int aquecimentos = Integer.parseInt(args[5]);

        int[] original = gerar(n, caso);
        long somaOriginal = soma(original);
        boolean linear = ehLinear(alg);

        // ---- Aquecimento (JIT): resultados descartados, nunca registrados ----
        int m = Math.min(n, TAMANHO_AQUECIMENTO);
        int[] amostra = new int[m];
        System.arraycopy(original, 0, amostra, 0, m);
        if (linear) {
            Consumer<int[]> f = algoritmoLinear(alg);
            for (int i = 0; i < aquecimentos; i++) f.accept(amostra.clone());
        } else {
            Consumer<Integer[]> f = algoritmoComparacao(alg);
            Integer[] amostraBox = boxear(amostra);
            for (int i = 0; i < aquecimentos; i++) f.accept(amostraBox.clone());
        }

        // ---- Repetições cronometradas ----
        if (linear) {
            Consumer<int[]> f = algoritmoLinear(alg);
            for (int rep = repIni; rep <= repFim; rep++) {
                int[] copia = original.clone();     // cópia: fora da medição
                System.gc();                        // reduz GC pendente: fora da medição
                long inicio = System.nanoTime();
                f.accept(copia);
                long fim = System.nanoTime();
                boolean ok = ordenado(copia) && soma(copia) == somaOriginal;
                emitir(rep, fim - inicio, ok);
            }
        } else {
            Consumer<Integer[]> f = algoritmoComparacao(alg);
            Integer[] originalBox = boxear(original); // boxing: fora da medição
            for (int rep = repIni; rep <= repFim; rep++) {
                Integer[] copia = originalBox.clone();
                System.gc();
                long inicio = System.nanoTime();
                f.accept(copia);
                long fim = System.nanoTime();
                boolean ok = ordenado(copia) && soma(copia) == somaOriginal;
                emitir(rep, fim - inicio, ok);
            }
        }
    }

    private static void emitir(int rep, long ns, boolean ok) {
        System.out.println("REP;" + rep + ";" + ns + ";" + (ok ? "OK" : "ERRO"));
        System.out.flush();
    }
}