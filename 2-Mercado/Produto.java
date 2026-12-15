package Mercado;

public class Produto {
    private String descricao;
    private double preco;
    private int quantidadeEstoque;

    public Produto(String descricao, double preco, int quantidadeEstoque){
        this.descricao = descricao;
        this.preco = preco;
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public String getDescricao(){
        return this.descricao;
    }
    public double getPreco(){
        return this.preco;
    }
    public int getQuantidadeEstoque(){
        return this.quantidadeEstoque;
    }
    public void diminuirEstoque(int quantidade){
        this.quantidadeEstoque -= quantidade;
    }

}