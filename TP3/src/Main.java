// Grupo 2: Gabriele Tramontini e Júlia Ribeiro

import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Scanner;
import java.util.Set;

public class Main {
    private static final String LINHA = "============================================================";
    private static final String SEPARADOR = "------------------------------------------------------------";

    // A estrutura de dados central da aplicação
    private final Trie trie = new Trie();

    // Leitor do teclado
    private final Scanner entrada = new Scanner(System.in);

    // Responsável pela carga do arquivo
    private final DicionarioLoader loader = new DicionarioLoader();

    // Contadores de alterações feitas durante a sessão (apenas em memória)
    private int adicionadasNaSessao = 0;
    private int removidasNaSessao = 0;

    public static void main(String[] args) {
        new Main().executar(args);
    }


    //  LOOP PRINCIPAL
    private void executar(String[] args) {
        System.out.println(LINHA);
        System.out.println("   VERIFICADOR ORTOGRÁFICO (INGLÊS) - ÁRVORE TRIE (R = 26)");
        System.out.println(LINHA);

        carregarDicionario(args);

        boolean rodando = true;
        while (rodando) {
            exibirMenu();
            String opcao = lerLinha("Escolha uma opção: ");
            if (opcao == null) {      
                break;
            }
            System.out.println();

            switch (opcao.trim()) {
                case "1": verificarPalavra(); break;
                case "2": verificarFrase(); break;
                case "3": adicionarPalavra(); break;
                case "4": removerPalavra(); break;
                case "5": exibirEstatisticas(); break;
                case "6": rodando = false; break;
                default:
                    System.out.println("[!] Opção inválida. Digite um número de 1 a 6.");
            }
        }
        System.out.println("Encerrando o verificador...");
    }


    //  CARGA INICIAL
    private void carregarDicionario(String[] args) {
        Path arquivo = DicionarioLoader.localizarArquivo(args);

        if (arquivo == null) {
            System.out.println("[AVISO] Nenhum arquivo de dicionário encontrado (words.txt).");
            System.out.println("        O programa iniciará com o dicionário VAZIO.");
            System.out.println("        Use a opção 3 para adicionar palavras manualmente.");
            return;
        }

        System.out.println("Carregando dicionário: " + arquivo.toAbsolutePath());
        try {
            loader.carregar(arquivo, trie);
            System.out.println("[OK] Dicionário carregado com sucesso!");
            System.out.printf("     Linhas lidas ............: %,d%n", loader.getLinhasLidas());
            System.out.printf("     Palavras carregadas .....: %,d%n", trie.tamanho());
            System.out.printf("     Duplicadas (ignoradas) ..: %,d%n", loader.getDuplicadas());
            System.out.printf("     Inválidas (descartadas) .: %,d%n", loader.getDescartadas());
            System.out.printf("     Tempo de carga ..........: %,d ms%n", loader.getTempoMs());
        } catch (IOException e) {
            System.out.println("[ERRO] Falha ao ler o arquivo: " + e.getMessage());
        }
    }

    private void exibirMenu() {
        System.out.println();
        System.out.println(SEPARADOR);
        System.out.println(" MENU PRINCIPAL");
        System.out.println(SEPARADOR);
        System.out.println(" 1. Verificar uma palavra");
        System.out.println(" 2. Verificar uma frase completa");
        System.out.println(" 3. Adicionar uma nova palavra ao dicionário");
        System.out.println(" 4. Remover uma palavra do dicionário");
        System.out.println(" 5. Exibir estatísticas");
        System.out.println(" 6. Sair");
        System.out.println(SEPARADOR);
    }


    //  OPÇÃO 1 - VERIFICAR UMA PALAVRA
    private void verificarPalavra() {
        String texto = lerLinha("Digite a palavra: ");
        if (texto == null) return;

        String chave = Trie.normalizar(texto);
        if (chave.isEmpty()) {
            System.out.println("[!] Entrada inválida: não contém letras de a-z.");
            return;
        }
        if (!chave.equals(texto.trim())) {
            System.out.println("    Forma normalizada: \"" + chave + "\"");
        }

        // Mede o tempo da busca para evidenciar que ela é muito rápida (O(L))
        long inicio = System.nanoTime();
        boolean existe = trie.contem(chave);
        long duracao = System.nanoTime() - inicio;

        if (existe) {
            System.out.println("[OK] \"" + chave + "\" está escrita CORRETAMENTE.");
        } else {
            System.out.println("[X]  \"" + chave + "\" NÃO foi encontrada (possível erro ortográfico).");
            explicarFalha(chave);
        }

        // Nós visitados = raiz + 1 nó por caractere encontrado no caminho
        int visitados = trie.profundidadeAlcancada(chave) + 1;
        System.out.printf("     Comprimento L = %d | nós visitados = %d | tempo: %.3f µs%n",
                chave.length(), visitados, duracao / 1000.0);
    }

    
    // Explicação do por que a palavra não foi encontrada:
    // (a) o caminho foi interrompido em algum caractere (link nulo); ou
    // (b) o caminho existe, mas o último nó não está marcado como fim de palavra (a entrada é apenas PREFIXO de outras palavras).
    private void explicarFalha(String chave) {
        int alcancado = trie.profundidadeAlcancada(chave);
        if (alcancado == chave.length()) {
            System.out.println("     Motivo: o caminho \"" + chave + "\" existe na Trie, mas o último nó");
            System.out.println("     NÃO está marcado como fim de palavra (é só um prefixo de outras).");
        } else {
            System.out.println("     Motivo: a busca percorreu \"" + chave.substring(0, alcancado)
                    + "\" e parou no caractere '" + chave.charAt(alcancado)
                    + "' (posição " + (alcancado + 1) + "): link nulo.");
        }
    }


    //  OPÇÃO 2 - VERIFICAR UMA FRASE
    private void verificarFrase() {
        String frase = lerLinha("Digite a frase: ");
        if (frase == null) return;

        // Separa a frase em "tokens": qualquer coisa que não seja letra ou
        // apóstrofo funciona como separador (espaços, vírgulas, pontos, !?, números...).
        // O apóstrofo é mantido para que "don't" vire "dont"   
        String[] tokens = frase.split("[^\\p{L}']+");

        int totalAnalisadas = 0;
        int totalCorretas = 0;
        Set<String> erradas = new LinkedHashSet<>();   // sem repetição, na ordem
        StringBuilder fraseMarcada = new StringBuilder();

        System.out.println(SEPARADOR);
        System.out.println(" Análise palavra por palavra:");
        for (String token : tokens) {
            String chave = Trie.normalizar(token);
            if (chave.isEmpty()) {
                continue;   // token vazio ou só com símbolos: ignora
            }
            totalAnalisadas++;
            if (trie.contem(chave)) {
                totalCorretas++;
                System.out.printf("   [OK] %-20s%n", token);
                fraseMarcada.append(token).append(' ');
            } else {
                erradas.add(chave);
                System.out.printf("   [X]  %-20s <- possível erro ortográfico%n", token);
                fraseMarcada.append('[').append(token).append("] ");
            }
        }

        if (totalAnalisadas == 0) {
            System.out.println("   (nenhuma palavra válida encontrada na frase)");
            return;
        }

        System.out.println(SEPARADOR);
        System.out.println(" Frase marcada: " + fraseMarcada.toString().trim());
        System.out.printf(" Resumo: %d palavra(s) analisada(s) | %d correta(s) | %d com possível erro%n",
                totalAnalisadas, totalCorretas, totalAnalisadas - totalCorretas);
        if (erradas.isEmpty()) {
            System.out.println(" [OK] Nenhum erro ortográfico encontrado!");
        } else {
            System.out.println(" Palavras a revisar: " + String.join(", ", erradas));
        }
    }


    //  OPÇÃO 3 - ADICIONAR PALAVRA
    private void adicionarPalavra() {
        String texto = lerLinha("Digite a palavra a adicionar: ");
        if (texto == null) return;

        String chave = Trie.normalizar(texto);
        if (chave.isEmpty()) {
            System.out.println("[!] Entrada inválida: não contém letras de a-z.");
            return;
        }

        // Antes de inserir, descobrimos quanto do caminho JÁ existe:
        // esses nós serão reaproveitados (prefixo compartilhado com outras palavras).
        int reaproveitados = trie.profundidadeAlcancada(chave);

        if (trie.inserir(chave)) {
            adicionadasNaSessao++;
            System.out.println("[OK] \"" + chave + "\" adicionada ao dicionário (em memória).");
            System.out.printf("     Prefixo reaproveitado: \"%s\" (%d nós) | nós novos criados: %d%n",
                    chave.substring(0, reaproveitados), reaproveitados, chave.length() - reaproveitados);
            System.out.printf("     Total de palavras agora: %,d%n", trie.tamanho());
        } else {
            System.out.println("[i]  \"" + chave + "\" já existe no dicionário. Nada foi alterado.");
        }
    }


    //  OPÇÃO 4 - REMOVER PALAVRA
    private void removerPalavra() {
        String texto = lerLinha("Digite a palavra a remover: ");
        if (texto == null) return;

        String chave = Trie.normalizar(texto);
        if (chave.isEmpty()) {
            System.out.println("[!] Entrada inválida: não contém letras de a-z.");
            return;
        }

        // Contamos os nós antes/depois para mostrar a PODA feita pela remoção
        int nosAntes = trie.contarNos();
        if (trie.remover(chave)) {
            removidasNaSessao++;
            int podados = nosAntes - trie.contarNos();
            System.out.println("[OK] \"" + chave + "\" removida do dicionário (em memória).");
            System.out.printf("     Nós podados (liberados): %d%s%n", podados,
                    podados == 0 ? "  (caminho ainda usado por outras palavras; só desmarcou o fim)" : "");
            System.out.printf("     Total de palavras agora: %,d%n", trie.tamanho());
        } else {
            System.out.println("[i]  \"" + chave + "\" não existe no dicionário. Nada foi removido.");
        }
    }


    //  OPÇÃO 5 - ESTATÍSTICAS
    private void exibirEstatisticas() {
        System.out.println("Calculando estatísticas (percorrendo toda a árvore)...");
        int nos = trie.contarNos();
        long links = (long) nos * TrieNode.R;

        System.out.println(SEPARADOR);
        System.out.println(" ESTATÍSTICAS DA TRIE");
        System.out.println(SEPARADOR);
        System.out.printf(" Total de palavras na Trie ......: %,d%n", trie.tamanho());
        System.out.printf(" Adicionadas nesta sessão .......: %,d%n", adicionadasNaSessao);
        System.out.printf(" Removidas nesta sessão .........: %,d%n", removidasNaSessao);
        System.out.printf(" Total de nós (inclui a raiz) ...: %,d%n", nos);
        System.out.printf(" Altura (maior palavra) .........: %d caracteres%n", trie.altura());
        System.out.printf(" Links alocados (nós x R=26) ....: %,d%n", links);
        if (links > 0) {
            // Cada nó (exceto a raiz) é apontado por exatamente 1 link não nulo
            double ocupacao = 100.0 * (nos - 1) / links;
            System.out.printf(" Links realmente usados .........: %,d (%.2f%%)%n", nos - 1, ocupacao);
        }
    }


    //  UTILITÁRIO DE ENTRADA
    // Exibe o prompt e lê uma linha. Retorna null se a entrada terminou
    private String lerLinha(String prompt) {
        System.out.print(prompt);
        if (!entrada.hasNextLine()) {
            return null;
        }
        return entrada.nextLine();
    }
}