package com.ait.order.service;

import com.ait.commons.dtos.order.OrderRequest;
import com.ait.commons.dtos.order.OrderResponse;
import com.ait.commons.enums.StatusOrder;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface OrderService {

    OrderResponse create(OrderRequest request);

    OrderResponse obtenerPorId(UUID idOrden);

    OrderResponse actualizarStatus(UUID id, StatusOrder nuevoStatus);

    List<OrderResponse> buscar(
            StatusOrder status, Instant desde,
            Instant hasta, String origin,
            String destination
    );

}
