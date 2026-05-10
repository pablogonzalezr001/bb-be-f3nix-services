# F3nix Microservices Architecture

Este proyecto implementa una arquitectura robusta de 3 microservicios utilizando **Java 21**, **Spring Boot 3.2.5** y **Maven**, diseñada para ser desplegada en entornos Kubernetes (incluyendo Minikube local y Azure AKS).

## Estructura del Proyecto

```mermaid
graph TD
    Client((Cliente REST)) --> MS1
    Client --> MS2

    subgraph "Consumer Layer (WebFlux)"
        MS1["microservice-one<br>(Users & Current Credits)"]
        MS2["microservice-two<br>(Offered Credits & Payments)"]
    end

    subgraph "Data Layer (Spring Data JPA)"
        MS3["microservice-three<br>(Data Provider)"]
    end

    subgraph "Persistence"
        DB[("MySQL Database<br>Port 3306")]
    end

    MS1 -- "WebClient (REST)" --> MS3
    MS2 -- "WebClient (REST)" --> MS3
    MS3 -- "JDBC/JPA" --> DB

    classDef ms fill:#d4edda,stroke:#28a745,stroke-width:2px;
    classDef db fill:#cce5ff,stroke:#004085,stroke-width:2px;
    class MS1,MS2,MS3 ms;
    class DB db;
```

- **`microservice-three` (Data Provider):** Se conecta a la base de datos MySQL (con perfiles por ambiente) y expone endpoints RESTful para manejar Usuarios, Créditos Actuales, Créditos Ofertados y Pagos.
- **`microservice-one` & `microservice-two` (Consumers):** Servicios reactivos que utilizan Spring WebFlux (`WebClient`) para consumir datos de `microservice-three`. Implementan patrones de resiliencia como timeouts (2s) y reintentos automáticos (3 attempts con backoff) para fallos 5xx.

## Requisitos Previos

Asegúrate de tener instaladas las siguientes herramientas en tu sistema (Mac o Linux):

- Java 21 (JDK)
- Maven (`./mvnw` incluido en el proyecto)
- Docker y Docker Compose
- Minikube y `kubectl` (para pruebas de Kubernetes local)
- Python 3 (para el script de despliegue en Minikube)

---

## Cómo Ejecutar y Probar el Proyecto

El proyecto está diseñado para arrancar fácilmente en tu máquina local mediante scripts automatizados compatibles con **macOS** y **Linux**.

### Opción 1: Ejecución Local Rápida (Sin Kubernetes)

Si deseas probar la lógica de los servicios sin la complejidad de Kubernetes, usa el script de bash:

```bash
./run_env.sh local
```
**(Opcional):** Puedes omitir las pruebas automatizadas agregando el flag `--skip-tests`.

**¿Qué hace este script?**
1. Valida que Docker esté corriendo (intentará iniciarlo si no lo está).
2. Valida que los puertos 3306, 8081, 8082, y 8083 estén libres.
3. Ejecuta la batería de pruebas en los 3 microservicios (`mvn clean test`).
4. Levanta la base de datos MySQL usando `docker-compose up -d mysql` y la inicializa con `init.sql`.
5. Inicia los 3 microservicios en segundo plano usando los perfiles `local`.

### Opción 2: Ejecución Completa en Kubernetes Local (Minikube)

Si necesitas probar que los manifiestos de Kubernetes (`k8s/*.yaml`) funcionan correctamente y validar la comunicación entre Pods:

```bash
python3 deploy_local.py
```
**(Opcional):** Puedes omitir las pruebas automatizadas agregando el flag `--skip-tests`.

**¿Qué hace este script?**
1. Valida e inicia Docker.
2. Ejecuta los tests de los 3 microservicios.
3. Inicia Minikube con el driver de Docker.
4. Compila y empaqueta los archivos JAR usando el Docker Daemon interno de Minikube (para no tener que subir imágenes a un Registry).
5. Aplica los manifiestos YAML y muestra el estado de los Pods.

---

## Pruebas (Testing)

El proyecto cuenta con una pirámide de pruebas exhaustiva:

1. **JUnit 5 con Mockito:** Pruebas unitarias puras y ultrarrápidas simulando respuestas de clases y WebClients.
2. **WireMock Embebido:** Pruebas de integración para validar la lógica de red simulando respuestas HTTP en la JVM.
3. **Testcontainers:**
   - **WireMock en Docker:** Prueba las estrategias de resiliencia (timeouts, retries y fallos de red) contra un contenedor WireMock real.
   - **MySQLContainer:** Valida los repositorios y la persistencia contra una base de datos efímera real.

Puedes correr todos los tests manualmente con:
```bash
./mvnw clean test
```

## CI/CD (Azure Pipelines)

El archivo `azure-pipelines.yml` incluye la configuración para:
1. Compilar el código con Java 21.
2. Ejecutar SonarQube para el análisis de calidad y cobertura de código.
3. Validar Pull Requests antes del merge a `main` o `develop`.

> **Nota:** Requiere configurar un *Service Connection* en Azure DevOps llamado `SonarQubeServiceConnection`.

## Documentación Adicional

Para más detalles sobre las secuencias de pruebas manuales y configuración por ambiente (`dev`, `qa`, `prod`), consulta el archivo [TESTING_GUIDE.md](./TESTING_GUIDE.md).
