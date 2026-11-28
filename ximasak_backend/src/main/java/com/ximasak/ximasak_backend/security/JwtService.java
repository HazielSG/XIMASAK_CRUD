package com.ximasak.ximasak_backend.security;

import com.ximasak.ximasak_backend.models.UsuarioModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class JwtService {

    private final JwtEncoder encoder;
    private final long horas;

    public JwtService(JwtEncoder encoder, @Value("${app.jwt.expira-horas:8}") long horas) {
        this.encoder = encoder;
        this.horas = horas;
    }

    public String generar(UsuarioModel usuario) {
        Instant ahora = Instant.now();

        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .subject(usuario.getUsername())
                .issuedAt(ahora)
                .expiresAt(ahora.plus(horas, ChronoUnit.HOURS))
                .claim("rol", usuario.getRol());

        if (usuario.getIdTecnico() != null) {
            claims.claim("idTecnico", usuario.getIdTecnico());
        }

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
    }
}