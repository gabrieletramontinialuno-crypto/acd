public class Radix {
    private Radix() {}

    public static void sort(int[] a) {
        int n = a.length;
        // Se o array tem menos de 2 elementos, já está ordenado.
        if (n < 2) {
            return;
        }
        
        // Em vez de criar um array novo a cada rodada, criamos apenas um array auxiliar ('destino').
        // Vamos alternar os papéis entre 'origem' e 'destino' (ping-pong) para economizar memória.
        int[] origem = a;
        int[] destino = new int[n];
        
        // Um número inteiro em Java tem 32 bits. O laço avança de 8 em 8 bits por vez.
        // Ou seja, fará 4 rodadas (deslocamento = 0, 8, 16, 24).
        for (int deslocamento = 0; deslocamento < 32; deslocamento += 8) {
            
            // Cria os contadores para os 256 valores possíveis de um pedaço de 8 bits (0 a 255).
            // O tamanho 257 é um truque de programação para facilitar o cálculo das posições depois.
            int[] cont = new int[257];
            
            // PASSO 1: Conta a frequência de cada "dígito" (o pedaço de 8 bits atual).
            for (int i = 0; i < n; i++) {
                cont[digito(origem[i], deslocamento) + 1]++;
            }
            
            // PASSO 2: Soma prefixa para determinar a posição inicial de cada bloco de dígitos.
            for (int d = 0; d < 256; d++) {
                cont[d + 1] += cont[d]; 
            }
            
            // PASSO 3: Distribui os números no array 'destino' usando as posições calculadas.
            // Como varremos da esquerda para a direita, elementos com o mesmo dígito mantêm 
            // a ordem em que apareceram (estabilidade), o que é essencial para o Radix Sort funcionar.
            for (int i = 0; i < n; i++) { 
                destino[cont[digito(origem[i], deslocamento)]++] = origem[i];
            }
            
            // PASSO 4: Inverte os arrays. O 'destino' ordenado nesta rodada vira a 'origem' da próxima.
            int[] t = origem;
            origem = destino;
            destino = t;
        }
        
        // Como fizemos exatamente 4 rodadas (número par), a variável 'origem' terminou 
        // apontando para o array original 'a' novamente. A ordenação está concluída diretamente nele.
    }

    /** 
     * Extrai o pedaço de 8 bits (0 a 255) que estamos analisando na rodada atual.
     */
    private static int digito(int x, int deslocamento) {
        // O "^ Integer.MIN_VALUE" inverte o bit de sinal do número.
        // Isso é necessário porque o computador armazena números negativos de um jeito 
        // que os faria parecer maiores que os positivos se olhássemos apenas os bits crus.
        // Com essa inversão, os números negativos vão corretamente para o início da fila.
        // O ">>>" move os bits para a posição certa e o "& 0xFF" recorta apenas os 8 bits de interesse.
        return ((x ^ Integer.MIN_VALUE) >>> deslocamento) & 0xFF;
    }
}