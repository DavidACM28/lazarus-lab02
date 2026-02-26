package pe.incubadora.backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.incubadora.backend.entities.CanchaEntity;

@Repository
public interface CanchaRepository extends JpaRepository<CanchaEntity, Long> {

}
