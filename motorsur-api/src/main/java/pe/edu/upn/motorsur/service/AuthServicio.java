package pe.edu.upn.motorsur.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.upn.motorsur.dto.LoginRequest;
import pe.edu.upn.motorsur.dto.LoginResponse;
import pe.edu.upn.motorsur.dto.UsuarioPublico;
import pe.edu.upn.motorsur.model.Usuario;
import pe.edu.upn.motorsur.repository.UsuarioRepositorio;
import pe.edu.upn.motorsur.seguridad.SesionFalsa;

@Service
public class AuthServicio {

    private final UsuarioRepositorio usuarioRepositorio;
    private final SesionFalsa sesion;

    public AuthServicio(UsuarioRepositorio usuarioRepositorio, SesionFalsa sesion) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.sesion = sesion;
    }

    @Transactional(readOnly = true)
    public LoginResponse autenticar(LoginRequest solicitud) {
        Usuario usuario = usuarioRepositorio.findByEmailIgnoreCase(solicitud.email().trim())
                .filter(u -> u.getPassword().equals(solicitud.password()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Correo o contraseña incorrectos"));
        return new LoginResponse(sesion.crearToken(usuario), UsuarioPublico.de(usuario));
    }
}
