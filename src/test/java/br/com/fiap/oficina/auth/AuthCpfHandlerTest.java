package br.com.fiap.oficina.auth;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPResponse;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthCpfHandlerTest {

    private static final String SEGREDO = "M2RhIyaNLkUF4z3aldc7pJ43TBFb3V7ZEnT6Eex6b5A=";

    @Test
    void retorna200ComTokenParaClienteAtivo() {
        AuthCpfHandler handler = handler(cpf -> Optional.of(new ClienteAuthRepository.ClienteAuth(1L, true)));

        APIGatewayV2HTTPResponse resposta = handler.handleRequest(evento("{\"cpf\":\"52998224725\"}"), contexto());

        assertEquals(200, resposta.getStatusCode());
        assertTrue(resposta.getBody().contains("\"token\""));
        assertTrue(resposta.getBody().contains("\"tokenType\":\"Bearer\""));
    }

    @Test
    void retorna400ParaCpfInvalido() {
        AuthCpfHandler handler = handler(cpf -> Optional.empty());

        APIGatewayV2HTTPResponse resposta = handler.handleRequest(evento("{\"cpf\":\"123\"}"), contexto());

        assertEquals(400, resposta.getStatusCode());
    }

    @Test
    void retorna400ParaCorpoInvalido() {
        AuthCpfHandler handler = handler(cpf -> Optional.empty());

        APIGatewayV2HTTPResponse resposta = handler.handleRequest(evento("isto nao e json"), contexto());

        assertEquals(400, resposta.getStatusCode());
    }

    @Test
    void retorna400ParaCorpoAusente() {
        AuthCpfHandler handler = handler(cpf -> Optional.empty());

        APIGatewayV2HTTPResponse resposta = handler.handleRequest(evento(null), contexto());

        assertEquals(400, resposta.getStatusCode());
    }

    @Test
    void retorna401ParaClienteNaoEncontrado() {
        AuthCpfHandler handler = handler(cpf -> Optional.empty());

        APIGatewayV2HTTPResponse resposta = handler.handleRequest(evento("{\"cpf\":\"52998224725\"}"), contexto());

        assertEquals(401, resposta.getStatusCode());
    }

    @Test
    void retorna403ParaClienteInativo() {
        AuthCpfHandler handler = handler(cpf -> Optional.of(new ClienteAuthRepository.ClienteAuth(1L, false)));

        APIGatewayV2HTTPResponse resposta = handler.handleRequest(evento("{\"cpf\":\"52998224725\"}"), contexto());

        assertEquals(403, resposta.getStatusCode());
    }

    @Test
    void retorna500SemVazarDetalhesQuandoBancoFalha() {
        AuthCpfHandler handler = handler(cpf -> {
            throw new IllegalStateException("senha do banco: segredo123");
        });

        APIGatewayV2HTTPResponse resposta = handler.handleRequest(evento("{\"cpf\":\"52998224725\"}"), contexto());

        assertEquals(500, resposta.getStatusCode());
        assertTrue(!resposta.getBody().contains("segredo123"));
    }

    private static AuthCpfHandler handler(ClienteAuthRepository repositorio) {
        return new AuthCpfHandler(new AuthService(repositorio, new JwtEmissor(SEGREDO, 3_600_000L)));
    }

    private static APIGatewayV2HTTPEvent evento(String corpo) {
        APIGatewayV2HTTPEvent evento = new APIGatewayV2HTTPEvent();
        evento.setBody(corpo);
        return evento;
    }

    private static Context contexto() {
        Context contexto = mock(Context.class);
        LambdaLogger logger = mock(LambdaLogger.class);
        when(contexto.getLogger()).thenReturn(logger);
        return contexto;
    }
}
