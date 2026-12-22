package cl.acme.plataforma.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.acme.plataforma.model.Logro;

public interface LogroRepository extends JpaRepository<Logro, Long> {

    /** Logros de un usuario, del más reciente al más antiguo. */
    List<Logro> findByUsuarioCorreoOrderByFechaDescIdDesc(String correo);
}
