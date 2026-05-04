import java.util.ArrayList;
import java.util.Scanner;

class Produto {
    String nome;
    int quantidade;

    Produto(String nome, int quantidade) {
        this.nome = nome;
        this.quantidade = quantidade;
    }
}

public class Estoque {
    static ArrayList<Produto> produtos = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        int opc;
        do {
            System.out.println("1 - Adicionar produto");
            System.out.println("2 - Listar produtos");
            System.out.println("3 - Atualizar estoque");
            System.out.println("4 - Remover produto");
            System.out.println("0 - Sair");
            opc = sc.nextInt();
            sc.nextLine();
            switch(opc) {
                case 1:
                    System.out.print("Nome do produto: ");
                    String nome = sc.nextLine();
                    System.out.print("Quantidade: ");
                    int q = sc.nextInt();
                    produtos.add(new Produto(nome,q));
                    break;
                case 2:
                    for(Produto p : produtos) {
                        System.out.println(p.nome + " - " + p.quantidade);
                    }
                    break;
                case 3:
                    System.out.print("Produto a atualizar: ");
                    String prod = sc.nextLine();
                    for(Produto p : produtos) {
                        if(p.nome.equals(prod)) {
                            System.out.print("Nova quantidade: ");
                            p.quantidade = sc.nextInt();
                        }
                    }
                    break;
                case 4:
                    System.out.print("Produto a remover: ");
                    String remover = sc.nextLine();
                    produtos.removeIf(p -> p.nome.equals(remover));
                    break;
            }
        } while(opc != 0);
    }
}
