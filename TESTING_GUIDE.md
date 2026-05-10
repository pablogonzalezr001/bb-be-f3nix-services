# Guía de Despliegue y Pruebas de Microservicios

Este documento detalla los pasos para levantar y probar la arquitectura de 3 microservicios en los diferentes entornos: `local`, `dev`, `qa`, y `prod`.

## Orden de Dependencia Secuencial

Para todos los entornos, existe una dependencia estricta que debe respetarse al momento de levantar y probar los servicios:

1. **Base de Datos (MySQL):** Debe estar corriendo y accesible.
2. **`microservice-three` (Capa de Datos):** Es el servicio principal. Se conecta a la base de datos y provee la información. **Debe ser el primero en levantarse y probarse.**
3. **`microservice-one` & `microservice-two` (Capa Consumidora):** Estos servicios consumen la API de `microservice-three` utilizando `WebClient`. Pueden levantarse y probarse en cualquier orden, siempre y cuando `microservice-three` ya esté operando correctamente.

---

## 1. Entorno Local (Máquina de Desarrollo)

### Opción A: Ejecución Directa (Sin Kubernetes)

Ideal para debuggear código directamente en tu IDE o consola.

1. **Levantar los servicios:**
   Abre una terminal en la raíz del proyecto y ejecuta el script de bash:
   ```bash
   ./run_env.sh local
   ```
   *Este script automáticamente levanta MySQL vía Docker Compose, espera 10 segundos, y luego levanta `microservice-three`, seguido de `microservice-one` y `microservice-two`.*

2. **Probar (Secuencia sugerida):**
   - **Paso 1 (Test ms-three):** Abre tu navegador o Postman y consulta `http://localhost:8083/api/data/users`. Deberías ver los datos semilla (Juan Perez, Maria Lopez).
   - **Paso 2 (Test ms-one):** Consulta `http://localhost:8081/api/ms1/users`. Este servicio internamente llama al ms-three y te devolverá la lista de usuarios.
   - **Paso 3 (Test ms-two):** Consulta `http://localhost:8082/api/ms2/users/1/offered-credits`. Este servicio internamente llama al ms-three y te devolverá los créditos ofertados para el usuario con ID 1.

### Opción B: Ejecución en Kubernetes Local (Minikube)

Ideal para probar la configuración de red y despliegues (Deployment/Services) antes de ir a los entornos de Azure.

1. **Levantar Minikube y hacer Deploy:**
   Abre una terminal en la raíz y ejecuta:
   ```bash
   python3 deploy_local.py
   ```
   *Esto iniciará Minikube, compilará tu código, construirá las imágenes Docker y aplicará los manifiestos de Kubernetes.*

2. **Probar:**
   - Como estás en Minikube, debes exponer los servicios para probarlos desde tu máquina host.
   - Abre terminales separadas y expón los puertos:
     - `kubectl port-forward svc/microservice-three 8083:8083`
     - `kubectl port-forward svc/microservice-one 8081:8081`
     - `kubectl port-forward svc/microservice-two 8082:8082`
   - Realiza las mismas pruebas descritas en la Opción A (Paso 1, 2 y 3).

---

## 2. Entornos en Azure AKS (`dev`, `qa`, `prod`)

Para estos entornos, el despliegue normalmente se realiza automáticamente mediante la Pipeline de Azure (`azure-pipelines.yml`) una vez que los Pull Requests son aprobados y mergeados. 

Sin embargo, para propósitos de pruebas y validación post-despliegue en el clúster AKS, sigue esta secuencia:

### Prerrequisitos
- Debes estar conectado al clúster AKS correspondiente (`az aks get-credentials --resource-group <tu-rg> --name <nombre-cluster>`).
- Los manifiestos de Kubernetes (`k8s/*.yaml`) deben estar aplicados en el clúster usando la imagen construida por tu pipeline, configurando las variables de entorno para que `SPRING_PROFILES_ACTIVE` sea `dev`, `qa` o `prod`.

### Validación Post-Despliegue (Secuencia de Pruebas)

Al no tener los servicios expuestos a Internet de forma predeterminada (son servicios de tipo `ClusterIP`), puedes usar `port-forwarding` para validarlos:

**Paso 1: Validar Base de Datos y `microservice-three`**
1. Ejecuta: `kubectl port-forward svc/microservice-three 8083:8083`
2. En tu máquina local, haz un GET a `http://localhost:8083/api/data/users`
3. **Criterio de éxito:** Si recibes un JSON con usuarios, la conexión a la base de datos (configurada en el Secret de Kubernetes) es exitosa. Si falla, detén las pruebas; los demás microservicios no funcionarán.

**Paso 2: Validar `microservice-one`**
1. Cancela el port-forward anterior.
2. Ejecuta: `kubectl port-forward svc/microservice-one 8081:8081`
3. En tu máquina local, haz un GET a `http://localhost:8081/api/ms1/users`
4. **Criterio de éxito:** Si recibes un JSON con usuarios, significa que `microservice-one` está logrando comunicarse correctamente con `microservice-three` a través de la red interna de Kubernetes (`http://microservice-three:8083`).

**Paso 3: Validar `microservice-two`**
1. Cancela el port-forward anterior.
2. Ejecuta: `kubectl port-forward svc/microservice-two 8082:8082`
3. En tu máquina local, haz un GET a `http://localhost:8082/api/ms2/users/1/offered-credits`
4. **Criterio de éxito:** Si recibes los créditos ofertados, `microservice-two` se está comunicando correctamente con `microservice-three`.

### Notas sobre Entornos
- **`dev`**: Usa este entorno para validar que la integración entre los servicios funciona con datos de prueba recientes.
- **`qa`**: Usa este entorno para ejecutar tus baterías de pruebas E2E (End-to-End) o pruebas automatizadas de QA.
- **`prod`**: Este entorno usa `application-prod.yml` que desactiva los logs SQL (`show-sql: false`) por razones de rendimiento y seguridad. La validación en prod debe hacerse con precaución y preferiblemente mediante monitoreo (ej. Datadog, Grafana) y los endpoints del Actuator (`/actuator/health`).
