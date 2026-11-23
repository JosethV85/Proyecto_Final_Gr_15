package pe.edu.upn.motorsur.dto;

import pe.edu.upn.motorsur.model.Rol;
import pe.edu.upn.motorsur.model.Usuario;

public record UsuarioPublico(Long id, String nombre, String email, Rol rol, Long mecanicoId) {

    public static UsuarioPublico de(Usuario usuario) {
        Long mecanicoId = usuario.getMecanico() == null ? null : usuario.getMecanico().getId();
        return new UsuarioPublico(usuario.getId(), usuario.getNombre(), usuario.getEmail(),
                usuario.getRol(), mecanicoId);
    }
}
