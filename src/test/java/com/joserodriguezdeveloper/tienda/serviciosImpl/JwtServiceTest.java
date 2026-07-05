package com.joserodriguezdeveloper.tienda.serviciosImpl;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    private static final String TEST_SECRET = "7j4b8AzkK75FF4MXLG0wVRbehPlE3o0KuDbUDIbXwDI=";
    private JwtService jwtService;
    private SecretKey secretKey;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(TEST_SECRET);
        secretKey = Keys.hmacShaKeyFor(TEST_SECRET.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void extractUsername_ConTokenValido_DeberiaRetornarUsuario() {
        // Arrange
        String username = "usuarioTest";
        String token = Jwts.builder()
                .subject(username)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(secretKey)
                .compact();

        // Act
        String extractedUsername = jwtService.extractUsername(token);

        // Assert
        assertEquals(username, extractedUsername);
    }

    @Test
    void extractUsername_ConTokenExpirado_DeberiaLanzarExpiredJwtException() {
        // Arrange
        String username = "usuarioExpirado";
        String token = Jwts.builder()
                .subject(username)
                .issuedAt(new Date(System.currentTimeMillis() - 120000))
                .expiration(new Date(System.currentTimeMillis() - 60000))
                .signWith(secretKey)
                .compact();

        // Act & Assert
        assertThrows(ExpiredJwtException.class, () -> {
            jwtService.extractUsername(token);
        });
    }

    @Test
    void extractUsername_ConFirmaInvalida_DeberiaLanzarSignatureException() {
        // Arrange
        String username = "usuarioHack";
        SecretKey claveIncorrecta = Keys.hmacShaKeyFor("7j4b8AzkK75FF4MXLG0wVRbehPlE3o0KuDbUDIbXwD__".getBytes(StandardCharsets.UTF_8));
        String token = Jwts.builder()
                .subject(username)
                .signWith(claveIncorrecta)
                .compact();

        // Act & Assert
        assertThrows(SignatureException.class, () -> {
            jwtService.extractUsername(token);
        });
    }

    @Test
    void extractUsername_ConTokenMalformado_DeberiaLanzarMalformedJwtException() {
        // Arrange
        String tokenMalformado = "token.invalido.malformado";

        // Act & Assert
        assertThrows(MalformedJwtException.class, () -> {
            jwtService.extractUsername(tokenMalformado);
        });
    }
}
