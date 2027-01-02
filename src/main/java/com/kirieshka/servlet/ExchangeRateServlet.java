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
        catch (NotExistCurrencyException ex)
        {
            response.setStatus(404);
            mapper.writeValue(response.getWriter(),new ErrorJsonResponse(ex.getMessage()));

        }
        catch (NotExistCoupleCurrency ex)
         {
             response.setStatus(404);
             mapper.writeValue(response.getWriter(),new ErrorJsonResponse(ex.getMessage()));
         }
        catch (SameCurrencyException ex)
        {
            response.setStatus(400);
            mapper.writeValue(response.getWriter(),new ErrorJsonResponse(ex.getMessage()));
        }
        catch (CodeIsEmptyException ex)
        {
            response.setStatus(400);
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
        if (body.isBlank())
        {
            response.setStatus(400);
            mapper.writeValue(response.getWriter(), new ErrorJsonResponse("Параметр rate отсутствует. "));
        }
        String[] partsBody = body.split("=");
        if(partsBody.length != 2 || partsBody[1].equals("") || partsBody[1].isBlank())
        {
            response.setStatus(400);
            mapper.writeValue(response.getWriter(), new ErrorJsonResponse("Параметр rate пустой. "));
        }
        if(!partsBody[0].equals("rate"))
        {
          response.setStatus(400);
          mapper.writeValue(response.getWriter(), new ErrorJsonResponse("Не валидная форма. "));
          return;
        }
        try {
            double nextRate = Double.parseDouble(partsBody[1]);
            if(nextRate <= 0)
            {
                response.setStatus(400);
                mapper.writeValue(response.getWriter(), new ErrorJsonResponse("Курс не может быть отрицательным. "));
                return;
            }
            String path = request.getPathInfo();
            GetExchangeRatesDTO exchangeRatesDTO;
            try {
                exchangeRatesDTO = service.findExchangeRatesForCodes(path);
                mapper.writeValue(response.getWriter(), service.editExchangeRate(exchangeRatesDTO, nextRate));
            }
            catch (DatabaseFindException ex)
            {
                response.setStatus(400);
                mapper.writeValue(response.getWriter(), new ErrorJsonResponse(ex.getMessage()));
            }
            catch (NotExistCurrencyException ex)
            {
                response.setStatus(400);
                mapper.writeValue(response.getWriter(), new ErrorJsonResponse(ex.getMessage()));
            }
            catch (NotExistCoupleCurrency ex)
            {
                response.setStatus(400);
                mapper.writeValue(response.getWriter(), new ErrorJsonResponse(ex.getMessage()));
            }
            catch (SameCurrencyException ex)
            {
                response.setStatus(400);
                mapper.writeValue(response.getWriter(), new ErrorJsonResponse(ex.getMessage()));
            }
        }
        catch (NumberFormatException ex)
        {
            response.setStatus(400);
            mapper.writeValue(response.getWriter(), new ErrorJsonResponse("rate не являетяс чилом. "));
        }


    }
}
