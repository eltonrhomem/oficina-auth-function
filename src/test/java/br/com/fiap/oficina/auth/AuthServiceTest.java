package br.com.fiap.oficina.auth;

import br.com.fiap.oficina.auth.AuthService.Resultado;
import br.com.fiap.oficina.auth.ClienteAuthRepository.ClienteAuth;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class AuthServiceTest {

    private static final String SEGREDO = "M2RhIyaNLkUF4z3aldc7pJ43TBFb3V7ZEnT6Eex6b5A=";
    private static final String CPF_VALIDO = "529.982.247-25";

    @Test
    void autenticaClienteAtivo() {
        AuthService servico = servico(cpf -> Optional.of(new ClienteAuth(7L, true)));

        AuthService.RespostaAuth resposta = servico.autenticar(CPF_VALIDO);

        assertEquals(Resultado.AUTENTICADO, resposta.resultado());
        assertNotNull(resposta.token());
        assertEquals(3600, resposta.expiresIn());
    }

    @Test
    void recusaCpfInvalidoSemConsultarBanco() {
        boolean[] consultou = {false};
        AuthService servico = servico(cpf -> {
            consultou[0] = true;
            return Optional.empty();
        });

        AuthService.RespostaAuth resposta = servico.autenticar("123");

        assertEquals(Resultado.CPF_INVALIDO, resposta.resultado());
        assertNull(resposta.token());
        assertEquals(false, consultou[0]);
    }

    @Test
    void recusaClienteNaoEncontrado() {
        AuthService servico = servico(cpf -> Optional.empty());

        AuthService.RespostaAuth resposta = servico.autenticar(CPF_VALIDO);

        assertEquals(Resultado.CLIENTE_NAO_ENCONTRADO, resposta.resultado());
        assertNull(resposta.token());
    }

    @Test
    void recusaClienteInativo() {
        AuthService servico = servico(cpf -> Optional.of(new ClienteAuth(7L, false)));

        AuthService.RespostaAuth resposta = servico.autenticar(CPF_VALIDO);

        assertEquals(Resultado.CLIENTE_INATIVO, resposta.resultado());
        assertNull(resposta.token());
    }

    @Test
    void consultaBancoSomenteComDigitos() {
        String[] recebido = {null};
        AuthService servico = servico(cpf -> {
            recebido[0] = cpf;
            return Optional.empty();
        });

        servico.autenticar(CPF_VALIDO);

        assertEquals("52998224725", recebido[0]);
    }

    private static AuthService servico(ClienteAuthRepository repositorio) {
        return new AuthService(repositorio, new JwtEmissor(SEGREDO, 3_600_000L));
    }
}
