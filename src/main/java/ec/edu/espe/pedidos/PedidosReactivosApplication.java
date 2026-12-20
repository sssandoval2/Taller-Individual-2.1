package ec.edu.espe.pedidos;

import ec.edu.espe.pedidos.service.PedidoService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class PedidosReactivosApplication {

    public static void main(String[] args) {
        SpringApplication.run(PedidosReactivosApplication.class, args);
    }

    /** Al iniciar, demuestra Supplier, Consumer y el pipeline de Streams en consola. */
    @Bean
    CommandLineRunner demostracionFuncional(PedidoService service) {
        return args -> {
            System.out.println("[ESTADO] " + service.mensajeEstado());   // Supplier
            service.mostrarResumenes();                                   // Consumer
            System.out.println("[STREAM] Clientes aprobados >= 100: " + service.nombresClientesAprobados());
        };
    }
}
