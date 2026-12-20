package ec.edu.espe.pedidos.controller;

import ec.edu.espe.pedidos.model.Pedido;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas de integración HTTP: levantan el contexto de Spring y un servidor en puerto aleatorio,
 * y consumen los endpoints reales con WebTestClient.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class PedidoControllerIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    @DisplayName("GET /api/pedidos/aprobados responde 200 y solo pedidos APROBADOS >= 100")
    void aprobadosDebeResponder200() {
        webTestClient.get().uri("/api/pedidos/aprobados")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(Pedido.class)
                .value(lista -> {
                    assertThat(lista).hasSize(3);
                    assertThat(lista).allMatch(p -> "APROBADO".equals(p.getEstado()) && p.getTotal() >= 100);
                });
    }

    @Test
    @DisplayName("GET /api/pedidos/{id} inexistente responde 404")
    void idInexistenteDebeResponder404() {
        webTestClient.get().uri("/api/pedidos/{id}", 999)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("GET /api/pedidos/{id} existente responde 200 con el pedido")
    void idExistenteDebeResponder200() {
        webTestClient.get().uri("/api/pedidos/{id}", 1)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(1)
                .jsonPath("$.cliente").isEqualTo("Ana Torres");
    }

    @Test
    @DisplayName("GET /api/pedidos/eventos emite al menos 5 eventos SSE")
    void eventosDebeEmitirSse() {
        Flux<String> eventos = webTestClient.mutate()
                .responseTimeout(java.time.Duration.ofSeconds(15)).build()
                .get().uri("/api/pedidos/eventos")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange()
                .expectStatus().isOk()
                .returnResult(String.class)
                .getResponseBody();

        StepVerifier.create(eventos.take(5))
                .expectNextCount(5)
                .verifyComplete();
    }
}
