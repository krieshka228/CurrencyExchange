package com.kirieshka.service;

import com.kirieshka.dao.CurrencyDao;
import com.kirieshka.model.Currency;
import com.kirieshka.utils.DatabaseConnection;

import java.sql.SQLException;
import java.util.List;

public class CurrencyService {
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
    public  List<Currency> getAll()
    {
       return cd.findAll();
    }
    public Currency add(Currency currency)
    {
        cd.add(currency);
        return currency;
    }
    public Currency getCurrencyForCode(String code)
    {
        return cd.getCurrencyForCode(code);
    }
}
