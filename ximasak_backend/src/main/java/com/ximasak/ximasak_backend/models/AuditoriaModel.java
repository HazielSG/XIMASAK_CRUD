package com.ximasak.ximasak_backend.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria")
public class AuditoriaModel {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_auditoria") private Long id;
    @Column(name = "username", nullable = false, length = 80) private String username;
    @Column(name = "rol", nullable = false, length = 20) private String rol;
    @Column(name = "accion", nullable = false, length = 40) private String accion;
    @Column(name = "modulo", nullable = false, length = 80) private String modulo;
    @Column(name = "descripcion", length = 500) private String descripcion;
    @Column(name = "fecha_hora", nullable = false) private LocalDateTime fechaHora;
    public AuditoriaModel() {}
    public AuditoriaModel(String username, String rol, String accion, String modulo, String descripcion, LocalDateTime fechaHora) {
        this.username=username; this.rol=rol; this.accion=accion; this.modulo=modulo; this.descripcion=descripcion; this.fechaHora=fechaHora;
    }
    public Long getId(){return id;} public String getUsername(){return username;} public String getRol(){return rol;}
    public String getAccion(){return accion;} public String getModulo(){return modulo;} public String getDescripcion(){return descripcion;} public LocalDateTime getFechaHora(){return fechaHora;}
}
