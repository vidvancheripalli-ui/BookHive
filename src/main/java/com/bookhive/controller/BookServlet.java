package com.bookhive.controller;

import com.bookhive.dao.BookDAO;
import com.bookhive.model.Book;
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
import java.util.List;

@WebServlet("/api/books/*")
public class BookServlet extends HttpServlet {

    private BookDAO bookDAO = new BookDAO();
    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        
        String pathInfo = request.getPathInfo();
        
        try {
            List<Book> books;
            if (pathInfo != null && pathInfo.equals("/search")) {
                String keyword = request.getParameter("q");
                if (keyword != null && !keyword.trim().isEmpty()) {
                    books = bookDAO.searchBooks(keyword);
                } else {
                    books = bookDAO.getAllBooks();
                }
            } else {
                books = bookDAO.getAllBooks();
            }
            
            JsonObject resJson = new JsonObject();
            resJson.addProperty("status", "success");
            resJson.add("data", gson.toJsonTree(books));
            out.print(resJson.toString());
            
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
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        String pathInfo = request.getPathInfo();

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            JsonObject resJson = new JsonObject();
            resJson.addProperty("status", "error");
            resJson.addProperty("message", "Unauthorized. Please log in.");
            out.print(resJson.toString());
            out.flush();
            return;
        }

        User user = (User) session.getAttribute("user");

        if (pathInfo == null || pathInfo.equals("/")) {
            try {
                BufferedReader reader = request.getReader();
                JsonObject jsonObject = gson.fromJson(reader, JsonObject.class);

                Book book = new Book();
                book.setTitle(jsonObject.get("title").getAsString());
                book.setAuthor(jsonObject.get("author").getAsString());
                book.setDescription(jsonObject.has("description") ? jsonObject.get("description").getAsString() : "");
                book.setConditionDesc(jsonObject.get("conditionDesc").getAsString());
                book.setPrice(jsonObject.get("price").getAsDouble());
                book.setSellerId(user.getId());

                boolean success = bookDAO.addBook(book);
                JsonObject resJson = new JsonObject();
                if (success) {
                    resJson.addProperty("status", "success");
                    resJson.addProperty("message", "Book added successfully");
                } else {
                    resJson.addProperty("status", "error");
                    resJson.addProperty("message", "Failed to add book");
                }
                out.print(resJson.toString());

            } catch (Exception e) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                JsonObject resJson = new JsonObject();
                resJson.addProperty("status", "error");
                resJson.addProperty("message", "An error occurred");
                out.print(resJson.toString());
            }
        }
        out.flush();
    }
}
