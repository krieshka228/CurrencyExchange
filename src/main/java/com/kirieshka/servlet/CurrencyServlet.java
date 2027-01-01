package com.kirieshka.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kirieshka.dto.ErrorJsonResponse;
import com.kirieshka.exception.DatabaseFindException;
import com.kirieshka.service.CurrencyService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;

@WebServlet("/currency/*")
public class CurrencyServlet extends HttpServlet {
    private CurrencyService service = new CurrencyService();
    private ObjectMapper mapper = new ObjectMapper();
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    throws IOException {
        String[] path = request.getPathInfo().split("/");
        response.setContentType("application/json; charset=UTF-8");
        if(path.length != 2)
        {

            response.setStatus(400);
            mapper.writeValue(response.getWriter(), new ErrorJsonResponse("Не валидная форма. "));
            return;

        }
        String code = path[1];
        if(!code.equals(code.toUpperCase()) || digitsInCode(code) || code.length() != 3 || code.isBlank())
        {
            response.setStatus(400);
            mapper.writeValue(response.getWriter(), new ErrorJsonResponse("Код валюты не валиден. "));
            return;
        }
            try
        {
            Optional currency = service.getCurrencyForCode(code.toUpperCase());
            if(currency.isPresent())
            {

                mapper.writeValue(response.getWriter(), service.getCurrencyForCode(code).get());
            }
            else
            {
                response.setStatus(404);
                mapper.writeValue(response.getWriter(), new ErrorJsonResponse("Такой валюты нет. "));
            }
        }
        catch (DatabaseFindException ex)
        {
            response.setContentType("application/json");
            response.setStatus(404);
            mapper.writeValue(response.getWriter(), new ErrorJsonResponse(ex.getMessage()));
        }


    }
    public boolean digitsInCode( String code)
    {
        char[] codeSymbols = code.toCharArray();
        for(var symbol : codeSymbols)
        {
            if(Character.isDigit(symbol))
            {
                return true;
            }
        }
        return false;
    }
}
