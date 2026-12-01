package com.playrole.chat.dto;

/** Resultado del CTA: entra al canal o abre un DM con el anfitrión. */
public class UnirmeEscenaRespuestaDTO {

    /** CANAL o DM. */
    private String destino;
    private Integer canalId;
    private Integer personajeDestinoId;
    private Integer mensajeId;

    public UnirmeEscenaRespuestaDTO() {
    }

    public UnirmeEscenaRespuestaDTO(String destino, Integer canalId,
                                    Integer personajeDestinoId, Integer mensajeId) {
        this.destino = destino;
        this.canalId = canalId;
        this.personajeDestinoId = personajeDestinoId;
        this.mensajeId = mensajeId;
    }

    public String getDestino() {
        return destino;
    }

    public void setDestino(String destino) {
        this.destino = destino;
    }

    public Integer getCanalId() {
        return canalId;
    }

    public void setCanalId(Integer canalId) {
        this.canalId = canalId;
    }

    public Integer getPersonajeDestinoId() {
        return personajeDestinoId;
    }

    public void setPersonajeDestinoId(Integer personajeDestinoId) {
        this.personajeDestinoId = personajeDestinoId;
    }

    public Integer getMensajeId() {
        return mensajeId;
    }

    public void setMensajeId(Integer mensajeId) {
        this.mensajeId = mensajeId;
    }
}
