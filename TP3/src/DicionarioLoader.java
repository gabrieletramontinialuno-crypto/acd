import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class DicionarioLoader {
    // Estatísticas da última carga
    private int linhasLidas;
    private int palavrasInseridas;
    private int duplicadas;
    private int descartadas;
    private long tempoMs;
    
    public static Path localizarArquivo(String[] args) {
        Path arquivo = Paths.get("words.txt");
        if (Files.isRegularFile(arquivo)) {
            return arquivo;
        }
        return null;
    }

    // Lê o arquivo linha a linha e insere cada palavra na Trie
    public void carregar(Path arquivo, Trie trie) throws IOException {
        linhasLidas = 0;
        palavrasInseridas = 0;
        duplicadas = 0;
        descartadas = 0;

        long inicio = System.currentTimeMillis();

        try (BufferedReader leitor = new BufferedReader(
                new InputStreamReader(Files.newInputStream(arquivo), StandardCharsets.UTF_8))) {

            String linha;
            while ((linha = leitor.readLine()) != null) {
                linhasLidas++;

                if (Trie.normalizar(linha).isEmpty()) {
                    descartadas++; // linha vazia, só números ou símbolos
                } else if (trie.inserir(linha)) {
                    palavrasInseridas++; // palavra nova
                } else {
                    duplicadas++; // ex.: "Apple" e "apple" viram a mesma chave
                }
            }
        }

        tempoMs = System.currentTimeMillis() - inicio;
    }

    public int getLinhasLidas() { return linhasLidas; }
    public int getPalavrasInseridas() { return palavrasInseridas; }
    public int getDuplicadas() { return duplicadas; }
    public int getDescartadas() { return descartadas; }
    public long getTempoMs() { return tempoMs; }
}