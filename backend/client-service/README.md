# Servicio de Clientes - SURA MiniProject

Este es el microservicio de clientes desarrollado con Spring Boot 3.5.5 y Java 21.

## Funcionalidades

- ✅ Registro de nuevos clientes via API REST
- ✅ Persistencia en base de datos PostgreSQL
- ✅ Publicación de eventos en RabbitMQ cuando se registra un cliente
- ✅ Validación de datos de entrada
- ✅ Manejo de errores global

## Tecnologías

- **Framework**: Spring Boot 3.5.5
- **Lenguaje**: Java 21
- **Build Tool**: Gradle
- **Base de Datos**: PostgreSQL
- **Mensajería**: RabbitMQ
- **Otras**: Lombok, Spring Data JPA, Spring Validation

## Estructura del Proyecto

```
src/main/java/com/sura/client_service/
├── config/         # Configuraciones (RabbitMQ)
├── controller/     # Controladores REST y manejo de excepciones
├── dto/           # Data Transfer Objects
├── entity/        # Entidades JPA
├── event/         # Eventos para mensajería
├── repository/    # Repositorios Spring Data
└── service/       # Lógica de negocio
```

## API Endpoints

### POST /api/clientes
Registra un nuevo cliente en el sistema.

**Request Body:**
```json
{
    "nombre": "Juan Pérez",
    "documento": "12345678",
    "email": "juan.perez@email.com",
    "telefono": "3001234567"
}
```

**Response (201 Created):**
```json
{
    "id": "550e8400-e29b-41d4-a716-446655440000"
}
```

**Validaciones:**
- `nombre`: Requerido, no puede estar vacío
- `documento`: Requerido, no puede estar vacío, debe ser único
- `email`: Requerido, formato de email válido, debe ser único
- `telefono`: Opcional

## Configuración

### Base de Datos (PostgreSQL)
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/sura_db
spring.datasource.username=sura_user
spring.datasource.password=sura_password
```

### RabbitMQ
```properties
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest
```

## Eventos de Mensajería

Cuando se registra un cliente exitosamente, se publica un evento `ClienteRegistradoEvent` en RabbitMQ:

- **Exchange**: `cliente_events_exchange`
- **Routing Key**: `cliente.registrado`
- **Payload**:
```json
{
    "clienteId": "550e8400-e29b-41d4-a716-446655440000",
    "nombre": "Juan Pérez",
    "documento": "12345678"
}
```

## Ejecutar el Proyecto

### Prerequisitos
- Java 21
- PostgreSQL corriendo en puerto 5432
- RabbitMQ corriendo en puerto 5672

### Comandos
```bash
# Compilar
./gradlew build

# Ejecutar
./gradlew bootRun

# Ejecutar tests
./gradlew test
```

## Ejemplos de Uso

### Registro exitoso
```bash
curl -X POST http://localhost:8080/api/clientes \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "María García",
    "documento": "87654321",
    "email": "maria.garcia@email.com",
    "telefono": "3009876543"
  }'
```

### Error por documento duplicado
```bash
# Si intentas registrar un cliente con documento ya existente
HTTP 400 Bad Request
{
    "timestamp": "2025-09-16T10:30:00",
    "status": 400,
    "error": "Bad Request",
    "message": "Ya existe un cliente con el documento: 87654321"
}
```

### Error de validación
```bash
# Si envías datos inválidos
HTTP 400 Bad Request
{
    "timestamp": "2025-09-16T10:30:00",
    "status": 400,
    "error": "Validation Failed",
    "message": "Errores de validación en los campos",
    "fieldErrors": {
        "email": "El email debe tener un formato válido",
        "nombre": "El nombre es obligatorio"
    }
}
```

## Arquitectura

El microservicio sigue el patrón de capas:

1. **Capa de Presentación** (`controller/`): Maneja las peticiones HTTP
2. **Capa de Lógica de Negocio** (`service/`): Procesa la lógica del dominio
3. **Capa de Persistencia** (`repository/`, `entity/`): Maneja el acceso a datos
4. **Capa de Mensajería** (`event/`, `config/`): Gestiona los eventos asíncronos

El flujo de una petición es:
1. HTTP Request → Controller
2. Controller → Service (validación y lógica de negocio)
3. Service → Repository (persistencia)
4. Service → RabbitMQ (publicación de evento)
5. Service → Controller → HTTP Response
