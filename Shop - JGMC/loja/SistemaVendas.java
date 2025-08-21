package loja;
import java.util.Scanner;

import Cadastro.Cliente;
import Cadastro.Funcionario;
import Cadastro.Produto;
import conexao.ConexaoDB;
import dao.ClienteDAO;
import dao.FuncionarioDAO;
import dao.ProdutoDAO;
import dao.VendaDAO;
import validacao.ValidadorCadastro;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SistemaVendas {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        Object usuarioLogado = null; // Pode ser Cliente ou Funcionario
        String tipoUsuario = null;

        try {
            if (ConexaoDB.getConexao() != null) {

                while (true) { // Loop geral: login -> menu -> sair volta para login
                    usuarioLogado = null;
                    tipoUsuario = null;

                    // Tela de Login ou Registro
                    while (usuarioLogado == null) {
                        System.out.println("=== Login ou Registro ===");
                        System.out.println("1 - Registrar");
                        System.out.println("2 - Login");
                        System.out.println("0 - Sair do sistema");
                        System.out.print("Escolha uma opção: ");
                        int escolha = scanner.nextInt();
                        scanner.nextLine();

                        if (escolha == 0) {
                            System.out.println("Encerrando sistema...");
                            scanner.close();
                            return;
                        }

                        switch (escolha) {
                        case 1:
							System.out.print("Nome: ");
							String nome = scanner.nextLine();
							System.out.print("Email: ");
							String email = scanner.nextLine();
							System.out.print("Senha: ");
							String senha = scanner.nextLine();
							System.out.print("Quem está sendo registrado?\n" + "1 = Cliente\n" + "2 = Funcionario\n"
									+ "Digite o número: ");
							String tipo = scanner.nextLine().toLowerCase();
 
							if (!ValidadorCadastro.validarNome(nome)) {
								System.out.println("❌ Nome inválido.");
								break;
							}
 
							if (!ValidadorCadastro.validarEmail(email)) {
								System.out.println("❌ Email inválido.");
								break;
							}
 
							if (!ValidadorCadastro.validarSenha(senha)) {
								System.out.println("❌ Senha inválida. Deve ter pelo menos 8 caracteres.");
								break;
							}
 
							if (tipo.equals("1")) {
								Cliente novoCliente = new Cliente();
								novoCliente.setNome(nome);
								novoCliente.setEmail(email);
								novoCliente.setSenha(senha);
								ClienteDAO.registrar(novoCliente);
							} else if (tipo.equals("2")) {
								Funcionario novoFuncionario = new Funcionario();
								novoFuncionario.setNome(nome);
								novoFuncionario.setEmail(email);
								novoFuncionario.setSenha(senha);
								FuncionarioDAO.registrar(novoFuncionario);
							} else {
								System.out.println("❌ Tipo inválido.");
							}
							break;

                            case 2:
                                System.out.print("Email: ");
                                String loginEmail = scanner.nextLine();
                                System.out.print("Senha: ");
                                String loginSenha = scanner.nextLine();

                                Cliente cliente = ClienteDAO.login(loginEmail, loginSenha);
                                if (cliente != null) {
                                    usuarioLogado = cliente;
                                    tipoUsuario = "cliente";
                                    System.out.println("✅ Login cliente bem-sucedido. Bem-vindo, " + cliente.getNome());
                                    break;
                                }
                                Funcionario funcionario = FuncionarioDAO.login(loginEmail, loginSenha);
                                if (funcionario != null) {
                                    usuarioLogado = funcionario;
                                    tipoUsuario = "funcionario";
                                    System.out.println("✅ Login funcionário bem-sucedido. Bem-vindo, " + funcionario.getNome());
                                    break;
                                }
                                System.out.println("❌ Login inválido.");
                                break;

                            default:
                                System.out.println("❌ Opção inválida.");
                        }
                    }

                    // Menu principal conforme tipo de usuário
                    boolean sairDoMenu = false;
                    while (!sairDoMenu) {
                        System.out.println("\n=== Menu Principal ===");
                        if ("funcionario".equals(tipoUsuario)) {
                            System.out.println("1 - Inserir Produto");
                            System.out.println("2 - Listar Produtos");
                            System.out.println("3 - Editar Produto");
                            System.out.println("4 - Remover Produto");
                        } else if ("cliente".equals(tipoUsuario)) {
                            System.out.println("1 - Listar Produtos");
                            System.out.println("2 - Comprar Produto");
                            System.out.println("3 - Ver Produtos Comprados");
                        }
                        System.out.println("0 - Logout");
                        System.out.print("Escolha uma opção: ");
                        int opcao = scanner.nextInt();
                        scanner.nextLine();

                        if ("funcionario".equals(tipoUsuario)) {
                            switch (opcao) {
                                case 1:
                                    Produto novoProduto = new Produto();
                                    System.out.print("Nome do produto: ");
                                    novoProduto.setNome(scanner.nextLine());
                                    System.out.print("Preço: ");
                                    novoProduto.setPreco(scanner.nextDouble());
                                    scanner.nextLine();
                                    System.out.print("Quantidade no estoque: ");
                                    novoProduto.setEstoque(scanner.nextInt());
                                    scanner.nextLine();
                                    ProdutoDAO.inserir(novoProduto);
                                    break;
                                case 2:
                                    ProdutoDAO.listarTodos();
                                    break;
                                case 3:
                                    System.out.print("ID do produto a editar: ");
                                    int idEditar = scanner.nextInt();
                                    scanner.nextLine();

                                    Produto produtoEditar = new Produto();
                                    produtoEditar.setId(idEditar);

                                    System.out.print("Novo nome: ");
                                    produtoEditar.setNome(scanner.nextLine());
                                    System.out.print("Novo preço: ");
                                    produtoEditar.setPreco(scanner.nextDouble());
                                    scanner.nextLine();
                                    System.out.print("Nova quantidade no estoque: ");
                                    produtoEditar.setEstoque(scanner.nextInt());
                                    scanner.nextLine();

                                    ProdutoDAO.editar(produtoEditar);
                                    break;
                                case 4:
                                    System.out.print("ID do produto a remover: ");
                                    int idRemover = scanner.nextInt();
                                    scanner.nextLine();
                                    ProdutoDAO.remover(idRemover);
                                    break;
                                case 0:
                                    System.out.println("Logout efetuado.");
                                    sairDoMenu = true;
                                    break;
                                default:
                                    System.out.println("❌ Opção inválida.");
                            }
                        } else if ("cliente".equals(tipoUsuario)) {
                            switch (opcao) {
                                case 1:
                                    ProdutoDAO.listarTodos();
                                    break;
                                case 2:
                                    System.out.print("ID do produto que deseja comprar: ");
                                    int idProduto = scanner.nextInt();
                                    System.out.print("Quantidade: ");
                                    int qtd = scanner.nextInt();
                                    scanner.nextLine();

                                    Produto produto = ProdutoDAO.buscarPorId(idProduto);
                                    if (produto == null) {
                                        System.out.println("❌ Produto não encontrado.");
                                        break;
                                    }

                                    if (qtd <= 0) {
                                        System.out.println("❌ Quantidade inválida.");
                                        break;
                                    }

                                    if (produto.getEstoque() < qtd) {
                                        System.out.println("❌ Estoque insuficiente.");
                                        break;
                                    }

                                    double total = produto.getPreco() * qtd;
                                    System.out.printf("Você escolheu %d unidades do produto '%s' a R$ %.2f cada.%n", qtd, produto.getNome(), produto.getPreco());
                                    System.out.printf("Total da compra: R$ %.2f%n", total);
                                    System.out.print("Confirmar compra? (S/N): ");
                                    String confirma = scanner.nextLine().trim().toLowerCase();

                                    if (confirma.equals("s")) {
                                        Cliente clienteComprador = (Cliente) usuarioLogado;
                                        VendaDAO.registrarCompra(clienteComprador.getId(), idProduto, qtd);

                                        LocalDateTime agora = LocalDateTime.now();
                                        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

                                        // Nota fiscal
                                        System.out.println("\n===== NOTA FISCAL =====");
                                        System.out.println("Cliente: " + clienteComprador.getNome());
                                        System.out.println("Data: " + agora.format(formato));
                                        System.out.println("-----------------------");
                                        System.out.printf("%-20s %5s %10s%n", "Produto", "Qtd", "Preço");
                                        System.out.printf("%-20s %5d %10.2f%n", produto.getNome(), qtd, produto.getPreco());
                                        System.out.println("-----------------------");
                                        System.out.printf("TOTAL: R$ %.2f%n", total);
                                        System.out.println("=======================\n");

                                    } else {
                                        System.out.println("Compra cancelada.");
                                    }
                                    break;
                                case 3:
                                    Cliente clienteComprador = (Cliente) usuarioLogado;
                                    VendaDAO.listarComprasPorCliente(clienteComprador.getId());
                                    break;
                                case 0:
                                    System.out.println("Logout efetuado.");
                                    sairDoMenu = true;
                                    break;
                                default:
                                    System.out.println("❌ Opção inválida.");
                            }
                        }
                    }
                }

            } else {
                System.out.println("❌ Erro ao conectar ao banco de dados.");
            }
        } finally {
            if (scanner != null) {
                scanner.close();
            }
        }
    }
}
