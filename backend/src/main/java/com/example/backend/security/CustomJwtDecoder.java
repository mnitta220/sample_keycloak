package com.example.backend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.security.interfaces.RSAPublicKey;
import java.security.KeyFactory;
import java.security.spec.RSAPublicKeySpec;
import java.math.BigInteger;
import java.util.Base64;

@Configuration
public class CustomJwtDecoder {

    @Bean
    public JwtDecoder jwtDecoder() {
        try {
            // Keycloakから取得した公開鍵の値（nとe）
            String n = "uzsbxTCxtTh37YZ6ZP--ime94L4Sq01xLqY0QBKTNTO7y5B0nZrul-ahfsVdaxNz8ZiY8b0CSi554XSX9JISnwsej6X4tQfYFR8VvTIbirnjB79SvjeAfeUG7o9bDZiAUEBzw6PV3ZT9r7DWZU92gwS_1SqNaJz1DjQ1p2ROhYlQRa7zMajMGchRt0zEkG13TkhcySAhRF-6Ij7zpbQnT7u5nnzZHM3w0j_ZPK6Z-Q4U8rMasILfBLQCw4du0caHK5NKaaBmkmyBIGcB2LeYIZ7THpRFb3nO4K-JuL8dTsqHMBbUNc-4-k3Qn4xluhQrRiI6KOqaRPausjXMHwiO1w";
            String e = "AQAB";
            
            RSAPublicKeySpec spec = new RSAPublicKeySpec(
                new BigInteger(1, Base64.getUrlDecoder().decode(n)),
                new BigInteger(1, Base64.getUrlDecoder().decode(e))
            );
            
            KeyFactory factory = KeyFactory.getInstance("RSA");
            RSAPublicKey publicKey = (RSAPublicKey) factory.generatePublic(spec);
            
            return NimbusJwtDecoder.withPublicKey(publicKey).build();
        } catch (Exception e) {
            throw new RuntimeException("JWTデコーダーの初期化エラー", e);
        }
    }
}
