package com.urldownloader.controller;

import com.urldownloader.model.bean.AnalysisJob;
import com.urldownloader.model.bean.User;
import com.urldownloader.model.bo.AnalysisJobBO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(name = "JobSummaryServlet", urlPatterns = {"/job-summary"})
public class JobSummaryServlet extends HttpServlet {

    private final AnalysisJobBO jobBO = new AnalysisJobBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireLogin(request, response);
        if (user == null) {
            return;
        }
        String idParam = request.getParameter("id");
        int id;
        try {
            id = Integer.parseInt(idParam);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        AnalysisJob job = jobBO.getJobDetail(id, user.getId());
        if (job == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        request.setAttribute("job", job);
        request.getRequestDispatcher("/views/job_summary.jsp").forward(request, response);
    }

    private User requireLogin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        User user = session != null ? (User) session.getAttribute("user") : null;
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
        }
        return user;
    }
}
