package com.kirieshka.dao;

import com.kirieshka.exception.DataBaseEditException;
import com.kirieshka.exception.DatabaseAddException;
import com.kirieshka.exception.DatabaseFindException;
import com.kirieshka.exception.NotExistCoupleCurrency;
import com.kirieshka.model.Currency;
import com.kirieshka.model.ExchangeRate;
import org.sqlite.SQLiteErrorCode;
import org.sqlite.SQLiteException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ExchangeRateDao {
    private Connection connection;
    public ExchangeRateDao(Connection connection)
    {
        this.connection = connection;
    }
    public Optional add(int baseCurrencyId, int targetCurrencyId, double rate)
    throws NotExistCoupleCurrency, SQLException{
            String sqlExchangeRates = "INSERT INTO ExchangeRates(BaseCurrencyId, TargetCurrencyId, Rate)" +
                "VALUES (?,?,?)";
            try(PreparedStatement pst = connection.prepareStatement(sqlExchangeRates)) {
                pst.setObject(1, baseCurrencyId);
                pst.setObject(2, targetCurrencyId);
                pst.setObject(3, rate);
                pst.executeUpdate();
                return findForCurrenciesId(baseCurrencyId,targetCurrencyId);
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
                exchangeRates.add(new ExchangeRate(rs.getInt("Id"), rs.getInt("BaseCurrencyId"), rs.getInt("TargetCurrencyId"), rs.getDouble("Rate")));
            }
            return exchangeRates;

        }
        catch (SQLException ex)
        {
            throw new DatabaseFindException("Не удалось найти все курсы: ", 500);
        }
    }
    public Optional findForCurrenciesId(int baseCurrencyId, int targetCurrencyId)
    {

        String sql = "SELECT Id,BaseCurrencyId,TargetCurrencyId,Rate FROM ExchangeRates WHERE BaseCurrencyId = ? AND TargetCurrencyId = ?";
        try(PreparedStatement ps = connection.prepareStatement(sql)){
            ps.setObject(1, baseCurrencyId);
            ps.setObject(2,targetCurrencyId);
            ResultSet rs = ps.executeQuery();
            if(rs.next())
            {
                return Optional.of(new ExchangeRate(rs.getInt("Id"), rs.getInt("BaseCurrencyId"), rs.getInt("TargetCurrencyId"), rs.getDouble("Rate")));
            }
            else {
                return Optional.empty();
            }
        }
        catch (SQLException ex)
        {
            throw new NotExistCoupleCurrency("Не удалось найти ExchangeRate по CurrencyId: ", 400);
        }
    }
    public ExchangeRate editExchangeRate(ExchangeRate exchangeRate, double nextRate)
    throws SQLException{
        String sql = "UPDATE ExchangeRates " +
                "SET Rate = ? " +
                "WHERE Id = ?;";
        try(PreparedStatement ps = connection.prepareStatement(sql))
        {
            ps.setDouble(1, nextRate);
            ps.setInt(2, exchangeRate.getId());
            ps.executeUpdate();
            ExchangeRate currentExchangeRate = new ExchangeRate(exchangeRate.getId(), exchangeRate.getBaseCurrencyId(), exchangeRate.getTargetCurrencyId(), nextRate);
            return currentExchangeRate;
        }
    }


}
