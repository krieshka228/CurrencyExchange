package com.kirieshka.dto;

public record ErrorJsonResponse(String message) {

    @Override
    public String message() {
        return message;
    }
}
