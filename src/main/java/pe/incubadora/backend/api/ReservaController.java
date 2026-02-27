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

/**
 * REST controller responsible for managing reservations
 * <p>
 *     Provides endpoints for creating, retrieving, updating and deleting
 *     reservations for soccer courts
 * </p>
 * <p> Base path: {@code /api/reservations}</p>
 */
@RestController
@RequestMapping("/api/v1")
public class ReservaController {

    @Autowired
    private ReservaService reservaService;

    /**
     * Handles invalid method argument types, such as when a request parameter
     * cannot be converted to the expected type (e.g., an invalid date format).
     *
     * <p>When triggered, this method returns a {@link ResponseEntity} containing a JSON
     * response with an error code, message, and HTTP status.</p>
     *
     * <p>Example response body:</p>
     * <pre>
     * {
     *   "code": "VALIDATION_ERROR",
     *   "message": "Fecha inválida. Use formato yyyy-MM-dd"
     * }
     * </pre>
     *
     * @return a {@link ResponseEntity} with the error details and HTTP status {@link org.springframework.http.HttpStatus#BAD_REQUEST}
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Object> handleTypeMissMatchException() {
        Map<String, String> response = new HashMap<>();
        response.put("code", "VALIDATION_ERROR");
        response.put("message", "Fecha inválida. Use formato yyyy-MM-dd");
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles SQL integrity constraint violations, such as when a foreign key
     * constraint fails (e.g., attempting to create a reservation for a non-existent court).
     *
     * <p>When triggered, this method returns a {@link ResponseEntity} containing a JSON
     * response with an error code, message, and HTTP status.</p>
     *
     * <p>Example response body:</p>
     * <pre>
     * {
     *   "code": "CANCHA_NOT_FOUND",
     *   "message": "No se encontró la cancha para la reservación"
     * }
     * </pre>
     *
     * @return a {@link ResponseEntity} with the error details and HTTP status
     * {@link org.springframework.http.HttpStatus#BAD_REQUEST}
     */
    @ExceptionHandler(SQLIntegrityConstraintViolationException.class)
    public ResponseEntity<Object> handleSQLIntegrityException() {
        Map<String, String> response = new HashMap<>();
        response.put("code", "CANCHA_NOT_FOUND");
        response.put("message", "No se encontró la cancha para la reservación");
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Creates a new reservation.
     * <p>Validates all incoming data from {@link ReservaDTO} and attempts to create a new {@link ReservaEntity}.</p>
     * <p>If the reservation is successfully created, returns a confirmation message with HTTP status 201 (Created).</p>
     * <p>Possible error responses:</p>
     * <ul>
     *     <li>HTTP 400 (BAD REQUEST) if validation fails</li>
     *     <li>HTTP 409 (CONFLICT) if a reservation already exists for the same court, date and time</li>
     * </ul>
     * @param reserva the reservation data
     * @param result contains validation results for the request body
     * @return a {@link ResponseEntity} containing:
     * <ul>
     *     <li>a success message and HTTP status 201 (Created), or</li>
     *     <li>an error body with {@code VALIDATION_ERROR} and HTTP status 400 (BAD REQUEST), or</li>
     *     <li>an error body with {@code RESERVA_CONFLICT} and HTTP status 409 (CONFLICT)</li>
     * </ul>
     */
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

    /**
     * Retrieves a reservation by its identifier.
     * <p>If the reservation exists, returns its details with HTTP status 200 (OK).
     * If no reservation is found for the given ID, returns an error response with HTTP status 404 (Not Found).</p>
     * @param id the unique identifier of the reservation
     * @return a {@link ResponseEntity} containing:
     * <ul>
     *     <li>the reservation data and HTTP status 200 (OK), or</li>
     *     <li>an error body with code {@code RESERVA_NOT_FOUND} and HTTP status 404 (Not Found)</li>
     * </ul>
     */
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

    /**
     * Retrieves reservations using optional filters.
     * <p>Returns a list of reservations that match the provided filter criteria.
     * All filter parameters are optional</p>
     * <p>If matching reservations are found, returns them with GTTP status 200 (OK).
     * If no reservations match the given filters, returns an error response with HTTP status 404 (NOT FOUND).</p>
     * @param fecha the reservation date to filter by (optional)
     * @param estado the reservation status to filter by (optional)
     * @param dni the applicant's DNI to filter by (optional)
     * @return a {@link ResponseEntity} containing:
     * <ul>
     *     <li>a {@link List} of {@link ReservaDTO} with HTTP status 200 (OK), or</li>
     *     <li>an error body with code {@code RESERVA_NOT_FOUND} and HTTP status 404 (NOT FOUND)</li>
     * </ul>
     */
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

    /**
     * Updates the status of a reservation by its ID
     * <p>Validates the provided status and verifies the existence of a reservation with the given ID before attempting to
     * update it.</p>
     * <p>If the reservation is successfully updated, returns a confirmation message with HTTP status 200 (OK).</p>
     * <p>Possible error responses:</p>
     * <ul>
     *     <li>HTTP 400 (BAD REQUEST) if validation fails</li>
     *     <li>HTTP 404 (NOT FOUND ) if no reservation matches the ID</li>
     * </ul>
     * @param id the unique identifier of the reservation
     * @param reserva the request body containing the new status
     * @return a {@link ResponseEntity} containing:
     * <ul>
     *     <li>a success message with HTTP status 200 (OK), or</li>
     *     <li>an error body with code {@code VALIDATION_ERROR} and HTTP status 400 (BAD REQUEST), or</li>
     *     <li>an error body with code {@code RESERVA_NOT_FOUND} and HTTP status 404 (NOT FOUND)</li>
     * </ul>
     */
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

    /**
     * Deletes a reservation by its ID.
     * <p>Verifies the existence of a reservation with the given ID before attempting to delete it.</p>
     * <p>If the reservation is successfully deleted, returns HTTP status 204 (NO CONTENT).</p>
     * <p>If no reservation matches the given ID, returns HTTP status 404 (NOT FOUND).</p>
     * @param id the unique identifier of the reservation
     * @return a {@link ResponseEntity} containing:
     * <ul>
     *     <li>HTTP status 204 (NO CONTENT)</li>
     *     <li>an error body with code {@code RESERVA_NOT_FOUND} and HTTP status 404 (NOT FOUND)</li>
     * </ul>
     */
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
