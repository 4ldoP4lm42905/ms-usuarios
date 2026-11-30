package com.example.ms_usuarios.exception;

/** 401: email o password incorrectos (mensaje generico para no revelar cual fallo). */
public class CredencialesInvalidasException extends RuntimeException {
    public CredencialesInvalidasException() {
        super("Email o password incorrectos");
    }
}
