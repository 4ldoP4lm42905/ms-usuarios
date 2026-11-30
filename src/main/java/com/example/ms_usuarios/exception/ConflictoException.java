package com.example.ms_usuarios.exception;

/** 409: la operacion viola una regla de unicidad (ej. email repetido). */
public class ConflictoException extends RuntimeException {
    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
