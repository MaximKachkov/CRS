package com.mycompany.crsproject.service;

public class ServiceException extends RuntimeException {

    public ServiceException(String message) {
        // custom runtime exception for service-layer validation/authorization errors
        super(message);
    }

    public ServiceException(String message, Throwable cause) {
        // keep original exception so stack trace still shows real root cause
        super(message, cause);
    }
}
