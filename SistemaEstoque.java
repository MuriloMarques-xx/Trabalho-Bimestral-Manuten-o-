import java.io.*;
import java.time.*;
import java.time.format.*;
import java.util.*;
import java.util.stream.*;

public class SistemaEstoque {
    private enum TipoMovimentacao { ENTRADA, SAIDA }
    
    private static class Produto {
        String id;
        String nome;
        int quantidade;
        double preco;
        LocalDate dataValidade;
        int estoqueMinimo;

        public Produto(String id, String nome, int quantidade, double preco, LocalDate dataValidade, int estoqueMinimo) {
            this.id = id;
            this.nome = nome;
            this.quantidade = quantidade;
            this.preco = preco;
            this.dataValidade = dataValidade;
            this.estoqueMinimo = estoqueMinimo;
        }

        public double getValorTotal() {
            return quantidade * preco;
        }

        public boolean estaComEstoqueBaixo() {
            return quantidade < estoqueMinimo;
        }

        public boolean estaProximoVencimento() {
            return dataValidade != null && dataValidade.isBefore(LocalDate.now().plusMonths(1));
        }

        @Override
        public String toString() {
            return String.format("ID: %s | Nome: %-20s | Quant: %4d | Preço: R$%-8.2f | Total: R$%-8.2f | Validade: %s | %s",
                    id, nome, quantidade, preco, getValorTotal(),
                    dataValidade != null ? dataValidade.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "N/A",
                    estaComEstoqueBaixo() ? "ESTOQUE BAIXO!" : "");
        }
    }
    
    private static class Movimentacao {
        String produtoId;
        TipoMovimentacao tipo;
        int quantidade;
        LocalDateTime data;
        String responsavel;

        public Movimentacao(String produtoId, TipoMovimentacao tipo, int quantidade, String responsavel) {
            this.produtoId = produtoId;
            this.tipo = tipo;
            this.quantidade = quantidade;
            this.data = LocalDateTime.now();
            this.responsavel = responsavel;
        }

        @Override
        public String toString() {
            return String.format("[%s] %s - Produto: %s, Quantidade: %d, Responsável: %s",
                    data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                    tipo, produtoId, quantidade, responsavel);
        }
    }
    
    private static class Estoque {
        Map<String, Produto> produtos = new HashMap<>();
        List<Movimentacao> historico = new ArrayList<>();

        public void adicionarProduto(Produto produto) {
            produtos.put(produto.id, produto);
            historico.add(new Movimentacao(produto.id, TipoMovimentacao.ENTRADA, produto.quantidade, "Sistema"));
        }

        public boolean removerProduto(String id) {
            if (produtos.containsKey(id)) {
                historico.add(new Movimentacao(id, TipoMovimentacao.SAIDA, produtos.get(id).quantidade, "Sistema"));
                produtos.remove(id);
                return true;
            }
            return false;
        }

        public boolean atualizarProduto(String id, String nome, double preco, int estoqueMinimo, LocalDate dataValidade) {
            if (produtos.containsKey(id)) {
                Produto p = produtos.get(id);
                p.nome = nome;
                p.preco = preco;
                p.estoqueMinimo = estoqueMinimo;
                p.dataValidade = dataValidade;
                return true;
            }
            return false;
        }

        public boolean registrarMovimentacao(String id, TipoMovimentacao tipo, int quantidade, String responsavel) {
            if (produtos.containsKey(id)) {
                Produto p = produtos.get(id);
                if (tipo == TipoMovimentacao.ENTRADA) {
                    p.quantidade += quantidade;
                } else if (p.quantidade >= quantidade) {
                    p.quantidade -= quantidade;
                } else {
                    return false;
                }
                historico.add(new Movimentacao(id, tipo, quantidade, responsavel));
                return true;
            }
            return false;
        }

        public List<Produto> getProdutosComBaixoEstoque() {
            return produtos.values().stream()
                    .filter(Produto::estaComEstoqueBaixo)
                    .collect(Collectors.toList());
        }

        public List<Produto> getProdutosProximosVencimento() {
            return produtos.values().stream()
                    .filter(Produto::estaProximoVencimento)
                    .collect(Collectors.toList());
        }

        public double calcularValorTotalEstoque() {
            return produtos.values().stream()
                    .mapToDouble(Produto::getValorTotal)
                    .sum();
        }

        public void gerarRelatorio(String arquivo) throws IOException {
            try (PrintWriter writer = new PrintWriter(new FileWriter(arquivo))) {
                writer.println("Relatório de Estoque - " + LocalDate.now());
                writer.println("==========================================");
                produtos.values().forEach(writer::println);
                writer.printf("\nValor total do estoque: R$%.2f\n", calcularValorTotalEstoque());
            }
        }
    }
    
    private static Estoque estoque = new Estoque();
    private static Scanner scanner = new Scanner(System.in);
    private static final String ARQUIVO_DADOS = "estoque.csv";

    public static void main(String[] args) {
        carregarDados();
        Runtime.getRuntime().addShutdownHook(new Thread(SistemaEstoque::salvarDados));

        boolean executando = true;
        while (executando) {
            exibirMenu();

            try {
                int opcao = Integer.parseInt(scanner.nextLine());
                switch (opcao) {
                    case 1 -> cadastrarProduto();
                    case 2 -> listarProdutos();
                    case 3 -> buscarProduto();
                    case 4 -> atualizarProduto();
                    case 5 -> registrarMovimentacao();
                    case 6 -> listarEstoqueBaixo();
                    case 7 -> listarProximosVencimento();
                    case 8 -> gerarRelatorio();
                    case 9 -> verHistorico();
                    case 0 -> executando = false;
                    default -> System.out.println("Opção inválida!");
                }
            } catch (NumberFormatException e) {
                System.out.println("Por favor, digite um número válido.");
            } catch (Exception e) {
                System.out.println("Ocorreu um erro: " + e.getMessage());
            }
        }
    }

    private static void exibirMenu() {
        System.out.println("\n=== SISTEMA DE CONTROLE DE ESTOQUE ===");
        System.out.println("1. Cadastrar novo produto");
        System.out.println("2. Listar todos os produtos");
        System.out.println("3. Buscar produto por ID");
        System.out.println("4. Atualizar produto");
        System.out.println("5. Registrar entrada/saída");
        System.out.println("6. Listar produtos com estoque baixo");
        System.out.println("7. Listar produtos próximos do vencimento");
        System.out.println("8. Gerar relatório");
        System.out.println("9. Ver histórico de movimentações");
        System.out.println("0. Sair");
        System.out.print("Escolha uma opção: ");
    }

    private static void carregarDados() {
        try (BufferedReader reader = new BufferedReader(new FileReader(ARQUIVO_DADOS))) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                String[] dados = linha.split(",");
                if (dados.length >= 5) {
                    String id = dados[0];
                    String nome = dados[1];
                    int quantidade = Integer.parseInt(dados[2]);
                    double preco = Double.parseDouble(dados[3]);
                    LocalDate validade = null;
                    try {
                        if (!dados[4].isEmpty() && !dados[4].equals("00")) {
                            validade = LocalDate.parse(dados[4]);
                        }
                    } catch (DateTimeParseException e) {
                        System.out.println("Data inválida no produto: " + Arrays.toString(dados));
                    }
                    int estoqueMinimo = dados.length > 5 ? Integer.parseInt(dados[5]) : 5;

                    estoque.adicionarProduto(new Produto(id, nome, quantidade, preco, validade, estoqueMinimo));
                }
            }
            System.out.println("Dados carregados com sucesso!");
        } catch (FileNotFoundException e) {
            System.out.println("Arquivo de dados não encontrado. Criando novo estoque...");
        } catch (IOException e) {
            System.out.println("Erro ao ler arquivo: " + e.getMessage());
        }
    }

    private static void salvarDados() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ARQUIVO_DADOS))) {
            for (Produto p : estoque.produtos.values()) {
                writer.printf("%s,%s,%d,%.2f,%s,%d%n",
                        p.id, p.nome, p.quantidade, p.preco,
                        p.dataValidade != null ? p.dataValidade.toString() : "",
                        p.estoqueMinimo);
            }
            System.out.println("Dados salvos com sucesso!");
        } catch (IOException e) {
            System.out.println("Erro ao salvar arquivo: " + e.getMessage());
        }
    }

    private static void cadastrarProduto() {
        System.out.println("\n--- CADASTRO DE PRODUTO ---");
        System.out.print("ID: ");
        String id = scanner.nextLine();

        if (estoque.produtos.containsKey(id)) {
            System.out.println("Já existe um produto com este ID!");
            return;
        }

        System.out.print("Nome: ");
        String nome = scanner.nextLine();

        System.out.print("Quantidade inicial: ");
        int quantidade = Integer.parseInt(scanner.nextLine());

        System.out.print("Preço unitário: ");
        double preco = Double.parseDouble(scanner.nextLine());

        System.out.print("Data de validade (DD/MM/AAAA ou vazio): ");
        String dataStr = scanner.nextLine();
        LocalDate dataValidade = dataStr.isEmpty() ? null :
                LocalDate.parse(dataStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        System.out.print("Estoque mínimo: ");
        int estoqueMinimo = Integer.parseInt(scanner.nextLine());

        Produto novoProduto = new Produto(id, nome, quantidade, preco, dataValidade, estoqueMinimo);
        estoque.adicionarProduto(novoProduto);
        System.out.println("Produto cadastrado com sucesso!");
    }

    private static void listarProdutos() {
        System.out.println("\n--- LISTA DE PRODUTOS ---");
        if (estoque.produtos.isEmpty()) {
            System.out.println("Nenhum produto cadastrado.");
        } else {
            estoque.produtos.values().forEach(System.out::println);
            System.out.printf("\nValor total do estoque: R$%.2f\n", estoque.calcularValorTotalEstoque());
        }
    }

    private static void buscarProduto() {
        System.out.print("\nDigite o ID do produto: ");
        String id = scanner.nextLine();

        if (estoque.produtos.containsKey(id)) {
            System.out.println(estoque.produtos.get(id));
        } else {
            System.out.println("Produto não encontrado!");
        }
    }

    private static void atualizarProduto() {
        System.out.print("\nDigite o ID do produto a ser atualizado: ");
        String id = scanner.nextLine();

        if (!estoque.produtos.containsKey(id)) {
            System.out.println("Produto não encontrado!");
            return;
        }

        System.out.print("Novo nome (deixe em branco para manter): ");
        String nome = scanner.nextLine();

        System.out.print("Novo preço (deixe em branco para manter): ");
        String precoStr = scanner.nextLine();

        System.out.print("Nova data de validade (DD/MM/AAAA ou vazio): ");
        String dataStr = scanner.nextLine();

        System.out.print("Novo estoque mínimo (deixe em branco para manter): ");
        String estoqueMinimoStr = scanner.nextLine();

        Produto p = estoque.produtos.get(id);
        LocalDate dataValidade = dataStr.isEmpty() ? p.dataValidade :
                LocalDate.parse(dataStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        estoque.atualizarProduto(
                id,
                nome.isEmpty() ? p.nome : nome,
                precoStr.isEmpty() ? p.preco : Double.parseDouble(precoStr),
                estoqueMinimoStr.isEmpty() ? p.estoqueMinimo : Integer.parseInt(estoqueMinimoStr),
                dataValidade
        );

        System.out.println("Produto atualizado com sucesso!");
    }

    private static void registrarMovimentacao() {
        System.out.println("\n--- REGISTRAR MOVIMENTAÇÃO ---");
        System.out.print("ID do produto: ");
        String id = scanner.nextLine();

        if (!estoque.produtos.containsKey(id)) {
            System.out.println("Produto não encontrado!");
            return;
        }

        System.out.print("Tipo (1-Entrada / 2-Saída): ");
        TipoMovimentacao tipo = Integer.parseInt(scanner.nextLine()) == 1 ?
                TipoMovimentacao.ENTRADA : TipoMovimentacao.SAIDA;

        System.out.print("Quantidade: ");
        int quantidade = Integer.parseInt(scanner.nextLine());

        System.out.print("Responsável: ");
        String responsavel = scanner.nextLine();

        if (estoque.registrarMovimentacao(id, tipo, quantidade, responsavel)) {
            System.out.println("Movimentação registrada com sucesso!");
        } else {
            System.out.println("Falha ao registrar movimentação! Verifique a quantidade em estoque.");
        }
    }

    private static void listarEstoqueBaixo() {
        List<Produto> produtosBaixos = estoque.getProdutosComBaixoEstoque();
        System.out.println("\n--- PRODUTOS COM ESTOQUE BAIXO ---");
        if (produtosBaixos.isEmpty()) {
            System.out.println("Nenhum produto com estoque baixo.");
        } else {
            produtosBaixos.forEach(System.out::println);
        }
    }

    private static void listarProximosVencimento() {
        List<Produto> produtosProximos = estoque.getProdutosProximosVencimento();
        System.out.println("\n--- PRODUTOS PRÓXIMOS DO VENCIMENTO ---");
        if (produtosProximos.isEmpty()) {
            System.out.println("Nenhum produto próximo do vencimento.");
        } else {
            produtosProximos.forEach(System.out::println);
        }
    }

    private static void gerarRelatorio() {
        System.out.print("\nNome do arquivo para salvar o relatório: ");
        String arquivo = scanner.nextLine();
        try {
            estoque.gerarRelatorio(arquivo);
            System.out.println("Relatório gerado com sucesso!");
        } catch (IOException e) {
            System.out.println("Erro ao gerar relatório: " + e.getMessage());
        }
    }

    private static void verHistorico() {
        System.out.println("\n--- HISTÓRICO DE MOVIMENTAÇÕES ---");
        if (estoque.historico.isEmpty()) {
            System.out.println("Nenhuma movimentação registrada.");
        } else {
            estoque.historico.forEach(System.out::println);
        }
    }
}
