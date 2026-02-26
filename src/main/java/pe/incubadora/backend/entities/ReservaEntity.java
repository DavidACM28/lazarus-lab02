package pe.incubadora.backend.entities;

import jakarta.annotation.Nullable;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

@Entity
@Table(name = "reserva")

public class ReservaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "canchaId")
    private CanchaEntity cancha;

    private String dni;
    private String solicitante;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private int horas;
    private String estado;
    private String nota;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CanchaEntity getCancha() {
        return cancha;
    }

    public void setCancha(CanchaEntity cancha) {
        this.cancha = cancha;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(String solicitante) {
        this.solicitante = solicitante;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public int getHoras() {
        return horas;
    }

    public void setHoras(int horas) {
        this.horas = horas;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getNota() {
        return nota;
    }

    public void setNota(String nota) {
        this.nota = nota;
    }

    public ReservaEntity() {
    }

    public ReservaEntity(Long id, String nota, String estado, int horas, LocalTime horaInicio, LocalDate fecha, String solicitante, String dni, CanchaEntity cancha) {
        this.id = id;
        this.nota = nota;
        this.estado = estado;
        this.horas = horas;
        this.horaInicio = horaInicio;
        this.fecha = fecha;
        this.solicitante = solicitante;
        this.dni = dni;
        this.cancha = cancha;
    }

    public ReservaEntity(CanchaEntity cancha, String dni, String solicitante, LocalDate fecha, LocalTime horaInicio, String estado, int horas, String nota) {
        this.cancha = cancha;
        this.dni = dni;
        this.solicitante = solicitante;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.estado = estado;
        this.horas = horas;
        this.nota = (nota == null) ? "" : nota;
    }

    public ReservaEntity(String nota) {
        this.nota = nota;
    }
}
