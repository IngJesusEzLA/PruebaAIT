package com.ait.order.controller;

import com.ait.commons.dtos.Assignments.AssignDriverRequest;
import com.ait.commons.dtos.Assignments.OrderAssignmentResponse;
import com.ait.order.service.OrderAssignmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/order/{orderId}/assignment")
public class OrderAssignmentController {

    private final OrderAssignmentService service;

    @PostMapping
    public ResponseEntity<OrderAssignmentResponse> asignar(
            @PathVariable UUID orderId,
            @Valid @RequestBody AssignDriverRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.asignar(orderId,request.driverId())); }

    @GetMapping
    public OrderAssignmentResponse obtener(
            @PathVariable UUID orderId)
    { return service.obtener(orderId);
    }
    @PutMapping(value="/pdf",consumes= MediaType.MULTIPART_FORM_DATA_VALUE) public OrderAssignmentResponse pdf(
            @PathVariable UUID orderId,
            @RequestPart("file") MultipartFile file) {
        return service.subir(orderId,file,true);
    }
    @PutMapping(value="/image",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) public OrderAssignmentResponse imagen(
            @PathVariable UUID orderId,
            @RequestPart("file") MultipartFile file)
    { return service.subir(orderId,file,false); }
}

