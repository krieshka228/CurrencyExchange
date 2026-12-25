package com.kirieshka.servlet;

import com.kirieshka.service.CurrencyService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;


@WebServlet("/currency/euro")
public class EuroServlet extends HttpServlet {
    private CurrencyService service = new CurrencyService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException
    {
        PrintWriter out = response.getWriter();
        response.setContentType("text/html; charset=Utf-8");
        out.println(service.getCurrencyForCode("USD").getFullName());
    }
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
    {

    }
}
