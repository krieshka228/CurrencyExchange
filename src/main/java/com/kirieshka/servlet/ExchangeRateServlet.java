package com.kirieshka.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kirieshka.dto.ErrorJsonResponse;
import com.kirieshka.dto.GetExchangeRatesDTO;
import com.kirieshka.exception.*;
import com.kirieshka.service.ExchangeRatesService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@WebServlet("/exchangeRate/*")
public class ExchangeRateServlet  extends HttpServlet {
    private ExchangeRatesService service = new ExchangeRatesService();
    private ObjectMapper mapper = new ObjectMapper();
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    throws IOException {
        response.setContentType("application/json; charset=UTF-8");
        String path = request.getPathInfo();
        try {
            mapper.writeValue(response.getWriter(),service.findExchangeRatesForCodes(path));
        }
        catch (BaseException ex)
        {
            response.setStatus(ex.getErrorCode());
            mapper.writeValue(response.getWriter(), new ErrorJsonResponse(ex.getMessage()));
        }

    }
    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
    {
        String method = request.getMethod();
        if(method.equalsIgnoreCase("PATCH"))
        {
            try
            {
                doPatch(request,response);
            }
            catch (IOException ex)
            {
                throw new RuntimeException("Не удалось изменить данные: ", ex);
            }
        }
        else if (method.equalsIgnoreCase("GET")){
            try
            {
                doGet(request,response);
            }
            catch (IOException ex)
            {
                throw new RuntimeException("Не удалось изменить данные: ", ex);
            }
        }
    }

    protected void doPatch(HttpServletRequest request, HttpServletResponse response)
    throws IOException{
        response.setContentType("application/json; charset=UTF-8");
        String body = new String(request.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        try {
            String path = request.getPathInfo();
            GetExchangeRatesDTO exchangeRatesDTO = service.findExchangeRatesForCodes(path);
            mapper.writeValue(response.getWriter(), service.editExchangeRate(exchangeRatesDTO, body));
        }
        catch (BaseException ex)
        {
            response.setStatus(ex.getErrorCode());
            mapper.writeValue(response.getWriter(), new ErrorJsonResponse(ex.getMessage()));
        }


    }
}
