package com.hao.servlet;
import com.hao.dao.UserDAO;
import com.hao.dao.impl.UserDAOImpl;
import com.hao.entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@WebServlet("/ajax/fetch")
public class AjaxFetchServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setCharacterEncoding("utf-8");
        resp.setContentType("text/plain");
        resp.getWriter().print("Công cha như núi Thái sơn");
        String data2 = "{\"name\": \"Chào Hào\" \"success\", \"message\": \"Chào Hào\"}";
        String data = "{\"name\":\"Trần Hửu Hào\", \"age\":20, \"gender\":true}";

        // Gửi về Client
        resp.getWriter().print(data);
    }
}