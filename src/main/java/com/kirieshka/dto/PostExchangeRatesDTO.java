package com.kirieshka.dto;

import com.kirieshka.model.Currency;

public record PostExchangeRatesDTO(int baseCurrencyId, int targetCurrencyId, double rate) {
    @Override
    public int baseCurrencyId() {
        return baseCurrencyId;
    }

    @Override
    public  int targetCurrencyId() {
        return targetCurrencyId;
    }

    @Override
    public double rate() {
        return rate;
    }
}
