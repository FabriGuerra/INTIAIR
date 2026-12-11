package com.intiair.controller;

import com.intiair.dao.UsuarioDAO;
import com.intiair.dto.UsuarioDTO;
import com.intiair.util.Web;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/foto")
public class FotoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioDTO u = Web.usuario(req);
        int id = Web.entero(req, "id", 0);
        if (u == null || (id != u.getId() && !u.isAdmin())) { resp.sendError(HttpServletResponse.SC_FORBIDDEN); return; }
        byte[] foto = new UsuarioDAO().obtenerFoto(id);
        if (foto == null || foto.length == 0) { resp.sendError(HttpServletResponse.SC_NOT_FOUND); return; }
        resp.setContentType("image/jpeg");
        resp.setContentLength(foto.length);
        resp.setHeader("Cache-Control", "private, max-age=2592000");     
        resp.getOutputStream().write(foto);
    }
}
