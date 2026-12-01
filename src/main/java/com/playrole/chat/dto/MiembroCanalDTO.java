package com.playrole.chat.dto;

import com.playrole.chat.model.MiembroCanal;
import java.util.Date;

public class MiembroCanalDTO {

    private Integer id;
    private Integer personajeId;
    private String personajeNombre;
    private String personajeAvatar;
    private String rol;
    private Date fechaUnion;
    private boolean online;
    private String status;
    private String estadoRp;
    private String mensajeEstadoRp;
    private Date silenciadoHasta;
    private boolean esStaff;

    public static MiembroCanalDTO fromEntity(MiembroCanal miembro) {
        MiembroCanalDTO dto = new MiembroCanalDTO();
        dto.setId(miembro.getIdMiembro());
        dto.setPersonajeId(miembro.getPersonaje().getIdPersonaje());
        dto.setPersonajeNombre(miembro.getPersonaje().getNombre());
        dto.setPersonajeAvatar(miembro.getPersonaje().getAvatar());
        dto.setRol(miembro.getRol().name());
        dto.setFechaUnion(miembro.getFechaUnion());
        dto.setSilenciadoHasta(miembro.getSilenciadoHasta());
        return dto;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getPersonajeId() { return personajeId; }
    public void setPersonajeId(Integer personajeId) { this.personajeId = personajeId; }

    public String getPersonajeNombre() { return personajeNombre; }
    public void setPersonajeNombre(String personajeNombre) { this.personajeNombre = personajeNombre; }

    public String getPersonajeAvatar() { return personajeAvatar; }
    public void setPersonajeAvatar(String personajeAvatar) { this.personajeAvatar = personajeAvatar; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public Date getFechaUnion() { return fechaUnion; }
    public void setFechaUnion(Date fechaUnion) { this.fechaUnion = fechaUnion; }

    public boolean isOnline() { return online; }
    public void setOnline(boolean online) { this.online = online; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getEstadoRp() { return estadoRp; }
    public void setEstadoRp(String estadoRp) { this.estadoRp = estadoRp; }

    public String getMensajeEstadoRp() { return mensajeEstadoRp; }
    public void setMensajeEstadoRp(String mensajeEstadoRp) { this.mensajeEstadoRp = mensajeEstadoRp; }

    public Date getSilenciadoHasta() { return silenciadoHasta; }
    public void setSilenciadoHasta(Date silenciadoHasta) { this.silenciadoHasta = silenciadoHasta; }

    public boolean isEsStaff() { return esStaff; }
    public void setEsStaff(boolean esStaff) { this.esStaff = esStaff; }
}
