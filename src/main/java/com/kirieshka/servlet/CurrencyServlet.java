package com.kirieshka.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kirieshka.service.CurrencyService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/currencies")
public class CurrencyServlet extends HttpServlet {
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
}
