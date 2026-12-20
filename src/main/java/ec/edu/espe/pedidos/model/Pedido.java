package ec.edu.espe.pedidos.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Modelo de dominio: un pedido registrado temporalmente en memoria.
 * Es inmutable (campos final, sin setters) para favorecer el estilo funcional.
 */
public class Pedido {

    public static final String APROBADO = "APROBADO";
    public static final String PENDIENTE = "PENDIENTE";

    private final Long id;
    private final String cliente;
    private final double total;
    private final String estado;

    @JsonCreator
    public Pedido(@JsonProperty("id") Long id,
                  @JsonProperty("cliente") String cliente,
                  @JsonProperty("total") double total,
                  @JsonProperty("estado") String estado) {
        this.id = id;
        this.cliente = cliente;
        this.total = total;
        this.estado = estado;
    }

    public Long getId() { return id; }
    public String getCliente() { return cliente; }
    public double getTotal() { return total; }
    public String getEstado() { return estado; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pedido p)) return false;
        return Double.compare(total, p.total) == 0
                && Objects.equals(id, p.id)
                && Objects.equals(cliente, p.cliente)
                && Objects.equals(estado, p.estado);
    }

    @Override
    public int hashCode() { return Objects.hash(id, cliente, total, estado); }

    @Override
    public String toString() {
        return "Pedido{id=" + id + ", cliente='" + cliente + "', total=" + total + ", estado='" + estado + "'}";
    }
}
