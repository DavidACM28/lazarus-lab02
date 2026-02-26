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

    public ReservaEntity getReservaById(long id){
        return reservaRepository.findById(id).orElse(null);
    }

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

    public boolean actualizarEstadoReserva(ReservaDTO reserva, Long id){
        int resultado = reservaRepository.updateEstadoReserva(reserva.getEstado().toUpperCase(), id);
        return resultado != 0;
    }

    public boolean eliminarReservaById(Long id){
        int resultado = reservaRepository.deteleReservaById(id);
        return resultado != 0;
    }

}
