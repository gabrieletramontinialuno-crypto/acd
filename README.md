# Algoritmos e Classificação de Dados (ACD)

Repositório dedicado às atividades práticas, implementações de estruturas de dados e análises de desempenho desenvolvidas na disciplina de **Algoritmos e Complexidade de Dados (ACD)** em Java.

# Autoras:
* Gabriele Tramontini
* Júlia Ribeiro
---

## 📁 Estrutura do Repositório

O projeto está organizado entre exercícios introdutórios/temáticos e três Trabalhos Práticos (TPs) principais:

### Exercícios Práticos
* **`1-Veiculos/`**: Conceitos de Programação Orientada a Objetos (POO), herança e polimorfismo aplicados à modelagem de veículos (`Vehicle`, `Truck`, `Offroad`).
* **`2-Mercado/`**: Sistema simples de gerenciamento comercial envolvendo clientes, estoque, produtos, pedidos e formas de pagamento.
* **`3-Aritmetica/`**: Avaliação de expressões aritméticas utilizando árvores de expressão e polimorfismo (`Expression`, `Number`, `Sum`, `Subtraction`, `Multiplication`, `Division`).
* **`4-Ordenacao/`**: Implementações base de algoritmos de ordenação (`BucketSort`, `HeapSort`, `QuickSort`, `ShakeSort`).
* **`5-Hibrido/`**: Implementação de estratégia de ordenação híbrida (`OrdenacaoHibrida`).

### Trabalhos Práticos
* **[`TP1/`](./TP1/README.md)**: Benchmarking, testes unitários e análise empírica de desempenho de 11 algoritmos de ordenação, incluindo geração automatizada de gráficos.
* **[`TP2/`](./TP2/README.md)**: Biblioteca de algoritmos em grafos (representações, buscas, caminhos mínimos, árvores geradoras mínimas, fluxo máximo e ordenação topológica) com testes de corretude e análise estatística via Boxplot.
* **[`TP3/`](./TP3/README.md)**: Implementação de uma **Árvore de Prefixos (Trie)** para indexação, busca e autocompletar de um dicionário massivo (`words.txt`).

---

## 🛠️ Requisitos e Execução

* **Linguagem:** Java (JDK 11 ou superior recomendado)
* **Compilação e Execução (Exemplo geral):**
  ```bash
  cd <pasta-do-projeto>
  javac *.java
  java Main
