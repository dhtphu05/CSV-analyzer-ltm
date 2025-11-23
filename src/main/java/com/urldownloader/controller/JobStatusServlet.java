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

@WebServlet(name = "JobStatusServlet", urlPatterns = {"/job-status"})
public class JobStatusServlet extends HttpServlet {

    private final AnalysisJobBO jobBO = new AnalysisJobBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");

        if (session == null) {
            writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "unauthorized");
            return;
        }

        User user = (User) session.getAttribute("user");
        if (user == null) {
            writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "unauthorized");
            return;
        }

        String idParam = request.getParameter("id");
        if (idParam == null) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "missing id");
            return;
        }

        int jobId;
        try {
            jobId = Integer.parseInt(idParam);
        } catch (NumberFormatException e) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "invalid id");
            return;
        }

        AnalysisJob job = jobBO.getJobDetail(jobId, user.getId());
        if (job == null) {
            writeError(response, HttpServletResponse.SC_NOT_FOUND, "not found");
            return;
        }

        String status = job.getStatus() != null ? job.getStatus() : "";
        int progress = job.getProgress();
        String json = "{\"status\":\"" + escapeJson(status) + "\",\"progress\":" + progress + "}";
        response.getWriter().write(json);
    }

    private void writeError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.getWriter().write("{\"error\":\"" + escapeJson(message) + "\"}");
    }

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
