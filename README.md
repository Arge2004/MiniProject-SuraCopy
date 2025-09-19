<div align="center">

# Prototipo de Arquitectura de Microservicios - SURA

![Spring Boot](https://img.shields.io/badge/Spring_Boot-F2F4F9?style=for-the-badge&logo=spring-boot)
![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-FF6600?style=for-the-badge&logo=rabbitmq&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white)

</div>

Este repositorio contiene el código fuente de un prototipo funcional que implementa una arquitectura de microservicios orientada a eventos. El proyecto simula un flujo sencillo del **Sistema de Gestión Administrativa de SURA**, sirviendo como un ejercicio práctico para la aplicación de patrones de arquitectura de software modernos y resilientes.

---

## 🏛️ Patrones de Arquitectura Implementados

Este prototipo fue diseñado para poner en práctica los siguientes patrones clave:

* **API Gateway:** Un único punto de entrada (`api-gateway`) para todas las peticiones del cliente, simplificando la comunicación y la gestión de la seguridad.
* **Event-Driven (Broker):** Los microservicios se comunican de forma asíncrona a través de un broker de mensajes (RabbitMQ), lo que garantiza un bajo acoplamiento y una alta escalabilidad.
* **MVC:** Se separa la responsabilidad en modelo para al acceso de base de datos, contro para la exposición de endpoints y vista como frontend para la interacción con el usuario.
* **Patrones de Resiliencia:**
    * **Retry:** Para manejar fallos transitorios, el sistema reintenta automáticamente las operaciones fallidas.
    * **Circuit Breaker:** Para manejar fallos persistentes, el sistema "abre el circuito" para evitar sobrecargar un servicio que no responde y ejecuta una lógica de fallback.
* **Database per Service (Aislamiento Lógico):** Cada microservicio es dueño de sus propios datos. Se utilizan esquemas separados dentro de una misma instancia de PostgreSQL para garantizar la autonomía y evitar el acoplamiento a nivel de base de datos.

---

## Diagrama de la Arquitectura Final



---

## 🧩 Microservicios

El backend está compuesto por los siguientes microservicios:

1.  **`api-gateway` (Puerto 8080):** El punto de entrada único. Enruta las peticiones a los servicios internos y gestiona CORS.
2.  **`servicio-clientes` (Puerto 8081):** Responsable de registrar nuevos clientes (el "lado de escritura" o *Command*). Publica el evento `ClienteRegistrado`.
3.  **`servicio-integracion-sura` (Puerto 8082):** Simula la validación de clientes con un sistema externo. Escucha `ClienteRegistrado` y aplica los patrones de Retry y Circuit Breaker. Publica `ClienteAprobado` o `ValidacionSuraFallida`.
4.  **`servicio-comunicaciones` (Puerto 8083):** Escucha los eventos de resultado y simula el envío de notificaciones por correo electrónico al cliente.
5.  **`servicio-reportes` (Puerto 8084):** Escucha todos los eventos para construir un modelo de lectura (Read Model). Expone una API para que el frontend pueda consultar el estado de los clientes (el "lado de lectura" o *Query*).

---

## 🛠️ Pila Tecnológica

* **Backend:** Java 21, Spring Boot 3, Spring Cloud Gateway, Spring Data JPA, Spring AMQP.
* **Base de Datos:** PostgreSQL.
* **Broker de Mensajes:** RabbitMQ.
* **Orquestación:** Docker y Docker Compose.
* **Build Tool:** Gradle.

---

## 🚀 Cómo Empezar

### Prerrequisitos

* Git
* JDK 21
* Docker y Docker Compose

### Pasos para la Ejecución

1.  **Clonar el Repositorio:**
    ```bash
    git clone <URL-DEL-REPOSITORIO>
    cd <NOMBRE-DEL-REPOSITORIO>
    ```

2.  **Construir todos los Microservicios Backend:**
    Navega a la carpeta de cada uno de los 5 microservicios de backend y ejecuta el comando de Gradle para construir el proyecto.
    ```bash
    # Ejemplo para servicio-clientes (repetir para los 5)
    cd servicio-clientes
    ./gradlew clean build
    cd ..
    ```

3.  **Levantar la Infraestructura y el Backend:**
    En la carpeta raíz del proyecto (donde se encuentra `docker-compose.yml`), ejecuta el siguiente comando. Esto construirá las imágenes de Docker para cada servicio y los iniciará.
    ```bash
    docker-compose up --build -d
    ```
    Los servicios backend estarán disponibles en sus respectivos puertos (`8081` a `8084`) y el API Gateway en el `8080`.

4.  **Levantar el Frontend (Desarrollo):**
    En una terminal separada, navega a la carpeta del frontend y ejecuta los comandos para iniciar el servidor de desarrollo.
    ```bash
    cd frontend
    npm install
    npm run dev
    ```

5.  **¡Accede a la Aplicación!**
    * **Frontend:** Abre tu navegador en `http://localhost:5173`.
    * **API Gateway:** Todas las peticiones del frontend irán a `http://localhost:8080`.
    * **RabbitMQ Management:** Puedes monitorear las colas y mensajes en `http://localhost:15672` (user: `guest`, pass: `guest`).

---

## 🧪 Probar el Flujo End-to-End

1.  Usa el formulario en el frontend (`localhost:5173`) para registrar un nuevo cliente.
2.  La petición irá al API Gateway (`:8080`), que la redirigirá al `servicio-clientes`.
3.  Observa los logs de `docker-compose logs -f` para ver cómo el evento `ClienteRegistrado` es consumido por el `servicio-integracion`.
4.  El `servicio-integracion` aplicará su lógica (con posibles reintentos) y publicará un evento de resultado.
5.  Observa los logs del `servicio-comunicaciones` (deberías recibir un correo) y del `servicio-reportes`.
6.  Consulta la API de reportes (`GET http://localhost:8080/api/reportes/clientes`) para ver cómo el estado del cliente se actualiza en el modelo de lectura. El dashboard del frontend debería reflejar este cambio.

---

## 📄 API Endpoints Públicos

Todas las peticiones deben hacerse a través del API Gateway en `http://localhost:8080`.

| Método | Endpoint                | Descripción                                        | Servicio Destino      |
| :----- | :---------------------- | :------------------------------------------------- | :-------------------- |
| `POST` | `/api/clientes`         | Registra un nuevo cliente.                         | `servicio-clientes`   |
| `GET`  | `/api/reportes/clientes`| Obtiene la lista de clientes y sus estados actuales.| `servicio-reportes`   |

---

## 👨‍💻 Autores

* Argenis Medina Morales
* Juan David García García

*Proyecto para el curso de Arquitectura de Software - Universidad de Antioquia (2025).*
