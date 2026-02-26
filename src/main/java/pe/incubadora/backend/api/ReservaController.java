package pe.incubadora.backend.api;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import pe.incubadora.backend.dtos.ReservaDTO;
import pe.incubadora.backend.entities.ReservaEntity;
import pe.incubadora.backend.services.ReservaService;

import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class ReservaController {

    @Autowired
    private ReservaService reservaService;

    //maneja excepciones para cuando el filtro de fecha no está con el formato requerido
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Object> handleTypeMissMatchException() {
        Map<String, String> response = new HashMap<>();
        response.put("code", "VALIDATION_ERROR");
        response.put("message", "Fecha inválida. Use formato yyyy-MM-dd");
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    //maneja excepciones para cuando se pone un id de cancha que no existe
    @ExceptionHandler(SQLIntegrityConstraintViolationException.class)
    public ResponseEntity<Object> handleSQLIntegrityException() {
        Map<String, String> response = new HashMap<>();
        response.put("code", "CANCHA_NOT_FOUND");
        response.put("message", "No se encontró la cancha para la reservación");
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @PostMapping("/reservas")
    public ResponseEntity<Object> nuevaReserva(@Valid @RequestBody ReservaDTO reserva, BindingResult result) {
        //validar campos obligatorios
        if (result.hasErrors()) {
            Map<String, String> errores = new HashMap<>();

            result.getFieldErrors().forEach(error -> errores.put(error.getField(), error.getDefaultMessage()));
            Map<String, Object> response = new HashMap<>();
            response.put("code", "VALIDATION_ERROR");
            response.put("errors", errores);
            return ResponseEntity.badRequest().body(response);
        }

        //validar fecha
        try {
            LocalDate.parse(reserva.getFecha());
        } catch (DateTimeParseException ex) {
            Map<String, String> response = new HashMap<>();
            response.put("code", "VALIDATION_ERROR");
            response.put("message", "Fecha inválida. Use formato yyyy-MM-dd");
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
        //validar hora
        try {
            LocalTime.parse(reserva.getHoraInicio());
        } catch (DateTimeParseException ex) {
            Map<String, String> response = new HashMap<>();
            response.put("code", "VALIDATION_ERROR");
            response.put("message", "Hora inválida. Use formato HH:mm");
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
        //validar 8 dígitos de DNI
        if (reserva.getDni().trim().length() != 8) {
            Map<String, String> response = new HashMap<>();
            response.put("code", "VALIDATION_ERROR");
            response.put("message", "DNI invalido. Use 8 digitos");
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
        //validar estado
        if (!reserva.getEstado().equalsIgnoreCase("pendiente") &&
            !reserva.getEstado().equalsIgnoreCase("confirmada") &&
            !reserva.getEstado().equalsIgnoreCase("cancelada")) {
            Map<String, String> response = new HashMap<>();
            response.put("code", "VALIDATION_ERROR");
            response.put("message", "Estado invalido, use: PENDIENTE, CONFIRMADA, CANCELADA");
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
        //validar conflicto de reserva
        if (!reservaService.crearReserva(reserva)) {
            Map<String, String> response = new HashMap<>();
            response.put("code", "RESERVA_CONFLICT");
            response.put("message", "Ya existe una reserva para la cancha " + reserva.getCanchaId() + " el " + reserva.getFecha() + " a las " + reserva.getHoraInicio());
            return new ResponseEntity<>(response, HttpStatus.CONFLICT);
        }
        return new ResponseEntity<>("Reserva para el " + reserva.getFecha() + " a las " + reserva.getHoraInicio() + " creada con éxito", HttpStatus.CREATED);
    }

    @GetMapping("/reservas/{id}")
    public ResponseEntity<Object> getReservaById(@PathVariable long id) {
        ReservaEntity reserva = reservaService.getReservaById(id);
        //validar que exista la reserva
        if (reserva == null) {
            Map<String, String> response = new HashMap<>();
            response.put("code", "RESERVA_NOT_FOUND");
            response.put("message", "No se encontró una reserva con el id " + id);
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }

        ReservaDTO reservaDTO = new ReservaDTO(
            reserva.getCancha().getId(),
            reserva.getDni(),
            reserva.getFecha().toString(),
            reserva.getSolicitante(),
            reserva.getHoraInicio().toString(),
            reserva.getHoras(),
            reserva.getEstado(),
            reserva.getNota());
        return new ResponseEntity<>(reservaDTO, HttpStatus.OK);
    }

    @GetMapping("/reservas")
    public ResponseEntity<Object> getReservasByFiltros(
        @RequestParam(required = false) LocalDate fecha,
        @RequestParam(required = false) String estado,
        @RequestParam(required = false) String dni
    ) {
        List<ReservaDTO> reservas = reservaService.getReservaByFiltros(fecha, estado, dni);
        //validar que se hayan encontrado reservas
        if (reservas.isEmpty()) {
            Map<String, String> response = new HashMap<>();
            response.put("code", "RESERVA_NOT_FOUND");
            response.put("message", "No se encontró ninguna reserva con los filtros establecidos");
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(reservas, HttpStatus.OK);
    }

    @PutMapping("/reservas/{id}")
    public ResponseEntity<Object> updateReserva(@PathVariable long id, @RequestBody ReservaDTO reserva) {

        //validar que exista un estado
        if(reserva.getEstado() == null){
            Map<String, String> response = new HashMap<>();
            response.put("code", "VALIDATION_ERROR");
            response.put("message", "Estado invalido, use: PENDIENTE, CONFIRMADA, CANCELADA");
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
        //validar que el estado sea uno de los requeridos
        if (!reserva.getEstado().equalsIgnoreCase("pendiente") &&
            !reserva.getEstado().equalsIgnoreCase("confirmada") &&
            !reserva.getEstado().equalsIgnoreCase("cancelada")) {
            Map<String, String> response = new HashMap<>();
            response.put("code", "VALIDATION_ERROR");
            response.put("message", "Estado invalido, use: PENDIENTE, CONFIRMADA, CANCELADA");
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
        //validar que exista la reserva
        if(!reservaService.actualizarEstadoReserva(reserva, id)){
            Map<String, String> response = new HashMap<>();
            response.put("code", "RESERVA_NOT_FOUND");
            response.put("message", "Reserva no encontrada");
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>("Reserva actualizada con éxito", HttpStatus.OK);
    }

    @DeleteMapping("/reservas/{id}")
    public ResponseEntity<Object> deleteReserva(@PathVariable long id) {
        //validar que exista la reserva
        if(!reservaService.eliminarReservaById(id)){
            Map<String, String> response = new HashMap<>();
            response.put("code", "RESERVA_NOT_FOUND");
            response.put("message", "Reserva no encontrada");
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}
