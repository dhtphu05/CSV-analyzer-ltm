<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.urldownloader.model.bean.AnalysisJob" %>
<%
    List<AnalysisJob> jobs = (List<AnalysisJob>) request.getAttribute("jobs");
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
            background: #060c1d;
            color: #e0e7ff;
            min-height: 100vh;
        }

        .header {
            padding: 24px 40px;
            background: #070f24;
            display: flex;
            align-items: center;
            justify-content: space-between;
        }

        .header h1 {
            margin: 0;
            font-size: 28px;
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
            padding: 32px 40px 60px;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            background: rgba(15, 23, 42, 0.9);
            border-radius: 16px;
            overflow: hidden;
            box-shadow: 0 15px 35px rgba(0, 0, 0, 0.35);
        }

        th, td {
            padding: 14px 16px;
            text-align: left;
            font-size: 14px;
        }

        th {
            background: rgba(148, 163, 184, 0.1);
            font-size: 12px;
            letter-spacing: 0.08em;
            text-transform: uppercase;
            color: #c7d2fe;
        }

        tbody tr:nth-child(even) {
            background: rgba(59, 50, 128, 0.35);
        }

        tbody tr:hover {
            background: rgba(59, 130, 246, 0.18);
        }

        .status-text {
            font-weight: 600;
        }

        .status-PENDING {
            color: #94a3b8;
        }

        .status-DOWNLOADING {
            color: #fbbf24;
        }

        .status-PROCESSING {
            color: #60a5fa;
        }

        .status-DONE {
            color: #34d399;
        }

        .status-FAILED {
            color: #f87171;
        }

        .progress-cell {
            display: flex;
            align-items: center;
            gap: 10px;
        }

        .progress-wrapper {
            width: 220px;
            height: 12px;
            border-radius: 6px;
            background: rgba(148, 163, 184, 0.35);
            overflow: hidden;
            display: inline-block;
        }

        .progress-bar {
            height: 100%;
            background: linear-gradient(90deg, #22d3ee, #3b82f6);
            transition: width .4s ease;
            width: 0;
        }

        .progress-text {
            font-size: 13px;
            color: #f8fafc;
            margin-left: 4px;
            min-width: 36px;
        }

        .actions a {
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
        <a class="btn" href="${pageContext.request.contextPath}/analysis/create">＋ Tạo job</a>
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
        <%
            if (jobs != null) {
                for (AnalysisJob job : jobs) {
        %>
        <tr data-job-id="<%= job.getId() %>">
            <td>#<%= job.getId() %></td>
            <td style="max-width: 320px; word-break: break-all;"><%= job.getUrl() %></td>
            <td class="status-text status-<%= job.getStatus() %>"><%= job.getStatus() %></td>
            <td class="progress-cell">
                <div class="progress-wrapper">
                    <div class="progress-bar" style="width:<%= job.getProgress() %>%"></div>
                </div>
                <span class="progress-text"><%= job.getProgress() %>%</span>
            </td>
            <td><%= job.getCreatedAt() %></td>
            <td class="actions">
                <a href="<%= request.getContextPath() %>/job-detail?id=<%= job.getId() %>">Chi tiết</a>
            </td>
        </tr>
        <%
                }
            }
        %>
        </tbody>
    </table>
</div>
<script>
    function refreshJobs() {
        fetch('<%= request.getContextPath() %>/my-jobs-status', {
            headers: {
                'Accept': 'application/json'
            },
            credentials: 'same-origin'
        })
            .then(r => r.json())
            .then(list => {
                list.forEach(job => {
                    const row = document.querySelector('tr[data-job-id="' + job.id + '"]');
                    if (!row) return;
                    const statusCell = row.querySelector('.status-text');
                    if (statusCell) {
                        statusCell.textContent = job.status;
                        statusCell.className = 'status-text status-' + job.status;
                    }
                    const bar = row.querySelector('.progress-bar');
                    const text = row.querySelector('.progress-text');
                    if (bar) {
                        bar.style.width = Math.min(job.progress, 100) + '%';
                    }
                    if (text) {
                        text.textContent = job.progress + '%';
                    }
                });

                const stillRunning = list.some(j =>
                    j.status === 'PENDING' ||
                    j.status === 'DOWNLOADING' ||
                    j.status === 'PROCESSING'
                );

                if (stillRunning) setTimeout(refreshJobs, 1500);
            })
            .catch(e => setTimeout(refreshJobs, 3000));
    }

    window.addEventListener('load', () => {
        setTimeout(refreshJobs, 1200);
    });
</script>
</body>
</html>
