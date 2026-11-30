package com.playrole.dto;

public class GuardadoRespuestaDTO {

    private Integer anuncioId;
    private boolean guardado;
    private long totalGuardados;

    public GuardadoRespuestaDTO() {
    }

    public GuardadoRespuestaDTO(Integer anuncioId, boolean guardado, long totalGuardados) {
        this.anuncioId = anuncioId;
        this.guardado = guardado;
        this.totalGuardados = totalGuardados;
    }

    public Integer getAnuncioId() {
        return anuncioId;
    }

    public void setAnuncioId(Integer anuncioId) {
        this.anuncioId = anuncioId;
    }

    public boolean isGuardado() {
        return guardado;
    }

    public void setGuardado(boolean guardado) {
        this.guardado = guardado;
    }

    public long getTotalGuardados() {
        return totalGuardados;
    }

    public void setTotalGuardados(long totalGuardados) {
        this.totalGuardados = totalGuardados;
    }
}
