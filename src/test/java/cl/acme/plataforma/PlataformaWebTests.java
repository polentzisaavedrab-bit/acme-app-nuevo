package cl.acme.plataforma;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import cl.acme.plataforma.model.Usuario;
import cl.acme.plataforma.repository.LogroRepository;
import cl.acme.plataforma.repository.UsuarioRepository;

/** Comprueba los requisitos del sistema de extremo a extremo, usando SQLite. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PlataformaWebTests {

    private static final String ANA = "ana@example.com";
    private static final String LUIS = "luis@example.com";
    private static final String CLAVE = "clave-de-prueba";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UsuarioRepository usuarios;
    @Autowired
    private LogroRepository logros;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void limpiarBase() {
        logros.deleteAll();
        usuarios.deleteAll();
    }

    @Test
    void registroGuardaLaPasswordEncriptada() throws Exception {
        registrar(ANA, CLAVE, CLAVE).andExpect(redirectedUrl("/login?registrado"));

        Usuario ana = usuarios.findByCorreo(ANA).orElseThrow();
        assertThat(ana.getPassword()).isNotEqualTo(CLAVE);
        assertThat(passwordEncoder.matches(CLAVE, ana.getPassword())).isTrue();
    }

    @Test
    void registroRechazaCorreoRepetidoAunqueCambienLasMayusculas() throws Exception {
        registrar(ANA, CLAVE, CLAVE);

        registrar("ANA@Example.com", CLAVE, CLAVE)
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ya existe una cuenta con este correo")));
        assertThat(usuarios.count()).isEqualTo(1);
    }

    @Test
    void registrosSimultaneosCreanUnaSolaCuenta() throws Exception {
        int intentos = 4;
        CountDownLatch partida = new CountDownLatch(1);
        List<Future<Integer>> respuestas = new ArrayList<>();
        try (ExecutorService hilos = Executors.newFixedThreadPool(intentos)) {
            for (int i = 0; i < intentos; i++) {
                respuestas.add(hilos.submit(() -> {
                    partida.await();
                    return registrar(ANA, CLAVE, CLAVE).andReturn().getResponse().getStatus();
                }));
            }
            partida.countDown();
        }

        // Uno redirige al login (302) y el resto vuelve al formulario con el error (200).
        assertThat(respuestas).extracting(Future::get).containsExactlyInAnyOrder(302, 200, 200, 200);
        assertThat(usuarios.count()).isEqualTo(1);
    }

    @Test
    void registroValidaLosDatos() throws Exception {
        registrar("no-es-correo", "corta", "distinta")
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("registroForm", "correo", "password", "passwordConfirmada"))
                .andExpect(content().string(containsString("Las contraseñas no coinciden")));
        // 40 caracteres, pero 80 bytes: supera el máximo de BCrypt.
        String larga = "ñ".repeat(40);
        registrar(ANA, larga, larga)
                .andExpect(content().string(containsString("La contraseña es demasiado larga")));
        assertThat(usuarios.count()).isZero();
    }

    @Test
    void loginAceptaSoloCredencialesCorrectas() throws Exception {
        registrar(ANA, CLAVE, CLAVE);

        mvc.perform(formLogin().userParameter("correo").user(ANA).password(CLAVE))
                .andExpect(authenticated().withUsername(ANA))
                .andExpect(redirectedUrl("/dashboard"));
        mvc.perform(formLogin().userParameter("correo").user(ANA).password("incorrecta"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
        mvc.perform(formLogin().userParameter("correo").user("nadie@example.com").password(CLAVE))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }

    @ParameterizedTest
    @ValueSource(strings = { "/", "/dashboard", "/logros" })
    void sinSesionRedirigeAlLogin(String ruta) throws Exception {
        mvc.perform(get(ruta)).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
    }

    @Test
    void cadaUsuarioVeSoloSusLogros() throws Exception {
        registrar(ANA, CLAVE, CLAVE);
        registrar(LUIS, CLAVE, CLAVE);

        agregarLogro(ANA, "Certificación Java", "2026-01-31").andExpect(redirectedUrl("/logros"));

        for (String ruta : new String[] { "/logros", "/dashboard" }) {
            mvc.perform(get(ruta).with(user(ANA)))
                    .andExpect(content().string(containsString("Certificación Java")))
                    .andExpect(content().string(containsString("31-01-2026")));
            mvc.perform(get(ruta).with(user(LUIS)))
                    .andExpect(status().isOk())
                    .andExpect(content().string(not(containsString("Certificación Java"))));
        }
        assertThat(jdbc.queryForObject("SELECT CAST(fecha AS TEXT) FROM logros", String.class))
                .isEqualTo("2026-01-31");
    }

    @Test
    void logrosSeOrdenanDelMasRecienteAlMasAntiguo() throws Exception {
        registrar(ANA, CLAVE, CLAVE);
        agregarLogro(ANA, "Antiguo", "2024-05-10");
        agregarLogro(ANA, "Reciente", "2026-02-01");
        agregarLogro(ANA, "Intermedio", "2025-12-31");

        assertThat(logros.findByUsuarioCorreoOrderByFechaDescIdDesc(ANA))
                .extracting("titulo").containsExactly("Reciente", "Intermedio", "Antiguo");
    }

    @Test
    void logroRechazaDatosInvalidos() throws Exception {
        registrar(ANA, CLAVE, CLAVE);

        agregarLogro(ANA, "", LocalDate.now().plusDays(1).toString())
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("logroForm", "titulo", "fecha"));
        agregarLogro(ANA, "Título", "no-es-fecha")
                .andExpect(content().string(containsString("Ingresa una fecha válida")));
        assertThat(logros.count()).isZero();
    }

    @Test
    void elContenidoDelUsuarioSeMuestraEscapado() throws Exception {
        registrar(ANA, CLAVE, CLAVE);
        agregarLogro(ANA, "<script>alert(1)</script>", "2026-01-01");

        mvc.perform(get("/logros").with(user(ANA)))
                .andExpect(content().string(not(containsString("<script>alert(1)"))));
    }

    private ResultActions registrar(String correo, String password, String confirmacion) throws Exception {
        return mvc.perform(post("/registro").with(csrf())
                .param("nombreCompleto", "Persona de Prueba")
                .param("correo", correo)
                .param("cargo", "Analista")
                .param("password", password)
                .param("confirmarPassword", confirmacion));
    }

    private ResultActions agregarLogro(String correo, String titulo, String fecha) throws Exception {
        return mvc.perform(post("/logros").with(user(correo)).with(csrf())
                .param("titulo", titulo)
                .param("fecha", fecha)
                .param("descripcion", "Descripción de prueba"));
    }
}
