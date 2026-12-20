package ec.edu.espe.pedidos.controller;

import ec.edu.espe.pedidos.model.Pedido;
import ec.edu.espe.pedidos.service.PedidoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Capa HTTP: expone los flujos reactivos del servicio. No usa block(), subscribe() ni Thread.sleep();
 * WebFlux se suscribe a los Publisher devueltos y escribe la respuesta.
 */
@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    // Inyección de dependencias por constructor
    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public Flux<Pedido> listar() {
        return pedidoService.listarTodos();
    }

    @GetMapping("/aprobados")
    public Flux<Pedido> aprobados() {
        return pedidoService.listarAprobados();
    }

    @GetMapping("/clientes")
    public Mono<List<String>> clientesAprobados() {
        // collectList() agrupa el Flux en una sola lista para responder un arreglo JSON
        return pedidoService.clientesAprobados().collectList();
    }

    @GetMapping(value = "/eventos", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> eventos() {
        return pedidoService.eventos();
    }

    @GetMapping("/{id}")
    public Mono<Pedido> buscarPorId(@PathVariable Long id) {
        return pedidoService.buscarPorId(id)
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pedido con id " + id + " no existe")));
    }
}
