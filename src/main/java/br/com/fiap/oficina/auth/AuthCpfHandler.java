package br.com.fiap.oficina.auth;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;

/**
 * Handler da Lambda para POST /auth/cpf (integrado ao API Gateway HTTP API).
 *
 * Corpo: {"cpf": "123.456.789-09"}
 * Respostas:
 *  200 {"token", "tokenType", "expiresIn"}
 *  400 CPF inválido ou corpo inválido
 *  401 cliente não encontrado
 *  403 cliente inativo
 *  500 erro interno (sem detalhes ao cliente)
 */
public class AuthCpfHandler implements RequestHandler<APIGatewayV2HTTPEvent, APIGatewayV2HTTPResponse> {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final TypeReference<Map<String, Object>> MAPA = new TypeReference<>() {};

    private final AuthService servico;

    /** Chamado pelo runtime da Lambda. A configuração vem de variáveis de ambiente. */
    public AuthCpfHandler() {
        this(criarServicoDeAmbiente());
    }

    /** Usado nos testes. */
    AuthCpfHandler(AuthService servico) {
        this.servico = servico;
    }

    @Override
    public APIGatewayV2HTTPResponse handleRequest(APIGatewayV2HTTPEvent evento, Context contexto) {
        try {
            String corpo = evento.getBody() == null ? "" : evento.getBody();
            Map<String, Object> dados = JSON.readValue(corpo, MAPA);
            Object cpf = dados.get("cpf");

            AuthService.RespostaAuth resposta = servico.autenticar(cpf == null ? null : cpf.toString());

            return switch (resposta.resultado()) {
                case AUTENTICADO -> responder(200, Map.of(
                        "token", resposta.token(),
                        "tokenType", "Bearer",
                        "expiresIn", resposta.expiresIn()));
                case CPF_INVALIDO -> responder(400, Map.of("erro", "CPF inválido"));
                case CLIENTE_NAO_ENCONTRADO -> responder(401, Map.of("erro", "Cliente não encontrado"));
                case CLIENTE_INATIVO -> responder(403, Map.of("erro", "Cliente inativo"));
            };
        } catch (JsonProcessingException e) {
            return responder(400, Map.of("erro", "Corpo da requisição inválido"));
        } catch (RuntimeException e) {
            // Não registramos o CPF nem a mensagem completa do erro, para não vazar dado pessoal.
            contexto.getLogger().log("Falha na autenticação: " + e.getClass().getSimpleName());
            return responder(500, Map.of("erro", "Erro interno"));
        }
    }

    private static APIGatewayV2HTTPResponse responder(int status, Map<String, ?> corpo) {
        try {
            return APIGatewayV2HTTPResponse.builder()
                    .withStatusCode(status)
                    .withHeaders(Map.of("Content-Type", "application/json"))
                    .withBody(JSON.writeValueAsString(corpo))
                    .build();
        } catch (JsonProcessingException e) {
            return APIGatewayV2HTTPResponse.builder().withStatusCode(500).build();
        }
    }

    private static AuthService criarServicoDeAmbiente() {
        String url = obrigatoria("DB_URL");
        String usuario = obrigatoria("DB_USER");
        String senha = obrigatoria("DB_PASSWORD");
        String segredo = obrigatoria("JWT_SECRET");
        long expiracaoMs = Long.parseLong(System.getenv().getOrDefault("JWT_EXPIRATION_MS", "3600000"));

        return new AuthService(
                new JdbcClienteAuthRepository(url, usuario, senha),
                new JwtEmissor(segredo, expiracaoMs));
    }

    private static String obrigatoria(String nome) {
        String valor = System.getenv(nome);
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException("Variável de ambiente obrigatória ausente: " + nome);
        }
        return valor;
    }
}
