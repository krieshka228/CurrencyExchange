package com.kirieshka.dto;

import com.kirieshka.model.Currency;

public record PostCurrencyDTO(String code, String name, String sign){
    @Override
    public String code() {
        return code;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public String sign() {
        return sign;
    }
    public static GetCurrencyDTO from(Currency c)
    {
        return new GetCurrencyDTO(c.getId(),c.getCode(),c.getFullName(),c.getSign());
    }
}