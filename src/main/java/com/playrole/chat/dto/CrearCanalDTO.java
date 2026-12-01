package com.playrole.chat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CrearCanalDTO {

    @NotBlank(message = "El nombre del canal es obligatorio")
    @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
    private String nombre;

    @Size(max = 500, message = "La descripción no puede exceder 500 caracteres")
    private String descripcion;

    private boolean privado;

    /** Gancho opcional de la escena (F15). Se sanea a texto plano en el servicio. */
    @Size(max = 140, message = "El gancho no puede exceder 140 caracteres")
    private String gancho;

    /** Permite crear el canal ya con la escena abierta (F15). */
    private boolean escenaAbierta;

    /** 1H, 24H, 7D, 30D o INDEFINIDA. Solo se usa si escenaAbierta es true. */
    private String escenaDuracion;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public boolean isPrivado() { return privado; }
    public void setPrivado(boolean privado) { this.privado = privado; }

    public String getGancho() { return gancho; }
    public void setGancho(String gancho) { this.gancho = gancho; }

    public boolean isEscenaAbierta() { return escenaAbierta; }
    public void setEscenaAbierta(boolean escenaAbierta) { this.escenaAbierta = escenaAbierta; }

    public String getEscenaDuracion() { return escenaDuracion; }
    public void setEscenaDuracion(String escenaDuracion) { this.escenaDuracion = escenaDuracion; }
}
