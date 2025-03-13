package com.walkspring.exceptions;

public class CheckinNotFoundException extends RuntimeException {
    public CheckinNotFoundException(String message) {
        super("There is no checkin registered:" + message);
    }
}
