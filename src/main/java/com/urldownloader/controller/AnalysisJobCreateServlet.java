package com.urldownloader.controller;

import com.urldownloader.model.bean.AnalysisJob;
import com.urldownloader.model.bean.User;
import com.urldownloader.model.bo.AnalysisJobBO;
import com.urldownloader.worker.JobQueue;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(name = "AnalysisJobCreateServlet", urlPatterns = {"/analysis/create"})
public class AnalysisJobCreateServlet extends HttpServlet {

    private final AnalysisJobBO jobBO = new AnalysisJobBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireLogin(request, response);
        if (user == null) {
            return;
        }
        request.getRequestDispatcher("/views/analysis_create.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireLogin(request, response);
        if (user == null) {
            return;
        }
        String url = request.getParameter("url");
            AnalysisJob job = jobBO.createJob(user.getId(), url);
            if (job != null) {
                JobQueue.push(job);
            }
        response.sendRedirect(request.getContextPath() + "/my-jobs");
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
