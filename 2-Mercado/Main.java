package Mercado;
import java.util.Scanner;

public class Main{
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        Estoque estoque = new Estoque();
        Pedido pedidoAtual = null;

        int opcao = -1;

        while(opcao != 0){
            System.out.println("\n========== MENU ==========");
            System.out.println("1) Novo pedido");
            System.out.println("2) Realizar pagamento");
            System.out.println("0) Sair da aplicação");
            System.out.print("Escolha uma opção: ");
            opcao = scanner.nextInt();
            scanner.nextLine();

            switch(opcao){
                case 1:
                    System.out.println("Digite o CPF do cliente: ");
                    String cpf = scanner.nextLine();

                    Cliente cliente = new Cliente(cpf);
                    pedidoAtual = new Pedido(cliente);

                    boolean inserindoProdutos = true;
                    while(inserindoProdutos){
                        estoque.exibirProdutos();
                        System.out.println("Digite o indice do produto desejado (ou 0 para finalizar o pedido): ");
                        int indiceProduto = scanner.nextInt();

                        if(indiceProduto == 0){
                            inserindoProdutos = false;
                        }else{
                            Produto produtoSelecionado = estoque.buscarIndice(indiceProduto -1);

                            if(produtoSelecionado != null){
                                System.out.println("Digite a quantidade desejada: ");
                                int qnt = scanner.nextInt();

                                ItemPedido item = new ItemPedido(produtoSelecionado, qnt);
                                if(pedidoAtual.adicionarItem(item)){
                                    System.out.println("Produto adicionado!");
                                }
                            }else{
                                System.out.println("Produt invalido.");
                            }
                        }
                    }
                    System.out.println("Pedido criado com sucesso.");
                    break;

                case 2:
                    if(pedidoAtual == null){
                        System.out.println("Nennhum pedido em aberto.");
                    }else if(pedidoAtual.isPago()){
                        System.out.println("Este pedido já foi pago.");
                    }else{
                        for(ItemPedido item : pedidoAtual.getItens()){
                            System.out.println("- " + item.getProduto().getDescricao() + " x " + item.getQuantidade() + " = R$ " + item.subTotal());
                        }
                        System.out.println("TOTAL: R$ " + pedidoAtual.calcularTotal());

                        System.out.println("\nEscolha a Forma de Pagamento:");
                        System.out.println("1) CARTAO");
                        System.out.println("2) PIX");
                        System.out.println("3) DINHEIRO");
                        System.out.print("Opção: ");
                        int opcaoPagto = scanner.nextInt();

                        FormaPagamento forma = null;
                        if (opcaoPagto == 1) forma = FormaPagamento.CARTAO;
                        else if (opcaoPagto == 2) forma = FormaPagamento.PIX;
                        else if (opcaoPagto == 3) forma = FormaPagamento.DINHEIRO;

                        if (forma != null) {
                            pedidoAtual.registrarPagamento(forma);
                            System.out.println("Pagamento realizado com sucesso via " + forma + "!");
                        } else {
                            System.out.println("Opção de pagamento inválida!");
                        }
                    }
                break;

                case 0:
                    System.out.println("Saindo da aplicação...");
                break;

                default:
                    System.out.println("Opção inválida!");
                break;
            }
        }
        scanner.close();
    }
}