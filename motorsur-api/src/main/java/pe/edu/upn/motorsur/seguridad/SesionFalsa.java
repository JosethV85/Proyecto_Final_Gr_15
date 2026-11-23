package pe.edu.upn.motorsur.seguridad;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.upn.motorsur.model.Rol;
import pe.edu.upn.motorsur.model.Usuario;

@Component
public class SesionFalsa {

    public record Sesion(Long usuarioId, Rol rol) {
    }

    private final boolean exigirToken;

    public SesionFalsa(@Value("${motorsur.exigir-token:false}") boolean exigirToken) {
        this.exigirToken = exigirToken;
    }

    public String crearToken(Usuario usuario) {
        String texto = usuario.getId() + ":" + usuario.getRol().name();
        return Base64.getEncoder().encodeToString(texto.getBytes(StandardCharsets.UTF_8));
    }

    public Sesion exigir(String cabeceraAuthorization) {
        if (cabeceraAuthorization == null || cabeceraAuthorization.isBlank()) {
            if (!exigirToken) {
                return new Sesion(1L, Rol.ADMIN);
            }
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No autenticado: falta el token");
        }
        if (!cabeceraAuthorization.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Cabecera Authorization inválida");
        }

        try {
            String token = cabeceraAuthorization.substring("Bearer ".length()).trim();
            String texto = new String(Base64.getDecoder().decode(token), StandardCharsets.UTF_8);
            String[] partes = texto.split(":");
            return new Sesion(Long.parseLong(partes[0]), Rol.valueOf(partes[1]));
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token inválido");
        }
    }

    public Sesion exigirRol(String cabeceraAuthorization, Rol... permitidos) {
        Sesion sesion = exigir(cabeceraAuthorization);
        if (!Arrays.asList(permitidos).contains(sesion.rol())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Tu rol (" + sesion.rol() + ") no permite esta operación");
        }
        return sesion;
    }
}
