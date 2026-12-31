package com.kirieshka.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kirieshka.dto.ErrorJsonResponse;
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
        response.setContentType("application/json");
        request.setCharacterEncoding("UTF-8");
        String baseCurrencyId = request.getParameter("baseCurrencyId");
        String targetCurrencyId = request.getParameter("targetCurrencyId");
        String rate = request.getParameter("rate");
        response.setContentType("application/json");
        if(baseCurrencyId == null || targetCurrencyId == null || rate == null || baseCurrencyId.equals(targetCurrencyId))
        {
            response.setStatus(400);
            mapper.writeValue(response.getWriter(), new ErrorJsonResponse("Не валидная форма. "));
        }
        try {
            response.setStatus(201);
            mapper.writeValue(response.getWriter(),service.add(new PostExchangeRatesDTO(Integer.parseInt(baseCurrencyId), Integer.parseInt(targetCurrencyId), Double.parseDouble(rate))));
        }
        catch (DatabaseAddException ex)
        {
            if(ex.getErrorCode() == 19)
            {
                response.setStatus(409);
                mapper.writeValue(response.getWriter(),new ErrorJsonResponse(ex.getMessage()));
            }
            else
            {

                response.setStatus(500);
                mapper.writeValue(response.getWriter(),new ErrorJsonResponse(ex.getMessage()));
            }
        }
        catch (NotExistCurrencyException ex)
        {
            response.setStatus(404);
            mapper.writeValue(response.getWriter(),new ErrorJsonResponse(ex.getMessage()));
        }
    }
}
