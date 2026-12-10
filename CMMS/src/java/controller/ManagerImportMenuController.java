package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet(name = "ManagerImportMenuController", urlPatterns = {"/manager-import-menu", "/manager-import"})
public class ManagerImportMenuController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/view/manager-import-menu.jsp")
                .forward(request, response);
    }
}
