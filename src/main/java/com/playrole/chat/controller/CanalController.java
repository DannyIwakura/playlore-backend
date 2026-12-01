package com.playrole.chat.controller;

import com.playrole.chat.auth.CharacterSessionPrincipal;
import com.playrole.chat.dto.ActualizarEscenaDTO;
import com.playrole.chat.dto.BaneadoCanalDTO;
import com.playrole.chat.dto.CanalDTO;
import com.playrole.chat.dto.CrearCanalDTO;
import com.playrole.chat.dto.EditarCanalDTO;
import com.playrole.chat.dto.InvitacionCanalDTO;
import com.playrole.chat.dto.MiembroCanalDTO;
import com.playrole.chat.dto.UnirmeEscenaDTO;
import com.playrole.chat.dto.UnirmeEscenaRespuestaDTO;
import com.playrole.chat.enums.RolCanal;
import com.playrole.chat.service.CanalService;
import com.playrole.chat.service.InvitacionCanalService;
import com.playrole.exception.AccessDeniedException;
import com.playrole.model.Usuario;
import com.playrole.utils.AuthUtils;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/canales")
public class CanalController {

    private final CanalService canalService;
    private final InvitacionCanalService invitacionCanalService;

    public CanalController(CanalService canalService,
                           InvitacionCanalService invitacionCanalService) {
        this.canalService = canalService;
        this.invitacionCanalService = invitacionCanalService;
    }

    @GetMapping
    public ResponseEntity<List<CanalDTO>> listarCanales(Authentication authentication) {
        Integer personajeId = obtenerPersonajeId(authentication);
        return ResponseEntity.ok(canalService.listarCanalesDisponibles(personajeId, esStaff(authentication)));
    }

    @GetMapping("/unidos")
    public ResponseEntity<List<CanalDTO>> listarCanalesUnidos(Authentication authentication) {
        Integer personajeId = obtenerPersonajeId(authentication);
        return ResponseEntity.ok(canalService.listarCanalesUnidos(personajeId));
    }

    @GetMapping("/disponibles")
    public ResponseEntity<List<CanalDTO>> listarCanalesDisponibles(Authentication authentication) {
        Integer personajeId = obtenerPersonajeId(authentication);
        return ResponseEntity.ok(canalService.listarCanalesPublicosNoUnidos(personajeId, esStaff(authentication)));
    }

    @GetMapping("/escenas-abiertas")
    public ResponseEntity<List<CanalDTO>> listarEscenasAbiertas(Authentication authentication) {
        Integer personajeId = obtenerPersonajeId(authentication);
        return ResponseEntity.ok(canalService.listarEscenasAbiertas(personajeId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CanalDTO> obtenerCanal(@PathVariable Integer id, Authentication authentication) {
        Integer personajeId = obtenerPersonajeId(authentication);
        return ResponseEntity.ok(canalService.obtenerCanal(id, personajeId, esStaff(authentication)));
    }

    @PostMapping
    public ResponseEntity<CanalDTO> crearCanal(@RequestBody @Valid CrearCanalDTO dto,
                                                Authentication authentication) {
        Integer personajeId = obtenerPersonajeId(authentication);
        boolean esAdmin = esAdmin(authentication);
        return ResponseEntity.ok(canalService.crearCanal(dto, personajeId, esAdmin));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CanalDTO> editarCanal(@PathVariable Integer id,
                                                 @RequestBody @Valid EditarCanalDTO dto,
                                                 Authentication authentication) {
        Integer personajeId = obtenerPersonajeId(authentication);
        return ResponseEntity.ok(canalService.editarCanal(id, dto, personajeId));
    }

    @PutMapping("/{id}/escena")
    public ResponseEntity<CanalDTO> actualizarEscena(@PathVariable Integer id,
                                                      @RequestBody @Valid ActualizarEscenaDTO dto,
                                                      Authentication authentication) {
        Integer personajeId = obtenerPersonajeId(authentication);
        return ResponseEntity.ok(canalService.actualizarEscena(id, dto, personajeId));
    }

    /**
     * CTA que admite tanto sesión de personaje como JWT de usuario: en el
     * segundo caso el personaje se indica en el body y debe ser propio.
     */
    @PostMapping("/{id}/unirme-con-personaje")
    public ResponseEntity<UnirmeEscenaRespuestaDTO> unirmeConPersonaje(
            @PathVariable Integer id,
            @RequestBody(required = false) @Valid UnirmeEscenaDTO dto,
            Authentication authentication) {
        return ResponseEntity.ok(canalService.unirmeConPersonaje(
                id, dto == null ? new UnirmeEscenaDTO() : dto, authentication));
    }

    @PostMapping("/{id}/unirse")
    public ResponseEntity<Map<String, String>> unirse(@PathVariable Integer id,
                                                       Authentication authentication) {
        Integer personajeId = obtenerPersonajeId(authentication);
        Usuario usuario = AuthUtils.obtenerUsuario(authentication);
        canalService.unirseACanal(id, personajeId, esStaff(authentication), usuario);
        return ResponseEntity.ok(Map.of("mensaje", "Te has unido al canal"));
    }

    @PostMapping("/{id}/salir")
    public ResponseEntity<Map<String, String>> salir(@PathVariable Integer id,
                                                      Authentication authentication) {
        Integer personajeId = obtenerPersonajeId(authentication);
        canalService.salirDeCanal(id, personajeId);
        return ResponseEntity.ok(Map.of("mensaje", "Has salido del canal"));
    }

    @GetMapping("/invitables")
    public ResponseEntity<List<CanalDTO>> listarCanalesInvitables(Authentication authentication) {
        Integer personajeId = obtenerPersonajeId(authentication);
        return ResponseEntity.ok(canalService.listarCanalesPrivadosGestionables(personajeId));
    }

    @GetMapping("/invitaciones")
    public ResponseEntity<List<InvitacionCanalDTO>> listarInvitaciones(Authentication authentication) {
        Integer personajeId = obtenerPersonajeId(authentication);
        return ResponseEntity.ok(invitacionCanalService.listarPendientes(personajeId));
    }

    @PostMapping("/invitaciones/{invitacionId}/aceptar")
    public ResponseEntity<InvitacionCanalDTO> aceptarInvitacion(@PathVariable Integer invitacionId,
                                                                 Authentication authentication) {
        Integer personajeId = obtenerPersonajeId(authentication);
        return ResponseEntity.ok(invitacionCanalService.aceptar(invitacionId, personajeId));
    }

    @PostMapping("/invitaciones/{invitacionId}/rechazar")
    public ResponseEntity<InvitacionCanalDTO> rechazarInvitacion(@PathVariable Integer invitacionId,
                                                                  Authentication authentication) {
        Integer personajeId = obtenerPersonajeId(authentication);
        return ResponseEntity.ok(invitacionCanalService.rechazar(invitacionId, personajeId));
    }

    @PostMapping("/{id}/invitar")
    public ResponseEntity<Map<String, String>> invitar(@PathVariable Integer id,
                                                        @RequestBody Map<String, Integer> body,
                                                        Authentication authentication) {
        Integer personajeId = obtenerPersonajeId(authentication);
        invitacionCanalService.invitar(id, body.get("personajeId"), personajeId);
        return ResponseEntity.ok(Map.of("mensaje", "Invitación enviada"));
    }

    @DeleteMapping("/{id}/miembros/{personajeId}")
    public ResponseEntity<Map<String, String>> expulsar(@PathVariable Integer id,
                                                         @PathVariable Integer personajeId,
                                                         Authentication authentication) {
        Integer solicitanteId = obtenerPersonajeId(authentication);
        canalService.expulsarMiembro(id, personajeId, solicitanteId);
        return ResponseEntity.ok(Map.of("mensaje", "Miembro expulsado"));
    }

    @PostMapping("/{id}/miembros/{personajeId}/ban")
    public ResponseEntity<Map<String, String>> banear(@PathVariable Integer id,
                                                       @PathVariable Integer personajeId,
                                                       @RequestBody Map<String, String> body,
                                                       Authentication authentication) {
        Integer solicitanteId = obtenerPersonajeId(authentication);
        String duracion = body.get("duracion");
        canalService.banearMiembro(id, personajeId, solicitanteId, duracion);
        return ResponseEntity.ok(Map.of("mensaje", "Personaje baneado del canal"));
    }

    @PostMapping("/{id}/miembros/{personajeId}/silenciar")
    public ResponseEntity<Map<String, String>> silenciar(@PathVariable Integer id,
                                                          @PathVariable Integer personajeId,
                                                          @RequestBody Map<String, String> body,
                                                          Authentication authentication) {
        Integer solicitanteId = obtenerPersonajeId(authentication);
        String duracion = body.get("duracion");
        canalService.silenciarMiembro(id, personajeId, solicitanteId, duracion);
        return ResponseEntity.ok(Map.of("mensaje", "Personaje silenciado del canal"));
    }

    @DeleteMapping("/{id}/miembros/{personajeId}/silenciar")
    public ResponseEntity<Map<String, String>> desilenciar(@PathVariable Integer id,
                                                           @PathVariable Integer personajeId,
                                                           Authentication authentication) {
        Integer solicitanteId = obtenerPersonajeId(authentication);
        canalService.desilenciarMiembro(id, personajeId, solicitanteId);
        return ResponseEntity.ok(Map.of("mensaje", "Personaje desilenciado del canal"));
    }

    @DeleteMapping("/{id}/miembros/{personajeId}/ban")
    public ResponseEntity<Map<String, String>> desbanear(@PathVariable Integer id,
                                                         @PathVariable Integer personajeId,
                                                         Authentication authentication) {
        Integer solicitanteId = obtenerPersonajeId(authentication);
        canalService.desbanearMiembro(id, personajeId, solicitanteId);
        return ResponseEntity.ok(Map.of("mensaje", "Personaje desbaneado del canal"));
    }

    @GetMapping("/{id}/baneados")
    public ResponseEntity<List<BaneadoCanalDTO>> listarBaneados(@PathVariable Integer id,
                                                                Authentication authentication) {
        Integer personajeId = obtenerPersonajeId(authentication);
        return ResponseEntity.ok(canalService.listarBaneados(id, personajeId));
    }

    @PutMapping("/{id}/miembros/{personajeId}/rol")
    public ResponseEntity<Map<String, String>> cambiarRol(@PathVariable Integer id,
                                                           @PathVariable Integer personajeId,
                                                           @RequestBody Map<String, String> body,
                                                           Authentication authentication) {
        Integer solicitanteId = obtenerPersonajeId(authentication);
        RolCanal nuevoRol = RolCanal.valueOf(body.get("rol"));
        canalService.cambiarRol(id, personajeId, nuevoRol, solicitanteId);
        return ResponseEntity.ok(Map.of("mensaje", "Rol actualizado"));
    }

    @GetMapping("/{id}/miembros")
    public ResponseEntity<Page<MiembroCanalDTO>> listarMiembros(
            @PathVariable Integer id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        Integer personajeId = obtenerPersonajeId(authentication);
        return ResponseEntity.ok(canalService.listarMiembros(id, personajeId, page, size));
    }

    @GetMapping("/{id}/miembros/online")
    public ResponseEntity<List<MiembroCanalDTO>> listarMiembrosOnline(
            @PathVariable Integer id,
            Authentication authentication) {
        Integer personajeId = obtenerPersonajeId(authentication);
        return ResponseEntity.ok(canalService.listarMiembrosOnline(id, personajeId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> eliminarCanal(@PathVariable Integer id,
                                                              @RequestBody(required = false) Map<String, String> body,
                                                              Authentication authentication) {
        Integer personajeId = obtenerPersonajeId(authentication);
        String password = body == null ? null : body.get("password");
        canalService.eliminarCanal(id, personajeId, password);
        return ResponseEntity.ok(Map.of("mensaje", "Canal eliminado"));
    }

    @PutMapping("/{id}/imagen")
    public ResponseEntity<CanalDTO> actualizarImagen(@PathVariable Integer id,
                                                      @RequestPart("imagenFile") MultipartFile imagenFile,
                                                      Authentication authentication) {
        Integer personajeId = obtenerPersonajeId(authentication);
        return ResponseEntity.ok(canalService.actualizarImagen(id, imagenFile, personajeId));
    }

    @DeleteMapping("/{id}/imagen")
    public ResponseEntity<CanalDTO> eliminarImagen(@PathVariable Integer id,
                                                    Authentication authentication) {
        Integer personajeId = obtenerPersonajeId(authentication);
        return ResponseEntity.ok(canalService.eliminarImagen(id, personajeId));
    }

    private Integer obtenerPersonajeId(Authentication authentication) {
        if (authentication == null) {
            throw new AccessDeniedException("Se requiere una sesión de personaje activa");
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof CharacterSessionPrincipal cp) {
            return cp.getPersonajeId();
        }
        throw new AccessDeniedException("Se requiere una sesión de personaje activa");
    }

    private boolean esAdmin(Authentication authentication) {
        if (authentication == null) return false;
        Object principal = authentication.getPrincipal();
        if (principal instanceof CharacterSessionPrincipal cp) {
            return "ADMIN".equals(cp.getUsuarioRole());
        }
        return false;
    }

    private boolean esStaff(Authentication authentication) {
        return authentication != null && AuthUtils.esModerador(authentication);
    }
}
