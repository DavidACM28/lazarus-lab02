package pe.incubadora.backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import pe.incubadora.backend.dtos.ReservaDTO;
import pe.incubadora.backend.entities.CanchaEntity;
import pe.incubadora.backend.entities.ReservaEntity;
import pe.incubadora.backend.repositories.ReservaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReservaService {
    @Autowired
    private ReservaRepository reservaRepository;

    /**
     * Creates a new reservation if no existing reservation conflicts with the same court, date, and start time.
     * <p>
     * Builds a {@link ReservaEntity} using the data from the provided {@link ReservaDTO}, converts the
     * date and start time from {@code String} to {@link java.time.LocalDate} and {@link java.time.LocalTime},
     * and normalizes the status to uppercase.
     * </p>
     *
     * @param reserva the {@link ReservaDTO} containing the reservation details
     * @return {@code true} if the reservation was successfully created and saved;
     *         {@code false} if a reservation already exists for the same court, date, and start time
     */
    public boolean crearReserva(ReservaDTO reserva){

        CanchaEntity cancha = new CanchaEntity(reserva.getCanchaId());
        ReservaEntity reservaEntity = new ReservaEntity(
            cancha,
            reserva.getDni(),
            reserva.getSolicitante(),
            LocalDate.parse(reserva.getFecha()),
            LocalTime.parse(reserva.getHoraInicio()),
            reserva.getEstado().toUpperCase(),
            reserva.getHoras(),
            reserva.getNota()
            );

        if(!reservaRepository.existsByCanchaAndFechaAndHoraInicio(reservaEntity.getCancha(), reservaEntity.getFecha(), reservaEntity.getHoraInicio())){
            reservaRepository.save(reservaEntity);
            return true;
        }
        return false;
    }

    /**
     * Retrieves a reservation by its unique identifier.
     *
     * @param id the unique identifier of the reservation
     * @return the {@link ReservaEntity} if found, or {@code null} if no reservation exists with the given ID
     */
    public ReservaEntity getReservaById(long id){
        return reservaRepository.findById(id).orElse(null);
    }


    /**
     * Retrieves reservations using optional filters.
     * <p>
     * Each non-null parameter is applied as a filter. Matching reservations are converted
     * from {@link ReservaEntity} to {@link ReservaDTO} and returned as a list.
     * </p>
     *
     * @param fecha  the reservation date to filter by (optional; if {@code null}, this filter is ignored)
     * @param estado the reservation status to filter by (optional; if {@code null}, this filter is ignored)
     * @param dni    the applicant's DNI to filter by (optional; if {@code null}, this filter is ignored)
     * @return a {@link List} of {@link ReservaDTO} matching the filters;
     *         returns an empty list if no reservations match
     */
    public List<ReservaDTO> getReservaByFiltros(LocalDate fecha, String estado, String dni){
        List<ReservaDTO> reservasDTO = new ArrayList<>();
        Specification<ReservaEntity> spec = Specification.where((_, _, cb) -> cb.conjunction());
        if(fecha!=null){
            spec = spec.and((root, _, cb) -> cb.equal(root.get("fecha"), fecha));
        }
        if(estado!=null){
            spec = spec.and((root, _, cb) -> cb.equal(root.get("estado"), estado.toUpperCase()));
        }
        if(dni!=null){
            spec = spec.and((root, _, cb) -> cb.equal(root.get("dni"), dni));
        }
        List<ReservaEntity> reservas = reservaRepository.findAll(spec);
        for (ReservaEntity reserva : reservas){
            ReservaDTO reservaDTO = new ReservaDTO(
                reserva.getCancha().getId(),
                reserva.getDni(),
                reserva.getFecha().toString(),
                reserva.getSolicitante(),
                reserva.getHoraInicio().toString(),
                reserva.getHoras(),
                reserva.getEstado(),
                reserva.getNota());
            reservasDTO.add(reservaDTO);
        }
        return reservasDTO;
    }

    /**
     * Updates the status of a reservation for the given reservation ID.
     *
     * @param reserva the {@link ReservaDTO} containing the new status to set
     * @param id      the unique identifier of the reservation to update
     * @return {@code true} if the reservation status was successfully updated;
     *         {@code false} if no reservation was updated (e.g., the ID does not exist)
     */
    public boolean actualizarEstadoReserva(ReservaDTO reserva, Long id){
        int resultado = reservaRepository.updateEstadoReserva(reserva.getEstado().toUpperCase(), id);
        return resultado != 0;
    }

    /**
     * Deletes the reservation with the given reservation ID.
     *
     * @param id the unique identifier of the reservation to delete
     * @return {@code true} if the reservation was successfully deleted;
     *         {@code false} if no reservation exists with the given ID
     */
    public boolean eliminarReservaById(Long id){
        int resultado = reservaRepository.deteleReservaById(id);
        return resultado != 0;
    }

}
