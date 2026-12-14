package com.ait.order.service;

import com.ait.commons.clients.DriverClient;
import com.ait.commons.dtos.Assignments.OrderAssignmentResponse;
import com.ait.commons.dtos.driver.DriverResponse;
import com.ait.commons.exceptions.ConflictoException;
import com.ait.commons.exceptions.DatoInvalidoException;
import com.ait.commons.exceptions.RecursoNoEncontradoException;
import com.ait.commons.exceptions.ServicioNoDisponibleException;
import com.ait.order.entity.Order;
import com.ait.order.entity.OrderAssignment;
import com.ait.order.repository.OrderAssignmentRepository;
import com.ait.order.repository.OrderRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class OrderAssignmentServiceImpl implements OrderAssignmentService {

    private final OrderRepository orders;

    private final OrderAssignmentRepository assignments;

    private final DriverClient drivers;

    @Override
    public OrderAssignmentResponse asignar(UUID orderId, UUID driverId) {

        Order order = orders.findById(orderId)
                .orElseThrow(()->
                        new RecursoNoEncontradoException("Orden no encontrada: "+orderId));

        if (order.getStatus()!=com.ait.commons.enums.StatusOrder.CREATED)
            throw new ConflictoException("Solo se asigna conductor a órdenes CREATED");

        if (assignments.findByOrderId(orderId).isPresent())
            throw new ConflictoException("La orden ya tiene conductor asignado");
        try {
            DriverResponse driver = drivers.obtenerPorId(driverId);

            if (driver == null || !Boolean.TRUE.equals(driver.active()))
                throw new ConflictoException("El conductor no está activo");
        } catch (FeignException.NotFound e) {
            throw new RecursoNoEncontradoException("Conductor no encontrado: "+driverId);
        }
        catch (FeignException e) {
            throw new ServicioNoDisponibleException("No fue posible validar el conductor en Driver");
        }
        return response(assignments.saveAndFlush(OrderAssignment.crear(orderId,driverId)));
    }

    @Override
    public OrderAssignmentResponse subir(UUID orderId, MultipartFile file, boolean pdf) {
        OrderAssignment a = assignments.findByOrderId(orderId).orElseThrow(()->
                new RecursoNoEncontradoException("La orden no tiene asignación"));
        if(file==null || file.isEmpty())
            throw new DatoInvalidoException("El archivo es obligatorio");
        long max=pdf?10L*1024*1024:5L*1024*1024;
        if(file.getSize()>max)
            throw new DatoInvalidoException("El archivo supera el máximo permitido de "+(pdf?"10":"5")+" MB");
        String name=file.getOriginalFilename()
                == null
                ?"archivo":file.getOriginalFilename().replaceAll("[^a-zA-Z0-9._-]","_");

        if(name.length()>255) name=name.substring(name.length()-255);

        String type=file.getContentType()
                == null
                ?"":file.getContentType().toLowerCase(Locale.ROOT);

        try {
            byte[] data=file.getBytes();
            if(pdf) {
                if(!name.toLowerCase(Locale.ROOT).endsWith(".pdf") || data.length<5
                        || !new String(data,0,5, StandardCharsets.US_ASCII).equals("%PDF-")
                        || (!type.isEmpty()&&!type.equals("application/pdf")))
                    throw new DatoInvalidoException("Debe cargar un PDF válido");
                a.agregarPdf(name, data);
            } else {
                boolean png=data.length>=8 && (data[0]&255)==137 && data[1]==80 && data[2]==78 && data[3]==71;
                boolean jpg=data.length>=3 && (data[0]&255)==255 && (data[1]&255)==216 && (data[2]&255)==255;
                if(!(name.toLowerCase(Locale.ROOT).matches(".*\\.(png|jpe?g)$") && (png||jpg))
                        || (!type.isEmpty()&&!type.matches("image/(png|jpeg|jpg)")))
                    throw new DatoInvalidoException("Debe cargar una imagen PNG o JPG válida");
                a.agregarImagen(name,data);
            }
            return response(assignments.saveAndFlush(a));
        } catch(IOException e) {
            throw new DatoInvalidoException("No se pudo leer el archivo");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public OrderAssignmentResponse obtener(UUID orderId) {
        return assignments.findByOrderId(orderId).map(this::response).orElseThrow(()->new
                RecursoNoEncontradoException("La orden no tiene asignación")); }
private OrderAssignmentResponse response(OrderAssignment a) {
        return new OrderAssignmentResponse(a.getId(),
                a.getOrderId(),
                a.getDriverId(),
                a.getPdfFileName(),
                a.getImageFileName(),
                a.getCreatedAt(),
                a.getUpdatedAt());
    }
}
