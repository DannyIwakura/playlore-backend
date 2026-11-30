package com.playrole.dto;

public class ContactoAnuncioRespuestaDTO {

    private Integer anuncioId;
    private Integer personajeDestinoId;
    private Integer conversacionPersonajeId;
    private Integer mensajeId;
    private int contactos;

    public ContactoAnuncioRespuestaDTO() {
    }

    public ContactoAnuncioRespuestaDTO(Integer anuncioId, Integer personajeDestinoId,
            Integer conversacionPersonajeId, Integer mensajeId, int contactos) {
        this.anuncioId = anuncioId;
        this.personajeDestinoId = personajeDestinoId;
        this.conversacionPersonajeId = conversacionPersonajeId;
        this.mensajeId = mensajeId;
        this.contactos = contactos;
    }

    public Integer getAnuncioId() {
        return anuncioId;
    }

    public void setAnuncioId(Integer anuncioId) {
        this.anuncioId = anuncioId;
    }

    public Integer getPersonajeDestinoId() {
        return personajeDestinoId;
    }

    public void setPersonajeDestinoId(Integer personajeDestinoId) {
        this.personajeDestinoId = personajeDestinoId;
    }

    public Integer getConversacionPersonajeId() {
        return conversacionPersonajeId;
    }

    public void setConversacionPersonajeId(Integer conversacionPersonajeId) {
        this.conversacionPersonajeId = conversacionPersonajeId;
    }

    public Integer getMensajeId() {
        return mensajeId;
    }

    public void setMensajeId(Integer mensajeId) {
        this.mensajeId = mensajeId;
    }

    public int getContactos() {
        return contactos;
    }

    public void setContactos(int contactos) {
        this.contactos = contactos;
    }
}
