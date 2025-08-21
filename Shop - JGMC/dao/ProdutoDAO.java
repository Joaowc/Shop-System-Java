package dao;
import java.sql.*;

import Cadastro.Produto;
import conexao.ConexaoDB;

public class ProdutoDAO {
    public static void inserir(Produto p) {
        try (Connection conn = ConexaoDB.getConexao()) {
            String sql = "INSERT INTO produtos (nome, preco, estoque) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, p.getNome());
            stmt.setDouble(2, p.getPreco());
            stmt.setInt(3, p.getEstoque());
            stmt.executeUpdate();
            System.out.println("✅ Produto cadastrado.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void listarTodos() {
        try (Connection conn = ConexaoDB.getConexao()) {
            String sql = "SELECT * FROM produtos";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            System.out.println("----- PRODUTOS DISPONÍVEIS -----");
            while (rs.next()) {
                System.out.printf("ID: %d | Nome: %s | Preço: R$%.2f | Estoque: %d%n",
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getDouble("preco"),
                        rs.getInt("estoque"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static Produto buscarPorId(int id) {
        Produto p = null;
        try (Connection conn = ConexaoDB.getConexao()) {
            String sql = "SELECT * FROM produtos WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                p = new Produto();
                p.setId(rs.getInt("id"));
                p.setNome(rs.getString("nome"));
                p.setPreco(rs.getDouble("preco"));
                p.setEstoque(rs.getInt("estoque"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return p;
    }

    public static void editar(Produto p) {
        try (Connection conn = ConexaoDB.getConexao()) {
            String sql = "UPDATE produtos SET nome = ?, preco = ?, estoque = ? WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, p.getNome());
            stmt.setDouble(2, p.getPreco());
            stmt.setInt(3, p.getEstoque());
            stmt.setInt(4, p.getId());
            stmt.executeUpdate();
            System.out.println("✏️ Produto atualizado.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void remover(int id) {
        try (Connection conn = ConexaoDB.getConexao()) {
            String sql = "DELETE FROM produtos WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            stmt.executeUpdate();
            System.out.println("🗑️ Produto removido.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
