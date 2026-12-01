package com.playrole.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Petición para contactar al autor de un anuncio desde un personaje del usuario. */
public class ContactarAnuncioDTO {

    @NotNull(message = "El personajeId es obligatorio")
    private Integer personajeId;

    @Size(max = 500, message = "El mensaje no puede superar 500 caracteres")
    private String mensaje;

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
