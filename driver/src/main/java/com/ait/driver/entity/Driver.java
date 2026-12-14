package com.ait.driver.entity;

import jakarta.persistence.*;
import lombok.*;
import com.ait.commons.exceptions.ConflictoException;
import com.ait.commons.exceptions.DatoInvalidoException;
import com.ait.commons.utils.StringCustomUtils;

import java.util.UUID;

@Entity
@Table(name = "DRIVER")
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@Getter
public class Driver {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "ID")
    private UUID idDriver;

    @Column (name = "NAME", length = 100, nullable = false)
    private String name;

    @Column (name = "LICENSE_NUMBER", length = 50 , nullable = false)
    private String licenseNumber;

    @Column (name = "ACTIVE", nullable = false)
    private Boolean active;

    public static void validarDatos(String name, String licenseNumber) {
        StringCustomUtils.validarTamanio(name, 1, 100,
                "El nombre del conductor es requerido y debe tener entre 1 y 100 caracteres");

        StringCustomUtils.validarTamanio(licenseNumber, 1, 50,
                "EL numero de licencia de conductor es requerido y debe tener entre 1 y 50 caracteres");
        ;
    }

    public static Driver crear(String name, String licenseNumber){
        validarDatos(name, licenseNumber);
        return Driver.builder()
                .name(name.trim())
                .licenseNumber(licenseNumber.trim())
                .active(true)
                .build();
    }
}
