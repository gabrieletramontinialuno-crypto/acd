import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

// Testes de corretude dos dez algoritmos (código de saída 1 se algum teste falhar)

public class TestesOrdenacao {

    private static int total = 0;
    private static int falhas = 0;

    // ---------------- Interfaces para tratar algoritmos de forma uniforme ----------------
    interface OrdInteger { void ordenar(Integer[] a); }
    interface OrdInt { void ordenar(int[] a); }
    interface OrdDouble { void ordenar(double[] a); }

    // Registro com chave e identificador, para testar estabilidade.
    static class Par implements Comparable<Par> {
        final int chave;
        final int id;
        Par(int chave, int id) { this.chave = chave; this.id = id; }
        @Override public int compareTo(Par o) { return Integer.compare(chave, o.chave); }
    }

    // ---------------- Dados de teste ----------------
    // Vetores de 0 a 15 elementos, tamanhos pares e ímpares.
    static List<int[]> casosInt(boolean comNegativos) {
        List<int[]> c = new ArrayList<>();
        c.add(new int[] {}); 
        c.add(new int[] {7});
        c.add(new int[] {2, 1});                                               
        c.add(new int[] {1, 2, 3});                                            
        c.add(new int[] {1, 2, 3, 4, 5, 6, 7, 8, 9, 10});                      
        c.add(new int[] {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13});           
        c.add(new int[] {10, 9, 8, 7, 6, 5, 4, 3, 2, 1});                       
        c.add(new int[] {15, 14, 13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1});   
        c.add(new int[] {9, 3, 14, 1, 12, 7, 5, 11, 2, 8, 15, 4});             
        c.add(new int[] {6, 13, 2, 10, 4, 15, 1, 9, 12, 3, 8, 14, 5, 7, 11});   
        c.add(new int[] {4, 2, 4, 1, 2, 4, 3, 1, 2, 4, 3});                     
        c.add(new int[] {5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5});                  
        c.add(new int[] {1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 1});             
        c.add(new int[] {0, 0, 0, 1, 0, 0, 0, 0, 0, 0});                        
        c.add(new int[] {2, 1, 3, 3, 3, 1, 2, 2, 3, 1, 2, 3, 1, 1});         
        c.add(new int[] {1, 2, 3, 4, 5, 6, 7, 8, 0, 10, 11, 12});              
        c.add(new int[] {2, 3, 4, 5, 6, 7, 8, 9, 10, 1, 11});                  
        c.add(new int[] {100, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12});             
        c.add(new int[] {1, 5, 9, 13, 14, 10, 6, 2, 3, 7, 11, 15, 12, 8, 4});
        if (comNegativos) {
            c.add(new int[] {-3, -1, -2, 0, 2, 1, -5, 4, -4, 3, 0});  // negativos e zero, n=11
            c.add(new int[] {-5, -4, -3, -2, -1, 0, 1, 2, 3, 4, 5, 6}); // crescente com negativos
            c.add(new int[] {5, 4, 3, 2, 1, 0, -1, -2, -3, -4, -5}); // decrescente com negativos
            c.add(new int[] {-2, -2, 0, 0, -2, 3, 3, -2, 0, 3, -2, 0});  // repetidos com negativos
            c.add(new int[] {Integer.MAX_VALUE, Integer.MIN_VALUE, 0, -1, 1, Integer.MAX_VALUE, Integer.MIN_VALUE, 7});  // extremos do int
        }
        return c;
    }

    static List<double[]> casosDouble() {
        List<double[]> c = new ArrayList<>();
        c.add(new double[] {});
        c.add(new double[] {0.5});
        c.add(new double[] {3.0, -1.5});
        c.add(new double[] {0.9, 0.1, 0.5, 0.3, 0.7, 0.2, 0.8, 0.6, 0.4, 0.0, 1.0});
        c.add(new double[] {0.1, 0.2, 0.3, 0.4, 0.5, 0.6, 0.7, 0.8, 0.9, 1.0});
        c.add(new double[] {1.0, 0.9, 0.8, 0.7, 0.6, 0.5, 0.4, 0.3, 0.2, 0.1, 0.0, -0.1, -0.2});
        c.add(new double[] {0.5, 0.5, 0.2, 0.2, 0.5, 0.9, 0.9, 0.2, 0.5, 0.9, 0.2, 0.9});
        c.add(new double[] {-2.5, 3.75, 0.0, -0.5, 100.25, -100.5, 7.0, 7.0, 0.0, 1e-9, -1e-9, 42.0});
        c.add(new double[] {2.0, 2.0, 2.0, 2.0, 2.0});
        c.add(new double[] {1e300, -1e300, 0.0, 5.0}); // amplitude 2e300 (finita)
        c.add(new double[] {0.0, 1e-300, 1e-300, 0.0, 1e-310}); // valores subnormais
        return c;
    }

    // ---------------- Verificação independente ----------------
    static boolean ordenado(int[] a) {
        for (int i = 1; i < a.length; i++) if (a[i - 1] > a[i]) return false;
        return true;
    }

    static boolean ordenado(double[] a) {
        for (int i = 1; i < a.length; i++) if (a[i - 1] > a[i]) return false;
        return true;
    }

    static boolean ordenado(Integer[] a) {
        for (int i = 1; i < a.length; i++) if (a[i - 1] > a[i]) return false;
        return true;
    }

    // Mesmo multiconjunto: contagem de ocorrências idêntica nos dois vetores.
    static boolean mesmosElementos(int[] x, int[] y) {
        if (x.length != y.length) return false;
        Map<Integer, Integer> cont = new HashMap<>();
        for (int v : x) cont.merge(v, 1, Integer::sum);
        for (int v : y) {
            Integer c = cont.get(v);
            if (c == null || c == 0) return false;
            cont.put(v, c - 1);
        }
        return true;
    }

    static boolean mesmosElementos(double[] x, double[] y) {
        if (x.length != y.length) return false;
        Map<Double, Integer> cont = new HashMap<>();
        for (double v : x) cont.merge(v, 1, Integer::sum);
        for (double v : y) {
            Integer c = cont.get(v);
            if (c == null || c == 0) return false;
            cont.put(v, c - 1);
        }
        return true;
    }

    static Integer[] box(int[] a) {
        Integer[] r = new Integer[a.length];
        for (int i = 0; i < a.length; i++) r[i] = a[i];
        return r;
    }

    static int[] unbox(Integer[] a) {
        int[] r = new int[a.length];
        for (int i = 0; i < a.length; i++) r[i] = a[i];
        return r;
    }

    static void verificar(boolean ok, String descricao) {
        total++;
        if (!ok) {
            falhas++;
            System.out.println("FALHA: " + descricao);
        }
    }

    // ---------------- Testes ----------------
    static void testarComparacao(String nome, OrdInteger alg) {
        int antes = falhas;
        for (int[] caso : casosInt(true)) {
            Integer[] a = box(caso);
            alg.ordenar(a);
            int[] r = unbox(a);
            verificar(ordenado(r) && mesmosElementos(caso, r),
                    nome + " com " + java.util.Arrays.toString(caso));
        }
        // aleatórios de tamanhos 0..40 (pares e ímpares), valores com repetição e negativos
        Random rnd = new Random(12345);
        for (int n = 0; n <= 40; n++) {
            for (int rep = 0; rep < 20; rep++) {
                int[] caso = new int[n];
                for (int i = 0; i < n; i++) caso[i] = rnd.nextInt(21) - 10;
                Integer[] a = box(caso);
                alg.ordenar(a);
                int[] r = unbox(a);
                verificar(ordenado(r) && mesmosElementos(caso, r), nome + " aleatório n=" + n);
            }
        }
        // Tipo não numérico: Strings
        String[] s = {"uva", "banana", "maçã", "abacaxi", "banana", "caju", "figo"};
        OrdString.aplicar(nome, s);
        System.out.println(String.format("  %-14s %s", nome, falhas == antes ? "OK" : "COM FALHAS"));
    }

    // Aplica o algoritmo por nome a um String[] (verifica a genericidade com Comparable).
    static class OrdString {
        static void aplicar(String nome, String[] original) {
            String[] a = original.clone();
            int n = a.length;
            switch (nome) {
                case "Bubble": Bubble.sort(a, n); break;
                case "Insertion": Insertion.sort(a, n); break;
                case "Selection": Selection.sort(a, n); break;
                case "Shell": Shell.sort(a, n); break;
                case "Heap": Heap.sort(a, n); break;
                case "Merge": Merge.sort(a, n); break;
                default: Quick.sort(a, 0, n - 1);
            }
            boolean ok = true;
            for (int i = 1; i < n; i++) if (a[i - 1].compareTo(a[i]) > 0) ok = false;
            verificar(ok, nome + " com Strings");
        }
    }

    // Estabilidade: elementos de chaves iguais devem manter a ordem relativa de entrada.
    static void testarEstabilidade(String nome, boolean esperadoEstavel, java.util.function.Consumer<Par[]> alg) {
        Random rnd = new Random(7);
        boolean sempreEstavel = true;
        for (int t = 0; t < 300; t++) {
            int n = 5 + rnd.nextInt(30);
            Par[] a = new Par[n];
            for (int i = 0; i < n; i++) a[i] = new Par(rnd.nextInt(4), i);
            alg.accept(a);
            for (int i = 1; i < n; i++) {
                if (a[i - 1].chave > a[i].chave) {
                    verificar(false, nome + " não ordenou Pares");
                    return;
                }
                if (a[i - 1].chave == a[i].chave && a[i - 1].id > a[i].id) sempreEstavel = false;
            }
        }
        if (esperadoEstavel) {
            verificar(sempreEstavel, nome + " deveria ser estável");
        }
        System.out.println(String.format("  %-14s estável observado: %s (esperado: %s)",
                nome, sempreEstavel, esperadoEstavel));
    }

    static void testarLinear(String nome, OrdInt alg, boolean comNegativos) {
        int antes = falhas;
        for (int[] caso : casosInt(comNegativos)) {
            int[] a = caso.clone();
            alg.ordenar(a);
            verificar(ordenado(a) && mesmosElementos(caso, a),
                    nome + " com " + java.util.Arrays.toString(caso));
        }
        Random rnd = new Random(999);
        for (int n = 0; n <= 40; n++) {
            for (int rep = 0; rep < 20; rep++) {
                int[] caso = new int[n];
                for (int i = 0; i < n; i++) caso[i] = rnd.nextInt(21) - 10;
                int[] a = caso.clone();
                alg.ordenar(a);
                verificar(ordenado(a) && mesmosElementos(caso, a), nome + " aleatório n=" + n);
            }
        }
        System.out.println(String.format("  %-14s %s", nome, falhas == antes ? "OK" : "COM FALHAS"));
    }

    static void testarBucketDouble() {
        int antes = falhas;
        OrdDouble alg = Bucket::sort;
        for (double[] caso : casosDouble()) {
            double[] a = caso.clone();
            alg.ordenar(a);
            verificar(ordenado(a) && mesmosElementos(caso, a),
                    "Bucket(double) com " + java.util.Arrays.toString(caso));
        }
        Random rnd = new Random(31);
        for (int n = 0; n <= 40; n++) {
            for (int rep = 0; rep < 20; rep++) {
                double[] caso = new double[n];
                for (int i = 0; i < n; i++) caso[i] = rnd.nextDouble() * 200 - 100;
                double[] a = caso.clone();
                alg.ordenar(a);
                verificar(ordenado(a) && mesmosElementos(caso, a), "Bucket(double) aleatório n=" + n);
            }
        }
        System.out.println(String.format("  %-14s %s", "Bucket(double)", falhas == antes ? "OK" : "COM FALHAS"));
    }

    static void testarRestricoes() {
        // Counting Sort: amplitude acima do limite deve ser rejeitada (e não corromper memória)
        boolean lancou = false;
        try {
            Counting.sort(new int[] {Integer.MIN_VALUE, Integer.MAX_VALUE, 0});
        } catch (IllegalArgumentException e) {
            lancou = true;
        }
        verificar(lancou, "Counting deve rejeitar amplitude enorme");

        // Bucket Sort(double): NaN, infinito e amplitude infinita são rejeitados
        double[][] invalidos = {
            {1.0, Double.NaN, 2.0},
            {1.0, Double.POSITIVE_INFINITY},
            {-1.7e308, 1.7e308}
        };
        for (double[] inv : invalidos) {
            boolean lanc = false;
            try {
                Bucket.sort(inv);
            } catch (IllegalArgumentException e) {
                lanc = true;
            }
            verificar(lanc, "Bucket(double) deve rejeitar " + java.util.Arrays.toString(inv));
        }

        // Ordenar apenas parte do vetor: bubblesort(a, n) não deve tocar a[n..]
        Integer[] p = {5, 4, 3, 2, 1, 0, -1};
        Heap.sort(p, 5);
        verificar(p[0] == 1 && p[1] == 2 && p[2] == 3 && p[3] == 4 && p[4] == 5 && p[5] == 0 && p[6] == -1,
                "heapsort(a, n) deve ordenar só a[0..n-1]");
        Integer[] q = {9, 8, 7, 6, 5, 4, 3};
        Quick.sort(q, 1, 4);
        verificar(q[0] == 9 && q[1] == 5 && q[2] == 6 && q[3] == 7 && q[4] == 8 && q[5] == 4 && q[6] == 3,
                "quicksort(a, lo, hi) deve ordenar só a[lo..hi]");
        System.out.println("  Restrições e sub-intervalos verificados.");
    }

    // Casos que costumam expor erros de pivô/limites no Quick Sort.
    static void testarQuickCasosEspeciais() {
        int[][] tamanhos = {{2000}, {2001}};
        for (int[] t : tamanhos) {
            int n = t[0];
            Integer[] cresc = new Integer[n], decr = new Integer[n], iguais = new Integer[n];
            for (int i = 0; i < n; i++) { cresc[i] = i; decr[i] = n - i; iguais[i] = 3; }
            Quick.sort(cresc);
            Quick.sort(decr);
            Quick.sort(iguais);
            verificar(ordenado(cresc) && ordenado(decr) && ordenado(iguais),
                    "quicksort em crescente/decrescente/iguais n=" + n);
        }
        System.out.println("  Quick: crescente, decrescente e iguais (n=2000/2001) OK");
    }

    public static void main(String[] args) {
        System.out.println("== Algoritmos baseados em comparação (Integer[]) ==");
        testarComparacao("Bubble", a -> Bubble.sort(a, a.length));
        testarComparacao("Insertion", a -> Insertion.sort(a, a.length));
        testarComparacao("Selection", a -> Selection.sort(a, a.length));
        testarComparacao("Shell", a -> Shell.sort(a, a.length));
        testarComparacao("Heap", a -> Heap.sort(a, a.length));
        testarComparacao("Merge", a -> Merge.sort(a, a.length));
        testarComparacao("Quick", a -> Quick.sort(a, 0, a.length - 1));

        System.out.println("== Estabilidade observada ==");
        testarEstabilidade("Bubble", true, a -> Bubble.sort(a, a.length));
        testarEstabilidade("Insertion", true, a -> Insertion.sort(a, a.length));
        testarEstabilidade("Merge", true, a -> Merge.sort(a, a.length));
        testarEstabilidade("Selection", false, a -> Selection.sort(a, a.length));
        testarEstabilidade("Shell", false, a -> Shell.sort(a, a.length));
        testarEstabilidade("Heap", false, a -> Heap.sort(a, a.length));
        testarEstabilidade("Quick", false, a -> Quick.sort(a));

        System.out.println("== Algoritmos lineares ==");
        // Counting: amplitude pequena => aceita negativos; 
        // o caso com extremos do int fica de fora (amplitude 2^32 > limite) e é testado como rejeição.
        testarLinear("Counting", Counting::sort, false);
        testarCountingNegativos();
        testarLinear("Radix", Radix::sort, true);
        testarLinear("Bucket(int)", Bucket::sort, true);
        testarBucketDouble();

        System.out.println("== Casos especiais ==");
        testarRestricoes();
        testarQuickCasosEspeciais();

        System.out.println("\nTestes: " + total + " | Falhas: " + falhas);
        System.out.println(falhas == 0 ? "TODOS OS TESTES PASSARAM" : "HÁ FALHAS");
        if (falhas != 0) System.exit(1);
    }

    // Counting Sort com negativos e zero, dentro da amplitude permitida.
    static void testarCountingNegativos() {
        int[][] casos = {
            {-3, -1, -2, 0, 2, 1, -5, 4, -4, 3, 0},
            {-5, -4, -3, -2, -1, 0, 1, 2, 3, 4, 5, 6},
            {5, 4, 3, 2, 1, 0, -1, -2, -3, -4, -5},
            {-2, -2, 0, 0, -2, 3, 3, -2, 0, 3, -2, 0},
            {-1000000, 1000000, 0, -1000000, 999999}
        };
        for (int[] c : casos) {
            int[] a = c.clone();
            Counting.sort(a);
            verificar(ordenado(a) && mesmosElementos(c, a),
                    "Counting (negativos) com " + java.util.Arrays.toString(c));
        }
        System.out.println("  Counting (negativos e zero, amplitude pequena) OK");
    }
}