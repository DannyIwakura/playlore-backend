package com.playrole.api;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.playrole.enums.EstadoPersonaje;
import com.playrole.enums.EstadoRpPersonaje;
import com.playrole.enums.RolUsuario;
import com.playrole.model.Anuncio;
import com.playrole.model.PerfilPersonaje;
import com.playrole.model.Usuario;
import com.playrole.repository.AnuncioRepository;
import com.playrole.repository.PerfilPersonajeRepositoryInterface;
import com.playrole.repository.UsuarioRepositoryInterface;
import com.playrole.security.CustomUserDetails;
import com.playrole.utils.JwtUtils;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EstadoRpIntegracionTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UsuarioRepositoryInterface usuarioRepo;
    @Autowired
    private PerfilPersonajeRepositoryInterface personajeRepo;
    @Autowired
    private AnuncioRepository anuncioRepo;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtUtils jwtUtils;

    @BeforeEach
    void limpiarBase() {
        anuncioRepo.deleteAll();
        personajeRepo.deleteAll();
        usuarioRepo.deleteAll();
    }

    private Usuario crearUsuario(String nombre, RolUsuario rol) {
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setEmail(nombre + "@test.com");
        u.setPassword(passwordEncoder.encode("Password123"));
        u.setRol(rol);
        u.setAvatar("avatar.png");
        u.setFechaRegistro(new Date());
        u.setUltimaConexion(new Date());
        return usuarioRepo.save(u);
    }

    private String token(Usuario u) {
        return jwtUtils.generarToken(new CustomUserDetails(u));
    }

    private PerfilPersonaje crearPersonaje(Usuario owner, String nombre) {
        PerfilPersonaje p = new PerfilPersonaje();
        p.setNombre(nombre);
        p.setGenero("masculino");
        p.setRaza("Elfo");
        p.setClase("Mago");
        p.setEdadPersonaje(25);
        p.setEstado(EstadoPersonaje.ACTIVO);
        p.setAvatar("/images/avatar.png");
        p.setUserId(owner);
        p.setFechaCreacion(new Date());
        return personajeRepo.save(p);
    }

    @Test
    void actualizarEstadoRp_guardaMensajeSaneadoYPublicaEnLaRespuesta() throws Exception {
        Usuario owner = crearUsuario("owner", RolUsuario.USER);
        PerfilPersonaje p = crearPersonaje(owner, "Kael");

        mockMvc.perform(put("/personajes/" + p.getIdPersonaje() + "/estado-rp")
                        .header("Authorization", "Bearer " + token(owner))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estadoRp\":\"BUSCANDO_ROL\",\"mensajeEstadoRp\":\"<b>Busco campaña</b>\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estadoRp").value("BUSCANDO_ROL"))
                .andExpect(jsonPath("$.mensajeEstadoRp").value("Busco campaña"));

        assertEquals(EstadoRpPersonaje.BUSCANDO_ROL,
                personajeRepo.findById(p.getIdPersonaje()).orElseThrow().getEstadoRp());
    }

    @Test
    void actualizarEstadoRp_otroUsuario_devuelve403() throws Exception {
        Usuario owner = crearUsuario("owner", RolUsuario.USER);
        Usuario otro = crearUsuario("otro", RolUsuario.USER);
        PerfilPersonaje p = crearPersonaje(owner, "Kael");

        mockMvc.perform(put("/personajes/" + p.getIdPersonaje() + "/estado-rp")
                        .header("Authorization", "Bearer " + token(otro))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estadoRp\":\"OCUPADO\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void actualizarEstadoRp_mensajeDemasiadoLargo_devuelve400() throws Exception {
        Usuario owner = crearUsuario("owner", RolUsuario.USER);
        PerfilPersonaje p = crearPersonaje(owner, "Kael");
        String largo = "a".repeat(141);

        mockMvc.perform(put("/personajes/" + p.getIdPersonaje() + "/estado-rp")
                        .header("Authorization", "Bearer " + token(owner))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estadoRp\":\"DISPONIBLE\",\"mensajeEstadoRp\":\"" + largo + "\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void buscarPersonajes_soloBuscandoRol_devuelveSoloLosQueBuscanRol() throws Exception {
        Usuario owner = crearUsuario("owner", RolUsuario.USER);
        Usuario lector = crearUsuario("lector", RolUsuario.USER);
        PerfilPersonaje buscando = crearPersonaje(owner, "Kael");
        buscando.setEstadoRp(EstadoRpPersonaje.BUSCANDO_ROL);
        personajeRepo.save(buscando);
        crearPersonaje(owner, "Mira");

        mockMvc.perform(get("/personajes/buscar")
                        .param("soloBuscandoRol", "true")
                        .header("Authorization", "Bearer " + token(lector)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].idPersonaje").value(buscando.getIdPersonaje()));
    }

    @Test
    void recomendados_ordenaPorCompatibilidadYExplicaLasRazones() throws Exception {
        Usuario yo = crearUsuario("yo", RolUsuario.USER);
        Usuario otro = crearUsuario("otro", RolUsuario.USER);
        PerfilPersonaje mio = crearPersonaje(yo, "Yo");

        Anuncio propio = new Anuncio();
        propio.setContenido("<p>Mi anuncio</p>");
        propio.setActivo(true);
        propio.setPersonaje(mio);
        propio.setTipoEscena(com.playrole.enums.TipoEscenaAnuncio.CASUAL);
        propio.setRitmo(com.playrole.enums.RitmoAnuncio.LENTO);
        propio.setFormato(com.playrole.enums.FormatoAnuncio.TEXTO);
        propio.setFechaCreacion(new Date());
        anuncioRepo.save(propio);

        PerfilPersonaje candidato = crearPersonaje(otro, "Kael");
        candidato.setEstadoRp(EstadoRpPersonaje.BUSCANDO_ROL);
        personajeRepo.save(candidato);
        Anuncio compatible = new Anuncio();
        compatible.setContenido("<p>Compatible</p>");
        compatible.setActivo(true);
        compatible.setPersonaje(candidato);
        compatible.setTipoEscena(com.playrole.enums.TipoEscenaAnuncio.CASUAL);
        compatible.setRitmo(com.playrole.enums.RitmoAnuncio.LENTO);
        compatible.setFormato(com.playrole.enums.FormatoAnuncio.TEXTO);
        compatible.setFechaCreacion(new Date());
        anuncioRepo.save(compatible);

        PerfilPersonaje otroPersonaje = crearPersonaje(otro, "Mira");
        Anuncio noCompatible = new Anuncio();
        noCompatible.setContenido("<p>Otro</p>");
        noCompatible.setActivo(true);
        noCompatible.setPersonaje(otroPersonaje);
        noCompatible.setTipoEscena(com.playrole.enums.TipoEscenaAnuncio.ONE_SHOT);
        noCompatible.setRitmo(com.playrole.enums.RitmoAnuncio.RAPIDO);
        noCompatible.setFormato(com.playrole.enums.FormatoAnuncio.VOZ);
        noCompatible.setFechaCreacion(new Date());
        anuncioRepo.save(noCompatible);

        mockMvc.perform(get("/anuncios/recomendados")
                        .header("Authorization", "Bearer " + token(yo)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].anuncio.idAnuncio").value(compatible.getIdAnuncio()))
                .andExpect(jsonPath("$[0].score").value(org.hamcrest.Matchers.greaterThan(0)))
                .andExpect(jsonPath("$[0].razones").isNotEmpty());
    }

    @Test
    void listarAnuncios_soloBuscandoRol_filtraPorElEstadoDelAutor() throws Exception {
        Usuario owner = crearUsuario("owner", RolUsuario.USER);
        Usuario lector = crearUsuario("lector", RolUsuario.USER);
        PerfilPersonaje buscando = crearPersonaje(owner, "Kael");
        buscando.setEstadoRp(EstadoRpPersonaje.BUSCANDO_ROL);
        personajeRepo.save(buscando);
        PerfilPersonaje ocupado = crearPersonaje(owner, "Mira");
        ocupado.setEstadoRp(EstadoRpPersonaje.OCUPADO);
        personajeRepo.save(ocupado);

        Anuncio a1 = new Anuncio();
        a1.setContenido("<p>Buscando rol</p>");
        a1.setActivo(true);
        a1.setPersonaje(buscando);
        a1.setFechaCreacion(new Date());
        anuncioRepo.save(a1);
        Anuncio a2 = new Anuncio();
        a2.setContenido("<p>Ocupado</p>");
        a2.setActivo(true);
        a2.setPersonaje(ocupado);
        a2.setFechaCreacion(new Date());
        anuncioRepo.save(a2);

        mockMvc.perform(get("/anuncios")
                        .param("soloOnline", "false")
                        .param("soloBuscandoRol", "true")
                        .header("Authorization", "Bearer " + token(lector)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.anuncios", hasSize(1)))
                .andExpect(jsonPath("$.anuncios[0].personajeId").value(buscando.getIdPersonaje()))
                .andExpect(jsonPath("$.anuncios[0].estadoRp").value("BUSCANDO_ROL"));
    }
}
