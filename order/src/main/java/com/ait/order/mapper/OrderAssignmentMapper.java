package com.ait.order.mapper;

import com.ait.commons.dtos.Assignments.OrderAssignmentResponse;
import com.ait.order.entity.OrderAssignment;
import org.springframework.stereotype.Component;

@Component
public class OrderAssignmentMapper {
    public OrderAssignmentResponse toResponse(OrderAssignment assignment) {
        return new OrderAssignmentResponse(
                assignment.getId(),
                assignment.getOrderId(),
                assignment.getDriverId(),
                assignment.getPdfFileName(),
                assignment.getImageFileName(),
                assignment.getCreatedAt(),
                assignment.getUpdatedAt());
    }
}
