package com.ait.order.specifications;

import com.ait.commons.enums.StatusOrder;
import com.ait.order.entity.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;

public final class OrderSpecifications {

    private OrderSpecifications(){

    }

    public static Specification<Order> conStatus(StatusOrder status) {
        return (root, query, cb) ->
                status == null
                        ? null
                        : cb.equal(root.get("status") , status);
    }

    public static Specification<Order> creadaDesde(Instant desde) {
        return (root, query, cb) ->
                desde == null
                        ? null
                        : cb.greaterThanOrEqualTo(root.<Instant>get("createdAt"), desde);
    }

    public static Specification<Order> creadaAntesDe(Instant hasta) {
        return (root, query, cb) ->
                hasta == null
                        ? null
                        : cb.lessThan(root.<Instant>get("createdAt"), hasta);
    }

    public static Specification<Order> filtroOrigen(String texto) {
        return contiene("origin", texto);
    }

    public static Specification<Order> destinoContiene(String texto) {
        return contiene("destination", texto);
    }

    private static Specification<Order> contiene(String campo, String texto) {
        return (root, query, cb) -> {
            if (texto == null || texto.isBlank())
                return null;

            String patron = "%" + escaparLike(texto.trim().toLowerCase()) + "%";
            return cb.like(cb.lower(root.<String>get(campo)), patron, '\\');
        };
    }

    private static String escaparLike(String texto) {
        return texto.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }



}
