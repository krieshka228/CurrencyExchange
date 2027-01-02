package com.kirieshka.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kirieshka.dto.ErrorJsonResponse;
import com.kirieshka.dto.GetExchangeDTO;
import com.kirieshka.exception.BaseException;
import com.kirieshka.exception.DatabaseFindException;
import com.kirieshka.exception.NotExistCoupleCurrency;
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
        String amount = request.getParameter("amount");
        try {
            GetExchangeDTO dto = service.goExchange(baseCurrencyCode,targetCurrencyCode,amount);
            mapper.writeValue(response.getWriter(), dto);
        }
        catch (BaseException ex)
        {
            response.setStatus(ex.getErrorCode());
            mapper.writeValue(response.getWriter(), new ErrorJsonResponse(ex.getMessage()));
        }
    }
}
