package ec.edu.espe.pedidos.service;

import ec.edu.espe.pedidos.model.Pedido;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas unitarias de la lógica del servicio (sin HTTP ni contexto de Spring).
 * Cada prueba sigue el patrón Arrange - Act - Assert.
 */
class PedidoServiceTest {

    private PedidoService service;

    @BeforeEach
    void setUp() {
        service = new PedidoService(List.of(
                new Pedido(1L, "Ana Torres", 150.00, Pedido.APROBADO),
                new Pedido(2L, "Luis Perez", 80.50, Pedido.APROBADO),
                new Pedido(3L, "Ana Torres", 100.00, Pedido.APROBADO),
                new Pedido(4L, "Carlos Mena", 220.00, Pedido.PENDIENTE),
                new Pedido(5L, "Luis Perez", 300.00, Pedido.APROBADO),
                new Pedido(6L, "Beatriz Ruiz", 45.00, Pedido.PENDIENTE)));
    }

    @Test
    @DisplayName("a) Filtra solo pedidos APROBADOS con total >= 100 (incluye el límite 100)")
    void debeFiltrarAprobadosMayoresOIgualesA100() {
        // Arrange: el servicio ya tiene 6 pedidos; se esperan los ids 1, 3 y 5

        // Act
        Flux<Pedido> resultado = service.listarAprobados();

        // Assert
        StepVerifier.create(resultado.map(Pedido::getId))
                .expectNext(1L, 3L, 5L)
                .verifyComplete();
    }

    @Test
    @DisplayName("b) Excluye el pedido PENDIENTE aunque su total sea mayor a 100")
    void debeExcluirPedidoPendiente() {
        // Arrange
        Long idPendiente = 4L; // Carlos Mena, 220.00, PENDIENTE

        // Act
        List<Long> idsAprobados = service.listarAprobados()
                .map(Pedido::getId)
                .collectList()
                .block(); // block() solo se usa en la prueba, nunca en Controller/Service

        // Assert
        assertThat(idsAprobados).doesNotContain(idPendiente);
    }

    @Test
    @DisplayName("c) Nombres de clientes ordenados alfabéticamente y sin duplicados")
    void debeOrdenarYEliminarDuplicados() {
        // Arrange
        List<String> esperado = List.of("ANA TORRES", "LUIS PEREZ");

        // Act
        List<String> nombres = service.nombresClientesAprobados();

        // Assert
        assertThat(nombres).containsExactlyElementsOf(esperado);
        assertThat(nombres).doesNotHaveDuplicates();
    }

    @Test
    @DisplayName("d) Consultar un id inexistente devuelve un Mono vacío")
    void debeRetornarVacioParaIdInexistente() {
        // Arrange
        Long idInexistente = 99L;

        // Act
        Mono<Pedido> resultado = service.buscarPorId(idInexistente);

        // Assert
        StepVerifier.create(resultado)
                .expectNextCount(0)
                .verifyComplete();
    }

    @Test
    @DisplayName("e) Consultar un id existente devuelve el pedido correcto")
    void debeRetornarPedidoExistente() {
        // Arrange
        Long id = 5L;

        // Act
        Mono<Pedido> resultado = service.buscarPorId(id);

        // Assert
        StepVerifier.create(resultado)
                .assertNext(p -> {
                    assertThat(p.getCliente()).isEqualTo("Luis Perez");
                    assertThat(p.getTotal()).isEqualTo(300.00);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("f) La Function convierte el cliente a mayúsculas y la colección original no cambia")
    void functionYColeccionInmutable() {
        // Arrange
        Pedido pedido = new Pedido(10L, "maría lópez", 120.0, Pedido.APROBADO);

        // Act
        String nombre = PedidoService.CLIENTE_EN_MAYUSCULAS.apply(pedido);
        service.nombresClientesAprobados();

        // Assert
        assertThat(nombre).isEqualTo("MARÍA LÓPEZ");
        StepVerifier.create(service.listarTodos()).expectNextCount(6).verifyComplete();
    }
}
