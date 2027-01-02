package com.kirieshka.dto;

public record GetExchangeDTO(GetCurrencyDTO baseCurrency, GetCurrencyDTO targetCurrency, double rate, double amount, double convertedAmount) {
    @Override
    public GetCurrencyDTO baseCurrency() {
        return baseCurrency;
    }

    @Override
    public GetCurrencyDTO targetCurrency() {
        return targetCurrency;
    }

    @Override
    public double rate() {
        return rate;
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
