package pe.incubadora.backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.incubadora.backend.entities.CanchaEntity;
import pe.incubadora.backend.repositories.CanchaRepository;

import java.util.List;

@Service
public class CanchaService {
    @Autowired
    CanchaRepository canchaRepository;

    public List<CanchaEntity> getCanchas(){
        return canchaRepository.findAll();
    }
}
