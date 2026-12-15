package Mercado;

    import java.util.ArrayList;
    import java.util.List; 

public class Estoque {
    private List<Produto> produtos;

    public Estoque(){
        this.produtos = new ArrayList<>();

        this.produtos.add(new Produto("Arroz",5.5, 30));
        this.produtos.add(new Produto("Feijao", 7.9, 15));
        this.produtos.add(new Produto("Leite", 4.8, 60));
        this.produtos.add(new Produto("Ovos", 10.9, 50));
    }

    public List<Produto> getProduto(){
        return produtos;
    }

    public void adicionarProduto(Produto produto){
        this.produtos.add(produto);
    }

    public void exibirProdutos(){
        System.out.println("===== Produtos Disponíveis =====");
        for(int i=0; i < produtos.size(); i++){
            Produto p = produtos.get(i);
            System.out.println((i+1) + ". " + p.getDescricao() + " - R$ " + p.getPreco() + "[Estoque: " + p.getQuantidadeEstoque() + "]");
        }
    }

    public Produto buscarIndice(int indice){
        if(indice >= 0 && indice < produtos.size()){
            return produtos.get(indice);
        }
        return null;
    }

}
