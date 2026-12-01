package com.playrole.chat.dto;

import jakarta.validation.constraints.Size;

/**
 * CTA "unirme con este personaje" (F15). Con sesión de personaje el
 * personajeId se ignora; con JWT de usuario es obligatorio y debe ser propio.
 */
public class UnirmeEscenaDTO {

    private Integer personajeId;

    @Size(max = 500, message = "El mensaje no puede exceder 500 caracteres")
    private String mensaje;

    public UnirmeEscenaDTO() {
    }

    public Integer getPersonajeId() {
        return personajeId;
    }

    public void setPersonajeId(Integer personajeId) {
        this.personajeId = personajeId;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}
