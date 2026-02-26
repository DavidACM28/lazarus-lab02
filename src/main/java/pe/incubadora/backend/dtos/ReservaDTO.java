package pe.incubadora.backend.dtos;

import jakarta.validation.constraints.*;


public class ReservaDTO {
    @NotNull(message = "El número de cancha es obligatorio")
    private Long canchaId;
    @NotBlank(message = "El número de DNI esobligatorio")
    private String dni;
    @NotBlank(message = "El nombre del solicitante es obligatorio")
    @Size(min = 3, message = "El nombre del solicitante debe contener 3 dígitos como mínimo")
    private String solicitante;
    @NotBlank(message = "La fecha es obligatoria")
    private String fecha;
    @NotBlank(message = "La hora de inicio es obligatoria")
    private String horaInicio;

    @NotNull(message = "El numero de horas es obligatorio")
    @Min(value = 1, message = "El mínimo de horas es 1")
    @Max(value = 3, message = "El máximo de horas es 3")
    private Integer horas;

    @NotBlank(message = "El estado es obligatorio, use: PEDIENTE|CONFIRMADA|CANCELADA")
    private String estado;
    private String nota;

    public Long getCanchaId() {
        return canchaId;
    }

    public void setCanchaId(Long canchaId) {
        this.canchaId = canchaId;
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

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(String horaInicio) {
        this.horaInicio = horaInicio;
    }

    public Integer getHoras() {
        return horas;
    }

    public void setHoras(Integer horas) {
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

    public ReservaDTO() {
    }

    public ReservaDTO(Long canchaId, String dni, String fecha, String solicitante, String horaInicio, Integer horas, String estado, String nota) {
        this.canchaId = canchaId;
        this.dni = dni;
        this.fecha = fecha;
        this.solicitante = solicitante;
        this.horaInicio = horaInicio;
        this.horas = horas;
        this.estado = estado;
        this.nota = nota;
    }

    public ReservaDTO(String nota) {
        this.nota = nota;
    }
}
