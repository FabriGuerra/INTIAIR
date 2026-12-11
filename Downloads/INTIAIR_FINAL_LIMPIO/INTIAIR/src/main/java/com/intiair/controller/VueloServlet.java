package com.intiair.controller;

import java.io.IOException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/vuelos")
public class VueloServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String q = req.getQueryString();
        resp.sendRedirect(req.getContextPath() + "/vuelos.xhtml" + (q == null ? "" : "?" + q));
    }
}
