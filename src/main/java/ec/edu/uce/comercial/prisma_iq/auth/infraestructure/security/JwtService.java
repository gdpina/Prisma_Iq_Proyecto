package ec.edu.uce.comercial.prisma_iq.auth.infraestructure.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import ec.edu.uce.comercial.prisma_iq.auth.domain.model.Usuario;

@Service
public class JwtService {

    private final String secretKey;
    private final long expirationSeconds;

    public JwtService(
            @Value("${prisma.security.jwt-secret:PrismaIqClaveSecretaSuperSeguraUce2026QuitoEcuador!}") String secretKey,
            @Value("${prisma.security.jwt-expiration-seconds:86400}") long expirationSeconds) {
        this.secretKey = secretKey;
        this.expirationSeconds = expirationSeconds;
    }

    public String generarToken(Usuario usuario) {
        long now = Instant.now().getEpochSecond();
        long exp = now + expirationSeconds;

        String headerJson = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
        String payloadJson = String.format(
                "{\"sub\":\"%s\",\"userId\":\"%s\",\"businessId\":\"%s\",\"branchId\":\"%s\",\"rol\":\"%s\",\"iat\":%d,\"exp\":%d}",
                escapar(usuario.getUsername()),
                usuario.getId(),
                usuario.getBusinessId(),
                usuario.getBranchId() != null ? usuario.getBranchId() : "",
                usuario.getRol().name(),
                now,
                exp);

        String headerB64 = base64UrlEncode(headerJson.getBytes(StandardCharsets.UTF_8));
        String payloadB64 = base64UrlEncode(payloadJson.getBytes(StandardCharsets.UTF_8));
        String datosFirmar = headerB64 + "." + payloadB64;
        String firmaB64 = firmarHmacSha256(datosFirmar);

        return datosFirmar + "." + firmaB64;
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

            String payloadJson = new String(Base64.getUrlDecoder().decode(partes[1]), StandardCharsets.UTF_8);
            Map<String, String> claims = parsearJsonPlano(payloadJson);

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

    private String escapar(String texto) {
        return texto.replace("\"", "\\\"");
    }

    private Map<String, String> parsearJsonPlano(String json) {
        Map<String, String> map = new HashMap<>();
        String limpio = json.trim();
        if (limpio.startsWith("{")) limpio = limpio.substring(1);
        if (limpio.endsWith("}")) limpio = limpio.substring(0, limpio.length() - 1);

        for (String par : limpio.split(",")) {
            String[] kv = par.split(":", 2);
            if (kv.length == 2) {
                String k = kv[0].trim().replace("\"", "");
                String v = kv[1].trim().replace("\"", "");
                map.put(k, v);
            }
        }
        return map;
    }
}