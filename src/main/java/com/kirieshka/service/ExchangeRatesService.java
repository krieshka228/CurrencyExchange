package com.kirieshka.service;

import com.kirieshka.dao.CurrencyDao;
import com.kirieshka.dao.ExchangeRateDao;
import com.kirieshka.dto.GetCurrencyDTO;
import com.kirieshka.dto.GetExchangeDTO;
import com.kirieshka.dto.GetExchangeRatesDTO;
import com.kirieshka.dto.PostExchangeRatesDTO;
import com.kirieshka.exception.*;
import com.kirieshka.exception.NotExistCurrencyException;
import com.kirieshka.model.ExchangeRate;
import com.kirieshka.utils.DatabaseConnection;
import com.kirieshka.model.Currency;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class ExchangeRatesService {
    private ExchangeRateDao er;
    private CurrencyDao cd;
    public ExchangeRatesService()
    {
          try {
              er = new ExchangeRateDao(DatabaseConnection.getConnection());
              cd = new CurrencyDao(DatabaseConnection.getConnection());
          }
          catch (SQLException ex)
          {
              throw  new DatabaseConnectionException("Не удалось подключиться к базе данных", ex);
          }

    }
    public List<GetExchangeRatesDTO> findAll()
    {
        List<GetExchangeRatesDTO> exchangeRatesDTO = new ArrayList<>();
        var exchangeRates = er.findAll();

        for(var exchangeRate : exchangeRates)
        {
            Currency baseCurrency = cd.getCurrencyForId(exchangeRate.getBaseCurrencyId());
            Currency targetCurrency = cd.getCurrencyForId(exchangeRate.getTargetCurrencyId());
            exchangeRatesDTO.add(new GetExchangeRatesDTO(exchangeRate.getId(), GetCurrencyDTO.from(baseCurrency), GetCurrencyDTO.from(targetCurrency), exchangeRate.getRate()));
        }
        return exchangeRatesDTO;
    }
    public Optional add(PostExchangeRatesDTO dto)
    throws DatabaseAddException, DatabaseFindException, CodeIsEmptyException{
        Optional exchangeRateOptional = er.add(cd.getCurrencyForCode(dto.baseCurrencyCode()).getId() ,cd.getCurrencyForCode(dto.targetCurrencyCode()).getId() ,dto.rate());
        if(exchangeRateOptional.isPresent())
        {
            ExchangeRate exchangeRate = (ExchangeRate) exchangeRateOptional.get();
            return Optional.of(new GetExchangeRatesDTO(exchangeRate.getId(),GetCurrencyDTO.from(cd.getCurrencyForId(exchangeRate.getBaseCurrencyId())),GetCurrencyDTO.from(cd.getCurrencyForId(exchangeRate.getTargetCurrencyId())),exchangeRate.getRate()));
        }
        else
        {
            return Optional.empty();
        }
    }
    public GetExchangeRatesDTO findExchangeRatesForCodes(String path)
    throws DatabaseFindException{
        String[] couple = path.split("/");
        List<Currency> currencies = cd.findAll();
        List<String> codesCurrencies = currencies.stream().map(c-> c.getCode()).toList();
        try {
            char[] pathSymbols = couple[1].toCharArray();
            List<String> codes = new ArrayList<>();
            String code = new String("");
            for(var symbol: pathSymbols)
            {
                code = code + symbol;
                if(codesCurrencies.contains(code))
                {
                    codes.add(code);
                    code = "";
                }
            }
            try {
                Currency baseCurrency = cd.getCurrencyForCode(codes.get(0));
                Currency targetCurrency = cd.getCurrencyForCode(codes.get(1));
                if(baseCurrency.equals(targetCurrency))
                {
                    throw new SameCurrencyException("Одинаковые коды валют.");
                }

                Optional exchangeRateOptional = er.findForCurrenciesId(baseCurrency.getId(), targetCurrency.getId());
                if(exchangeRateOptional.isPresent())
                {
                    ExchangeRate exchangeRate = (ExchangeRate) exchangeRateOptional.get();
                    return new GetExchangeRatesDTO(exchangeRate.getId(), GetCurrencyDTO.from(baseCurrency), GetCurrencyDTO.from(targetCurrency), exchangeRate.getRate());
                }
                else
                {
                    throw new NotExistCoupleCurrency("Нет такого обменного курса. ");
                }
            }
            catch (IndexOutOfBoundsException ex)
            {
                throw new NotExistCurrencyException("Нет такой или таких валют.", ex);
            }
        }
        catch (ArrayIndexOutOfBoundsException ex)
        {
            throw new CodeIsEmptyException("Код валюты пустой. ");
        }




    }
    public Optional goExchange(String baseCurrencyCode, String targetCurrencyCode, double amount)
    {
        Currency baseCurrency = cd.getCurrencyForCode(baseCurrencyCode);
        Currency targetCurrency = cd.getCurrencyForCode(targetCurrencyCode);
        ExchangeRate exchangeRate;
        GetExchangeDTO exchangeDTO;
        Optional exchangeRateOptional = findExchangeRateForCurrenciesId(baseCurrency.getId(),targetCurrency.getId());
        if(exchangeRateOptional.isPresent())
        {
            exchangeRate = (ExchangeRate) exchangeRateOptional.get();
            double rate = exchangeRate.getRate();
            double converedAmount = rate * amount;
            Currency baseCurrency1 = cd.getCurrencyForId(exchangeRate.getBaseCurrencyId());
            Currency targetCurrency1 = cd.getCurrencyForId(exchangeRate.getTargetCurrencyId());
            GetExchangeRatesDTO exchangeRatesDTO = new GetExchangeRatesDTO(exchangeRate.getId(),GetCurrencyDTO.from(baseCurrency1),GetCurrencyDTO.from(targetCurrency1),exchangeRate.getRate());
            exchangeDTO = new GetExchangeDTO(exchangeRatesDTO, amount, converedAmount);
            return Optional.of(exchangeDTO);
        }
        else
        {
            return Optional.empty();
        }

    }
    public Optional findExchangeRateForCurrenciesId(int baseCurrencyId, int targetCurrencyId)
    {
        Optional exchangeRate = er.findForCurrenciesId(baseCurrencyId,targetCurrencyId);
        if(exchangeRate.isPresent())
        {
            return exchangeRate;
        }
        else {
            Optional reversExchangeRate = reversExchangeRate(baseCurrencyId,targetCurrencyId);
            if(reversExchangeRate.isPresent())
            {
                return reversExchangeRate;
            }
            else
            {
                return crossExchangeRate(baseCurrencyId,targetCurrencyId);
            }
        }

    }
    private Optional crossExchangeRate(int baseCurrencyId, int targetCurrencyId)
    {
       Optional  exchangeRate = findExchangeRatesOrRevers(baseCurrencyId,targetCurrencyId);
        if (exchangeRate.isPresent())
        {
            return exchangeRate;
        }
        else
        {
            List<Currency> currencies = cd.findAll();
            for (var currency : currencies)
            {
                Optional currentExchangeRateOptional = findExchangeRatesOrRevers(baseCurrencyId,currency.getId());
                if(currentExchangeRateOptional.isPresent())
                {
                    ExchangeRate currentExchangeRate = (ExchangeRate) currentExchangeRateOptional.get();
                    Optional targetCurrencyExchangeRateOptional = findExchangeRatesOrRevers(currentExchangeRate.getTargetCurrencyId(), targetCurrencyId);
                    if(targetCurrencyExchangeRateOptional.isPresent())
                    {
                        ExchangeRate targetCurrencyExchangeRate = (ExchangeRate) targetCurrencyExchangeRateOptional.get();
                        double rate = currentExchangeRate.getRate() / targetCurrencyExchangeRate.getRate();
                        ExchangeRate targetExchangeRate = new ExchangeRate(20, baseCurrencyId,targetCurrencyId, rate);
                        return Optional.of(targetExchangeRate);
                    }
                }
            }
        }
        return Optional.empty();
    }
    private Optional reversExchangeRate(int baseCurrencyId, int targetCurrencyId)
    {
        Optional exchangeRate = er.findForCurrenciesId(targetCurrencyId,baseCurrencyId);
        if(exchangeRate.isPresent())
        {
           ExchangeRate exchangeRate1 = (ExchangeRate) exchangeRate.get();
            return Optional.of(new ExchangeRate(exchangeRate1.getId(),exchangeRate1.getTargetCurrencyId(),exchangeRate1.getBaseCurrencyId(),Math.pow(exchangeRate1.getRate(),-1)));
        }
        else
        {
            return Optional.empty();
        }
    }
    private Optional findExchangeRatesOrRevers(int baseCurrencyId, int targetCurrencyId) {
        Optional exchangeRate = er.findForCurrenciesId(baseCurrencyId, targetCurrencyId);
        if (exchangeRate.isPresent()) {
            return exchangeRate;
        } else {
            Optional reversExchangeRate = reversExchangeRate(baseCurrencyId, targetCurrencyId);
            return reversExchangeRate;
        }
    }
    public GetExchangeRatesDTO editExchangeRate(GetExchangeRatesDTO exchangeRatesDTO, double nextRate)
    {
        ExchangeRate exchangeRate = new ExchangeRate(exchangeRatesDTO.Id(),exchangeRatesDTO.baseCurrency().id(),exchangeRatesDTO.targetCurrency().id(), exchangeRatesDTO.rate());
        ExchangeRate nextExchangeRate = er.editExchangeRate(exchangeRate, nextRate);
        GetExchangeRatesDTO ratesDTO = new GetExchangeRatesDTO(nextExchangeRate.getId(), GetCurrencyDTO.from(cd.getCurrencyForId(nextExchangeRate.getBaseCurrencyId())), GetCurrencyDTO.from(cd.getCurrencyForId(nextExchangeRate.getTargetCurrencyId())), nextExchangeRate.getRate());
        return ratesDTO;
    }
}
