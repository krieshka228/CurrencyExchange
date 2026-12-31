package com.kirieshka.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kirieshka.dto.ErrorJsonResponse;
import com.kirieshka.service.ExchangeRatesService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.eclipse.tags.shaded.org.apache.xml.utils.ObjectPool;

import java.io.IOException;
import java.util.Optional;

@WebServlet("/exchange")
public class ExchangeServlet extends HttpServlet {
    private ExchangeRatesService service = new ExchangeRatesService();
    private ObjectMapper mapper = new ObjectMapper();
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    throws IOException{
        response.setContentType("application/json; charset=UTF-8");
        String baseCurrencyCode = (request.getParameter("from"));
        String targetCurrencyCode = (request.getParameter("to"));
        String amountStr = request.getParameter("amount");
        if(amountStr == null || baseCurrencyCode == null || targetCurrencyCode == null)
        {
            response.setStatus(400);
            mapper.writeValue(response.getWriter(), new ErrorJsonResponse("Не валидная форма. "));
            return;
        }
        if(baseCurrencyCode.equals(targetCurrencyCode))
        {
            response.setStatus(400);
            mapper.writeValue(response.getWriter(), new ErrorJsonResponse("Коды валют совпадают. "));
        }
        double amount = Double.parseDouble(request.getParameter("amount"));
        Optional dtoOptional = service.goExchange(baseCurrencyCode,targetCurrencyCode,amount);
        if(dtoOptional.isPresent())
        {
            mapper.writeValue(response.getWriter(), service.goExchange(baseCurrencyCode,targetCurrencyCode,amount).get());
        }
        else
        {
            response.setStatus(404);
            mapper.writeValue(response.getWriter(), "Такого курса нет. ");
            return;
        }
    }
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
    throws IOException {


    }
}
