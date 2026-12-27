package com.kirieshka.service;

import com.kirieshka.dao.ExchangeRatesDao;
import com.kirieshka.dto.GetExchangeRatesDTO;
import com.kirieshka.utils.DatabaseConnection;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class ExchangeRatesService {
    private ExchangeRatesDao er;
    public ExchangeRatesService()
    {
        try{
            er = new ExchangeRatesDao(DatabaseConnection.getConnection());
        }
        catch (SQLException ex)
        {
            throw new RuntimeException("Не удалось получить соединение с БД", ex);
        }
    }
    public List<GetExchangeRatesDTO> findAll()
    {
        List<GetExchangeRatesDTO> exchangeRatesDTO = new ArrayList<>();
        var exchangeRates = er.findAll();
        for(var exchangeRate : exchangeRates)
        {
            exchangeRatesDTO.add(new GetExchangeRatesDTO(exchangeRate.getId(), exchangeRate.getBaseCurrency(), exchangeRate.getTargetCurrency(), exchangeRate.getRate()));
        }
        return exchangeRatesDTO;
    }
}
