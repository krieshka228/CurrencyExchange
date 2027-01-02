package com.kirieshka.utils;

import com.kirieshka.exception.DatabaseCreateTablesException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseInitializer {
    private DatabaseInitializer(){}
    public static void initTablesIfNotExist(Connection connection)
    {
        String[] ddl = {"""
                CREATE TABLE IF NOT EXISTS Currencies(
                ID INTEGER PRIMARY KEY NOT NULL,
                Code VARCHAR NOT NULL UNIQUE,
                FullName VARCHAR NOT NULL,
                Sign VARCHAR NOT NULL);""",
                """
                CREATE TABLE IF NOT EXISTS ExchangeRates(
                    ID INTEGER PRIMARY KEY AUTOINCREMENT,
                    BaseCurrencyId INTEGER NOT NULL REFERENCES Currencies(ID),
                    TargetCurrencyId INTEGER NOT NULL REFERENCES Currencies(ID),
                    Rate DECIMAL(6) NOT NULL CHECK (Rate > 0),
                    UNIQUE (BaseCurrencyId, TargetCurrencyId)
                );
                """};
        try(Statement st = connection.createStatement()){
            st.execute("PRAGMA foreign_keys = ON");
            for(var sql : ddl)
            {
                st.executeUpdate(sql);
            }
        }
        catch (SQLException ex)
        {
            throw new DatabaseCreateTablesException("Не удалось инициализировать таблицы: ", ex);
        }
    }
}
