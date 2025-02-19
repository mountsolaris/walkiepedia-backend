package com.walkspring.enums;

public enum CheckinStatus {

    DISCLOSED("Visible to all Users"),
    UNDISCLOSED("Visible to Creator only");

    private String status;

    private CheckinStatus(String status) {
        this.status = status;
    }

}
