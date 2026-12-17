package br.com.fiap.oficina.auth;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Consulta o cliente no PostgreSQL da aplicação principal.
 *
 * O CPF é comparado somente pelos dígitos, porque a aplicação grava o campo
 * cpf_cnpj do jeito que o usuário digita (com ou sem máscara).
 *
 * A coluna "ativo" ainda não existe no schema da aplicação. Ela precisa ser
 * criada antes do deploy (ver README, seção "Pré-requisitos do banco").
 */
public class JdbcClienteAuthRepository implements ClienteAuthRepository {

    private static final String SQL = """
            SELECT id, ativo
              FROM clientes
             WHERE regexp_replace(cpf_cnpj, '\\D', '', 'g') = ?
            """;

    private final String url;
    private final String usuario;
    private final String senha;

    public JdbcClienteAuthRepository(String url, String usuario, String senha) {
        this.url = url;
        this.usuario = usuario;
        this.senha = senha;
    }

    @Override
    public Optional<ClienteAuth> buscarPorCpf(String cpfDigitos) {
        try (Connection conexao = DriverManager.getConnection(url, usuario, senha);
             PreparedStatement stmt = conexao.prepareStatement(SQL)) {

            stmt.setString(1, cpfDigitos);

            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new ClienteAuth(rs.getLong("id"), rs.getBoolean("ativo")));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Falha ao consultar cliente no banco", e);
        }
    }
}
