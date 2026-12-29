package com.kirieshka.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kirieshka.dto.PostExchangeRatesDTO;
import com.kirieshka.service.ExchangeRatesService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/exchangeRates")
public class ExchangeRatesServlet extends HttpServlet {
    private ExchangeRatesService service = new ExchangeRatesService();
    private ObjectMapper mapper = new ObjectMapper();
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    throws IOException {
        response.setContentType("application/json; charset=UTF-8");
        mapper.writeValue(response.getWriter(), service.findAll());
    }
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
    throws IOException {
        request.setCharacterEncoding("UTF-8");
        int baseCurrencyId = Integer.parseInt(request.getParameter("baseCurrencyId"));
        int targetCurrencyId = Integer.parseInt(request.getParameter("targetCurrencyId"));
        double rate = Double.parseDouble(request.getParameter("rate"));

        service.add(new PostExchangeRatesDTO(baseCurrencyId, targetCurrencyId, rate));
    }
}
