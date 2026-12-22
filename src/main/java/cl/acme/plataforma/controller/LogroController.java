package cl.acme.plataforma.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import cl.acme.plataforma.dto.LogroForm;
import cl.acme.plataforma.service.LogroService;
import jakarta.validation.Valid;

/**
 * Listado y creación de logros. El dueño se obtiene siempre de la sesión,
 * nunca del formulario, para que nadie pueda operar sobre logros ajenos.
 */
@Controller
@RequestMapping("/logros")
public class LogroController {

    private final LogroService logroService;

    public LogroController(LogroService logroService) {
        this.logroService = logroService;
    }

    @GetMapping
    public String listar(Principal principal, @ModelAttribute LogroForm logroForm, Model model) {
        return mostrarPagina(principal, model);
    }

    @PostMapping
    public String agregar(Principal principal, @Valid @ModelAttribute LogroForm logroForm,
            BindingResult resultado, Model model, RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            return mostrarPagina(principal, model);
        }
        logroService.agregar(principal.getName(), logroForm);
        // Redirigir evita que el logro se duplique al recargar la página.
        redirect.addFlashAttribute("mensaje", "Logro agregado");
        return "redirect:/logros";
    }

    private String mostrarPagina(Principal principal, Model model) {
        model.addAttribute("logros", logroService.listarPorUsuario(principal.getName()));
        return "logros";
    }
}
