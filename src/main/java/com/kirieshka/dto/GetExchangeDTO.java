package com.kirieshka.dto;

public record GetExchangeDTO(GetExchangeRatesDTO dto, double amount, double convertedAmount) {
    @Override
    public GetExchangeRatesDTO dto() {
        return dto;
    }

    @Override
    public double amount() {
        return amount;
    }

    @Override
    public double convertedAmount() {
        return convertedAmount;
    }
}
