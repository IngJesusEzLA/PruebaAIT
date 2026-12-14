package com.ait.commons.enums;

import com.ait.commons.exceptions.DatoInvalidoException;
import com.ait.commons.utils.ValoresNumericosUtils;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

@RequiredArgsConstructor
@Getter
public enum StatusOrder {

    CREATED(1L, "Orden creada", true, true){
        @Override
        public Set<StatusOrder> puedeCambiar() {
            return EnumSet.of(IN_TRANSIT, CANCELLED);
        }
    },
    IN_TRANSIT(2L, "Orden en transito", true, false) {
        @Override
        public Set<StatusOrder> puedeCambiar() {
            return EnumSet.of(DELIVERED, CANCELLED);
        }
    },
    DELIVERED(3L, "Orden entregada", false, false) {
        @Override
        public Set<StatusOrder> puedeCambiar() {
            return Set.of();
        }
    },
    CANCELLED(4L, "Orden cancelada", false, false) {
        @Override
        public Set<StatusOrder> puedeCambiar() {
            return Set.of();
        }
    };

    private final Long codigo;
    private final String descripcion;
    private final boolean actualizable;
    private final boolean eliminable;

    public abstract Set<StatusOrder> puedeCambiar();

    public boolean puedeCambiar(StatusOrder statusOrder) {
        return puedeCambiar().contains(statusOrder);
    }
    public static StatusOrder obtenerStatusPorCodigo(Long codigo) {
            ValoresNumericosUtils.validarLongPositivo(codigo, "El codigo es requerido y debe ser positivo");
            for(StatusOrder e: values()){
                if(Objects.equals(e.codigo, codigo)){
                    return e;
                }
            }
            throw new DatoInvalidoException("Codigo de estadus no válido" + codigo);
    }
}
