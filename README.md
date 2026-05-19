# Post-Contenido 2 — Unidad 11: Refactorización Avanzada y Clean Code Profundo

**Universidad de Santander (UDES) — Ingeniería de Sistemas 2026**  
**Curso:** Patrones de Diseño de Software

---

## Objetivo

Refactorizar condicionales complejos de alta Complejidad Ciclomática (CC) aplicando:
- **Replace Conditional with Polymorphism** (patrón Strategy)
- **Guard Clauses** (retornos anticipados)

Verificar con SonarQube que la CC disminuye y que el Quality Gate se mantiene en estado **Passed**.

---

## Estructura del Proyecto

```
src/
├── main/java/com/udes/envio/
│   ├── EnvioApplication.java          ← Punto de entrada Spring Boot
│   ├── model/
│   │   ├── Pedido.java
│   │   └── Cliente.java
│   ├── strategy/
│   │   ├── EstrategiaEnvio.java       ← Interfaz (patrón Strategy)
│   │   ├── EnvioEstandar.java         ← @Component("ESTANDAR")
│   │   ├── EnvioExpress.java          ← @Component("EXPRESS")
│   │   ├── EnvioMismoDia.java         ← @Component("MISMO_DIA")
│   │   └── EnvioGratis.java           ← @Component("GRATIS")
│   └── service/
│       └── EnvioService.java          ← Servicio refactorizado
└── test/java/com/udes/envio/
    └── EnvioServiceTest.java          ← 16 pruebas JUnit 5
```

---

## Prerrequisitos

- Java 17+
- Maven 3.8+
- Docker Desktop
- SonarQube en Docker (ver instrucciones abajo)

---

## Cómo ejecutar

### 1. Ejecutar pruebas

```bash
mvn clean test
```

### 2. Levantar SonarQube en Docker

```bash
docker run -d --name sonarqube \
  -p 9000:9000 \
  sonarqube:community
```

Esperar ~60 segundos y abrir http://localhost:9000  
Usuario: `admin` / Contraseña: `admin` → cambiar en primer login.

### 3. Crear token en SonarQube

`Administration → Security → Users → admin → Tokens → Generate`

### 4. Ejecutar análisis SonarQube

```bash
mvn clean verify sonar:sonar \
  -Dsonar.projectKey=envio-refactorizacion \
  -Dsonar.host.url=http://localhost:9000 \
  -Dsonar.token=TU_TOKEN_AQUI
```

---

## Proceso de Refactorización

### Paso 1 — Código original con Code Smells

Se agregaron dos métodos con alta CC:

**Switch Statement smell — CC = 5:**
```java
public double calcularEnvio(Pedido pedido, String tipoEnvio) {
    switch (tipoEnvio) {
        case "ESTANDAR": return pedido.getTotal() > 50 ? 0 : 5.99;
        case "EXPRESS":  return 12.99;
        case "MISMO_DIA": return 24.99;
        case "GRATIS":   return 0;
        default: throw new IllegalArgumentException("Tipo desconocido: " + tipoEnvio);
    }
}
```

**Arrow code — CC = 6:**
```java
public String aprobarCredito(Cliente c, double monto) {
    if (c != null) {
        if (c.isActivo()) {
            if (c.getScore() >= 600) {
                if (monto > 0) {
                    if (monto <= c.getLimiteCredito()) {
                        return "APROBADO";
                    }
                }
            }
        }
    }
    return "RECHAZADO";
}
```

### Paso 2 — Red de seguridad (pruebas base)

Antes de refactorizar se escribieron pruebas que documentan el comportamiento actual.  
Estas pruebas **no se modificaron** después de la refactorización y siguen pasando.

```bash
mvn test
# [INFO] Tests run: 16, Failures: 0, Errors: 0, Skipped: 0
```

### Paso 3 — Replace Conditional with Polymorphism

Se creó la interfaz `EstrategiaEnvio` y 4 implementaciones (`@Component`).  
`EnvioService` ahora recibe un `Map<String, EstrategiaEnvio>` inyectado por Spring:

```java
public double calcularEnvio(Pedido pedido, String tipoEnvio) {
    return Optional.ofNullable(estrategias.get(tipoEnvio))
            .orElseThrow(() -> new IllegalArgumentException(tipoEnvio))
            .calcularCosto(pedido);
}
// CC = 1 ✅
```

### Paso 4 — Guard Clauses

Se reemplazó el arrow code de 5 niveles por 5 retornos anticipados:

```java
public String aprobarCredito(Cliente cliente, double monto) {
    if (cliente == null)                    return "RECHAZADO";
    if (!cliente.isActivo())                return "RECHAZADO";
    if (cliente.getScore() < 600)           return "RECHAZADO";
    if (monto <= 0)                         return "RECHAZADO";
    if (monto > cliente.getLimiteCredito()) return "RECHAZADO";
    return "APROBADO";
}
// CC = 2 ✅
```

---

## Tabla Comparativa de Métricas (Antes / Después)

| Método | CC Antes | CC Después | Reducción | Técnica aplicada |
|--------|:--------:|:----------:|:---------:|------------------|
| `calcularEnvio()` | 5 | 1 | **−80%** | Replace Conditional with Polymorphism |
| `aprobarCredito()` | 6 | 2 | **−67%** | Guard Clauses |
| **Total CC** | **11** | **3** | **−73%** | |

| Métrica | Antes | Después |
|---------|:-----:|:-------:|
| Cobertura de pruebas | 0% | ≥ 80% |
| Pruebas JUnit 5 | 0 | 16 |
| Quality Gate | ❌ | ✅ Passed |
| Code Smells (Switch + Arrow) | 2 | 0 |
| Clases | 3 | 9 |

---

## Capturas SonarQube

### Análisis inicial — CC alta (antes de refactorizar)

<img width="1508" height="750" alt="image" src="https://github.com/user-attachments/assets/1ea42c0e-87e0-41b6-bbfa-b9bae56799ee" />


### Análisis final — CC reducida

<img width="1564" height="749" alt="image" src="https://github.com/user-attachments/assets/e5052c24-e187-4971-acb0-d9b973711051" />


### Quality Gate — Passed ✅

<img width="1647" height="868" alt="image" src="https://github.com/user-attachments/assets/e9b96615-e79c-47c8-b88e-a6bf95830db1" />


---

## Reflexión: Patrón Strategy y el Principio Open/Closed

El patrón Strategy convierte cada tipo de envío en una clase independiente que implementa `EstrategiaEnvio`. Gracias a esto, `EnvioService` **no necesita modificarse** cuando se agrega un nuevo tipo de envío: basta con crear una nueva clase anotada con `@Component("NUEVO_TIPO")` y Spring la registra automáticamente en el mapa de estrategias. Esto es exactamente el **Principio Open/Closed**: el servicio está *abierto* para extensión (nuevos tipos de envío) y *cerrado* para modificación (el código existente no cambia). Antes, con el `switch`, cada nuevo tipo de envío obligaba a editar `calcularEnvio()`, aumentando el riesgo de introducir regresiones y violando OCP. La refactorización no solo reduce la CC sino que hace el diseño más mantenible y testeable a largo plazo.

---

## Checkpoints de Verificación ✅

- [x] La interfaz `EstrategiaEnvio` existe con 4 implementaciones (Estandar, Express, MismoDia, Gratis)
- [x] `EnvioService` usa inyección por constructor con `Map<String, EstrategiaEnvio>` de Spring
- [x] El método `aprobarCredito()` tiene exactamente 6 líneas (5 guards + 1 return)
- [x] Las pruebas del Paso 2 siguen pasando sin modificarlas
- [x] El segundo análisis de SonarQube muestra reducción de CC en ambos métodos
- [x] El Quality Gate aparece como **Passed** en el dashboard de SonarQube
- [x] Mínimo 3 commits: pruebas base → polimorfismo → guard clauses

---

## Historial de Commits

```
git commit -m "test: agregar pruebas base antes de refactorizar (Paso 2)"
git commit -m "refactor: aplicar Replace Conditional with Polymorphism en calcularEnvio (Paso 3)"
git commit -m "refactor: aplicar Guard Clauses en aprobarCredito (Paso 4)"
```
