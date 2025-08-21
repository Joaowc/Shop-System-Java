package teste;
import org.junit.jupiter.api.*;

import Cadastro.Produto;
import conexao.ConexaoDB;
import dao.ProdutoDAO;
import dao.VendaDAO;

import java.sql.*;

import static org.junit.jupiter.api.Assertions.*;

public class VendaDAOTest {

    private int produtoId;
    private int clienteId;

    @Test
    public void testRegistrarCompraAtualizaEstoque() throws Exception {
        // 1. Criar produto de teste
        Produto produto = new Produto();
        produto.setNome("Produto Teste");
        produto.setPreco(10.0);
        produto.setEstoque(10);
        ProdutoDAO.inserir(produto);

        // 2. Obter ID do produto
        produtoId = buscarProdutoIdPorNome("Produto Teste");

        // 3. Inserir cliente fictício com senha
        clienteId = inserirClienteFicticio("Cliente Teste", "teste@email.com", "123456");

        // 4. Obter estoque antes da compra
        int estoqueAntes = obterEstoqueProduto(produtoId);
        System.out.println("📦 Estoque antes da compra: " + estoqueAntes);

        // 5. Realizar a compra
        VendaDAO.registrarCompra(clienteId, produtoId, 3);

        // 6. Obter estoque depois
        int estoqueDepois = obterEstoqueProduto(produtoId);
        System.out.println("📦 Estoque depois da compra: " + estoqueDepois);

        // 7. Verificar que o estoque diminuiu corretamente
        assertEquals(estoqueAntes - 3, estoqueDepois);
    }

    @AfterEach
    public void limparDadosDeTeste() {
        try (Connection conn = ConexaoDB.getConexao()) {
            // Excluir registros de venda_produtos
            String deleteVP = "DELETE FROM venda_produtos WHERE produto_id = ?";
            PreparedStatement stVP = conn.prepareStatement(deleteVP);
            stVP.setInt(1, produtoId);
            stVP.executeUpdate();

            // Excluir vendas associadas ao cliente
            String deleteVendas = "DELETE FROM vendas WHERE cliente_id = ?";
            PreparedStatement stV = conn.prepareStatement(deleteVendas);
            stV.setInt(1, clienteId);
            stV.executeUpdate();

            // Excluir cliente
            String deleteCliente = "DELETE FROM clientes WHERE id = ?";
            PreparedStatement stC = conn.prepareStatement(deleteCliente);
            stC.setInt(1, clienteId);
            stC.executeUpdate();

            // Excluir produto
            String deleteProduto = "DELETE FROM produtos WHERE id = ?";
            PreparedStatement stP = conn.prepareStatement(deleteProduto);
            stP.setInt(1, produtoId);
            stP.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private int buscarProdutoIdPorNome(String nome) throws SQLException {
        try (Connection conn = ConexaoDB.getConexao()) {
            String sql = "SELECT id FROM produtos WHERE nome = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, nome);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            } else {
                throw new SQLException("Produto não encontrado.");
            }
        }
    }

    private int inserirClienteFicticio(String nome, String email, String senha) throws SQLException {
        try (Connection conn = ConexaoDB.getConexao()) {
            String sql = "INSERT INTO clientes (nome, email, senha) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, nome);
            stmt.setString(2, email);
            stmt.setString(3, senha);
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            } else {
                throw new SQLException("Erro ao inserir cliente fictício.");
            }
        }
    }

    private int obterEstoqueProduto(int produtoId) throws SQLException {
        try (Connection conn = ConexaoDB.getConexao()) {
            String sql = "SELECT estoque FROM produtos WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, produtoId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("estoque");
            } else {
                throw new SQLException("Produto não encontrado para verificar estoque.");
            }
        }
    }
}
