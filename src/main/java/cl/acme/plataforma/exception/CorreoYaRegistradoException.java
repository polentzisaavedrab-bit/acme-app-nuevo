package cl.acme.plataforma.exception;

/** Se lanza al intentar registrar un correo que ya pertenece a otra cuenta. */
public class CorreoYaRegistradoException extends RuntimeException {

    public CorreoYaRegistradoException() {
        super("Ya existe una cuenta con este correo");
    }
}
