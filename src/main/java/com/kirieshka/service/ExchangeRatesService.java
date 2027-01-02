package com.kirieshka.service;

import com.kirieshka.dao.CurrencyDao;
import com.kirieshka.dao.ExchangeRateDao;
import com.kirieshka.dto.*;
import com.kirieshka.exception.*;
import com.kirieshka.exception.NotExistCurrencyException;
import com.kirieshka.model.ExchangeRate;
import com.kirieshka.utils.DatabaseConnection;
import com.kirieshka.model.Currency;
import org.sqlite.SQLiteErrorCode;
import org.sqlite.SQLiteException;

import java.math.BigDecimal;
import java.math.RoundingMode;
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
        try {
            for(var exchangeRate : exchangeRates)
            {
                Currency baseCurrency = cd.getCurrencyForId(exchangeRate.getBaseCurrencyId());
                Currency targetCurrency = cd.getCurrencyForId(exchangeRate.getTargetCurrencyId());
                exchangeRatesDTO.add(new GetExchangeRatesDTO(exchangeRate.getId(), GetCurrencyDTO.from(baseCurrency), GetCurrencyDTO.from(targetCurrency), exchangeRate.getRate()));
            }
            return exchangeRatesDTO;
        }
        catch (SQLException ex)
        {
            throw new DatabaseFindException("currency по id не найдено. ", 400);
        }
    }
    public GetExchangeRatesDTO add(String baseCurrencyCode, String targetCurrencyCode, String rateStr)
    throws BaseException{
        try {
            if(isValidCodes(baseCurrencyCode, targetCurrencyCode))
            {
                double rate = getDigit(rateStr);
                Optional exchangeRateOptional = er.add(cd.getCurrencyForCode(baseCurrencyCode).getId() ,cd.getCurrencyForCode(targetCurrencyCode).getId() , rate);
                ExchangeRate exchangeRate = (ExchangeRate) exchangeRateOptional.get();
                return new GetExchangeRatesDTO(exchangeRate.getId(),GetCurrencyDTO.from(cd.getCurrencyForId(exchangeRate.getBaseCurrencyId())),GetCurrencyDTO.from(cd.getCurrencyForId(exchangeRate.getTargetCurrencyId())),exchangeRate.getRate());
            }
            else
            {
                throw new NotValidParametrsException("Не валидная форма. ", 400);
            }
        }
        catch (SQLException ex)
        {
            if(SQLiteException.class.isInstance(ex)) {
                SQLiteException sqLiteEx = (SQLiteException) ex;
                if (sqLiteEx.getResultCode() == SQLiteErrorCode.SQLITE_CONSTRAINT_UNIQUE || sqLiteEx.getResultCode() == SQLiteErrorCode.SQLITE_CONSTRAINT_PRIMARYKEY) {
                    throw new DatabaseAddException("Такой курс уже есть.", 409);
                }
            }
            throw new DatabaseAddException("Не удалось добавить курс. ", 500);
        }
}
    public GetExchangeRatesDTO findExchangeRatesForCodes(String path)
    throws DatabaseFindException {
        String[] couple = path.split("/");
            List<Currency> currencies = cd.findAll();
            List<String> codesCurrencies = currencies.stream().map(c -> c.getCode()).toList();
            try {
                char[] pathSymbols = couple[1].toCharArray();
                List<String> codes = new ArrayList<>();
                String code = new String("");
                if (pathSymbols.length != 6) {
                    throw new NotExistCoupleCurrency("Коды превышают или не доходят максимальной длины. ", 404);
                }
                for (var symbol : pathSymbols) {
                    code = code + symbol;
                    if (codesCurrencies.contains(code)) {
                        codes.add(code);
                        code = "";
                    }
                }
                try {
                    if (codes.get(0).equals(codes.get(1))) {
                        throw new SameCurrencyException("Одинаковые коды валют.", 400);
                    }
                    Currency baseCurrency = cd.getCurrencyForCode(codes.get(0));
                    Currency targetCurrency = cd.getCurrencyForCode(codes.get(1));


                    Optional exchangeRateOptional = er.findForCurrenciesId(baseCurrency.getId(), targetCurrency.getId());
                    if (exchangeRateOptional.isPresent()) {
                        ExchangeRate exchangeRate = (ExchangeRate) exchangeRateOptional.get();
                        return new GetExchangeRatesDTO(exchangeRate.getId(), GetCurrencyDTO.from(baseCurrency), GetCurrencyDTO.from(targetCurrency), exchangeRate.getRate());
                    } else {
                        throw new NotExistCoupleCurrency("Нет такого обменного курса. ", 404);
                    }
                } catch (IndexOutOfBoundsException ex) {
                    throw new NotExistCurrencyException("Нет такой или таких валют.", 404);
                }
            } catch (ArrayIndexOutOfBoundsException ex) {
                throw new CodeIsEmptyException("Код валюты пустой. ", 400);
            }
    }
    public GetExchangeDTO goExchange(String baseCurrencyCode, String targetCurrencyCode, String amountStr)
    throws  DatabaseFindException, NotExistCoupleCurrency{
        if(!isValidCodes(baseCurrencyCode,targetCurrencyCode))
        {
            throw new NotValidParametrsException("Не валидная форма. ", 400);
        }
        double amount = getDigit(amountStr);
        Currency baseCurrency = cd.getCurrencyForCode(baseCurrencyCode);
        Currency targetCurrency = cd.getCurrencyForCode(targetCurrencyCode);
        ExchangeRate exchangeRate;
        Optional exchangeRateOptional = findExchangeRateForCurrenciesId(baseCurrency.getId(),targetCurrency.getId());
        if(exchangeRateOptional.isPresent())
        {
            exchangeRate = (ExchangeRate) exchangeRateOptional.get();
            double rate = exchangeRate.getRate();
            double converedAmount = rate * amount;
            try {
                Currency baseCurrency1 = cd.getCurrencyForId(exchangeRate.getBaseCurrencyId());
                Currency targetCurrency1 = cd.getCurrencyForId(exchangeRate.getTargetCurrencyId());
                BigDecimal bd = new BigDecimal(Double.toString(converedAmount));
                bd = bd.setScale(2, RoundingMode.HALF_UP);
                converedAmount = bd.doubleValue();
                GetExchangeDTO exchangeDTO = new GetExchangeDTO(GetCurrencyDTO.from(baseCurrency1),GetCurrencyDTO.from(targetCurrency1),exchangeRate.getRate(), amount, converedAmount);
                return exchangeDTO;
            }
            catch (SQLException ex)
            {
                if(SQLiteException.class.isInstance(ex))
                {
                    if(ex.getErrorCode() == SQLiteErrorCode.SQLITE_CONSTRAINT_FOREIGNKEY.code)
                    {
                        throw new DatabaseFindException("Такой валюты нет. ", 400);
                    }
                }
                throw new DatabaseFindException("Не удалось найти валюту.", 500);
            }

        }
        else
        {
            throw new DatabaseFindException("Нет такого курса. ", 404);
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
    public GetExchangeRatesDTO editExchangeRate(GetExchangeRatesDTO exchangeRatesDTO, String body)
    throws BaseException{
        double nextRate = parseRateInBody(body);
        ExchangeRate exchangeRate = new ExchangeRate(exchangeRatesDTO.id(),exchangeRatesDTO.baseCurrency().id(),exchangeRatesDTO.targetCurrency().id(), exchangeRatesDTO.rate());
        try {
            ExchangeRate nextExchangeRate = er.editExchangeRate(exchangeRate, nextRate);
            GetExchangeRatesDTO ratesDTO = new GetExchangeRatesDTO(nextExchangeRate.getId(), GetCurrencyDTO.from(cd.getCurrencyForId(nextExchangeRate.getBaseCurrencyId())), GetCurrencyDTO.from(cd.getCurrencyForId(nextExchangeRate.getTargetCurrencyId())), nextExchangeRate.getRate());
            return ratesDTO;
        }
        catch (SQLException ex)
        {
            throw new DataBaseEditException("Не удалось изменить курс. ", 500);
        }

    }
    public double parseRateInBody(String body)
    {
        if(!isValidBody(body))
        {
            throw new NotValidParametrsException("Не валидна форма. ", 400);
        }
        String rate = body.split("=")[1];
        return getDigit(rate);
    }
    public boolean isValidBody(String body)
    {
        if(body.isBlank())
        {
            return false;
        }
        String[] partsBody = body.split("=");
        if(partsBody.length != 2 || partsBody[1].equals("") || partsBody[1].isBlank() || !partsBody[0].equals("rate"))
        {
            return false;
        }
        return true;
    }
    public double getDigit(String digitStr) {
        try {
            if(digitStr == null)
            {
                throw new NotValidParametrsException("Численный параметр отсутвует. ", 400);
            }
            double digit = Double.parseDouble(digitStr);
            if (digit > 0) {
                return digit;
            } else {
                throw new NotValidParametrsException("Численный параметр меньше или равен нулю. ", 400);
            }
        } catch (NumberFormatException ex) {
            throw new NotValidParametrsException("Численный параметр не является числом. ", 400);
        }
    }
    public boolean isValidCodes(String baseCurrencyCode, String targetCurrencyCode)
    {
        if (baseCurrencyCode == null || targetCurrencyCode == null || targetCurrencyCode.length() != 3 || baseCurrencyCode.length() != 3 ||  baseCurrencyCode.equals(targetCurrencyCode) || baseCurrencyCode.isBlank() || targetCurrencyCode.isBlank() || !baseCurrencyCode.equals(baseCurrencyCode.toUpperCase()) || !targetCurrencyCode.equals(targetCurrencyCode.toUpperCase())) {
            return false;
        }
        return true;
    }
}
