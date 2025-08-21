package validacao;

public class ValidadorCadastro {

    public static boolean validarNome(String nome) {
        return nome != null && nome.matches("^[A-Za-zÀ-ÖØ-öø-ÿ\\s'-]{2,50}$");
    }

    public static boolean validarEmail(String email) {
        return email != null && email.matches("^[\\w.0-9-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    }

    public static boolean validarSenha(String senha) {
        return senha != null && senha.length() >= 8;
    }
}
