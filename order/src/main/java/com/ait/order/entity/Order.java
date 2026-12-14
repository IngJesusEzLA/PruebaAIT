package com.ait.order.entity;

import com.ait.commons.enums.StatusOrder;
import com.ait.commons.exceptions.ConflictoException;
import com.ait.commons.exceptions.DatoInvalidoException;
import com.ait.commons.utils.StringCustomUtils;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ORDERS")
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@Getter
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "ID")
    private UUID idOrder;

    @Column (name = "ORIGIN", length = 100, nullable = false)
    private String origin;

    @Enumerated(EnumType.STRING)
    @Column (name = "STATUS", nullable = false)
    private StatusOrder status;

    @Column (name = "DESTINATION", length = 100, nullable = false)
    private String destination;

    @Column (name = "CREATED_AT", nullable = false, updatable = false)
    private Instant createdAt;

    @Column (name = "UPDATED_AT", nullable = false)
    private Instant updatedAt;

    public static void validarDatos(String origin, String destination) {
        StringCustomUtils.validarTamanio(origin, 1, 100,
                "El origen de la orden es requerido y debe tener entre 1 y 100 caracteres");

        StringCustomUtils.validarTamanio(destination, 1, 100,
                "El destino de la orden es requerido y debe tener entre 1 y 100 caracteres");

        if(origin.trim().equalsIgnoreCase(destination.trim()))
            throw new DatoInvalidoException("El origen y el destino no pueden ser iguales");
    }
    public void validarOrdenOcupada(){
        if (this.status == StatusOrder.CANCELLED) {
            throw new ConflictoException("La orden ya esta cancelada");
        }
        if (this.status == StatusOrder.DELIVERED){
            throw new ConflictoException("La orden ya fue entregada");
        }
    }

    public void cancelarOrder(){
        validarOrdenOcupada();
        actualizarStatus(StatusOrder.CANCELLED);
        this.updatedAt = Instant.now();
    }

    public void actualizarStatus(StatusOrder statusNew){
        validarOrdenOcupada();

        if(status == null)
            throw new DatoInvalidoException("El status de la orden es requerido");

        if (!status.puedeCambiar(statusNew))
            throw new ConflictoException("No se permite cambiar el estado de " + status + " a " + statusNew);

        this.status = statusNew;
        this.updatedAt = Instant.now();
    }

    public void actualizar(String origin, String destination) {
        validarOrdenOcupada();
        validarDatos(origin, destination);

        this.origin = origin.trim();
        this.destination = destination.trim();
        this.updatedAt = Instant.now();
    }

    public static Order crear(String origin, String destination){
        validarDatos(origin, destination);
        Instant ahora = Instant.now();
        return Order.builder()
                .origin(origin.trim())
                .destination(destination.trim())
                .status(StatusOrder.CREATED)
                .createdAt(ahora)
                .updatedAt(ahora)
                .build();
    }
}
