package cl.acme.plataforma.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import cl.acme.plataforma.model.Usuario;
import cl.acme.plataforma.service.UsuarioService;

/** Le indica a Spring Security cómo obtener un usuario desde nuestra base de datos. */
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioService usuarioService;

    public UsuarioDetailsService(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @Override
    public UserDetails loadUserByUsername(String correo) {
        Usuario usuario = usuarioService.buscarPorCorreo(correo);
        return User.withUsername(usuario.getCorreo())
                .password(usuario.getPassword())
                .roles("EMPLEADO")
                .build();
    }
}
