package teste;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

import Cadastro.Produto;
import conexao.ConexaoDB;
import dao.ProdutoDAO;

import java.sql.*;

public class ProdutoDAOTest {

    private Produto produtoTeste;

    @BeforeEach
    public void setup() {
        produtoTeste = new Produto();
        produtoTeste.setNome("Teste Produto");
        produtoTeste.setPreco(10.0);
        produtoTeste.setEstoque(100);
    }

    @AfterEach
    public void tearDown() throws SQLException {
        if (produtoTeste.getId() != 0) {
            ProdutoDAO.remover(produtoTeste.getId());
        } else {
            try (Connection conn = ConexaoDB.getConexao()) {
                String sql = "SELECT id FROM produtos WHERE nome = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, produtoTeste.getNome());
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    ProdutoDAO.remover(rs.getInt("id"));
                }
            }
        }
    }

    @Test
    public void testInserirEditarRemoverProduto() throws SQLException {
        // Inserir produto
        ProdutoDAO.inserir(produtoTeste);

        // Pega o id do produto inserido
        try (Connection conn = ConexaoDB.getConexao()) {
            String sql = "SELECT id FROM produtos WHERE nome = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, produtoTeste.getNome());
            ResultSet rs = stmt.executeQuery();
            assertTrue(rs.next(), "Produto não foi inserido.");
            produtoTeste.setId(rs.getInt("id"));
        }

        // Editar produto
        produtoTeste.setNome("Produto Editado");
        produtoTeste.setPreco(20.0);
        produtoTeste.setEstoque(50);
        ProdutoDAO.editar(produtoTeste);

        // Verificar edição
        try (Connection conn = ConexaoDB.getConexao()) {
            String sql = "SELECT * FROM produtos WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, produtoTeste.getId());
            ResultSet rs = stmt.executeQuery();
            assertTrue(rs.next(), "Produto não encontrado após edição.");
            assertEquals("Produto Editado", rs.getString("nome"));
            assertEquals(20.0, rs.getDouble("preco"));
            assertEquals(50, rs.getInt("estoque"));
        }

        // Remover produto
        ProdutoDAO.remover(produtoTeste.getId());

        // Verificar remoção
        try (Connection conn = ConexaoDB.getConexao()) {
            String sql = "SELECT * FROM produtos WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, produtoTeste.getId());
            ResultSet rs = stmt.executeQuery();
            assertFalse(rs.next(), "Produto não foi removido.");
            produtoTeste.setId(0); // evita remover de novo no @AfterEach
        }
    }
}
