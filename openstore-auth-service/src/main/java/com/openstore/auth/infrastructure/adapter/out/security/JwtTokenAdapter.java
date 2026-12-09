package com.openstore.auth.infrastructure.adapter.out.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import javax.crypto.SecretKey;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Component;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.openstore.auth.application.port.out.TokenPort;
import com.openstore.commons.security.JwtClaims;

/** Firma el JWT con HS256 y el mismo secreto con el que lo validan los demás servicios (openstore-commons). */
@Component
public class JwtTokenAdapter implements TokenPort {

    private static final String ISSUER = "openstore-auth-service";

    private final JwtEncoder encoder;
    private final Clock clock;

    public JwtTokenAdapter(SecretKey openStoreJwtKey, Clock clock) {
        this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(openStoreJwtKey));
        this.clock = clock;
    }

    @Override
    public String emitir(Long usuarioId, String username, Long tiendaId, String rol, Duration vigencia) {
        Instant ahora = clock.instant();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .subject(String.valueOf(usuarioId))
                .issuedAt(ahora)
                .expiresAt(ahora.plus(vigencia))
                .claim(JwtClaims.USERNAME, username)
                .claim(JwtClaims.TIENDA_ID, tiendaId)
                .claim(JwtClaims.ROL, rol)
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
