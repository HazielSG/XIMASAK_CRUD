package com.ximasak.ximasak_backend.models;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "citas")
public class CitaModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cita")
    private Integer idCita;

    @Size(max = 20)
    @Column(name = "codigo_cita")
    private String codigoCita;

    @NotNull(message = "Debe seleccionar un cliente")
    @Column(name = "id_cliente")
    private Integer idCliente;

    @Column(name = "id_tecnico")
    private Integer idTecnico;

    @NotNull(message = "La fecha de la cita es obligatoria")
    @Column(name = "fecha_cita")
    private LocalDate fechaCita;

    @NotNull(message = "La hora de la cita es obligatoria")
    @JsonFormat(pattern = "HH:mm")
    @Column(name = "hora_cita")
    private LocalTime horaCita;

    @NotBlank(message = "El tipo de servicio es obligatorio")
    @Size(max = 80)
    @Column(name = "tipo_servicio")
    private String tipoServicio;

    @Size(max = 255)
    @Column(name = "descripcion_problema")
    private String descripcionProblema;

    @NotBlank(message = "El estado es obligatorio")
    @Size(max = 20)
    private String estado = "Programada";

    @Column(name = "fecha_registro", insertable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    public CitaModel() {
    }

    public Integer getIdCita() { return idCita; }
    public void setIdCita(Integer idCita) { this.idCita = idCita; }

    public String getCodigoCita() { return codigoCita; }
    public void setCodigoCita(String codigoCita) { this.codigoCita = codigoCita; }

    public Integer getIdCliente() { return idCliente; }
    public void setIdCliente(Integer idCliente) { this.idCliente = idCliente; }

    public Integer getIdTecnico() { return idTecnico; }
    public void setIdTecnico(Integer idTecnico) { this.idTecnico = idTecnico; }

    public LocalDate getFechaCita() { return fechaCita; }
    public void setFechaCita(LocalDate fechaCita) { this.fechaCita = fechaCita; }

    public LocalTime getHoraCita() { return horaCita; }
    public void setHoraCita(LocalTime horaCita) { this.horaCita = horaCita; }

    public String getTipoServicio() { return tipoServicio; }
    public void setTipoServicio(String tipoServicio) { this.tipoServicio = tipoServicio; }

    public String getDescripcionProblema() { return descripcionProblema; }
    public void setDescripcionProblema(String descripcionProblema) { this.descripcionProblema = descripcionProblema; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
