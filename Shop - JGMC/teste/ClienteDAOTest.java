package teste;
import org.junit.jupiter.api.*;

import Cadastro.Cliente;
import dao.ClienteDAO;

import static org.junit.jupiter.api.Assertions.*;

public class ClienteDAOTest {

    @Test
    public void testRegistrarELoginCliente() {
        Cliente c = new Cliente();
        c.setNome("João Cliente");
        c.setEmail("joao@cliente.com");
        c.setSenha("senha123");

        ClienteDAO.registrar(c);

        Cliente logado = ClienteDAO.login("joao@cliente.com", "senha123");
        assertNotNull(logado);
        assertEquals("João Cliente", logado.getNome());
    }
}
