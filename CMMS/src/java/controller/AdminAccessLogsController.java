package controller;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.AccessLogsService;
import service.AccessLogsService.AccessLogPageData;

@WebServlet(name = "AdminAccessLogsController", urlPatterns = {"/admin-access-logs"})
public class AdminAccessLogsController extends HttpServlet {

    private static final int PAGE_SIZE = 10;

    private final AccessLogsService accessLogsService = new AccessLogsService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        AccessLogPageData data = accessLogsService.getAccessLogPageData(
                request.getParameter("keyword"),
                request.getParameter("action"),
                request.getParameter("timeRange"),
                request.getParameter("fromDate"),
                request.getParameter("toDate"),
                request.getParameter("quickFilter"),
                request.getParameter("page"),
                PAGE_SIZE
        );

        request.setAttribute("accessLogs", data.getAccessLogs());

        request.setAttribute("keyword", data.getKeyword());
        request.setAttribute("selectedAction", data.getSelectedAction());
        request.setAttribute("timeRange", data.getTimeRange());
        request.setAttribute("quickFilter", data.getQuickFilter());
        request.setAttribute("fromDate", data.getFromDate());
        request.setAttribute("toDate", data.getToDate());

        request.setAttribute("currentPage", data.getCurrentPage());
        request.setAttribute("totalPage", data.getTotalPage());
        request.setAttribute("totalRecords", data.getTotalRecords());

        request.setAttribute("totalLogin", data.getTotalLogin());
        request.setAttribute("uniqueLoginUsers", data.getUniqueLoginUsers());
        request.setAttribute("totalLogout", data.getTotalLogout());
        request.setAttribute("totalLoginBlocked", data.getTotalLoginBlocked());

        if (data.getDateError() != null) {
            request.setAttribute("dateError", data.getDateError());
        }

        request.getRequestDispatcher("/view/admin-access-logs.jsp").forward(request, response);
    }
}