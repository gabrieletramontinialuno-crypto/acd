public class Quick {
    private Quick() {}

    // Ponto de entrada do algoritmo. Inicia a ordenação considerando todo o array (do índice 0 ao último). 
    public static <T extends Comparable<T>> void sort(T[] a) {
        sort(a, 0, a.length - 1);
    }

    // Função que gerencia as divisões do array.
    public static <T extends Comparable<T>> void sort(T[] a, int lo, int hi) {
        
        // Em vez de chamar a recursão para as duas metades (o que poderia sobrecarregar a memória em arrays gigantes),
        // este código usa um laço 'while' para continuar o processo enquanto o pedaço atual for válido.
        while (lo < hi) {
            
            // O 'particionar' faz o trabalho pesado: escolhe um pivô, joga menores para a esquerda,
            // maiores para a direita e devolve o índice 'p' onde a separação ocorreu.
            int p = particionar(a, lo, hi); 
            
            // Aqui está uma otimização importante (Recursão de Cauda):
            // Comparamos o tamanho do pedaço da esquerda com o pedaço da direita.
            if (p - lo < hi - p) {
                // Se o lado esquerdo for menor, usamos a recursão apenas para ele.
                sort(a, lo, p);
                
                // O lado direito, que é maior, será processado na próxima volta do 'while', 
                // apenas atualizando o início ('lo') para começar depois do ponto de separação.
                lo = p + 1;
            } else {
                // Se o lado direito for menor, usamos a recursão para ele.
                sort(a, p + 1, hi);
                
                // E o lado esquerdo será resolvido na próxima volta do 'while'.
                hi = p;
            }
        }
    }

    // Função que reorganiza os elementos ao redor de um pivô (Técnica de Partição de Hoare).
    private static <T extends Comparable<T>> int particionar(T[] a, int lo, int hi) {
        int meio = lo + (hi - lo) / 2;
        
        // --- INÍCIO DA ESCOLHA DO PIVÔ (Mediana de Três) ---
        // O Quick Sort perde muita velocidade se o pivô escolhido for o menor ou o maior elemento de todos.
        // Para evitar isso, olhamos para três pontos: o início (lo), o meio e o fim (hi).
        // Estas três linhas "if" apenas ordenam esses três elementos entre si.
        if (Auxiliares.menor(a[meio], a[lo])) Auxiliares.trocar(a, meio, lo);
        if (Auxiliares.menor(a[hi], a[lo])) Auxiliares.trocar(a, hi, lo);
        if (Auxiliares.menor(a[hi], a[meio])) Auxiliares.trocar(a, hi, meio);
        
        // Agora sabemos que a[meio] guarda um valor intermediário (a mediana).
        // Trocamos ele com o a[lo] (o início) para que ele atue como nosso pivô no resto do código.
        Auxiliares.trocar(a, lo, meio); 
        T pivo = a[lo];
        // --- FIM DA ESCOLHA DO PIVÔ ---

        // Preparamos dois "ponteiros". O 'i' vai caminhar da esquerda para a direita.
        int i = lo - 1;
        // O 'j' vai caminhar da direita para a esquerda.
        int j = hi + 1;
        
        while (true) {
            
            // O ponteiro 'i' avança até encontrar um elemento que seja MAIOR ou IGUAL ao pivô
            // (ou seja, um elemento que está do lado errado).
            do { i++; } while (Auxiliares.menor(a[i], pivo));
            
            // O ponteiro 'j' avança (para trás) até encontrar um elemento que seja MENOR ou IGUAL ao pivô
            // (outro que está do lado errado).
            do { j--; } while (Auxiliares.menor(pivo, a[j]));
            
            // Se os ponteiros se cruzarem (ou seja, i passou ou alcançou j), terminamos a separação.
            // Retornamos 'j', que é a fronteira final da partição atual.
            if (i >= j) {
                return j;
            }
            
            // Se os ponteiros não se cruzaram, achamos dois elementos do lado errado.
            // Trocamos um pelo outro e continuamos a busca nas próximas rodadas do laço.
            Auxiliares.trocar(a, i, j);
        }
    }
}