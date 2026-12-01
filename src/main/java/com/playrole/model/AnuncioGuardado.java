package com.playrole.model;

import java.io.Serializable;
import java.util.Date;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "anuncios_guardados",
        uniqueConstraints = @UniqueConstraint(name = "uk_anuncio_guardado_usuario_anuncio",
                columnNames = {"usuario_id", "anuncio_id"}))
public class AnuncioGuardado implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id_guardado")
    private Integer idGuardado;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", referencedColumnName = "user_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "anuncio_id", referencedColumnName = "id_anuncio", nullable = false)
    private Anuncio anuncio;

    @Column(name = "fecha_guardado", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaGuardado = new Date();

    public AnuncioGuardado() {
    }

    public Integer getIdGuardado() {
        return idGuardado;
    }

    public void setIdGuardado(Integer idGuardado) {
        this.idGuardado = idGuardado;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Anuncio getAnuncio() {
        return anuncio;
    }

    public void setAnuncio(Anuncio anuncio) {
        this.anuncio = anuncio;
    }

    public Date getFechaGuardado() {
        return fechaGuardado;
    }

    public void setFechaGuardado(Date fechaGuardado) {
        this.fechaGuardado = fechaGuardado;
    }
}
