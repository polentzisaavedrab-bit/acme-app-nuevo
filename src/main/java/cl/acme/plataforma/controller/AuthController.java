package cl.acme.plataforma.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import cl.acme.plataforma.dto.RegistroForm;
import cl.acme.plataforma.exception.CorreoYaRegistradoException;
import cl.acme.plataforma.service.UsuarioService;
import jakarta.validation.Valid;

/** Páginas públicas. El POST de /login lo procesa Spring Security. */
@Controller
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/login")
    public String mostrarLogin(Principal principal) {
        return principal == null ? "login" : "redirect:/dashboard";
    }

    @GetMapping("/registro")
    public String mostrarRegistro(Principal principal, @ModelAttribute RegistroForm registroForm) {
        return principal == null ? "registro" : "redirect:/dashboard";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute RegistroForm registroForm, BindingResult resultado) {
        if (resultado.hasErrors()) {
            return "registro";
        }
        try {
            usuarioService.registrar(registroForm);
        } catch (CorreoYaRegistradoException e) {
            resultado.rejectValue("correo", "duplicado", e.getMessage());
            return "registro";
        }
        return "redirect:/login?registrado";
    }
}
