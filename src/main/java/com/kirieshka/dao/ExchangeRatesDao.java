package com.kirieshka.dao;

import com.kirieshka.exception.DatabaseAddException;
import com.kirieshka.exception.DatabaseFindException;
import com.kirieshka.model.Currency;
import com.kirieshka.model.ExchangeRate;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ExchangeRatesDao {
    private Connection connection;
    public ExchangeRatesDao(Connection connection)
    {
        this.connection = connection;
    }
    public void add(ExchangeRate exchangeRate, Currency baseCurrency, Currency targetCurrency, double rate)
    {
        String sql = "INSERT INTO ExchangeRates(BaseCurrency, TargetCurrency, Rate)" +
                "VALUES (?,?,?)";
        try(PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setObject(1, baseCurrency);
            ps.setObject(2, targetCurrency);
            ps.setObject(3, rate);
            ps.executeUpdate();
        }
        catch (SQLException ex)
        {
            throw new DatabaseAddException("Не получилось добавить курс: ", ex);
        }
    }
    public List<ExchangeRate> findAll()
    {
        String sql = "SELECT Id, BaseCurrencyId, TargetCurrencyId, Rate FROM ExchangeRates";
        List<ExchangeRate> exchangeRates = new ArrayList<>();
        try(PreparedStatement ps = connection.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
            while(rs.next())
            {
                Currency baseCurrency = getCurrencyForId(rs.getInt("BaseCurrencyId"));
                Currency targetCurrency = getCurrencyForId(rs.getInt("TargetCurrencyId"));
                exchangeRates.add(new ExchangeRate(rs.getInt("Id"), baseCurrency, targetCurrency, rs.getDouble("Rate")));
            }
            return exchangeRates;

        }
        catch (SQLException ex)
        {
            throw new DatabaseFindException("Не удалось найти все курсы: ", ex);
        }
    }
    private Currency getCurrencyForId(int id)
    {
        String sql = "SELECT Id, Code, FullName, Sign FROM Currencies WHERE Id = ?";
        try(PreparedStatement ps = connection.prepareStatement(sql))
        {
            ps.setObject(1, id);
            ResultSet rs = ps.executeQuery();
            return new Currency(rs.getInt("id"), rs.getString("code"), rs.getString("fullName"), rs.getString("sign"));
        }
        catch (SQLException ex)
        {
            throw new DatabaseFindException("Не удалось найти Currency по Id: ", ex);
        }
    }
}
