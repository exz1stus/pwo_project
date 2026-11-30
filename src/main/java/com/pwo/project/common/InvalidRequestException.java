package com.pwo.project.common;

/**
 * Thrown when request data is well-formed but logically inconsistent, e.g. dates in the wrong order.
 *
 * @author s101747-pl
 */
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
