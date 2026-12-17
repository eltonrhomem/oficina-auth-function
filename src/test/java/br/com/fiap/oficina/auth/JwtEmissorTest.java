package br.com.fiap.oficina.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class JwtEmissorTest {

    private static final String SEGREDO = "M2RhIyaNLkUF4z3aldc7pJ43TBFb3V7ZEnT6Eex6b5A=";

    @Test
    void tokenTemSubjectComIdDoClienteEPerfil() {
        JwtEmissor emissor = new JwtEmissor(SEGREDO, 3_600_000L);

        String token = emissor.emitir(42L);
        Claims claims = Jwts.parser().verifyWith(emissor.getChave()).build()
                .parseSignedClaims(token).getPayload();

        assertEquals("42", claims.getSubject());
        assertEquals(JwtEmissor.PERFIL_CLIENTE, claims.get("perfil"));
        assertNotNull(claims.getExpiration());
    }

    @Test
    void tokenNaoContemCpf() {
        JwtEmissor emissor = new JwtEmissor(SEGREDO, 3_600_000L);

        String token = emissor.emitir(42L);

        assertFalse(token.contains("52998224725"));
    }

    @Test
    void tokenAssinadoComOutroSegredoNaoEValido() {
        JwtEmissor emissor = new JwtEmissor(SEGREDO, 3_600_000L);
        JwtEmissor outro = new JwtEmissor("AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=", 3_600_000L);

        String token = emissor.emitir(42L);

        org.junit.jupiter.api.Assertions.assertThrows(io.jsonwebtoken.security.SignatureException.class,
                () -> Jwts.parser().verifyWith(outro.getChave()).build().parseSignedClaims(token));
    }
}
