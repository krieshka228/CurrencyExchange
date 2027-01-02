package com.kirieshka.service;

import com.kirieshka.dao.CurrencyDao;
import com.kirieshka.dto.GetCurrencyDTO;
import com.kirieshka.dto.PostCurrencyDTO;
import com.kirieshka.exception.DatabaseAddException;
import com.kirieshka.exception.DatabaseFindException;
import com.kirieshka.model.Currency;
import com.kirieshka.utils.DatabaseConnection;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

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
    public GetCurrencyDTO add(PostCurrencyDTO dto)
    throws DatabaseAddException {
        Currency currency = new Currency(null, dto.code(), dto.name(), dto.sign());
        cd.add(currency);
        return new GetCurrencyDTO(currency.getId(), currency.getCode(), currency.getFullName(),currency.getSign());
    }
    public Optional getCurrencyForCode(String code)
    throws DatabaseFindException {
        var currency = cd.getCurrencyForCode(code);
        Optional dto = Optional.of(new GetCurrencyDTO(
                currency.getId(),
                currency.getCode(),
                currency.getFullName(),
                currency.getSign()));
        return dto;
    }
}
