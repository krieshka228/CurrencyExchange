package com.kirieshka.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kirieshka.dto.ErrorJsonResponse;
import com.kirieshka.dto.PostExchangeRatesDTO;
import com.kirieshka.exception.CodeIsEmptyException;
import com.kirieshka.exception.DatabaseAddException;
import com.kirieshka.exception.DatabaseFindException;
import com.kirieshka.exception.NotExistCurrencyException;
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
        String rateStr = request.getParameter("rate");
        if (targetCurrencyCode.length() != 3 || baseCurrencyCode.length() != 3 || baseCurrencyCode == null || targetCurrencyCode == null || rateStr == null || baseCurrencyCode.equals(targetCurrencyCode) || baseCurrencyCode.isBlank() || targetCurrencyCode.isBlank() || !baseCurrencyCode.equals(baseCurrencyCode.toUpperCase()) || !targetCurrencyCode.equals(targetCurrencyCode.toUpperCase())) {
            response.setStatus(400);
            mapper.writeValue(response.getWriter(), new ErrorJsonResponse("Не валидная форма. "));
        }
        try {
            double rate = Double.parseDouble(rateStr);
            if (rate <= 0) {
                response.setStatus(400);
                mapper.writeValue(response.getWriter(), new ErrorJsonResponse("Не валидная форма. "));
            }
            try {
                response.setStatus(201);
                mapper.writeValue(response.getWriter(), exchangeRatesService.add(new PostExchangeRatesDTO(baseCurrencyCode, targetCurrencyCode, rate)));
            }
            catch (DatabaseAddException ex) {
                if (ex.getErrorCode() == 1555 || ex.getErrorCode() == 2067) {
                    response.setStatus(409);
                    mapper.writeValue(response.getWriter(), new ErrorJsonResponse(ex.getMessage()));
                }
                else
                {
                    response.setStatus(500);
                    mapper.writeValue(response.getWriter(), new ErrorJsonResponse(ex.getMessage()));
                }
            }
            catch (DatabaseFindException ex) {
                response.setStatus(404);
                mapper.writeValue(response.getWriter(), new ErrorJsonResponse(ex.getMessage()));
            }
            catch (CodeIsEmptyException ex) {
                response.setStatus(200);
                mapper.writeValue(response.getWriter(), new ErrorJsonResponse(ex.getMessage()));
            }
        }
        catch (NumberFormatException ex)
        {
            response.setStatus(400);
            mapper.writeValue(response.getWriter(), new ErrorJsonResponse("rate не является чилом. "));
        }
    }
}
