package com.kirieshka.servlet;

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
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException
    {
        response.setContentType("text/html; charset=UTF-8");
        PrintWriter out = response.getWriter();
        var currency = service.getAll();
        for(int i = 0; i < currency.size(); i ++)
        {
            out.println("Валюта: " + currency.get(i).getFullName());
        }

    }
}
