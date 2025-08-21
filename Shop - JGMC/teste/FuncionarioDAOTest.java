package teste;
import org.junit.jupiter.api.*;

import Cadastro.Funcionario;
import dao.FuncionarioDAO;

import static org.junit.jupiter.api.Assertions.*;

public class FuncionarioDAOTest {

    @Test
    public void testRegistrarELoginFuncionario() {
        Funcionario f = new Funcionario();
        f.setNome("Teste Func");
        f.setEmail("func@teste.com");
        f.setSenha("1234");

        FuncionarioDAO.registrar(f);

        Funcionario logado = FuncionarioDAO.login("func@teste.com", "1234");
        assertNotNull(logado);
        assertEquals("Teste Func", logado.getNome());
    }
}
