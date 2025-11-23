<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="com.urldownloader.model.bean.AnalysisJob" %>
<%
    AnalysisJob job = (AnalysisJob) request.getAttribute("job");
    String contextPath = request.getContextPath();
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Chi tiết job</title>
    <style>
        body {
            margin: 0;
            font-family: "Inter", sans-serif;
            background: #020617;
            color: #e5e7eb;
            min-height: 100vh;
        }

        .wrapper {
            padding: 40px;
            max-width: 960px;
            margin: 0 auto;
        }

        .card {
            background: rgba(15, 23, 42, 0.9);
            border-radius: 20px;
            padding: 32px;
            box-shadow: 0 20px 40px rgba(0, 0, 0, 0.5);
        }

        h1 {
            margin-top: 0;
            font-size: 28px;
        }

        .meta p {
            margin: 10px 0;
        }

        #progress-container {
            width: 100%;
            border-radius: 999px;
            height: 26px;
            overflow: hidden;
            background-color: rgba(148, 163, 184, 0.25);
            margin-top: 8px;
        }

        #bar {
            height: 100%;
            background: linear-gradient(135deg, #22d3ee, #3b82f6);
            width: 0;
            transition: width 0.3s ease;
        }

        pre {
            background: rgba(2, 6, 23, 0.7);
            border-radius: 14px;
            padding: 16px;
            overflow-x: auto;
        }

        .status {
            font-weight: 600;
            color: #5eead4;
        }

        .back-link {
            margin-top: 24px;
            display: inline-block;
            color: #93c5fd;
            text-decoration: none;
            font-weight: 600;
        }

        .message {
            margin-top: 16px;
            color: #cbd5f5;
        }

        .error {
            color: #fecaca;
        }

        .result-section {
            margin-top: 28px;
            padding: 20px;
            border-radius: 16px;
            background: rgba(8, 145, 178, 0.08);
            border: 1px solid rgba(56, 189, 248, 0.2);
        }

        .result-section.failed {
            background: rgba(248, 113, 113, 0.08);
            border-color: rgba(248, 113, 113, 0.3);
        }

        .section-header {
            display: flex;
            align-items: center;
            justify-content: space-between;
            margin-bottom: 12px;
        }

        .copy-btn {
            border: none;
            border-radius: 999px;
            padding: 6px 18px;
            background: rgba(56, 189, 248, 0.2);
            color: #38bdf8;
            font-weight: 600;
            cursor: pointer;
        }

        .copy-btn:hover {
            background: rgba(56, 189, 248, 0.35);
        }

        .summary-link {
            display: inline-block;
            margin-top: 16px;
            padding: 10px 16px;
            border-radius: 12px;
            background: linear-gradient(135deg, #34d399, #10b981);
            color: #022c22;
            font-weight: 600;
            text-decoration: none;
        }
    </style>
</head>
<body>
<% if (job == null) { %>
<div class="wrapper">
    <div class="card">
        <p>Job không tồn tại.</p>
        <a class="back-link" href="<%= contextPath %>/my-jobs">⬅ Về danh sách</a>
    </div>
</div>
<% } else {
       boolean terminal = "DONE".equals(job.getStatus()) || "FAILED".equals(job.getStatus());
%>
<div class="wrapper">
    <div class="card">
        <h1>Chi tiết job #<%= job.getId() %></h1>
        <div class="meta">
            <p>URL: <a href="<%= job.getUrl() %>" target="_blank" rel="noopener"><%= job.getUrl() %></a></p>
            <p>Status: <span class="status" id="status"><%= job.getStatus() %></span></p>
            <div id="progress-container">
                <div id="bar" style="width: <%= Math.min(job.getProgress(), 100) %>%"></div>
            </div>
            <p>Progress: <span id="percent"><%= job.getProgress() %></span>%</p>
            <p>Created: <%= job.getCreatedAt() %></p>
            <p>Finished: <%= job.getFinishedAt() %></p>
        </div>

        <%     if ("DONE".equals(job.getStatus())) { %>
        <div class="result-section">
            <div class="section-header">
                <h2>📊 Kết quả phân tích</h2>
                <button class="copy-btn" type="button" onclick="copySummary()">Sao chép</button>
            </div>
            <pre id="resultSummary"><%= job.getResultSummary() %></pre>
            <a class="summary-link" href="<%= contextPath %>/job-summary?id=<%= job.getId() %>">Xem báo cáo toàn màn hình</a>
        </div>
        <%     } else if ("FAILED".equals(job.getStatus())) { %>
        <div class="result-section failed">
            <h2>⚠ Lỗi xử lý</h2>
            <p class="error"><%= job.getErrorMessage() %></p>
        </div>
        <%     } else { %>
        <p class="message">Job đang được xử lý, dữ liệu sẽ cập nhật tự động.</p>
        <%     } %>

        <a class="back-link" href="<%= contextPath %>/my-jobs">⬅ Quay lại danh sách</a>
    </div>
</div>

<script>
(function () {
    const isTerminal = <%= terminal ? "true" : "false" %>;
    if (isTerminal) {
        return;
    }
    const jobId = <%= job.getId() %>;
    const statusEl = document.getElementById("status");
    const percentEl = document.getElementById("percent");
    const barEl = document.getElementById("bar");

    function updateView(status, progress) {
        statusEl.textContent = status;
        percentEl.textContent = progress;
        barEl.style.width = Math.min(progress, 100) + "%";
    }

    function refreshStatus() {
        fetch("<%= contextPath %>/job-status?id=" + jobId, {
            headers: {
                "Accept": "application/json"
            },
            credentials: "same-origin"
        })
            .then(function (response) {
                if (!response.ok) {
                    throw new Error("Network error");
                }
                return response.json();
            })
            .then(function (data) {
                if (typeof data.progress === "number" && data.status) {
                    updateView(data.status, data.progress);
                    if (data.status === "DONE" || data.status === "FAILED") {
                        window.location.reload();
                        return;
                    }
                    setTimeout(refreshStatus, 1000);
                }
            })
            .catch(function () {
                setTimeout(refreshStatus, 1000);
            });
    }

    refreshStatus();
})();

function copySummary() {
    var summaryEl = document.getElementById("resultSummary");
    if (!summaryEl) {
        return;
    }
    var text = summaryEl.textContent;
    navigator.clipboard.writeText(text).then(function () {
        alert("Đã sao chép kết quả vào clipboard!");
    }).catch(function () {
        alert("Không thể sao chép, hãy thử lại.");
    });
}
</script>
<% } %>
</body>
</html>
