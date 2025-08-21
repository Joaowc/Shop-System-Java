package dao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;

import conexao.ConexaoDB;

public class VendaDAO {
	public static void registrarCompra(int clienteId, int produtoId, int quantidade) {
		Connection conn = null;
		try {
			conn = ConexaoDB.getConexao();
			conn.setAutoCommit(false);

			String sqlCheck = "SELECT estoque, preco FROM produtos WHERE id = ?";
			PreparedStatement stCheck = conn.prepareStatement(sqlCheck);
			stCheck.setInt(1, produtoId);
			ResultSet rs = stCheck.executeQuery();

			if (rs.next() && rs.getInt("estoque") >= quantidade) {
				String sqlVenda = "INSERT INTO vendas (cliente_id, data_venda) VALUES (?, CURRENT_DATE())";
				PreparedStatement stVenda = conn.prepareStatement(sqlVenda, Statement.RETURN_GENERATED_KEYS);
				stVenda.setInt(1, clienteId);
				stVenda.executeUpdate();
				ResultSet keys = stVenda.getGeneratedKeys();
				keys.next();
				int vendaId = keys.getInt(1);

				String sqlVP = "INSERT INTO venda_produtos (venda_id, produto_id, quantidade) VALUES (?, ?, ?)";
				PreparedStatement stVP = conn.prepareStatement(sqlVP);
				stVP.setInt(1, vendaId);
				stVP.setInt(2, produtoId);
				stVP.setInt(3, quantidade);
				stVP.executeUpdate();

				String sqlUpd = "UPDATE produtos SET estoque = estoque - ? WHERE id = ?";
				PreparedStatement stUpd = conn.prepareStatement(sqlUpd);
				stUpd.setInt(1, quantidade);
				stUpd.setInt(2, produtoId);
				stUpd.executeUpdate();

				conn.commit();
				System.out.println("🛒 Compra registrada com sucesso!");
			} else {
				System.out.println("❌ Estoque insuficiente.");
				conn.rollback();
			}
		} catch (SQLException e) {
			try {
				if (conn != null)
					conn.rollback();
			} catch (SQLException ex) {
				ex.printStackTrace();
			}
			e.printStackTrace();
		} finally {
			try {
				if (conn != null)
					conn.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

	public static void listarComprasPorCliente(int clienteId) {
		String sqlVendas = """
				SELECT vendas.id, vendas.data_venda,
				       SUM(venda_produtos.quantidade) AS total_itens,
				       SUM(venda_produtos.quantidade * produtos.preco) AS total_valor
				FROM vendas
				JOIN venda_produtos ON vendas.id = venda_produtos.venda_id
				JOIN produtos ON venda_produtos.produto_id = produtos.id
				WHERE vendas.cliente_id = ?
				GROUP BY vendas.id, vendas.data_venda
				ORDER BY vendas.data_venda DESC
				""";

		try (Connection conn = ConexaoDB.getConexao(); PreparedStatement stmt = conn.prepareStatement(sqlVendas)) {
			stmt.setInt(1, clienteId);
			ResultSet rs = stmt.executeQuery();

			boolean temVendas = false;
			System.out.println("=== Histórico de Compras ===");
			while (rs.next()) {
				temVendas = true;
				int vendaId = rs.getInt("id");
				Timestamp dataVenda = rs.getTimestamp("data_venda");
				int totalItens = rs.getInt("total_itens");
				double totalValor = rs.getDouble("total_valor");

				System.out.printf(
						"Venda ID: %d | Data da compra: %s | Quantidade total de itens: %d | Valor total: R$ %.2f%n",
						vendaId, dataVenda.toLocalDateTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
						totalItens, totalValor);
			}

			if (!temVendas) {
				System.out.println("Você ainda não realizou nenhuma compra.");
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
}
