package com.kirieshka.service;

import com.kirieshka.dao.CurrencyDao;
import com.kirieshka.dto.GetCurrencyDTO;
import com.kirieshka.dto.PostCurrencyDTO;
import com.kirieshka.model.Currency;
import com.kirieshka.utils.DatabaseConnection;

import java.sql.SQLException;
import java.util.List;

public final class CurrencyService {
    private CurrencyDao cd;
    public CurrencyService()
    {
        try {
            cd = new CurrencyDao(DatabaseConnection.getConnection());
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Не удалось получить соединение с БД", e);
        }

    }
    public  List<GetCurrencyDTO> getAll()
    {
       var currencies = cd.findAll();
       return currencies.stream().map(GetCurrencyDTO::from).toList();

    }
    public Currency add(PostCurrencyDTO dto)
    {
        Currency currency = new Currency(null, dto.code(), dto.name(), dto.sign());
        cd.add(currency);
        return currency;
    }
    public GetCurrencyDTO getCurrencyForCode(String code)
    {
        var currency = cd.getCurrencyForCode(code);
        GetCurrencyDTO dto = new GetCurrencyDTO(
                currency.getId(),
                currency.getCode(),
                currency.getFullName(),
                currency.getSign());
        return dto;
    }
}
