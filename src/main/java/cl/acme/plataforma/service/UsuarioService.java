package cl.acme.plataforma.service;

import java.util.Locale;

import org.springframework.dao.DataAccessException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import cl.acme.plataforma.dto.RegistroForm;
import cl.acme.plataforma.exception.CorreoYaRegistradoException;
import cl.acme.plataforma.model.Usuario;
import cl.acme.plataforma.repository.UsuarioRepository;

/** Reglas de negocio de las cuentas de usuario. */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Crea una cuenta nueva y guarda la contraseña encriptada.
     *
     * @throws CorreoYaRegistradoException si el correo ya está en uso
     */
    public Usuario registrar(RegistroForm form) {
        String correo = normalizarCorreo(form.getCorreo());
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new CorreoYaRegistradoException();
        }

        Usuario usuario = new Usuario(
                form.getNombreCompleto().strip(),
                correo,
                passwordEncoder.encode(form.getPassword()),
                form.getCargo().strip());
        try {
            return usuarioRepository.saveAndFlush(usuario);
        } catch (DataAccessException e) {
            // Dos registros simultáneos pueden pasar la consulta anterior: la restricción
            // UNIQUE rechaza el segundo. Con SQLite, Spring no distingue ese error de otros
            // fallos de la base, por eso se vuelve a consultar antes de informar la causa.
            if (!usuarioRepository.existsByCorreo(correo)) {
                throw e;
            }
            throw new CorreoYaRegistradoException();
        }
    }

    public Usuario buscarPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(normalizarCorreo(correo))
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }

    /** Evita cuentas duplicadas que solo difieren en mayúsculas o espacios. */
    private String normalizarCorreo(String correo) {
        return correo.strip().toLowerCase(Locale.ROOT);
    }
}
