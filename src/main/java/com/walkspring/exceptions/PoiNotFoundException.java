package com.walkspring.exceptions;

public class PoiNotFoundException extends RuntimeException {
    public PoiNotFoundException(String message) {
        super("No POI found in database: " + message);
    }
}
