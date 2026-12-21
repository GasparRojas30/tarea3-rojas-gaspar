# Tarea 3 - Ingeniería de Software

API REST que valida solicitudes de préstamo de la Biblioteca Central de la Universidad de La Frontera, desarrollada con TDD.

- **Estudiante:** Gaspar Rojas
- **Usuario de GitHub:** [GasparRojas30](https://github.com/GasparRojas30)

## Requisitos

- Java 21 (con `JAVA_HOME` apuntando a ese JDK)
- No es necesario instalar Maven: el proyecto incluye Maven Wrapper

## Ejecutar

```bash
./mvnw spring-boot:run
```

En Windows (PowerShell o CMD): `.\mvnw.cmd spring-boot:run`. La aplicación queda en `http://localhost:8080`.

## Ejemplo de llamada

En Git Bash, Linux, macOS o CMD:

```bash
curl -X POST http://localhost:8080/api/prestamos/validar -H "Content-Type: application/json" -d "{\"cadena\":\"INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17\"}"
```

En PowerShell:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/prestamos/validar -ContentType "application/json" -Body '{"cadena":"INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17"}'
```

Respuesta:

```json
{
  "valido": true,
  "mensaje": "Préstamo validado correctamente",
  "timestamp": "2026-12-20T10:20:00Z"
}
```

Si hay campos con error, responde HTTP 200 con `valido: false` y la lista `errores` en el orden de la cadena. Si la cadena no tiene exactamente 5 campos, responde HTTP 400.

## Pruebas y cobertura

```bash
./mvnw verify
```

El reporte de JaCoCo queda en `target/site/jacoco/index.html`.

## Estructura

| Clase | Responsabilidad |
| --- | --- |
| `PrestamoController` | Endpoint `POST /api/prestamos/validar` y código HTTP |
| `PrestamoValidator` | Las 5 reglas de validación |
| `TipoUsuario` | Tipos aceptados y plazo máximo de cada uno |
| `ModuloOnce` | Dígito verificador del RUT |
| `CatalogoLibros` | Lectura de los códigos de `libros.csv` |

## Informe SonarQube

### Métricas antes y después de las mejoras

| Métrica | Antes | Después |
| --- | --- | --- |
| Bugs | 0 | 0 |
| Vulnerabilidades | 0 | 0 |
| Cobertura | 96,7 % | 100 % |
| Code Smells | 0 | 0 |

El análisis inicial no reportó bugs, vulnerabilidades ni code smells. Las mejoras se enfocaron en las 4 líneas y la condición que SonarQube marcó sin cobertura.

### Cambios realizados en `feature/SonarQube`

| Commit | Problema reportado por SonarQube | Cambio realizado |
| --- | --- | --- |
| 9b266bc | 2 líneas y 1 condición sin cubrir en `CatalogoLibros` (líneas vacías del CSV y error de lectura) | Se agregó `CatalogoLibrosTest` con una prueba para cada caso |
| ef09181 | 2 líneas sin cubrir en `PrestamosApplication` (método `main`) | Se agregó `PrestamosApplicationTest`, que verifica el arranque de la aplicación |