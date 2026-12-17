package br.com.fiap.oficina.auth;

import java.util.Optional;

/**
 * Porta de consulta do cliente para autenticação.
 */
public interface ClienteAuthRepository {

    /**
     * @param cpfDigitos CPF somente com dígitos.
     * @return o cliente, se existir.
     */
    Optional<ClienteAuth> buscarPorCpf(String cpfDigitos);

    record ClienteAuth(long id, boolean ativo) {
    }
}
