package com.playrole.chat.controller;

import com.playrole.chat.service.PresenceService;
import com.playrole.dto.ActualizarEstadoRpDTO;
import com.playrole.dto.PerfilPersonajeDTO;
import com.playrole.exception.AccessDeniedException;
import com.playrole.exception.ResourceNotFoundException;
import com.playrole.model.PerfilPersonaje;
import com.playrole.repository.PerfilPersonajeRepositoryInterface;
import com.playrole.utils.AuthUtils;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/personajes")
public class PresenceController {

    private final PresenceService presenceService;
    private final PerfilPersonajeRepositoryInterface personajeRepository;

    public PresenceController(PresenceService presenceService,
                              PerfilPersonajeRepositoryInterface personajeRepository) {
        this.presenceService = presenceService;
        this.personajeRepository = personajeRepository;
    }

    @GetMapping("/{id}/online")
    public ResponseEntity<Map<String, Boolean>> checkOnline(@PathVariable Integer id) {
        return ResponseEntity.ok(Map.of("online", presenceService.isOnline(id)));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Void> updateStatus(@PathVariable Integer id,
                                             @RequestBody Map<String, String> body,
                                             Authentication authentication) {
        String status = body.get("status");
        if (status == null || status.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        comprobarPropiedadPersonaje(id, authentication);
        presenceService.updateStatus(id, status);
        return ResponseEntity.ok().build();
    }

    /** F13: estado RP persistido (buscando rol, en escena, no molestar...). */
    @PutMapping("/{id}/estado-rp")
    public PerfilPersonajeDTO actualizarEstadoRp(@PathVariable Integer id,
                                                 @Valid @RequestBody ActualizarEstadoRpDTO dto,
                                                 Authentication authentication) {
        PerfilPersonaje personaje = personajeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Personaje no encontrado"));
        comprobarPropiedad(personaje, authentication, "cambiar el estado RP");
        return presenceService.cambiarEstadoRp(personaje, dto.getEstadoRp(), dto.getMensajeEstadoRp());
    }

    private void comprobarPropiedadPersonaje(Integer id, Authentication authentication) {
        PerfilPersonaje personaje = personajeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Personaje no encontrado"));
        comprobarPropiedad(personaje, authentication, "cambiar el estado");
    }

    private void comprobarPropiedad(PerfilPersonaje personaje, Authentication authentication, String accion) {
        Integer userId = AuthUtils.obtenerUserId(authentication);
        if (!personaje.getUserId().getUserId().equals(userId) && !AuthUtils.esModerador(authentication)) {
            throw new AccessDeniedException("No puedes " + accion + " de un personaje que no es tuyo");
        }
    }
}
