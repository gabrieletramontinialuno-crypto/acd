# TP3 — Árvore de Prefixos (Trie) e Busca em Dicionário

Este trabalho prático implementa uma estrutura de dados **Trie (Árvore de Prefixos)** em Java para armazenamento eficiente, consulta rápida e autocompletar de palavras a partir de uma base lexical extensa.

---

## 📂 Estrutura do Projeto

TP3/
├── words.txt                  # Base de dados textual (~4,2 MB) contendo o dicionário de palavras
└── src/
    ├── TrieNode.java          # Representação de cada nó da árvore (filhos e marcador de fim de palavra)
    ├── Trie.java              # Implementação da estrutura Trie (inserção, busca exata, prefixos e remoção)
    ├── DicionarioLoader.java  # Responsável por ler e carregar as palavras de words.txt para a Trie
    └── Main.java              # Interface de execução, menus de consulta e medição de desempenho
    
## ⚙️ Pré-requisitos e Execução

* **Java Development Kit (JDK):** Versão 11 ou superior.
* **Arquivo de dados:** Certifique-se de que `words.txt` esteja localizado na raiz da pasta `TP3/` antes de executar[cite: 1].

### Passo a passo no terminal

1. **Acesse a pasta do TP3:**
   ```bash
   cd TP3
   
2. **Compile os Arquivos Fonte:**
   ```bash
   javac -d bin src/*.java
   
1. **Execute a aplicação:**
   ```bash
   java -cp bin Main
