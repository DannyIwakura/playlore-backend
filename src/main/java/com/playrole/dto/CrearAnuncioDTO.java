package com.playrole.dto;

import java.util.ArrayList;
import java.util.List;

import com.playrole.enums.FormatoAnuncio;
import com.playrole.enums.RitmoAnuncio;
import com.playrole.enums.TipoEscenaAnuncio;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CrearAnuncioDTO {

    @NotBlank(message = "El contenido del anuncio es obligatorio")
    @Size(max = 10000, message = "El contenido no puede superar 10000 caracteres")
    private String contenido;

    /** Opcional: la UI permite publicar sin categorías. */
    private List<Integer> categoriaIds = new ArrayList<>();

    /** Opcional con JWT de usuario; se ignora con JWT de sesión de personaje. */
    private Integer personajeId;

    private TipoEscenaAnuncio tipoEscena;
    private RitmoAnuncio ritmo;
    private FormatoAnuncio formato;

    @Size(max = 280, message = "El campo 'busco' no puede superar 280 caracteres")
    private String busco;

    @Size(max = 280, message = "La disponibilidad no puede superar 280 caracteres")
    private String disponibilidad;

    @Size(max = 60, message = "La zona horaria no puede superar 60 caracteres")
    private String zonaHoraria;

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public List<Integer> getCategoriaIds() {
        return categoriaIds;
    }

    public void setCategoriaIds(List<Integer> categoriaIds) {
        this.categoriaIds = categoriaIds;
    }

    public Integer getPersonajeId() {
        return personajeId;
    }

    public void setPersonajeId(Integer personajeId) {
        this.personajeId = personajeId;
    }

    public TipoEscenaAnuncio getTipoEscena() {
        return tipoEscena;
    }

    public void setTipoEscena(TipoEscenaAnuncio tipoEscena) {
        this.tipoEscena = tipoEscena;
    }

    public RitmoAnuncio getRitmo() {
        return ritmo;
    }

    public void setRitmo(RitmoAnuncio ritmo) {
        this.ritmo = ritmo;
    }

    public FormatoAnuncio getFormato() {
        return formato;
    }

    public void setFormato(FormatoAnuncio formato) {
        this.formato = formato;
    }

    public String getBusco() {
        return busco;
    }

    public void setBusco(String busco) {
        this.busco = busco;
    }

    public String getDisponibilidad() {
        return disponibilidad;
    }

    public void setDisponibilidad(String disponibilidad) {
        this.disponibilidad = disponibilidad;
    }

    public String getZonaHoraria() {
        return zonaHoraria;
    }

    public void setZonaHoraria(String zonaHoraria) {
        this.zonaHoraria = zonaHoraria;
    }
}
