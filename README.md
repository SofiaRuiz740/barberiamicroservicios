# Barberia Backend Microservicios Reactivos

Backend de barberia con arquitectura de microservicios reactivos en Java 25 + Spring Boot 4:

- `discovery-server` (Eureka) `:8761`
- `api-gateway` (entrada unica) `:8080`
- `auth-service` `:8081` (interno)
- `client-service` `:8082` (interno)
- `appointment-service` `:8083` (interno)
- PostgreSQL + RabbitMQ + Docker Compose

## Stack (2026)

- Spring Boot `4.0.3`
- Spring Cloud Gateway + Eureka
- Spring WebFlux (reactivo)
- Spring Data R2DBC + PostgreSQL
- JWT (JJWT)
- RabbitMQ (eventos de citas)
- DTOs con `record`

## Ejecutar

```bash
docker compose up --build
```

Accesos principales:

- API Gateway: `http://localhost:8080`
- Eureka Dashboard: `http://localhost:8761`
- RabbitMQ UI: `http://localhost:15672` (`guest/guest`)

## Seguridad

- Los clientes externos solo deben consumir `api-gateway`.
- `client-service` y `appointment-service` bloquean llamadas directas sin header interno `X-Internal-Token`.
- El gateway agrega ese header automaticamente despues de validar JWT.

## Flujo de autenticacion

1. `POST /api/auth/register` o `POST /api/auth/login`
2. Guardar `accessToken`
3. Enviar `Authorization: Bearer <accessToken>` para endpoints protegidos
4. Renovar con `POST /api/auth/refresh`

## Endpoints (via API Gateway)

Base URL: `http://localhost:8080`

### Auth

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/refresh`
- `GET /api/auth/me` (requiere JWT)

#### Body ejemplo register/login/refresh

```json
{
  "name": "Juan Perez",
  "email": "juan@barberia.com",
  "password": "Secreto123",
  "role": "CUSTOMER"
}
```

```json
{
  "email": "juan@barberia.com",
  "password": "Secreto123"
}
```

```json
{
  "refreshToken": "token-devuelto-en-login"
}
```

### Clientes (JWT requerido)

- `GET /api/clients`
- `GET /api/clients/{id}`
- `POST /api/clients`
- `PUT /api/clients/{id}`
- `DELETE /api/clients/{id}`
- `GET /api/clients/{id}/appointments`

#### Body ejemplo cliente

```json
{
  "name": "Juan Perez",
  "email": "juan@correo.com",
  "phone": "+573001112233"
}
```

### Citas (JWT requerido)

- `GET /api/appointments`
- `GET /api/appointments/{id}`
- `POST /api/appointments`
- `PUT /api/appointments/{id}`
- `DELETE /api/appointments/{id}`
- `GET /api/appointments/available?date=2026-03-14`

#### Body ejemplo cita

```json
{
  "clientId": "11111111-1111-1111-1111-111111111111",
  "serviceId": "22222222-2222-2222-2222-222222222222",
  "startTime": "2026-03-14T15:30:00Z",
  "notes": "Corte clasico"
}
```

### Servicios de barberia (JWT requerido)

- `GET /api/services`
- `POST /api/services`
- `PUT /api/services/{id}`
- `DELETE /api/services/{id}`

#### Body ejemplo servicio

```json
{
  "name": "Corte + Barba",
  "description": "Combo completo",
  "durationMinutes": 60,
  "price": 45000
}
```

## Pruebas rapidas cURL

Registrar:

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Ana","email":"ana@demo.com","password":"Secreto123","role":"CUSTOMER"}'
```

Login:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"ana@demo.com","password":"Secreto123"}'
```

Crear cliente:

```bash
curl -X POST http://localhost:8080/api/clients \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Ana","email":"ana@demo.com","phone":"+573001112233"}'
```
