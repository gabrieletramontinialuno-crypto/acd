package Mercado;

import java.util.List;
import java.util.ArrayList;

public class Pedido {
    private Cliente cliente;
    private List<ItemPedido> itens = new ArrayList<>();
    private FormaPagamento formaPagamento;
    private boolean pago;

    public Pedido(Cliente cliente){
        this.cliente = cliente;
        this.formaPagamento = null;
        this.pago = false;
        this.itens = new ArrayList<>();
    }

    public Cliente getCliente(){
        return this.cliente;
    }
    public List<ItemPedido> getItens(){
        return this.itens;
    }
    public boolean isPago(){
        return this.pago;
    }
    public FormaPagamento getFormaPagamento() {
        return this.formaPagamento;
    }

    public boolean adicionarItem(ItemPedido item){
        Produto produto = item.getProduto();
        int qntDesejada = item.getQuantidade();

        if(produto.getQuantidadeEstoque() >= qntDesejada){
            this.itens.add(item);
            produto.diminuirEstoque(qntDesejada);
            return true;
        }
        else{
            System.out.println("Estoque insuficiente para o produto: " + produto.getDescricao());
            return false;
        }
    }

    public double calcularTotal(){
        double total = 0.0;

        for(ItemPedido item : this.itens){
            total += item.subTotal();
        }

        return total;
    }

    public void registrarPagamento(FormaPagamento forma){
        this.formaPagamento = forma;
        this.pago = true;
    }
}