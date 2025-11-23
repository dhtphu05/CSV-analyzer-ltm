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
import java.util.List;

@WebServlet(name = "JobListServlet", urlPatterns = {"/my-jobs"})
public class JobListServlet extends HttpServlet {

    private final AnalysisJobBO jobBO = new AnalysisJobBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireLogin(request, response);
        if (user == null) {
            return;
        }
        List<AnalysisJob> jobs = jobBO.getJobsByUser(user.getId());
        request.setAttribute("jobs", jobs);
        request.getRequestDispatcher("/views/my_jobs.jsp").forward(request, response);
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
