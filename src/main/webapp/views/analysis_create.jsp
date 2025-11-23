<%@ page contentType="text/html; charset=UTF-8" %>
<%
    String contextPath = request.getContextPath();
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Tạo job phân tích</title>
    <style>
        body {
            font-family: "Inter", "Segoe UI", sans-serif;
            margin: 0;
            background: #0f172a;
            color: #e2e8f0;
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 24px;
        }

        .panel {
            background: #1e293b;
            padding: 32px;
            border-radius: 16px;
            box-shadow: 0 15px 40px rgba(15, 23, 42, 0.6);
            width: min(640px, 90%);
        }

        h1 {
            margin-top: 0;
        }

        label {
            display: block;
            font-weight: 600;
            margin-bottom: 8px;
        }

        input[type="text"] {
            width: 100%;
            padding: 14px;
            border-radius: 10px;
            border: 1px solid rgba(226, 232, 240, 0.2);
            background: rgba(15, 23, 42, 0.6);
            color: #f8fafc;
            font-size: 15px;
        }

        button {
            margin-top: 20px;
            width: 100%;
            padding: 14px;
            border-radius: 10px;
            border: none;
            font-size: 16px;
            font-weight: 600;
            color: #fff;
            background: linear-gradient(120deg, #06b6d4, #3b82f6);
            cursor: pointer;
            transition: opacity 0.2s ease, transform 0.2s;
        }

        button:hover {
            opacity: 0.95;
            transform: translateY(-1px);
        }

        .hint {
            margin-top: 14px;
            font-size: 14px;
            color: #94a3b8;
        }

        .link {
            display: inline-block;
            margin-top: 24px;
            color: #38bdf8;
            text-decoration: none;
        }
    </style>
</head>
<body>
<div class="panel">
    <h1>Tạo job phân tích URL CSV</h1>
    <form method="post" action="<%= contextPath %>/analysis/create">
        <label for="csvUrl">URL CSV</label>
        <input id="csvUrl" type="text" name="url" placeholder="https://..." required>
        <button type="submit">Tạo job</button>
    </form>
    <p class="hint">Ví dụ: https://drive.google.com/uc?id=...&amp;export=download</p>
    <a class="link" href="<%= contextPath %>/my-jobs">⬅ Quay về danh sách job</a>
</div>
</body>
</html>
