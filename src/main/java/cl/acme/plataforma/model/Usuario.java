package cl.acme.plataforma.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Empleado de ACME con acceso a la plataforma. */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre_completo", nullable = false, length = 100)
    private String nombreCompleto;

    @Column(nullable = false, unique = true, length = 150)
    private String correo;

    /** Hash BCrypt; nunca la contraseña original. */
    @Column(nullable = false, length = 100)
    private String password;

    @Column(nullable = false, length = 80)
    private String cargo;

    /** Constructor requerido por JPA. */
    protected Usuario() {
    }

    public Usuario(String nombreCompleto, String correo, String password, String cargo) {
        this.nombreCompleto = nombreCompleto;
        this.correo = correo;
        this.password = password;
        this.cargo = cargo;
    }

    public Long getId() {
        return id;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getCorreo() {
        return correo;
    }

    public String getPassword() {
        return password;
    }

    public String getCargo() {
        return cargo;
    }
}
