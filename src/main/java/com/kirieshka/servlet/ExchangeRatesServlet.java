package com.kirieshka.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kirieshka.dto.PostExchangeRatesDTO;
import com.kirieshka.exception.DatabaseAddException;
import com.kirieshka.exception.NotExistCurrencyException;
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
        String baseCurrencyId = request.getParameter("baseCurrencyId");
        String targetCurrencyId = request.getParameter("targetCurrencyId");
        String rate = request.getParameter("rate");
        if(baseCurrencyId == null || targetCurrencyId == null || rate == null || baseCurrencyId.equals(targetCurrencyId))
        {
            response.sendError(400);
        }
        try {
             service.add(new PostExchangeRatesDTO(Integer.parseInt(baseCurrencyId), Integer.parseInt(targetCurrencyId), Double.parseDouble(rate)));
        }
        catch (DatabaseAddException ex)
        {
            if(ex.getErrorCode() == 19)
            {
                response.sendError(409);
            }
            else
            {
                response.sendError(500);
            }
        }
        catch (NotExistCurrencyException ex)
        {
            response.sendError(404);
        }
        response.sendError(201);
    }
}
