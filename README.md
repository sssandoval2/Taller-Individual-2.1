# Taller Individual 2.1 – API reactiva de pedidos

Proyecto Spring Boot + Spring WebFlux (Programación Avanzada, NRC 36759, ESPE).
Integra programación funcional (lambdas, `Predicate`, `Function`, `Consumer`, `Supplier`, Streams API),
programación reactiva (`Mono`, `Flux`, SSE con `delayElements`) y pruebas (JUnit 5, StepVerifier, WebTestClient).

## Requisitos
- JDK 21 o superior (probado con OpenJDK 25 Temurin; el código compila para Java 21)
- No hace falta instalar Maven: `mvnw.cmd` descarga Maven 3.9.11 la primera vez

## Ejecutar
```bash
.\mvnw.cmd spring-boot:run
```

## Endpoints
| Método | Ruta | Tipo | Descripción |
|---|---|---|---|
| GET | `/api/pedidos` | `Flux<Pedido>` | Todos los pedidos |
| GET | `/api/pedidos/aprobados` | `Flux<Pedido>` | APROBADOS con total >= 100 |
| GET | `/api/pedidos/{id}` | `Mono<Pedido>` | Pedido por id; 404 si no existe |
| GET | `/api/pedidos/clientes` | `Mono<List<String>>` | Clientes aprobados, sin duplicados y ordenados |
| GET | `/api/pedidos/eventos` | `Flux<String>` SSE | 6 eventos, uno por segundo |

```bash
curl http://localhost:8080/api/pedidos
curl http://localhost:8080/api/pedidos/aprobados
curl -i http://localhost:8080/api/pedidos/1
curl -i http://localhost:8080/api/pedidos/99
curl -N http://localhost:8080/api/pedidos/eventos
```

## Pruebas
```bash
.\mvnw.cmd test
```
- `PedidoServiceTest`: 6 pruebas unitarias (patrón AAA, StepVerifier).
- `PedidoControllerIntegrationTest`: 4 pruebas de integración HTTP con WebTestClient.

Autor: Steven Sebastián Sandoval Casillas

