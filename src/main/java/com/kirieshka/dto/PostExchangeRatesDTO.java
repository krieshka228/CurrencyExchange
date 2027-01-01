package com.kirieshka.dto;

public record PostExchangeRatesDTO(String baseCurrencyCode, String targetCurrencyCode, double rate) {
    @Override
    public String baseCurrencyCode() {
        return baseCurrencyCode;
    }

    @Override
    public  String targetCurrencyCode() {
        return targetCurrencyCode;
    }

    @Override
    public double rate() {
        return rate;
    }
}
