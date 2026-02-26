package pe.incubadora.backend.repositories;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.incubadora.backend.entities.CanchaEntity;
import pe.incubadora.backend.entities.ReservaEntity;

import java.time.LocalDate;
import java.time.LocalTime;

@Repository
public interface ReservaRepository extends JpaRepository<ReservaEntity, Long>, JpaSpecificationExecutor<ReservaEntity> {

    boolean existsByCanchaAndFechaAndHoraInicio(CanchaEntity cancha, LocalDate fecha, LocalTime horaInicio);

    @Modifying
    @Transactional
    @Query("UPDATE ReservaEntity r SET r.estado = :estado WHERE r.id = :id")
    int updateEstadoReserva(String estado, Long id);

    @Modifying
    @Transactional
    @Query("DELETE FROM ReservaEntity r WHERE r.id = :id")
    int deteleReservaById(Long id);
}
