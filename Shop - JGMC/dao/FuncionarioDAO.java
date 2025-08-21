package dao;

import java.sql.*;

import Cadastro.Funcionario;
import conexao.ConexaoDB;

public class FuncionarioDAO {
    public static void registrar(Funcionario funcionario) {
        try (Connection conn = ConexaoDB.getConexao()) {
            String sql = "INSERT INTO funcionarios (nome, email, senha) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, funcionario.getNome());
            stmt.setString(2, funcionario.getEmail());
            stmt.setString(3, funcionario.getSenha());
            stmt.executeUpdate();
            System.out.println("✅ Funcionário registrado com sucesso.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static Funcionario login(String email, String senha) {
        try (Connection conn = ConexaoDB.getConexao()) {
            String sql = "SELECT * FROM funcionarios WHERE email = ? AND senha = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, email);
            stmt.setString(2, senha);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Funcionario f = new Funcionario();
                f.setId(rs.getInt("id"));
                f.setNome(rs.getString("nome"));
                f.setEmail(rs.getString("email"));
                f.setSenha(rs.getString("senha"));
                return f;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
