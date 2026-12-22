package cl.acme.plataforma.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import cl.acme.plataforma.model.Logro;
import cl.acme.plataforma.service.LogroService;
import cl.acme.plataforma.service.UsuarioService;

/** Página principal del usuario: su perfil y sus logros más recientes. */
@Controller
public class DashboardController {

    private static final int LOGROS_RECIENTES = 3;

    private final UsuarioService usuarioService;
    private final LogroService logroService;

    public DashboardController(UsuarioService usuarioService, LogroService logroService) {
        this.usuarioService = usuarioService;
        this.logroService = logroService;
    }

    @GetMapping("/")
    public String inicio() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String mostrarDashboard(Principal principal, Model model) {
        List<Logro> logros = logroService.listarPorUsuario(principal.getName());
        model.addAttribute("usuario", usuarioService.buscarPorCorreo(principal.getName()));
        model.addAttribute("totalLogros", logros.size());
        model.addAttribute("logrosRecientes", logros.stream().limit(LOGROS_RECIENTES).toList());
        return "dashboard";
    }
}
