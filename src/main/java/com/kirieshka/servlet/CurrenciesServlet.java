package com.kirieshka.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kirieshka.dto.PostCurrencyDTO;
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
        PostCurrencyDTO dto = new PostCurrencyDTO(code, fullName, sign);
        service.add(dto);
    }
}
