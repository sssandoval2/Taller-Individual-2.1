package ec.edu.espe.pedidos.service;

import ec.edu.espe.pedidos.model.Pedido;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Capa de procesamiento: programación funcional (lambdas, interfaces funcionales, Streams API)
 * y programación reactiva (Mono / Flux) sobre una colección en memoria.
 */
@Service
public class PedidoService {

    /** Datos en memoria (inmutables: List.of no permite modificar la colección original). */
    private final List<Pedido> pedidos;

    // ---------- Interfaces funcionales implementadas con expresiones lambda ----------

    /** Predicate: evalúa una condición (entrada Pedido -> salida boolean). */
    public static final Predicate<Pedido> ES_APROBADO_MAYOR_IGUAL_100 =
            p -> Pedido.APROBADO.equals(p.getEstado()) && p.getTotal() >= 100;

    /** Function: transforma un Pedido en el nombre del cliente en mayúsculas. */
    public static final Function<Pedido, String> CLIENTE_EN_MAYUSCULAS =
            p -> p.getCliente().toUpperCase();

    /** Consumer: consume un pedido y muestra un resumen en consola (no devuelve nada). */
    public static final Consumer<Pedido> MOSTRAR_RESUMEN =
            p -> System.out.printf("[RESUMEN] Pedido #%d | %s | $%.2f | %s%n",
                    p.getId(), p.getCliente(), p.getTotal(), p.getEstado());

    /** Supplier: proporciona un mensaje de estado sin recibir parámetros. */
    public static final Supplier<String> MENSAJE_ESTADO =
            () -> "Servicio de pedidos operativo - procesamiento reactivo en memoria";

    public PedidoService() {
        this(List.of(
                new Pedido(1L, "Ana Torres", 150.00, Pedido.APROBADO),
                new Pedido(2L, "Luis Perez", 80.50, Pedido.APROBADO),
                new Pedido(3L, "Ana Torres", 100.00, Pedido.APROBADO),   // total exactamente 100
                new Pedido(4L, "Carlos Mena", 220.00, Pedido.PENDIENTE), // pendiente con total alto
                new Pedido(5L, "Luis Perez", 300.00, Pedido.APROBADO),
                new Pedido(6L, "Beatriz Ruiz", 45.00, Pedido.PENDIENTE)
        ));
    }

    /** Constructor alternativo para inyectar datos de prueba (facilita las pruebas unitarias). */
    public PedidoService(List<Pedido> pedidos) {
        this.pedidos = List.copyOf(pedidos);
    }

    // ---------- Programación funcional con Streams API ----------

    /**
     * Nombres de clientes con pedidos APROBADOS >= 100, en mayúsculas, sin duplicados
     * y ordenados alfabéticamente. No modifica la colección original.
     */
    public List<String> nombresClientesAprobados() {
        return pedidos.stream()                       // fuente
                .filter(ES_APROBADO_MAYOR_IGUAL_100)  // intermedia: selecciona (Predicate)
                .map(CLIENTE_EN_MAYUSCULAS)           // intermedia: transforma (Function)
                .distinct()                           // intermedia: elimina duplicados
                .sorted(Comparator.naturalOrder())    // intermedia: ordena A -> Z
                .toList();                            // terminal: materializa la lista
    }

    /** Recorre los pedidos aplicando el Consumer (efecto de salida controlado en consola). */
    public void mostrarResumenes() {
        pedidos.forEach(MOSTRAR_RESUMEN);
    }

    public String mensajeEstado() {
        return MENSAJE_ESTADO.get();
    }

    // ---------- Programación reactiva con Mono y Flux ----------

    /** Flux: 0..N pedidos. */
    public Flux<Pedido> listarTodos() {
        return Flux.fromIterable(pedidos);
    }

    /** Flux filtrado de forma reactiva con el mismo Predicate. */
    public Flux<Pedido> listarAprobados() {
        return Flux.fromIterable(pedidos)
                .filter(ES_APROBADO_MAYOR_IGUAL_100);
    }

    /** Mono: 0..1 pedido. Si no existe, el Mono se completa vacío (el controlador lo traduce a 404). */
    public Mono<Pedido> buscarPorId(Long id) {
        return Flux.fromIterable(pedidos)
                .filter(p -> p.getId().equals(id))
                .next();
    }

    /** Flux de eventos con un intervalo no bloqueante de 1 segundo entre elementos. */
    public Flux<String> eventos() {
        return Flux.fromIterable(pedidos)
                .map(p -> "evento-" + p.getId() + ": pedido #" + p.getId() + " de "
                        + CLIENTE_EN_MAYUSCULAS.apply(p) + " en estado " + p.getEstado())
                .delayElements(Duration.ofSeconds(1));
    }

    /** Flux reactivo con los nombres de clientes aprobados (mismo resultado que el Stream). */
    public Flux<String> clientesAprobados() {
        return Flux.fromIterable(pedidos)
                .filter(ES_APROBADO_MAYOR_IGUAL_100)
                .map(CLIENTE_EN_MAYUSCULAS)
                .distinct()
                .sort();
    }
}
