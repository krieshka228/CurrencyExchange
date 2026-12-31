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
        request.setCharacterEncoding("UTF-8");
        String code = request.getParameter("code");
        String fullName = request.getParameter("fullName");
        String sign = request.getParameter("sign");
        if(code == null || fullName == null || sign == null)
        {
            response.setStatus(404);
            mapper.writeValue(response.getWriter(), new ErrorJsonResponse("Не валидная форма. "));
            return;
        }
        PostCurrencyDTO dto = new PostCurrencyDTO(code, fullName, sign);
        try {
            service.add(dto);
        }
        catch (DatabaseAddException ex)
        {
            if(ex.getErrorCode() == 19)
            {
                response.sendError(409);
                mapper.writeValue(response.getWriter(), new ErrorJsonResponse(ex.getMessage()));
            }
            else
            {
                response.sendError(500);
                mapper.writeValue(response.getWriter(), new ErrorJsonResponse(ex.getMessage()));
            }
        }

    }
}
