package com.kirieshka.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kirieshka.dto.ErrorJsonResponse;
import com.kirieshka.dto.PostCurrencyDTO;
import com.kirieshka.exception.DatabaseAddException;
import com.kirieshka.service.CurrencyService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/currencies")
public class CurrenciesServlet extends HttpServlet {
    private final CurrencyService service = new CurrencyService();
    private ObjectMapper mapper = new ObjectMapper();
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException
    {
        response.setContentType("application/json; charset=UTF-8");
        var currencies = service.getAll();
        for(int i = 0; i < currencies.size(); i ++)
        {
            mapper.writeValue(response.getWriter(), currencies);
        }
    }
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
    throws IOException{
        String code = request.getParameter("code");
        String fullName = request.getParameter("name");
        String sign = request.getParameter("sign");
        response.setContentType("application/json");
        if(code == null || sign == null || fullName == null || fullName.equals("") || sign.equals("") || code.equals(""))
        {
            response.setStatus(400);
            mapper.writeValue(response.getWriter(), new ErrorJsonResponse("Не валидная форма. "));
            return;
        }
        if(code.length() != 3)
        {
            response.setStatus(400);
            mapper.writeValue(response.getWriter(), new ErrorJsonResponse("Параметр код превышает допустимую длину. "));
            return;
        }
        PostCurrencyDTO dto = new PostCurrencyDTO(code, fullName, sign);
        try {
            response.setStatus(201);
            mapper.writeValue(response.getWriter(), service.add(dto));
        }
        catch (DatabaseAddException ex)
        {
            if(ex.getErrorCode() == 1555 || ex.getErrorCode() == 2067)
            {
                response.setStatus(409);
                mapper.writeValue(response.getWriter(), new ErrorJsonResponse(ex.getMessage()));
            }
            else
            {
                response.setStatus(500);
                mapper.writeValue(response.getWriter(), new ErrorJsonResponse(ex.getMessage()));
            }
        }

    }
}
