package com.ait.order.mapper;

import com.ait.commons.dtos.order.OrderRequest;
import com.ait.commons.dtos.order.OrderResponse;
import com.ait.commons.mapper.CommonMapper;
import com.ait.order.entity.Order;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper implements CommonMapper<OrderRequest , OrderResponse, Order> {

    @Override
    public Order requestAEntidad(OrderRequest request) {
        return request == null
                ? null
                : Order.crear(
                request.origin(),
                request.destination()
        );
    }

    @Override
    public OrderResponse entidadAResponse(Order entidad) {
        return entidad == null
                ? null
                : new OrderResponse(
                        entidad.getIdOrder(),
                        entidad.getOrigin(),
                        entidad.getStatus(),
                        entidad.getDestination(),
                        entidad.getCreatedAt(),
                        entidad.getUpdatedAt()
        )
                ;
    }
}
