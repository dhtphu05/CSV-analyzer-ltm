<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.urldownloader.model.bean.AnalysisJob" %>
<%
    List<AnalysisJob> jobs = (List<AnalysisJob>) request.getAttribute("jobs");
    String contextPath = request.getContextPath();
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>My Jobs</title>
    <style>
        body {
            margin: 0;
            font-family: "Inter", "Segoe UI", sans-serif;
            background: #0b1120;
            color: #e0e7ff;
            min-height: 100vh;
        }

        .header {
            padding: 24px 40px;
            background: rgba(15, 23, 42, 0.9);
            display: flex;
            align-items: center;
            justify-content: space-between;
        }

        .header h1 {
            margin: 0;
        }

        .btn {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            background: linear-gradient(120deg, #14b8a6, #06b6d4);
            border-radius: 10px;
            padding: 10px 16px;
            color: #042f2e;
            text-decoration: none;
            font-weight: 600;
        }

        .container {
            padding: 24px 40px 60px;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            background: rgba(15, 23, 42, 0.6);
            border-radius: 14px;
            overflow: hidden;
            box-shadow: 0 20px 40px rgba(0, 0, 0, 0.35);
        }

        th, td {
            padding: 14px 16px;
            text-align: left;
        }

        th {
            background: rgba(255, 255, 255, 0.05);
            font-size: 13px;
            letter-spacing: 0.08em;
            text-transform: uppercase;
        }

        tbody tr:nth-child(odd) {
            background: rgba(148, 163, 184, 0.05);
        }

        tbody tr:hover {
            background: rgba(79, 70, 229, 0.18);
        }

        .actions {
            display: flex;
            gap: 12px;
            margin-top: 30px;
        }

        .link {
            color: #38bdf8;
            text-decoration: none;
            font-weight: 600;
        }

        .status-pill {
            padding: 4px 10px;
            border-radius: 999px;
            font-size: 13px;
        }

        .status-pill[data-status="PENDING"] {
            background: rgba(249, 115, 22, 0.2);
            color: #fb923c;
        }

        .status-pill[data-status="PROCESSING"] {
            background: rgba(59, 130, 246, 0.2);
            color: #60a5fa;
        }

        .status-pill[data-status="DONE"] {
            background: rgba(16, 185, 129, 0.2);
            color: #34d399;
        }

        .status-pill[data-status="FAILED"] {
            background: rgba(248, 113, 113, 0.2);
            color: #f87171;
        }

        .view-link {
            color: #facc15;
            text-decoration: none;
            font-weight: 600;
        }
    </style>
</head>
<body>
<header class="header">
    <h1>Danh sách job</h1>
    <div>
        <a class="btn" href="<%= contextPath %>/analysis/create">＋ Tạo job</a>
    </div>
</header>
<div class="container">
    <table>
        <thead>
        <tr>
            <th>ID</th>
            <th>URL</th>
            <th>Status</th>
            <th>Progress</th>
            <th>Created</th>
            <th>Chi tiết</th>
        </tr>
        </thead>
        <tbody>
        <% if (jobs != null) {
               for (AnalysisJob job : jobs) { %>
        <tr>
            <td>#<%= job.getId() %></td>
            <td style="max-width: 320px; word-break: break-all;"><%= job.getUrl() %></td>
            <td><span class="status-pill" data-status="<%= job.getStatus() %>"><%= job.getStatus() %></span></td>
            <td><%= job.getProgress() %>%</td>
            <td><%= job.getCreatedAt() %></td>
            <td><a class="view-link" href="<%= contextPath %>/job-detail?id=<%= job.getId() %>">Xem</a></td>
        </tr>
        <%   }
           } %>
        </tbody>
    </table>
    <div class="actions">
        <a class="link" href="<%= contextPath %>/home">⬅ Về trang chủ</a>
    </div>
</div>
</body>
</html>
