package com.urldownloader.controller;

import com.urldownloader.worker.WorkerRegistry;
import com.urldownloader.worker.WorkerStatus;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Collection;

@WebServlet(name = "SystemWorkersStatusServlet", urlPatterns = {"/system-workers-status"})
public class SystemWorkersStatusServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        Collection<WorkerStatus> workers = WorkerRegistry.getAll();
        PrintWriter out = resp.getWriter();
        StringBuilder json = new StringBuilder();
        json.append("[");
        boolean first = true;
        for (WorkerStatus status : workers) {
            if (!first) {
                json.append(",");
            }
            first = false;
            json.append("{\"worker\":\"").append(escape(status.getWorkerName())).append("\"");
            json.append(",\"state\":\"").append(escape(status.getState())).append("\"");
            json.append(",\"job\":");
            if (status.getCurrentJobId() == null) {
                json.append("null");
            } else {
                json.append(status.getCurrentJobId());
            }
            json.append(",\"progress\":").append(status.getProgress());
            json.append(",\"startedAt\":").append(status.getStartedAt());
            json.append(",\"lastUpdated\":").append(status.getLastUpdatedAt());
            json.append("}");
        }
        json.append("]");
        out.write(json.toString());
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
