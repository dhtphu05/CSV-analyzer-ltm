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
import java.nio.charset.StandardCharsets;
import java.util.List;

@WebServlet(name = "MyJobsStatusServlet", urlPatterns = {"/my-jobs-status"})
public class MyJobsStatusServlet extends HttpServlet {

    private final AnalysisJobBO jobBO = new AnalysisJobBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = session != null ? (User) session.getAttribute("user") : null;
        if (user == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("[]");
            return;
        }

        List<AnalysisJob> jobs = jobBO.getJobsByUser(user.getId());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        StringBuilder json = new StringBuilder();
        json.append("[");
        for (int i = 0; i < jobs.size(); i++) {
            AnalysisJob job = jobs.get(i);
            json.append("{\"id\":").append(job.getId())
                    .append(",\"status\":\"").append(escape(job.getStatus())).append("\"")
                    .append(",\"progress\":").append(job.getProgress())
                    .append("}");
            if (i < jobs.size() - 1) {
                json.append(",");
            }
        }
        json.append("]");
        response.getWriter().write(json.toString());
    }

    private String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
