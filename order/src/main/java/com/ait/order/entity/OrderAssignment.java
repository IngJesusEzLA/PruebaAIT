package com.ait.order.entity;

import com.ait.commons.exceptions.DatoInvalidoException;
import com.ait.commons.utils.StringCustomUtils;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ORDER_ASSIGNMENTS")
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@Getter
public class OrderAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "ID")
    private UUID id;

    @Column(name = "ORDER_ID", nullable = false, unique = true)
    private UUID orderId;

    @Column(name = "DRIVER_ID", nullable = false)
    private UUID driverId;

    @Column(name = "PDF_FILE_NAME", length = 255)
    private String pdfFileName;

    @Column(name = "PDF_DATA", columnDefinition = "bytea")
    private byte[] pdfData;

    @Column(name = "IMAGE_FILE_NAME", length = 255)
    private String imageFileName;

    @Column(name = "IMAGE_DATA", columnDefinition = "bytea")
    private byte[] imageData;

    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "UPDATED_AT", nullable = false)
    private Instant updatedAt;

    public static void validarDatos(UUID orderId, UUID driverId) {
        if (orderId == null) {
            throw new DatoInvalidoException("El ID de la orden es requerido");
        }
        if (driverId == null) {
            throw new DatoInvalidoException("El ID del conductor es requerido");
        }
    }

    public static void validarArchivo(String fileName, byte[] data, String tipoArchivo) {
        StringCustomUtils.validarTamanio(fileName, 1, 255,
                "El nombre del archivo " + tipoArchivo + " es requerido y debe tener entre 1 y 255 caracteres");
        if (data == null || data.length == 0) {
            throw new DatoInvalidoException("El contenido del archivo " + tipoArchivo + " no puede estar vacío");
        }
    }

    public static OrderAssignment crear(UUID orderId, UUID driverId) {
        validarDatos(orderId, driverId);
        Instant now = Instant.now();
        return OrderAssignment.builder()
                .orderId(orderId)
                .driverId(driverId)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public void agregarPdf(String fileName, byte[] data) {
        validarArchivo(fileName, data, "PDF");
        this.pdfFileName = fileName.trim();
        this.pdfData = data;
        this.updatedAt = Instant.now();
    }

    public void agregarImagen(String fileName, byte[] data) {
        validarArchivo(fileName, data, "imagen");
        this.imageFileName = fileName.trim();
        this.imageData = data;
        this.updatedAt = Instant.now();
    }

    @PrePersist
    void alCrear() {
        Instant now = Instant.now();
        if (createdAt == null) {
            createdAt = now;
        }
        if (updatedAt == null) {
            updatedAt = now;
        }
    }
}