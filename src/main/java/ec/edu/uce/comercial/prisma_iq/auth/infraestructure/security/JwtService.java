package ec.edu.uce.comercial.prisma_iq.auth.infraestructure.security;

import ec.edu.uce.comercial.prisma_iq.auth.domain.model.Usuario;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Service
public class JwtService {

    private final String secretKey;
    private final long expirationSeconds;
    private final JsonMapper jsonMapper;

    public JwtService(
            @Value("${prisma.security.jwt-secret:PrismaIqClaveSecretaSuperSeguraUce2026QuitoEcuador!}") String secretKey,
            @Value("${prisma.security.jwt-expiration-seconds:86400}") long expirationSeconds) {
        this.secretKey = secretKey;
        this.expirationSeconds = expirationSeconds;
        this.jsonMapper = JsonMapper.builder().build();
    }

    public String generarToken(Usuario usuario) {
        try {
            long now = Instant.now().getEpochSecond();
            long exp = now + expirationSeconds;

            Map<String, Object> header = Map.of("alg", "HS256", "typ", "JWT");
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("sub", usuario.getUsername());
            payload.put("userId", usuario.getId().toString());
            payload.put("businessId", usuario.getBusinessId().toString());
            payload.put("branchId", usuario.getBranchId() != null ? usuario.getBranchId().toString() : "");
            payload.put("rol", usuario.getRol().name());
            payload.put("iat", now);
            payload.put("exp", exp);

            String headerB64 = base64UrlEncode(jsonMapper.writeValueAsBytes(header));
            String payloadB64 = base64UrlEncode(jsonMapper.writeValueAsBytes(payload));
            String datosFirmar = headerB64 + "." + payloadB64;
            String firmaB64 = firmarHmacSha256(datosFirmar);

            return datosFirmar + "." + firmaB64;
        } catch (Exception e) {
            throw new IllegalStateException("Error generando token JWT", e);
        }
    }

    public Map<String, String> validarYExtraerClaims(String token) {
        try {
            String[] partes = token.split("\\.");
            if (partes.length != 3) return null;

            String datosFirmar = partes[0] + "." + partes[1];
            String firmaEsperada = firmarHmacSha256(datosFirmar);

            if (!MessageDigest.isEqual(
                    firmaEsperada.getBytes(StandardCharsets.UTF_8),
                    partes[2].getBytes(StandardCharsets.UTF_8))) {
                return null;
            }

            byte[] payloadBytes = Base64.getUrlDecoder().decode(partes[1]);
            Map<String, Object> rawClaims = jsonMapper.readValue(payloadBytes, new TypeReference<>() {});
            Map<String, String> claims = new LinkedHashMap<>();
            rawClaims.forEach((k, v) -> claims.put(k, v != null ? v.toString() : ""));

            long exp = Long.parseLong(claims.getOrDefault("exp", "0"));
            if (Instant.now().getEpochSecond() > exp) {
                return null;
            }
            return claims;
        } catch (Exception e) {
            return null;
        }
    }

    private String firmarHmacSha256(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec keySpec = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(keySpec);
            return base64UrlEncode(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Error firmando JWT", e);
        }
    }

    private String base64UrlEncode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}