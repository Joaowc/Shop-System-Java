package dao;
import java.sql.*;

import Cadastro.Cliente;
import conexao.ConexaoDB;

public class ClienteDAO {
    public static void registrar(Cliente cliente) {
        try (Connection conn = ConexaoDB.getConexao()) {
            String sql = "INSERT INTO clientes (nome, email, senha) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, cliente.getNome());
            stmt.setString(2, cliente.getEmail());
            stmt.setString(3, cliente.getSenha());
            stmt.executeUpdate();
            System.out.println("✅ Cliente registrado com sucesso.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static Cliente login(String email, String senha) {
        try (Connection conn = ConexaoDB.getConexao()) {
            String sql = "SELECT * FROM clientes WHERE email = ? AND senha = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, email);
            stmt.setString(2, senha);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Cliente c = new Cliente();
                c.setId(rs.getInt("id"));
                c.setNome(rs.getString("nome"));
                c.setEmail(rs.getString("email"));
                c.setSenha(rs.getString("senha"));
                return c;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
