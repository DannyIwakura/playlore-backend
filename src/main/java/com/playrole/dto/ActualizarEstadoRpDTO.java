package com.playrole.dto;

import com.playrole.enums.EstadoRpPersonaje;

import jakarta.validation.constraints.Size;

public class ActualizarEstadoRpDTO {

    private EstadoRpPersonaje estadoRp;

    @Size(max = 140, message = "El mensaje de estado RP no puede superar 140 caracteres")
    private String mensajeEstadoRp;

    public EstadoRpPersonaje getEstadoRp() {
        return estadoRp;
    }

    public void setEstadoRp(EstadoRpPersonaje estadoRp) {
        this.estadoRp = estadoRp;
    }

    public String getMensajeEstadoRp() {
        return mensajeEstadoRp;
    }

    public void setMensajeEstadoRp(String mensajeEstadoRp) {
        this.mensajeEstadoRp = mensajeEstadoRp;
    }
}
