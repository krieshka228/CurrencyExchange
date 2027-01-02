package com.kirieshka.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kirieshka.dto.ErrorJsonResponse;
import com.kirieshka.dto.PostExchangeRatesDTO;
import com.kirieshka.exception.*;
import com.kirieshka.model.Currency;
import com.kirieshka.service.CurrencyService;
import com.kirieshka.service.ExchangeRatesService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/exchangeRates")
public class ExchangeRatesServlet extends HttpServlet {
    private ExchangeRatesService exchangeRatesService = new ExchangeRatesService();
    private CurrencyService currencyService = new CurrencyService();
    private ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("application/json; charset=UTF-8");
        mapper.writeValue(response.getWriter(), exchangeRatesService.findAll());

    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("application/json");
        request.setCharacterEncoding("UTF-8");
        String baseCurrencyCode = request.getParameter("baseCurrencyCode");
        String targetCurrencyCode = request.getParameter("targetCurrencyCode");
        String rate = request.getParameter("rate");
        try {
            response.setStatus(201);
            mapper.writeValue(response.getWriter(), exchangeRatesService.add(baseCurrencyCode, targetCurrencyCode, rate));
        }
        catch (BaseException ex)
        {
            response.setStatus(ex.getErrorCode());
            mapper.writeValue(response.getWriter(), new ErrorJsonResponse(ex.getMessage()));
        }
    }
}
