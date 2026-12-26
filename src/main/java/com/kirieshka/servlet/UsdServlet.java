package com.kirieshka.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kirieshka.service.CurrencyService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


@WebServlet("/currencies/USD")
public class UsdServlet extends HttpServlet {
    private CurrencyService service = new CurrencyService();
    private ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException
    {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        mapper.writeValue(response.getWriter(), service.getCurrencyForCode("USD"));
    }
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
    {

    }
}
