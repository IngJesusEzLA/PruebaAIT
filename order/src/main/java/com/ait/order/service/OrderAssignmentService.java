package com.ait.order.service;

import com.ait.commons.dtos.Assignments.OrderAssignmentResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface OrderAssignmentService {

    OrderAssignmentResponse asignar(UUID orderId, UUID driverId);

    OrderAssignmentResponse subir(UUID orderId, MultipartFile file, boolean pdf);

    OrderAssignmentResponse obtener(UUID orderId);
}
