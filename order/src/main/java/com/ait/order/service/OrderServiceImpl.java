package com.ait.order.service;

import com.ait.commons.dtos.order.OrderRequest;
import com.ait.commons.dtos.order.OrderResponse;
import com.ait.commons.enums.StatusOrder;
import com.ait.commons.exceptions.DatoInvalidoException;
import com.ait.commons.exceptions.RecursoNoEncontradoException;
import com.ait.order.entity.Order;
import com.ait.order.mapper.OrderMapper;
import com.ait.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static com.ait.order.specifications.OrderSpecifications.*;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class OrderServiceImpl implements OrderService{

    private static final Sort MAS_RECIENTES_PRIMERO = Sort.by(Sort.Direction.DESC, "createdAt");

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    @Override
    public OrderResponse create(OrderRequest request) {

        log.info("Registrando orden origen={} destino={}", request.origin(), request.destination());

        Order order = orderMapper.requestAEntidad(request);

        orderRepository.saveAndFlush(order);

        log.info("Orden registrada id={}", order.getIdOrder());

        return orderMapper.entidadAResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse obtenerPorId(UUID id) {

        log.info("Buscando orden id={}", id);

        return orderMapper.entidadAResponse(
                orderRepository.findById(id).orElseThrow(() ->
                        new RecursoNoEncontradoException("Orden no encontrada con ID: " + id)));
    }

    @Override
    public OrderResponse actualizarStatus(UUID id, StatusOrder nuevoStatus) {

        Order order = orderRepository.findById(id).orElseThrow(() ->
                new RecursoNoEncontradoException("Orden no encontrada con ID: " + id));

        StatusOrder anterior = order.getStatus();

        order.actualizarStatus(nuevoStatus);

        orderRepository.saveAndFlush(order);

        log.info("Orden id={} cambió de status {} a {}", id, anterior, nuevoStatus);

        return orderMapper.entidadAResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> buscar(StatusOrder status, Instant desde, Instant hasta,
                                      String origin, String destination) {

        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new DatoInvalidoException("La fecha 'desde' no puede ser posterior a 'hasta'");
        }

        if (desde != null && hasta != null && desde.equals(hasta)) {
            throw new DatoInvalidoException("Las fechas 'desde' y 'hasta' no pueden ser iguales para filtrar un rango");
        }

        if (destination != null && destination.isBlank()) {
            throw new DatoInvalidoException("El filtro de destino no puede estar vacío ni contener solo espacios");
        }

        log.info("Buscando órdenes status={} desde={} hasta={} origen={} destino={}",
                status, desde, hasta, origin, destination);

        Specification<Order> filtro = Specification.allOf(
                conStatus(status),
                creadaDesde(desde),
                creadaAntesDe(hasta),
                filtroOrigen(origin),
                destinoContiene(destination));

        return orderRepository.findAll(filtro, MAS_RECIENTES_PRIMERO).stream()
                .map(orderMapper::entidadAResponse)
                .toList();
    }
}
