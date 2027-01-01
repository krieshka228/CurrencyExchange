package com.kirieshka.dao;

import com.kirieshka.exception.DatabaseAddException;
import com.kirieshka.exception.DatabaseFindException;
import com.kirieshka.model.Currency;
import org.sqlite.SQLiteErrorCode;
import org.sqlite.SQLiteException;

import java.sql.*;
import java.util.*;

public class CurrencyDao {
    private Connection connection;
    public CurrencyDao(Connection connection)
    {
        this.connection = connection;
    }
    public List<Currency> findAll()
    {
        String sql = "SELECT Id, Code, FullName, Sign FROM Currencies";
        List<Currency> currencies = new ArrayList<>();
        try(PreparedStatement ps = connection.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()){
            while(rs.next())
            {
                Currency currency = new Currency(rs.getInt("id"), rs.getString("code"), rs.getString("fullName"), rs.getString("sign"));
                currencies.add(currency);
            }
            return currencies;
        }
        catch (SQLException ex)
        {
            throw new DatabaseFindException("Не удалось найти данные: ", ex);
        }
    }
    public Currency add(Currency currency)
    {
        String sql = "INSERT INTO Currencies (Code,FullName,Sign)" +
                "VALUES (?,?,?)";
        try(PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1,currency.getCode());
            ps.setString(2,currency.getFullName());
            ps.setString(3,currency.getSign());
            ps.executeUpdate();
            try(ResultSet keys = ps.getGeneratedKeys()) {
                if(keys.next()){
                    currency.setId(keys.getInt(1));
                }
            }
            return currency;

        }
        catch (SQLException ex)
        {
            if(ex instanceof SQLiteException)
            {
                SQLiteErrorCode errorCode = ((SQLiteException) ex).getResultCode();
                throw new DatabaseAddException("Не получилось добавить курс: ", ex, errorCode.code, ex.getSQLState());
            }
            throw new DatabaseAddException("Не получилось добавить курс: ", ex, ex.getErrorCode(), ex.getSQLState());

        }
    }
    public Currency getCurrencyForCode(String code)
    {
        String sql = "SELECT Id, Code, FullName, Sign FROM Currencies WHERE Code = ?";
        try(PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setString(1, code);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                throw new DatabaseFindException("Currency по коду не найден: " + code, null);
            }
            return new Currency(rs.getInt("id"), rs.getString("code"), rs.getString("fullName"), rs.getString("sign"));
        }
        catch (SQLException ex)
        {
            throw new DatabaseFindException("Currency по коду не найден: ", ex);
        }
    }
    public Currency getCurrencyForId(int id)
    {
        String sql = "SELECT Id, Code, FullName, Sign FROM Currencies WHERE Id = ?";
        try(PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                throw new DatabaseFindException("Currency по Id: " + id, null);
            }
            return new Currency(rs.getInt("id"), rs.getString("code"), rs.getString("fullName"), rs.getString("sign"));
        }
        catch (SQLException ex)
        {
            throw new DatabaseFindException("Currency по коду не найден: ", ex);
        }
    }
}
