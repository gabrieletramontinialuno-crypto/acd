# TP1 — Algoritmos de Ordenação

Este trabalho prático tem como objetivo implementar, validar e comparar o desempenho empírico de diferentes algoritmos de ordenação em Java, avaliando tempo de execução, escalabilidade e comportamento em diferentes cenários de entrada.

---

## 🚀 Algoritmos Implementados

O projeto contempla 11 algoritmos clássicos de ordenação, divididos entre métodos baseados em comparação e métodos lineares/distribuição:

* **Quadráticos / Simples:** `Bubble.java`, `Insertion.java`, `Selection.java`
* **Subquadráticos / Eficientes:** `Shell.java`, `Merge.java`, `Quick.java`, `Heap.java`
* **Lineares / Não-comparativos:** `Counting.java`, `Radix.java`, `Bucket.java`

---

## 📂 Arquitetura dos Arquivos

* `TestesOrdenacao.java`: Suíte de testes automatizados para validar a corretude de todos os algoritmos antes da coleta de métricas.
* `Experimento.java`: Orquestrador principal que configura os tamanhos de entrada, tipos de vetores e gerencia as baterias de execução.
* `ExecucaoFilho.java`: Processo isolado responsável por executar cada algoritmo individualmente, garantindo medições precisas de tempo e evitando interferência de *Garbage Collection* ou aquecimento de JVM entre testes.
* `Auxiliares.java`: Métodos utilitários para geração de instâncias, troca de elementos e validação de ordenação.
* `AnaliseResultados.java`: Processamento estatístico dos dados brutos coletados durante os experimentos.
* `Graficos.java`: Módulo responsável por gerar visualizações gráficas comparativas dos resultados obtidos.

---

## ⚙️ Como Executar

1. **Compilar todos os arquivos da pasta:**
   ```bash
   javac *.java

2. **Executar os testes de corretude:**
   ```bash
   java TestesOrdenacao

3. **Rodar o experimento completo e gerar análise/gráficos:**
   ```bash
   java Experimento
   java AnaliseResultados
   java Graficos
