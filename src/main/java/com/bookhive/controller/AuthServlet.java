package com.bookhive.controller;

import com.bookhive.dao.UserDAO;
import com.bookhive.model.User;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/api/auth/*")
public class AuthServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();
    private Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        if (pathInfo == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            BufferedReader reader = request.getReader();
            JsonObject jsonObject = gson.fromJson(reader, JsonObject.class);

            if ("/register".equals(pathInfo)) {
                User user = new User();
                user.setUsername(jsonObject.get("username").getAsString());
                user.setPassword(jsonObject.get("password").getAsString());
                user.setEmail(jsonObject.get("email").getAsString());
                user.setPhone(jsonObject.has("phone") ? jsonObject.get("phone").getAsString() : null);

                boolean success = userDAO.registerUser(user);
                JsonObject resJson = new JsonObject();
                if (success) {
                    resJson.addProperty("status", "success");
                    resJson.addProperty("message", "Registration successful");
                } else {
                    resJson.addProperty("status", "error");
                    resJson.addProperty("message", "Registration failed. Username or email might exist.");
                }
                out.print(resJson.toString());

            } else if ("/login".equals(pathInfo)) {
                String username = jsonObject.get("username").getAsString();
                String password = jsonObject.get("password").getAsString();

                User user = userDAO.authenticateUser(username, password);
                JsonObject resJson = new JsonObject();
                if (user != null) {
                    HttpSession session = request.getSession();
                    session.setAttribute("user", user);

                    resJson.addProperty("status", "success");
                    resJson.addProperty("message", "Login successful");
                    resJson.add("user", gson.toJsonTree(user));
                } else {
                    resJson.addProperty("status", "error");
                    resJson.addProperty("message", "Invalid username or password");
                }
                out.print(resJson.toString());
            } else if ("/logout".equals(pathInfo)) {
                HttpSession session = request.getSession(false);
                if (session != null) {
                    session.invalidate();
                }
                JsonObject resJson = new JsonObject();
                resJson.addProperty("status", "success");
                resJson.addProperty("message", "Logged out successfully");
                out.print(resJson.toString());
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            JsonObject resJson = new JsonObject();
            resJson.addProperty("status", "error");
            resJson.addProperty("message", "An error occurred");
            out.print(resJson.toString());
        }
        out.flush();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        
        if ("/me".equals(pathInfo)) {
            HttpSession session = request.getSession(false);
            JsonObject resJson = new JsonObject();
            if (session != null && session.getAttribute("user") != null) {
                User user = (User) session.getAttribute("user");
                resJson.addProperty("status", "success");
                resJson.add("user", gson.toJsonTree(user));
            } else {
                resJson.addProperty("status", "error");
                resJson.addProperty("message", "Not logged in");
            }
            out.print(resJson.toString());
        }
        out.flush();
    }
}
