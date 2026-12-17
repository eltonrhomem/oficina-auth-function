package br.com.fiap.oficina.auth;

import br.com.fiap.oficina.auth.ClienteAuthRepository.ClienteAuth;

import java.util.Optional;

/**
 * Regra de autenticação por CPF:
 *  1. valida o CPF;
 *  2. consulta o cliente (existência);
 *  3. verifica se o cliente está ativo (status);
 *  4. emite o JWT.
 */
public class AuthService {

    public enum Resultado {
        AUTENTICADO,
        CPF_INVALIDO,
        CLIENTE_NAO_ENCONTRADO,
        CLIENTE_INATIVO
    }

    public record RespostaAuth(Resultado resultado, String token, long expiresIn) {

        static RespostaAuth semToken(Resultado resultado) {
            return new RespostaAuth(resultado, null, 0);
        }
    }

    private final ClienteAuthRepository repositorio;
    private final JwtEmissor emissor;

    public AuthService(ClienteAuthRepository repositorio, JwtEmissor emissor) {
        this.repositorio = repositorio;
        this.emissor = emissor;
    }

    public RespostaAuth autenticar(String cpfInformado) {
        if (!CpfValidator.isValido(cpfInformado)) {
            return RespostaAuth.semToken(Resultado.CPF_INVALIDO);
        }

        String digitos = cpfInformado.replaceAll("\\D", "");

        Optional<ClienteAuth> cliente = repositorio.buscarPorCpf(digitos);
        if (cliente.isEmpty()) {
            return RespostaAuth.semToken(Resultado.CLIENTE_NAO_ENCONTRADO);
        }
        if (!cliente.get().ativo()) {
            return RespostaAuth.semToken(Resultado.CLIENTE_INATIVO);
        }

        String token = emissor.emitir(cliente.get().id());
        return new RespostaAuth(Resultado.AUTENTICADO, token, emissor.getExpiracaoSegundos());
    }
}
