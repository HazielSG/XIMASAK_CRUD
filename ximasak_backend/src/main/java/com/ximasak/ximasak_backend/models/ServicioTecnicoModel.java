package com.ximasak.ximasak_backend.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "servicios_tecnicos")
public class ServicioTecnicoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_servicio")
    private Integer idServicio;

    @Column(name = "id_cita")
    private Integer idCita;

    @NotNull(message = "Debe seleccionar un cliente")
    @Column(name = "id_cliente")
    private Integer idCliente;

    @Column(name = "id_tecnico")
    private Integer idTecnico;

    @NotBlank(message = "El equipo es obligatorio")
    @Size(max = 100)
    private String equipo;

    @Size(max = 255)
    private String diagnostico;

    @Size(max = 255)
    private String solucion;

    @NotBlank(message = "El estado es obligatorio")
    @Size(max = 20)
    private String estado = "Pendiente";

    @Column(name = "fecha_inicio")
    private LocalDateTime fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDateTime fechaFin;

    @NotNull(message = "El costo del servicio es obligatorio")
    @DecimalMin(value = "0.0", message = "El costo no puede ser negativo")
    @Column(name = "costo_servicio")
    private BigDecimal costoServicio = BigDecimal.ZERO;

    public ServicioTecnicoModel() {
    }

    public Integer getIdServicio() { return idServicio; }
    public void setIdServicio(Integer idServicio) { this.idServicio = idServicio; }

    public Integer getIdCita() { return idCita; }
    public void setIdCita(Integer idCita) { this.idCita = idCita; }

    public Integer getIdCliente() { return idCliente; }
    public void setIdCliente(Integer idCliente) { this.idCliente = idCliente; }

    public Integer getIdTecnico() { return idTecnico; }
    public void setIdTecnico(Integer idTecnico) { this.idTecnico = idTecnico; }

    public String getEquipo() { return equipo; }
    public void setEquipo(String equipo) { this.equipo = equipo; }

    public String getDiagnostico() { return diagnostico; }
    public void setDiagnostico(String diagnostico) { this.diagnostico = diagnostico; }

    public String getSolucion() { return solucion; }
    public void setSolucion(String solucion) { this.solucion = solucion; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public LocalDateTime getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDateTime fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDateTime getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDateTime fechaFin) { this.fechaFin = fechaFin; }

    public BigDecimal getCostoServicio() { return costoServicio; }
    public void setCostoServicio(BigDecimal costoServicio) { this.costoServicio = costoServicio; }
}
