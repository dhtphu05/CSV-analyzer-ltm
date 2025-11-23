<%@ page contentType="text/html; charset=UTF-8" %>
<% 
    String error = (String) request.getAttribute("error");
    String contextPath = request.getContextPath();
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Đăng ký - URL Downloader</title>
    <style>
        body {
            margin: 0;
            font-family: "Inter", Arial, sans-serif;
            background: linear-gradient(135deg, #6366f1, #8b5cf6);
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            color: #0f172a;
        }

        .auth-card {
            width: 420px;
            padding: 36px;
            border-radius: 20px;
            background: #fff;
            box-shadow: 0 30px 60px rgba(79, 70, 229, 0.3);
        }

        h1 {
            margin: 0 0 16px;
            font-size: 28px;
            color: #312e81;
        }

        label {
            display: block;
            font-weight: 600;
            margin-top: 18px;
        }

        input {
            width: 100%;
            padding: 12px;
            border-radius: 10px;
            border: 1px solid #cbd5f5;
            margin-top: 8px;
            font-size: 15px;
        }

        button {
            margin-top: 28px;
            width: 100%;
            padding: 14px;
            border-radius: 12px;
            border: none;
            color: #fff;
            font-size: 16px;
            font-weight: 600;
            background: linear-gradient(135deg, #f97316, #fb7185);
            cursor: pointer;
            transition: box-shadow 0.2s ease, transform 0.2s;
        }

        button:hover {
            box-shadow: 0 12px 24px rgba(249, 115, 22, 0.35);
            transform: translateY(-1px);
        }

        .error {
            background: #fee2e2;
            color: #b91c1c;
            padding: 12px 14px;
            border-radius: 10px;
            margin-top: 12px;
        }

        .switch {
            text-align: center;
            margin-top: 18px;
        }

        .switch a {
            color: #7c3aed;
            font-weight: 600;
            text-decoration: none;
        }
    </style>
</head>
<body>
<div class="auth-card">
    <h1>Tạo tài khoản mới</h1>
    <% if (error != null && !error.isEmpty()) { %>
        <div class="error"><%= error %></div>
    <% } %>
    <form method="post" action="<%= contextPath %>/register">
        <label for="username">Tên đăng nhập</label>
        <input id="username" type="text" name="username" required>

        <label for="email">Email</label>
        <input id="email" type="email" name="email" required>

        <label for="password">Mật khẩu</label>
        <input id="password" type="password" name="password" required>

        <button type="submit">Đăng ký</button>
    </form>
    <p class="switch">Đã có tài khoản? <a href="<%= contextPath %>/login">Đăng nhập</a></p>
</div>
</body>
</html>
