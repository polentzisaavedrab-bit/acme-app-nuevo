package cl.acme.plataforma.dto;

import java.nio.charset.StandardCharsets;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos que llegan desde el formulario de registro, con sus validaciones. */
public class RegistroForm {

    /** BCrypt solo procesa los primeros 72 bytes de una contraseña. */
    private static final int MAXIMO_BYTES_BCRYPT = 72;

    @NotBlank(message = "Ingresa tu nombre completo")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    private String nombreCompleto;

    @NotBlank(message = "Ingresa tu correo electrónico")
    @Email(message = "Ingresa un correo válido, por ejemplo nombre@acme.cl")
    @Size(max = 150, message = "El correo no puede superar los 150 caracteres")
    private String correo;

    @NotBlank(message = "Ingresa tu cargo")
    @Size(max = 80, message = "El cargo no puede superar los 80 caracteres")
    private String cargo;

    @NotBlank(message = "Ingresa una contraseña")
    @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
    private String password;

    private String confirmarPassword;

    @AssertTrue(message = "Las contraseñas no coinciden")
    public boolean isPasswordConfirmada() {
        return password == null || password.equals(confirmarPassword);
    }

    @AssertTrue(message = "La contraseña es demasiado larga")
    public boolean isPasswordDentroDelLimite() {
        return password == null
                || password.getBytes(StandardCharsets.UTF_8).length <= MAXIMO_BYTES_BCRYPT;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getCorreo() {
        return correo;
    }

    /** Quita espacios accidentales antes de validar el formato. */
    public void setCorreo(String correo) {
        this.correo = correo == null ? null : correo.strip();
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmarPassword() {
        return confirmarPassword;
    }

    public void setConfirmarPassword(String confirmarPassword) {
        this.confirmarPassword = confirmarPassword;
    }
}
