package com.kirieshka.dto;

import com.kirieshka.model.Currency;

public record GetExchangeRatesDTO(int Id, GetCurrencyDTO baseCurrency, GetCurrencyDTO targetCurrency, double rate) {
    @Override
    public int Id() {
        return Id;
    }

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
}
