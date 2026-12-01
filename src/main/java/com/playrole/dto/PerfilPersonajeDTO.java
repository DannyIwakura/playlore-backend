package com.playrole.dto;

import java.util.Date;

import org.hibernate.validator.constraints.URL;

import com.playrole.enums.EstadoPersonaje;
import com.playrole.enums.EstadoRpPersonaje;
import com.playrole.model.PerfilPersonaje;
import com.playrole.model.Usuario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class PerfilPersonajeDTO {
	private Integer idPersonaje;
	@NotBlank(message = "El nombre no puede estar vacío")
    @Size(min = 3,  max = 50, message = "El nombre debe de estar entre 3 y 50 caracteres")
    private String nombre;
	@Positive(message = "La edad debe ser un número positivo")
    private Integer edadPersonaje;
	@NotBlank(message = "El genero del personaje no puede estar vacío")
	private String genero;
	@URL(message = "El avatar debe ser una URL válida")
	@Size(max = 2000, message = "El avatar no puede superar 2000 caracteres")
    private String avatar;
	@Size(max = 10000, message = "El trasfondo no puede superar 10000 caracteres")
    private String trasfondo;
	@Size(max = 10000, message = "La raza no puede superar 50 caracteres")
    private String raza;
	@Size(max = 50, message = "La clase no puede superar 50 caracteres")
    private String clase;
	private EstadoPersonaje estadoPersonaje;
    private EstadoRpPersonaje estadoRp;
    @Size(max = 140, message = "El mensaje de estado RP no puede superar 140 caracteres")
    private String mensajeEstadoRp;
    private Date fechaCreacion;
    private Date fechaModificacion;
    private Integer userId;

    public Integer getIdPersonaje() { return idPersonaje; }
    public void setIdPersonaje(Integer idPersonaje) { this.idPersonaje = idPersonaje; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Integer getEdadPersonaje() { return edadPersonaje; }
    public String getGenero() { return genero; }
	public void setGenero(String genero) { this.genero = genero; }
	public void setEdadPersonaje(Integer edadPersonaje) { this.edadPersonaje = edadPersonaje; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
    public String getTrasfondo() { return trasfondo; }
    public void setTrasfondo(String trasfondo) { this.trasfondo = trasfondo; }
    public String getRaza() { return raza; }
    public void setRaza(String raza) { this.raza = raza; }
    public String getClase() { return clase; }
    public void setClase(String clase) { this.clase = clase; }
    public EstadoPersonaje getEstadoPersonaje() { return estadoPersonaje; }
    public void setEstadoPersonaje(EstadoPersonaje estadoPersonaje) { this.estadoPersonaje = estadoPersonaje; }
    public EstadoRpPersonaje getEstadoRp() { return estadoRp; }
    public void setEstadoRp(EstadoRpPersonaje estadoRp) { this.estadoRp = estadoRp; }
    public String getMensajeEstadoRp() { return mensajeEstadoRp; }
    public void setMensajeEstadoRp(String mensajeEstadoRp) { this.mensajeEstadoRp = mensajeEstadoRp; }
    public Date getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(Date fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public Date getFechaModificacion() { return fechaModificacion; }
    public void setFechaModificacion(Date fechaModificacion) { this.fechaModificacion = fechaModificacion; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public static PerfilPersonajeDTO fromEntity(PerfilPersonaje personaje) {
        PerfilPersonajeDTO dto = new PerfilPersonajeDTO();
        dto.setIdPersonaje(personaje.getIdPersonaje());
        dto.setNombre(personaje.getNombre());
        dto.setEdadPersonaje(personaje.getEdadPersonaje());
        dto.setGenero(personaje.getGenero());
        dto.setAvatar(personaje.getAvatar());
        dto.setTrasfondo(personaje.getTrasfondo());
        dto.setRaza(personaje.getRaza());
        dto.setClase(personaje.getClase());
        dto.setFechaCreacion(personaje.getFechaCreacion());
        dto.setFechaModificacion(personaje.getFechaModificacion());
        dto.setUserId(personaje.getUserId() != null ? personaje.getUserId().getUserId() : null);
        dto.setEstadoPersonaje(personaje.getEstado());
        dto.setEstadoRp(personaje.getEstadoRp());
        dto.setMensajeEstadoRp(personaje.getMensajeEstadoRp());
        return dto;
    }

    public PerfilPersonaje toEntity(Usuario usuario) {
        PerfilPersonaje personaje = new PerfilPersonaje();
        personaje.setIdPersonaje(this.idPersonaje);
        personaje.setNombre(this.nombre);
        personaje.setGenero(this.genero);
        personaje.setEdadPersonaje(this.edadPersonaje);
        personaje.setAvatar(this.avatar);
        personaje.setEstado(EstadoPersonaje.ACTIVO);
        personaje.setEstadoRp(this.estadoRp != null ? this.estadoRp : EstadoRpPersonaje.DISPONIBLE);
        personaje.setMensajeEstadoRp(this.mensajeEstadoRp);
        personaje.setTrasfondo(this.trasfondo);
        personaje.setRaza(this.raza);
        personaje.setClase(this.clase);
        personaje.setFechaCreacion(this.fechaCreacion != null ? this.fechaCreacion : new Date());
        personaje.setFechaModificacion(new Date());
        personaje.setUserId(usuario);
        return personaje;
    }
}
