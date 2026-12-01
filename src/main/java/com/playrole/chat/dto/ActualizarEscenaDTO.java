package com.playrole.chat.dto;

import jakarta.validation.constraints.Size;

/**
 * Actualización parcial del gancho/estado de escena de un canal (F15).
 * Los campos nullable significan "no tocar" para no romper clientes antiguos.
 */
public class ActualizarEscenaDTO {

    /** Texto plano; null = no tocar, cadena vacía = limpiar. */
    @Size(max = 140, message = "El gancho no puede exceder 140 caracteres")
    private String gancho;

    /** null = no tocar; true abre, false cierra. */
    private Boolean escenaAbierta;

    /** 1H, 24H, 7D, 30D o INDEFINIDA. Se aplica al abrir o al cambiar la duración. */
    private String escenaDuracion;

    public String getGancho() {
        return gancho;
    }

    public void setGancho(String gancho) {
        this.gancho = gancho;
    }

    public Boolean getEscenaAbierta() {
        return escenaAbierta;
    }

    public void setEscenaAbierta(Boolean escenaAbierta) {
        this.escenaAbierta = escenaAbierta;
    }

    public String getEscenaDuracion() {
        return escenaDuracion;
    }

    public void setEscenaDuracion(String escenaDuracion) {
        this.escenaDuracion = escenaDuracion;
    }
}
