package pe.incubadora.backend.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.incubadora.backend.entities.CanchaEntity;
import pe.incubadora.backend.services.CanchaService;

import java.util.List;

@RestController
@RequestMapping("/api/v1")

public class CanchaController {
    @Autowired
    private CanchaService canchaService;

    @GetMapping("/canchas")
    public List<CanchaEntity> getCanchas() {
        return canchaService.getCanchas();
    }



}
