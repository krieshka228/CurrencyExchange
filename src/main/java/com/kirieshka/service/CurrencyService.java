package com.kirieshka.service;

import com.kirieshka.dao.CurrencyDao;
import com.kirieshka.dto.ErrorJsonResponse;
import com.kirieshka.dto.GetCurrencyDTO;
import com.kirieshka.dto.PostCurrencyDTO;
import com.kirieshka.exception.DatabaseAddException;
import com.kirieshka.exception.DatabaseFindException;
import com.kirieshka.exception.NotValidParametrsException;
import com.kirieshka.model.Currency;
import com.kirieshka.utils.DatabaseConnection;
import org.sqlite.SQLiteErrorCode;
import org.sqlite.SQLiteException;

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
    public GetCurrencyDTO add(String code, String name, String sign)
     {
         try {
             if(!isValidParametrs(code, name, sign))
             {
                 throw new NotValidParametrsException("Не валидные данные. ", 400);
             }
             Currency currency = new Currency(null, code, name, sign);
             cd.add(currency);
             return new GetCurrencyDTO(currency.getId(), currency.getCode(), currency.getFullName(),currency.getSign());
         }
         catch (SQLException ex)
         {
             if(SQLiteException.class.isInstance(ex))
             {
                 SQLiteException sqLiteEx = (SQLiteException) ex;
                 if(sqLiteEx.getResultCode() == SQLiteErrorCode.SQLITE_CONSTRAINT_UNIQUE|| sqLiteEx.getResultCode() == SQLiteErrorCode.SQLITE_CONSTRAINT_PRIMARYKEY)
                 {
                     throw new DatabaseAddException("Такая валюта уже есть.", 409);
                 }
             }
             throw new DatabaseAddException("Не удалось добавить валюту. ", 500);
         }

    }
    public GetCurrencyDTO getCurrencyForCode(String path)
    throws DatabaseFindException {
        String code = parseCode(path);
        var currency = cd.getCurrencyForCode(code);
        GetCurrencyDTO dto = new GetCurrencyDTO(
                currency.getId(),
                currency.getCode(),
                currency.getFullName(),
                currency.getSign());
        return dto;
    }
    public boolean isValidParametrs(String code, String name, String sign)
    {
        if(!isValidCode(code) || sign == null || name == null || name.isBlank() || sign.isBlank())
        {
            return false;
        }
        return true;
    }
    public String parseCode(String path)
    {
        try {
            String code = path.split("/")[1];
            if(code.length() != 3 ||  code == null || code.isBlank() || !code.equals(code.toUpperCase()) || digitsInCode(code))
            {
                throw new NotValidParametrsException("Не валидные данные. ", 400);
            }
            return code;
        }
        catch (ArrayIndexOutOfBoundsException ex)
        {
            throw new NotValidParametrsException("Не валидные данные. ", 400);
        }

    }
    public boolean digitsInCode( String code)
    {
        char[] codeSymbols = code.toCharArray();
        for(var symbol : codeSymbols)
        {
            if(Character.isDigit(symbol))
            {
                return true;
            }
        }
        return false;
    }
    public boolean isValidCode(String code)
    {
        return code.length() == 3 &&  code != null && !code.isBlank() && code.equals(code.toUpperCase()) && !digitsInCode(code);
    }
}
