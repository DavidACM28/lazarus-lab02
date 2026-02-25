# Lab 02 — Reservas de Canchas Municipales

La **Municipalidad Distrital de San Borja** administra canchas deportivas (grass sintético y loza) y los vecinos reservan por horas.  
Cuando el registro es manual (WhatsApp/cuaderno), ocurren problemas típicos:

- doble reserva de la misma cancha a la misma hora
- datos incompletos del solicitante (DNI mal)
- difícil filtrar “reservas del día” o “reservas canceladas”

Este lab implementa un backend mínimo para **gestionar reservas** con persistencia en **MySQL**.

---

## 0) Objetivo
Implementar un **CRUD** para `Reserva` conectado a **MySQL**, incluyendo:

1) Persistencia con JPA/Hibernate
2) Reglas de validación (DNI, fecha, hora, estado)
3) Prevención de doble reserva (conflicto)
4) Errores estándar JSON (400/404/409)

---

## 1) Dominio

### A) `Cancha` (catálogo)
- `id` (Long, autoincrement)
- `nombre` (String) — ej: “Cancha 1 - Grass”
- `sede` (String) — ej: “Complejo Deportivo”
- `tipo` (String) — “Grass”, “Loza”
- `precioPorHora` (double)

### B) `Reserva` (CRUD principal)
- `id` (Long, autoincrement)
- `canchaId` (FK a `Cancha`)
- `dni` (String, 8 dígitos)
- `solicitante` (String)
- `fecha` (LocalDate, `yyyy-MM-dd`)
- `horaInicio` (LocalTime, `HH:mm`)
- `horas` (int) (1–3 recomendado)
- `estado` (String) — `PENDIENTE`, `CONFIRMADA`, `CANCELADA`
- `nota` (String, opcional)

### Regla anti “doble reserva”
En MySQL crear un **índice único** para evitar dos reservas para la misma cancha, en la misma fecha y misma hora:
- UNIQUE (`cancha_id`, `fecha`, `hora_inicio`)

Si se viola, devolver **409 Conflict** con un JSON de error.

---

## 2) Endpoints

### 2.1 Listar canchas
`GET /api/v1/canchas` → 200

### 2.2 CRUD de reservas

#### Crear reserva
`POST /api/v1/reservas` → 201

Body:
```json
{
  "canchaId": 1,
  "dni": "74851236",
  "solicitante": "María Quispe",
  "fecha": "2026-03-01",
  "horaInicio": "19:00",
  "horas": 2,
  "estado": "PENDIENTE",
  "nota": "Pago en puerta"
}
```

#### Leer reserva por id
`GET /api/v1/reservas/{id}` → 200

#### Listar reservas con filtros
`GET /api/v1/reservas?fecha=2026-03-01&estado=PENDIENTE` → 200

Filtros opcionales:
- `fecha` (yyyy-MM-dd)
- `estado` (PENDIENTE | CONFIRMADA | CANCELADA)
- `dni` (8 dígitos)

#### Actualizar reserva
`PUT /api/v1/reservas/{id}` → 200

#### Eliminar reserva
`DELETE /api/v1/reservas/{id}` → 204

---

## 3) Validaciones mínimas
- `dni`: obligatorio, exactamente **8 dígitos**
- `solicitante`: obligatorio, mínimo 3 caracteres
- `fecha`: obligatoria (formato `yyyy-MM-dd`)
- `horaInicio`: obligatoria (formato `HH:mm`)
- `horas`: 1 a 3 (recomendado)
- `estado`: debe ser uno de `PENDIENTE | CONFIRMADA | CANCELADA`
- `canchaId`: debe existir; si no → 404 `CANCHA_NOT_FOUND`

---

## 4) Errores estándar (JSON)
Responder siempre con:
```json
{
  "code": "SOME_CODE",
  "message": "Mensaje humano"
}
```

Códigos sugeridos:
- **400** `VALIDATION_ERROR`
  - “DNI inválido. Use 8 dígitos”
  - “Fecha inválida. Use formato yyyy-MM-dd”
- **404** `RESERVA_NOT_FOUND` / `CANCHA_NOT_FOUND`
- **409** `RESERVA_CONFLICT`
  - “Ya existe una reserva para la cancha 1 el 2026-03-01 a las 19:00”

---

## 5) MySQL

### Opción con Docker
Levanta MySQL con `docker compose` (o manualmente). Recomendación de parámetros:

- DB: `lab02_reservas`
- user/pass: `root/root`

Luego configura `application.properties`:
- `spring.datasource.url=jdbc:mysql://localhost:3306/lab02_reservas`
- `spring.datasource.username=root`
- `spring.datasource.password=root`
- `spring.jpa.hibernate.ddl-auto=update`

---

## 6) Checklist
- [ ] Proyecto levanta con `./mvnw spring-boot:run` *(o `.\\mvnw.cmd spring-boot:run` en Windows)*
- [ ] Swagger abre en `/swagger-ui/index.html`
- [ ] MySQL conectado (tablas creadas)
- [ ] `POST /api/v1/reservas` crea (201)
- [ ] `GET /api/v1/reservas/{id}` devuelve (200) y si no existe (404)
- [ ] `GET /api/v1/reservas?fecha=...` filtra correctamente
- [ ] `PUT /api/v1/reservas/{id}` actualiza (200)
- [ ] `DELETE /api/v1/reservas/{id}` elimina (204)
- [ ] Doble reserva (misma cancha+fecha+horaInicio) devuelve **409** con `{code,message}`
- [ ] Validación de DNI/fecha/hora devuelve **400** con `{code,message}`
