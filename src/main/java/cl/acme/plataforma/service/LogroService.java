package cl.acme.plataforma.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.acme.plataforma.dto.LogroForm;
import cl.acme.plataforma.model.Logro;
import cl.acme.plataforma.model.Usuario;
import cl.acme.plataforma.repository.LogroRepository;

/** Reglas de negocio de los logros. Siempre trabaja sobre un usuario concreto. */
@Service
public class LogroService {

    private final LogroRepository logroRepository;
    private final UsuarioService usuarioService;

    public LogroService(LogroRepository logroRepository, UsuarioService usuarioService) {
        this.logroRepository = logroRepository;
        this.usuarioService = usuarioService;
    }

    @Transactional(readOnly = true)
    public List<Logro> listarPorUsuario(String correo) {
        return logroRepository.findByUsuarioCorreoOrderByFechaDescIdDesc(correo);
    }

    @Transactional
    public Logro agregar(String correo, LogroForm form) {
        Usuario usuario = usuarioService.buscarPorCorreo(correo);
        Logro logro = new Logro(
                form.getTitulo().strip(),
                form.getFecha(),
                form.getDescripcion().strip(),
                usuario);
        return logroRepository.save(logro);
    }
}
