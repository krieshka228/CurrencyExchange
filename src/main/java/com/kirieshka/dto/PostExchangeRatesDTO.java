package com.kirieshka.dto;

import com.kirieshka.model.Currency;

public record PostExchangeRatesDTO(Currency baseCurrency, Currency targetCurrency, double rate) {
    @Override
    public Currency baseCurrency() {
        return baseCurrency;
    }

    @Override
    public Currency targetCurrency() {
        return targetCurrency;
    }

    @Override
    public double rate() {
        return rate;
    }
}
