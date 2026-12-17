package br.com.fiap.oficina.auth;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * Emite JWT (HS256) para o cliente autenticado.
 *
 * Claims:
 *  - sub: id do cliente na base (não o CPF, para não expor dado pessoal no token);
 *  - perfil: "CLIENTE", para distinguir de tokens de usuários internos;
 *  - iat / exp.
 *
 * O segredo vem em Base64 e precisa ser o mesmo configurado na aplicação principal (JWT_SECRET).
 */
public class JwtEmissor {

    public static final String PERFIL_CLIENTE = "CLIENTE";

    private final SecretKey chave;
    private final long expiracaoMs;

    public JwtEmissor(String segredoBase64, long expiracaoMs) {
        this.chave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(segredoBase64));
        this.expiracaoMs = expiracaoMs;
    }

    public String emitir(long clienteId) {
        Date agora = new Date();
        return Jwts.builder()
                .subject(String.valueOf(clienteId))
                .claim("perfil", PERFIL_CLIENTE)
                .issuedAt(agora)
                .expiration(new Date(agora.getTime() + expiracaoMs))
                .signWith(chave)
                .compact();
    }

    public long getExpiracaoSegundos() {
        return expiracaoMs / 1000;
    }

    SecretKey getChave() {
        return chave;
    }
}
