<%@ page contentType="text/html; charset=UTF-8" %>
<%
    String error = (String) request.getAttribute("error");
    String contextPath = request.getContextPath();
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Đăng nhập - URL Downloader</title>
    <style>
        body {
            margin: 0;
            font-family: "Inter", Arial, sans-serif;
            background: radial-gradient(circle at top, #1d4ed8, #0f172a);
            color: #e2e8f0;
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
        }

        .auth-card {
            width: 360px;
            padding: 32px;
            border-radius: 18px;
            background: rgba(15, 23, 42, 0.9);
            box-shadow: 0 20px 40px rgba(2, 6, 23, 0.7);
        }

        h1 {
            margin-top: 0;
            font-size: 26px;
        }

        label {
            display: block;
            margin: 18px 0 8px;
            font-weight: 600;
        }

        input {
            width: 100%;
            padding: 12px;
            border-radius: 10px;
            border: 1px solid rgba(148, 163, 184, 0.4);
            background: rgba(15, 23, 42, 0.8);
            color: #f8fafc;
        }

        button {
            margin-top: 24px;
            width: 100%;
            padding: 12px;
            border-radius: 10px;
            background: linear-gradient(120deg, #34d399, #10b981);
            color: #022c22;
            border: none;
            font-size: 16px;
            font-weight: 600;
            cursor: pointer;
            transition: opacity 0.2s ease;
        }

        button:hover {
            opacity: 0.9;
        }

        .error {
            background: rgba(248, 113, 113, 0.15);
            color: #fecaca;
            padding: 10px 14px;
            border-radius: 8px;
            margin: 12px 0;
        }

        .switch {
            text-align: center;
            margin-top: 20px;
            font-size: 14px;
        }

        .switch a {
            color: #93c5fd;
            text-decoration: none;
            font-weight: 600;
        }
    </style>
</head>
<body>
<div class="auth-card">
    <h1>Chào mừng trở lại</h1>
    <% if (error != null && !error.isEmpty()) { %>
        <div class="error"><%= error %></div>
    <% } %>
    <form method="post" action="<%= contextPath %>/login">
        <label for="username">Tên đăng nhập</label>
        <input id="username" type="text" name="username" required>

        <label for="password">Mật khẩu</label>
        <input id="password" type="password" name="password" required>

        <button type="submit">Đăng nhập</button>
    </form>
    <p class="switch">Chưa có tài khoản? <a href="<%= contextPath %>/register">Đăng ký ngay</a></p>
</div>
</body>
</html>
